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
    # Dark red eyes: each eye is a dark red block of 2x2 with a bright red
    # middle, with dark red lids, and a thin red streak runs back from each
    # eye along the side of the head.
    red = Mark("#6A0808")
    hot = Mark("#E82020")
    lid = Mark("#9A2828")
    hot.put([(8, 10), (12, 10)])
    red.put([(9, 10), (11, 10), (8, 9), (12, 9)])
    lid.put([(9, 9), (11, 9), (10, 9), (10, 10)])
    for c in (2, 3, 4, 5, 6):
        (red if c >= 5 else lid).put(head_side(c, 3))
    for c in (3, 4, 5, 6):
        lid.put(head_side(c, 2))
    return [red, hot, lid]


def looming():
    # Dark rings round the eyes: a black ring of fur runs round each eye, on
    # the outer columns of the face and on the sides of the head over and
    # under the line of the eyes.
    dark = Mark("#141414")
    soft = Mark("#4A4A4E")
    put(dark, [(7, 9), (13, 9), (7, 10), (13, 10), (7, 11), (13, 11)])
    put(soft, [(7, 12), (13, 12)])
    for c in (3, 4, 5, 6):
        for r in (0, 1, 4):
            (soft if r == 0 or c == 3 else dark).put(head_side(c, r))
    return [dark, soft]


def pull_down():
    # A dark, wet face: the low part of the head and the sides of the snout
    # are dark gray and wet, with pale wet glints.
    wet = Mark("#3A4048")
    drip = Mark("#22262C")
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
    scar = Mark("#C8606C")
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
    # A pale ring of fur round the neck: a cream ring, with a gray shade at
    # its back edge, round the front of the shoulders, over the back and
    # down the sides.
    cream = Mark("#F2DCA8")
    shade = Mark("#B8A88A")
    for c in range(6):
        cream.put(shoulder(c, 0))
        shade.put(shoulder(c, 1))
    for c in range(12):
        cream.put(shoulder_back(c, 0))
        shade.put(shoulder_back(c, 1))
    return [cream, shade]


def warning_growl():
    # A dark stripe down the throat: a black stripe, two pixels wide with
    # gray edges, runs down the throat under the head, on the low front of
    # each shoulder.
    dark = Mark("#18181C")
    edge = Mark("#6A6A70")
    for r in range(5):
        dark.put(shoulder(8, r))
        dark.put(shoulder(9, r))
        edge.put(shoulder(7, r))
    edge.put(shoulder(8, 5))
    edge.put(shoulder(9, 5))
    return [dark, edge]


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
    # A dense, gray patch on the chest: the low rows of the chest are dense
    # gray fur, darker at the middle.
    gray = Mark("#8C8C90")
    dark = Mark("#5E5E64")
    for c in range(12):
        for r in range(5, 10):
            (dark if 3 <= c <= 8 and r >= 7 else gray).put(chest(c, r))
    return [gray, dark]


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
    # A long, pale chest: a long cream band runs from the chest back along
    # the low part of each shoulder, with a gray edge over it.
    cream = Mark("#F4E2B4")
    edge = Mark("#B8AC94")
    for c in (7, 8, 9):
        for r in range(6, 12):
            (edge if c == 7 else cream).put(shoulder(c, r))
    return [cream, edge]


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
    # A dark stripe down the back: a black stripe with gray edges runs down
    # the middle of the back half.
    dark = Mark("#141418")
    edge = Mark("#606068")
    for c in range(5, 9):
        for r in range(14):
            (edge if c in (5, 8) else dark).put(back(c, r))
    return [dark, edge]


def slick_coat():
    # Slick, oily fur on the back: the fur beside the stripe is dark and
    # slick, with blue and green oily sheens.
    oil = Mark("#4A5058")
    sheen = Mark("#6AA0A8")
    for c in (2, 3, 4, 9, 10, 11):
        for r in range(14):
            (sheen if (c + r) % 4 == 0 else oil).put(back(c, r))
    return [oil, sheen]


def bulk():
    # A broad, heavy back: thick fur makes a soft gray shade on the edges of
    # the back, the top of each flank, and the high rows of the rump, darker
    # at the outer edges, so that the back looks broad and heavy.
    soft = Mark("#DED8D2")
    deep = Mark("#ACA49C")
    for c in (0, 1, 12, 13):
        for r in range(14):
            (deep if c in (0, 13) else soft).put(back(c, r))
    for c in (0, 1):
        for r in range(14):
            (deep if c == 0 else soft).put(flank(c, r))
    for c in range(14):
        for r in range(6, 11):
            (deep if r == 10 else soft).put(rump(c, r))
    return [soft, deep]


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
    # Red scars on the flanks: three thick, red claw scars run at a slant
    # across the front of each flank, each with a dark red low edge, and
    # white fur between them.
    red = Mark("#C81818")
    dark = Mark("#6A0A0A")
    for off in (-3, 0, 3):
        for c in range(2, 7):
            r = c - 2 + off
            if 0 <= r <= 6:
                red.put(flank(c, r))
            if 0 <= r + 1 <= 6:
                dark.put(flank(c, r + 1))
    return [red, dark]


def wet_fur():
    # Wet, dark fur on the flanks: the back of each flank is wet, dark gray
    # fur in clumps, with a ragged edge and drips at its low edge.
    wet = Mark("#56606A")
    dark = Mark("#323840")
    for c in range(2, 7):
        for r in range(7, 14):
            edge = r == 7 or c == 2
            n = noise100(c, r, 8811)
            if edge and n < 45:
                continue
            (dark if n < 30 or c == 6 and r % 2 else wet).put(flank(c, r))
    return [wet, dark]


def breach():
    # Pale wave marks on the sides: pale, ice blue waves with blue troughs
    # run along the low part of each flank.
    foam = Mark("#E4F6FF")
    wave = Mark("#7AB4D8")
    for c in range(7, 11):
        for r in range(14):
            crest = 7 + (0, 1, 2, 1)[r % 4]
            if c == crest:
                foam.put(flank(c, r))
            elif c == crest + 1:
                wave.put(flank(c, r))
    return [foam, wave]


def blubber():
    # A thick, pale belly: the belly and the low rows of the rump are thick,
    # creamy fat fur, with a soft fold line at the top of the rump part.
    fat = Mark("#F2E2BC")
    fold = Mark("#C8B48C")
    for c in range(14):
        for r in range(6):
            (fold if r == 5 else fat).put(rump(c, r))
    for c in range(14):
        for r in range(14):
            (fold if r % 4 == 3 else fat).put([(11 + c, 30 + r)])
    return [fat, fold]


# The front legs.

def frost_bite():
    # Frost on the front legs: blue frost and white ice crystals cover the
    # high rows of the front legs, where it strikes.
    frost = Mark("#9CD4F0")
    crystal = Mark("#FFFFFF")
    deep = Mark("#5A9CC8")
    for row in (2, 3):
        for x, y, f, c in leg_row(FRONT, FRONT_Y, row):
            n = noise100(x, y, 7741)
            (crystal if n < 25 else deep if n > 80 else frost).put((x, y))
    return [frost, crystal, deep]


def hammer_blow():
    # Heavy, dark front legs: a dark gray band of heavy fur on rows 4 and 5
    # of the front legs.
    dark = Mark("#4A4A50")
    edge = Mark("#7A7A80")
    for row in (4, 5):
        for x, y, f, c in leg_row(FRONT, FRONT_Y, row):
            (edge if row == 4 else dark).put((x, y))
    return [dark, edge]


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
    # Dark, heavy front paws: the low two rows of the front legs are dark and
    # heavy, with a gray edge on top.
    dark = Mark("#2A2A2E")
    edge = Mark("#6A6A70")
    for row in (8, 9):
        for x, y, f, c in leg_row(FRONT, FRONT_Y, row):
            (edge if row == 8 else dark).put((x, y))
    return [dark, edge]


# The hind legs.

def pounce_charge():
    # Strong hind legs with gray bands: two gray bands with a pale gap
    # between them on the high part of the hind legs.
    gray = Mark("#6E6E74")
    gap = Mark("#D8D4D0")
    for row, m in ((2, gray), (3, gap), (4, gray)):
        for x, y, f, c in leg_row(HIND, HIND_Y, row):
            m.put((x, y))
    return [gray, gap]


def shore_guard():
    # Wet, dark fur on the legs: rows 5 and 6 of the hind legs are wet,
    # dark fur in clumps.
    wet = Mark("#4C545C")
    dark = Mark("#2C3238")
    for row in (5, 6):
        for x, y, f, c in leg_row(HIND, HIND_Y, row):
            (dark if noise100(x, y, 6611) < 40 else wet).put((x, y))
    return [wet, dark]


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


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="polar bear genes",
              texture="assets/minecraft/textures/entity/bear/polarbear.png")
