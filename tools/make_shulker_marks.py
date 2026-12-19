"""Make the gene visuals of the shulker, from design/species/shulker.md.

Usage: python3 tools/make_shulker_marks.py (from the root of the repository)

The shulker textures are 64x64, one layout for 17 colors, and they use the
shulker region map. The parts, from ShulkerModel:
- the lid, 16x12x16 at uv (0, 0). The top is 16x16. On the four sides, rows
  0 to 7 are full. In rows 8 to 11, only columns 0 to 3 and 12 to 15 are
  opaque: these are the corners of the lid, which reach down over the base.
- the base, 16x8x16 at uv (0, 28). On the four sides, rows 4 to 7 are
  full. In rows 0 to 3, only columns 4 to 11 are opaque: these fill the
  gaps of the lid when it is shut.
- the head, 6x6x6 at uv (0, 52). It is pale yellow on all colors. The eyes
  are in row 3 of the front, in columns 0 and 1 and in columns 4 and 5. Row
  2 is a dark band round the head. When the lid is open, rows 0 to 3 show
  over the base, and the player sees rows 4 and 5 through the open top of
  the base.

A shulker has one of 17 colors, from white to black. So each mark on the
lid and the base has a light part and a dark part: the light part shows on
the dark colors, and the dark part shows on the light colors.

Each gene keeps to its own zone, so that the marks stack:
- The lid top. Thick Lid has the rim, the outer 2 rows and columns. Heir
  Shell has worn patches in the middle. Double Shot has two vents in the
  front right and the back left quarters. High Lift has spots in the two
  other quarters.
- The lid sides. High Lift has spots in rows 1 and 2. Blink Shut has a worn seam
  in rows 4 and 5. Snap Lid has ridges on the corners of the lid, rows 8 to
  11.
- The base. Quick Blink has glowing cracks on the high part, rows 0 to 3. Steep
  Lift has growth ridges in rows 4 and 5. Blast Lid has sooty patches at the ends
  of rows 6 and 7, and Split Reach has buds in the middle of rows 6 and 7.
- The head. Hot Shot has the back half of the top and the high rows of the
  back. Heavy Air has the low rows of the back and the back half of the
  sides. Scatter Bud has the front half of the top and columns 3 and 4 of
  the sides. Sight Blink has rows 0 to 2 of the front. Seeker Shot has the
  eye row and the rows under it, the front column of the sides, and the
  gene model seeker_shot_eyes: two glowing lenses on the eyes.
This script needs Pillow.
"""
from make_gene_marks import Mark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import box_faces, model_image, write_all

REGION_MAP = "originofspawns:textures/region/shulker.png"

LID = box_faces(0, 0, 16, 12, 16)
BASE = box_faces(0, 28, 16, 8, 16)
HEAD = box_faces(0, 52, 6, 6, 6)
SIDES = ("right", "front", "left", "back")


def at(part, face, col, row):
    x0, y0, w, h = part[face]
    assert 0 <= col < w and 0 <= row < h, (face, col, row)
    return x0 + col, y0 + row


def cells(part, face, cols, rows):
    return [at(part, face, c, r) for c in cols for r in rows]


def all_sides(part, cols, rows):
    return [p for f in SIDES for p in cells(part, f, cols, rows)]


def lid_opaque(col, row):
    return row < 8 or col < 4 or col > 11


def base_opaque(col, row):
    return row >= 4 or 4 <= col <= 11


# The lid top.

def thick_lid():
    # A thick lid: the outer row and column of the top are a deep shade of
    # the shell, where the lid is thicker, with a few gaps, and the next row
    # and column are a light edge on the lit side.
    dark = Mark("#4A3A52")
    edge = Mark("#C0B4C8")
    for c in range(16):
        for r in range(16):
            ring = min(c, r, 15 - c, 15 - r)
            if ring == 0 and noise100(c, r, 8105) >= 20:
                dark.put(at(LID, "top", c, r))
            elif ring == 1 and (c == 1 or r == 1):
                edge.put(at(LID, "top", c, r))
    return [dark, edge]


def heir_shell():
    # An old, worn lid: the middle of the top is worn pale in soft, uneven
    # patches, as an old shell that many shulkers lived in, with a few dark
    # pits in the worn places.
    pale = Mark("#E8DCE4")
    pit = Mark("#5A4A5E")
    for c in range(3, 13):
        for r in range(3, 13):
            if c in (6, 7, 8, 9) and r in (6, 7, 8, 9) or noise100(c, r, 8101) < 45:
                if noise100(c, r, 8102) < 12:
                    pit.put(at(LID, "top", c, r))
                elif noise100(c, r, 8103) < 80:
                    pale.put(at(LID, "top", c, r), 150 + noise100(c, r, 8104))
    return [pale, pit]


# The four quarters of the top, between the rim and the cross: columns and
# rows 2 to 5, and 10 to 13.
QUARTERS = {"front right": (2, 10), "back left": (10, 2), "front left": (10, 10), "back right": (2, 2)}


def double_shot():
    # Two vents in the lid: in the front right and the back left quarters of
    # the top, a small, dark pit of 2x2 opens in the shell, with a pale,
    # raised lip on its high and its left edge.
    dark = Mark("#4A3058")
    lip = Mark("#D8C8E0")
    for name in ("front right", "back left"):
        c0, r0 = QUARTERS[name]
        for c in (1, 2):
            for r in (1, 2):
                dark.put(at(LID, "top", c0 + c, r0 + r))
        lip.put([at(LID, "top", c0 + c, r0) for c in (1, 2)] + [at(LID, "top", c0, r0 + r) for r in (1, 2)])
    return [dark, lip]


def high_lift():
    # White spots on the lid: spots with a white middle and gray corners, in
    # the two other quarters of the top, and in rows 1 and 2 of the sides.
    white = Mark("#E8E0EC")
    rim = Mark("#7A6E84")
    for name in ("front left", "back right"):
        c0, r0 = QUARTERS[name]
        for dc, dr in ((0, 0), (2, 2)):
            white.put([at(LID, "top", c0 + dc, r0 + dr), at(LID, "top", c0 + dc + 1, r0 + dr + 1)])
            rim.put([at(LID, "top", c0 + dc + 1, r0 + dr), at(LID, "top", c0 + dc, r0 + dr + 1)])
    for f in SIDES:
        for c in (3, 11):
            white.put([at(LID, f, c, 1), at(LID, f, c + 1, 2)])
            rim.put([at(LID, f, c + 1, 1), at(LID, f, c, 2)])
    return [white, rim]


# The lid sides.

def blink_shut():
    # A worn seam on the lid: where the lid shuts, row 4 of the sides is
    # worn pale in uneven runs, and row 5 under it has a soft shade in
    # places.
    seam = Mark("#C8A8D0")
    dark = Mark("#5A4466")
    for f in SIDES:
        for c in range(16):
            if noise100(c, SIDES.index(f), 8111) >= 30:
                seam.put(at(LID, f, c, 4), 150 + noise100(c, 4, 8112))
            if noise100(c, SIDES.index(f), 8113) >= 50:
                dark.put(at(LID, f, c, 5), 140 + noise100(c, 5, 8114))
    return [seam, dark]


def snap_lid():
    # Serrated lid edges: the corners of the lid, rows 8 to 11, are pale,
    # worn ridges of shell with shaded grooves between them.
    ridge = Mark("#D8CCD8")
    groove = Mark("#5A4A5E")
    for f in SIDES:
        for c in list(range(4)) + list(range(12, 16)):
            for r in range(8, 12):
                (groove if c in (1, 14) or (c in (2, 13) and r >= 10) or (c in (0, 15) and r == 8) else ridge).put(at(LID, f, c, r))
    return [ridge, groove]


# The base.

def quick_blink():
    # A faint glow in the base: a soft, violet light shows through a few thin
    # cracks in the high part of the base, brighter in the middle of each
    # crack.
    glow = Mark("#B890D0")
    core = Mark("#E4D4EC")
    for f in SIDES:
        for c, r0 in ((5, 0), (9, 1)):
            for r in range(r0, r0 + 3):
                if base_opaque(c, r):
                    (core if r == r0 + 1 else glow).put(at(BASE, f, c, r))
    return [glow, core]


def steep_lift():
    # Growth ridges on the base: row 5 of the sides has uneven runs of pale,
    # new shell, and row 4 over them has a soft shade in places.
    new = Mark("#C8C0D4")
    shade = Mark("#5A5068")
    for f in SIDES:
        for c in range(16):
            if noise100(c, SIDES.index(f), 8115) >= 30:
                new.put(at(BASE, f, c, 5), 150 + noise100(c, 5, 8116))
            if noise100(c, SIDES.index(f), 8117) >= 50:
                shade.put(at(BASE, f, c, 4), 140 + noise100(c, 4, 8118))
    return [new, shade]


def blast_lid():
    # Sooty patches on the base: patches of soot and pale ash at the two ends
    # of rows 6 and 7 of each side.
    soot = Mark("#3A3438")
    ash = Mark("#B8B0A8")
    for f in SIDES:
        for c in list(range(0, 5)) + list(range(11, 16)):
            for r in (6, 7):
                x, y = at(BASE, f, c, r)
                (ash if noise100(x, y, 2101) < 45 else soot).put((x, y))
    return [soot, ash]


def split_reach():
    # Small buds on the base: two small, pale buds in the middle of rows 6
    # and 7 of each side. Each bud has a dark shade at its low right.
    bud = Mark("#EAD8E6")
    shade = Mark("#4A2A44")
    for f in SIDES:
        for c in (5, 9):
            bud.put([at(BASE, f, c, 6), at(BASE, f, c + 1, 6), at(BASE, f, c, 7)])
            shade.put(at(BASE, f, c + 1, 7))
        shade.put([at(BASE, f, 7, 7), at(BASE, f, 8, 7)])
    return [bud, shade]


# The head. On a side face of the head, column 0 is at the back and column 5
# at the front. The helper side() gives the pixel of the right side and the
# same pixel of the left side.

def side(col, row):
    x0, y0, w, h = HEAD["right"]
    lx, ly, lw, lh = HEAD["left"]
    return [(x0 + col, y0 + row), (lx + lw - 1 - col, ly + row)]


def hot_shot():
    # An orange head: the back half of the top and the high rows of the back
    # are orange, with a darker orange edge.
    orange = Mark("#C8844A")
    dark = Mark("#A86438")
    orange.put(cells(HEAD, "top", range(6), (0, 1)))
    dark.put(cells(HEAD, "top", range(6), (2,)))
    orange.put(cells(HEAD, "back", range(6), (0,)))
    dark.put(cells(HEAD, "back", range(6), (1,)))
    return [orange, dark]


def heavy_air():
    # A gray head: the low rows of the back and the back half of the sides
    # are gray.
    gray = Mark("#8A8A88")
    dark = Mark("#5E5E5C")
    gray.put(cells(HEAD, "back", range(6), (2, 3, 4, 5)))
    for c in range(3):
        for r in range(6):
            (dark if r == 2 else gray).put(side(c, r))
    return [gray, dark]


def scatter_bud():
    # A pink head: the front half of the top, and columns 3 and 4 of the
    # sides, are pink.
    pink = Mark("#D8A0B4")
    dark = Mark("#B87890")
    pink.put(cells(HEAD, "top", range(6), (3, 4, 5)))
    for c in range(3, 5):
        for r in range(6):
            (dark if r == 2 else pink).put(side(c, r))
    return [pink, dark]


def sight_blink():
    # Wide, pale eyes: the eyes open up into rows 1 and 2 over them, with pale
    # whites and a gray rim, and row 0 is a pale brow.
    white = Mark("#F0EEE2")
    rim = Mark("#8A8478")
    brow = Mark("#F8F8E8")
    for c0 in (0, 4):
        white.put(cells(HEAD, "front", (c0, c0 + 1), (1, 2)))
    rim.put(cells(HEAD, "front", (2, 3), (1, 2)))
    brow.put(cells(HEAD, "front", range(6), (0,)))
    return [white, rim, brow]


def seeker_shot():
    # Pale yellow eyes: the eyes are pale yellow, and a yellow glow runs down
    # under them and round the front corners of the head, in the front
    # column of the sides. A dark brow lies over the eyes, and a dark bridge
    # lies between them, so that the
    # glowing lenses of the gene model seeker_shot_eyes stand out on the pale
    # head.
    eye = Mark("#EEE09A")
    glow = Mark("#D8C068")
    eye.put(cells(HEAD, "front", (0, 1, 4, 5), (3,)))
    socket = Mark("#5A4420")
    socket.put(cells(HEAD, "front", (2, 3), (3,)))
    socket.put(cells(HEAD, "front", (0, 1, 4, 5), (2,)))
    glow.put(cells(HEAD, "front", range(6), (4,)))
    glow.put(cells(HEAD, "front", range(6), (5,)))
    for r in range(6):
        (eye if r == 3 else glow).put(side(5, r))
    return [eye, glow, socket]


def seeker_shot_model():
    # Two glowing, pale yellow lenses stand out 1 pixel over the eyes. On
    # the bone head, the head is from x -3 to 3, y 0 to 6, and z -3 to 3. The
    # eye row is y 3 to 4.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 2, 1, 2, lambda f, x, y: "#F4F0D4" if f == "front" and x == 1 else "#EEE09A")
    parts = [{"bone": "head", "uv": [0, 0], "from": [x, 3, -4], "size": [2, 1, 2], "inflate": -0.05, "glow": True}
             for x in (-3, 1)]
    save_model("seeker_shot_eyes", im, parts)


GENES = {
    "hot_shot": hot_shot, "double_shot": double_shot, "seeker_shot": seeker_shot,
    "high_lift": high_lift, "heavy_air": heavy_air, "steep_lift": steep_lift,
    "thick_lid": thick_lid, "blast_lid": blast_lid, "snap_lid": snap_lid,
    "quick_blink": quick_blink, "sight_blink": sight_blink, "blink_shut": blink_shut,
    "split_reach": split_reach, "heir_shell": heir_shell, "scatter_bud": scatter_bud,
}

MODEL_GENES = {
    "seeker_shot": (seeker_shot_model, "seeker_shot_eyes"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="shulker genes",
              texture="assets/minecraft/textures/entity/shulker/shulker.png", keep=("#5A4420",))
