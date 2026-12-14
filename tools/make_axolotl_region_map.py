"""Make the axolotl region map.

Usage: python3 tools/make_axolotl_region_map.py (from the root of the
repository)

The axolotl textures (textures/entity/axolotl/axolotl_*.png) are 64x64, with
one layout. The babies use their own model and textures. This map is for
the adult. The parts, from AdultAxolotlModel:
- body: 8x4x10 at uv (0, 11), and the fin on the back, a plane of 0x5x9 at
  uv (2, 17). The body does not turn: its top face is the back, and its
  bottom face is the belly.
- head, a child of the body: 8x5x5 at uv (0, 1). The eyes are at the front
  corners of the head, in row 2.
- the gills, children of the head: the top gills, a plane of 8x3x0 at
  uv (3, 37), and the side gills, planes of 3x7x0 at uv (0, 40) and
  (11, 40).
- the legs, planes of 3x5x0, all at uv (2, 13).
- the tail, a plane of 0x5x12 at uv (2, 19).

The design uses the regions head, gills, body, legs, and tail. The map uses
these region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head.
  arms (4): the gills.
- torso (3): the body and the fin. pelvis (11): the tail.
- legs (6): the legs.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/axolotl.png"

PELVIS = 11
SKIN = 1

BODY = Box(0, 11, 8, 4, 10)
FIN = Box(2, 17, 0, 5, 9)
HEAD = Box(0, 1, 8, 5, 5)
GILLS = (Box(3, 37, 8, 3, 0), Box(0, 40, 3, 7, 0), Box(11, 40, 3, 7, 0))
LEG = Box(2, 13, 3, 5, 0)
TAIL = Box(2, 19, 0, 5, 12)

EYE_PIXELS = {(4, 8), (5, 8), (12, 8), (13, 8)}


def make():
    parts = [(BODY, lambda f, r: TORSO, SKIN),
             (FIN, lambda f, r: TORSO, SKIN),
             (TAIL, lambda f, r: PELVIS, SKIN),
             (LEG, lambda f, r: LEGS, SKIN),
             (HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN)]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in GILLS]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
