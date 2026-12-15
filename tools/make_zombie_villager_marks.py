"""Make the gene visuals of the zombie villager, from design/species/zombie_villager.md.

Usage: python3 tools/make_zombie_villager_marks.py (from the root of the repository)

The zombie villager uses the 30 genes of the villager. Its marks have the
same shapes as the marks of the villager (make_villager_marks.py), but they
take their colors from the zombie villager texture: a mark on the skin uses
the rotten greens of the skin, not the pink of a living villager. A mark on
the cloth or on metal keeps its color, and moves into the value range of the
zombie villager textures.

The visuals go to gene_visuals/zombie_villager/<gene>.json, and the patterns
to textures/gene_marks/zombie_villager/. The engine uses them in place of the
villager visuals when the mob is a zombie villager. They use the zombie
villager region map, which has the same layout as the villager map.
This script needs Pillow.
"""
import os

import make_gene_marks
import make_villager_marks as villager
from bred_marks import Mark, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/zombie_villager.png"
ROOT = "assets/minecraft/textures/entity/zombie_villager/"
PREFIX = "zombie_villager/"

# The tints of the villager marks on the skin, and the tint of each in the
# colors of the zombie villager. A pale mark is a pale, sick green. A red or
# brown mark is a dark, rotten brown. A green stain is a light lichen green,
# so that it shows on the green skin.
RECOLOR = {
    "#C8584A": "#4E2A26",  # Bulk Buyer: a flush of dark, bruised brown.
    "#E8D0BC": "#B8CC9C",  # Hide Away: the pale face.
    "#7A5444": "#33421F",  # Hide Away: the lines of worry.
    "#ECC8B0": "#B4C8A0",  # Hard Knocks: the scar.
    "#5A3028": "#2A361C",  # Hard Knocks: the seam.
    "#F0D4C0": "#BCD0A4",  # Second Chance: the healed skin.
    "#ECCCB8": "#B8CCA0",  # Tempered Steel: the burn scars.
    "#7A3E30": "#36441F",  # Tempered Steel: the rim of the scars.
    "#4E9A3A": "#B8C850",  # Green Thumb: the stains.
    "#6A4434": "#36442A",  # Haggler: the crease.
    "#B07A50": "#8AA060",  # Supple Leather: the knuckles.
    "#D8B49C": "#A8BC8C",  # Strange Tales: the lifted brow.
}

# A bruise on the noisy, green skin needs more cover than a flush on the
# smooth skin of a villager, so that it reads by value.
REALPHA = {"#C8584A": 1.3}


def textures():
    """Return the keys of the 7 zombie villager textures, with each type over the skin."""
    keys = []
    for name in villager.TYPES:
        key = "zombie_villager+" + name
        if key not in make_gene_marks._VANILLA:
            im = vanilla(ROOT + "zombie_villager.png").copy()
            typ = vanilla(ROOT + "type/" + name + ".png")
            if typ.height > typ.width:
                typ = typ.crop((0, 0, typ.width, typ.width))
            im.alpha_composite(typ)
            make_gene_marks._VANILLA[key] = im
        keys.append(key)
    return keys


def recolored(make):
    def run():
        marks = make()
        for mark in marks:
            if isinstance(mark, Mark):
                mark.alpha = min(255, round(mark.alpha * REALPHA.get(mark.tint, 1)))
                mark.tint = RECOLOR.get(mark.tint, mark.tint)
        return marks
    return run


GENES = {PREFIX + gene: recolored(make) for gene, make in villager.GENES.items()}
KEEP = tuple(villager.KEEP) + tuple(RECOLOR.values())


if __name__ == "__main__":
    os.makedirs(os.path.join(make_gene_marks.VISUAL_DIR, "zombie_villager"), exist_ok=True)
    os.makedirs(os.path.join(make_gene_marks.MARK_DIR, "zombie_villager"), exist_ok=True)
    # Remove the old patterns, so that no unused file stays.
    marks_dir = os.path.join(make_gene_marks.MARK_DIR, "zombie_villager")
    for old in os.listdir(marks_dir):
        os.remove(os.path.join(marks_dir, old))
    write_species(GENES, {}, REGION_MAP, textures(), "zombie villager genes", depth=0.5, keep=KEEP)
