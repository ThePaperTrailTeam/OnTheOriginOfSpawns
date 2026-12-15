"""Make the model of the finch, from design/species/finch.md.

Usage: python3 tools/make_finch_model.py (from the root of the repository)

The finch is a new mob, so code makes its model. The script writes two
files in the same format:
- assets/originofspawns/entity_models/finch.json, the adult.
- assets/originofspawns/entity_models/finch_baby.json, the baby.

The format:
- "texture_width" and "texture_height": 32 and 32.
- "bones": a list of bones. Each bone has a "name", a "parent" (or none for
  the root), a "pivot" in the space of its parent, a "rotation" in degrees
  (x, y, z), and a list of "cubes". A cube has a "uv", a "from" in the space
  of its bone, a "size", and a "mirror". The units are pixels, 1/16 of a
  block. y points down, and the feet are at y 24, as in a vanilla model.
  The finch looks to -z.
- "beaks": the names of the 6 beak bones. The model shows only the bone of
  the beak of the finch, and its child bones. The other beak bones are
  hidden. The name of a beak bone is the id of its gene.

The parts, in pixels (width x height x length):
- head 3x3x3. The eye is 1 pixel, in the texture, in the middle row of each
  side, one pixel back from the front.
- body 3x3x5. tail 2x1x3, at 20 degrees down. wings 1x2x4, on the sides of
  the body. legs 1x2x1.
- 6 beaks on the front of the head. Each one is a child bone of the head,
  so it turns with the head. The cactus beak has a child bone for its tip,
  which bends down by 20 degrees.

The baby has a head of the same size, a body of half the length, and each
beak at half the length. Its boxes are the boxes of the adult, with an
inflate that shrinks them on z, so that the baby uses the UV of the adult.
The texture of a variant serves the adult and the baby.

The texture tool (make_finch_textures.py) paints the boxes at the UV of
this file.
This script needs no library.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/entity_models")

# The UV of each box: (u, v, width, height, length). A box takes
# 2 * (width + length) x (length + height) pixels of the texture.
HEAD = (0, 0, 3, 3, 3)
TAIL = (12, 0, 2, 1, 3)
LEG = (22, 0, 1, 2, 1)
BODY = (0, 6, 3, 3, 5)
WING = (16, 6, 1, 2, 4)
# The beaks. The two parts of each beak: the base (or the shaft), and the
# tip (or the hook, or the needle).
GROUND_BASE = (0, 14, 2, 2, 1)
GROUND_TIP = (6, 14, 1, 1, 1)
LARGE_BASE = (10, 14, 2, 3, 1)
LARGE_TIP = (16, 14, 1, 2, 1)
CACTUS_SHAFT = (20, 14, 1, 1, 2)
CACTUS_TIP = (26, 14, 1, 1, 1)
WARBLER_SHAFT = (0, 18, 1, 1, 2)
TREE_BASE = (6, 18, 2, 2, 1)
TREE_HOOK = (12, 18, 1, 2, 1)
VAMPIRE_BASE = (16, 18, 1, 2, 1)
VAMPIRE_NEEDLE = (20, 18, 1, 1, 2)

BEAKS = ["ground_beak", "large_ground_beak", "cactus_beak", "warbler_beak", "tree_beak", "vampire_beak"]

# The pivots in the space of the model. The head pivot is the middle of the
# bottom of the head. The front face of the head is at z -4.5, and its rows
# are y 17 (top), 18 (middle), and 19 (bottom).
HEAD_PIVOT = (0, 20, -3)
FRONT = -1.5  # The front face of the head, in the space of the head.


def cube(box, at, size=None, mirror=False, inflate=(0, 0, 0)):
    u, v, w, h, d = box
    return {"uv": [u, v], "from": list(at), "size": list(size or (w, h, d)), "inflate": list(inflate),
            "mirror": mirror}


def bone(name, parent, pivot, cubes, rotation=(0, 0, 0)):
    return {"name": name, "parent": parent, "pivot": list(pivot), "rotation": list(rotation), "cubes": cubes}


def beak_bones(scale):
    """Return the 6 beak bones, children of the head. scale is the length of
    the beaks: 1 for the adult, 0.5 for the baby.

    In the space of the head, x is across, y is down from the pivot (the top
    row of the head is y -3, the middle row -2, the bottom row -1), and z is
    to the back. A beak part of length n starts at the front face and goes
    forward to -z.
    """
    top, mid, low = -3, -2, -1

    def part(box, x0, y0, z_front, length, thin=False):
        # A part whose back face is at z_front, and which reaches
        # length * scale forward of it. The box keeps its whole length, so
        # that its UV stays on whole pixels: for the baby, it shrinks on z
        # to half the length. A thin part is a box of 1 x 1 that shrinks by
        # 0.25 on each side in x and in y, to 0.5 x 0.5.
        shrink = -length * (1 - scale) / 2
        return cube(box, (x0, y0, z_front - length - shrink), None,
                    inflate=(-0.25 if thin else 0, -0.25 if thin else 0, shrink))

    f = FRONT
    s = scale
    out = [
        # Ground Beak: a base of 2 wide x 2 high x 1 long on the middle and
        # the bottom rows, and a tip of 1 x 1 x 1 on the middle row.
        bone("ground_beak", "head", (0, 0, 0), [
            part(GROUND_BASE, -1, mid, f, 1),
            part(GROUND_TIP, -0.5, mid, f - s, 1)]),
        # Large Ground Beak: a base of 2 x 3 x 1, as high as the head, and a
        # tip of 1 x 2 x 1 on the top and the middle rows.
        bone("large_ground_beak", "head", (0, 0, 0), [
            part(LARGE_BASE, -1, top, f, 1),
            part(LARGE_TIP, -0.5, top, f - s, 1)]),
        # Cactus Beak: a shaft of 1 x 1 x 2 on the middle row, and a tip of
        # 1 x 1 x 1 on a child bone that bends down by 20 degrees.
        bone("cactus_beak", "head", (0, 0, 0), [part(CACTUS_SHAFT, -0.5, mid, f, 2)]),
        bone("cactus_beak_tip", "cactus_beak", (0, mid, f - 2 * s), [part(CACTUS_TIP, -0.5, 0, 0, 1)],
             rotation=(20, 0, 0)),
        # Warbler Beak: a shaft of 0.5 x 0.5 x 2 in the middle of the middle
        # row. The texture gives it a dark tip pixel.
        bone("warbler_beak", "head", (0, 0, 0), [part(WARBLER_SHAFT, -0.5, mid, f, 2, thin=True)]),
        # Tree Beak: a base of 2 x 2 x 1 on the top and the middle rows, and
        # a dark hook of 1 x 2 x 1 in front of it on the middle and the bottom
        # rows.
        bone("tree_beak", "head", (0, 0, 0), [
            part(TREE_BASE, -1, top, f, 1),
            part(TREE_HOOK, -0.5, mid, f - s, 1)]),
        # Vampire Beak: a base of 1 x 2 x 1 on the middle and the bottom
        # rows, and a needle of 0.5 x 0.5 x 2 in the middle of the middle row.
        bone("vampire_beak", "head", (0, 0, 0), [
            part(VAMPIRE_BASE, -0.5, mid, f, 1),
            part(VAMPIRE_NEEDLE, -0.5, mid, f - s, 2, thin=True)]),
    ]
    return out


def model(baby):
    # The baby body and wings are half as long: the boxes of the adult, which
    # shrink on z, so that the baby uses the UV of the adult.
    body_len = 2.5 if baby else 5
    body_shrink = -1.25 if baby else 0
    wing_shrink = -0.75 if baby else 0
    # The body: 3 wide, 3 high, from y 19 to 22. Its pivot is the middle of
    # its top. The head sits on its front.
    bones = [
        bone("body", None, (0, 19, 0), [cube(BODY, (-1.5, 0, -2.5), inflate=(0, 0, body_shrink))]),
        bone("head", None, (0, 20, -body_len / 2 - 0.5), [cube(HEAD, (-1.5, -3, -1.5))]),
        # The tail leaves the back of the body, at its top, and goes down by
        # 20 degrees.
        bone("tail", None, (0, 19.5, body_len / 2 - 0.5), [cube(TAIL, (-1, 0, 0))], rotation=(-20, 0, 0)),
        # The wings lie on the sides of the body, from its top.
        bone("right_wing", None, (-1.5, 19.2, -body_len / 2 + 0.5),
             [cube(WING, (-1, 0, wing_shrink), inflate=(0, 0, wing_shrink))]),
        bone("left_wing", None, (1.5, 19.2, -body_len / 2 + 0.5),
             [cube(WING, (0, 0, wing_shrink), mirror=True, inflate=(0, 0, wing_shrink))]),
        bone("right_leg", None, (-1, 22, 0), [cube(LEG, (-0.5, 0, -0.5))]),
        bone("left_leg", None, (1, 22, 0), [cube(LEG, (-0.5, 0, -0.5), mirror=True)]),
    ]
    bones += beak_bones(0.5 if baby else 1)
    return {"texture_width": 32, "texture_height": 32, "beaks": BEAKS, "bones": bones}


def main():
    os.makedirs(OUT, exist_ok=True)
    for name, baby in (("finch", False), ("finch_baby", True)):
        path = os.path.join(OUT, name + ".json")
        with open(path, "w") as f:
            json.dump(model(baby), f, indent="\t")
            f.write("\n")
        print(path)


if __name__ == "__main__":
    main()
