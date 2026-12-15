"""Make the wandering trader region map.

Usage: python3 tools/make_wandering_trader_region_map.py (from the root of the repository)

The wandering trader texture (textures/entity/wandering_trader/
wandering_trader.png) is 64x64, with the layout of the villager
(make_villager_region_map.py gives the parts). Its arms are crossed, as the
arms of the villager. Its hood is the hat, and rows 0 to 3 of the front of
the head, which the hood covers.

The design uses the regions face, hands, robe, hood, and legs. The map uses
the ids of the villager map, and scalp (2) is the hood: the hat, the faces
of the head other than the front, and rows 0 to 3 of the front. The
material of the hood is cloth (2).
This script needs Pillow.
"""
import os

from make_villager_region_map import CLOTH, SCALP, make

OUT = "src/main/resources/assets/originofspawns/textures/region/wandering_trader.png"


def make_trader():
    im = make()
    for x in range(8, 16):
        for y in range(8, 12):
            im.putpixel((x, y), (SCALP, CLOTH, 0, 255))
    for y in range(64):
        for x in range(64):
            r, m, b, a = im.getpixel((x, y))
            if a and r == SCALP:
                im.putpixel((x, y), (SCALP, CLOTH, 0, 255))
    return im


if __name__ == "__main__":
    im = make_trader()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
