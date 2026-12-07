# -*- coding: utf-8 -*-
"""tz-switch 1.4.0-fix2 UI 补丁
1) 底部悬浮导航：修正点击/拖动落点判断反了的问题（点右边反而回左边）
2) 内容可延伸进状态栏/导航栏区域，叠加上下渐变淡化遮罩（文字被"淡化盖住"，状态栏不隐藏）
3) 两个页面禁用 overScroll（fling 到顶时底部闪出的那条横线/拉伸边）
4) 底部导航提升为独立硬件层，避免快滑时与滚动内容同帧重绘产生一帧撕裂
"""
import io
import re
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
        print('FAIL %s: expected %d occurrence(s), found %d' % (label, count, n))
        sys.exit(2)
    print('OK   %s' % label)
    return src.replace(old, new)


SOFT_FADE = '''    private class SoftFadeView extends View {
        private final boolean fromTop;
        private final Paint fadePaint;
        private LinearGradient fadeShader;

        SoftFadeView(Context context, boolean z) {
            super(context);
            this.fromTop = z;
            this.fadePaint = new Paint(1);
            setClickable(false);
            setFocusable(false);
        }

        private void rebuildShader() {
            float height = getHeight();
            if (height <= 0.0f) {
                this.fadeShader = null;
                return;
            }
            int color = this.fromTop ? MainActivity.this.C_BG_TOP : MainActivity.this.C_BG_BOTTOM;
            int opaque = (color & 16777215) | (-16777216);
            int mid = this.fromTop ? ((color & 16777215) | (216 << 24)) : ((color & 16777215) | (64 << 24));
            int clear = color & 16777215;
            int[] colors = this.fromTop ? new int[]{opaque, mid, clear} : new int[]{clear, mid, opaque};
            float[] positions = this.fromTop ? new float[]{0.0f, 0.45f, 1.0f} : new float[]{0.0f, 0.55f, 1.0f};
            this.fadeShader = new LinearGradient(0.0f, 0.0f, 0.0f, height, colors, positions, Shader.TileMode.CLAMP);
        }

        void refresh() {
            rebuildShader();
            invalidate();
        }

        @Override // android.view.View
        protected void onSizeChanged(int i, int i2, int i3, int i4) {
            super.onSizeChanged(i, i2, i3, i4);
            rebuildShader();
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (this.fadeShader == null) {
                rebuildShader();
            }
            if (this.fadeShader != null) {
                this.fadePaint.setShader(this.fadeShader);
                canvas.drawRect(0.0f, 0.0f, getWidth(), getHeight(), this.fadePaint);
            }
        }
    }

'''

NEW_INSETS = '''    private void applyInsets() {
        View view = this.rootView;
        if (view == null) {
            return;
        }
        view.setPadding(0, 0, 0, 0);
        if (Build.VERSION.SDK_INT < 30) {
            applyEdgeInsets(dp(24), dp(16));
            return;
        }
        WindowInsets existing = getWindow().getDecorView().getRootWindowInsets();
        if (existing != null) {
            applyEdgeInsets(existing);
        }
        view.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view2, WindowInsets windowInsets) {
                view2.setPadding(0, 0, 0, 0);
                MainActivity.this.applyEdgeInsets(windowInsets);
                return windowInsets;
            }
        });
    }

    private void applyEdgeInsets(WindowInsets windowInsets) {
        if (windowInsets == null) {
            return;
        }
        Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        applyEdgeInsets(insets.top, insets.bottom);
    }

    private void applyEdgeInsets(int iTop, int iBottom) {
        View child;
        if (this.timeScroll != null && (child = this.timeScroll.getChildAt(0)) != null) {
            child.setPadding(dp(18), iTop + dp(16), dp(18), iBottom + dp(88));
        }
        if (this.settingsScroll != null && (child = this.settingsScroll.getChildAt(0)) != null) {
            child.setPadding(dp(18), iTop + dp(16), dp(18), iBottom + dp(88));
        }
        if (this.topFade != null) {
            ViewGroup.LayoutParams lp = this.topFade.getLayoutParams();
            if (lp != null && lp.height != iTop + dp(18)) {
                lp.height = iTop + dp(18);
                this.topFade.setLayoutParams(lp);
            }
            ((SoftFadeView) this.topFade).refresh();
        }
        if (this.bottomFade != null) {
            ViewGroup.LayoutParams lp2 = this.bottomFade.getLayoutParams();
            if (lp2 != null && lp2.height != iBottom + dp(112)) {
                lp2.height = iBottom + dp(112);
                this.bottomFade.setLayoutParams(lp2);
            }
            ((SoftFadeView) this.bottomFade).refresh();
        }
        if (this.navBar != null && (this.navBar.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            FrameLayout.LayoutParams lp3 = (FrameLayout.LayoutParams) this.navBar.getLayoutParams();
            if (lp3.bottomMargin != iBottom) {
                lp3.bottomMargin = iBottom;
                this.navBar.setLayoutParams(lp3);
            }
        }
    }
'''


def main():
    src = load(MAIN)
    before = src

    src = rep(src, 'import android.graphics.Insets;\n',
              'import android.graphics.Insets;\nimport android.graphics.LinearGradient;\nimport android.graphics.Shader;\n',
              'import LinearGradient/Shader')

    # 1) 字段
    src = rep(src, '    private LiquidNavIndicator navIndicator;\n',
              '    private LiquidNavIndicator navIndicator;\n    private View navBar;\n    private View topFade;\n    private View bottomFade;\n',
              'fields navBar/topFade/bottomFade')

    # 4) 底部导航独立图层 + 遮罩插入
    src = rep(src, '        this.pageHost.addView(buildBottomNav(), layoutParams);',
              '''        this.topFade = new SoftFadeView(this, true);
        FrameLayout.LayoutParams topFadeLp = new FrameLayout.LayoutParams(-1, dp(48));
        topFadeLp.gravity = 48;
        this.pageHost.addView(this.topFade, topFadeLp);
        this.bottomFade = new SoftFadeView(this, false);
        FrameLayout.LayoutParams bottomFadeLp = new FrameLayout.LayoutParams(-1, dp(140));
        bottomFadeLp.gravity = 80;
        this.pageHost.addView(this.bottomFade, bottomFadeLp);
        this.navBar = buildBottomNav();
        this.navBar.setLayerType(2, null);
        this.pageHost.addView(this.navBar, layoutParams);''',
              'buildRoot overlays + nav hardware layer')

    # 3) 时间页 ScrollView
    src = rep(src, '''        ScrollView scrollView = new ScrollView(this);
        this.scrollView = scrollView;
        scrollView.setFillViewport(true);''',
              '''        ScrollView scrollView = new ScrollView(this);
        this.scrollView = scrollView;
        scrollView.setOverScrollMode(2);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFillViewport(true);''',
              'time page overScroll off')

    # 3b) 设置页 ScrollView
    src = rep(src, '''        String str2;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);''',
              '''        String str2;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setOverScrollMode(2);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFillViewport(true);''',
              'settings page overScroll off')

    # 2) applyInsets 整体替换
    pat = re.compile(r'    private void applyInsets\(\) \{.*?\n    \}\n', re.S)
    found = pat.findall(src)
    if len(found) != 1:
        print('FAIL applyInsets: found %d block(s)' % len(found))
        sys.exit(2)
    src = pat.sub(lambda m: NEW_INSETS, src, count=1)
    print('OK   applyInsets rewritten')

    # 5) 点击/拖动落点方向修正
    pat2 = re.compile(r'int i2 = \(!this\.dragging \?[^\n]*\n')
    found2 = pat2.findall(src)
    if len(found2) != 1:
        print('FAIL nav tap direction: found %d' % len(found2))
        sys.exit(2)
    src = pat2.sub(lambda m: 'boolean toRight = this.dragging ? MainActivity.this.navIndicator.getTranslationX() > (width / 2.0f) : motionEvent.getX() > ((float) view.getWidth()) / 2.0f;\n                    int i2 = toRight ? 1 : 0;\n', src, count=1)
    print('OK   nav tap/drag direction fixed')

    # 6) SoftFadeView 内部类
    src = rep(src, '    private class LiquidNavIndicator extends View {',
              SOFT_FADE + '    private class LiquidNavIndicator extends View {',
              'SoftFadeView inner class')

    save(MAIN, src)
    print('MainActivity.java: %d -> %d bytes' % (len(before), len(src)))

    man = load(MANIFEST)
    man = rep(man, 'android:versionCode="163"', 'android:versionCode="164"', 'versionCode 164')
    man = rep(man, 'android:versionName="1.4.0-fix"', 'android:versionName="1.4.0-fix2"', 'versionName 1.4.0-fix2')
    save(MANIFEST, man)
    print('done')


main()
