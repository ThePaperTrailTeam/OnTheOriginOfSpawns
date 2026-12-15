"""Make the gene visuals of the cod, from design/species/cod.md.

Usage: python3 tools/make_cod_marks.py (from the root of the repository)

The cod texture is 32x32, and it uses the cod region map
(make_fish_region_map.py). The cod is small, so each mark covers a wide part
of its region. The parts:
- The body, 2x4x7. On a side, the script counts the columns from the head
  (0) to the tail (6), and the rows from the back (0) to the belly (3). Its
  top face is the back, and its bottom face the belly.
- The head, 2x4x3, and the nose, 2x3x1, in front of it. On a side of the
  head, the columns count from the nose (0) to the body (2). The eye is in
  row 1, column 1.
- The side fins, 2x2 each, the top fin, 6x1, and the tail fin, 4x4. Each
  fin is flat. Only one face of each fin has pixels, and the game draws it
  from both sides.
Each gene keeps to its own zone, so that the marks stack:
- The back. Cold Blood has spots on the top and row 0 of the sides.
  Countershade darkens the back and pales the belly (order -1).
- The sides. Tight School has the side line, row 2. Kelp Hide has mottles
  on rows 1 and 2, behind the side line.
- The belly. Flash Turn has the bottom and row 3 of the sides.
- The head. Deep Diver darkens the head and the nose (order -1). Gulp Air
  has the gill covers, the back column of the head sides.
- The fins. Bait Ball has the pale edges of the side fins and of the top
  fin. Flop Back darkens the side fins (order -1).
- The tail. Quick Fin darkens the tail fin, darkest at its tips.
This script needs Pillow.
"""
from bred_marks import Box, Mark, blob, noise100, put, soft, vary, write_species

REGION_MAP = "originofspawns:textures/region/cod.png"
TEXTURES = ["assets/minecraft/textures/entity/fish/cod.png"]

BODY = Box(0, 0, 2, 4, 7)
HEAD = Box(11, 0, 2, 4, 3)
NOSE = Box(0, 0, 2, 3, 1)
RIGHT_FIN = Box(22, 1, 2, 0, 2)
LEFT_FIN = Box(22, 4, 2, 0, 2)
TAIL = Box(22, 3, 0, 4, 4)
TOP_FIN = Box(20, -6, 0, 1, 6)
ALL = ("top", "bottom", "right", "front", "left", "back")

DARK = "#3E3428"
PALE = "#ECE4D0"
SILVER = "#E8ECF0"
BLUE_GRAY = "#5A6A7E"
OLIVE = "#6A7038"


def side(c, r):
    """Both sides of the body at column c (from the head) and row r (from the back)."""
    return BODY.side(c, r)


def head_side(c, r):
    return HEAD.side(c, r)


def fins():
    return [p for f in (RIGHT_FIN, LEFT_FIN) for p in f.cells(("top", "bottom")) if 0 <= p[1] < 32]


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 32 and 0 <= y < 32]


def tight_school():
    # A pale stripe along the side line: a pale line runs along each side
    # from the gill to the tail, on row 2. It wanders up a row in places,
    # and a dark edge lies over it.
    line = Mark(PALE, alpha=235)
    edge = Mark(DARK, alpha=150)
    for c in range(7):
        r = 2 if noise100(c, 0, 5001) < 75 else 1
        put(line, side(c, r))
        if r == 2 and noise100(c, 1, 5002) < 60:
            put(edge, side(c, 1))
    for c in (1, 2):
        put(line, head_side(c, 2))
    return [vary(line, 0.15, 5003), edge]


def bait_ball():
    # Pale edges on the side fins: the outer pixels of the side fins and the
    # top of the top fin go pale, as a rim of light.
    rim = Mark(PALE, alpha=240)
    for f in (RIGHT_FIN, LEFT_FIN):
        put(rim, ok([f.at("bottom", c, 1) for c in range(2)] + [f.at("bottom", 1, 0)]))
        put(rim, ok([f.at("top", c, 1) for c in range(2)] + [f.at("top", 1, 0)]))
    put(rim, ok(TOP_FIN.cells(("right", "left"))))
    return [rim]


def quick_fin():
    # A long, dark tail fin: the tail fin goes dark, darkest at its tips,
    # with a few lighter rays.
    dark = Mark(DARK, alpha=200)
    tip = Mark("#241C16", alpha=230)
    for x, y in ok(TAIL.cells(("right", "left"))):
        col = (x - 22) % 4
        if col >= 2 and noise100(x, y, 5101) < 80:
            put(tip, (x, y))
        elif noise100(x, y, 5102) < 85:
            put(dark, (x, y))
    return [vary(dark, 0.2, 5103), tip]


def flash_turn():
    # A bright, silver belly: the belly and the low row of the sides are a
    # bright silver, lit in specks.
    silver = Mark(SILVER, alpha=235)
    glint = Mark("#FFFFFF", alpha=240)
    put(silver, BODY.cells("bottom") + HEAD.cells("bottom"))
    for c in range(7):
        put(silver, side(c, 3))
        if noise100(c, 2, 5201) < 30:
            put(silver, side(c, 2))
    for c in range(3):
        put(silver, head_side(c, 3))
    for x, y in list(silver.pixels):
        if noise100(x, y, 5202) < 18:
            put(glint, (x, y))
    silver.pixels = {p: g for p, g in silver.pixels.items() if p not in glint.pixels}
    return [vary(silver, 0.15, 5203), glint]


def cold_blood():
    # Blue-gray spots on the back: round, blue-gray spots over the back and
    # down onto the top row of the sides, of uneven size.
    spot = Mark(BLUE_GRAY, alpha=230)
    for c, r in ((0, 1), (1, 4), (0, 6), (1, 2)):
        put(spot, [BODY.at("top", c, r)])
    put(spot, BODY.at("top", 1, 5))
    for c in (1, 3, 4, 6):
        put(spot, side(c, 0))
    put(spot, side(3, 1) + side(5, 0))
    put(spot, [HEAD.at("top", 0, 1)])
    return [vary(spot, 0.2, 5301)]


def deep_diver():
    # A dark, wide head: the head and the nose go dark, darkest on top, and
    # the dark spreads back a column onto the body.
    dark = Mark(DARK, alpha=190, order=-1)
    fade = Mark(DARK, alpha=110, order=-1)
    for x, y in HEAD.cells(ALL) + NOSE.cells(ALL):
        if (x, y) not in ((12, 4), (17, 4)):
            put(dark, (x, y))
    for r in range(3):
        put(fade, side(0, r))
    put(fade, [BODY.at("top", c, 0) for c in range(2)])
    return [vary(dark, 0.2, 5401), fade]


def countershade():
    # A dark back that fades into a pale belly: the back and the top row of
    # the sides are dark, the middle rows fade, and the belly is pale.
    dark = Mark(DARK, alpha=200, order=-1)
    mid = Mark(DARK, alpha=100, order=-1)
    pale = Mark(PALE, alpha=170, order=-1)
    put(dark, BODY.cells("top") + HEAD.cells("top"))
    for c in range(7):
        put(dark, side(c, 0))
        put(mid if noise100(c, 1, 5501) < 70 else dark, side(c, 1))
        put(pale, side(c, 3))
    for c in range(3):
        put(dark, head_side(c, 0))
        put(pale, head_side(c, 3))
    put(pale, BODY.cells("bottom"))
    return [vary(dark, 0.2, 5502), mid, vary(pale, 0.15, 5503)]


def kelp_hide():
    # Olive green mottles on the sides: soft, olive blotches on the middle
    # of the sides, behind the gills, of uneven shape.
    olive = Mark(OLIVE, alpha=220)
    for side_n in (0, 1):
        for c, r in blob(3.0 + side_n, 1.5, 1.4, 0.9, 5601 + side_n) + blob(5.5, 1.0, 0.9, 0.8, 5603 + side_n):
            if 0 <= c <= 6 and 1 <= r <= 2:
                put(olive, [BODY.side(c, r)[side_n]])
    return [vary(olive, 0.25, 5605)]


def gulp_air():
    # Pale, wide gill covers: a pale crescent at the back of each side of the
    # head. It is two columns wide at its middle, and it thins and fades at
    # its top and its bottom. A dark slit of the gill lies behind it.
    pale = Mark(PALE, alpha=235)
    thin = Mark(PALE, alpha=140)
    slit = Mark(DARK, alpha=200)
    for r in (1, 2):
        put(pale, head_side(2, r) + head_side(1, r))
    put(thin, head_side(2, 0) + head_side(2, 3))
    put(slit, side(0, 1) + side(0, 2))
    return [vary(pale, 0.12, 5701), thin, slit]


def flop_back():
    # Thick, dark side fins: the side fins go dark all over, with a darker
    # base where they join the body.
    dark = Mark(DARK, alpha=225, order=-1)
    base = Mark("#241C16", alpha=230)
    put(dark, fins())
    for f in (RIGHT_FIN, LEFT_FIN):
        put(base, ok([f.at("bottom", 0, 0), f.at("top", 0, 0)]))
    put(base, side(1, 3))
    return [vary(dark, 0.2, 5801), base]


GENES = {
    "tight_school": tight_school, "bait_ball": bait_ball, "quick_fin": quick_fin, "flash_turn": flash_turn,
    "cold_blood": cold_blood, "deep_diver": deep_diver, "countershade": countershade, "kelp_hide": kelp_hide,
    "gulp_air": gulp_air, "flop_back": flop_back,
}
KEEP = (DARK, PALE, SILVER, "#FFFFFF", "#241C16", BLUE_GRAY)


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "cod genes", depth=0.5, keep=KEEP)
