# -*- coding: utf-8 -*-
"""按参考样式重绘 TZ Switch 图标：
青绿对角渐变圆角方块 + 白色细圆环表盘（10:10）+ 12 点刻度。
4 倍超采样抗锯齿，不使用任何截图素材。
"""
import math
from PIL import Image, ImageDraw

BASE = '/sdcard/Ken/Ai/antigravity/时区快切/res'
SIZES = {
    'mipmap-mdpi': 48,
    'mipmap-hdpi': 72,
    'mipmap-xhdpi': 96,
    'mipmap-xxhdpi': 144,
    'mipmap-xxxhdpi': 192,
}
SS = 4
W = 192 * SS

DARK = (0x2A, 0x64, 0x70)   # 左上深青
LIGHT = (0x7F, 0xD9, 0xA4)  # 右下亮绿
WHITE = (250, 255, 252)


def lerp(a, b, t):
    return a + (b - a) * t


def build_master():
    img = Image.new('RGBA', (W, W), (0, 0, 0, 0))
    px = img.load()
    for y in range(W):
        for x in range(W):
            t = (x + y) / (2.0 * (W - 1))
            r = lerp(DARK[0], LIGHT[0], t)
            g = lerp(DARK[1], LIGHT[1], t)
            b = lerp(DARK[2], LIGHT[2], t)
            dx = (x - W / 2.0) / (W / 2.0)
            dy = (y - W / 2.0) / (W / 2.0)
            d2 = dx * dx + dy * dy
            boost = max(0.0, 1.0 - d2) * 0.10
            r += 255 * boost
            g += 255 * boost
            b += 255 * boost
            vig = 1.0 - 0.14 * max(0.0, (d2 - 0.55) / 0.9)
            px[x, y] = (
                max(0, min(255, int(r * vig))),
                max(0, min(255, int(g * vig))),
                max(0, min(255, int(b * vig))),
                255,
            )
    mask = Image.new('L', (W, W), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, W - 1, W - 1], radius=int(W * 0.235), fill=255)
    img.putalpha(mask)

    draw = ImageDraw.Draw(img)
    col = (WHITE[0], WHITE[1], WHITE[2], 255)
    cx = cy = W / 2.0

    ring_r = W * 0.228
    stroke = int(round(W * 0.052))
    draw.ellipse([cx - ring_r, cy - ring_r, cx + ring_r, cy + ring_r], outline=col, width=stroke)

    hw = int(round(W * 0.045))
    rr = hw / 2.0

    def hand(angle_deg, length):
        a = math.radians(angle_deg)
        x2 = cx + length * math.sin(a)
        y2 = cy - length * math.cos(a)
        draw.line([cx, cy, x2, y2], fill=col, width=hw)
        for (ox, oy) in ((cx, cy), (x2, y2)):
            draw.ellipse([ox - rr, oy - rr, ox + rr, oy + rr], fill=col)

    hand(300.0, W * 0.130)  # 时针 → 10 点
    hand(60.0, W * 0.165)   # 分针 → 2 点

    tw = int(round(W * 0.030))
    r_out = 0.206
    r_in = 0.132
    for deg in (0.0, 90.0, 180.0, 270.0):
        a = math.radians(deg)
        x1 = cx + W * r_out * math.sin(a)
        y1 = cy - W * r_out * math.cos(a)
        x2 = cx + W * r_in * math.sin(a)
        y2 = cy - W * r_in * math.cos(a)
        draw.line([x1, y1, x2, y2], fill=col, width=tw)
        for (ox, oy) in ((x1, y1), (x2, y2)):
            draw.ellipse([ox - tw / 2.0, oy - tw / 2.0, ox + tw / 2.0, oy + tw / 2.0], fill=col)
    return img


def main():
    master = build_master()
    for folder, size in SIZES.items():
        out = master.resize((size, size), Image.LANCZOS)
        path = '%s/%s/ic_launcher.png' % (BASE, folder)
        out.save(path, 'PNG', optimize=True)
        print('wrote %s (%dx%d)' % (path, size, size))


main()