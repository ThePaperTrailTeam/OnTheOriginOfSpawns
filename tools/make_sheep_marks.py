"""Make the gene visuals of the sheep, from design/species/sheep.md.

Usage: python3 tools/make_sheep_marks.py (from the root of the repository)

The sheep texture and the wool texture are 64x32, and they use the sheep
region map. The wool marks have the target "outer": they go on the wool
texture, before the dye color multiplies it. So each wool mark is a shift of
value in a gray, and a dyed sheep keeps its marks. A sheared sheep shows only
the marks on the skin. The lambs have their own models and show no marks.
The parts (make_sheep_region_map.py gives the uv of each part):
- the head of the skin. Its front is the face: 6 columns and 6 rows. Row 0
  is wool. The eyes are in row 2, in columns 0 and 1, and 4 and 5. The nose
  is in columns 2 and 3 of rows 4 and 5. The wool head covers the back of
  the skin head, so only the face and the front columns of its sides show.
- the body, in the skin and in the wool. Its back face is the back of the
  sheep, with row 0 at the shoulders and row 15 at the tail. Its front face
  is the belly. On a side, the script counts the columns from the spine (0)
  to the belly (5), and the rows from the shoulders. The top face is the
  chest.
- the legs. All four legs use the same pixels. On the skin, rows 0 to 3 are
  white wool, rows 4 to 10 are the bare leg, and row 11 is the hoof. The
  wool legs are 6 rows high.
Each gene keeps to its own zone, so that the marks stack:
- The wool of the body. Winter Fleece has a ruff round the neck: rows 0 and
  1 of the body, with its shadow in row 2, and the back and the bottom of
  the wool head. Bellwether has a band of short, dark wool behind it, rows 3
  to 5. Dusk Fleece has the tips on the back, rows 6 to 15. Sand Fleece
  has the tips on the high columns of the sides, 0 to 2, and Long Staple
  the locks on the low columns, 2 to 5, both in rows 6 to 15.
- The wool of the legs. Fat Rump has all of it.
- The face. Roman Nose has a ridge down the middle columns of rows 1 to 3
  and of the front of the top. Shepherd Bond has a band across row 3, beside
  the ridge. Early Lamb has the nose and the middle of rows 4 and 5. Quick
  Graze has the corners of the mouth, columns 0, 1, 4, and 5 of rows 4 and 5,
  and the low front corners of the sides.
- The skin of the body. Hay Belly has the middle of the belly.
- The skin of the legs. Close Flock has dark legs (rows 4 to 8, under the
  marks) and pale socks (rows 9 and 10). Crag Foot has pale knee bands, rows
  6 and 7.
Dense Fleece and Piebald change the color of the whole wool, or of large
parts of it. They go under the marks of the other genes (order -1).
This script needs Pillow.
"""
import json
import os

from bred_marks import Box, Mark, blob, noise100, put, ragged, scatter, soft, vary, write_species

from make_husk_marks import MODEL_DIR, paint_box, save_model
from make_zombified_piglin_marks import model_image

REGION_MAP = "originofspawns:textures/region/sheep.png"
TEXTURES = {None: ["assets/minecraft/textures/entity/sheep/sheep.png"],
            "outer": ["assets/minecraft/textures/entity/sheep/sheep_wool.png"]}

HEAD = Box(0, 0, 6, 6, 8)
BODY = Box(28, 8, 8, 16, 6)
LEG = Box(0, 16, 4, 12, 4)
WOOL_HEAD = Box(0, 0, 6, 6, 6)
WOOL_LEG = Box(0, 16, 4, 6, 4)

# Gray shifts of the wool. The dye color multiplies them.
WOOL_DARK = "#6E6E76"
WOOL_DEEP = "#9C9CA4"
WOOL_LIGHT = "#F4F2EA"
# Colors of the skin, from the tan face and legs of the sheep.
SKIN_DARK = "#4E3C36"
SKIN_DEEP = "#6E5648"
SKIN_PALE = "#E8DCC8"
PINK = "#E8A0A0"
GREEN = "#6A8A3A"
# A knee lighter than the lightest pixel of the legs. It does not move into
# the value range of the texture.
KNEE = "#FAF4E8"


def wool(tint, alpha=255, order=0):
    return Mark(tint, alpha=alpha, order=order, target="outer")


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "back")


def back(c, r):
    return BODY.at("back", c, r)


def belly(c, r):
    return BODY.at("front", c, r)


def wool_body(rows, cols_side=range(6), cols=range(8)):
    """The wool of the body in the rows: the back, the two sides, and the belly."""
    cells = []
    for r in rows:
        for c in cols:
            cells += [back(c, r), belly(c, r)]
        for c in cols_side:
            cells += flank(c, r)
    return cells


# The fleece.

def dense_fleece():
    # Tight, small curls over the whole fleece: each curl is a light pixel
    # over a dark pixel, in a close, broken grid over all the wool.
    light = wool(WOOL_LIGHT, 160, order=-1)
    dark = wool(WOOL_DEEP, 170, order=-1)
    cells = BODY.cells() + WOOL_HEAD.cells() + WOOL_LEG.cells()
    for x, y in cells:
        n = noise100(x // 2, y // 2, 8101)
        if (x + 2 * (y // 2)) % 3 == 0 and n < 80:
            (light if y % 2 == 0 else dark).put((x, y))
    return [light, dark]


def long_staple():
    # Long locks that hang low on the sides, rows 9 to 15: each lock is a
    # long, rounded blob of wool, 2 or 3 rows wide, that hangs from column 2
    # or 3 down past the low edge onto the belly. Between two locks is a
    # gap of shade that is darker where the locks hang free, and its top end
    # is soft. The wool of each lock has uneven, light strands.
    lock = wool("#FCFAF2", 225)
    shade = wool(WOOL_DEEP, 170)
    deep = wool(WOOL_DARK, 205)
    r = 9
    while r < 16:
        width = 2 + noise100(r, 0, 8201) % 2
        top = 2 + noise100(r, 1, 8202) % 2
        for k in range(width):
            if r + k < 16:
                edge = k in (0, width - 1)
                put(lock, [p for c in range(top + (1 if edge else 0), 6) for p in flank(c, r + k)])
                if not edge or noise100(r + k, 2, 8203) < 50:
                    lock.put(belly(0, r + k))
                    lock.put(belly(7, r + k))
        g = r + width
        if g < 16:
            start = top + 1 + noise100(g, 3, 8204) % 2
            put(shade, [p for c in range(start, 4) for p in flank(c, g)])
            put(deep, [p for c in (4, 5) for p in flank(c, g)])
        r = g + 1
    vary(lock, 0.12, 8205)
    return [lock, vary(shade, 0.2, 8206), vary(deep, 0.2, 8207)]


def winter_fleece():
    # A thick, light ruff round the neck: rows 0 and 1 of the wool of the
    # body, and a ragged fringe on row 2, are full of soft curls, each a
    # light gray pixel in the white, spread unevenly. The ruff has no
    # outline: under some tips of the fringe lies a soft, light shade only.
    # It goes on over the chest, the back, and the bottom of the wool head,
    # and the low back of the sides of the wool head.
    ruff = wool("#FCFAF2", 235)
    curl = wool("#D4D4D8", 200)
    shade = wool(WOOL_DEEP, 80)
    cells = wool_body([0, 1]) + [p for p in wool_body([2]) if noise100(*p, 8301) < 60]
    cells += BODY.cells("top") + WOOL_HEAD.cells(("back", "bottom"))
    cells += [p for c in range(2, 6) for p in WOOL_HEAD.side(c, 5, "front")]
    for p in cells:
        (curl if noise100(*p, 8302) < 22 else ruff).put(p)
    put(shade, [p for p in wool_body([2]) if p not in ruff.pixels and p not in curl.pixels
                and noise100(*p, 8303) < 35])
    return [vary(ruff, 0.12, 8304), vary(curl, 0.25, 8305), shade]


def dusk_fleece():
    # Dark gray tips on the locks of the back: single dark tips, some with a
    # soft gray pixel that curls off them, spread unevenly over rows 6 to 15
    # of the back. They are denser in some places than in others, and their
    # grays are uneven, so they follow the curls of the wool and make no
    # grid.
    tip = wool(WOOL_DARK, 200)
    mid = wool(WOOL_DEEP, 100)
    for c in range(8):
        for r in range(6, 16):
            density = 10 + 30 * noise100(c // 3, r // 3, 8404) / 100
            if noise100(c, r, 8401) < density:
                tip.put(back(c, r))
                dc = -1 if noise100(c, r, 8402) < 50 else 1
                q = (c + dc, r + (1 if noise100(c, r, 8403) < 50 else 0))
                if 0 <= q[0] < 8 and 6 <= q[1] < 16 and noise100(*q, 8407) < 55:
                    mid.put(back(*q))
    mid.pixels = {p: g for p, g in mid.pixels.items() if p not in tip.pixels}
    return [vary(tip, 0.3, 8405), vary(mid, 0.3, 8406)]


def sand_fleece():
    # Sandy brown tips on the locks: on the high columns of the sides, each
    # lock ends in a sandy brown tip, with a paler pixel before it. The tips
    # make a broken band along the side.
    sand = wool("#C8A070", 215)
    pale = wool("#E0C8A0", 170)
    for r in range(6, 16):
        if noise100(r, 2, 8501) < 80:
            end = 1 + noise100(r, 3, 8502) % 2
            put(sand, flank(end, r))
            put(pale, flank(end - 1, r))
    return [sand, pale]


def piebald():
    # Large patches of a second color on the sides: two large, round patches
    # of dark brown wool on each side, with a soft edge.
    patch = wool("#6A5444", 225, order=-1)
    cells = []
    for cr, cc, rr, rc in ((5, 2, 3, 2.6), (11, 3, 3, 2.4)):
        for c in range(6):
            for r in range(16):
                if ((r - cr) / rr) ** 2 + ((c - cc) / rc) ** 2 <= 1:
                    cells += flank(c, r)
    put(patch, cells)
    edge = soft(patch, [p for c in range(6) for r in range(16) for p in flank(c, r)], 120, 8601, 80)
    return [patch, edge]


# The head.

def quick_graze():
    # A green stain on the muzzle: grass green stains the corners of the
    # mouth and the low front corners of the sides of the head.
    stain = Mark(GREEN, alpha=170)
    deep = Mark("#4A6A2A", alpha=150)
    for c in (0, 1, 4, 5):
        stain.put(face(c, 5))
        (deep if c in (0, 5) else stain).put(face(c, 4))
    # From the side, the stain is on the low front of the wool of the head,
    # where the sheep pushes its face into the grass.
    wool_stain = wool("#3E5A22", alpha=225)
    for c in (0, 1, 2):
        put(wool_stain, WOOL_HEAD.side(c, 4, "front"))
    put(wool_stain, WOOL_HEAD.side(0, 3, "front"))
    # On a sheared sheep, the stain shows on the skin under the wool.
    for c in (0, 1, 2, 3):
        put(deep, HEAD.side(c, 4, "front") + HEAD.side(c, 5, "front"))
    return [stain, deep, wool_stain]


def hay_belly():
    # A round, pale belly under the wool: a pale oval fills the middle of
    # the belly of the skin, and it rounds out over the low columns of the
    # sides. It shows on a sheared sheep.
    pale = Mark(SKIN_PALE, alpha=200)
    cells = [belly(c, r) for c in range(8) for r in range(3, 14)
             if ((c - 3.5) / 3.6) ** 2 + ((r - 8) / 5) ** 2 <= 1]
    put(pale, cells)
    # The round belly also shows on the low columns of the sides.
    for r in range(4, 13):
        put(pale, flank(5, r))
        if 5 <= r <= 11:
            put(pale, flank(4, r))
    edge = soft(pale, [belly(c, r) for c in range(8) for r in range(2, 15)], 110)
    # A shade over the pale on the sides, where the round belly turns away,
    # so that the bulge reads on the pale skin of a sheared sheep.
    shade = Mark(SKIN_DEEP, alpha=190)
    for r in range(5, 12):
        put(shade, flank(3, r))
    put(shade, flank(4, 4) + flank(4, 12))
    # Under the wool, the round belly pushes the wool of the low sides out:
    # a soft, gray shade under the bulge, on columns 4 and 5 of rows 6 to 8,
    # in front of the locks of Long Staple. It is uneven, with no edge line.
    bulge = wool(WOOL_DEEP, 150)
    under = wool(WOOL_DARK, 150)
    for r in range(6, 9):
        put(bulge, [p for p in flank(4, r) if noise100(*p, 8601) < 70])
        put(under, flank(5, r))
    return [pale, edge, shade, vary(bulge, 0.25, 8602), vary(under, 0.25, 8603)]


def shepherd_bond():
    # A dark band across the muzzle: row 3 of the face is dark, beside the
    # ridge of the nose, and the band goes on round the sides of the head.
    band = Mark(SKIN_DARK, alpha=215)
    for c in (0, 1, 4, 5):
        band.put(face(c, 3))
    for c in (0, 1, 2, 3, 4):
        put(band, HEAD.side(c, 3, "front"))
    # From the side, the band goes on across the wool of the cheek.
    wool_band = wool(SKIN_DARK, alpha=225)
    for c in (1, 2):
        put(wool_band, WOOL_HEAD.side(c, 2, "front") + WOOL_HEAD.side(c, 3, "front"))
    return [band, wool_band]


def fat_rump():
    # Thick, dark wool on the top of the hind legs: all the wool of the legs
    # is dark and thick, with lighter curls. The legs share their pixels, so
    # the front legs have it too.
    dark = wool(WOOL_DARK, 215)
    curl = wool(WOOL_DEEP, 200)
    for x, y in WOOL_LEG.cells(("right", "front", "left", "back")):
        (curl if (x + 2 * y) % 5 == 0 else dark).put((x, y))
    put(curl, WOOL_LEG.cells("top"))
    return [dark, curl]


def roman_nose():
    # A dark ridge down the nose: the two middle columns of the face are
    # dark from the brow to the nose, with a light edge on the high rows. The
    # ridge also arches out of the face: the gene model roman_nose_bump.
    ridge = Mark(SKIN_DARK, alpha=210)
    lit = Mark(SKIN_DEEP, alpha=160)
    for r in (1, 2, 3):
        put(ridge, [face(2, r), face(3, r)])
    for c in (2, 3):
        lit.put(face(c, 0))
    # In profile, the ridge shows on the front column of the sides.
    for r in (0, 1, 2):
        put(ridge, HEAD.side(0, r, "front") + HEAD.side(1, r, "front"))
    return [ridge, lit]


def early_lamb():
    # A pale, pink muzzle: the nose and the middle of the mouth are pale
    # pink, as the muzzle of a lamb.
    pink = Mark(PINK, alpha=235)
    pale = Mark("#F4D0C4", alpha=225)
    for c in (2, 3):
        pink.put(face(c, 4))
        pale.put(face(c, 5))
    put(pale, [HEAD.at("bottom", c, r) for c in (2, 3) for r in range(6, 8)])
    # From the side, the muzzle is the gene model early_lamb_muzzle.
    return [pink, pale]


# The legs.

def close_flock():
    # Dark legs with pale socks: the bare legs are dark, and a pale sock
    # goes over each hoof.
    dark = Mark(SKIN_DARK, alpha=200, order=-1)
    sock = Mark(SKIN_PALE, alpha=210)
    put(dark, LEG.cells(("right", "front", "left", "back"), rows=range(4, 9)))
    put(sock, LEG.cells(("right", "front", "left", "back"), rows=(9, 10)))
    return [dark, sock]


def crag_foot():
    # Pale, knobby knees: a pale knob, lighter than the leg, lies unevenly
    # on row 6 of each leg, and reaches up into row 5 in a few places. Under
    # the knob, some pixels of row 7 are darker, where the knob turns away.
    knob = Mark(KNEE, alpha=225)
    soft_knob = Mark(KNEE, alpha=140)
    under = Mark(SKIN_DARK, alpha=180)
    sides = ("right", "front", "left", "back")
    for p in LEG.cells(sides, rows=(6,)):
        (knob if noise100(*p, 8901) < 60 else soft_knob).put(p)
    put(soft_knob, [p for p in LEG.cells(sides, rows=(5,)) if noise100(*p, 8903) < 30])
    put(under, [p for p in LEG.cells(sides, rows=(7,)) if noise100(*p, 8904) < 60])
    return [knob, soft_knob, vary(under, 0.25, 8902)]


def bellwether():
    # A band of short, darker wool round the neck, behind the ruff, on rows
    # 3 to 5 of the wool of the body. On each column, the band starts and
    # ends at an uneven row, so its two edges are ragged. Its tufts have
    # uneven grays, and a lighter gray thins out at its edges into the white
    # wool, with no outline.
    band = wool(WOOL_DARK, 175)
    soft_edge = wool(WOOL_DEEP, 120)
    for p in wool_body([3]):
        (band if noise100(*p, 8990) < 75 else soft_edge).put(p)
    for p in wool_body([4]):
        (band if noise100(*p, 8994) < 55 else soft_edge).put(p)
    put(soft_edge, [p for p in wool_body([5]) if noise100(*p, 8991) < 40])
    return [vary(band, 0.35, 8992), vary(soft_edge, 0.35, 8993)]


def roman_nose_model():
    # The arched nose stands out of the face: a bump, 2x3x1, on the middle
    # columns of rows 0 to 2 of the face. On the bone head, -y is up, the
    # face is at z -6, from x -3 to 3 and y -4 to 2. The bump uses the face
    # of the sheep under it, with the dark ridge, so it keeps the skin.
    save_model_mob("roman_nose_bump", [
        {"bone": "head", "uv": [9, 7], "from": [-1, -3.5, -6.9], "size": [2, 3, 1]}])


def early_lamb_model():
    # The pale, pink muzzle of a lamb stands out a little under the nose: a
    # soft muzzle, 2x2x1, on rows 4 and 5 of the face. Its front is pink,
    # and its sides and its low row are paler.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 2, 2, 1, lambda f, x, y: PINK if f == "front" and y == 0 else "#F4D0C4")
    save_model("early_lamb_muzzle", im, [
        {"bone": "head", "uv": [0, 0], "from": [-1, 0, -6.9], "size": [2, 2, 1]}])


def save_model_mob(name, parts):
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 32, "parts": parts}
    with open(os.path.join(MODEL_DIR, name + ".json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


GENES = {
    "dense_fleece": dense_fleece, "long_staple": long_staple, "winter_fleece": winter_fleece,
    "dusk_fleece": dusk_fleece, "sand_fleece": sand_fleece, "piebald": piebald,
    "quick_graze": quick_graze, "hay_belly": hay_belly, "shepherd_bond": shepherd_bond,
    "fat_rump": fat_rump, "roman_nose": roman_nose, "early_lamb": early_lamb,
    "close_flock": close_flock, "crag_foot": crag_foot, "bellwether": bellwether,
}

MODEL_GENES = {
    "roman_nose": (roman_nose_model, "roman_nose_bump"),
    "early_lamb": (early_lamb_model, "early_lamb_muzzle"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "sheep genes", depth=0.5, keep=(KNEE,))
