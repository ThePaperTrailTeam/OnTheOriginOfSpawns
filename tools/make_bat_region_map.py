"""Make the bat region map.

Usage: python3 tools/make_bat_region_map.py (from the root of the repository)

The bat texture (textures/entity/bat/bat.png) is 32x32. The parts, from
BatModel:
- body: 3x5x2 at uv (0, 0). head: 4x3x2 at uv (0, 7), with the eyes and the
  nose in row 1 of its front.
- ears: flat, 3x5, at uv (1, 15) and (8, 15).
- wings: flat, 2x7 at uv (12, 0) and (12, 7), and their tips, 6x8 at uv
  (16, 0) and (16, 8).
- feet: flat, 3x2 at uv (16, 16).
The design uses the regions head, ears, body, wings, and feet. The map uses
these region ids of the humanoid map: face (1) for the head, scalp (2) for
the ears, torso (3) for the body, arms (4) for the wings, feet (8) for the
feet, and eye_sockets (13) for the eyes. The material is skin (1), and eyes
(3) on the eyes. Red is the region id. Green is the material id. Blue is 0.
A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/bat.png"
FACE, SCALP, TORSO, ARMS, FEET, EYE_SOCKETS = 1, 2, 3, 4, 8, 13
SKIN, EYES = 1, 3
EYE_PIXELS = {(1, 10), (2, 10), (5, 10), (6, 10)}
PARTS = [((0, 0), (3, 5, 2), TORSO), ((0, 7), (4, 3, 2), FACE), ((1, 15), (3, 5, 0), SCALP),
         ((8, 15), (3, 5, 0), SCALP), ((12, 0), (2, 7, 0), ARMS), ((16, 0), (6, 8, 0), ARMS),
         ((12, 7), (2, 7, 0), ARMS), ((16, 8), (6, 8, 0), ARMS), ((16, 16), (3, 2, 0), FEET)]


def make():
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    for (u, v), (w, h, d), region in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 32 and 0 <= y < 32:
                eye = (x, y) in EYE_PIXELS
                im.putpixel((x, y), (EYE_SOCKETS if eye else region, EYES if eye else SKIN, 0, 255))
    return im


if __name__ == "__main__":
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    make().save(OUT)
    print(OUT)
