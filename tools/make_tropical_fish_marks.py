"""Make the gene visuals of the tropical fish, from design/species/tropical_fish.md.

Usage: python3 tools/make_tropical_fish_marks.py (from the root of the repository)

The tropical fish has 2 shapes, each with a base texture and 6 pattern
textures, 32x32. The game colors the base with the base color and the
pattern with the pattern color. The two shapes use apart parts of the
texture, so one mark texture serves both. The marks use the tropical fish
region map (make_fish_region_map.py). They go over the pattern, and most
have an alpha under 255, so that the colors of the fish show through.
The parts:
- Shape a (small): the body, 2x3x6 at uv (0, 0). On a side, the columns
  count from the head (0) to the tail (5), and the rows from the back (0)
  to the belly (2). The eye is in column 0, row 1. The tail fin is at uv
  (22, -6), the top fin at uv (10, -5).
- Shape b (large): the body, 2x6x6 at uv (0, 20). The eye is in column 1,
  row 3. The tail fin is at uv (21, 16), the top fin at uv (20, 11), and the
  bottom fin at uv (20, 21).
- Both shapes: the side fins, 2x2, at uv (2, 12) and (2, 16).
Each gene keeps to its own zone:
- The head. Eye Bar has the column of the eye. Parasite Pick has the nose:
  the front face and the front column of the sides, under the eye bar.
- The body. Mixed Shoal has a band behind the head, column 2 (a) or 2 and 3
  (b). Cleaner Dance has a stripe along the middle row. Tail Eye has a spot
  near the tail, column 4 (a) or 4 and 5 (b).
- The fins. Fin Flare has the edges of the top fin, the bottom fin, and the
  side fins. Coral Home has the tips of the tail fin.
Coral Blend, Sand Blend, and Puffer Bluff change only the two colors of the
fish, so they have no marks. Cleaner Dance also changes the pattern color.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/tropical_fish.png"
TEXTURES = ["tropical:a:1:orange:white", "tropical:a:4:cyan:yellow", "tropical:b:2:red:white",
            "tropical:b:6:blue:yellow"]

BODY_A = Box(0, 0, 2, 3, 6)
BODY_B = Box(0, 20, 2, 6, 6)
TAIL_A = Box(22, -6, 0, 3, 6)
TAIL_B = Box(21, 16, 0, 6, 5)
TOP_A = Box(10, -5, 0, 3, 6)
TOP_B = Box(20, 11, 0, 4, 6)
BOTTOM_B = Box(20, 21, 0, 4, 6)
SIDE_FINS = (Box(2, 12, 2, 2, 0), Box(2, 16, 2, 2, 0))

DARK = "#1C1A20"
PALE = "#F4F2EA"
CORAL = "#FF7A8A"


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 32 and 0 <= y < 32]


def tail_eye():
    # A dark eye spot with a pale ring near the tail: a round, dark spot on
    # the back of each side, with a pale ring round it that is broken at one
    # side and brighter on top.
    spot = Mark(DARK, alpha=240)
    ring = Mark(PALE, alpha=225)
    for c, r in ((4, 1),):
        put(spot, BODY_A.side(c, r))
    for c, r in ((3, 0), (4, 0), (5, 0), (3, 1), (5, 2), (4, 2)):
        put(ring, BODY_A.side(c, r))
    for c, r in ((4, 2), (4, 3), (5, 2), (5, 3)):
        put(spot, BODY_B.side(c, r))
    for c, r in ((3, 1), (4, 1), (5, 1), (3, 2), (3, 3), (3, 4), (4, 4), (5, 4)):
        if noise100(c, r, 3101) < 85:
            put(ring, BODY_B.side(c, r))
    return [spot, vary(ring, 0.12, 3102)]


def eye_bar():
    # A dark bar through the real eye: a dark band runs down each side
    # through the eye, over the back, and under the belly. Its edges step a
    # little, so it is not straight.
    bar = Mark(DARK, alpha=225)
    for r in range(3):
        put(bar, BODY_A.side(0, r))
    put(bar, BODY_A.side(1, 0))
    put(bar, [BODY_A.at("top", c, 0) for c in range(2)] + [BODY_A.at("bottom", c, 0) for c in range(2)])
    for r in range(6):
        put(bar, BODY_B.side(1, r))
        if r in (0, 1, 5):
            put(bar, BODY_B.side(2 if r < 2 else 0, r))
    put(bar, [BODY_B.at("top", c, 1) for c in range(2)] + [BODY_B.at("bottom", c, 1) for c in range(2)])
    return [vary(bar, 0.15, 3201)]


def fin_flare():
    # Dark, spotted edges on the fins: dark spots line the outer edges of the
    # top fin, the bottom fin, and the side fins.
    spot = Mark(DARK, alpha=230)
    for fin, edge_rows in ((TOP_A, (0,)), (TOP_B, (0,)), (BOTTOM_B, (3,))):
        for x, y in ok(fin.cells(("right", "left"))):
            row = y - fin.faces["right"][1]
            if row in edge_rows or noise100(x, y, 3301) < 25:
                put(spot, (x, y))
    for fin in SIDE_FINS:
        put(spot, ok([fin.at("front", 0, 0), fin.at("front", 0, 1), fin.at("back", 1, 0), fin.at("back", 1, 1)]))
    return [vary(spot, 0.2, 3302)]


def cleaner_dance():
    # A dark stripe along the body: a dark stripe runs from the eye back
    # along the middle of each side and into the tail fin. It thins at the
    # tail.
    stripe = Mark(DARK, alpha=225)
    thin = Mark(DARK, alpha=130)
    for c in range(1, 6):
        put(stripe if c < 5 else thin, BODY_A.side(c, 1))
    for c in range(2, 6):
        put(stripe, BODY_B.side(c, 3))
        if c < 5:
            put(stripe if noise100(c, 2, 3401) < 70 else thin, BODY_B.side(c, 2))
    put(thin, ok(TAIL_A.cells(("right", "left"), rows=(1,))))
    put(thin, ok(TAIL_B.cells(("right", "left"), rows=(2, 3))))
    return [vary(stripe, 0.15, 3402), thin]


def parasite_pick():
    # A bright, pale nose: the front of the head goes a bright pale, and the
    # pale runs back a little under the eye.
    pale = Mark(PALE, alpha=235)
    put(pale, BODY_A.cells("front") + BODY_B.cells("front"))
    put(pale, BODY_A.side(0, 2) + BODY_A.side(0, 0))
    for r in (4, 5, 2):
        put(pale, BODY_B.side(0, r))
    put(pale, BODY_B.side(1, 5))
    # A dark mouth under the pale nose, so that it reads on a pale fish.
    mouth = Mark(DARK, alpha=200)
    put(mouth, [BODY_A.at("bottom", c, 0) for c in range(2)] + [BODY_B.at("bottom", c, 0) for c in range(2)])
    put(mouth, BODY_B.side(0, 3))
    return [vary(pale, 0.1, 3501), mouth]


def mixed_shoal():
    # A pale band behind the head: a pale band crosses each side behind the
    # head, and over the back. Its edges are ragged.
    band = Mark(PALE, alpha=230)
    for r in range(3):
        put(band, BODY_A.side(2, r))
    put(band, [BODY_A.at("top", c, 2) for c in range(2)])
    for r in range(6):
        put(band, BODY_B.side(2, r))
        if noise100(3, r, 3601) < 55:
            put(band, BODY_B.side(3, r))
    put(band, [BODY_B.at("top", c, 2) for c in range(2)])
    # A thin, dark edge behind the band, so that it reads on a pale fish.
    edge = Mark(DARK, alpha=170)
    put(edge, BODY_A.side(3, 0) + BODY_A.side(3, 2))
    for r in range(6):
        if noise100(4, r, 3603) < 60:
            put(edge, BODY_B.side(4, r))
    return [vary(band, 0.12, 3602), edge]


def coral_home():
    # Bright tips on the tail fin: the far edge of the tail fin is a bright
    # coral pink, in uneven tips. The tail fin has pixels only where the base
    # or a pattern draws it, so the tips go on the outer drawn pixels of each
    # row.
    tip = Mark(CORAL, alpha=240)
    drawn = set()
    for path in TEXTURES:
        im = vanilla(path)
        drawn |= {(x, y) for y in range(32) for x in range(32) if im.getpixel((x, y))[3]}
    for fin in (TAIL_A, TAIL_B):
        for face in ("right", "left"):
            x0, y0, w, h = fin.faces[face]
            for r in range(h):
                # The tip is at the low columns of the right face, and at the
                # high columns of the left face.
                cols = range(w) if face == "right" else range(w - 1, -1, -1)
                row = [(x0 + c, y0 + r) for c in cols if (x0 + c, y0 + r) in drawn]
                for k, p in enumerate(row[:2]):
                    if k == 0 or noise100(p[0], p[1], 3701) < 60:
                        put(tip, [p])
    return [vary(tip, 0.15, 3702)]


GENES = {
    "tail_eye": tail_eye, "eye_bar": eye_bar, "fin_flare": fin_flare, "cleaner_dance": cleaner_dance,
    "parasite_pick": parasite_pick, "mixed_shoal": mixed_shoal, "coral_home": coral_home,
}
KEEP = (DARK, PALE, CORAL)


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "tropical fish genes", depth=0.3, keep=KEEP)
