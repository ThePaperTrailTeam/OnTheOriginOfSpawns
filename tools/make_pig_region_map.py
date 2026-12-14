"""Make the pig region map.

Usage: python3 tools/make_pig_region_map.py (from the root of the repository)

The pig textures (textures/entity/pig/pig_temperate.png, pig_warm.png, and
pig_cold.png) are 64x64, with one layout. The piglets use their own models
and textures. This map is for the adult. The parts, from PigModel and
QuadrupedModel:
- head: the head, 8x8x8 at uv (0, 0), and the snout, 4x3x1 at uv (16, 16).
- body: 10x16x8 at uv (28, 8). It turns by 90 degrees round x, so its back
  face is the back of the pig, its front face is the belly, its top face is
  the chest, and its bottom face is the rump. ColdPigModel adds a coat over
  the body: the same box, larger, at uv (28, 32).
- the four legs, 4x6x4, all at uv (0, 16).

The design uses the regions head, body, and legs. The map uses these region
ids of the humanoid map:
- face (1): the front of the head, and the snout. scalp (2): the other
  faces of the head.
- torso (3): the body and the coat of the cold pig.
- legs (6), lower legs (7), and feet (8): rows 0 to 2 of the legs and the
  top, rows 3 and 4, and the hooves, row 5 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import FACE, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/pig.png"

SKIN = 1

HEAD = Box(0, 0, 8, 8, 8)
SNOUT = Box(16, 16, 4, 3, 1)
BODY = Box(28, 8, 10, 16, 8)
COAT = Box(28, 32, 10, 16, 8)
LEG = Box(0, 16, 4, 6, 4)

# The eyes: in row 3 of the face, columns 0 and 1, and 6 and 7.
EYE_PIXELS = {(8, 11), (9, 11), (14, 11), (15, 11)}


def make():
    head = lambda f, r: FACE if f == "front" else SCALP
    parts = [
        (HEAD, head, SKIN),
        (BODY, lambda f, r: TORSO, SKIN),
        (COAT, lambda f, r: TORSO, SKIN),
        (LEG, leg_rule(6), SKIN),
        (SNOUT, lambda f, r: FACE, SKIN),
    ]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
