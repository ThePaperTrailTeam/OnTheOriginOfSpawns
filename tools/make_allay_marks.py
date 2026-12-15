"""Make the gene visuals of the allay, from design/species/allay.md.

Usage: python3 tools/make_allay_marks.py (from the root of the repository)

The allay texture is 32x32, and it uses the allay region map
(make_allay_region_map.py). The marks keep the bright, soft colors of the
vanilla texture: pale marks are near white with a blue tint, and dark marks
are a deep blue, not black. The parts:
- The head, 5x5x5. Its front face has the eyes in columns 1 and 3 of rows 2
  and 3.
- The body, 3x4x2, and the cloak under it, 3x5x2. A body mark goes on both.
- The arms, 1x4x2, both on their own pixels. A mark goes on both.
- The wings, flat, 8x5, both on the same pixels.
Each gene keeps to its own zone:
- The head. Wide Search has the eyes. Note Follower has the pixels round
  the eyes. Raider Ward has row 1 of the front and of the sides.
- The body. Lullaby has the chest, the front rows 0 to 1. Twin Chime has a
  band on row 2. Phase Dodge has a soft halo on the outer pixels of the
  head and the body.
- The arms. Sky Escape colors the arms (order -1). Kin Sorter has the hands,
  row 3.
- The wings. Ghost Flight has the far edge of the wings. Shard Saver has
  flecks inside the wings.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/allay.png"
TEXTURES = ["assets/minecraft/textures/entity/allay/allay.png"]

HEAD = Box(0, 0, 5, 5, 5)
BODIES = (Box(0, 10, 3, 4, 2), Box(0, 16, 3, 5, 2))
ARMS = (Box(23, 0, 1, 4, 2), Box(23, 6, 1, 4, 2))
WING = Box(16, 14, 0, 5, 8)
SIDES = ("right", "front", "left", "back")
ALL = ("top", "bottom") + SIDES

PALE = "#F0FAFF"
DEEP = "#1E3C9A"
VIOLET = "#7A50C8"


def wide_search():
    # Large, bright eyes: each eye grows a pixel out and down, bright white
    # with a pale blue glint.
    eye = Mark("#FFFFFF", alpha=250)
    glint = Mark("#B8F0FF", alpha=240)
    for c, r in ((1, 2), (1, 3), (3, 2), (3, 3), (0, 2), (4, 2), (1, 4), (3, 4)):
        put(eye, [HEAD.at("front", c, r)])
    put(glint, [HEAD.at("front", 0, 3), HEAD.at("front", 4, 3)])
    # Deep blue pupils make the large eyes read on the pale face.
    pupil = Mark(DEEP, alpha=240)
    put(pupil, [HEAD.at("front", 1, 3), HEAD.at("front", 3, 3)])
    eye.pixels = {p: g for p, g in eye.pixels.items() if p not in pupil.pixels}
    return [eye, glint, pupil]


def kin_sorter():
    # Pale, bright tips on the hands: the ends of the arms are a bright pale,
    # as glowing finger tips.
    tip = Mark(PALE, alpha=245)
    for arm in ARMS:
        for x, y in arm.cells(SIDES, rows=(3,)) + arm.cells("bottom"):
            put(tip, (x, y))
        for x, y in arm.cells(SIDES, rows=(2,)):
            if noise100(x, y, 5101) < 40:
                put(tip, (x, y))
    return [vary(tip, 0.1, 5102)]


def twin_chime():
    # A pale, violet band round the middle: a soft, pale violet band round
    # the body, row 2, that wavers down a row at the back.
    band = Mark(VIOLET, alpha=235)
    for body in BODIES:
        for f in SIDES:
            x0, y0, w, h = body.faces[f]
            for c in range(w):
                r = 2 + (1 if f == "back" and noise100(c, 0, 5201) < 50 else 0)
                put(band, [(x0 + c, y0 + r)])
    return [vary(band, 0.12, 5202)]


def shard_saver():
    # Violet flecks on the wings: small, violet flecks over the wings, more
    # of them near the body.
    fleck = Mark("#9060D8", alpha=235)
    for x, y in WING.cells(("right", "left")):
        x0 = WING.faces["right" if x < 24 else "left"][0]
        c = x - x0
        if noise100(x, y, 5301) < 22 + 4 * (7 - c if x < 24 else c):
            put(fleck, (x, y))
    return [vary(fleck, 0.15, 5302)]


def note_follower():
    # Pale rings round the eyes: a pale blue rim round each eye, broken at
    # the bottom.
    rim = Mark("#E0F8FF", alpha=230)
    for c, r in ((0, 1), (1, 1), (2, 1), (3, 1), (4, 1), (0, 2), (2, 2), (4, 2), (0, 3), (2, 3), (4, 3)):
        put(rim, [HEAD.at("front", c, r)])
    # A soft, blue shade under the rings, so that the pale rims read.
    shade = Mark(DEEP, alpha=140)
    for c in (0, 2, 4):
        put(shade, [HEAD.at("front", c, 4)])
    return [vary(rim, 0.1, 5401), shade]


def lullaby():
    # A pale, soft patch on the chest: a round, soft patch of pale on the
    # chest, fading at its edge.
    pale = Mark(PALE, alpha=220)
    edge = Mark(PALE, alpha=120)
    for body in BODIES:
        put(pale, [body.at("front", 1, 0), body.at("front", 1, 1), body.at("front", 0, 1), body.at("front", 2, 1)])
        put(edge, [body.at("front", 0, 0), body.at("front", 2, 0), body.at("front", 1, 2)])
    return [vary(pale, 0.1, 5501), edge]


def ghost_flight():
    # Long, thin wings with clear edges: the far edge of each wing is a
    # clear, near white line, with gaps, and the near part of the wing is
    # thin and pale.
    edge = Mark(PALE, alpha=240)
    thin = Mark(PALE, alpha=120)
    for f in ("right", "left"):
        x0, y0, w, h = WING.faces[f]
        far = 0 if f == "right" else w - 1
        for r in range(h):
            put(edge, [(x0 + far, y0 + r)])
            if noise100(r, 1, 5601) < 50:
                put(edge, [(x0 + abs(far - 1), y0 + r)])
        for c in range(w):
            if noise100(c, 2, 5602) < 70:
                put(edge, [(x0 + c, y0 + h - 1)])
        for c in range(w):
            for r in range(h - 1):
                if noise100(c, r, 5603) < 30:
                    put(thin, [(x0 + c, y0 + r)])
    thin.pixels = {p: g for p, g in thin.pixels.items() if p not in edge.pixels}
    return [vary(edge, 0.1, 5604), thin]


def phase_dodge():
    # A faint, pale outline: a soft, broken halo of pale on the outer pixels
    # of the head and the body, as the allay starts to fade. It has gaps, and
    # its strength changes from pixel to pixel.
    halo = Mark(PALE, alpha=200)
    faint = Mark(PALE, alpha=110)
    for box in (HEAD,) + BODIES:
        for f in SIDES:
            x0, y0, w, h = box.faces[f]
            for c in range(w):
                for r in range(h):
                    if c in (0, w - 1) or r in (0, h - 1):
                        n = noise100(x0 + c, y0 + r, 5701)
                        if n < 40:
                            put(halo, [(x0 + c, y0 + r)])
                        elif n < 70:
                            put(faint, [(x0 + c, y0 + r)])
    return [vary(halo, 0.2, 5702), faint]


def raider_ward():
    # A dark blue band across the brow: a deep blue band crosses the brow
    # over the eyes and runs back round the head. It wavers between row 1
    # and row 0, dips to row 2 over the nose, has a few gaps, and its top
    # edge is soft.
    band = Mark(DEEP, alpha=230)
    soft = Mark(DEEP, alpha=110)
    cells = [("front", c) for c in range(5)] + [("back", c) for c in range(5)]
    for f, c in cells:
        r = 1 if noise100(c, len(f), 5803) < 70 else 0
        if noise100(c, len(f), 5804) < 90:
            put(band, [HEAD.at(f, c, r)])
        put(soft, [HEAD.at(f, c, 0 if r == 1 else 1)])
    for c in range(5):
        r = 1 if noise100(c, 9, 5805) < 65 else 2
        for side in (0, 1):
            if noise100(c, side, 5806) < 88:
                put(band, [HEAD.side(c, r)[side]])
            put(soft, [HEAD.side(c, r - 1)[side]])
    put(band, [HEAD.at("front", 2, 2)])
    soft.pixels = {p: g for p, g in soft.pixels.items() if p not in band.pixels}
    return [vary(band, 0.2, 5802), soft]


def sky_escape():
    # Dark blue arms: the arms go a deep blue, a little lighter at the top.
    deep = Mark(DEEP, alpha=210, order=-1)
    lit = Mark("#4A6ACC", alpha=200, order=-1)
    for arm in ARMS:
        for x, y in arm.cells(ALL):
            put(lit if y - arm.faces["right"][1] == 0 or (x, y) in arm.cells("top") else deep, (x, y))
    return [vary(deep, 0.15, 5901), lit]


GENES = {
    "wide_search": wide_search, "kin_sorter": kin_sorter, "twin_chime": twin_chime, "shard_saver": shard_saver,
    "note_follower": note_follower, "lullaby": lullaby, "ghost_flight": ghost_flight,
    "phase_dodge": phase_dodge, "raider_ward": raider_ward, "sky_escape": sky_escape,
}
KEEP = (PALE, DEEP, VIOLET, "#FFFFFF", "#B8F0FF", "#E0F8FF", "#9060D8", "#4A6ACC")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "allay genes", depth=0.4, keep=KEEP)
