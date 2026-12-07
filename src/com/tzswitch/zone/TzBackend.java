package com.tzswitch.zone;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import moe.shizuku.server.IRemoteProcess;
import moe.shizuku.server.IShizukuService;
import rikka.shizuku.Shizuku;

/* loaded from: classes.dex */
public final class TzBackend {
    public static final int CODE_CMD_REJECTED = 3;
    public static final int CODE_NOT_GRANTED = 2;
    public static final int CODE_OK = 0;
    public static final int CODE_SHIZUKU_DOWN = 1;
    public static final int CODE_TIMEOUT = 4;
    public static final int CODE_UNKNOWN = 5;
    private static final ExecutorService EXEC = Executors.newCachedThreadPool();
    public static final int METHOD_DIRECT = 3;
    public static final int METHOD_NONE = 0;
    public static final int METHOD_ROOT = 2;
    public static final int METHOD_SHIZUKU = 1;
    private static volatile long ROOT_CHECKED_AT;
    private static volatile boolean ROOT_CHECKED_OK;

    private TzBackend() {
    }

    public static final class Result {
        public final int code;
        public final String detail;
        public final int method;
        public final boolean ok;

        Result(boolean z, int i, String str, int i2) {
            this.ok = z;
            this.method = i;
            this.detail = str == null ? "" : str;
            this.code = i2;
        }

        public String methodName() {
            int i = this.method;
            if (i == 1) {
                return "Shizuku";
            }
            if (i == 2) {
                return "Root";
            }
            if (i == 3) {
                return L10n.t("系统权限");
            }
            return L10n.t("无通道");
        }
    }

    private static final class RootExec {
        final int exit;
        final boolean ok;
        final String output;
        final boolean timeout;

        RootExec(boolean z, boolean z2, int i, String str) {
            this.ok = z;
            this.timeout = z2;
            this.exit = i;
            this.output = str == null ? "" : str;
        }
    }

    public static boolean rootAvailable() {
        if (System.currentTimeMillis() - ROOT_CHECKED_AT < 5000) {
            return ROOT_CHECKED_OK;
        }
        RootExec rootExecExecRoot = execRoot("id", 4000L);
        boolean z = rootExecExecRoot.exit == 0 && rootExecExecRoot.output.contains("uid=0");
        ROOT_CHECKED_AT = System.currentTimeMillis();
        ROOT_CHECKED_OK = z;
        return z;
    }

    private static RootExec execRoot(String str, long j) {
        boolean zWaitFor;
        Process processStart = null;
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("su", "-c", str);
            boolean z = true;
            processStart = processBuilder.redirectErrorStream(true).start();
            final Process procRef = processStart;
            final InputStream inputStream = processStart.getInputStream();
            ExecutorService executorService = EXEC;
            Future futureSubmit = executorService.submit(new Callable<String>() { // from class: com.tzswitch.zone.TzBackend.1
                @Override // java.util.concurrent.Callable
                public String call() {
                    return TzBackend.readAll(inputStream);
                }
            });
            if (Build.VERSION.SDK_INT >= 26) {
                zWaitFor = processStart.waitFor(j, TimeUnit.MILLISECONDS);
            } else {
                Future futureSubmit2 = executorService.submit(new Callable<Integer>() { // from class: com.tzswitch.zone.TzBackend.2
                    /* JADX WARN: Can't rename method to resolve collision */
                    @Override // java.util.concurrent.Callable
                    public Integer call() throws Exception {
                        return Integer.valueOf(procRef.waitFor());
                    }
                });
                try {
                    futureSubmit2.get(j, TimeUnit.MILLISECONDS);
                    zWaitFor = true;
                } catch (TimeoutException unused) {
                    futureSubmit2.cancel(true);
                    zWaitFor = false;
                }
            }
            if (!zWaitFor) {
                try {
                    processStart.destroy();
                } catch (Throwable unused2) {
                }
                futureSubmit.cancel(true);
                RootExec rootExec = new RootExec(false, true, -1, "timeout");
                if (processStart != null) {
                    try {
                        processStart.destroy();
                    } catch (Throwable unused3) {
                    }
                }
                return rootExec;
            }
            int iExitValue = processStart.exitValue();
            String str2 = "";
            try {
                str2 = (String) futureSubmit.get(800L, TimeUnit.MILLISECONDS);
            } catch (Throwable unused4) {
            }
            if (iExitValue != 0) {
                z = false;
            }
            RootExec rootExec2 = new RootExec(z, false, iExitValue, str2);
            if (processStart != null) {
                try {
                    processStart.destroy();
                } catch (Throwable unused5) {
                }
            }
            return rootExec2;
        } catch (Throwable th) {
            try {
                RootExec rootExec3 = new RootExec(false, false, -1, th.getMessage() == null ? th.getClass().getSimpleName() : th.getMessage());
                if (processStart != null) {
                    try {
                        processStart.destroy();
                    } catch (Throwable unused6) {
                    }
                }
                return rootExec3;
            } catch (Throwable th2) {
                if (processStart != null) {
                    try {
                        processStart.destroy();
                    } catch (Throwable unused7) {
                    }
                }
                throw th2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String readAll(InputStream inputStream) {
        if (inputStream == null) {
            return "";
        }
        try {
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                try {
                    byte[] bArr = new byte[512];
                    while (true) {
                        int i = inputStream.read(bArr);
                        if (i <= 0) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, 0, i);
                    }
                    String string = byteArrayOutputStream.toString("UTF-8");
                    byteArrayOutputStream.close();
                    try {
                        inputStream.close();
                    } catch (Throwable unused) {
                    }
                    return string;
                } finally {
                }
            } catch (Throwable unused2) {
                inputStream.close();
                return "";
            }
        } catch (Throwable unused3) {
            return "";
        }
    }

    private static String shellQuote(String str) {
        return "'" + str.replace("'", "'\\''") + "'";
    }

    public static boolean shizukuRunning() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean shizukuGranted() {
        try {
            return Shizuku.checkSelfPermission() == 0;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static int shizukuUid() {
        try {
            return Shizuku.getUid();
        } catch (Throwable unused) {
            return -1;
        }
    }

    private static boolean waitForShizuku(long j) {
        long jCurrentTimeMillis = System.currentTimeMillis() + j;
        while (System.currentTimeMillis() < jCurrentTimeMillis) {
            if (shizukuRunning()) {
                return true;
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException unused) {
            }
        }
        return shizukuRunning();
    }

    public static String readSystemZone() {
        String property = getProperty("persist.sys.timezone");
        if (property != null && property.length() > 0) {
            return property;
        }
        try {
            return TimeZone.getDefault().getID();
        } catch (Throwable unused) {
            return "";
        }
    }

    public static String getProperty(String str) {
        try {
            Object objInvoke = Class.forName("android.os.SystemProperties").getMethod("get", String.class).invoke(null, str);
            if (objInvoke instanceof String) {
                return (String) objInvoke;
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static Result setTimeZone(Context context, String str) {
        return setTimeZone(context, str, "手动");
    }

    public static Result setTimeZone(Context context, String str, String str2) {
        Result autoTimeZone;
        if (str == null || str.trim().length() == 0) {
            return new Result(false, 0, "时区 ID 为空", 5);
        }
        String strTrim = str.trim();
        String systemZone = readSystemZone();
        int iBackendMode = context == null ? 3 : TzStore.backendMode(context);
        if (iBackendMode == 2) {
            autoTimeZone = setViaRootOnly(strTrim);
        } else if (iBackendMode == 1) {
            autoTimeZone = setViaShizukuOnly(strTrim);
        } else {
            autoTimeZone = setAutoTimeZone(context, strTrim);
        }
        if (autoTimeZone.ok || strTrim.equals(readSystemZone())) {
            try {
                TimeZone.setDefault(TimeZone.getTimeZone(strTrim));
            } catch (Throwable unused) {
            }
            if (context != null) {
                TzStore.recordSwitch(context, systemZone, strTrim, str2);
                notifyCompanions(context);
            }
        }
        return autoTimeZone;
    }

    public static void notifyCompanions(Context context) {
        if (context == null) {
            return;
        }
        TzTileService.requestRefresh(context);
        if (ZoneBarService.running && TzStore.notifyBar(context) && !TzStore.ipAuto(context)) {
            try {
                Intent intent = new Intent(context, (Class<?>) ZoneBarService.class);
                intent.setAction("refresh");
                context.startService(intent);
            } catch (Throwable unused) {
            }
        }
    }

    private static Result setAutoTimeZone(Context context, String str) {
        int i;
        StringBuilder sb = new StringBuilder();
        if (!shizukuRunning()) {
            waitForShizuku(1800L);
        }
        if (shizukuRunning()) {
            if (shizukuGranted()) {
                try {
                    if (setViaShizukuTimed(str)) {
                        if (confirmZone(str)) {
                            return new Result(true, 1, "Shizuku / cmd alarm set-timezone", 0);
                        }
                        sb.append(L10n.t("Shizuku：命令成功但系统时区未变；"));
                    } else {
                        sb.append(L10n.t("Shizuku：命令返回 false；"));
                    }
                    i = 3;
                } catch (Throwable th) {
                    String simpleName = th.getMessage() == null ? th.getClass().getSimpleName() : th.getMessage();
                    String lowerCase = simpleName.toLowerCase(Locale.US);
                    i = (lowerCase.contains("timeout") || lowerCase.contains("timed out")) ? 4 : 3;
                    sb.append("Shizuku：");
                    sb.append(simpleName);
                    sb.append("；");
                }
            } else {
                sb.append(L10n.t("Shizuku：已运行但未授权；"));
                i = 2;
            }
        } else {
            sb.append(L10n.t("Shizuku：服务未运行；"));
            i = 1;
        }
        Result viaRootOnly = setViaRootOnly(str);
        if (viaRootOnly.ok) {
            return viaRootOnly;
        }
        sb.append(L10n.t(viaRootOnly.detail));
        sb.append("；");
        try {
            if (setDirect(context, str)) {
                if (confirmZone(str)) {
                    return new Result(true, 3, "AlarmManager.setTimeZone", 0);
                }
                sb.append(L10n.t("系统 API：调用成功但系统时区未变；"));
            } else {
                sb.append(L10n.t("系统 API：调用返回 false；"));
            }
        } catch (Throwable th2) {
            sb.append(L10n.t("系统 API："));
            sb.append(th2.getClass().getSimpleName());
            sb.append("；");
        }
        return new Result(false, 0, sb.toString(), i);
    }

    private static boolean confirmZone(String str) {
        for (int i = 0; i < 10; i++) {
            if (str.equals(readSystemZone())) {
                return true;
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException unused) {
            }
        }
        return str.equals(readSystemZone());
    }

    private static boolean setViaShizukuTimed(final String str) throws Exception {
        Future futureSubmit = EXEC.submit(new Callable<Boolean>() { // from class: com.tzswitch.zone.TzBackend.3
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // java.util.concurrent.Callable
            public Boolean call() throws Exception {
                return Boolean.valueOf(TzBackend.setViaShizuku(str));
            }
        });
        try {
            return ((Boolean) futureSubmit.get(6L, TimeUnit.SECONDS)).booleanValue();
        } catch (TimeoutException unused) {
            futureSubmit.cancel(true);
            throw new IllegalStateException("timeout");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean setViaShizuku(String str) throws Exception {
        String str2;
        IBinder binder = Shizuku.getBinder();
        if (binder == null) {
            throw new IllegalStateException(L10n.t("Shizuku binder 不可用"));
        }
        IShizukuService iShizukuServiceAsInterface = IShizukuService.Stub.asInterface(binder);
        if (iShizukuServiceAsInterface == null) {
            throw new IllegalStateException(L10n.t("Shizuku 服务不可用"));
        }
        String strShellQuote = shellQuote(str);
        IRemoteProcess iRemoteProcessNewProcess = iShizukuServiceAsInterface.newProcess(new String[]{"sh", "-c", "cmd alarm set-timezone " + strShellQuote + " || setprop persist.sys.timezone " + strShellQuote}, null, null);
        if (iRemoteProcessNewProcess == null) {
            throw new IllegalStateException(L10n.t("Shizuku 无法创建远程进程"));
        }
        StringBuilder sb = new StringBuilder();
        try {
            ParcelFileDescriptor inputStream = iRemoteProcessNewProcess.getInputStream();
            if (inputStream != null) {
                try {
                    FileInputStream fileInputStream = new FileInputStream(inputStream.getFileDescriptor());
                    try {
                        byte[] bArr = new byte[256];
                        while (true) {
                            int i = fileInputStream.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            sb.append(new String(bArr, 0, i, "UTF-8"));
                        }
                        fileInputStream.close();
                    } finally {
                    }
                } finally {
                    try {
                        inputStream.close();
                    } catch (Throwable unused) {
                    }
                }
            }
            int iWaitFor = iRemoteProcessNewProcess.waitFor();
            if (iWaitFor == 0) {
                try {
                    return true;
                } catch (Throwable unused2) {
                    return true;
                }
            }
            String strTrim = sb.toString().trim();
            StringBuilder sb2 = new StringBuilder();
            sb2.append("exit=");
            sb2.append(iWaitFor);
            if (strTrim.length() == 0) {
                str2 = "";
            } else {
                str2 = "; " + strTrim;
            }
            sb2.append(str2);
            throw new IllegalStateException(sb2.toString());
        } finally {
            try {
                iRemoteProcessNewProcess.destroy();
            } catch (Throwable unused3) {
            }
        }
    }

    private static Result setViaRootOnly(String str) {
        String str2;
        if (!rootAvailable()) {
            return new Result(false, 2, "root：su 不可用或未授权", 2);
        }
        String strShellQuote = shellQuote(str);
        RootExec rootExecExecRoot = execRoot("cmd alarm set-timezone " + strShellQuote + " >/dev/null 2>&1; setprop persist.sys.timezone " + strShellQuote, 8000L);
        if (rootExecExecRoot.timeout) {
            return new Result(false, 2, "root：命令超时，可能未在 root 管理器中允许本应用", 4);
        }
        if (!rootExecExecRoot.ok) {
            String strTrim = rootExecExecRoot.output.trim();
            StringBuilder sb = new StringBuilder();
            sb.append(L10n.t("root：命令失败 exit="));
            sb.append(rootExecExecRoot.exit);
            if (strTrim.length() == 0) {
                str2 = "";
            } else {
                str2 = "；" + strTrim;
            }
            sb.append(str2);
            return new Result(false, 2, sb.toString(), 3);
        }
        if (confirmZone(str)) {
            return new Result(true, 2, "root / cmd alarm + setprop", 0);
        }
        return new Result(false, 2, "root：命令成功但系统时区未变", 3);
    }

    private static Result setViaShizukuOnly(String str) {
        if (!shizukuRunning()) {
            waitForShizuku(2000L);
        }
        if (!shizukuRunning()) {
            return new Result(false, 1, "Shizuku：服务未运行", 1);
        }
        if (!shizukuGranted()) {
            return new Result(false, 1, "Shizuku：已运行但未授权", 2);
        }
        try {
            if (!setViaShizukuTimed(str)) {
                return new Result(false, 1, "Shizuku：命令返回 false", 3);
            }
            if (confirmZone(str)) {
                return new Result(true, 1, "Shizuku / cmd alarm set-timezone", 0);
            }
            return new Result(false, 1, "Shizuku：命令成功但系统时区未变", 3);
        } catch (Throwable th) {
            String simpleName = th.getMessage() == null ? th.getClass().getSimpleName() : th.getMessage();
            String lowerCase = simpleName.toLowerCase(Locale.US);
            return new Result(false, 1, "Shizuku：" + simpleName, (lowerCase.contains("timeout") || lowerCase.contains("timed out")) ? 4 : 3);
        }
    }

    private static boolean setDirect(Context context, String str) throws Exception {
        AlarmManager alarmManager;
        if (context == null || (alarmManager = (AlarmManager) context.getSystemService("alarm")) == null) {
            return false;
        }
        AlarmManager.class.getMethod("setTimeZone", String.class).invoke(alarmManager, str);
        return true;
    }
}
