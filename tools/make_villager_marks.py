"""Make the gene visuals of the villager, from design/species/villager.md.

Usage: python3 tools/make_villager_marks.py (from the root of the repository)

The villager textures are 64x64, and they use the villager region map
(make_villager_region_map.py gives the parts). A villager has 3 layers: the
skin, the type of its biome, and the profession. The marks go over the skin
and the type, and under the profession. So each mark takes the noise of the
mean of the 7 types over the skin. The zombie villager shows the same marks
on its own texture, with the same layout. Most marks have an alpha under 255,
so that the green of the zombie villager shows through.

The professions cover the top of the head (the hats), much of the jacket
(the aprons and the robes), and some of the crossed arms. The face under the
hat, the arms, and the legs under the jacket stay open on most professions.
Thus, each gene keeps to a zone that shows on most professions:
- The face. Its front is 8 columns and 10 rows, with the brow in row 5 and
  the eyes in row 6. The nose covers columns 3 and 4 of rows 7 to 9. On a
  side of the head, the script counts the columns from the front (0) to the
  back (7). The hats cover rows 0 to 5.
  - Cure Lore has row 3 round the head. Smokehouse has rows 4 and 5 over the
    middle of the brow, and the forehead over it. Archivist has the outer
    ends of the brow, which droop down to row 6 on the temples. Haggler has
    row 4 over the right eye.
  - Bookworm has the rims round the eyes and the arms of the spectacles on
    the temples, row 6. Strange Tales has the eyes. Second Chance has the
    skin under and beside the eyes.
  - Bulk Buyer has the cheeks, rows 7 and 8 at the sides of the nose, and
    the front of the side faces. Hard Knocks has a scar on the side of the
    head, columns 2 to 5, and one end on the front.
  - Hide Away makes the whole face pale (order -1).
- The hands. The villager crosses its arms, and the bar between the arms is
  its hands: the middle of the bar (columns 1 to 6) shows the hands, and the
  low rows of the arms show the wrists.
  Green Thumb has the top and the front of the hands. Seed Saver has the
  bottom of the hands and the low row of the front. Tempered Steel has the
  backs of the hands, the top. Map Reader has the finger tips, the ends of
  the front. Supple Leather colors the whole hands (order -1).
  The zombie villager has no bar: its hands are rows 10 and 11 of its arms,
  and the bottom. Each hand gene also marks these rows.
- The arms, 4x8x4, rows 0 to 7. Herd Keeper has tufts on rows 0 to 4. Forge
  Arm darkens rows 3 to 7 (order -1). Bell Ringer has row 5 and parts of
  rows 4 and 6. Star Chart has the cuff, rows 6 and 7, and the ends of the
  bar. Fine Fletching has feathers on rows 5 to 7 and on the ends of the bar.
- The robe is the jacket, 8x20x6. Its rows count from the shoulders. The
  crossed arms hide rows 2 to 8 of its front.
  - The chest. Mail Shirt has rows 0 to 8 of the sides and the back, and
    the shoulders. Herb Healer has a sash from the left shoulder down across
    the front and the back to the right hip. Lucky Find has a patch on the
    left side of the chest.
  - The belt, rows 9 and 10. Golem Caller has the belt round the robe. Peddler
    has a bag under the belt on the right side, and Trap Maker a coil of rope
    under the belt on the left side.
  - The hem. Market Day has patches on rows 12 to 16. Full Harvest has bits
    of straw on rows 14 to 19. Door Bar has rows 17 to 19.
- The legs. The jacket hides rows 0 to 7, so Quick Feet has rows 8 to 11 and
  the bottom.
This script needs Pillow.
"""
from PIL import Image

import make_gene_marks
from bred_marks import Box, Mark, blob, noise100, put, ragged, scatter, soft, vary, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/villager.png"
TYPES = ("plains", "desert", "jungle", "savanna", "snow", "swamp", "taiga")
ROOT = "assets/minecraft/textures/entity/villager/"

HEAD = Box(0, 0, 8, 10, 8)
NOSE = Box(24, 0, 2, 4, 2)
JACKET = Box(0, 38, 8, 20, 6)
ARM = Box(44, 22, 4, 8, 4)
# The arm of the zombie villager: the same place, 12 rows long.
ZARM = Box(44, 22, 4, 12, 4)
BAR = Box(40, 38, 8, 4, 4)
LEG = Box(0, 22, 4, 12, 4)
BODY = Box(16, 20, 8, 12, 6)
HAT = Box(32, 0, 8, 10, 8)
SIDES = ("right", "front", "left", "back")

SOOT = "#2E2622"
PALE = "#F0E4D0"
SKIN = "#B98A6E"
RED = "#C8584A"
GOLD = "#E8B830"
IRON = "#8C9096"
STONE = "#7E7C78"
STRAW = "#E4C860"
GREEN = "#4E9A3A"
EARTH = "#3E2C1E"
INK = "#1E2236"
LEATHER = "#7A4A28"
BRONZE = "#B07838"
NAVY = "#24305A"
WOOL = "#F2EEE6"


def textures():
    """Return the keys of the 7 textures of the skin with each type over it.

    The textures go into the cache of make_gene_marks, so that write_species
    reads them as vanilla textures.
    """
    keys = []
    for name in TYPES:
        key = "villager+" + name
        if key not in make_gene_marks._VANILLA:
            im = vanilla(ROOT + "villager.png").copy()
            typ = vanilla(ROOT + "type/" + name + ".png")
            if typ.height > typ.width:
                # An animated texture: the first frame.
                typ = typ.crop((0, 0, typ.width, typ.width))
            im.alpha_composite(typ)
            make_gene_marks._VANILLA[key] = im
        keys.append(key)
    return keys


def face(c, r):
    """The pixel of the face, and over the brow the pixel of the hat over it.

    The turbans and the hoods of some types are on the hat. A mark on the
    brow also goes on the hat, so that it shows over them.
    """
    return [HEAD.at("front", c, r)] + ([HAT.at("front", c, r)] if r <= 5 else [])


def temple(c, r):
    """The pixel at column c (from the front) and row r on both sides of the head, and on the hat."""
    return HEAD.side(c, r) + (HAT.side(c, r) if r <= 5 else [])


def around_head(r, cols=range(8)):
    cells = []
    for c in cols:
        cells += face(c, r) + [HEAD.at("back", c, r)] + temple(c, r)
    return cells


def under(face_, c, r, width):
    """The pixel of the body or of the legs under the jacket.

    Some types have a short robe, and the jacket is open there. Rows 0 to 11
    of the jacket are over the body, and rows 12 to 19 over rows 0 to 7 of
    the legs. Both legs use the same pixels.
    """
    if r < 12:
        return [BODY.at(face_, c, r)]
    if face_ in ("front", "back"):
        return [LEG.at(face_, c if c < 4 else 7 - c, r - 12)]
    return [LEG.at(face_, min(3, c * 4 // width), r - 12)]


def jacket_front(c, r):
    return [JACKET.at("front", c, r)] + under("front", c, r, 8)


def jacket_side(c, r):
    """Both sides of the jacket, c from the front (0) to the back (5), and the pixels under them."""
    return JACKET.side(c, r) + (BODY.side(c, r) if r < 12 else LEG.side(min(3, c * 4 // 6), r - 12))


def jacket_back(c, r):
    return [JACKET.at("back", c, r)] + under("back", c, r, 8)


def around_jacket(r):
    cells = []
    for c in range(8):
        cells += jacket_front(c, r) + jacket_back(c, r)
    for c in range(6):
        cells += jacket_side(c, r)
    return cells


def arm(rows, faces=SIDES):
    return ARM.cells(faces, rows=rows)


def zombie_hands(faces=SIDES, rows=(10, 11)):
    """The hands of the zombie villager: rows 10 and 11 of its arms."""
    return ZARM.cells(faces, rows=rows)


def bar(face, cols, rows):
    return BAR.cells(face, cols=cols, rows=rows)


# The Tiller genes.

def green_thumb():
    # Green stains on the hands: smears of leaf green over the hands, darker
    # where the green has soaked in. The green runs up the wrists and the
    # low sleeves in streaks, as of hands that dig in leaves all day.
    stain = Mark(GREEN, alpha=225)
    deep = Mark("#2A5E22", alpha=215)
    for face_ in ("top", "front", "bottom"):
        for c, r in blob(3.5, 1.5, 3.0, 2.0, 7101 + len(face_)):
            if 1 <= c <= 6 and 0 <= r <= 3:
                put(stain if noise100(c, r, 7103 + len(face_)) < 65 else deep, bar(face_, [c], [r]))
    for x, y in arm([4, 5, 6, 7]):
        r = y - 26
        n = noise100(x, y, 7104)
        if n < 20 + 18 * (r - 4):
            put(deep if n % 3 == 0 else stain, (x, y))
    for x, y in zombie_hands() + ZARM.cells("bottom"):
        if noise100(x, y, 7105) < 75:
            put(stain, (x, y))
    deep.pixels = {p: g for p, g in deep.pixels.items() if p not in stain.pixels}
    return [vary(stain, 0.3, 7107), vary(deep, 0.25, 7108)]


def full_harvest():
    # Straw bits on the hem: short, pale yellow straws caught in the hem,
    # each a stroke of 2 or 3 pixels at a slant, more of them at the bottom.
    straw = Mark(STRAW, alpha=230)
    shade = Mark("#9C8030", alpha=180)
    cells = []
    for r in range(14, 20):
        cells += around_jacket(r)
    for x, y in cells:
        n = noise100(x, y, 7201)
        r = y - 44
        if n < 6 + 2 * (r - 14):
            put(straw, (x, y))
            if noise100(x, y, 7202) < 70:
                put(straw, (x + (1 if n % 2 else -1), y - 1))
            put(shade, (x, y + 1))
    straw.pixels = {p: g for p, g in straw.pixels.items() if 44 + 14 <= p[1] < 64 and p[0] < 34}
    shade.pixels = {p: g for p, g in shade.pixels.items()
                    if p not in straw.pixels and 44 + 14 <= p[1] < 64 and p[0] < 34}
    return [vary(straw, 0.2, 7203), vary(shade, 0.2, 7204)]


def bulk_buyer():
    # Ruddy, red cheeks: a warm flush on each cheek beside the nose, fading
    # out at its edge, and on the front of each side of the head.
    flush = Mark(RED, alpha=170)
    edge = Mark(RED, alpha=90)
    for cc in (1.2, 5.8):
        for c, r in blob(cc, 7.6, 1.4, 1.0, 7301 + int(cc)):
            if 0 <= c <= 7 and 7 <= r <= 9 and not (3 <= c <= 4):
                put(flush, face(c, r))
    for c, r in blob(0.6, 7.6, 1.6, 1.1, 7303):
        if 0 <= c <= 3 and 6 <= r <= 9:
            put(flush, temple(c, r))
    edge_cells = [p for c in range(8) for r in range(6, 10) if not (3 <= c <= 4) for p in face(c, r)]
    edge_cells += [p for c in range(5) for r in range(6, 10) for p in temple(c, r)]
    ring = soft(flush, edge_cells, 90, 7304, share=75)
    ring.pixels = {p: g for p, g in ring.pixels.items() if p not in {HEAD.at("front", c, 6) for c in (1, 2, 5, 6)}}
    return [vary(flush, 0.2, 7305), ring]


def herd_keeper():
    # Tufts of wool on the sleeves: soft, white tufts of wool caught on the
    # upper sleeves, each a small ragged clump with a shade under it.
    wool = Mark(WOOL, alpha=235)
    shade = Mark("#A8A098", alpha=150)
    for face_, cx, cy, seed in (("right", 1.5, 1.5, 7401), ("front", 2.0, 3.0, 7402), ("left", 2.2, 1.2, 7403),
                                ("back", 1.4, 2.6, 7404), ("right", 2.6, 4.2, 7405), ("left", 1.0, 3.8, 7406)):
        for c, r in blob(cx, cy, 1.3, 1.0, seed, rough=0.5):
            if 0 <= c <= 3 and 0 <= r <= 5:
                put(wool, ARM.at(face_, c, r))
        for c, r in blob(cx, cy + 1.2, 1.0, 0.5, seed + 50):
            if 0 <= c <= 3 and 0 <= r <= 6:
                p = ARM.at(face_, c, r)
                if p not in wool.pixels:
                    put(shade, p)
    for c, r in blob(1.5, 1.5, 1.6, 1.4, 7407):
        if 0 <= c <= 3 and 0 <= r <= 3:
            put(wool, ARM.at("top", c, r))
    return [vary(wool, 0.18, 7408), vary(shade, 0.2, 7409)]


def seed_saver():
    # Dark earth on the hands: dark soil caked under the hands and along
    # their low edge, and crumbs and smears of it on the wrists and the low
    # sleeves, thickest at the cuff.
    earth = Mark(EARTH, alpha=230)
    crumb = Mark("#5A4430", alpha=200)
    for c, r in blob(3.5, 1.5, 3.0, 2.0, 7501):
        if 0 <= c <= 7 and 0 <= r <= 3:
            put(earth, bar("bottom", [c], [r]))
    for c in range(0, 8):
        if noise100(c, 3, 7502) < 55:
            put(earth, bar("front", [c], [3]))
        if noise100(c, 2, 7503) < 40:
            put(crumb, bar("front", [c], [2]))
    for x, y in arm([5, 6, 7]):
        r = y - 26
        n = noise100(x, y, 7504)
        if r == 7 and n < 80 or n < 22 * (r - 4):
            put(earth if r == 7 else crumb, (x, y))
    for x, y in zombie_hands(rows=(11,)) + ZARM.cells("bottom"):
        put(earth, (x, y))
    for x, y in zombie_hands(rows=(9, 10)):
        if noise100(x, y, 7505) < 45:
            put(crumb, (x, y))
    crumb.pixels = {p: g for p, g in crumb.pixels.items() if p not in earth.pixels}
    return [vary(earth, 0.25, 7506), vary(crumb, 0.2, 7507)]


def smokehouse():
    # A sooty brow: a dark smudge of soot over the middle of the brow, with
    # a thin, gray haze of soot up the forehead and on the temples.
    soot = Mark(SOOT, alpha=200)
    haze = Mark("#5A5450", alpha=120)
    for c, r in blob(3.5, 4.6, 2.6, 1.0, 7601):
        if 1 <= c <= 6 and 4 <= r <= 5:
            put(soot, face(c, r))
    for c, r in blob(3.4, 3.2, 3.0, 1.4, 7602, rough=0.5):
        if 0 <= c <= 7 and 2 <= r <= 4 and face(c, r)[0] not in soot.pixels:
            put(haze, face(c, r))
    for c, r in blob(0.4, 4.4, 1.4, 1.2, 7603):
        if 0 <= c <= 2 and 3 <= r <= 5:
            put(haze, temple(c, r))
    # A smudge of soot on the nose and on one cheek, under the hats.
    put(soot, NOSE.cells("front", rows=(2, 3)))
    for c, r in ((6, 8), (7, 8), (6, 9)):
        put(haze, face(c, r))
    for c, r in ((0, 8), (1, 8), (0, 9), (1, 7)):
        put(haze, [HEAD.side(c, r)[1]])
    return [vary(soot, 0.3, 7604), vary(haze, 0.3, 7605)]


# The Smith genes.

def forge_arm():
    # Thick, sooty forearms: the lower arms are dark with soot, darkest at
    # the cuff, and a lit ridge of muscle runs down the outer side, so that
    # the arm looks thick.
    soot = Mark(SOOT, alpha=150, order=-1)
    deep = Mark(SOOT, alpha=200, order=-1)
    lit = Mark("#C8A890", alpha=120)
    for x, y in arm([3, 4, 5, 6, 7]):
        r = y - 26
        n = noise100(x, y, 7701)
        if r >= 6 or n < 25 + 15 * (r - 3):
            put(deep if r >= 6 and n < 70 else soot, (x, y))
    for face_ in ("right", "left"):
        for r in (1, 2, 3):
            put(lit, ARM.at(face_, 1 if r < 3 else 2, r))
    for x, y in zombie_hands(rows=(8, 9)) + ZARM.cells(SIDES, rows=(10, 11)):
        if noise100(x, y, 7702) < 60:
            put(soot, (x, y))
    return [vary(soot, 0.2, 7703), vary(deep, 0.2, 7704), lit]


def golem_caller():
    # An iron-gray belt: a belt of dull iron round the robe, rows 9 and 10.
    # It sags a row in front, its edges are uneven, and a lit buckle sits in
    # front. Bright and dark pixels give it the look of worn metal.
    iron = Mark(IRON, alpha=235)
    dark = Mark("#4C5056", alpha=220)
    lit = Mark("#D4D8DC", alpha=230)
    for x, y in around_jacket(10):
        put(iron, (x, y))
    for x, y in around_jacket(9):
        if noise100(x, y, 7800) < 70:
            put(iron, (x, y))
    for c in range(2, 6):
        put(iron, jacket_front(c, 11))
    for x, y in around_jacket(11):
        if (x, y) not in iron.pixels and noise100(x, y, 7801) < 55:
            put(dark, (x, y))
    for x, y in list(iron.pixels):
        n = noise100(x, y, 7802)
        if n < 18:
            put(dark, (x, y))
        elif n > 90:
            put(lit, (x, y))
    for c, r in ((3, 9), (4, 9), (3, 10), (4, 11)):
        put(lit, jacket_front(c, r))
    for c, r in ((3, 10), (4, 10)):
        put(dark, jacket_front(c, r))
    iron.pixels = {p: g for p, g in iron.pixels.items() if p not in dark.pixels and p not in lit.pixels}
    return [vary(iron, 0.2, 7803), dark, lit]


def tempered_steel():
    # Pale burn scars on the backs of the hands: shiny, pale, uneven scars
    # on the tops of the hands, and splashes of scar up the outer side of
    # each wrist, each with a dark, red rim.
    scar = Mark("#ECCCB8", alpha=235)
    rim = Mark("#7A3E30", alpha=190)
    for c, r in blob(2.0, 1.5, 1.4, 1.2, 7903) + blob(5.5, 1.0, 1.3, 1.0, 7904):
        if 1 <= c <= 6 and 0 <= r <= 3:
            put(scar, bar("top", [c], [r]))
    for face_ in ("right", "left"):
        for c, r in blob(1.6, 5.4, 1.4, 1.8, 7905 + len(face_)):
            if 0 <= c <= 3 and 3 <= r <= 7:
                put(scar, ARM.at(face_, c, r))
    cells = BAR.cells("top", cols=range(8)) + arm([2, 3, 4, 5, 6, 7], ("right", "left"))
    ring = soft(scar, cells, 190, 7906, share=55)
    ring.tint = rim.tint
    for x, y in zombie_hands(("back", "right", "left"), rows=(9, 10)):
        if noise100(x, y, 7901) < 55:
            put(scar, (x, y))
    return [vary(scar, 0.15, 7902), ring]


def door_bar():
    # A stone-gray hem: the lowest rows of the robe are stone gray, mottled
    # light and dark, and the top edge of the gray is ragged.
    stone = Mark(STONE, alpha=230)
    dark = Mark("#4E4C4A", alpha=200)
    lit = Mark("#B4B0AA", alpha=200)
    for r in (17, 18, 19):
        for x, y in around_jacket(r):
            put(stone, (x, y))
    for x, y in around_jacket(16):
        if noise100(x, y, 8001) < 45:
            put(stone, (x, y))
    for x, y in list(stone.pixels):
        n = noise100(x, y, 8002)
        if n < 20:
            put(dark, (x, y))
        elif n > 84:
            put(lit, (x, y))
    stone.pixels = {p: g for p, g in stone.pixels.items() if p not in dark.pixels and p not in lit.pixels}
    return [vary(stone, 0.25, 8003), vary(dark, 0.2, 8004), lit]


def mail_shirt():
    # Gray rings of chain on the chest: a short shirt of mail over the upper
    # robe. The mail is dull gray. Lit specks of rings sit in offset rows,
    # some rings are missing, dark gaps show here and there, and the low
    # edge of the mail is ragged.
    mail = Mark(IRON, alpha=225)
    ring = Mark("#C8CCD0", alpha=230)
    gap = Mark("#3E4246", alpha=220)
    cells = []
    for r in range(0, 9):
        for c in range(6):
            cells += [(p, c, r) for p in jacket_side(c, r)]
        for c in range(8):
            cells += [(p, c, r) for p in jacket_back(c, r)]
            if r <= 1:
                cells += [(p, c, r) for p in jacket_front(c, r)]
    for c in range(8):
        for r in range(6):
            cells.append((JACKET.at("top", c, r), c, r))
    for p, c, r in cells:
        if r >= 7 and noise100(p[0], p[1], 8101) < 30 * (r - 6):
            continue
        n = noise100(p[0], p[1], 8102)
        if (c + 2 * r) % 3 == 0 and n < 75:
            put(ring, p)
        elif n < 16:
            put(gap, p)
        else:
            put(mail, p)
    return [vary(mail, 0.2, 8103), vary(ring, 0.15, 8104), gap]


def bell_ringer():
    # Bronze bands round the wrists: a band of bronze round each arm above
    # the cuff, row 5, with parts of rows 4 and 6. The bronze is lit on its
    # top edge and dark on its low edge, as metal that is worn.
    bronze = Mark(BRONZE, alpha=235)
    lit = Mark("#F0C878", alpha=230)
    dark = Mark("#5C3A1A", alpha=210)
    for face_ in SIDES:
        for c in range(4):
            r = 5 - (1 if noise100(c, len(face_), 8200) < 35 else 0)
            put(bronze, ARM.at(face_, c, r))
            if noise100(c, len(face_), 8201) < 45:
                put(lit, ARM.at(face_, c, r - 1))
    for x, y in arm([6]):
        if noise100(x, y, 8202) < 55:
            put(dark, (x, y))
    for x, y in list(bronze.pixels):
        if noise100(x, y, 8203) > 80:
            put(lit, (x, y))
    bronze.pixels = {p: g for p, g in bronze.pixels.items() if p not in lit.pixels}
    return [vary(bronze, 0.2, 8204), lit, dark]


# The Scholar genes.

def bookworm():
    # Thin, dark rings round the eyes, as of spectacles: a thin, dark rim
    # round each eye, a bridge over the nose, and an arm of the spectacles
    # back along each temple to the ear. The rim is not even: its top is
    # darker than its sides, and a glint of glass shows on it.
    rim = Mark("#221C18", alpha=230)
    thin = Mark("#221C18", alpha=160)
    glint = Mark("#E8F0F4", alpha=200)
    for c0 in (0, 4):
        for c in range(c0, c0 + 4):
            put(rim, face(c, 5))
            if noise100(c, 7, 8301) < 75:
                put(thin, face(c, 7))
        put(thin, face(c0, 6) if c0 == 0 else face(7, 6))
    put(rim, face(3, 6) + face(4, 6))
    put(glint, HEAD.at("front", 2, 5))
    for c in range(0, 6):
        put(rim if c < 4 else thin, HEAD.side(c, 6))
    put(thin, HEAD.side(0, 5) + HEAD.side(5, 7))
    thin.pixels = {p: g for p, g in thin.pixels.items() if p not in rim.pixels}
    rim.pixels = {p: g for p, g in rim.pixels.items() if p not in glint.pixels}
    return [vary(rim, 0.2, 8302), thin, glint]


def map_reader():
    # Ink stains on the fingers: blue-black ink on the finger tips at the
    # ends of the hands, blots on the hands, and smears of ink up the
    # wrists, where a sleeve dragged over a wet map.
    ink = Mark(INK, alpha=230)
    spot = Mark("#3A4270", alpha=200)
    for c, r in ((0, 1), (1, 1), (1, 2), (2, 2), (6, 0), (6, 1), (7, 1), (5, 1), (0, 2), (7, 2)):
        put(ink, bar("front", [c], [r]))
    for c, r in ((2, 0), (5, 3), (4, 2), (3, 1)):
        put(spot, bar("front", [c], [r]))
    for c, r in ((1, 3), (6, 2), (0, 2), (7, 3)):
        put(ink, bar("top", [c], [r]))
    for face_ in ("right", "left"):
        for c, r in ((0, 7), (1, 7), (0, 6), (1, 5), (0, 4), (2, 7)):
            put(ink, ARM.at(face_, c, r))
        put(spot, [ARM.at(face_, 1, 6), ARM.at(face_, 2, 6), ARM.at(face_, 0, 3)])
    for c, r in ((1, 7), (2, 6), (2, 7)):
        put(ink, ARM.at("front", c, r))
    for x, y in zombie_hands(("front", "right", "left"), rows=(10, 11)):
        if noise100(x, y, 8401) < 60:
            put(ink, (x, y))
    spot.pixels = {p: g for p, g in spot.pixels.items() if p not in ink.pixels}
    return [vary(ink, 0.2, 8402), spot]


def herb_healer():
    # A white sash across the chest: a band of white cloth from the left
    # shoulder down to the right hip. Its folds make it light and dark, and
    # it wraps over the side and the back.
    sash = Mark("#F2F0EA", alpha=230)
    fold = Mark("#A8A49C", alpha=190)
    for r in range(0, 12):
        c = 7 - round(r * 7 / 11)
        for dc in (0, 1):
            if 0 <= c + dc <= 7:
                put(sash, jacket_front(c + dc, r))
        if 0 <= c - 1 <= 7 and noise100(c, r, 8501) < 50:
            put(fold, jacket_front(c - 1, r))
        cb = round(r * 7 / 11)
        for dc in (0, 1):
            if 0 <= cb + dc <= 7:
                put(sash, jacket_back(cb + dc, r))
    # Over the left shoulder, and round the right hip on the side.
    for c in range(6):
        put(sash, JACKET.at("top", 7, c) if c < 6 else [])
        put(sash, JACKET.at("top", 6, c))
    for c, r in ((0, 10), (1, 10), (2, 11), (3, 11), (4, 11), (5, 10), (0, 11)):
        put(sash, jacket_side(c, r)[0::2])
    for c, r in ((0, 0), (1, 0), (2, 1), (3, 1), (4, 0), (5, 0)):
        put(sash, jacket_side(c, r)[1::2])
    for x, y in list(sash.pixels):
        if noise100(x, y, 8502) < 22:
            put(fold, (x, y))
    sash.pixels = {p: g for p, g in sash.pixels.items() if p not in fold.pixels}
    return [vary(sash, 0.12, 8503), vary(fold, 0.2, 8504)]


def cure_lore():
    # A gold band on the brow: a thin circlet of gold round the head, row 3.
    # In front it dips to a point over the nose, its gold is lit and dark in
    # turn as worked metal, and a shade lies under it.
    gold = Mark(GOLD, alpha=240)
    lit = Mark("#FFF0A0", alpha=235)
    dark = Mark("#8A5A10", alpha=220)
    for c in range(8):
        for where in ("front", "back"):
            r = 3 if where == "front" or noise100(c, 1, 8600) < 60 else 2
            put(gold, [HEAD.at(where, c, r), HAT.at(where, c, r)])
        r = 3 if noise100(c, 2, 8600) < 65 else (2 if c > 3 else 4)
        put(gold, temple(c, r))
    put(gold, face(3, 4) + face(4, 4))
    put(lit, face(3, 3) + face(4, 4))
    for x, y in list(gold.pixels):
        n = noise100(x, y, 8601)
        if n > 82:
            put(lit, (x, y))
        elif n < 14:
            put(dark, (x, y))
    for x, y in around_head(4):
        if (x, y) not in gold.pixels and noise100(x, y, 8602) < 40:
            put(dark, (x, y))
    gold.pixels = {p: g for p, g in gold.pixels.items() if p not in lit.pixels and p not in dark.pixels}
    return [vary(gold, 0.15, 8603), lit, dark]


def archivist():
    # A long, pale brow: long, pale eyebrows. They cover the outer ends of
    # the brow, and droop down past the eyes onto the temples.
    brow = Mark(PALE, alpha=235)
    fringe = Mark(PALE, alpha=130)
    for c in (0, 1, 6, 7):
        put(brow, face(c, 5))
    put(fringe, face(2, 5) + face(5, 5))
    for c in (0, 7):
        put(brow, face(c, 6))
    for c, r in ((0, 5), (1, 5), (0, 6), (1, 6), (2, 6), (0, 7)):
        put(brow, temple(c, r))
    for c, r in ((2, 5), (3, 6), (1, 7)):
        put(fringe, temple(c, r))
    return [vary(brow, 0.15, 8701), fringe]


def star_chart():
    # Dark blue cuffs with pale dots: the cuffs of the sleeves, rows 6 and 7
    # and the ends of the bar, are dark blue with a ragged top edge, and pale
    # stars dot them.
    navy = Mark(NAVY, alpha=230)
    star = Mark("#E8ECF8", alpha=235)
    for x, y in arm([6, 7]):
        put(navy, (x, y))
    for x, y in arm([5]):
        if noise100(x, y, 8801) < 35:
            put(navy, (x, y))
    for face_ in ("front", "top", "bottom", "back"):
        put(navy, bar(face_, [0, 7], range(4)))
    put(navy, BAR.cells(("right", "left")))
    for x, y in list(navy.pixels):
        if noise100(x, y, 8802) < 16:
            put(star, (x, y))
    for x, y in zombie_hands(rows=(8, 9)):
        put(navy, (x, y))
        if noise100(x, y, 8803) < 16:
            put(star, (x, y))
    navy.pixels = {p: g for p, g in navy.pixels.items() if p not in star.pixels}
    return [vary(navy, 0.2, 8804), star]


# The Crafter genes.

def fine_fletching():
    # Small feathers stuck to the cuffs: small, pale feathers with dark
    # tips, caught on the cuffs at a slant. Each feather is 2 or 3 pixels.
    vane = Mark("#ECE4D4", alpha=235)
    tip = Mark("#3A3028", alpha=215)
    for face_, c, r in (("right", 1, 6), ("front", 2, 5), ("left", 2, 6), ("back", 1, 5), ("right", 3, 5)):
        put(vane, [ARM.at(face_, c, r), ARM.at(face_, c, r + 1)])
        put(tip, ARM.at(face_, max(0, c - 1), r))
    for face_, c, r in (("front", 0, 1), ("front", 7, 2), ("top", 7, 1), ("top", 0, 3)):
        put(vane, bar(face_, [c], [r]))
        put(tip, bar(face_, [c], [r - 1 if r else r + 1]))
    for x, y in zombie_hands(("right", "left", "front"), rows=(9,)):
        if noise100(x, y, 8901) < 50:
            put(vane, (x, y))
    tip.pixels = {p: g for p, g in tip.pixels.items() if p not in vane.pixels}
    return [vary(vane, 0.12, 8902), tip]


def supple_leather():
    # Brown, stained hands: the hands and the wrists are a deep, leather
    # brown, darker at the finger tips and in the creases. The brown fades
    # out up the sleeve.
    brown = Mark(LEATHER, alpha=210, order=-1)
    fade = Mark(LEATHER, alpha=120, order=-1)
    dark = Mark("#3E2210", alpha=180)
    for face_ in ("top", "front", "bottom", "back"):
        put(brown, bar(face_, range(0, 8), range(4)))
    for x, y in arm([6, 7]):
        put(brown, (x, y))
    for x, y in arm([5]):
        if noise100(x, y, 9003) < 70:
            put(fade, (x, y))
    for x, y in zombie_hands() + ZARM.cells("bottom"):
        put(brown, (x, y))
    knuckle = Mark("#B07A50", alpha=200)
    for x, y in list(brown.pixels):
        n = noise100(x, y, 9001)
        if n < 30:
            put(dark, (x, y))
        elif n > 84:
            put(knuckle, (x, y))
    return [vary(brown, 0.3, 9002), fade, dark, knuckle]


def haggler():
    # A raised, dark brow: the brow over the right eye is raised two rows,
    # thick and dark, and arched at its outer end, and a crease shows over
    # it. The left brow stays low and goes darker. The raised brow runs
    # back onto the temple.
    brow = Mark("#2A1C16", alpha=235)
    low = Mark("#2A1C16", alpha=190)
    crease = Mark("#6A4434", alpha=160)
    for c, r in ((4, 4), (5, 3), (6, 3), (7, 4), (5, 4), (6, 4), (7, 3)):
        put(brow, face(c, r))
    for c in (0, 1, 2, 3):
        put(low, face(c, 5))
    for c, r in ((0, 3), (0, 4), (1, 3)):
        put(brow, [HEAD.side(c, r)[1], HAT.side(c, r)[1]])
    for c, r in ((5, 2), (6, 1), (7, 2)):
        put(crease, face(c, r))
    # A dark crease from the corner of the raised brow down the temple.
    for c, r in ((1, 5), (1, 6), (2, 6), (2, 7)):
        put(crease, [HEAD.side(c, r)[1]])
    return [vary(brow, 0.15, 9101), low, crease]


def market_day():
    # A bright, patched hem: bright patches of cloth, red, yellow, and blue,
    # sewn on the low robe. Each patch is a ragged blob, with a dark stitch
    # here and there on its edge.
    marks = [Mark("#C83C30", alpha=230), Mark("#E8C040", alpha=230), Mark("#3C6CC0", alpha=230)]
    stitch = Mark("#2E2420", alpha=200)
    patches = [("front", 1.5, 14.0, 0), ("front", 6.0, 13.0, 1), ("side", 2.5, 14.5, 2),
               ("back", 2.0, 13.5, 1), ("back", 6.0, 15.0, 0), ("side_l", 2.0, 13.0, 0)]
    for n, (where, cc, cr, k) in enumerate(patches):
        for c, r in blob(cc, cr, 1.5, 1.4, 9201 + n, rough=0.3):
            if not 12 <= r <= 16:
                continue
            if where == "front" and 0 <= c <= 7:
                cells = jacket_front(c, r)
            elif where == "back" and 0 <= c <= 7:
                cells = jacket_back(c, r)
            elif where in ("side", "side_l") and 0 <= c <= 5:
                cells = jacket_side(c, r)[0::2] if where == "side" else jacket_side(c, r)[1::2]
            else:
                continue
            put(marks[k], cells)
    for m in marks:
        for x, y in list(m.pixels):
            if noise100(x, y, 9210) < 14:
                put(stitch, (x, y))
        m.pixels = {p: g for p, g in m.pixels.items() if p not in stitch.pixels}
    return [vary(m, 0.15, 9211 + i) for i, m in enumerate(marks)] + [stitch]


def peddler():
    # A pale cloth bag at the belt: a round bag of pale cloth hangs under
    # the belt on the right side. A dark tie closes its neck, and a shade
    # lies under it.
    bag = Mark("#E4D8BC", alpha=235)
    shade = Mark("#8C7C60", alpha=200)
    tie = Mark("#4A3828", alpha=220)
    right = lambda c, r: jacket_side(c, r)[0::2]
    for c, r in blob(2.4, 13.2, 1.8, 1.8, 9301):
        if 0 <= c <= 5 and 11 <= r <= 15:
            put(bag, right(c, r))
    for c in (1, 2, 3):
        put(tie, right(c, 11))
    for c, r in blob(2.4, 15.6, 1.6, 0.6, 9302):
        if 0 <= c <= 5 and 14 <= r <= 16:
            for p in right(c, r):
                if p not in bag.pixels:
                    put(shade, p)
    for c, r in ((1, 14), (3, 15), (4, 13)):
        put(shade, right(c, r))
    bag.pixels = {p: g for p, g in bag.pixels.items() if p not in shade.pixels and p not in tie.pixels}
    put(bag, jacket_front(7, 12) + jacket_front(7, 13))
    return [vary(bag, 0.12, 9303), shade, tie]


def trap_maker():
    # A coil of pale rope at the belt: a coil of pale rope hangs under the
    # belt on the left side. Its loops are pale with dark gaps between them.
    rope = Mark("#D8C49A", alpha=235)
    gap = Mark("#4A3A26", alpha=215)
    left = lambda c, r: jacket_side(c, r)[1::2]
    for c, r in blob(2.5, 13.8, 2.6, 2.8, 9401, rough=0.2):
        if not (0 <= c <= 5 and 11 <= r <= 17):
            continue
        d = ((c - 2.5) ** 2 + (r - 13.8) ** 2) ** 0.5
        put(rope if int(d * 1.6 + noise100(c, r, 9402) / 60) % 2 == 0 else gap, left(c, r))
    put(rope, jacket_front(0, 12))
    return [vary(rope, 0.15, 9403), gap]


# The Wanderer genes.

def quick_feet():
    # Dusty legs: pale dust on the legs under the robe, thick at the feet
    # and thinner up the shins, in uneven specks.
    dust = Mark("#DCCCAC", alpha=230)
    thin = Mark("#DCCCAC", alpha=150)
    for x, y in LEG.cells(SIDES, rows=(8, 9, 10, 11)):
        r = y - 26
        n = noise100(x, y, 9501)
        if r == 11 or n < 35 + 15 * (r - 8):
            put(dust, (x, y))
        elif n < 75:
            put(thin, (x, y))
    put(dust, LEG.cells("bottom"))
    return [vary(dust, 0.3, 9502), thin]


def hide_away():
    # A pale, worried face: the face and the cheeks of the head go pale, and
    # two faint lines of worry cross the forehead.
    pale = Mark("#E8D0BC", alpha=150, order=-1)
    fade = Mark("#E8D0BC", alpha=80, order=-1)
    line = Mark("#7A5444", alpha=150)
    # The pale is strong in the middle of the face, and it fades out at the
    # edges of the face and back along the temples, so that it has no hard
    # edge.
    for c in range(8):
        for r in range(1, 10):
            if (c, r) in ((1, 6), (2, 6), (5, 6), (6, 6)):
                continue
            edge = c in (0, 7) or r in (1, 2)
            put(fade if edge and noise100(c, r, 9602) < 80 else pale, [HEAD.at("front", c, r)])
    for c in range(4):
        for r in range(4, 10):
            if c < 2 or noise100(c, r, 9603) < 50:
                put(fade, HEAD.side(c, r))
    put(pale, NOSE.cells())
    for c, r in ((1, 3), (2, 3), (3, 2), (4, 2), (5, 3), (6, 3), (2, 4), (5, 4)):
        put(line, face(c, r))
    return [vary(pale, 0.1, 9601), fade, line]


def lucky_find():
    # A green patch on the chest: a ragged patch of green cloth on the left
    # side of the chest, with dark stitches round its edge.
    patch = Mark("#78C050", alpha=235)
    stitch = Mark("#22301E", alpha=210)
    left = lambda c, r: jacket_side(c, r)[1::2]
    cells = blob(2.5, 3.5, 2.4, 2.8, 9701)
    for c, r in cells:
        if 0 <= c <= 5 and 0 <= r <= 7:
            put(patch, left(c, r))
    for c, r in blob(6.0, 2.5, 1.6, 2.0, 9706):
        if 4 <= c <= 7 and 0 <= r <= 5:
            put(patch, JACKET.at("top", c, r))
    for c, r in blob(6.5, 1.0, 1.2, 1.0, 9702):
        if 5 <= c <= 7 and 0 <= r <= 2:
            put(patch, jacket_front(c, r))
    for x, y in list(patch.pixels):
        if noise100(x, y, 9703) < 15:
            put(stitch, (x, y))
    edge = [p for c in range(6) for r in range(0, 8) for p in left(c, r)]
    ring = soft(patch, edge, 210, 9704, share=45)
    ring.tint = stitch.tint
    patch.pixels = {p: g for p, g in patch.pixels.items() if p not in stitch.pixels}
    return [vary(patch, 0.2, 9705), stitch, ring]


def strange_tales():
    # Wide, bright eyes: the whites of the eyes grow a row up and down, the
    # eyes catch a bright light, and the brow over them lifts and pales.
    white = Mark("#F4F4EC", alpha=240)
    glint = Mark("#FFFFFF", alpha=255)
    lift = Mark("#D8B49C", alpha=170)
    for c in (1, 2, 5, 6):
        put(white, face(c, 7))
        put(white, face(c, 5))
    put(glint, face(1, 6) + face(6, 6))
    for c in (1, 2, 5, 6):
        put(lift, face(c, 4))
    for c in (0, 1):
        put(white, temple(c, 6))
    return [white, glint, vary(lift, 0.2, 9801)]


def hard_knocks():
    # An old scar on the cheek: a pale, raised scar runs at a slant down the
    # side of the face, from the temple to the jaw, with a dark seam under
    # it, and a short cross scar. Its low end reaches round onto the front
    # of the cheek.
    scar = Mark("#ECC8B0", alpha=240)
    seam = Mark("#5A3028", alpha=210)
    path = ((6, 3), (5, 4), (5, 5), (4, 5), (4, 6), (3, 6), (3, 7), (2, 7), (2, 8), (1, 8), (1, 9), (0, 9))
    for side in (0, 1):
        for c, r in (path if side == 0 else path[3:10]):
            put(scar, [HEAD.side(c, r)[side]])
            if r < 9:
                put(seam, [HEAD.side(c + 1, r + 1)[side]] if c < 7 else [])
        for c, r in ((4, 7), (3, 5)):
            put(scar, [HEAD.side(c, r)[side]])
    put(scar, face(0, 8) + face(0, 9) + face(1, 9))
    put(seam, face(1, 8))
    seam.pixels = {p: g for p, g in seam.pixels.items() if p not in scar.pixels}
    return [vary(scar, 0.12, 9901), seam]


def second_chance():
    # Pale, healed skin round the eyes: smooth, pale skin under and beside
    # each eye, as of skin that has healed. It fades out at its edge.
    pale = Mark("#F0D4C0", alpha=210)
    edge = Mark("#F0D4C0", alpha=110)
    for cc in (1.5, 5.5):
        for c, r in blob(cc, 7.0, 1.6, 0.9, 9951 + int(cc)):
            if 0 <= c <= 7 and 7 <= r <= 8 and not (3 <= c <= 4):
                put(pale, face(c, r))
    for c, r in ((0, 6), (7, 6)):
        put(pale, face(c, r))
    for c, r in blob(0.8, 6.6, 1.4, 1.2, 9953):
        if 0 <= c <= 3 and 5 <= r <= 8:
            put(pale, temple(c, r))
    cells = [p for c in range(8) for r in range(5, 10) for p in face(c, r)]
    cells += [p for c in range(5) for r in range(4, 10) for p in temple(c, r)]
    ring = soft(pale, cells, 110, 9954, share=70)
    ring.pixels = {p: g for p, g in ring.pixels.items() if p not in {HEAD.at("front", c, 6) for c in (1, 2, 5, 6)}}
    return [vary(pale, 0.15, 9955), ring]


GENES = {
    "green_thumb": green_thumb, "full_harvest": full_harvest, "bulk_buyer": bulk_buyer,
    "herd_keeper": herd_keeper, "seed_saver": seed_saver, "smokehouse": smokehouse,
    "forge_arm": forge_arm, "golem_caller": golem_caller, "tempered_steel": tempered_steel,
    "door_bar": door_bar, "mail_shirt": mail_shirt, "bell_ringer": bell_ringer,
    "bookworm": bookworm, "map_reader": map_reader, "herb_healer": herb_healer,
    "cure_lore": cure_lore, "archivist": archivist, "star_chart": star_chart,
    "fine_fletching": fine_fletching, "supple_leather": supple_leather, "haggler": haggler,
    "market_day": market_day, "peddler": peddler, "trap_maker": trap_maker,
    "quick_feet": quick_feet, "hide_away": hide_away, "lucky_find": lucky_find,
    "strange_tales": strange_tales, "hard_knocks": hard_knocks, "second_chance": second_chance,
}

# These tints are lighter or darker than the textures, and they must stay so,
# so that the mark reads by value.
KEEP = ("#78C050", "#B07A50", "#C8CCD0", PALE, WOOL, GOLD, "#F2F0EA", "#E4D8BC", "#F4F4EC", "#FFFFFF", "#E8ECF8", "#ECE4D4", "#B8BCC0",
        "#F0C878", "#FFF0A0", "#D4D8DC", "#E8C8B4", "#E4C0A8", "#F0D4C0", "#E8D0BC", "#D8C49A", STRAW,
        "#C8B898", "#B4B0AA", SOOT, INK, EARTH, NAVY, "#2A2420", "#2A1C16", "#3E4246", "#22301E")


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, textures(), "villager genes", depth=0.5, keep=KEEP)
