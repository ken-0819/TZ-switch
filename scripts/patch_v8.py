# -*- coding: utf-8 -*-
"""刻度连到圆环：r_out 0.186 -> 0.206（顶进环内缘），r_in 保持 0.132
矢量 108 视口：r_out=22.25, r_in=14.26, stroke=3.24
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
        android:pathData="M54,31.75L54,39.74"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="butt" />
    <path
        android:pathData="M76.25,54L68.26,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="butt" />
    <path
        android:pathData="M54,76.25L54,68.26"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="butt" />
    <path
        android:pathData="M31.75,54L39.74,54"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.24"
        android:strokeLineCap="butt" />
</vector>
'''
save(FG_PATH, FG)
print('OK   foreground vector: ticks merged into ring')

src = load(MAIN)
OLD = '''            canvas.drawLine(cx, cy - (h * 0.186f), cx, cy - (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.186f), cy, cx + (w * 0.132f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.186f), cx, cy + (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.186f), cy, cx - (w * 0.132f), cy, this.logoPaint);'''
NEW = '''            canvas.drawLine(cx, cy - (h * 0.206f), cx, cy - (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx + (w * 0.206f), cy, cx + (w * 0.132f), cy, this.logoPaint);
            canvas.drawLine(cx, cy + (h * 0.206f), cx, cy + (h * 0.132f), this.logoPaint);
            canvas.drawLine(cx - (w * 0.206f), cy, cx - (w * 0.132f), cy, this.logoPaint);'''
src = rep(src, OLD, NEW, 'TzLogoView ticks touch ring')
save(MAIN, src)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="169"', 'android:versionCode="170"', 'versionCode 170')
save(MANIFEST, man)
print('done')