# -*- coding: utf-8 -*-
"""fix3：删掉切换过程中那条黄色横幅「正在切换到 …」
系统常驻通知（ZoneBarService）内容不受影响；
成功 / 失败 / 外部修改 / 崩溃 之类的提示全部保留。
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
MAIN = PROJ + '/src/com/tzswitch/zone/MainActivity.java'
MANIFEST = PROJ + '/AndroidManifest.xml'


def load(p):
    return io.open(p, encoding='utf-8').read()


def save(p, s):
    io.open(p, 'w', encoding='utf-8', newline='\n').write(s)


src = load(MAIN)
old = '        showBanner(true, "正在切换到 " + TzCatalog.name(str) + " · " + str, this.C_WARN);\n'
if src.count(old) != 1:
    print('FAIL: banner line found %d time(s)' % src.count(old))
    sys.exit(2)
src = src.replace(old, '')
print('OK   removed in-progress yellow banner')
save(MAIN, src)

man = load(MANIFEST)
if man.count('android:versionCode="164"') != 1 or man.count('android:versionName="1.4.0-fix2"') != 1:
    print('FAIL: manifest version fields not as expected')
    sys.exit(2)
man = man.replace('android:versionCode="164"', 'android:versionCode="165"')
man = man.replace('android:versionName="1.4.0-fix2"', 'android:versionName="1.4.0-fix3"')
save(MANIFEST, man)
print('OK   version -> 165 / 1.4.0-fix3')
print('done')