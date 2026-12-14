"""Make the item textures of the field notes and the rare field notes.

Usage: uv run --with pillow tools/make_field_notes.py [--preview]

Both items start from vanilla item textures, so that they keep the shape,
the diagonal, the outline, and the palette of vanilla:
- field_notes: two sheets of the vanilla paper, one behind the other, with
  lines of writing.
- rare_field_notes: the vanilla book, with its leather turned to the green
  of the Naturalist coat, gold corners, and a red ribbon.

The script writes textures/item/<name>.png, models/item/<name>.json, and
items/<name>.json. With --preview, it also writes
previews/royal_society/field_notes.png.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import colorsys
import contextlib
import io
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
ASSETS = os.path.join(ROOT, "src/main/resources/assets/originofspawns")
PREVIEW_DIR = os.path.join(ROOT, "previews/royal_society")

INK = (112, 98, 84)
GOLD = (222, 182, 70)
GOLD_DARK = (150, 106, 34)
RIBBON = (178, 44, 40)


def vanilla(path):
    sys.path.insert(0, TOOLS)
    import preview_genes
    with contextlib.redirect_stdout(io.StringIO()):
        return preview_genes.find_zombie_texture("assets/minecraft/textures/" + path + ".png").convert("RGBA")


def darker(color, amount):
    """Darker toward purple, as the art guidelines say."""
    r, g, b = color[:3]
    return (max(8, int(r - amount * 0.9)), max(8, int(g - amount * 1.05)), max(8, int(b - amount * 0.75)))


def field_notes():
    paper = vanilla("item/paper")
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # The sheet behind: one pixel up and one to the right, and darker, so
    # that its edge shows over the front sheet.
    back = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    back.alpha_composite(paper.crop((0, 1, 15, 16)), (1, 0))
    for y in range(16):
        for x in range(16):
            r, g, b, a = back.getpixel((x, y))
            if a:
                back.putpixel((x, y), darker((r, g, b), 30) + (255,))
    image.alpha_composite(back)
    image.alpha_composite(paper.crop((0, 0, 16, 15)), (0, 1))
    # The most common color of the paper is its light face.
    counts = {}
    for color in paper.get_flattened_data():
        if color[3]:
            counts[color[:3]] = counts.get(color[:3], 0) + 1
    light = max(counts, key=counts.get)
    # Lines of writing along the long side of the front sheet, which rises
    # 1 pixel for each 2 pixels to the right: the pixels with x + 2y equal
    # to a line number, on the light paper only.
    for y in range(1, 16):
        for x in range(16):
            color = image.getpixel((x, y))
            if color[3] and color[:3] == light and (x + 2 * y) in (19, 20, 25, 26):
                image.putpixel((x, y), INK + (255,))
    return image


def green(color):
    """Turn a brown leather color of the vanilla book to the coat green, with
    the same value."""
    r, g, b = (c / 255 for c in color[:3])
    h, l, s = colorsys.rgb_to_hls(r, g, b)
    # Brown is near hue 0.08. The coat green is near hue 0.28.
    r2, g2, b2 = colorsys.hls_to_rgb(0.28, min(1, l * 1.08), min(1, s * 0.8))
    return (int(r2 * 255), int(g2 * 255), int(b2 * 255))


def rare_field_notes():
    book = vanilla("item/book")
    image = book.copy()
    for y in range(16):
        for x in range(16):
            r, g, b, a = image.getpixel((x, y))
            if not a:
                continue
            # The pages are gray. The leather is brown, with more red than blue.
            if r - b > 12:
                image.putpixel((x, y), green((r, g, b)) + (255,))
    # Gold corners on the cover, and a gold clasp.
    for x, y, color in ((8, 1, GOLD), (9, 1, GOLD_DARK), (2, 5, GOLD), (3, 4, GOLD_DARK),
                        (7, 7, GOLD), (8, 7, GOLD), (8, 8, GOLD_DARK)):
        if image.getpixel((x, y))[3]:
            image.putpixel((x, y), color + (255,))
    # A red ribbon out of the pages at the bottom.
    for x, y, color in ((5, 13, RIBBON), (5, 14, darker(RIBBON, 30)), (4, 15, darker(RIBBON, 50))):
        image.putpixel((x, y), color + (255,))
    return image


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent="\t")
        f.write("\n")


def write_items():
    made = {"field_notes": field_notes(), "rare_field_notes": rare_field_notes()}
    os.makedirs(os.path.join(ASSETS, "textures/item"), exist_ok=True)
    for name, image in made.items():
        image.save(os.path.join(ASSETS, "textures/item", name + ".png"))
        write_json(os.path.join(ASSETS, "models/item", name + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": f"originofspawns:item/{name}"}})
        write_json(os.path.join(ASSETS, "items", name + ".json"),
                   {"model": {"type": "minecraft:model", "model": f"originofspawns:item/{name}"}})
    return made


def write_preview(made):
    font = ImageFont.load_default(size=14)
    references = {"paper (vanilla)": vanilla("item/paper"), "book (vanilla)": vanilla("item/book")}
    entries = [("field notes", made["field_notes"]), ("rare field notes", made["rare_field_notes"])]
    entries += list(references.items())
    cell = 200
    sheet = Image.new("RGBA", (cell * len(entries), 2 * cell + 40), (139, 139, 139, 255))
    draw = ImageDraw.Draw(sheet)
    # The inventory slot color of vanilla, and the paper of the notebook.
    draw.rectangle((0, cell + 20, sheet.width, sheet.height), fill=(233, 223, 196, 255))
    for i, (label, image) in enumerate(entries):
        big = image.resize((128, 128), Image.NEAREST)
        sheet.alpha_composite(big, (i * cell + 36, 12))
        sheet.alpha_composite(image.resize((32, 32), Image.NEAREST), (i * cell + 84, cell + 40))
        sheet.alpha_composite(image, (i * cell + 92, cell + 90))
        w = draw.textlength(label, font=font)
        draw.text((i * cell + cell / 2 - w / 2, 150), label, fill=(30, 30, 34), font=font)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    sheet.convert("RGB").save(os.path.join(PREVIEW_DIR, "field_notes.png"))


def main():
    made = write_items()
    print("wrote the field notes and the rare field notes")
    if "--preview" in sys.argv:
        write_preview(made)
        print("wrote previews/royal_society/field_notes.png")


if __name__ == "__main__":
    main()
