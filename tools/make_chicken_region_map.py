"""Make the chicken region map.

Usage: python3 tools/make_chicken_region_map.py (from the root of the repository)

The chicken textures (textures/entity/chicken/chicken_temperate.png,
chicken_warm.png, and chicken_cold.png) are 64x32, with one layout. The
chicks use their own models and textures. This map is for the adult. The
parts, from AdultChickenModel and ColdChickenModel:
- head: 4x6x3 at uv (0, 0). Its children: the beak, 4x2x2 at uv (14, 0),
  and the red wattle, 2x2x2 at uv (14, 4). The cold chicken also has a hood
  of feathers on the head, 6x3x4 at uv (44, 0).
- body: 6x8x6 at uv (0, 9). It turns by 90 degrees round x, so its back face
  is the back of the chicken, its front face is the belly, its top face is
  the breast, and its bottom face is the tail end. The cold chicken also has
  a tail, a plane of 0x3x5 at uv (38, 9).
- the two wings, 1x4x6, both at uv (24, 13).
- the two legs, 3x5x3, both at uv (26, 0).

The design uses the regions head, beak, wattle, body, wings, and legs. The
map uses these region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head,
  and the hood of the cold chicken.
- hands (5): the beak, with the material bone (4). spine (10): the wattle.
- torso (3): the body and the tail. arms (4): the wings.
- legs (6), lower legs (7), and feet (8): row 0 of the legs and the top,
  rows 1 to 3, and the feet, row 4 and the bottom.
The material is skin (1), bone (4) on the beak, and eyes (3) on the eyes.
Red is the region id. Green is the material id. Blue is 0. A pixel with
alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, FEET, HANDS, LEGS, LOWER_LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/chicken.png"

SPINE = 10
SKIN, BONE = 1, 4

HEAD = Box(0, 0, 4, 6, 3)
BEAK = Box(14, 0, 4, 2, 2)
WATTLE = Box(14, 4, 2, 2, 2)
HOOD = Box(44, 0, 6, 3, 4)
BODY = Box(0, 9, 6, 8, 6)
TAIL = Box(38, 9, 0, 3, 5)
WING = Box(24, 13, 1, 4, 6)
LEG = Box(26, 0, 3, 5, 3)

# The eyes: in row 1 of the face, columns 0 and 3.
EYE_PIXELS = {(3, 4), (6, 4)}


def leg(face, row):
    if face == "bottom" or face != "top" and row == 4:
        return FEET
    if face == "top" or row == 0:
        return LEGS
    return LOWER_LEGS


def make():
    head = lambda f, r: FACE if f == "front" else SCALP
    parts = [
        (HEAD, head, SKIN),
        (HOOD, lambda f, r: SCALP, SKIN),
        (BEAK, lambda f, r: HANDS, BONE),
        (WATTLE, lambda f, r: SPINE, SKIN),
        (BODY, lambda f, r: TORSO, SKIN),
        (TAIL, lambda f, r: TORSO, SKIN),
        (WING, lambda f, r: ARMS, SKIN),
        (LEG, leg, SKIN),
    ]
    return region_image(64, 32, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
