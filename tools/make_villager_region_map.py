"""Make the villager and the zombie villager region maps.

Usage: python3 tools/make_villager_region_map.py (from the root of the repository)

The villager textures (textures/entity/villager/*.png) and the zombie
villager textures (textures/entity/zombie_villager/*.png) are 64x64, with
one layout. Each mob has 3 layers: the skin, the type of its biome, and the
profession. The parts, from VillagerModel and ZombieVillagerModel:
- head: 8x10x8 at uv (0, 0), with a nose of 2x4x2 at uv (24, 0). The hat,
  8x10x8 at uv (32, 0), and its rim, 16x16x1 at uv (30, 47), show only
  under the profession layer.
- body: 8x12x6 at uv (16, 20), with a jacket of 8x20x6 at uv (0, 38) over
  it. The jacket is the robe. It hangs down over the legs to 4 pixels above
  the feet.
- the arms of the villager are crossed: 4x8x4 at uv (44, 22), two times,
  and a bar of 8x4x4 at uv (40, 38) between them.
- the arms of the zombie villager point forward: 4x12x4 at uv (44, 22).
  Rows 0 to 7 of their sides are the same pixels as the sides of the arms of
  the villager. Rows 8 to 11 are under them, and the villager does not use
  them.
- legs: 4x12x4 at uv (0, 22). The left leg mirrors it.

The two maps are the same, because the two layouts agree on each pixel that
the two mobs use. The design uses the regions face, hands, arms, robe, and
legs. The map uses these region ids of the humanoid map:
- face (1): the front of the head, and the nose. scalp (2): the other faces
  of the head, the hat, and the rim of the hat.
- torso (3): the body. spine (10): the back face of the body. pelvis (11):
  the jacket. These three are the robe.
- arms (4): the arms, and the bar of the crossed arms out of its middle.
- hands (5): the middle of the bar of the crossed arms (the hands of the
  villager), the bottom of the arms, and rows 10 and 11 of the arms of the
  zombie villager.
- legs (6): rows 0 to 7 of the legs, and the top. The jacket hides most of
  these rows. feet (8): rows 8 to 11 of the legs, and the bottom.
- eye_sockets (13): the eyes on the face.
The material is skin (1) on the head, the hands, and the legs, cloth (2) on
the hat, the robe, and the arms, and eyes (3) on the eyes. Red is the region
id. Green is the material id. Blue is 0. A pixel with alpha 0 is not used.
This script needs Pillow.
"""
import os

from PIL import Image

from make_region_map import box

OUTS = ["src/main/resources/assets/originofspawns/textures/region/villager.png",
        "src/main/resources/assets/originofspawns/textures/region/zombie_villager.png"]

FACE, SCALP, TORSO, ARMS, HANDS, LEGS, FEET, SPINE, PELVIS, EYE_SOCKETS = 1, 2, 3, 4, 5, 6, 8, 10, 11, 13
SKIN, CLOTH, EYES = 1, 2, 3

# The white and the green pixels of the eyes on the face.
EYE_PIXELS = {(9, 14), (10, 14), (13, 14), (14, 14)}

# The hands on the bar of the crossed arms (8x4x4 at uv (40, 38)): the middle
# of its top, its front, its bottom, and its back.
HAND_PIXELS = ({(x, y) for x in range(46, 51) for y in range(38, 42)}
               | {(x, y) for x in range(46, 51) for y in range(42, 46)}
               | {(x, y) for x in range(54, 59) for y in range(38, 42)}
               | {(x, y) for x in range(57, 62) for y in range(42, 46)})


def head(x, y, face, row):
    if (x, y) in EYE_PIXELS:
        return EYE_SOCKETS, EYES
    return (FACE if face == "front" else SCALP), SKIN


def nose(x, y, face, row):
    return FACE, SKIN


def hat(x, y, face, row):
    return SCALP, CLOTH


def body(x, y, face, row):
    return (SPINE if face == "back" else TORSO), CLOTH


def jacket(x, y, face, row):
    return PELVIS, CLOTH


def bar(x, y, face, row):
    if (x, y) in HAND_PIXELS:
        return HANDS, SKIN
    return ARMS, CLOTH


def arm(x, y, face, row):
    # The 4x12x4 arm of the zombie villager. Its first 8 rows are the arm of
    # the villager.
    if face == "bottom" or row is not None and row >= 10:
        return HANDS, SKIN
    return ARMS, CLOTH


def leg(x, y, face, row):
    if face == "bottom" or row is not None and row >= 8:
        return FEET, SKIN
    return LEGS, SKIN


PARTS = [((0, 0), (8, 10, 8), head), ((24, 0), (2, 4, 2), nose), ((32, 0), (8, 10, 8), hat),
         ((30, 47), (16, 16, 1), hat), ((16, 20), (8, 12, 6), body), ((0, 38), (8, 20, 6), jacket),
         ((44, 22), (4, 12, 4), arm), ((40, 38), (8, 4, 4), bar), ((0, 22), (4, 12, 4), leg)]


def make():
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for (u, v), (w, h, d), region in PARTS:
        for x, y, face, row in box(u, v, w, h, d):
            if 0 <= x < 64 and 0 <= y < 64:
                r, material = region(x, y, face, row)
                im.putpixel((x, y), (r, material, 0, 255))
    return im


if __name__ == "__main__":
    im = make()
    for out in OUTS:
        os.makedirs(os.path.dirname(out), exist_ok=True)
        im.save(out)
        print(out)
