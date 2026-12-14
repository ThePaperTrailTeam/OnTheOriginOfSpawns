"""Make the art of the open-book notebook: the book parts, the ribbons, and
the page tabs.

Usage: uv run --with pillow tools/make_notebook_art.py

The script writes to textures/gui/notebook/:
- book.png: a 9-slice of 84x84 pixels. The border is 10 pixels: the
  leather edge and the edge of the page stack. The middle 64x64 is paper.
  Tile the middle and the edges. Do not stretch them, or the grain of the
  paper and the leather stretches too.
- paper.png: the 64x64 paper of the middle, alone, for a tile.
- fold.png: 12x64, a shadow with alpha for the fold. Draw it over the full
  height of the book, at the middle, and tile it in y.
- ribbon_<chapter>.png and ribbon_<chapter>_open.png: the bookmark
  ribbons, 9 pixels wide. The last column is a soft shadow.
- tab.png and tab_open.png: the page tabs, a 9-slice of 24x14 with a
  border of 4.

The art follows design/art-guidelines.md: no pure black or pure white,
shadows move toward purple, lights move toward yellow, and each surface
keeps a soft noise.

This script needs Pillow.
"""

import math
import os
import random

from PIL import Image

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/gui/notebook")

PAPER = (233, 223, 196)

# The book.
TILE = 64
BORDER = 10
LEATHER = 7
FOLD_WIDTH = 12

# The chapters and the colors of their ribbons.
RIBBONS = {
    "contents": (158, 46, 38),
    "species": (64, 120, 58),
    "player": (50, 92, 156),
    "convergence": (110, 66, 142),
    "records": (196, 140, 46),
}
RIBBON_W = 8
RIBBON_LEN, RIBBON_OPEN_LEN = 26, 38
TAB_W, TAB_H, TAB_BORDER = 24, 14, 4


def clamp(v):
    return max(0, min(255, int(round(v))))


def shade(color, amount):
    """Make a color lighter (amount above 0) or darker, with a hue shift.

    A light moves toward yellow. A shadow moves toward purple.
    """
    r, g, b = color
    if amount >= 0:
        return (clamp(r + amount * 1.0), clamp(g + amount * 0.92), clamp(b + amount * 0.6))
    d = -amount
    return (clamp(r - d * 0.9), clamp(g - d * 1.05), clamp(b - d * 0.75))


def tile_noise(width, height, cell, rng):
    """Return smooth value noise in -1..1 that tiles with the period of the image."""
    cols, rows = max(1, width // cell), max(1, height // cell)
    grid = [[rng.uniform(-1, 1) for _ in range(cols)] for _ in range(rows)]
    values = [[0.0] * width for _ in range(height)]
    for y in range(height):
        fy = y / height * rows
        y0 = int(fy) % rows
        ty = fy - int(fy)
        ty = ty * ty * (3 - 2 * ty)
        for x in range(width):
            fx = x / width * cols
            x0 = int(fx) % cols
            tx = fx - int(fx)
            tx = tx * tx * (3 - 2 * tx)
            a = grid[y0][x0] + (grid[y0][(x0 + 1) % cols] - grid[y0][x0]) * tx
            b = grid[(y0 + 1) % rows][x0] + (grid[(y0 + 1) % rows][(x0 + 1) % cols] - grid[(y0 + 1) % rows][x0]) * tx
            values[y][x] = a + (b - a) * ty
    return values


def paper_tile(seed=7):
    """Return the 64x64 paper: a soft grain of fibers that tiles."""
    rng = random.Random(seed)
    big = tile_noise(TILE, TILE, 32, rng)
    small = tile_noise(TILE, TILE, 8, rng)
    value = [[big[y][x] * 2.5 + small[y][x] * 1.5 + rng.uniform(-1, 1) for x in range(TILE)] for y in range(TILE)]
    # Fibers: short lines, a little darker or lighter, most of them near flat.
    for _ in range(70):
        x, y = rng.uniform(0, TILE), rng.uniform(0, TILE)
        angle = rng.gauss(0, 0.5) + (math.pi / 2 if rng.random() < 0.2 else 0)
        length = rng.randint(3, 7)
        delta = rng.choice((-5, -4, -3, 3, 4))
        for step in range(length):
            px = int(x + math.cos(angle) * step) % TILE
            py = int(y + math.sin(angle) * step) % TILE
            value[py][px] += delta * (1 - step / (length + 2))
    image = Image.new("RGBA", (TILE, TILE))
    for y in range(TILE):
        for x in range(TILE):
            image.putpixel((x, y), shade(PAPER, value[y][x]) + (255,))
    return image


def book_frame():
    """Return the 9-slice of the book: the leather edge round a paper middle."""
    size = TILE + 2 * BORDER
    rng = random.Random(11)
    # The leather noise tiles with the period of the middle, so that the
    # edges can tile.
    grain = tile_noise(TILE, TILE, 8, rng)
    speck = [[rng.uniform(-1, 1) for _ in range(TILE)] for _ in range(TILE)]
    image = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    image.paste(paper_tile(), (BORDER, BORDER))
    for y in range(size):
        for x in range(size):
            depth = min(x, y, size - 1 - x, size - 1 - y)
            if depth >= BORDER:
                continue
            # Round the outer corners.
            cx = min(x, size - 1 - x)
            cy = min(y, size - 1 - y)
            if cx + cy < 2:
                continue
            nx, ny = (x - BORDER) % TILE, (y - BORDER) % TILE
            if depth < LEATHER:
                # Light from the top: the top edge is light, the bottom edge is dark.
                if y == depth:
                    light = 10
                elif size - 1 - y == depth:
                    light = -14
                else:
                    light = -2
                if depth == 0:
                    light -= 18
                elif depth == 1:
                    light += 6
                elif depth == LEATHER - 1:
                    light -= 16
                color = shade((112, 68, 40), light + grain[ny][nx] * 9 + speck[ny][nx] * 4)
                # A row of stitches, 3 pixels in from the outer edge.
                along = x if (y == depth or size - 1 - y == depth) else y
                if depth == 3 and along % 4 < 2 and cx >= 4 and cy >= 4:
                    color = shade((178, 140, 92), light * 0.5)
            elif depth == LEATHER:
                # The dark seam where the pages go into the cover.
                color = shade((112, 68, 40), -44)
            else:
                # The edges of the page stack, as thin lines of paper.
                line = depth - LEATHER - 1
                color = shade(PAPER, -22 if line == 0 else -9)
                if (x + y) % 3 == 0:
                    color = shade(color, -4)
            image.putpixel((x, y), color + (255,))
    return image


def fold_overlay():
    """Return the shadow of the fold: dark in the middle, clear at the sides."""
    image = Image.new("RGBA", (FOLD_WIDTH, TILE), (0, 0, 0, 0))
    profile = [0, 10, 22, 38, 60, 92, 92, 60, 38, 22, 10, 0]
    rng = random.Random(3)
    for y in range(TILE):
        wobble = rng.choice((0, 0, 0, 4, -4))
        for x, alpha in enumerate(profile):
            if alpha == 0:
                continue
            color = (70, 46, 62) if x in (5, 6) else (92, 66, 70)
            image.putpixel((x, y), color + (clamp(alpha + wobble),))
    return image


def ribbon(color, length):
    """Return a bookmark ribbon with a notched tail and a shadow column."""
    image = Image.new("RGBA", (RIBBON_W + 1, length), (0, 0, 0, 0))
    # Shades from the left edge to the right edge of the cloth.
    columns = [-30, 14, 18, 6, 0, 0, -12, -34]
    notch = 3
    for y in range(length):
        for x in range(RIBBON_W):
            # The notch: a V cut at the end of the ribbon.
            from_end = length - 1 - y
            middle = abs(x - (RIBBON_W - 1) / 2)
            if from_end < notch and middle < notch - from_end:
                continue
            amount = columns[x]
            # The top goes over the edge of the book: it is in shadow.
            if y < 3:
                amount -= 30
            elif y == 3:
                amount += 10
            # The weave of the cloth.
            if (x + y) % 2 == 0:
                amount -= 4
            image.putpixel((x, y), shade(color, amount) + (255,))
        # A soft shadow on the page, at the right of the ribbon.
        if y >= 3:
            image.putpixel((RIBBON_W, y), (60, 40, 52, 70))
    return image


def tab(open_tab):
    """Return a paper page tab, as a 9-slice. The left side joins the page."""
    rng = random.Random(5 if open_tab else 9)
    image = Image.new("RGBA", (TAB_W, TAB_H), (0, 0, 0, 0))
    base = PAPER if open_tab else shade(PAPER, -14)
    for y in range(TAB_H):
        for x in range(TAB_W):
            right = TAB_W - 1 - x
            bottom = TAB_H - 1 - y
            if right + min(y, bottom) < 2 and right < 2:
                continue
            color = shade(base, rng.uniform(-2, 2) + (4 if y < 2 else 0) - (6 if bottom < 2 else 0))
            edge = y == 0 or bottom == 0 or right == 0 or (right == 1 and min(y, bottom) == 1)
            if edge:
                color = shade(base, -48)
            if not open_tab and x == 0:
                color = shade(base, -30)
            image.putpixel((x, y), color + (255,))
    return image


def write_book():
    os.makedirs(OUT, exist_ok=True)
    parts = {
        "book.png": book_frame(),
        "paper.png": paper_tile(),
        "fold.png": fold_overlay(),
        "tab.png": tab(False),
        "tab_open.png": tab(True),
    }
    for name, color in RIBBONS.items():
        parts[f"ribbon_{name}.png"] = ribbon(color, RIBBON_LEN)
        parts[f"ribbon_{name}_open.png"] = ribbon(color, RIBBON_OPEN_LEN)
    for name, image in parts.items():
        image.save(os.path.join(OUT, name))
    return parts


def main():
    parts = write_book()
    print(f"wrote {len(parts)} book parts")


if __name__ == "__main__":
    main()
