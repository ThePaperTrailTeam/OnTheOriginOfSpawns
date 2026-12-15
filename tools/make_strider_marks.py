"""Make the gene visuals of the strider, from design/species/strider.md.

Usage: python3 tools/make_strider_marks.py (from the root of the repository)

The strider textures are 64x128, and they use the strider region map. The
warm and the cold texture use one layout, so one set of marks fits both.
Most marks have an alpha under 255, so that the color of each texture shows
through. The baby has its own model and shows no marks. The saddle draws
over the marks. The parts (make_strider_region_map.py gives the uv of each
part):
- the body. Its front is the face: 16 columns and 14 rows, with the eyes in
  columns 1 and 2, and 13 and 14, of row 9, and the mouth in rows 11 and 12.
  On a side, the script counts the columns from the face. The top is the
  back, where the saddle sits.
- the bristles: planes of 12 columns and 16 rows, mostly clear. The strands
  are a few lines on them. Column 0 is the free tip, and column 11 is the
  root at the body.
- the legs. Each leg has its own pixels: 16 rows, with the foot in rows 14
  and 15.
Each gene keeps to its own zone, so that the marks stack:
- The face. Trail Blazer has a stripe down columns 7 and 8 of rows 0 to 5.
  Fungus Rush has flecks round the eyes, rows 8 to 10. Lava Bath has cracks
  on rows 10 to 13 of the sides and on row 13 of the face.
- The body. Rider Shelter has a band round rows 6 and 7. Ash Hide has
  patches on columns 2 to 15 of rows 1 to 5 of the sides, and Trail Blazer
  columns 0 and 1 there. Warm Core has a glow on rows 8 and 9 of the sides,
  and Fungus Rush flecks on the front columns there. Steady Saddle has the middle of the
  top, and Fever Blood spots on the outer part of the top.
- The bristles. Shed Hair has the tips, columns 0 to 3. Thick Mane has the
  roots, columns 8 to 11, and dark tufts on row 0 of the sides of the body.
- The legs. Lava Glide has bands on rows 3 and 4, and 8 and 9. Soul Warmth
  has the feet.
Warm Core, Oily Skin, and the dark lower legs of Bank Step change the color
of a whole part. They go under the marks of the other genes (order -1).
Long Bristles is a gene model: a longer plane on each bristle, that uses the
strands of the strider texture.
This script needs Pillow.
"""
import json
import os

from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_husk_marks import MODEL_DIR

REGION_MAP = "originofspawns:textures/region/strider.png"
TEXTURES = ["assets/minecraft/textures/entity/strider/" + n + ".png" for n in ("strider", "strider_cold")]

BODY = Box(0, 0, 16, 14, 16)
BRISTLES = (Box(16, 33, 12, 0, 16), Box(16, 49, 12, 0, 16), Box(16, 65, 12, 0, 16))
LEGS = (Box(0, 32, 4, 16, 4), Box(0, 55, 4, 16, 4))
SIDES = ("right", "front", "left", "back")

DARK = "#2A1420"
PALE = "#F0D8C0"
ORANGE = "#F08A2A"


def face(c, r):
    return BODY.at("front", c, r)


GLOW = "#F08848"
# The bright core of the cracks of Warm Core.
EMBER = "#F8B868"


def flank(c, r):
    return BODY.side(c, r, "front")


def legs(rows):
    return [p for b in LEGS for p in b.cells(SIDES, rows=rows)]


def bristle(cols):
    """The pixels of the bristle planes in the columns, on their two faces."""
    out = []
    for b in BRISTLES:
        for face in ("top", "bottom"):
            x0, y0, w, h = b.faces[face]
            out += [(x0 + c, y0 + r) for c in cols for r in range(h)]
    return out


# The Lavaskater genes.

def lava_glide():
    # Glowing, uneven lava streaks on the legs: orange streaks cross rows 3
    # and 4, and 8 and 9, of each leg. They break in places, they reach a
    # row up or down here and there, and their glow is uneven.
    band = Mark(ORANGE, alpha=215)
    soft_band = Mark(ORANGE, alpha=120)
    for rows in ((3, 4), (8, 9)):
        for p in legs(rows):
            n = noise100(*p, 2001)
            if n < 75:
                band.put(p)
            elif n < 90:
                soft_band.put(p)
        for p in legs((rows[0] - 1, rows[1] + 1)):
            if noise100(*p, 2002) < 20:
                soft_band.put(p)
    return [vary(band, 0.3, 2003), soft_band]


def bank_step():
    # Long, dark lower legs: the low half of each leg is dark.
    dark = Mark(DARK, alpha=180, order=-1)
    put(dark, legs(range(10, 16)) + [p for b in LEGS for p in b.cells("bottom")])
    return [dark]


def trail_blazer():
    # A pale stripe down the front: a pale stripe runs down the middle of
    # the face, from the top to the brow.
    stripe = Mark(PALE, alpha=215)
    put(stripe, [face(c, r) for c in (7, 8) for r in range(6)])
    put(stripe, [BODY.at("top", c, 15) for c in (7, 8)])
    # From the side, the blaze shows on the front columns of the high rows
    # of the sides.
    put(stripe, [p for c in (0, 1) for r in range(1, 6) for p in flank(c, r)])
    return [vary(stripe, 0.3, 2001)]


# The Emberblood genes.

def warm_core():
    # Its body stays red out of lava and does not turn purple: the body and
    # the legs have a warm red tint, so the cold texture stays red. The tint
    # changes the hue only, on purpose.
    red = Mark("#B8302E", alpha=120, order=-1)
    put(red, BODY.cells() + [p for b in LEGS for p in b.cells()])
    # A warm glow shows through cracks in the skin of the sides, behind the
    # flecks of Fungus Rush. The cracks run down and wander, as cracks in
    # cooling lava, and they are lighter than the skin, so that they read in
    # value. Each crack has a bright core and a softer glow beside it.
    core = Mark(EMBER, alpha=225)
    halo = Mark(GLOW, alpha=110)
    cells = set()
    # The bristles hang over the high rows of the sides, so the cracks are
    # on the low rows.
    for n, start in enumerate((2, 5, 8, 11, 14)):
        c = start + noise100(n, 0, 2202) % 2
        r = 8 + noise100(n, 1, 2203) % 2
        for step in range(4 + noise100(n, 2, 2204) % 4):
            if 0 <= c < 16 and r < 14:
                cells.add((c, r))
            r += 1
            turn = noise100(n, step, 2205)
            c += -1 if turn < 30 else 1 if turn > 70 else 0
    for c, r in cells:
        core.put(flank(c, r), 215 + noise100(c, r, 2206) * 40 // 100)
    for c, r in cells:
        for dc in (-1, 1):
            q = (c + dc, r)
            if q not in cells and 0 <= q[0] < 16 and noise100(q[0], r, 2207) < 50:
                halo.put(flank(*q), 200 + noise100(q[0], r, 2208) * 40 // 100)
    # Two cracks on the back face, in the same way.
    x0, y0, w, h = BODY.faces["back"]
    for n, start in enumerate((4, 11)):
        c, r = start, 5 + noise100(n, 7, 2209) % 3
        for step in range(5 + noise100(n, 8, 2210) % 3):
            if 0 <= c < w and r < h:
                core.put((x0 + c, y0 + r), 215 + noise100(c, r, 2211) * 40 // 100)
                if noise100(c, r, 2212) < 50 and c + 1 < w:
                    halo.put((x0 + c + 1, y0 + r), 210)
            r += 1
            turn = noise100(n, step, 2213)
            c += -1 if turn < 30 else 1 if turn > 70 else 0
    return [red, halo, core]


def soul_warmth():
    # Pale blue feet, as from walking on soul sand: the low rows of each
    # leg are pale blue, unevenly, and the blue thins out up the leg.
    blue = Mark("#7ACCD8", alpha=215)
    soft_blue = Mark("#7ACCD8", alpha=120)
    for p in legs((15,)):
        blue.put(p)
    for p in legs((14,)):
        (blue if noise100(*p, 2201) < 65 else soft_blue).put(p)
    for p in legs((13,)):
        if noise100(*p, 2202) < 30:
            soft_blue.put(p)
    return [vary(blue, 0.3, 2203), soft_blue]


def lava_bath():
    # Bright orange cracks on the low body: thin, bright orange cracks run
    # over the low rows of the sides and under the mouth.
    crack = Mark(ORANGE, alpha=225)
    for c in range(16):
        r = 10 + noise100(c // 2, 0, 2101) % 4
        put(crack, flank(c, r))
        if noise100(c, 1, 2102) < 40 and r < 13:
            put(crack, flank(c, r + 1))
    for c in range(16):
        if noise100(c, 2, 2103) < 50:
            crack.put(face(c, 13))
    return [crack]


# The Stringer genes.

def long_bristles():
    # Long, pale bristles: the gene model long_bristles_strands.
    return []


BRISTLE_BONES = (("right_top_bristle", (16, 33)), ("right_middle_bristle", (16, 49)),
                 ("right_bottom_bristle", (16, 65)), ("left_top_bristle", (16, 33)),
                 ("left_middle_bristle", (16, 49)), ("left_bottom_bristle", (16, 65)))


def long_bristles_model():
    # Longer bristles: each bristle plane gets a second plane past its free
    # end, 8 long, on the same bone. The right bristles go out to -x and the
    # left bristles to +x. The new plane uses the free tips of the strands of
    # the strider texture, so the bristles go on in the same lines. It sits
    # 0.01 pixel above the plane, so that no two faces are at the same
    # place.
    parts = []
    for bone, (u, v) in BRISTLE_BONES:
        x = -20 if bone.startswith("right") else 12
        parts.append({"bone": bone, "uv": [u, v], "from": [x, -0.01, 0], "size": [8, 0, 16],
                      "mirror": bone.startswith("right")})
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 128, "parts": parts}
    with open(os.path.join(MODEL_DIR, "long_bristles_strands.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def shed_hair():
    # Frayed, pale tips: the free tips of the strands are pale and frayed.
    pale = Mark("#F8ECDC", alpha=225)
    put(pale, bristle(range(4)))
    return [pale]


def thick_mane():
    # Dense, dark bristles at the base: the roots of the strands are dark,
    # and dark tufts stand on the high row of the sides of the body.
    dark = Mark(DARK, alpha=215)
    put(dark, bristle(range(8, 12)))
    for c in range(16):
        if c % 2 == 0:
            put(dark, flank(c, 0))
    return [dark]


# The Ferrier genes.

def steady_saddle():
    # A pale, worn patch on the top where the saddle sits: the middle of the
    # top is pale and worn.
    pale = Mark(PALE, alpha=170)
    put(pale, [BODY.at("top", c, r) for c in range(4, 12) for r in range(4, 12)
               if noise100(c, r, 2201) < 85])
    return [pale]


def fungus_rush():
    # Pale green flecks round the eyes: small, pale green flecks lie round
    # each eye.
    fleck = Mark("#8AD8A0", alpha=215)
    for c, r in ((0, 8), (3, 8), (0, 10), (3, 10), (12, 8), (15, 8), (12, 10), (15, 10), (1, 8), (14, 10)):
        fleck.put(face(c, r))
    # Some flecks lie on the front columns of rows 8 and 9 of the sides.
    put(fleck, flank(0, 8) + flank(1, 9) + flank(2, 8) + flank(0, 9))
    return [fleck]


def rider_shelter():
    # A band of darker, thick skin round the middle, where a rider sits:
    # rows 6 and 7 of the sides are darker, with ragged edges that reach a
    # row up or down in places, and an uneven dark.
    band = Mark(DARK, alpha=185)
    soft_band = Mark(DARK, alpha=105)
    for p in BODY.cells(SIDES, rows=(6, 7)):
        (band if noise100(*p, 2101) < 85 else soft_band).put(p)
    return [vary(band, 0.3, 2102), soft_band]


# The Raincloak genes.

def oily_skin():
    # A glossy, dark sheen: the body is darker, enough to read by value,
    # with light glints on the high rows of the sides. The glints sit at
    # uneven places along the sides.
    dark = Mark("#3A1A2A", alpha=150, order=-1)
    glint = Mark("#E8C8D8", alpha=160, order=-1)
    for x, y in BODY.cells():
        dark.put((x, y))
    for c in range(16):
        if noise100(c, 1, 2231) < 35:
            for p in flank(c, 1):
                del dark.pixels[p]
                glint.put(p)
    return [dark, glint]


def ash_hide():
    # Gray, rough patches on the sides: rough, gray patches of ash lie on
    # the high rows of the sides.
    ash = Mark("#B8B0B4", alpha=210)
    rough = Mark("#4E4A4E", alpha=200)
    for c in range(2, 16):
        for r in range(1, 6):
            n = noise100(c // 2, r // 2, 2301)
            if n < 60:
                (rough if noise100(c, r, 2302) < 25 else ash).put(flank(c, r))
    return [ash, rough]


def fever_blood():
    # Dark red spots on the top: dark red spots lie on the outer part of the
    # top, round the saddle.
    spot = Mark("#5A0E18", alpha=215)
    for c in range(16):
        for r in range(16):
            outer = c < 3 or c > 12 or r < 3 or r > 12
            if outer and noise100(c, r, 2401) < 30:
                spot.put(BODY.at("top", c, r))
    return [spot]


GENES = {
    "lava_glide": lava_glide, "bank_step": bank_step, "trail_blazer": trail_blazer,
    "warm_core": warm_core, "soul_warmth": soul_warmth, "lava_bath": lava_bath,
    "long_bristles": long_bristles, "shed_hair": shed_hair, "thick_mane": thick_mane,
    "steady_saddle": steady_saddle, "fungus_rush": fungus_rush, "rider_shelter": rider_shelter,
    "oily_skin": oily_skin, "ash_hide": ash_hide, "fever_blood": fever_blood,
}

MODEL_GENES = {
    "long_bristles": (long_bristles_model, "long_bristles_strands"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "strider genes", depth=0.5,
                  keep=(ORANGE, "#7ACCD8", "#8AD8A0", "#F8ECDC", GLOW, EMBER, "#B8B0B4"))
