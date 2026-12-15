"""Make the item texture of the finch spawn egg.

Usage: uv run --with pillow tools/make_finch_spawn_egg.py [--preview]

The script writes textures/item/finch_spawn_egg.png, 16x16.

The style is the style of the vanilla 26.x spawn eggs: an egg shape with
the features of the mob on it, hand pixels with no noise, a light top left,
and an outline that is a dark tone of the color next to it. The right and
the bottom outline are darker than the left and the top outline.

The finch looks to the left. The thick ground beak comes out of the left
side of the egg, dark gray with a pale tip. The eye has the pale eye ring
behind it. The crown and the back are brown with dark streaks, the wing is
dark brown with pale edges, and the throat and the belly are buff. The tail
comes out at the bottom right. The colors are the colors of the brown
variant in make_finch_textures.py.

With --preview, the script writes previews/finch_spawn_egg.png: the egg
next to 4 vanilla eggs, at 10 pixels for each texel, and at 1x on a gray
slot.
"""

import os
import sys

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/item/finch_spawn_egg.png")

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_finch_textures import EYE, EYE_RING, VARIANTS  # noqa: E402

# The dark streaks of the back of the egg. The egg keeps its own color, so
# that a change to the Streaked finch does not change the egg.
STREAK = "#33241A"


def rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))


def mix(a, b, t):
    return tuple(round(a[n] + (b[n] - a[n]) * t) for n in range(3))


HEAD, BACK, BELLY, WING, EDGE, TAIL = (rgb(c) for c in VARIANTS["brown"])

PALETTE = {
    "o": mix(TAIL, (0, 0, 0), 0.15),       # outline at the top and the left
    "O": mix(TAIL, (0, 0, 0), 0.45),       # outline at the right and the bottom
    "b": mix(BELLY, (0, 0, 0), 0.40),      # outline of the belly, left
    "B": mix(BELLY, (0, 0, 0), 0.55),      # outline of the belly, bottom
    "H": mix(HEAD, (255, 255, 255), 0.22),  # highlight of the crown
    "h": HEAD,
    "k": BACK,
    "K": mix(BACK, (0, 0, 0), 0.18),
    "s": rgb(STREAK),
    "w": WING,
    "e": EDGE,
    "u": BELLY,
    "U": mix(BELLY, (255, 255, 255), 0.35),
    "v": mix(BELLY, HEAD, 0.30),
    "E": rgb(EYE),
    "r": rgb(EYE_RING),
    "g": rgb("#47423E"),                   # the ground beak
    "G": rgb("#2E2A27"),                   # the lower beak, in shadow
    "T": rgb("#CEC5B3"),                   # the pale tip of the beak
    "t": TAIL,
}

GRID = [
    "................",
    "................",
    "................",
    "......oooo......",
    ".....oHHhhO.....",
    "....oHhhskkO....",
    "....oErhkskO....",
    "..gghvhkKwweO...",
    ".TggvuuvwewwO...",
    "..GGuUuuwwewO...",
    "...bUUuuvwweO...",
    "...buUuuuvwwOt..",
    "....bvuuuvwOtt..",
    ".....BBBBOO.....",
    "................",
    "................",
]


def make():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(GRID):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != ".":
                im.putpixel((x, y), PALETTE[ch] + (255,))
    return im


def check(im):
    """Check the egg against the vanilla eggs: the size, the hard alpha, and
    the number of colors."""
    assert im.size == (16, 16)
    alphas = {im.getpixel((x, y))[3] for x in range(16) for y in range(16)}
    assert alphas <= {0, 255}, alphas
    colors = {im.getpixel((x, y)) for x in range(16) for y in range(16)} - {(0, 0, 0, 0)}
    filled = sum(1 for x in range(16) for y in range(16) if im.getpixel((x, y))[3])
    print(f"finch_spawn_egg: {filled} pixels, {len(colors)} colors")


def preview(im):
    import zipfile
    import glob
    jars = glob.glob(os.path.expanduser("~/.gradle/caches/fabric-loom/*/minecraft-client.jar"))
    eggs = [im]
    if jars:
        with zipfile.ZipFile(sorted(jars)[-1]) as z:
            for name in ("parrot", "chicken", "bat", "rabbit"):
                with z.open(f"assets/minecraft/textures/item/{name}_spawn_egg.png") as f:
                    eggs.append(Image.open(f).convert("RGBA"))
    sheet = Image.new("RGBA", (len(eggs) * 170 + 10, 230), (139, 139, 139, 255))
    for i, egg in enumerate(eggs):
        sheet.alpha_composite(egg.resize((160, 160), Image.NEAREST), (10 + i * 170, 10))
        sheet.alpha_composite(egg.resize((32, 32), Image.NEAREST), (10 + i * 170, 185))
        sheet.alpha_composite(egg, (60 + i * 170, 193))
    path = os.path.join(ROOT, "previews/finch_spawn_egg.png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    sheet.save(path)
    print("wrote", os.path.relpath(path, ROOT))


if __name__ == "__main__":
    egg = make()
    check(egg)
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    egg.save(OUT)
    print("wrote", os.path.relpath(OUT, ROOT))
    if "--preview" in sys.argv:
        preview(egg)
