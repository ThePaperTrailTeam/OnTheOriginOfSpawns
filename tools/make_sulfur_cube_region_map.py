"""Make the sulfur cube region map.

Usage: python3 tools/make_sulfur_cube_region_map.py (from the root of the
repository)

The sulfur cube has two textures of 128x128: sulfur_cube_outer.png for the
outer cube, and sulfur_cube_inner.png for the inner cube, which
SulfurCubeInnerLayer draws. Their parts do not use the same pixels, so one
map serves both. A gene layer with the target "inner" goes on the inner
texture, and the other layers go on the outer texture. The baby uses
SmallSulfurCubeModel and the small textures of 64x64. This map is for the
adult. The parts, from SulfurCubeModel:
- the outer cube, the shell: 18x18x18 at uv (0, 0). Its front is the face,
  with the eyes in columns 2 to 4 and 13 to 15 of rows 10 to 12, and the
  mouth in row 16. Most of the middle of each face is clear.
- the inner cube, the core: 16x16x16 at uv (0, 36), on the inner texture.
  The block that the cube holds draws inside it.

The design uses the regions face, shell, and core. The map uses these
region ids of the humanoid map:
- face (1): the front of the outer cube. torso (3): the other faces of the
  outer cube. ribs (9): the inner cube.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, region_image
from make_region_map import FACE, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/sulfur_cube.png"

RIBS = 9
SKIN = 1

OUTER = Box(0, 0, 18, 18, 18)
INNER = Box(0, 36, 16, 16, 16)

EYE_PIXELS = {(18 + c, 18 + r) for c in (2, 3, 4, 13, 14, 15) for r in (10, 11, 12)}


def make():
    parts = [(OUTER, lambda f, r: FACE if f == "front" else TORSO, SKIN),
             (INNER, lambda f, r: RIBS, SKIN)]
    return region_image(128, 128, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
