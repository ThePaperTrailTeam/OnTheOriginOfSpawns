"""Make the gene visuals of the sulfur cube, from design/species/sulfur_cube.md.

Usage: python3 tools/make_sulfur_cube_marks.py (from the root of the
repository)

The sulfur cube has an outer texture and an inner texture of 128x128, and
they use the sulfur cube region map. The core marks have the target
"inner": they go on the inner texture, and the block inside draws over
them. The other marks go on the outer texture, and stay on the outside. The
baby has its own model and textures and shows no marks. The parts
(make_sulfur_cube_region_map.py gives the uv of each part):
- the outer cube, the shell: faces of 18 columns and 18 rows. The rim of
  each face is pale and nearly solid, and most of its middle is clear. A mark
  shows only where the texture has pixels. The front is the face, with the
  eyes in columns 2 to 4 and 13 to 15 of rows 10 to 12, and the mouth in
  row 16.
- the inner cube, the core: faces of 16 columns and 16 rows.
The outer cube is half clear, so the shell marks use more value contrast.
Each gene keeps to its own zone, so that the marks stack:
- The face. Steady Fuse has the eyes, Heir Split the spots under them, and
  Deep Gulp a mouth line on rows 14 and 15.
- The edges. Tight Seal has the two outer rows and columns of each face:
  the outer row pale, and the inner row a broken, darker line, so that the
  rim reads in value on the pale cube.
- The top. Rubber Skin has streaks on rows 2 to 8, and Stink Cloud
  blotches on rows 9 to 15.
- The sides (right, left, and back). Triple Split has the middle line,
  columns 8 and 9. Slime Fed has flecks on rows 2 to 7, Hard Rind a crust on
  rows 8 to 11, and Air Pocket bubbles in the low corners, rows 12 to 15.
- The bottom. Slick Skin has streaks of sheen on it.
Strong Digest, Fire Crust, Ember Core, and Heavy Core change the color of a
whole part. They go under the marks of the other genes (order -1): the
middle of the shell, the bottom, and the core.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/sulfur_cube.png"
OUTER_PATH = "assets/minecraft/textures/entity/sulfur_cube/sulfur_cube_outer.png"
INNER_PATH = "assets/minecraft/textures/entity/sulfur_cube/sulfur_cube_inner.png"
TEXTURES = {None: [OUTER_PATH], "inner": [INNER_PATH]}

OUTER = Box(0, 0, 18, 18, 18)
INNER = Box(0, 36, 16, 16, 16)
SIDES = ("right", "left", "back")

DARK = "#3A3418"
PALE = "#FBF6D8"
# Tints that do not move into the value range of the pale texture, so that
# the marks read in value: a dark line in the rim, and an amber haze.
SEAL = "#8A8458"
HAZE = "#C89820"


def shown(cells):
    """The cells where the outer texture has pixels."""
    tex = vanilla(OUTER_PATH)
    return [p for p in cells if tex.getpixel(p)[3]]


def at(face, c, r):
    return OUTER.at(face, c, r)


def area(faces, cols, rows):
    return shown([at(f, c, r) for f in faces for c in cols for r in rows])


def inner(tint, alpha):
    return Mark(tint, alpha=alpha, order=-1, target="inner")


# The Gulper genes.

def deep_gulp():
    # A wide, dark mouth line: a dark line runs across the face, in rows 14
    # and 15, from column 4 to column 13, over the vanilla mouth.
    # The line is widest in the middle and thins at its corners, which turn
    # up a little.
    line = Mark("#2A2410", alpha=230)
    soft_line = Mark("#2A2410", alpha=130)
    put(line, area(("front",), range(5, 13), (14,)) + area(("front",), range(6, 12), (15,)))
    put(soft_line, area(("front",), (4, 13), (13,)) + area(("front",), (4, 13), (14,))
        + area(("front",), (5, 12), (15,)))
    return [vary(line, 0.2, 4501), soft_line]


def strong_digest():
    # A yellow haze round the inner cube: the see-through middle of each face
    # of the shell has a yellow haze.
    tex = vanilla(OUTER_PATH)
    haze = Mark(HAZE, alpha=190, order=-1)
    for face in ("top", "bottom", "right", "front", "left", "back"):
        for c in range(2, 16):
            for r in range(2, 16):
                p = at(face, c, r)
                if 0 < tex.getpixel(p)[3] < 200:
                    haze.put(p)
    return [haze]


def tight_seal():
    # A thick, pale rim on the edges: the two outer rows and columns of each
    # face are pale and thick.
    # The outer row of the rim is pale, and the inner row is a dark line,
    # so that the thick rim reads in value on the pale cube.
    rim = Mark(PALE, alpha=230)
    line = Mark(SEAL, alpha=180)
    soft_line = Mark(SEAL, alpha=110)
    for face in ("top", "bottom", "right", "front", "left", "back"):
        outer = area((face,), range(18), (0, 17)) + area((face,), (0, 17), range(1, 17))
        put(rim, outer)
        # The line is broken, so that it is not a flat band.
        for p in area((face,), range(1, 17), (1, 16)) + area((face,), (1, 16), range(2, 16)):
            if p not in rim.pixels:
                n = noise100(p[0], p[1], 4001)
                if n < 50:
                    line.put(p)
                elif n < 85:
                    soft_line.put(p)
    return [rim, line, soft_line]


# The Rebounder genes.

def rubber_skin():
    # Glossy, light streaks on the top: short, light streaks cross the high
    # part of the top, as gloss on rubber. A darker yellow pixel under each
    # streak gives it contrast on the pale shell.
    streak = Mark("#FFFCEC", alpha=240)
    shade = Mark("#B8A040", alpha=200)
    for k in range(4):
        for i in range(5):
            c, r = 3 + 3 * k + i // 2, 2 + i + (k % 2)
            if c < 16 and r <= 8:
                put(streak, shown([at("top", c, r)]))
                put(shade, shown([at("top", c + 1, r)]))
    shade.pixels = {p: g for p, g in shade.pixels.items() if p not in streak.pixels}
    return [streak, shade]


def slick_skin():
    # A wet sheen on the bottom: long, blue-white streaks of sheen cross the
    # bottom, with a darker row beside each streak.
    sheen = Mark("#E8F4F8", alpha=235)
    shade = Mark("#8A9A70", alpha=190)
    for r in (3, 8, 13):
        put(sheen, area(("bottom",), range(2, 16), (r,)))
        put(shade, area(("bottom",), range(2, 16), (r + 1,)))
    return [sheen, shade]


def air_pocket():
    # Pale bubbles in the low corners: small, round, pale bubbles lie in the
    # low corners of the sides.
    bubble = Mark(PALE, alpha=230)
    ring = Mark("#8A8458", alpha=210)
    for face in SIDES:
        for cc in (3, 14):
            for dc, dr in ((0, 0), (1, 0), (0, 1), (1, 1)):
                put(bubble, shown([at(face, cc + dc - 1, 13 + dr)]))
            put(ring, shown([at(face, cc - 1, 12), at(face, cc, 12)]))
            # The ring closes round the sides of the bubble, inside the rim of
            # Tight Seal (columns 2 to 15).
            for c in (cc - 2, cc + 1):
                if 2 <= c <= 15:
                    put(ring, shown([at(face, c, 13), at(face, c, 14)]))
    return [bubble, ring]


# The Fissioner genes.

def triple_split():
    # A thin, dark line down the middle of each side: a thin, dark line runs
    # down the middle of each side, between the rims.
    line = Mark(DARK, alpha=225)
    put(line, area(SIDES, (8, 9), range(2, 16)))
    return [line]


def heir_split():
    # Two small, pale spots under the eyes: a small, pale spot lies under
    # each eye, with a darker pixel under it, so that it shows on the pale
    # face.
    spot = Mark("#FFFCEC", alpha=240)
    shade = Mark("#A89848", alpha=210)
    put(spot, area(("front",), (3, 14), (13,)))
    put(shade, area(("front",), (3, 14), (14,)))
    return [spot, shade]


def slime_fed():
    # Green-yellow flecks on the sides: small, green-yellow flecks lie on
    # the high part of the sides.
    fleck = Mark("#A8C83A", alpha=225)
    for x, y in area(SIDES, [c for c in range(2, 16) if c not in (8, 9)], range(2, 8)):
        if noise100(x, y, 4101) < 30:
            fleck.put((x, y))
    return [fleck]


# The Brimstoner genes.

def ember_core():
    # An orange tint in the inner cube: the core is orange.
    orange = inner("#E8782A", 170)
    put(orange, INNER.cells())
    return [orange]


def steady_fuse():
    # Dark, calm eyes: the eyes are dark.
    dark = Mark("#2A2618", alpha=215, materials=["eyes"])
    put(dark, area(("front",), (2, 3, 4, 13, 14, 15), (10, 11, 12)))
    return [dark]


def stink_cloud():
    # Dark yellow blotches on the top: soft, dark yellow blotches lie on the
    # low part of the top.
    blotch = Mark("#A88A20", alpha=215)
    for x, y in area(("top",), range(2, 16), range(9, 16)):
        if noise100(x // 2, y // 2, 4201) < 45:
            blotch.put((x, y))
    return [blotch]


# The Cruster genes.

def hard_rind():
    # A rough, gray crust on the sides: a rough, gray crust covers the middle
    # rows of the sides.
    crust = Mark("#7A7868", alpha=225)
    crack = Mark("#4A4838", alpha=215)
    for x, y in area(SIDES, [c for c in range(2, 16) if c not in (8, 9)], range(8, 12)):
        (crack if noise100(x, y, 4301) < 25 else crust).put((x, y))
    return [crust, crack]


def fire_crust():
    # A dark brown, burnt crust on the bottom: the bottom is dark, burnt
    # brown.
    burnt = Mark("#4A3020", alpha=200, order=-1)
    put(burnt, area(("bottom",), range(18), range(18)))
    return [burnt]


def heavy_core():
    # A dense, dark inner cube: the core is dark and dense.
    dark = inner("#3A3428", 180)
    put(dark, INNER.cells())
    return [dark]


GENES = {
    "deep_gulp": deep_gulp, "strong_digest": strong_digest, "tight_seal": tight_seal,
    "rubber_skin": rubber_skin, "slick_skin": slick_skin, "air_pocket": air_pocket,
    "triple_split": triple_split, "heir_split": heir_split, "slime_fed": slime_fed,
    "ember_core": ember_core, "steady_fuse": steady_fuse, "stink_cloud": stink_cloud,
    "hard_rind": hard_rind, "fire_crust": fire_crust, "heavy_core": heavy_core,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "sulfur cube genes", depth=0.4,
                  keep=(HAZE, "#A8C83A", "#A88A20", SEAL))
