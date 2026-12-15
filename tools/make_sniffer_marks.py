"""Make the gene visuals of the sniffer, from design/species/sniffer.md.

Usage: python3 tools/make_sniffer_marks.py (from the root of the repository)

The sniffer texture is 192x192, and it uses the sniffer region map. The
snifflet has its own model and shows no marks. The parts
(make_sniffer_region_map.py gives the uv of each part):
- the body: the green moss coat on the back and the high part of the sides,
  and the red fur under it, which shows only in its low rows. On a side of
  each, the script counts the columns from the chest (0) to the rump (39),
  and the rows from the back (0) to the low fringe (23 on the moss coat, 28
  on the red fur). The bottom face of the red fur is the belly.
- the head. On a side of the head, the script counts the columns from the
  front. The closed eye is in columns 2 to 4 of row 5. The top of the head
  is the brow.
- the nose, a flat plate on the front of the head, with the nostrils on its
  top: row 8 of its top is at the tip.
- the ears, 19 rows long, that hang down at the sides of the head.
- the six legs. Each leg has its own pixels: 10 rows, with the foot in rows
  8 and 9. The front legs are the first leg of each side.
Each gene keeps to its own zone, so that the marks stack:
- The head. Shove has the brow: the top of the head and rows 0 and 1 of the
  sides. Sherd Sniff has the fur round the eyes, rows 3 to 7 of the sides.
  Keen Snout has the middle of the top of the nose and columns 3 to 8 of
  row 0 of its sides, and Double Find its tip: row 8 of the top, the front,
  and columns 0 to 2 of the sides.
- The ears. Ancient Scent has the tips, rows 15 to 18.
- The body. Moss Coat has patches on the top of the moss coat. On the sides
  of the moss coat, Great Frame has a band on columns 0 to 11 of rows 0 to
  16, Twin Egg an oval on columns 10 to 32 of rows 4 to 14, and Old Bloom
  stripes on rows 17 and 19. Living Fossil has rows 23 to 28 of the red fur.
  Warm Clutch has the middle of the belly, and columns 15 to 24 of rows 27
  and 28 of the red fur, inside the fur of Living Fossil.
- The legs. Deep Dig has rows 4 to 7 of the front legs. Moss Spread has the
  feet, rows 8 and 9 and the bottom.
Snifflet Guide and Heavy Step change the color of a whole part. They go
under the marks of the other genes (order -1): the ears and the legs.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, soft, write_species

REGION_MAP = "originofspawns:textures/region/sniffer.png"
TEXTURES = ["assets/minecraft/textures/entity/sniffer/sniffer.png"]

MOSS = Box(62, 0, 25, 24, 40)
FUR = Box(62, 68, 25, 29, 40)
RIGHT_LEGS = (Box(32, 87, 7, 10, 8), Box(32, 105, 7, 10, 8), Box(32, 123, 7, 10, 8))
LEFT_LEGS = (Box(0, 87, 7, 10, 8), Box(0, 105, 7, 10, 8), Box(0, 123, 7, 10, 8))
LEGS = RIGHT_LEGS + LEFT_LEGS
FRONT_LEGS = (RIGHT_LEGS[0], LEFT_LEGS[0])
HEAD = Box(8, 15, 13, 18, 11)
EARS = (Box(2, 0, 1, 19, 7), Box(48, 0, 1, 19, 7))
NOSE = Box(10, 45, 13, 2, 9)
SIDES = ("right", "front", "left", "back")

DARK = "#2A1414"
DEEP = "#4A2420"
PALE = "#E8C8A8"
MOSS_GREEN = "#5AA04A"


# The cells of the sides of the red fur that show the patch of Warm Clutch.
CLUTCH = {(c, r) for c in range(15, 25) for r in (27, 28)}


WORN = "#FFF8E0"


def flank(c, r):
    """The two sides of the red fur. Only its low rows, 22 to 28, show under the moss coat."""
    return FUR.side(c, r, "front")


def moss_side(c, r):
    """The two sides of the moss coat: c from the chest (0) to the rump (39), r from the back (0) to its fringe (23)."""
    return MOSS.side(c, r, "front")


def legs(rows, which=LEGS, faces=SIDES):
    return [p for b in which for p in b.cells(faces, rows=rows)]


# The Seedfinder genes.

def keen_snout():
    # A broad, dark ridge on the nose: the middle columns of the top of the
    # nose are dark, from its base to near its tip.
    ridge = Mark("#6A4A1A", alpha=210)
    put(ridge, [NOSE.at("top", c, r) for c in range(4, 9) for r in range(0, 7)])
    # From the side, the ridge shows on the high row of the sides of the
    # nose.
    for c in range(3, 9):
        put(ridge, NOSE.side(c, 0, "front"))
    return [ridge]


def deep_dig():
    # Dark earth on the front legs: dark earth covers the low middle rows of
    # the two front legs, with clods.
    # Dark earth with pale, dry clods, so that it reads on the dark legs.
    earth = Mark("#3A2A1E", alpha=210)
    clod = Mark("#B8A080", alpha=210)
    for x, y in legs(range(4, 8), FRONT_LEGS):
        (clod if noise100(x, y, 9101) < 40 else earth).put((x, y))
    return [earth, clod]


def double_find():
    # Pale, worn fur on the tip of the nose: the tip of the nose is pale and
    # worn.
    # The worn fur is lighter than the lightest pixel of the sniffer, so
    # that it reads on the yellow nose. It does not move into the value range.
    pale = Mark(WORN, alpha=215)
    put(pale, [NOSE.at("top", c, 8) for c in range(13)] + NOSE.cells("front"))
    # From the side, the worn tip shows on the front columns of the sides of
    # the nose.
    for c in (0, 1, 2):
        put(pale, NOSE.side(c, 0, "front") + NOSE.side(c, 1, "front"))
    return [pale]


# The Relicseeker genes.

def sherd_sniff():
    # Pale, dusty fur round the eyes: pale dust lies round the closed eye on
    # each side of the head.
    dust = Mark(PALE, alpha=180)
    for c in range(1, 7):
        for r in range(3, 8):
            if r == 5 and 2 <= c <= 4:
                continue
            if noise100(c, r, 9201) < 80:
                put(dust, HEAD.side(c, r, "front"))
    return [dust]


def old_bloom():
    # Faded, pale stripes along the sides: two faded, pale stripes run along
    # the low rows of the moss coat.
    stripe = Mark(PALE, alpha=130)
    for r in (17, 19):
        for c in range(2, 38):
            if noise100(c, r, 9301) < 85:
                put(stripe, moss_side(c, r))
    return [stripe]


def ancient_scent():
    # Long ears with dark tips: the low rows of the ears are dark.
    tip = Mark(DARK, alpha=215)
    for b in EARS:
        put(tip, b.cells(SIDES, rows=range(15, 19)) + b.cells("bottom"))
    return [tip]


# The Mossback genes.

def moss_coat():
    # Green moss patches on the back: patches of bright green moss lie on
    # the back.
    moss = Mark(MOSS_GREEN, alpha=200)
    x0, y0, w, h = MOSS.faces["top"]
    for x in range(x0, x0 + w):
        for y in range(y0, y0 + h):
            if noise100(x // 3, y // 3, 9401) < 35:
                moss.put((x, y))
    return [moss]


def moss_spread():
    # Moss on the feet: green moss covers the feet of the six legs.
    moss = Mark(MOSS_GREEN, alpha=200)
    put(moss, legs((8, 9)) + [p for b in LEGS for p in b.cells("bottom")])
    return [moss]


def living_fossil():
    # Long, gray-green fur that hangs from the belly: the low rows of the
    # red fur, with its fringe, are gray green.
    fur = Mark("#7A8A6A", alpha=200)
    strand = Mark("#5A6A4E", alpha=190)
    for c in range(40):
        for r in range(23, 29):
            if (c, r) in CLUTCH:
                continue
            (strand if (c + r) % 3 == 0 else fur).put(flank(c, r)[0])
            (strand if (c + r) % 3 == 0 else fur).put(flank(c, r)[1])
    for c in range(25):
        for r in (23, 24, 25, 26, 27, 28):
            put(fur, [FUR.at("front", c, r), FUR.at("back", c, r)])
    return [fur, strand]


# The Broodsitter genes.

def warm_clutch():
    # A soft, pale patch on the belly: a soft, pale oval lies on the middle
    # of the belly.
    pale = Mark(PALE, alpha=200)
    cells = [FUR.at("bottom", c, r) for c in range(25) for r in range(40)
             if ((c - 12) / 8) ** 2 + ((r - 20) / 12) ** 2 <= 1]
    put(pale, cells)
    # From the side, the patch shows on the low middle of the red fur, under
    # the hanging fur of Living Fossil.
    for c, r in CLUTCH:
        put(pale, flank(c, r))
    return [pale, soft(pale, FUR.cells("bottom"), 110)]


def twin_egg():
    # A round, full body with pale flanks: a large, pale oval lies on the
    # middle of each side, with a soft edge.
    pale = Mark(PALE, alpha=105)
    cells = []
    for c in range(10, 33):
        for r in range(4, 15):
            if ((c - 21) / 11) ** 2 + ((r - 9.5) / 5.2) ** 2 <= 1:
                cells += moss_side(c, r)
    put(pale, cells)
    near = [p for c in range(9, 34) for r in range(4, 15) for p in moss_side(c, r)]
    pale.pixels = {p: g for p, g in pale.pixels.items() if noise100(p[0], p[1], 9551) < 85}
    return [pale, soft(pale, near, 60)]


def snifflet_guide():
    # Pale ears: the ears are pale.
    pale = Mark(PALE, alpha=170, order=-1)
    for b in EARS:
        put(pale, b.cells())
    return [pale]


# The Lumberer genes.

def great_frame():
    # A broad, dark band on the shoulders: the front columns of the sides of
    # the moss coat are darker, and the band fades out with a ragged back
    # edge.
    dark = Mark(DARK, alpha=150)
    edge = Mark(DARK, alpha=85)
    for c in range(12):
        for r in range(17):
            n = noise100(c, r, 9501)
            if c < 8 or c < 10 and n < 60:
                put(dark, moss_side(c, r))
            elif n < 45:
                put(edge, moss_side(c, r))
    return [dark, edge]


def heavy_step():
    # Thick, gray legs: the legs are gray.
    gray = Mark("#6A6468", alpha=170, order=-1)
    put(gray, legs(range(8)) + [p for b in LEGS for p in b.cells("top")])
    return [gray]


def shove():
    # A dark, wide brow: the top of the head and the high rows of its sides
    # are dark.
    brow = Mark(DARK, alpha=200)
    put(brow, HEAD.cells("top"))
    for c in range(11):
        put(brow, HEAD.side(c, 0, "front") + HEAD.side(c, 1, "front"))
    return [brow]


GENES = {
    "keen_snout": keen_snout, "deep_dig": deep_dig, "double_find": double_find,
    "sherd_sniff": sherd_sniff, "old_bloom": old_bloom, "ancient_scent": ancient_scent,
    "moss_coat": moss_coat, "moss_spread": moss_spread, "living_fossil": living_fossil,
    "warm_clutch": warm_clutch, "twin_egg": twin_egg, "snifflet_guide": snifflet_guide,
    "great_frame": great_frame, "heavy_step": heavy_step, "shove": shove,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "sniffer genes", depth=0.5, keep=(MOSS_GREEN, WORN))
