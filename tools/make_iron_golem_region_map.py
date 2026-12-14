"""Make the iron golem region map.

Usage: python3 tools/make_iron_golem_region_map.py (from the root of the
repository)

The iron golem texture (textures/entity/iron_golem/iron_golem.png) is
128x128. IronGolemRenderer uses IronGolemModel. The golem has no baby.
IronGolemModel has these parts:
- the head, 8x10x8 at uv (0, 0), with the nose, 2x4x2 at uv (24, 0). The
  eyes are on the front of the head, at (9, 13) to (10, 14) and (13, 13) to
  (14, 14).
- the body, 18x12x11 at uv (0, 40), and the waist, 9x5x6 at uv (0, 70),
  0.5 pixel larger.
- the right arm, 4x30x6 at uv (60, 21), and the left arm, 4x30x6 at
  uv (60, 58). Each arm has its own pixels.
- the right leg, 6x16x5 at uv (37, 0), and the left leg, 6x16x5 at
  uv (60, 0), mirrored. Each leg has its own pixels.
The cracks of a hurt golem (IronGolemCrackinessLayer) and the poppy of
IronGolemFlowerLayer draw over the marks. They have no regions.

The design uses the regions head, body, arms, and legs. The map uses these
region ids of the humanoid map:
- face (1): the front of the head, and the nose. scalp (2): the other faces
  of the head.
- torso (3): the body and the waist.
- arms (4): rows 0 to 21 of the arms, and the top. hands (5): rows 22 to 29
  and the bottom.
- legs (6): rows 0 to 11 of the legs, and the top. feet (8): rows 12 to 15
  and the bottom.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import ARMS, FACE, FEET, HANDS, LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/iron_golem.png"

SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(9, 13), (10, 13), (9, 14), (10, 14), (13, 13), (14, 13), (13, 14), (14, 14)}


def arm(face, row):
    if face == "bottom" or face != "top" and row >= 22:
        return HANDS
    return ARMS


def leg(face, row):
    if face == "bottom" or face != "top" and row >= 12:
        return FEET
    return LEGS


# Each part: box UV origin, size, region rule.
PARTS = [
    ((0, 0), (8, 10, 8), lambda f, r: FACE if f == "front" else SCALP),
    ((24, 0), (2, 4, 2), lambda f, r: FACE),
    ((0, 40), (18, 12, 11), lambda f, r: TORSO),
    ((0, 70), (9, 5, 6), lambda f, r: TORSO),
    ((60, 21), (4, 30, 6), arm),
    ((60, 58), (4, 30, 6), arm),
    ((37, 0), (6, 16, 5), leg),
    ((60, 0), (6, 16, 5), leg),
]


def make(material=MATERIAL, eyes=EYE_PIXELS):
    im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    for (u, v), (w, h, d), region in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            m = EYES if (x, y) in eyes else material
            im.putpixel((x, y), (region(face, row), m, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
