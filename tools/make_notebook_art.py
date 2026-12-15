"""Make the art of the open-book notebook: the book parts, the ribbons, the
page tabs, and the faces of the mobs.

Usage: uv run --with pillow tools/make_notebook_art.py [book] [faces] [--preview]

With no part named, the script makes the book parts and the faces.
With --preview, it also writes previews/notebook_art.png.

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
- face/<species>.png: the face of each species, 16x16.
- face/unknown/<species>.png: the gray silhouette of the face.
- face/other_mod.png: the gray face of a mob of another mod. The mod has
  no face for such a mob, so the export and the poster show this face.

The art follows design/art-guidelines.md: no pure black or pure white,
shadows move toward purple, lights move toward yellow, and each surface
keeps a soft noise.

This script needs Pillow. The faces also need the vanilla textures from a
Loom cache. tools/preview_genes.py finds them, and it gives the cubes of
each mob.
"""

import contextlib
import io
import math
import os
import random
import sys

from PIL import Image, ImageDraw, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/gui/notebook")
SPECIES_DIR = os.path.join(ROOT, "src/main/resources/data/originofspawns/originofspawns/family")
PREVIEW = os.path.join(ROOT, "previews/notebook_art.png")

PAPER = (233, 223, 196)
INK = (59, 47, 34)

# The book.
TILE = 64
BORDER = 10
LEATHER = 7
FOLD_WIDTH = 12
# The default size of the whole book, in GUI pixels.
BOOK_W, BOOK_H = 368, 224
PAGE_MARGIN = 8

# The chapters and the colors of their ribbons.
RIBBONS = {
    "contents": (158, 46, 38),
    "species": (64, 120, 58),
    "player": (50, 92, 156),
    "convergence": (110, 66, 142),
    "records": (196, 140, 46),
    # The chapters of design/notebook/chapters.md. Each color differs in hue
    # from its neighbors, so 2 ribbons side by side do not look alike.
    "world": (38, 122, 126),
    "breeding": (178, 76, 108),
    "lineage": (66, 62, 78),
    "voyage": (206, 98, 42),
    "fossils": (128, 116, 94),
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


# The faces.
FACE = 16
HEAD_BONES = ("head", "ear", "horn", "nose", "snout", "mouth", "eye", "jaw", "beard", "hat")
ALL_BONES = "all"
# The head of a horse, with the head turned level.
HORSE_HEAD = ("head", "upper_mouth", "left_ear", "right_ear")

# How to draw the face of a species. "bones" picks the cubes, "turn" and
# "tilt" turn the view, "pivots" moves or levels bones, and "crop" is
# (x, y, w, h) in texels of the view, or a named crop. The face is then
# drawn at 2 times its size if it fits in 16x16, or at 1 time.
FACE_LOOKS = {
    "bee": {"bones": {"body", "left_antenna", "right_antenna"}},
    # The horses: the middle of the front of the head, with the two
    # columns of each side face that hold the eye, and the front of the
    # mouth under it. The holes of the skeleton skull get a dark fill.
    # The camel husk: the front of the head and the snout, made lighter,
    # because the texture is dark.
    "camel_husk": {"bones": {"head", "left_ear", "right_ear"}, "crop": (1, 0, 8, 8), "lift": 0.7},
    "creaking": {},
    # The endermite shows its side, so that it reads as a bug.
    "endermite": {"bones": ALL_BONES, "turn": -90, "crop": "center8"},
    "evoker": {"crop": (0, 2, 8, 8)},
    "ghast": {"bones": {"body"}},
    # The goat: the face and the start of the horns. The white face gets a
    # darker edge, so that it does not melt into the paper.
    "goat": {"crop": (2, 3, 8, 8), "edge": True},
    "hoglin": {"crop": "center"},
    "iron_golem": {"crop": (0, 2, 8, 8)},
    "llama": {"crop": (0, 0, 8, 8)},
    "magma_cube": {"bones": ALL_BONES},
    "panda": {"crop": "center"},
    # The phantom: the top and the front of the head, which are next to
    # each other in the texture, with the glowing eyes.
    "phantom": {"compose": [(None, (5, 0, 7, 8), (0, 0)), ("PHANTOM_EYES_PATH", (5, 0, 7, 8), (0, 0))],
                "size": (7, 8)},
    "piglin": {"crop": "center8"},
    "piglin_brute": {"crop": "center8"},
    "pillager": {"crop": (0, 2, 8, 8)},
    "polar_bear": {"crop": "center8"},
    "ravager": {"crop": (2, 8, 16, 16)},
    "shulker": {"bones": {"lid", "head", "base"}, "pivots": {"lid": (0, 17, 0)}, "crop": "bottom"},
    "silverfish": {"bones": ALL_BONES, "crop": "center8"},
    "skeleton_horse": {"compose": [(None, (8, 20, 4, 5), (2, 0)), (None, (2, 20, 2, 5), (0, 0)), (None, (16, 20, 2, 5), (6, 0)),
                        (None, (5, 30, 4, 3), (2, 5)), (None, (4, 30, 1, 3), (1, 5)), (None, (9, 30, 1, 3), (6, 5))],
                        "size": (8, 8), "holes": True},
    "slime": {"bones": ALL_BONES},
    "vindicator": {"crop": (0, 2, 8, 8)},
    "witch": {"crop": (1, 10, 8, 8)},
    "zoglin": {"crop": "center"},
    "zombie_horse": {"compose": [(None, (8, 20, 4, 5), (2, 0)), (None, (3, 20, 2, 5), (0, 0)), (None, (15, 20, 2, 5), (6, 0)),
                        (None, (5, 30, 4, 3), (2, 5)), (None, (4, 30, 1, 3), (1, 5)), (None, (9, 30, 1, 3), (6, 5))],
                        "size": (8, 8)},
    # The nautilus: the opening of the shell, with the eye and the
    # tentacles, from the side.
    "zombie_nautilus": {"bones": ALL_BONES, "turn": 90, "crop": (13, 9, 8, 8)},
    "zombified_piglin": {"crop": (1, 0, 8, 8)},
    "bogged": {"crop": "bottom8"},
    "breeze": {"crop": "center8"},
    # The neutral species and the bosses.
    # The armadillo shows its side, so that the plates of its shell read.
    "armadillo": {"bones": ALL_BONES, "turn": -90, "crop": (2, 0, 16, 10)},
    # The camel: the top of the long head, with the eyes and the snout.
    "camel": {"crop": "top"},
    # The fish show the head from the side, with the eye and the gill.
    # The pale faces (the cod, the sulfur cube, the elder guardian) get a
    # darker edge, as the goat does.
    "cod": {"bones": ALL_BONES, "turn": 90, "crop": (0, 0, 8, 6), "edge": True},
    # The salmon shows the front half of its body at 1 time: the head alone
    # does not read as a fish.
    "salmon": {"bones": ALL_BONES, "turn": 90, "crop": (0, 0, 16, 8), "edge": True},
    "tropical_fish": {"bones": ALL_BONES, "turn": 90, "crop": (0, 0, 8, 4)},
    "pufferfish": {"bones": ALL_BONES},
    "ender_dragon": {"crop": "center"},
    # The horse: the same parts of the texture as the other horses.
    "horse": {"compose": [(None, (8, 20, 4, 5), (2, 0)), (None, (3, 20, 2, 5), (0, 0)), (None, (15, 20, 2, 5), (6, 0)),
                          (None, (5, 30, 4, 3), (2, 5)), (None, (4, 30, 1, 3), (1, 5)), (None, (9, 30, 1, 3), (6, 5))],
              "size": (8, 8)},
    # The nautilus: half of the striped shell, the eye, and the tentacles,
    # at 1 time. The pale shell gets a darker edge.
    "nautilus": {"bones": ALL_BONES, "turn": 90, "crop": (8, 2, 16, 15), "edge": True},
    # The parrot is small. Its whole side shows, so that the colors read.
    "parrot": {"bones": ALL_BONES, "turn": -90},
    # The sniffer: the side of the head, with the eye, the yellow beak, and
    # the edge of the moss.
    "sniffer": {"bones": ALL_BONES, "turn": -90, "crop": (44, 12, 16, 16)},
    "squid": {"bones": ALL_BONES, "crop": (2, 4, 8, 8)},
    # The glow squid has the model of the squid, and its eyes are wider
    # apart: its face shows the whole head at 1 time.
    "glow_squid": {"bones": ALL_BONES, "crop": (0, 1, 12, 12)},
    "strider": {"bones": ALL_BONES, "crop": (0, 0, 16, 16)},
    "sulfur_cube": {"bones": ALL_BONES, "crop": "center", "edge": True},
    # The mobs with no family file of their own. The donkey and the mule
    # have the layout of the horse. The vex and the tadpole have no model in
    # tools/preview_genes.py: their faces come from the vanilla textures.
    "donkey": {"compose": [(None, (8, 20, 4, 5), (2, 0)), (None, (3, 20, 2, 5), (0, 0)), (None, (15, 20, 2, 5), (6, 0)),
                           (None, (5, 30, 4, 3), (2, 5)), (None, (4, 30, 1, 3), (1, 5)), (None, (9, 30, 1, 3), (6, 5))],
               "size": (8, 8)},
    "mule": {"compose": [(None, (8, 20, 4, 5), (2, 0)), (None, (3, 20, 2, 5), (0, 0)), (None, (15, 20, 2, 5), (6, 0)),
                         (None, (5, 30, 4, 3), (2, 5)), (None, (4, 30, 1, 3), (1, 5)), (None, (9, 30, 1, 3), (6, 5))],
             "size": (8, 8)},
    "vex": {"vanilla": ("assets/minecraft/textures/entity/illager/vex.png", (5, 5, 5, 5))},
    # The tadpole: hand pixels in the colors of its vanilla texture, seen
    # from above. A round head with the two dark eyes, and a tail that
    # tapers and bends. "O" is the dark edge, "D" the dark body, "B" the
    # body, "L" the light, and "E" the eyes.
    "tadpole": {"grid": ["................",
                         "................",
                         "................",
                         "....OOOO........",
                         "...ODBBDO.......",
                         "..OEELBEEO......",
                         "..OEDBBEEO......",
                         "..OBBLLBBO......",
                         "..ODBBBBDOOO....",
                         "...ODBBDDBBDOO..",
                         "....OOOOOODDBDO.",
                         "..........OOOO..",
                         "................",
                         "................",
                         "................",
                         "................"],
                "palette": {"O": "#2E1C0E", "D": "#492F19", "B": "#634933", "L": "#7A604A", "E": "#160A00"}},
    "elder_guardian": {"edge": True},
    # The rabbit: the face and the lower part of the ears, at 2 times.
    "rabbit": {"crop": (0, 2, 5, 8)},
    # The wither: the middle head, which is the largest.
    "wither": {"crop": "center8"},
    # The finch has no families, so it is not in the family folder. Its head
    # is 3 texels, too small for a face, so the face is drawn by hand pixels
    # with the colors of the finch spawn egg: the brown variant, the ground
    # beak, and the eye ring.
    "finch": {"grid": [
        "................",
        ".......oooo.....",
        ".....oHHHhhkO...",
        "....oHHhhshkkO..",
        "...oHhhhkhskkKO.",
        "...ohEErhhksKkO.",
        "..gghEErhkkskKO.",
        ".gggvhhhkkkwwKO.",
        "TgggvuvhkkwewwO.",
        ".GGGuuuvkwwewO..",
        "..GGuUuuvwwewO..",
        "...buUuuuvwwO...",
        "....bvuuuvwO....",
        ".....BBBBOO.....",
        "................",
        "................",
    ]},
}

# The species with genes that have no family file.
EXTRA_SPECIES = ("finch", "donkey", "mule", "mooshroom", "ocelot", "vex", "tadpole", "glow_squid")


def species_ids():
    return sorted(set(os.listdir(SPECIES_DIR)) | set(EXTRA_SPECIES))


def face_view(preview, render3d, species):
    """Return the view of the face of a species, with one pixel for each texel."""
    look = FACE_LOOKS.get(species, {})
    if "grid" in look:
        return grid_face(look["grid"], look.get("palette")), None
    if "vanilla" in look:
        # A mob with no model in tools/preview_genes.py: a part of its
        # vanilla texture, as (path, (x, y, w, h)).
        path, (x, y, w, h) = look["vanilla"]
        with contextlib.redirect_stdout(io.StringIO()):
            texture = preview.find_zombie_texture(path).convert("RGBA")
        return texture.crop((x, y, x + w, y + h)), look.get("crop")
    preview.set_mob(species)
    if "compose" in look:
        return compose_face(preview, species, look), look.get("crop")
    with contextlib.redirect_stdout(io.StringIO()):
        texture = preview.zombie(preview.find_zombie_texture(preview.SPECIES[species][0]), [])
        cubes = preview.cubes_of(texture, [])
    bones = look.get("bones")
    if bones == ALL_BONES:
        chosen = cubes
    elif bones:
        chosen = [c for c in cubes if c["bone"] in bones]
    else:
        chosen = [c for c in cubes if any(k in c["bone"] for k in HEAD_BONES)]
    # An outer layer is a little larger than its cube. Keep it on the texel
    # grid of the cube.
    chosen = [dict(c, inflate=min(c["inflate"], 0.01)) for c in chosen]
    pivots = dict(preview.pivots())
    grow = preview.MOB["grow"]
    for bone, pivot in look.get("pivots", {}).items():
        pivots[bone] = tuple(v * grow for v in pivot)
    sub = 4
    view = render3d.render(chosen, pivots, look.get("turn", 0), look.get("tilt", 0), sub, (240, 240), center=(0, 0))
    view = view.crop(view.getbbox())
    block = sub * grow
    width, height = round(view.width / block), round(view.height / block)
    texels = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    for y in range(height):
        for x in range(width):
            sx = min(view.width - 1, int((x + 0.5) * block))
            sy = min(view.height - 1, int((y + 0.5) * block))
            texels.putpixel((x, y), view.getpixel((sx, sy)))
    return texels, look.get("crop")


def grid_face(grid, palette=None):
    """Return a face drawn by hand pixels, in the palette of the look or of the finch spawn egg."""
    from make_finch_spawn_egg import PALETTE
    palette = {k: tuple(int(v[i:i + 2], 16) for i in (1, 3, 5)) for k, v in palette.items()} if palette else PALETTE
    image = Image.new("RGBA", (len(grid[0]), len(grid)), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            if ch != ".":
                image.putpixel((x, y), palette[ch] + (255,))
    return image


def compose_face(preview, species, look):
    """Return a face made from regions of the vanilla textures.

    Each entry of "compose" is (path, (x, y, w, h), (dx, dy)). The path is
    the name of a texture path in tools/preview_genes.py, or None for the
    texture of the species. A later entry goes over an earlier one.
    """
    textures = {}
    width, height = look["size"]
    image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    for path, (x, y, w, h), (dx, dy) in look["compose"]:
        if path not in textures:
            name = preview.SPECIES[species][0] if path is None else getattr(preview, path)
            with contextlib.redirect_stdout(io.StringIO()):
                textures[path] = preview.find_zombie_texture(name)
        image.alpha_composite(textures[path].crop((x, y, x + w, y + h)), (dx, dy))
    return image


def lift(face, power):
    """Make a dark face lighter. Each channel goes to 255 * (c / 255) ** power.

    A power under 1 lifts the dark values most, and keeps the hue.
    """
    image = face.copy()
    pixels = image.load()
    for y in range(image.height):
        for x in range(image.width):
            r, g, b, a = pixels[x, y]
            if a:
                pixels[x, y] = tuple(clamp(255 * (c / 255) ** power) for c in (r, g, b)) + (a,)
    return image


def fill_holes(face):
    """Fill the clear pixels in the box of a face with a dark color, as the
    inside of a skull that shows through its holes."""
    image = face.copy()
    pixels = image.load()
    left, top, right, bottom = image.getbbox()
    for y in range(top, bottom):
        for x in range(left, right):
            if not pixels[x, y][3]:
                pixels[x, y] = (58, 52, 64, 255)
    return image


def dark_edge(face):
    """Shade the outer pixels of a pale face, so that it shows on the paper."""
    image = face.copy()
    pixels = image.load()
    source = face.load()
    for y in range(image.height):
        for x in range(image.width):
            if not source[x, y][3]:
                continue
            outer = any(not (0 <= x + dx < image.width and 0 <= y + dy < image.height)
                        or not source[x + dx, y + dy][3]
                        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if outer:
                pixels[x, y] = shade(source[x, y][:3], -40) + (255,)
    return image


def crop_face(texels, crop):
    width, height = texels.size
    if crop == "center":
        w, h = min(width, FACE), min(height, FACE)
        box = ((width - w) // 2, (height - h) // 2, w, h)
    elif crop == "center8":
        w, h = min(width, 8), min(height, 8)
        box = ((width - w + 1) // 2, (height - h) // 2, w, h)
    elif crop == "top":
        w, h = min(width, 8), min(height, 8)
        box = ((width - w) // 2, 0, w, h)
    elif crop == "bottom8":
        w, h = min(width, 8), min(height, 8)
        box = ((width - w) // 2, height - h, w, h)
    elif crop == "bottom":
        w, h = min(width, FACE), min(height, FACE)
        box = ((width - w) // 2, height - h, w, h)
    elif crop:
        box = crop
    else:
        box = (0, 0, width, height)
    x, y, w, h = box
    return texels.crop((x, y, x + w, y + h))


def fit_face(face):
    """Put a face in the middle of a 16x16 image, at 2 times if it fits."""
    scale = 2 if face.width <= 8 and face.height <= 8 else 1
    if face.width * scale > FACE or face.height * scale > FACE:
        raise ValueError(f"a face of {face.size} does not fit in {FACE}x{FACE}")
    big = face.resize((face.width * scale, face.height * scale), Image.NEAREST)
    image = Image.new("RGBA", (FACE, FACE), (0, 0, 0, 0))
    image.alpha_composite(big, ((FACE - big.width) // 2, (FACE - big.height) // 2))
    return image


def silhouette(face):
    """Return the gray pencil silhouette of a face, for an unknown species."""
    image = Image.new("RGBA", face.size, (0, 0, 0, 0))
    alpha = face.getchannel("A")
    fill, edge, light = (138, 132, 124), (108, 102, 100), (154, 149, 136)
    for y in range(face.height):
        for x in range(face.width):
            if alpha.getpixel((x, y)) < 128:
                continue
            inside = all(0 <= x + dx < face.width and 0 <= y + dy < face.height
                         and alpha.getpixel((x + dx, y + dy)) >= 128
                         for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            color = fill if inside else edge
            if inside and y > 0 and alpha.getpixel((x, y - 1)) >= 128 and y < 3:
                color = light
            image.putpixel((x, y), color + (255,))
    return image


def write_faces():
    sys.path.insert(0, TOOLS)
    import preview_genes
    import render3d
    os.makedirs(os.path.join(OUT, "face", "unknown"), exist_ok=True)
    faces = {}
    for species in species_ids():
        texels, crop = face_view(preview_genes, render3d, species)
        face = fit_face(crop_face(texels, crop))
        look = FACE_LOOKS.get(species, {})
        if look.get("holes"):
            face = fill_holes(face)
        if "lift" in look:
            face = lift(face, look["lift"])
        if look.get("edge"):
            face = dark_edge(face)
        face.save(os.path.join(OUT, "face", species + ".png"))
        silhouette(face).save(os.path.join(OUT, "face", "unknown", species + ".png"))
        faces[species] = face
    other_mod_face().save(os.path.join(OUT, "face", "other_mod.png"))
    return faces


# The gray face of a mob of another mod: a plain block head with two eyes
# and a mouth, at 2 times. "L" is the light edge, "M" the face, "D" the
# shadow edge, "E" the eyes and the mouth.
OTHER_MOD_FACE = [
    "LLLLLLLM",
    "LMMMMMMD",
    "LMMMMMMD",
    "LEEMMEED",
    "LMMMMMMD",
    "LMMEEMMD",
    "LMMMMMMD",
    "MDDDDDDD",
]


def other_mod_face():
    """Return the gray face of a mob of another mod, with a soft noise."""
    gray = (142, 140, 138)
    colors = {"L": shade(gray, 22), "M": gray, "D": shade(gray, -26), "E": shade(gray, -82)}
    rng = random.Random(4100)
    image = Image.new("RGBA", (8, 8), (0, 0, 0, 0))
    for y, row in enumerate(OTHER_MOD_FACE):
        for x, ch in enumerate(row):
            image.putpixel((x, y), shade(colors[ch], rng.uniform(-5, 5)) + (255,))
    return fit_face(image)


def nine_slice(source, border, width, height):
    """Draw a 9-slice at a size. The middle and the edges tile."""
    image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    s = source.width
    middle = s - 2 * border

    def tile(box, x0, y0, w, h):
        part = source.crop(box)
        for y in range(y0, y0 + h, part.height):
            for x in range(x0, x0 + w, part.width):
                piece = part.crop((0, 0, min(part.width, x0 + w - x), min(part.height, y0 + h - y)))
                image.alpha_composite(piece, (x, y))

    inner_w, inner_h = width - 2 * border, height - 2 * border
    tile((border, border, s - border, s - border), border, border, inner_w, inner_h)
    tile((border, 0, border + middle, border), border, 0, inner_w, border)
    tile((border, s - border, border + middle, s), border, height - border, inner_w, border)
    tile((0, border, border, border + middle), 0, border, border, inner_h)
    tile((s - border, border, s, border + middle), width - border, border, border, inner_h)
    for sx, dx in ((0, 0), (s - border, width - border)):
        for sy, dy in ((0, 0), (s - border, height - border)):
            image.alpha_composite(source.crop((sx, sy, sx + border, sy + border)), (dx, dy))
    return image


def book_preview(parts):
    """Draw the book at its default size, with the ribbons and the tabs."""
    margin_top = 6
    image = Image.new("RGBA", (BOOK_W + 24, BOOK_H + margin_top + 16), PAPER + (255,))
    shadow = Image.new("RGBA", image.size, (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((4, margin_top + 4, BOOK_W + 4, margin_top + BOOK_H + 4), 3,
                                             fill=(60, 40, 52, 90))
    image.alpha_composite(shadow)
    book = nine_slice(parts["book.png"], BORDER, BOOK_W, BOOK_H)
    fold = parts["fold.png"]
    for y in range(0, BOOK_H, fold.height):
        book.alpha_composite(fold.crop((0, 0, fold.width, min(fold.height, BOOK_H - y))),
                             ((BOOK_W - FOLD_WIDTH) // 2, y))
    image.alpha_composite(book, (0, margin_top))
    # The tabs of the Species chapter, on the outer edge of the right page.
    right_edge = BOOK_W - BORDER
    for i, open_tab in enumerate((False, True, False, False)):
        part = parts["tab_open.png" if open_tab else "tab.png"]
        width = 18 if open_tab else 14
        piece = nine_slice_h(part, TAB_BORDER, width + BORDER)
        image.alpha_composite(piece, (right_edge - BORDER + 2, margin_top + 26 + i * 18))
    # The ribbons, from the top edge. The Species chapter is open.
    for i, name in enumerate(RIBBONS):
        key = f"ribbon_{name}_open.png" if name == "species" else f"ribbon_{name}.png"
        image.alpha_composite(parts[key], (BORDER + 14 + i * 13, margin_top - 2))
    return image


def nine_slice_h(source, border, width):
    """Draw a 9-slice of one row at a width: the middle tiles in x."""
    image = Image.new("RGBA", (width, source.height), (0, 0, 0, 0))
    middle = source.crop((border, 0, source.width - border, source.height))
    image.alpha_composite(source.crop((0, 0, border, source.height)), (0, 0))
    for x in range(border, width - border, middle.width):
        image.alpha_composite(middle.crop((0, 0, min(middle.width, width - border - x), source.height)), (x, 0))
    image.alpha_composite(source.crop((source.width - border, 0, source.width, source.height)), (width - border, 0))
    return image


def write_preview(parts, faces):
    scale = 2
    book = book_preview(parts)
    book = book.resize((book.width * scale, book.height * scale), Image.NEAREST)
    font = ImageFont.load_default(size=12)
    columns, cell_w, cell_h = 9, 150, 100
    rows = (len(faces) + columns - 1) // columns
    grid_h = rows * cell_h + 16
    paper = paper_tile()
    width = max(book.width, columns * cell_w) + 32
    sheet = Image.new("RGBA", (width, book.height + grid_h + 48), (0, 0, 0, 0))
    for y in range(0, sheet.height, TILE * scale):
        for x in range(0, sheet.width, TILE * scale):
            sheet.alpha_composite(paper.resize((TILE * scale, TILE * scale), Image.NEAREST), (x, y))
    sheet.alpha_composite(book, ((width - book.width) // 2, 16))
    draw = ImageDraw.Draw(sheet)
    top = book.height + 40
    for i, (species, face) in enumerate(faces.items()):
        x = 16 + (i % columns) * cell_w
        y = top + (i // columns) * cell_h
        big = face.resize((64, 64), Image.NEAREST)
        sheet.alpha_composite(big, (x + 6, y))
        sheet.alpha_composite(silhouette(face).resize((64, 64), Image.NEAREST), (x + 76, y))
        name = species.replace("_", " ")
        w = draw.textlength(name, font=font)
        draw.text((x + 73 - w / 2, y + 70), name, fill=INK, font=font)
    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    sheet.convert("RGB").save(PREVIEW)


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    do_book = not args or "book" in args
    do_faces = not args or "faces" in args
    parts = write_book() if do_book else None
    if do_book:
        print(f"wrote {len(parts)} book parts")
    faces = write_faces() if do_faces else None
    if do_faces:
        print(f"wrote {len(faces)} faces and {len(faces)} silhouettes")
    if "--preview" in sys.argv:
        parts = parts or write_book()
        faces = faces or write_faces()
        write_preview(parts, faces)
        print(f"wrote {os.path.relpath(PREVIEW, ROOT)}")


if __name__ == "__main__":
    main()
