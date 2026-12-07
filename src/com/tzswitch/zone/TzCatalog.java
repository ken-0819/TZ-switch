package com.tzswitch.zone;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.TreeMap;

/* loaded from: classes.dex */
public final class TzCatalog {
    private static final String[][] COMMON = {new String[]{"Asia/Taipei", "台北"}, new String[]{"Asia/Tokyo", "东京"}, new String[]{"Asia/Seoul", "首尔"}, new String[]{"Asia/Shanghai", "上海"}, new String[]{"Asia/Hong_Kong", "香港"}, new String[]{"Asia/Macau", "澳门"}, new String[]{"Asia/Singapore", "新加坡"}, new String[]{"Asia/Bangkok", "曼谷"}, new String[]{"Asia/Kuala_Lumpur", "吉隆坡"}, new String[]{"Asia/Jakarta", "雅加达"}, new String[]{"Asia/Manila", "马尼拉"}, new String[]{"Asia/Ho_Chi_Minh", "胡志明市"}, new String[]{"Asia/Kolkata", "新德里"}, new String[]{"Asia/Kathmandu", "加德满都"}, new String[]{"Asia/Dubai", "迪拜"}, new String[]{"Asia/Riyadh", "利雅得"}, new String[]{"Australia/Sydney", "悉尼"}, new String[]{"Australia/Melbourne", "墨尔本"}, new String[]{"Australia/Perth", "珀斯"}, new String[]{"Pacific/Auckland", "奥克兰"}, new String[]{"Pacific/Honolulu", "檀香山"}, new String[]{"Europe/London", "伦敦"}, new String[]{"Europe/Paris", "巴黎"}, new String[]{"Europe/Berlin", "柏林"}, new String[]{"Europe/Madrid", "马德里"}, new String[]{"Europe/Rome", "罗马"}, new String[]{"Europe/Amsterdam", "阿姆斯特丹"}, new String[]{"Europe/Stockholm", "斯德哥尔摩"}, new String[]{"Europe/Zurich", "苏黎世"}, new String[]{"Europe/Vienna", "维也纳"}, new String[]{"Europe/Warsaw", "华沙"}, new String[]{"Europe/Athens", "雅典"}, new String[]{"Europe/Lisbon", "里斯本"}, new String[]{"Europe/Moscow", "莫斯科"}, new String[]{"Europe/Istanbul", "伊斯坦布尔"}, new String[]{"Atlantic/Reykjavik", "雷克雅未克"}, new String[]{"Africa/Cairo", "开罗"}, new String[]{"Africa/Johannesburg", "约翰内斯堡"}, new String[]{"Africa/Nairobi", "内罗毕"}, new String[]{"America/New_York", "纽约"}, new String[]{"America/Chicago", "芝加哥"}, new String[]{"America/Denver", "丹佛"}, new String[]{"America/Los_Angeles", "洛杉矶"}, new String[]{"America/Anchorage", "安克雷奇"}, new String[]{"America/Vancouver", "温哥华"}, new String[]{"America/Toronto", "多伦多"}, new String[]{"America/Mexico_City", "墨西哥城"}, new String[]{"America/Sao_Paulo", "圣保罗"}, new String[]{"America/Argentina/Buenos_Aires", "布宜诺斯艾利斯"}};
    private static final List<String> COMMON_IDS = new ArrayList();
    private static final Map<String, String> NAMES = new HashMap();

    static {
        int i = 0;
        while (true) {
            String[][] strArr = COMMON;
            if (i >= strArr.length) {
                break;
            }
            COMMON_IDS.add(strArr[i][0]);
            Map<String, String> map = NAMES;
            String[] strArr2 = strArr[i];
            map.put(strArr2[0], strArr2[1]);
            i++;
        }
    }

    private TzCatalog() {
    }

    public static List<String> common() {
        return COMMON_IDS;
    }

    public static String name(String str) {
        String str2 = NAMES.get(str);
        if (str2 != null) {
            return L10n.t(str2);
        }
        if (str == null || str.length() == 0) {
            return L10n.t("未知");
        }
        int iLastIndexOf = str.lastIndexOf(47);
        if (iLastIndexOf >= 0) {
            str = str.substring(iLastIndexOf + 1);
        }
        return str.replace('_', ' ');
    }

    public static String zhName(String str) {
        String str2 = NAMES.get(str);
        return str2 == null ? "" : str2;
    }

    public static int offsetMinutes(String str) {
        return offsetMinutes(str, System.currentTimeMillis());
    }

    public static int offsetMinutes(String str, long j) {
        try {
            return TimeZone.getTimeZone(str).getOffset(j) / 60000;
        } catch (Throwable unused) {
            return 0;
        }
    }

    public static String utcLabel(String str) {
        return utcLabel(offsetMinutes(str));
    }

    public static String utcLabel(int i) {
        int iAbs = Math.abs(i);
        return String.format(Locale.US, "UTC%s%02d:%02d", i < 0 ? "-" : "+", Integer.valueOf(iAbs / 60), Integer.valueOf(iAbs % 60));
    }

    public static String relativeOffsetLabel(String str, String str2, long j) {
        int iOffsetMinutes = offsetMinutes(str, j) - offsetMinutes(str2, j);
        if (iOffsetMinutes == 0) {
            return L10n.t("同时间");
        }
        String str3 = iOffsetMinutes > 0 ? "+" : "−";
        int iAbs = Math.abs(iOffsetMinutes);
        int i = iAbs % 60;
        if (i == 0) {
            return str3 + (iAbs / 60) + "h";
        }
        return String.format(Locale.US, "%s%d:%02d", str3, Integer.valueOf(iAbs / 60), Integer.valueOf(i));
    }

    public static String label(String str) {
        return name(str) + "  ·  " + str + "  " + utcLabel(str);
    }

    public static TreeMap<Integer, List<String>> cityGroups() {
        TreeMap<Integer, List<String>> treeMap = new TreeMap<>();
        for (String str : COMMON_IDS) {
            int iOffsetMinutes = offsetMinutes(str);
            List<String> arrayList = treeMap.get(Integer.valueOf(iOffsetMinutes));
            if (arrayList == null) {
                arrayList = new ArrayList<>();
                treeMap.put(Integer.valueOf(iOffsetMinutes), arrayList);
            }
            if (!arrayList.contains(str)) {
                arrayList.add(str);
            }
        }
        return treeMap;
    }

    public static TreeMap<Integer, List<String>> allCityGroups() {
        TreeMap<Integer, List<String>> treeMapCityGroups = cityGroups();
        String[] availableIDs = TimeZone.getAvailableIDs();
        Arrays.sort(availableIDs);
        for (String str : availableIDs) {
            if (!str.startsWith("SystemV") && !str.startsWith("Etc/") && str.length() > 3) {
                int iOffsetMinutes = offsetMinutes(str);
                List<String> arrayList = treeMapCityGroups.get(Integer.valueOf(iOffsetMinutes));
                if (arrayList == null) {
                    arrayList = new ArrayList<>();
                    treeMapCityGroups.put(Integer.valueOf(iOffsetMinutes), arrayList);
                }
                if (!arrayList.contains(str)) {
                    arrayList.add(str);
                }
            }
        }
        return treeMapCityGroups;
    }

    public static List<String> all() {
        ArrayList arrayList = new ArrayList();
        Iterator<Map.Entry<Integer, List<String>>> it = allCityGroups().entrySet().iterator();
        while (it.hasNext()) {
            arrayList.addAll(it.next().getValue());
        }
        return arrayList;
    }
}
