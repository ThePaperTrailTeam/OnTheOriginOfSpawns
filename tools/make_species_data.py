"""Write the family JSON, the gene JSON, and the lang keys of one species.

The tool reads the design file of the species and the engine docs table that
the Engine developer writes for it.

Usage: python3 tools/make_species_data.py <species> <engine docs table> [--write] [--skip "<gene>"]...

With --skip, the tool leaves out a gene of the design, for example a gene of a
later milestone.

Without --write, the tool only checks and prints the files. A file that
already exists must hold the same data, or the tool stops.
"""
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = ROOT + "/src/main/resources/data/originofspawns/originofspawns"
LANG = ROOT + "/src/main/resources/assets/originofspawns/lang/en_us.json"
GE = ROOT + "/src/main/java/io/github/stivengjekaj/originofspawns/definition/GeneEffect.java"

SHORT = {
    "speed": "minecraft:movement_speed",
    "max health": "minecraft:max_health",
    "damage": "minecraft:attack_damage",
    "follow range": "minecraft:follow_range",
    "armor": "minecraft:armor",
    "knockback resistance": "minecraft:knockback_resistance",
    "attack knockback": "minecraft:attack_knockback",
    "scale": "minecraft:scale",
    "flying speed": "minecraft:flying_speed",
    "jump": "minecraft:jump_strength",
}


def snake(name):
    return re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")


def rows(text, header_start):
    """Return the rows of each table whose header starts with header_start."""
    out = []
    lines = text.splitlines()
    i = 0
    while i < len(lines):
        if lines[i].startswith("| " + header_start + " |"):
            i += 2
            while i < len(lines) and lines[i].startswith("|"):
                out.append([c.strip() for c in lines[i].strip().strip("|").split("|")])
                i += 1
        i += 1
    return out


def num(s):
    s = s.strip()
    if s in ("true", "false"):
        return s == "true"
    if re.fullmatch(r"[+-]?\d+", s):
        return int(s)
    if re.fullmatch(r"[+-]?\d*\.\d+", s):
        return float(s)
    raise ValueError(s)


def value(s):
    s = s.strip()
    m = re.fullmatch(r"`([^`]*)`", s)
    if m:
        return m.group(1)
    return num(s)


def parse_effect(cell, types):
    """Return the effects of one cell (one for each tier) and their count."""
    cell = cell.strip()
    cell = cell.replace("bullet damage, ", "`damage_dealt_when`, `when` `always`, `hits` `projectile`, ")
    cell = cell.replace("spit damage, ", "`damage_dealt_when`, `when` `always`, `hits` `projectile`, ")
    cell = re.sub(r"^melee damage ", "`minecraft:attack_damage` ", cell)
    m = re.fullmatch(r"`attribute` `(minecraft:[a-z_]+)` ([+-]?[\d.]+) `([a-z_]+)`", cell)
    if m:
        return [{"type": "attribute", "attribute": m.group(1), "amount": num(m.group(2)),
                 "operation": m.group(3)}], 1
    m = re.fullmatch(r"`riders` with (.+)", cell)
    if m:
        lst, n = parse_effect(m.group(1), types)
        return [{"type": "riders", "effects": [e]} for e in lst], n
    toks = [t.strip() for t in cell.split(", ")]
    m = re.fullmatch(r"(?:`(minecraft:[a-z_]+)`|([a-z ]+)) ([+-][\d.]+)(?: `([a-z_]+)`)?", toks[0])
    if m and (m.group(1) or m.group(2) in SHORT):
        attr = m.group(1) or SHORT[m.group(2)]
        vals = [m.group(3)]
        op = m.group(4)
        for t in toks[1:]:
            mm = re.fullmatch(r"([+-][\d.]+)(?: `([a-z_]+)`)?", t)
            if not mm:
                raise ValueError("attribute tail: " + cell)
            vals.append(mm.group(1))
            op = mm.group(2) or op
        op = op or "add_multiplied_total"
        return [{"type": "attribute", "attribute": attr, "amount": num(v), "operation": op}
                for v in vals], len(vals)
    m = re.fullmatch(r"`([a-z_]+)`", toks[0])
    if not m:
        raise ValueError("no type: " + cell)
    typ = m.group(1)
    if typ not in types:
        raise ValueError("unknown type " + typ)
    fields = []
    if typ in ("damage_taken", "damage_dealt") and len(toks) >= 3 and (
            toks[1].startswith("`#") or toks[1].startswith("`minecraft:")):
        fields.append(["damage_types", [value(toks[1])]])
        fields.append(["multiplier", [num(t) for t in toks[2:]]])
    else:
        for t in toks[1:]:
            mm = re.fullmatch(r"`([a-z_]+)` (.+)", t)
            ma = re.fullmatch(r"(?:`(minecraft:[a-z_]+)`|([a-z ]+)) ([+-]?[\d.]+)(?: `([a-z_]+)`)?", t)
            if ma and not ma.group(1) and ma.group(2) not in SHORT:
                ma = None
            mt = re.fullmatch(r"([+-]?[\d.]+) `([a-z_]+)`", t)
            if ma:
                fields.append(["attribute", [ma.group(1) or SHORT[ma.group(2)]]])
                fields.append(["amount", [num(ma.group(3))]])
                fields.append(["operation", [ma.group(4) or "add_multiplied_total"]])
            elif mt:
                fields[-2][1].append(num(mt.group(1)))
                fields[-1][1][0] = mt.group(2)
            elif re.fullmatch(r"[+-]?[\d.]+", t) and fields and fields[-1][0] == "operation":
                fields[-2][1].append(num(t))
            elif mm:
                fields.append([mm.group(1), [value(mm.group(2))]])
            elif not fields and re.fullmatch(r"`minecraft:[a-z_]+`", t):
                fields.append(["effect", [value(t)]])
            elif fields:
                fields[-1][1].append(value(t))
            else:
                raise ValueError("field: " + t + " in " + cell)
    n = max([len(v) for _, v in fields] or [1])
    out = []
    for i in range(n):
        d = {"type": typ}
        for k, v in fields:
            if len(v) not in (1, n):
                raise ValueError("tier count: " + cell)
            d[k] = v[i] if len(v) == n else v[0]
        out.append(d)
    return out, n


def effects(cell, types):
    """A cell can hold more than one effect, joined with 'and' before a type or an attribute id."""
    cell = cell.replace(", and `", " and `")
    return [parse_effect(p, types) for p in re.split(r" and (?=`[a-z_]+`|`minecraft:[a-z_]+` [+-])", cell)]


def build(sp, design, docs, types, skip=()):
    """Return the files and the lang keys of the species."""
    spid = sp.replace("-", "_")
    fam_plural = re.findall(r"^### (.+)$",
                            design[design.index("## Major families"):design.index("## Pressures")], re.M)
    gene_rows = [g for g in rows(design, "Gene | Tags") if g[0] not in skip]
    minor = rows(design, "Minor family")
    hybrid = rows(design, "Hybrid")
    tag_to_plural = {}
    singulars = sorted({g[1].split(",")[0].strip() for g in gene_rows})
    for s in singulars:
        cands = [p for p in fam_plural if p.startswith(s[:-1] if s.endswith("y") else s) or p.startswith(s)]
        if len(cands) != 1:
            raise SystemExit(f"tag {s} matches {cands}")
        tag_to_plural[s] = cands[0]
    fam_id = {s: snake(s) for s in singulars}
    fam_doc = {r[0]: r for r in rows(docs, "Family")}
    gene_doc = {r[0]: r for r in rows(docs, "Gene | Gains")}
    assert set(fam_doc) == set(fam_plural), set(fam_doc) ^ set(fam_plural)
    assert set(gene_doc) == {g[0] for g in gene_rows}, set(gene_doc) ^ {g[0] for g in gene_rows}
    # A rare species has 10 genes, 2 in each family. The others have 15 to 30.
    assert (len(gene_rows) == 10 or 15 <= len(gene_rows) <= 30) and len(fam_plural) == 5
    # Each family has the same count of genes, or one family has more. The rabbit has 4 Shadecoat genes.
    per = len(gene_rows) // len(fam_plural)

    files = {}
    for s in singulars:
        r = fam_doc[tag_to_plural[s]]
        buffs, debuffs = effects(r[1], types), effects(r[2], types)
        tiers = []
        for i in range(3):
            def pick(lst):
                out = []
                for l, n in lst:
                    if n not in (1, 3):
                        raise ValueError(tag_to_plural[s] + " tiers")
                    out.append(l[i] if n == 3 else l[0])
                return out
            tiers.append({"buffs": pick(buffs), "debuffs": pick(debuffs)})
        files[f"{DATA}/family/{spid}/{fam_id[s]}.json"] = {"species": f"minecraft:{spid}", "tiers": tiers}

    lang = {}
    counts = {}
    for g in gene_rows:
        name, tags, pressure = g[0], g[1], g[2]
        tag = tags.split(",")[0].strip()
        counts[tag] = counts.get(tag, 0) + 1
        sub = re.search(r"sub (\w+)", tags)
        r = gene_doc[name]
        gains, downs = effects(r[1], types), effects(r[2], types)
        for l, n in gains + downs:
            assert n == 1, name
        d = {"species": f"minecraft:{spid}", "counters": "originofspawns:" + pressure.strip("`"),
             "family": f"originofspawns:{spid}/{fam_id[tag]}"}
        if sub:
            d["sub_family"] = f"originofspawns:{spid}/{fam_id[sub.group(1)]}"
        d["gains"] = [l[0] for l, n in gains]
        d["downsides"] = [l[0] for l, n in downs]
        files[f"{DATA}/gene/{snake(name)}.json"] = d
        lang[f"gene.originofspawns.{snake(name)}"] = name
    assert all(c >= per for c in counts.values()) and sum(counts.values()) == len(gene_rows), counts
    assert sum(1 for g in gene_rows if "sub" in g[1]) == 5

    for s in singulars:
        lang[f"family.originofspawns.{spid}.{fam_id[s]}"] = tag_to_plural[s]
    for m in minor:
        lang[f"family.originofspawns.{spid}.{fam_id[m[1]]}.{fam_id[m[2]]}"] = m[0]
    for h in hybrid:
        a, b = [x.strip() for x in h[1].split(" and ")]
        ia, ib = sorted([fam_id[a], fam_id[b]])
        lang[f"family.originofspawns.{spid}.{ia}.and.{ib}"] = h[0]
    assert len(minor) == 20 and len(hybrid) == 10
    return files, lang


def main():
    sp, docs_path = sys.argv[1], sys.argv[2]
    write = "--write" in sys.argv
    skip = [sys.argv[i + 1] for i, a in enumerate(sys.argv) if a == "--skip"]
    design = open(f"{ROOT}/design/species/{sp.replace('-', '_')}.md").read()
    docs = open(docs_path).read()
    types = set(re.findall(r'Map\.entry\("([a-z_]+)"', open(GE).read()))
    files, lang = build(sp, design, docs, types, skip)

    new, same = {}, 0
    for p, d in files.items():
        if os.path.exists(p):
            if json.load(open(p)) != d:
                raise SystemExit("a different file exists: " + p)
            same += 1
        else:
            new[p] = d
    ldata = json.loads(open(LANG).read())
    for k, v in lang.items():
        if k in ldata and ldata[k] != v:
            raise SystemExit(f"a different lang value exists: {k}")
    new_lang = {k: v for k, v in lang.items() if k not in ldata}
    print(f"files {len(files)} ({same} the same, {len(new)} new), lang {len(lang)} ({len(new_lang)} new)")
    if write:
        for p, d in new.items():
            os.makedirs(os.path.dirname(p), exist_ok=True)
            with open(p, "w") as f:
                f.write(json.dumps(d, indent="\t", ensure_ascii=False) + "\n")
        ldata.update(new_lang)
        with open(LANG, "w") as f:
            f.write(json.dumps(ldata, indent="\t", ensure_ascii=False) + "\n")
        print("written")


if __name__ == "__main__":
    main()
