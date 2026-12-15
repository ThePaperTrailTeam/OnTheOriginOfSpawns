"""Find the strength of the faded mark of each vestigial gene, and write it.

Usage: uv run --with pillow tools/make_vestigial_strength.py [--preview]

The brief is the vestigial part of design/art/milestone-8-art.md. A
vestigial gene shows its mark at 35% of its strength: each changed pixel
moves 35% of the way from the host pixel to the mark pixel. The faded mark
must read at 4 blocks. When it does not, the brief lets one mark go up to
45%.

The read test at 4 blocks: a texel is 12 screen pixels there, so one texel
has the screen area of 4 texels at 8 blocks. The mark reads when 4 or more
of its texture pixels step by 24 or more in luma after the fade. The script
bakes each gene on the first texture of its species, as
tools/preview_genes.py does, and counts these pixels at 35% and at 45%.

The script writes assets/originofspawns/vestigial_strength.json:
- "default": 0.35.
- "genes": each gene whose mark does not read at 35%, with 0.45.
- "faint": the genes that do not read at 45% either. They keep 0.45. Their
  marks are soft shifts of value by design.
A gene with no texture mark (a model part only, or a glow only) shows
nothing when it is vestigial, so it is not in the file.

With --preview, it writes previews/vestigial.png: 3 species with one gene
each, at full strength and at the faded strength, close up and at 4 blocks
in gray.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import contextlib
import io
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont, ImageOps

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
sys.path.insert(0, TOOLS)

OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/vestigial_strength.json")
FAMILY_DIR = os.path.join(ROOT, "src/main/resources/data/originofspawns/originofspawns/family")
PREVIEW = os.path.join(ROOT, "previews/vestigial.png")
DEFAULT, RAISED = 0.35, 0.45
STEP, PIXELS = 24, 4
# The 3 species of the preview, and a gene of each.
SAMPLES = [("zombie", "cinder"), ("cow", "oxhide"), ("wolf", "moon_howl")]


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def fade(plain, baked, strength):
    out = plain.copy()
    a, b, o = plain.load(), baked.load(), out.load()
    for y in range(plain.height):
        for x in range(plain.width):
            p, q = a[x, y], b[x, y]
            o[x, y] = tuple(round(p[i] + (q[i] - p[i]) * strength) for i in range(3)) + (q[3],)
    return out


def textures(pg, species, gene):
    pg.set_mob(species)
    with contextlib.redirect_stdout(io.StringIO()):
        raw = pg.find_zombie_texture(pg.SPECIES[species][0])
        return pg.zombie(raw, []), pg.zombie(raw, [gene] if gene else [])


def reads(plain, baked):
    steps = [abs(luma(p) - luma(q)) for p, q in zip(plain.get_flattened_data(), baked.get_flattened_data())
             if p[3] >= 128 and q[3] >= 128]
    return {s: sum(1 for d in steps if d * s >= STEP) for s in (1.0, DEFAULT, RAISED)}


def measure():
    import preview_genes as pg
    found = {}
    for species in sorted(os.listdir(FAMILY_DIR)):
        if species not in pg.SPECIES:
            continue
        pg.set_mob(species)
        with contextlib.redirect_stdout(io.StringIO()):
            raw = pg.find_zombie_texture(pg.SPECIES[species][0])
            plain = pg.zombie(raw, [])
        for gene in dict.fromkeys(g for fam in pg.SPECIES[species][2].values() for g in fam):
            if gene in found:
                continue
            vis = pg.visual(gene)
            if not vis or not vis.get("layers"):
                found[gene] = None
                continue
            with contextlib.redirect_stdout(io.StringIO()):
                baked = pg.zombie(raw, [gene])
            found[gene] = reads(plain, baked)
    return found


def write(found):
    marks = {g: r for g, r in found.items() if r and r[1.0] > 0}
    raised = sorted(g for g, r in marks.items() if r[DEFAULT] < PIXELS)
    faint = sorted(g for g in raised if marks[g][RAISED] < PIXELS)
    data = {"default": DEFAULT, "genes": {g: RAISED for g in raised}, "faint": faint}
    with open(OUT, "w") as f:
        json.dump(data, f, indent="\t")
        f.write("\n")
    print(f"{len(found)} genes, {len(marks)} with a texture mark: {len(marks) - len(raised)} read at 35%, "
          f"{len(raised) - len(faint)} read at 45%, {len(faint)} do not read at 45%")


def at_blocks(image, px, scale):
    flat = Image.new("RGBA", image.size, (150, 156, 160, 255))
    flat.alpha_composite(image)
    k = px / scale
    small = flat.resize((max(1, round(image.width * k)), max(1, round(image.height * k))), Image.BOX)
    return ImageOps.grayscale(small.convert("RGB")).convert("RGBA")


def preview():
    import preview_genes as pg
    from parasite_specks import side
    with open(OUT) as f:
        data = json.load(f)
    font = ImageFont.load_default(size=13)
    rows = []
    for species, gene in SAMPLES:
        plain, baked = textures(pg, species, gene)
        strength = data["genes"].get(gene, data["default"])
        faded = fade(plain, baked, strength)
        views = [side(t, -35, 15) for t in (plain, baked, faded)]
        far = [at_blocks(v, 12, pg.SCALE) for v in views]
        rows.append((f"{species}, {gene}: none | full | faded at {strength:.0%} | the same at 4 blocks, gray",
                     views + far))
    pad = 16
    width = max(sum(i.width for i in ims) + pad * (len(ims) + 1) for _, ims in rows)
    height = sum(max(i.height for i in ims) + 34 for _, ims in rows) + pad
    sheet = Image.new("RGBA", (width, height), (150, 156, 160, 255))
    draw = ImageDraw.Draw(sheet)
    y = pad
    for label, ims in rows:
        draw.text((pad, y), label, fill=(20, 20, 24), font=font)
        x = pad
        for im in ims:
            sheet.alpha_composite(im, (x, y + 18))
            x += im.width + pad
        y += max(i.height for i in ims) + 34
    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    sheet.convert("RGB").save(PREVIEW)
    print("wrote", PREVIEW)


def main():
    write(measure())
    if "--preview" in sys.argv:
        preview()


if __name__ == "__main__":
    main()
