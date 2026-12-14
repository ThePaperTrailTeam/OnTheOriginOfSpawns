"""Make the strider region map.

Usage: python3 tools/make_strider_region_map.py (from the root of the
repository)

The strider textures (textures/entity/strider/strider.png and
strider_cold.png) are 64x128, with one layout. The baby uses its own model
and texture. This map is for the adult. The parts, from AdultStriderModel:
- body: 16x14x16 at uv (0, 0). Its front is the face, with the eyes in
  row 9 and the mouth in rows 11 and 12.
- the bristles, children of the body: six planes of 12x0x16. The top ones
  are at uv (16, 33), the middle ones at (16, 49), and the low ones at
  (16, 65). The left and the right bristle of a pair share their pixels.
  Most of a plane is clear; the strands are a few lines on it.
- the legs, 4x16x4: right at uv (0, 32), left at (0, 55).

The design uses the regions body, bristles, and legs. The map uses these
region ids of the humanoid map:
- torso (3): the body. spine (10): the bristles.
- legs (6), lower legs (7), and feet (8): rows 0 to 7 of the legs and the
  top, rows 8 to 13, and the feet, rows 14 and 15 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/strider.png"

SPINE = 10
SKIN = 1

BODY = Box(0, 0, 16, 14, 16)
BRISTLES = (Box(16, 33, 12, 0, 16), Box(16, 49, 12, 0, 16), Box(16, 65, 12, 0, 16))
LEGS = (Box(0, 32, 4, 16, 4), Box(0, 55, 4, 16, 4))

EYE_PIXELS = {(17, 25), (18, 25), (29, 25), (30, 25)}


def make():
    parts = [(BODY, lambda f, r: TORSO, SKIN)]
    parts += [(b, lambda f, r: SPINE, SKIN) for b in BRISTLES]
    parts += [(b, leg_rule(16, hoof=2), SKIN) for b in LEGS]
    return region_image(64, 128, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
