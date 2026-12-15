"""Make the gene visuals of the bat, from design/species/bat.md.

Usage: python3 tools/make_bat_marks.py (from the root of the repository)

The bat texture is 32x32, and it uses the bat region map
(make_bat_region_map.py). The bat is small and dark, so each mark uses a
pale value, or a dark value with a pale edge, to show at game scale. The
parts:
- The body, 3x5x2. Its front face is the belly, its back face the back, and
  its top face the neck.
- The head, 4x3x2. Its front face has the eyes and the nose in row 1.
- The ears: flat, 3x5 each, with a front and a back face.
- The wings: flat, 2x7, and their tips, 6x8. The two wings share no pixels,
  but each mark goes on both. Each wing has a front and a back face.
- The feet: flat, 3x2.
Each gene keeps to its own zone:
- The ears. Sonar Ping has the insides.
- The head. Wall Sense has the nose, row 1 and 2 of the middle of the
  front. Colony Alarm pales the face round it (order -1).
- The body. Huddle Roost has the neck and the top row of the body. Guano
  Drop has the belly. Deep Roost has the back. Mushroom Bed has flecks on the
  sides and the head.
- The wings. Phantom Wing colors the wings (order -1). Membrane Dart has the
  outer edges of the tips. Zig Flight has bars across the middle of the
  tips.
- The feet. Tight Grip has the feet.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/bat.png"
TEXTURES = ["assets/minecraft/textures/entity/bat/bat.png"]

BODY = Box(0, 0, 3, 5, 2)
HEAD = Box(0, 7, 4, 3, 2)
EARS = (Box(1, 15, 3, 5, 0), Box(8, 15, 3, 5, 0))
WINGS = (Box(12, 0, 2, 7, 0), Box(12, 7, 2, 7, 0))
TIPS = (Box(16, 0, 6, 8, 0), Box(16, 8, 6, 8, 0))
FEET = Box(16, 16, 3, 2, 0)
FLAT = ("front", "back")

PALE = "#E0D0C8"
PINK = "#D8A8A8"
DARK = "#140E0E"
BROWN = "#A0683C"
BLUE_GRAY = "#6A7890"


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 32 and 0 <= y < 32]


def sonar_ping():
    # Tall ears with pale insides: the inside of each ear is a pale pink,
    # widest at its base and thin at the tip.
    pale = Mark(PINK, alpha=235)
    for ear in EARS:
        for face in FLAT:
            for c, r in ((1, 1), (1, 2), (1, 3), (0, 3), (2, 3), (1, 4), (0, 4), (2, 2)):
                put(pale, ok([ear.at(face, c, r)]))
    return [vary(pale, 0.15, 6101)]


def wall_sense():
    # A wide, folded nose leaf: a pale, pink leaf of skin over the nose,
    # wide at its base, with a dark fold in its middle.
    leaf = Mark(PINK, alpha=240)
    fold = Mark(DARK, alpha=200)
    put(leaf, [HEAD.at("front", 1, 1), HEAD.at("front", 2, 1), HEAD.at("front", 1, 2), HEAD.at("front", 2, 2),
               HEAD.at("front", 0, 2), HEAD.at("front", 3, 2)])
    put(leaf, [HEAD.at("front", 1, 0), HEAD.at("front", 2, 0)])
    put(fold, [HEAD.at("front", 2, 1)])
    leaf.pixels = {p: g for p, g in leaf.pixels.items() if p not in fold.pixels}
    return [vary(leaf, 0.15, 6201), fold]


def tight_grip():
    # Dark, strong feet: the feet go black and thick, with pale claws at
    # their tips.
    dark = Mark(DARK, alpha=240)
    claw = Mark(PALE, alpha=240)
    for face in FLAT:
        put(dark, ok(FEET.cells(face, rows=(0,))))
        put(claw, ok([FEET.at(face, c, 1) for c in range(3)]))
    put(dark, ok(BODY.cells("bottom")))
    return [dark, vary(claw, 0.1, 6301)]


def deep_roost():
    # Long, dark fur on the back: the back is a deep black, and long strands
    # with pale, frosted tips hang down over it and over the back of the
    # head, so that the long fur reads on the dark bat.
    dark = Mark(DARK, alpha=230)
    tip = Mark("#B0A098", alpha=230)
    for x, y in BODY.cells("back") + HEAD.cells("back") + BODY.cells(("right", "left"), cols=(0,)):
        put(dark, (x, y))
    for c in range(3):
        for r in (2, 4) if c != 1 else (1, 3):
            put(tip, [BODY.at("back", c, r)])
    for c in (0, 2, 3):
        put(tip, [HEAD.at("back", c, 2)])
    for side in ("right", "left"):
        put(tip, [BODY.at(side, 0, 3)])
    dark.pixels = {p: g for p, g in dark.pixels.items() if p not in tip.pixels}
    return [vary(dark, 0.2, 6401), tip]


def membrane_dart():
    # Long, thin wings with pale edges: the outer edge of each wing tip, and
    # its low edge, are pale, as thin skin against the light.
    edge = Mark(PALE, alpha=230)
    for i, tip in enumerate(TIPS):
        for face in FLAT:
            x0, y0, w, h = tip.faces[face]
            # The outer edge is the far column from the body: column 0 of the
            # right wing tip, and the last column of the left wing tip.
            outer = 0 if (i == 0) == (face == "front") else w - 1
            for r in range(h):
                put(edge, ok([(x0 + outer, y0 + r)]))
            for c in range(w):
                if noise100(c, 7, 6501 + i) < 70:
                    put(edge, ok([(x0 + c, y0 + h - 1)]))
    return [vary(edge, 0.15, 6502)]


def zig_flight():
    # Dark bars across the wing tips: two dark bars cross each wing tip,
    # with a pale line beside each, so that they read on the dark wing.
    bar = Mark(DARK, alpha=240)
    line = Mark("#B8A8A0", alpha=210)
    for tip in TIPS:
        for face in FLAT:
            x0, y0, w, h = tip.faces[face]
            for r0 in (2, 5):
                for c in range(w):
                    r = r0 + (1 if noise100(c, r0, 6601) < 25 else 0)
                    put(bar, ok([(x0 + c, y0 + r)]))
                    put(line, ok([(x0 + c, y0 + r - 1)]))
    line.pixels = {p: g for p, g in line.pixels.items() if p not in bar.pixels}
    return [bar, vary(line, 0.15, 6602)]


def phantom_wing():
    # Blue-gray wings with pale, ragged edges, as of a phantom: the wings go
    # a cold blue-gray, and their low edges are pale and torn.
    blue = Mark(BLUE_GRAY, alpha=210, order=-1)
    rag = Mark("#C8D4E0", alpha=230)
    for b in WINGS + TIPS:
        for face in FLAT:
            put(blue, ok(b.cells(face)))
    for tip in TIPS:
        for face in FLAT:
            x0, y0, w, h = tip.faces[face]
            for c in range(w):
                depth = 1 + noise100(c, 0, 6701) % 2
                for r in range(h - depth, h):
                    put(rag, ok([(x0 + c, y0 + r)]))
    return [vary(blue, 0.2, 6702), vary(rag, 0.2, 6703)]


def guano_drop():
    # A round, pale belly: a round, pale patch on the belly, fading at its
    # edge.
    pale = Mark(PALE, alpha=230)
    edge = Mark(PALE, alpha=130)
    for c, r in ((1, 1), (0, 2), (1, 2), (2, 2), (1, 3), (0, 3), (2, 3)):
        put(pale, [BODY.at("front", c, r)])
    for c, r in ((0, 1), (2, 1), (1, 4)):
        put(edge, [BODY.at("front", c, r)])
    return [vary(pale, 0.12, 6801), edge]


def mushroom_bed():
    # Brown flecks on the fur: small flecks of bright, mushroom brown over
    # the sides of the body and the head.
    fleck = Mark(BROWN, alpha=235)
    for x, y in BODY.cells(("right", "left", "back", "front")) + HEAD.cells(("right", "left", "back", "top")):
        if noise100(x, y, 6901) < 30:
            put(fleck, (x, y))
    return [vary(fleck, 0.15, 6902)]


def huddle_roost():
    # A pale collar of fur on the neck: a ragged, pale ruff round the neck,
    # on the top of the body, the top row of its sides, and the low row of
    # the back of the head.
    collar = Mark(PALE, alpha=230)
    put(collar, BODY.cells("top"))
    for x, y in BODY.cells(("right", "front", "left", "back"), rows=(0,)):
        put(collar, (x, y))
    for x, y in BODY.cells(("right", "front", "left", "back"), rows=(1,)):
        if noise100(x, y, 7001) < 40:
            put(collar, (x, y))
    put(collar, HEAD.cells("bottom"))
    return [vary(collar, 0.15, 7002)]


def colony_alarm():
    # A pale, short face: the face goes pale round the eyes and the nose,
    # paler at the cheeks.
    pale = Mark(PALE, alpha=170, order=-1)
    for c in range(4):
        for r in range(3):
            if (c, r) not in ((0, 1), (3, 1)):
                put(pale, [HEAD.at("front", c, r)])
    for r in (0, 2):
        put(pale, HEAD.side(0, r))
    return [vary(pale, 0.12, 7101)]


GENES = {
    "sonar_ping": sonar_ping, "wall_sense": wall_sense, "tight_grip": tight_grip, "deep_roost": deep_roost,
    "membrane_dart": membrane_dart, "zig_flight": zig_flight, "phantom_wing": phantom_wing,
    "guano_drop": guano_drop, "mushroom_bed": mushroom_bed, "huddle_roost": huddle_roost,
    "colony_alarm": colony_alarm,
}
KEEP = (PALE, PINK, DARK, BROWN, BLUE_GRAY, "#C8D4E0", "#B8A8A0", "#B0A098")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "bat genes", depth=0.4, keep=KEEP)
