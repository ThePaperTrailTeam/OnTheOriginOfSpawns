"""Changes the pressure that a gene counters, in the gene data and in the design.

The gene data is data/originofspawns/originofspawns/gene/<gene>.json. The
design row is in the gene table of design/species/<species>.md. The tool
changes the "counters" field and the Pressure column, and nothing else. It
stops if the pressure does not exist, or if it cannot find one design row.

Run it from the root of the repository, with pairs of a gene and a pressure:

    python3 tools/set_gene_counter.py night_trek night shade night

With --design-only, it changes only the design rows. With --data-only, it
changes only the gene data.
"""

import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, "src/main/resources/data/originofspawns/originofspawns")


def gene_id(name):
    """Returns the data id of a gene name of the design, for example "Night Trek" gives "night_trek"."""
    return re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")


def set_data(gene, pressure):
    path = os.path.join(DATA, "gene", gene + ".json")
    text = open(path, encoding="utf-8").read()
    old = json.loads(text)["counters"]
    new_text, count = re.subn(r'("counters"\s*:\s*)"[^"]*"', r'\1"originofspawns:%s"' % pressure, text, count=1)
    if count != 1:
        sys.exit("No counters field in " + path)
    json.loads(new_text)
    open(path, "w", encoding="utf-8").write(new_text)
    return old


def set_design(gene, pressure):
    found = []
    for path in sorted(glob.glob(os.path.join(ROOT, "design/species/*.md"))):
        lines = open(path, encoding="utf-8").read().split("\n")
        in_table = False
        for i, line in enumerate(lines):
            if line.startswith("| Gene | Tags | Pressure"):
                in_table = True
                continue
            if not line.startswith("|"):
                in_table = False
                continue
            if not in_table or line.startswith("|---"):
                continue
            cells = line.split("|")
            if len(cells) > 4 and gene_id(cells[1]) == gene and cells[3].strip().startswith("`"):
                cells[3] = " `%s` " % pressure
                lines[i] = "|".join(cells)
                found.append(path)
                open(path, "w", encoding="utf-8").write("\n".join(lines))
    if len(found) != 1:
        sys.exit("Found %d design rows for %s, not 1" % (len(found), gene))
    return os.path.relpath(found[0], ROOT)


def main(args):
    design = "--data-only" not in args
    data = "--design-only" not in args
    args = [arg for arg in args if not arg.startswith("--")]
    if not args or len(args) % 2:
        sys.exit(__doc__)
    for gene, pressure in zip(args[0::2], args[1::2]):
        if not os.path.exists(os.path.join(DATA, "pressure", pressure + ".json")):
            sys.exit("No pressure " + pressure)
        old = set_data(gene, pressure) if data else "-"
        where = set_design(gene, pressure) if design else "-"
        print("%s: %s -> originofspawns:%s (%s)" % (gene, old, pressure, where))


if __name__ == "__main__":
    main(sys.argv[1:])
