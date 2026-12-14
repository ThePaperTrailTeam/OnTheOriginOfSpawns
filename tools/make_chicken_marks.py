"""Make the gene visuals of the chicken, from design/species/chicken.md.

Usage: python3 tools/make_chicken_marks.py (from the root of the repository)

The chicken textures are 64x32, and they use the chicken region map. The
temperate, warm, and cold chicken use one layout, so one set of marks fits
all of them. Most marks have an alpha under 255, so that the color of each
variant shows through. The chicks have their own models and show no marks.
The parts (make_chicken_region_map.py gives the uv of each part):
- the head. Its front is the face: 4 columns and 6 rows, with the eyes in
  row 1, and a painted red wattle in columns 1 and 2 of rows 4 and 5. The
  beak and the wattle are small boxes on the face. The cold chicken has a
  hood of feathers over the high half of the head.
- the body. Its back face is the back of the chicken, with row 0 at the
  neck and row 7 at the tail. Its front face is the belly. On a side, the
  script counts the columns from the spine (0) to the belly (5), and the
  rows from the neck. The top face is the breast, and the bottom face is the
  tail end. The cold chicken has a tail, a plane on the tail end.
- the wings. The two wings use the same pixels. On a side of a wing, the
  script counts the columns from the front edge (0) to the back edge (5),
  and the rows from the shoulder (0) to the low edge (3).
- the legs. The two legs use the same pixels: 5 rows, with the foot in row
  4.
Each gene keeps to its own zone, so that the marks stack:
- The head. Dawn Crow has the top of the head, and row 0 of the face and of
  the sides. Flap Escape has a ring round rows 4 and 5 of the sides and of
  the back. Game Peck has the beak, and Double Yolk the wattle and the
  painted wattle.
- The breast. Broody Hen has the breast. Plump Breast has rows 0 to 3 of
  the belly, and the low two columns of the sides there.
- The belly. Daily Clutch has rows 5 to 7 of the belly.
- The back. Frizzle has rows 0 to 4 of the back and the spine column of the
  sides. Cat Spots has spots on row 7 of the sides, behind the wings. High
  Roost has rows 5 to 7 of the back, the tail end, and the tail of the cold
  chicken.
- The wings. Quick Feathering has the pale edges in columns 0 to 3. Long Wing
  has the flight feathers in columns 4 and 5 and the back edge. Cat Spots has
  stripes on columns 0 and 2; they cross some pixels of Quick Feathering.
- The legs. The vanilla leg is a line of one pixel, so Heavy Shank is a
  gene model: a thick shank on each leg.
Hard Feather and Silkie Down change the color of the whole body. They go
under the marks of the other genes (order -1).
Topknot is a gene model on the bone head: a round crest of feathers. It uses
the texture of the chicken, so the crest has the colors of each variant.
Some genes also have a gene model, so that they show in the outline of the
chicken from the side: Frizzle (curls on the back), Broody Hen (a pale puff
on the breast), High Roost (an upright tail), Double Yolk (a long wattle),
and Dawn Crow (a comb with three points).
From the side, the wings hide columns 0 to 3 of rows 1 to 6 of the sides.
Daily Clutch, Broody Hen, and Plump Breast also put a darker mark on the
parts of the sides that show, so that they read on a white chicken.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from bred_marks import Box, Mark, noise100, put, scatter, soft, write_species
from make_husk_marks import MODEL_DIR, paint_box, save_model

REGION_MAP = "originofspawns:textures/region/chicken.png"
TEXTURES = ["assets/minecraft/textures/entity/chicken/" + n + ".png"
            for n in ("chicken_temperate", "chicken_warm", "chicken_cold")]

HEAD = Box(0, 0, 4, 6, 3)
BEAK = Box(14, 0, 4, 2, 2)
WATTLE = Box(14, 4, 2, 2, 2)
HOOD = Box(44, 0, 6, 3, 4)
BODY = Box(0, 9, 6, 8, 6)
TAIL = Box(38, 9, 0, 3, 5)
WING = Box(24, 13, 1, 4, 6)
LEG = Box(26, 0, 3, 5, 3)

DARK = "#3A3036"
DEEP = "#5E4E4E"
PALE = "#F2E6D0"
RED = "#B8202A"
DEEP_RED = "#7A1420"
YELLOW = "#E8B030"


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "back")


def back(c, r):
    return BODY.at("back", c, r)


def belly(c, r):
    return BODY.at("front", c, r)


def wing(c, r):
    return WING.side(c, r, "front")


# The Layer genes.

def daily_clutch():
    # A pale, bare patch on the low belly: the back rows of the belly are
    # bare, pale pink skin, with a soft edge.
    bare = Mark("#F0C8B8", alpha=210)
    cells = [belly(c, r) for c in range(1, 5) for r in (5, 6, 7)]
    put(bare, cells)
    edge = soft(bare, [belly(c, r) for c in range(6) for r in range(5, 8)], 110)
    # From the side, the bare skin shows on the low columns of the back end
    # of the sides, behind the wings. It is a deeper pink there, so that it
    # is darker than white feathers.
    # It is pale on the low column, with a deep pink edge over it, so that
    # it reads on a white and on a brown chicken.
    skin = Mark("#FAD8CC", alpha=240)
    rim = Mark("#9A4E44", alpha=230)
    put(skin, flank(5, 5) + flank(5, 6) + flank(5, 7))
    put(rim, flank(4, 4) + flank(4, 5) + flank(4, 6) + flank(4, 7) + flank(5, 4))
    return [bare, edge, skin, rim]


def double_yolk():
    # A long, deep red wattle: the wattle and the red under the beak are deep
    # red, darker at the low end, so the wattle looks long.
    red = Mark(RED, alpha=230)
    deep = Mark(DEEP_RED, alpha=230)
    for x, y in WATTLE.cells():
        (deep if y >= 7 or (x, y) in WATTLE.cells("bottom") else red).put((x, y))
    for c in (1, 2):
        red.put(face(c, 4))
        deep.put(face(c, 5))
    return [red, deep]


def broody_hen():
    # Fluffed, pale feathers on the breast: the breast is pale, with soft
    # tufts that stand out at its edges onto the front rows of the sides.
    fluff = Mark(PALE, alpha=210)
    tuft = Mark("#FBF4E4", alpha=170)
    put(fluff, BODY.cells("top"))
    # On the front row of the sides, the tufts stand out. A shade under each
    # tuft makes it read on a white chicken.
    shade = Mark(DARK, alpha=190)
    for c in range(2, 6):
        put(tuft if c % 2 == 0 else shade, flank(c, 0))
    return [fluff, tuft, shade]


def plump_breast():
    # A broad, pale breast: the front rows of the belly are pale, and the
    # pale goes round the low columns of the sides, so the breast looks wide.
    pale = Mark(PALE, alpha=230)
    put(pale, [belly(c, r) for c in range(6) for r in range(4)])
    for r in range(2, 4):
        put(pale, flank(5, r))
    edge = Mark(PALE, alpha=110)
    for c in range(6):
        edge.put(belly(c, 4))
    # A shade line over the pale on the side, where the round breast turns
    # away, so the bulge reads on a white chicken.
    shade = Mark(DEEP, alpha=200)
    for r in range(1, 4):
        put(shade, flank(4, r))
    put(shade, flank(5, 1))
    return [pale, edge, shade]


# The Broiler genes.

def quick_feathering():
    # Short, neat feathers with pale edges: the front part of each wing has
    # short feathers in neat rows. The low edge of each feather is pale.
    edge = Mark(PALE, alpha=215)
    shade = Mark(DEEP, alpha=110)
    for c in range(4):
        for r in (1, 3):
            put(edge, wing(c, r))
        put(shade, wing(c, 0) if c % 2 else wing(c, 2))
    return [edge, shade]


def heavy_shank():
    # Thick, yellow legs: the gene model heavy_shank_shanks. The vanilla leg
    # is a line of one pixel on the back face of a 3x5x3 box, so marks on
    # the leg cannot make it thick.
    return []


def heavy_shank_model():
    # A thick shank of 2x4x2 on each leg bone, round the vanilla line (x 0 to
    # 1, z 0). The foot, row 4 of the leg, stays vanilla. The shank is a
    # deep, warm yellow, with dark lines of scales across it and a shade on
    # its back half.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def color(face, x, y):
        if face in ("top", "bottom"):
            return YELLOW
        if y % 2 == 1:
            return "#9A6A20"
        return "#C8901E" if face == "back" or (face in ("right", "left") and x == 0) else YELLOW
    paint_box(im, 0, 0, 2, 4, 2, color)
    parts = [{"bone": bone, "uv": [0, 0], "from": [-0.5, 0, -1.5], "size": [2, 4, 2]}
             for bone in ("right_leg", "left_leg")]
    save_model("heavy_shank_shanks", im, parts)


# The Flutterer genes.

def long_wing():
    # Long, dark flight feathers: the back part of each wing is dark, with
    # long feathers that run back to the edge.
    dark = Mark(DARK, alpha=215)
    vane = Mark(DEEP, alpha=190)
    for r in range(4):
        put(dark, wing(5, r))
        put(vane if r % 2 else dark, wing(4, r))
    put(dark, WING.cells("back"))
    return [dark, vane]


def high_roost():
    # A dark, upright tail on the back: the back rows of the back and the
    # tail end are dark, and on the cold chicken the tail is dark too.
    dark = Mark(DARK, alpha=215)
    deep = Mark(DEEP, alpha=170)
    for c in range(6):
        put(deep, back(c, 5))
        put(dark, [back(c, 6), back(c, 7)])
    put(dark, BODY.cells("bottom"))
    put(dark, TAIL.cells(("right", "left")))
    return [dark, deep]


def flap_escape():
    # A dark ring of feathers round the neck: the low rows of the head are
    # dark all round, behind the wattle and the beak.
    ring = Mark(DARK, alpha=215)
    deep = Mark(DEEP, alpha=160)
    for r in (4, 5):
        put(ring, HEAD.cells(("right", "left", "back"), rows=[r]))
        for c in (0, 3):
            put(ring if r == 5 else deep, [face(c, r)])
    # A light edge over the ring, so that it also reads on a dark chicken.
    lit = Mark(PALE, alpha=210)
    put(lit, HEAD.cells(("right", "left", "back"), rows=[3]))
    return [ring, deep, lit]


# The Gamecock genes.

def game_peck():
    # A dark, worn beak: the beak is dark horn, with pale chips on its edges.
    dark = Mark("#4A3A30", alpha=230)
    chip = Mark("#C8B898", alpha=210)
    for x, y in BEAK.cells():
        (chip if noise100(x, y, 1201) < 18 else dark).put((x, y))
    # The dark horn goes on into the corner of the mouth, on the front
    # column of the sides of the head.
    put(dark, HEAD.side(0, 2, "front"))
    return [dark, chip]


def hard_feather():
    # Tight, glossy feathers with a dark sheen: the body is darker, with a
    # blue-green sheen on the high part of the sides, where the light hits.
    dark = Mark("#3E3A48", alpha=120, order=-1)
    sheen = Mark("#5A7078", alpha=140, order=-1)
    for x, y in BODY.cells():
        dark.put((x, y))
    for r in range(8):
        for c in (1, 2):
            if (r + c) % 3 != 0:
                for p in flank(c, r):
                    del dark.pixels[p]
                    sheen.put(p)
    return [dark, sheen]


def cat_spots():
    # Dark spots and stripes, as on the coat of a cat: dark stripes run down
    # the front part of each wing, and dark spots lie on the back end of the
    # sides, behind the wings.
    dark = Mark(DARK, alpha=185)
    for c in (0, 2):
        for r in range(4):
            put(dark, wing(c, r))
    for c in (1, 3):
        put(dark, flank(c, 7))
    return [dark]


def dawn_crow():
    # A tall, red comb on the top of the head: the top of the head is red,
    # and the comb goes on down row 0 of the face and of the sides, with a
    # dark red low edge. On the cold chicken, the comb is on the top of the
    # hood.
    red = Mark(RED, alpha=235)
    deep = Mark(DEEP_RED, alpha=220)
    put(red, HEAD.cells("top"))
    for c in range(4):
        (red if c in (1, 2) else deep).put(face(c, 0))
    put(deep, HEAD.cells(("right", "left", "back"), rows=[0]))
    put(red, [HOOD.at("top", c, r) for c in (2, 3) for r in range(4)])
    return [red, deep]


def topknot():
    # A round crest of feathers on the top of the head: the gene model
    # topknot_crest.
    return []


def topknot_model():
    # A round crest of feathers on the top of the head. The crest uses the
    # feathers of the side of the body, so it has the colors of each
    # variant. On the bone head, -y is up, and the top of the head is at y
    # -6, from x -2 to 2 and z -2 to 1. The hood of the cold chicken goes up
    # to y -7. The crest is a low, wide puff, 4x2x4, with a small puff, 2x1x2,
    # on top. Each puff sinks 0.1 pixel into the part under it, so that no two
    # faces are at the same place.
    parts = [
        {"bone": "head", "uv": [0, 15], "from": [-2, -7.9, -2.5], "size": [4, 2, 4]},
        {"bone": "head", "uv": [18, 15], "from": [-1, -8.8, -1.5], "size": [2, 1, 2]},
    ]
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 32, "parts": parts}
    with open(os.path.join(MODEL_DIR, "topknot_crest.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def double_yolk_model():
    # The long wattle hangs on under the chin: a deep red box, 2x3x2, under
    # the front of the vanilla wattle. On the bone head, -y is up, the
    # wattle is from y -2 to 0 and z -3 to -1, and the head ends at y 0.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 2, 3, 2, lambda f, x, y: DEEP_RED if f == "bottom" or y == 2 else RED)
    save_model("double_yolk_wattle", im,
               [{"bone": "head", "uv": [0, 0], "from": [-1, -0.1, -3], "size": [2, 3, 2]}])


def broody_hen_model():
    # The fluffed breast stands out in front of the body: a pale puff,
    # 5x1x4, on the breast. On the bone body, +z is up and -y is to the
    # front, and the breast is at y -4, from z -3 to 3. The low row and the
    # sides of the puff are darker, so the puff reads on a white chicken.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def color(f, x, y):
        if f in ("right", "left"):
            return "#C8B8A0"
        if f == "front":
            return "#D8CCB4" if y in (0, 3) else PALE
        return PALE
    paint_box(im, 0, 0, 5, 1, 4, color)
    save_model("broody_hen_puff", im,
               [{"bone": "body", "uv": [0, 0], "from": [-2.5, -4.9, -2.5], "size": [5, 1, 4]}])


def high_roost_model():
    # The upright tail stands up at the back end of the body: a dark fan,
    # 4x1x3, with lighter lines of feathers. On the bone body, +z is up and
    # +y is to the tail. The back is at z 3, and the tail end at y 4.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 4, 3, 1, lambda f, x, y: DEEP if x % 2 == 1 else DARK)
    save_model("high_roost_tail", im,
               [{"bone": "body", "uv": [0, 0], "from": [-2, 2.6, 2.9], "size": [4, 1, 3],
                 "pivot": [0, 3, 3], "rotation": [-20, 0, 0]}])


def dawn_crow_model():
    # The tall comb stands up on the top of the head: a red blade, 1x2x4,
    # with three points on it, the middle point the tallest. The blade has a
    # dark red base. On the bone head, -y is up, the top of the head is at y
    # -6, and the hood of the cold chicken goes up to y -7, so the points
    # show over the hood too.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 1, 2, 4, lambda f, x, y: DEEP_RED if f == "bottom" or y == 1 else RED)
    paint_box(im, 0, 8, 1, 1, 1, lambda f, x, y: RED)
    paint_box(im, 4, 8, 1, 2, 1, lambda f, x, y: RED)
    parts = [{"bone": "head", "uv": [0, 0], "from": [-0.5, -7.9, -2.5], "size": [1, 2, 4]},
             {"bone": "head", "uv": [0, 8], "from": [-0.5, -8.8, -2.5], "size": [1, 1, 1]},
             {"bone": "head", "uv": [4, 8], "from": [-0.5, -9.8, -1.0], "size": [1, 2, 1]},
             {"bone": "head", "uv": [0, 8], "from": [-0.5, -8.8, 0.5], "size": [1, 1, 1]}]
    save_model("dawn_crow_comb", im, parts)


# The Plumer genes.

def silkie_down():
    # Soft, fluffy down with no clear feather lines: the body is paler and
    # soft. The dark lines of the feathers fade.
    down = Mark("#F4ECDC", alpha=110, order=-1)
    fluff = Mark("#FBF6EC", alpha=140, order=-1)
    for x, y in BODY.cells() + WING.cells():
        (fluff if noise100(x, y, 1301) < 30 else down).put((x, y))
    return [down, fluff]


def frizzle():
    # Feathers that curl up and out on the back: on the front of the back,
    # the feathers turn up. Each curl is a light tip with a dark pixel under
    # it.
    tip = Mark(PALE, alpha=210)
    under = Mark(DEEP, alpha=180)
    for c in range(6):
        for r in range(5):
            n = noise100(c, r, 1401)
            if (c + r) % 2 == 0 and n < 80:
                tip.put(back(c, r))
            elif n < 40:
                under.put(back(c, r))
    for r in range(5):
        if r % 2 == 0:
            put(tip, flank(0, r))
        else:
            put(under, flank(0, r))
    return [tip, under]


def frizzle_model():
    # Curled feathers that stand up out of the back: the gene model
    # frizzle_curls. On the bone body, +z is up and +y is to the tail. The
    # back is at z 3, from x -3 to 3 and from y -4 (the neck) to 4. Each curl
    # is 1x1x2, sinks 0.1 pixel into the back, and leans out to its side. The
    # curls use the feathers of the back, with the marks of this gene, so
    # they have the colors of each variant.
    curls = ((-2.5, -3.5, -20), (1.5, -3.0, 20), (-0.5, -2.0, 0), (-2.5, -0.5, -25), (1.5, 0.0, 25))
    parts = []
    for i, (x, y, lean) in enumerate(curls):
        part = {"bone": "body", "uv": [18, 15 + i], "from": [x, y, 2.9], "size": [1, 1, 2]}
        if lean:
            part["pivot"] = [x + 0.5, y + 0.5, 3]
            part["rotation"] = [0, lean, 0]
        parts.append(part)
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 32, "parts": parts}
    with open(os.path.join(MODEL_DIR, "frizzle_curls.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


GENES = {
    "daily_clutch": daily_clutch, "double_yolk": double_yolk, "broody_hen": broody_hen,
    "plump_breast": plump_breast, "quick_feathering": quick_feathering, "heavy_shank": heavy_shank,
    "long_wing": long_wing, "high_roost": high_roost, "flap_escape": flap_escape,
    "game_peck": game_peck, "hard_feather": hard_feather, "dawn_crow": dawn_crow, "cat_spots": cat_spots,
    "topknot": topknot, "silkie_down": silkie_down, "frizzle": frizzle,
}

MODEL_GENES = {
    "topknot": (topknot_model, "topknot_crest"),
    "heavy_shank": (heavy_shank_model, "heavy_shank_shanks"),
    "double_yolk": (double_yolk_model, "double_yolk_wattle"),
    "broody_hen": (broody_hen_model, "broody_hen_puff"),
    "high_roost": (high_roost_model, "high_roost_tail"),
    "dawn_crow": (dawn_crow_model, "dawn_crow_comb"),
    "frizzle": (frizzle_model, "frizzle_curls"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "chicken genes", depth=0.5,
                  keep=(RED, DEEP_RED, YELLOW))
