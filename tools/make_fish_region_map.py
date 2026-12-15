"""Make the region maps of the fish: the cod, the salmon, the two tropical fish shapes, and the pufferfish.

Usage: python3 tools/make_fish_region_map.py (from the root of the repository)

The fish textures are 32x32. The parts come from CodModel, SalmonModel,
TropicalFishSmallModel (shape a), TropicalFishLargeModel (shape b), and the
3 pufferfish models (PufferfishSmallModel, PufferfishMidModel, and
PufferfishBigModel). The fins are flat boxes: a size of 0 on one axis.

The design uses the regions head, body, fins, tail, and, for the
pufferfish, spines. The maps use these region ids of the humanoid map:
- face (1): the head, and the nose of the cod. The tropical fish have no
  head box: the front quarter of the body is the head.
- torso (3): the body.
- arms (4): the side fins, the top fins, and the bottom fins.
- feet (8): the tail fin.
- joints (12): the spines of the pufferfish.
- eye_sockets (13): the eyes.
The material is skin (1), and eyes (3) on the eyes. Red is the region id.
Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUT = "src/main/resources/assets/originofspawns/textures/region/{}.png"

HEAD, BODY, FINS, TAIL, SPINES, EYE = 1, 3, 4, 8, 12, 13
SKIN, EYES = 1, 3


def fixed(region):
    return lambda face, row, x, y: region


def tropical_body(head_cols):
    # The front of the body of a tropical fish is its head: the front face,
    # and the front columns of the sides.
    def rule(face, row, x, y):
        return HEAD if face == "front" or (x, y) in head_cols else BODY
    return rule


# Each map: a list of ((u, v), (w, h, d), rule), and the eye pixels.
COD = ([((0, 0), (2, 4, 7), fixed(BODY)), ((11, 0), (2, 4, 3), fixed(HEAD)), ((0, 0), (2, 3, 1), fixed(HEAD)),
        ((22, 1), (2, 0, 2), fixed(FINS)), ((22, 4), (2, 0, 2), fixed(FINS)), ((22, 3), (0, 4, 4), fixed(TAIL)),
        ((20, -6), (0, 1, 6), fixed(FINS))],
       {(12, 4), (17, 4)})
SALMON = ([((0, 0), (3, 5, 8), fixed(BODY)), ((0, 13), (3, 5, 8), fixed(BODY)), ((22, 0), (2, 4, 3), fixed(HEAD)),
           ((20, 10), (0, 5, 6), fixed(TAIL)), ((2, 1), (0, 2, 3), fixed(FINS)), ((0, 2), (0, 2, 4), fixed(FINS)),
           ((-4, 0), (2, 0, 2), fixed(FINS)), ((0, 0), (2, 0, 2), fixed(FINS))],
          {(23, 4), (28, 4)})
# Shape a: the body is 2x3x6 at uv (0, 0). Its sides are 6 wide; the head
# is the front 2 columns of each side.
TROPICAL_A = ([((0, 0), (2, 3, 6), tropical_body({(4, 6), (4, 7), (4, 8), (5, 6), (5, 7), (5, 8),
                                                  (8, 6), (8, 7), (8, 8), (9, 6), (9, 7), (9, 8)})),
               ((22, -6), (0, 3, 6), fixed(TAIL)), ((2, 16), (2, 2, 0), fixed(FINS)),
               ((2, 12), (2, 2, 0), fixed(FINS)), ((10, -5), (0, 3, 6), fixed(FINS))],
              set())
# Shape b: the body is 2x6x6 at uv (0, 20). The head is the front 2 columns
# of each side.
TROPICAL_B = ([((0, 20), (2, 6, 6), tropical_body({(x, y) for x in (4, 5, 8, 9) for y in range(26, 32)})),
               ((21, 16), (0, 6, 5), fixed(TAIL)), ((2, 16), (2, 2, 0), fixed(FINS)),
               ((2, 12), (2, 2, 0), fixed(FINS)), ((20, 11), (0, 4, 6), fixed(FINS)),
               ((20, 21), (0, 4, 6), fixed(FINS))],
              set())
# The pufferfish: the 3 states share one texture. The big body is 8x8x8 at
# uv (0, 0), the middle body 5x5x5 at uv (12, 22), and the small body 3x2x3
# at uv (0, 27). Its front face is the head. The spines are the flat boxes
# at uv (1, 17) to (23, 18), and its fins and the eyes of the small state
# are at uv (24, 0) to (28, 6).
PUFFER_BODY = lambda face, row, x, y: HEAD if face == "front" else BODY
PUFFERFISH = ([((0, 0), (8, 8, 8), PUFFER_BODY), ((12, 22), (5, 5, 5), PUFFER_BODY), ((0, 27), (3, 2, 3), PUFFER_BODY),
               ((24, 0), (2, 1, 2), fixed(FINS)), ((24, 3), (2, 1, 2), fixed(FINS)), ((25, 0), (1, 0, 2), fixed(FINS)),
               ((-3, 0), (3, 0, 3), fixed(TAIL)),
               ((15, 17), (8, 1, 0), fixed(SPINES)), ((14, 16), (8, 1, 1), fixed(SPINES)),
               ((23, 18), (8, 1, 0), fixed(SPINES)), ((5, 17), (1, 8, 0), fixed(SPINES)),
               ((1, 17), (1, 8, 0), fixed(SPINES)), ((15, 20), (8, 1, 0), fixed(SPINES)),
               ((9, 17), (1, 8, 0), fixed(SPINES)), ((19, 17), (5, 1, 0), fixed(SPINES)),
               ((11, 17), (5, 1, 0), fixed(SPINES)), ((18, 20), (5, 1, 0), fixed(SPINES)),
               ((17, 19), (5, 1, 1), fixed(SPINES)), ((24, 6), (1, 1, 1), fixed(EYE)), ((28, 6), (1, 1, 1), fixed(EYE))],
              set())

# The two shapes use apart parts of the texture, except the side fins, which
# are at the same place. So one map, and one set of marks, serves both. The
# gene visuals use it.
TROPICAL = (TROPICAL_A[0] + TROPICAL_B[0], TROPICAL_A[1] | TROPICAL_B[1])
MAPS = {"cod": COD, "salmon": SALMON, "tropical_fish_a": TROPICAL_A, "tropical_fish_b": TROPICAL_B,
        "tropical_fish": TROPICAL, "pufferfish": PUFFERFISH}


def make(parts, eyes):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    for (u, v), (w, h, d), rule in parts:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 32 and 0 <= y < 32:
                region = rule(face, row, x, y)
                material = EYES if region == EYE or (x, y) in eyes else SKIN
                im.putpixel((x, y), (EYE if (x, y) in eyes else region, material, 0, 255))
    return im


if __name__ == "__main__":
    for name, (parts, eyes) in MAPS.items():
        path = OUT.format(name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        make(parts, eyes).save(path)
        print(path)
