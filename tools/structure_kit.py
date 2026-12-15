"""Build structure files from readable block grids, and draw their sheets.

The structure scripts of milestone 9 use this module. A script keeps its
layout as code: grids of letters, one grid for each layer, with a legend
that gives the block of each letter.

Structure
- set(x, y, z, block, nbt=None, **props) puts one block. A block name with
  no namespace is a vanilla block.
- layers(origin, layers, legend) puts grids of letters. layers is a list
  from the lowest layer up. Each layer is a list of rows from north (z 0)
  to south, and each row is a string from west (x 0) to east. A space or
  "." is no block. legend maps a letter to a block name, or to a tuple
  (name, props) or (name, props, nbt).
- write(path) writes the structure file. The size and the positions start
  at the lowest corner of the blocks, so a script can use any coordinates.
  "air" blocks are kept: they clear the place when the game puts the
  structure, unless its processor ignores air.

sheet(path, title, structures) draws a sheet: for each structure a top view
and 2 side views (from the south and from the east), all at the same scale,
so that two structures compare by size.
vanilla_structure(path) reads a vanilla structure file from the Loom cache,
for a comparison on a sheet.

This module needs Pillow, and the vanilla assets from a Loom cache for the
sheets.
"""

import glob
import io
import os
import zipfile

import nbt_io

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
DATA_VERSION = 5023


def block_id(name):
    return name if ":" in name else "minecraft:" + name


class Structure:
    def __init__(self):
        self.blocks = {}
        self.entities = []

    def set(self, x, y, z, block, nbt=None, **props):
        self.blocks[(x, y, z)] = (block_id(block), {k: str(v).lower() for k, v in props.items()}, nbt)

    def get(self, x, y, z):
        found = self.blocks.get((x, y, z))
        return found[0] if found else None

    def remove(self, x, y, z):
        self.blocks.pop((x, y, z), None)

    def fill(self, a, b, block, **props):
        for x in range(min(a[0], b[0]), max(a[0], b[0]) + 1):
            for y in range(min(a[1], b[1]), max(a[1], b[1]) + 1):
                for z in range(min(a[2], b[2]), max(a[2], b[2]) + 1):
                    self.set(x, y, z, block, **props)

    def layers(self, origin, layers, legend):
        ox, oy, oz = origin
        for dy, layer in enumerate(layers):
            for dz, row in enumerate(layer):
                for dx, ch in enumerate(row):
                    if ch in " .":
                        continue
                    entry = legend[ch]
                    if isinstance(entry, str):
                        self.set(ox + dx, oy + dy, oz + dz, entry)
                    else:
                        name, props = entry[0], entry[1]
                        nbt = entry[2] if len(entry) > 2 else None
                        self.set(ox + dx, oy + dy, oz + dz, name, nbt, **props)

    def bounds(self):
        xs = [p[0] for p in self.blocks]
        ys = [p[1] for p in self.blocks]
        zs = [p[2] for p in self.blocks]
        return (min(xs), min(ys), min(zs)), (max(xs), max(ys), max(zs))

    def normalized(self):
        """Return the blocks with the lowest corner at 0, 0, 0, and the size."""
        (x0, y0, z0), (x1, y1, z1) = self.bounds()
        blocks = {(x - x0, y - y0, z - z0): v for (x, y, z), v in self.blocks.items()}
        return blocks, (x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1)

    def structure(self):
        blocks, size = self.normalized()
        palette, index, out = [], {}, []
        for pos in sorted(blocks, key=lambda p: (p[1], p[2], p[0])):
            name, props, nbt = blocks[pos]
            key = (name, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {"id": name}
                if props:
                    entry["properties"] = dict(sorted(props.items()))
                palette.append(entry)
            block = {"pos": [nbt_io.Int(v) for v in pos], "state": nbt_io.Int(index[key])}
            if nbt:
                block["nbt"] = nbt
            out.append(block)
        return {"size": [nbt_io.Int(v) for v in size], "entities": self.entities, "blocks": out,
                "palette": palette, "DataVersion": nbt_io.Int(DATA_VERSION)}

    def write(self, path):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        nbt_io.write(path, self.structure())

    def counts(self):
        found = {}
        for name, _, _ in self.blocks.values():
            found[name] = found.get(name, 0) + 1
        return found


def chest(loot_table, facing="north", kind="chest"):
    """A chest or a barrel entry for a legend, with its loot table."""
    props = {"facing": facing}
    if kind == "chest":
        props["type"] = "single"
        props["waterlogged"] = "false"
    else:
        props["open"] = "false"
    return (kind, props, {"id": "minecraft:" + kind, "LootTable": loot_table})


def common_jar():
    caches = [os.path.expanduser("~/.gradle/caches/fabric-loom"), os.path.join(ROOT, ".gradle/loom-cache")]
    for cache in caches:
        for jar in sorted(glob.glob(os.path.join(cache, "**", "minecraft-common*.jar"), recursive=True)):
            return jar
    raise SystemExit("No Minecraft common jar. Run ./gradlew build first.")


def vanilla_structure(path):
    """Return the blocks of a vanilla structure file as {pos: (name, props)}."""
    with zipfile.ZipFile(common_jar()) as z:
        data = z.read(f"data/minecraft/structure/{path}.nbt")
    import gzip
    root = nbt_io.read_bytes(gzip.decompress(data)) if hasattr(nbt_io, "read_bytes") else None
    if root is None:
        import tempfile
        with tempfile.NamedTemporaryFile(suffix=".nbt", delete=False) as f:
            f.write(data)
            tmp = f.name
        root = nbt_io.read(tmp)
        os.unlink(tmp)
    if isinstance(root, tuple):
        root = root[1]
    palette = root["palettes"][0] if "palettes" in root else root["palette"]
    blocks = {}
    for b in root["blocks"]:
        entry = palette[b["state"]]
        blocks[tuple(b["pos"])] = (entry["id"], dict(entry.get("properties", {})))
    return blocks


def plain_blocks(structure):
    blocks, _ = structure.normalized()
    return {pos: (name, props) for pos, (name, props, _) in blocks.items()}


def sheet(path, title, items, scale=0.5):
    """Draw a top view and 2 side views of each item into one sheet.

    items is a list of (label, blocks) where blocks is {pos: (name, props)}.
    """
    from PIL import Image, ImageDraw, ImageFont
    import preview_study
    import render_block
    assets = preview_study.Assets()
    font = ImageFont.load_default(size=14)
    rows = []
    for label, blocks in items:
        blocks = {p: v for p, v in blocks.items() if v[0] not in ("minecraft:air", "minecraft:cave_air",
                                                                     "minecraft:structure_void")}
        faces = preview_study.structure_faces(assets, blocks)
        views = [("top", render_block.render(faces, 0, 90, scale)),
                 ("from the south", render_block.render(faces, 180, 12, scale)),
                 ("from the east", render_block.render(faces, 90, 12, scale)),
                 ("3/4", render_block.render(faces, 215, 35, scale))]
        rows.append((label, views))
    pad = 20
    width = max(sum(max(v.width, 110) + pad for _, v in views) for _, views in rows) + pad
    height = sum(max(v.height for _, v in views) + 70 for _, views in rows) + 40
    out = Image.new("RGBA", (width, height), (122, 160, 196, 255))
    draw = ImageDraw.Draw(out)
    draw.text((pad, 10), title, fill=(16, 20, 28), font=font)
    y = 36
    for label, views in rows:
        x = pad
        h = max(v.height for _, v in views)
        draw.text((x, y), label, fill=(16, 20, 28), font=font)
        for name, view in views:
            out.alpha_composite(view, (x, y + 20))
            draw.text((x, y + h + 24), name, fill=(16, 20, 28), font=font)
            x += max(view.width, 110) + pad
        y += h + 70
    os.makedirs(os.path.dirname(path), exist_ok=True)
    out.convert("RGB").save(path)
    return path
