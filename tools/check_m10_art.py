"""Run the 3 self-checks of design/art/milestone-10-art.md on the milestone
10 textures and icons, and print the numbers.

Usage: uv run --with pillow tools/check_m10_art.py

For each texture that starts from a vanilla texture, a "new" pixel is a
pixel that differs from the vanilla pixel at the same place. For an icon
that is drawn whole, each opaque pixel is new.

1. Flat: the count of 3 x 3 windows of one color that hold a new pixel.
   A window of only vanilla pixels is the vanilla base, and it is allowed.
2. Noise: for a new part over a vanilla base, the correlation of its luma
   with the luma of the base under it. 1 keeps all the noise of the base.
   For a drawn icon, the count of different values in it.
3. Read: the luma contrast of the new part with the pixels round it, in
   grayscale. The script counts a contrast of 24 or more as a read: it is
   the step of value that the gene marks of the mod use at 8 blocks.

The script exits with 1 when a check fails.
"""

import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from block_art import ASSETS, luma, vanilla  # noqa: E402

READ = 24
# The boxes (x0, y0, x1, y1) of the drawn objects on a vanilla base: the
# lens with its seat, the book, and the tank. They have their own shading of 3 values. The
# noise check is for the parts that shift the base.
DRAWN = {
    "block/sequencer_front": [(4, 4, 12, 12)],
    "block/sequencer_front_on": [(4, 4, 12, 12)],
    "block/sequencer_top": [(4, 5, 12, 11)],
    "block/lab_front": [(4, 4, 12, 14)],
    "block/lab_front_on": [(4, 4, 12, 14)],
}
# The part of a texture that the model shows, when it is not all of it.
VISIBLE = {"block/display_case_base": (0, 12, 16, 16)}
# Each texture and its vanilla base, or None for a drawn icon.
BLOCKS = {
    "block/specimen_jar": None,
    "block/display_case_base": "block/dark_oak_planks",
    "block/display_case_glass_side": None,
    "block/display_case_glass_top": None,
    "block/sequencer_side": "block/iron_block",
    "block/sequencer_front": "block/iron_block",
    "block/sequencer_front_on": "block/iron_block",
    "block/sequencer_top": "block/iron_block",
    "block/lab_side": "block/polished_deepslate",
    "block/lab_front": "block/polished_deepslate",
    "block/lab_front_on": "block/polished_deepslate",
    "block/lab_top": "block/polished_deepslate",
    "block/lab_flask": None,
    "block/lab_flask_on": None,
    "item/specimen_jar": None,
    "item/specimen_jar_water": None,
    "item/specimen_jar_mob": None,
}


def load(name):
    return Image.open(os.path.join(ASSETS, "textures", name + ".png")).convert("RGBA")


def new_pixels(image, base):
    out = set()
    for y in range(image.height):
        for x in range(image.width):
            p = image.getpixel((x, y))
            if p[3] < 128:
                continue
            if base is None or p[:3] != base.getpixel((x, y))[:3]:
                out.add((x, y))
    return out


def flat(image, new):
    count = 0
    px = image.load()
    for y in range(image.height - 2):
        for x in range(image.width - 2):
            cells = [(x + dx, y + dy) for dx in range(3) for dy in range(3)]
            if not any(c in new for c in cells):
                continue
            first = px[x, y]
            if first[3] >= 128 and all(px[c][:3] == first[:3] and px[c][3] >= 128 for c in cells):
                count += 1
    return count


def correlation(a, b):
    if len(a) < 3:
        return 1.0
    ma, mb = sum(a) / len(a), sum(b) / len(b)
    va = sum((p - ma) ** 2 for p in a) ** 0.5
    vb = sum((q - mb) ** 2 for q in b) ** 0.5
    if not va or not vb:
        return 0.0
    return sum((p - ma) * (q - mb) for p, q in zip(a, b)) / (va * vb)


def noise(image, base, new):
    if base is None:
        return len({round(luma(image.getpixel(p)) / 8) for p in new})
    # Only the parts that shift the base. A part of a new color with no base
    # under it, as the lens or the book, is drawn: it has no base noise.
    a = [luma(image.getpixel(p)) for p in new]
    b = [luma(base.getpixel(p)) for p in new]
    return correlation(a, b)


def contrast(image, new):
    """The mean luma step from each new pixel to each opaque old pixel next to it.

    A light part and its dark shadow both count, so they do not cancel.
    """
    steps = []
    for x, y in new:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            q = (x + dx, y + dy)
            if not (0 <= q[0] < image.width and 0 <= q[1] < image.height) or q in new:
                continue
            p = image.getpixel(q)
            if p[3] >= 128:
                steps.append(abs(luma(image.getpixel((x, y))) - luma(p)))
    if not steps:
        return 255.0
    return sum(steps) / len(steps)


def check_blocks():
    failed = []
    print(f"{'texture':34} {'flat':>4} {'noise':>6} {'read':>5}")
    for name, base_name in BLOCKS.items():
        image = load(name)
        base = vanilla(base_name) if base_name else None
        if name in VISIBLE:
            image = image.crop(VISIBLE[name])
            base = base.crop(VISIBLE[name]) if base else None
        new = new_pixels(image, base)
        shifted = {(x, y) for x, y in new
                   if not any(x0 <= x < x1 and y0 <= y < y1 for x0, y0, x1, y1 in DRAWN.get(name, []))}
        f, n, r = flat(image, new), noise(image, base, shifted), contrast(image, new)
        noise_text = f"{n:6.2f}" if base else f"{n:4d} v"
        print(f"{name:34} {f:4d} {noise_text:>6} {r:5.0f}")
        if f:
            failed.append((name, "flat"))
        if base and n < 0.6:
            failed.append((name, "noise"))
        if r < READ:
            failed.append((name, "read"))
    return failed


def check_fossils():
    folder = os.path.join(ASSETS, "textures/item/fossil")
    failed = []
    worst = (255, None)
    flats = 0
    for file in sorted(os.listdir(folder)):
        image = Image.open(os.path.join(folder, file)).convert("RGBA")
        # The bones are the pale pixels. The slab is all the other pixels.
        bones = {(x, y) for y in range(16) for x in range(16)
                 if image.getpixel((x, y))[3] >= 128 and luma(image.getpixel((x, y))) > 170}
        slab = {(x, y) for y in range(16) for x in range(16)
                if image.getpixel((x, y))[3] >= 128 and (x, y) not in bones}
        values = {round(luma(image.getpixel(p)) / 8) for p in bones}
        step = (sum(luma(image.getpixel(p)) for p in bones) / max(1, len(bones))
                - sum(luma(image.getpixel(p)) for p in slab) / max(1, len(slab)))
        flats += flat(image, bones | slab)
        if step < worst[0]:
            worst = (step, file)
        if len(values) < 2:
            failed.append((file, "one value"))
        if step < READ:
            failed.append((file, "read"))
    print(f"fossil icons: {len(os.listdir(folder))} icons, {flats} flat windows, "
          f"lowest bone-to-slab step {worst[0]:.0f} ({worst[1]})")
    if flats:
        failed.append(("fossils", "flat"))
    return failed


def main():
    failed = check_blocks() + check_fossils()
    for name, why in failed:
        print("FAIL", name, why)
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
