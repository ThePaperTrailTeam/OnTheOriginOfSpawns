"""Make the sequencer: its textures, its block models, its blockstate, and
its item model.

Usage: uv run --with pillow tools/make_sequencer.py

The brief is the sequencer part of design/art/milestone-10-art.md.

All textures start from the vanilla iron block, so they keep its frame and
its bands of light and dark.
- block/sequencer_side.png: the iron block with 2 rows of small vents. A
  vent is a mark of 1 x 2 pixels of a darker iron value, #c1c1c1, at uneven
  gaps, so the vents do not make a grid.
- block/sequencer_front.png: the iron block with a round lens of 6 x 6
  pixels in the middle. The lens is dark glass, #2d2d2d to #4b4c4f, in 3
  values: light at the top left, dark at the bottom right, and a small
  highlight. A seat of darker iron goes round the lens, dark at the top
  left and light at the bottom right, as a hole in the plate.
- block/sequencer_front_on.png: the same, with the lens in the redstone
  palette, #aa0f01 to #5c0700, and a lighter center.
- block/sequencer_top.png: the iron block with an open book of 8 x 6
  pixels, in the colors of the lectern book.
The bottom is the vanilla iron block.

The front faces north in the model, and the blockstate turns it.
The working model has 2 more parts on the lens, a hair in front of the
front face. They have no shade and a light emission of 15, so only the
lens glows. The block itself gives the light of 4, as the design says.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from block_art import (ASSETS, box, facing_variants, hex_rgb, mean_luma, mix, north_uv,  # noqa: E402
                       opaque, placed, relight, shift, vanilla, write_json)

NAME = "sequencer"
VENT = hex_rgb("#c1c1c1")
# The lens: 6 x 6 pixels from (5, 5), with its 4 corners cut, so it is round.
LENS_X, LENS_Y = 5, 5
LENS = [
    ".abbc.",
    "abbccd",
    "bbccdd",
    "bccdde",
    "ccddee",
    ".ddee.",
]
# The lens values. a is the highlight, b, c, d the 3 values of the glass
# from light to dark, and e the darkest edge.
IDLE = {"a": "#6a6b6f", "b": "#4b4c4f", "c": "#414141", "d": "#2d2d2d", "e": "#262628"}
WORKING = {"a": "#ff8a5a", "b": "#e0391c", "c": "#aa0f01", "d": "#7e0a00", "e": "#5c0700"}
# The lighter center of the lit lens.
CENTER = [(2, 2), (3, 2), (2, 3)]


def lens_pixels():
    for row, line in enumerate(LENS):
        for col, ch in enumerate(line):
            if ch != ".":
                yield col, row, ch


def side_texture(iron):
    image = iron.copy()
    rng = random.Random(4500)
    mean = mean_luma(iron)
    for top in (3, 10):
        x = 2 + rng.randint(0, 2)
        while x <= 13:
            # Some vents sit one pixel lower than the others.
            low = 1 if rng.random() < 0.3 else 0
            for dy in range(2):
                # The top pixel of a vent is in its own shadow.
                color = shift(VENT, -10) if dy == 0 else VENT
                y = top + dy + low
                opaque(image, x, y, relight(iron.getpixel((x, y)), color, mean))
            # Uneven gaps of 1 to 3 pixels.
            x += 2 + rng.choice((0, 1, 1, 2))
    return image


def front_texture(iron, palette, center=False):
    image = iron.copy()
    mean = mean_luma(iron)
    # The seat of the lens: one pixel of darker iron round it. It is dark at
    # the top and the left, and lighter at the bottom and the right, so it
    # reads as a hole in the plate.
    cells = {(LENS_X + c, LENS_Y + r) for c, r, _ in lens_pixels()}
    for y in range(LENS_Y - 1, LENS_Y + 7):
        for x in range(LENS_X - 1, LENS_X + 7):
            if (x, y) in cells:
                continue
            if any((x + dx, y + dy) in cells for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                lower = x + y > LENS_X + LENS_Y + 5
                seat = shift(hex_rgb("#c1c1c1"), 14 if lower else -30)
                opaque(image, x, y, relight(iron.getpixel((x, y)), seat, mean))
    for c, r, ch in lens_pixels():
        color = hex_rgb(palette[ch])
        if center and (c, r) in CENTER:
            color = mix(color, hex_rgb("#ffb070"), 0.45)
        opaque(image, LENS_X + c, LENS_Y + r, color)
    return image


def top_texture(iron, book):
    image = iron.copy()
    rng = random.Random(4600)
    mean = mean_luma(iron)
    x0, y0, w, h = 4, 5, 8, 6
    # The shadow of the book on the iron, to the bottom and the right.
    for x in range(x0 + 1, x0 + w + 1):
        opaque(image, x, y0 + h, relight(iron.getpixel((x, y0 + h)), shift(hex_rgb("#c1c1c1"), -12), mean))
    for y in range(y0 + 1, y0 + h):
        opaque(image, x0 + w, y, relight(iron.getpixel((x0 + w, y)), shift(hex_rgb("#c1c1c1"), -12), mean))
    for y in range(h):
        for x in range(w):
            edge = x in (0, w - 1) or y in (0, h - 1)
            corner = x in (0, w - 1) and y in (0, h - 1)
            if corner:
                # The corners of the cover are round: the iron shows there,
                # in the shadow of the book.
                opaque(image, x0 + x, y0 + y, shift(image.getpixel((x0 + x, y0 + y)), -10))
                continue
            if edge:
                # The cover of the lectern book, at its rim. At the middle of
                # the top and the bottom the spine shows, in the dark brown.
                spine = x in (3, 4)
                color = book.getpixel((4, 2) if spine else (7, 1 + y))[:3]
                color = shift(color, rng.uniform(-6, 6))
            else:
                # The pages, from the pages of the lectern book, with their
                # noise. The 2 middle columns are the fold, in its shadow.
                color = book.getpixel((1 + (x - 1) % 5, 12 + y))[:3]
                if x in (3, 4):
                    color = shift(color, -50 if x == 3 else -26)
                elif y in (2, 4) and rng.random() < 0.6:
                    # Lines of writing, faded and broken.
                    color = shift(color, -62 + rng.uniform(-8, 8))
            opaque(image, x0 + x, y0 + y, color)
    return image


def lens_parts():
    """The 2 parts that make the round lens glow: a tall one and a wide one.

    Each is (x1, y1, x2, y2) on the texture.
    """
    parts = []
    for (x1, y1, x2, y2) in ((6, 5, 10, 11), (5, 6, 11, 10)):
        # Texture rows go down and model y goes up, so the lens rows 0 to 5
        # are at y 11 to 5 of the model. The front faces north, so the
        # texture column u is at x = 16 - u.
        part_from = (16 - (x2 + 0), 16 - (y2 + 0), -0.01)
        part_to = (16 - x1, 16 - y1, 0)
        parts.append(box(part_from, part_to, {"north": {"uv": north_uv(part_from, part_to),
                                                        "texture": "#front"}},
                         shade=False, light=15))
    return parts


def model(working):
    textures = {
        "particle": f"originofspawns:block/{NAME}_side",
        "front": f"originofspawns:block/{NAME}_front" + ("_on" if working else ""),
        "side": f"originofspawns:block/{NAME}_side",
        "top": f"originofspawns:block/{NAME}_top",
        "bottom": "minecraft:block/iron_block",
    }
    cull = {s: s for s in ("north", "south", "west", "east", "up", "down")}
    elements = [placed((0, 0, 0), (16, 16, 16), {"north": "#front", "*": "#side", "up": "#top",
                                                  "down": "#bottom"}, cull=cull)]
    if working:
        elements += lens_parts()
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements}


def write_all():
    iron = vanilla("block/iron_block")
    book = vanilla("entity/enchantment/enchanting_table_book")
    made = {
        "side": side_texture(iron),
        "front": front_texture(iron, IDLE),
        "front_on": front_texture(iron, WORKING, center=True),
        "top": top_texture(iron, book),
    }
    for key, image in made.items():
        image.save(os.path.join(ASSETS, "textures/block", f"{NAME}_{key}.png"))
    write_json(os.path.join(ASSETS, f"models/block/{NAME}.json"), model(False))
    write_json(os.path.join(ASSETS, f"models/block/{NAME}_on.json"), model(True))
    variants = facing_variants(f"originofspawns:block/{NAME}", ",working=false")
    variants.update(facing_variants(f"originofspawns:block/{NAME}_on", ",working=true"))
    write_json(os.path.join(ASSETS, f"blockstates/{NAME}.json"), {"variants": variants})
    write_json(os.path.join(ASSETS, f"items/{NAME}.json"),
               {"model": {"type": "minecraft:model", "model": f"originofspawns:block/{NAME}"}})
    return made


def main():
    write_all()
    print("wrote the sequencer textures, models, blockstate, and item model")


if __name__ == "__main__":
    main()
