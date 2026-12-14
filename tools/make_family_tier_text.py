"""Write the text of the buff and the debuff of each family tier to the lang file.

The tool reads the tier table of each major family in design/species/<species>.md.
It writes the keys family.originofspawns.<species>.<family>.tier<N>.buff and
.debuff. The notebook shows this text in place of the text that it builds from
the JSON.

Usage: python3 tools/make_family_tier_text.py [--write]

Without --write, the tool only checks the files and prints the count.
"""
import glob
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LANG = ROOT + "/src/main/resources/assets/originofspawns/lang/en_us.json"
FAMILIES = ROOT + "/src/main/resources/data/originofspawns/originofspawns/family"


def tier_rows(section):
    """Return {tier: (buff, debuff)} from the first tier table of a section."""
    out = {}
    for line in section.splitlines():
        m = re.match(r"\|\s*Tier (\d)\s*\|(.*)\|(.*)\|\s*$", line)
        if m:
            out[int(m.group(1))] = (m.group(2).strip(), m.group(3).strip())
    return out


def main():
    lang = json.load(open(LANG, encoding="utf-8"))
    new = {}
    for species_dir in sorted(glob.glob(FAMILIES + "/*")):
        sp = os.path.basename(species_dir)
        design_path = f"{ROOT}/design/species/{sp}.md"
        if not os.path.exists(design_path):
            continue
        design = open(design_path, encoding="utf-8").read()
        major = design[design.index("## Major families"):design.index("## Pressures")]
        sections = re.split(r"^### ", major, flags=re.M)[1:]
        by_name = {s.splitlines()[0].strip(): s for s in sections}
        for path in sorted(glob.glob(species_dir + "/*.json")):
            fam = os.path.basename(path)[:-5]
            name = lang.get(f"family.originofspawns.{sp}.{fam}")
            if name not in by_name:
                raise SystemExit(f"{sp}/{fam}: no design section named {name}")
            rows = tier_rows(by_name[name])
            if sorted(rows) != [1, 2, 3]:
                raise SystemExit(f"{sp}/{fam}: the tier table has tiers {sorted(rows)}")
            for tier, (buff, debuff) in rows.items():
                for part, text in (("buff", buff), ("debuff", debuff)):
                    key = f"family.originofspawns.{sp}.{fam}.tier{tier}.{part}"
                    if key in lang and lang[key] != text:
                        raise SystemExit(f"{key} differs: {lang[key]!r} and {text!r}")
                    if key not in lang:
                        new[key] = text
    print(f"new keys {len(new)}")
    if "--write" in sys.argv and new:
        lang.update(new)
        with open(LANG, "w", encoding="utf-8") as f:
            json.dump(lang, f, indent="\t", ensure_ascii=False)
            f.write("\n")
        print("written")


if __name__ == "__main__":
    main()
