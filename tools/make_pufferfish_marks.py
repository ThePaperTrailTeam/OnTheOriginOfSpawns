"""Make the gene visuals of the pufferfish, from design/species/pufferfish.md.

Usage: python3 tools/make_pufferfish_marks.py (from the root of the repository)

The pufferfish texture is 32x32, and it uses the pufferfish region map
(make_fish_region_map.py). The 3 puff states share the texture, and each has
its own body box:
- big: 8x8x8 at uv (0, 0). On its sides, rows 0 to 3 are yellow, and rows
  4 to 7 are the pale belly. Its front face has the eyes in row 1 and the
  mouth in row 3.
- middle: 5x5x5 at uv (12, 22), with the eyes in row 1 and the mouth in
  row 2 of the front.
- small: 3x2x3 at uv (0, 27), with the mouth in row 0 of the front. Its
  eyes are boxes of their own, and it has a tail fin at uv (-3, 0).
The spines of the big and the middle states are flat boxes at uv (1, 17) to
(28, 20). Each spine is one pixel. The blue side fins are at uv (24, 0) and
(24, 3).
Each gene keeps to its own zone:
- The back (the top faces and the high rows of the sides). Nerve Toxin has
  purple spots, and Sand Rest has sandy mottles between them.
- The belly. Quick Puff has the bottom faces and the low rows of the sides.
- The whole body. Warning Yellow colors the yellow part (order -1).
- The front. Air Gulp has the mouth.
- The spines. Long Puff colors all the spines. Deep Sting darkens every
  second spine, as tips. Bright Spines puts orange bases on the body edges
  under the spines.
- The fins. Coral Nook colors the blue fins. Warm Drift has the tail fin of
  the small state.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/pufferfish.png"
TEXTURES = ["assets/minecraft/textures/entity/fish/pufferfish.png"]

BIG = Box(0, 0, 8, 8, 8)
MID = Box(12, 22, 5, 5, 5)
SMALL = Box(0, 27, 3, 2, 3)
BODIES = ((BIG, 8), (MID, 5), (SMALL, 3))
SIDES = ("right", "front", "left", "back")
FINS = (Box(24, 0, 2, 1, 2), Box(24, 3, 2, 1, 2))
TAIL = Box(-3, 0, 3, 0, 3)
SPINES = [Box(15, 17, 8, 1, 0), Box(14, 16, 8, 1, 1), Box(23, 18, 8, 1, 0), Box(5, 17, 1, 8, 0),
          Box(1, 17, 1, 8, 0), Box(15, 20, 8, 1, 0), Box(9, 17, 1, 8, 0), Box(19, 17, 5, 1, 0),
          Box(11, 17, 5, 1, 0), Box(18, 20, 5, 1, 0), Box(17, 19, 5, 1, 1)]

PALE = "#FFF4D8"
DARK = "#2A1E14"
PURPLE = "#5A2A6A"
SAND = "#A08650"
ORANGE = "#F07020"
PINK = "#C83A68"
YELLOW = "#FFD830"


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 32 and 0 <= y < 32]


def spine_pixels():
    out = []
    for b in SPINES:
        out += ok(b.cells(("top", "bottom", "right", "front", "left", "back")))
    return list(dict.fromkeys(out))


def quick_puff():
    # Pale, stretched skin on the belly: the belly is a bright pale, and the
    # pale climbs the sides with a ragged edge. Thin, faint lines of the
    # stretch cross it.
    pale = Mark(PALE, alpha=230)
    line = Mark("#C8A878", alpha=150)
    for b, n in BODIES:
        put(pale, ok(b.cells("bottom")))
        low = n // 2
        for x, y in ok(b.cells(SIDES)):
            row = y - b.faces["right"][1]
            if row >= low or (row == low - 1 and noise100(x, y, 2101) < 55):
                put(pale, (x, y))
    for x, y in list(pale.pixels):
        if noise100(x, y, 2102) < 12:
            put(line, (x, y))
    pale.pixels = {p: g for p, g in pale.pixels.items() if p not in line.pixels}
    return [vary(pale, 0.1, 2103), line]


def long_puff():
    # Long, pale spines on the full puff: the spines go a bright pale, each
    # with a slightly darker root.
    pale = Mark(PALE, alpha=245)
    put(pale, spine_pixels())
    return [vary(pale, 0.15, 2201)]


def deep_sting():
    # Dark tips on the spines: every second spine is dark, as the dark tip of
    # a spine, so the spines show a row of dark points.
    tip = Mark(DARK, alpha=240)
    for n, p in enumerate(spine_pixels()):
        if (p[0] + p[1]) % 2 == 0 or noise100(p[0], p[1], 2301) < 30:
            put(tip, p)
    return [tip]


def nerve_toxin():
    # Dark purple spots on the back: round, purple spots of uneven size over
    # the top and the high rows of the sides.
    spot = Mark(PURPLE, alpha=230)
    for b, n in BODIES:
        for x, y in ok(b.cells("top")):
            if noise100(x, y, 2401) < 28:
                put(spot, (x, y))
        for x, y in ok(b.cells(SIDES)):
            row = y - b.faces["right"][1]
            if row < n // 2 and noise100(x, y, 2402) < 18:
                put(spot, (x, y))
    return [vary(spot, 0.2, 2403)]


def warning_yellow():
    # A bright yellow body with pale bands: the yellow of the body goes
    # bright, and pale bands cross the sides from the back to the belly,
    # with ragged edges.
    yellow = Mark(YELLOW, alpha=200, order=-1)
    band = Mark(PALE, alpha=200)
    for b, n in BODIES:
        put(yellow, ok(b.cells("top")))
        for x, y in ok(b.cells(SIDES)):
            row = y - b.faces["right"][1]
            if row < (n + 1) // 2:
                put(yellow, (x, y))
        for face in ("right", "left"):
            x0, y0, w, h = b.faces[face]
            # The bands wander a column left or right from row to row.
            for c0 in range(1, w, 3):
                for r in range(h):
                    c = min(w - 1, c0 + (1 if noise100(c0, r, 2504) < 30 else 0))
                    if noise100(c, r, 2501) < 85:
                        put(band, ok([(x0 + c, y0 + r)]))
    return [vary(yellow, 0.15, 2502), vary(band, 0.15, 2503)]


def bright_spines():
    # Bright orange bases on the spines: the spines are orange at their
    # roots, and small orange blotches sit on the body where the spines
    # grow, at the corners and the middle of the edges. The blotches are
    # apart, so the edges do not make a frame.
    base = Mark(ORANGE, alpha=235)
    for b, n in ((BIG, 8), (MID, 5)):
        for face in SIDES:
            x0, y0, w, h = b.faces[face]
            for c, r in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1), (w // 2, 0), (w // 2, h - 1),
                         (0, h // 2), (w - 1, h // 2)):
                for dc, dr in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)):
                    cc, rr = c + dc, r + dr
                    if 0 <= cc < w and 0 <= rr < h and (dc, dr) == (0, 0) or noise100(cc, rr, 2604 + len(face)) < 35:
                        if 0 <= cc < w and 0 <= rr < h:
                            put(base, ok([(x0 + cc, y0 + rr)]))
    for p in spine_pixels():
        if noise100(p[0], p[1], 2602) < 45:
            put(base, p)
    return [vary(base, 0.15, 2603)]


def sand_rest():
    # Sandy, mottled spots on the back: soft, sandy blotches over the top
    # and the high rows of the sides, with darker specks.
    sand = Mark(SAND, alpha=215)
    speck = Mark("#7A6440", alpha=200)
    for b, n in BODIES:
        for x, y in ok(b.cells("top")):
            v = noise100(x, y, 2701)
            if v < 38:
                put(sand, (x, y))
            elif v > 86:
                put(speck, (x, y))
        for x, y in ok(b.cells(SIDES)):
            row = y - b.faces["right"][1]
            if row < n // 2 and noise100(x, y, 2702) < 40:
                put(sand, (x, y))
    return [vary(sand, 0.2, 2703), speck]


def coral_nook():
    # Pink-tinted fins: the blue fins and the small fins go a coral pink,
    # lighter at their tips.
    pink = Mark(PINK, alpha=230)
    for f in FINS:
        put(pink, ok(f.cells(("top", "bottom", "right", "front", "left", "back"))))
    put(pink, ok(Box(25, 0, 1, 0, 2).cells(("top", "bottom"))))
    return [vary(pink, 0.15, 2801)]


def air_gulp():
    # A wide, pale mouth line: the mouth stretches into a wide, pale line
    # across the front, with a dark gap under it.
    lip = Mark(PALE, alpha=240)
    gap = Mark(DARK, alpha=210)
    for c in range(1, 7):
        put(lip, ok([BIG.at("front", c, 3)]))
    for c in (2, 3, 4, 5):
        put(gap, ok([BIG.at("front", c, 4)]))
    for c in range(0, 5):
        put(lip, ok([MID.at("front", c, 2)]))
    for c in (1, 2, 3):
        put(gap, ok([MID.at("front", c, 3)]))
    put(lip, ok([SMALL.at("front", c, 0) for c in range(3)]))
    for face in ("right", "left"):
        put(lip, ok([BIG.side(0, 3)[0 if face == "right" else 1], MID.side(0, 2)[0 if face == "right" else 1]]))
    return [vary(lip, 0.1, 2901), gap]


def warm_drift():
    # A pale tail fin with dark bars: the tail fin of the small state goes
    # pale, with dark bars across it.
    pale = Mark(PALE, alpha=235)
    bar = Mark(DARK, alpha=220)
    for x, y in ok(TAIL.cells(("top", "bottom"))):
        put(bar if (x + 3) % 2 == 0 and noise100(x, y, 3001) < 85 else pale, (x, y))
    return [vary(pale, 0.1, 3002), bar]


GENES = {
    "quick_puff": quick_puff, "long_puff": long_puff, "deep_sting": deep_sting, "nerve_toxin": nerve_toxin,
    "warning_yellow": warning_yellow, "bright_spines": bright_spines, "sand_rest": sand_rest,
    "coral_nook": coral_nook, "air_gulp": air_gulp, "warm_drift": warm_drift,
}
KEEP = (PALE, DARK, PURPLE, ORANGE, PINK, YELLOW, SAND)


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "pufferfish genes", depth=0.4, keep=KEEP)
