"""Make the clothes of the Naturalist villager: a green field coat, a
leather satchel, and a felt hat.

Usage: uv run --with pillow tools/make_naturalist.py [--preview]

The script writes the profession overlay in the layout of the vanilla
profession textures (64x64), for the villager and the zombie villager:
- textures/entity/villager/profession/naturalist.png
- textures/entity/zombie_villager/profession/naturalist.png
Each one has a .mcmeta file with the hat "full", as the farmer has. Thus
the game hides the hat of the biome type under the Naturalist hat.

The UV is the vanilla villager UV:
- the hat layer at (32, 0), and the hat rim at (30, 47): a flat ring of
  16x16 round the head;
- the body at (16, 20), and the long jacket at (0, 38);
- the arms at (44, 22). The villager has short crossed arms (8 high), and
  the zombie villager has long arms (12 high).
The crossed forearms of the villager (40, 38) are green sleeves too, so
that the cloth of the biome type does not show there.

The colors keep to the vanilla palette and light: the cloth is lighter at
the top and darker at the hem, shadows move toward purple, and each area
keeps a soft noise.

With --preview, the script writes previews/royal_society/naturalist.png:
the Naturalist on each of the 7 biome types, and the zombie version.

This script needs Pillow and the vanilla textures from a Loom cache.
"""

import contextlib
import io
import os
import random
import sys

from PIL import Image, ImageDraw, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
ASSETS = os.path.join(ROOT, "src/main/resources/assets/originofspawns")
PREVIEW_DIR = os.path.join(ROOT, "previews/royal_society")
TYPES = ("desert", "jungle", "plains", "savanna", "snow", "swamp", "taiga")

COAT = (74, 106, 58)
COAT_ZOMBIE = (78, 98, 62)
LEATHER = (124, 84, 50)
BRASS = (206, 162, 72)
FELT = (158, 128, 86)
BAND = (54, 76, 46)


def clamp(v):
    return max(8, min(248, int(round(v))))


def shade(color, amount):
    """Lighter toward yellow, darker toward purple."""
    r, g, b = color[:3]
    if amount >= 0:
        return (clamp(r + amount), clamp(g + amount * 0.92), clamp(b + amount * 0.6))
    d = -amount
    return (clamp(r - d * 0.9), clamp(g - d * 1.05), clamp(b - d * 0.75))


class Painter:
    def __init__(self, seed, holes=0.0):
        self.image = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rng = random.Random(seed)
        self.holes = holes

    def put(self, x, y, color, noise=4, tear=True):
        if tear and self.holes and self.rng.random() < self.holes:
            self.image.putpixel((x, y), (0, 0, 0, 0))
            return
        self.image.putpixel((x, y), shade(color, self.rng.uniform(-noise, noise)) + (255,))

    def cloth(self, x0, y0, w, h, color, top_light=8, bottom_dark=-18, tear=True):
        """Fill a face with cloth: light at the top, dark at the bottom, with folds."""
        folds = [self.rng.uniform(-5, 5) for _ in range(w)]
        for y in range(h):
            light = top_light + (bottom_dark - top_light) * (y / max(1, h - 1))
            for x in range(w):
                self.put(x0 + x, y0 + y, shade(color, light + folds[x]), tear=tear)


def paint_hat(p):
    """The felt hat: a crown on the hat layer and a brim on the hat rim."""
    # The crown top (40, 0), with a dent in the middle.
    for y in range(8):
        for x in range(8):
            dent = 2 <= x <= 5 and 3 <= y <= 4
            p.put(40 + x, y, shade(FELT, -16 if dent else 6 - y), tear=False)
    # The crown sides: the top 4 rows of the hat layer sides (32 to 63, 8 to 11).
    for x in range(32, 64):
        for y in range(8, 12):
            color = BAND if y == 11 else shade(FELT, 4 - (y - 8) * 4)
            p.put(x, y, color, tear=False)
    # The brim: a ring of 16x16 on the face of the rim at (31, 48), with a
    # hole of 8x8 for the head.
    for y in range(16):
        for x in range(16):
            if 4 <= x <= 11 and 4 <= y <= 11:
                continue
            edge = x in (0, 15) or y in (0, 15)
            p.put(31 + x, 48 + y, shade(FELT, -14 if edge else -2), tear=False)
    # The thin edges of the rim.
    for i in range(16):
        p.put(31 + i, 47, shade(FELT, -20), tear=False)
        p.put(47 + i, 47, shade(FELT, -24), tear=False)
        p.put(30, 48 + i, shade(FELT, -20), tear=False)
        p.put(47, 48 + i, shade(FELT, -20), tear=False)


def paint_coat(p, coat, arm_height):
    """The field coat on the body and the jacket, the sleeves, and the satchel."""
    # The body under the jacket (16, 20): top (22, 20) and the sides.
    p.cloth(22, 20, 8, 6, coat, 10, 4)
    p.cloth(16, 26, 28, 12, coat)
    # The jacket (0, 38): top (6, 38), sides from (0, 44), 20 high.
    p.cloth(6, 38, 8, 6, coat, 10, 4)
    p.cloth(0, 44, 28, 20, coat, 8, -22)
    front_x = 6
    # The collar and the lapels: a dark V at the top of the front.
    for y, (a, b) in enumerate(((0, 7), (1, 6), (2, 5), (3, 4))):
        for x in (a, b):
            p.put(front_x + x, 44 + y, shade(coat, -26), tear=False)
    # The opening of the coat, and the brass buttons on it.
    for y in range(4, 20):
        p.put(front_x + 4, 44 + y, shade(coat, -20 - y * 0.6))
    for y in (6, 10, 14):
        p.put(front_x + 3, 44 + y, BRASS, 6, tear=False)
    # The pockets: a flap on each side of the front.
    for x in (1, 2, 5, 6):
        p.put(front_x + x, 44 + 12, shade(coat, -24))
    # The strap of the satchel: from the right shoulder to the left hip,
    # across the front and the back.
    for y in range(0, 11):
        x = y * 7 // 10
        p.put(front_x + x, 44 + y, shade(LEATHER, 4 - y), 3, tear=False)
        p.put(20 + 7 - x, 44 + y, shade(LEATHER, -6 - y), 3, tear=False)
    # The satchel on the left side face of the jacket (14, 44): a bag with a
    # flap and a buckle.
    left_x = 14
    for y in range(9, 16):
        for x in range(6):
            flap = y <= 11
            color = shade(LEATHER, (8 if flap else -4) - (y - 9) * 3)
            if y == 11:
                color = shade(LEATHER, -26)
            if x in (0, 5) and not flap:
                color = shade(LEATHER, -18)
            p.put(left_x + x, 44 + y, color, 3, tear=False)
    p.put(left_x + 2, 44 + 11, BRASS, 4, tear=False)
    p.put(left_x + 3, 44 + 11, shade(BRASS, -24), 4, tear=False)
    # The sleeves on the arms (44, 22): the top face and the four sides.
    p.cloth(48, 22, 4, 4, coat, 8, 2)
    if arm_height == 8:
        # The bottom face of each arm shows at the elbow of the crossed arms.
        p.cloth(52, 22, 4, 4, coat, -10, -16)
    p.cloth(44, 26, 16, arm_height - 2, coat, 6, -10)
    for x in range(44, 60):
        for y in range(26 + arm_height - 2, 26 + arm_height):
            p.put(x, y, shade(coat, -28))
    if arm_height == 8:
        # The crossed forearms of the villager (40, 38): the top, the
        # bottom, and the four sides are sleeves too.
        p.cloth(44, 38, 16, 4, coat, 4, -4)
        p.cloth(40, 42, 24, 4, coat, 2, -14)


def naturalist(zombie=False):
    p = Painter(seed=31 if zombie else 17, holes=0.03 if zombie else 0.0)
    paint_coat(p, COAT_ZOMBIE if zombie else COAT, 12 if zombie else 8)
    paint_hat(p)
    if zombie:
        # A torn hem: clear some pixels on the last two rows of the jacket.
        for x in range(0, 28):
            if p.rng.random() < 0.45:
                p.image.putpixel((x, 63), (0, 0, 0, 0))
            if p.rng.random() < 0.15:
                p.image.putpixel((x, 62), (0, 0, 0, 0))
    return p.image


def write_textures():
    made = {}
    for kind, zombie in (("villager", False), ("zombie_villager", True)):
        folder = os.path.join(ASSETS, "textures/entity", kind, "profession")
        os.makedirs(folder, exist_ok=True)
        image = naturalist(zombie)
        image.save(os.path.join(folder, "naturalist.png"))
        with open(os.path.join(folder, "naturalist.png.mcmeta"), "w") as f:
            f.write('{\n\t"villager": {\n\t\t"hat": "full"\n\t}\n}\n')
        made[kind] = image
    return made


def vanilla(path):
    sys.path.insert(0, TOOLS)
    import preview_genes
    with contextlib.redirect_stdout(io.StringIO()):
        return preview_genes.find_zombie_texture("assets/minecraft/textures/" + path + ".png")


def clear_hat(image):
    """Clear the hat layer and the hat rim of a texture, as the noHat model does."""
    image = image.copy()
    for y in range(64):
        for x in range(64):
            if (32 <= x < 64 and y < 18) or (30 <= x < 64 and 47 <= y < 64):
                image.putpixel((x, y), (0, 0, 0, 0))
    return image


def villager_cubes(texture, zombie):
    cubes = [
        ("head", (0, 0), (-4, -10, -4), (8, 10, 8), 0, False),
        ("head", (24, 0), (-1, -3 if zombie else -1, -6), (2, 4, 2), 0, False),
        ("head", (32, 0), (-4, -10, -4), (8, 10, 8), 0.51, False),
        ("hat_rim", (30, 47), (-8, -8, -6), (16, 16, 1), 0, False),
        ("body", (16, 20), (-4, 0, -3), (8, 12, 6), 0, False),
        ("body", (0, 38), (-4, 0, -3), (8, 20, 6), 0.5, False),
        ("right_leg", (0, 22), (-2, 0, -2), (4, 12, 4), 0, False),
        ("left_leg", (0, 22), (-2, 0, -2), (4, 12, 4), 0, True),
    ]
    if zombie:
        cubes += [("right_arm", (44, 22), (-3, -2, -2), (4, 12, 4), 0, False),
                  ("left_arm", (44, 22), (-1, -2, -2), (4, 12, 4), 0, True)]
    else:
        cubes += [("arms", (44, 22), (-8, -2, -2), (4, 8, 4), 0, False),
                  ("arms", (44, 22), (4, -2, -2), (4, 8, 4), 0, True),
                  ("arms", (40, 38), (-4, 2, -2), (8, 4, 4), 0, False)]
    if zombie:
        cubes[1] = ("head", (24, 0), (-1, -3, -6), (2, 4, 2), 0, False)
    return [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": inflate, "mirror": m,
             "texture": texture, "scale": 1.0} for b, uv, f, s, inflate, m in cubes]


def villager_pivots(zombie):
    pivots = {"head": (0, 0, 0), "hat_rim": (0, 0, 0, -90, 0, 0), "body": (0, 0, 0),
              "right_leg": (-2, 12, 0), "left_leg": (2, 12, 0)}
    if zombie:
        pivots.update({"right_arm": (-5, 2, 0, -90, 0, 0), "left_arm": (5, 2, 0, -90, 0, 0)})
    else:
        pivots["arms"] = (0, 3, -1, -43, 0, 0)
    return pivots


def dressed(base, biome, profession):
    image = base.copy().convert("RGBA")
    image.alpha_composite(clear_hat(biome.convert("RGBA")))
    image.alpha_composite(profession)
    return image


def write_preview(made):
    sys.path.insert(0, TOOLS)
    import render3d
    font = ImageFont.load_default(size=14)
    cells = []
    base = vanilla("entity/villager/villager")
    zombie_base = vanilla("entity/zombie_villager/zombie_villager")
    for biome in TYPES:
        texture = dressed(base, vanilla(f"entity/villager/type/{biome}"), made["villager"])
        cells.append((biome, texture, False))
    cells.append(("zombie (plains)", dressed(zombie_base, vanilla("entity/zombie_villager/type/plains"),
                                             made["zombie_villager"]), True))
    scale = 7
    views = []
    for label, texture, zombie in cells:
        front = render3d.render(villager_cubes(texture, zombie), villager_pivots(zombie), -30, 10, scale,
                                (30, 40), center=(0, 6))
        back = render3d.render(villager_cubes(texture, zombie), villager_pivots(zombie), 150, 10, scale,
                               (30, 40), center=(0, 6))
        views.append((label, front, back))
    cell_w = 2 * 30 * scale // 2 + 30
    width = len(views) * cell_w + 20
    height = 40 * scale + 60
    sheet = Image.new("RGBA", (width, height), (150, 156, 160, 255))
    draw = ImageDraw.Draw(sheet)
    for i, (label, front, back) in enumerate(views):
        x = 10 + i * cell_w
        small_back = back.resize((back.width // 2, back.height // 2), Image.NEAREST)
        sheet.alpha_composite(front, (x - 30, 10))
        sheet.alpha_composite(small_back, (x + cell_w - small_back.width - 4, 10))
        w = draw.textlength(label, font=font)
        draw.text((x + cell_w / 2 - w / 2, height - 34), label, fill=(30, 30, 34), font=font)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    sheet.convert("RGB").save(os.path.join(PREVIEW_DIR, "naturalist.png"))


def main():
    made = write_textures()
    print("wrote the Naturalist textures for the villager and the zombie villager")
    if "--preview" in sys.argv:
        write_preview(made)
        print("wrote previews/royal_society/naturalist.png")


if __name__ == "__main__":
    main()
