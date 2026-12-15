"""Make the marks of the husk genes.

Usage: python3 tools/make_husk_marks.py

The husk texture has the same UV layout and the same region map as the
zombie texture, so this script uses the helpers of make_gene_marks.py. Read
that script for how a mark works.

For each gene in GENES, the script writes:
- textures/gene_marks/<gene>_<n>.png, one pattern for each color of the mark.
- gene_visuals/<gene>.json, with one pattern layer for each pattern.

The script prints the pixels that two husk genes share. The husk shares no
genes with the zombie, so the check looks only at the husk genes.

Husk skin is a dark gray brown. The shirt and the sleeves are a light tan
cloth. The top 2 rows of the face are tan.

Pixel plan for the Scorchers.
- Skin color: Kilnskin makes all the skin brick red (order -4). It is the
  only Scorcher with a color for all the skin.
- Face, eyes: Mirage has the 4 eye pixels, and the outer pixels over the
  eyes (x 9 and 14, y 11). The Sunstroke lids go over them (order 1).
- Face: Sunstroke has the flush on the cheeks and the nose (y 12 and 13),
  and the lids (y 11, and the outer eye pixels). Sunbaked has the forehead
  (y 10), the pixel between the eyes (x 12, y 11), x 8 of y 11, and the
  chin (y 14 and 15).
- Head sides, the neckline, and the hands (arm rows 8 to 11): Sunbaked has
  the cracks and the burns (order 1).
- Forearms and the top of the head: Kilnskin has the glaze shine (order -4).
- Chest: Solar Flare has the sun, a gene model that glows, over the chest
  columns 1 to 6, rows 2 to 7. It burns the cloth around the sun.
- Shirt back, shirt sides, chest rows 9 to 11, sleeves, and the top of the
  legs: Heatshimmer has the bleached patches.

Pixel plan for the Dunecrawlers.
- Sandswimmer has the creases of the pants (leg rows 2 to 4), and the hem
  of the shirt (row 11, chest and back columns 2 to 5, side columns 1 and
  2).
- Scuttler has the elbows (arm rows 5 and 6) and the knees (leg rows 5 and
  6).
- Dune Runner has the lower legs, rows 8 to 11, and the bottom of the feet.
- Sinkhole has the palms, the bottom face of the arms. The sand that pours
  is the gene model sinkhole_sand.
- Sandblast has the mouth (x 11 to 13, y 14) and 2 pixels of the chin (x 10
  and 14, y 15).
- Duststorm has a coat of dust over all the husk (order -1).

Pixel plan for the Mummies.
- Wrapped has bandages over all the body and the head, under the marks
  (order -2).
- Embalmed has a coat of dark resin on the skin (order -3). It is between
  the Kilnskin color (order -4) and the Wrapped bandages.
- Grave Dust has a dust on the cloth (order -1), and rags on arm rows 3, 4,
  and 7, and leg row 7.
- Cursetouch has the hands, arm rows 9 to 11, at order 2, over the
  Sunbaked hands.
- Undying has a stitched gash down the chest, from column 6 of row 0 to
  column 1 of row 9, and a stitched gash across the back of the shirt.
  The Solar Flare sun covers the middle of the chest gash. Small squares
  of the gene model undying_glow glow in the gashes.
- Tomb Guard has no marks. Its gold collar and cuffs are the gene model
  tomb_guard_gold.

Pixel plan for the Caravans. Five Caravan genes are gene models.
- Packmule: a pack and a blanket roll on the back, and straps on chest
  columns 0 and 7, rows 0 to 3.
- Signal Fire: a smoking iron pot on the left shoulder blade, next to
  the pack, on a chain over both shoulders. Soot is on the back of the
  shirt (columns 0 and 1, rows 0 to 3) and on the top of the left sleeve.
- Linked: a rope loop at arm row 10, under the Tomb Guard cuff, and a rope
  end that hangs from it.
- Nomad: a scarf round the neck, under the Tomb Guard collar, and a scarf
  end over chest columns 0 and 1. With Solar Flare, the end covers a part
  of the left ray of the sun.
- Waterskin: a water bag on the outer side of the right thigh.
- Sandling has a wrap: a wrap on the top of the head, on rows 0 to 2 of
  the sides and the back of the head, and on row 0 of the face.

Pixel plan for the Parchers.
- Dehydrator has the lips: y 13, x 10 to 13, and y 15, x 11 to 13, at
  order 1, over the Sunstroke flush and the Sunbaked chin.
- Thirstbite: two long yellow fangs on the texture, at the corners of the
  mouth (x 9 and 14, y 14 and 15), at order 2.
- Desiccate has an ashen coat on the skin (order -2), and flakes on rows 3
  to 7 of the sides of the head.
- Salt Crust: salt crystals, the gene model salt_crust_crystals, on the
  shoulders, the lower back, the hip, and the knees.
- Mirage Water has a wet coat and glints on leg rows 9 to 11 and the soles,
  at order 2, over the Dune Runner wraps.
- Dust Lung has a sunken ribcage on the chest, under the marks (order -1).
This script needs Pillow.
"""
import json
import os

from make_gene_marks import (ASSETS, BACK, CHEST, FRONT, INNER, LEFT_SIDE, MARK_DIR, OUTER, RIGHT_SIDE,
                             SHIRT_BACK, VISUAL_DIR, Mark, arm, body, grain, head_side, leg, noise100,
                             touched, vanilla, write)

TEXTURE_DIR = os.path.join(ASSETS, "textures/entity")
HUSK = "assets/minecraft/textures/entity/zombie/husk.png"
MODEL_DIR = os.path.join(ASSETS, "gene_models")


def sunbaked():
    # Sunburn and dry cracks on the skin that the sun hits most: the face,
    # the neck, and the hands. The gene has no skin color of its own, so it
    # reads as sunburn on normal skin and as fired cracks on Kilnskin. Its
    # marks are at order 1, over the Kilnskin color (order -4).
    crack = Mark("#22170E", order=1)
    burn = Mark("#6E2416", order=1)
    peel = Mark("#D8C09A", order=1)
    # The face: the forehead, between the eyes, and the chin.
    crack.put((10, 10)).put((11, 10), 220).put((12, 11)).put((10, 14), 220).put((9, 15))
    burn.put((13, 10)).put((14, 10), 220).put((8, 11), 230).put((12, 15)).put((13, 15), 220)
    peel.put((15, 10), 230).put((11, 15), 230)
    # The sides of the head, next to the face.
    for side in (0, 1):
        crack.put(head_side(side, 0, 3)).put(head_side(side, 1, 4)).put(head_side(side, 1, 5), 220)
        burn.put(head_side(side, 0, 6), 230).put(head_side(side, 1, 6))
        peel.put(head_side(side, 2, 4), 230)
    # The neck: the skin in the neckline of the shirt.
    crack.put((22, 20)).put((24, 20), 220)
    burn.put((25, 20)).put((24, 21), 230)
    # The hands: rows 8 to 11 of the arms.
    for face in (OUTER, FRONT, BACK):
        crack.put(arm(face, 1, 8)).put(arm(face, 2, 9), 220).put(arm(face, 2, 10))
        burn.put(arm(face, 0, 10), 230).put(arm(face, 3, 11)).put(arm(face, 0, 11), 220)
        peel.put(arm(face, 3, 9), 230)
    crack.put(arm(INNER, 2, 9)).put(arm(INNER, 1, 10), 220)
    return [crack, burn, peel]


def kilnskin():
    # Skin like fired clay: brick red with a glaze. The color goes under the
    # marks of other genes (order -4). A few light pixels show the shine of
    # the glaze on the forearms and the top of the head.
    brick = Mark("#9C3A22", alpha=215, order=-4, materials=["skin"], size=16)
    for y in range(16):
        for x in range(16):
            brick.put((x, y), 255 if noise100(x, y, 21) < 60 else 215)
    shine = Mark("#F4B088", alpha=230, order=-4, materials=["skin"])
    for col, row in ((1, 5), (1, 6), (2, 9)):
        shine.put(arm(FRONT, col, row), 255 if row != 9 else 210)
    for col, row in ((2, 5), (2, 6), (1, 9)):
        shine.put(arm(OUTER, col, row), 230)
    shine.put((10, 2), 230).put((11, 2)).put((13, 4), 210)
    shine.put(head_side(0, 1, 2), 230).put(head_side(1, 1, 2), 230)
    return [brick, shine]


def sunstroke():
    # Heat sickness: a red flush across the cheeks and the nose, and heavy,
    # half-closed lids over the eyes. The flush is translucent and keeps the
    # noise of the skin. Its soft edge fades into the skin. The lids are at
    # order 1, so that they go over the Mirage eyes.
    tex = vanilla(HUSK)
    flush = Mark("#D86048", alpha=175)
    grain(flush, [(8, 13), (9, 13), (14, 13), (15, 13), (11, 13), (12, 13)], 245, tex=tex)
    soft = Mark("#D86048", alpha=90)
    grain(soft, [(8, 12), (15, 12), (11, 12), (12, 12), (10, 13), (13, 13), (8, 14), (9, 14),
                 (14, 14), (15, 14)], 245, tex=tex)
    lid = Mark("#3A2C20", order=1)
    for x in (9, 10, 13, 14):
        lid.put((x, 11))
    droop = Mark("#4E3E2C", alpha=230, order=1)
    droop.put((9, 12)).put((14, 12))
    return [flush, soft, lid, droop]


def mirage():
    # Pale, shimmering eyes: the eyes are a pale blue white, and a faint
    # shimmer rises over the outer corners.
    eye = Mark("#D8F0F4", alpha=240)
    eye.put((9, 12)).put((14, 12)).put((10, 12), 215).put((13, 12), 215)
    haze = Mark("#D8F0F4", alpha=110)
    haze.put((9, 11)).put((14, 11))
    return [eye, haze]


def heatshimmer():
    # Pale, bleached patches on the cloth of the body: the shirt back, the
    # sides of the shirt, the sleeves, and the top of the legs. The sun took
    # the color out of the cloth, so the patches are a light, dull tan, and
    # they keep the noise of the cloth.
    pale = Mark("#E8DCBE", alpha=190)
    tex = vanilla(HUSK)
    for p in ((33, 21), (34, 21), (34, 22), (37, 24), (38, 24), (38, 25), (37, 25),
              (33, 28), (34, 28), (34, 29), (36, 27)):
        grain(pale, body(SHIRT_BACK, p[0] - 32, p[1] - 20), 240 if sum(p) % 2 else 220, tex=tex)
    for face, cells in ((RIGHT_SIDE, ((1, 2), (2, 2), (1, 3), (2, 7))),
                        (LEFT_SIDE, ((1, 4), (2, 4), (2, 5), (1, 8)))):
        for col, row in cells:
            grain(pale, body(face, col, row), 230, tex=tex)
    for face, cells in ((OUTER, ((1, 1), (2, 1), (2, 2))), (BACK, ((0, 2), (1, 2))),
                        (FRONT, ((3, 0), (3, 1)))):
        for col, row in cells:
            grain(pale, arm(face, col, row), 225, tex=tex)
    for col, row in ((0, 9), (1, 10), (0, 10), (7, 10), (6, 11)):
        grain(pale, body(CHEST, col, row), 230, tex=tex)
    for face, cells in ((OUTER, ((1, 0), (2, 0), (1, 1))), (FRONT, ((0, 1),)),
                        (BACK, ((1, 0),))):
        for col, row in cells:
            grain(pale, leg(face, col, row), 220, tex=tex)
    return [pale]


# The sun of Solar Flare: 6x6 pixels. W is the white core, C the yellow
# disc, and R the orange rays.
SUN = (".R..R.",
       "R.CC.R",
       ".CWWC.",
       ".CWWC.",
       "R.CC.R",
       ".R..R.")
SUN_COLORS = {"W": (255, 246, 196, 255), "C": (255, 200, 74, 255), "R": (255, 132, 40, 255)}


def solar_flare():
    # The cloth around the sun is burnt. The sun itself is the gene model
    # solar_flare_sun.
    burn = Mark("#3A2414")
    for col, row in ((0, 3), (7, 4), (3, 1), (4, 8), (0, 5), (7, 2)):
        burn.put(body(CHEST, col, row), 255 if col in (0, 7) else 215)
    return [burn]


def solar_flare_model():
    # A flat 6x6 plane just in front of the chest, over chest columns 1 to 6
    # and rows 2 to 7. On the body bone, the chest is at z -2, and chest
    # column 0 is x -4. The plane glows.
    from PIL import Image
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, line in enumerate(SUN):
        for x, ch in enumerate(line):
            if ch in SUN_COLORS:
                im.putpixel((x, y), SUN_COLORS[ch])
                im.putpixel((6 + x, y), SUN_COLORS[ch])
    model = {
        "texture": "originofspawns:textures/entity/solar_flare_sun.png",
        "texture_width": 16,
        "texture_height": 16,
        "parts": [{"bone": "body", "uv": [0, 0], "from": [-3, 2, -2.05], "size": [6, 6, 0], "glow": True}],
    }
    im.save(os.path.join(TEXTURE_DIR, "solar_flare_sun.png"))
    with open(os.path.join(MODEL_DIR, "solar_flare_sun.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


# The colors of sand: light, middle, and dark.
SAND = ("#E0C88E", "#C4A66C", "#A08552")


def sandswimmer():
    # Sand caught in the folds of the cloth: streaks of sand in the creases
    # of the pants, rows 2 to 4, and along the hem of the shirt, row 11.
    light, mid = Mark(SAND[0]), Mark(SAND[1])
    # The creases are thin lines down the sides of the front face, and on the
    # outer and the back faces.
    for face, cells in ((OUTER, ((2, 2), (2, 3), (1, 4))), (FRONT, ((0, 2), (0, 3), (0, 4), (3, 3))),
                        (INNER, ((1, 2), (1, 3))), (BACK, ((1, 2), (1, 3), (2, 4)))):
        for col, row in cells:
            (light if (col + row) % 2 else mid).put(leg(face, col, row), 255 if row != 4 else 225)
    for col in (2, 3, 4, 5):
        (light if col % 2 else mid).put(body(CHEST, col, 11), 240)
        (mid if col % 2 else light).put(body(SHIRT_BACK, col, 11), 240)
    for face in (RIGHT_SIDE, LEFT_SIDE):
        mid.put(body(face, 1, 11)).put(body(face, 2, 11), 220)
    return [light, mid]


def dune_runner():
    # Feet wrapped in cloth: strips of the tan cloth of the shirt around the
    # lower legs, rows 8 to 11, with dark lines between the turns, and wraps
    # under the feet. The strips are lit from the top: the lower rows are
    # darker. The lines are a dark brown, translucent, so they are soft.
    wrap = Mark("#CDBC92")
    line = Mark("#5A4632", alpha=200)
    tex = vanilla(HUSK)
    for face in (OUTER, FRONT, INNER, BACK):
        for col in range(4):
            for row in (8, 9, 10, 11):
                # The strips go round the leg at a slant.
                if (row + col // 2 + face // 4) % 3 == 0:
                    line.put(leg(face, col, row), 230)
                else:
                    grain(wrap, leg(face, col, row), 250 - (row - 8) * 14, 0.6, tex)
    for x in range(8, 12):
        for y in range(16, 20):
            wrap.put([(x, y), (x + 16, y + 32)], 200 if (x + y) % 2 else 185)
    return [wrap, line]


def sinkhole():
    # Sand caked on the palms, under the hands. The sand that pours from the
    # hands is the gene model sinkhole_sand.
    caked = Mark(SAND[1])
    for x in range(48, 52):
        for y in range(16, 20):
            caked.put([(x, y), (x - 8, y + 32)], 255 if (x + y) % 2 else 220)
    return [caked]


def sinkhole_model():
    # A thin stream of sand under each hand, and two grains that fall below
    # it. On an arm bone, the hand is at y 10. The right hand is from x -3 to
    # 1, and the left hand from x -1 to 3.
    from PIL import Image
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    colors = [tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) + (255,) for c in SAND]
    # The stream: 1x4x1 at uv (0, 0). A grain: 1x1x1 at uv (0, 8).
    for y in range(6):
        for x in range(4):
            im.putpixel((x, y), colors[(x + 2 * y) % 3])
    for y in range(8, 10):
        for x in range(4):
            im.putpixel((x, y), colors[(x + y) % 2])
    parts = []
    for bone, x in (("right_arm", -1.5), ("left_arm", 0.5)):
        parts.append({"bone": bone, "uv": [0, 0], "from": [x, 10, -0.5], "size": [1, 4, 1]})
        parts.append({"bone": bone, "uv": [0, 8], "from": [x, 15, -0.5], "size": [1, 1, 1]})
        parts.append({"bone": bone, "uv": [0, 8], "from": [x + (1 if x < 0 else -1), 17, 0.5],
                      "size": [1, 1, 1]})
    model = {
        "texture": "originofspawns:textures/entity/sinkhole_sand.png",
        "texture_width": 16,
        "texture_height": 16,
        "parts": parts,
    }
    im.save(os.path.join(TEXTURE_DIR, "sinkhole_sand.png"))
    with open(os.path.join(MODEL_DIR, "sinkhole_sand.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def scuttler():
    # Sand packed into the joints: uneven clumps on the elbows (arm rows 5
    # and 6) and on the knees (leg rows 5 and 6). The clumps keep the noise
    # of the texture, and a translucent edge makes them soft.
    tex = vanilla(HUSK)
    light, dark = Mark(SAND[1]), Mark(SAND[2])
    edge = Mark(SAND[1], alpha=110)
    for at in (arm, leg):
        grain(light, at(FRONT, 1, 5) + at(FRONT, 2, 5), 240, tex=tex)
        grain(dark, at(FRONT, 1, 6) + at(FRONT, 2, 6), 235, tex=tex)
        grain(light, at(OUTER, 2, 5), 235, tex=tex)
        grain(dark, at(OUTER, 1, 6) + at(OUTER, 2, 6), 235, tex=tex)
        grain(light, at(BACK, 1, 5) + at(BACK, 2, 5), 235, tex=tex)
        grain(dark, at(BACK, 2, 6), 235, tex=tex)
        grain(light, at(INNER, 2, 6), 225, tex=tex)
        edge.put(at(FRONT, 0, 5)).put(at(FRONT, 3, 6)).put(at(OUTER, 1, 5)).put(at(BACK, 1, 6))
    return [light, dark, edge]


def sandblast():
    # A mouth full of sand: sand fills the open mouth, and a few grains
    # spill on the chin.
    sand = Mark(SAND[0])
    sand.put((11, 14)).put((12, 14), 235)
    shade = Mark(SAND[2])
    shade.put((13, 14))
    spill = Mark(SAND[1], alpha=200)
    spill.put((10, 15)).put((14, 15), 220)
    return [sand, shade, spill]


def duststorm():
    # A coat of fine dust over the whole husk: a pale haze and small specks.
    # They go under the marks of other genes, and over the Wrapped bandages
    # (order -1). The dust cloud
    # around the husk needs particles, which a gene visual cannot make.
    haze = Mark("#D8C8A0", alpha=70, order=-1, size=16).fill()
    speck = Mark("#EADCB8", alpha=170, order=-1, size=16)
    for y in range(16):
        for x in range(16):
            if noise100(x, y, 33) < 9:
                speck.put((x, y), 255 if noise100(x, y, 34) < 50 else 215)
    return [haze, speck]


# The faces of the head in the texture: the top left pixel, the width, and
# the height.
HEAD_FACES = {"top": (8, 0, 8, 8), "right": (0, 8, 8, 8), "left": (16, 8, 8, 8),
              "back": (24, 8, 8, 8)}
BODY_FACES = ((CHEST, 8), (SHIRT_BACK, 8), (RIGHT_SIDE, 4), (LEFT_SIDE, 4))
LINEN = ("#DDD3B8", "#C9BEA0")


def strip(col, row, seed):
    """Return 0 for a pixel of a bandage, 1 for the dark edge of a bandage,
    and None for a gap. Each bandage is 2 rows wide. It goes round with a
    slight slant: it drops 1 row each 4 columns."""
    if noise100(col, row, seed) < 3:
        return None
    turn = (row + col // 4) % 3
    return 1 if turn == 2 else 0


def wrapped():
    # Linen bandages round the body, the arms, the legs, and the head, at a
    # slant, with gaps. They go under the marks of other genes (order -2).
    linen = Mark(LINEN[0], order=-2)
    edge = Mark("#8E8268", order=-2)

    def wrap(pixel, col, row, seed):
        kind = strip(col, row, seed)
        if kind == 0:
            linen.put(pixel, 255 if noise100(col, row, seed + 1) < 80 else 232)
        elif kind == 1:
            edge.put(pixel, 235)

    for n, (face, width) in enumerate(BODY_FACES):
        for row in range(12):
            for col in range(width):
                wrap(body(face, col, row), col, row, 40 + n)
    for face in (OUTER, FRONT, INNER, BACK):
        for row in range(12):
            for col in range(4):
                wrap(arm(face, col, row), col + face, row, 44)
                wrap(leg(face, col, row), col + face, row + 1, 45)
    for n, (x0, y0, w, h) in enumerate(HEAD_FACES.values()):
        for row in range(h):
            for col in range(w):
                wrap((x0 + col, y0 + row), col, row, 46 + n)
    # A band over the top 2 rows of the face.
    for x in range(8, 16):
        linen.put((x, 8), 240).put((x, 9), 220 if x % 3 else 255)
    return [linen, edge]


def cursetouch():
    # Dark wraps on the hands, rows 9 to 11, with a faint violet thread. They
    # are at order 2, over the Sunbaked hands, with a few gaps.
    wrap = Mark("#2A2430", order=2)
    thread = Mark("#5A3C78", order=2)
    for face in (OUTER, FRONT, INNER, BACK):
        for col in range(4):
            for row in (9, 10, 11):
                if noise100(col + face, row, 51) < 12:
                    continue
                if (row + col + face // 4) % 3 == 0:
                    thread.put(arm(face, col, row), 230)
                else:
                    wrap.put(arm(face, col, row), 255 if (col + row) % 2 else 220)
    return [wrap, thread]


# The pixels of the Undying wounds that glow: (face, col, row).
UNDYING_GLOW = ((CHEST, 4, 4), (CHEST, 2, 8), (SHIRT_BACK, 4, 4), (SHIRT_BACK, 3, 6))
GHOST = "#8FD8B8"


def undying():
    # Old wounds that death did not take: a long gash down the chest and a
    # long gash across the back. Pale thread stitches them shut, and a
    # bruise rims them. A faint light glows in the gashes, from the gene
    # model undying_glow.
    gash = Mark("#3E1C1E")
    stitch = Mark("#C8B890")
    bruise = Mark("#5A3A40")
    glow = Mark(GHOST)
    for col, row in ((6, 1), (5, 2), (5, 3), (3, 5), (3, 6), (2, 7), (1, 9)):
        gash.put(body(CHEST, col, row))
    for col, row in ((4, 2), (6, 3), (3, 4), (5, 4), (2, 6), (4, 6), (1, 8), (3, 8)):
        stitch.put(body(CHEST, col, row), 240)
    bruise.put(body(CHEST, 6, 0), 225).put(body(CHEST, 2, 9), 225)
    for col, row in ((6, 1), (5, 2), (4, 3), (3, 5), (2, 7)):
        gash.put(body(SHIRT_BACK, col, row))
    for col, row in ((4, 2), (6, 2), (3, 4), (5, 3), (2, 6), (4, 6)):
        stitch.put(body(SHIRT_BACK, col, row), 240)
    bruise.put(body(SHIRT_BACK, 7, 1), 225).put(body(SHIRT_BACK, 3, 7), 225)
    for face, col, row in UNDYING_GLOW:
        glow.put(body(face, col, row))
    return [gash, stitch, bruise, glow]


def undying_model():
    # Flat 1x1 squares that glow, just in front of the glowing gash pixels.
    # On the body bone, chest column c is at x c - 4, and the chest is at
    # z -2. The back is at z 2, and back column c is at x 3 - c.
    from PIL import Image
    color = tuple(int(GHOST[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    im.putpixel((0, 0), color)
    im.putpixel((1, 0), color)
    parts = []
    for face, col, row in UNDYING_GLOW:
        if face == CHEST:
            at = [col - 4, row, -2.02]
        else:
            at = [3 - col, row, 2.02]
        parts.append({"bone": "body", "uv": [0, 0], "from": at, "size": [1, 1, 0], "glow": True})
    model = {
        "texture": "originofspawns:textures/entity/undying_glow.png",
        "texture_width": 16,
        "texture_height": 16,
        "parts": parts,
    }
    im.save(os.path.join(TEXTURE_DIR, "undying_glow.png"))
    with open(os.path.join(MODEL_DIR, "undying_glow.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def embalmed():
    # A coat of dark resin over the skin. It lets the color under it show, so
    # Kilnskin under it gives dark brick (order -3, over Kilnskin at -4). A
    # few amber glints show the gloss of the resin on the top and the back
    # of the head. The glints are not side by side, so that they do not look
    # like eyes.
    resin = Mark("#2E1A0C", alpha=140, order=-3, materials=["skin"], size=16).fill()
    glint = Mark("#C88A3A", alpha=220, order=-3, materials=["skin"])
    glint.put((9, 3)).put((12, 5), 225).put((27, 13), 230)
    return [resin, glint]


def grave_dust():
    # Torn, dusty wraps: rags of gray linen that hang from the upper arms
    # (rows 3 and 4), the forearms (row 7), and the legs (row 7). A gray
    # dust dulls the cloth (order -1), so that the Wrapped bandages under it
    # look dusty too.
    dust = Mark("#9C9688", alpha=80, order=-1, materials=["cloth"], size=16).fill()
    rag = Mark("#B4AC98")
    torn = Mark("#5C5648")
    for face in (OUTER, FRONT, INNER, BACK):
        for col in range(4):
            n = noise100(col + face, 3, 61)
            rag.put(arm(face, col, 3), 255 if n < 50 else 225)
            if n < 55:
                rag.put(arm(face, col, 4), 230)
            else:
                torn.put(arm(face, col, 4), 220)
            if noise100(col + face, 7, 62) < 65:
                rag.put(arm(face, col, 7), 235)
                rag.put(leg(face, col, 7), 235)
            else:
                torn.put(leg(face, col, 7), 230)
    return [dust, rag, torn]


def tomb_guard():
    # The gold trinkets are the gene model tomb_guard_gold.
    return []


def tomb_guard_model():
    # A broad gold collar round the neck, on the top of the body, and a gold
    # cuff on each wrist, at arm row 8. On an arm bone, the arm is from y -2,
    # so row 8 is at y 6.
    from PIL import Image
    gold = (226, 178, 58, 255)
    gold_dark = (168, 120, 34, 255)
    stone = (40, 110, 150, 255)
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def box(u, v, w, h, d, color):
        for y in range(v, v + d + h):
            for x in range(u, u + 2 * (d + w)):
                if y < v + d and not u + d <= x < u + d + 2 * w:
                    continue
                im.putpixel((x, y), color(x - u, y - v))

    # The collar: 8x1x4 at uv (0, 0). Blue stones in the gold on the sides.
    box(0, 0, 8, 1, 4, lambda x, y: stone if y == 4 and x % 3 == 1 else gold if (x + y) % 2 else gold_dark)
    # The cuff: 4x1x4 at uv (0, 8).
    box(0, 8, 4, 1, 4, lambda x, y: stone if y == 4 and x % 4 == 2 else gold if (x + y) % 2 else gold_dark)
    parts = [{"bone": "body", "uv": [0, 0], "from": [-4, 0, -2], "size": [8, 1, 4], "inflate": 0.3}]
    for bone, x, mirror in (("right_arm", -3, False), ("left_arm", -1, True)):
        part = {"bone": bone, "uv": [0, 8], "from": [x, 6, -2], "size": [4, 1, 4], "inflate": 0.25}
        if mirror:
            part["mirror"] = True
        parts.append(part)
    model = {
        "texture": "originofspawns:textures/entity/tomb_guard_gold.png",
        "texture_width": 32,
        "texture_height": 16,
        "parts": parts,
    }
    im.save(os.path.join(TEXTURE_DIR, "tomb_guard_gold.png"))
    with open(os.path.join(MODEL_DIR, "tomb_guard_gold.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def rgb(hex_color):
    return tuple(int(hex_color[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def paint_box(im, u, v, w, h, d, color):
    """Paint the box UV area of a w x h x d box at uv (u, v).

    color(face, x, y) gives the color of pixel (x, y) of a face, or None
    for a clear pixel. The faces are top, bottom, right, front, left, and
    back.
    """
    faces = {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d),
             "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
             "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}
    for face, (x0, y0, fw, fh) in faces.items():
        for y in range(fh):
            for x in range(fw):
                c = color(face, x, y)
                if c:
                    im.putpixel((x0 + x, y0 + y), rgb(c) if isinstance(c, str) else c)


def save_model(name, im, parts):
    model = {
        "texture": f"originofspawns:textures/entity/{name}.png",
        "texture_width": im.width,
        "texture_height": im.height,
        "parts": parts,
    }
    im.save(os.path.join(TEXTURE_DIR, name + ".png"))
    with open(os.path.join(MODEL_DIR, name + ".json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


CANVAS = ("#6E5C3E", "#5E4E34", "#4A3C28")
LEATHER = ("#7A4A2A", "#653B20", "#4E2D18")
STRAP = "#3E2A1A"


def packmule():
    # The pack is the gene model packmule_pack.
    return []


def packmule_model():
    # A canvas pack on the back, with a rolled blanket on top of it, and two
    # straps over the front of the shoulders. On the body bone, the back is
    # at z 2. The head ends at y 0, so the blanket starts at y 1.
    from PIL import Image
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def pack(face, x, y):
        # A leather flap over the top 2 rows of the back, with a buckle.
        if face == "back" and y < 2 or face == "top":
            return "#C8A048" if face == "back" and y == 1 and x in (2, 3) else LEATHER[(x + y) % 2]
        if face == "back" and x in (1, 4):
            return STRAP
        return CANVAS[(x + 2 * y + len(face)) % 3]

    # The pack: 6x6x3 at uv (0, 0).
    paint_box(im, 0, 0, 6, 6, 3, pack)
    # The blanket roll: 8x2x2 at uv (0, 12). Red stripes on a brown roll.
    paint_box(im, 0, 12, 8, 2, 2, lambda face, x, y: "#8E3428" if x % 4 == 1 else
              ("#6E5A44" if (x + y) % 2 else "#5C4A38") if face not in ("right", "left") else
              ("#4A3A2C" if (x + y) % 2 else "#6E5A44"))
    # A strap: 1x4x0 at uv (0, 20).
    paint_box(im, 0, 20, 1, 4, 0, lambda face, x, y: STRAP if y % 3 else "#8A7A5A")
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [-3, 3, 2], "size": [6, 6, 3]},
        {"bone": "body", "uv": [0, 12], "from": [-4, 1, 2.5], "size": [8, 2, 2]},
        {"bone": "body", "uv": [0, 20], "from": [-4, 0, -2.1], "size": [1, 4, 0]},
        {"bone": "body", "uv": [0, 20], "from": [3, 0, -2.1], "size": [1, 4, 0]},
    ]
    save_model("packmule_pack", im, parts)


ROPE = ("#C8AE78", "#9C8250")


def linked():
    # The rope is the gene model linked_rope.
    return []


def linked_model():
    # A loop of rope round each wrist, at arm row 10 (y 8 on the arm bone),
    # and a cut end of rope that hangs from the outer side of the wrist.
    from PIL import Image
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    twist = lambda face, x, y: ROPE[(x + y) % 2]
    # The loop: 4x1x4 at uv (0, 0). The end: 1x4x1 at uv (0, 8).
    paint_box(im, 0, 0, 4, 1, 4, twist)
    paint_box(im, 0, 8, 1, 4, 1, lambda face, x, y: "#E0CFA0" if face == "bottom" else ROPE[y % 2])
    parts = []
    for bone, x, end_x, mirror in (("right_arm", -3, -3.6, False), ("left_arm", -1, 2.6, True)):
        loop = {"bone": bone, "uv": [0, 0], "from": [x, 8, -2], "size": [4, 1, 4], "inflate": 0.3}
        if mirror:
            loop["mirror"] = True
        parts.append(loop)
        parts.append({"bone": bone, "uv": [0, 8], "from": [end_x, 9, 0.5], "size": [1, 4, 1],
                      "pivot": [end_x + 0.5, 9, 1], "rotation": [10, 0, 0]})
    save_model("linked_rope", im, parts)


def signal_fire():
    # Soot stains on the back of the shirt and the left sleeve, next to the
    # smoke pot. The pot is the gene model signal_fire_pot.
    soot = Mark("#2A2622", alpha=200)
    for col, row in ((0, 0), (1, 0), (0, 1), (0, 2), (1, 3)):
        soot.put(body(SHIRT_BACK, col, row), 255 if row < 2 else 220)
    soot.put(arm(BACK, 3, 0), 230).put(arm(BACK, 2, 0), 200)
    return [soot]


def signal_fire_model():
    # A small iron pot on the back, at the left shoulder blade, next to the
    # Packmule pack (x -3 to 3). Its front face lies on the back of the body
    # (z 2), so no gap shows. An iron chain goes from the rim of the pot
    # across the back and up over both shoulders (under the head), and
    # hangs down the front of the chest on the left and on the right. All
    # the chain lies flat on the body. Embers glow in the pot, and a column
    # of dark smoke rises from it, past the side of the head (the head ends
    # at x 4). It does not look like the thin fuse of Death Throes: it is a
    # wide pot with a thick, dark cloud.
    from PIL import Image
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    iron = ("#3A3634", "#2C2826", "#4A4440")

    def pot(face, x, y):
        if face == "top":
            return None
        if y == 0 and face != "bottom":
            return iron[2]
        # A loop of rope round the pot, under the rim.
        if y == 1 and face != "bottom":
            return ROPE[x % 2]
        return iron[(x + y) % 2]

    # The pot: 3x3x3 at uv (0, 0), with no top. The embers: a flat 3x0x3
    # square at uv (0, 8), a little under the rim.
    paint_box(im, 0, 0, 3, 3, 3, pot)
    paint_box(im, 0, 8, 3, 0, 3, lambda face, x, y: "#FFB040" if (x + y) % 2 else "#E05A1A")

    def smoke(face, x, y):
        return ("#5A5652", "#4A4642", "#6A6662")[(x + 2 * y + len(face)) % 3]

    # The smoke: 1x2x1 at uv (0, 14), 2x2x2 at uv (8, 14), and 3x2x3 at
    # uv (0, 20). A side of the chain: 1x5x0 at uv (16, 0). The chain
    # across the back: 7x1x0 at uv (16, 8).
    paint_box(im, 0, 14, 1, 2, 1, smoke)
    paint_box(im, 8, 14, 2, 2, 2, smoke)
    paint_box(im, 0, 20, 3, 2, 3, smoke)
    links = ("#7A7A80", "#3C3C42")
    paint_box(im, 16, 0, 1, 5, 0, lambda face, x, y: links[y % 2])
    paint_box(im, 16, 8, 7, 1, 0, lambda face, x, y: links[x % 2])
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [3, 4, 2], "size": [3, 3, 3]},
        {"bone": "body", "uv": [0, 8], "from": [3, 4.5, 2], "size": [3, 0, 3], "glow": True},
        {"bone": "body", "uv": [0, 14], "from": [4, 2, 3], "size": [1, 2, 1]},
        {"bone": "body", "uv": [8, 14], "from": [4, 0, 2.5], "size": [2, 2, 2]},
        {"bone": "body", "uv": [0, 20], "from": [4.5, -2, 2.5], "size": [3, 2, 3]},
        # The chain: up the back and down the front on each side, and
        # across the back to the pot. The front chain is a little in front
        # of the Packmule strap (z -2.1).
        {"bone": "body", "uv": [16, 0], "from": [3, 0, 2.05], "size": [1, 5, 0]},
        {"bone": "body", "uv": [16, 0], "from": [-4, 0, 2.05], "size": [1, 5, 0]},
        {"bone": "body", "uv": [16, 0], "from": [3, 0, -2.15], "size": [1, 5, 0]},
        {"bone": "body", "uv": [16, 0], "from": [-4, 0, -2.15], "size": [1, 5, 0]},
        {"bone": "body", "uv": [16, 8], "from": [-4, 5, 2.05], "size": [7, 1, 0]},
    ]
    save_model("signal_fire_pot", im, parts)


INDIGO = ("#4A5C8C", "#3C4C78", "#5E72A4")


def sandling():
    # A small cloth wrap on the head, faded indigo: on the top of the head,
    # the top 3 rows of the sides and the back, and the top row of the
    # face. A baby keeps the wrap.
    wrap = Mark(INDIGO[0])
    fold = Mark(INDIGO[1])
    light = Mark(INDIGO[2])

    def put(pixel, col, row):
        n = noise100(col, row, 71)
        (fold if n < 25 else light if n > 88 else wrap).put(pixel, 255 if (col + row) % 2 else 235)

    x0, y0, w, h = HEAD_FACES["top"]
    for row in range(h):
        for col in range(w):
            put((x0 + col, y0 + row), col, row)
    for name in ("right", "left", "back"):
        x0, y0, w, h = HEAD_FACES[name]
        for col in range(w):
            for row in range(3):
                # The lower edge is uneven.
                if row == 2 and noise100(col, row, 72 + len(name)) < 35:
                    continue
                put((x0 + col, y0 + row), col, row + 8)
    for x in range(8, 16):
        put((x, 8), x, 20)
    return [wrap, fold, light]


RUST = ("#A04A2E", "#8A3C24", "#C8A060")


def nomad():
    # The long scarf is the gene model nomad_scarf.
    return []


def nomad_model():
    # A long scarf round the neck, just under the Tomb Guard collar (y 0 to
    # 1.3), and a long end that hangs down the front, on chest columns 0
    # and 1. The end hangs in front of the Packmule strap. The end lies flat
    # on the chest: its back is 0.6 pixel inside the body, and its top is
    # inside the loop, so no gap shows. It does not go past x -4, so the
    # right arm does not go through it.
    from PIL import Image
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def cloth(face, x, y):
        return RUST[2] if (x + 2 * y) % 7 == 0 else RUST[(x // 2 + y) % 2]

    # The loop: 8x1x4 at uv (0, 0). The end: 2x7x1 at uv (0, 8), with a
    # fringe at the bottom.
    paint_box(im, 0, 0, 8, 1, 4, cloth)
    paint_box(im, 0, 8, 2, 7, 1, lambda face, x, y: RUST[2] if y == 6 else
              "#E0C890" if y == 4 else cloth(face, x, y))
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [-4, 2, -2], "size": [8, 1, 4], "inflate": 0.45},
        {"bone": "body", "uv": [0, 8], "from": [-4, 2, -2.6], "size": [2, 7, 1]},
    ]
    save_model("nomad_scarf", im, parts)


def waterskin():
    # The water bag is the gene model waterskin_bag.
    return []


def waterskin_model():
    # A leather water bag tied to the outer side of the right thigh, under
    # the hand, with a strap round the thigh. On the leg bone, the leg is
    # from x -2 to 2 and from y 0 to 12.
    from PIL import Image
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def bag(face, x, y):
        if y == 0 and face != "top":
            return "#C8B088"
        if face == "top":
            return "#C8B088" if x == 0 and y == 1 else LEATHER[2]
        return LEATHER[0] if (x + y) % 3 else LEATHER[1]

    # The bag: 2x5x3 at uv (0, 0). The strap: 4x1x4 at uv (0, 8).
    paint_box(im, 0, 0, 2, 5, 3, bag)
    paint_box(im, 0, 8, 4, 1, 4, lambda face, x, y: STRAP)
    parts = [
        {"bone": "right_leg", "uv": [0, 0], "from": [-4, 1, -1.5], "size": [2, 5, 3]},
        {"bone": "right_leg", "uv": [0, 8], "from": [-2, 1, -2], "size": [4, 1, 4], "inflate": 0.2},
    ]
    save_model("waterskin_bag", im, parts)


def dehydrator():
    # Cracked, dry lips: a pale upper lip (y 13, x 10 to 13) and lower lip
    # (y 15, x 11 to 13) round the mouth (y 14), with dark cracks. The
    # lower lip stays off x 10, where the Sandblast sand spills. The mouth row stays free, so the
    # Sandblast sand shows between the lips. The lips are at order 1, over
    # the Sunstroke flush and the Sunbaked chin.
    lip = Mark("#C9A88E", order=1)
    crack = Mark("#3A1E14", order=1)
    for x in range(10, 14):
        (crack if x in (11, 13) else lip).put((x, 13), 235 if x % 2 else 255)
        if x > 10:
            (crack if x == 12 else lip).put((x, 15), 225 if x % 2 else 245)
    return [lip, crack]


def thirstbite():
    # Two long, yellow fangs at the corners of the mouth, on the texture.
    # Each fang is light at the gum and darker to the tip. The face rows 14
    # and 15 are the mouth and the chin.
    tex = vanilla(HUSK)
    tooth = Mark("#E0CA78", order=2)
    tip = Mark("#A88A40", order=2)
    for x in (9, 14):
        grain(tooth, (x, 14), 245, 0.4, tex)
        grain(tip, (x, 15), 235, 0.4, tex)
    return [tooth, tip]


def desiccate():
    # Dry, flaking skin: a pale, ashen coat on the skin (order -2), and pale
    # flakes that curl up from the skin, with a dark shadow under each
    # flake, on the free rows of the sides of the head (rows 3 to 7). The
    # back of the head has no flakes: there they look like a face. The flakes that fall need particles, which a gene visual
    # cannot make.
    ash = Mark("#CFC4AC", alpha=60, order=-2, materials=["skin"], size=16).fill()
    flake = Mark("#E2D8C0")
    shadow = Mark("#5E503C")
    for side in (0, 1):
        for col, row in ((5, 3), (3, 5), (6, 6)):
            flake.put(head_side(side, col, row), 255 if col % 2 else 230)
            if row < 7:
                shadow.put(head_side(side, col, row + 1), 220)
    return [ash, flake, shadow]


SALT = ("#F4F6F8", "#D8E0E6", "#B8C4CC")


def salt_crust():
    # The salt crystals are the gene model salt_crust_crystals.
    return []


def salt_crust_model():
    # Small white salt crystals that grow out of the body: on the tops of
    # the shoulders, on the lower back under the Packmule pack (it ends at y
    # 9), on the front of the hip, and on the knees. Each crystal is half
    # inside the body, so it sits on the body with no gap.
    from PIL import Image
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def crystal(face, x, y):
        return SALT[0] if face == "top" else SALT[1] if face in ("front", "back") else SALT[2]

    # A crystal: 1x1x1 at uv (0, 0). A large crystal: 2x2x2 at uv (0, 4).
    paint_box(im, 0, 0, 1, 1, 1, crystal)
    paint_box(im, 0, 4, 2, 2, 2, lambda face, x, y: SALT[0] if face == "top" or (x + y) % 3 == 0 else
              crystal(face, x, y))
    small = lambda bone, at, rot=None: dict({"bone": bone, "uv": [0, 0], "from": at, "size": [1, 1, 1]},
                                            **({"pivot": [at[0] + 0.5, at[1] + 0.5, at[2] + 0.5],
                                                "rotation": rot} if rot else {}))
    large = lambda bone, at, rot: {"bone": bone, "uv": [0, 4], "from": at, "size": [2, 2, 2],
                                   "pivot": [at[0] + 1, at[1] + 1, at[2] + 1], "rotation": rot}
    parts = [
        # The shoulders: the arm top is at y -2.
        large("right_arm", [-2, -2.8, -1], [0, 30, 0]),
        small("right_arm", [-3.3, -2.5, 0.5], [0, 0, -20]),
        large("left_arm", [0, -2.8, -1], [0, -30, 0]),
        small("left_arm", [2.3, -2.5, 0.5], [0, 0, 20]),
        # The lower back, and the front of the hip.
        large("body", [-2, 9.5, 1.2], [0, 0, 15]),
        small("body", [0.5, 10, 1.6], [20, 0, 0]),
        small("body", [1.5, 10.5, -2.6], [0, 0, 30]),
        # The knees: the knee is at y 5 on the leg bone, and the front at z -2.
        small("right_leg", [-1, 5, -2.5], [0, 0, 45]),
        small("left_leg", [0.2, 6, -2.5], [0, 0, 30]),
    ]
    save_model("salt_crust_crystals", im, parts)


def mirage_water():
    # A wet shimmer on the feet: a thin blue-gray wet coat on leg rows 9 to
    # 11 and on the soles, and bright glints of light. The coat is at order
    # 2, so it shows over the Dune Runner wraps as wet cloth.
    wet = Mark("#5C8CA8", alpha=90, order=2)
    glint = Mark("#E8F6FF", alpha=230, order=2)
    for face in (OUTER, FRONT, INNER, BACK):
        for col in range(4):
            for row in (9, 10, 11):
                wet.put(leg(face, col, row))
        glint.put(leg(face, (face // 4 + 1) % 4, 10)).put(leg(face, (face // 4 + 3) % 4, 11), 220)
    for x in range(8, 12):
        for y in range(16, 20):
            wet.put([(x, y), (x + 16, y + 32)])
    return [wet, glint]


def dust_lung():
    # A sunken ribcage on the chest: dark hollows between the ribs, dusty
    # ribs, and the breastbone in the middle. The ribs bend down at the
    # sides and get shorter to the bottom, as ribs do. Both colors are
    # translucent and keep the noise of the shirt, so the cloth sinks into
    # the hollows and does not look like paint. It goes under the marks of
    # other genes (order -1), and the Solar Flare sun covers its middle.
    tex = vanilla(HUSK)
    hollow = Mark("#3A2E22", alpha=170, order=-1)
    rib = Mark("#D8CAA4", alpha=170, order=-1)
    # For each rib: its row next to the breastbone, and its length.
    for row, length in ((2, 3), (4, 3), (6, 2), (8, 1)):
        for side in (-1, 1):
            for n in range(length):
                col = (2 - n) if side < 0 else (5 + n)
                r = row + (1 if n == 2 else 0)
                grain(rib, body(CHEST, col, r), 240 - n * 15, tex=tex)
                grain(hollow, body(CHEST, col, r + 1), 225 - n * 15, tex=tex)
    for row in range(2, 10):
        grain(rib, body(CHEST, 3, row), 230, tex=tex)
        grain(rib, body(CHEST, 4, row), 205, tex=tex)
    return [hollow, rib]


GENES = {
    "sunbaked": sunbaked,
    "heatshimmer": heatshimmer,
    "kilnskin": kilnskin,
    "sunstroke": sunstroke,
    "mirage": mirage,
    "solar_flare": solar_flare,
    "sandswimmer": sandswimmer,
    "dune_runner": dune_runner,
    "sinkhole": sinkhole,
    "scuttler": scuttler,
    "sandblast": sandblast,
    "duststorm": duststorm,
    "wrapped": wrapped,
    "cursetouch": cursetouch,
    "undying": undying,
    "embalmed": embalmed,
    "tomb_guard": tomb_guard,
    "grave_dust": grave_dust,
    "packmule": packmule,
    "linked": linked,
    "signal_fire": signal_fire,
    "sandling": sandling,
    "nomad": nomad,
    "waterskin": waterskin,
    "dehydrator": dehydrator,
    "thirstbite": thirstbite,
    "desiccate": desiccate,
    "salt_crust": salt_crust,
    "mirage_water": mirage_water,
    "dust_lung": dust_lung,
}

MODELS = {
    "solar_flare": "originofspawns:solar_flare_sun",
    "sinkhole": "originofspawns:sinkhole_sand",
    "tomb_guard": "originofspawns:tomb_guard_gold",
    "undying": "originofspawns:undying_glow",
    "packmule": "originofspawns:packmule_pack",
    "linked": "originofspawns:linked_rope",
    "signal_fire": "originofspawns:signal_fire_pot",
    "nomad": "originofspawns:nomad_scarf",
    "waterskin": "originofspawns:waterskin_bag",
    "salt_crust": "originofspawns:salt_crust_crystals",
}


def main():
    os.makedirs(MARK_DIR, exist_ok=True)
    solar_flare_model()
    sinkhole_model()
    tomb_guard_model()
    undying_model()
    packmule_model()
    linked_model()
    signal_fire_model()
    nomad_model()
    waterskin_model()
    salt_crust_model()
    for gene, make in GENES.items():
        marks = make()
        write(gene, marks, MODELS)
        marked = [m for m in marks if not isinstance(m, dict) and m.order >= 0]
        print(gene, sum(len(m.pixels) for m in marked), "mark pixels")
    owners = {}
    for gene in GENES:
        with open(os.path.join(VISUAL_DIR, gene + ".json")) as fh:
            for p in touched(json.load(fh)):
                owners.setdefault(p, set()).add(gene)
    shared = {}
    for p, genes in owners.items():
        if len(genes) > 1:
            key = " and ".join(sorted(genes))
            shared[key] = shared.get(key, 0) + 1
    print("pixels that two or more husk genes share:", sum(shared.values()))
    for key, count in sorted(shared.items()):
        print(" ", key + ":", count)


if __name__ == "__main__":
    main()
