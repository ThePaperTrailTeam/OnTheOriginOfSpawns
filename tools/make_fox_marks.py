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
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, write_species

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
    return [pale]


def snow_ear():
    # Large ears with dark backs: the back of each ear is dark.
    dark = Mark(DARK, alpha=230)
    for b in EARS:
        put(dark, b.cells("back"))
    return [dark]


def coop_raider():
    # A dark saddle on the back: a dark patch lies on the middle of the back,
    # on each side of the spine, and over the spine column of the sides.
    dark = Mark(DARK, alpha=200)
    edge = Mark(DEEP, alpha=140)
    for r in range(3, 9):
        put(dark, [back(c, r) for c in (0, 1, 4, 5)])
        put(dark if 4 <= r <= 7 else edge, flank(0, r))
    return [dark, edge]


# The Fetcher genes.

def soft_mouth():
    # A pale, clean muzzle: the nose is pale.
    pale = Mark(PALE, alpha=170, order=-1)
    put(pale, NOSE.cells())
    return [pale]


def magpie_eye():
    # Bright, pale eyes with a dark ring: the eyes are bright and pale, and a
    # dark ring lies over them and beside them.
    eye = Mark("#E8E4C8", alpha=230, materials=["eyes"])
    ring = Mark(DARK, alpha=215)
    put(eye, [face(1, 3), face(6, 3)])
    put(ring, [face(c, 2) for c in (0, 1, 6, 7)] + [face(2, 3), face(5, 3)])
    return [eye, ring]


def den_cache():
    # A pale band near the base of the tail: rows 1 and 2 of the tail are
    # pale all round.
    pale = Mark(PALE, alpha=210)
    put(pale, TAIL.cells(SIDES, rows=(1, 2)))
    return [pale]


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
    # Dark, rough fur on the legs: the legs are dark, with lighter, rough
    # tufts.
    dark = Mark(DARK, alpha=170, order=-1)
    tuft = Mark(DEEP, alpha=170, order=-1)
    for x, y in legs(range(5)) + [p for b in LEGS for p in b.cells("top")]:
        (tuft if noise100(x, y, 5201) < 30 else dark).put((x, y))
    return [dark, tuft]


# The Dusker genes.

def night_sight():
    # A dark band from each eye to the nose: dark bands run down from the
    # inner corner of each eye, over row 4 of the face, to the outer columns
    # of the top of the nose.
    band = Mark(DARK, alpha=210)
    put(band, [face(1, 4), face(2, 4), face(5, 4), face(6, 4)])
    put(band, [NOSE.at("top", c, r) for c in (0, 3) for r in range(3)])
    return [band]


def light_sleeper():
    # Tall, pale ears: the ears are pale, except their backs.
    pale = Mark(PALE, alpha=215)
    for b in EARS:
        put(pale, b.cells(("top", "right", "front", "left")))
    return [pale]


def moon_trot():
    # A dark stripe down the back: the two middle columns of the back are
    # dark from the shoulders to the tail.
    stripe = Mark(DARK, alpha=210)
    put(stripe, [back(c, r) for c in (2, 3) for r in range(11)])
    return [stripe]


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
    ruff = Mark(PALE, alpha=210)
    for c in (0, 1, 2):
        for r in (3, 4, 5):
            if c < 2 or r == 5:
                put(ruff, HEAD.side(c, r, "front"))
    return [ruff]


GENES = {
    "high_pounce": high_pounce, "snow_ear": snow_ear, "coop_raider": coop_raider,
    "soft_mouth": soft_mouth, "magpie_eye": magpie_eye, "den_cache": den_cache,
    "berry_gatherer": berry_gatherer, "seed_spreader": seed_spreader, "bramble_hide": bramble_hide,
    "night_sight": night_sight, "light_sleeper": light_sleeper, "moon_trot": moon_trot,
    "thick_brush": thick_brush, "silver_coat": silver_coat, "tail_wrap": tail_wrap,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "fox genes", depth=0.5,
                  keep=("#E8E4C8", "#A8283A", "#6E1828"))
