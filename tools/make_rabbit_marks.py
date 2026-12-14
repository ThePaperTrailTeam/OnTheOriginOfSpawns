"""Make the gene visuals of the rabbit, from design/species/rabbit.md.

Usage: python3 tools/make_rabbit_marks.py (from the root of the repository)

The rabbit textures are 64x64, and they use the rabbit region map. The 7
rabbit variants use one layout, so one set of marks fits all of them. Most
marks have an alpha under 255, so that the colors of each variant show
through. The kits have their own model and show no marks. The parts
(make_rabbit_region_map.py gives the uv of each part):
- the body. Its top face is the back. On a side, the script counts the
  columns from the chest (0) to the rump (9), and the rows from the back (0)
  to the belly (5). Its front face is the chest, and its back face is the
  rump.
- the head. Its front is the face: 5 columns and 5 rows, with the eyes in
  columns 1 and 3 of rows 1 and 2, and the nose in column 2 of row 3. Its top
  is the brow: row 4 of the top is next to the face.
- the ears. Their front faces are the insides.
- the tail, the front legs, and the hind feet. Each leg has its own pixels.
Each gene keeps to its own zone, so that the marks stack:
- The head. Still Freeze has a ring round the eyes. Clover Charm has a star
  on the top of the head.
- The ears. Quick Kits has the insides. Fox Ears has the other faces.
- The body. Plush Pelt has the back and rows 0 and 1 of the sides. Moon
  Hare has a crescent on columns 2 to 5 of rows 2 to 5 of the sides. Plump
  Haunch has columns 6 to 9 of rows 2 to 5. Big Kindle has the chest.
- The tail: Jink.
- The legs. Hare Boxer has rows 0 and 1 of the front legs, and Warren Digger
  rows 2 and 3 and the bottom. Lucky Foot has the left hind foot.
Snow Coat, Dust Coat, and Long Bound change the color of a whole part. They
go under the marks of the other genes (order -1).
Lop Ears is a gene model on the bone head: two ears that hang at the sides
of the head. It erases the vanilla ears with a mask, so that only the lop
ears show. The lop ears use the fur of the sides of the body.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from bred_marks import Box, Mark, noise100, put, soft, write_species
from make_gene_marks import MARK_DIR
from make_husk_marks import MODEL_DIR

REGION_MAP = "originofspawns:textures/region/rabbit.png"
VARIANTS = ("brown", "white", "black", "gold", "salt", "white_splotched", "toast")
TEXTURES = ["assets/minecraft/textures/entity/rabbit/rabbit_" + n + ".png" for n in VARIANTS]

BODY = Box(0, 0, 8, 6, 10)
TAIL = Box(20, 16, 4, 4, 4)
HEAD = Box(0, 16, 5, 5, 5)
EARS = (Box(32, 0, 2, 5, 1), Box(26, 0, 2, 5, 1))
FRONT_LEGS = (Box(36, 18, 2, 4, 2), Box(44, 18, 2, 4, 2))
FEET = (Box(20, 24, 2, 1, 6), Box(36, 24, 2, 1, 6))
SIDES = ("right", "front", "left", "back")

DARK = "#2E2628"
DEEP = "#54443E"
PALE = "#F2E8D6"


def face(c, r):
    return HEAD.at("front", c, r)


def flank(c, r):
    return BODY.side(c, r, "front")


def big_kindle():
    # A soft, pale tuft of fur on the chest: a pale tuft fills the middle of
    # the chest, with soft strands at its edge.
    tuft = Mark(PALE, alpha=215)
    put(tuft, [BODY.at("front", c, r) for c in range(2, 6) for r in range(1, 6)])
    near = BODY.cells("front")
    return [tuft, soft(tuft, near, 110, 4101, 70)]


def quick_kits():
    # Pink insides of the ears: the front face of each ear is pink.
    pink = Mark("#E89AA0", alpha=220)
    for b in EARS:
        put(pink, b.cells("front"))
    return [pink]


def warren_digger():
    # Dirt on the front paws: brown dirt covers the low rows of the front
    # legs, with darker clods.
    dirt = Mark("#6E5440", alpha=215)
    clod = Mark("#4A3A2E", alpha=210)
    for b in FRONT_LEGS:
        for x, y in b.cells(SIDES, rows=(2, 3)) + b.cells("bottom"):
            (clod if noise100(x, y, 4201) < 30 else dirt).put((x, y))
    return [dirt, clod]


def long_bound():
    # Long, dark hind feet: the hind feet are dark.
    dark = Mark(DARK, alpha=190, order=-1)
    for b in FEET:
        put(dark, b.cells())
    return [dark]


def jink():
    # A bright, pale tail: the tail is bright and pale, a flash of white when
    # the rabbit hops.
    pale = Mark("#F8F2E6", alpha=235)
    for b in (TAIL,):
        put(pale, b.cells())
    return [pale]


def hare_boxer():
    # Dark, strong front legs: the high rows of the front legs are dark.
    dark = Mark(DARK, alpha=210)
    for b in FRONT_LEGS:
        put(dark, b.cells(SIDES, rows=(0, 1)) + b.cells("top"))
    return [dark]


def snow_coat():
    # White tips on the fur: small, white tips lie over the back and the
    # sides.
    tip = Mark("#F6F6F2", alpha=180, order=-1)
    cells = BODY.cells(("top", "right", "left", "back")) + HEAD.cells(("top", "right", "left", "back"))
    for x, y in cells:
        if noise100(x, y, 4301) < 18:
            tip.put((x, y))
    return [tip]


def dust_coat():
    # Gold-brown tips on the fur: small, gold-brown tips lie over the back
    # and the sides.
    tip = Mark("#C89A5A", alpha=180, order=-1)
    cells = BODY.cells(("top", "right", "left", "back")) + HEAD.cells(("top", "right", "left", "back"))
    for x, y in cells:
        if noise100(x, y, 4401) < 18:
            tip.put((x, y))
    return [tip]


def still_freeze():
    # Dark rings round the eyes: dark rings go round each eye, on the face
    # and on the front column of the sides of the head.
    ring = Mark(DARK, alpha=200)
    for c in (0, 1, 3, 4):
        put(ring, [face(c, 0), face(c, 3)])
    for r in (1, 2):
        put(ring, [face(0, r), face(2, r), face(4, r)])
    put(ring, HEAD.side(0, 1, "front") + HEAD.side(0, 2, "front"))
    return [ring]


def fox_ears():
    # Orange ears with dark tips, as the ears of a fox: the backs and the
    # sides of the ears are orange, and their tops and high rows are dark.
    orange = Mark("#D8803A", alpha=215)
    tip = Mark(DARK, alpha=225)
    for b in EARS:
        put(orange, b.cells(("right", "left", "back"), rows=(2, 3, 4)) + b.cells("bottom"))
        put(tip, b.cells("top") + b.cells(("right", "left", "back"), rows=(0, 1)))
    return [orange, tip]


def plush_pelt():
    # Dense, plush fur with soft, round tufts: small, round tufts cover the
    # back and the high rows of the sides. Each tuft is a light pixel with a
    # darker pixel under it.
    light = Mark(PALE, alpha=170)
    shade = Mark(DEEP, alpha=140)
    for c in range(8):
        for r in range(10):
            if (c + 2 * r) % 4 == 0:
                light.put(BODY.at("top", c, r))
            elif (c + 2 * r) % 4 == 2 and noise100(c, r, 4501) < 60:
                shade.put(BODY.at("top", c, r))
    for c in range(10):
        put(light if c % 2 else shade, flank(c, 0))
        if c % 2 == 0:
            put(light, flank(c, 1))
    return [light, shade]


def plump_haunch():
    # Thick, round haunches: a round, lighter haunch lies on the back part
    # of each side, with a dark rim at its front edge.
    light = Mark(PALE, alpha=150)
    rim = Mark(DEEP, alpha=180)
    for c in range(6, 10):
        for r in range(2, 6):
            if ((c - 8) / 2.2) ** 2 + ((r - 3.8) / 2.0) ** 2 <= 1:
                put(light, flank(c, r))
            elif c == 6:
                put(rim, flank(c, r))
    return [light, rim]


def lop_ears():
    # Long ears that hang down at the sides of the head: the gene model
    # lop_ears_ears, and a mask that erases the vanilla ears.
    mask = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for b in EARS:
        for p in b.cells():
            mask.putpixel(p, (255, 255, 255, 255))
    os.makedirs(MARK_DIR, exist_ok=True)
    mask.save(os.path.join(MARK_DIR, "lop_ears_mask.png"))
    return [{"regions": ["arms"],
             "effect": {"type": "erase", "texture": "originofspawns:textures/gene_marks/lop_ears_mask.png"}}]


def lop_ears_model():
    # Two ears that hang down at the sides of the head. On the bone head,
    # -y is up, and the head is from x -2.5 to 2.5, y -3 to 2, and z -4 to 1.
    # Each ear is 1 wide, 6 long, and 2 deep. It starts at the top of the
    # side of the head, 0.1 pixel out from the side, and hangs down past the
    # jaw. It turns out by 15 degrees, so its low end stands off the cheek. The ears use the fur of the side of the body, so they have the
    # color of each variant.
    parts = []
    for x, roll in ((-3.6, 15), (2.6, -15)):
        pivot_x = x + 1 if x < 0 else x
        parts.append({"bone": "head", "uv": [0, 8], "from": [x, -3.4, -1.5], "size": [1, 6, 2],
                      "pivot": [pivot_x, -3.4, -0.5], "rotation": [0, 0, roll]})
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 64, "parts": parts}
    with open(os.path.join(MODEL_DIR, "lop_ears_ears.json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def lucky_foot():
    # A pale hind foot: the left hind foot is pale.
    pale = Mark(PALE, alpha=225)
    put(pale, FEET[1].cells())
    return [pale]


def clover_charm():
    # A pale star on the brow: a small, pale star with four points lies on
    # the top of the head, near the brow.
    star = Mark(PALE, alpha=230)
    for c, r in ((2, 1), (1, 2), (2, 2), (3, 2), (2, 3)):
        star.put(HEAD.at("top", c, r))
    return [star]


def moon_hare():
    # A pale crescent on each flank: a thin, pale crescent curves on the
    # middle of each side, open toward the rump.
    pale = Mark(PALE, alpha=225)
    for c, r in ((4, 2), (3, 3), (3, 4), (4, 5), (5, 2), (5, 5)):
        put(pale, flank(c, r))
    return [pale]


GENES = {
    "big_kindle": big_kindle, "quick_kits": quick_kits, "warren_digger": warren_digger,
    "long_bound": long_bound, "jink": jink, "hare_boxer": hare_boxer,
    "snow_coat": snow_coat, "dust_coat": dust_coat, "still_freeze": still_freeze, "fox_ears": fox_ears,
    "plush_pelt": plush_pelt, "plump_haunch": plump_haunch, "lop_ears": lop_ears,
    "lucky_foot": lucky_foot, "clover_charm": clover_charm, "moon_hare": moon_hare,
}

MODEL_GENES = {
    "lop_ears": (lop_ears_model, "lop_ears_ears"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "rabbit genes", depth=0.5)
