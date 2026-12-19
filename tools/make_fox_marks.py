"""Make the gene visuals of the fox, from design/species/fox.md.

Usage: python3 tools/make_fox_marks.py (from the root of the repository)

The fox textures are 48x32, and they use the fox region map. The red fox,
the snow fox, and the sleep texture of each use one layout, so one set of
marks fits all of them. Most marks have an alpha under 255, so that the
colors of each texture show through. The kits have their own model and show
no marks. The item in the mouth is the vanilla item. The parts
(make_fox_region_map.py gives the uv of each part):
- the head. Its front is the face: 8 columns and 6 rows, with the eyes in
  columns 0 and 1, and 6 and 7, of row 3. On a side of the head, the script
  counts the columns from the face. The nose is a 4x2x3 box under the eyes.
  The ears are small boxes on the top of the head. Their back faces are the
  backs of the ears.
- the body. Its back face is the back of the fox, with row 0 at the
  shoulders and row 10 at the tail. On a side, the script counts the
  columns from the spine (0) to the belly (5).
- the legs: 6 rows, with the paw in row 5. The right legs share their
  pixels, and so do the left legs. The back face is the back of the leg.
- the tail: 9 rows, from the base (0) to the tip (8).
Each gene keeps to its own zone, so that the marks stack:
- The head. Magpie Eye has the eyes and a ring over and beside them. Night
  Sight has a band from each eye down to the nose: row 4 of the face and the
  outer columns of the top of the nose. Berry Gatherer has the front and the
  sides of the nose. Tail Wrap has the cheeks: the front columns of rows 3
  to 5 of the sides of the head.
- The ears. Snow Ear has the backs, and Light Sleeper the other faces.
- The body. Moon Trot has a stripe down columns 2 and 3 of the back. Coop
  Raider has a saddle on the other columns of rows 3 to 8 of the back and on
  the spine column of the sides. Seed Spreader has burrs on columns 2 to 5
  of the sides.
- The legs. High Pounce has the back face.
- The tail. Den Cache has rows 1 and 2. Thick Brush has the tip, rows 6 to 8
  and the end, and the edges of rows 3 to 5.
Soft Mouth, Silver Coat, and Bramble Hide change the color of a whole part.
They go under the marks of the other genes (order -1): the nose, the coat,
and the legs.
From the side, the face genes also put their mark on the front of the side
of the head, and the fixed marks have a light and a dark part, so that they
read on a red and on a white fox. Snow Ear (large, dark ears) and Light
Sleeper (tall, pale ears) are gene models over the vanilla ears.
This script needs Pillow.
"""
from bred_marks import Box, Mark, blob, noise100, put, vary, write_species
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image

REGION_MAP = "originofspawns:textures/region/fox.png"
TEXTURES = ["assets/minecraft/textures/entity/fox/" + n + ".png"
            for n in ("fox", "fox_sleep", "fox_snow", "fox_snow_sleep")]

HEAD = Box(1, 5, 8, 6, 6)
EARS = (Box(8, 1, 2, 2, 1), Box(15, 1, 2, 2, 1))
NOSE = Box(6, 18, 4, 2, 3)
BODY = Box(24, 15, 6, 11, 6)
LEGS = (Box(4, 24, 2, 6, 2), Box(13, 24, 2, 6, 2))
TAIL = Box(30, 0, 4, 9, 5)
SIDES = ("right", "front", "left", "back")

DARK = "#2E2228"
DEEP = "#5A3A2E"
PALE = "#F4EADA"


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "back")


def back(c, r):
    return BODY.at("back", c, r)


def legs(rows, faces=SIDES):
    return [p for b in LEGS for p in b.cells(faces, rows=rows)]


# The Snowdiver genes.

def high_pounce():
    # Pale lines on the backs of the legs: the back of each leg is pale from
    # the top to the paw.
    pale = Mark(PALE, alpha=215)
    put(pale, legs(range(5), ("back",)))
    # From the side, the line is on the back column of each side of the
    # leg, with a shade on the front column, so that it reads on a dark and
    # on a white fox.
    shade = Mark(DEEP, alpha=170)
    for b in LEGS:
        for r in range(1, 5):
            put(pale, [b.at("right", 0, r), b.at("left", 1, r)])
            put(shade, [b.at("right", 1, r), b.at("left", 0, r)])
    return [pale, shade]


def snow_ear():
    # Large ears with dark backs: the back of each ear is dark.
    dark = Mark(DARK, alpha=230)
    for b in EARS:
        put(dark, b.cells("back"))
    return [dark]


def coop_raider():
    # Dark, ragged patches on the shoulders and the flanks, as from a fight
    # in a coop: round, uneven dark patches lie on the back and on the high
    # column of the sides, with soft edges.
    dark = Mark(DARK, alpha=190)
    edge = Mark(DEEP, alpha=120)
    for cc, cr in ((0.8, 4.5), (5.0, 6.5)):
        core = set(blob(cc, cr, 1.2, 1.8, 5001, 0.4))
        for c, r in blob(cc, cr, 1.9, 2.6, 5002, 0.4):
            # Columns 2 to 4 of the back are the stripe of Moon Trot.
            if c in (0, 1, 5) and 3 <= r < 9:
                put(dark if (c, r) in core else edge, back(c, r))
    for r in range(3, 9):
        n = noise100(0, r, 5003)
        if 4 <= r <= 7 and n < 80:
            put(dark, flank(0, r))
        elif n < 60:
            put(edge, flank(0, r))
    edge.pixels = {p: g for p, g in edge.pixels.items() if p not in dark.pixels}
    return [vary(dark, 0.3, 5004), vary(edge, 0.3, 5005)]


# The Fetcher genes.

def soft_mouth():
    # A pale, clean muzzle: the nose is pale.
    pale = Mark(PALE, alpha=170, order=-1)
    put(pale, NOSE.cells())
    # A soft gray line along the low edge of the sides of the muzzle, at
    # uneven places, so that the pale muzzle reads by value on the snow fox.
    lip = Mark("#7A6E66", alpha=175, order=-1)
    for p in NOSE.sides(range(3), (1,)):
        if noise100(*p, 2471) < 70:
            pale.pixels.pop(p, None)
            lip.put(p, 205 + noise100(*p, 2472) * 50 // 100)
    return [pale, lip]


def magpie_eye():
    # Bright, pale eyes with a dark ring: the eyes are bright and pale, and a
    # dark ring lies over them and beside them.
    eye = Mark("#E8E4C8", alpha=230, materials=["eyes"])
    ring = Mark(DARK, alpha=215)
    put(eye, [face(1, 3), face(6, 3)])
    put(ring, [face(c, 2) for c in (0, 1, 6, 7)] + [face(2, 3), face(5, 3)])
    # The eye and its ring wrap round onto the front of the side of the
    # head, so that they show from the side.
    side_eye = Mark(PALE, alpha=230)
    put(ring, HEAD.side(0, 2, "front") + HEAD.side(1, 2, "front"))
    put(side_eye, HEAD.side(0, 3, "front") + HEAD.side(1, 3, "front"))
    return [eye, ring, side_eye]


def den_cache():
    # A pale band near the base of the tail: the fur of rows 1 and 2 of the
    # tail is pale, with a ragged edge, and a soft dark fur lies at its
    # base, so that it also reads on a white fox.
    pale = Mark(PALE, alpha=210)
    soft_pale = Mark(PALE, alpha=120)
    edge = Mark(DEEP, alpha=150)
    for p in TAIL.cells(SIDES, rows=(1,)):
        pale.put(p)
    for p in TAIL.cells(SIDES, rows=(2,)):
        (pale if noise100(*p, 5201) < 70 else soft_pale).put(p)
    for p in TAIL.cells(SIDES, rows=(0,)):
        if noise100(*p, 5202) < 75:
            edge.put(p)
    for p in TAIL.cells(("front", "back"), rows=(3,)):
        if noise100(*p, 5203) < 50:
            edge.put(p)
    return [vary(pale, 0.2, 5204), soft_pale, vary(edge, 0.3, 5205)]


# The Berrypicker genes.

def berry_gatherer():
    # A red stain round the nose: the front and the sides of the nose are
    # stained a berry red.
    red = Mark("#A8283A", alpha=200)
    deep = Mark("#6E1828", alpha=200)
    for x, y in NOSE.cells(("front", "right", "left")):
        (deep if noise100(x, y, 5101) < 35 else red).put((x, y))
    return [red, deep]


def seed_spreader():
    # Burrs in the fur of the flanks: small clusters of brown burrs stick in
    # the fur of the sides.
    burr = Mark("#5A4A2A", alpha=225)
    hook = Mark("#8A7A4A", alpha=200)
    for c0, r0 in ((2, 2), (4, 4), (3, 7), (2, 9), (4, 9)):
        put(burr, flank(c0, r0))
        put(hook, flank(c0 + 1, r0) if c0 < 5 else flank(c0, r0 + 1))
    return [burr, hook]


def bramble_hide():
    # Dark, rough fur on the legs, as from brambles: the high rows of the
    # legs are darker, in rough tufts, and the dark fades out down the leg.
    dark = Mark(DARK, alpha=165, order=-1)
    tuft = Mark(DEEP, alpha=160, order=-1)
    for x, y in legs(range(4)) + [p for b in LEGS for p in b.cells("top")]:
        (tuft if noise100(x, y, 5201) < 30 else dark).put((x, y))
    for x, y in legs((4,)):
        if noise100(x, y, 5206) < 55:
            tuft.put((x, y))
    return [vary(dark, 0.3, 5207), vary(tuft, 0.3, 5208)]


# The Dusker genes.

def night_sight():
    # A dark band from each eye to the nose: dark bands run down from the
    # inner corner of each eye, over row 4 of the face, to the outer columns
    # of the top of the nose.
    band = Mark(DARK, alpha=210)
    put(band, [face(1, 4), face(2, 4), face(5, 4), face(6, 4)])
    put(band, [NOSE.at("top", c, r) for c in (0, 3) for r in range(3)])
    # From the side, the band runs from under the eye down to the front of
    # the head.
    put(band, HEAD.side(0, 4, "front") + HEAD.side(1, 4, "front") + HEAD.side(0, 5, "front")
        + HEAD.side(1, 5, "front"))
    return [band]


def light_sleeper():
    # Tall, pale ears: the ears are pale, except their backs.
    pale = Mark(PALE, alpha=215)
    for b in EARS:
        put(pale, b.cells(("top", "right", "front", "left")))
    return [pale]


def moon_trot():
    # A dark stripe down the back: a dark stripe runs down the middle of
    # the back. It wanders, it is wider in some places, and it thins out at
    # both ends. From the side, it shows in uneven patches on the high row
    # of the sides, in front of and behind the dark of Coop Raider.
    stripe = Mark(DARK, alpha=200)
    soft_stripe = Mark(DARK, alpha=110)
    for r in range(11):
        end = r in (0, 10)
        shift = 1 if noise100(r // 2, 0, 5101) < 35 else 0
        for c in (2 + shift, 3 + shift):
            if c < 6:
                put(soft_stripe if end else stripe, back(c, r))
        if not end and noise100(r, 1, 5102) < 35:
            c = 1 + shift if noise100(r, 2, 5103) < 50 else 4 + shift
            if c < 6:
                put(soft_stripe, back(c, r))
    for r in (0, 1, 2, 9, 10):
        n = noise100(0, r, 5104)
        if n < 85:
            put(stripe if n < 55 else soft_stripe, flank(0, r))
    soft_stripe.pixels = {p: g for p, g in soft_stripe.pixels.items() if p not in stripe.pixels}
    return [vary(stripe, 0.25, 5105), soft_stripe]


# The Brushtail genes.

def thick_brush():
    # A thick, full tail with a white tip: the tip of the tail is white, and
    # light fur stands on the edges of the middle rows, so the tail looks
    # full.
    tip = Mark("#F6F4EE", alpha=230)
    fluff = Mark(PALE, alpha=150)
    put(tip, TAIL.cells(SIDES, rows=(6, 7, 8)) + TAIL.cells("bottom"))
    for r in (3, 4, 5):
        put(fluff, [TAIL.at("right", 0, r), TAIL.at("right", 4, r), TAIL.at("left", 0, r), TAIL.at("left", 4, r)])
    return [tip, fluff]


def silver_coat():
    # Silver-gray tips on the fur: small, silver-gray tips lie over the
    # back, the sides, the top of the head, and the tail.
    tip = Mark("#B8B8BC", alpha=180, order=-1)
    cells = (BODY.cells(("back", "right", "left")) + HEAD.cells(("top", "right", "left", "back"))
             + TAIL.cells(("top", "back", "right", "left")))
    for x, y in cells:
        if noise100(x, y, 5301) < 22:
            tip.put((x, y))
    return [tip]


def tail_wrap():
    # A soft, pale ruff on the cheeks: pale, soft fur covers the cheeks, on
    # the front columns of the low rows of the sides of the head.
    # The ruff is on the back of the cheeks, with a shade over it, so that
    # it also reads on a white fox.
    ruff = Mark(PALE, alpha=215)
    shade = Mark(DEEP, alpha=180)
    put(shade, HEAD.side(2, 3, "front") + HEAD.side(2, 4, "front"))
    for c in (2, 3, 4, 5):
        for r in (3, 4, 5):
            if c > 2 or r == 5:
                put(ruff, HEAD.side(c, r, "front"))
        if c > 2:
            put(shade, HEAD.side(c, 2, "front"))
    return [ruff, shade]


# The ear models. On the bone head, -y is up. The vanilla ears are 2x2x1,
# from y -4 to -2 and z -4 to -3, at x -3 to -1 and 3 to 5. A gene ear sits
# over each vanilla ear and sinks 0.1 pixel into the head.

def snow_ear_model():
    # Large ears with dark backs: each ear is 3x3x1, dark on the back, the
    # sides, and the top, and a deep brown inside.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 3, 3, 1, lambda f, x, y: DEEP if f == "front" else DARK)
    save_model("snow_ear_ears", im, [
        {"bone": "head", "uv": [0, 0], "from": [x, -4.9, -4.15], "size": [3, 3, 1]} for x in (-3.5, 2.5)])


def light_sleeper_model():
    # Tall, pale ears: each ear is 2x4x1, 2 pixels taller than the vanilla
    # ear. A pink hollow runs up the front, the fur is darker at the low end,
    # and a few warm hairs break the pale back, so that the ear is not flat.
    im = model_image(16, 16)

    def ear(f, x, y):
        if f == "front":
            return ((PALE, PALE), ("#D8A090", PALE), ("#C08478", "#E6DCCA"), ("#A86C60", "#CDB89C"))[y][x]
        if f == "back":
            return ((PALE, PALE), (PALE, "#E0CDB0"), ("#E0CDB0", "#E6DCCA"), ("#C8A888", "#CDB89C"))[y][x]
        return ("#E6DCCA", "#E6DCCA", "#D8C8AC", "#BFA688")[y] if f in ("right", "left") else PALE
    paint_box(im, 0, 0, 2, 4, 1, ear)
    save_model("light_sleeper_ears", im, [
        {"bone": "head", "uv": [0, 0], "from": [x, -5.9, -4.15], "size": [2, 4, 1]} for x in (-3, 3)])


MODEL_GENES = {
    "snow_ear": (snow_ear_model, "snow_ear_ears"),
    "light_sleeper": (light_sleeper_model, "light_sleeper_ears"),
}


GENES = {
    "high_pounce": high_pounce, "snow_ear": snow_ear, "coop_raider": coop_raider,
    "soft_mouth": soft_mouth, "magpie_eye": magpie_eye, "den_cache": den_cache,
    "berry_gatherer": berry_gatherer, "seed_spreader": seed_spreader, "bramble_hide": bramble_hide,
    "night_sight": night_sight, "light_sleeper": light_sleeper, "moon_trot": moon_trot,
    "thick_brush": thick_brush, "silver_coat": silver_coat, "tail_wrap": tail_wrap,
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "fox genes", depth=0.5,
                  keep=("#E8E4C8", "#A8283A", "#6E1828"))
