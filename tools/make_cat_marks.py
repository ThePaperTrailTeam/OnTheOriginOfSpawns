"""Make the gene visuals of the cat, from design/species/cat.md.

Usage: python3 tools/make_cat_marks.py (from the root of the repository)

The cat and ocelot textures are 64x32, and they use the cat region map. The
11 cat variants and the ocelot use one layout, so one set of marks fits all
of them. Most marks have an alpha under 255, so that the colors of each
variant show through. The collar of a tame cat draws over the marks. The
kittens have their own models and show no marks. The parts
(make_cat_region_map.py gives the uv of each part):
- the head. Its front is the face: 5 columns and 4 rows, with the eyes in
  row 1, columns 0 and 1, and 3 and 4. Its top is the brow: row 4 of the
  top is next to the face. The nose is a 3x2 box under the eyes. The ears
  are small boxes on the top of the head.
- the body. Its back face is the back of the cat, with row 0 at the
  shoulders and row 15 at the tail. Its front face is the belly. On a side,
  the script counts the columns from the spine (0) to the belly (5). The
  top face is the chest.
- the tail, in two parts of 8 rows: the base and the tip.
- the legs. The two front legs share their pixels: 10 rows, with the paw in
  rows 7 to 9. The two hind legs share theirs: 6 rows.
Each gene keeps to its own zone, so that the marks stack:
- The head. Moonlit Gift has an "M" on the top. Faithful has the middle
  column of the face and of the top of the nose. Slit Eyes has the eyes.
  Mouse Pounce has the sides and the front corners of the nose. Phantom Ward
  has the ears.
- The body. Rich Gift has the chest and rows 0 and 1 of the belly. Purr has
  the low columns of the sides at the chest, rows 0 to 3. Bed Warmer has
  rows 5 to 12 of the belly. Arched Back has the spine, columns 1 and 2 of
  rows 0 to 7 of the back. Ambush Perch has stripes across rows 8 to 15 of
  the back and the high columns of the sides.
- The legs. Daily Gift has the front paws. Tree Leap has stripes on the
  high rows of the four legs.
- The tail. Pest Patrol has rings on the base. Spit Hiss has a bushy edge
  on the tip and a dark band at the end. Nine Lives has the last two rows of
  the tip. With Spit Hiss, the pale tip of Nine Lives goes on top (order 1).
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, soft, write_species

REGION_MAP = "originofspawns:textures/region/cat.png"
VARIANTS = ("tabby", "black", "red", "siamese", "british_shorthair", "calico", "persian", "ragdoll", "white",
            "jellie", "all_black")
TEXTURES = (["assets/minecraft/textures/entity/cat/cat_" + n + ".png" for n in VARIANTS]
            + ["assets/minecraft/textures/entity/cat/ocelot.png"])

HEAD = Box(0, 0, 5, 4, 5)
NOSE = Box(0, 24, 3, 2, 2)
EARS = (Box(0, 10, 1, 1, 2), Box(6, 10, 1, 1, 2))
BODY = Box(20, 0, 4, 16, 6)
TAIL_BASE = Box(0, 15, 1, 8, 1)
TAIL_TIP = Box(4, 15, 1, 8, 1)
HIND_LEG = Box(8, 13, 2, 6, 2)
FRONT_LEG = Box(40, 0, 2, 10, 2)
SIDES = ("right", "front", "left", "back")

DARK = "#2E2630"
DEEP = "#54443E"
PALE = "#F2E8D6"


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "back")


def back(c, r):
    return BODY.at("back", c, r)


def belly(c, r):
    return BODY.at("front", c, r)


def ring(box, r):
    return box.cells(SIDES, rows=[r])


# The Mouser genes.

def mouse_pounce():
    # Dark whisker spots on the muzzle: rows of small, dark spots on the
    # sides and the front corners of the nose, where the whiskers grow.
    spot = Mark(DARK, alpha=200)
    for c in (0, 1):
        if c == 0:
            put(spot, NOSE.side(c, 0, "front") + NOSE.side(c, 1, "front"))
        else:
            put(spot, NOSE.side(c, 1, "front"))
    put(spot, [NOSE.at("front", 0, 1), NOSE.at("front", 2, 1)])
    return [spot]


def slit_eyes():
    # Pale yellow eyes with thin, dark pupils: the outer pixel of each eye
    # is pale yellow, and the inner pixel is a thin, dark pupil.
    yellow = Mark("#E8D85A", alpha=240, materials=["eyes"])
    pupil = Mark("#1E1A16", alpha=240, materials=["eyes"])
    put(yellow, [face(0, 1), face(4, 1)])
    put(pupil, [face(1, 1), face(3, 1)])
    return [yellow, pupil]


def pest_patrol():
    # Dark rings round the tail: four dark rings go round the base of the
    # tail.
    dark = Mark(DARK, alpha=210)
    for r in (1, 3, 5, 7):
        put(dark, ring(TAIL_BASE, r))
    return [dark]


# The Gifter genes.

def rich_gift():
    # A pale bib on the chest: the chest is pale, and the pale goes on over
    # the front rows of the belly.
    bib = Mark(PALE, alpha=210)
    put(bib, BODY.cells("top"))
    put(bib, [belly(c, r) for c in range(4) for r in (0, 1)])
    return [bib]


def daily_gift():
    # Pale mittens on the front paws: the paws of the front legs are pale.
    mitten = Mark(PALE, alpha=220)
    put(mitten, FRONT_LEG.cells(SIDES, rows=(7, 8, 9)) + FRONT_LEG.cells("bottom"))
    return [mitten]


def moonlit_gift():
    # A dark "M" mark on the brow: dark lines on the top of the head make an
    # "M", as on a tabby cat. Its feet are at the brow.
    dark = Mark(DARK, alpha=215)
    for c, r in ((0, 2), (0, 3), (0, 4), (1, 1), (2, 2), (3, 1), (4, 2), (4, 3), (4, 4)):
        dark.put(HEAD.at("top", c, r))
    return [dark]


# The Hisser genes.

def arched_back():
    # A ridge of raised fur along the spine: on the front half of the back,
    # the fur stands up in a dark ridge, with a few light tips.
    tip = Mark(PALE, alpha=190)
    root = Mark(DEEP, alpha=170)
    for r in range(8):
        for c in (1, 2):
            (tip if r % 3 == c - 1 else root).put(back(c, r))
    return [tip, root]


def phantom_ward():
    # Pale, wide ears with dark tips: the ears are pale, and their tops are
    # dark.
    pale = Mark(PALE, alpha=210)
    tip = Mark(DARK, alpha=220)
    for b in EARS:
        put(pale, b.cells(SIDES + ("bottom",)))
        put(tip, b.cells("top"))
    return [pale, tip]


def spit_hiss():
    # A bushy tail with a dark tip: light, raised fur stands on the edges of
    # the tip of the tail, and a dark band is at its end.
    fluff = Mark(PALE, alpha=170)
    dark = Mark(DARK, alpha=215)
    for r in range(0, 5):
        if r % 2 == 0:
            put(fluff, TAIL_TIP.cells(("right", "left"), rows=[r]))
    for r in (5, 6, 7):
        put(dark, ring(TAIL_TIP, r))
    put(dark, TAIL_TIP.cells("bottom"))
    return [fluff, dark]


# The Hearthcat genes.

def purr():
    # Soft, long fur on the chest: long, soft, light strands hang on the
    # low columns of the sides at the chest.
    fur = Mark(PALE, alpha=180)
    strand = Mark(PALE, alpha=110)
    for r in range(4):
        for c in (3, 4, 5):
            (fur if (r + c) % 2 else strand).put(flank(c, r))
    return [fur, strand]


def faithful():
    # A pale stripe down the nose: the middle column of the face is pale,
    # from the brow to the nose, and the stripe goes on down the top of the
    # nose.
    stripe = Mark(PALE, alpha=225)
    for r in (0, 2, 3):
        stripe.put(face(2, r))
    stripe.put(NOSE.at("top", 1, 0))
    stripe.put(NOSE.at("top", 1, 1))
    return [stripe]


def bed_warmer():
    # A round, pale belly: a pale oval fills the middle of the belly.
    pale = Mark(PALE, alpha=205)
    cells = [belly(c, r) for c in range(4) for r in range(5, 13)
             if ((c - 1.5) / 2.0) ** 2 + ((r - 8.5) / 4.0) ** 2 <= 1]
    put(pale, cells)
    return [pale, soft(pale, [belly(c, r) for c in range(4) for r in range(5, 13)], 110)]


# The Percher genes.

def nine_lives():
    # A long, thin tail with a pale tip: the last two rows of the tail are
    # pale, with its end.
    tip = Mark(PALE, alpha=230, order=1)
    put(tip, ring(TAIL_TIP, 6) + ring(TAIL_TIP, 7) + TAIL_TIP.cells("bottom"))
    return [tip]


def tree_leap():
    # Dark stripes on the legs: dark bands go round the high rows of the
    # legs, two on each front leg and two on each hind leg.
    dark = Mark(DARK, alpha=205)
    for r in (1, 4):
        put(dark, ring(FRONT_LEG, r))
    for r in (0, 2):
        put(dark, ring(HIND_LEG, r))
    return [dark]


def ambush_perch():
    # Dark stripes across the back: four dark stripes cross the back half
    # of the back, and they run down the high columns of the sides.
    dark = Mark(DARK, alpha=205)
    for r in (8, 10, 12, 14):
        put(dark, [back(c, r) for c in range(4)])
        put(dark, flank(0, r) + flank(1, r) + flank(2, r + 1))
    return [dark]


GENES = {
    "mouse_pounce": mouse_pounce, "slit_eyes": slit_eyes, "pest_patrol": pest_patrol,
    "rich_gift": rich_gift, "daily_gift": daily_gift, "moonlit_gift": moonlit_gift,
    "arched_back": arched_back, "phantom_ward": phantom_ward, "spit_hiss": spit_hiss,
    "purr": purr, "faithful": faithful, "bed_warmer": bed_warmer,
    "nine_lives": nine_lives, "tree_leap": tree_leap, "ambush_perch": ambush_perch,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "cat genes", depth=0.5,
                  keep=("#E8D85A", "#1E1A16"))
