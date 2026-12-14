"""Make the fox region map.

Usage: python3 tools/make_fox_region_map.py (from the root of the repository)

The fox textures (textures/entity/fox/fox.png, fox_sleep.png, fox_snow.png,
and fox_snow_sleep.png) are 48x32, with one layout. The kits use their own
model and textures. This map is for the adult. The parts, from
AdultFoxModel:
- head: 8x6x6 at uv (1, 5). Its children: the ears, 2x2x1 at uv (8, 1) and
  (15, 1), and the nose, 4x2x3 at uv (6, 18). The eyes are on the front of
  the head, in row 3.
- body: 6x11x6 at uv (24, 15). It turns by 90 degrees round x, so its back
  face is the back of the fox, its front face is the belly, its top face is
  the chest, and its bottom face is the rump.
- the legs, 2x6x2: the right legs at uv (4, 24), the left legs at (13, 24).
- the tail: 4x9x5 at uv (30, 0).

The design uses the regions head, ears, body, legs, and tail. The map uses
these region ids of the humanoid map:
- face (1): the front of the head, and the nose. scalp (2): the other faces
  of the head. arms (4): the ears.
- torso (3): the body. pelvis (11): the tail.
- legs (6), lower legs (7), and feet (8): rows 0 and 1 of the legs and the
  top, rows 2 to 4, and the paws, row 5 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, FEET, LEGS, LOWER_LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/fox.png"

PELVIS = 11
SKIN = 1

HEAD = Box(1, 5, 8, 6, 6)
EARS = (Box(8, 1, 2, 2, 1), Box(15, 1, 2, 2, 1))
NOSE = Box(6, 18, 4, 2, 3)
BODY = Box(24, 15, 6, 11, 6)
LEGS_BOXES = (Box(4, 24, 2, 6, 2), Box(13, 24, 2, 6, 2))
TAIL = Box(30, 0, 4, 9, 5)

EYE_PIXELS = {(7, 14), (8, 14), (13, 14), (14, 14)}


def leg(face, row):
    if face == "bottom" or face != "top" and row == 5:
        return FEET
    if face == "top" or row <= 1:
        return LEGS
    return LOWER_LEGS


def make():
    parts = [(HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN),
             (NOSE, lambda f, r: FACE, SKIN),
             (BODY, lambda f, r: TORSO, SKIN),
             (TAIL, lambda f, r: PELVIS, SKIN)]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in EARS]
    parts += [(b, leg, SKIN) for b in LEGS_BOXES]
    return region_image(48, 32, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
