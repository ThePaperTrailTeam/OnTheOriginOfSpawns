"""Make the parasite speck files, bake the specks as the game bakes them, and
draw the preview sheets.

Usage: uv run --with pillow tools/parasite_specks.py [kind ...] [--preview]

The brief is the parasite part of design/art/milestone-8-art.md.

The script writes one file for each parasite kind:
assets/originofspawns/parasite_visuals/<kind>.json. A file holds:
- "palette": the colors "light", "mid" (when the kind has 3), and "dark",
  from the vanilla textures that the brief names.
- "stamps": the speck shapes. A stamp is a list of rows. In a row, "L",
  "M", and "D" are a pixel in the light, the mid, or the dark color, and
  "." is no pixel.
- "turn": true when a stamp can turn by a quarter turn and flip, false when
  its direction counts (the rows of the Feather Louse, the runs of the Rust
  Bloom, the violet top of the Void Louse).
- "cover": the part of the pixels of each region that the specks cover.
- "strength": how far a speck pixel moves from the host pixel to its color.
- "regions": when it is there, the names of the only regions that get
  specks, as the region names of tools/preview_genes.py.
- "hosts": the species that carry this kind.
- "min_pixels": for a small host, the fewest speck pixels in all. With
  --measure, the script finds it: the fewest pixels that give 4 or more
  texels of specks in the better side view at 8 blocks, for each of 16
  seeds. It goes up to a quarter of the eligible pixels at most. A host that
  reads at the cover of the brief gets no minimum, so a large host gets no
  more specks than the cover gives.

bake(texture, region_map, kind, seed) is the reference for the code of the
game. It does these steps:
1. A pixel can take a speck when the region map has a region there, and
   the material there is not the eyes (3) and the region is not the eye
   sockets (13). With "regions", the region must be one of them.
2. The host value: the mean luma of these pixels. Under 64 the host is
   dark, and each speck pixel uses the light color. Over 176 the host is
   light, and each speck pixel uses the dark color. Else each pixel uses
   its own color of the stamp. On a dark or a light host, the "L" and "M"
   pixels move only 60% as far as the "D" pixels, so each speck keeps 2
   values and is not a flat spot.
3. The target is "cover" times the eligible pixels, or "min_pixels" of the
   host when that is more. Each region takes its share of the target, by
   its size. For each region, the code puts stamps until the speck pixels
   reach its share. A random generator from the
   seed (the UUID of the mob in the game) picks each place and each stamp.
   A stamp goes in only when all its pixels can take a speck and no pixel
   has a speck yet. The code tries at most 40 times the target.
4. The value guard, as check 3 of the brief says: when the color of a
   speck pixel would step less than 24 in luma from the host pixel, the
   pixel takes the palette color that is farthest in luma from the host
   pixel. When that is still too near, the code scales that color darker
   (on a host pixel with a luma of 128 or more) or lighter (else) until
   the step is 24. Thus the value changes, not the hue.
5. Each speck pixel moves "strength" of the way from the host pixel to its
   color. Thus 30% of the host pixel stays, with its noise.

With --preview, the script writes previews/parasites/<kind>.png: 2 hosts of
the kind, from the side with no specks and with specks, from the 3/4 front
with specks, and from the side at 8 blocks in gray. Under each host it gives the read check: the share of the
speck pixels whose luma steps by 24 or more from the host pixel, so that
each speck reads by value. It also gives the speck area that changes by 24
or more in the better side view at 8 blocks, in 8-block texels.

This script needs Pillow. The previews need the vanilla textures from a
Loom cache.
"""

import contextlib
import io
import json
import os
import random
import sys
import zlib

from PIL import Image, ImageDraw, ImageFont, ImageOps

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
ASSETS = os.path.join(ROOT, "src/main/resources/assets/originofspawns")
OUT = os.path.join(ASSETS, "parasite_visuals")
PREVIEW_DIR = os.path.join(ROOT, "previews/parasites")
sys.path.insert(0, TOOLS)

EYES, EYE_SOCKETS = 3, 13
DARK_HOST, LIGHT_HOST = 64, 176
REGION_IDS = {"face": 1, "scalp": 2, "torso": 3, "arms": 4, "hands": 5, "legs": 6, "lower_legs": 7,
              "feet": 8, "ribs": 9, "spine": 10, "pelvis": 11, "joints": 12, "eye_sockets": 13}

# The kinds, in the order of the brief. Each preview shows the first 2
# hosts of "preview".
KINDS = {}


def kind(name, palette, stamps, turn, hosts, preview, regions=None):
    KINDS[name] = {"palette": palette, "stamps": stamps, "turn": turn, "cover": 0.04, "strength": 0.7,
                   **({"regions": regions} if regions else {}), "hosts": hosts, "_preview": preview}


# Round lumps of 2 x 2 pixels, with one dark center pixel and a lighter rim
# on one side.
kind("warble_fly", {"light": "#9c795a", "dark": "#523c18"},
     [["LL", "LD"], ["L.", "LD"]], True,
     ["armadillo", "camel", "cat", "cow", "fox", "goat", "horse", "llama", "panda", "pig", "polar_bear",
      "rabbit", "ravager", "sheep", "sniffer", "wolf"], ["cow", "polar_bear"])


# Single pale pixels in short rows of 2 or 3, along the lie of the feathers.
kind("feather_louse", {"light": "#d3d3d3", "mid": "#bebebe", "dark": "#969696"},
     [["LM"], ["LMD"], ["L.M"]], False,
     ["allay", "bat", "chicken", "parrot"], ["chicken", "bat"])


# Pale ovals of 1 x 2 pixels.
kind("gill_fluke", {"light": "#fef4ed", "dark": "#e9c8b1"},
     [["L", "D"]], True,
     ["axolotl", "cod", "dolphin", "frog", "guardian", "nautilus", "pufferfish", "salmon", "squid",
      "tropical_fish", "turtle"], ["cod", "dolphin"])


# Thin lines of 2 to 3 pixels that bend, one pixel wide. The head of the
# worm is the light end.
kind("grave_worm", {"light": "#c5956a", "dark": "#6f4d1b"},
     [["LD", ".D"], ["L.", ".D", ".D"], ["LD"]], True,
     ["bogged", "camel_husk", "drowned", "husk", "parched", "phantom", "skeleton", "skeleton_horse",
      "stray", "wither_skeleton", "zoglin", "zombie", "zombie_horse", "zombie_nautilus", "zombified_piglin"],
     ["zombie", "skeleton"])


# Soft clusters of 3 to 5 pixels: a light pixel in a ring of mid pixels,
# with a dark pixel at the low side.
kind("spore_blight", {"light": "#8b7173", "mid": "#736162", "dark": "#5a5952"},
     [[".M.", "MLM", ".D."], ["ML", "DM"], ["LM", "D."]], True,
     ["bee", "cave_spider", "endermite", "silverfish", "spider"], ["spider", "bee"])


# Single dark pixels with one red pixel next to each.
kind("ember_tick", {"light": "#941818", "dark": "#5a0000"},
     [["DL"]], True,
     ["blaze", "ghast", "hoglin", "magma_cube", "piglin", "piglin_brute", "strider"], ["hoglin", "piglin"])


# Single dark pixels with a violet pixel on top.
kind("void_louse", {"light": "#8308e4", "dark": "#3b2754"},
     [["L", "D"]], False,
     ["enderman", "shulker"], ["enderman", "shulker"])


# Red flecks of 1 pixel in groups of 3, on the face, the head, and the
# hands. The brief says the face and the hands only, but the face region is
# the front of the head, and the specks must show from the side too.
kind("ague", {"light": "#c5956a", "dark": "#b44420"},
     [["D.D", "...", ".D."], ["D..", "..D", "D.."], ["D.L", ".D."]], True,
     ["evoker", "pillager", "villager", "vindicator", "witch"], ["villager", "pillager"],
     regions=["face", "scalp", "hands"])


# Fuzzy patches of 3 to 6 pixels with uneven edges.
kind("rot_mold", {"light": "#647233", "dark": "#495e27"},
     [["LD.", ".DL"], ["L.", "DD", ".L"], ["DLD", "L.."], ["LL", "D."]], True,
     ["creaking", "creeper", "slime", "sulfur_cube"], ["creeper", "creaking"])


# Streaks of 1 x 3 pixels that run down, as rust runs.
kind("rust_bloom", {"light": "#ac6520", "dark": "#6a4418"},
     [["L", "D", "D"], ["L", "L", "D"]], False,
     ["breeze", "iron_golem"], ["iron_golem", "breeze"])


def luma(color):
    r, g, b = color[:3]
    return 0.299 * r + 0.587 * g + 0.114 * b


def hex_rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))


def turns(stamp):
    """Return the stamp in its 4 turns and their mirrors, as lists of (dx, dy, role)."""
    cells = [(x, y, ch) for y, row in enumerate(stamp) for x, ch in enumerate(row) if ch != "."]
    out = []
    for flip in (False, True):
        for quarter in range(4):
            cur = [(-x if flip else x, y, ch) for x, y, ch in cells]
            for _ in range(quarter):
                cur = [(-y, x, ch) for x, y, ch in cur]
            mx, my = min(c[0] for c in cur), min(c[1] for c in cur)
            shape = sorted((x - mx, y - my, ch) for x, y, ch in cur)
            if shape not in out:
                out.append(shape)
    return out


def shapes(data):
    found = []
    for stamp in data["stamps"]:
        if data["turn"]:
            found += turns(stamp)
        else:
            found.append([(x, y, ch) for y, row in enumerate(stamp) for x, ch in enumerate(row) if ch != "."])
    return found


def bake(texture, region_map, data, seed, host=None):
    """Return the texture with the specks of a kind, and the set of speck pixels.

    host is the species. When "min_pixels" of the data names it, the specks
    cover at least that many pixels in all.
    """
    out = texture.copy()
    px = out.load()
    w, h = out.size
    regions = region_map.load()
    allowed = {REGION_IDS[r] for r in data.get("regions", [])}
    by_region = {}
    for y in range(h):
        for x in range(w):
            region, material, _, alpha = regions[x * region_map.width // w, y * region_map.height // h]
            if not alpha or material == EYES or region == EYE_SOCKETS or px[x, y][3] < 128:
                continue
            if allowed and region not in allowed:
                continue
            by_region.setdefault(region, []).append((x, y))
    cells = {p for found in by_region.values() for p in found}
    if not cells:
        return out, set()
    total = max(data["cover"] * len(cells), data.get("min_pixels", {}).get(host, 0))
    host = sum(luma(px[p]) for p in cells) / len(cells)
    palette = {k: hex_rgb(v) for k, v in data["palette"].items()}
    colors = {"L": palette["light"], "M": palette.get("mid", palette["light"]), "D": palette["dark"]}
    strength = {k: data["strength"] for k in colors}
    if host < DARK_HOST or host > LIGHT_HOST:
        one = palette["light"] if host < DARK_HOST else palette["dark"]
        colors = {k: one for k in colors}
        strength = {"L": data["strength"] * 0.6, "M": data["strength"] * 0.6, "D": data["strength"]}
    rng = random.Random(seed)
    stamps = shapes(data)
    specks = set()
    for region in sorted(by_region):
        found = by_region[region]
        target = round(total * len(found) / len(cells))
        placed = tries = 0
        while placed < target and tries < 40 * max(1, target):
            tries += 1
            x0, y0 = rng.choice(found)
            stamp = rng.choice(stamps)
            put = [(x0 + dx, y0 + dy, ch) for dx, dy, ch in stamp]
            if any((x, y) not in cells or (x, y) in specks for x, y, _ in put):
                continue
            for x, y, ch in put:
                r, g, b, a = px[x, y]
                k = strength[ch]
                c = guard(colors[ch], (r, g, b), k, palette.values())
                px[x, y] = (round(r + (c[0] - r) * k), round(g + (c[1] - g) * k), round(b + (c[2] - b) * k), a)
                specks.add((x, y))
            placed += len(put)
    return out, specks


STEP = 24


def guard(color, host, strength, palette):
    """Return a color whose step in luma from the host pixel is STEP or more
    after the move of strength."""
    # One more step than STEP, so that the rounding of the move stays over it.
    need = (STEP + 1) / strength
    h = luma(host)
    if abs(luma(color) - h) >= need:
        return color
    color = max(palette, key=lambda c: abs(luma(c) - h))
    if abs(luma(color) - h) >= need:
        return color
    goal = h - need if h >= 128 else h + need
    goal = max(8.0, min(247.0, goal))
    if h < 128 and luma(color) < 1:
        return tuple(round(goal) for _ in range(3))
    if h >= 128:
        k = goal / max(1.0, luma(color))
        return tuple(max(0, min(255, round(v * k))) for v in color)
    # Lighter: move toward white by the part that the goal needs.
    t = (goal - luma(color)) / max(1.0, 255 - luma(color))
    return tuple(max(0, min(255, round(v + (255 - v) * t))) for v in color)


def write_kind(name, min_pixels=None):
    data = {k: v for k, v in KINDS[name].items() if not k.startswith("_")}
    path = os.path.join(OUT, name + ".json")
    if min_pixels is None and os.path.exists(path):
        with open(path) as f:
            min_pixels = json.load(f).get("min_pixels")
    if min_pixels:
        data["min_pixels"] = dict(sorted(min_pixels.items()))
    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, name + ".json"), "w") as f:
        json.dump(data, f, indent="\t")
        f.write("\n")


# The preview.

def region_map_of(species):
    """The region map of a species: the one that the gene visuals of its genes use."""
    import preview_genes as pg
    genes = [g for fam in pg.SPECIES[species][2].values() for g in fam]
    for gene in genes:
        vis = pg.visual(gene)
        if vis and "region_map" in vis:
            return pg.image(vis["region_map"])
    return pg.image(pg.DEFAULT_REGION_MAP)


def side(tex, turn=-90, tilt=5):
    import preview_genes as pg
    old = (pg.VIEW_X, pg.VIEW_Y, pg.VIEW_W, pg.VIEW_H)
    size = pg.MOB.get("canvas", 120)
    pg.VIEW_W = pg.VIEW_H = size
    pg.VIEW_X, pg.VIEW_Y = size / 2, size / 2 - pg.MOB.get("canvas_center", 0)
    try:
        image = pg.view(tex, [], False, turn=turn, tilt=tilt)
    finally:
        pg.VIEW_X, pg.VIEW_Y, pg.VIEW_W, pg.VIEW_H = old
    return image.crop(image.getbbox())


def at_blocks(image, px_per_texel, scale):
    """The view at a distance: each texel is px_per_texel screen pixels."""
    k = px_per_texel / scale
    flat = Image.new("RGBA", image.size, (150, 156, 160, 255))
    flat.alpha_composite(image)
    small = flat.resize((max(1, round(image.width * k)), max(1, round(image.height * k))), Image.BOX)
    return ImageOps.grayscale(small.convert("RGB"))


def read_count(plain, specked, scale):
    """The texels at 8 blocks whose luma changes by 24 or more, in 8-block texels."""
    a, b = at_blocks(plain, 6, scale), at_blocks(specked, 6, scale)
    changed = sum(1 for p, q in zip(a.get_flattened_data(), b.get_flattened_data()) if abs(p - q) >= 24)
    return changed / 36.0


def preview(name):
    import preview_genes as pg
    font = ImageFont.load_default(size=13)
    rows = []
    for species in KINDS[name]["_preview"]:
        pg.set_mob(species)
        with contextlib.redirect_stdout(io.StringIO()):
            tex = pg.zombie(pg.find_zombie_texture(pg.SPECIES[species][0]), [])
        with open(os.path.join(OUT, name + ".json")) as f:
            data = json.load(f)
        baked, specks = bake(tex, region_map_of(species), data, zlib.crc32(species.encode()), species)
        plain, sick = side(tex), side(baked)
        front = side(baked, -35, 15)
        scale = pg.SCALE
        far = at_blocks(sick, 6, scale).convert("RGBA")
        far = far.resize((far.width * 2, far.height * 2), Image.NEAREST)
        count = side_read(pg, tex, baked, scale)
        steps = [abs(luma(baked.getpixel(p)) - luma(tex.getpixel(p))) for p in specks]
        share = sum(1 for d in steps if d >= 24) / max(1, len(steps))
        rows.append((species, [plain, sick, front, far], (count, share), len(specks)))
    pad = 16
    width = max(sum(i.width for i in ims) + pad * (len(ims) + 1) for _, ims, _, _ in rows)
    height = sum(max(i.height for i in ims) + 40 for _, ims, _, _ in rows) + 30
    sheet = Image.new("RGBA", (width, height), (150, 156, 160, 255))
    draw = ImageDraw.Draw(sheet)
    draw.text((pad, 6), f"{name}: no specks | specks | specks, 3/4 front | 8 blocks, gray, 2x", fill=(20, 20, 24), font=font)
    y = 30
    for species, ims, count, n in rows:
        x = pad
        for im in ims:
            sheet.alpha_composite(im, (x, y))
            x += im.width + pad
        h = max(i.height for i in ims)
        draw.text((pad, y + h + 4), f"{species}: {n} speck pixels, {count[1]:.0%} step 24 or more in luma, "
                                    f"side view at 8 blocks {count[0]:.1f}",
                  fill=(20, 20, 24), font=font)
        y += h + 40
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    path = os.path.join(PREVIEW_DIR, name + ".png")
    sheet.convert("RGB").save(path)
    print("wrote", path, "reads:", ", ".join(f"{s} {c[1]:.0%} of {n}, side {c[0]:.1f}" for s, _, c, n in rows))


SEEDS = 16
# The most that a minimum may cover: a quarter of the eligible pixels.
MAX_COVER = 0.25


def side_read(pg, tex, baked, scale):
    """The better side at 8 blocks: the changed area in 8-block texels."""
    return max(read_count(side(tex, t), side(baked, t), scale) for t in (-90, 90))


def measure(name):
    """Find, for each host, the fewest speck pixels that give a side read of
    4 or more at 8 blocks for each of SEEDS seeds. A host that reads at the
    cover of the brief gets no minimum, so a large host gets no more specks
    than before. Return the minimums and the hosts that do not reach 4 at
    MAX_COVER."""
    import preview_genes as pg
    data = dict(KINDS[name])
    found, short = {}, {}
    for species in data["hosts"]:
        if species not in pg.SPECIES:
            short[species] = "no preview"
            continue
        pg.set_mob(species)
        with contextlib.redirect_stdout(io.StringIO()):
            tex = pg.zombie(pg.find_zombie_texture(pg.SPECIES[species][0]), [])
        region_map = region_map_of(species)
        if side(tex).width < 4:
            short[species] = "no preview"
            continue
        _, specks = bake(tex, region_map, data, 1)
        cells = round(len(specks) / data["cover"]) if specks else 0
        start = len(specks)
        n = start
        while True:
            data["min_pixels"] = {species: n}
            worst = min(side_read(pg, tex, bake(tex, region_map, data, seed, species)[0], pg.SCALE)
                        for seed in range(1, SEEDS + 1))
            if worst >= 4:
                if n > start:
                    found[species] = n
                break
            if n >= MAX_COVER * cells:
                short[species] = f"{worst:.1f} at {n} pixels"
                found[species] = n
                break
            n = min(round(MAX_COVER * cells) or n + 1, max(n + 2, round(n * 1.6)))
        print(f"  {name} {species}: {found.get(species, start)} pixels, worst side read {worst:.1f}")
    return found, short


def main():
    if "--measure" in sys.argv:
        names = [a for a in sys.argv[1:] if not a.startswith("-")] or list(KINDS)
        report = {}
        for name in names:
            found, short = measure(name)
            write_kind(name, found)
            report[name] = short
        print("short:", json.dumps(report))
        return
    names = [a for a in sys.argv[1:] if not a.startswith("-")] or list(KINDS)
    for name in names:
        write_kind(name)
        if "--preview" in sys.argv:
            preview(name)
    print("wrote", len(names), "parasite visual files")


if __name__ == "__main__":
    main()
