"""Make the allay region map.

Usage: python3 tools/make_allay_region_map.py (from the root of the repository)

The allay texture (textures/entity/allay/allay.png) is 32x32. The parts,
from AllayModel:
- head: 5x5x5 at uv (0, 0), with the eyes in columns 1 and 3 of rows 2 and
  3 of its front.
- body: 3x4x2 at uv (0, 10), and a cloak under it, 3x5x2 at uv (0, 16),
  0.2 pixel smaller.
- arms: 1x4x2 at uv (23, 0) and (23, 6).
- wings: flat, 8x5, both at uv (16, 14).
The design uses the regions head, body, arms, and wings. The map uses these
region ids of the humanoid map: face (1) for the head, torso (3) for the
body and the cloak, arms (4) for the wings, hands (5) for the arms, and
eye_sockets (13) for the eyes. The material is skin (1), and eyes (3) on the
eyes. Red is the region id. Green is the material id. Blue is 0. A pixel
with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/allay.png"
FACE, TORSO, ARMS, HANDS, EYE_SOCKETS = 1, 3, 4, 5, 13
SKIN, EYES = 1, 3
EYE_PIXELS = {(6, 7), (8, 7), (6, 8), (8, 8)}
PARTS = [((0, 0), (5, 5, 5), FACE), ((0, 10), (3, 4, 2), TORSO), ((0, 16), (3, 5, 2), TORSO),
         ((23, 0), (1, 4, 2), HANDS), ((23, 6), (1, 4, 2), HANDS), ((16, 14), (0, 5, 8), ARMS)]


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
