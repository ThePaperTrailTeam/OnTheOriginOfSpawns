"""Make the frog region map.

Usage: python3 tools/make_frog_region_map.py (from the root of the repository)

The frog textures (textures/entity/frog/frog_temperate.png, frog_warm.png,
and frog_cold.png) are 48x48, with one layout. The tadpole has its own model
and texture. This map is for the frog. The parts, from FrogModel:
- body: the low half of the frog, 7x3x9 at uv (3, 1), with the inside of
  the low jaw, a plane at uv (23, 22). Its bottom face is the belly.
- head: the high half, 7x3x9 at uv (0, 13), with the inside of the high
  jaw, a plane at uv (23, 13). Its top face is the back of the frog.
- the eyes, 3x2x3 at uv (0, 0) and (0, 5), on the top of the head.
- the croaking body, the vocal sac, 7x2x3 at uv (26, 5). It shows only while
  the frog croaks.
- the tongue, a plane at uv (17, 13). The map does not use it.
- the arms, 2x3x3 at uv (0, 32) and (0, 38), and the hands, planes of 8x0x8
  at uv (18, 40) and (2, 40).
- the legs, 3x3x4 at uv (14, 25) and (0, 25), and the feet, planes of 8x0x8
  at uv (2, 32) and (18, 32).

The design uses the regions head, eyes, body, and legs. The map uses these
region ids of the humanoid map:
- scalp (2): the head. eye sockets (13): the eyes, with the material eyes.
- torso (3): the body and the vocal sac. The insides of the jaws are not in
  the map.
- arms (4): the arms, and hands (5): the hands.
- legs (6): the legs, and feet (8): the feet.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FEET, HANDS, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/frog.png"

EYE_SOCKETS = 13
SKIN, EYES = 1, 3

BODY = Box(3, 1, 7, 3, 9)
HEAD = Box(0, 13, 7, 3, 9)
EYE_BOXES = (Box(0, 0, 3, 2, 3), Box(0, 5, 3, 2, 3))
CROAK = Box(26, 5, 7, 2, 3)
ARMS_BOXES = (Box(0, 32, 2, 3, 3), Box(0, 38, 2, 3, 3))
HANDS_PLANES = (Box(18, 40, 8, 0, 8), Box(2, 40, 8, 0, 8))
LEGS_BOXES = (Box(14, 25, 3, 3, 4), Box(0, 25, 3, 3, 4))
FEET_PLANES = (Box(2, 32, 8, 0, 8), Box(18, 32, 8, 0, 8))


def make():
    parts = [(BODY, lambda f, r: TORSO, SKIN),
             (CROAK, lambda f, r: TORSO, SKIN),
             (HEAD, lambda f, r: SCALP, SKIN)]
    parts += [(b, lambda f, r: EYE_SOCKETS, EYES) for b in EYE_BOXES]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in ARMS_BOXES]
    parts += [(b, lambda f, r: HANDS, SKIN) for b in HANDS_PLANES]
    parts += [(b, lambda f, r: LEGS, SKIN) for b in LEGS_BOXES]
    parts += [(b, lambda f, r: FEET, SKIN) for b in FEET_PLANES]
    return region_image(48, 48, parts)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
