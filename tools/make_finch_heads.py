"""Make the ink drawings of the 6 finch heads for the Finches chapter of the
notebook.

Usage: uv run --with pillow tools/make_finch_heads.py [--preview]

The script writes to textures/gui/notebook/finch/:
- <beak>.png: the side view of the head with its beak, in ink lines, for
  each of the 6 beak genes.
- empty.png: the ink outline of a head with no beak, for an empty place.

Each drawing is 64x40 pixels. The finch looks to the left, as the heads in
the plate of Darwin. The drawing comes from the finch model: the side view
of the head bone and the beak bone, at 8 pixels for each texel, with the
brown variant as the source of the values.

The ink style is the style of the notebook: the ink color of the book, no
fill, and the values as hatching. An outline goes round the head. A thin
line separates the beak from the head. Dark parts get close hatching, mid
parts get open hatching, and pale parts stay paper. The eye is a solid dot
with a highlight. Each ink pixel takes a small noise of alpha, as a pen line
on paper.

With --preview, the script writes previews/notebook_finch_heads.png: the 6
heads and the empty head on paper, in a 2 x 3 grid as the notebook page,
and the same at 1 pixel for each GUI pixel.

This script needs Pillow. tools/preview_genes.py gives the cubes of the
finch.
"""

import contextlib
import io
import os
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/gui/notebook/finch")
PREVIEW = os.path.join(ROOT, "previews/notebook_finch_heads.png")

sys.path.insert(0, TOOLS)
from make_gene_marks import noise100  # noqa: E402

PAPER = (233, 223, 196)
INK = (59, 47, 34)
WIDTH, HEIGHT = 64, 40
# Pixels for each texel of the model.
SCALE = 8
BEAKS = ["ground_beak", "large_ground_beak", "cactus_beak", "warbler_beak", "tree_beak", "vampire_beak"]
# The luma limits of the hatching. Under DARK: close hatching. Under MID:
# open hatching.
DARK, MID = 70, 125


def side_view(bones_of):
    """Return the side view of the chosen bones, at SCALE pixels for each texel.

    The finch looks to the left in the view. All views share one frame, so
    the head and the beak of one finch line up.
    """
    import preview_genes
    import render3d
    key = "finch_brown"
    preview_genes.set_mob(key)
    beak = bones_of[-1] if bones_of[-1] in BEAKS else None
    with contextlib.redirect_stdout(io.StringIO()):
        texture = preview_genes.zombie(preview_genes.find_zombie_texture(preview_genes.SPECIES[key][0]), [])
        cubes = preview_genes.cubes_of(texture, [beak] if beak else [])
    chosen = [c for c in cubes if any(c["bone"] == b or c["bone"].startswith(b + "_") for b in bones_of)]
    view = render3d.render(chosen, preview_genes.pivots(), 90, 0, SCALE, (24, 12), center=(0, 16))
    return view


def luma(color):
    r, g, b = color[:3]
    return 0.299 * r + 0.587 * g + 0.114 * b


def hull(mask):
    """Return the convex hull of a mask, as a mask: a beak as a cone."""
    points = sorted({(x + dx, y + dy) for y in range(mask.height) for x in range(mask.width)
                     if mask.getpixel((x, y)) >= 128 for dx in (0, 1) for dy in (0, 1)})
    if len(points) < 3:
        return mask

    def cross(o, a, b):
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0])

    lower, upper = [], []
    for p in points:
        while len(lower) >= 2 and cross(lower[-2], lower[-1], p) <= 0:
            lower.pop()
        lower.append(p)
    for p in reversed(points):
        while len(upper) >= 2 and cross(upper[-2], upper[-1], p) <= 0:
            upper.pop()
        upper.append(p)
    out = Image.new("L", mask.size, 0)
    ImageDraw.Draw(out).polygon([(x - 0.5, y - 0.5) for x, y in lower[:-1] + upper[:-1]], fill=255)
    return out


def soften(mask, radius):
    """Round the corners of a mask: a blur, then a cut at the middle value."""
    return mask.filter(ImageFilter.GaussianBlur(radius)).point(lambda v: 255 if v >= 128 else 0)


def ink_drawing(beak, outline_only=False):
    """Return the ink drawing of the head and its beak, in a WIDTH x HEIGHT image."""
    head = side_view(["head"])
    beak_view = side_view(["head", beak]) if beak else head
    # The beak alone: the pixels of the head with the beak that the head
    # does not have.
    beak_mask = Image.new("L", head.size, 0)
    for y in range(head.height):
        for x in range(head.width):
            if beak_view.getpixel((x, y))[3] >= 128 and head.getpixel((x, y))[3] < 128:
                # The beak goes a little into the head, so that the round
                # front of the head covers the base of the beak.
                for dx in range(6):
                    if x + dx < head.width:
                        beak_mask.putpixel((x + dx, y), 255)
    head_mask = soften(head.getchannel("A"), 5)
    beak_mask = soften(hull(beak_mask), 0.8)
    # Crop all three to the box of the head, with room for the beak at the left.
    hx0, hy0, hx1, hy1 = head_mask.getbbox()
    ox = WIDTH - 6 - hx1
    oy = HEIGHT - 8 - hy1
    seed = 9500 + (BEAKS.index(beak) if beak else 9)
    image = Image.new("RGBA", (WIDTH, HEIGHT), (0, 0, 0, 0))

    def put(x, y, strength=1.0):
        # A pen line on paper: the alpha takes a small noise.
        tx, ty = x + ox, y + oy
        if not (0 <= tx < WIDTH and 0 <= ty < HEIGHT):
            return
        a = strength * (200 + 55 * noise100(tx, ty, seed) / 100)
        if a > image.getpixel((tx, ty))[3]:
            image.putpixel((tx, ty), INK + (int(min(255, a)),))

    def in_mask(mask, x, y):
        return 0 <= x < mask.width and 0 <= y < mask.height and mask.getpixel((x, y)) >= 128

    w, h = head.size
    eye = [(x, y) for y in range(h) for x in range(w)
           if head.getpixel((x, y))[3] >= 128 and luma(head.getpixel((x, y))) < 30]
    for y in range(h):
        for x in range(w):
            in_head = in_mask(head_mask, x, y)
            in_beak = in_mask(beak_mask, x, y) and not in_head
            if not (in_head or in_beak):
                continue
            near = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]
            if any(not (in_mask(head_mask, *p) or in_mask(beak_mask, *p)) for p in near):
                put(x, y)
                continue
            if outline_only:
                continue
            if in_head and any(in_mask(beak_mask, *p) and not in_mask(head_mask, *p) for p in near):
                # The line where the beak meets the feathers.
                put(x, y, 0.85)
                continue
            source = beak_view if in_beak else head
            color = source.getpixel((x, y))
            if color[3] < 128:
                color = beak_view.getpixel((min(w - 1, max(0, x)), y)) if in_beak else (108, 78, 54, 255)
            value = luma(color)
            if value < 30:
                # The eye gets a round dot below. The texel of the eye takes
                # the value of the feathers round it.
                value = 100
            if value < DARK:
                # Close hatching, from the bottom left to the top right.
                if (x + y) % 3 == 0:
                    put(x, y, 0.8)
            elif value < MID:
                # Open hatching. The lines break at uneven places.
                if (x + y) % 5 == 0 and noise100(x, y, seed + 7) < 80:
                    put(x, y, 0.65)
    if eye:
        # The eye: a round dot of ink, with a highlight of paper at its top
        # left. The empty head has the outline of the eye only.
        ex = sum(p[0] for p in eye) / len(eye)
        ey = sum(p[1] for p in eye) / len(eye)
        for y in range(int(ey) - 3, int(ey) + 4):
            for x in range(int(ex) - 3, int(ex) + 4):
                d = ((x + 0.5 - ex) ** 2 + (y + 0.5 - ey) ** 2) ** 0.5
                if d <= 2.6 and (not outline_only or d > 1.6):
                    if (x - int(ex), y - int(ey)) == (-1, -1) and not outline_only:
                        tx, ty = x + ox, y + oy
                        image.putpixel((tx, ty), (0, 0, 0, 0))
                        continue
                    put(x, y)
    # The neck: the nape goes down and back from the head, and the throat
    # goes down under it, as the heads of the plate end at the neck.
    for k in range(7):
        put(hx1 - 4 + (k + 1) // 2, hy1 - 3 + k, 0.75)
    for k in range(5):
        put(hx0 + 8 + k // 2, hy1 - 1 + k, 0.6)
    if not outline_only:
        # A few short strokes of feather on the crown, as the pen of the plate.
        for i, fx in enumerate((0.35, 0.55, 0.72)):
            x0 = int(hx0 + (hx1 - hx0) * fx)
            y0 = hy0 + 3 + i % 2
            for k in range(3):
                put(x0 + k, y0 + (k + i) % 2, 0.55)
    return image


def write_heads():
    os.makedirs(OUT, exist_ok=True)
    made = {}
    for beak in BEAKS:
        made[beak] = ink_drawing(beak)
        made[beak].save(os.path.join(OUT, beak + ".png"))
    made["empty"] = ink_drawing(None, outline_only=True)
    made["empty"].save(os.path.join(OUT, "empty.png"))
    return made


def write_preview(made):
    font = ImageFont.load_default(size=11)
    pad, label = 10, 14
    cols, rows = 3, 3
    cell_w, cell_h = WIDTH * 2 + pad, HEIGHT * 2 + label + pad
    sheet = Image.new("RGBA", (cols * cell_w + pad + WIDTH * 3 + pad * 3, rows * cell_h + pad), PAPER + (255,))
    draw = ImageDraw.Draw(sheet)
    names = BEAKS + ["empty"]
    for i, name in enumerate(names):
        x, y = pad + (i % cols) * cell_w, pad + (i // cols) * cell_h
        sheet.alpha_composite(made[name].resize((WIDTH * 2, HEIGHT * 2), Image.NEAREST), (x, y))
        draw.text((x, y + HEIGHT * 2 + 1), name.replace("_", " "), fill=INK, font=font)
        # The same at 1 GUI pixel for each pixel, in a column at the right.
        sheet.alpha_composite(made[name], (cols * cell_w + pad * 2 + (i % 2) * (WIDTH + 4),
                                           pad + (i // 2) * (HEIGHT + 4)))
    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    sheet.convert("RGB").save(PREVIEW)


def main():
    made = write_heads()
    print("wrote", len(made), "finch heads to", OUT)
    if "--preview" in sys.argv:
        write_preview(made)
        print("wrote", PREVIEW)


if __name__ == "__main__":
    main()
