"""Make the parrot region map.

Usage: python3 tools/make_parrot_region_map.py (from the root of the repository)

The parrot textures (textures/entity/parrot/parrot_*.png) are 32x32, with
one layout for the 5 colors. The parts, from ParrotModel:
- head: 2x3x2 at uv (2, 2), with the eyes in row 0 of its sides, and head2,
  2x1x4 at uv (10, 0), over it.
- beak: beak1, 1x2x1 at uv (11, 7), and beak2, 1x2x1 at uv (16, 7).
- crest: the flat feather, 4x5 at uv (2, 18).
- body: 3x6x3 at uv (2, 8). wings: 1x5x3 at uv (19, 8), both. tail: 3x4x1
  at uv (22, 1). legs: 1x2x1 at uv (14, 18), both.
The design uses the regions head, beak, crest, body, wings, tail, and legs.
The map uses these region ids of the humanoid map: face (1) for the head,
hands (5) for the beak, scalp (2) for the crest, torso (3) for the body,
arms (4) for the wings, spine (10) for the tail, legs (6) for the legs, and
eye_sockets (13) for the eyes. The material is skin (1), and eyes (3) on the
eyes. Red is the region id. Green is the material id. Blue is 0. A pixel
with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/parrot.png"
FACE, SCALP, TORSO, ARMS, HANDS, LEGS, SPINE, EYE_SOCKETS = 1, 2, 3, 4, 5, 6, 10, 13
SKIN, EYES = 1, 3
EYE_PIXELS = {(3, 4), (6, 4)}
PARTS = [((2, 2), (2, 3, 2), FACE), ((10, 0), (2, 1, 4), FACE), ((11, 7), (1, 2, 1), HANDS),
         ((16, 7), (1, 2, 1), HANDS), ((2, 18), (0, 5, 4), SCALP), ((2, 8), (3, 6, 3), TORSO),
         ((19, 8), (1, 5, 3), ARMS), ((22, 1), (3, 4, 1), SPINE), ((14, 18), (1, 2, 1), LEGS)]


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
