package com.tzswitch.zone;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.Thread;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public final class CrashLog {
    private static final String FILE = "crash.log";
    private static final String KEY_LAST = "last_at";
    private static final String KEY_SEEN = "seen_at";
    private static final int MAX = 3;
    private static final String PREF = "crash_pref";
    private static final String SEP = "===== ";
    private static boolean installed;

    private CrashLog() {
    }

    public static synchronized void install(Context context) {
        if (installed) {
            return;
        }
        installed = true;
        final Context applicationContext = context.getApplicationContext();
        final Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() { // from class: com.tzswitch.zone.CrashLog.1
            @Override // java.lang.Thread.UncaughtExceptionHandler
            public void uncaughtException(Thread thread, Throwable th) {
                try {
                    CrashLog.write(applicationContext, thread, th);
                } catch (Throwable unused) {
                }
                Thread.UncaughtExceptionHandler uncaughtExceptionHandler = defaultUncaughtExceptionHandler;
                if (uncaughtExceptionHandler != null) {
                    uncaughtExceptionHandler.uncaughtException(thread, th);
                }
            }
        });
    }

    private static File file(Context context) {
        return new File(context.getFilesDir(), FILE);
    }

    private static SharedPreferences pref(Context context) {
        return context.getSharedPreferences(PREF, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void write(Context context, Thread thread, Throwable th) {
        String str;
        try {
            str = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Throwable unused) {
            str = "?";
        }
        String str2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder sb = new StringBuilder(SEP);
        sb.append(str2);
        sb.append(" · v");
        sb.append(str);
        sb.append(" · Android ");
        sb.append(Build.VERSION.RELEASE);
        sb.append(" (API ");
        sb.append(Build.VERSION.SDK_INT);
        sb.append(") · ");
        sb.append(Build.MANUFACTURER);
        sb.append(' ');
        sb.append(Build.MODEL);
        sb.append(" · thread ");
        sb.append(thread != null ? thread.getName() : "?");
        sb.append('\n');
        sb.append(th == null ? "unknown" : th.toString());
        sb.append('\n');
        if (th != null) {
            StackTraceElement[] stackTrace = th.getStackTrace();
            for (int i = 0; i < stackTrace.length && i < 40; i++) {
                sb.append("    at ");
                sb.append(stackTrace[i]);
                sb.append('\n');
            }
            Throwable cause = th.getCause();
            for (int i2 = 0; cause != null && i2 < 3; i2++) {
                sb.append("Caused by: ");
                sb.append(cause);
                sb.append('\n');
                StackTraceElement[] stackTrace2 = cause.getStackTrace();
                for (int i3 = 0; i3 < stackTrace2.length && i3 < 12; i3++) {
                    sb.append("    at ");
                    sb.append(stackTrace2[i3]);
                    sb.append('\n');
                }
                cause = cause.getCause();
            }
        }
        String[] strArrSplit = (sb.toString() + read(context)).split("(?m)^===== ");
        StringBuilder sb2 = new StringBuilder();
        int i4 = 0;
        for (int i5 = 0; i5 < strArrSplit.length && i4 < 3; i5++) {
            if (strArrSplit[i5].trim().length() != 0) {
                sb2.append(SEP);
                sb2.append(strArrSplit[i5]);
                i4++;
            }
        }
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file(context));
            try {
                fileOutputStream.write(sb2.toString().getBytes("UTF-8"));
                fileOutputStream.close();
            } finally {
            }
        } catch (Throwable unused2) {
        }
        pref(context).edit().putLong(KEY_LAST, System.currentTimeMillis()).apply();
    }

    public static String read(Context context) {
        File file = file(context);
        if (!file.exists()) {
            return "";
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    byte[] bArr = new byte[4096];
                    while (true) {
                        int i = fileInputStream.read(bArr);
                        if (i > 0) {
                            byteArrayOutputStream.write(bArr, 0, i);
                        } else {
                            String string = byteArrayOutputStream.toString("UTF-8");
                            byteArrayOutputStream.close();
                            fileInputStream.close();
                            return string;
                        }
                    }
                } finally {
                }
            } finally {
            }
        } catch (Throwable unused) {
            return "";
        }
    }

    public static int count(Context context) {
        String str = read(context);
        int i = 0;
        if (str.length() == 0) {
            return 0;
        }
        int i2 = 0;
        while (true) {
            int iIndexOf = str.indexOf(SEP, i);
            if (iIndexOf < 0) {
                return i2;
            }
            i2++;
            i = iIndexOf + 6;
        }
    }

    public static String lastTime(Context context) {
        String strSubstring = read(context);
        if (strSubstring.length() == 0) {
            return "";
        }
        int iIndexOf = strSubstring.indexOf(10);
        if (iIndexOf >= 0) {
            strSubstring = strSubstring.substring(0, iIndexOf);
        }
        String strSubstring2 = strSubstring.substring(Math.min(6, strSubstring.length()));
        int iIndexOf2 = strSubstring2.indexOf(" ·");
        if (iIndexOf2 >= 0) {
            strSubstring2 = strSubstring2.substring(0, iIndexOf2);
        }
        return strSubstring2.length() > 16 ? strSubstring2.substring(5, 16) : strSubstring2;
    }

    public static void clear(Context context) {
        file(context).delete();
        markSeen(context);
    }

    public static boolean hasFresh(Context context) {
        SharedPreferences sharedPreferencesPref = pref(context);
        long j = sharedPreferencesPref.getLong(KEY_LAST, 0L);
        return j > sharedPreferencesPref.getLong(KEY_SEEN, 0L) && System.currentTimeMillis() - j < 259200000;
    }

    public static void markSeen(Context context) {
        pref(context).edit().putLong(KEY_SEEN, System.currentTimeMillis()).apply();
    }

    public static boolean canWrite(Context context) {
        File file = new File(context.getFilesDir(), ".diag_probe");
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            try {
                fileOutputStream.write(1);
                fileOutputStream.close();
                file.delete();
                return true;
            } finally {
            }
        } catch (Throwable unused) {
            file.delete();
            return false;
        }
    }
}
