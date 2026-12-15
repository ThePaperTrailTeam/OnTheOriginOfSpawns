"""Make the gene visuals of the horse, from design/species/horse.md.

Usage: python3 tools/make_horse_marks.py (from the root of the repository)

The horse, donkey, and mule textures are 64x64, and they use the horse
region map. The 7 horse colors, the donkey, and the mule use one layout, so
one set of marks fits all of them. Most marks have an alpha under 255, so
that the color of each coat shows through. The markings (white, white
field, white dots, and black dots) are a later layer, so they draw over the
marks and keep their white. The saddle, the horse armor, and the chests of a
donkey draw over the marks too. The foals have their own models and show no
marks. The parts (make_horse_region_map.py gives the uv of each part):
- the body. It does not turn: its top face is the back, with row 21 at the
  withers and row 0 at the rump. Its bottom face is the belly, its front face
  is the chest, and its back face is the rump. On a side, the script counts
  the columns from the chest (0) to the rump (21), and the rows from the
  back (0) to the belly (9).
- the neck, under the mane. Its back face is the crest of the neck.
- the head. Its top face is the forehead. The eyes are in row 1 of its
  sides. The muzzle is a box in front of the head. Row 0 of its front has
  the nostrils, in columns 0 and 3.
- the ears: 3 rows on a horse, 7 on a donkey.
- the mane and the tail.
- the legs. All four legs use the same pixels: 11 rows, with the hoof in
  rows 9 and 10. The back face of a leg is the back of the leg.
Each gene keeps to its own zone, so that the marks stack:
- The head. Cool Head has the brow: row 0 of the sides of the head and the
  outer columns of the forehead. Homing Sense has the tips of the ears.
  Bolt has the nostrils.
- The mane: Ram Charge. The tail: Clean Jump.
- The body. Broad Chest has the chest and columns 0 to 2 of the sides.
  Barding Frame has rub marks on rows 0 to 2 of columns 4 to 14 of the
  sides, and on the neck. Trail Hardy has a line along row 6 of the sides,
  columns 5 to 18. Steady Load has the middle columns of the back.
- The legs. Path Gait has the back face, rows 0 to 3. Spring Hock has rows 4
  to 6 of the back face and of the back columns of the sides. Light Landing
  has rows 7 and 8. Feathered Fetlocks has the hooves, rows 9 and 10.
From the side, a dark mark is lost on a dark coat and a pale mark on a
white coat, so most marks have a light part and a dark part. Path Gait and
Steady Load also put their line on the sides, and Homing Sense has a gene
model: a dark tuft on the tip of each ear.
Swift Blood and Desert Blood change the color of a whole part. They go
under the marks of the other genes (order -1): the coat and the muzzle.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, ragged, scatter, soft, vary, write_species
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image

REGION_MAP = "originofspawns:textures/region/horse.png"
TEXTURES = ["assets/minecraft/textures/entity/horse/" + n + ".png"
            for n in ("horse_white", "horse_creamy", "horse_chestnut", "horse_brown", "horse_black",
                      "horse_gray", "horse_darkbrown", "donkey", "mule")]

BODY = Box(0, 32, 10, 10, 22)
TAIL = Box(42, 36, 3, 14, 4)
NECK = Box(0, 35, 4, 12, 7)
HEAD = Box(0, 13, 6, 5, 7)
MANE = Box(56, 36, 2, 16, 2)
MUZZLE = Box(0, 25, 4, 5, 5)
EAR = Box(19, 16, 2, 3, 1)
DONKEY_EAR = Box(0, 12, 2, 7, 1)
LEG = Box(48, 21, 4, 11, 4)
LEG_SIDES = ("right", "front", "left", "back")

DARK = "#2E2228"
DEEP = "#4E3A36"
PALE = "#EADCC0"
SHEEN = "#F6EAD0"


def flank(c, r):
    """The two sides of the body: c from the chest (0) to the rump (21), r from the back (0)."""
    return BODY.side(c, r, "front")


def back(c, r):
    """The back of the body: c across, r from the rump (0) to the withers (21)."""
    return BODY.at("top", c, r)


def legs(rows, faces=LEG_SIDES):
    return LEG.cells(faces, rows=rows)


# The Racer genes.

def swift_blood():
    # A fine, glossy sheen on the coat: soft, light streaks of sheen run
    # along the high rows of the sides and along the back, where the light
    # hits a glossy coat. The streaks break and wander between rows 1 and 2,
    # and a soft shadow lies under some of them, so that the gloss also
    # reads on a white coat.
    sheen = Mark(SHEEN, alpha=120, order=-1)
    soft_sheen = Mark(SHEEN, alpha=60, order=-1)
    shadow = Mark(DEEP, alpha=90, order=-1)
    for c in range(1, 21):
        n = noise100(c // 3, 1, 2101)
        r = 1 if n < 60 else 2
        if noise100(c, r, 2103) < 80:
            put(sheen, flank(c, r))
            if noise100(c, r, 2104) < 55:
                put(shadow, flank(c, r + 2))
        if noise100(c, 3 - r, 2105) < 45:
            put(soft_sheen, flank(c, 3 - r))
    for c in (2, 3, 6, 7):
        for r in range(1, 21):
            if noise100(c, r, 2102) < 55:
                put(soft_sheen, back(c, r))
    return [vary(sheen, 0.3, 2106), soft_sheen, vary(shadow, 0.3, 2107)]


def path_gait():
    # Long, dark lines down the backs of the legs: the two middle columns of
    # the back of each leg are dark from the top of the leg down to the hock,
    # unevenly.
    line = Mark(DARK, alpha=215)
    edge = Mark(DEEP, alpha=150)
    for r in range(4):
        put(line, [LEG.at("back", 1, r), LEG.at("back", 2, r)])
        put(edge, [LEG.at("back", 0, r), LEG.at("back", 3, r)])
    # From the side, the line is on the back column of each side of the
    # leg, with a light column in front of it, so that it reads on a dark
    # coat too. The light breaks up.
    lit = Mark(PALE, alpha=190)
    for r in range(5):
        put(line, [LEG.at("right", 0, r), LEG.at("left", 3, r)])
        if noise100(r, 1, 2111) < 85:
            put(lit, [LEG.at("right", 1, r), LEG.at("left", 2, r)])
        if r < 4 and noise100(r, 2, 2115) < 40:
            put(lit, [LEG.at("right", 2, r), LEG.at("left", 1, r)])
    return [vary(line, 0.3, 2112), vary(edge, 0.3, 2113), vary(lit, 0.25, 2114)]


def bolt():
    # Wide, dark nostrils: the nostrils on the front of the muzzle are wide
    # and dark, and they open onto the front column of the sides.
    hole = Mark("#1E1618", alpha=235)
    rim = Mark(DEEP, alpha=180)
    for c, r in ((0, 0), (0, 1), (1, 1), (3, 0), (3, 1), (2, 1)):
        hole.put(MUZZLE.at("front", c, r))
    for c in (1, 2):
        rim.put(MUZZLE.at("front", c, 0))
    # From the side, the wide nostril opens onto the front of the muzzle: a
    # dark hole with a light rim round it, so that it reads on a light and
    # on a dark coat.
    lit = Mark(PALE, alpha=210)
    for c in (0, 1):
        put(hole, MUZZLE.side(c, 0, "front") + MUZZLE.side(c, 1, "front"))
        put(lit, MUZZLE.side(c, 2, "front"))
    put(lit, MUZZLE.side(2, 0, "front") + MUZZLE.side(2, 1, "front"))
    return [hole, rim, lit]


# The Steepler genes.

def spring_hock():
    # Strong, pale hocks on the hind legs: the back of each leg is pale at
    # the hock, and the pale wraps round the back columns of the sides. The
    # legs share their pixels, so the front legs have it too.
    pale = Mark(PALE, alpha=200)
    # A shade in front of the pale, so that the hock also reads on a white
    # coat.
    edge = Mark(DEEP, alpha=170)
    for r in (4, 5, 6):
        put(pale, LEG.cells("back", rows=[r]))
        put(pale, [LEG.at("right", 0, r), LEG.at("left", 3, r)])
        put(edge, [LEG.at("right", 1, r), LEG.at("left", 2, r)])
    return [pale, edge]


def light_landing():
    # Dark bands over the hooves: rows 7 and 8 of each leg darken, with a
    # ragged high edge that reaches into row 6 in places. Light hairs lie
    # over the band and above it, so that it also reads on dark legs.
    band = Mark(DARK, alpha=210)
    soft_band = Mark(DARK, alpha=130)
    for p in legs((8,)):
        band.put(p)
    for p in legs((7,)):
        (band if noise100(*p, 2201) < 70 else soft_band).put(p)
    lit = Mark(PALE, alpha=215)
    for p in legs((6,)):
        if noise100(*p, 2202) < 80:
            lit.put(p)
    for p in legs((5,)):
        if noise100(*p, 2205) < 30:
            lit.put(p)
    return [vary(band, 0.3, 2203), soft_band, vary(lit, 0.25, 2204)]


def clean_jump():
    # A high, light tail: the tail is light from its root to its tip, with
    # dark strands between light strands. A strand keeps its column for 2
    # to 4 rows, so the strands are not a regular pattern. The strands are
    # darker than a white coat, so that the tail also reads on it.
    light = Mark(PALE, alpha=200)
    strand = Mark("#7E6E58", alpha=190)
    for x, y in TAIL.cells():
        run = (y + noise100(x, 0, 2131) % 4) // 3
        (strand if noise100(x, run, 2132) < 35 else light).put((x, y))
    return [light, strand]


# The Drafter genes.

def broad_chest():
    # A broad, dark chest: the chest is dark, and the dark fades back over
    # the front columns of the sides in uneven steps. Behind it, a light
    # sheen shows where the broad muscle of the chest turns, 1 or 2 pixels
    # wide, so that the mark also reads on a dark coat. A few light hairs
    # lie on the top rows of the chest, over the muscle.
    dark = Mark(DARK, alpha=215)
    edge = Mark(DEEP, alpha=150)
    lit = Mark(PALE, alpha=210)
    put(dark, BODY.cells("front"))
    for r in range(10):
        put(dark, flank(0, r))
        put(dark if noise100(1, r, 2301) < 55 else edge, flank(1, r))
        n = noise100(2, r, 2302)
        if 1 <= r <= 8 and n < 85:
            put(lit, flank(2, r))
        elif n < 92:
            put(edge, flank(2, r))
        if 2 <= r <= 7 and noise100(3, r, 2306) < 45:
            put(lit, flank(3, r))
    x0, y0, w, h = BODY.faces["front"]
    for c in range(w):
        if noise100(c, 0, 2307) < 40:
            dark.pixels.pop((x0 + c, y0 + 1), None)
            lit.put((x0 + c, y0 + 1))
    return [vary(dark, 0.3, 2303), vary(edge, 0.3, 2304), vary(lit, 0.25, 2305)]


def feathered_fetlocks():
    # Long, pale hair over the hooves: long, pale strands hang over the
    # hooves, with a ragged high edge.
    hair = Mark(PALE, alpha=220)
    strand = Mark("#C8B89C", alpha=200)
    for x, y in legs((9, 10)):
        (strand if (x + y) % 3 == 0 else hair).put((x, y))
    return [hair, strand]


def steady_load():
    # A dark stripe down the spine: the middle columns of the back are dark
    # from the withers to the rump, with a softer edge on each side and a
    # broken light row outside the edge. From the side, the stripe shows in
    # uneven patches on the top row of the back half of the sides, over the
    # loins, with a light row under it, so that it also reads on a dark coat.
    stripe = Mark(DARK, alpha=210)
    edge = Mark(DEEP, alpha=130)
    lit = Mark(PALE, alpha=200)
    for r in range(22):
        put(stripe, [back(4, r), back(5, r)])
        put(edge, [back(3, r), back(6, r)])
        for c in (2, 7):
            if noise100(c, r, 2316) < 55:
                put(lit, back(c, r))
    for c in range(12, 22):
        n = noise100(c, 0, 2311)
        if n < 85:
            put(stripe if n < 55 else edge, flank(c, 0))
        if noise100(c, 1, 2312) < 90:
            put(lit, flank(c, 1))
        if noise100(c, 2, 2317) < 35:
            put(lit, flank(c, 2))
    return [vary(stripe, 0.25, 2313), vary(edge, 0.3, 2314), vary(lit, 0.3, 2315)]


# The Warhorse genes.

def cool_head():
    # A dark, heavy brow: the brow over each eye is dark, on row 0 of the
    # sides of the head and the outer columns of the forehead.
    brow = Mark(DARK, alpha=215)
    for c in range(7):
        put(brow, HEAD.side(c, 0, "front"))
    for r in range(7):
        put(brow, [HEAD.at("top", 0, r), HEAD.at("top", 5, r)])
    # A light line under the brow, behind the eye, so that the brow also
    # reads on a dark coat.
    lit = Mark(PALE, alpha=210)
    for c in range(2, 7):
        put(lit, HEAD.side(c, 1, "front"))
        if c > 3 and noise100(c, 2, 2121) < 45:
            put(lit, HEAD.side(c, 2, "front"))
    return [brow, lit]


def ram_charge():
    # A thick, dark mane: the mane is dark, with lighter strands that run
    # down it. A strand keeps its column for 2 to 4 rows and then stops, so
    # that the strands are not a regular pattern. The light strands are
    # lighter than a black coat, so that the mane also reads on it.
    dark = Mark(DARK, alpha=225)
    strand = Mark("#8A7466", alpha=210)
    x0, y0 = MANE.u, MANE.v
    for x, y in MANE.cells():
        run = (y + noise100(x, 0, 2321) % 4) // 3
        if noise100(x, run, 2322) < 50:
            strand.put((x, y), 210 + noise100(x, y, 2323) * 45 // 100)
        else:
            dark.put((x, y), 225 + noise100(x, y, 2324) * 30 // 100)
    return [dark, strand]


def barding_frame():
    # Pale, worn rub marks where the armor sits: pale, worn patches lie on
    # the high rows of the sides, where the edge of the armor rubs, and on
    # the sides of the neck. The hair round the rubs is dark and flat, so
    # that the rubs also read on a white coat.
    rub = Mark(PALE, alpha=170)
    worn = Mark(DEEP, alpha=130)
    for c in range(4, 15):
        for r in (0, 1, 2):
            n = noise100(c, r, 2401)
            if n < 45:
                put(rub, flank(c, r))
            elif n < 70:
                put(worn, flank(c, r))
    for c in range(7):
        for r in range(4, 9):
            if noise100(c, r, 2402) < 35:
                put(worn, NECK.side(c, r, "front"))
    return [rub, worn]


# The Stayer genes.

def trail_hardy():
    # A lean, dark line on the flanks: a thin, dark line wanders along each
    # side, from behind the shoulder to the hip, between rows 6 and 7, with
    # a broken light row over it.
    line = Mark(DARK, alpha=195)
    lit = Mark(SHEEN, alpha=110)
    for c in range(5, 19):
        r = 6 if noise100(c // 3, 6, 2401) < 65 else 7
        if c in (5, 18) and noise100(c, r, 2402) < 50:
            continue
        put(line, flank(c, r))
        if noise100(c, r - 1, 2403) < 65:
            put(lit, flank(c, r - 1))
    return [vary(line, 0.3, 2404), vary(lit, 0.3, 2405)]


def desert_blood():
    # A fine face with a pale muzzle: the muzzle is pale, and the pale fades
    # up the front of the forehead.
    pale = Mark(PALE, alpha=190, order=-1)
    fade = Mark(PALE, alpha=100, order=-1)
    put(pale, MUZZLE.cells())
    put(fade, [HEAD.at("top", c, 6) for c in range(1, 5)])
    return [pale, fade]


def homing_sense():
    # Dark tips on the ears: the top and the high row of each ear are dark.
    # The long ears of a donkey have longer dark tips.
    tip = Mark(DARK, alpha=225)
    put(tip, EAR.cells("top") + EAR.cells(LEG_SIDES, rows=[0]))
    # A light band under the tip, so that the tip also reads on a dark coat.
    # The head hides row 2 of a horse ear.
    band = Mark(PALE, alpha=210)
    put(band, EAR.cells(LEG_SIDES, rows=[1]))
    put(tip, DONKEY_EAR.cells("top") + DONKEY_EAR.cells(LEG_SIDES, rows=[0, 1, 2]))
    put(band, DONKEY_EAR.cells(LEG_SIDES, rows=[3]))
    return [tip, band]


GENES = {
    "swift_blood": swift_blood, "path_gait": path_gait, "bolt": bolt,
    "spring_hock": spring_hock, "light_landing": light_landing, "clean_jump": clean_jump,
    "broad_chest": broad_chest, "feathered_fetlocks": feathered_fetlocks, "steady_load": steady_load,
    "cool_head": cool_head, "ram_charge": ram_charge, "barding_frame": barding_frame,
    "trail_hardy": trail_hardy, "desert_blood": desert_blood, "homing_sense": homing_sense,
}

MODEL_GENES = {
}


# The donkey and the mule have no mane on their texture, so the mane of Ram
# Charge does not show on them. They get their own visual of the gene, in
# gene_visuals/donkey/ and gene_visuals/mule/, as the zombie villager has.
# The engine uses it in place of the visual of the horse.
LONG_EARS = ("donkey", "mule")


def ram_charge_crest():
    # A thick, dark mane on the crest of the neck: the back face of the neck
    # and the back 2 columns of its sides are dark, with lighter strands that
    # run down. The front edge of the mane on the sides is ragged.
    dark = Mark(DARK, alpha=225)
    strand = Mark("#8A7466", alpha=210)
    x0, y0, w, h = NECK.faces["back"]
    cells = [(x0 + c, y0 + r) for c in range(w) for r in range(h)]
    for r in range(12):
        for c in (0, 1, 2):
            if c < 2 or noise100(c, r, 2331) < 45:
                cells += NECK.side(c, r, "back")
    for x, y in cells:
        run = (y + noise100(x, 0, 2332) % 4) // 3
        if noise100(x, run, 2333) < 30:
            strand.put((x, y), 210 + noise100(x, y, 2334) * 45 // 100)
        else:
            dark.put((x, y), 225 + noise100(x, y, 2335) * 30 // 100)
    return [dark, strand]


def write_long_ears():
    import os
    from bred_marks import mean_texture
    from make_gene_marks import MARK_DIR, VISUAL_DIR, follow, write
    tex = mean_texture([t for t in TEXTURES if t.rsplit("/", 1)[1][:-4] in LONG_EARS])
    for mob in LONG_EARS:
        os.makedirs(os.path.join(MARK_DIR, mob), exist_ok=True)
        os.makedirs(os.path.join(VISUAL_DIR, mob), exist_ok=True)
        marks = ram_charge_crest()
        for mark in marks:
            follow(mark, tex, 0.5)
        write(mob + "/ram_charge", marks, {}, REGION_MAP)


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "horse genes", depth=0.5)
    write_long_ears()
