# -*- coding: utf-8 -*-
"""1.4.1 图标改造：
1) 新增矢量自适应图标（青绿渐变底 + 白色表盘），替换原前景
2) PNG 已由 scripts/make_icon.py 生成
3) 新增 TzLogoView：应用内 logo，底色渐变跟随主题色
4) 设置页标题左侧挂上该 logo
5) 通知小图标着色改为主题色（TzStore.accentColor）
versionName 保持 1.4.1（不带 fix）
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
MAIN = PROJ + '/src/com/tzswitch/zone/MainActivity.java'
STORE = PROJ + '/src/com/tzswitch/zone/TzStore.java'
BAR = PROJ + '/src/com/tzswitch/zone/ZoneBarService.java'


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


# ---------- 资源 ----------
BG = '''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="#2A6470"
        android:centerColor="#4C9F8B"
        android:endColor="#7FD9A4"
        android:type="linear" />
</shape>
'''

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
        android:pathData="M54,31.5L54,36.0"
        android:strokeColor="#FAFFFD"
        android:strokeWidth="3.7"
        android:strokeLineCap="round" />
</vector>
'''

ADAPTIVE = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
'''

save(PROJ + '/res/drawable/ic_launcher_background.xml', BG)
save(PROJ + '/res/drawable/ic_launcher_foreground.xml', FG)
save(PROJ + '/res/mipmap-anydpi-v26/ic_launcher.xml', ADAPTIVE)
print('OK   adaptive icon xml written')

# ---------- TzLogoView ----------
src = load(MAIN)
LOGO = '''    private class TzLogoView extends View {
        private final Paint logoPaint = new Paint(1);
        private final RectF logoRect = new RectF();

        TzLogoView(Context context) {
            super(context);
            setClickable(false);
            setFocusable(false);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0.0f || h <= 0.0f) {
                return;
            }
            float fRadius = Math.min(w, h) * 0.235f;
            this.logoPaint.setStyle(Paint.Style.FILL);
            this.logoPaint.setShader(new LinearGradient(0.0f, 0.0f, w, h, MainActivity.this.C_ACCENT, MainActivity.this.blend(MainActivity.this.C_ACCENT, -1, 0.55f), Shader.TileMode.CLAMP));
            this.logoRect.set(0.0f, 0.0f, w, h);
            canvas.drawRoundRect(this.logoRect, fRadius, fRadius, this.logoPaint);
            this.logoPaint.setShader(null);
            this.logoPaint.setStyle(Paint.Style.STROKE);
            this.logoPaint.setStrokeCap(Paint.Cap.ROUND);
            this.logoPaint.setColor(-327683);
            this.logoPaint.setStrokeWidth(w * 0.052f);
            float cx = w / 2.0f;
            float cy = h / 2.0f;
            canvas.drawCircle(cx, cy, Math.min(w, h) * 0.228f, this.logoPaint);
            this.logoPaint.setStrokeWidth(w * 0.045f);
            canvas.drawLine(cx, cy, cx - (w * 0.113f), cy - (h * 0.065f), this.logoPaint);
            canvas.drawLine(cx, cy, cx + (w * 0.143f), cy - (h * 0.0825f), this.logoPaint);
            this.logoPaint.setStrokeWidth(w * 0.034f);
            canvas.drawLine(cx, cy - (h * 0.208f), cx, cy - (h * 0.172f), this.logoPaint);
        }
    }

'''
src = rep(src, '    private class LiquidNavIndicator extends View {',
          LOGO + '    private class LiquidNavIndicator extends View {',
          'TzLogoView inner class')

OLD_TITLE = '''        TextView textViewLabel = label("设置", 23, this.C_TEXT, true);
        textViewLabel.setLetterSpacing(0.02f);
        linearLayout.addView(textViewLabel);
        TextView textViewLabel2 = label("PREFERENCES · v1.4.1", 9, this.C_SUB, false);
        textViewLabel2.setLetterSpacing(0.13f);
        linearLayout.addView(textViewLabel2, margin(0, dp(3), 0, dp(18)));'''

NEW_TITLE = '''        LinearLayout linearLayoutTitleRow = new LinearLayout(this);
        linearLayoutTitleRow.setOrientation(0);
        linearLayoutTitleRow.setGravity(16);
        TzLogoView tzLogoView = new TzLogoView(this);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        logoLp.rightMargin = dp(11);
        linearLayoutTitleRow.addView(tzLogoView, logoLp);
        LinearLayout linearLayoutTitleTexts = new LinearLayout(this);
        linearLayoutTitleTexts.setOrientation(1);
        TextView textViewLabel = label("设置", 23, this.C_TEXT, true);
        textViewLabel.setLetterSpacing(0.02f);
        linearLayoutTitleTexts.addView(textViewLabel);
        TextView textViewLabel2 = label("PREFERENCES · v1.4.1", 9, this.C_SUB, false);
        textViewLabel2.setLetterSpacing(0.13f);
        linearLayoutTitleTexts.addView(textViewLabel2, margin(0, dp(3), 0, 0));
        linearLayoutTitleRow.addView(linearLayoutTitleTexts, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(linearLayoutTitleRow, margin(0, 0, 0, dp(18)));'''

src = rep(src, OLD_TITLE, NEW_TITLE, 'settings title row + logo')
save(MAIN, src)

# ---------- TzStore.accentColor ----------
store = load(STORE)
ACC = '''    public static int accentColor(Context context) {
        boolean z = isDark(context);
        int i = z ? accentDark(context) : accentLight(context);
        int iCustom = z ? customDark(context) : customLight(context);
        if (iCustom != 0) {
            return iCustom | (-16777216);
        }
        int[] iArr = z ? new int[]{-10556716, -10443270, -14494738, -5796870, -290244, -757066, -298619, -278748} : new int[]{-16411031, -14326805, -16215630, -8635667, -1419252, -2414729, -2024120, -2525434};
        if (i < 0 || i >= iArr.length) {
            i = z ? 0 : 1;
        }
        return iArr[i];
    }

'''
store = rep(store, '    public static int customDark(Context context) {',
            ACC + '    public static int customDark(Context context) {',
            'TzStore.accentColor()')
save(STORE, store)

# ---------- 通知着色 ----------
bar = load(BAR)
bar = rep(bar, '.setColor(-10556716)', '.setColor(TzStore.accentColor(this))', 'notification accent color')
save(BAR, bar)
print('done')