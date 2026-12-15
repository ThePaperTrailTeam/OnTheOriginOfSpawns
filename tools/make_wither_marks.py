"""Make the gene visuals of the wither, from design/species/wither.md.

Usage: python3 tools/make_wither_marks.py (from the root of the repository)

The wither textures are 64x64, with one layout for the normal and the blue
(invulnerable) texture, and they use the wither region map
(make_wither_region_map.py). The game draws the wither 2 times larger. It is
a boss, so each gene has a big change that reads at 32 blocks. The wither
armor is a moving layer of energy over the body; it draws over the marks,
as in vanilla. The parts:
- center_head, 8x8x8. Its front has the eyes in columns 1 and 2, and 5 and
  6, of row 4, and the teeth in columns 2 to 5 of row 6.
- right_head and left_head, 6x6x6, on the same pixels. Their front has the
  eyes in columns 0 and 1, and 4 and 5, of row 2, and the teeth in row 4.
- shoulders, 20x3x3. The rib cage: the spine, 3x10x3, and three ribs, 11x2x2
  on the same pixels. The tail, 3x6x3.
Each gene keeps to its own zone:
- The heads. Triple Volley has cracks round the eyes on the fronts. Seeker
  Skulls has the eyes, and the gene model seeker_skulls_fire, which glows.
  Soul Fire Aura has the top faces, and the gene model soul_fire_aura_flames,
  which glows. Bone Command has the top of the center head, and the gene
  model bone_command_crown.
- The body. Skeleton Host has the front and the top of the shoulders.
  Rending Charge has the ends of the shoulders, and the gene model
  rending_charge_spikes. Early Armor colors the ribs gray (order -1), and
  adds the gene model early_armor_shell. Withering Curse has the low faces of
  the ribs and the low spine.
- The spine. Soul Plating has the spine, rows 0 to 6.
- The tail. Quake Birth has the tail.
Only the soul fire glows, as the design says: the fire of Seeker Skulls and
of Soul Fire Aura.
This script needs Pillow.
"""
from PIL import Image

from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_husk_marks import paint_box, save_model

REGION_MAP = "originofspawns:textures/region/wither.png"
TEXTURES = ["assets/minecraft/textures/entity/wither/wither.png",
            "assets/minecraft/textures/entity/wither/wither_invulnerable.png"]

CENTER = Box(0, 0, 8, 8, 8)
SIDE_HEAD = Box(32, 0, 6, 6, 6)
SHOULDERS = Box(0, 16, 20, 3, 3)
SPINE = Box(0, 22, 3, 10, 3)
RIB = Box(24, 22, 11, 2, 2)
TAIL = Box(12, 22, 3, 6, 3)
SIDES = ("right", "front", "left", "back")
ALL = ("top", "bottom") + SIDES

DARK = "#0A080A"
BONE = "#D8D2C4"
ASH = "#8A8884"
SOUL = "#5AE8F0"
SOUL_DARK = "#1A7A8A"


def fire(x, y, w, h, seed):
    """Return the color of a pixel of a soul flame, or None. y 0 is the top."""
    k = noise100(x, 0, seed) % 3
    if y < k:
        return None
    if y < k + 1:
        return "#C8FCFF"
    return SOUL if (x + y) % 3 else "#2AB8D0"


def triple_volley():
    # Dark cracks that run out from the eyes of all three heads: jagged,
    # black cracks run up and down from each eye, over the brow and onto the
    # cheek, with a pale edge of broken bone along them.
    crack = Mark(DARK, alpha=245)
    edge = Mark(BONE, alpha=200)
    for c, r in ((1, 3), (0, 2), (1, 1), (2, 5), (1, 6), (2, 7), (6, 3), (7, 2), (6, 1), (5, 5), (6, 6), (5, 7)):
        put(crack, [CENTER.at("front", c, r)])
    for c, r in ((2, 3), (0, 1), (5, 3), (7, 1), (3, 5), (4, 5)):
        put(edge, [CENTER.at("front", c, r)])
    for c, r in ((0, 1), (1, 0), (5, 1), (4, 0), (1, 3), (0, 4), (4, 3), (5, 4)):
        put(crack, [SIDE_HEAD.at("front", c, r)])
    for c, r in ((2, 1), (3, 0), (2, 3)):
        put(edge, [SIDE_HEAD.at("front", c, r)])
    edge.pixels = {p: g for p, g in edge.pixels.items() if p not in crack.pixels}
    return [crack, vary(edge, 0.15, 3101)]


def seeker_skulls():
    # Pale blue fire in the eye sockets: the eyes fill with a pale blue fire,
    # and a dark blue glow shades the sockets round them. The flames over
    # the eyes are the gene model seeker_skulls_fire, which glows.
    flame = Mark("#A8F4FF", alpha=250)
    shade = Mark(SOUL_DARK, alpha=200)
    for c in (1, 2, 5, 6):
        put(flame, [CENTER.at("front", c, 4)])
        put(shade, [CENTER.at("front", c, 3)])
    for c in (0, 1, 4, 5):
        put(flame, [SIDE_HEAD.at("front", c, 2)])
        put(shade, [SIDE_HEAD.at("front", c, 1)])
    return [flame, vary(shade, 0.15, 3201)]


def seeker_skulls_model():
    # The soul fire of the eyes: a flat flame of 2x2 in front of each eye of
    # the three heads, at full light. Each flame is pale at its tip.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 2, 2, 0, lambda f, x, y: "#C8FCFF" if y == 0 else SOUL)
    parts = []
    for x in (-3, 1):
        parts.append({"bone": "center_head", "uv": [0, 0], "from": [x, -1, -4.1], "size": [2, 2, 0], "glow": True})
    for bone in ("right_head", "left_head"):
        for x in (-4, 0):
            parts.append({"bone": bone, "uv": [0, 0], "from": [x, -3, -4.1], "size": [2, 2, 0], "glow": True})
    save_model("seeker_skulls_fire", im, parts)


def early_armor():
    # A gray shell of ash over the ribs: the ribs go a pale ash gray. The
    # shell itself is the gene model early_armor_shell.
    ash = Mark(ASH, alpha=220, order=-1)
    put(ash, RIB.cells(ALL))
    return [vary(ash, 0.2, 3301)]


def early_armor_model():
    # A gray shell of ash over the ribs: a plate of rough ash over each rib,
    # a little larger than the rib, gray with dark cracks and pale flakes.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def ash(f, x, y):
        n = noise100(x + 13 * len(f), y, 3302)
        return "#4A4846" if n < 15 else "#B8B4AC" if n > 85 else "#8A8682" if n % 2 else "#7A7672"
    paint_box(im, 0, 0, 12, 3, 3, ash)
    # Each plate is in two halves, one on each side of the spine, so that the
    # spine and its marks still show between them.
    parts = [{"bone": "ribcage", "uv": [0, 0], "from": [x, y, 0], "size": [4.4, 3, 3]}
             for y in (1, 3.5, 6) for x in (-4.5, 3.1)]
    save_model("early_armor_shell", im, parts)


def soul_plating():
    # Soul-blue cracks along the spine: two bright, soul-blue cracks wind down
    # the spine and branch, each with a dark edge.
    crack = Mark(SOUL, alpha=245)
    edge = Mark(SOUL_DARK, alpha=215)
    for f in SIDES:
        for start in (0, 2):
            c = start
            for r in range(0, 10):
                if noise100(r, len(f) + start, 3401) < 35:
                    c = max(0, min(2, c + (1 if noise100(r, start, 3402) < 50 else -1)))
                put(crack, [SPINE.at(f, c, r)])
    for x, y in SPINE.cells(SIDES):
        if (x, y) not in crack.pixels and noise100(x, y, 3403) < 55:
            put(edge, (x, y))
    put(crack, SPINE.cells("top"))
    return [crack, vary(edge, 0.15, 3404)]


def withering_curse():
    # Black, dripping stains under the ribs: black stains hang from the low
    # faces of the ribs, and drip down the spine and the tail in runs of
    # uneven length.
    stain = Mark(DARK, alpha=235)
    put(stain, RIB.cells("bottom"))
    for f in ("front", "back"):
        x0, y0, w, h = RIB.faces[f]
        for c in range(w):
            put(stain, [(x0 + c, y0 + 1)])
            if noise100(c, 0, 3501) < 40:
                put(stain, [(x0 + c, y0)])
    for f in SIDES:
        for c in range(3):
            length = 4 + noise100(c, len(f), 3502) % 5
            for r in range(10 - length, 10):
                put(stain, [SPINE.at(f, c, r)])
            for r in range(0, 1 + noise100(c, len(f), 3504) % 4):
                put(stain, [TAIL.at(f, c, r)])
    put(stain, TAIL.cells("top"))
    return [vary(stain, 0.2, 3503)]


def soul_fire_aura():
    # Soul fire on the crowns of the three heads: the tops of the heads are
    # scorched a dark soul blue, with bright cracks. The flames are the gene
    # model soul_fire_aura_flames, which glows.
    scorch = Mark(SOUL_DARK, alpha=225)
    bright = Mark(SOUL, alpha=240)
    for b in (CENTER, SIDE_HEAD):
        for x, y in b.cells("top"):
            put(bright if noise100(x, y, 3601) < 25 else scorch, (x, y))
        for x, y in b.cells(SIDES, rows=(0,)):
            if noise100(x, y, 3602) < 60:
                put(scorch, (x, y))
    return [vary(scorch, 0.2, 3603), bright]


def soul_fire_aura_model():
    # Soul fire on the crowns: two crossed, flat sheets of soul flame on the
    # top of each head, at full light.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 8, 5, 0, lambda f, x, y: fire(x, y, 8, 5, 3604))
    paint_box(im, 0, 8, 6, 4, 0, lambda f, x, y: fire(x, y, 6, 4, 3605))
    parts = [
        {"bone": "center_head", "uv": [0, 0], "from": [-4, -9, 0], "size": [8, 5, 0], "glow": True},
        {"bone": "center_head", "uv": [0, 0], "from": [-4, -9, 0], "size": [8, 5, 0], "glow": True,
         "pivot": [0, -4, 0], "rotation": [0, 90, 0]},
    ]
    for bone in ("right_head", "left_head"):
        parts.append({"bone": bone, "uv": [0, 8], "from": [-4, -8, -1], "size": [6, 4, 0], "glow": True})
        parts.append({"bone": bone, "uv": [0, 8], "from": [-4, -8, -1], "size": [6, 4, 0], "glow": True,
                      "pivot": [-1, -4, -1], "rotation": [0, 90, 0]})
    save_model("soul_fire_aura_flames", im, parts)


def rending_charge():
    # Jagged bone spikes on the shoulders: the ends of the shoulders are
    # cracked, pale bone where the spikes grow. The spikes are the gene model
    # rending_charge_spikes.
    bone = Mark(BONE, alpha=220)
    for f in ("top", "front", "back"):
        x0, y0, w, h = SHOULDERS.faces[f]
        for c in list(range(0, 4)) + list(range(16, 20)):
            for r in range(h):
                if noise100(c, r + len(f), 3701) < 60:
                    put(bone, [(x0 + c, y0 + r)])
    put(bone, SHOULDERS.cells(("right", "left")))
    return [vary(bone, 0.2, 3702)]


def rending_charge_model():
    # Jagged bone spikes on the shoulders: three pale bone spikes on each end
    # of the shoulders, at uneven angles, each darker at its root.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 1, 6, 1, lambda f, x, y: "#F0EAD8" if y < 2 else BONE if y < 4 else "#8A8478")
    parts = []
    for x, z, rx, rz in ((-9.5, 0, -10, -30), (-7.5, 1, 15, -15), (-5.5, 0, -20, -5),
                         (8.5, 0, -10, 30), (6.5, 1, 15, 15), (4.5, 0, -20, 5)):
        parts.append({"bone": "shoulders", "uv": [0, 0], "from": [x, -2, z], "size": [1, 6, 1],
                      "pivot": [x + 0.5, 4, z + 0.5], "rotation": [rx, 0, rz]})
    save_model("rending_charge_spikes", im, parts)


def quake_birth():
    # A long, broken tail with dark gaps between the bones: the tail is a row
    # of worn bone pieces of uneven length, with black gaps between them. The
    # gaps are not straight: each one steps a row on one side.
    gap = Mark(DARK, alpha=245)
    bone = Mark("#B4AC9C", alpha=200)
    for f in SIDES:
        for c in range(3):
            for r in range(6):
                step = 1 if noise100(c, len(f), 3803) < 35 else 0
                put(gap if r in (2 + step, 4 + step) else bone, [TAIL.at(f, c, r)])
    put(bone, TAIL.cells("bottom"))
    for x, y in list(bone.pixels):
        if noise100(x, y, 3801) < 14:
            put(gap, (x, y))
    bone.pixels = {p: g for p, g in bone.pixels.items() if p not in gap.pixels}
    return [vary(bone, 0.25, 3802), gap]


def skeleton_host():
    # A ring of small skulls round the neck: a row of small, pale skulls on
    # the front, the top, and the back of the shoulders. Each skull is 2
    # pixels wide, with two dark eyes and a dark mouth.
    skull = Mark(BONE, alpha=240)
    eye = Mark(DARK, alpha=245)
    for f in ("front", "back"):
        x0, y0, w, h = SHOULDERS.faces[f]
        for c0 in range(1, 19, 3):
            put(skull, [(x0 + c0, y0), (x0 + c0 + 1, y0), (x0 + c0, y0 + 2), (x0 + c0 + 1, y0 + 2)])
            put(eye, [(x0 + c0, y0 + 1), (x0 + c0 + 1, y0 + 1)])
    x0, y0, w, h = SHOULDERS.faces["top"]
    for c0 in range(1, 19, 3):
        put(skull, [(x0 + c0, y0 + r) for r in range(3)] + [(x0 + c0 + 1, y0 + 1)])
    return [vary(skull, 0.12, 3901), eye]


def bone_command():
    # A crown of bone points on the middle head: the top of the center head
    # is pale bone where the crown sits. The points are the gene model
    # bone_command_crown.
    bone = Mark(BONE, alpha=220)
    x0, y0, w, h = CENTER.faces["top"]
    for c in range(w):
        for r in range(h):
            if c in (0, w - 1) or r in (0, h - 1) or noise100(c, r, 4001) < 25:
                put(bone, [(x0 + c, y0 + r)])
    for x, y in CENTER.cells(SIDES, rows=(0,)):
        put(bone, (x, y))
    return [vary(bone, 0.2, 4002)]


def bone_command_model():
    # A crown of bone points on the middle head: eight pale points of bone
    # stand round the top of the center head, of two heights, on a thin band.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    paint_box(im, 0, 0, 1, 4, 1, lambda f, x, y: "#F4EEDC" if y == 0 else BONE if y < 3 else "#9A9284")
    paint_box(im, 0, 8, 1, 2, 1, lambda f, x, y: "#F4EEDC" if y == 0 else BONE)
    paint_box(im, 0, 16, 9, 1, 9, lambda f, x, y: BONE if (x + y) % 3 else "#A8A090")
    parts = [{"bone": "center_head", "uv": [0, 16], "from": [-4.5, -5, -4.5], "size": [9, 1, 9], "inflate": 0.0}]
    for i, (x, z) in enumerate(((-4, -4), (-0.5, -4.5), (3, -4), (3.5, -0.5), (3, 3), (-0.5, 3.5), (-4, 3),
                                (-4.5, -0.5))):
        tall = i % 2 == 0
        parts.append({"bone": "center_head", "uv": [0, 0] if tall else [0, 8],
                      "from": [x, -9 if tall else -7, z], "size": [1, 4 if tall else 2, 1]})
    save_model("bone_command_crown", im, parts)


GENES = {
    "triple_volley": triple_volley, "seeker_skulls": seeker_skulls, "early_armor": early_armor,
    "soul_plating": soul_plating, "withering_curse": withering_curse, "soul_fire_aura": soul_fire_aura,
    "rending_charge": rending_charge, "quake_birth": quake_birth, "skeleton_host": skeleton_host,
    "bone_command": bone_command,
}
MODELS = {
    "seeker_skulls": (seeker_skulls_model, "seeker_skulls_fire"),
    "early_armor": (early_armor_model, "early_armor_shell"),
    "soul_fire_aura": (soul_fire_aura_model, "soul_fire_aura_flames"),
    "rending_charge": (rending_charge_model, "rending_charge_spikes"),
    "bone_command": (bone_command_model, "bone_command_crown"),
}
KEEP = (DARK, BONE, ASH, SOUL, SOUL_DARK, "#A8F4FF")


if __name__ == "__main__":
    write_species(GENES, MODELS, REGION_MAP, TEXTURES, "wither genes", depth=0.5, keep=KEEP)
