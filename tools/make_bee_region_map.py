"""Make the bee region map.

Usage: python3 tools/make_bee_region_map.py (from the root of the repository)

The bee textures (textures/entity/bee/bee.png, bee_angry.png, bee_nectar.png,
and bee_angry_nectar.png) are 64x64, with one layout. BeeRenderer uses
AdultBeeModel for an adult. The baby uses BabyBeeModel and its own 32x32
textures, with another layout. This map is for the adult. AdultBeeModel has
these parts:
- the body, 7x7x10 at uv (0, 0). Its front face is the face, and its back
  face is the tail end.
- the stinger, a plane of 0x1x2 at uv (26, 7). Only its right face has
  pixels: (26, 9), the tip, and (27, 9), the base.
- the two antennae, 1x2x3 at uv (2, 0) and (2, 3). Only a few pixels of
  their side faces are drawn.
- the two wings, planes of 9x0x6, both at uv (0, 18). Only the outline of
  the wing on the top face has pixels. The left wing is mirrored.
- the three pairs of legs, planes of 7x2x0 at uv (26, 1), (26, 3), and
  (26, 5).
The eyes are at the two front corners of the body: columns 0 and 1, and 5
and 6, of rows 3 to 5 of the face, and the front column of rows 3 to 5 of
each side.

The design uses the regions head, body, wings, and legs. The map uses these
region ids of the humanoid map:
- face (1): the face. scalp (2): the antennae.
- torso (3): the top, the sides, and the bottom of the body. pelvis (11):
  the tail end and the stinger.
- arms (4): the wings. legs (6): the legs.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import ARMS, FACE, LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/bee.png"

PELVIS = 11
SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(x, y) for x in (9, 10, 11, 15, 16, 17) for y in (13, 14, 15)}


def body(face, row):
    if face == "front":
        return FACE
    if face == "back":
        return PELVIS
    return TORSO


# Each part: box UV origin, size, region rule.
PARTS = {
    "body": ((0, 0), (7, 7, 10), body),
    "stinger": ((26, 7), (0, 1, 2), lambda f, r: PELVIS),
    "left_antenna": ((2, 0), (1, 2, 3), lambda f, r: SCALP),
    "right_antenna": ((2, 3), (1, 2, 3), lambda f, r: SCALP),
    "wing": ((0, 18), (9, 0, 6), lambda f, r: ARMS),
    "front_legs": ((26, 1), (7, 2, 0), lambda f, r: LEGS),
    "middle_legs": ((26, 3), (7, 2, 0), lambda f, r: LEGS),
    "back_legs": ((26, 5), (7, 2, 0), lambda f, r: LEGS),
}


def make(material=MATERIAL, eyes=EYE_PIXELS):
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for name, ((u, v), (w, h, d), region) in PARTS.items():
        for x, y, face, row in box(u, v, w, h, d):
            m = EYES if (x, y) in eyes else material
            im.putpixel((x, y), (region(face, row), m, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
