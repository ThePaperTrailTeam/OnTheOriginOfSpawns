"""Make the gene visuals of the pig, from design/species/pig.md.

Usage: python3 tools/make_pig_marks.py (from the root of the repository)

The pig textures are 64x64, and they use the pig region map. The temperate,
warm, and cold pig use one layout, so one set of marks fits all of them.
Most marks have an alpha under 255, so that the color of each variant shows
through. The coat of the cold pig is a second body box; each body mark goes
on the body and on the coat. The piglets have their own models and show no
marks. The saddle draws over the marks. The parts (make_pig_region_map.py
gives the uv of each part):
- the head. Its front is the face: 8 columns and 8 rows, with the eyes in
  row 3. The snout is a 4x3 box on the face. Its front has the nostrils.
- the body. Its back face is the back of the pig, with row 0 at the
  shoulders and row 15 at the tail. Its front face is the belly. On a side,
  the script counts the columns from the spine (0) to the belly (7), and
  the rows from the shoulders. The bottom face is the rump.
- the legs. All four legs use the same pixels: 6 rows, with the hoof in row
  5. The back face of a leg is the hock.
Each gene keeps to its own zone, so that the marks stack:
- The snout. Truffle Snout has the top, rows 0 and 2 of the sides, and
  row 0 of the front. Carrot Scent has rows 1 and 2 of the front, the
  nostrils, and row 1 of the sides.
- The shoulders. Long Boost has a pale band round rows 0 and 1 of the body.
  Boar Shield has rows 2 to 6 of the sides, and the outer columns of the
  back there.
- The back. Boar Bristle has the spine, columns 3 to 6 of rows 2 to 13 of
  the back. Lard Back has two bands across the other columns, rows 7 and 8,
  and 11 and 12.
- The flanks, rows 7 to 13. Wild Stripes has columns 1 and 3, and Dried Mud
  columns 5 to 7.
- The belly. Twin Litter has two rows of teats.
- The rump. Mast Fattening has the rump, and rows 14 and 15 of the back and
  of the sides.
- The legs. Long Boost has rows 0 and 1. Heavy Trot has the hock, rows 2
  and 3 of the back face and of the back half of the sides. Gleaner has
  mud on rows 3 and 4 of the front face and on row 4 of the sides. Quick
  Trot has the pale hooves, row 5 and the bottom.
Curly Coat, the dark legs of Quick Trot, and Deep Wallow change the color of
a whole part. They go under the marks of the other genes (order -1).
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, ragged, scatter, soft, write_species

REGION_MAP = "originofspawns:textures/region/pig.png"
TEXTURES = ["assets/minecraft/textures/entity/pig/" + n + ".png"
            for n in ("pig_temperate", "pig_warm", "pig_cold")]

HEAD = Box(0, 0, 8, 8, 8)
SNOUT = Box(16, 16, 4, 3, 1)
BODY = Box(28, 8, 10, 16, 8)
COAT = Box(28, 32, 10, 16, 8)
LEG = Box(0, 16, 4, 6, 4)
BODIES = (BODY, COAT)
LEG_SIDES = ("right", "front", "left", "back")

DARK = "#4A2E30"
DEEP = "#6E4A44"
PALE = "#F4DCC4"
PINK = "#D86A7A"
MUD = "#7A6450"
DRY = "#9C8C7A"
GRAY = "#8C8486"


def flank(c, r):
    return [p for b in BODIES for p in b.side(c, r, "back")]


def back(c, r):
    return [b.at("back", c, r) for b in BODIES]


def belly(c, r):
    return [b.at("front", c, r) for b in BODIES]


def around(rows):
    """The pixels of the body in the rows: the back, the sides, and the belly."""
    cells = []
    for r in rows:
        for c in range(10):
            cells += back(c, r) + belly(c, r)
        for c in range(8):
            cells += flank(c, r)
    return cells


def legs(rows, faces=LEG_SIDES):
    return LEG.cells(faces, rows=rows)


# The Porker genes.

def lard_back():
    # Pale, thick bands of fat on the back: two pale bands cross the back,
    # each two rows thick, and they stop at the ridge of the spine. Each band
    # is lighter at its front row and fades down the high column of the
    # sides.
    fat = Mark(PALE, alpha=200)
    lit = Mark("#FBEEDC", alpha=200)
    fade = Mark(PALE, alpha=110)
    # On the high column of the sides, each band is pale, with a shade in
    # front of it and behind it, so that the band reads on a light pig too.
    shade = Mark(DEEP, alpha=170)
    for r0 in (7, 11):
        for c in (0, 1, 2, 7, 8, 9):
            put(lit, back(c, r0))
            put(fat, back(c, r0 + 1))
        put(lit, flank(0, r0) + flank(0, r0 + 1))
        put(shade, flank(0, r0 + 2))
        if r0 > 7:
            put(shade, flank(0, r0 - 1))
    return [fat, lit, fade, shade]


def twin_litter():
    # Two rows of pink teats on the belly: two rows of small, deep pink
    # teats run along the belly, each with a pale pixel on its front side,
    # and the outer teats show on the low edge of the sides.
    teat = Mark(PINK, alpha=225)
    lit = Mark("#F4B8B8", alpha=170)
    for c in (2, 7):
        for r in (3, 6, 9, 12):
            put(teat, belly(c, r))
            put(lit, belly(c, r - 1))
    # The outer row of teats also shows on the low edge of the sides.
    # Each teat on the side is deep pink, with a pale tip, so that it reads
    # on a light and on a dark pig.
    deep = Mark("#A84858", alpha=230)
    tip = Mark("#F4C8C0", alpha=225)
    for r in (2, 5, 8, 11):
        put(deep, flank(7, r))
        put(tip, flank(7, r + 1))
    return [teat, lit, deep, tip]


def mast_fattening():
    # A broad, dark rump: the rump is dark, and the dark goes forward over
    # the last two rows of the back and of the sides, with a ragged edge.
    dark = Mark(DARK, alpha=160)
    edge = Mark(DEEP, alpha=120)
    put(dark, [p for b in BODIES for p in b.cells("bottom")])
    for c in range(10):
        put(dark, back(c, 15))
        put(dark if noise100(c, 14, 9301) < 70 else edge, back(c, 14))
    for c in range(8):
        put(dark, flank(c, 15))
        put(dark if noise100(c, 14, 9302) < 70 else edge, flank(c, 14))
    return [dark, edge]


# The Rooter genes.

def truffle_snout():
    # A dark, earthy tip on the snout: the top and the sides of the snout,
    # and its high row, are dark brown earth, with a few lighter crumbs.
    earth = Mark("#5A4232", alpha=215)
    crumb = Mark("#8A6E52", alpha=200)
    cells = SNOUT.cells("top") + [SNOUT.at("front", c, 0) for c in range(4)]
    scatter([crumb], cells, 25, 9401)
    put(earth, [p for p in cells if p not in crumb.pixels])
    # From the side, the earth is on the low front of the head, under the
    # snout, where the pig roots in the ground.
    side_crumb = Mark("#B89878", alpha=220)
    put(earth, HEAD.side(0, 7, "front") + HEAD.side(1, 6, "front") + HEAD.side(2, 7, "front")
        + HEAD.side(0, 6, "front"))
    put(side_crumb, HEAD.side(1, 7, "front") + HEAD.side(2, 6, "front"))
    return [earth, crumb, side_crumb]


def gleaner():
    # Brown mud on the front legs: splashes of brown mud cover the low rows
    # of the legs, more on the front of each leg. The legs share their
    # pixels, so all four legs have it.
    # Light, dry splashes and dark, wet mud, so that the mud reads on light
    # and on dark legs.
    mud = Mark("#B8A088", alpha=225)
    wet = Mark("#4A3A2C", alpha=215)
    hock_edge = set()
    for x, y in legs((3, 4), ("front",)) + legs((4,), ("right", "left")):
        n = noise100(x, y, 9501)
        if n < 80 and (x, y) not in hock_edge:
            (wet if n < 40 else mud).put((x, y))
    for x, y in legs((2,), ("front",)):
        if noise100(x, y, 9502) < 50 and (x, y) not in LEG.cells("front", rows=(1, 2)):
            mud.put((x, y))
    return [mud, wet]


def carrot_scent():
    # Wide, dark nostrils: the two nostrils on the front of the snout are
    # wide and dark, and a deep pink rim goes round them.
    hole = Mark("#3A2228", alpha=235)
    rim = Mark(PINK, alpha=170)
    for c in (0, 3):
        hole.put(SNOUT.at("front", c, 1))
        rim.put(SNOUT.at("front", c, 2))
    for c in (1, 2):
        hole.put(SNOUT.at("front", c, 1))
        rim.put(SNOUT.at("front", c, 2))
    # The wide nostrils open onto the sides of the snout, so they show in
    # profile.
    put(hole, SNOUT.cells(("right", "left")))
    # Round the snout on the side of the head, the rim is deep pink on the
    # front column and light pink behind it, so that it reads on a light and
    # on a dark pig.
    side_rim = Mark("#A84858", alpha=230)
    side_lit = Mark("#E890A0", alpha=225)
    put(side_rim, HEAD.side(0, 4, "front") + HEAD.side(0, 5, "front"))
    put(side_lit, HEAD.side(1, 4, "front") + HEAD.side(1, 5, "front"))
    return [hole, rim, side_rim, side_lit]


# The Saddleback genes.

def long_boost():
    # A pale band over the shoulders and the front legs: rows 0 and 1 of the
    # body are pale all round, and the pale goes on over the high rows of
    # the legs.
    band = Mark(PALE, alpha=200)
    put(band, around([0, 1]))
    put(band, legs((0, 1)) + LEG.cells("top"))
    put(band, [p for b in BODIES for p in b.cells("top")])
    return [band]


def quick_trot():
    # Dark legs with pale hooves: the legs are dark, and the hooves are pale.
    dark = Mark(DARK, alpha=170, order=-1)
    hoof = Mark("#D8C8B0", alpha=225)
    put(dark, legs(range(5)))
    put(hoof, legs((5,)) + LEG.cells("bottom"))
    return [dark, hoof]


def heavy_trot():
    # Thick, dark hocks on the hind legs: the back of each leg is dark and
    # thick at the hock, rows 2 and 3, and the dark wraps round the back
    # half of the sides, so it shows from the side. The legs share their
    # pixels, so the front legs have it too.
    hock = Mark(DARK, alpha=225)
    edge = Mark(DARK, alpha=190)
    put(hock, LEG.cells("back", rows=(2, 3)))
    # On the back half of the sides, row 2 is a light ridge and row 3 is
    # dark, so that the hock reads on light and on dark legs.
    ridge = Mark(PALE, alpha=215)

    def back_half(r):
        return [LEG.at("right", 0, r), LEG.at("right", 1, r), LEG.at("left", 3, r), LEG.at("left", 2, r)]
    put(ridge, back_half(2))
    put(edge, back_half(3))
    return [hock, edge, ridge]


# The Wallower genes.

def dried_mud():
    # Patches of dried, gray-brown mud on the flanks: three patches of dried
    # mud lie on the low flanks. Each patch is gray-brown, with dark cracks.
    mud = Mark("#C8BCA8", alpha=225)
    crack = Mark("#4E443C", alpha=220)
    for cr, cc, rr, rc in ((8, 6, 1.6, 1.6), (11, 5.5, 1.4, 2.0), (12.5, 7, 1.2, 1.2)):
        for c in range(5, 7):
            for r in range(7, 14):
                if ((r - cr) / rr) ** 2 + ((c - cc) / rc) ** 2 <= 1:
                    cells = flank(c, r)
                    (crack if noise100(c, r, 9701) < 40 else mud).put(cells)
    return [mud, crack]


def curly_coat():
    # Long, curly bristles on the back and the flanks: small hooks of light
    # bristle, each with a dark pixel at its end, lie at uneven places over
    # the back and the high half of the sides.
    curl = Mark(PALE, alpha=205, order=-1)
    shade = Mark(DEEP, alpha=185, order=-1)
    faces = [[back(c, r) for c in range(10)] for r in range(16)]
    sides = [[flank(c, r) for c in range(5)] for r in range(16)]
    for grid, w, step in ((faces, 10, 3), (sides, 5, 2)):
        for r0 in range(0, 15, step):
            for c0 in range(0, w - 1, step):
                if noise100(c0, r0, 9801 + w) >= 75:
                    continue
                c = c0 + noise100(c0, r0, 9803) % 2
                r = r0 + noise100(c0, r0, 9804) % 2
                if c + 1 < w and r + 1 < 16:
                    put(curl, grid[r][c] + grid[r][c + 1])
                    put(shade, grid[r + 1][c + 1])
    return [curl, shade]


def deep_wallow():
    # Wet, dark legs to the knees: the low rows of the legs are dark and wet,
    # with a few light glints of water.
    wet = Mark("#3E3036", alpha=190, order=-1)
    glint = Mark("#C8C0C4", alpha=150, order=-1)
    cells = legs((2, 3, 4, 5)) + LEG.cells("bottom")
    for x, y in cells:
        (glint if noise100(x, y, 9901) < 10 else wet).put((x, y))
    return [wet, glint]


# The Bristleback genes.

def boar_bristle():
    # A ridge of stiff, dark bristles along the spine: the two middle
    # columns of the back are dark from the shoulders to the tail, and stiff
    # bristles stand out of the ridge into the next columns. The ridge
    # stops before the band of Long Boost and the rump of Mast Fattening.
    ridge = Mark(DARK, alpha=225)
    tip = Mark(DEEP, alpha=190)
    for r in range(2, 14):
        put(ridge, back(4, r) + back(5, r))
        if r % 2 == 0 and r < 13:
            put(tip, back(3, r) + back(6, r + 1))
    return [ridge, tip]


def boar_shield():
    # A gray shield of thick skin on the shoulders: a gray, thick plate of
    # skin covers the shoulders. Its edge is ragged and soft, and two dark
    # creases cross it.
    shield = Mark("#6A6466", alpha=210)
    crease = Mark("#C8C0C0", alpha=200)
    cells = []
    for r in range(2, 7):
        for c in range(1, 7):
            edge = r in (2, 6) or c in (1, 6)
            if edge and noise100(c, r, 9951) < 35:
                continue
            cells += flank(c, r)
        for c in (0, 1, 8, 9):
            cells += back(c, r)
    for c in (2, 3, 4):
        put(crease, flank(c, 4 if c != 3 else 3))
    put(shield, [p for p in cells if p not in crease.pixels])
    near = [p for r in range(2, 7) for c in range(7) for p in flank(c, r)]
    return [shield, crease, soft(shield, near, 100, 9952, 60)]


def wild_stripes():
    # Pale, long stripes along the sides: two long, pale stripes run along
    # each flank, from behind the shoulder to the rump. Their ends thin out.
    stripe = Mark(PALE, alpha=210)
    thin = Mark(PALE, alpha=120)
    # A shade under each stripe, so that it reads on a light pig too.
    shade = Mark(DEEP, alpha=160)
    for c in (1, 3):
        for r in range(7, 14):
            put(stripe if 8 <= r <= 12 else thin, flank(c, r))
            if 8 <= r <= 12:
                put(shade, flank(c + 1, r))
    return [stripe, thin, shade]


GENES = {
    "lard_back": lard_back, "twin_litter": twin_litter, "mast_fattening": mast_fattening,
    "truffle_snout": truffle_snout, "gleaner": gleaner, "carrot_scent": carrot_scent,
    "long_boost": long_boost, "quick_trot": quick_trot, "heavy_trot": heavy_trot,
    "dried_mud": dried_mud, "curly_coat": curly_coat, "deep_wallow": deep_wallow,
    "boar_bristle": boar_bristle, "boar_shield": boar_shield, "wild_stripes": wild_stripes,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "pig genes", depth=0.5,
                  fur=("boar_bristle",))
