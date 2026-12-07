# -*- coding: utf-8 -*-
"""通知栏大图标改为自绘主题色 logo（随主题色变化）
- 之前只改了 setSmallIcon 的着色，通知左侧那个彩色大图标仍走应用图标（旧缓存）
- 现在显式 setLargeIcon(buildLargeIcon())，用 Canvas 现画：主题色渐变圆角 + 白表盘 + 4 刻度
versionCode 172 / versionName 1.4.1
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
BAR = PROJ + '/src/com/tzswitch/zone/ZoneBarService.java'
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


src = load(BAR)

IMPORTS = '''import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
'''
src = rep(src, 'import android.graphics.drawable.Icon;', IMPORTS + 'import android.graphics.drawable.Icon;', 'imports')

METHODS = '''    private Bitmap buildLargeIcon() {
        int px = Math.round(getResources().getDisplayMetrics().density * 64.0f);
        Bitmap bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(1);
        int accent = TzStore.accentColor(this);
        float f = px;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0.0f, 0.0f, f, f, accent, blendColor(accent, -1, 0.55f), Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(0.0f, 0.0f, f, f), f * 0.235f, f * 0.235f, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(-327683);
        paint.setStrokeWidth(f * 0.052f);
        float c = f / 2.0f;
        canvas.drawCircle(c, c, f * 0.228f, paint);
        paint.setStrokeWidth(f * 0.045f);
        canvas.drawLine(c, c, c - (f * 0.113f), c - (f * 0.065f), paint);
        canvas.drawLine(c, c, c + (f * 0.143f), c - (f * 0.0825f), paint);
        paint.setStrokeWidth(f * 0.030f);
        canvas.drawLine(c, c - (f * 0.206f), c, c - (f * 0.132f), paint);
        canvas.drawLine(c + (f * 0.206f), c, c + (f * 0.132f), c, paint);
        canvas.drawLine(c, c + (f * 0.206f), c, c + (f * 0.132f), paint);
        canvas.drawLine(c - (f * 0.206f), c, c - (f * 0.132f), c, paint);
        return bitmap;
    }

    private static int blendColor(int i, int i2, float f) {
        int iR = (i >> 16) & 255;
        int iG = (i >> 8) & 255;
        int iB = i & 255;
        int iR2 = (i2 >> 16) & 255;
        int iG2 = (i2 >> 8) & 255;
        int iB2 = i2 & 255;
        return (-16777216) | (Math.round(iR + ((iR2 - iR) * f)) << 16) | (Math.round(iG + ((iG2 - iG) * f)) << 8) | Math.round(iB + ((iB2 - iB) * f));
    }

'''
src = rep(src, '    private Notification build() {', METHODS + '    private Notification build() {', 'buildLargeIcon methods')

src = rep(src, ".setColor(TzStore.accentColor(this))",
          ".setColor(TzStore.accentColor(this)).setLargeIcon(buildLargeIcon())",
          'setLargeIcon in notification')
save(BAR, src)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="171"', 'android:versionCode="172"', 'versionCode 172')
save(MANIFEST, man)
print('done')