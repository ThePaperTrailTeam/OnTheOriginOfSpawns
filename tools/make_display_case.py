"""Make the display case: its textures, its block model, its blockstate,
and its item model.

Usage: uv run --with pillow tools/make_display_case.py

The brief is the display case part of design/art/milestone-10-art.md.

The case is a glass top of 14 x 12 x 14 pixels on a base of dark oak of
16 x 4 x 16 pixels. Thin posts of dark oak, 1 pixel wide, stand at the 4
vertical edges of the glass.
- block/display_case_base.png: the side of the base. It is the vanilla dark
  oak planks, with a lip of a darker value, #3e2912, along the top edge.
  The lip keeps the noise of the planks and steps one pixel down in places,
  so it is not a clean bar.
- block/display_case_glass_side.png and block/display_case_glass_top.png:
  the vanilla glass, with its frame lines at the edges of the glass faces
  (14 x 12 on a side, 14 x 14 on the top), and its light streaks.

Each face of the glass is a flat plane with a face on each side, so the
inside faces render too, and the case reads as a box.
The case renders in the cutout layer. The fossil statue and the specimen
come from the block entity renderer. They need no texture.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from block_art import (ASSETS, box, facing_variants, hex_rgb, mean_luma, opaque, placed,  # noqa: E402
                       relight, shift, vanilla, write_json)

NAME = "display_case"
LIP = hex_rgb("#3e2912")
# The top row of the base side on the texture. The base is 4 pixels high,
# so its sides show the rows 12 to 15 of the texture.
BASE_TOP = 12
# A small step, in pixels.
E = 0.01


def base_texture(planks):
    image = planks.copy()
    rng = random.Random(4300)
    mean = mean_luma(planks)
    for x in range(16):
        # The lip is 1 pixel high. In some places it is 2 pixels high: it
        # steps one pixel down, as a worn edge.
        rows = [BASE_TOP] + ([BASE_TOP + 1] if rng.random() < 0.3 else [])
        for y in rows:
            opaque(image, x, y, relight(planks.getpixel((x, y)), LIP, mean))
        # A light edge on the top of the lip, where the light falls on it.
        if rng.random() < 0.5:
            opaque(image, x, BASE_TOP, shift(image.getpixel((x, BASE_TOP)), 8))
    return image


def glass_texture(glass, x0, y0, x1, y1):
    """Draw the frame of vanilla glass round the box (x0, y0) to (x1, y1)."""
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rng = random.Random(4400 + y0)
    w, h = x1 - x0, y1 - y0
    for y in range(h):
        for x in range(w):
            if x not in (0, w - 1) and y not in (0, h - 1):
                continue
            # The color of the vanilla frame at the same place, scaled, so
            # its light top and left and its dark right and bottom stay.
            sx = 0 if x == 0 else 15 if x == w - 1 else round(x * 15 / (w - 1))
            sy = 0 if y == 0 else 15 if y == h - 1 else round(y * 15 / (h - 1))
            color = glass.getpixel((sx, sy))
            opaque(image, x0 + x, y0 + y, shift(color, rng.uniform(-3, 3)))
    # The light streaks of vanilla glass: one at the top left and one at
    # the bottom right, as in the vanilla texture.
    for (sx, sy), (dx, dy) in (((4, 2), (3, 2)), ((3, 3), (2, 3)), ((2, 4), (1, 4)),
                               ((13, 12), (w - 3, h - 4)), ((12, 13), (w - 4, h - 3))):
        opaque(image, x0 + dx, y0 + dy, glass.getpixel((sx, sy)))
    return image


def plane(a, b, face, back, uv, texture):
    """A flat part with a face on each side."""
    return box(a, b, {face: {"uv": uv, "texture": texture}, back: {"uv": uv, "texture": texture}})


def model():
    side_uv, top_uv = [1, 4, 15, 16], [1, 1, 15, 15]
    elements = [
        placed((0, 0, 0), (16, 4, 16), {"*": "#base", "up": "#planks", "down": "#planks"},
               cull={"down": "down", "north": "north", "south": "south", "west": "west", "east": "east"}),
        # The glass planes sit a hair inside the outer faces of the posts, so
        # that the two do not fight for the same place.
        plane((1, 4, 1 + E), (15, 16, 1 + E), "north", "south", side_uv, "#side"),
        plane((1, 4, 15 - E), (15, 16, 15 - E), "south", "north", side_uv, "#side"),
        plane((1 + E, 4, 1), (1 + E, 16, 15), "west", "east", side_uv, "#side"),
        plane((15 - E, 4, 1), (15 - E, 16, 15), "east", "west", side_uv, "#side"),
        plane((1, 16 - E, 1), (15, 16 - E, 15), "up", "down", top_uv, "#top"),
    ]
    # The 4 posts of dark oak at the vertical edges of the glass. They stand
    # just inside the glass, on its frame lines.
    for x in (1, 14):
        for z in (1, 14):
            elements.append(placed((x, 4, z), (x + 1, 16, z + 1), {"*": "#planks"}))
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": "minecraft:block/dark_oak_planks",
            "base": f"originofspawns:block/{NAME}_base",
            "planks": "minecraft:block/dark_oak_planks",
            "side": f"originofspawns:block/{NAME}_glass_side",
            "top": f"originofspawns:block/{NAME}_glass_top",
        },
        "elements": elements,
    }


def write_all():
    planks, glass = vanilla("block/dark_oak_planks"), vanilla("block/glass")
    made = {
        "base": base_texture(planks),
        "glass_side": glass_texture(glass, 1, 4, 15, 16),
        "glass_top": glass_texture(glass, 1, 1, 15, 15),
    }
    for key, image in made.items():
        image.save(os.path.join(ASSETS, "textures/block", f"{NAME}_{key}.png"))
    write_json(os.path.join(ASSETS, f"models/block/{NAME}.json"), model())
    write_json(os.path.join(ASSETS, f"blockstates/{NAME}.json"),
               {"variants": facing_variants(f"originofspawns:block/{NAME}")})
    write_json(os.path.join(ASSETS, f"items/{NAME}.json"),
               {"model": {"type": "minecraft:model", "model": f"originofspawns:block/{NAME}"}})
    return made


def main():
    write_all()
    print("wrote the display case textures, model, blockstate, and item model")


if __name__ == "__main__":
    main()
