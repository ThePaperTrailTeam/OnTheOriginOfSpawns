"""Make the gene visuals of the bee, from design/species/bee.md.

Usage: python3 tools/make_bee_marks.py (from the root of the repository)

The bee texture is 64x64, and it uses the bee region map. The plain, the
angry, the nectar, and the angry nectar textures use the same layout, so one
set of marks fits all of them. The marks are for the adult. The baby has its
own model and texture. No gene changes the model. The parts, from
AdultBeeModel:
- the body, 7x7x10 at uv (0, 0). The face is its front, and the tail end is
  its back. The script cuts the body into 10 slices, from slice 0 at the
  head to slice 9 at the tail. A slice is a row of the top face and a
  column of each side. The rows of a side count from the top (0) to the
  bottom (6). The bottom of the body does not show from the usual views.
- the eyes: columns 0 and 1, and 5 and 6, of rows 3 to 5 of the face, and
  rows 3 to 5 of slice 0 of each side.
- the stinger: two pixels, the tip (26, 9) and the base (27, 9).
- the antennae: six drawn pixels, on the side faces of the two antennae.
- the wings: the outline of the wing on the top face of uv (0, 18). The
  inside of the wing is clear, and a mark cannot paint a clear pixel.
- the legs: twelve drawn pixels on the three planes of the legs.

The bee is small, so each mark is bold: full slices, strong colors, and
dark or pale edges. Each gene keeps to its own zone, so that the marks
stack:
- The face. Long Buzz has the eyes. Ambush Sting has dark rims beside and
  under the eyes, which make them wide. Hive Memory has a pale mark down
  the middle, between the eyes. Hive Call has the tips of the antennae and
  dark spots at their roots on the top row of the face. Fog Venom has the
  rest of the
  antennae, the corners and the middle of the top row, and the corners of
  row 1.
- The tail end. Needle Point has the tip of the stinger and a white cross at
  its root. Second Sting has the base of the stinger and the four corners
  round the root (a gold ring). Barbed Sting has dark lines from the root
  out to the edges. Bitter Sting has the other cells of the next ring (a
  green band). Round Shell has the four corners of the face, and Spiked
  Shell the cells between them.
- The body, by slices. The top: Alarm Scent (slices 0 and 1), Night Flight
  (2 and 3), Swarm Might (4 and 6), Fury Sting (5 and 7), and Rot Venom (8).
  The high two rows of the sides: Alarm Scent (0 and 1), Chitin (2 and 3),
  Wet Wings (4 and 5, also row 2), Soot Shell (6 and 7), and Rot Venom (8).
  Row 2 of the sides: Bane Ward. Rows 3 and 4: Sap Venom (1 to 3), Zigzag (4 and 5), and
  Smother (6 to 8). Rows 5 and 6, and the bottom: Burst Shell (0 to 3) and
  Venom Cloud (4 to 8). Slice 9, the end of the body: Deep Venom.
- The wings. Dive Sting has the tips, Escort Flight the inner lines (the
  veins), and Fast Wings the rest of the outline.
- The legs. Flit has the legs, and row 6 of the sides on slices 1 and 3.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_zombified_piglin_marks import write_all

REGION_MAP = "originofspawns:textures/region/bee.png"


def Mark(tint, **kw):
    return TextureMark(tint, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def top(c, k):
    """A pixel of the top of the body: column c (0 to 6) of slice k."""
    return [(10 + c, 9 - k)]


def bottom(c, k):
    return [(17 + c, 9 - k)]


def side(k, r):
    """A pixel of the two sides of the body: slice k, row r from the top."""
    return [(9 - k, 10 + r), (17 + k, 10 + r)]


def face(c, r):
    return [(10 + c, 10 + r)]


def tail(c, r):
    """A pixel of the tail end. The stinger sits at its middle, (3, 3)."""
    return [(27 + c, 10 + r)]


STING_TIP, STING_BASE = (26, 9), (27, 9)
ANTENNA_TIPS = [(2, 4), (8, 7)]
ANTENNA_SHAFTS = [(3, 3), (4, 3), (6, 6), (7, 6)]
WING_TIPS = [(8, 19), (8, 20), (9, 18), (9, 21)]
WING_VEINS = [(10, 20), (11, 20), (10, 22), (11, 22)]
WING_REST = [(10, 18), (11, 18), (12, 19), (13, 20), (14, 21), (14, 22), (12, 23), (13, 23)]
LEGS = [(28, 1), (30, 1), (28, 2), (30, 2), (27, 3), (31, 3), (27, 4), (31, 4), (27, 5), (31, 5), (27, 6), (31, 6)]


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


def slice_top(mark, k):
    for c in range(7):
        mark.put(top(c, k))


# The face.

def long_buzz():
    # Red eyes: the eyes glow red, with a bright red middle, on the face and
    # round the front corners of the body.
    red = Mark("#B01010")
    hot = Mark("#FF3A2A")
    for c in (0, 1, 5, 6):
        for r in (3, 4, 5):
            (hot if r == 4 and c in (1, 5) else red).put(face(c, r))
    for r in (3, 4, 5):
        red.put(side(0, r))
    return [red, hot]


def ambush_sting():
    # Dark, wide eyes: black rims beside and under each eye make the eyes
    # wide and dark.
    dark = Mark("#0A0A10")
    for c in (2, 4):
        for r in (3, 4, 5):
            dark.put(face(c, r))
    for c in (0, 1, 5, 6):
        dark.put(face(c, 6))
    return [dark]


def hive_memory():
    # A pale mark between the eyes: a cream white stripe runs down the middle
    # of the face.
    pale = Mark("#FFF8E8")
    for r in (2, 3, 4, 5):
        pale.put(face(3, r))
    return [pale]


def hive_call():
    # Dark antenna tips: the tips of the antennae are black, and small dark
    # spots mark the roots of the antennae on the brow.
    dark = Mark("#08080C")
    root = Mark("#3A2412")
    put(dark, ANTENNA_TIPS)
    for c in (1, 2, 4, 5):
        root.put(face(c, 0))
    return [dark, root]


def fog_venom():
    # Pale, gray antennae: the antennae are pale gray, and pale gray fuzz
    # covers the corners and the middle of the brow.
    gray = Mark("#C8CCD0")
    put(gray, ANTENNA_SHAFTS)
    for c in (0, 3, 6):
        gray.put(face(c, 0))
    for c in (0, 6):
        gray.put(face(c, 1))
    return [gray]


# The tail end and the stinger.

def needle_point():
    # A white tip on the stinger: the tip of the stinger is white, and a
    # white cross marks the root of the stinger on the tail end.
    white = Mark("#FFFFFF")
    white.put(STING_TIP)
    for c, r in ((3, 3), (2, 3), (4, 3), (3, 2), (3, 4)):
        white.put(tail(c, r))
    return [white]


def second_sting():
    # A gold ring at the base of the stinger: the base of the stinger and the
    # four corners round its root are bright gold.
    gold = Mark("#FFD020")
    gold.put(STING_BASE)
    for c, r in ((2, 2), (4, 2), (2, 4), (4, 4)):
        gold.put(tail(c, r))
    return [gold]


def barbed_sting():
    # A long, dark stinger: black lines run from the root of the stinger out
    # to the four edges of the tail end, as the barbs of a long stinger.
    dark = Mark("#0A0606")
    for c, r in ((3, 1), (3, 0), (3, 5), (3, 6), (1, 3), (0, 3), (5, 3), (6, 3)):
        dark.put(tail(c, r))
    return [dark]


def bitter_sting():
    # A green band at the base of the stinger: a bright green band runs
    # round the root of the stinger.
    green = Mark("#40C020")
    dark = Mark("#1A6010")
    for c in range(1, 6):
        for r in range(1, 6):
            if max(abs(c - 3), abs(r - 3)) == 2 and c != 3 and r != 3:
                (dark if (c + r) % 2 else green).put(tail(c, r))
    return [green, dark]


def round_shell():
    # A hard, round tail end: hard, dark brown shell rounds off the four
    # corners of the tail end, with a shiny edge.
    shell = Mark("#3A2010")
    shine = Mark("#C89050")
    for cx, cy in ((0, 0), (6, 0), (0, 6), (6, 6)):
        dx = 1 if cx == 0 else -1
        dy = 1 if cy == 0 else -1
        shell.put(tail(cx, cy))
        shine.put(tail(cx + dx, cy))
        shine.put(tail(cx, cy + dy))
    return [shell, shine]


def spiked_shell():
    # Tiny, dark spikes on the tail end: black spikes with pale points stand
    # round the edge of the tail end.
    dark = Mark("#000000")
    point = Mark("#E8E0C8")
    for c, r in ((2, 0), (4, 0), (0, 2), (0, 4), (6, 2), (6, 4), (2, 6), (4, 6)):
        (point if (c + r) % 4 == 2 else dark).put(tail(c, r))
    return [dark, point]


# The body.

def deep_venom():
    # A swollen, green tail end: the last slice of the body is swollen and
    # venom green, with a pale green shine.
    green = Mark("#38A020")
    shine = Mark("#A8F070")
    for c in range(7):
        (shine if c in (2, 3) else green).put(top(c, 9))
        green.put(bottom(c, 9))
    for r in range(7):
        (shine if r == 1 else green).put(side(9, r))
    return [green, shine]


def alarm_scent():
    # Orange fuzz on the front of the back: bright orange fuzz covers the
    # front two slices of the back and of the high rows of the sides.
    orange = Mark("#FF7A10")
    tip = Mark("#FFC070")
    for k in (0, 1):
        for c in range(7):
            (tip if (c + k) % 3 == 0 else orange).put(top(c, k))
        for r in (0, 1):
            (tip if (r + k) % 2 else orange).put(side(k, r))
    return [orange, tip]


def night_flight():
    # A dark blue sheen on the back: slices 2 and 3 of the back shine dark
    # blue, with a light blue gleam.
    blue = Mark("#202A70")
    gleam = Mark("#5A7AE0")
    for k in (2, 3):
        for c in range(7):
            (gleam if c == k else blue).put(top(c, k))
    return [blue, gleam]


def swarm_might():
    # Gold bands on the back: two bright gold bands cross the back, on
    # slices 4 and 6.
    gold = Mark("#FFD020")
    for k in (4, 6):
        slice_top(gold, k)
    return [gold]


def fury_sting():
    # Red stripes on the back: two red stripes cross the back, on slices 5
    # and 7.
    red = Mark("#D01818")
    for k in (5, 7):
        slice_top(red, k)
    return [red]


def rot_venom():
    # Black spots on the back: black spots cover slice 8 of the back and of
    # the high rows of the sides.
    dark = Mark("#000000")
    rot = Mark("#4A5020")
    for c in range(7):
        (dark if c % 2 == 0 else rot).put(top(c, 8))
    for r in (0, 1):
        (dark if r == 0 else rot).put(side(8, r))
    return [dark, rot]


def chitin():
    # Dark plates on the back: dark, shiny plates cover the high two rows of
    # the sides on slices 2 and 3, under the wings.
    plate = Mark("#20180F")
    edge = Mark("#7A6040")
    for k in (2, 3):
        for r in (0, 1):
            (edge if r == 1 and k == 3 else plate).put(side(k, r))
    return [plate, edge]


def wet_wings():
    # A shiny, wet back: the high three rows of the sides on slices 4 and 5
    # are wet and dark, with white glints.
    wet = Mark("#2A3A4A")
    glint = Mark("#E8F4FF")
    for k in (4, 5):
        for r in (0, 1, 2):
            (glint if (k, r) in ((4, 0), (5, 1)) else wet).put(side(k, r))
    return [wet, glint]


def soot_shell():
    # Soot on the back: black soot with gray ash covers the high two rows of
    # the sides on slices 6 and 7.
    soot = Mark("#1A1818")
    ash = Mark("#6A6868")
    for k in (6, 7):
        for r in (0, 1):
            (ash if (k + r) % 2 else soot).put(side(k, r))
    return [soot, ash]


def bane_ward():
    # Silver flecks on the back: bright silver flecks sit along row 2 of the
    # sides, under the edge of the back. Wet Wings keeps slices 4 and 5.
    silver = Mark("#E0E8F0")
    gray = Mark("#8A949E")
    for k in (0, 1, 2, 3, 6, 7, 8):
        (silver if k % 2 == 0 else gray).put(side(k, 2))
    return [silver, gray]


def smother():
    # Dark fuzz on the sides: thick, dark brown fuzz with gray tips covers
    # rows 3 and 4 of the sides on slices 6 to 8, near the tail.
    fuzz = Mark("#1A1210")
    tip = Mark("#6A6060")
    for k in (6, 7, 8):
        for r in (3, 4):
            (tip if (k + r) % 2 else fuzz).put(side(k, r))
    return [fuzz, tip]


def zigzag():
    # Zigzag stripes on the sides: a white zigzag line runs over rows 3 and
    # 4 of the sides, on slices 4 and 5, with a black line beside it.
    white = Mark("#FFFFFF")
    dark = Mark("#000000")
    for k in (4, 5):
        hi = 3 if k % 2 else 4
        white.put(side(k, hi))
        dark.put(side(k, 7 - hi))
    return [white, dark]


def sap_venom():
    # Amber stripes on the sides: amber stripes with dark amber edges run
    # down rows 3 and 4 of the sides, on slices 1 to 3, behind the eyes.
    amber = Mark("#D06A08")
    dark = Mark("#6A3006")
    for k in (1, 2, 3):
        for r in (3, 4):
            (dark if k == 2 else amber).put(side(k, r))
    return [amber, dark]


def burst_shell():
    # Gray bands on the belly: gray bands with pale edges cross the low two
    # rows of the sides and the belly, on slices 0 to 3. The eye keeps row 5
    # of slice 0, and the roots of the legs of Flit keep row 6 of slices 1
    # and 3.
    gray = Mark("#5A5E64")
    pale = Mark("#B8BCC2")
    for k in (0, 1, 2, 3):
        for r in (5, 6):
            if (k, r) not in ((0, 5), (1, 6), (3, 6)):
                (pale if k % 2 else gray).put(side(k, r))
        for c in range(7):
            (pale if k % 2 else gray).put(bottom(c, k))
    return [gray, pale]


def venom_cloud():
    # A pale, swollen belly: the low two rows of the sides and the belly are
    # pale cream and swollen on slices 4 to 8, with a soft shade.
    pale = Mark("#FFF4D8")
    shade = Mark("#D8C8A0")
    for k in range(4, 9):
        for r in (5, 6):
            (shade if r == 5 else pale).put(side(k, r))
        for c in range(7):
            pale.put(bottom(c, k))
    return [pale, shade]


# The wings and the legs.

def dive_sting():
    # Black wing tips: the tips of the wings are black.
    dark = Mark("#000000")
    put(dark, WING_TIPS)
    return [dark]


def escort_flight():
    # Dark veins in the wings: the inner lines of the wings are dark brown
    # veins.
    vein = Mark("#3A2410")
    put(vein, WING_VEINS)
    return [vein]


def fast_wings():
    # Pale, bright wings: the outline of the wings is bright, pale blue.
    bright = Mark("#B8F0FF")
    put(bright, WING_REST)
    return [bright]


def flit():
    # Long, pale legs: the legs are pale cream, and pale roots of the legs
    # stand on the low edge of each side, on slices 1 and 3.
    pale = Mark("#FFF0D0")
    put(pale, LEGS)
    pale.put(side(1, 6))
    pale.put(side(3, 6))
    return [pale]


GENES = {
    "barbed_sting": barbed_sting, "second_sting": second_sting, "needle_point": needle_point,
    "fury_sting": fury_sting, "ambush_sting": ambush_sting, "bitter_sting": bitter_sting,
    "deep_venom": deep_venom, "sap_venom": sap_venom, "fog_venom": fog_venom, "rot_venom": rot_venom,
    "venom_cloud": venom_cloud, "alarm_scent": alarm_scent,
    "hive_call": hive_call, "long_buzz": long_buzz, "hive_memory": hive_memory, "swarm_might": swarm_might,
    "smother": smother, "escort_flight": escort_flight,
    "fast_wings": fast_wings, "zigzag": zigzag, "dive_sting": dive_sting, "night_flight": night_flight,
    "flit": flit, "wet_wings": wet_wings,
    "chitin": chitin, "soot_shell": soot_shell, "burst_shell": burst_shell, "round_shell": round_shell,
    "bane_ward": bane_ward, "spiked_shell": spiked_shell,
}


if __name__ == "__main__":
    write_all(GENES, {}, REGION_MAP, label="bee genes",
              texture="assets/minecraft/textures/entity/bee/bee.png")
