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
- The sides of the body. Long Tongue has columns 0 and 1 of rows 0 and 1.
  Big Spawn has the other columns of rows 0 and 1, and Ember Gulp row 2.
- The sides of the head. Warning Colors has columns 0 to 4 of rows 0 and 1,
  Bright Catch columns 5 and 6, and Guarding Croak columns 7 and 8. The
  body hides row 2.
Lure Croak (a vocal sac under the chin) and Slime Gulp (a belly that bulges
out at the sides) also have gene models.
- The limbs. Spring Legs has a band on the legs. Soft Fall has the toes.
Heat Skin and Lily Hop change the color of a whole part. They go under the
marks of the other genes (order -1): the limbs and the feet.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image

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
# The throat of Long Tongue is lighter than the lightest frog skin, so that
# it reads by value on the pale warm frog. It keeps this tint.
THROAT = "#F4EDD8"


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
    pale = Mark(THROAT, alpha=225)
    put(pale, BODY.cells("front"))
    # From the side, the pale throat shows on the front columns of the
    # sides of the body, under the head.
    for c in (0, 1):
        for r in range(2):
            put(pale, flank(c, r))
    # A soft dark line at the back edge of the pale throat, on the sides,
    # ragged in its length. The warm frog is pale, so the line gives the
    # throat its value there.
    edge = Mark("#4C4030", alpha=205)
    for r in range(3):
        if noise100(2, r, 6103) < 75:
            edge.put(flank(2, r), 200 + noise100(2, r, 6104) * 55 // 100)
    edge.put(flank(0, 2), 210)
    if noise100(1, 2, 6105) < 60:
        edge.put(flank(1, 2), 200)
    # An uneven gray, so that the pale throat is not a flat area.
    for (x, y) in list(pale.pixels):
        pale.pixels[(x, y)] = 255 - noise100(x, y, 6106) * 40 // 100
    return [pale, edge]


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
    # The round belly shows on the low row of the flanks, from the side.
    put(pale, BODY.sides(range(2, 7), (2,)))
    # A darker edge round the pale belly, so that it reads on a frog whose
    # belly is pale already. It breaks at uneven places.
    have = set(pale.pixels)
    edge = Mark("#5A5238", alpha=190)
    ring = [belly(c, r) for c in range(7) for r in range(2, 9)] + BODY.sides(range(1, 8), (1, 2))
    put(edge, [p for p in ring if p not in have and noise100(*p, 1082) < 85])
    return [vary(pale, 0.15, 1081), vary(edge, 0.25, 1083)]


# The Hopper genes.

def spring_legs():
    # Dark, uneven bands on the legs, as on a strong jumper: row 1 of each
    # leg is dark, broken in places, and the dark reaches into row 2 here
    # and there.
    band = Mark(DARK, alpha=200)
    soft_band = Mark(DARK, alpha=110)
    for b in LEGS:
        for p in b.cells(SIDES, rows=[1]):
            (band if noise100(*p, 8601) < 80 else soft_band).put(p)
        for p in b.cells(SIDES, rows=[2]):
            if noise100(*p, 8602) < 30:
                soft_band.put(p)
    return [vary(band, 0.3, 8603), soft_band]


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
    # A full, round body with pale sides: the pale lies unevenly on row 1 of
    # the sides, and a soft shade lies over it where the round body turns,
    # broken in places. The front columns are the throat of Long Tongue.
    pale = Mark(PALE, alpha=200)
    shade = Mark(DARK, alpha=140)
    for c in range(2, 9):
        if noise100(c, 0, 8701) < 75:
            put(shade, flank(c, 0))
        if noise100(c, 1, 8702) < 90:
            put(pale, flank(c, 1))
    return [vary(pale, 0.25, 8703), vary(shade, 0.35, 8704)]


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
    # From the side, the stripe comes down the back columns of the sides of
    # the head.
    # A shade in front of it, so that it also reads on a pale frog.
    shade = Mark(DARK, alpha=160)
    for r in range(2):
        put(pale, HEAD.side(8, r, "front"))
        put(shade, HEAD.side(7, r, "front"))
    return [pale, shade]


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
    # of the head and of the body is pale. A soft dark edge runs beside it,
    # broken at uneven places, as on a frog with a back stripe. The warm frog
    # is pale, so the dark edge gives the line its value there.
    line = Mark(PALE, alpha=215)
    edge = Mark("#5E5038", alpha=150)
    put(line, [head_top(3, r) for r in range(9)] + [BODY.at("top", 3, r) for r in range(9)])
    for top in (head_top, lambda c, r: BODY.at("top", c, r)):
        for c in (2, 4):
            for r in range(9):
                if noise100(c, r + (0 if top is head_top else 9), 6101) < 70:
                    edge.put(top(c, r), 200 + noise100(c, r, 6102) * 55 // 100)
    return [line, edge]


def warning_colors():
    # Bright spots in the color of its variant: bright spots lie on the
    # sides of the head. A pale yellow with alpha makes the color of each
    # variant brighter.
    spot = Mark("#FFF4B0", alpha=200)
    cells = [p for c in range(5) for r in range(2) for p in HEAD.side(c, r, "front")]
    spots(spot, cells, 75, 8301)
    return [spot]


# The Lightcatcher genes.

def bright_catch():
    # Warm, bright spots on the head: warm, bright spots lie between the
    # eyes, on the front of the top of the head.
    spot = Mark("#F8C860", alpha=230)
    cells = [head_top(c, r) for c in range(7) for r in range(5, 9) if c != 3]
    spots(spot, cells, 60, 8401)
    # Some spots lie on the high rows of the sides of the head, behind the
    # spots of Warning Colors.
    put(spot, HEAD.side(5, 0, "front") + HEAD.side(6, 1, "front") + HEAD.side(6, 0, "front")
        + HEAD.side(5, 1, "front"))
    return [spot]


def heat_skin():
    # Orange-red legs: the limbs are a deep orange red, uneven, with the
    # noise of the skin.
    red = Mark("#A03018", alpha=200, order=-1)
    for b in ARMS + LEGS:
        put(red, b.cells())
    return [vary(red, 0.3, 8801)]


def ember_gulp():
    # Dark red spots on the belly: dark red spots lie on the back of the
    # belly and on the low row of the sides.
    spot = Mark("#6A1A1A", alpha=210)
    cells = [belly(c, 8) for c in range(7)] + [p for c in range(2, 9) for p in flank(c, 2)]
    spots(spot, cells, 70, 8501)
    return [spot]


def lure_croak_model():
    # A large, pale vocal sac under the chin: a sac of 5x2x2 under the front
    # of the head, with a bulge of 3x2x1 in front of it, so that it is round.
    # It is bright at the middle of the bulge, and dark under the chin, at
    # the sides, and at the low edge. On the bone head, -y is up, the head is
    # from y -2 to 1 and z -7 to 2, and the body hides the low row of the
    # head. The sac sits in front of the body, so that it shows.
    im = model_image(32, 16)

    def sac(f, x, y):
        if f == "bottom":
            return "#A8946A"
        if f == "front":
            return "#C8B888" if y == 0 or x in (0, 4) else "#D8CCA8"
        return "#C8B888" if y == 0 else "#B8A678"

    def bulge(f, x, y):
        if f == "front":
            return ("#E4D8B4", "#FFF8E0", PALE)[x] if y == 0 else ("#CCBE92", "#E4D8B4", "#D8CCA8")[x]
        return PALE if f == "top" else "#B8A678" if f == "bottom" else "#D0C298"

    paint_box(im, 0, 0, 5, 2, 2, sac)
    paint_box(im, 16, 0, 3, 2, 1, bulge)
    save_model("lure_croak_sac", im, [
        {"bone": "head", "uv": [0, 0], "from": [-2.5, 0.9, -7.6], "size": [5, 2, 2]},
        {"bone": "head", "uv": [16, 0], "from": [-1.5, 0.9, -8.5], "size": [3, 2, 1]}])


MODEL_GENES = {
    "lure_croak": (lure_croak_model, "lure_croak_sac"),
}


GENES = {
    "long_tongue": long_tongue, "bug_snap": bug_snap, "slime_gulp": slime_gulp,
    "spring_legs": spring_legs, "soft_fall": soft_fall, "lily_hop": lily_hop,
    "big_spawn": big_spawn, "quick_tadpoles": quick_tadpoles, "guarding_croak": guarding_croak,
    "lure_croak": lure_croak, "frog_chorus": frog_chorus, "warning_colors": warning_colors,
    "bright_catch": bright_catch, "heat_skin": heat_skin, "ember_gulp": ember_gulp,
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "frog genes", depth=0.5,
                  keep=(THROAT, "#F4E890", "#F8C860", "#FFF4B0", "#6A1A1A", "#A03018"))
