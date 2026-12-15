"""Make the squid and the glow squid region maps.

Usage: python3 tools/make_squid_region_map.py (from the root of the repository)

The squid texture (textures/entity/squid/squid.png) and the glow squid
texture (glow_squid.png) are 64x32, with one layout, from SquidModel:
- body: 12x16x12 at uv (0, 0). Its front face has the eyes in rows 6 and 7,
  and its bottom face is the mouth, round which the arms grow.
- the eight arms: 2x18x2, all at uv (48, 0).
The two maps are the same. The design uses the regions body and arms. The
maps use these region ids of the humanoid map: torso (3) for the body, arms
(4) for the arms, and eye_sockets (13) for the eyes. The material is skin
(1), and eyes (3) on the eyes. Red is the region id. Green is the material
id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUTS = ["src/main/resources/assets/originofspawns/textures/region/squid.png",
        "src/main/resources/assets/originofspawns/textures/region/glow_squid.png"]
TORSO, ARMS, EYE_SOCKETS = 3, 4, 13
SKIN, EYES = 1, 3
# The eyes on the front of the body: rows 6 and 7, columns 2 and 3, and 8
# and 9.
EYE_PIXELS = {(x, y) for x in (14, 15, 20, 21) for y in (18, 19)}


def make():
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for (u, v), (w, h, d), region in (((0, 0), (12, 16, 12), TORSO), ((48, 0), (2, 18, 2), ARMS)):
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 64 and 0 <= y < 32:
                eye = (x, y) in EYE_PIXELS
                im.putpixel((x, y), (EYE_SOCKETS if eye else region, EYES if eye else SKIN, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    for out in OUTS:
        os.makedirs(os.path.dirname(out), exist_ok=True)
        im.save(out)
        print(out)
