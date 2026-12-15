"""Make the ender dragon region map.

Usage: python3 tools/make_ender_dragon_region_map.py (from the root of the repository)

The ender dragon texture (textures/entity/enderdragon/dragon.png) is
256x256. The parts, from EnderDragonModel:
- head: the upper head, 16x16x16 at uv (112, 30), with the eyes in its
  front; the upper lip, 12x5x16 at uv (176, 44); two scales, 2x4x6 at uv
  (0, 0); two nostrils, 2x2x4 at uv (112, 0). jaw: 12x4x16 at uv (176, 65).
- neck and tail: 17 boxes, 10x10x10 at uv (192, 104), each with a scale,
  2x4x6 at uv (48, 0).
- body: 24x24x64 at uv (0, 0), with three scales, 2x6x12 at uv (220, 53).
- wings: the bone, 56x8x8 at uv (112, 88), the skin, flat, 56x56 at uv
  (-56, 88), the tip bone, 56x4x4 at uv (112, 136), and the tip skin at uv
  (-56, 144).
- legs: the front legs at uv (112, 104), (226, 138), and (144, 104); the
  rear legs at uv (0, 0), (196, 0), and (112, 0).
Some parts share pixels: the rear leg and the head scales are on the
corner of the body, and the rear foot is on the nostrils. A later part in
PARTS wins.
The design uses the regions head, spine, body, wings, and tail. The map uses
these region ids of the humanoid map: face (1) for the front of the upper
head, scalp (2) for the other faces of the head, the lip, the nostrils, and
the jaw, spine (10) for the neck and the tail and all the scales, torso (3)
for the body, arms (4) for the wings, and legs (6) for the legs. The tail
and the neck share their pixels, so the map cannot tell them apart. The
material is skin (1), and eyes (3) on the eyes. Red is the region id. Green
is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/ender_dragon.png"
FACE, SCALP, TORSO, ARMS, LEGS, SPINE, EYE_SOCKETS = 1, 2, 3, 4, 6, 10, 13
SKIN, EYES = 1, 3
EYE_PIXELS = {(x, y) for x in (130, 131, 132, 139, 140, 141) for y in (50, 51)}
PARTS = [((0, 0), (16, 32, 16), LEGS), ((196, 0), (12, 32, 12), LEGS), ((112, 0), (18, 6, 24), LEGS),
         ((112, 104), (8, 24, 8), LEGS), ((226, 138), (6, 24, 6), LEGS), ((144, 104), (8, 4, 16), LEGS),
         ((0, 0), (24, 24, 64), TORSO), ((220, 53), (2, 6, 12), SPINE),
         ((192, 104), (10, 10, 10), SPINE), ((48, 0), (2, 4, 6), SPINE),
         ((112, 88), (56, 8, 8), ARMS), ((-56, 88), (56, 0, 56), ARMS), ((112, 136), (56, 4, 4), ARMS),
         ((-56, 144), (56, 0, 56), ARMS),
         ((176, 44), (12, 5, 16), SCALP), ((176, 65), (12, 4, 16), SCALP), ((112, 0), (2, 2, 4), SCALP),
         ((0, 0), (2, 4, 6), SCALP), ((112, 30), (16, 16, 16), None)]


def make():
    im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    for (u, v), (w, h, d), region in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 256 and 0 <= y < 256:
                r = region if region is not None else (FACE if face == "front" else SCALP)
                eye = (x, y) in EYE_PIXELS
                im.putpixel((x, y), (EYE_SOCKETS if eye else r, EYES if eye else SKIN, 0, 255))
    return im


if __name__ == "__main__":
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    make().save(OUT)
    print(OUT)
