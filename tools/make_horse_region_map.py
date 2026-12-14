"""Make the horse region map. The donkey and the mule use it too.

Usage: python3 tools/make_horse_region_map.py (from the root of the repository)

The horse textures (textures/entity/horse/horse_*.png), the donkey texture
(donkey.png), and the mule texture (mule.png) are 64x64, with one layout.
HorseModel and DonkeyModel use the mesh of AbstractEquineModel. The foals
use their own models and textures. This map is for the adult. The parts:
- the body: 10x10x22 at uv (0, 32). It does not turn, so its top face is
  the back of the horse, its bottom face is the belly, its front face is
  the chest, and its back face is the rump. The tail, a child of the body:
  3x14x4 at uv (42, 36).
- head_parts, the neck: 4x12x7 at uv (0, 35). Its children: the head, 6x5x7
  at uv (0, 13), the mane, 2x16x2 at uv (56, 36), and the upper mouth (the
  muzzle), 4x5x5 at uv (0, 25).
- the ears. HorseModel: 2x3x1, both at uv (19, 16). DonkeyModel: long ears,
  2x7x1, both at uv (0, 12).
- the four legs: 4x11x4, all at uv (48, 21).
The chests of a donkey or a mule, at uv (26, 21), show only with a chest.
The map does not use them, so the marks stay off the chests.
The design asks for a donkey map too. A gene visual has one region map, and
the donkey parts use pixels that the horse parts do not use, so this one map
serves the three mobs.

The design uses the regions head, mane, body, legs, and tail. The map uses
these region ids of the humanoid map:
- face (1): the top of the head and the muzzle. scalp (2): the other faces
  of the head, and the ears.
- torso (3): the body and the neck. spine (10): the mane. pelvis (11): the
  tail.
- legs (6), lower legs (7), and feet (8): rows 0 to 4 of the legs and the
  top, rows 5 to 8, and the hooves, rows 9 and 10 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import FACE, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/horse.png"

SPINE, PELVIS = 10, 11
SKIN = 1

BODY = Box(0, 32, 10, 10, 22)
TAIL = Box(42, 36, 3, 14, 4)
NECK = Box(0, 35, 4, 12, 7)
HEAD = Box(0, 13, 6, 5, 7)
MANE = Box(56, 36, 2, 16, 2)
MUZZLE = Box(0, 25, 4, 5, 5)
EAR = Box(19, 16, 2, 3, 1)
DONKEY_EAR = Box(0, 12, 2, 7, 1)
LEG = Box(48, 21, 4, 11, 4)

# The eyes: on the sides of the head, in row 1.
EYE_PIXELS = {(3, 21), (4, 21), (15, 21), (16, 21)}


def make():
    parts = [
        (BODY, lambda f, r: TORSO, SKIN),
        (TAIL, lambda f, r: PELVIS, SKIN),
        (NECK, lambda f, r: TORSO, SKIN),
        (HEAD, lambda f, r: FACE if f == "top" else SCALP, SKIN),
        (MANE, lambda f, r: SPINE, SKIN),
        (MUZZLE, lambda f, r: FACE, SKIN),
        (EAR, lambda f, r: SCALP, SKIN),
        (DONKEY_EAR, lambda f, r: SCALP, SKIN),
        (LEG, leg_rule(11, hoof=2), SKIN),
    ]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
