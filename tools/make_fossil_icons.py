"""Make the fossil icons: one icon for each species and each kind of fossil.

Usage: uv run --with pillow tools/make_fossil_icons.py [species ...]

The brief is the fossil part of design/art/milestone-10-art.md.

Each icon is a slab of 14 x 10 pixels seen from the front at a small angle:
one row of its top face, and its front face. The bones of the species lie
in the front face.
- textures/item/fossil/<species>.png: a fossil, on a slab of vanilla stone.
- textures/item/fossil/<species>_last.png: a last fossil, on a slab of
  vanilla deepslate, with a crack of 1 pixel across its top right corner.
- textures/item/fossil/<species>_boundary.png: a boundary fossil, on a slab
  of stone with a thin black layer across it, at a slight slope. The layer
  passes behind the bones.
A lost fossil uses the icon of its kind.
The script also writes the item model of each icon, as
models/item/fossil/<species>[_last|_boundary].json.

The bones come from the side view of the model of the species, in the
same way for each species: the script draws each cube of the model alone,
fits the whole side view into the front of the slab, and keeps for each
pixel the cube that covers most of it. Then:
- Each bone takes 2 values of the vanilla bone item, #fcfbed to #cbc6a5:
  light on its top edge, darker on its lower edge. Thus the outline is not
  one color.
- Where a smaller part meets a larger part, one pixel of the smaller part
  is a joint in the dark bone color, #7b7e6b.
- A species with a skeleton shows ribs: the body has gaps of stone in every
  other column under the spine. Its skull has a dark socket for the eye.
  A species with no skeleton (SOFT below) shows the outline of its model as
  a print in the stone, with no ribs.
The crack and the layer step by 1 pixel in 2 or 3 places, so they are not
straight lines.

This script needs Pillow and the vanilla textures from a Loom cache.
tools/preview_genes.py gives the cubes of each species.
"""

import contextlib
import io
import os
import random
import sys

from PIL import Image

TOOLS = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, TOOLS)
from block_art import ASSETS, ROOT, hex_rgb, mean_luma, opaque, relight, shift, vanilla, write_json  # noqa: E402

SPECIES_DIR = os.path.join(ROOT, "src/main/resources/data/originofspawns/originofspawns/family")
OUT = os.path.join(ASSETS, "textures/item/fossil")
# The species that have no skeleton. Their fossil is a print of the model.
SOFT = {"allay", "bee", "blaze", "breeze", "cave_spider", "creaking", "creeper", "endermite", "ghast",
        "iron_golem", "magma_cube", "nautilus", "shulker", "silverfish", "slime", "spider", "squid",
        "sulfur_cube", "zombie_nautilus"}
# Extra species that are not in the family folder, and the key of their
# look in tools/preview_genes.py.
EXTRA = {"finch": "finch_brown"}
KINDS = ("", "_last", "_boundary")
# A boss fossil shows the head only, as the display case shows it. These are
# the bones of the head of each boss. The elder guardian is all head.
BOSS_HEADS = {"ender_dragon": ("head", "jaw"), "wither": ("center_head", "left_head", "right_head"),
              "warden": ("head", "left_tendril", "right_tendril")}
# A view that is higher than this times its width lies down, on its side, as
# a skeleton lies in the rock.
LIE_DOWN = 1.3

# The slab: x 1 to 14, its top face on row 3, its front face on rows 4 to 12.
SLAB_X0, SLAB_X1 = 1, 14
TOP_ROW, FRONT_Y0, FRONT_Y1 = 3, 4, 12
# The place of the bones on the front face.
BONE_X0, BONE_Y0, BONE_W, BONE_H = 2, 5, 12, 7

BONE_LIGHT, BONE_MID, BONE_LOW = hex_rgb("#fcfbed"), hex_rgb("#e8e5d2"), hex_rgb("#cbc6a5")
JOINT = hex_rgb("#7b7e6b")
ASH = hex_rgb("#2a2526")


def side_parts(key, species):
    """Return the side view of a species as a label map: for each pixel of a
    BONE_W x BONE_H box, the index of its cube, or None. Also return the bone
    name of each cube."""
    import preview_genes
    import render3d
    preview_genes.set_mob(key)
    with contextlib.redirect_stdout(io.StringIO()):
        texture = preview_genes.zombie(preview_genes.find_zombie_texture(preview_genes.SPECIES[key][0]), [])
        cubes = preview_genes.cubes_of(texture, [])
    pivots = preview_genes.pivots()

    def inflate(c):
        i = c["inflate"]
        return max(i) if isinstance(i, (list, tuple)) else i

    # An outer layer, as a hat or a jacket, is a copy of a cube that is a
    # little larger. It is not a bone.
    cubes = [c for c in cubes if inflate(c) <= 0.3]
    if species in BOSS_HEADS:
        cubes = [c for c in cubes if c["bone"] in BOSS_HEADS[species]]
    size = 480
    masks = []
    for cube in cubes:
        view = render3d.render([cube], pivots, 90, 0, 1, (size, size), center=(0, 0))
        masks.append(view.getchannel("A").point(lambda v: 255 if v >= 128 else 0))
    boxes = [m.getbbox() for m in masks]
    keep = [i for i, b in enumerate(boxes) if b]
    x0 = min(boxes[i][0] for i in keep)
    y0 = min(boxes[i][1] for i in keep)
    x1 = max(boxes[i][2] for i in keep)
    y1 = max(boxes[i][3] for i in keep)
    masks = [m.crop((x0, y0, x1, y1)) for m in masks]
    w, h = x1 - x0, y1 - y0
    if h > LIE_DOWN * w:
        # Turn the view a quarter turn: the head goes to the left.
        masks = [m.transpose(Image.ROTATE_90) for m in masks]
        w, h = h, w
    k = min(BONE_W / w, BONE_H / h)
    out_w, out_h = max(1, round(w * k)), max(1, round(h * k))
    # The coverage of each cube in each pixel of the small view.
    cover = {}
    for i in keep:
        small = masks[i].resize((out_w, out_h), Image.BOX)
        for y in range(out_h):
            for x in range(out_w):
                v = small.getpixel((x, y))
                if v:
                    cover.setdefault((x, y), []).append((v, i))
    labels = {}
    for (x, y), found in cover.items():
        total = sum(v for v, _ in found)
        if total >= 90:
            labels[(x, y)] = max(found)[1]
    # A thin part, as a leg, keeps at least its best pixel.
    for i in keep:
        if i in labels.values():
            continue
        best = max(((v, p) for p, found in cover.items() for v, j in found if j == i), default=None)
        if best and best[0] >= 40:
            labels[best[1]] = i
    # Center the view in the box of the bones, with the feet on its floor.
    dx = (BONE_W - out_w) // 2
    dy = BONE_H - out_h
    grid = {(x + dx, y + dy): i for (x, y), i in labels.items()}
    return grid, [c["bone"] for c in cubes]


def slab(kind):
    """Return the slab of a kind of fossil, with the noise of its vanilla block."""
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    stone = vanilla("block/deepslate" if kind == "_last" else "block/stone")
    top = vanilla("block/deepslate_top" if kind == "_last" else "block/smooth_stone")
    for x in range(SLAB_X0 + 1, SLAB_X1 + 1):
        # The top face, seen at a small angle: one row, a pixel to the right.
        opaque(image, x, TOP_ROW, shift(top.getpixel((x, 7)), 14))
    for y in range(FRONT_Y0, FRONT_Y1 + 1):
        for x in range(SLAB_X0, SLAB_X1 + 1):
            color = stone.getpixel((x, y))[:3]
            if x == SLAB_X1 or y == FRONT_Y1:
                # The lower and the right edge are in shadow.
                color = shift(color, -16)
            opaque(image, x, y, color)
    return image, stone


def stepped_line(start, length, steps, rng, direction=1):
    """Return the pixels of a line of 1 pixel that goes right and steps by 1
    pixel (down for a direction of 1, up for -1) at a few places."""
    x, y = start
    places = sorted(rng.sample(range(1, length), steps))
    pixels = []
    for i in range(length):
        if i in places:
            y += direction
        pixels.append((x + i, y))
    return pixels


def boundary_layer(image, stone, rng):
    mean = mean_luma(stone)
    for x, y in stepped_line((SLAB_X0, 7), SLAB_X1 - SLAB_X0 + 1, 3, rng, 1):
        opaque(image, x, y, relight(stone.getpixel((x, y)), ASH, mean))


def crack(image, rng):
    """A crack of 1 pixel across the top right corner of the slab."""
    x, y = 10, TOP_ROW
    # It goes down and to the right, and steps sideways in 2 places.
    side = sorted(rng.sample(range(1, 5), 2))
    for i in range(6):
        if 0 <= x <= SLAB_X1 and y <= FRONT_Y1:
            color = image.getpixel((x, y))[:3]
            opaque(image, x, y, shift(color, -34))
        y += 1
        if i in side:
            x += 1
    # The light edge of the crack, where the light falls on its lower lip.
    opaque(image, x - 1, y - 1, shift(image.getpixel((x - 1, y - 1))[:3], 14))


def draw_bones(image, grid, bones, soft, rng):
    sizes = {}
    for i in grid.values():
        sizes[i] = sizes.get(i, 0) + 1
    # The ribs go in the largest part of the trunk. A view with no trunk, as
    # the head of a boss, has no ribs.
    trunks = [i for i in sizes if any(n in bones[i] for n in ("body", "ribcage", "chest", "torso"))]
    body = max(trunks, key=lambda i: sizes[i]) if trunks else None
    heads = {i for i in sizes if "head" in bones[i]}
    colors = {}
    for (x, y), i in grid.items():
        above = grid.get((x, y - 1)) == i
        below = grid.get((x, y + 1)) == i
        if not above:
            color = BONE_LIGHT
        elif not below:
            color = BONE_LOW
        else:
            color = BONE_MID
        if not soft and i == body and above and (x - BONE_X0) % 2 == 1:
            # The ribs: a gap of stone in every other column under the spine.
            continue
        if soft and above and rng.random() < 0.22:
            # A print in the stone is not a clean shape: in some places the
            # stone shows through it.
            continue
        colors[(x, y)] = color
    # The joints: where a smaller part meets a larger part, the pixel of the
    # smaller part that touches it.
    done = set()
    for (x, y), i in sorted(grid.items()):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            j = grid.get((x + dx, y + dy))
            if j is None or j == i or sizes[i] > sizes[j] or (i, j) in done:
                continue
            if (x, y) in colors:
                colors[(x, y)] = JOINT
                done.add((i, j))
    if not soft:
        # The socket of the eye in the skull: the pixel of the head that is
        # one in from its top and its front.
        for i in heads:
            cells = [p for p, j in grid.items() if j == i]
            if len(cells) >= 4:
                left = min(p[0] for p in cells)
                top = min(p[1] for p in cells if p[0] == left + 1) if any(p[0] == left + 1 for p in cells) else None
                if top is not None and (left + 1, top + 1) in colors:
                    colors[(left + 1, top + 1)] = JOINT
    for (x, y), color in colors.items():
        opaque(image, x, y, shift(color, rng.uniform(-5, 5)))


def icon(species, key, kind):
    rng = random.Random(f"{species}{kind}")
    image, stone = slab(kind)
    if kind == "_boundary":
        boundary_layer(image, stone, rng)
    if kind == "_last":
        crack(image, rng)
    grid, bones = PARTS[key]
    draw_bones(image, {(x + BONE_X0, y + BONE_Y0): i for (x, y), i in grid.items()}, bones,
               species in SOFT, rng)
    return image


PARTS = {}


def all_species():
    names = {s: s for s in sorted(os.listdir(SPECIES_DIR))}
    names.update(EXTRA)
    return names


def write_icons(only=None):
    os.makedirs(OUT, exist_ok=True)
    made = {}
    for species, key in all_species().items():
        if only and species not in only:
            continue
        PARTS[key] = side_parts(key, species)
        for kind in KINDS:
            name = species + kind
            made[name] = icon(species, key, kind)
            made[name].save(os.path.join(OUT, name + ".png"))
            write_json(os.path.join(ASSETS, "models/item/fossil", name + ".json"),
                       {"parent": "minecraft:item/generated",
                        "textures": {"layer0": f"originofspawns:item/fossil/{name}"}})
    # The item shows the zombie fossil. The Engine selects the icon of the
    # species and the kind from the data of the fossil.
    write_json(os.path.join(ASSETS, "items/fossil.json"),
               {"model": {"type": "minecraft:model", "model": "originofspawns:item/fossil/zombie"}})
    return made


def main():
    only = set(a for a in sys.argv[1:] if not a.startswith("-"))
    made = write_icons(only)
    print("wrote", len(made), "fossil icons to", OUT)


if __name__ == "__main__":
    main()
