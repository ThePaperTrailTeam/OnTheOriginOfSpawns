"""Find the gene marks that are hard to read, by the value rule of art-guidelines.md.

Usage: uv run --with pillow python3 tools/check_mark_value.py [species ...]
(from the root of the repository)

The guidelines say: check the mark in grayscale, and if it disappears,
change its value. This script bakes each gene of each species in
tools/preview_genes.py on the vanilla texture, and compares the two
textures texel by texel:
- changed: the opaque texels whose color changes, with the same limit as
  tools/check_gene_art.py.
- in value: the changed texels whose luma changes by 24 or more of 255.
  These texels still show in grayscale.

A species with more than one vanilla texture (a coat, a color, an angry
face) counts with its worst texture.

The script prints 4 lists. A gene with a gene model is not in a list,
because the model reads by its shape.
- hue only: the mark changes texels, but none of them in value.
- low value: less than 35 percent of the changed texels change in value.
- small: fewer than 6 texels change in value.
- no mark: the gene changes no texel of the main texture. Some of these
  genes put their mark on another layer (wool, an outer layer, the wind of
  the breeze, the beak of the finch), which this script does not read.
"""
import collections
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import preview_genes as pg  # noqa: E402

VALUE_STEP = 24
LOW_SHARE = 0.35
SMALL = 6

# The textures of one species that preview_genes keeps under other names.
VARIANTS = ["axolotl", "bee", "cat", "chicken", "cow", "finch", "fox", "frog", "ghast", "horse", "iron_golem",
            "llama", "mooshroom", "panda", "parrot", "pig", "pufferfish", "rabbit", "sheep", "shulker", "strider",
            "tropical_fish", "wither", "wolf", "zombie_nautilus"]
# The species whose names start with the name of another species.
OWN = {"camel_husk", "skeleton_horse", "zombie_horse", "wither_skeleton", "cave_spider", "magma_cube",
       "zombie_villager", "zombified_piglin", "piglin_brute", "glow_squid", "elder_guardian", "polar_bear",
       "wandering_trader", "ender_dragon", "sulfur_cube"}


def species_of(name):
    if name in OWN:
        return name
    for variant in sorted(VARIANTS, key=len, reverse=True):
        if name == variant or name.startswith(variant + "_"):
            return variant
    return name


def luma(p):
    return 0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]


def differ(a, b):
    if a[3] == 0 and b[3] == 0:
        return False
    if (a[3] == 0) != (b[3] == 0):
        return True
    return sum(abs(a[i] - b[i]) for i in range(3)) > 12


def measure(name):
    """Yield (gene, changed, in value, has a model) for each gene of one texture."""
    adult_path, _, families, _, _ = pg.SPECIES[name]
    pg.set_mob(name)
    tex = pg.find_zombie_texture(adult_path).convert("RGBA")
    src = tex.load()
    opaque = [(x, y) for y in range(tex.height) for x in range(tex.width) if src[x, y][3]]
    for genes in families.values():
        for gene in genes:
            baked = pg.zombie(tex, [gene]).convert("RGBA").load()
            changed = value = 0
            for p in opaque:
                a, b = src[p], baked[p]
                if differ(a, b):
                    changed += 1
                    if (a[3] == 0) != (b[3] == 0) or abs(luma(a) - luma(b)) >= VALUE_STEP:
                        value += 1
            yield gene, changed, value, "model" in (pg.visual(gene) or {})


def main(only):
    worst = {}
    for name in sorted(pg.SPECIES):
        species = species_of(name)
        if only and species not in only:
            continue
        for gene, changed, value, model in measure(name):
            key = (species, gene)
            old = worst.get(key)
            if old is None or value < old[1] or (value == old[1] and changed > old[0]):
                worst[key] = (changed, value, model, name)
    hue, low, small, none = [], [], [], collections.defaultdict(list)
    for (species, gene), (changed, value, model, name) in sorted(worst.items()):
        if model:
            continue
        if changed == 0:
            none[species].append(gene)
        elif value == 0:
            hue.append((species, gene, changed, name))
        elif value < SMALL:
            small.append((species, gene, changed, value, name))
        elif value / changed < LOW_SHARE:
            low.append((species, gene, changed, value, name))
    print(f"{len(worst)} genes of {len({k[0] for k in worst})} species,"
          f" {sum(1 for v in worst.values() if v[2])} with a gene model")
    print(f"hue only ({len(hue)}): species, gene, changed texels, worst texture")
    for row in hue:
        print("  " + ", ".join(map(str, row)))
    print(f"low value ({len(low)}): species, gene, changed texels, texels in value, percent, worst texture")
    for species, gene, changed, value, name in sorted(low, key=lambda r: r[3] / r[2]):
        print(f"  {species}, {gene}, {changed}, {value}, {100 * value / changed:.0f}, {name}")
    print(f"small ({len(small)}): species, gene, changed texels, texels in value, worst texture")
    for row in sorted(small, key=lambda r: (r[3], r[0], r[1])):
        print("  " + ", ".join(map(str, row)))
    print(f"no mark on the main texture ({sum(len(v) for v in none.values())})")
    for species, genes in sorted(none.items()):
        print(f"  {species}: {' '.join(genes)}")


if __name__ == "__main__":
    main(set(sys.argv[1:]))
