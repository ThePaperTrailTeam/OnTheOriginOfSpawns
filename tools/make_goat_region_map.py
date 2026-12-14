"""Make the goat region map.

Usage: python3 tools/make_goat_region_map.py (from the root of the repository)

The goat texture (textures/entity/goat/goat.png) is 64x64. GoatRenderer uses
GoatModel for an adult. The baby uses BabyGoatModel and its own texture,
goat_baby.png, with another layout. This map is for the adult. GoatModel has
these parts:
- head: the two ears, 3x2x1 at uv (2, 61) (the left ear is mirrored), and
  the beard (goatee), a plane of 0x7x5 at uv (23, 52).
- the two horns, children of the head: 2x7x2, both at uv (12, 55).
- nose, a child of the head: the long head box, 5x7x10 at uv (34, 46). It
  turns by 55 degrees round x. Its top face is the face, from the brow (row
  0) to the black nose (row 9). The eyes are on its sides.
- body: the back half, 9x11x16 at uv (1, 1), and the shaggy front half,
  11x14x11 at uv (0, 28).
- the legs. Each leg has its own pixels. The front legs are 3x10x3 at
  uv (49, 2) (left) and (35, 2) (right). The hind legs are 3x6x3 at
  uv (36, 29) (left) and (49, 29) (right).
The eyes are at (37, 58) and (55, 58), with a white shine under them.

The design uses the regions head, horns, beard, body, and legs. The map uses
these region ids of the humanoid map:
- face (1): the top and the front of the head box. scalp (2): the other
  faces of the head box, and the ears. arms (4): the horns, with the
  material bone (4). hands (5): the beard.
- torso (3): the back half of the body. spine (10): the front half.
- legs (6), lower legs (7), and feet (8): the high part of each leg and its
  top, the low part, and the hoof (the low row and the bottom).
The material is MATERIAL (skin, 1), bone (4) on the horns, and eyes (3) on
the eyes. Red is the region id. Green is the material id. Blue is 0. A pixel
with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import ARMS, FACE, FEET, HANDS, LEGS, LOWER_LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/goat.png"

SPINE = 10
SKIN, EYES, BONE = 1, 3, 4
MATERIAL = SKIN

EYE_PIXELS = {(37, 58), (55, 58), (37, 59), (55, 59)}


def leg(height):
    def rule(face, row):
        if face == "bottom" or face != "top" and row == height - 1:
            return FEET
        if face == "top":
            return LEGS
        return LOWER_LEGS if row >= height // 2 else LEGS
    return rule


# Each part: box UV origin, size, region rule, material.
PARTS = {
    "ear": ((2, 61), (3, 2, 1), lambda f, r: SCALP, MATERIAL),
    "goatee": ((23, 52), (0, 7, 5), lambda f, r: HANDS, MATERIAL),
    "horn": ((12, 55), (2, 7, 2), lambda f, r: ARMS, BONE),
    "nose": ((34, 46), (5, 7, 10), lambda f, r: FACE if f in ("top", "front") else SCALP, MATERIAL),
    "body_back": ((1, 1), (9, 11, 16), lambda f, r: TORSO, MATERIAL),
    "body_front": ((0, 28), (11, 14, 11), lambda f, r: SPINE, MATERIAL),
    "left_front_leg": ((49, 2), (3, 10, 3), leg(10), MATERIAL),
    "right_front_leg": ((35, 2), (3, 10, 3), leg(10), MATERIAL),
    "left_hind_leg": ((36, 29), (3, 6, 3), leg(6), MATERIAL),
    "right_hind_leg": ((49, 29), (3, 6, 3), leg(6), MATERIAL),
}


def make(eyes=EYE_PIXELS):
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for name, ((u, v), (w, h, d), region, material) in PARTS.items():
        for x, y, face, row in box(u, v, w, h, d):
            m = EYES if (x, y) in eyes else material
            im.putpixel((x, y), (region(face, row), m, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
