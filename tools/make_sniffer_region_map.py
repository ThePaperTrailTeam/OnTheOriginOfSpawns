"""Make the sniffer region map.

Usage: python3 tools/make_sniffer_region_map.py (from the root of the
repository)

The sniffer texture (textures/entity/sniffer/sniffer.png) is 192x192. The
snifflet uses its own model and texture. This map is for the adult. The
parts, from SnifferModel:
- body: two boxes at the same place. The moss coat, 25x24x40 at uv (62, 0),
  is the green back. The red fur, 25x29x40 at uv (62, 68), hangs lower. A
  plane at uv (87, 68) closes the belly. The body does not turn: the top
  face is the back, and the bottom face is the belly.
- the six legs, 7x10x8. The right legs are at uv (32, 87), (32, 105), and
  (32, 123), and the left legs at (0, 87), (0, 105), and (0, 123), from the
  front to the back.
- head: 13x18x11 at uv (8, 15), with a plane at uv (8, 4). The eyes are on
  its sides, in row 5. Its children: the ears, 1x19x7 at uv (2, 0) and
  (48, 0), the nose, 13x2x9 at uv (10, 45), and the low beak, 13x12x9 at
  uv (10, 57).

The design uses the regions head, ears, body, and legs. The map uses these
region ids of the humanoid map:
- face (1): the nose and the low beak. scalp (2): the head. arms (4): the
  ears.
- torso (3): the red fur and the belly plane. spine (10): the moss coat.
- legs (6), lower legs (7), and feet (8): rows 0 to 4 of the legs and the
  top, rows 5 to 7, and the feet, rows 8 and 9 and the bottom.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import ARMS, FACE, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/sniffer.png"

SPINE = 10
SKIN = 1

MOSS = Box(62, 0, 25, 24, 40)
FUR = Box(62, 68, 25, 29, 40)
BELLY_PLANE = Box(87, 68, 25, 0, 40)
RIGHT_LEGS = (Box(32, 87, 7, 10, 8), Box(32, 105, 7, 10, 8), Box(32, 123, 7, 10, 8))
LEFT_LEGS = (Box(0, 87, 7, 10, 8), Box(0, 105, 7, 10, 8), Box(0, 123, 7, 10, 8))
HEAD = Box(8, 15, 13, 18, 11)
HEAD_PLANE = Box(8, 4, 13, 0, 11)
EARS = (Box(2, 0, 1, 19, 7), Box(48, 0, 1, 19, 7))
NOSE = Box(10, 45, 13, 2, 9)
BEAK = Box(10, 57, 13, 12, 9)

EYE_PIXELS = {(14, 31), (15, 31), (16, 31), (35, 31), (36, 31), (37, 31)}


def make():
    parts = [(FUR, lambda f, r: TORSO, SKIN),
             (BELLY_PLANE, lambda f, r: TORSO, SKIN),
             (MOSS, lambda f, r: SPINE, SKIN),
             (HEAD_PLANE, lambda f, r: SCALP, SKIN),
             (HEAD, lambda f, r: SCALP, SKIN),
             (NOSE, lambda f, r: FACE, SKIN),
             (BEAK, lambda f, r: FACE, SKIN)]
    parts += [(b, lambda f, r: ARMS, SKIN) for b in EARS]
    parts += [(b, leg_rule(10, hoof=2), SKIN) for b in RIGHT_LEGS + LEFT_LEGS]
    return region_image(192, 192, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
