# -*- coding: utf-8 -*-
"""fix4：把 jadx 没能反编译的 fillDiag() 桩换成真实实现
（依据 apktool smali 反汇编逐条还原，原方法 588 条指令）
修复「设置 → 权限自检」一点就闪退：
  UnsupportedOperationException: Method not decompiled: MainActivity.fillDiag
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
MAIN = PROJ + '/src/com/tzswitch/zone/MainActivity.java'
MANIFEST = PROJ + '/AndroidManifest.xml'

NEW = '''    public void fillDiag(LinearLayout linearLayout, TextView textView) {
        linearLayout.removeAllViews();
        boolean zShizukuRunning = TzBackend.shizukuRunning();
        boolean zShizukuGranted = zShizukuRunning && TzBackend.shizukuGranted();
        int iShizukuUid = zShizukuGranted ? TzBackend.shizukuUid() : -1;
        int iBackendMode = TzStore.backendMode(this);
        String systemZone = TzBackend.readSystemZone();
        boolean zZoneOk = systemZone != null && systemZone.length() > 0;
        boolean zNotifOk;
        if (Build.VERSION.SDK_INT >= 33) {
            zNotifOk = checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
        } else {
            zNotifOk = true;
        }
        boolean zBatteryOk = false;
        try {
            PowerManager powerManager = (PowerManager) getSystemService("power");
            if (powerManager != null) {
                zBatteryOk = powerManager.isIgnoringBatteryOptimizations(getPackageName());
            }
        } catch (Throwable unused) {
            zBatteryOk = false;
        }
        boolean zCrashOk = CrashLog.canWrite(this);
        boolean zRootOk = Boolean.TRUE.equals(this.rootReady);
        int iIssues;
        if (iBackendMode == 2) {
            iIssues = zRootOk ? 0 : 1;
        } else if (iBackendMode == 1) {
            iIssues = zShizukuRunning ? 0 : 1;
            if (!zShizukuGranted) {
                iIssues++;
            }
        } else if (iBackendMode == 3) {
            iIssues = !zShizukuGranted ? (zRootOk ? 0 : 1) : 0;
        } else {
            iIssues = 1;
        }
        if (!zZoneOk) {
            iIssues++;
        }
        if (!zNotifOk) {
            iIssues++;
        }
        if (!zBatteryOk) {
            iIssues++;
        }
        if (!zCrashOk) {
            iIssues++;
        }
        if (textView != null) {
            setTr(textView, iIssues == 0 ? "全部正常" : "有项目需要处理");
        }
        linearLayout.addView(diagRow("运行模式", backendDisplayName(), iBackendMode != 0, null, null));
        linearLayout.addView(divider());
        if (iBackendMode == 2 || iBackendMode == 3) {
            String strRoot;
            if (this.rootChecking) {
                strRoot = "检测中";
            } else if (this.rootReady == null) {
                strRoot = "待检测";
            } else if (zRootOk) {
                strRoot = "已授权 · uid 0";
            } else {
                strRoot = "未授权";
            }
            linearLayout.addView(diagRow("Root权限", strRoot, zRootOk, zRootOk ? null : "检测", zRootOk ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.checkRootAsync(true);
                }
            }));
            linearLayout.addView(divider());
        }
        if (iBackendMode == 1 || iBackendMode == 3) {
            linearLayout.addView(diagRow("Shizuku服务", zShizukuRunning ? "服务运行中" : "未运行", zShizukuRunning, zShizukuRunning ? null : "打开 Shizuku", zShizukuRunning ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.openShizukuApp();
                }
            }));
            linearLayout.addView(divider());
            linearLayout.addView(diagRow("Shizuku授权", zShizukuGranted ? ("已授权 · uid " + iShizukuUid) : "待授权", zShizukuGranted, zShizukuGranted ? null : "去授权", zShizukuGranted ? null : new Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this.requestShizukuPermission();
                }
            }));
            linearLayout.addView(divider());
            linearLayout.addView(diagRow("Shell身份", zShizukuGranted ? ("uid " + iShizukuUid + (iShizukuUid == 0 ? " · root" : " · shell")) : "--", zShizukuGranted, null, null));
            linearLayout.addView(divider());
        }
        linearLayout.addView(diagRow("时区读取", zZoneOk ? ("可读取当前时区 · " + systemZone) : "读取失败", zZoneOk, null, null));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("通知权限", zNotifOk ? "已授予" : "未授予", zNotifOk, zNotifOk ? null : "去开启", zNotifOk ? null : new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.askNotificationPermission();
            }
        }));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("电池优化白名单", zBatteryOk ? "已忽略" : "未加入", zBatteryOk, zBatteryOk ? null : "去开启", zBatteryOk ? null : new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.requestIgnoreBattery();
            }
        }));
        linearLayout.addView(divider());
        linearLayout.addView(diagRow("日志目录", zCrashOk ? "可写入" : "不可写", zCrashOk, null, null));
    }
'''


def load(p):
    return io.open(p, encoding='utf-8').read()


def save(p, s):
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)


src = load(MAIN)
head = '    public void fillDiag(android.widget.LinearLayout r20, android.widget.TextView r21) {'
tail = 'throw new UnsupportedOperationException("Method not decompiled: com.tzswitch.zone.MainActivity.fillDiag(android.widget.LinearLayout, android.widget.TextView):void");\n    }\n'
if src.count(head) != 1:
    print('FAIL: fillDiag head found %d' % src.count(head))
    sys.exit(2)
if src.count(tail) != 1:
    print('FAIL: fillDiag tail found %d' % src.count(tail))
    sys.exit(2)
start = src.index(head)
end = src.index(tail) + len(tail)
src = src[:start] + NEW + src[end:]
print('OK   fillDiag implemented (%d -> %d bytes)' % (len(load(MAIN)), len(src)))
save(MAIN, src)

man = load(MANIFEST)
if man.count('android:versionCode="165"') != 1 or man.count('android:versionName="1.4.0-fix3"') != 1:
    print('FAIL: manifest version fields not as expected')
    sys.exit(2)
man = man.replace('android:versionCode="165"', 'android:versionCode="166"')
man = man.replace('android:versionName="1.4.0-fix3"', 'android:versionName="1.4.0-fix4"')
save(MANIFEST, man)
print('OK   version -> 166 / 1.4.0-fix4')
print('done')