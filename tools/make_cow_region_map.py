"""Make the cow region map.

Usage: python3 tools/make_cow_region_map.py (from the root of the repository)

The cow textures (textures/entity/cow/cow_temperate.png, cow_warm.png,
cow_cold.png, mooshroom_red.png, and mooshroom_brown.png) are 64x64, with
one layout. The calves use their own models and textures. This map is for
the adult. The three cow models share most parts:
- head: the head, 8x8x6 at uv (0, 0), and the muzzle, 6x3x1 at uv (1, 33).
  The cold cow has its muzzle at uv (9, 33).
- the horns. CowModel (the temperate cow and the mooshroom): 1x3x1, both at
  uv (22, 0). WarmCowModel: 4x2x2 at uv (27, 0) and 2x2x2 at uv (39, 0) on
  each side. ColdCowModel: 2x6x2 at uv (0, 32) and (0, 40).
- body: 12x18x10 at uv (18, 4), and the udder, 4x6x1 at uv (52, 0). The
  body turns by 90 degrees round x. So its back face is the back of the cow,
  its front face is the belly, its top face is the chest, and its bottom
  face is the rump. The cold cow also has a coat of fur over the body: the
  same box, 0.5 pixel larger, at uv (20, 32).
- the four legs, 4x12x4, all at uv (0, 16).
The horns of the cold cow use some pixels of the muzzle of the other cows.
The map gives those pixels to the muzzle.

The design uses the regions head, horns, body, udder, and legs. The map
uses these region ids of the humanoid map:
- face (1): the front of the head, and the muzzle. scalp (2): the other
  faces of the head.
- arms (4): the horns, with the material bone (4).
- torso (3): the body and the coat of the cold cow. hands (5): the udder.
- legs (6), lower legs (7), and feet (8): rows 0 to 5 of the legs and the
  top, rows 6 to 10, and the hooves, row 11 and the bottom.
The material is skin (1), bone (4) on the horns, and eyes (3) on the eyes.
Red is the region id. Green is the material id. Blue is 0. A pixel with
alpha 0 is not used.
This script needs Pillow.
"""
import os

from bred_marks import Box, leg_rule, region_image
from make_region_map import ARMS, FACE, HANDS, SCALP, TORSO

OUT = "src/main/resources/assets/originofspawns/textures/region/cow.png"

SKIN, EYES, BONE = 1, 3, 4

HEAD = Box(0, 0, 8, 8, 6)
MUZZLE = Box(1, 33, 6, 3, 1)
COLD_MUZZLE = Box(9, 33, 6, 3, 1)
HORN = Box(22, 0, 1, 3, 1)
WARM_HORN = Box(27, 0, 4, 2, 2)
WARM_HORN_TIP = Box(39, 0, 2, 2, 2)
COLD_HORNS = (Box(0, 32, 2, 6, 2), Box(0, 40, 2, 6, 2))
BODY = Box(18, 4, 12, 18, 10)
COAT = Box(20, 32, 12, 18, 10)
UDDER = Box(52, 0, 4, 6, 1)
LEG = Box(0, 16, 4, 12, 4)

# The eyes: two pixels wide and two high, in rows 2 and 3 of the face.
EYE_PIXELS = {(x, y) for x in (6, 7, 12, 13) for y in (8, 9)}


def make():
    head = lambda f, r: FACE if f == "front" else SCALP
    parts = [(b, lambda f, r: ARMS, BONE) for b in COLD_HORNS + (HORN, WARM_HORN, WARM_HORN_TIP)]
    parts += [
        (HEAD, head, SKIN),
        (MUZZLE, lambda f, r: FACE, SKIN),
        (COLD_MUZZLE, lambda f, r: FACE, SKIN),
        (BODY, lambda f, r: TORSO, SKIN),
        (COAT, lambda f, r: TORSO, SKIN),
        (UDDER, lambda f, r: HANDS, SKIN),
        (LEG, leg_rule(12), SKIN),
    ]
    return region_image(64, 64, parts, EYE_PIXELS)


if __name__ == "__main__":
    im = make()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print(OUT)
