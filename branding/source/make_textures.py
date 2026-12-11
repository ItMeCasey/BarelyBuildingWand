"""Generates 16x16 item textures for all 5 wands in shared/common/src/main/resources/assets/barelybuildingwand/textures/item/."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parents[2] / "shared/common/src/main/resources/assets/barelybuildingwand/textures/item"
OUT.mkdir(parents=True, exist_ok=True)


def make_wand(tip_hi, tip_mid, tip_lo, collar, wood_hi=(148, 104, 64), wood_lo=(92, 60, 34), is_swapper=False):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()

    # Diagonal wooden shaft from (2,13) to (9,6)
    for i in range(8):
        x, y = 2 + i, 13 - i
        px[x, y] = (*wood_hi, 255) if i % 2 == 0 else (*wood_lo, 255)
        if x + 1 < 16:
            px[x + 1, y] = (*wood_lo, 255)

    # Pommel at bottom-left
    px[2, 13] = (*collar, 255)
    px[1, 14] = (*collar, 255)
    px[1, 13] = (*tip_lo, 255)

    # Guard collar
    px[9, 6] = (*collar, 255)
    px[10, 5] = (*collar, 255)
    px[10, 7] = (*collar, 255)
    px[9, 5] = (*collar, 255)

    # Wand tip (4x4 rounded gem/cap at top-right)
    for dy in range(4):
        for dx in range(4):
            x, y = 10 + dx, 2 + dy
            if (dx == 0 and dy == 0) or (dx == 3 and dy == 3) or (dx == 0 and dy == 3) or (dx == 3 and dy == 0):
                continue
            if dx == 1 and dy == 1:
                px[x, y] = (*tip_hi, 255)
            elif dx + dy <= 2:
                px[x, y] = (*tip_mid, 255)
            else:
                px[x, y] = (*tip_lo, 255)

    if is_swapper:
        px[11, 3] = (170, 255, 240, 255)
        px[12, 4] = (245, 185, 66, 255)
        px[12, 2] = (160, 70, 210, 255)
        px[10, 4] = (160, 70, 210, 255)

    return im


wands = {
    "stone_building_wand": make_wand((200, 200, 200), (145, 145, 145), (90, 90, 90), (110, 110, 110)),
    "iron_building_wand": make_wand((250, 250, 255), (210, 215, 220), (140, 145, 155), (180, 185, 195)),
    "diamond_building_wand": make_wand((185, 255, 250), (75, 225, 215), (30, 150, 155), (225, 195, 80)),
    "netherite_building_wand": make_wand((130, 115, 125), (82, 70, 78), (48, 40, 45), (210, 165, 65), (75, 60, 65), (45, 35, 40)),
    "block_swapper_wand": make_wand((160, 245, 235), (60, 200, 190), (25, 130, 130), (245, 185, 66), is_swapper=True),
}

for name, im in wands.items():
    im.save(OUT / f"{name}.png")
    print("wrote", name + ".png")
