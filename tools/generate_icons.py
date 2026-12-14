#!/usr/bin/env python3
"""Generate launcher icons (pink flower) at all densities.

Standard library only, so the app builds from a fresh clone on a machine
without Pillow (for example the F-Droid build server).
"""
import math
import os
import struct
import zlib

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
ROOT = os.path.join(os.path.dirname(__file__), "..", "res")

BG = (238, 140, 166, 255)
PETAL = (249, 227, 234, 255)
CENTER = (231, 84, 128, 255)
CLEAR = (0, 0, 0, 0)


def write_png(path, size, rows):
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in rows)

    def chunk(tag, data):
        c = struct.pack(">I", len(data)) + tag + data
        return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    with open(path, "wb") as f:
        f.write(png)


def draw_icon(size):
    # Supersample x3 for smooth edges, then average down.
    ss = 3
    s = size * ss
    radius = s * 0.22
    cx = cy = s / 2
    petal_r = s * 0.20
    dist = s * 0.19
    petals = []
    for i in range(6):
        a = math.radians(i * 60 - 90)
        petals.append((cx + dist * math.cos(a), cy + dist * math.sin(a)))
    center_r = s * 0.13

    def sample(x, y):
        # Rounded-square background
        dx = max(radius - x, x - (s - 1 - radius), 0)
        dy = max(radius - y, y - (s - 1 - radius), 0)
        if dx * dx + dy * dy > radius * radius:
            return CLEAR
        px = BG
        for (ex, ey) in petals:
            if (x - ex) ** 2 + (y - ey) ** 2 <= petal_r * petal_r:
                px = PETAL
                break
        if (x - cx) ** 2 + (y - cy) ** 2 <= center_r * center_r:
            px = CENTER
        return px

    rows = []
    for oy in range(size):
        row = []
        for ox in range(size):
            acc = [0, 0, 0, 0]
            for sy in range(ss):
                for sx in range(ss):
                    p = sample(ox * ss + sx + 0.5, oy * ss + sy + 0.5)
                    # Premultiply by alpha so transparent corners stay clean
                    a = p[3] / 255.0
                    acc[0] += p[0] * a
                    acc[1] += p[1] * a
                    acc[2] += p[2] * a
                    acc[3] += p[3]
            n = ss * ss
            alpha = acc[3] / n
            if alpha <= 0:
                row.append(CLEAR)
            else:
                a = alpha / 255.0
                row.append((round(acc[0] / n / a), round(acc[1] / n / a),
                            round(acc[2] / n / a), round(alpha)))
        rows.append(row)
    return rows


for density, size in SIZES.items():
    folder = os.path.join(ROOT, f"mipmap-{density}")
    os.makedirs(folder, exist_ok=True)
    write_png(os.path.join(folder, "ic_launcher.png"), size, draw_icon(size))
    print(f"mipmap-{density}/ic_launcher.png ({size}x{size})")
