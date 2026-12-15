"""Make the warden region map.

Usage: python3 tools/make_warden_region_map.py (from the root of the repository)

The warden texture (textures/entity/warden/warden.png) is 128x128. The
parts, from WardenModel:
- body: 18x21x11 at uv (0, 0). The rib cages: flat, 9x21, both at uv
  (90, 11), in front of the body.
- head: 16x16x10 at uv (0, 32). The tendrils: flat, 16x16, at uv (52, 32)
  and (58, 0).
- right_arm: 8x28x8 at uv (44, 50). left_arm: 8x28x8 at uv (0, 58).
- right_leg: 6x13x6 at uv (76, 48). left_leg: 6x13x6 at uv (76, 76).
The design uses the regions head, tendrils, chest, body, arms, and legs. The
map uses these region ids of the humanoid map: face (1) for the front of
the head, scalp (2) for its other faces, joints (12) for the
tendrils, ribs (9) for the rib cages and the front of the body, torso (3)
for the other faces of the body, arms (4), and legs (6). The material is
skin (1). Red is the region id. Green is the material id. Blue is 0. A pixel
with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/warden.png"
FACE, SCALP, TORSO, ARMS, LEGS, RIBS, JOINTS = 1, 2, 3, 4, 6, 9, 12
SKIN = 1
PARTS = [((0, 0), (18, 21, 11), lambda f: RIBS if f == "front" else TORSO), ((90, 11), (9, 21, 0), lambda f: RIBS),
         ((0, 32), (16, 16, 10), lambda f: FACE if f == "front" else SCALP),
         ((52, 32), (16, 16, 0), lambda f: JOINTS), ((58, 0), (16, 16, 0), lambda f: JOINTS),
         ((44, 50), (8, 28, 8), lambda f: ARMS), ((0, 58), (8, 28, 8), lambda f: ARMS),
         ((76, 48), (6, 13, 6), lambda f: LEGS), ((76, 76), (6, 13, 6), lambda f: LEGS)]


def make():
    im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    for (u, v), (w, h, d), rule in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 128 and 0 <= y < 128:
                im.putpixel((x, y), (rule(face), SKIN, 0, 255))
    return im


if __name__ == "__main__":
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    make().save(OUT)
    print(OUT)
