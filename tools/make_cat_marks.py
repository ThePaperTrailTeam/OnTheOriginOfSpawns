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
From the side, a cat shows little of its face, so the face genes also put
a mark on the front of the sides of the head and of the nose. Each mark
there has a light and a dark part where it can, so that it reads on a dark
and on a light coat. Seven genes have a gene model that changes the outline
of the cat: Arched Back (a ridge on the spine), Phantom Ward (wide ears),
Spit Hiss (a bushy tail), Nine Lives (a longer tail with a pale tip), Purr
(a ruff on the chest), Bed Warmer (a round belly), and Rich Gift (a bib).
This script needs Pillow.
"""
import json
import os

from bred_marks import Box, Mark, noise100, put, soft, vary, write_species
from make_husk_marks import MODEL_DIR, paint_box, save_model
from make_zombified_piglin_marks import model_image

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
EYE = "#E8D85A"
SLIT = "#1E1A16"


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
        put(spot, NOSE.side(c, 1, "front"))
    put(spot, [NOSE.at("front", 0, 1), NOSE.at("front", 2, 1)])
    # From the side, the whisker pad is on the low front of the side of the
    # head: dark spots with a pale pad behind them, so that it reads on a
    # dark and on a light cat.
    pad = Mark(PALE, alpha=210)
    put(spot, HEAD.side(0, 3, "front"))
    put(pad, HEAD.side(1, 3, "front") + HEAD.side(0, 2, "front"))
    return [spot, pad]


def slit_eyes():
    # Pale yellow eyes with thin, dark pupils: the outer pixel of each eye
    # is pale yellow, and the inner pixel is a thin, dark pupil.
    yellow = Mark(EYE, alpha=240, materials=["eyes"])
    pupil = Mark(SLIT, alpha=240, materials=["eyes"])
    put(yellow, [face(0, 1), face(4, 1)])
    put(pupil, [face(1, 1), face(3, 1)])
    # The eye wraps round onto the front of the side of the head, so that
    # it shows from the side.
    side_yellow = Mark(EYE, alpha=235)
    side_pupil = Mark(SLIT, alpha=235)
    put(side_yellow, HEAD.side(0, 1, "front") + HEAD.side(1, 1, "front"))
    put(side_pupil, HEAD.side(2, 1, "front"))
    return [yellow, pupil, side_yellow, side_pupil]


def pest_patrol():
    # Dark rings round the tail: three dark rings at uneven gaps cross the
    # base of the tail, with soft, paler fur beside some of them.
    dark = Mark(DARK, alpha=205)
    pale = Mark(PALE, alpha=170)
    for r in (1, 4, 6):
        put(dark, ring(TAIL_BASE, r))
    for r in (2, 7):
        put(pale, ring(TAIL_BASE, r))
    return [vary(dark, 0.25, 2701), vary(pale, 0.25, 2702)]


# The Gifter genes.

def rich_gift():
    # A pale bib on the chest: the chest is pale, and the pale goes on over
    # the front rows of the belly.
    bib = Mark(PALE, alpha=210)
    put(bib, BODY.cells("top"))
    # The bib goes up the throat, on the low back corner of the sides of
    # the head.
    put(bib, HEAD.side(3, 3, "front") + HEAD.side(4, 3, "front"))
    put(bib, [belly(c, r) for c in range(4) for r in (0, 1)])
    # The bib wraps round the low front of the flanks, so that it reads from
    # the side. A soft, darker edge of fur above it keeps the read on a
    # white cat. The edge breaks at uneven places.
    put(bib, BODY.sides((0, 1), (0, 1, 2, 3, 4)) + BODY.sides((2,), (0, 1)) + BODY.sides((0,), (5,)))
    edge = Mark("#8C8074", alpha=170)
    put(edge, [p for p in BODY.sides((3,), (0, 1)) + BODY.sides((2,), (2, 3, 4)) + BODY.sides((1,), (5,))
               if noise100(*p, 1441) < 80])
    return [vary(bib, 0.12, 1442), vary(edge, 0.3, 1443)]


def daily_gift():
    # Pale mittens on the front paws: the paws of the front legs are pale.
    mitten = Mark(PALE, alpha=220)
    put(mitten, FRONT_LEG.cells(SIDES, rows=(7, 8, 9)) + FRONT_LEG.cells("bottom"))
    # A darker row over the mittens, so that they read on a white cat too.
    cuff = Mark(DEEP, alpha=170)
    put(cuff, FRONT_LEG.cells(SIDES, rows=(5, 6)))
    return [mitten, cuff]


def moonlit_gift():
    # A dark "M" mark on the brow: dark lines on the top of the head make an
    # "M", as on a tabby cat. Its feet are at the brow.
    dark = Mark(DARK, alpha=215)
    for c, r in ((0, 2), (0, 3), (0, 4), (1, 1), (2, 2), (3, 1), (4, 2), (4, 3), (4, 4)):
        dark.put(HEAD.at("top", c, r))
    # The legs of the "M" run down the high row of the sides of the head:
    # dark strokes, with a soft dark between them.
    soft_dark = Mark(DARK, alpha=110)
    put(dark, HEAD.side(0, 0, "front") + HEAD.side(2, 0, "front") + HEAD.side(4, 0, "front"))
    put(soft_dark, HEAD.side(1, 0, "front") + HEAD.side(3, 0, "front"))
    return [vary(dark, 0.2, 2801), soft_dark]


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
    # From the side, the stripe shows on the high row of the sides of the
    # nose.
    put(stripe, NOSE.side(0, 0, "front") + NOSE.side(1, 0, "front"))
    return [stripe]


def bed_warmer():
    # A round, pale belly: a pale oval fills the middle of the belly.
    pale = Mark(PALE, alpha=205)
    cells = [belly(c, r) for c in range(4) for r in range(5, 13)
             if ((c - 1.5) / 2.0) ** 2 + ((r - 8.5) / 4.0) ** 2 <= 1]
    put(pale, cells)
    # The round belly shows on the low flanks from the side, with a soft,
    # darker edge of fur above it, so that it reads on a white cat too.
    put(pale, BODY.sides((0,), range(6, 12)) + BODY.sides((1,), range(7, 11)))
    edge = Mark("#7A6E64", alpha=200)
    put(edge, [p for p in BODY.sides((1,), (6, 11)) + BODY.sides((2,), range(7, 11)) if noise100(*p, 1451) < 95])
    return [vary(pale, 0.12, 1452), soft(pale, [belly(c, r) for c in range(4) for r in range(5, 13)], 110),
            vary(edge, 0.3, 1453)]


# The Percher genes.

def nine_lives():
    # A long, thin tail with a pale tip: the last two rows of the tail are
    # pale, with its end.
    tip = Mark(PALE, alpha=230, order=1)
    put(tip, ring(TAIL_TIP, 6) + ring(TAIL_TIP, 7) + TAIL_TIP.cells("bottom"))
    return [tip]


def tree_leap():
    # Dark stripes on the legs: uneven dark stripes cross the high rows of
    # the four legs, each broken in places, with soft, paler fur between
    # them, so that they read on a dark and on a striped cat.
    dark = Mark(DARK, alpha=200)
    soft_dark = Mark(DARK, alpha=120)
    pale = Mark(PALE, alpha=170)
    for box, rows in ((FRONT_LEG, (1, 4)), (HIND_LEG, (0, 2))):
        for r in rows:
            for p in ring(box, r):
                (dark if noise100(*p, 2601) < 75 else soft_dark).put(p)
        for r in range(rows[0] + 1, rows[1]):
            put(pale, [p for p in ring(box, r) if noise100(*p, 2602) < 70])
    put(pale, [p for p in ring(HIND_LEG, 3) if noise100(*p, 2603) < 60])
    return [vary(dark, 0.3, 2604), soft_dark, vary(pale, 0.25, 2605)]


def ambush_perch():
    # Dark, wavy stripes on the back half, as a tabby: dark stripes cross
    # rows 8 to 15 of the back and run down the high columns of the sides.
    # Each stripe wanders by a row, has an uneven width, and thins out down
    # the side, so they make no grid.
    dark = Mark(DARK, alpha=195)
    soft_dark = Mark(DARK, alpha=110)
    for r0 in (8, 11, 14):
        for c in range(4):
            r = r0 + (1 if noise100(c, r0, 2501) < 35 else 0)
            if r < 16:
                put(dark, back(c, r))
            if noise100(c, r0, 2502) < 40 and r + 1 < 16:
                put(soft_dark, back(c, r + 1))
        for c in range(3):
            r = r0 + (1 if noise100(c + 4, r0, 2503) < 40 else 0) + (1 if c == 2 else 0)
            if r < 16 and noise100(c, r, 2504) < 100 - 25 * c:
                put(dark if c < 2 else soft_dark, flank(c, r))
    soft_dark.pixels = {p: g for p, g in soft_dark.pixels.items() if p not in dark.pixels}
    return [vary(dark, 0.3, 2505), soft_dark]


# The gene models. On the bone body, the body turns by 90 degrees round x:
# +z is up, the back is at z -2 and the belly at z -8, and +y is to the
# tail, from the chest at y 3 to the rump at y 19. On the bone head, -y is
# up: the head is from y -2 to 2 and z -3 to 2, and the ears are on its top.
# On the bones of the tail, the tail is 1x8x1 from y 0 to 8. Each part sinks
# 0.1 pixel into the part under it. The parts that use the texture of the
# cat take the fur of the sides, so that they have the colors of each
# variant.

def arched_back_model():
    # A ridge of raised fur along the front half of the spine, 2x8x1.
    save_model_mob("arched_back_ridge", [
        {"bone": "body", "uv": [34, 6], "from": [-1, 4, -2.1], "size": [2, 8, 1]}])


def phantom_ward_model():
    # Wide, pale ears with dark tips: a 2x2x2 ear over each vanilla ear.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 2, 2, 2, lambda f, x, y: DARK if f == "top" else DEEP if y == 0 else PALE)
    save_model("phantom_ward_ears", im, [
        {"bone": "head", "uv": [0, 0], "from": [x, -4.9, -0.5], "size": [2, 2, 2]} for x in (-2.5, 0.5)])


def spit_hiss_model():
    # A bushy tail: a thick sleeve of fur, 2x5x2, round the tip of the tail.
    # The last two rows of the tip stay thin, with the dark tip.
    save_model_mob("spit_hiss_brush", [
        {"bone": "tail2", "uv": [30, 8], "from": [-1, 0.5, -0.5], "size": [2, 5, 2]}])


def nine_lives_model():
    # A long, thin tail with a pale tip: the tail goes on for 3 more pixels,
    # all pale.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 1, 3, 1, lambda f, x, y: PALE)
    save_model("nine_lives_tip", im, [
        {"bone": "tail2", "uv": [0, 0], "from": [-0.5, 7.9, 0], "size": [1, 3, 1]}])


def purr_model():
    # Soft, long fur on the chest: a ruff, 5x2x4, round the low front of the
    # body.
    save_model_mob("purr_ruff", [
        {"bone": "body", "uv": [20, 6], "from": [-2.5, 2.1, -7.5], "size": [5, 2, 4]}])


def save_model_mob(name, parts):
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 32, "parts": parts}
    with open(os.path.join(MODEL_DIR, name + ".json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


MODEL_GENES = {
    "arched_back": (arched_back_model, "arched_back_ridge"),
    "phantom_ward": (phantom_ward_model, "phantom_ward_ears"),
    "spit_hiss": (spit_hiss_model, "spit_hiss_brush"),
    "nine_lives": (nine_lives_model, "nine_lives_tip"),
    "purr": (purr_model, "purr_ruff"),
}


GENES = {
    "mouse_pounce": mouse_pounce, "slit_eyes": slit_eyes, "pest_patrol": pest_patrol,
    "rich_gift": rich_gift, "daily_gift": daily_gift, "moonlit_gift": moonlit_gift,
    "arched_back": arched_back, "phantom_ward": phantom_ward, "spit_hiss": spit_hiss,
    "purr": purr, "faithful": faithful, "bed_warmer": bed_warmer,
    "nine_lives": nine_lives, "tree_leap": tree_leap, "ambush_perch": ambush_perch,
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "cat genes", depth=0.5,
                  keep=(EYE, SLIT))
