"""Make the gene visuals of the polar bear, from design/species/polar_bear.md.

Usage: python3 tools/make_polar_bear_marks.py (from the root of the repository)

The polar bear texture is 128x64, and it uses the polar bear region map.
The marks are for the adult. The cub has its own model and texture. The
parts, from PolarBearModel:
- the head, 7x7x7 at uv (0, 0). The face is its front. The eyes are in row
  3 of the face, at x 8 and 12. The snout (the mouth box) covers rows 4 to 6
  of the face, except the two outer columns. The bottom and the back of the
  head do not show.
- the snout, 5x3x3 at uv (0, 44). The nose is black, in rows 1 and 2 of its
  front.
- the ears, 2x2x1 at uv (26, 0). The two ears use the same pixels.
- the body, which turns by 90 degrees round x: the front half (the
  shoulders), 12x12x10 at uv (39, 0), and the back half, 14x14x11 at
  uv (0, 19). The back face of each cube is the back of the bear, and its
  front face is the belly, which does not show. Row 0 of the sides is at the
  front end. The top face of the front half is the chest. The head hides
  its middle. The top face of the back half is a ledge behind the
  shoulders, and its bottom face is the rump.
- the hind legs, 4x10x8 at uv (50, 22), and the front legs, 4x10x6 at
  uv (50, 40). The two legs of a pair use the same pixels. Rows 0 and 1 of
  each leg are in the body.
On a side face of the head and the snout, the script counts the columns from
the back end of the part. On a side face of the body, it counts the columns
from the back of the bear (the spine) to the belly. The fur is near white, so
a pale mark is cream or ice blue, with a gray or blue edge, so that it shows.

The head shows in about a ninth of the render, which is too small for 9
genes. So three head genes go to other parts: Frost Bite to the front legs,
Warning Growl to the throat, and Keen Watch to the nape. Each gene keeps to
its own zone, so that the marks stack:
- The head. Long Watch has the brow (rows 0 and 1 of the face) and the
  front of the top: a scar over the eye. Hot Blood has the eyes, the bridge
  between them, and the sides of the head at the line of the eyes. Looming
  has dark rings: the outer columns of the face round the eyes, and the
  sides of the head over and under the line of the eyes. Pull Down has the
  low rows of the sides of the head, the sides of the snout, and the low
  corners of the face. Cub Call has the ears, the back of the top of the
  head, and the back of the sides. Armor Gnaw has the front and the top of
  the snout.
- The neck and the chest. Den Wall has a ring round the neck: rows 0 and 1
  of the sides of the shoulders, from the spine down, and of their back.
  Warning Growl has the throat, the low part of rows 0 to 3. Front Guard has
  the high rows of the chest, and Shock Fat the low rows.
- The shoulders. Shield Swat has the high part of rows 2 to 6, Wide Swipe
  the middle and the back rows, and Tall Stance the low part of rows 4 to
  11. Keen Watch has a stripe down the middle of the back of the shoulders,
  and over the ledge behind them.
- The back. Seal Hunter has a stripe down the middle of the back half,
  Slick Coat the columns beside it, and Bulk the outer columns, the top
  columns of the flanks, and the high rows of the rump. Ice Crust is a gene
  model: plates of ice on the back.
- The flanks. Red Fury has the front of the middle columns, Wet Fur the
  back, and Breach the low columns. Blubber has the belly and the low rows
  of the rump.
- The front legs, from the top: Frost Bite, Hammer Blow, Boat Breaker, and
  Heavy Paw, two rows each. The hind legs, from the top: Pounce Charge (rows
  2 to 4), Shore Guard (rows 5 and 6), Strong Stroke (rows 7 and 8), and
  Snow Pads (row 9).
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image, write_all

REGION_MAP = "originofspawns:textures/region/polar_bear.png"


def Mark(tint, **kw):
    return TextureMark(tint, size=128, height=64, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def head_side(c, r):
    """A pixel of the two sides of the head. Column 0 is at the back, row 0 at the top."""
    return [(c, 7 + r), (20 - c, 7 + r)]


def face(c, r):
    return [(7 + c, 7 + r)]


def head_top(c, r):
    """A pixel of the top of the head. Row 6 is at the front."""
    return [(7 + c, r)]


def snout_side(c, r):
    """A pixel of the two sides of the snout. Column 0 is at the back."""
    return [(c, 47 + r), (10 - c, 47 + r)]


def snout_front(c, r):
    return [(3 + c, 47 + r)]


def snout_top(c, r):
    return [(3 + c, 44 + r)]


def shoulder(c, r):
    """A pixel of the two sides of the front half. Column 0 is at the spine, row 0 at the front."""
    return [(39 + c, 10 + r), (70 - c, 10 + r)]


def flank(c, r):
    """A pixel of the two sides of the back half. Column 0 is at the spine, row 0 at the front."""
    return [(c, 30 + r), (35 - c, 30 + r)]


def shoulder_back(c, r):
    return [(71 + c, 10 + r)]


def back(c, r):
    return [(36 + c, 30 + r)]


def chest(c, r):
    """A pixel of the chest. Row 0 is at the top, row 9 at the belly."""
    return [(49 + c, r)]


def rump(c, r):
    """A pixel of the rump. Row 0 is at the belly, row 10 at the back."""
    return [(25 + c, 19 + r)]


def ledge(c, r):
    return [(11 + c, 19 + r)]


# The legs: the faces right, front, left, and back of a pair of legs, as
# (x of column 0, width).
HIND = {"right": (50, 8), "front": (58, 4), "left": (62, 8), "back": (70, 4)}
FRONT = {"right": (50, 6), "front": (56, 4), "left": (60, 6), "back": (66, 4)}
HIND_Y, FRONT_Y = 30, 46


def leg_row(legs, y0, row, test=None):
    """Yield (x, y, face, col) for one row of a pair of legs."""
    for f, (x0, w) in legs.items():
        for c in range(w):
            if test is None or test(f, c, w):
                yield x0 + c, y0 + row, f, c


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# Fur. A mark on the bear must look like fur, not like paint: it goes in
# strands that run down the body, some pixels of the white fur show through,
# and its edge is ragged.

def strand(x, y, seed):
    """Return 0 to 99 for a pixel: a value that is near for the pixels of one
    strand of fur, which runs down 2 or 3 rows."""
    return noise100(x, (y + noise100(x, 0, seed) % 3) // 3, seed)


def fur(cells, colors, seed, cover=75, alpha=255):
    """Return marks of fur for the cells: colors are (deep, mid, tip).

    Each strand has one of the three colors. A strand over cover is left
    out, so the white fur shows between the strands.
    """
    marks = [Mark(c, alpha=alpha) for c in colors]
    for x, y in cells:
        s = strand(x, y, seed)
        if s >= cover:
            continue
        k = 0 if s < cover // 3 else 1 if s < cover * 2 // 3 else 2
        marks[k].put((x, y), 255 if (x + y) % 2 else 235)
    return marks


def furry(mark, seed):
    """Make a flat mark look like fur, in place: drop the pixels of some
    strands, shade the others along the strand, and return a soft fringe
    mark for the pixels just under the edge of the mark."""
    cells = set(mark.pixels)
    if len(cells) < 8:
        return []
    for p in list(cells):
        s = strand(p[0], p[1], seed)
        if s < 14:
            del mark.pixels[p]
        else:
            mark.pixels[p] = round(mark.pixels[p] * (0.86 + 0.14 * (s % 3) / 2))
    fringe = Mark(mark.tint, alpha=110)
    for x, y in cells:
        if (x, y + 1) not in cells and strand(x, y + 1, seed) < 45:
            fringe.put((x, y + 1))
    return [fringe]


# The head.

def long_watch():
    # A scar over the eye: an old, pale scar with pink edges runs from the
    # top of the head down over the brow, to the right eye. The fur round it
    # is short and gray, as on a healed wound.
    scar = Mark("#FFF4F4")
    pink = Mark("#C8707C")
    fur = Mark("#C8C0BC")
    line = {(1, 0), (1, 1), (2, 1)}
    edge = {(0, 0), (2, 0), (0, 1), (3, 1)}
    for c in range(7):
        for r in (0, 1):
            (scar if (c, r) in line else pink if (c, r) in edge else fur).put(face(c, r))
    for c in range(7):
        for r in (5, 6):
            (scar if c == 1 else pink if c in (0, 2) else fur).put(head_top(c, r))
    return [scar, pink, fur]


def hot_blood():
    # Hot, red eyes: each eye is a dark red block of 2x2 with a red middle,
    # with sore red lids, and the fur behind each eye is flushed a faint pink.
    red = Mark("#6A1212")
    hot = Mark("#B83030")
    lid = Mark("#9A3434")
    hot.put([(8, 10), (12, 10)])
    red.put([(9, 10), (11, 10), (8, 9), (12, 9)])
    lid.put([(9, 9), (11, 9), (10, 9), (10, 10)])
    cells = [p for c in range(2, 7) for r in (2, 3) for p in head_side(c, r)]
    return [red, hot, lid] + fur(cells, ("#C49890", "#D4B0AA", "#E2CAC4"), 2802, cover=80, alpha=190)


def looming():
    # Dark rings round the eyes: a ring of dark gray fur runs round each eye, on
    # the outer columns of the face and on the sides of the head over and
    # under the line of the eyes.
    dark = Mark("#4A4542")
    soft = Mark("#8C857E", alpha=210)
    put(dark, [(7, 9), (13, 9), (7, 10), (13, 10), (7, 11), (13, 11)])
    put(soft, [(7, 12), (13, 12)])
    for c in (3, 4, 5, 6):
        for r in (0, 1, 4):
            (soft if r == 0 or c == 3 else dark).put(head_side(c, r))
    return [dark, soft]


def pull_down():
    # A wet face: the low part of the head and the sides of the snout are
    # wet, slicked gray fur, with pale wet glints.
    wet = Mark("#7A8086")
    drip = Mark("#5A6066")
    glint = Mark("#C8D8E8")
    for c in range(1, 7):
        for r in (5, 6):
            (drip if r == 6 and c % 2 else wet).put(head_side(c, r))
    for c in (1, 2):
        (glint if c == 2 else wet).put(head_side(c, 4))
    for c in range(3):
        for r in range(3):
            (glint if (c, r) == (1, 0) else drip if r == 2 else wet).put(snout_side(c, r))
    put(wet, [(7, 13), (13, 13)])
    return [wet, drip, glint]


def cub_call():
    # Wide, round ears: each ear has a dark rim and a pale pink inside, and a
    # soft gray ring of fur round the base of the ears, on the back of the
    # top and the sides of the head, makes the ears look wide and round.
    rim = Mark("#4A4442")
    pink = Mark("#EAB0AC")
    base = Mark("#C4BCB6")
    inside = {(27, 1), (28, 1), (27, 2), (28, 2)}
    for x in range(26, 32):
        for y in range(0, 3):
            (pink if (x, y) in inside else rim).put((x, y))
    for c in range(7):
        for r in range(5):
            if r <= 2 or c in (0, 6):
                base.put(head_top(c, r))
    for c in (1, 2):
        for r in range(4):
            if (c, r) != (2, 3):
                (rim if r == 0 else base).put(head_side(c, r))
    return [rim, pink, base]


def armor_gnaw():
    # A scarred muzzle: the muzzle is gray and bare, and a pink scar runs
    # across the top of the snout and over the nose, with short scars at
    # the corners of the front.
    bare = Mark("#B8ACAA")
    scar = Mark("#B86A70")
    nose = Mark("#3A2A2C")
    for c in range(5):
        for r in range(3):
            (scar if r == 1 else bare).put(snout_top(c, r))
    for c in range(5):
        for r in range(3):
            if r == 0:
                (scar if c in (0, 4) else bare).put(snout_front(c, r))
            elif c in (0, 4):
                (scar if r == 1 else bare).put(snout_front(c, r))
            else:
                (scar if (c, r) == (2, 1) else nose).put(snout_front(c, r))
    return [bare, scar, nose]


# The neck and the chest.

def den_wall():
    # A thick ruff of fur round the neck: long, cream strands of fur over
    # the front of the shoulders, the back, and down the sides, thick at
    # the neck and ragged where they end.
    cells = []
    for c in range(6):
        cells += shoulder(c, 0) + shoulder(c, 1) + (shoulder(c, 2) if (c * 5) % 3 else [])
    for c in range(12):
        cells += shoulder_back(c, 0) + shoulder_back(c, 1) + (shoulder_back(c, 2) if (c * 5) % 3 else [])
    return fur(cells, ("#CDBC96", "#E2D2AE", "#F0E6CC"), 2301, cover=85, alpha=220)


def warning_growl():
    # Raised fur on the throat: a ridge of darker, bristling fur runs down
    # the throat under the head, on the low front of each shoulder.
    cells = [p for r in range(6) for c in (7, 8, 9) for p in shoulder(c, r) if not (c == 7 and r == 5)]
    return fur(cells, ("#7E766E", "#9A928A", "#B8B0A6"), 2804, cover=85, alpha=220)


def front_guard():
    # A thick ruff on the chest: thick, long fur with gray roots on the high
    # rows of the chest, round the neck.
    tuft = Mark("#E2D8C8")
    root = Mark("#8A8278")
    for c in range(12):
        for r in range(5):
            (root if (c + 2 * r) % 3 == 0 else tuft).put(chest(c, r))
    return [tuft, root]


def shock_fat():
    # Thick fur on the chest: the low rows of the chest have dense, warm gray
    # fur in heavy strands, deeper in the middle.
    cells = [p for c in range(12) for r in range(5, 10) for p in chest(c, r)]
    return fur(cells, ("#A49C92", "#BEB6AC", "#D6CEC2"), 2803, cover=80, alpha=210)


# The shoulders.

def shield_swat():
    # Torn fur on the shoulders: ragged tufts of fur are torn out of the high
    # part of each shoulder, and gray skin and raw red marks show in the
    # gaps.
    skin = Mark("#A0908C")
    raw = Mark("#B85A5A")
    tuft = Mark("#E0D8D0")
    for c in range(4):
        for r in range(2, 7):
            n = noise100(c, r, 9101)
            if (r in (2, 6) or c == 0) and n < 15:
                continue
            (raw if n < 30 else skin if n < 75 else tuft).put(shoulder(c, r))
    return [skin, raw, tuft]


def wide_swipe():
    # Wide, strong shoulders: the big muscle of each shoulder bulges. A soft
    # gray shade covers it, and a dark gray arc marks its back and low edge.
    shade = Mark("#DCD6D0")
    arc = Mark("#8E8680")
    edge = {(0, 10), (1, 11), (2, 11), (3, 11), (4, 10), (5, 9), (6, 8), (6, 7)}
    for c in range(7):
        for r in range(7, 12):
            (arc if (c, r) in edge else shade).put(shoulder(c, r))
    for c in (4, 5, 6):
        for r in range(2, 6):
            (arc if (c, r) in ((6, 2), (6, 3)) else shade).put(shoulder(c, r))
    return [shade, arc]


def tall_stance():
    # A long, pale chest: a band of long, cream fur runs from the chest back
    # along the low part of each shoulder.
    cells = [p for c in (7, 8, 9) for r in range(6, 12) for p in shoulder(c, r)]
    return fur(cells, ("#D8C8A4", "#E8DABA", "#F2E8D0"), 2811, cover=85, alpha=210)


def keen_watch():
    # A pale stripe down the nape: a cream stripe with gray edges runs down
    # the middle of the back of the shoulders and over the ledge behind them.
    cream = Mark("#F4E6C0")
    edge = Mark("#A89C88")
    for c in range(4, 8):
        for r in range(2, 12):
            (edge if c in (4, 7) else cream).put(shoulder_back(c, r))
    for c in range(4, 10):
        (edge if c in (4, 9) else cream).put(ledge(c, 0))
    return [cream, edge]


# The back.

def seal_hunter():
    # A darker line of fur down the back: a band of gray fur runs down the
    # middle of the back half, as the low fur of a hunter that lies on ice.
    cells = [p for c in range(5, 9) for r in range(14) for p in back(c, r)]
    return fur(cells, ("#8A847E", "#A49E96", "#BEB8AE"), 2808, cover=82, alpha=215)


def slick_coat():
    # Slick, oily fur on the back: the fur beside the stripe lies flat in
    # gray strands, with a faint blue green sheen on their tips.
    cells = [p for c in (2, 3, 4, 9, 10, 11) for r in range(14) for p in back(c, r)]
    return fur(cells, ("#8A8E90", "#A4AAAA", "#A8C4C4"), 2807, cover=78, alpha=210)


def bulk():
    # A broad, heavy back: thick fur makes a soft, warm shade on the edges of
    # the back, the top of each flank, and the high rows of the rump, deeper
    # at the outer edges, so the back looks broad and heavy. The shade is in
    # strands of fur, and the white fur shows between them.
    cells = []
    for c in (0, 1, 12, 13):
        for r in range(14):
            cells += back(c, r)
    for c in (0, 1):
        for r in range(14):
            cells += flank(c, r)
    for c in range(14):
        for r in range(6, 11):
            cells += rump(c, r)
    return fur(cells, ("#B4AA9E", "#CEC4B8", "#E2DACE"), 2101, cover=80, alpha=200)


def ice_crust():
    # Plates of ice on the back: the gene model ice_crust_plates. The marks
    # are only on the model.
    return []


def ice_crust_model():
    # Plates of ice: six thick plates of blue ice lie on the back half, in
    # two rows along the two outer edges of the back, each turned a little.
    # The middle of the back stays open, so that the stripe of Seal Hunter
    # shows between the rows. The bone body turns by 90 degrees round x. Each
    # plate turns back by -90 degrees round x at its pivot on the top of the
    # back half (z 4 of the bone), so the box is upright: in the frame of the
    # pivot, -y is up and -z is the front. Each plate is 4 wide, 2 high, and 3
    # long, with gaps of 1.5 between the plates of a row.
    im = model_image(32, 16)

    def ice(f, x, y):
        if f == "top":
            return "#E8F8FF" if (x + y) % 4 == 0 else "#A8DCF4" if (x * 2 + y) % 5 else "#7CC0E4"
        if f == "bottom":
            return "#4A88B0"
        return "#DFF4FF" if y == 0 else "#5A9CC8"
    paint_box(im, 0, 0, 4, 2, 3, ice)
    parts = []
    for n, y in enumerate((-10.5, -6, -1.5)):
        for k, x in enumerate((-3, 7)):
            roll = 10 if k == 0 else -10
            parts.append({"bone": "body", "uv": [0, 0], "from": [x - 2, y - 1.5, 2], "size": [4, 2, 3],
                          "pivot": [x, y, 4], "rotation": [-90 + (4 if n == 1 else -4), roll, 0]})
    save_model("ice_crust_plates", im, parts)


# The flanks.

def red_fury():
    # Scars on the flanks: three thick, pink red scars of an old fight run
    # at a slant across the front of each flank, each with a dark red low
    # edge, and white fur between them.
    red = Mark("#B44C4C")
    dark = Mark("#7A3034")
    for off in (-3, 0, 3):
        for c in range(2, 7):
            r = c - 2 + off
            if 0 <= r <= 6:
                red.put(flank(c, r))
            if 0 <= r + 1 <= 6:
                dark.put(flank(c, r + 1))
    return [red, dark]


def wet_fur():
    # Wet fur on the flanks: the back of each flank is wet, slicked fur in
    # gray strands that run down, with a few bright, wet glints.
    cells = [p for c in range(2, 7) for r in range(7, 14) for p in flank(c, r)]
    marks = fur(cells, ("#8E9296", "#A6AAAE", "#C0C4C6"), 2805, cover=75, alpha=210)
    glint = Mark("#F4F8F8")
    for x, y in cells:
        if strand(x, y, 2806) > 95:
            glint.put((x, y))
    return marks + [glint]


def breach():
    # Wet fur on the low flanks, as a bear that comes out of the sea: the
    # fur there is slicked down in darker, gray strands that run down, with
    # a few bright, wet glints.
    cells = [p for c in range(7, 12) for r in range(14) for p in flank(c, r)]
    marks = fur(cells, ("#A4A6A6", "#BEC0C0", "#D2D4D2"), 2601, cover=70, alpha=200)
    glint = Mark("#F4F8F8")
    for x, y in cells:
        if strand(x, y, 2602) > 96:
            glint.put((x, y))
    return marks + [glint]


def blubber():
    # A thick, fat belly: the belly and the low rows of the rump have thick,
    # creamy fur in heavy strands, with a soft fold of shade at the top of
    # the rump part.
    cells = [p for c in range(14) for r in range(5) for p in rump(c, r)]
    cells += [(11 + c, 30 + r) for c in range(14) for r in range(14)]
    marks = fur(cells, ("#D8C8A4", "#E8DABA", "#F2E8D0"), 2201, cover=70, alpha=190)
    fold = Mark("#C2B49A", alpha=150)
    for c in range(14):
        if strand(c, 5, 2202) < 70:
            fold.put(rump(c, 5))
    return marks + [fold]


# The front legs.

def frost_bite():
    # Frost in the fur of the front legs: the tips of some strands are white
    # with frost and a pale ice blue, thick on rows 2 and 3, and fewer to row
    # 5, as frost that clings to the fur where the paw strikes.
    tip = Mark("#E6F2F8")
    ice = Mark("#B4D2E4")
    for row in range(2, 6):
        for x, y, f, c in leg_row(FRONT, FRONT_Y, row):
            s = strand(x, y, 2501)
            if s < 60 - (row - 2) * 14:
                (tip if s % 3 else ice).put((x, y), 255 if (x + y) % 2 else 225)
    return [tip, ice]


def hammer_blow():
    # Heavy front legs: the fur of the front legs, rows 3 to 6, is long and
    # dense, in darker, gray cream strands that hang down over the paws.
    cells = [(x, y) for row in range(3, 7) for x, y, f, c in leg_row(FRONT, FRONT_Y, row)]
    return fur(cells, ("#8E867E", "#ACA49A", "#C8C0B4"), 2401, cover=78, alpha=220)


def boat_breaker():
    # Wood splinters in the fur of the front legs: short, slanted splinters
    # of brown boat wood stick in the fur on rows 6 and 7 of the front legs.
    wood = Mark("#8A5A2A")
    dark = Mark("#4A2C12")
    for row in (6, 7):
        for x, y, f, c in leg_row(FRONT, FRONT_Y, row):
            k = (c + (1 if row == 7 else 0)) % 3
            if k == 0:
                wood.put((x, y))
            elif k == (1 if row == 7 else 2):
                dark.put((x, y))
    return [wood, dark]


def heavy_paw():
    # Heavy front paws: thick, long fur hangs over the paws, in darker, warm
    # gray strands on the low three rows of the front legs.
    cells = [(x, y) for row in range(7, 10) for x, y, f, c in leg_row(FRONT, FRONT_Y, row)]
    return fur(cells, ("#6E6862", "#8E8880", "#B0A89E"), 2801, cover=85, alpha=230)


# The hind legs.

def pounce_charge():
    # Strong hind legs: the thick muscles of the thighs show as soft bands of
    # shade in the fur, on the high part of the hind legs.
    cells = [(x, y) for row in (2, 4) for x, y, f, c in leg_row(HIND, HIND_Y, row)]
    return fur(cells, ("#A8A098", "#C2BAB0", "#D8D0C6"), 2810, cover=85, alpha=210)


def shore_guard():
    # Wet fur on the legs: rows 5 to 7 of the hind legs are wet, slicked fur
    # in gray strands.
    cells = [(x, y) for row in range(5, 8) for x, y, f, c in leg_row(HIND, HIND_Y, row)]
    return fur(cells, ("#868A8E", "#A2A6AA", "#BEC2C4"), 2809, cover=80, alpha=215)


def strong_stroke():
    # Dark webs between the toes: on row 8 of the hind legs, dark webs of
    # skin stand between pale toes, and a gray line on row 7 marks the top
    # of the webs.
    web = Mark("#2A3038")
    toe = Mark("#F4EEE8")
    line = Mark("#8A9098")
    for x, y, f, c in leg_row(HIND, HIND_Y, 8):
        (toe if c % 3 == 0 else web).put((x, y))
    for x, y, f, c in leg_row(HIND, HIND_Y, 7):
        if c % 3:
            line.put((x, y))
    return [web, toe, line]


def snow_pads():
    # Wide, pale pads on the paws: the low row of each hind paw is a wide,
    # pink gray pad with a dark edge.
    pad = Mark("#D4A8A4")
    edge = Mark("#6A5450")
    for x, y, f, c in leg_row(HIND, HIND_Y, 9):
        (edge if c in (0, HIND[f][1] - 1) else pad).put((x, y))
    return [pad, edge]


GENES = {
    "heavy_paw": heavy_paw, "armor_gnaw": armor_gnaw, "shield_swat": shield_swat,
    "pounce_charge": pounce_charge, "red_fury": red_fury, "frost_bite": frost_bite,
    "blubber": blubber, "ice_crust": ice_crust, "wet_fur": wet_fur, "shock_fat": shock_fat,
    "snow_pads": snow_pads, "den_wall": den_wall,
    "cub_call": cub_call, "long_watch": long_watch, "hot_blood": hot_blood,
    "warning_growl": warning_growl, "keen_watch": keen_watch, "shore_guard": shore_guard,
    "strong_stroke": strong_stroke, "boat_breaker": boat_breaker, "slick_coat": slick_coat,
    "pull_down": pull_down, "seal_hunter": seal_hunter, "breach": breach,
    "tall_stance": tall_stance, "hammer_blow": hammer_blow, "wide_swipe": wide_swipe,
    "front_guard": front_guard, "looming": looming, "bulk": bulk,
}

MODEL_GENES = {
    "ice_crust": (ice_crust_model, "ice_crust_plates"),
}


# The genes whose marks are drawn as fur already. The marks of the other
# genes get the fur treatment of furry() before they are written.
FUR_GENES = ("bulk", "blubber", "den_wall", "hammer_blow", "frost_bite", "breach", "heavy_paw", "hot_blood",
             "shock_fat", "warning_growl", "wet_fur", "slick_coat", "seal_hunter", "shore_guard", "pounce_charge",
             "tall_stance")


def with_fur(gene, make):
    def made():
        marks = make()
        if gene in FUR_GENES:
            return marks
        extra = []
        for n, mark in enumerate(marks):
            if isinstance(mark, TextureMark):
                extra += furry(mark, 2700 + n * 31 + len(gene))
        return marks + extra
    return made


if __name__ == "__main__":
    write_all({gene: with_fur(gene, make) for gene, make in GENES.items()}, MODEL_GENES, REGION_MAP, label="polar bear genes",
              texture="assets/minecraft/textures/entity/bear/polarbear.png")
