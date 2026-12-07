package com.tzswitch.zone;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class IpLocator {
    private static final long BURST_DEDUP_MS = 1500;
    private static final long COOLDOWN_MS = 60000;
    private static final int PROVIDER_COUNT = 4;
    private static final int TIMEOUT_MS = 3500;
    private static final long[] cooldownUntil = new long[4];
    private static volatile Result lastResult;
    private static volatile long lastSuccessAt;

    public static final class Result {
        public final String ip;
        public final String place;
        public final String zone;

        Result(String str, String str2, String str3) {
            this.zone = str;
            this.place = str2 == null ? "" : str2.trim();
            this.ip = str3 == null ? "" : str3;
        }
    }

    private IpLocator() {
    }

    public static Result lookup() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        Result result = lastResult;
        if (result != null && jCurrentTimeMillis - lastSuccessAt < BURST_DEDUP_MS) {
            return result;
        }
        for (int i = 0; i < 2; i++) {
            for (int i2 = 0; i2 < 4; i2++) {
                if (i != 0 || System.currentTimeMillis() >= cooldownUntil[i2]) {
                    Result resultQueryProvider = queryProvider(i2);
                    if (resultQueryProvider != null) {
                        cooldownUntil[i2] = 0;
                        lastResult = resultQueryProvider;
                        lastSuccessAt = System.currentTimeMillis();
                        return resultQueryProvider;
                    }
                    cooldownUntil[i2] = System.currentTimeMillis() + COOLDOWN_MS;
                }
            }
        }
        return null;
    }

    private static Result queryProvider(int i) {
        if (i == 0) {
            return fromIpApiCom();
        }
        if (i == 1) {
            return fromIpWhoIs();
        }
        if (i == 2) {
            return fromFreeIpApi();
        }
        return fromIpApiCo();
    }

    private static Result fromIpApiCom() {
        try {
            String str = get("http://ip-api.com/json/?fields=status,country,city,timezone,query");
            if (str == null) {
                return null;
            }
            JSONObject jSONObject = new JSONObject(str);
            if (!"success".equals(jSONObject.optString("status"))) {
                return null;
            }
            String strOptString = jSONObject.optString("timezone");
            if (strOptString.length() == 0) {
                return null;
            }
            return new Result(strOptString, jSONObject.optString("city") + " " + jSONObject.optString("country"), jSONObject.optString("query"));
        } catch (Throwable unused) {
            return null;
        }
    }

    private static Result fromIpWhoIs() {
        try {
            String str = get("https://ipwho.is/");
            if (str == null) {
                return null;
            }
            JSONObject jSONObject = new JSONObject(str);
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("timezone");
            if (jSONObject.optBoolean("success") && jSONObjectOptJSONObject != null) {
                String strOptString = jSONObjectOptJSONObject.optString("id");
                if (strOptString.length() == 0) {
                    return null;
                }
                return new Result(strOptString, jSONObject.optString("city") + " " + jSONObject.optString("country"), jSONObject.optString("ip"));
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    private static Result fromFreeIpApi() {
        try {
            String str = get("https://freeipapi.com/api/json");
            if (str == null) {
                return null;
            }
            JSONObject jSONObject = new JSONObject(str);
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("timeZones");
            String strOptString;
            if (jSONArrayOptJSONArray == null || jSONArrayOptJSONArray.length() <= 0) {
                strOptString = jSONObject.optString("timeZone", "");
            } else {
                strOptString = jSONArrayOptJSONArray.optString(0, "");
            }
            if (strOptString.length() != 0 && !"null".equals(strOptString)) {
                return new Result(strOptString, jSONObject.optString("cityName") + " " + jSONObject.optString("countryName"), jSONObject.optString("ipAddress"));
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    private static Result fromIpApiCo() {
        try {
            String str = get("https://ipapi.co/json/");
            if (str == null) {
                return null;
            }
            JSONObject jSONObject = new JSONObject(str);
            String strOptString = jSONObject.optString("timezone");
            if (strOptString.length() != 0 && !"null".equals(strOptString)) {
                return new Result(strOptString, jSONObject.optString("city") + " " + jSONObject.optString("country_name"), jSONObject.optString("ip"));
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    private static String get(String str) {
        HttpURLConnection httpURLConnection = null;
        InputStream inputStream = null;
        try {
            httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(TIMEOUT_MS);
            httpURLConnection.setReadTimeout(TIMEOUT_MS);
            httpURLConnection.setInstanceFollowRedirects(true);
            httpURLConnection.setRequestProperty("User-Agent", "tz-switch/1.4");
            httpURLConnection.setRequestProperty("Accept", "application/json");
            if (httpURLConnection.getResponseCode() != 200) {
                return null;
            }
            inputStream = httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[1024];
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
            return new String(byteArrayOutputStream.toByteArray(), "UTF-8");
        } catch (Throwable unused) {
            return null;
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable unused2) {
                }
            }
            if (httpURLConnection != null) {
                try {
                    httpURLConnection.disconnect();
                } catch (Throwable unused3) {
                }
            }
        }
    }
}
