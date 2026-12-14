"""Make the llama region map.

Usage: python3 tools/make_llama_region_map.py (from the root of the repository)

The llama textures (textures/entity/llama/llama_creamy.png, llama_white.png,
llama_brown.png, and llama_gray.png) are 128x64, with one layout.
LlamaRenderer uses LlamaModel for an adult. The baby uses BabyLlamaModel and
its own textures, with another layout. This map is for the adult. LlamaModel
has these parts:
- the head bone: the snout, 4x4x9 at uv (0, 0), the neck, 8x18x6 at
  uv (0, 14), and the two ears, 3x3x2, both at uv (17, 0). Rows 0 to 5 of
  the neck are the head. The eyes are on the front of the neck, at (7, 22)
  and (12, 22).
- the body, 12x18x10 at uv (29, 0). It turns by 90 degrees round x, so its
  back face is the back of the llama, its front face is the belly, its top
  face is the chest, and its bottom face is the rump.
- the four legs, 4x14x4, all at uv (29, 29).
- the two chests of a tame llama, at uv (45, 28) and (45, 41). They show
  only on a llama with a chest. The map does not use them.

Rows 11 to 17 of the back of the neck are in the body, so the player does
not see them. The map does not use them. The tufts of Thick Wool use them,
with the coat of each llama.

The design uses the regions head, body, and legs. The map uses these region
ids of the humanoid map:
- face (1): the snout, and the front of rows 0 to 5 of the neck.
- scalp (2): the other faces of rows 0 to 5 of the neck, the top of the
  neck, and the ears.
- torso (3): the body, and rows 6 to 17 of the neck.
- legs (6), lower legs (7), and feet (8): rows 0 to 5 of the legs and the
  top, rows 6 to 10, and the hooves, rows 11 to 13 and the bottom.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import FACE, FEET, LEGS, LOWER_LEGS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/llama.png"

SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(7, 22), (12, 22)}
HEAD_ROWS = 6
# The back of the neck, rows 11 to 17: in the body.
HIDDEN = {(x, y) for x in range(20, 28) for y in range(31, 38)}


def neck(face, row):
    if face == "bottom" or face != "top" and row >= HEAD_ROWS:
        return TORSO
    return FACE if face == "front" else SCALP


def leg(face, row):
    if face == "bottom" or face != "top" and row >= 11:
        return FEET
    if face == "top":
        return LEGS
    return LOWER_LEGS if row >= 6 else LEGS


# Each part: box UV origin, size, region rule.
PARTS = {
    "snout": ((0, 0), (4, 4, 9), lambda f, r: FACE),
    "neck": ((0, 14), (8, 18, 6), neck),
    "ear": ((17, 0), (3, 3, 2), lambda f, r: SCALP),
    "body": ((29, 0), (12, 18, 10), lambda f, r: TORSO),
    "leg": ((29, 29), (4, 14, 4), leg),
}


def make(material=MATERIAL, eyes=EYE_PIXELS):
    im = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
    for name, ((u, v), (w, h, d), region) in PARTS.items():
        for x, y, face, row in box(u, v, w, h, d):
            if (x, y) in HIDDEN:
                continue
            m = EYES if (x, y) in eyes else material
            im.putpixel((x, y), (region(face, row), m, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
