"""Make the dolphin region map.

Usage: python3 tools/make_dolphin_region_map.py (from the root of the repository)

The dolphin texture (textures/entity/dolphin/dolphin.png) is 64x64.
DolphinRenderer uses DolphinModel for an adult. The baby uses
BabyDolphinModel and its own texture, dolphin_baby.png, with another layout.
This map is for the adult. DolphinModel has these parts:
- the body, 8x7x13 at uv (22, 0). It holds the back fin, 1x4x5 at
  uv (51, 0), the two side fins, 1x4x7, both at uv (48, 20) (the left fin is
  mirrored), the tail, and the head.
- the tail, 4x5x11 at uv (0, 19), and the tail fin, 10x1x6 at uv (19, 20).
- the head, 8x7x6 at uv (0, 0). Its top has the blowhole, at (9, 1) to
  (10, 2). The nose (the snout), 2x2x4 at uv (0, 13). A dolphin can carry an
  item in its mouth, under the nose.
The eyes are on the sides of the head, at (3, 10) and (16, 10).

The design uses the regions head, body, fins, and tail. The map uses these
region ids of the humanoid map:
- face (1): the front of the head and the nose. scalp (2): the other faces
  of the head.
- torso (3): the body. spine (10): the back fin. arms (4): the side fins.
- pelvis (11): the tail. hands (5): the tail fin.
The material is MATERIAL (skin, 1), and eyes (3) on the eyes. Red is the
region id. Green is the material id. Blue is 0. A pixel with alpha 0 is not
used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import ARMS, FACE, HANDS, SCALP, TORSO, box

OUT = "src/main/resources/assets/originofspawns/textures/region/dolphin.png"

SPINE, PELVIS = 10, 11
SKIN, EYES = 1, 3
MATERIAL = SKIN

EYE_PIXELS = {(3, 10), (16, 10)}


# Each part: box UV origin, size, region rule.
PARTS = {
    "body": ((22, 0), (8, 7, 13), lambda f, r: TORSO),
    "back_fin": ((51, 0), (1, 4, 5), lambda f, r: SPINE),
    "fin": ((48, 20), (1, 4, 7), lambda f, r: ARMS),
    "tail": ((0, 19), (4, 5, 11), lambda f, r: PELVIS),
    "tail_fin": ((19, 20), (10, 1, 6), lambda f, r: HANDS),
    "head": ((0, 0), (8, 7, 6), lambda f, r: FACE if f == "front" else SCALP),
    "nose": ((0, 13), (2, 2, 4), lambda f, r: FACE),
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
