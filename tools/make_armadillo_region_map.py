"""Make the armadillo region map.

Usage: python3 tools/make_armadillo_region_map.py (from the root of the
repository)

The armadillo texture (textures/entity/armadillo/armadillo.png) is 64x64.
The pup uses its own model and texture. This map is for the adult. The
parts, from AdultArmadilloModel:
- body: two boxes at the same place. The shell, 8x8x12 at uv (0, 20), with
  the bands on its top and its sides. The body under it, 8x8x12 at
  uv (0, 40). Its bottom face is the pale belly.
- the tail, 1x6x1 at uv (44, 53).
- the head, 3x5x2 at uv (43, 15), that turns down to the snout. The eyes are
  on its sides, in row 2.
- the ears, planes of 2x5x0 at uv (43, 10) and (47, 10).
- the legs, 2x3x2. Each leg has its own pixels: uv (51, 31), (42, 31),
  (51, 43), and (42, 43). The last two are the front legs.
- the rolled up ball, 10x10x10 at uv (0, 0). It shows only while the
  armadillo is rolled up.

The design uses the regions head, ears, shell, body, legs, and tail. The map
uses these region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head.
  arms (4): the ears.
- ribs (9): the shell and the ball, with the material bone (4).
- torso (3): the body under the shell. pelvis (11): the tail.
- legs (6) and feet (8): the legs, and the feet, row 2 and the bottom.
The material is skin (1), bone (4) on the shell, and eyes (3) on the eyes.
Red is the region id. Green is the material id. Blue is 0. A pixel with
alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, FEET, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/armadillo.png"

RIBS, PELVIS = 9, 11
SKIN, BONE = 1, 4

SHELL = Box(0, 20, 8, 8, 12)
BODY = Box(0, 40, 8, 8, 12)
BALL = Box(0, 0, 10, 10, 10)
TAIL = Box(44, 53, 1, 6, 1)
HEAD = Box(43, 15, 3, 5, 2)
EARS = (Box(43, 10, 2, 5, 0), Box(47, 10, 2, 5, 0))
LEGS_BOXES = (Box(51, 31, 2, 3, 2), Box(42, 31, 2, 3, 2), Box(51, 43, 2, 3, 2), Box(42, 43, 2, 3, 2))

EYE_PIXELS = {(44, 19), (48, 19)}


def leg(face, row):
    return FEET if face == "bottom" or face != "top" and row == 2 else LEGS


def make():
    parts = [(SHELL, lambda f, r: RIBS, BONE),
             (BALL, lambda f, r: RIBS, BONE),
             (BODY, lambda f, r: TORSO, SKIN),
             (TAIL, lambda f, r: PELVIS, SKIN),
             (HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN)]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in EARS]
    parts += [(b, leg, SKIN) for b in LEGS_BOXES]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
