package com.tzswitch.zone;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionService;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class IpLocator {
    private static final long BURST_DEDUP_MS = 1500;
    private static final long COOLDOWN_MS = 60000;
    private static final long RATE_LIMIT_COOLDOWN_MS = 300000;
    private static final long IP_CACHE_TTL_MS = 900000;
    private static final int MAX_IP_CACHE = 32;
    private static final int PROVIDER_COUNT = 7;
    private static final int TIMEOUT_MS = 3500;
    private static final int PROBE_TIMEOUT_MS = 2500;
    private static final long WAVE1_BUDGET_MS = 4000;
    private static final long WAVE2_BUDGET_MS = 3500;
    private static final String USER_AGENT = "tz-switch/1.4.2";

    private static final String[] PROBE_URLS = {
        "https://get.geojs.io/v1/ip",
        "https://api.ip.sb/ip",
        "https://api.ipify.org"
    };

    private static final Set<String> VALID_ZONES = new HashSet<>(Arrays.asList(TimeZone.getAvailableIDs()));
    private static final long[] cooldownUntil = new long[PROVIDER_COUNT];
    private static final long[] probeCooldownUntil = new long[PROBE_URLS.length];
    private static final Object CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, CacheEntry> ipCache = new LinkedHashMap<String, CacheEntry>(32, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
            return size() > MAX_IP_CACHE;
        }
    };

    private static final ExecutorService POOL = Executors.newFixedThreadPool(5, new ThreadFactory() {
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "tz-ip-" + seq.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    });

    private static volatile Result lastResult;
    private static volatile long lastSuccessAt;

    public static final class Result {
        public final String ip;
        public final String place;
        public final String zone;

        Result(String zone, String place, String ip) {
            this.zone = zone;
            this.place = place == null ? "" : place.trim();
            this.ip = ip == null ? "" : ip.trim();
        }
    }

    private static final class CacheEntry {
        final Result result;
        final long savedAt;

        CacheEntry(Result result, long savedAt) {
            this.result = result;
            this.savedAt = savedAt;
        }
    }

    private static final class HttpResult {
        final int code;
        final String body;

        HttpResult(int code, String body) {
            this.code = code;
            this.body = body;
        }
    }

    private static final class ProviderHit {
        final int providerId;
        final Result result;

        ProviderHit(int providerId, Result result) {
            this.providerId = providerId;
            this.result = result;
        }
    }

    private static final class ZoneTally {
        final String zone;
        int votes;
        int ipMatches;
        int bestProviderId = Integer.MAX_VALUE;
        Result bestResult;

        ZoneTally(String zone) {
            this.zone = zone;
        }
    }

    private IpLocator() {
    }

    public static Result lookup() {
        return lookup(false);
    }

    public static Result lookup(boolean forceRefresh) {
        long now = System.currentTimeMillis();
        Result prev = lastResult;
        if (!forceRefresh && prev != null && now - lastSuccessAt < BURST_DEDUP_MS) {
            return prev;
        }

        String probedIp = null;
        if (!forceRefresh && hasFreshCache(now)) {
            probedIp = probeCurrentIp();
            if (probedIp != null) {
                Result cached = getCached(probedIp, now);
                if (cached != null) {
                    lastResult = cached;
                    lastSuccessAt = System.currentTimeMillis();
                    return cached;
                }
            }
        }

        Result voted = consensusLookup(probedIp);
        if (voted != null) {
            long finishedAt = System.currentTimeMillis();
            lastResult = voted;
            lastSuccessAt = finishedAt;
            if (voted.ip.length() > 0) {
                putCached(voted.ip, voted, finishedAt);
            }
            if (probedIp != null && probedIp.length() > 0 && !probedIp.equals(voted.ip)) {
                putCached(probedIp, voted, finishedAt);
            }
            return voted;
        }
        return null;
    }

    private static boolean hasFreshCache(long now) {
        synchronized (CACHE_LOCK) {
            for (CacheEntry entry : ipCache.values()) {
                if (now - entry.savedAt < IP_CACHE_TTL_MS) {
                    return true;
                }
            }
            return false;
        }
    }

    private static Result getCached(String ip, long now) {
        synchronized (CACHE_LOCK) {
            CacheEntry entry = ipCache.get(ip);
            if (entry != null && now - entry.savedAt < IP_CACHE_TTL_MS) {
                return entry.result;
            }
            return null;
        }
    }

    private static void putCached(String ip, Result result, long now) {
        synchronized (CACHE_LOCK) {
            ipCache.put(ip, new CacheEntry(result, now));
        }
    }

    private static String probeCurrentIp() {
        long now = System.currentTimeMillis();
        for (int i = 0; i < PROBE_URLS.length; i++) {
            if (now < probeCooldownUntil[i]) {
                continue;
            }
            HttpResult hr = get(PROBE_URLS[i], PROBE_TIMEOUT_MS);
            if (hr.code == 200 && hr.body != null) {
                String ip = hr.body.trim();
                if (isLikelyIp(ip)) {
                    probeCooldownUntil[i] = 0;
                    return ip;
                }
            }
            probeCooldownUntil[i] = System.currentTimeMillis() + (hr.code == 429 ? RATE_LIMIT_COOLDOWN_MS : COOLDOWN_MS);
        }
        return null;
    }

    private static boolean isLikelyIp(String s) {
        if (s == null || s.length() < 7 || s.length() > 45) {
            return false;
        }
        boolean hasDot = false;
        boolean hasColon = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '.') {
                hasDot = true;
            } else if (c == ':') {
                hasColon = true;
            } else if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return hasDot || hasColon;
    }

    private static Result consensusLookup(String hintIp) {
        long now = System.currentTimeMillis();
        List<Integer> healthy = new ArrayList<>();
        List<Integer> cooled = new ArrayList<>();
        for (int i = 0; i < PROVIDER_COUNT; i++) {
            if (now >= cooldownUntil[i]) {
                healthy.add(i);
            } else {
                cooled.add(i);
            }
        }

        List<ProviderHit> hits = new ArrayList<>();
        int cursor = 0;

        // Wave 1: query up to 3 healthy providers concurrently; early-exit on 2 agreeing votes.
        List<Integer> wave1 = takeSlice(healthy, cursor, 3);
        cursor += wave1.size();
        if (!wave1.isEmpty()) {
            runWave(wave1, hits, WAVE1_BUDGET_MS, 2);
        }

        // Wave 2: if no clear majority yet (conflict or single hit), query up to 2 more providers.
        if (!hasClearMajority(hits, 2) && cursor < healthy.size()) {
            List<Integer> wave2 = takeSlice(healthy, cursor, 2);
            cursor += wave2.size();
            runWave(wave2, hits, WAVE2_BUDGET_MS, 2);
        }

        // Wave 3: if still conflicted (e.g., 1:1 or 2:2) and healthy providers remain, break tie.
        if (!hasClearMajority(hits, 2) && cursor < healthy.size()) {
            List<Integer> wave3 = takeSlice(healthy, cursor, healthy.size() - cursor);
            runWave(wave3, hits, WAVE2_BUDGET_MS, 2);
        }

        // Fallback: if all healthy providers failed, ignore cooldowns and try cooled ones.
        if (hits.isEmpty() && !cooled.isEmpty()) {
            List<Integer> fallback = takeSlice(cooled, 0, Math.min(3, cooled.size()));
            runWave(fallback, hits, WAVE1_BUDGET_MS, 2);
            if (hits.isEmpty() && cooled.size() > 3) {
                runWave(takeSlice(cooled, 3, cooled.size() - 3), hits, WAVE2_BUDGET_MS, 2);
            }
        }

        return pickWinner(hits, hintIp);
    }

    private static List<Integer> takeSlice(List<Integer> list, int start, int count) {
        List<Integer> out = new ArrayList<>();
        for (int i = start; i < list.size() && out.size() < count; i++) {
            out.add(list.get(i));
        }
        return out;
    }

    private static void runWave(List<Integer> providerIds, List<ProviderHit> hits, long budgetMs, int targetVotes) {
        CompletionService<ProviderHit> cs = new ExecutorCompletionService<>(POOL);
        List<Future<ProviderHit>> futures = new ArrayList<>(providerIds.size());
        for (final int id : providerIds) {
            futures.add(cs.submit(new Callable<ProviderHit>() {
                @Override
                public ProviderHit call() {
                    return new ProviderHit(id, queryProvider(id));
                }
            }));
        }

        long deadline = System.currentTimeMillis() + budgetMs;
        int remaining = futures.size();
        try {
            while (remaining > 0) {
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) {
                    break;
                }
                Future<ProviderHit> done = cs.poll(left, TimeUnit.MILLISECONDS);
                if (done == null) {
                    break;
                }
                remaining--;
                try {
                    ProviderHit hit = done.get();
                    if (hit != null && hit.result != null) {
                        hits.add(hit);
                        if (hasClearMajority(hits, targetVotes)) {
                            break;
                        }
                    }
                } catch (Throwable unused) {
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            for (Future<ProviderHit> f : futures) {
                if (!f.isDone()) {
                    f.cancel(true);
                }
            }
        }
    }

    private static boolean hasClearMajority(List<ProviderHit> hits, int minVotes) {
        if (hits.size() < minVotes) {
            return false;
        }
        Map<String, Integer> counts = new HashMap<>();
        int max = 0;
        int second = 0;
        for (ProviderHit h : hits) {
            int c = counts.containsKey(h.result.zone) ? counts.get(h.result.zone) + 1 : 1;
            counts.put(h.result.zone, c);
        }
        for (int c : counts.values()) {
            if (c > max) {
                second = max;
                max = c;
            } else if (c > second) {
                second = c;
            }
        }
        return max >= minVotes && max > second;
    }

    private static Result pickWinner(List<ProviderHit> hits, String hintIp) {
        if (hits.isEmpty()) {
            return null;
        }
        Map<String, ZoneTally> tallies = new HashMap<>();
        for (ProviderHit hit : hits) {
            String z = hit.result.zone;
            ZoneTally t = tallies.get(z);
            if (t == null) {
                t = new ZoneTally(z);
                tallies.put(z, t);
            }
            t.votes++;
            if (hintIp != null && hintIp.length() > 0 && hintIp.equals(hit.result.ip)) {
                t.ipMatches++;
            }
            if (hit.providerId < t.bestProviderId) {
                t.bestProviderId = hit.providerId;
                t.bestResult = hit.result;
            }
        }

        ZoneTally winner = null;
        for (ZoneTally t : tallies.values()) {
            if (winner == null) {
                winner = t;
                continue;
            }
            if (t.votes != winner.votes) {
                if (t.votes > winner.votes) {
                    winner = t;
                }
                continue;
            }
            if (t.ipMatches != winner.ipMatches) {
                if (t.ipMatches > winner.ipMatches) {
                    winner = t;
                }
                continue;
            }
            if (t.bestProviderId < winner.bestProviderId) {
                winner = t;
            }
        }
        return winner == null ? null : winner.bestResult;
    }

    private static Result queryProvider(int id) {
        Result r;
        int httpCode;
        switch (id) {
            case 0: {
                HttpResult hr = get("https://ipwho.is/", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpWhoIs(hr.body);
                break;
            }
            case 1: {
                HttpResult hr = get("https://api.ip.sb/geoip", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpSb(hr.body);
                break;
            }
            case 2: {
                HttpResult hr = get("https://ipinfo.io/json", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpInfo(hr.body);
                break;
            }
            case 3: {
                HttpResult hr = get("https://get.geojs.io/v1/ip/geo.json", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseGeoJs(hr.body);
                break;
            }
            case 4: {
                HttpResult hr = get("https://api.ipquery.io/?format=json", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpQuery(hr.body);
                break;
            }
            case 5: {
                HttpResult hr = get("http://ip-api.com/json/?fields=status,country,city,timezone,query", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpApiCom(hr.body);
                break;
            }
            default: {
                HttpResult hr = get("https://ipapi.co/json/", TIMEOUT_MS);
                httpCode = hr.code;
                r = parseIpApiCo(hr.body);
                break;
            }
        }

        if (r != null) {
            cooldownUntil[id] = 0;
            return r;
        }
        long penalty = (httpCode == 429 || httpCode == 403) ? RATE_LIMIT_COOLDOWN_MS : COOLDOWN_MS;
        cooldownUntil[id] = System.currentTimeMillis() + penalty;
        return null;
    }

    private static Result parseIpWhoIs(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            JSONObject tzObj = o.optJSONObject("timezone");
            if (!o.optBoolean("success") || tzObj == null) {
                return null;
            }
            String tz = safeStr(tzObj, "id");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseIpSb(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            String tz = safeStr(o, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseIpInfo(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            String tz = safeStr(o, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseGeoJs(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            String tz = safeStr(o, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseIpQuery(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            JSONObject loc = o.optJSONObject("location");
            if (loc == null) {
                return null;
            }
            String tz = safeStr(loc, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(loc, "city"), safeStr(loc, "country")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseIpApiCom(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            if (!"success".equals(safeStr(o, "status"))) {
                return null;
            }
            String tz = safeStr(o, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country")), safeStr(o, "query"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result parseIpApiCo(String body) {
        if (body == null) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(body);
            String tz = safeStr(o, "timezone");
            if (!isValidZone(tz)) {
                return null;
            }
            return new Result(tz, joinPlace(safeStr(o, "city"), safeStr(o, "country_name")), safeStr(o, "ip"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static String safeStr(JSONObject o, String key) {
        if (o == null || !o.has(key) || o.isNull(key)) {
            return "";
        }
        String v = o.optString(key, "");
        if (v == null || "null".equalsIgnoreCase(v)) {
            return "";
        }
        return v.trim();
    }

    private static String joinPlace(String city, String country) {
        if (city.length() == 0) {
            return country;
        }
        if (country.length() == 0 || city.equalsIgnoreCase(country)) {
            return city;
        }
        return city + " " + country;
    }

    private static boolean isValidZone(String tz) {
        return tz != null && tz.length() > 0 && VALID_ZONES.contains(tz);
    }

    private static HttpResult get(String urlStr, int timeoutMs) {
        HttpURLConnection conn = null;
        InputStream in = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "application/json, text/plain;q=0.9");
            int code = conn.getResponseCode();
            if (code != 200) {
                return new HttpResult(code, null);
            }
            in = conn.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            while (true) {
                int n = in.read(buf);
                if (n <= 0) {
                    break;
                }
                baos.write(buf, 0, n);
            }
            return new HttpResult(200, new String(baos.toByteArray(), "UTF-8"));
        } catch (Throwable unused) {
            return new HttpResult(-1, null);
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable unused2) {
                }
            }
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable unused3) {
                }
            }
        }
    }
}
