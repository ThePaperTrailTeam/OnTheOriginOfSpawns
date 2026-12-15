"""Make the preview sheets of the milestone 10 blocks and items.

Usage: uv run --with pillow tools/preview_m10.py [jar] [case] [sequencer] [lab] [fossils] [world]

With no name, the script makes all the sheets. It writes to previews/m10/:
- <block>.png: for each model of the block, the 4 sides, the top, the
  item icon, and the block at 8 blocks in grayscale, as the brief says.
- fossils.png: all the fossil icons, in color and in grayscale.
- world.png: each block in the world, on a floor, next to its vanilla base
  block, in color and in grayscale.

"At 8 blocks" is 6 screen pixels for each texel: a block is 96 pixels high
on a screen of 1080 pixels with the default field of view of 70 degrees.

This script needs Pillow and the vanilla textures and models from a Loom
cache.
"""

import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont, ImageOps

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
sys.path.insert(0, TOOLS)

import render_block  # noqa: E402
from block_art import ASSETS, PLACE_UV, vanilla, vanilla_json  # noqa: E402

OUT = os.path.join(ROOT, "previews/m10")
BG = (150, 156, 160, 255)
AT_8 = 6
FONT = ImageFont.load_default(size=13)


def texture(ref):
    namespace, path = ref.split(":") if ":" in ref else ("minecraft", ref)
    if namespace == "minecraft":
        image = vanilla(path)
    else:
        image = Image.open(os.path.join(ASSETS, "textures", path + ".png")).convert("RGBA")
    # An animated texture is a strip. Its first frame is enough.
    if image.height > image.width:
        image = image.crop((0, 0, image.width, image.width))
    return image


def load_model(ref):
    """Return a block model with its parents merged, and its textures as images."""
    namespace, path = ref.split(":") if ":" in ref else ("minecraft", ref)
    if namespace == "originofspawns":
        with open(os.path.join(ASSETS, "models", path + ".json")) as f:
            data = json.load(f)
    else:
        data = vanilla_model(path)
    textures = {k: v["sprite"] if isinstance(v, dict) else v for k, v in data.get("textures", {}).items()}
    elements = data.get("elements")
    parent = data.get("parent")
    while parent and (elements is None or any(v.startswith("#") for v in textures.values())):
        parent_data = load_model(parent)[0]
        for key, value in parent_data.get("textures", {}).items():
            textures.setdefault(key, value["sprite"] if isinstance(value, dict) else value)
        if elements is None:
            elements = parent_data.get("elements")
        parent = parent_data.get("parent")
    for _ in range(4):
        textures = {k: textures.get(v[1:], v) if v.startswith("#") else v for k, v in textures.items()}
    data = dict(data, elements=elements or [], textures=textures)
    images = {k: texture(v) for k, v in textures.items() if not v.startswith("#")}
    return data, images


def vanilla_model(path):
    return vanilla_json("models/" + path)


def faces_of(ref, offset=(0, 0, 0), y_turn=0):
    data, images = load_model(ref)
    # A face with no uv takes the uv of its place on the block, as in the game.
    for element in data["elements"]:
        for side, face in element["faces"].items():
            face.setdefault("uv", PLACE_UV[side](element["from"], element["to"]))
    return render_block.model_faces(data, images, offset, y_turn)


def view(faces, yaw, pitch, scale):
    return render_block.render(faces, yaw, pitch, scale)


def gray(image):
    rgb = image.convert("RGB")
    out = ImageOps.grayscale(rgb).convert("RGBA")
    out.putalpha(image.getchannel("A"))
    return out


def row_sheet(rows, title=None):
    """Put rows of (label, image) on one sheet."""
    pad = 16
    width = max(sum(im.width + pad for _, im in row) for row in rows) + pad
    heights = [max(im.height for _, im in row) + 24 for row in rows]
    top = 24 if title else 0
    sheet = Image.new("RGBA", (width, sum(heights) + pad + top), BG)
    draw = ImageDraw.Draw(sheet)
    if title:
        draw.text((pad, 6), title, fill=(20, 20, 24), font=FONT)
    y = pad + top
    for row, h in zip(rows, heights):
        x = pad
        for label, im in row:
            sheet.alpha_composite(im, (x, y + (h - 24 - im.height)))
            draw.text((x, y + h - 20), label, fill=(20, 20, 24), font=FONT)
            x += im.width + pad
        y += h
    return sheet


def block_rows(models, icon=None):
    """The rows of a block sheet: for each model, 4 sides, the top, and at 8 blocks."""
    rows = []
    for label, ref in models:
        faces = faces_of(ref)
        row = [(f"{label} {side}", view(faces, yaw, 25, 10))
               for side, yaw in (("north", 0), ("east", 90), ("south", 180), ("west", 270))]
        row.append(("top", view(faces, 0, 90, 10)))
        row.append(("8 blocks", gray(view(faces, 30, 25, AT_8))))
        rows.append(row)
    if icon:
        rows.append([(name, im.resize((im.width * 8, im.height * 8), Image.NEAREST)) for name, im in icon]
                    + [(name + " gray", gray(im).resize((im.width * 8, im.height * 8), Image.NEAREST))
                       for name, im in icon])
    return rows


def save(sheet, name):
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, name + ".png")
    sheet.convert("RGB").save(path)
    print("wrote", path)


def icon_image(name):
    return Image.open(os.path.join(ASSETS, "textures/item", name + ".png")).convert("RGBA")


SHEETS = {}


def sheet(name):
    def wrap(fn):
        SHEETS[name] = fn
        return fn
    return wrap


@sheet("jar")
def jar_sheet():
    rows = block_rows([("empty", "originofspawns:block/specimen_jar"),
                       ("water", "originofspawns:block/specimen_jar_water")],
                      [(n, icon_image(n)) for n in ("specimen_jar", "specimen_jar_water", "specimen_jar_mob")])
    rows.append([("vanilla bottle", vanilla("item/glass_bottle").resize((128, 128), Image.NEAREST)),
                 ("vanilla water", water_bottle().resize((128, 128), Image.NEAREST))])
    save(row_sheet(rows, "specimen jar"), "specimen_jar")


def water_bottle():
    bottle = vanilla("item/potion").copy()
    overlay = vanilla("item/potion_overlay")
    tint = (56, 93, 198)
    for y in range(16):
        for x in range(16):
            r, g, b, a = overlay.getpixel((x, y))
            if a:
                bottle.putpixel((x, y), tuple(round(c * r / 255) for c in tint) + (255,))
    return bottle


def block_icon(ref):
    """The item icon of a block: the model in the standard block view of the GUI."""
    return view(faces_of(ref), 225 - 180, 30, 8)


@sheet("case")
def case_sheet():
    rows = block_rows([("case", "originofspawns:block/display_case")])
    icon = block_icon("originofspawns:block/display_case")
    rows.append([("item icon", icon), ("item icon gray", gray(icon))])
    save(row_sheet(rows, "display case"), "display_case")


@sheet("sequencer")
def sequencer_sheet():
    rows = block_rows([("idle", "originofspawns:block/sequencer"), ("working", "originofspawns:block/sequencer_on")])
    icon = block_icon("originofspawns:block/sequencer")
    rows.append([("item icon", icon), ("item icon gray", gray(icon))])
    save(row_sheet(rows, "sequencer"), "sequencer")


@sheet("lab")
def lab_sheet():
    rows = block_rows([("idle", "originofspawns:block/lab"), ("working", "originofspawns:block/lab_on")])
    icon = block_icon("originofspawns:block/lab")
    rows.append([("item icon", icon), ("item icon gray", gray(icon))])
    save(row_sheet(rows, "lab"), "lab")


@sheet("fossils")
def fossils_sheet():
    folder = os.path.join(ASSETS, "textures/item/fossil")
    names = sorted(n[:-4] for n in os.listdir(folder) if n.endswith(".png") and "_last" not in n
                   and "_boundary" not in n)
    rows, row = [], []
    for name in names:
        for kind in ("", "_last", "_boundary"):
            im = Image.open(os.path.join(folder, name + kind + ".png")).convert("RGBA")
            big = im.resize((64, 64), Image.NEAREST)
            row.append((name if not kind else "", big))
        for kind in ("", "_last", "_boundary"):
            im = Image.open(os.path.join(folder, name + kind + ".png")).convert("RGBA")
            row.append(("", gray(im).resize((32, 32), Image.NEAREST)))
        if len(row) >= 24:
            rows.append(row)
            row = []
    if row:
        rows.append(row)
    save(row_sheet(rows, "fossil icons: fossil, last, boundary, then the same in gray at 2x"), "fossils")


# Each block in the world, next to its vanilla base: (label, model, vanilla
# base model, the model state turns).
WORLD = []


@sheet("world")
def world_sheet():
    rows = []
    for label, model, base in WORLD:
        floor = []
        for x in range(-1, 1):
            for z in range(-1, 1):
                floor += faces_of("minecraft:block/smooth_stone", (x * 16, -16, z * 16))
        # The block stands to the left of the vanilla base in the view.
        scene = floor + faces_of(base, (-16, 0, 0)) + faces_of(model, (0, 0, 0))
        near = view(scene, 20, 25, 10)
        far = gray(view(scene, 20, 25, AT_8))
        rows.append([(label + " | vanilla base", near), ("8 blocks, gray", far),
                     ("16 blocks, gray", gray(view(scene, 20, 25, AT_8 / 2)))])
    save(row_sheet(rows, "milestone 10 blocks in the world, next to the vanilla base"), "world")


def main():
    names = [a for a in sys.argv[1:] if not a.startswith("-")] or list(SHEETS)
    # The world sheet goes last: it uses the blocks of the others.
    for name in sorted(names, key=lambda n: n == "world"):
        SHEETS[name]()


WORLD.append(("specimen jar (empty, water)", "originofspawns:block/specimen_jar", "minecraft:block/glass"))
WORLD.append(("display case", "originofspawns:block/display_case", "minecraft:block/dark_oak_planks"))
WORLD.append(("sequencer (working)", "originofspawns:block/sequencer_on", "minecraft:block/iron_block"))
WORLD.append(("lab (working)", "originofspawns:block/lab_on", "minecraft:block/polished_deepslate"))

if __name__ == "__main__":
    main()
