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
From the side, a dark mark is lost on a black rabbit and a pale mark on a
white one, so the fixed marks have a light and a dark part. Big Kindle (a
tuft on the chest), Quick Kits (pink insides on the outer edge of the
ears), and Long Bound (longer, dark hind feet) also have gene models.
Lop Ears is a gene model on the bone head: two ears that hang at the sides
of the head. It erases the vanilla ears with a mask, so that only the lop
ears show. The lop ears use the fur of the sides of the body.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from bred_marks import Box, Mark, noise100, put, soft, vary, write_species
from make_gene_marks import MARK_DIR
from make_husk_marks import MODEL_DIR, paint_box, save_model
from make_zombified_piglin_marks import model_image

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
GOLD = "#E8B868"
ORANGE = "#F09848"
LIGHT = "#FAF2E6"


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
    # Dark, wet dirt with pale, dry clods, so that it reads on a dark and on
    # a light rabbit.
    dirt = Mark("#4A3A2E", alpha=215)
    clod = Mark("#C8B090", alpha=215)
    for b in FRONT_LEGS:
        for x, y in b.cells(SIDES, rows=(2, 3)) + b.cells("bottom"):
            (clod if noise100(x, y, 4201) < 60 else dirt).put((x, y))
    return [dirt, clod]


def long_bound():
    # Long, dark hind feet: the hind feet are dark.
    dark = Mark(DARK, alpha=190, order=-1)
    for b in FEET:
        put(dark, b.cells())
    return [dark]


def jink():
    # A bright, pale tail: the tail is bright and pale, a flash of white when
    # the rabbit hops. Its fur is uneven, and its low side is a soft, darker
    # cream, so that the tail is round and not a flat square.
    pale = Mark("#F8F2E6", alpha=235)
    under = Mark("#C8BCA8", alpha=180)
    for p in TAIL.cells():
        pale.put(p)
    for p in TAIL.cells("bottom") + TAIL.cells(("right", "front", "left", "back"), rows=(3,)):
        if noise100(*p, 4151) < 75:
            under.put(p)
    pale.pixels = {p: g for p, g in pale.pixels.items() if p not in under.pixels}
    return [vary(pale, 0.2, 4152), vary(under, 0.2, 4153)]


def hare_boxer():
    # Dark, strong front legs: the high rows of the front legs are dark.
    dark = Mark(DARK, alpha=210)
    # A light ridge of muscle under the dark, so that the legs also read on
    # a dark rabbit.
    lit = Mark(PALE, alpha=200)
    for b in FRONT_LEGS:
        put(dark, b.cells(SIDES, rows=(0,)) + b.cells("top"))
        put(lit, b.cells(SIDES, rows=(1,)))
    return [dark, lit]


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
    tip = Mark(GOLD, alpha=200, order=-1)
    cells = BODY.cells(("top", "right", "left", "back")) + HEAD.cells(("top", "right", "left", "back"))
    for x, y in cells:
        if noise100(x, y, 4401) < 24:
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
    # A pale edge round the dark ring on the side, so that it also reads on
    # a dark rabbit.
    edge = Mark(PALE, alpha=200)
    put(edge, HEAD.side(1, 1, "front") + HEAD.side(1, 2, "front"))
    return [ring, edge]


def fox_ears():
    # Orange ears with dark tips, as the ears of a fox: the backs and the
    # sides of the ears are orange, and their tops and high rows are dark.
    orange = Mark(ORANGE, alpha=225)
    tip = Mark(DARK, alpha=225)
    for b in EARS:
        put(orange, b.cells(("right", "left", "back"), rows=(2, 3, 4)) + b.cells("bottom"))
        put(tip, b.cells("top") + b.cells(("right", "left", "back"), rows=(0, 1)))
    return [orange, tip]


def plush_pelt():
    # Thick, plush fur on the back: soft, light tufts with a shade beside
    # some of them lie unevenly over the back, denser in some places, and
    # over the high rows of the sides. They make no grid.
    light = Mark(PALE, alpha=160)
    shade = Mark(DEEP, alpha=120)
    cells = [(c, r, BODY.at("top", c, r)) for c in range(8) for r in range(10)]
    cells += [(c, r, p) for c in range(10) for r in (0, 1) for p in [flank(c, r)[0], flank(c, r)[1]]]
    for c, r, p in cells:
        density = 20 + 25 * noise100(c // 3, r // 3, 4501) / 100
        n = noise100(*p, 4502)
        if n < density:
            light.put(p)
        elif n > 100 - density * 0.6:
            shade.put(p)
    return [vary(light, 0.3, 4503), vary(shade, 0.3, 4504)]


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
    pale = Mark(LIGHT, alpha=230)
    put(pale, FEET[1].cells())
    # A darker heel, so that the pale foot also reads on a white rabbit.
    heel = Mark(DEEP, alpha=170)
    put(heel, FEET[1].cells(("right", "left"), rows=(0,))[-2:] + FEET[1].cells("back"))
    return [pale, heel]


def clover_charm():
    # A pale star on the brow: a small, pale star with four points lies on
    # the top of the head, near the brow.
    star = Mark(PALE, alpha=230)
    for c, r in ((2, 1), (1, 2), (2, 2), (3, 2), (2, 3)):
        star.put(HEAD.at("top", c, r))
    # A point of the star comes down over the top front corner of the side
    # of the head, with a dark edge under it.
    edge = Mark(DEEP, alpha=170)
    put(star, HEAD.side(0, 0, "front") + HEAD.side(1, 0, "front"))
    put(edge, HEAD.side(2, 0, "front"))
    return [star, edge]


def moon_hare():
    # A pale crescent on each flank: a thin, pale crescent curves on the
    # middle of each side, open toward the rump.
    pale = Mark(PALE, alpha=225)
    for c, r in ((4, 2), (3, 3), (3, 4), (4, 5), (5, 2), (5, 5)):
        put(pale, flank(c, r))
    # A shade in the hollow of the crescent, so that it also reads on a
    # light rabbit.
    shade = Mark(DEEP, alpha=160)
    put(shade, flank(4, 3) + flank(4, 4))
    return [pale, shade]


GENES = {
    "big_kindle": big_kindle, "quick_kits": quick_kits, "warren_digger": warren_digger,
    "long_bound": long_bound, "jink": jink, "hare_boxer": hare_boxer,
    "snow_coat": snow_coat, "dust_coat": dust_coat, "still_freeze": still_freeze, "fox_ears": fox_ears,
    "plush_pelt": plush_pelt, "plump_haunch": plump_haunch, "lop_ears": lop_ears,
    "lucky_foot": lucky_foot, "clover_charm": clover_charm, "moon_hare": moon_hare,
}

def big_kindle_model():
    # A soft, pale tuft of fur on the chest: a puff, 4x3x2, on the front of
    # the body. On the bone body, -y is up, the body is from y -6 to 0, and
    # its front is at z -9. The puff sinks 0.1 pixel into the body.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 4, 3, 2, lambda f, x, y: "#D8CCB4" if f in ("right", "left") or y == 2 else PALE)
    save_model("big_kindle_tuft", im,
               [{"bone": "body", "uv": [0, 0], "from": [-2, -3.5, -10.9], "size": [4, 3, 2]}])


def quick_kits_model():
    # The pink insides of the ears show on the outer edge of each ear: a
    # pink plane, 0x4x1, on the outer face of each ear. On the bones of the
    # ears, each ear is from x -1 to 1, y -4.3 to 0.7, and z -0.1 to 0.9.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 0, 4, 1, lambda f, x, y: "#F4B0B8" if y in (0, 3) else "#E8909C")
    parts = [{"bone": bone, "uv": [0, 0], "from": [x, -3.8, -0.1], "size": [0, 4, 1]}
             for bone, x in (("left_ear", 1.05), ("right_ear", -1.05))]
    save_model("quick_kits_insides", im, parts)


def long_bound_model():
    # Long, dark hind feet: each hind foot goes on 3 pixels more to the
    # front. The vanilla bones of the hind feet are right_haunch and
    # left_haunch. On them, the foot is from z -5 to 1, and -z is to the
    # front.
    im = model_image(16, 16)
    paint_box(im, 0, 0, 2, 1, 3, lambda f, x, y: DEEP if f == "top" else DARK)
    parts = [{"bone": bone, "uv": [0, 0], "from": [-1, 0, -7.9], "size": [2, 1, 3]}
             for bone in ("left_haunch", "right_haunch")]
    save_model("long_bound_toes", im, parts)


MODEL_GENES = {
    "lop_ears": (lop_ears_model, "lop_ears_ears"),
    "big_kindle": (big_kindle_model, "big_kindle_tuft"),
    "quick_kits": (quick_kits_model, "quick_kits_insides"),
    "long_bound": (long_bound_model, "long_bound_toes"),
}


if __name__ == "__main__":
    write_species(GENES, MODEL_GENES, REGION_MAP, TEXTURES, "rabbit genes", depth=0.5)
