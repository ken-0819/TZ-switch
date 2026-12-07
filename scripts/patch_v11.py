# -*- coding: utf-8 -*-
"""通知全面对齐：
1) 去掉通知卡片右侧的小图标：新增 1x1 透明 PNG（ic_stat_none），setSmallIcon 用它
2) IpWatchService（按 IP 自动切换时区通知）同样补上主题色 setColor + setLargeIcon 自绘 logo
   （此前只有 ZoneBarService 改了 —— 这就是用户看到的“有地方没改”）
versionCode 173 / versionName 1.4.1
"""
import io
import sys

PROJ = '/sdcard/Ken/Ai/antigravity/时区快切'
BAR = PROJ + '/src/com/tzswitch/zone/ZoneBarService.java'
IPW = PROJ + '/src/com/tzswitch/zone/IpWatchService.java'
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


# 1x1 透明 PNG
from PIL import Image as _Img
_Img.new('RGBA', (1, 1), (0, 0, 0, 0)).save(PROJ + '/res/drawable-nodpi/ic_stat_none.png', 'PNG')
print('OK   1x1 transparent small icon')

# ---------- ZoneBarService：小图标透明 ----------
bar = load(BAR)
if 'setSmallIcon(R.drawable.ic_stat_tz)' in bar:
    bar = rep(bar, 'setSmallIcon(R.drawable.ic_stat_tz)', 'setSmallIcon(R.drawable.ic_stat_none)', 'ZoneBar transparent smallIcon')
else:
    print('OK   ZoneBar transparent smallIcon (already applied)')
save(BAR, bar)

# ---------- IpWatchService：补 imports / 大图标 / 主题色 / 透明小图标 ----------
ipw = load(IPW)
IMPORTS = '''import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
'''
if 'import android.graphics.Bitmap;' not in ipw:
    ipw = rep(ipw, 'import android.app.Service;', 'import android.app.Service;\n' + IMPORTS, 'IpWatch imports')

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
ipw = rep(ipw, '    private Notification notification(String str) {', METHODS + '    private Notification notification(String str) {', 'IpWatch buildLargeIcon methods', count=1)
ipw = rep(ipw, "builder.setSmallIcon(R.drawable.ic_stat_tz).setColor(-10556716)",
          "builder.setSmallIcon(R.drawable.ic_stat_none).setColor(TzStore.accentColor(this)).setLargeIcon(buildLargeIcon())",
          'IpWatch notification icon chain')
save(IPW, ipw)

man = load(MANIFEST)
man = rep(man, 'android:versionCode="172"', 'android:versionCode="173"', 'versionCode 173')
save(MANIFEST, man)
print('done')