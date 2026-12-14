"""Make the rabbit region map.

Usage: python3 tools/make_rabbit_region_map.py (from the root of the repository)

The rabbit textures (textures/entity/rabbit/rabbit_*.png) are 64x64, with
one layout. Only the high 32 rows hold pixels. The kits use their own model
and textures. This map is for the adult. The parts, from AdultRabbitModel:
- the body: 8x6x10 at uv (0, 0). It turns a little down at the front. Its
  top face is the back, its bottom face is the belly, its front face is the
  chest, and its back face is the rump.
- the tail, a child of the body: 4x4x4 at uv (20, 16).
- the head, a child of the body: 5x5x5 at uv (0, 16). The eyes are on its
  front, in rows 1 and 2, columns 1 and 3.
- the ears, children of the head: 2x5x1 at uv (32, 0) and (26, 0).
- the front legs: 2x4x2 at uv (36, 18) and (44, 18).
- the hind feet: 2x1x6 at uv (20, 24) and (36, 24).
Each leg has its own pixels.

The design uses the regions head, ears, body, legs, and tail. The map uses
these region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head.
  arms (4): the ears.
- torso (3): the body. pelvis (11): the tail.
- hands (5): the front legs. feet (8): the hind feet.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, FEET, HANDS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/rabbit.png"

PELVIS = 11
SKIN = 1

BODY = Box(0, 0, 8, 6, 10)
TAIL = Box(20, 16, 4, 4, 4)
HEAD = Box(0, 16, 5, 5, 5)
EARS = (Box(32, 0, 2, 5, 1), Box(26, 0, 2, 5, 1))
FRONT_LEGS = (Box(36, 18, 2, 4, 2), Box(44, 18, 2, 4, 2))
FEET_BOXES = (Box(20, 24, 2, 1, 6), Box(36, 24, 2, 1, 6))

EYE_PIXELS = {(6, 22), (8, 22), (6, 23), (8, 23)}


def make():
    parts = [(BODY, lambda f, r: TORSO, SKIN),
             (TAIL, lambda f, r: PELVIS, SKIN),
             (HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN)]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in EARS]
    parts += [(b, lambda f, r: HANDS, SKIN) for b in FRONT_LEGS]
    parts += [(b, lambda f, r: FEET, SKIN) for b in FEET_BOXES]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
