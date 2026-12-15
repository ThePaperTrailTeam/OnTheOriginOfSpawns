"""Make the specimen jar: its 3 item icons, its block texture, its block
models, its blockstate, and its item model.

Usage: uv run --with pillow tools/make_specimen_jar.py

The brief is the specimen jar part of design/art/milestone-10-art.md.

The item icons start from the vanilla glass bottle. The jar is wider than
the bottle, with a short neck and a cork. The glass takes the colors of the
bottle, and the cork the brown of the bottle cork, darker at its base.
- item/specimen_jar.png: the empty jar.
- item/specimen_jar_water.png: the lower two thirds hold water, in the
  values of the vanilla water bottle.
- item/specimen_jar_mob.png: a dark shape of a small mob sits inside. It is
  the value of a mob, not its art. One icon serves all mobs.

The block is a jar of 6 x 9 x 6 pixels in the middle of the space: a glass
body of 6 x 7 x 6 and a cork of 4 x 2 x 4 of a dark oak value. Its texture,
block/specimen_jar.png, holds these parts:
- (0, 0, 6, 7): a side of glass, with the light streak of vanilla glass.
- (6, 0, 6, 7): a side of glass with no streak. The streak shows on one
  side only, as the brief says.
- (0, 7, 6, 6): the top and the bottom of the glass. The middle of the top
  is clear, under the cork.
- (6, 7, 4, 2): a side of the cork. (6, 9, 4, 4): the top of the cork.
- (10, 7, 5, 4): a side of the water. (10, 11, 5, 5): the top of the water.

Each side of the glass is a flat plane with a face on each side, so the far
sides show through the clear glass, as a jar does.
The block renders in the cutout layer. The jar with a mob uses the model of
the empty jar. The block entity renderer draws the mob inside.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from block_art import (ASSETS, box, facing_variants, hex_rgb, mix, opaque, shift,  # noqa: E402
                       vanilla, write_json)

NAME = "specimen_jar"

# The icon. Each letter is a color of the vanilla glass bottle:
# C, c, k: the cork, light, middle, and the dark base.
# W, M, D: the glass, light, middle, and dark. R: the reflection.
# S: the light streak, on the left side only.
ICON = [
    "................",
    "................",
    "......CCCc......",
    ".....cCcccck....",
    ".....kkkkkk.....",
    "....WMMMMMMD....",
    ".....M....D.....",
    "...WW......DD...",
    "..W..S.......D..",
    "..W.S........D..",
    "..W..........D..",
    "..M.......R..D..",
    "..M......R...D..",
    "..D..........D..",
    "...DDDDDDDDDD...",
    "................",
]
ICON_COLORS = {
    "C": "#d46d49", "c": "#a94725", "k": "#7d3118",
    "W": "#d4e5f7", "M": "#b3cfec", "D": "#5d8fc2", "R": "#8badd0", "S": "#b3cfec",
}
# The first row of water. The water fills the lower two thirds of the body,
# rows 10 to 13, with a lighter line at its top.
WATER_TOP = 10
# The water color of the vanilla water bottle.
WATER = (56, 93, 198)
# The values of the vanilla potion overlay, from light to dark.
OVERLAY = (197, 170, 154, 99)

# A small mob, seen from the side, sitting in the jar: a round back, a head
# at the right with an ear, and two feet. H, m, d: light, middle, and dark.
MOB = {
    8: "........H...",
    9: "....HHHmmd..",
    10: "...Hmmmmmmd.",
    11: "...mmmmdmmd.",
    12: "...mdddddd..",
    13: "....dd..dd..",
}
MOB_COLORS = {"H": "#6e665e", "m": "#504843", "d": "#36302d"}
MOB_EYE = (10, 10)


def icon(contents):
    rng = random.Random(4100)
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    inside = {}
    for y, row in enumerate(ICON):
        xs = [x for x, ch in enumerate(row) if ch in "WMD"]
        if xs and 7 <= y <= 13:
            inside[y] = range(min(xs) + 1, max(xs))
    if contents == "water":
        for y, xs in inside.items():
            if y < WATER_TOP:
                continue
            for x in xs:
                if y == WATER_TOP:
                    color = shift(WATER, 26 + rng.uniform(-6, 6))
                else:
                    value = OVERLAY[min(3, (y - WATER_TOP) // 2 + (1 if x > 9 else 0))]
                    color = tuple(round(c * (value + rng.uniform(-14, 14)) / 255) for c in WATER)
                opaque(image, x, y, color)
    if contents == "mob":
        for y, row in MOB.items():
            for x, ch in enumerate(row, start=2):
                if ch != ".":
                    opaque(image, x, y, shift(hex_rgb(MOB_COLORS[ch]), rng.uniform(-5, 5)))
        opaque(image, *MOB_EYE, (150, 142, 128))
    for y, row in enumerate(ICON):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            color = hex_rgb(ICON_COLORS[ch])
            # A small noise of value on each pixel, as the vanilla bottle has
            # no two neighbors of one value on its long sides.
            opaque(image, x, y, shift(color, rng.uniform(-7, 7)))
    return image


def block_texture():
    glass = vanilla("block/glass")
    planks = vanilla("block/dark_oak_planks")
    rng = random.Random(4200)
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    light, mid, low, dark = (hex_rgb(c) for c in ("#d0eae9", "#a8d0d9", "#8bc1cd", "#7baeb7"))

    def frame(x0, y0, w, h, ring=None):
        # The frame of vanilla glass: light at the top and the left, dark at
        # the right and the bottom. The colors come from the frame of the
        # vanilla texture at the same place, scaled, so its steps stay.
        for y in range(h):
            for x in range(w):
                if x not in (0, w - 1) and y not in (0, h - 1):
                    continue
                sx = 0 if x == 0 else 15 if x == w - 1 else round(x * 15 / (w - 1))
                sy = 0 if y == 0 else 15 if y == h - 1 else round(y * 15 / (h - 1))
                color = glass.getpixel((sx, sy))
                if color[3] < 128:
                    color = light if x == 0 or y == 0 else low
                opaque(image, x0 + x, y0 + y, shift(color, rng.uniform(-4, 4)))

    frame(0, 0, 6, 7)
    # The light streak of vanilla glass, scaled: two pixels at the top left.
    opaque(image, 3, 1, light)
    opaque(image, 2, 2, mid)
    frame(6, 0, 6, 7)
    frame(0, 7, 6, 6)
    # The cork: dark oak, a darker value than the planks, with their noise.
    for y in range(6):
        for x in range(4):
            base = planks.getpixel((x + 3, y + 4))
            color = shift(base, -14 if y < 2 else -4)
            if y == 1:
                # The base of the cork is the darkest.
                color = shift(base, -24)
            opaque(image, 6 + x, 7 + y, color)
    # The water: the values of the vanilla potion overlay in the water color.
    for y in range(4):
        for x in range(5):
            if y == 0:
                color = shift(WATER, 22 + rng.uniform(-6, 6))
            else:
                color = tuple(round(c * (OVERLAY[min(3, y)] + rng.uniform(-14, 14)) / 255) for c in WATER)
            opaque(image, 10 + x, 7 + y, color)
    for y in range(5):
        for x in range(5):
            opaque(image, 10 + x, 11 + y, mix(shift(WATER, 18), WATER, rng.uniform(0, 0.6)))
    return image


def plane(a, b, face, back, uv, back_uv=None):
    """A flat part with a face on each side."""
    return box(a, b, {face: {"uv": uv, "texture": "#jar"},
                      back: {"uv": back_uv or uv, "texture": "#jar"}})


def model(water=False):
    streak, side = [0, 0, 6, 7], [6, 0, 12, 7]
    flipped = [12, 0, 6, 7]
    elements = [
        # The 4 sides of the glass. The north side has the streak.
        plane((5, 0, 5), (11, 7, 5), "north", "south", streak, flipped),
        plane((5, 0, 11), (11, 7, 11), "south", "north", side, flipped),
        plane((5, 0, 5), (5, 7, 11), "west", "east", side, flipped),
        plane((11, 0, 5), (11, 7, 11), "east", "west", side, flipped),
        # The bottom and the top of the glass.
        plane((5, 0, 5), (11, 0, 11), "down", "up", [0, 7, 6, 13]),
        plane((5, 7, 5), (11, 7, 11), "up", "down", [0, 7, 6, 13]),
        # The cork.
        box((6, 7, 6), (10, 9, 10), {
            **{s: {"uv": [6, 7, 10, 9], "texture": "#jar"} for s in ("north", "south", "west", "east")},
            "up": {"uv": [6, 9, 10, 13], "texture": "#jar"},
            "down": {"uv": [6, 9, 10, 13], "texture": "#jar"},
        }),
    ]
    if water:
        elements.append(box((5.5, 0.5, 5.5), (10.5, 4.5, 10.5), {
            **{s: {"uv": [10, 7, 15, 11], "texture": "#jar"} for s in ("north", "south", "west", "east")},
            "up": {"uv": [10, 11, 15, 16], "texture": "#jar"},
        }))
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": "minecraft:block/glass", "jar": f"originofspawns:block/{NAME}"},
        "elements": elements,
    }


def blockstate():
    variants = {}
    for contents, name in (("empty", NAME), ("mob", NAME), ("water", NAME + "_water")):
        variants.update(facing_variants(f"originofspawns:block/{name}", f",contents={contents}"))
    return {"variants": variants}


def write_all():
    made = {}
    item_dir = os.path.join(ASSETS, "textures/item")
    for contents, suffix in (("empty", ""), ("water", "_water"), ("mob", "_mob")):
        made["icon" + suffix] = icon(contents)
        made["icon" + suffix].save(os.path.join(item_dir, NAME + suffix + ".png"))
        write_json(os.path.join(ASSETS, f"models/item/{NAME}{suffix}.json"),
                   {"parent": "minecraft:item/generated",
                    "textures": {"layer0": f"originofspawns:item/{NAME}{suffix}"}})
    made["block"] = block_texture()
    made["block"].save(os.path.join(ASSETS, "textures/block", NAME + ".png"))
    write_json(os.path.join(ASSETS, f"models/block/{NAME}.json"), model())
    write_json(os.path.join(ASSETS, f"models/block/{NAME}_water.json"), model(water=True))
    write_json(os.path.join(ASSETS, f"blockstates/{NAME}.json"), blockstate())
    # The item shows the empty icon. The Engine selects the water and the
    # mob icon from the data of the jar.
    write_json(os.path.join(ASSETS, f"items/{NAME}.json"),
               {"model": {"type": "minecraft:model", "model": f"originofspawns:item/{NAME}"}})
    return made


def main():
    write_all()
    print("wrote the specimen jar icons, texture, models, blockstate, and item model")


if __name__ == "__main__":
    main()
