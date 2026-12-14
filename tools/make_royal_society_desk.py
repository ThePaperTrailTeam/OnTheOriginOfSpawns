"""Make the Royal Society desk: its textures, its block model, its
blockstate, and its item model.

Usage: uv run --with pillow tools/make_royal_society_desk.py [--preview]

The desk is a writing desk of dark oak, in the style of the cartography
table and the lectern. Its front faces north in the model, as the front of
the lectern does, and the blockstate turns it for each facing.
On the desk are an open book, a sheet of paper, a spyglass, and an ink pot
with a quill.

The textures start from the vanilla dark oak planks, paper, book, and
spyglass, so that they keep the palette and the noise of vanilla.
- royal_society_desk_top.png: the top, with a green leather inlay.
- royal_society_desk_side.png: a side panel in a frame.
- royal_society_desk_front.png: the north face of the desk: the left legs
  and the cabinet with two drawers.
- royal_society_desk_items.png: the things on the desk, in parts:
  rows 0 to 7: the two pages of the book;
  rows 8 and 9: the leather of the book;
  rows 10 and 11: the tube of the spyglass, its lens, and its eyepiece;
  rows 12 to 15: the paper, the ink pot, and the quill.

With --preview, the script writes previews/royal_society/desk.png: the
desk from 4 sides, and the item.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import contextlib
import io
import json
import os
import random
import sys

from PIL import Image, ImageDraw, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
ASSETS = os.path.join(ROOT, "src/main/resources/assets/originofspawns")
NAME = "royal_society_desk"
PREVIEW_DIR = os.path.join(ROOT, "previews/royal_society")


def vanilla(path):
    sys.path.insert(0, TOOLS)
    import preview_genes
    with contextlib.redirect_stdout(io.StringIO()):
        return preview_genes.find_zombie_texture("assets/minecraft/textures/" + path + ".png")


def clamp(v):
    # No pure black and no pure white, as the art guidelines say.
    return max(8, min(248, int(round(v))))


def shade(color, amount):
    """Lighter toward yellow, darker toward purple, as the art guidelines say."""
    r, g, b = color[:3]
    if amount >= 0:
        return (clamp(r + amount), clamp(g + amount * 0.92), clamp(b + amount * 0.6))
    d = -amount
    return (clamp(r - d * 0.9), clamp(g - d * 1.05), clamp(b - d * 0.75))


def opaque(image, x, y, color):
    image.putpixel((x, y), tuple(color[:3]) + (255,))


def top_texture(planks):
    """The top: a rim of dark oak, and an inlay of green leather with a gold line."""
    image = planks.copy()
    rng = random.Random(21)
    leather = (58, 84, 50)
    for y in range(2, 14):
        for x in range(2, 14):
            # Light from the north edge, a little darker to the south.
            amount = rng.uniform(-5, 5) - (y - 2) * 0.8
            opaque(image, x, y, shade(leather, amount))
    gold = (196, 156, 62)
    for i in range(2, 14):
        for x, y in ((i, 2), (i, 13), (2, i), (13, i)):
            opaque(image, x, y, shade(gold, -14 if y == 13 or x == 13 else 4))
    # The shadow of the rim on the inlay.
    for i in range(3, 13):
        opaque(image, i, 3, shade(image.getpixel((i, 3)), -10))
        opaque(image, 3, i, shade(image.getpixel((3, i)), -8))
    return image


def frame(image, x1, y1, x2, y2, light=10, dark=-22):
    """Draw a raised frame: light on the top and the left, dark on the bottom and the right."""
    for x in range(x1, x2 + 1):
        opaque(image, x, y1, shade(image.getpixel((x, y1)), light))
        opaque(image, x, y2, shade(image.getpixel((x, y2)), dark))
    for y in range(y1, y2 + 1):
        opaque(image, x1, y, shade(image.getpixel((x1, y)), light * 0.6))
        opaque(image, x2, y, shade(image.getpixel((x2, y)), dark))


def side_texture(planks):
    """A side: a panel of dark oak in a frame, with a dark gap under the top."""
    image = planks.copy()
    frame(image, 0, 0, 15, 15, 8, -24)
    frame(image, 2, 5, 13, 13, -14, 8)
    # The top edge of the desk is a lighter board.
    for x in range(16):
        for y in range(1, 4):
            opaque(image, x, y, shade(planks.getpixel((x, y + 4)), 6 if y == 1 else 0))
        opaque(image, x, 4, shade(planks.getpixel((x, 4)), -30))
    return image


def front_texture(planks):
    """The north face. u 1 to 7 is the cabinet, which has two drawers.

    The model maps the north face of a part from x a to x b, y c to y d to
    u 16 - b to 16 - a and v 16 - d to 16 - c.
    """
    image = side_texture(planks)
    brass = (214, 170, 72)
    # The cabinet: u 1 to 7, v 4 to 16.
    frame(image, 1, 4, 6, 15, 8, -26)
    for top, bottom in ((5, 9), (10, 14)):
        frame(image, 2, top, 5, bottom, 10, -24)
        opaque(image, 3, (top + bottom) // 2, shade(brass, 10))
        opaque(image, 4, (top + bottom) // 2, shade(brass, -26))
    return image


def items_texture(paper, book, spyglass):
    """The parts of the things on the desk, from the vanilla palette."""
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rng = random.Random(5)
    # The vanilla paper is near white. A small shade keeps it off pure white.
    page = shade(paper.getpixel((7, 8))[:3], -10)
    # The two pages, rows 0 to 7. Faded lines of writing on every other row.
    for y in range(8):
        for x in range(16):
            color = shade(page, rng.uniform(-3, 3) - (6 if x in (7, 8) else 0))
            if y % 2 == 1 and 1 <= y <= 6 and x not in (0, 7, 8, 15) and rng.random() < 0.55:
                color = shade(page, -42 + rng.uniform(-6, 6))
            opaque(image, x, y, color)
    # The leather of the book, rows 8 and 9, from the vanilla book.
    cover = book.getpixel((5, 6))[:3]
    for x in range(16):
        opaque(image, x, 8, shade(cover, 8 + rng.uniform(-4, 4)))
        opaque(image, x, 9, shade(cover, -12 + rng.uniform(-4, 4)))
    # The spyglass, rows 10 and 11: the tube (u 0 to 7), the lens (8 to 11),
    # and the eyepiece (12 to 15).
    copper = (196, 112, 62)
    for x in range(8):
        opaque(image, x, 10, shade(copper, 18 - x))
        opaque(image, x, 11, shade(copper, -20 - x))
    for x in range(8, 12):
        opaque(image, x, 10, (118, 196, 210))
        opaque(image, x, 11, (70, 132, 160))
    for x in range(12, 16):
        opaque(image, x, 10, (82, 64, 58))
        opaque(image, x, 11, (52, 42, 46))
    # The paper with writing (u 0 to 7), the ink pot (8 to 11), and the
    # quill (12 to 15), rows 12 to 15.
    for y in range(12, 16):
        for x in range(8):
            color = shade(page, rng.uniform(-3, 3))
            if y in (13, 15) and 1 <= x <= 6 and rng.random() < 0.55:
                color = shade(page, -42)
            opaque(image, x, y, color)
        for x in range(8, 12):
            opaque(image, x, y, shade((44, 40, 58), 18 - (y - 12) * 8 + (6 if x == 9 else 0)))
        for x in range(12, 16):
            opaque(image, x, y, shade((236, 232, 220), -(x - 12) * 10 - (y - 12) * 3))
    return image


def textures():
    planks = vanilla("block/dark_oak_planks").convert("RGBA")
    return {
        "top": top_texture(planks),
        "side": side_texture(planks),
        "front": front_texture(planks),
        "items": items_texture(vanilla("item/paper"), vanilla("item/book"), vanilla("item/spyglass")),
        "planks": planks,
    }


def box(a, b, faces, rotation=None, name=None):
    element = {"from": list(a), "to": list(b), "faces": faces}
    if rotation:
        element["rotation"] = rotation
    if name:
        element["name"] = name
    return element


def north_uv(a, b):
    return [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]]


def south_uv(a, b):
    return [a[0], 16 - b[1], b[0], 16 - a[1]]


def west_uv(a, b):
    return [a[2], 16 - b[1], b[2], 16 - a[1]]


def east_uv(a, b):
    return [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]


def up_uv(a, b):
    return [a[0], a[2], b[0], b[2]]


def down_uv(a, b):
    return [a[0], 16 - b[2], b[0], 16 - a[2]]


def wood(a, b, north="#side", others="#side", top="#planks"):
    """A part of wood, with each face mapped to its place on the block."""
    return box(a, b, {
        "north": {"uv": north_uv(a, b), "texture": north},
        "south": {"uv": south_uv(a, b), "texture": others},
        "west": {"uv": west_uv(a, b), "texture": others},
        "east": {"uv": east_uv(a, b), "texture": others},
        "up": {"uv": up_uv(a, b), "texture": top},
        "down": {"uv": down_uv(a, b), "texture": "#planks"},
    })


def thing(a, b, side_uv, top_uv, sides=("north", "south", "west", "east"), down=False, rotation=None):
    """A part of a thing on the desk, with its faces from the items texture."""
    faces = {s: {"uv": side_uv, "texture": "#items"} for s in sides}
    faces["up"] = {"uv": top_uv, "texture": "#items"}
    if down:
        faces["down"] = {"uv": top_uv, "texture": "#items"}
    return box(a, b, faces, rotation)


def model():
    elements = [
        # The top of the desk.
        box((0, 12, 1), (16, 15, 15), {
            "north": {"uv": [0, 1, 16, 4], "texture": "#side"},
            "south": {"uv": [0, 1, 16, 4], "texture": "#side"},
            "west": {"uv": [1, 1, 15, 4], "texture": "#side"},
            "east": {"uv": [1, 1, 15, 4], "texture": "#side"},
            "up": {"uv": [0, 1, 16, 15], "texture": "#top"},
            "down": {"uv": [0, 1, 16, 15], "texture": "#planks"},
        }),
        # The two legs on the left (west), and a rail between them.
        wood((1, 0, 2), (3, 12, 4), north="#planks", others="#planks"),
        wood((1, 0, 12), (3, 12, 14), north="#planks", others="#planks"),
        wood((1.5, 2, 4), (2.5, 3.5, 12), north="#planks", others="#planks"),
        # A back panel from the left legs to the cabinet.
        wood((3, 5, 12.5), (9, 12, 13.5)),
        # The cabinet with the drawers, on the right (east).
        wood((9, 0, 2), (15, 12, 14), north="#front"),
        # The book: the leather cover, and the two pages.
        thing((2, 15, 3), (9, 15.5, 10), [0, 8, 16, 9], [0, 8, 16, 10]),
        thing((2.5, 15.5, 3.5), (5.5, 16.25, 9.5), [0, 0, 1, 1], [1, 0, 7, 8]),
        thing((5.5, 15.5, 3.5), (8.5, 16.25, 9.5), [15, 0, 16, 1], [9, 0, 15, 8]),
        # A sheet of paper with writing, a little turned.
        thing((10, 15, 4.5), (15, 15.25, 10), [0, 12, 8, 13], [0, 12, 8, 16],
              rotation={"origin": [12.5, 15, 7.25], "axis": "y", "angle": 22.5}),
        # The spyglass, on its side: the eyepiece, the tube, and the lens.
        thing((2, 15.25, 11.75), (3, 16.25, 12.75), [12, 10, 13, 11], [12, 10, 16, 12]),
        thing((3, 15, 11.5), (8.5, 16.5, 13), [0, 10, 8, 12], [0, 10, 8, 12]),
        box((8.5, 14.75, 11.25), (9.5, 16.75, 13.25), {
            "east": {"uv": [8, 10, 12, 12], "texture": "#items"},
            "west": {"uv": [0, 10, 2, 12], "texture": "#items"},
            "north": {"uv": [0, 10, 1, 12], "texture": "#items"},
            "south": {"uv": [0, 10, 1, 12], "texture": "#items"},
            "up": {"uv": [0, 10, 1, 12], "texture": "#items"},
        }),
        # The ink pot and the quill in it.
        thing((11, 15, 11.5), (13, 16.75, 13.5), [8, 12, 12, 15], [8, 12, 10, 14]),
        thing((11.75, 16.75, 12.25), (12.25, 20.5, 12.75), [12, 12, 13, 16], [12, 12, 13, 13],
              rotation={"origin": [12, 16.75, 12.5], "axis": "z", "angle": -22.5}),
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"originofspawns:block/{NAME}_side",
            "top": f"originofspawns:block/{NAME}_top",
            "side": f"originofspawns:block/{NAME}_side",
            "front": f"originofspawns:block/{NAME}_front",
            "items": f"originofspawns:block/{NAME}_items",
            "planks": "minecraft:block/dark_oak_planks",
        },
        "elements": elements,
    }


def blockstate():
    turns = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in turns.items():
        variant = {"model": f"originofspawns:block/{NAME}"}
        if y:
            variant["y"] = y
        variants[f"facing={facing}"] = variant
    return {"variants": variants}


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent="\t")
        f.write("\n")


def write_all():
    texture_dir = os.path.join(ASSETS, "textures/block")
    os.makedirs(texture_dir, exist_ok=True)
    made = textures()
    for key in ("top", "side", "front", "items"):
        made[key].save(os.path.join(texture_dir, f"{NAME}_{key}.png"))
    write_json(os.path.join(ASSETS, f"models/block/{NAME}.json"), model())
    write_json(os.path.join(ASSETS, f"blockstates/{NAME}.json"), blockstate())
    write_json(os.path.join(ASSETS, f"items/{NAME}.json"),
               {"model": {"type": "minecraft:model", "model": f"originofspawns:block/{NAME}"}})
    return made


def write_preview(made):
    sys.path.insert(0, TOOLS)
    import render_block
    texture_map = {"top": made["top"], "side": made["side"], "front": made["front"],
                   "items": made["items"], "planks": made["planks"], "particle": made["side"]}
    views = []
    for label, yaw in (("North (front)", 30), ("East", 120), ("South (back)", 210), ("West", 300)):
        faces = render_block.model_faces(model(), texture_map)
        views.append((label, render_block.render(faces, yaw, 30, 14)))
    font = ImageFont.load_default(size=14)
    width = sum(v.width for _, v in views) + 40 * (len(views) + 1)
    height = max(v.height for _, v in views) + 70
    sheet = Image.new("RGBA", (width, height), (150, 156, 160, 255))
    draw = ImageDraw.Draw(sheet)
    x = 40
    for label, view in views:
        sheet.alpha_composite(view, (x, 20))
        draw.text((x + view.width / 2 - draw.textlength(label, font=font) / 2, height - 36), label,
                  fill=(30, 30, 34), font=font)
        x += view.width + 40
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    sheet.convert("RGB").save(os.path.join(PREVIEW_DIR, "desk.png"))


def main():
    made = write_all()
    print("wrote the desk textures, model, blockstate, and item model")
    if "--preview" in sys.argv:
        write_preview(made)
        print("wrote previews/royal_society/desk.png")


if __name__ == "__main__":
    main()
