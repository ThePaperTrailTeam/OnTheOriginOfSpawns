"""Make the polar bear region map.

Usage: python3 tools/make_polar_bear_region_map.py (from the root of the repository)

The polar bear texture (textures/entity/bear/polarbear.png) is 128x64.
PolarBearRenderer uses PolarBearModel for an adult. The cub uses
BabyPolarBearModel and its own 64x64 texture, polarbear_baby.png, with
another layout. This map is for the adult. PolarBearModel scales its mesh
by 1.2, which does not change the texture. It has these parts:
- head: the head, 7x7x7 at uv (0, 0), the mouth (the snout), 5x3x3 at
  uv (0, 44), and the two ears, 2x2x1 at uv (26, 0). The left ear is
  mirrored.
- body, which turns by 90 degrees round x: the back half, 14x14x11 at
  uv (0, 19), and the front half (the shoulders), 12x12x10 at uv (39, 0).
  The back face of each cube is the back of the bear, and its front face
  is the belly. Row 0 of the sides is at the front end. The top face of the
  front half is the chest, and the bottom face of the back half is the
  rump.
- the hind legs, 4x10x8 at uv (50, 22), and the front legs, 4x10x6 at
  uv (50, 40). The two legs of a pair use the same pixels.
The eyes are on the face, in row 3: x 8 and 12, at y 10.

The design uses the regions head, body, and legs. The map uses these region
ids of the humanoid map:
- face (1): the face of the head and the snout. scalp (2): the other faces
  of the head, and the ears.
- torso (3): the back half of the body. spine (10): the front half.
- legs (6), lower legs (7), and feet (8): rows 0 to 5 of the legs and the
  top, rows 6 to 8, and the paws, row 9 and the bottom.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import FACE, FEET, LEGS, LOWER_LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/polar_bear.png"

SPINE = 10
SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(8, 10), (12, 10)}


def leg(face, row):
    if face == "bottom" or face != "top" and row >= 9:
        return FEET
    if face == "top":
        return LEGS
    return LOWER_LEGS if row >= 6 else LEGS


# Each part: box UV origin, size, region rule.
PARTS = {
    "head": ((0, 0), (7, 7, 7), lambda f, r: FACE if f == "front" else SCALP),
    "mouth": ((0, 44), (5, 3, 3), lambda f, r: FACE),
    "ear": ((26, 0), (2, 2, 1), lambda f, r: SCALP),
    "body_back": ((0, 19), (14, 14, 11), lambda f, r: TORSO),
    "body_front": ((39, 0), (12, 12, 10), lambda f, r: SPINE),
    "hind_leg": ((50, 22), (4, 10, 8), leg),
    "front_leg": ((50, 40), (4, 10, 6), leg),
}


def make(material=MATERIAL, eyes=EYE_PIXELS):
    im = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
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
