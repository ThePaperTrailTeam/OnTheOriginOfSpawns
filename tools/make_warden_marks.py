"""Make the gene visuals of the warden, from design/species/warden.md.

Usage: python3 tools/make_warden_marks.py (from the root of the repository)

The warden texture is 128x128, and it uses the warden region map
(make_warden_region_map.py). It is a boss, so each gene has a big change
that reads at 32 blocks. Its glow layers (the tendrils, the heart, and the
spots) draw over the marks with their own textures, as in vanilla. The
parts:
- body, 18x21x11. Its front has the heart in columns 5 to 11 of rows 7 to
  15. Two flat rib cages, 9x21, sit in front of it, on the same pixels.
- head, 16x16x10. Its front has a dark mouth in rows 3 to 9. The two
  tendrils are flat, 16x16.
- arms, 8x28x8, each on its own pixels. legs, 6x13x6, each on its own
  pixels.
Each gene keeps to its own zone:
- The head. Deep Hearing has the high rows of the head sides and the top
  edges, round the tendrils. Keen Scent has the front, rows 10 to 14.
- The tendrils. Long Ear adds the gene model long_ear_tendrils.
- The chest. Wide Boom has the rib cages, and the gene model
  wide_boom_cracks, which glows. Double Boom has the gene model
  double_boom_soul, a second soul that glows, and a shade round it on the
  front of the body.
- The body. Deep Pulse has dark patches on the sides and the back.
- The legs. Trail Scent has veins on rows 0 to 8 of the legs, and the low
  rows of the body. Sculk Bloom has rows 8 to 12 and the bottoms.
- The arms. Burrow Ambush has rows 4 to 21. Bulwark Breaker has the fists,
  rows 22 to 27 and the bottoms.
Only the soul glows, as the design says: Double Boom and Wide Boom.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from bred_marks import Box, Mark, blob, noise100, put, vary, write_species
from make_husk_marks import paint_box, save_model

REGION_MAP = "originofspawns:textures/region/warden.png"
TEXTURES = ["assets/minecraft/textures/entity/warden/warden.png"]

BODY = Box(0, 0, 18, 21, 11)
RIBCAGE = Box(90, 11, 9, 21, 0)
HEAD = Box(0, 32, 16, 16, 10)
ARMS = (Box(44, 50, 8, 28, 8), Box(0, 58, 8, 28, 8))
LEGS = (Box(76, 48, 6, 13, 6), Box(76, 76, 6, 13, 6))
SIDES = ("right", "front", "left", "back")

PALE = "#D8E0D0"
DARK = "#04080A"
CYAN = "#3AE8F0"
SCULK = "#1E7A8A"
STONE = "#8A8C88"


def deep_hearing():
    # Pale, ridged grooves round the tendrils: pale, curved ridges sweep round
    # the high sides of the head, where the tendrils grow, each with a dark
    # groove under it. They are of uneven length, and they bend.
    ridge = Mark(PALE, alpha=230)
    groove = Mark(DARK, alpha=220)
    for f in ("right", "left"):
        x0, y0, w, h = HEAD.faces[f]
        for r0, c0, length in ((0, 0, 10), (3, 0, 10), (6, 1, 9), (9, 3, 7)):
            for k in range(length):
                c = c0 + k
                r = r0 + (k * k) // 18
                if c < w and noise100(c, r0 + len(f), 7103) < 92:
                    put(ridge, [(x0 + c, y0 + r)])
                    if noise100(c, r0, 7104) < 55:
                        put(ridge, [(x0 + c, y0 + r + 1)])
                    else:
                        put(groove, [(x0 + c, y0 + r + 1)])
    for c in range(16):
        for f in ("front", "back"):
            if c < 2 or c > 13:
                put(ridge, [HEAD.at(f, c, 1 + (c % 2))])
    groove.pixels = {p: g for p, g in groove.pixels.items() if p not in ridge.pixels}
    return [vary(ridge, 0.15, 7101), groove]


def keen_scent():
    # Dark, wide openings on the face: two wide, dark openings cross the low
    # face under the mouth, each with a wide, pale rim of torn skin round it.
    # The face is near black, so the rim carries the read. The openings wrap
    # round the front edge of the cheeks, so they also read from the side.
    hole = Mark(DARK, alpha=250)
    rim = Mark(PALE, alpha=235)
    for c0, c1 in ((0, 7), (9, 16)):
        for c in range(c0, c1):
            # The torn edges: the top and the bottom of each opening move up
            # and down from column to column.
            edge = c in (c0, c1 - 1)
            top = 11 + (1 if edge else 0) - (1 if noise100(c, 1, 7207) < 30 else 0)
            low = 13 + (0 if edge else 1) - (1 if noise100(c, 2, 7208) < 25 else 0)
            put(hole, [HEAD.at("front", c, r) for r in range(top, low + 1)])
            put(rim, [HEAD.at("front", c, top - 1), HEAD.at("front", c, top - 2)])
            if noise100(c, 8, 7205) < 45:
                put(rim, [HEAD.at("front", c, top - 3)])
            if low < 15:
                put(rim, [HEAD.at("front", c, low + 1)])
        for r in (11, 12, 13):
            for c in (c0 - 1, c1):
                if 0 <= c < 16 and noise100(c, r, 7209) < 80:
                    put(rim, [HEAD.at("front", c, r)])
    # The cheeks: each opening runs on over the front three columns of the
    # head side, and narrows to a slit.
    for c in range(3):
        rows = (11, 12, 13) if c < 2 else (12,)
        put(hole, [q for r in rows for q in HEAD.side(c, r)])
        put(rim, HEAD.side(c, rows[0] - 1) + HEAD.side(c, rows[-1] + 1))
        if c < 2:
            put(rim, HEAD.side(c, rows[0] - 2))
    rim.pixels = {q: g for q, g in rim.pixels.items() if q not in hole.pixels}
    return [hole, vary(rim, 0.25, 7202)]


def long_ear():
    # The branched tendrils are the gene model long_ear_tendrils.
    return []


def long_ear_model():
    # Long, branched tendrils: a long, flat branch grows on from the tip of
    # each tendril, up and out. Its stem curves, and short twigs leave it at
    # uneven heights. It is the dark teal of the tendril, with cyan tips. It
    # does not glow.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    stem = {y: 8 - y // 4 for y in range(16)}
    twigs = {(x, y) for y, x0, n in ((3, 4, 3), (7, 7, 3), (10, 2, 3), (13, 6, 2)) for x in range(x0, x0 + n)}

    def branch(f, x, y):
        on = x == stem[y] or x == stem[y] + 1 and y > 8 or (x, y) in twigs
        if not on:
            return None
        tip = y < 2 or (x, y) in {(4, 3), (9, 7), (2, 10), (7, 13)}
        return "#7AF4FF" if tip else "#1E6A78" if (x + y) % 3 else "#2A8A98"
    paint_box(im, 0, 0, 12, 16, 0, branch)
    parts = [
        {"bone": "right_tendril", "uv": [0, 0], "from": [-20, -12, 0.05], "size": [12, 16, 0]},
        {"bone": "left_tendril", "uv": [0, 0], "from": [8, -12, 0.05], "size": [12, 16, 0], "mirror": True},
    ]
    save_model("long_ear_tendrils", im, parts)


def trail_scent():
    # Sculk veins that run up from the feet: thin, dark teal veins with cyan
    # flecks climb the legs from the feet, branch, and reach the low body.
    vein = Mark(SCULK, alpha=240)
    fleck = Mark(CYAN, alpha=240)
    for leg in LEGS:
        for f in SIDES:
            x0, y0, w, h = leg.faces[f]
            for c0 in (1, 4):
                c = c0
                for r in range(h - 1, -1, -1):
                    if noise100(r, c0 + len(f), 7301) < 30:
                        c = max(0, min(w - 1, c + (1 if noise100(r, c0, 7302) < 50 else -1)))
                    put(vein, [(x0 + c, y0 + r)])
                    if noise100(c, r + len(f), 7303) < 25:
                        put(fleck, [(x0 + c, y0 + r)])
    for f in SIDES:
        x0, y0, w, h = BODY.faces[f]
        for c in range(0, w, 3):
            for r in range(h - 3 - noise100(c, len(f), 7304) % 4, h):
                put(vein, [(x0 + c + (r % 2), y0 + r)])
    vein.pixels = {p: g for p, g in vein.pixels.items() if p not in fleck.pixels}
    return [vein, fleck]


def double_boom():
    # A second soul in the rib cage, with its own glow: a dark shade marks
    # the place of the second soul on the front of the body, beside the
    # heart. The soul is the gene model double_boom_soul, which glows.
    shade = Mark(SCULK, alpha=220)
    for c, r in blob(13.5, 11.5, 2.4, 3.0, 7401):
        if 0 <= c < 18 and 0 <= r < 21:
            put(shade, [BODY.at("front", c, r)])
    return [vary(shade, 0.2, 7402)]


def double_boom_model():
    # The second soul: a round, flat soul of cyan light, with a pale core, in
    # front of the body beside the heart, at full light.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def soul(f, x, y):
        d = ((x - 4.5) ** 2 + (y - 5) ** 2) ** 0.5
        if d < 2.2:
            return "#E8FFFF"
        if d < 3.9:
            return CYAN
        if d < 5.2 and noise100(x, y, 7403) < 70:
            return "#1EA8C0"
        return None
    paint_box(im, 0, 0, 10, 11, 0, soul)
    # The soul is in front of the rib cages, so the ribs do not hide it.
    parts = [{"bone": "body", "uv": [0, 0], "from": [0, -8, -4.3], "size": [10, 11, 0], "glow": True,
              "inflate": 0.0}]
    save_model("double_boom_soul", im, parts)


def wide_boom():
    # Wide, cyan cracks across the ribs: cyan cracks cross the rib cages
    # from side to side. The light of the cracks is the gene model
    # wide_boom_cracks, which glows.
    crack = Mark(CYAN, alpha=245)
    for x, y in crack_cells():
        put(crack, (x, y))
    return [crack]


def crack_cells():
    out = []
    for f in ("front", "back"):
        x0, y0, w, h = RIBCAGE.faces[f]
        for r0 in (4, 9, 14):
            r = r0
            for c in range(w):
                if noise100(c, r0, 7501) < 30:
                    r += 1 if noise100(c, r0, 7502) < 50 else -1
                out.append((x0 + c, y0 + r))
    return out


def wide_boom_model():
    # The light of the cracks: flat sheets over the rib cages with the cyan
    # crack pixels, at full light.
    im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    for x, y in crack_cells():
        im.putpixel((x, y), (0x7A, 0xF4, 0xFF, 255))
    parts = [
        {"bone": "body", "uv": [90, 11], "from": [-9, -13, -4.2], "size": [9, 21, 0], "glow": True},
        {"bone": "body", "uv": [90, 11], "from": [0, -13, -4.2], "size": [9, 21, 0], "glow": True, "mirror": True},
    ]
    save_model("wide_boom_cracks", im, parts)


def deep_pulse():
    # Dark patches that hide the glowing spots: wide, black patches with
    # ragged edges over the sides and the back of the body, and over the
    # high arms, where the spots glow.
    patch = Mark(DARK, alpha=240)
    for f, cx, cy in (("right", 5, 6), ("left", 5, 12), ("back", 5, 6), ("back", 12, 14), ("front", 2, 17),
                      ("front", 15, 4)):
        x0, y0, w, h = BODY.faces[f]
        for c, r in blob(cx, cy, 3.4, 3.0, 7601 + cx + cy, rough=0.4):
            if 0 <= c < w and 0 <= r < h:
                put(patch, [(x0 + c, y0 + r)])
    for arm in ARMS:
        x0, y0, w, h = arm.faces["right"]
        for c, r in blob(4, 4, 3, 3, 7602, rough=0.4):
            if 0 <= c < w and 0 <= r < h:
                put(patch, [(x0 + c, y0 + r)])
    # A cold, blue-gray rim of scar round each patch, so that the patches
    # read on the dark body.
    rim = Mark("#4A6A74", alpha=230)
    have = set(patch.pixels)
    for x, y in list(have):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y + dy)
            if q not in have and noise100(q[0], q[1], 7604) < 75:
                put(rim, q)
    rim.pixels = {p: g for p, g in rim.pixels.items() if p[0] < 128 and p[1] < 128}
    return [vary(patch, 0.15, 7603), vary(rim, 0.2, 7605)]


def sculk_bloom():
    # Sculk growth on the legs and the feet: thick, dark teal sculk grows
    # over the low legs and the feet, with bright cyan buds, and its top edge
    # is ragged.
    sculk = Mark(SCULK, alpha=245)
    bud = Mark(CYAN, alpha=245)
    for leg in LEGS:
        for f in SIDES:
            x0, y0, w, h = leg.faces[f]
            for c in range(w):
                top = 6 + noise100(c, len(f), 7701) % 3
                for r in range(top, h):
                    put(sculk, [(x0 + c, y0 + r)])
        put(sculk, leg.cells("bottom"))
    for x, y in list(sculk.pixels):
        if noise100(x, y, 7702) < 28:
            put(bud, (x, y))
    sculk.pixels = {p: g for p, g in sculk.pixels.items() if p not in bud.pixels}
    return [vary(sculk, 0.2, 7703), bud]


def bulwark_breaker():
    # Thick, dark knuckles on the hands: the fists are black, with pale,
    # worn knuckles in a row across the front and the sides.
    fist = Mark(DARK, alpha=245)
    knuckle = Mark(PALE, alpha=230)
    for arm in ARMS:
        for f in SIDES:
            x0, y0, w, h = arm.faces[f]
            for c in range(w):
                for r in range(22, 28):
                    put(fist, [(x0 + c, y0 + r)])
            # Each knuckle is a worn bump of 1 to 3 pixels, at its own height.
            for c in range(0, w, 2):
                r = 22 + noise100(c, len(f), 7804) % 3
                shape = [(0, 0), (1, 0), (0, 1), (1, 1)][:2 + noise100(c, len(f), 7801) % 3]
                put(knuckle, [(x0 + c + dc, y0 + r + dr) for dc, dr in shape if c + dc < w])
        put(fist, arm.cells("bottom"))
    fist.pixels = {p: g for p, g in fist.pixels.items() if p not in knuckle.pixels}
    return [vary(fist, 0.15, 7802), vary(knuckle, 0.15, 7803)]


def burrow_ambush():
    # Long, worn arms with stone dust: gray stone dust covers the arms in
    # uneven drifts, thick on the outer sides, with pale grit and worn, pale
    # streaks down the length of the arm.
    dust = Mark(STONE, alpha=220)
    grit = Mark("#C8C8C0", alpha=230)
    for arm in ARMS:
        for f in SIDES:
            x0, y0, w, h = arm.faces[f]
            for c in range(w):
                for r in range(4, 22):
                    n = noise100(x0 + c, y0 + r, 7901)
                    share = 55 if f in ("right", "left") else 35
                    if n < share:
                        put(dust, [(x0 + c, y0 + r)])
                    elif n > 92:
                        put(grit, [(x0 + c, y0 + r)])
    return [vary(dust, 0.2, 7902), grit]


GENES = {
    "long_ear": long_ear, "deep_hearing": deep_hearing, "keen_scent": keen_scent, "trail_scent": trail_scent,
    "double_boom": double_boom, "wide_boom": wide_boom, "deep_pulse": deep_pulse, "sculk_bloom": sculk_bloom,
    "bulwark_breaker": bulwark_breaker, "burrow_ambush": burrow_ambush,
}
MODELS = {
    "long_ear": (long_ear_model, "long_ear_tendrils"),
    "double_boom": (double_boom_model, "double_boom_soul"),
    "wide_boom": (wide_boom_model, "wide_boom_cracks"),
}
KEEP = (PALE, DARK, CYAN, SCULK, STONE, "#C8C8C0", "#4A6A74")


def write_glow_masks():
    """Name the glow mask of Deep Pulse in its visual.

    The dark patches of Deep Pulse cover the glowing spots of the warden.
    Its first pattern, deep_pulse_0.png, has the pixels of the patches, so
    it is the glow mask too: the game clears the spot glow there. The key
    goes after "region_map", as the game files keep it.
    """
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                        "../src/main/resources/assets/originofspawns/gene_visuals/deep_pulse.json")
    with open(path) as f:
        visual = json.load(f)
    ordered = {"region_map": visual.pop("region_map"),
               "glow_mask": "originofspawns:textures/gene_marks/deep_pulse_0.png"}
    visual.pop("glow_mask", None)
    ordered.update(visual)
    with open(path, "w") as f:
        json.dump(ordered, f, indent="\t")
        f.write("\n")


if __name__ == "__main__":
    write_species(GENES, MODELS, REGION_MAP, TEXTURES, "warden genes", depth=0.5, keep=KEEP)
    write_glow_masks()
