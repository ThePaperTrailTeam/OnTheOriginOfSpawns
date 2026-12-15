"""Shared parts of the block and item art scripts of milestone 10.

The scripts make each texture from a vanilla texture, so that the new art
keeps the palette and the light and dark noise of vanilla. This module
gives:
- vanilla(path): a vanilla texture from the Loom cache, as RGBA.
- shift(color, amount): a shift of value. A positive amount goes lighter
  and toward yellow, a negative amount goes darker and toward purple, as
  design/art-guidelines.md says.
- relight(base, x, y, color): put a new color on a pixel, but keep the
  light and dark noise of the base pixel under it.
- the uv helpers and the box helper of block models.
- write_json(path, data).
- self_check(image, name, allow): the first two self-checks of the art
  brief, as numbers.

This module needs Pillow.
"""

import functools
import glob
import io
import json
import os
import zipfile

from PIL import Image

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
ASSETS = os.path.join(ROOT, "src/main/resources/assets/originofspawns")


@functools.lru_cache(maxsize=None)
def client_jar():
    """Return the path of the Minecraft client jar in the Loom cache."""
    caches = [os.path.expanduser("~/.gradle/caches/fabric-loom"), os.path.join(ROOT, ".gradle/loom-cache")]
    jars = sorted(j for c in caches for j in glob.glob(os.path.join(c, "**", "*.jar"), recursive=True))
    jars.sort(key=lambda p: "client" not in os.path.basename(p))
    for jar in jars:
        try:
            with zipfile.ZipFile(jar) as z:
                z.getinfo("assets/minecraft/textures/block/glass.png")
                return jar
        except (KeyError, zipfile.BadZipFile):
            continue
    raise SystemExit("No Minecraft jar with the vanilla assets. Run ./gradlew build first.")


@functools.lru_cache(maxsize=None)
def vanilla_bytes(path):
    with zipfile.ZipFile(client_jar()) as z:
        return z.read(path)


def vanilla(path):
    """Return a vanilla texture, for example vanilla("block/glass")."""
    data = vanilla_bytes("assets/minecraft/textures/" + path + ".png")
    return Image.open(io.BytesIO(data)).convert("RGBA")


def vanilla_json(path):
    """Return a vanilla asset file as JSON, for example vanilla_json("models/block/glass")."""
    return json.loads(vanilla_bytes("assets/minecraft/" + path + ".json"))


def hex_rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))


def clamp(v):
    # No pure black and no pure white, as the art guidelines say.
    return max(8, min(248, int(round(v))))


def shift(color, amount):
    """Lighter toward yellow, darker toward purple, as the art guidelines say."""
    r, g, b = color[:3]
    if amount >= 0:
        return (clamp(r + amount), clamp(g + amount * 0.92), clamp(b + amount * 0.6))
    d = -amount
    return (clamp(r - d * 0.9), clamp(g - d * 1.05), clamp(b - d * 0.75))


def luma(color):
    r, g, b = color[:3]
    return 0.299 * r + 0.587 * g + 0.114 * b


def mean_luma(image):
    values = [luma(p) for p in image.getdata() if p[3] >= 128]
    return sum(values) / len(values)


def relight(base, color, mean=None):
    """Return the color with the light and dark noise of the base pixel.

    The base pixel is lighter or darker than the mean of its texture. The
    new color takes the same shift, so the noise of vanilla stays under
    each new part.
    """
    if mean is None:
        return tuple(color[:3])
    return shift(color, luma(base) - mean)


def mix(a, b, t):
    return tuple(round(a[n] + (b[n] - a[n]) * t) for n in range(3))


def opaque(image, x, y, color):
    image.putpixel((x, y), tuple(color[:3]) + (255,))


# The uv of each face of a part from a to b, at its place on the block, as
# the vanilla models map them.
def north_uv(a, b):
    return [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]]


def south_uv(a, b):
    return [a[0], 16 - b[1], b[0], 16 - a[1]]


def west_uv(a, b):
    return [a[2], 16 - b[1], b[2], 16 - a[1]]


def east_uv(a, b):
    return [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]


def up_uv(a, b):
    return [a[0], a[2], b[0], b[2]]


def down_uv(a, b):
    return [a[0], 16 - b[2], b[0], 16 - a[2]]


PLACE_UV = {"north": north_uv, "south": south_uv, "west": west_uv, "east": east_uv,
            "up": up_uv, "down": down_uv}


def box(a, b, faces, rotation=None, shade=True, light=None):
    element = {"from": list(a), "to": list(b), "faces": faces}
    if rotation:
        element["rotation"] = rotation
    if not shade:
        element["shade"] = False
    if light:
        element["light_emission"] = light
    return element


def placed(a, b, textures, cull=None):
    """A part with each face mapped to its place on the block.

    textures maps a face to a texture key, or "*" to the key of all other
    faces. cull maps a face to its cullface.
    """
    faces = {}
    for side, uv in PLACE_UV.items():
        key = textures.get(side, textures.get("*"))
        if key is None:
            continue
        face = {"uv": uv(a, b), "texture": key}
        if cull and side in cull:
            face["cullface"] = cull[side]
        faces[side] = face
    return box(a, b, faces)


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(data, f, indent="\t")
        f.write("\n")


def facing_variants(model, extra=""):
    """Return the blockstate variants of a model that turns to face the player.

    The front of the model looks north.
    """
    turns = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in turns.items():
        variant = {"model": model}
        if y:
            variant["y"] = y
        variants[f"facing={facing}{extra}"] = variant
    return variants


def flat_areas(image, allow=()):
    """Return the areas of one color larger than 2 x 2 pixels, as the first self-check.

    The check finds each 3 x 3 window of opaque pixels with one color.
    allow is a list of boxes (x0, y0, x1, y1) where the vanilla base has
    such an area.
    """
    found = []
    px = image.load()
    for y in range(image.height - 2):
        for x in range(image.width - 2):
            if any(x0 <= x and x + 2 < x1 and y0 <= y and y + 2 < y1 for x0, y0, x1, y1 in allow):
                continue
            first = px[x, y]
            if first[3] < 128:
                continue
            if all(px[x + dx, y + dy][:3] == first[:3] and px[x + dx, y + dy][3] >= 128
                   for dx in range(3) for dy in range(3)):
                found.append((x, y))
    return found


def noise_kept(image, box_, base):
    """Return how much of the light and dark noise of the base stays in a part.

    The result is the correlation of the luma of the part with the luma of
    the base, in the box (x0, y0, x1, y1). 1 is all the noise, 0 is none.
    """
    x0, y0, x1, y1 = box_
    a = [luma(image.getpixel((x, y))) for y in range(y0, y1) for x in range(x0, x1)]
    b = [luma(base.getpixel((x, y))) for y in range(y0, y1) for x in range(x0, x1)]
    ma, mb = sum(a) / len(a), sum(b) / len(b)
    cov = sum((p - ma) * (q - mb) for p, q in zip(a, b))
    va = sum((p - ma) ** 2 for p in a) ** 0.5
    vb = sum((q - mb) ** 2 for q in b) ** 0.5
    return cov / (va * vb) if va and vb else 0.0
