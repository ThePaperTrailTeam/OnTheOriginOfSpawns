"""Make the gene visuals of the cow, from design/species/cow.md.

Usage: python3 tools/make_cow_marks.py (from the root of the repository)

The cow textures are 64x64, and they use the cow region map. The temperate,
warm, and cold cow, and the red and the brown mooshroom, use one layout, so
one set of marks fits all of them. Most marks have an alpha under 255, so
that the color of each variant shows through. The coat of the cold cow is a
second body box; each body mark goes on the body and on the coat. The calves
have their own models and show no marks. The parts (make_cow_region_map.py
gives the uv of each part):
- the head. Its front is the face: 8 columns and 8 rows. The eyes are in
  rows 2 and 3, in columns 0 and 1, and 6 and 7. Rows 6 and 7 are the light
  line over the muzzle. On a side of the head, the script counts the columns
  from the face. On the top of the head, row 5 is at the brow.
- the body. Its back face is the back of the cow, with row 0 at the
  shoulders and row 17 at the tail. Its front face is the belly. On a side,
  the script counts the columns from the spine (0) to the belly (9), and the
  rows from the shoulders (0) to the tail (17). The top face is the chest:
  row 0 is at the spine, row 9 at the belly. The painted udder is on the
  belly, in columns 3 to 8 of rows 12 to 17.
- the udder, a small box under the belly.
- the legs. All four legs use the same pixels. Row 11 is the hoof.
Each gene keeps to its own zone, so that the marks stack:
- The face. Herd Panic has a ring round each eye, on the face and on the
  front column of the sides. Winter Shag has the brow: row 0 of the face over
  the eyes, the brow rows of the top, and rows 1 and 2 of the sides.
  Some strands of Winter Shag hang into the high row of the ring of Herd
  Panic. Herd Guard has the middle of the brow: columns 2 to 5 of row 0 of the
  face, the middle of the top of the head, and row 0 of the sides.
- The neck and the shoulders. Bull Neck has rows 0 to 3 of the back, the
  spine columns of the sides there, and the spine rows of the chest.
  Oxhide has the creases on the shoulders: rows 0 to 5 of the sides,
  below the spine columns.
- The chest and the belly. Deep Brisket has the low rows of the chest and
  the front rows of the belly. Quick Fattening has the middle of the belly
  and the low columns of the sides there. Full Udder has the udder and the
  painted udder.
- The flanks. Marbled Flank has the back half of the sides, rows 11 to 17.
  Wet Nurse has a band round the middle of the body: rows 7 to 9 of the back
  and of the sides, above the low columns.
- The legs. Sure Hoof has rows 9 and 10.
Cream Milk, Sunbleached Hide, and Drove Stride change the color of a whole
part. They go under the marks of the other genes (order -1): the belly, the
back, and the low legs.
Long Horns is a gene model: long, pale horns with dark tips, on the bone
head. Its texture is its own.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, ragged, scatter, soft, write_species
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image

REGION_MAP = "originofspawns:textures/region/cow.png"
TEXTURES = ["assets/minecraft/textures/entity/cow/" + n + ".png"
            for n in ("cow_temperate", "cow_warm", "cow_cold", "mooshroom_red", "mooshroom_brown")]

HEAD = Box(0, 0, 8, 8, 6)
BODY = Box(18, 4, 12, 18, 10)
COAT = Box(20, 32, 12, 18, 10)
UDDER = Box(52, 0, 4, 6, 1)
LEG = Box(0, 16, 4, 12, 4)
BODIES = (BODY, COAT)

# The colors. A dark color moves toward purple, and a light color toward
# yellow, as the vanilla shade does.
DARK = "#3A2A2C"
DEEP = "#54403A"
PALE = "#E6D6B8"
CREAM = "#F0E4C8"
# The cream belly of Cream Milk keeps its tint, lighter than each coat.
MILK = "#F4ECD8"
PINK = "#B85A68"
TIP = "#F2CEC4"


def face(c, r):
    return HEAD.at("front", c, r)


def head_side(c, r):
    return HEAD.side(c, r, "front")


def head_top(c, r):
    """A pixel of the top of the head: row 5 is at the brow."""
    return HEAD.at("top", c, r)


def flank(c, r):
    """The pixels of the two sides of the body and of the coat: c from the spine, r from the shoulders."""
    return [p for b in BODIES for p in b.side(c, r, "back")]


def back(c, r):
    return [b.at("back", c, r) for b in BODIES]


def belly(c, r):
    return [b.at("front", c, r) for b in BODIES]


def chest(c, r):
    """A pixel of the chest: row 0 at the spine, row 9 at the belly."""
    return [b.at("top", c, r) for b in BODIES]


def legs(rows, faces=("right", "front", "left", "back")):
    return LEG.cells(faces, rows=rows)


# The udder and the belly.

def full_udder():
    # A full, deep pink udder with pale tips: the udder box and the udder on
    # the belly turn deep pink. The low row of each is pale, as full teats.
    # The pink also shows on the low edge of the back half of the sides.
    pink = Mark(PINK, alpha=230)
    tip = Mark(TIP, alpha=220)
    for x, y in UDDER.cells(("right", "front", "left", "back")):
        (tip if y == 6 else pink).put((x, y))
    put(tip, UDDER.cells("bottom"))
    put(pink, UDDER.cells("top"))
    for b in BODIES:
        for c in range(3, 9):
            for r in range(12, 18):
                edge = c in (3, 8) and r in (12, 17)
                if not edge:
                    (tip if r == 17 and c in (4, 7) else pink).put(b.at("front", c, r))
    # The full udder swells out under the low edge of the sides, so a
    # breeder sees it from the side.
    # The low column is pale, as the full teats, and the column over it is
    # deep pink. The pale reads on a dark cow, and the pink on a light one.
    for r in range(13, 18):
        put(tip, flank(9, r))
        if 13 <= r <= 16:
            put(pink, flank(8, r))
    return [pink, tip]


def cream_milk():
    # A cream belly that fades into the coat on the low sides: the belly is
    # cream, and the cream thins out over the two low columns of the sides.
    cream = Mark(MILK, alpha=215, order=-1)
    fade = Mark(MILK, alpha=185, order=-1)
    thin = Mark(MILK, alpha=115, order=-1)
    for c in range(12):
        for r in range(1, 18):
            put(cream, belly(c, r))
    for r in range(1, 18):
        put(fade, flank(9, r))
        put(thin, [p for p in flank(8, r) if noise100(p[0], p[1], 7102) < 60])
    return [cream, fade, thin]


def wet_nurse():
    # A pale band round the middle of the body: rows 7 to 9 of the back and
    # of the sides are pale. The rows next to the band blend into the coat,
    # with a ragged edge.
    band = Mark(PALE, alpha=195)
    cells = []
    for r in (7, 8, 9):
        for c in range(12):
            cells += back(c, r)
        for c in range(8):
            cells += flank(c, r)
    put(band, cells)
    near = []
    for r in (6, 10):
        for c in range(12):
            near += back(c, r)
        for c in range(8):
            near += flank(c, r)
    edge = soft(band, near, 95, seed=7201, share=70)
    return [band, edge]


# The chest and the flanks.

def deep_brisket():
    # A deep, dark fold of skin on the low chest: the low rows of the chest
    # are dark, with a light row over the fold, where the light hits it. The
    # dark goes on to the front of the belly.
    dark = Mark(DARK, alpha=190)
    deep = Mark(DEEP, alpha=195)
    lit = Mark(PALE, alpha=90)
    for c in range(12):
        lit.put(chest(c, 5))
        put(deep, chest(c, 6))
        put(dark, chest(c, 7) + chest(c, 8))
        put(deep, chest(c, 9))
        put(dark, belly(c, 0))
    for c in range(2, 10):
        if noise100(c, 0, 7301) < 70:
            put(deep, belly(c, 1))
    # From the side, the fold hangs under the front of the body: the low
    # columns of the front rows of the sides are dark.
    for c in (8, 9):
        put(dark, flank(c, 0) + flank(c, 1))
        put(deep, flank(c, 2))
    put(deep, flank(7, 0) + flank(7, 1))
    # A lit edge over the fold, so that the fold also reads on a dark cow.
    side_lit = Mark(PALE, alpha=200)
    for r in (0, 1, 2):
        put(side_lit, flank(6, r))
    put(side_lit, flank(7, 2))
    for c in range(12):
        if noise100(c, 9, 7302) < 40:
            dark.pixels.pop(chest(c, 7)[0], None)
            dark.pixels.pop(chest(c, 7)[1], None)
            put(deep, chest(c, 7))
    return [dark, deep, lit, side_lit]


def marbled_flank():
    # Pale, marbled streaks on the flanks: thin, pale streaks wind across the
    # middle of the sides, as the fat in marbled meat. They run along the
    # body and bend.
    streak = Mark(PALE, alpha=200)
    faint = Mark(PALE, alpha=110)
    for start, c0, length in ((11, 2, 6), (12, 5, 5), (13, 3, 5), (14, 6, 4), (11, 7, 3)):
        c = c0
        for r in range(start, min(18, start + length)):
            put(streak, flank(c, r))
            side = c + (1 if noise100(r, c0, 7401) < 50 else -1)
            if 1 <= side <= 7:
                put(faint, flank(side, r))
            if noise100(r, start, 7402) < 35:
                c = max(1, min(7, c + (1 if noise100(c, r, 7403) < 50 else -1)))
    faint.pixels = {p: g for p, g in faint.pixels.items() if p not in streak.pixels}
    return [streak, faint]


# The light belly of Quick Fattening keeps its tint, lighter than each coat.
FAT_PALE = "#EEDFC2"


def quick_fattening():
    # A round, light belly: a light oval fills the middle of the belly, and
    # it rounds out over the low columns of the sides, so the belly looks
    # full. The light keeps its tint, so that it is lighter than each coat.
    light = Mark(FAT_PALE, alpha=235)
    core = []
    for c in range(12):
        for r in range(4, 11):
            dx, dy = (c - 5.5) / 5.5, (r - 7.0) / 3.5
            if dx * dx + dy * dy <= 1.0:
                core += belly(c, r)
    for r in range(4, 12):
        core += flank(9, r)
    for r in range(5, 11):
        core += flank(8, r)
    put(light, core)
    near = [p for c in range(12) for r in range(3, 12) for p in belly(c, r)]
    near += [p for r in range(4, 12) for c in (8, 9) for p in flank(c, r)]
    return [light, soft(light, near, 80)]


# The hide.

def oxhide():
    # Dark creases on the shoulders: three dark creases run down each
    # shoulder, from the spine toward the belly, and bend back a little. A
    # light row in front of each crease is the fold that the light hits.
    crease = Mark(DARK, alpha=225)
    lit = Mark(PALE, alpha=150)
    for r0, c0, length in ((1, 3, 6), (3, 3, 6), (4, 4, 4)):
        for k in range(length):
            c = c0 + k
            r = r0 + (1 if k >= 3 else 0)
            if c > 5 and r < 3:
                break
            put(crease, flank(c, r))
            put(lit, flank(c, r - 1))
    lit.pixels = {p: g for p, g in lit.pixels.items() if p not in crease.pixels}
    return [crease, lit]


def sunbleached_hide():
    # A pale, bleached back: the back is pale and dull, and the pale fades
    # down the high columns of the sides.
    pale = Mark(PALE, alpha=150, order=-1)
    fade = Mark(PALE, alpha=90, order=-1)
    thin = Mark(PALE, alpha=45, order=-1)
    for c in range(12):
        for r in range(18):
            put(pale, back(c, r))
    for r in range(18):
        put(fade, flank(0, r))
        put(thin, [p for p in flank(1, r) if noise100(p[0], p[1], 7501) < 70])
    return [pale, fade, thin]


def winter_shag():
    # Long, rough hair on the brow, over the top of the eyes: long, rough
    # strands of a lighter brown cover the front of the top of the head and
    # the brow over each eye, and they hang down rows 1 to 3 of the sides.
    # Light and dark strands, so that the hair reads on a dark and on a
    # light cow.
    hair = Mark("#3A2820", alpha=235)
    tuft = Mark("#D8BC8C", alpha=230)
    cells = []
    for c in (0, 1, 6, 7):
        for r in range(1, 6):
            cells.append(head_top(c, r))
        cells.append(face(c, 0))
    for c in (0, 1, 2, 5, 6, 7):
        if noise100(c, 1, 7602) < 60:
            cells.append(face(c, 1))
    for c in range(1, 6):
        cells += head_side(c, 1)
        cells += head_side(c, 2)
    for c in range(2, 6):
        cells += head_side(c, 3)
    scatter([tuft, hair], cells, 100, 7601)
    return [hair, tuft]


# The horns and the neck.

def long_horns():
    # Long, pale horns with dark tips: the gene model long_horns_horns.
    return []


HORN = ("#D6CAAE", "#B8A888", "#8E7E66", "#3E3434", "#5A4C46")


def long_horns_model():
    # Long, pale horns with dark tips. Each horn grows from the vanilla horn
    # out to the side, and then it bends up. The base goes into the head, so
    # it does not float. On the bone head, -y is up, and the head is from
    # x -4 to 4. The vanilla horns are at x -5 to -4 and 4 to 5, y -5 to
    # -2. The warm cow has horns out to x -8 and 8. These go out to x -10 and
    # 10, and up to y -9.5. Each part is light on the top and dark on the
    # bottom.
    im = model_image(32, 32)
    light, mid, dark, tip, tip_light = HORN

    def shaft(f, x, y):
        if f == "top":
            return light
        if f == "bottom":
            return dark
        return light if y == 0 else mid

    def bend(f, x, y):
        if f == "top":
            return light
        if f == "bottom":
            return dark
        return mid if x == 0 else light if y < 2 else mid

    def point(f, x, y):
        if f == "top":
            return tip_light
        return tip
    paint_box(im, 0, 0, 4, 2, 2, shaft)
    paint_box(im, 0, 4, 2, 3, 2, bend)
    paint_box(im, 0, 9, 1, 2, 1, point)
    parts = []
    for side in (-1, 1):
        base = -7.9 if side < 0 else 3.9
        bend_x = -9.9 if side < 0 else 7.9
        tip_x = -9.4 if side < 0 else 8.4
        parts.append({"bone": "head", "uv": [0, 0], "from": [base, -4.5, -5.5], "size": [4, 2, 2],
                      "mirror": side > 0})
        parts.append({"bone": "head", "uv": [0, 4], "from": [bend_x, -7.5, -5.5], "size": [2, 3, 2],
                      "mirror": side > 0})
        parts.append({"bone": "head", "uv": [0, 9], "from": [tip_x, -9.5, -5.0], "size": [1, 2, 1],
                      "mirror": side > 0})
    save_model("long_horns_horns", im, parts)


def bull_neck():
    # A dark, thick crest on the top of the neck: the front rows of the back
    # are dark, and the dark goes down the high columns of the sides there
    # and over the high rows of the chest. The back edge of the crest is
    # ragged.
    dark = Mark(DARK, alpha=215)
    deep = Mark(DEEP, alpha=170)
    for c in range(12):
        for r in (0, 1, 2):
            put(dark, back(c, r))
        put(deep, [p for p in back(c, 3) if noise100(p[0], p[1], 7701) < 70])
        put(dark, chest(c, 0))
        put(deep, chest(c, 1))
    # The head hides the front rows of the sides, so the crest runs back to
    # row 4 there.
    for r in range(5):
        put(dark, flank(0, r))
        put(dark, flank(1, r))
    # A lit, ragged low edge of the crest, so that it also reads on a dark
    # cow.
    edge = Mark(PALE, alpha=170)
    for r in range(5):
        put(edge, [p for p in flank(2, r) if noise100(p[0], p[1], 7702) < 70])
    return [dark, deep, edge]


def herd_guard():
    # A dark, curly forelock between the horns: dark curls cover the middle
    # of the top of the head and fall to the middle of the brow and over the
    # high row of the sides.
    curl = Mark(DARK, alpha=225)
    lit = Mark("#7A5A48", alpha=215)
    for c in range(2, 6):
        for r in range(6):
            (lit if (c + 2 * r) % 4 == 0 else curl).put(head_top(c, r))
    for c in range(2, 6):
        (lit if c in (2, 4) else curl).put(face(c, 0))
    lit.put(face(3, 1))
    curl.put(face(4, 1))
    # The curls fall over the high row of each side of the head, so the
    # forelock shows from the side.
    # The curls have pale lights, so that they also read on a dark cow.
    shine = Mark("#B89478", alpha=225)
    for c in range(1, 6):
        put(shine if c % 2 == 1 else curl, head_side(c, 0))
    return [curl, lit, shine]


# The legs and the eyes.

def drove_stride():
    # Long, pale socks: the low half of each leg is pale, up to a ragged
    # edge.
    sock = Mark(PALE, alpha=185, order=-1)
    edge = Mark(PALE, alpha=100, order=-1)
    cells = legs(range(5, 11))
    put(sock, ragged(cells, legs([5]), 55, 7801))
    put(edge, [p for p in legs([4]) if noise100(p[0], p[1], 7802) < 60])
    return [sock, edge]


def herd_guard_model():
    # The forelock also stands up out of the top of the head, between the
    # horns, so that it shows in the outline of the cow: a low puff of dark
    # curls, 4x2x3, with a small curl, 2x1x2, on top. On the bone head, -y is
    # up, and the top of the head is at y -4, from x -4 to 4 and z -6 to 0.
    # Each part sinks 0.1 pixel into the part under it. The curls have pale
    # lights, so that they read on a dark cow too.
    im = model_image(16, 16)

    def curl(f, x, y):
        # Uneven locks: a light on the crown of a lock, then brown, then dark.
        n = noise100(x + 3 * len(f), y, 4711)
        return "#B89478" if n < 28 else "#7A5E4C" if n < 55 else DARK
    paint_box(im, 0, 0, 4, 2, 3, curl)
    paint_box(im, 0, 6, 2, 1, 2, curl)
    parts = [{"bone": "head", "uv": [0, 0], "from": [-2, -5.9, -5], "size": [4, 2, 3]},
             {"bone": "head", "uv": [0, 6], "from": [-1, -6.8, -4.5], "size": [2, 1, 2]}]
    save_model("herd_guard_forelock", im, parts)


def sure_hoof():
    # Dark bands over the hooves: rows 9 and 10 of each leg are dark, with a
    # soft edge in row 8.
    band = Mark(DARK, alpha=205)
    edge = Mark(DEEP, alpha=120)
    put(band, legs([9, 10]))
    # A pale row over the band, so that the band also reads on dark legs.
    lit = Mark(PALE, alpha=210)
    put(lit, legs([8]))
    put(lit, [p for p in legs([7]) if noise100(*p, 9811) < 50])
    return [band, lit]


def herd_panic():
    # A pale ring round each eye: pale rings go round the eyes, over the
    # face and the front column of the sides of the head.
    ring = Mark(PALE, alpha=235)
    cells = []
    for c in (0, 1, 2):
        cells += [face(c, 1), face(c, 4)]
    for c in (5, 6, 7):
        cells += [face(c, 1), face(c, 4)]
    for r in (2, 3):
        cells += [face(2, r), face(5, r)]
    for r in (1, 2, 3, 4):
        cells += head_side(0, r)
    for r in (3, 4):
        cells += head_side(1, r)
    put(ring, cells)
    return [ring]


GENES = {
    "full_udder": full_udder, "cream_milk": cream_milk, "wet_nurse": wet_nurse,
    "deep_brisket": deep_brisket, "marbled_flank": marbled_flank, "quick_fattening": quick_fattening,
    "oxhide": oxhide, "sunbleached_hide": sunbleached_hide, "winter_shag": winter_shag,
    "long_horns": long_horns, "bull_neck": bull_neck, "herd_guard": herd_guard,
    "drove_stride": drove_stride, "sure_hoof": sure_hoof, "herd_panic": herd_panic,
}

MODEL_GENES = {
    "long_horns": (long_horns_model, "long_horns_horns"),
    "herd_guard": (herd_guard_model, "herd_guard_forelock"),
}

FUR = ("wet_nurse", "marbled_flank", "quick_fattening", "bull_neck")


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "cow genes", depth=0.5, fur=FUR, keep=(FAT_PALE, MILK))
