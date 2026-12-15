"""Make the lab: its textures, its block models, its blockstate, and its
item model.

Usage: uv run --with pillow tools/make_lab.py

The brief is the lab part of design/art/milestone-10-art.md.

The textures start from the vanilla polished deepslate, so they keep its
blocks and its noise.
- block/lab_side.png: polished deepslate with a trim of iron at the top
  edge, in the gray of the brewing stand, #616161. The trim steps one pixel
  down in places, so it is not a clean bar.
- block/lab_front.png: the side with a glass tank of 8 x 10 pixels. The
  liquid in it is a dark green gray in 3 values, with a lighter line at its
  top. block/lab_front_on.png: the liquid is a pale yellow from the nether
  star palette, #fdffa8 to #b9c9c9, in 3 values.
- block/lab_top.png: polished deepslate with the same trim round its edge.
- block/lab_flask.png: 2 small flasks of the brewing stand style, 3 x 5
  pixels each. The left one holds the liquid, the right one is empty. A
  flask is 2 flat planes that cross, as the bottles of the brewing stand.
  block/lab_flask_on.png has the lit liquid.
The bottom is the vanilla polished deepslate.

The front faces north in the model, and the blockstate turns it.
The working model has one more part on the liquid of the tank, a hair in
front of the front face, with no shade and a light emission of 15. Thus
only the tank glows. The block itself gives the light of 7.
The flasks need the cutout layer.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from block_art import (ASSETS, box, facing_variants, hex_rgb, mean_luma, mix, north_uv,  # noqa: E402
                       opaque, placed, relight, shift, vanilla, write_json)

NAME = "lab"
TRIM = hex_rgb("#616161")
# The tank on the front: 8 x 10 pixels from (4, 4), frame included.
TANK_X, TANK_Y, TANK_W, TANK_H = 4, 4, 8, 10
# The first row of liquid inside the tank.
LIQUID_TOP = 7
# The liquid values, from the light line at the top to the dark bottom.
IDLE = ("#5d6d5f", "#435246", "#36433a", "#2b352f")
WORKING = ("#fdffa8", "#e9efb4", "#b9c9c9", "#88a4a4")
GLASS = {"light": hex_rgb("#d0eae9"), "mid": hex_rgb("#a8d0d9"), "low": hex_rgb("#8bc1cd"),
         "dark": hex_rgb("#7baeb7")}


def trim(image, base, rows, seed):
    """Put the iron trim on the rows, with the noise of the base under it."""
    rng = random.Random(seed)
    mean = mean_luma(base)
    for x in range(16):
        drop = rng.random() < 0.25
        for y in rows + ([rows[-1] + 1] if drop else []):
            color = shift(TRIM, 26) if y == rows[0] else shift(TRIM, 8)
            opaque(image, x, y, relight(base.getpixel((x, y)), color, mean))
        # A dark line under the trim: its shadow on the stone.
        y = rows[-1] + (2 if drop else 1)
        opaque(image, x, y, shift(base.getpixel((x, y)), -26))


def side_texture(deepslate):
    image = deepslate.copy()
    trim(image, deepslate, [0, 1], 4700)
    return image


def liquid_color(palette, row, x, rng):
    """The color of the liquid: the light line at the top, then 3 values that
    go darker to the bottom, with noise."""
    if row == LIQUID_TOP:
        return shift(hex_rgb(palette[0]), rng.uniform(-4, 4))
    depth = (row - LIQUID_TOP - 1) / max(1, TANK_Y + TANK_H - 2 - LIQUID_TOP - 1)
    index = 1 + min(2, int(depth * 3 + rng.uniform(-0.4, 0.4)))
    index = max(1, index)
    return shift(hex_rgb(palette[index]), rng.uniform(-5, 5))


def front_texture(deepslate, palette):
    image = side_texture(deepslate)
    rng = random.Random(4800)
    x1, y1 = TANK_X + TANK_W - 1, TANK_Y + TANK_H - 1
    for y in range(TANK_Y, y1 + 1):
        for x in range(TANK_X, x1 + 1):
            if x in (TANK_X, x1) or y in (TANK_Y, y1):
                # The frame of the tank: the glass frame, light at the top and
                # the left, dark at the bottom and the right.
                key = "light" if (y == TANK_Y or x == TANK_X) else "dark"
                if (x, y) in ((x1, TANK_Y), (TANK_X, y1)):
                    key = "mid"
                opaque(image, x, y, shift(GLASS[key], rng.uniform(-4, 4) - 18))
            elif y < LIQUID_TOP:
                # Above the liquid: the dark inside of the tank, seen through
                # the glass. A light streak of glass at the top left.
                color = mix(deepslate.getpixel((x, y))[:3], GLASS["dark"], 0.18)
                opaque(image, x, y, shift(color, -26))
            else:
                opaque(image, x, y, liquid_color(palette, y, x, rng))
    # The light streak of glass, as on vanilla glass: 2 pixels at the top
    # left of the inside, on the empty glass, and 1 on the liquid.
    opaque(image, TANK_X + 2, TANK_Y + 1, GLASS["mid"])
    opaque(image, TANK_X + 1, TANK_Y + 2, shift(GLASS["low"], -10))
    opaque(image, TANK_X + 1, LIQUID_TOP + 2, mix(image.getpixel((TANK_X + 1, LIQUID_TOP + 2))[:3],
                                                  GLASS["light"], 0.35))
    return image


def top_texture(deepslate):
    """The top: the same trim of iron round its 4 edges, over the noise of the
    top under it. It steps one pixel in, in places."""
    image = deepslate.copy()
    rng = random.Random(4750)
    mean = mean_luma(deepslate)
    edges = []
    for i in range(16):
        edges += [((i, 0), (0, 1)), ((i, 15), (0, -1)), ((0, i), (1, 0)), ((15, i), (-1, 0))]
    for (x, y), (dx, dy) in edges:
        opaque(image, x, y, relight(deepslate.getpixel((x, y)), shift(TRIM, 6), mean))
        if rng.random() < 0.25 and 0 < x + dx < 15 and 0 < y + dy < 15:
            opaque(image, x + dx, y + dy, relight(deepslate.getpixel((x + dx, y + dy)), TRIM, mean))
    return image


# A flask of the brewing stand style, 3 x 5 pixels: a neck of 1 pixel, a
# rim, and a round body. G: glass, g: dark glass, L: liquid, c: cork.
FLASK = [
    ".c.",
    ".G.",
    "GLg",
    "LLL",
    "gLg",
]
EMPTY_FLASK = [
    ".c.",
    ".G.",
    "G.g",
    "G.g",
    "ggg",
]


def flask_texture(palette):
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rng = random.Random(4900)
    # The colors of the vanilla glass bottle: its glass, its dark glass, and
    # its cork.
    colors = {"G": hex_rgb("#b3cfec"), "g": hex_rgb("#5d8fc2"), "c": hex_rgb("#a94725")}
    for i, shape in enumerate((FLASK, EMPTY_FLASK)):
        for y, row in enumerate(shape):
            for x, ch in enumerate(row):
                if ch == ".":
                    continue
                if ch == "L":
                    color = hex_rgb(palette[1 if y < 4 else 2])
                else:
                    color = colors[ch]
                opaque(image, i * 4 + x, y, shift(color, rng.uniform(-6, 6)))
    return image


def flask(x, z, u):
    """2 planes that cross at (x, z) on the top, each with a face on each side."""
    uv = [u, 0, u + 3, 5]
    a1, b1 = (x - 1.5, 16, z), (x + 1.5, 21, z)
    a2, b2 = (x, 16, z - 1.5), (x, 21, z + 1.5)
    return [
        box(a1, b1, {"north": {"uv": uv, "texture": "#flask"}, "south": {"uv": uv, "texture": "#flask"}}),
        box(a2, b2, {"west": {"uv": uv, "texture": "#flask"}, "east": {"uv": uv, "texture": "#flask"}}),
    ]


def model(working):
    cull = {s: s for s in ("north", "south", "west", "east", "up", "down")}
    elements = [placed((0, 0, 0), (16, 16, 16), {"north": "#front", "*": "#side", "up": "#top",
                                                  "down": "#bottom"}, cull=cull)]
    elements += flask(5, 9, 0) + flask(11, 6, 4)
    if working:
        # The glow of the liquid: the inside of the tank, from the first
        # row of liquid down. On the texture it is x 5 to 11, y 7 to 13.
        u1, v1, u2, v2 = TANK_X + 1, LIQUID_TOP, TANK_X + TANK_W - 1, TANK_Y + TANK_H - 1
        a, b = (16 - u2, 16 - v2, -0.01), (16 - u1, 16 - v1, 0)
        elements.append(box(a, b, {"north": {"uv": north_uv(a, b), "texture": "#front"}},
                            shade=False, light=15))
    suffix = "_on" if working else ""
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": f"originofspawns:block/{NAME}_side",
            "front": f"originofspawns:block/{NAME}_front{suffix}",
            "side": f"originofspawns:block/{NAME}_side",
            "top": f"originofspawns:block/{NAME}_top",
            "bottom": "minecraft:block/polished_deepslate",
            "flask": f"originofspawns:block/{NAME}_flask{suffix}",
        },
        "elements": elements,
    }


def write_all():
    deepslate = vanilla("block/polished_deepslate")
    made = {
        "side": side_texture(deepslate),
        "front": front_texture(deepslate, IDLE),
        "front_on": front_texture(deepslate, WORKING),
        "top": top_texture(deepslate),
        "flask": flask_texture(IDLE),
        "flask_on": flask_texture(WORKING),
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
    print("wrote the lab textures, models, blockstate, and item model")


if __name__ == "__main__":
    main()
