"""Counts the content of the mod from its data, and writes the counts row of the README.

The counts are:
- species: the entity types that one gene or more can go to;
- genes: the gene files;
- families: the family files;
- named family mixes: 20 minor families and 10 hybrids for each set of families. Some species share a set, for example the horse and the mule;
- causes of death: the pressure files;
- biome pools for each species: the biome categories;
- possible gene mixes: for each species, the sets of 1 to 5 of its genes, because a mob carries 5 genes at most.

Run it from the root of the repository:

    python3 tools/count_content.py           # prints the counts
    python3 tools/count_content.py --write   # also writes the row of README.md and the counts of the store text
"""

import glob
import json
import math
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src/main/resources/data/originofspawns/originofspawns")
MAX_GENES = 5
MINOR_FAMILIES = 20
HYBRIDS = 10
BIOME_CATEGORIES = 6


def species_of(gene):
    species = gene["species"]
    return [species] if isinstance(species, str) else species


def counts():
    genes = [json.load(open(path)) for path in sorted(glob.glob(os.path.join(DATA, "gene/*.json")))]
    per_species = {}
    for gene in genes:
        for species in species_of(gene):
            per_species[species] = per_species.get(species, 0) + 1
    families = len(glob.glob(os.path.join(DATA, "family/*/*.json")))
    family_sets = len(glob.glob(os.path.join(DATA, "family/*/")))
    pressures = len(glob.glob(os.path.join(DATA, "pressure/*.json")))
    mixes = sum(sum(math.comb(n, k) for k in range(1, MAX_GENES + 1)) for n in per_species.values())
    return {
        "species": len(per_species),
        "genes": len(genes),
        "families": families,
        "named family mixes": family_sets * (MINOR_FAMILIES + HYBRIDS),
        "causes of death": pressures,
        "biome pools for each species": BIOME_CATEGORIES,
        "possible gene mixes": mixes,
        "per species": per_species,
    }


def write(found):
    path = os.path.join(ROOT, "README.md")
    text = open(path, encoding="utf-8").read()
    names = ["species", "genes", "families", "named family mixes", "causes of death",
             "biome pools for each species", "possible gene mixes"]
    row = "| " + " | ".join(f"{found[name]:,}" for name in names) + " |"
    header = "| " + " | ".join(names) + " |"
    pattern = re.compile(r"^\| [\d,]+( \| [\d,]+){6} \|\n(\|:---:)+\|\n" + re.escape(header), re.M)
    if not pattern.search(text):
        sys.exit("No counts row in README.md")
    text = pattern.sub(row + "\n" + "|:---:" * len(names) + "|\n" + header, text, count=1)
    open(path, "w", encoding="utf-8").write(text)
    store = os.path.join(ROOT, "docs/store-description.md")
    text = open(store, encoding="utf-8").read()
    labels = {"species": "species", "genes": "genes", "families": "families", "named family mixes": "named family mixes",
              "causes of death": "causes of death", "possible gene mixes": "possible gene mixes"}
    for name, label in labels.items():
        text, changed = re.subn(r"\*\*[\d,]+\*\* " + label + r"\b", f"**{found[name]:,}** {label}", text, count=1)
        if changed != 1:
            sys.exit(f"No count of {name} in docs/store-description.md")
    open(store, "w", encoding="utf-8").write(text)


def main(args):
    found = counts()
    for name, value in found.items():
        if name != "per species":
            print(f"{name}: {value:,}")
    sizes = {}
    for species, number in found["per species"].items():
        sizes.setdefault(number, []).append(species.split(":")[1])
    for number in sorted(sizes):
        print(f"{len(sizes[number])} species with {number} genes: {', '.join(sorted(sizes[number]))}")
    if "--write" in args:
        write(found)
        print("Wrote README.md and docs/store-description.md")


if __name__ == "__main__":
    main(sys.argv[1:])
