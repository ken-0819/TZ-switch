package com.tzswitch.zone;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class TzStore {
    public static final int BACKEND_AUTO = 3;
    public static final int BACKEND_ROOT = 2;
    public static final int BACKEND_SHIZUKU = 1;
    public static final int BACKEND_UNSET = 0;
    private static final String FALLBACK = "";
    public static final int IP_INTERVAL_DEFAULT = 2000;
    private static final String KEY = "zones";
    private static final String KEY_ACCENT_DARK = "accent_dark";
    private static final String KEY_ACCENT_LIGHT = "accent_light";
    private static final String KEY_ANNOUNCED = "announced_version";
    private static final String KEY_APP_LANG = "app_lang";
    private static final String KEY_BACKEND = "backend_mode";
    private static final String KEY_CUSTOM_DARK = "custom_dark";
    private static final String KEY_CUSTOM_LIGHT = "custom_light";
    private static final String KEY_DARK = "dark";
    private static final String KEY_DEFAULT_CITIES = "default_cities";
    private static final String KEY_DETECT_MODE = "detect_mode";
    private static final String KEY_DETECT_NETWORK_ON = "detect_network_on";
    private static final String KEY_DETECT_TIMER_ON = "detect_timer_on";
    private static final String KEY_DETECT_TRAFFIC_ON = "detect_traffic_on";
    private static final String KEY_DETECT_VPN_ON = "detect_vpn_on";
    private static final String KEY_HAPTIC = "haptic_feedback";
    private static final String KEY_HISTORY = "switch_history";
    private static final String KEY_IP_AT = "ip_at";
    private static final String KEY_IP_AUTO = "ip_auto";
    private static final String KEY_IP_INTERVAL = "ip_interval";
    private static final String KEY_IP_ZONE = "ip_zone";
    private static final String KEY_LAST_PREV_ZONE = "last_prev_zone";
    private static final String KEY_NOTIFY_BAR = "notify_bar";
    private static final String KEY_ONBOARD = "onboarded";
    private static final String KEY_RESTORE_AT = "restore_at";
    private static final String KEY_RETURN_ZONE = "return_zone";
    private static final String KEY_THEME_MODE = "theme_mode";
    public static final int MAX = 12;
    public static final int MAX_HISTORY = 20;
    private static final String PREF = "tzswitch";
    private static final int REQ_RESTORE_ALARM = 39460;
    public static final int THEME_DARK = 2;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_SYSTEM = 0;

    public static final class HistoryItem {
        public final long at;
        public final String fromZone;
        public final String source;
        public final String toZone;

        public HistoryItem(long j, String str, String str2, String str3) {
            this.at = j;
            this.fromZone = str == null ? TzStore.FALLBACK : str;
            this.toZone = str2 == null ? TzStore.FALLBACK : str2;
            this.source = str3 == null ? TzStore.FALLBACK : str3;
        }
    }

    private TzStore() {
    }

    private static SharedPreferences sp(Context context) {
        return context.getSharedPreferences(PREF, 0);
    }

    public static boolean haptic(Context context) {
        return sp(context).getBoolean(KEY_HAPTIC, true);
    }

    public static void setHaptic(Context context, boolean z) {
        sp(context).edit().putBoolean(KEY_HAPTIC, z).apply();
    }

    public static int themeMode(Context context) {
        int i = sp(context).getInt(KEY_THEME_MODE, -1);
        return (i == 0 || i == 1 || i == 2) ? i : sp(context).getBoolean(KEY_DARK, true) ? 2 : 1;
    }

    public static void setThemeMode(Context context, int i) {
        if (i == 0 || i == 1 || i == 2) {
            sp(context).edit().putInt(KEY_THEME_MODE, i).putBoolean(KEY_DARK, resolveThemeDark(context, i)).apply();
        }
    }

    public static boolean isDark(Context context) {
        return resolveThemeDark(context, themeMode(context));
    }

    public static boolean resolveThemeDark(Context context, int i) {
        if (i == 1) {
            return false;
        }
        return i == 2 || (context.getResources().getConfiguration().uiMode & 48) == 32;
    }

    public static void setDark(Context context, boolean z) {
        setThemeMode(context, z ? 2 : 1);
    }

    public static int accentDark(Context context) {
        return sp(context).getInt(KEY_ACCENT_DARK, 0);
    }

    public static void setAccentDark(Context context, int i) {
        sp(context).edit().putInt(KEY_ACCENT_DARK, i).apply();
    }

    public static int accentLight(Context context) {
        return sp(context).getInt(KEY_ACCENT_LIGHT, 1);
    }

    public static void setAccentLight(Context context, int i) {
        sp(context).edit().putInt(KEY_ACCENT_LIGHT, i).apply();
    }

    public static int accentColor(Context context) {
        boolean z = isDark(context);
        int i = z ? accentDark(context) : accentLight(context);
        int iCustom = z ? customDark(context) : customLight(context);
        if (iCustom != 0) {
            return iCustom | (-16777216);
        }
        int[] iArr = z ? new int[]{-10556716, -10443270, -14494738, -5796870, -290244, -757066, -298619, -278748} : new int[]{-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434};
        if (i < 0 || i >= iArr.length) {
            i = z ? 0 : 1;
        }
        return iArr[i];
    }

    public static int launcherIcon(Context context) {
        return sp(context).getInt("launcher_icon_idx", -1);
    }

    public static void setLauncherIcon(Context context, int i) {
        sp(context).edit().putInt("launcher_icon_idx", i).apply();
    }

    public static int customDark(Context context) {
        return sp(context).getInt(KEY_CUSTOM_DARK, 0);
    }

    public static void setCustomDark(Context context, int i) {
        sp(context).edit().putInt(KEY_CUSTOM_DARK, i).apply();
    }

    public static int customLight(Context context) {
        return sp(context).getInt(KEY_CUSTOM_LIGHT, 0);
    }

    public static void setCustomLight(Context context, int i) {
        sp(context).edit().putInt(KEY_CUSTOM_LIGHT, i).apply();
    }

    public static boolean ipAuto(Context context) {
        return sp(context).getBoolean(KEY_IP_AUTO, false);
    }

    public static void setIpAuto(Context context, boolean z) {
        sp(context).edit().putBoolean(KEY_IP_AUTO, z).apply();
    }

    public static String ipZone(Context context) {
        String string = sp(context).getString(KEY_IP_ZONE, FALLBACK);
        return string == null ? FALLBACK : string;
    }

    public static void setIpZone(Context context, String str) {
        SharedPreferences.Editor editorEdit = sp(context).edit();
        if (str == null) {
            str = FALLBACK;
        }
        editorEdit.putString(KEY_IP_ZONE, str).apply();
    }

    public static long ipCheckedAt(Context context) {
        return sp(context).getLong(KEY_IP_AT, 0L);
    }

    public static void setIpCheckedAt(Context context, long j) {
        sp(context).edit().putLong(KEY_IP_AT, j).apply();
    }

    public static String defaultCity(Context context, int i) {
        String string = sp(context).getString(KEY_DEFAULT_CITIES, FALLBACK);
        if (string != null && string.length() > 0) {
            String[] strArrSplit = string.split(";");
            int length = strArrSplit.length;
            for (int i2 = 0; i2 < length; i2++) {
                String str = strArrSplit[i2];
                int iIndexOf = str.indexOf(61);
                if (iIndexOf > 0) {
                    try {
                        if (Integer.parseInt(str.substring(0, iIndexOf).trim()) == i) {
                            return str.substring(iIndexOf + 1).trim();
                        }
                        continue;
                    } catch (Throwable unused) {
                        continue;
                    }
                }
            }
        }
        return FALLBACK;
    }

    public static void setDefaultCity(Context context, int i, String str) {
        String string = sp(context).getString(KEY_DEFAULT_CITIES, FALLBACK);
        StringBuilder sb = new StringBuilder();
        if (string != null && string.length() > 0) {
            for (String str2 : string.split(";")) {
                int iIndexOf = str2.indexOf(61);
                if (iIndexOf > 0) {
                    try {
                        if (Integer.parseInt(str2.substring(0, iIndexOf).trim()) != i) {
                            if (sb.length() > 0) {
                                sb.append(';');
                            }
                            sb.append(str2);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        }
        if (str != null && str.length() > 0) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(i);
            sb.append('=');
            sb.append(str);
        }
        sp(context).edit().putString(KEY_DEFAULT_CITIES, sb.toString()).apply();
    }

    public static int defaultCityCount(Context context) {
        String string = sp(context).getString(KEY_DEFAULT_CITIES, FALLBACK);
        if (string == null || string.length() == 0) {
            return 0;
        }
        int i = 0;
        for (String str : string.split(";")) {
            if (str.indexOf(61) > 0) {
                i++;
            }
        }
        return i;
    }

    public static String announcedVersion(Context context) {
        String string = sp(context).getString(KEY_ANNOUNCED, FALLBACK);
        return string == null ? FALLBACK : string;
    }

    public static void setAnnouncedVersion(Context context, String str) {
        SharedPreferences.Editor editorEdit = sp(context).edit();
        if (str == null) {
            str = FALLBACK;
        }
        editorEdit.putString(KEY_ANNOUNCED, str).apply();
    }

    public static List<String> load(Context context) {
        String string = sp(context).getString(KEY, FALLBACK);
        ArrayList arrayList = new ArrayList();
        if (string != null) {
            for (String str : string.split(",")) {
                String strTrim = str.trim();
                if (strTrim.length() > 0 && !arrayList.contains(strTrim) && arrayList.size() < 12) {
                    arrayList.add(strTrim);
                }
            }
        }
        return arrayList;
    }

    public static void save(Context context, List<String> list) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (String str : list) {
            if (i >= 12) {
                break;
            }
            if (i > 0) {
                sb.append(',');
            }
            sb.append(str);
            i++;
        }
        sp(context).edit().putString(KEY, sb.toString()).apply();
    }

    public static String appLang(Context context) {
        String string = sp(context).getString(KEY_APP_LANG, L10n.ZH);
        return string == null ? L10n.ZH : string;
    }

    public static void setAppLang(Context context, String str) {
        SharedPreferences.Editor editorEdit = sp(context).edit();
        if (str == null) {
            str = L10n.ZH;
        }
        editorEdit.putString(KEY_APP_LANG, str).apply();
    }

    public static int ipInterval(Context context) {
        return sp(context).getInt(KEY_IP_INTERVAL, IP_INTERVAL_DEFAULT);
    }

    public static void setIpInterval(Context context, int i) {
        sp(context).edit().putInt(KEY_IP_INTERVAL, i).apply();
    }

    private static void migrateDetectFlags(SharedPreferences sharedPreferences) {
        if (sharedPreferences.contains(KEY_DETECT_TIMER_ON) || sharedPreferences.contains(KEY_DETECT_NETWORK_ON) || sharedPreferences.contains(KEY_DETECT_TRAFFIC_ON) || sharedPreferences.contains(KEY_DETECT_VPN_ON)) {
            return;
        }
        int i = sharedPreferences.getInt(KEY_DETECT_MODE, 0);
        sharedPreferences.edit().putBoolean(KEY_DETECT_TIMER_ON, i == 0).putBoolean(KEY_DETECT_NETWORK_ON, i == 1).putBoolean(KEY_DETECT_TRAFFIC_ON, i == 2).putBoolean(KEY_DETECT_VPN_ON, i == 3).apply();
    }

    public static boolean[] detectFlags(Context context) {
        SharedPreferences sharedPreferencesSp = sp(context);
        migrateDetectFlags(sharedPreferencesSp);
        return new boolean[]{sharedPreferencesSp.getBoolean(KEY_DETECT_TIMER_ON, true), sharedPreferencesSp.getBoolean(KEY_DETECT_NETWORK_ON, false), sharedPreferencesSp.getBoolean(KEY_DETECT_TRAFFIC_ON, false), sharedPreferencesSp.getBoolean(KEY_DETECT_VPN_ON, false)};
    }

    private static boolean detectFlag(Context context, String str, boolean z) {
        SharedPreferences sharedPreferencesSp = sp(context);
        migrateDetectFlags(sharedPreferencesSp);
        return sharedPreferencesSp.getBoolean(str, z);
    }

    public static void setDetectFlags(Context context, boolean z, boolean z2, boolean z3, boolean z4) {
        sp(context).edit().putBoolean(KEY_DETECT_TIMER_ON, z).putBoolean(KEY_DETECT_NETWORK_ON, z2).putBoolean(KEY_DETECT_TRAFFIC_ON, z3).putBoolean(KEY_DETECT_VPN_ON, z4).apply();
    }

    public static boolean detectTimer(Context context) {
        return detectFlag(context, KEY_DETECT_TIMER_ON, true);
    }

    public static boolean detectNetwork(Context context) {
        return detectFlag(context, KEY_DETECT_NETWORK_ON, false);
    }

    public static boolean detectTraffic(Context context) {
        return detectFlag(context, KEY_DETECT_TRAFFIC_ON, false);
    }

    public static boolean detectVpn(Context context) {
        return detectFlag(context, KEY_DETECT_VPN_ON, false);
    }

    public static boolean notifyBar(Context context) {
        return sp(context).getBoolean(KEY_NOTIFY_BAR, false);
    }

    public static void setNotifyBar(Context context, boolean z) {
        sp(context).edit().putBoolean(KEY_NOTIFY_BAR, z).apply();
    }

    public static boolean onboarded(Context context) {
        return sp(context).getBoolean(KEY_ONBOARD, false);
    }

    public static void setOnboarded(Context context, boolean z) {
        sp(context).edit().putBoolean(KEY_ONBOARD, z).apply();
    }

    public static int backendMode(Context context) {
        return sp(context).getInt(KEY_BACKEND, 0);
    }

    public static void setBackendMode(Context context, int i) {
        sp(context).edit().putInt(KEY_BACKEND, i).apply();
    }

    public static String returnZone(Context context) {
        String string = sp(context).getString(KEY_RETURN_ZONE, FALLBACK);
        return string == null ? FALLBACK : string;
    }

    public static void setReturnZone(Context context, String str) {
        SharedPreferences.Editor editorEdit = sp(context).edit();
        if (str == null) {
            str = FALLBACK;
        }
        editorEdit.putString(KEY_RETURN_ZONE, str).apply();
    }

    public static long restoreAt(Context context) {
        return sp(context).getLong(KEY_RESTORE_AT, 0L);
    }

    public static boolean hasActiveRestore(Context context) {
        long jRestoreAt = restoreAt(context);
        return jRestoreAt > 0 && returnZone(context).length() != 0 && jRestoreAt > System.currentTimeMillis();
    }

    public static void scheduleRestore(Context context, String str, long j) {
        if (str == null || str.length() == 0 || j <= 0) {
            clearRestore(context);
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis() + j;
        sp(context).edit().putString(KEY_RETURN_ZONE, str).putLong(KEY_RESTORE_AT, jCurrentTimeMillis).apply();
        try {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService("alarm");
            if (alarmManager == null) {
                return;
            }
            PendingIntent pendingIntentRestorePendingIntent = restorePendingIntent(context);
            alarmManager.cancel(pendingIntentRestorePendingIntent);
            alarmManager.setAndAllowWhileIdle(0, jCurrentTimeMillis, pendingIntentRestorePendingIntent);
        } catch (Throwable unused) {
        }
    }

    public static void clearRestore(Context context) {
        sp(context).edit().putString(KEY_RETURN_ZONE, FALLBACK).putLong(KEY_RESTORE_AT, 0L).apply();
        try {
            AlarmManager alarmManager = (AlarmManager) context.getSystemService("alarm");
            if (alarmManager != null) {
                alarmManager.cancel(restorePendingIntent(context));
            }
        } catch (Throwable unused) {
        }
    }

    private static PendingIntent restorePendingIntent(Context context) {
        Intent intent = new Intent(context, (Class<?>) TzRestoreReceiver.class);
        intent.setAction(TzRestoreReceiver.ACTION_RESTORE);
        return PendingIntent.getBroadcast(context, REQ_RESTORE_ALARM, intent, 201326592);
    }

    public static String lastPreviousZone(Context context) {
        String string = sp(context).getString(KEY_LAST_PREV_ZONE, FALLBACK);
        return string == null ? FALLBACK : string;
    }

    public static synchronized void recordSwitch(Context context, String str, String str2, String str3) {
        if (context != null && str2 != null) {
            if (str2.length() != 0) {
                if (str == null || !str.equals(str2)) {
                    SharedPreferences.Editor editorEdit = sp(context).edit();
                    if (str != null && str.length() > 0) {
                        editorEdit.putString(KEY_LAST_PREV_ZONE, str);
                    }
                    List<HistoryItem> listHistory = history(context);
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    if (str == null) {
                        str = FALLBACK;
                    }
                    String str4 = str;
                    if (str3 == null) {
                        str3 = "手动";
                    }
                    listHistory.add(0, new HistoryItem(jCurrentTimeMillis, str4, str2, str3));
                    while (listHistory.size() > 20) {
                        listHistory.remove(listHistory.size() - 1);
                    }
                    JSONArray jSONArray = new JSONArray();
                    for (HistoryItem historyItem : listHistory) {
                        try {
                            JSONObject jSONObject = new JSONObject();
                            jSONObject.put("at", historyItem.at);
                            jSONObject.put("from", historyItem.fromZone);
                            jSONObject.put("to", historyItem.toZone);
                            jSONObject.put("src", historyItem.source);
                            jSONArray.put(jSONObject);
                        } catch (Throwable unused) {
                        }
                    }
                    editorEdit.putString(KEY_HISTORY, jSONArray.toString()).apply();
                }
            }
        }
    }

    public static List<HistoryItem> history(Context context) {
        ArrayList arrayList = new ArrayList();
        String string = sp(context).getString(KEY_HISTORY, FALLBACK);
        if (string != null && string.length() != 0) {
            try {
                JSONArray jSONArray = new JSONArray(string);
                for (int i = 0; i < jSONArray.length() && arrayList.size() < 20; i++) {
                    JSONObject jSONObjectOptJSONObject = jSONArray.optJSONObject(i);
                    if (jSONObjectOptJSONObject != null) {
                        arrayList.add(new HistoryItem(jSONObjectOptJSONObject.optLong("at", 0L), jSONObjectOptJSONObject.optString("from", FALLBACK), jSONObjectOptJSONObject.optString("to", FALLBACK), jSONObjectOptJSONObject.optString("src", "手动")));
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return arrayList;
    }

    public static void clearHistory(Context context) {
        sp(context).edit().remove(KEY_HISTORY).remove(KEY_LAST_PREV_ZONE).apply();
    }

    public static String exportConfigJson(Context context) throws Exception {
        SharedPreferences sharedPreferencesSp = sp(context);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("app", "tz-switch");
        jSONObject.put("schema", 1);
        JSONArray jSONArray = new JSONArray();
        Iterator<String> it = load(context).iterator();
        while (it.hasNext()) {
            jSONArray.put(it.next());
        }
        jSONObject.put(KEY, jSONArray);
        jSONObject.put(KEY_DEFAULT_CITIES, sharedPreferencesSp.getString(KEY_DEFAULT_CITIES, FALLBACK));
        jSONObject.put(KEY_THEME_MODE, themeMode(context));
        jSONObject.put(KEY_ACCENT_DARK, accentDark(context));
        jSONObject.put(KEY_ACCENT_LIGHT, accentLight(context));
        jSONObject.put(KEY_CUSTOM_DARK, customDark(context));
        jSONObject.put(KEY_CUSTOM_LIGHT, customLight(context));
        jSONObject.put("haptic", haptic(context));
        jSONObject.put("lang", appLang(context));
        jSONObject.put(KEY_BACKEND, backendMode(context));
        jSONObject.put(KEY_IP_INTERVAL, ipInterval(context));
        boolean[] zArrDetectFlags = detectFlags(context);
        JSONArray jSONArray2 = new JSONArray();
        for (boolean z : zArrDetectFlags) {
            jSONArray2.put(z);
        }
        jSONObject.put("detect_flags", jSONArray2);
        jSONObject.put(KEY_NOTIFY_BAR, notifyBar(context));
        return jSONObject.toString(2);
    }

    public static boolean importConfigJson(Context context, String str) {
        String str2;
        String str3;
        String str4;
        int i;
        boolean z;
        String str5 = KEY_IP_INTERVAL;
        if (str == null || str.trim().length() == 0) {
            return false;
        }
        try {
            JSONObject jSONObject = new JSONObject(str.trim());
            if (!"tz-switch".equals(jSONObject.optString("app", FALLBACK))) {
                return false;
            }
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(KEY);
            if (jSONArrayOptJSONArray == null) {
                str2 = KEY_THEME_MODE;
                str3 = KEY_NOTIFY_BAR;
                str4 = KEY_IP_INTERVAL;
            } else {
                try {
                    ArrayList arrayList = new ArrayList();
                    str2 = KEY_THEME_MODE;
                    str3 = KEY_NOTIFY_BAR;
                    int i2 = 0;
                    while (true) {
                        if (i2 >= jSONArrayOptJSONArray.length()) {
                            str4 = str5;
                            break;
                        }
                        str4 = str5;
                        if (arrayList.size() >= 12) {
                            break;
                        }
                        String strTrim = jSONArrayOptJSONArray.optString(i2, FALLBACK).trim();
                        if (strTrim.length() > 0 && !arrayList.contains(strTrim)) {
                            arrayList.add(strTrim);
                        }
                        i2++;
                        str5 = str4;
                    }
                    save(context, arrayList);
                } catch (Throwable unused) {
                    return false;
                }
            }
            SharedPreferences.Editor editorEdit = sp(context).edit();
            if (jSONObject.has(KEY_DEFAULT_CITIES)) {
                editorEdit.putString(KEY_DEFAULT_CITIES, jSONObject.optString(KEY_DEFAULT_CITIES, FALLBACK));
            }
            if (jSONObject.has(KEY_ACCENT_DARK)) {
                z = false;
                try {
                    editorEdit.putInt(KEY_ACCENT_DARK, jSONObject.optInt(KEY_ACCENT_DARK, 0));
                } catch (Throwable unused2) {
                    return z;
                }
            }
            if (jSONObject.has(KEY_ACCENT_LIGHT)) {
                editorEdit.putInt(KEY_ACCENT_LIGHT, jSONObject.optInt(KEY_ACCENT_LIGHT, 1));
            }
            if (jSONObject.has(KEY_CUSTOM_DARK)) {
                i = 0;
                editorEdit.putInt(KEY_CUSTOM_DARK, jSONObject.optInt(KEY_CUSTOM_DARK, 0));
            } else {
                i = 0;
            }
            if (jSONObject.has(KEY_CUSTOM_LIGHT)) {
                editorEdit.putInt(KEY_CUSTOM_LIGHT, jSONObject.optInt(KEY_CUSTOM_LIGHT, i));
            }
            if (jSONObject.has("haptic")) {
                editorEdit.putBoolean(KEY_HAPTIC, jSONObject.optBoolean("haptic", true));
            }
            if (jSONObject.has("lang")) {
                String strOptString = jSONObject.optString("lang", L10n.ZH);
                editorEdit.putString(KEY_APP_LANG, strOptString);
                L10n.setLang(strOptString);
            }
            if (jSONObject.has(KEY_BACKEND)) {
                editorEdit.putInt(KEY_BACKEND, jSONObject.optInt(KEY_BACKEND, 1));
            }
            String str6 = str4;
            if (jSONObject.has(str6)) {
                editorEdit.putInt(str6, jSONObject.optInt(str6, IP_INTERVAL_DEFAULT));
            }
            JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("detect_flags");
            if (jSONArrayOptJSONArray2 != null && jSONArrayOptJSONArray2.length() == 4) {
                boolean zOptBoolean = jSONArrayOptJSONArray2.optBoolean(0, true);
                boolean zOptBoolean2 = jSONArrayOptJSONArray2.optBoolean(1, false);
                boolean zOptBoolean3 = jSONArrayOptJSONArray2.optBoolean(2, false);
                boolean zOptBoolean4 = jSONArrayOptJSONArray2.optBoolean(3, false);
                if (!zOptBoolean && !zOptBoolean2 && !zOptBoolean3 && !zOptBoolean4) {
                    zOptBoolean = true;
                }
                editorEdit.putBoolean(KEY_DETECT_TIMER_ON, zOptBoolean).putBoolean(KEY_DETECT_NETWORK_ON, zOptBoolean2).putBoolean(KEY_DETECT_TRAFFIC_ON, zOptBoolean3).putBoolean(KEY_DETECT_VPN_ON, zOptBoolean4);
            }
            String str7 = str3;
            if (jSONObject.has(str7)) {
                z = false;
                editorEdit.putBoolean(str7, jSONObject.optBoolean(str7, false));
            }
            editorEdit.apply();
            String str8 = str2;
            if (jSONObject.has(str8)) {
                setThemeMode(context, jSONObject.optInt(str8, 2));
            }
            return true;
        } catch (Throwable unused3) {
            return false;
        }
    }
}
