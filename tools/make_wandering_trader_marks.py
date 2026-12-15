"""Make the gene visuals of the wandering trader, from design/species/wandering_trader.md.

Usage: python3 tools/make_wandering_trader_marks.py (from the root of the repository)

The wandering trader texture is 64x64, and it uses the wandering trader
region map (make_wandering_trader_region_map.py). It has the villager model
with the hat, and the hat is its blue hood. The parts:
- The face: the front of the head. Rows 0 to 3 are the hood. Row 4 is the
  brow, the eyes are in row 6 (columns 2 and 5), and rows 7 to 9 are the
  cheeks and the beard. The nose covers columns 3 and 4 of rows 7 to 9.
- The hood: the hat, 8x10x8. Its front is a frame round the face: row 3,
  and columns 0 and 7 of rows 3 to 8, with a gold trim. Its other faces are
  blue, and they cover the head.
- The robe: the jacket, 8x20x6, blue. Its front is open in columns 2 to 5,
  and the green shirt of the body shows there. A dark belt is in rows 9 and
  10. Rows 18 and 19 are empty, so the robe ends at row 17.
- The hands: the middle of the bar of the crossed arms (columns 1 to 6) is
  bare skin, with gold cuffs at columns 0 and 7. The arms are blue sleeves.
- The legs: bare under the robe, rows 6 to 11, with sandal straps.
Each gene keeps to its own zone:
- The face. Fair Price has the brow, rows 3 to 5. Map Trade has the left
  cheek, columns 5 to 7 of rows 7 to 9. Deep Veil darkens rows 4 and 5 of
  the face and the inside of the hood frame (order -1).
- The hood. Smoke Step has the front edge of the hood: the frame and the
  front columns of the sides.
- The hands. Llama Guard wraps the hands (order -1), and Buyers Market puts
  gold rings on them.
- The robe. Third Llama has a rope belt on rows 9 and 10. Shared Veil has
  swirls on the sides, the back, and the sleeves, above the belt. Rare Stock
  has patches on rows 11 to 16.
- The legs. Fast Escape has the hem of the robe, rows 15 to 17, and dust on
  the legs.
This script needs Pillow.
"""
from bred_marks import Box, Mark, blob, noise100, put, soft, vary, write_species

REGION_MAP = "originofspawns:textures/region/wandering_trader.png"
TEXTURES = ["assets/minecraft/textures/entity/wandering_trader/wandering_trader.png"]

HEAD = Box(0, 0, 8, 10, 8)
HAT = Box(32, 0, 8, 10, 8)
JACKET = Box(0, 38, 8, 20, 6)
BODY = Box(16, 20, 8, 12, 6)
ARM = Box(44, 22, 4, 8, 4)
BAR = Box(40, 38, 8, 4, 4)
LEG = Box(0, 22, 4, 12, 4)
SIDES = ("right", "front", "left", "back")

ROPE = "#E0CC98"
ROPE_DARK = "#6A5634"
TAN = "#C89A64"
GOLD = "#F0C440"
INK = "#1E2236"
SOOT = "#3A3836"
DUST = "#D4C4A0"


def face(c, r):
    return [HEAD.at("front", c, r)]


def robe(r, faces=("front", "back", "side")):
    """The pixels of the jacket in row r, and of the body under the open front."""
    cells = []
    for c in range(8):
        if "front" in faces:
            cells.append(JACKET.at("front", c, r))
            if 2 <= c <= 5 and r < 12:
                cells.append(BODY.at("front", c, r))
        if "back" in faces:
            cells.append(JACKET.at("back", c, r))
    if "side" in faces:
        for c in range(6):
            cells += JACKET.side(c, r)
    return cells


def hands(face_):
    return BAR.cells(face_, cols=range(1, 7))


# The Packmaster genes.

def third_llama():
    # A pale rope belt: a twisted rope of pale hemp round the waist, over the
    # dark belt. Its strands make light and dark pixels at a slant, and a
    # knot with two loose ends hangs at the front.
    rope = Mark(ROPE, alpha=240)
    twist = Mark(ROPE_DARK, alpha=220)
    for r in (9, 10):
        for x, y in robe(r):
            # The strands of the rope run at a slant: the dark pixels step
            # one column on each row.
            if (x + (y - 47) * 1 + noise100(x, 0, 6001) // 60) % 3 == 0:
                put(twist, (x, y))
            else:
                put(rope, (x, y))
    for c, r in ((1, 11), (1, 12), (6, 11), (1, 13)):
        put(rope, [JACKET.at("front", c, r)])
    put(twist, [JACKET.at("front", 6, 12), JACKET.at("front", 1, 14)])
    return [vary(rope, 0.15, 6002), twist]


def llama_guard():
    # Tan leather wraps on the hands: strips of tan leather wound round the
    # hands and the wrists, with dark seams at a slant between the turns.
    wrap = Mark(TAN, alpha=230, order=-1)
    seam = Mark("#5A3A1E", alpha=210)
    for face_ in ("front", "top", "bottom", "back"):
        for x, y in BAR.cells(face_):
            put(wrap, (x, y))
            if (x + y) % 3 == 0 and noise100(x, y, 6101) < 80:
                put(seam, (x, y))
    for x, y in ARM.cells(SIDES, rows=(6, 7)):
        put(wrap, (x, y))
        if (x + y) % 3 == 0:
            put(seam, (x, y))
    return [vary(wrap, 0.2, 6102), seam]


# The Bargainer genes.

def fair_price():
    # A wide, friendly brow: the brows lift into wide, soft arches, pale
    # where the light catches them, and the skin under them is lit. Small
    # laugh lines show at the outer corners of the eyes.
    lit = Mark("#E8B898", alpha=220)
    brow = Mark("#4A2E22", alpha=220)
    line = Mark("#8A5A44", alpha=170)
    for c in (0, 1, 2, 5, 6, 7):
        put(brow, face(c, 4 if c in (1, 2, 5, 6) else 5))
    for c in (1, 2, 5, 6):
        put(lit, face(c, 5))
    for c in (3, 4):
        put(lit, face(c, 4) + face(c, 5))
    put(line, face(0, 6) + face(7, 6) + face(0, 7) + face(7, 7))
    return [vary(lit, 0.15, 6201), brow, line]


def buyers_market():
    # Gold rings on the fingers: bright rings of gold on the fingers of both
    # hands, each a lit pixel with a dark side, and a ring on the thumb on
    # the top of the hands.
    gold = Mark(GOLD, alpha=245)
    lit = Mark("#FFF4B0", alpha=240)
    dark = Mark("#8A5A10", alpha=220)
    for c, r in ((2, 1), (3, 2), (5, 1), (4, 2), (2, 3), (5, 3)):
        put(gold, BAR.at("front", c, r))
    for c, r in ((2, 2), (5, 2)):
        put(dark, BAR.at("front", c, r))
    for c, r in ((3, 1), (4, 1)):
        put(lit, BAR.at("front", c, r))
    for c, r in ((2, 2), (5, 1)):
        put(gold, BAR.at("top", c, r))
    return [gold, lit, dark]


# The Veilwalker genes.

def deep_veil():
    # A dark, deep shade in the hood: the hood throws a deep shade over the
    # top of the face, darkest at the brow and fading down to the cheeks,
    # and the inside of the hood frame goes dark.
    shade = Mark("#141018", alpha=200, order=-1)
    fade = Mark("#141018", alpha=120, order=-1)
    for c in range(8):
        put(shade, face(c, 4))
        if (c, 5) not in ((2, 5), (5, 5)):
            put(shade if c in (0, 7) or noise100(c, 5, 6301) < 50 else fade, face(c, 5))
        if c in (0, 1, 6, 7):
            put(fade, face(c, 6))
        if c in (0, 7):
            put(fade, face(c, 7))
    for c in range(1, 7):
        put(shade, HAT.at("front", c, 3))
    for r in range(4, 9):
        put(shade, [HAT.at("front", 0, r), HAT.at("front", 7, r)])
    for r in range(10):
        put(fade, HEAD.side(0, r))
    return [shade, vary(fade, 0.2, 6302)]


def shared_veil():
    # Faint, pale swirls on the robe: thin, pale, curling strokes on the
    # upper robe and the sleeves, as of mist. Each swirl is a curl of 4 to 6
    # pixels, and it fades at its tail.
    swirl = Mark("#C8D8F0", alpha=220)
    tail = Mark("#C8D8F0", alpha=120)
    curls = [
        # (face, start col, start row, the steps (dc, dr) of the curl)
        ("right", 1, 2, ((1, 0), (1, 1), (0, 1), (-1, 1), (-1, 0))),
        ("left", 3, 4, ((-1, 0), (-1, -1), (0, -1), (1, -1), (1, 0))),
        ("back", 1, 1, ((1, 0), (1, 1), (1, 0), (1, -1), (1, 0))),
        ("back", 4, 5, ((1, 1), (0, 1), (-1, 1), (-1, 0), (-1, -1))),
        ("right", 2, 6, ((1, 0), (0, 1), (-1, 0))),
        ("left", 1, 1, ((1, 1), (1, 0), (0, 1))),
    ]
    for face_, c, r, steps in curls:
        w = 6 if face_ in ("right", "left") else 8
        put(swirl, [JACKET.at(face_, c, r)])
        for n, (dc, dr) in enumerate(steps):
            c, r = c + dc, r + dr
            if 0 <= c < w and 0 <= r < 9:
                put(tail if n >= len(steps) - 1 else swirl, [JACKET.at(face_, c, r)])
    for face_, c, r, steps in (("right", 0, 1, ((1, 1), (1, 0), (0, 1))), ("left", 3, 4, ((-1, 1), (-1, 0), (0, -1))),
                               ("front", 1, 2, ((1, 1), (1, 0)))):
        put(swirl, ARM.at(face_, c, r))
        for dc, dr in steps:
            c, r = c + dc, r + dr
            if 0 <= c < 4 and 0 <= r < 8:
                put(swirl, ARM.at(face_, c, r))
    return [vary(swirl, 0.15, 6401), tail]


# The Curator genes.

def rare_stock():
    # Bright, colored patches on the robe: patches of bright cloth, red,
    # yellow, and green, sewn on the low robe and on one sleeve. Each patch
    # is a ragged blob, with a dark stitch here and there on its edge.
    marks = [Mark("#D0402E", alpha=235), Mark("#F0D040", alpha=235), Mark("#48B040", alpha=235)]
    stitch = Mark("#2A2018", alpha=210)
    spots = [("right", 2.5, 13.0, 0), ("left", 2.0, 14.0, 1), ("back", 2.0, 12.5, 2), ("back", 5.5, 15.0, 0),
             ("right", 3.5, 15.5, 1)]
    for n, (face_, cc, cr, k) in enumerate(spots):
        w = 6 if face_ in ("right", "left") else 8
        for c, r in blob(cc, cr, 1.5, 1.4, 6501 + n, rough=0.3):
            if 0 <= c < w and 11 <= r <= 16:
                put(marks[k], [JACKET.at(face_, c, r)])
    for c, r in blob(1.5, 2.5, 1.3, 1.6, 6510):
        if 0 <= c < 4 and 0 <= r < 8:
            put(marks[1], ARM.at("right", c, r))
    for m in marks:
        for p in list(m.pixels):
            if noise100(p[0], p[1], 6511) < 14:
                put(stitch, p)
        m.pixels = {p: g for p, g in m.pixels.items() if p not in stitch.pixels}
    return [vary(m, 0.15, 6512 + i) for i, m in enumerate(marks)] + [stitch]


def map_trade():
    # Ink spots on the cheek: blue-black spots of ink on the left cheek, a
    # large blot with small drops round it, and a smear on the hood edge
    # beside it.
    ink = Mark(INK, alpha=235)
    drop = Mark("#3A4270", alpha=200)
    for c, r in ((6, 7), (6, 8), (5, 8), (7, 8)):
        put(ink, face(c, r))
    for c, r in ((5, 9), (7, 7), (6, 9)):
        put(drop, face(c, r))
    for r in (6, 7):
        put(ink, [HAT.at("front", 7, r)])
    return [vary(ink, 0.2, 6601), drop]


# The Wayrunner genes.

def fast_escape():
    # Dusty, worn hems on the legs: the hem of the robe is worn pale and
    # frayed, with a ragged top edge, and pale dust covers the bare legs,
    # thickest at the feet.
    worn = Mark("#A8B4C8", alpha=200)
    dust = Mark(DUST, alpha=210)
    thin = Mark(DUST, alpha=120)
    for r in (15, 16, 17):
        for x, y in robe(r):
            if r >= 16 or noise100(x, y, 6701) < 50:
                put(worn, (x, y))
    for x, y in LEG.cells(SIDES, rows=range(6, 12)):
        r = y - 26
        n = noise100(x, y, 6702)
        if n < 15 + 14 * (r - 6):
            put(dust, (x, y))
        elif n < 70:
            put(thin, (x, y))
    put(dust, LEG.cells("bottom"))
    return [vary(worn, 0.25, 6703), vary(dust, 0.25, 6704), thin]


def smoke_step():
    # A gray, sooty edge on the hood: soot greys the front edge of the hood
    # round the face, darkest at the rim and in smudges that fade back along
    # the sides of the hood.
    soot = Mark(SOOT, alpha=215)
    haze = Mark("#6A6866", alpha=150)
    for c in range(8):
        put(soot, [HAT.at("front", c, 3)])
    for r in range(3, 9):
        put(soot, [HAT.at("front", 0, r), HAT.at("front", 7, r)])
    for r in range(10):
        for c in (0, 1, 2):
            n = noise100(c, r, 6801)
            if c == 0 or n < 70 - 25 * c:
                put(soot if c == 0 and n < 70 else haze, HAT.side(c, r))
    for c in range(8):
        if noise100(c, 0, 6802) < 60:
            put(haze, [HAT.at("top", c, 0)])
    return [vary(soot, 0.25, 6803), vary(haze, 0.25, 6804)]


GENES = {
    "third_llama": third_llama, "llama_guard": llama_guard, "fair_price": fair_price,
    "buyers_market": buyers_market, "deep_veil": deep_veil, "shared_veil": shared_veil,
    "rare_stock": rare_stock, "map_trade": map_trade, "fast_escape": fast_escape, "smoke_step": smoke_step,
}

KEEP = (ROPE, ROPE_DARK, GOLD, "#FFF4B0", "#C8D8F0", INK, SOOT, DUST, "#141018", "#A8B4C8", "#E8B898",
        "#F0D040", "#48B040", "#D0402E")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "wandering trader genes", depth=0.5, keep=KEEP)
