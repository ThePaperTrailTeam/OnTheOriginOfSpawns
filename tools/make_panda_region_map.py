"""Make the panda region map.

Usage: python3 tools/make_panda_region_map.py (from the root of the repository)

The panda textures (textures/entity/panda/panda.png and the textures of the
other personalities: aggressive, brown, lazy, playful, weak, and worried) are
64x64, with one layout. PandaRenderer uses PandaModel for an adult. The baby
uses BabyPandaModel and its own textures, with another layout. This map is
for the adult. PandaModel has these parts:
- the head, 13x10x9 at uv (0, 6), with the nose (the snout), 7x5x2 at
  uv (45, 16), and the two ears, 5x4x1, both at uv (52, 25).
- the body, 19x26x13 at uv (0, 25). It turns by 90 degrees round x, so its
  back face is the back of the panda, its front face is the belly, its top
  face is the chest, and its bottom face is the rump.
- the four legs, 6x9x6, all at uv (40, 0).
The eyes are in the eye patches of the face, at (11, 19) and (12, 19), and
(18, 19) and (19, 19).

The design uses the regions head, body, and legs. The map uses these region
ids of the humanoid map:
- face (1): the face and the nose. scalp (2): the other faces of the head,
  and the ears.
- torso (3): the body.
- legs (6), lower legs (7), and feet (8): rows 0 to 4 of the legs and the
  top, rows 5 to 7, and the paws, row 8 and the bottom.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import FACE, FEET, LEGS, LOWER_LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/panda.png"

SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(11, 19), (12, 19), (18, 19), (19, 19)}


def leg(face, row):
    if face == "bottom" or face != "top" and row >= 8:
        return FEET
    if face == "top":
        return LEGS
    return LOWER_LEGS if row >= 5 else LEGS


# Each part: box UV origin, size, region rule.
PARTS = {
    "head": ((0, 6), (13, 10, 9), lambda f, r: FACE if f == "front" else SCALP),
    "nose": ((45, 16), (7, 5, 2), lambda f, r: FACE),
    "ear": ((52, 25), (5, 4, 1), lambda f, r: SCALP),
    "body": ((0, 25), (19, 26, 13), lambda f, r: TORSO),
    "leg": ((40, 0), (6, 9, 6), leg),
}


def make(material=MATERIAL, eyes=EYE_PIXELS):
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for name, ((u, v), (w, h, d), region) in PARTS.items():
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 64 and 0 <= y < 64:
                m = EYES if (x, y) in eyes else material
                im.putpixel((x, y), (region(face, row), m, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
