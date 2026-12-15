"""Make the gene visuals of the ender dragon, from design/species/ender_dragon.md.

Usage: python3 tools/make_ender_dragon_marks.py (from the root of the repository)

The ender dragon texture is 256x256, and it uses the ender dragon region map
(make_ender_dragon_region_map.py). It is a boss, so each gene has a big
change that reads at 32 blocks. The dragon is near black, so dark marks get
a pale or a colored edge, or embers, to read by value. Its eye glow layer
draws over the marks, as in vanilla. The parts:
- head: the upper head, 16x16x16 at uv (112, 30), with the eyes in rows 4
  and 5 of its front; the upper lip, 12x5x16 at uv (176, 44); the nostrils,
  2x2x4 at uv (112, 0). jaw: 12x4x16 at uv (176, 65).
- the neck and the tail: 17 spine boxes, 10x10x10 at uv (192, 104), each
  with a scale, 2x4x6 at uv (48, 0), all on the same pixels.
- body: 24x24x64 at uv (0, 0), with three scales, 2x6x12 at uv (220, 53).
  Its top face is the back, its bottom face the belly, and its front face
  the chest.
- wings: the bone, 56x8x8 at uv (112, 88), and the skin, a flat sheet of
  56x56 at uv (0, 88); the tips, 56x4x4 at uv (112, 136), and their skin at
  uv (0, 144). Both wings use the same pixels.
Each gene keeps to its own zone:
- The head. Ender Escort has the eyes and the skin round them. Breath Volley
  has the jaw and the low rows of the upper lip. Wide Breath has the
  nostrils and the bottom of the jaw. Its throat glows as a texture glow,
  gene_marks/wide_breath_glow_layer.png, and the gene model wide_breath_glow
  glows at the nostrils and in the seams of the mouth, outside the mouth. Lift Roar adds the gene model lift_roar_horns.
- The spine. Caged Crystals has the scales of the neck, the tail, and the
  back.
- The body. Arrow Scales has the back, the top face of the body. Crystal
  Regrowth has the chest, and the gene model crystal_regrowth_shards, which
  glows.
- The wings. Gale Wings has long bones on the skin. Mite Brood has spots on
  the skin, apart from the bones.
- The tail. Dive Strike adds the gene model dive_strike_spikes on the last
  tail box, and pales the scale of the tail.
Only the crystal and the breath glow, as the design says: Crystal Regrowth
and Wide Breath.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from bred_marks import Box, Mark, blob, noise100, put, vary, write_species
from make_husk_marks import paint_box, save_model

REGION_MAP = "originofspawns:textures/region/ender_dragon.png"
TEXTURES = ["assets/minecraft/textures/entity/enderdragon/dragon.png"]

UPPER_HEAD = Box(112, 30, 16, 16, 16)
UPPER_LIP = Box(176, 44, 12, 5, 16)
NOSTRIL = Box(112, 0, 2, 2, 4)
JAW = Box(176, 65, 12, 4, 16)
SPINE_SCALE = Box(48, 0, 2, 4, 6)
BODY = Box(0, 0, 24, 24, 64)
BODY_SCALE = Box(220, 53, 2, 6, 12)
WING_SKIN = (Box(-56, 88, 56, 0, 56), Box(-56, 144, 56, 0, 56))
SIDES = ("right", "front", "left", "back")
ALL = ("top", "bottom") + SIDES

DARK = "#0A0A0C"
PALE = "#D8D4E0"
PURPLE = "#C040F0"
PINK = "#F070C8"
CRYSTAL = "#C8F4FF"
EMBER = "#F08030"


def ok(cells):
    return [(x, y) for x, y in cells if 0 <= x < 256 and 0 <= y < 256]


def skin_pixels():
    """The drawn pixels of the wing skin, from the vanilla texture."""
    from make_gene_marks import vanilla
    tex = vanilla(TEXTURES[0])
    out = []
    for skin in WING_SKIN:
        for x, y in skin.cells("top"):
            if 0 <= x < 256 and tex.getpixel((x, y))[3]:
                out.append((x, y))
    return out


def caged_crystals():
    # Pale, crystal veins along the spine spikes: bright, pale blue veins of
    # crystal run up through the scales of the neck, the tail, and the back,
    # as cracks with light in them.
    vein = Mark(CRYSTAL, alpha=245)
    dark = Mark("#3A6A88", alpha=220)
    for b in (SPINE_SCALE, BODY_SCALE):
        for f in ("right", "left", "front", "back"):
            x0, y0, w, h = b.faces[f]
            c = w // 2
            for r in range(h - 1, -1, -1):
                if noise100(r, len(f), 2101) < 40:
                    c = max(0, min(w - 1, c + (1 if noise100(r, w, 2102) < 50 else -1)))
                put(vein, ok([(x0 + c, y0 + r)]))
                if w > 3 and noise100(c, r, 2103) < 50:
                    put(dark, ok([(x0 + max(0, c - 1), y0 + r)]))
        put(vein, ok(b.cells("top")))
    dark.pixels = {p: g for p, g in dark.pixels.items() if p not in vein.pixels}
    return [vary(vein, 0.1, 2104), dark]


def crystal_regrowth():
    # Pink crystal shards in the scales of the chest: the chest and the front
    # of the belly are set with pink crystal, in shards with dark seams. The
    # shards that stand out are the gene model crystal_regrowth_shards, which
    # glows.
    pink = Mark(PINK, alpha=235)
    seam = Mark("#5A1040", alpha=220)
    x0, y0, w, h = BODY.faces["front"]
    for c, r in blob(12, 15, 9, 7, 2201, rough=0.4):
        if 0 <= c < w and 0 <= r < h:
            put(seam if noise100(c, r, 2202) < 22 else pink, [(x0 + c, y0 + r)])
    for f in ("right", "left"):
        for c in range(0, 16):
            for r in range(10, 24):
                p = BODY.side(c, r)[0 if f == "right" else 1]
                if noise100(c, r + len(f), 2206) < 50 - 3 * c:
                    put(seam if noise100(c, r, 2207) < 22 else pink, [p])
    x0, y0, w, h = BODY.faces["bottom"]
    for c in range(w):
        for r in range(0, 14):
            if noise100(c, r, 2203) < 55 - 3 * r:
                put(seam if noise100(c, r, 2204) < 22 else pink, [(x0 + c, y0 + r)])
    return [vary(pink, 0.15, 2205), seam]


def crystal_regrowth_model():
    # Pink crystal shards: six tall, pink crystal shards stand out of the
    # chest, at uneven angles, at full light.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 3, 9, 3, lambda f, x, y: "#FFE0F4" if y < 3 else PINK if (x + y) % 3 else "#C03090")
    parts = []
    for x, y, rx, rz in ((-10, 0, -20, -25), (-4, 3, -35, 5), (3, 1, -25, 20), (8, -3, -15, 30),
                         (-7, -6, -45, -10), (1, -8, -40, 10), (-13, -10, -10, -60), (11, -10, -10, 60)):
        parts.append({"bone": "body", "uv": [0, 0], "from": [x, y - 4, -20], "size": [3, 9, 3], "glow": True,
                      "pivot": [x + 1.5, y, -16], "rotation": [rx, 0, rz]})
    save_model("crystal_regrowth_shards", im, parts)


def wide_breath():
    # A purple glow in the throat and the nostrils: the nostrils and the low
    # jaw are a hot purple. The throat glows as a texture glow: see
    # write_glow_layer. The gene model wide_breath_glow glows at the
    # nostrils and in the seams of the mouth.
    hot = Mark(PURPLE, alpha=240)
    put(hot, NOSTRIL.cells(("front", "top")))
    put(hot, JAW.cells("bottom"))
    for f in ("right", "left", "front"):
        x0, y0, w, h = JAW.faces[f]
        for c in range(w):
            put(hot, [(x0 + c, y0)])
            if noise100(c, 0, 2301) < 70:
                put(hot, [(x0 + c, y0 + 1)])
        x0, y0, w, h = UPPER_LIP.faces[f]
        for c in range(w):
            if noise100(c, 1, 2306) < 70:
                put(hot, [(x0 + c, y0 + h - 1)])
    return [vary(hot, 0.15, 2302)]


def wide_breath_model():
    # The light of the breath: a glow in front of each nostril, and in the
    # seam of the mouth on each side, at full light. No part is in the
    # mouth: the throat glows as a texture glow.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint_box(im, 0, 20, 4, 3, 0, lambda f, x, y: "#F0A0FF" if 0 < x < 3 and y < 2 else PURPLE)

    def seam(f, x, y):
        return "#F0A0FF" if noise100(x, 0, 2304) < 30 else PURPLE if noise100(x, 1, 2305) < 80 else None
    paint_box(im, 0, 10, 0, 2, 16, seam)
    # The light shows at the nostrils, and in the seam of the mouth on each
    # side, between the lip and the jaw.
    parts = [
        {"bone": "head", "uv": [0, 20], "from": [-6, -3.5, -22.05], "size": [4, 3, 0], "glow": True},
        {"bone": "head", "uv": [0, 20], "from": [2, -3.5, -22.05], "size": [4, 3, 0], "glow": True},
        {"bone": "head", "uv": [0, 10], "from": [-6.05, 3, -24], "size": [0, 2, 16], "glow": True},
        {"bone": "head", "uv": [0, 10], "from": [6.05, 3, -24], "size": [0, 2, 16], "glow": True},
    ]
    save_model("wide_breath_glow", im, parts)


def breath_volley():
    # Dark, scorched scales round the jaw: the jaw and the low lip are
    # scorched to an ash gray, cracked with orange embers that still burn.
    ash = Mark("#5A4E4A", alpha=235)
    ember = Mark(EMBER, alpha=240)
    cells = JAW.cells(SIDES) + JAW.cells("bottom")
    for f in SIDES:
        x0, y0, w, h = UPPER_LIP.faces[f]
        for c in range(w):
            for r in range(h - 2, h):
                cells.append((x0 + c, y0 + r))
    for x, y in cells:
        n = noise100(x, y, 2401)
        if n < 14:
            put(ember, (x, y))
        elif n < 85:
            put(ash, (x, y))
    return [vary(ash, 0.25, 2402), ember]


def gale_wings():
    # Long, pale bones in the wing membranes: long, pale bones fan out
    # through the skin of the wings, from the arm to the far edge, as long
    # fingers.
    bone = Mark(PALE, alpha=240)
    drawn = set(skin_pixels())
    for skin in WING_SKIN:
        x0, y0, w, h = skin.faces["top"]
        for angle_end in (12, 26, 40):
            for k in range(56):
                c = k
                r = round(k * angle_end / 56)
                for p in ((x0 + c, y0 + r), (x0 + c, y0 + r + 1)):
                    if p in drawn:
                        put(bone, [p])
    return [vary(bone, 0.15, 2501)]


def dive_strike():
    # Long, dark spikes on the end of the tail: the spikes are the gene model
    # dive_strike_spikes. The scales of the tail go pale at their tips, so
    # that the end of the tail reads.
    tip = Mark(PALE, alpha=220)
    for f in ("right", "left", "front", "back"):
        x0, y0, w, h = SPINE_SCALE.faces[f]
        for c in range(w):
            put(tip, [(x0 + c, y0)])
    return [tip]


def dive_strike_model():
    # Long, dark spikes on the end of the tail: five long spikes fan out
    # back from the last tail box, dark with pale tips.
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    paint_box(im, 0, 0, 2, 2, 14, lambda f, x, y: "#E0DCE8" if (f in ("right", "left", "top", "bottom") and x > 11)
              else "#2A2830" if (x + y) % 3 else "#14121A")
    parts = []
    for rx, ry in ((0, 0), (-25, 0), (25, 0), (0, -25), (0, 25)):
        parts.append({"bone": "tail11", "uv": [0, 0], "from": [-1, -1, 4], "size": [2, 2, 14],
                      "pivot": [0, 0, 4], "rotation": [rx, ry, 0]})
    save_model("dive_strike_spikes", im, parts)


def ender_escort():
    # Purple eyes with a dark ring: the eyes grow into large, purple eyes,
    # each with a black ring, and a pale rim outside the ring makes it read
    # on the black head. A purple streak runs back from each eye along the
    # side of the head, so that the eyes read from the side.
    eye = Mark(PURPLE, alpha=245)
    ring = Mark(DARK, alpha=245)
    rim = Mark("#8A7AA0", alpha=230)
    for c0 in (0, 9):
        for c in range(c0, c0 + 7):
            for r in range(1, 9):
                edge = c in (c0, c0 + 6) or r in (1, 8)
                put(ring if edge else eye, [UPPER_HEAD.at("front", c, r)])
        for c in range(c0 - 1, c0 + 8):
            for r in (0, 9):
                if 0 <= c < 16 and noise100(c, r, 2601) < 80:
                    put(rim, [UPPER_HEAD.at("front", c, r)])
    for c in range(11):
        for r in (3, 4, 5, 6):
            if c < 7 or noise100(c, r, 2603) < 50:
                put(eye, UPPER_HEAD.side(c, r))
        put(ring, UPPER_HEAD.side(c, 2) + UPPER_HEAD.side(c, 7))
    return [eye, ring, vary(rim, 0.15, 2602)]


def mite_brood():
    # Small, purple spots on the membranes: small, round spots of purple
    # scatter over the skin of the wings, as of nests of endermites.
    spot = Mark(PURPLE, alpha=240)
    for x, y in skin_pixels():
        if noise100(x // 2, y // 2, 2701) < 9 and noise100(x, y, 2702) < 85:
            put(spot, (x, y))
    return [vary(spot, 0.15, 2703)]


def arrow_scales():
    # Thick, gray scales with pale edges on the back: rows of thick, gray
    # scales cover the back. Each scale is a round arc, pale on its back
    # edge. The rows are offset, so the scales overlap as on a fish, and the
    # scales are of slightly uneven size.
    scale = Mark("#5A5860", alpha=230)
    edge = Mark(PALE, alpha=235)
    x0, y0, w, h = BODY.faces["top"]
    for r in range(h):
        for c in range(w):
            row = r // 4
            shift = 2 if row % 2 else 0
            k = (c + shift) % 4
            depth = r % 4
            # The back edge of a scale curves: it is lower at the middle of
            # the scale than at its sides.
            curve = 3 if k in (1, 2) else 2
            if depth == curve and noise100(c, row, 2804) < 88:
                put(edge, [(x0 + c, y0 + r)])
            elif depth < curve or noise100(c, r, 2801) < 25:
                put(scale, [(x0 + c, y0 + r)])
    return [vary(scale, 0.25, 2802), vary(edge, 0.15, 2803)]


def lift_roar():
    # The long, curved horns are the gene model lift_roar_horns.
    return []


def lift_roar_model():
    # Long, curved horns: two long, thick horns rise from the back of the
    # head and curve back, each in three parts that turn more at each step.
    # They are dark at the root and pale at the tip, so that they read
    # against the black head.
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    paint_box(im, 0, 0, 4, 11, 4, lambda f, x, y: "#2A2830" if (x + y) % 3 else "#3A3840")
    paint_box(im, 20, 0, 3, 10, 3, lambda f, x, y: "#6A6670" if (x + y) % 3 else "#7A7680")
    paint_box(im, 0, 24, 2, 9, 2, lambda f, x, y: "#F0ECF4" if y < 4 else "#B8B4C0")
    parts = []
    for x in (-8, 4):
        parts += [
            {"bone": "head", "uv": [0, 0], "from": [x, -18, 1], "size": [4, 11, 4],
             "pivot": [x + 2, -8, 3], "rotation": [-25, 0, 0]},
            {"bone": "head", "uv": [20, 0], "from": [x + 0.5, -24, 8], "size": [3, 10, 3],
             "pivot": [x + 2, -15, 9.5], "rotation": [-55, 0, 0]},
            {"bone": "head", "uv": [0, 24], "from": [x + 1, -26, 17], "size": [2, 9, 2],
             "pivot": [x + 2, -18, 18], "rotation": [-80, 0, 0]},
        ]
    save_model("lift_roar_horns", im, parts)


GENES = {
    "caged_crystals": caged_crystals, "crystal_regrowth": crystal_regrowth, "wide_breath": wide_breath,
    "breath_volley": breath_volley, "gale_wings": gale_wings, "dive_strike": dive_strike,
    "ender_escort": ender_escort, "mite_brood": mite_brood, "arrow_scales": arrow_scales, "lift_roar": lift_roar,
}
MODELS = {
    "crystal_regrowth": (crystal_regrowth_model, "crystal_regrowth_shards"),
    "wide_breath": (wide_breath_model, "wide_breath_glow"),
    "dive_strike": (dive_strike_model, "dive_strike_spikes"),
    "lift_roar": (lift_roar_model, "lift_roar_horns"),
}
KEEP = (DARK, PALE, PURPLE, PINK, CRYSTAL, EMBER, "#3A6A88", "#5A1040", "#5A4E4A", "#8A7AA0", "#5A5860")


GLOW_LAYER = "wide_breath_glow_layer"


def write_glow_layer():
    """Write the texture glow of the throat of Wide Breath.

    The image is in the UV of the dragon texture, 256 x 256. Its pixels are
    the hot purple of the low jaw and the nostrils, with the noise of the
    mark, and the rest is clear. The gene visual names it in "glow_layer":
    the game draws these pixels at full light, over the mob.
    """
    hot = wide_breath()[0]
    image = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    purple, light = (int(PURPLE[1:3], 16), int(PURPLE[3:5], 16), int(PURPLE[5:7], 16)), (0xF0, 0xA0, 0xFF)
    for (x, y), gray in hot.pixels.items():
        k = gray / 255
        base = light if noise100(x, y, 2303) < 20 else purple
        image.putpixel((x, y), tuple(round(c * k) for c in base) + (255,))
    folder = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                          "../src/main/resources/assets/originofspawns/textures/gene_marks")
    image.save(os.path.join(folder, GLOW_LAYER + ".png"))
    path = os.path.join(folder, "../../gene_visuals/wide_breath.json")
    with open(path) as f:
        visual = json.load(f)
    visual["glow_layer"] = "originofspawns:textures/gene_marks/" + GLOW_LAYER + ".png"
    with open(path, "w") as f:
        json.dump(visual, f, indent="\t")
        f.write("\n")


if __name__ == "__main__":
    write_species(GENES, MODELS, REGION_MAP, TEXTURES, "ender dragon genes", depth=0.5, keep=KEEP)
    write_glow_layer()
