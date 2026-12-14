"""Make the gene visuals of the frog, from design/species/frog.md.

Usage: python3 tools/make_frog_marks.py (from the root of the repository)

The frog textures are 48x48, and they use the frog region map. The
temperate, warm, and cold frog use one layout, so one set of marks fits all
of them. Most marks have an alpha under 255, so that the color of each frog
shows through. The tadpole has its own model and shows no marks, but it
carries the genes of the frog that it becomes. The tongue has no marks. The
parts (make_frog_region_map.py gives the uv of each part):
- the head, the high half of the frog. Its top face is the back of the
  frog: 7 columns and 9 rows, with row 8 at the front. Its back face is the
  back of the head. On a side, the script counts the columns from the front.
- the body, the low half. Its front face is the throat. Its bottom face is
  the belly: the script counts its rows from the front (0) to the back (8).
  On a side, the script counts the columns from the front.
- the eyes, on the top of the head.
- the croaking body, the vocal sac under the chin.
- the arms and the legs, and the hands and the feet, which are flat planes.
  Each limb has its own pixels.
Each gene keeps to its own zone, so that the marks stack:
- The back. Bright Catch has spots on rows 5 to 8 of the top of the head,
  Quick Tadpoles spots on rows 0 to 4 and on the top of the body, and Frog
  Chorus the middle column of both. Guarding Croak has the back of the head.
  Warning Colors has spots on the sides of the head.
- The eyes: Bug Snap.
- The throat and the belly. Long Tongue has the throat. Lure Croak has the
  vocal sac and rows 0 to 2 of the belly. Slime Gulp has the middle of rows 3
  to 7. Ember Gulp has spots on row 8 and on the low row of the sides.
- The sides of the body. Big Spawn has rows 0 and 1.
- The limbs. Spring Legs has a band on the legs. Soft Fall has the toes.
Heat Skin and Lily Hop change the color of a whole part. They go under the
marks of the other genes (order -1): the limbs and the feet.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, write_species

REGION_MAP = "originofspawns:textures/region/frog.png"
TEXTURES = ["assets/minecraft/textures/entity/frog/frog_" + n + ".png" for n in ("temperate", "warm", "cold")]

BODY = Box(3, 1, 7, 3, 9)
HEAD = Box(0, 13, 7, 3, 9)
EYES = (Box(0, 0, 3, 2, 3), Box(0, 5, 3, 2, 3))
CROAK = Box(26, 5, 7, 2, 3)
ARMS = (Box(0, 32, 2, 3, 3), Box(0, 38, 2, 3, 3))
HANDS = (Box(18, 40, 8, 0, 8), Box(2, 40, 8, 0, 8))
LEGS = (Box(14, 25, 3, 3, 4), Box(0, 25, 3, 3, 4))
FEET = (Box(2, 32, 8, 0, 8), Box(18, 32, 8, 0, 8))
SIDES = ("right", "front", "left", "back")

DARK = "#2A2A22"
PALE = "#F0E8C8"


def head_top(c, r):
    return HEAD.at("top", c, r)


def belly(c, r):
    return BODY.at("bottom", c, 8 - r)


def flank(c, r):
    return BODY.side(c, r, "front")


def spots(mark, cells, share, seed):
    for x, y in cells:
        if noise100(x, y, seed) < share:
            mark.put((x, y))
    return mark


# The Tonguer genes.

def long_tongue():
    # A pale throat: the throat, at the front of the low jaw, is pale.
    pale = Mark(PALE, alpha=210)
    put(pale, BODY.cells("front"))
    return [pale]


def bug_snap():
    # Bright eyes with dark rims: the high row of the sides of each eye is
    # bright, and the low row is a dark rim. The top of the eye keeps its
    # skin.
    bright = Mark("#F4E890", alpha=170, materials=["eyes"])
    rim = Mark(DARK, alpha=210, materials=["eyes"])
    for b in EYES:
        put(bright, b.cells(SIDES, rows=[0]))
        put(rim, b.cells(SIDES, rows=[1]))
    return [bright, rim]


def slime_gulp():
    # A round, pale belly: a pale oval fills the middle of the belly.
    pale = Mark(PALE, alpha=210)
    for c in range(7):
        for r in range(3, 8):
            if ((c - 3) / 3.2) ** 2 + ((r - 5) / 2.6) ** 2 <= 1:
                put(pale, belly(c, r))
    return [pale]


# The Hopper genes.

def spring_legs():
    # Dark bands across the hind legs: a dark band goes round the middle of
    # each hind leg.
    band = Mark(DARK, alpha=210)
    for b in LEGS:
        put(band, b.cells(SIDES, rows=[1]))
    return [band]


def soft_fall():
    # Pale pads on the toes: pale pads lie on the tips of the toes of the
    # feet and of the hands.
    pad = Mark(PALE, alpha=215)
    for b in FEET + HANDS:
        x0, y0, w, h = b.faces["top"]
        for x in range(x0, x0 + w):
            for y in range(y0, y0 + h):
                if noise100(x, y, 8101) < 30:
                    pad.put((x, y))
    return [pad]


def lily_hop():
    # Dark, webbed feet: the feet are dark green.
    dark = Mark("#2A3A2A", alpha=190, order=-1)
    for b in FEET:
        put(dark, b.cells(("top", "bottom")))
    return [dark]


# The Spawnkeeper genes.

def big_spawn():
    # A full, round body with pale sides: the high rows of the sides of the
    # body are pale.
    pale = Mark(PALE, alpha=195)
    for c in range(9):
        put(pale, flank(c, 0) + flank(c, 1))
    return [pale]


def quick_tadpoles():
    # Dark spots on the back: small, dark spots lie on the back part of the
    # top of the head and on the top of the body.
    spot = Mark(DARK, alpha=205)
    cells = [head_top(c, r) for c in range(7) for r in range(5) if c != 3]
    cells += [BODY.at("top", c, r) for c in range(7) for r in range(9) if c != 3]
    spots(spot, cells, 28, 8201)
    return [spot]


def guarding_croak():
    # A pale stripe on the back of the head: the back of the head is pale.
    pale = Mark(PALE, alpha=215)
    put(pale, HEAD.cells("back"))
    return [pale]


# The Croaker genes.

def lure_croak():
    # A large, pale vocal sac under the chin: the vocal sac and the front
    # rows of the belly are pale.
    pale = Mark(PALE, alpha=220)
    put(pale, CROAK.cells())
    for c in range(7):
        put(pale, [belly(c, r) for r in (0, 1, 2)])
    return [pale]


def frog_chorus():
    # A pale line down the middle of the back: the middle column of the top
    # of the head and of the body is pale.
    line = Mark(PALE, alpha=215)
    put(line, [head_top(3, r) for r in range(9)] + [BODY.at("top", 3, r) for r in range(9)])
    return [line]


def warning_colors():
    # Bright spots in the color of its variant: bright spots lie on the
    # sides of the head. A pale yellow with alpha makes the color of each
    # variant brighter.
    spot = Mark("#FFF4B0", alpha=160)
    cells = [p for c in range(9) for r in range(3) for p in HEAD.side(c, r, "front")]
    spots(spot, cells, 35, 8301)
    return [spot]


# The Lightcatcher genes.

def bright_catch():
    # Warm, bright spots on the head: warm, bright spots lie between the
    # eyes, on the front of the top of the head.
    spot = Mark("#F8C860", alpha=230)
    cells = [head_top(c, r) for c in range(7) for r in range(5, 9) if c != 3]
    spots(spot, cells, 60, 8401)
    return [spot]


def heat_skin():
    # Orange-red legs: the arms and the legs are orange red.
    red = Mark("#C8502A", alpha=170, order=-1)
    for b in ARMS + LEGS:
        put(red, b.cells())
    return [red]


def ember_gulp():
    # Dark red spots on the belly: dark red spots lie on the back of the
    # belly and on the low row of the sides.
    spot = Mark("#6A1A1A", alpha=210)
    cells = [belly(c, 8) for c in range(7)] + [p for c in range(9) for p in flank(c, 2)]
    spots(spot, cells, 40, 8501)
    return [spot]


GENES = {
    "long_tongue": long_tongue, "bug_snap": bug_snap, "slime_gulp": slime_gulp,
    "spring_legs": spring_legs, "soft_fall": soft_fall, "lily_hop": lily_hop,
    "big_spawn": big_spawn, "quick_tadpoles": quick_tadpoles, "guarding_croak": guarding_croak,
    "lure_croak": lure_croak, "frog_chorus": frog_chorus, "warning_colors": warning_colors,
    "bright_catch": bright_catch, "heat_skin": heat_skin, "ember_gulp": ember_gulp,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "frog genes", depth=0.5,
                  keep=("#F4E890", "#F8C860", "#FFF4B0", "#6A1A1A", "#C8502A"))
