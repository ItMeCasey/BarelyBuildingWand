"""Draws the Barely Building Wand icon as 32x32 pixel art
(diagonal Diamond Building Wand + Swapper spark in the ItMeCasey #181626 stepped-rounded frame).

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png and branding/icon/icon.svg.
"""
import math
from pathlib import Path
from PIL import Image

N = 32
OUT = Path(__file__).resolve().parent.parent / "icon"

BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


# Background tile with stepped rounded corners
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE

# Subtle wireframe block outline in background (bottom-right)
wire = (40, 68, 86)
for i in range(18, 27):
    put(i, 18, wire)
    put(i, 26, wire)
    put(18, i, wire)
    put(26, i, wire)

# Diagonal wooden wand shaft (bottom-left to top-right)
WOOD_HI = (152, 108, 68)
WOOD_MID = (120, 82, 48)
WOOD_LO = (82, 54, 30)
for i in range(13):
    x = 6 + i
    y = 25 - i
    put(x, y, WOOD_HI)
    put(x + 1, y, WOOD_MID)
    put(x, y + 1, WOOD_LO)

# Pommel at bottom-left
GOLD_HI = (255, 228, 115)
GOLD_LO = (186, 134, 34)
put(5, 26, GOLD_HI)
put(6, 26, GOLD_LO)
put(5, 27, GOLD_LO)

# Gold guard collar
put(18, 12, GOLD_HI)
put(19, 13, GOLD_HI)
put(17, 13, GOLD_LO)
put(19, 11, GOLD_LO)

# Glowing cyan diamond wand tip
CY_HI = (180, 246, 255)
CY_MID = (46, 196, 214)
CY_LO = (27, 127, 149)
for dy in range(6):
    for dx in range(6):
        x = 19 + dx
        y = 6 + dy
        if (dx == 0 and dy == 0) or (dx == 5 and dy == 5) or (dx == 0 and dy == 5) or (dx == 5 and dy == 0):
            continue
        if 1 <= dx <= 2 and 1 <= dy <= 2:
            put(x, y, CY_HI)
        elif dx + dy <= 5:
            put(x, y, CY_MID)
        else:
            put(x, y, CY_LO)

# Sparkle pixels around wand tip
for sx, sy in ((17, 7), (25, 13), (23, 4), (15, 10)):
    put(sx, sy, CY_HI)

# Corner highlight ticks
for x, y in ((3, 3), (4, 3), (3, 4), (28, 3), (27, 3), (28, 4), (3, 28), (4, 28), (3, 27)):
    put(x, y, CY_HI)

OUT.mkdir(parents=True, exist_ok=True)
base = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            base.putpixel((x, y), (*px[y][x], 255))

for size in (32, 128, 256, 512, 1024):
    resized = base.resize((size, size), Image.NEAREST)
    resized.save(OUT / f"icon_{size}.png")

rects = []
for y in range(N):
    for x in range(N):
        c = px[y][x]
        if c is not None:
            rects.append(f'<rect x="{x}" y="{y}" width="1" height="1" fill="rgb({c[0]},{c[1]},{c[2]})"/>')
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">\n' + "\n".join(rects) + "\n</svg>\n"
(OUT / "icon.svg").write_text(svg, encoding="utf-8")
print("Wrote branding/icon/*")
