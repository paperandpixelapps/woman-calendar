#!/usr/bin/env python3
"""Generate launcher icons (pink flower) at all densities. Requires Pillow."""
import math
import os
from PIL import Image, ImageDraw

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
ROOT = os.path.join(os.path.dirname(__file__), "..", "res")

def draw_icon(size):
    scale = 4
    s = size * scale
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([0, 0, s - 1, s - 1], radius=s * 0.22, fill=(238, 140, 166, 255))
    cx = cy = s / 2
    petal_r = s * 0.20
    dist = s * 0.19
    for i in range(6):
        a = math.radians(i * 60 - 90)
        x, y = cx + dist * math.cos(a), cy + dist * math.sin(a)
        d.ellipse([x - petal_r, y - petal_r, x + petal_r, y + petal_r],
                  fill=(249, 227, 234, 255))
    r = s * 0.13
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(231, 84, 128, 255))
    return img.resize((size, size), Image.LANCZOS)

for density, size in SIZES.items():
    folder = os.path.join(ROOT, f"mipmap-{density}")
    os.makedirs(folder, exist_ok=True)
    draw_icon(size).save(os.path.join(folder, "ic_launcher.png"))
    print(f"mipmap-{density}/ic_launcher.png ({size}x{size})")
