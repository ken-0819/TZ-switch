# -*- coding: utf-8 -*-
"""桌面图标跟随主题色：
- 生成 8 套 adaptive icon（8 个主题色索引，底色=该色加深->亮化渐变）
- Manifest 增加 8 个 activity-alias（各自指向对应图标），移除 MainActivity 的 LAUNCHER 入口
- 代码在 applyPalette() 里按当前主题色启用对应 alias（自定义色取最接近的内置色）
versionName 保持 1.4.1，versionCode 171
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
MAIN = PROJ + '/src/com/tzswitch/zone/MainActivity.java'
STORE = PROJ + '/src/com/tzswitch/zone/TzStore.java'
MANIFEST = PROJ + '/AndroidManifest.xml'

LIGHT = [-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434]


def load(p):
    return io.open(p, encoding='utf-8').read()


def save(p, s):
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)


def rep(src, old, new, label, count=1):
    n = src.count(old)
    if n != count:
        print('FAIL %s: expected %d, found %d' % (label, count, n))
        sys.exit(2)
    print('OK   %s' % label)
    return src.replace(old, new)


def rgb(v):
    v &= 0xFFFFFF
    return (v >> 16) & 255, (v >> 8) & 255, v & 255


def hexc(t):
    return '#%02X%02X%02X' % t


# ---------- 资源：8 套底色 + 8 个 adaptive ----------
for i, c in enumerate(LIGHT):
    r, g, b = rgb(c)
    start = (int(r * 0.80), int(g * 0.80), int(b * 0.80))
    end = (int(r + (255 - r) * 0.42), int(g + (255 - g) * 0.42), int(b + (255 - b) * 0.42))
    bg = '''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="%s"
        android:endColor="%s"
        android:type="linear" />
</shape>
''' % (hexc(start), hexc(end))
    save('%s/res/drawable/ic_launcher_bg%d.xml' % (PROJ, i), bg)
    ai = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_bg%d" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
''' % i
    save('%s/res/mipmap-anydpi-v26/ic_launcher_t%d.xml' % (PROJ, i), ai)
print('OK   8 icon variants generated')

# ---------- 8 套 PNG 兜底（API 24-25 及不吃 adaptive 的 launcher） ----------
from PIL import Image as _Img, ImageDraw as _Draw
import math as _math


def _render(dark_rgb, light_rgb, size=192, ss=3):
    W = size * ss
    img = _Img.new('RGBA', (W, W), (0, 0, 0, 0))
    px = img.load()
    for y in range(W):
        for x in range(W):
            t = (x + y) / (2.0 * (W - 1))
            r = dark_rgb[0] + (light_rgb[0] - dark_rgb[0]) * t
            g = dark_rgb[1] + (light_rgb[1] - dark_rgb[1]) * t
            b = dark_rgb[2] + (light_rgb[2] - dark_rgb[2]) * t
            dx = (x - W / 2.0) / (W / 2.0)
            dy = (y - W / 2.0) / (W / 2.0)
            d2 = dx * dx + dy * dy
            boost = max(0.0, 1.0 - d2) * 0.10
            r += 255 * boost
            g += 255 * boost
            b += 255 * boost
            vig = 1.0 - 0.14 * max(0.0, (d2 - 0.55) / 0.9)
            px[x, y] = (max(0, min(255, int(r * vig))), max(0, min(255, int(g * vig))), max(0, min(255, int(b * vig))), 255)
    mask = _Img.new('L', (W, W), 0)
    _Draw.Draw(mask).rounded_rectangle([0, 0, W - 1, W - 1], radius=int(W * 0.235), fill=255)
    img.putalpha(mask)
    d = _Draw.Draw(img)
    col = (250, 255, 252, 255)
    cx = cy = W / 2.0
    ring_r = W * 0.228
    d.ellipse([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r], outline=col, width=int(round(W * 0.052)))
    hw = int(round(W * 0.045))
    rr = hw / 2.0

    def hand(deg, ln):
        a = _math.radians(deg)
        x2 = cx + ln * _math.sin(a)
        y2 = cy - ln * _math.cos(a)
        d.line([cx, cy, x2, y2], fill=col, width=hw)
        for (ox, oy) in ((cx, cy), (x2, y2)):
            d.ellipse([ox - rr, oy - rr, ox + rr, oy + rr], fill=col)

    hand(300.0, W * 0.130)
    hand(60.0, W * 0.165)
    tw = int(round(W * 0.030))
    for deg in (0.0, 90.0, 180.0, 270.0):
        a = _math.radians(deg)
        x1 = cx + W * 0.206 * _math.sin(a)
        y1 = cy - W * 0.206 * _math.cos(a)
        x2 = cx + W * 0.132 * _math.sin(a)
        y2 = cy - W * 0.132 * _math.cos(a)
        d.line([x1, y1, x2, y2], fill=col, width=tw)
        for (ox, oy) in ((x1, y1), (x2, y2)):
            d.ellipse([ox - tw / 2.0, oy - tw / 2.0, ox + tw / 2.0, oy + tw / 2.0], fill=col)
    return img.resize((size, size), _Img.LANCZOS)


for i, c in enumerate(LIGHT):
    r, g, b = rgb(c)
    dk = (int(r * 0.80), int(g * 0.80), int(b * 0.80))
    lt = (int(r + (255 - r) * 0.42), int(g + (255 - g) * 0.42), int(b + (255 - b) * 0.42))
    _render(dk, lt).save('%s/res/mipmap-xxxhdpi/ic_launcher_t%d.png' % (PROJ, i), 'PNG', optimize=True)
print('OK   8 PNG fallbacks generated')

# ---------- Manifest ----------
man = load(MANIFEST)
OLD_FILTER = '''            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
'''
man = rep(man, OLD_FILTER, '', 'remove MainActivity LAUNCHER filter')

aliases = []
for i in range(8):
    aliases.append('''        <activity-alias android:name="com.tzswitch.zone.LauncherAccent%d" android:targetActivity="com.tzswitch.zone.MainActivity" android:icon="@mipmap/ic_launcher_t%d" android:label="@string/app_name" android:enabled="%s">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity-alias>
''' % (i, i, 'true' if i == 0 else 'false'))
ALIAS_BLOCK = ''.join(aliases)

ANCHOR = '        <service android:name="com.tzswitch.zone.IpWatchService"'
man = rep(man, ANCHOR, ALIAS_BLOCK + ANCHOR, 'add 8 activity-alias')
man = rep(man, 'android:versionCode="170"', 'android:versionCode="171"', 'versionCode 171')
save(MANIFEST, man)

# ---------- TzStore ----------
store = load(STORE)
ACC = '''    public static int launcherIcon(Context context) {
        return sp(context).getInt("launcher_icon_idx", -1);
    }

    public static void setLauncherIcon(Context context, int i) {
        sp(context).edit().putInt("launcher_icon_idx", i).apply();
    }

'''
store = rep(store, '    public static int customDark(Context context) {',
            ACC + '    public static int customDark(Context context) {', 'TzStore launcher icon prefs')
save(STORE, store)

# ---------- MainActivity ----------
src = load(MAIN)
if 'import android.content.pm.PackageManager;' not in src:
    src = rep(src, 'import android.content.Intent;',
              'import android.content.Intent;\nimport android.content.pm.PackageManager;',
              'import PackageManager')

SYNC = '''    private int resolveLauncherAccentIndex() {
        boolean z = this.dark;
        int i = z ? TzStore.accentDark(this) : TzStore.accentLight(this);
        int iCustom = z ? TzStore.customDark(this) : TzStore.customLight(this);
        int[] iArr = {-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434};
        if (iCustom != 0) {
            int iBest = 0;
            long jMax = Long.MAX_VALUE;
            int iR = (iCustom >> 16) & 255;
            int iG = (iCustom >> 8) & 255;
            int iB = iCustom & 255;
            for (int k = 0; k < iArr.length; k++) {
                int iCr = (iArr[k] >> 16) & 255;
                int iCg = (iArr[k] >> 8) & 255;
                int iCb = iArr[k] & 255;
                long j = ((long) (iR - iCr)) * ((long) (iR - iCr)) + ((long) (iG - iCg)) * ((long) (iG - iCg)) + ((long) (iB - iCb)) * ((long) (iB - iCb));
                if (j < jMax) {
                    jMax = j;
                    iBest = k;
                }
            }
            return iBest;
        }
        if (i < 0 || i >= iArr.length) {
            i = z ? 0 : 1;
        }
        return i;
    }

    private void syncLauncherIcon(boolean z) {
        try {
            int i = resolveLauncherAccentIndex();
            if (!z && TzStore.launcherIcon(this) == i) {
                return;
            }
            PackageManager packageManager = getPackageManager();
            for (int k = 0; k < 8; k++) {
                ComponentName componentName = new ComponentName(this, getPackageName() + ".LauncherAccent" + k);
                packageManager.setComponentEnabledSetting(componentName, k == i ? 1 : 2, 1);
            }
            TzStore.setLauncherIcon(this, i);
        } catch (Throwable unused) {
        }
    }

'''
src = rep(src, '    private float computeUiScale() {', SYNC + '    private float computeUiScale() {', 'syncLauncherIcon methods')

OLD_CALL = '''        this.C_CARD_ACTIVE = blend(z2 ? this.C_CARD : -1, this.C_ACCENT, z2 ? 0.18f : 0.1f);
        applySystemBarIcons();'''
NEW_CALL = '''        this.C_CARD_ACTIVE = blend(z2 ? this.C_CARD : -1, this.C_ACCENT, z2 ? 0.18f : 0.1f);
        syncLauncherIcon(false);
        applySystemBarIcons();'''
src = rep(src, OLD_CALL, NEW_CALL, 'call syncLauncherIcon in applyPalette')
save(MAIN, src)
print('done')