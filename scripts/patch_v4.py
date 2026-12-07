# -*- coding: utf-8 -*-
"""fix5 / 1.4.1：自动适配不同机型的界面尺寸（用户不可见，无开关）
- 不动字体：label() 仍用 SP，完全跟随系统字体设置
- 只缩放布局：dp()/fdp() 多乘一个 uiScale
- uiScale = 屏幕短边dp / 400dp，clamp 到 0.88~1.22，接近 1 时不扰动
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


def rep(src, old, new, label, count=1):
    n = src.count(old)
    if n != count:
        print('FAIL %s: expected %d, found %d' % (label, count, n))
        sys.exit(2)
    print('OK   %s' % label)
    return src.replace(old, new)


src = load(MAIN)

# 1) 字段
src = rep(src, '    private View navBar;\n',
          '    private View navBar;\n    private float uiScale = 1.0f;\n',
          'uiScale field')

# 2) onCreate 里算一次
src = rep(src, '        this.activeCardZone = systemZone;\n        setContentView(buildRoot());',
          '        this.activeCardZone = systemZone;\n        this.uiScale = computeUiScale();\n        setContentView(buildRoot());',
          'compute uiScale in onCreate')

# 3) dp() 乘缩放
src = rep(src, '''    public int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }''',
          '''    public int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density * this.uiScale);
    }''',
          'dp() * uiScale')

# 4) 新增 computeUiScale()
src = rep(src, '    private float fs() {',
          '''    private float computeUiScale() {
        try {
            DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
            float fDensity = displayMetrics.density <= 0.0f ? 1.0f : displayMetrics.density;
            float fWidthDp = displayMetrics.widthPixels / fDensity;
            float fHeightDp = displayMetrics.heightPixels / fDensity;
            float fShortDp = Math.min(fWidthDp, fHeightDp);
            float f = fShortDp / 400.0f;
            if (f < 0.88f) {
                f = 0.88f;
            }
            if (f > 1.22f) {
                f = 1.22f;
            }
            if (Math.abs(f - 1.0f) < 0.04f) {
                f = 1.0f;
            }
            return f;
        } catch (Throwable unused) {
            return 1.0f;
        }
    }

    private float fs() {''',
          'computeUiScale()')

# 5) 版本号：CHANGELOG 顶部新增 1.4.1 条目，并把原首项钉回 1.4.0
src = rep(src, 'private static final String VERSION = "1.4.0";',
          'private static final String VERSION = "1.4.1";',
          'VERSION 1.4.1')
src = rep(src, 'CHANGELOG = {new String[]{VERSION, "动效与功能大升级',
          'CHANGELOG = {new String[]{VERSION, "自动适配不同机型的界面尺寸（按屏幕短边整体缩放布局，字号仍完全跟随系统设置，无设置开关）；修复「权限自检」闪退"}, new String[]{"1.4.0", "动效与功能大升级',
          'CHANGELOG entry')

# 6) 界面上的 v1.4.0 文案
n = src.count('v1.4.0')
src = src.replace('v1.4.0', 'v1.4.1')
print('OK   v1.4.0 -> v1.4.1 x%d' % n)
if n < 4:
    print('WARN: v1.4.0 occurrences looked low: %d' % n)

save(MAIN, src)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="166"', 'android:versionCode="167"', 'versionCode 167')
man = rep(man, 'android:versionName="1.4.0-fix4"', 'android:versionName="1.4.1"', 'versionName 1.4.1')
save(MANIFEST, man)
print('done')