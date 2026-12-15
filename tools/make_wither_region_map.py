"""Make the wither region map.

Usage: python3 tools/make_wither_region_map.py (from the root of the repository)

The wither textures (textures/entity/wither/wither.png and
wither_invulnerable.png) are 64x64, with one layout. The parts, from
WitherBossModel:
- center_head: 8x8x8 at uv (0, 0), with the eyes in columns 1 and 2, and 5
  and 6, of row 4 of its front.
- right_head and left_head: 6x6x6 at uv (32, 0), with the eyes in columns 0
  and 1, and 4 and 5, of row 2 of their front.
- shoulders: 20x3x3 at uv (0, 16).
- ribcage: the spine, 3x10x3 at uv (0, 22), and three ribs, 11x2x2 at uv
  (24, 22).
- tail: 3x6x3 at uv (12, 22).
The design uses the regions heads, body, spine, and tail. The map uses these
region ids of the humanoid map: face (1) for the front of the heads, scalp
(2) for their other faces, torso (3) for the shoulders and the ribs, spine
(10) for the spine, pelvis (11) for the tail, and eye_sockets (13) for the
eyes. The material is bone (4), and eyes (3) on the eyes. Red is the region
id. Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/wither.png"
FACE, SCALP, TORSO, SPINE, PELVIS, EYE_SOCKETS = 1, 2, 3, 10, 11, 13
BONE, EYES = 4, 3
EYE_PIXELS = {(9, 12), (10, 12), (13, 12), (14, 12), (38, 8), (39, 8), (42, 8), (43, 8)}


def head(face, row):
    return FACE if face == "front" else SCALP


PARTS = [((0, 16), (20, 3, 3), lambda f, r: TORSO), ((24, 22), (11, 2, 2), lambda f, r: TORSO),
         ((0, 22), (3, 10, 3), lambda f, r: SPINE), ((12, 22), (3, 6, 3), lambda f, r: PELVIS),
         ((0, 0), (8, 8, 8), head), ((32, 0), (6, 6, 6), head)]


def make():
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for (u, v), (w, h, d), rule in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 64 and 0 <= y < 64:
                eye = (x, y) in EYE_PIXELS
                im.putpixel((x, y), (EYE_SOCKETS if eye else rule(face, row), EYES if eye else BONE, 0, 255))
    return im


if __name__ == "__main__":
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    make().save(OUT)
    print(OUT)
