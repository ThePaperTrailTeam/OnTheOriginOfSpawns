"""Make the sheep region map.

Usage: python3 tools/make_sheep_region_map.py (from the root of the repository)

The sheep texture (textures/entity/sheep/sheep.png) and the wool texture
(sheep_wool.png) are 64x32, and their parts start at the same uv. So one map
serves the skin and the wool. A gene layer with the target "outer" goes on
the wool texture, and the other layers go on the skin. The lambs use their
own models and textures. This map is for the adult. The parts:
- SheepModel: the head, 6x6x8 at uv (0, 0), the body, 8x16x6 at uv (28, 8),
  and the four legs of QuadrupedModel, 4x12x4 at uv (0, 16). The body turns
  by 90 degrees round x, so its back face is the back of the sheep, its
  front face is the belly, its top face is the chest, and its bottom face
  is the rump.
- SheepFurModel, the wool: the head, 6x6x6 at uv (0, 0), the body, as the
  skin, and the legs, 4x6x4 at uv (0, 16).
The map gives each pixel of the skin parts its region. Then it gives the
pixels of the wool parts that the skin parts do not use their region.

The design uses the regions head, body, legs, and wool. The map uses these
region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head.
- torso (3): the body.
- legs (6), lower legs (7), and feet (8): rows 0 to 5 of the legs and the
  top, rows 6 to 10, and the hooves, row 11 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import FACE, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/sheep.png"

SKIN = 1

HEAD = Box(0, 0, 6, 6, 8)
BODY = Box(28, 8, 8, 16, 6)
LEG = Box(0, 16, 4, 12, 4)
WOOL_HEAD = Box(0, 0, 6, 6, 6)
WOOL_LEG = Box(0, 16, 4, 6, 4)

# The eyes: in row 2 of the face, columns 0 and 1, and 4 and 5.
EYE_PIXELS = {(8, 10), (9, 10), (12, 10), (13, 10)}


def make():
    head = lambda f, r: FACE if f == "front" else SCALP
    parts = [
        (WOOL_HEAD, lambda f, r: SCALP, SKIN),
        (WOOL_LEG, lambda f, r: LEGS, SKIN),
        (HEAD, head, SKIN),
        (BODY, lambda f, r: TORSO, SKIN),
        (LEG, leg_rule(12), SKIN),
    ]
    return region_image(64, 32, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
