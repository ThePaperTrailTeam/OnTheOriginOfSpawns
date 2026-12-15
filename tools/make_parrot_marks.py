"""Make the gene visuals of the parrot, from design/species/parrot.md.

Usage: python3 tools/make_parrot_marks.py (from the root of the repository)

The parrot textures are 32x32, with one layout for the 5 colors, and they
use the parrot region map (make_parrot_region_map.py). A mark is a shift of
value on the colors of the variant: most marks are pale or dark with an
alpha under 255, so that they show on the gray parrot and on the red one.
The parrot on a shoulder shows the same marks. The parts:
- The head, 2x3x2, with the eye in column 0, row 0 of each side, and head2,
  2x1x4, over it. The beak, two boxes of 1x2x1. The crest, a flat feather of
  4x5.
- The body, 3x6x3. Its front face is the breast, its back face the back.
- The wings, 1x5x3, both on the same pixels. Their rows count from the
  shoulder (0) to the tip (4).
- The tail, 3x4x1. The legs, 1x2x1.
Each gene keeps to its own zone:
- The head. Creeper Hiss has a mask round the eyes, Lookout a ring on the
  eye pixels' near neighbors, outside the mask. Dance Call has the crest and
  the top of head2.
- The beak. Far Mimic.
- The body. Jungle Jewel has the back and the top. Molt Gift has the breast.
- The wings. Feather Fall has the tips, row 4 and parts of row 3. Canopy
  Speed has the long flight feathers, the back column of rows 1 to 4.
- The tail. Party Wing. The legs. Cookie Wise.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/parrot.png"
TEXTURES = ["assets/minecraft/textures/entity/parrot/parrot_" + n + ".png"
            for n in ("red_blue", "blue", "green", "yellow_blue", "grey")]

HEAD = Box(2, 2, 2, 3, 2)
HEAD2 = Box(10, 0, 2, 1, 4)
BEAKS = (Box(11, 7, 1, 2, 1), Box(16, 7, 1, 2, 1))
CREST = Box(2, 18, 0, 5, 4)
BODY = Box(2, 8, 3, 6, 3)
WING = Box(19, 8, 1, 5, 3)
TAIL = Box(22, 1, 3, 4, 1)
LEG = Box(14, 18, 1, 2, 1)
ALL = ("top", "bottom", "right", "front", "left", "back")

DARK = "#141214"
PALE = "#F4F0E4"
GOLD = "#F4C838"
GREEN = "#38C048"


def creeper_hiss():
    # A dark mask round the eyes: a band of dark feathers round each eye,
    # over the side of the head and onto the front, ragged at its back edge.
    mask = Mark(DARK, alpha=220)
    for c, r in ((1, 0), (0, 1), (1, 1)):
        put(mask, HEAD.side(c, r))
    for c in range(2):
        put(mask, [HEAD.at("front", c, 0)])
    put(mask, [HEAD2.side(0, 0)[0], HEAD2.side(0, 0)[1], HEAD2.side(1, 0)[0], HEAD2.side(1, 0)[1]])
    return [vary(mask, 0.15, 8101)]


def far_mimic():
    # A pale, bright beak: the beak goes a bright ivory, with a dark line
    # where the two halves meet.
    pale = Mark("#F8F0D8", alpha=245)
    for b in BEAKS:
        put(pale, b.cells(ALL))
    line = Mark(DARK, alpha=200)
    put(line, [BEAKS[0].at("front", 0, 0)])
    pale.pixels = {p: g for p, g in pale.pixels.items() if p not in line.pixels}
    return [vary(pale, 0.1, 8201), line]


def lookout():
    # A bright, pale ring round each eye: pale, bare skin round each eye, a
    # pixel round it on the side of the head and up onto head2. A dark edge
    # of feathers closes the ring below and behind, so that the ring also
    # reads on the pale heads (green, yellow and blue, gray).
    ring = Mark(PALE, alpha=240)
    for c, r in ((1, 0), (0, 1), (1, 1)):
        put(ring, HEAD.side(c, r))
    put(ring, [HEAD.at("front", 0, 1), HEAD.at("front", 1, 1)])
    put(ring, HEAD2.side(0, 0))
    edge = Mark(DARK, alpha=235)
    for c, r in ((0, 2), (1, 2)):
        put(edge, HEAD.side(c, r))
    put(edge, [HEAD.at("front", 0, 2), HEAD.at("front", 1, 2)])
    put(edge, HEAD2.side(1, 0) + HEAD2.side(2, 0) + HEAD2.side(3, 0))
    return [vary(ring, 0.1, 8301), vary(edge, 0.2, 8302)]


def feather_fall():
    # Wide wings with pale tips: the tips of the wings are pale, in uneven
    # feathers that reach up a row in places.
    tip = Mark(PALE, alpha=230)
    for x, y in WING.cells(("right", "left", "front", "back"), rows=(4,)) + WING.cells("bottom"):
        put(tip, (x, y))
    for x, y in WING.cells(("right", "left", "front", "back"), rows=(3,)):
        if noise100(x, y, 8401) < 50:
            put(tip, (x, y))
    return [vary(tip, 0.15, 8402)]


def party_wing():
    # A long, bright tail with a dark band: the tail goes bright and pale,
    # and a dark band crosses it near the tip.
    bright = Mark("#FFF0B0", alpha=200, order=-1)
    band = Mark(DARK, alpha=230)
    put(bright, TAIL.cells(ALL))
    for x, y in TAIL.cells(("right", "front", "left", "back"), rows=(2,)):
        put(band, (x, y))
    for x, y in TAIL.cells(("right", "front", "left", "back"), rows=(3,)):
        if noise100(x, y, 8501) < 30:
            put(band, (x, y))
    return [vary(bright, 0.15, 8502), band]


def dance_call():
    # A tall, bright crest: the crest feather goes a bright gold, and the
    # gold runs back along the top of the head.
    gold = Mark(GOLD, alpha=230)
    lit = Mark("#FFF4B0", alpha=230)
    put(gold, CREST.cells(("right", "left")))
    put(gold, HEAD2.cells("top"))
    # Dark tips on the top row of the crest, so that it reads on a yellow
    # parrot.
    tips = Mark(DARK, alpha=210)
    for face in ("right", "left"):
        x0, y0, w, h = CREST.faces[face]
        for c in range(w):
            if noise100(c, 0, 8603) < 75:
                put(tips, [(x0 + c, y0)])
    gold.pixels = {p: g for p, g in gold.pixels.items() if p not in tips.pixels}
    for x, y in list(gold.pixels):
        if noise100(x, y, 8601) < 25:
            put(lit, (x, y))
    gold.pixels = {p: g for p, g in gold.pixels.items() if p not in lit.pixels}
    lit.pixels = {p: g for p, g in lit.pixels.items() if p not in tips.pixels}
    return [vary(gold, 0.15, 8602), lit, tips]


def jungle_jewel():
    # Bright, green and gold flecks on the back: small, bright flecks of
    # green and gold over the back and the top of the body.
    green = Mark(GREEN, alpha=235)
    gold = Mark(GOLD, alpha=235)
    cells = BODY.cells(("back", "top")) + WING.cells("top") + BODY.cells(("right", "left"), cols=(2,))
    cells += WING.cells(("right", "left"), rows=(0, 1, 2))
    for x, y in cells:
        n = noise100(x, y, 8701)
        if n < 24:
            put(green, (x, y))
        elif n < 46:
            put(gold, (x, y))
    return [vary(green, 0.12, 8702), vary(gold, 0.12, 8703)]


def molt_gift():
    # Soft, loose feathers on the breast: pale, soft feathers stand out from
    # the breast in uneven tufts, with darker gaps between them.
    soft = Mark(PALE, alpha=200)
    gap = Mark(DARK, alpha=170)
    for x, y in BODY.cells("front"):
        n = noise100(x, y, 8801)
        if n < 45:
            put(soft, (x, y))
        elif n > 70:
            put(gap, (x, y))
    for x, y in BODY.cells(("right", "left"), rows=(1, 2, 3, 4, 5)):
        col = (x - 2) % 3 if x < 5 else (x - 8) % 3
        n = noise100(x, y, 8802)
        if n < 45:
            put(soft, (x, y))
        elif n > 75:
            put(gap, (x, y))
    return [vary(soft, 0.2, 8803), gap]


def canopy_speed():
    # Long, dark flight feathers: the long feathers at the back of each wing
    # are dark, and they reach down to the tip.
    dark = Mark(DARK, alpha=210)
    for x, y in WING.cells("back", rows=range(1, 5)) + WING.cells("bottom"):
        put(dark, (x, y))
    for r in range(1, 5):
        put(dark, WING.side(2, r, "front"))
        if noise100(r, 1, 8901) < 55:
            put(dark, WING.side(1, r, "front"))
    return [vary(dark, 0.15, 8902)]


def cookie_wise():
    # Dark, scaly legs: the legs go dark, with a pale scale on each.
    dark = Mark(DARK, alpha=225)
    scale = Mark("#A8A0A0", alpha=220)
    put(dark, LEG.cells(ALL))
    put(scale, [LEG.at("front", 0, 0), LEG.at("right", 0, 1), LEG.at("left", 0, 1)])
    dark.pixels = {p: g for p, g in dark.pixels.items() if p not in scale.pixels}
    return [dark, scale]


GENES = {
    "creeper_hiss": creeper_hiss, "far_mimic": far_mimic, "lookout": lookout, "feather_fall": feather_fall,
    "party_wing": party_wing, "dance_call": dance_call, "jungle_jewel": jungle_jewel, "molt_gift": molt_gift,
    "canopy_speed": canopy_speed, "cookie_wise": cookie_wise,
}
KEEP = (DARK, PALE, GOLD, GREEN, "#F8F0D8", "#FFF0B0", "#FFF4B0", "#A8A0A0")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "parrot genes", depth=0.4, keep=KEEP)
