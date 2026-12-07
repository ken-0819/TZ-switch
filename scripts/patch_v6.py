# -*- coding: utf-8 -*-
"""图标刻度补齐：3 / 6 / 9 / 12 四个方位各一条短刻度
- PNG：由 scripts/make_icon.py 重新生成（已改为 4 向循环）
- 矢量 foreground：补 3、6、9 三条
- 应用内 TzLogoView：同步补 3 条
versionName 仍为 1.4.1（不带 fix），versionCode 168
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
MAIN = PROJ + '/src/com/tzswitch/zone/MainActivity.java'
MANIFEST = PROJ + '/AndroidManifest.xml'
FG_PATH = PROJ + '/res/drawable/ic_launcher_foreground.xml'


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


FG = '''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:pathData="M54,29.2 A24.8,24.8 0 1,1 53.99,29.2 Z"
        android:fillColor="#00000000"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="5.4"
        android:strokeLineCap="round" />
    <path
        android:pathData="M54,54L41.9,47.0"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="5.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="M54,54L70.0,44.75"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="5.0"
        android:strokeLineCap="round" />
    <path
        android:pathData="M54,31.54L54,35.42"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.7"
        android:strokeLineCap="round" />
    <path
        android:pathData="M76.46,54L72.58,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.7"
        android:strokeLineCap="round" />
    <path
        android:pathData="M54,76.46L54,72.58"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.7"
        android:strokeLineCap="round" />
    <path
        android:pathData="M31.54,54L35.42,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.7"
        android:strokeLineCap="round" />
</vector>
'''
save(FG_PATH, FG)
print('OK   foreground vector: 4 ticks')

src = load(MAIN)
OLD = '''            this.logoPaint.setStrokeWidth(w * 0.034f);
            canvas.drawLine(cx, cy - (h * 0.208f), cx, cy - (h * 0.172f), this.logoPaint);'''
NEW = '''            this.logoPaint.setStrokeWidth(w * 0.034f);
            canvas.drawLine(cx, cy - (h * 0.208f), cx, cy - (h * 0.172f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.208f), cy, cx + (w * 0.172f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.208f), cx, cy + (h * 0.172f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.208f), cy, cx - (w * 0.172f), cy, this.logoPaint);'''
src = rep(src, OLD, NEW, 'TzLogoView 4 ticks')
save(MAIN, src)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="167"', 'android:versionCode="168"', 'versionCode 168')
save(MANIFEST, man)
print('done')