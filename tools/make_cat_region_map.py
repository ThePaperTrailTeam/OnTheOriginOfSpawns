"""Make the cat region map. The ocelot uses it too.

Usage: python3 tools/make_cat_region_map.py (from the root of the repository)

The cat textures (textures/entity/cat/cat_*.png) and the ocelot texture
(ocelot.png) are 64x32, with one layout. AdultCatModel and AdultOcelotModel
use the mesh of AdultFelineModel. The kittens use their own models and
textures. This map is for the adult. The parts:
- head: the head, 5x4x5 at uv (0, 0), the nose, 3x2x2 at uv (0, 24), and the
  ears, 1x1x2 at uv (0, 10) and (6, 10).
- body: 4x16x6 at uv (20, 0). It turns by 90 degrees round x, so its back
  face is the back of the cat, its front face is the belly, its top face is
  the chest, and its bottom face is the rump.
- the tail, in two parts: 1x8x1 at uv (0, 15) and (4, 15).
- the hind legs, 2x6x2, both at uv (8, 13), and the front legs, 2x10x2, both
  at uv (40, 0).
The design asks for an ocelot map too. A gene visual has one region map, and
the ocelot has the layout of the cat, so this one map serves both.

The design uses the regions head, body, legs, and tail. The map uses these
region ids of the humanoid map:
- face (1): the front of the head, and the nose. scalp (2): the other faces
  of the head, and the ears.
- torso (3): the body. pelvis (11): the tail.
- arms (4) and hands (5): the front legs, and their paws, rows 7 to 9 and
  the bottom.
- legs (6) and feet (8): the hind legs, and their paws, rows 4 and 5 and the
  bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import ARMS, FACE, FEET, HANDS, LEGS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/cat.png"

PELVIS = 11
SKIN = 1

HEAD = Box(0, 0, 5, 4, 5)
NOSE = Box(0, 24, 3, 2, 2)
EARS = (Box(0, 10, 1, 1, 2), Box(6, 10, 1, 1, 2))
BODY = Box(20, 0, 4, 16, 6)
TAILS = (Box(0, 15, 1, 8, 1), Box(4, 15, 1, 8, 1))
HIND_LEG = Box(8, 13, 2, 6, 2)
FRONT_LEG = Box(40, 0, 2, 10, 2)

# The eyes: in row 1 of the face, columns 0 and 1, and 3 and 4.
EYE_PIXELS = {(5, 6), (6, 6), (8, 6), (9, 6)}


def paw(top, paw_region, from_row):
    def rule(face, row):
        if face == "bottom" or face != "top" and row >= from_row:
            return paw_region
        return top
    return rule


def make():
    parts = [(HEAD, lambda f, r: FACE if f == "front" else SCALP, SKIN),
             (NOSE, lambda f, r: FACE, SKIN),
             (BODY, lambda f, r: TORSO, SKIN),
             (HIND_LEG, paw(LEGS, FEET, 4), SKIN),
             (FRONT_LEG, paw(ARMS, HANDS, 7), SKIN)]
    parts += [(b, lambda f, r: SCALP, SKIN) for b in EARS]
    parts += [(b, lambda f, r: PELVIS, SKIN) for b in TAILS]
    return region_image(64, 32, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
