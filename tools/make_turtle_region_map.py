"""Make the turtle region map.

Usage: python3 tools/make_turtle_region_map.py (from the root of the
repository)

The turtle texture (textures/entity/turtle/turtle.png) is 128x64. The baby
uses its own model and texture. This map is for the adult. The parts, from
AdultTurtleModel:
- head: 6x5x6 at uv (3, 0). The eyes are on its sides, in row 2.
- body: the shell, 19x20x6 at uv (7, 37), and the belly under it, 11x18x3 at
  uv (31, 1). The body turns by 90 degrees round x, so the back face of the
  shell is the top of the shell, the sides of the shell are its rim, and
  the front face of the belly is the plastron under the turtle. A turtle with
  eggs also has an egg belly, 9x18x1 at uv (70, 33).
- the hind flippers, 4x1x10: right at uv (1, 23), left at (1, 12).
- the front flippers, 13x1x5: right at uv (27, 30), left at (27, 24).
Each flipper has its own pixels.

The design uses the regions head, shell, body, and legs. The map uses these
region ids of the humanoid map:
- face (1): the front of the head. scalp (2): the other faces of the head.
- ribs (9): the shell. torso (3): the belly and the egg belly.
- arms (4): the front flippers. legs (6): the hind flippers.
The material is skin (1), bone (4) on the shell, and eyes (3) on the eyes.
Red is the region id. Green is the material id. Blue is 0. A pixel with
alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/turtle.png"

RIBS = 9
SKIN, BONE = 1, 4

HEAD = Box(3, 0, 6, 5, 6)
SHELL = Box(7, 37, 19, 20, 6)
BELLY = Box(31, 1, 11, 18, 3)
EGG_BELLY = Box(70, 33, 9, 18, 1)
HIND = (Box(1, 23, 4, 1, 10), Box(1, 12, 4, 1, 10))
FRONT = (Box(27, 30, 13, 1, 5), Box(27, 24, 13, 1, 5))

EYE_PIXELS = {(6, 8), (7, 8), (16, 8), (17, 8)}


def make():
    parts = [(HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN),
             (SHELL, lambda f, r: RIBS, BONE),
             (BELLY, lambda f, r: TORSO, SKIN),
             (EGG_BELLY, lambda f, r: TORSO, SKIN)]
    parts += [(b, lambda f, r: LEGS, SKIN) for b in HIND]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in FRONT]
    return region_image(128, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
