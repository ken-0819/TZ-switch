# -*- coding: utf-8 -*-
"""刻度二次调整：4 向刻度向圆心拉长、变细，避免被圆环吞掉
比例：r_in 0.132 / r_out 0.186 / 线宽 0.030（与 make_icon.py 一致）
矢量 108 视口换算：r_in=14.26, r_out=20.09, stroke=3.24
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
        android:pathData="M54,33.91L54,39.74"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M74.09,54L68.26,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M54,74.09L54,68.26"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="round" />
    <path
        android:pathData="M33.91,54L39.74,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="round" />
</vector>
'''
save(FG_PATH, FG)
print('OK   foreground vector: 4 longer ticks')

src = load(MAIN)
OLD = '''            this.logoPaint.setStrokeWidth(w * 0.034f);
            canvas.drawLine(cx, cy - (h * 0.208f), cx, cy - (h * 0.172f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.208f), cy, cx + (w * 0.172f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.208f), cx, cy + (h * 0.172f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.208f), cy, cx - (w * 0.172f), cy, this.logoPaint);'''
NEW = '''            this.logoPaint.setStrokeWidth(w * 0.030f);
            canvas.drawLine(cx, cy - (h * 0.186f), cx, cy - (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.186f), cy, cx + (w * 0.132f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.186f), cx, cy + (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.186f), cy, cx - (w * 0.132f), cy, this.logoPaint);'''
src = rep(src, OLD, NEW, 'TzLogoView ticks retuned')
save(MAIN, src)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="168"', 'android:versionCode="169"', 'versionCode 169')
save(MANIFEST, man)
print('done')