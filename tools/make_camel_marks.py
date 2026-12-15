"""Make the gene visuals of the camel, from design/species/camel.md.

Usage: python3 tools/make_camel_marks.py (from the root of the repository)

The camel texture is 128x128, and it uses the camel region map. The baby
has its own model and shows no marks. The saddle draws over the marks. The
parts (make_camel_husk_region_map.py gives the uv of each part):
- the body. It does not turn: its top face is the back, its bottom face is
  the belly, its front face is the chest, and its back face is the rump. On
  a side, the script counts the columns from the chest (0) to the rump (26),
  and the rows from the back (0) to the belly (11). On the top and the
  bottom, the script counts the columns across (0 to 14) and the rows from
  the rump (0) to the chest (26).
- the hump, on the middle of the back.
- the low neck, that goes forward from the body, and the high neck, that
  stands up. The top of the low neck is the crest. The back face of the high
  neck is the back of the neck.
- the ears.
- the four legs. Each leg has its own pixels: 21 rows, with the foot in rows
  19 and 20. Row 9 to 11 is the knee. The back face is the back of the leg.
Each gene keeps to its own zone, so that the marks stack:
- The ears: Sour Temper.
- The neck. Strong Back has the crest: the top of the low neck and the back
  of the high neck. Bactrian Coat has the low neck: its bottom and rows 4 to
  7 of its sides.
- The hump: the top of the hump is the pale top of Tall Hump.
- The body. Broad Saddle has rows 0 to 3 of columns 8 to 18 of the sides.
  Sand Coat has patches on rows 5 to 11 of the sides. Quick Recovery has the
  middle of the belly.
- The legs. High Perch has rows 1 to 3. Dash Kick has the knees on the sides
  of the legs, and Knee Calluses on the front. Hind Kick has rows 7 to 11 of
  the back of the hind legs. Dune Stride has rows 14 to 17, and Sand Pads the
  feet, rows 18 to 20 and the bottom.
Sun Coat and the pale lower legs of Far Dash change the color of a whole
part. They go under the marks of the other genes (order -1).
The camel is light, so the pale marks of Far Dash, Sun Coat, and Broad
Saddle are lighter than its lightest pixel (they do not move into the value
range of the texture), and their edges are ragged.
Quick Recovery, Strong Back, Hind Kick, and Knee Calluses also put their
mark on the parts of the sides that show from the side. Sour Temper is
also a gene model: a dark flap that lies back from each ear.
Tall Hump is also a gene model on the bone hump: a taller hump that uses the
texture of the camel.
This script needs Pillow.
"""
import json
import os

from bred_marks import Box, Mark, blob, noise100, put, ragged, scatter, soft, vary, write_species
from PIL import Image

from make_husk_marks import MODEL_DIR, paint_box, save_model

REGION_MAP = "originofspawns:textures/region/camel.png"
TEXTURES = ["assets/minecraft/textures/entity/camel/camel.png"]

BODY = Box(0, 25, 15, 12, 27)
HUMP = Box(74, 0, 9, 5, 11)
LOW_NECK = Box(60, 24, 7, 8, 19)
HIGH_NECK = Box(21, 0, 7, 14, 7)
EARS = (Box(45, 0, 3, 1, 2), Box(67, 0, 3, 1, 2))
HIND_LEGS = (Box(58, 16, 5, 21, 5), Box(94, 16, 5, 21, 5))
FRONT_LEGS = (Box(0, 0, 5, 21, 5), Box(0, 26, 5, 21, 5))
LEGS = HIND_LEGS + FRONT_LEGS
SIDES = ("right", "front", "left", "back")

DARK = "#4A3428"
DEEP = "#6E5038"
PALE = "#F0DCB4"
SAND = "#D8B878"
GRAY = "#8E8478"
BLEACH = "#FAF2E2"
WORN = "#FAF0DC"
# The pale patches of Sand Coat, lighter than the coat.
SAND_PALE = "#F6E6C2"


def flank(c, r):
    return BODY.side(c, r, "front")


def legs(rows, faces=SIDES, which=LEGS):
    return [p for b in which for p in b.cells(faces, rows=rows)]


# The Loper genes.

def far_dash():
    # Long, pale lower legs: the low half of each leg is pale, from under
    # the knee to the foot, with a ragged high edge.
    # The pale is lighter than the coat, so that it reads on the light coat
    # of the camel. Its high edge is ragged over three rows.
    pale = Mark(WORN, alpha=205, order=-1)
    soft_pale = Mark(WORN, alpha=120, order=-1)
    put(pale, legs(range(15, 19)))
    put(pale, [p for p in legs([14]) if noise100(*p, 3101) < 75])
    put(soft_pale, [p for p in legs([13, 14]) if p not in pale.pixels and noise100(*p, 3102) < 60])
    return [pale, soft_pale]


def quick_recovery():
    # A lean, dark line on the belly: a thin, dark line runs along the
    # middle of the belly, from the chest to the hind legs. From the side, it
    # shows in uneven, broken dashes on the low row of the sides.
    line = Mark(DARK, alpha=200)
    edge = Mark(DEEP, alpha=120)
    for r in range(4, 24):
        put(line, [BODY.at("bottom", 7, r)])
        put(edge, [BODY.at("bottom", 6, r), BODY.at("bottom", 8, r)])
    for c in range(6, 21):
        n = noise100(c, 11, 3111)
        if n < 55:
            put(line, flank(c, 11))
        elif n < 80:
            put(edge, flank(c, 11))
    return [vary(line, 0.3, 3112), vary(edge, 0.3, 3113)]


def dash_kick():
    # Dark, scuffed knees: the knees are dark on the sides of each leg, in a
    # rough, uneven patch that is darkest on row 10 and breaks up over and
    # under it.
    dark = Mark(DARK, alpha=185)
    edge = Mark(DEEP, alpha=110)
    for x, y in legs((10,), ("right", "left")):
        (dark if noise100(x, y, 3202) < 80 else edge).put((x, y))
    for x, y in legs((9, 11), ("right", "left")):
        n = noise100(x, y, 3201)
        if n < 40:
            dark.put((x, y))
        elif n < 75:
            edge.put((x, y))
    return [vary(dark, 0.3, 3203), vary(edge, 0.3, 3204)]


# The Trekker genes.

def tall_hump():
    # A tall, full hump with a pale top: the gene model tall_hump_hump, and
    # a pale top on the hump. The model uses the top of the hump, so it is
    # pale too.
    pale = Mark(PALE, alpha=200)
    edge = Mark(PALE, alpha=110)
    put(pale, HUMP.cells("top"))
    put(edge, HUMP.cells(SIDES, rows=[0]))
    return [pale, edge]


def tall_hump_model():
    # A taller hump: a second hump, 7x2x9, on the top of the vanilla hump,
    # and a small cap, 5x1x7, on top of it. On the bone hump, -y is up, and
    # the top of the hump is at y -5. Each part sinks 0.1 pixel into the part
    # under it. The saddle sits round the hump, so it draws over the sides.
    parts = [
        {"bone": "hump", "uv": [76, 2], "from": [-3.5, -6.9, -4.5], "size": [7, 2, 9]},
        {"bone": "hump", "uv": [80, 4], "from": [-2.5, -7.8, -3.5], "size": [5, 1, 7]},
    ]
    model = {"mob_texture": True, "texture_width": 128, "texture_height": 128, "parts": parts}
    with open(os.path.join(MODEL_DIR, "tall_hump_hump.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def sun_coat():
    # Pale, sun-bleached fur on the back: the back is pale, and the pale
    # fades down the high rows of the sides.
    # The bleached fur is near white, so that it reads on the light coat.
    pale = Mark(BLEACH, alpha=170, order=-1)
    fade = Mark(BLEACH, alpha=100, order=-1)
    put(pale, BODY.cells("top") + HUMP.cells("top"))
    # On the sides, the pale fades down over three rows, in broken streaks
    # of bleached hair.
    for c in range(27):
        put(pale if noise100(c, 0, 3401) < 70 else fade, flank(c, 0))
        if noise100(c, 1, 3402) < 65:
            put(fade, flank(c, 1))
    for c in range(11):
        put(pale if noise100(c, 0, 3403) < 60 else fade, HUMP.side(c, 0, "front"))
        if noise100(c, 1, 3404) < 50:
            put(fade, HUMP.side(c, 1, "front"))
    return [pale, fade]


def bactrian_coat():
    # Long, shaggy fur on the low neck: long strands of darker fur hang from
    # the low neck, on its bottom and on the low rows of its sides. The
    # strands are of uneven length, so the low edge is ragged.
    shag = Mark("#A07440", alpha=190)
    strand = Mark(DEEP, alpha=180)
    for x, y in LOW_NECK.cells("bottom"):
        (strand if x % 3 == 0 else shag).put((x, y))
    for c in range(19):
        top = 4 + noise100(c, 0, 3251) % 3
        for r in range(top, 8):
            for p in LOW_NECK.side(c, r, "front"):
                (strand if p[0] % 3 == 0 else shag).put(p)
    return [shag, strand]


# The Burdener genes.

def broad_saddle():
    # A broad, pale patch where the saddle sits: a pale patch lies on the
    # high rows of each side, under the saddle, with a soft edge.
    # The patch is lighter than the coat, with a soft, ragged edge, and the
    # hair under its low edge is flat and darker, so that it reads on the
    # light coat.
    pale = Mark(WORN, alpha=200)
    rim = Mark(DEEP, alpha=190)
    cells = [p for c in range(9, 18) for r in range(3) for p in flank(c, r)]
    put(pale, cells)
    near = [p for c in range(8, 19) for r in range(4) for p in flank(c, r)]
    edge = soft(pale, near, 110, 3301, 65)
    put(rim, [p for c in range(9, 18) for p in flank(c, 3) if noise100(*p, 3302) < 85])
    put(rim, [p for c in (8, 18) for r in range(4) for p in flank(c, r) if noise100(*p, 3303) < 55])
    return [pale, edge, rim]


def strong_back():
    # A thick, dark ridge on the top of the neck: the crest of the low neck
    # and the back of the high neck are dark, uneven, with a softer edge.
    # From the side, the ridge shows on the high rows of the low neck and on
    # the back columns of the high neck, where it breaks up toward its
    # edges.
    dark = Mark(DARK, alpha=165)
    edge = Mark(DEEP, alpha=105)
    for c in range(7):
        for r in range(19):
            (edge if c in (0, 6) else dark).put(LOW_NECK.at("top", c, r))
        for r in range(14):
            (edge if c in (0, 6) else dark).put(HIGH_NECK.at("back", c, r))
    for c in range(19):
        n = noise100(c, 0, 3301)
        put(dark if n < 65 else edge, LOW_NECK.side(c, 0, "front"))
        if noise100(c, 1, 3302) < 50:
            put(edge, LOW_NECK.side(c, 1, "front"))
    for r in range(14):
        n = noise100(6, r, 3303)
        put(dark if n < 65 else edge, HIGH_NECK.side(6, r, "front"))
        if noise100(5, r, 3304) < 50:
            put(edge, HIGH_NECK.side(5, r, "front"))
    return [vary(dark, 0.35, 3305), vary(edge, 0.35, 3306)]


def high_perch():
    # Long, pale upper legs: the high rows of each leg are paler, most at
    # the top, and the pale breaks up down the leg.
    band = Mark(WORN, alpha=190)
    soft_band = Mark(WORN, alpha=110)
    for rows, share in (((1,), 90), ((2,), 65), ((3,), 35)):
        for p in legs(rows):
            n = noise100(*p, 3501)
            if n < share:
                (band if n < share - 20 else soft_band).put(p)
    return [vary(band, 0.25, 3502), soft_band]


# The Sandtreader genes.

def sand_pads():
    # Wide, pale pads on the feet: the feet are pale, with a darker line
    # where the pad meets the leg.
    pad = Mark("#E8D4AC", alpha=215)
    line = Mark(DEEP, alpha=150)
    put(pad, legs((19, 20)) + [p for b in LEGS for p in b.cells("bottom")])
    put(line, [p for p in legs((18,)) if noise100(*p, 3401) < 60])
    return [pad, line]


def sand_coat():
    # Sand-colored patches that break the outline: ragged patches of pale
    # sand lie on the low rows of the sides, and some run over the edge onto
    # the belly. Each patch has a darker ochre edge on its low side, as a
    # shadow, so that the patches break the outline by value, not only by
    # hue. The pale is lighter than the coat and keeps its tint.
    sand = Mark(SAND_PALE, alpha=215)
    ochre = Mark("#9A6E36", alpha=170)
    cells = set()
    for n, (cc, cr, rc, rr) in enumerate(((4, 7, 2.5, 1.8), (11, 8.5, 3, 2), (19, 6.5, 2.5, 1.6), (24, 9, 2, 1.8))):
        cells |= {(c, r) for c, r in blob(cc, cr, rc, rr, 3510 + n) if 0 <= c < 27 and 5 <= r < 11}
    for c, r in cells:
        sand.put(flank(c, r), 215 + noise100(c, r, 3502) * 40 // 100)
    for c, r in cells:
        below = (c, r + 1)
        if below not in cells and r + 1 < 11 and noise100(c, r, 3503) < 75:
            ochre.put(flank(*below), 205 + noise100(c, r, 3504) * 50 // 100)
        back = (c + 1, r)
        if back not in cells and c + 1 < 27 and noise100(c, r, 3505) < 35:
            ochre.put(flank(*back), 200)
    return [sand, ochre]


def dune_stride():
    # Dark socks on all four legs: rows 14 to 17 of each leg are dark, with
    # a ragged high edge that reaches up unevenly, and the dark is uneven.
    sock = Mark(DARK, alpha=205)
    soft_sock = Mark(DARK, alpha=120)
    for p in legs(range(15, 18)):
        sock.put(p)
    for p in legs((14,)):
        n = noise100(*p, 3601)
        if n < 55:
            sock.put(p)
        elif n < 85:
            soft_sock.put(p)
    for p in legs((13,)):
        if noise100(*p, 3602) < 25:
            soft_sock.put(p)
    return [vary(sock, 0.3, 3603), soft_sock]


# The Kicker genes.

def hind_kick():
    # Dark hocks on the hind legs: the back of each hind leg is dark at the
    # hock, rows 7 to 11, unevenly. From the side, the dark is on the back
    # column of the sides, rows 5 to 8, over the knee of Dash Kick, and it
    # breaks up toward its top.
    hock = Mark(DARK, alpha=200)
    edge = Mark(DEEP, alpha=120)
    put(hock, legs(range(7, 12), ("back",), HIND_LEGS))
    for b in HIND_LEGS:
        for r in (5, 6, 7, 8):
            n = noise100(r, 0, 3701)
            put(hock if r > 5 or n < 50 else edge, [b.at("right", 0, r), b.at("left", 4, r)])
            if noise100(r, 1, 3702) < 60:
                put(edge, [b.at("right", 1, r), b.at("left", 3, r)])
    return [vary(hock, 0.3, 3703), vary(edge, 0.3, 3704)]


def knee_calluses():
    # Gray, thick calluses on the knees: the front of each knee is a gray,
    # rough callus, uneven, with dark cracks. From the side, the callus
    # shows on the front column of the sides, over and under the knee of
    # Dash Kick.
    callus = Mark(GRAY, alpha=210)
    crack = Mark("#5E564E", alpha=195)
    for x, y in legs((8, 9, 10, 11), ("front",)):
        (crack if noise100(x, y, 3801) < 25 else callus).put((x, y))
    for b in LEGS:
        for r in (7, 8, 12):
            if noise100(r, 2, 3802) < 85:
                put(callus, [b.at("right", 4, r), b.at("left", 0, r)])
    return [vary(callus, 0.3, 3803), crack]


def sour_temper():
    # Dark, flat ears: the ears are dark.
    dark = Mark(DARK, alpha=225)
    for b in EARS:
        put(dark, b.cells())
    return [dark]


def sour_temper_model():
    # The flat ears lie back along the head: a dark, flat flap, 2x1x3, goes
    # back from each ear. On the bones of the ears, each ear is from x -0.5
    # to 2.5 (the left) or -2.5 to 0.5 (the right), y 0.5 to 1.5, and z -1
    # to 1. The flap sinks 0.1 pixel into the ear.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 2, 1, 3, lambda f, x, y: DEEP if f == "top" else DARK)
    parts = [{"bone": "left_ear", "uv": [0, 0], "from": [0, 0.5, 0.9], "size": [2, 1, 3]},
             {"bone": "right_ear", "uv": [0, 0], "from": [-2, 0.5, 0.9], "size": [2, 1, 3]}]
    save_model("sour_temper_flaps", im, parts)


GENES = {
    "far_dash": far_dash, "quick_recovery": quick_recovery, "dash_kick": dash_kick,
    "tall_hump": tall_hump, "sun_coat": sun_coat, "bactrian_coat": bactrian_coat,
    "broad_saddle": broad_saddle, "strong_back": strong_back, "high_perch": high_perch,
    "sand_pads": sand_pads, "sand_coat": sand_coat, "dune_stride": dune_stride,
    "hind_kick": hind_kick, "knee_calluses": knee_calluses, "sour_temper": sour_temper,
}

MODEL_GENES = {
    "tall_hump": (tall_hump_model, "tall_hump_hump"),
    "sour_temper": (sour_temper_model, "sour_temper_flaps"),
}


if __name__ == "__main__":
    # The bleached and the worn pale marks are lighter than the lightest
    # pixel of the camel, so that they read on its light coat.
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "camel genes", depth=0.5,
                  keep=(BLEACH, WORN, SAND_PALE))
