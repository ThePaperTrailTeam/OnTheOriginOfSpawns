"""Make the gene visuals of the axolotl, from design/species/axolotl.md.

Usage: python3 tools/make_axolotl_marks.py (from the root of the repository)

The axolotl textures are 64x64, and they use the axolotl region map. The 5
colors use one layout, so one set of marks fits all of them. Most marks have
an alpha under 255, so that the color of each axolotl shows through. The
babies have their own model and show no marks. The parts
(make_axolotl_region_map.py gives the uv of each part):
- the head. Its front is the face: 8 columns and 5 rows. The eyes are at
  the outer columns of row 2. Its top is the top of the head: row 4 of the
  top is next to the face.
- the gills: the top gills, 8 wide and 3 high, and the side gills, 3 wide
  and 7 high. Row 0 of the top gills and the outer column of the side gills
  are the tips.
- the body. Its top face is the back: 8 columns, with row 9 at the head. On
  a side, the script counts the columns from the head (0) to the tail (9),
  and the rows from the back (0) to the belly (3). Its bottom face is the
  belly.
- the legs: planes of 3 columns and 5 rows, with the foot in rows 3 and 4.
- the tail: a plane of 12 columns and 5 rows. Rows 0 and 4 are its edges.
Each gene keeps to its own zone, so that the marks stack:
- The head. Pack Hunt has a stripe down the middle of the top, Cold Pool
  spots on the outer columns of the top and on rows 0 and 1 of the sides,
  Hard Bite a mouth line on row 3 of the face and of the sides, and Sudden
  Wake the eyes and row 2 of the front of the sides.
- The gills. Warm Bond has the tips, and Neoteny the feathers on the other
  rows and columns.
- The body. Pack Hunt has the middle of the back. Swim Partner has a pale
  stripe along row 1 of the sides, with a dark row 0 over it. Deep Heal has
  patches on row 2 of the sides. Long Feint has the belly and row 3 of the
  sides.
- The legs. Limb Regrowth has the feet. Rain Wanderer has the high rows.
- The tail. Guard Swim has the edges, and Drowned Hunter bars across rows 1
  to 3.
Moist Skin and Mottled Skin change the color of the whole skin. They go under
the marks of the other genes (order -1).
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species

REGION_MAP = "originofspawns:textures/region/axolotl.png"
TEXTURES = ["assets/minecraft/textures/entity/axolotl/axolotl_" + n + ".png"
            for n in ("lucy", "wild", "gold", "cyan", "blue")]

BODY = Box(0, 11, 8, 4, 10)
HEAD = Box(0, 1, 8, 5, 5)
TOP_GILLS = Box(3, 37, 8, 3, 0)
SIDE_GILLS = (Box(0, 40, 3, 7, 0), Box(11, 40, 3, 7, 0))
LEG = Box(2, 13, 3, 5, 0)
TAIL = Box(2, 19, 0, 5, 12)

DARK = "#3A1E34"
PALE = "#F6EAEE"
YELLOW = "#F8E070"
# The frost spots are darker than the darkest pixel of the mean texture, so
# that they read on a pale axolotl. They do not move into its value range.
FROST_GRAY = "#3E5868"


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "front")


def plane(box, faces, c, r):
    return [box.at(f, c, r) for f in faces]


def gill_cells():
    """Return the tips and the other pixels of the gills."""
    tips, inner = [], []
    for c in range(8):
        for r in range(3):
            (tips if r == 0 else inner).extend(plane(TOP_GILLS, ("front", "back"), c, r))
    for i, b in enumerate(SIDE_GILLS):
        outer = 0 if i == 0 else 2
        for c in range(3):
            for r in range(7):
                (tips if c == outer else inner).extend(plane(b, ("front", "back"), c, r))
    return tips, inner


def tail(c, r):
    return plane(TAIL, ("right", "left"), c, r)


# The Regrower genes.

def limb_regrowth():
    # Pale, new skin on the feet: the feet are pale and smooth.
    pale = Mark(PALE, alpha=215)
    put(pale, [p for c in range(3) for r in (3, 4) for p in plane(LEG, ("front", "back"), c, r)])
    return [pale]


def neoteny():
    # Long, feathered gills: dark lines run along the gills, so each gill
    # looks like a feather with many thin strands.
    # Dark and pale lines in turn, so that the feathers read on a dark and
    # on a pale axolotl.
    line = Mark(DARK, alpha=190)
    lit = Mark(PALE, alpha=190)
    _, inner = gill_cells()
    for x, y in inner:
        (line if (x + y) % 2 == 0 else lit).put((x, y))
    return [line, lit]


def deep_heal():
    # Pale patches on the back: soft, pale patches lie on the back.
    # The patches are on row 2 of the sides: pale, with a deep rim, so that
    # they read on a dark and on a pale axolotl.
    pale = Mark(PALE, alpha=215)
    rim = Mark("#8A4860", alpha=190)
    for c0 in (2, 6):
        put(pale, flank(c0, 2) + flank(c0 + 1, 2))
        put(rim, flank(c0 - 1, 2) + flank(c0 + 2, 2))
    return [pale, rim]


# The Gillhunter genes.

def hard_bite():
    # A dark, wide mouth line: a dark line runs across row 3 of the face and
    # back along row 3 of the front of the sides of the head.
    line = Mark(DARK, alpha=200)
    put(line, [face(c, 3) for c in range(1, 7)])
    # The mouth line runs back along row 3 of the sides of the head.
    for c in range(4):
        put(line, HEAD.side(c, 3, "front"))
    return [line]


def drowned_hunter():
    # Dark bars across the tail, as the bands of a hunter: dark bars cross
    # the tail at uneven gaps. Each bar has an uneven length, and some lean
    # by a column.
    bar = Mark(DARK, alpha=200)
    soft_bar = Mark(DARK, alpha=110)
    for c in (2, 5, 9):
        for r in (1, 2, 3):
            cc = c + (1 if r == 3 and noise100(c, r, 7301) < 50 else 0)
            put(bar if noise100(cc, r, 7302) < 80 else soft_bar, tail(cc, r))
    for r in (2, 3):
        put(soft_bar, tail(11, r))
    return [vary(bar, 0.25, 7303), soft_bar]


def pack_hunt():
    # A dark stripe down the middle of the head and the back: it wanders by
    # a column, it breaks in places, and it thins out at the tail end.
    stripe = Mark(DARK, alpha=205)
    soft_stripe = Mark(DARK, alpha=110)
    put(stripe, [HEAD.at("top", c, r) for c in (3, 4) for r in range(1, 5)])
    put(stripe, [face(3, 0), face(4, 0)])
    for r in range(10):
        shift = 1 if noise100(r // 3, 0, 7401) < 35 else 0
        for c in (3 + shift, 4 + shift):
            if c < 8:
                n = noise100(c, r, 7402)
                if r < 7 and n < 85:
                    put(stripe, BODY.at("top", c, r))
                elif n < 55:
                    put(soft_stripe, BODY.at("top", c, r))
    return [vary(stripe, 0.25, 7403), soft_stripe]


# The Swimmate genes.

def warm_bond():
    # Bright tips on the gills: the tips of the gills are bright.
    tip = Mark("#FFE0EC", alpha=225)
    tips, _ = gill_cells()
    put(tip, tips)
    return [tip]


def swim_partner():
    # A pale stripe along the sides: a pale stripe runs along row 1 of the
    # sides, with a gap in places and ragged ends, and a soft dark edge over
    # it that breaks up.
    stripe = Mark(PALE, alpha=215)
    edge = Mark(DARK, alpha=150)
    for c in range(10):
        r = 1
        if (c in (0, 9) and noise100(c, r, 7502) < 50) or noise100(c, r, 7501) < 12:
            continue
        put(stripe, flank(c, r))
        if noise100(c, 0, 7503) < 75:
            put(edge, flank(c, r - 1))
    return [vary(stripe, 0.2, 7504), vary(edge, 0.3, 7505)]


def guard_swim():
    # A pale edge on the tail fin: the high and the low edges of the tail
    # are pale.
    edge = Mark(PALE, alpha=215)
    for c in range(12):
        put(edge, tail(c, 0) + tail(c, 4))
    return [edge]


# The Mudwalker genes.

def moist_skin():
    # A glossy, wet sheen on the skin: light glints lie along the back and
    # the high rows of the sides, as on wet skin.
    sheen = Mark("#FFF4F8", alpha=150, order=-1)
    for c in range(8):
        for r in range(10):
            if (c + r) % 4 == 0:
                sheen.put(BODY.at("top", c, r))
    # Under the sheen, the low row of the sides is a darker, wet shade, so
    # that the skin also reads as wet on a pale axolotl.
    wet = Mark(DARK, alpha=110, order=-1)
    for c in range(10):
        if c % 2 == 0:
            put(sheen, flank(c, 0))
        put(wet, flank(c, 3))
    return [sheen, wet]


def rain_wanderer():
    # Dark, muddy legs: the high rows of the legs are dark brown mud.
    # Dark mud with pale, dry flecks, so that it reads on a dark and on a
    # pale axolotl.
    mud = Mark("#4A3430", alpha=220)
    fleck = Mark("#D8C8B0", alpha=215)
    for x, y in [p for c in range(3) for r in (0, 1, 2) for p in plane(LEG, ("front", "back"), c, r)]:
        (fleck if noise100(x, y, 7201) < 40 else mud).put((x, y))
    return [mud, fleck]


def cold_pool():
    # Pale, frosty spots on the head: small, pale blue-white spots lie on
    # the outer columns of the top of the head.
    frost = Mark("#E4F0F4", alpha=215)
    for c, r in ((0, 1), (1, 3), (0, 4), (6, 0), (7, 2), (6, 4)):
        frost.put(HEAD.at("top", c, r))
    # Frost spots also lie on the high rows of the sides of the head: pale,
    # with blue-gray spots between them, so that they read on a pale
    # axolotl.
    gray = Mark(FROST_GRAY, alpha=225)
    for n, (c, r) in enumerate(((1, 0), (3, 0), (2, 1), (4, 1), (0, 1))):
        put(gray if n % 2 == 0 else frost, HEAD.side(c, r, "front"))
    return [frost, gray]


# The Feigner genes.

def long_feint():
    # A pale belly that shows when it rolls over: the belly is pale.
    pale = Mark(PALE, alpha=210)
    put(pale, BODY.cells("bottom"))
    # From the side, the pale belly shows on the low row of the sides.
    for c in range(1, 9):
        put(pale, flank(c, 3))
    return [pale]


def mottled_skin():
    # Dark mottles over the skin: small, round, uneven dark spots of many
    # sizes, with soft edges, spread over the body and the head.
    spot = Mark(DARK, alpha=150, order=-1)
    soft_spot = Mark(DARK, alpha=80, order=-1)
    cells = set(BODY.cells(("top", "right", "left")) + HEAD.cells(("top", "right", "left")))
    for x, y in cells:
        n = noise100(x, y, 7101)
        near = sum(1 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if noise100(x + dx, y + dy, 7101) < 22)
        if n < 22:
            spot.put((x, y))
        elif near >= 2 or (near == 1 and n < 50):
            soft_spot.put((x, y))
    return [vary(spot, 0.3, 7103), soft_spot]


def sudden_wake():
    # Bright, pale eyes: the front pixel of each eye is a bright, pale gold,
    # and the dark pixel beside it stays as the pupil.
    eye = Mark(YELLOW, alpha=235, materials=["eyes"])
    put(eye, [(5, 8), (12, 8)])
    # The bright eye wraps round onto the front column of the sides of the
    # head, with a dark rim behind it.
    side_eye = Mark(YELLOW, alpha=235)
    rim = Mark(DARK, alpha=200)
    put(side_eye, HEAD.side(0, 2, "front"))
    put(rim, HEAD.side(1, 2, "front"))
    return [eye, side_eye, rim]


GENES = {
    "limb_regrowth": limb_regrowth, "neoteny": neoteny, "deep_heal": deep_heal,
    "hard_bite": hard_bite, "drowned_hunter": drowned_hunter, "pack_hunt": pack_hunt,
    "warm_bond": warm_bond, "swim_partner": swim_partner, "guard_swim": guard_swim,
    "moist_skin": moist_skin, "rain_wanderer": rain_wanderer, "cold_pool": cold_pool,
    "long_feint": long_feint, "mottled_skin": mottled_skin, "sudden_wake": sudden_wake,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "axolotl genes", depth=0.5,
                  keep=(YELLOW, "#FFE0EC", FROST_GRAY))
