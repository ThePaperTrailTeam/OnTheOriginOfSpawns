"""Make the ink art of the notebook chapters of milestones 7 to 12.

Usage: uv run --with pillow tools/make_notebook_ink.py [group ...] [--preview]

The groups are events, red_queen, arms_race, parasites, family_tree,
fossils, complete, and export. With no group named, the script makes all of them.

The art is in the ink of the notebook, as the finch heads of
tools/make_finch_heads.py: the ink color (59, 47, 34), no fill, and a small
noise of alpha on each pixel, as a pen line on paper. A few parts use gold
ink or red ink, as the chapter designs say. The paper does not show: the
page draws the paper under the art.

A grid of letters gives each drawing:
- "#": ink. "+": light ink, for hatching and for thin lines.
- "g": gold ink. "G": light gold ink.
- "r": red ink.
- ".": no ink.

The script writes to textures/gui/notebook/:

| File | Size | Use |
|---|---|---|
| event/<kind>.png | 16 x 16 | The World history: bottleneck, founder, invasion, drift, mass_extinction, radiation, extinction, return |
| red_queen/post.png | 15 x 34 | The post and the foot of the balance scale |
| red_queen/beam.png | 97 x 5 | The beam. Turn it round its middle pixel (48, 2) |
| red_queen/pan.png | 23 x 13 | A pan with its chains. Hang it from each end of the beam, at its pixel (11, 0) |
| red_queen/small_post.png, small_beam.png, small_pan.png | 5 x 10, 31 x 3, 9 x 5 | The small scale of the Contents chapter, 32 x 16 in all |
| arms_race/vs_small.png | 7 x 8 | The "v" between the 2 faces of a list line |
| arms_race/vs.png | 17 x 9 | The "vs" between the 2 faces of the right page |
| parasite/<kind>.png | 8 x 8 | The box of each kind in the list: specks of the kind on a gray patch |
| parasite/unknown.png | 8 x 8 | The pencil box of a kind that the player has not seen |
| parasite/<kind>_sketch.png | 48 x 28 | The sketch of the right page: 4 specks on a gray patch, 4 times larger |
| family_tree/portrait.png | 20 x 20 | The frame of the portrait of a generation. The head (16 x 16) goes at (2, 2) |
| family_tree/line.png | 3 x 9 | The ink line that joins 2 generations. Tile it down |
| family_tree/mutation.png | 5 x 5 | The red fork after a perk that came from a mutation |
| fossils/bone.png, lost.png, last.png | 7 x 5 | A fossil mark on the time line: bone, gold for a lost fossil, a crack for a last fossil |
| fossils/boundary.png | 3 x 9 | The black bar of a boundary fossil. Tile it down all the rows |
| fossils/gold_dot.png | 3 x 3 | The gold dot after the count of a species with a lost fossil |
| complete/frame.png | 24 x 24 | The gold frame of a complete species page. A 9-slice with a border of 4, as plate.png |
| complete/seal.png | 11 x 11 | The gold seal next to the word "Complete" |
| export/button.png, button_hover.png | 24 x 16 | The frame of the "Export the world" button, in ink, and in gold under the mouse. A 9-slice with a border of 4 |
| export/icon.png | 9 x 11 | The icon at the left of the button text: a sheet with an arrow out of it |
| plate.png | 24 x 24 | The ink frame of a plate: the chart of the Red Queen, of an arms race, the sketch of a parasite, and the time line of the fossils. A 9-slice with a border of 4 |

With --preview, it writes previews/notebook_ink.png: each drawing on the
paper of the notebook at the GUI scales 1 and 2, next to the parts of the
book that exist now: a ribbon, a tab, and a finch head.

This script needs Pillow.
"""

import json
import os
import random
import sys

from PIL import Image, ImageDraw, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
sys.path.insert(0, TOOLS)
from make_gene_marks import noise100  # noqa: E402

GUI = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/gui/notebook")
PARASITES = os.path.join(ROOT, "src/main/resources/assets/originofspawns/parasite_visuals")
PREVIEW = os.path.join(ROOT, "previews/notebook_ink.png")

INK = (59, 47, 34)
GOLD = (176, 128, 40)
RED = (150, 44, 34)
PAPER = (233, 223, 196)
COLORS = {"#": (INK, 1.0), "+": (INK, 0.55), "g": (GOLD, 1.0), "G": (GOLD, 0.6), "r": (RED, 1.0)}


def draw(grid, seed):
    """Return the drawing of a grid, with the pen noise of alpha."""
    height, width = len(grid), max(len(row) for row in grid)
    image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch in COLORS:
                color, strength = COLORS[ch]
                alpha = strength * (205 + 50 * noise100(x, y, seed) / 100)
                image.putpixel((x, y), color + (int(alpha),))
    return image


# The World history. Each event is a small ink drawing, 16 x 16.
EVENTS = {
    # A bottle with a narrow neck: few dots go through it.
    "bottleneck": [
        "................",
        "...##########...",
        "...#.+.+..+.#...",
        "...#+.+.+.+.#...",
        "....#.+..+.#....",
        ".....#.+..#.....",
        "......#..#......",
        ".......##.......",
        ".......#+.......",
        "......#..#......",
        ".....#....#.....",
        "....#..+...#....",
        "...#........#...",
        "...##########...",
        "................",
        "................",
    ],
    # A small isle with a flag on it, and the sea round it.
    "founder": [
        "................",
        "......#.........",
        "......##g.......",
        "......#ggg......",
        "......#g........",
        "......#.........",
        "......#.........",
        "....##+##.......",
        "...#+.+.+#......",
        "..#+.+.+.+#.....",
        ".##########+....",
        "................",
        ".+.+..+.+..+.+..",
        "..+..+...+...+..",
        "................",
        "................",
    ],
    # Arrows that come in from the side, into a ring.
    "invasion": [
        "................",
        "................",
        "........#####...",
        ".......#.....#..",
        "..#...#.......#.",
        "...#..#..+.+..#.",
        "####>##.+.+.+.#.",
        "...#..#..+.+..#.",
        "..#...#.......#.",
        ".......#.....#..",
        "..#.....#####...",
        "...#............",
        "####>...........",
        "...#............",
        "..#.............",
        "................",
    ],
    # A die in the air, with the lines of its throw: chance.
    "drift": [
        "................",
        "+...............",
        ".+......######..",
        "..+....#.....##.",
        "...+..#.#...#.#.",
        "......#######..#",
        "+.....#.....#..#",
        ".+....#.#...#.#.",
        "..+...#..#..#.#.",
        "...+..#...#.##..",
        "......#######...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ],
    # A skull under a falling star.
    "mass_extinction": [
        "...........+..+.",
        "............+#..",
        ".............##.",
        "....######...#..",
        "...#......#.....",
        "..#........#....",
        "..#.##..##.#....",
        "..#.##..##.#....",
        "..#...##...#....",
        "...#......#.....",
        "....#.##.#......",
        "....#.#.##......",
        ".....####.......",
        "................",
        "+.+.+.+.+.+.+.+.",
        "................",
    ],
    # One stem that splits into a fan of new branches.
    "radiation": [
        "#......#......#.",
        ".#.....#.....#..",
        "..#....#....#...",
        "...#...#...#....",
        "#...#..#..#...#.",
        ".##..#.#.#..##..",
        "...##.###.##....",
        ".....#####......",
        ".......#........",
        ".......#........",
        ".......#........",
        ".......#........",
        "......###.......",
        ".....#+.+#......",
        "................",
        "................",
    ],
    # A grave stone with a cross.
    "extinction": [
        "................",
        "......####......",
        ".....#....#.....",
        "....#..##..#....",
        "....#.####.#....",
        "....#..##..#....",
        "....#..##..#....",
        "....#......#....",
        "....#.+.+..#....",
        "....#..+.+.#....",
        "....#......#....",
        "...##########...",
        "..+.+.+..+.+.+..",
        "................",
        "................",
        "................",
    ],
    # A shoot that comes back up out of the ground, in gold ink.
    "return": [
        "................",
        "........gg......",
        ".......gGGg.....",
        "...gg..gGg......",
        "..gGGg.g........",
        "...gGgg.........",
        ".....gg.........",
        "......g.........",
        "......g.........",
        "......g.........",
        "...#########....",
        "..#+.+.+.+.+#...",
        ".#.+.+..+.+..#..",
        "................",
        "................",
        "................",
    ],
}
# The arrow heads of the invasion drawing.
COLORS[">"] = (INK, 1.0)


def red_queen():
    made = {}
    # The post: a tall post on a stepped foot, with a ring at the top for
    # the beam.
    post = ["......###......", ".....#...#.....", "......###......"]
    post += [".......#......."] * 25
    post += ["......#+#......", ".....#+.+#.....", "....#######....", "...#+.+.+.+#...", ".#############."]
    made["post"] = post
    # The beam: thin at the ends, thicker at the middle, with a hook at each
    # end for the chains of the pans.
    beam = ["#" + "." * 95 + "#",
            "#" + "#" * 95 + "#",
            "." + "+" * 30 + "#" * 35 + "+" * 30 + ".",
            "." * 47 + "###" + "." * 47,
            "." * 48 + "#" + "." * 48]
    made["beam"] = [row[:97] for row in beam]
    # A pan: 2 chains from one point, and a shallow bowl.
    made["pan"] = [
        "...........#...........",
        "..........#.#..........",
        ".........+...+.........",
        "........#.....#........",
        ".......+.......+.......",
        "......#.........#......",
        ".....+...........+.....",
        "....#.............#....",
        "...+...............+...",
        "#######################",
        ".#+.+.+.+.+.+.+.+.+.+#.",
        "..#.................#..",
        "...#################...",
    ]
    made["small_post"] = ["..#..", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..", ".#+#.", "#####", "....."]
    made["small_beam"] = ["#" + "." * 29 + "#", "#" * 31, "." * 15 + "#" + "." * 15]
    made["small_pan"] = ["....#....", "..+...+..", "#########", ".#+.+.+#.", "..#####.."]
    return made


ARMS_RACE = {
    "vs_small": ["#.....#", "#.....#", ".#...#.", ".#...#.", "..#.#..", "..#.#..", "...#...", "......."],
    "vs": [
        "#.....#....####..",
        "#.....#...#....#.",
        ".#...#....#......",
        ".#...#.....###...",
        "..#.#.........#..",
        "..#.#.........#..",
        "...#......#...#..",
        "...#.......###...",
        ".................",
    ],
}


def parasite_art():
    """The box and the sketch of each parasite kind, from its speck file."""
    made = {}
    patch = (150, 146, 138)
    for file in sorted(os.listdir(PARASITES)):
        kind = file[:-5]
        with open(os.path.join(PARASITES, file)) as f:
            data = json.load(f)
        palette = {k: tuple(int(v[i:i + 2], 16) for i in (1, 3, 5)) for k, v in data["palette"].items()}
        colors = {"L": palette["light"], "M": palette.get("mid", palette["light"]), "D": palette["dark"]}
        stamps = [[(x, y, ch) for y, row in enumerate(stamp) for x, ch in enumerate(row) if ch != "."]
                  for stamp in data["stamps"]]
        rng = random.Random(kind)

        def patch_image(w, h, count, scale):
            image = Image.new("RGBA", (w * scale, h * scale), (0, 0, 0, 0))
            cells = {}
            for y in range(h):
                for x in range(w):
                    k = 1 + 0.12 * (noise100(x, y, 7700) - 50) / 100
                    cells[(x, y)] = tuple(int(c * k) for c in patch)
            placed = 0
            tries = 0
            taken = set()
            while placed < count and tries < 200:
                tries += 1
                stamp = rng.choice(stamps)
                x0, y0 = rng.randint(1, w - 4), rng.randint(1, h - 4)
                spots = [(x0 + dx, y0 + dy, ch) for dx, dy, ch in stamp]
                if any((x, y) in taken or not (0 < x < w - 1 and 0 < y < h - 1) for x, y, _ in spots):
                    continue
                for x, y, ch in spots:
                    base = cells[(x, y)]
                    cells[(x, y)] = tuple(round(b + (c - b) * 0.85) for b, c in zip(base, colors[ch]))
                    for dx in (-1, 0, 1):
                        for dy in (-1, 0, 1):
                            taken.add((x + dx, y + dy))
                placed += 1
            for (x, y), color in cells.items():
                for i in range(scale):
                    for j in range(scale):
                        image.putpixel((x * scale + i, y * scale + j), color + (255,))
            return image

        made[kind] = patch_image(8, 8, 2, 1)
        made[kind + "_sketch"] = patch_image(12, 7, 4, 4)
        # An ink edge round the box, as a pen frame on the page.
        for image in (made[kind],):
            for i in range(8):
                for x, y in ((i, 0), (i, 7), (0, i), (7, i)):
                    image.putpixel((x, y), INK + (215 + 40 * noise100(x, y, 7701) // 100,))
    made["unknown"] = draw(["+.+.+.++", "+......+", ".......+", "+.......", "+......+", ".......+",
                            "+.......", "++.+.+.+"], 7702)
    return made


FAMILY_TREE = {
    # An oval frame of ink round the head, with a small ornament at the top
    # and the bottom.
    "portrait": [
        "........####........",
        "......##.gg.##......",
        "....##........##....",
        "...#............#...",
        "..#..............#..",
        "..#..............#..",
        ".#................#.",
        ".#................#.",
        "#..................#",
        "#..................#",
        "#..................#",
        "#..................#",
        ".#................#.",
        ".#................#.",
        "..#..............#..",
        "..#..............#..",
        "...#............#...",
        "....##........##....",
        "......##.gg.##......",
        "........####........",
    ],
    "line": [".#.", ".#.", ".#+", ".#.", "+#.", ".#.", ".#.", ".#+", ".#."],
    # The mark after a perk that came from a mutation: a fork in red ink, as
    # a branch of the tree that splits.
    "mutation": ["r...r", ".r.r.", "..r..", "..r..", "..r.."],
}

FOSSILS = {
    "bone": ["#.....#", "##+++##", ".#+.+#.", "##+++##", "#.....#"],
    "lost": ["g.....g", "ggGGGgg", ".gG.Gg.", "ggGGGgg", "g.....g"],
    "last": ["#.....#", "##+#+##", ".#.#+#.", "##+#+##", "#..#..#"],
    "boundary": ["###", "#+#", "###", "#+#", "###", "#+#", "###", "#+#", "###"],
    "gold_dot": [".g.", "gGg", ".g."],
}

def plate_grid():
    """The frame of a plate: a double ink line, the inner line lighter, with a
    small mark at each corner. 24 x 24, a 9-slice with a border of 4."""
    rows = ["#" * 24, "#" + "+" * 22 + "#"]
    for r in range(2, 22):
        inner = ".##" + "." * 14 + "##." if r in (3, 20) else "." * 20
        rows.append("#+" + inner + "+#")
    rows += ["#" + "+" * 22 + "#", "#" * 24]
    return rows


def complete_grid():
    """The gold frame of a complete species page: the plate frame in gold ink,
    with a small leaf at each corner. 24 x 24, a 9-slice with a border of 4."""
    rows = ["g" * 24, "g" + "G" * 22 + "g"]
    for r in range(2, 22):
        inner = ".gg" + "." * 14 + "gg." if r in (3, 20) else "." * 20
        rows.append("gG" + inner + "Gg")
    rows += ["g" + "G" * 22 + "g", "g" * 24]
    return rows


COMPLETE = {
    # The seal next to the word "Complete": a round gold seal with a star.
    "seal": [
        "...ggggg...",
        "..gG...Gg..",
        ".g...g...g.",
        "gG...g...Gg",
        "g..ggggg..g",
        "g...ggg...g",
        "g...g.g...g",
        "gG.......Gg",
        ".g.......g.",
        "..gG...Gg..",
        "...ggggg...",
    ],
}

EXPORT = {
    # The frame of the "Export the world" button: one ink line with light
    # ink inside. 24 x 16, a 9-slice with a border of 4.
    "button": ["#" * 24] + ["#" + "+" * 22 + "#"] + ["#+" + "." * 20 + "+#"] * 12
              + ["#" + "+" * 22 + "#", "#" * 24],
    # The button under the mouse: the same frame in gold ink.
    "button_hover": ["g" * 24] + ["g" + "G" * 22 + "g"] + ["gG" + "." * 20 + "Gg"] * 12
                    + ["g" + "G" * 22 + "g", "g" * 24],
    # The icon at the left of the text: a sheet with a folded corner, and an
    # arrow that goes out of it.
    "icon": [
        "######...",
        "#....##..",
        "#....#+#.",
        "#....####",
        "#..#....#",
        "#...#...#",
        "#.#####.#",
        "#...#...#",
        "#..#....#",
        "#.......#",
        "#########",
    ],
}

GROUPS = ("events", "red_queen", "arms_race", "parasites", "family_tree", "fossils", "complete", "export")


def make(group):
    """Return {path: image} for a group."""
    out = {}
    if group == "events":
        for i, (kind, grid) in enumerate(EVENTS.items()):
            out[f"event/{kind}.png"] = draw(grid, 7100 + i)
    elif group == "red_queen":
        for i, (name, grid) in enumerate(red_queen().items()):
            out[f"red_queen/{name}.png"] = draw(grid, 7200 + i)
    elif group == "arms_race":
        for i, (name, grid) in enumerate(ARMS_RACE.items()):
            out[f"arms_race/{name}.png"] = draw(grid, 7300 + i)
    elif group == "parasites":
        for name, image in parasite_art().items():
            out[f"parasite/{name}.png"] = image
    elif group == "family_tree":
        for i, (name, grid) in enumerate(FAMILY_TREE.items()):
            out[f"family_tree/{name}.png"] = draw(grid, 7400 + i)
    elif group == "fossils":
        for i, (name, grid) in enumerate(FOSSILS.items()):
            out[f"fossils/{name}.png"] = draw(grid, 7500 + i)
        out["plate.png"] = draw(plate_grid(), 7600)
    elif group == "complete":
        out["complete/frame.png"] = draw(complete_grid(), 7700)
        out["complete/seal.png"] = draw(COMPLETE["seal"], 7701)
    elif group == "export":
        for i, (name, grid) in enumerate(EXPORT.items()):
            out[f"export/{name}.png"] = draw(grid, 7800 + i)
    return out


def write(made):
    for path, image in made.items():
        full = os.path.join(GUI, path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        image.save(full)


def preview(made):
    """Each drawing on the paper, at GUI scale 1 and 2, with parts of the book now."""
    font = ImageFont.load_default(size=11)
    paper = Image.open(os.path.join(GUI, "paper.png")).convert("RGBA")
    refs = [("ribbon (now)", Image.open(os.path.join(GUI, "ribbon_species.png")).convert("RGBA")),
            ("tab (now)", Image.open(os.path.join(GUI, "tab.png")).convert("RGBA")),
            ("finch head (now)", Image.open(os.path.join(GUI, "finch/ground_beak.png")).convert("RGBA"))]
    items = refs + [(p[:-4], im) for p, im in made.items()]
    pad, width = 14, 1400
    # A flow layout: each item is its name, then the drawing at scale 1 and
    # at scale 2 side by side.
    places, x, y, row_h = [], pad, 24, 0
    for name, im in items:
        w = max(im.width * 3 + 6, len(name) * 6 + 4)
        h = im.height * 2 + 18
        if x + w > width - pad:
            x, y, row_h = pad, y + row_h + pad, 0
        places.append((name, im, x, y))
        x += w + pad
        row_h = max(row_h, h)
    height = y + row_h + pad
    sheet = Image.new("RGBA", (width, height))
    for yy in range(0, height, paper.height):
        for xx in range(0, width, paper.width):
            sheet.alpha_composite(paper, (xx, yy))
    draw_ = ImageDraw.Draw(sheet)
    draw_.text((pad, 6), "Notebook ink art on the page paper: each drawing at GUI scale 1, then 2",
               fill=INK, font=font)
    for name, im, x, y in places:
        draw_.text((x, y), name, fill=INK, font=font)
        sheet.alpha_composite(im, (x, y + 16))
        big = im.resize((im.width * 2, im.height * 2), Image.NEAREST)
        sheet.alpha_composite(big, (x + im.width + 6, y + 16))
    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    sheet.convert("RGB").save(PREVIEW)
    print("wrote", PREVIEW)


def main():
    groups = [a for a in sys.argv[1:] if not a.startswith("-")] or list(GROUPS)
    made = {}
    for group in groups:
        made.update(make(group))
    write(made)
    print("wrote", len(made), "files to", GUI)
    if "--preview" in sys.argv:
        preview(made)


if __name__ == "__main__":
    main()
