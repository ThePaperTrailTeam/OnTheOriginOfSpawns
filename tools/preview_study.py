"""Draw the previews of the study structures, for tools/make_study.py.

The script reads the vanilla blockstates, models, and textures from a Loom
cache, and the blocks of the mod from src/main/resources/assets. It turns
each block of a structure into the faces of its model, and draws them with
tools/render_block.py.

Some blocks have no model in the game, because the game draws them as
entities: the chest and the bed. The preview draws them as simple boxes
with the colors of their textures.

This script needs Pillow.
"""

import glob
import io
import json
import os
import zipfile

from PIL import Image, ImageDraw, ImageFont

import render_block

TOOLS = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(TOOLS)
MOD_ASSETS = os.path.join(ROOT, "src/main/resources/assets")
PREVIEW_DIR = os.path.join(ROOT, "previews/royal_society")
GRASS = (145, 189, 89)
SKIP = {"minecraft:air", "minecraft:cave_air", "minecraft:structure_void", "minecraft:jigsaw"}
CLEAR = ("glass", "pane", "leaves", "ice", "lantern", "chain", "torch", "door", "lectern", "carpet", "snow",
         "slab", "stairs", "fence", "chest", "bed", "desk", "bars")
GROUND = {"plains": "grass_block", "desert": "sand", "savanna": "grass_block", "snowy": "snow_block",
          "taiga": "podzol"}


def find_jar():
    caches = [os.path.expanduser("~/.gradle/caches/fabric-loom"), os.path.join(ROOT, ".gradle/loom-cache")]
    for cache in caches:
        for jar in sorted(glob.glob(os.path.join(cache, "**", "*client*.jar"), recursive=True)):
            try:
                with zipfile.ZipFile(jar) as z:
                    if "assets/minecraft/blockstates/oak_stairs.json" in z.namelist():
                        return jar
            except zipfile.BadZipFile:
                continue
    raise SystemExit("No Minecraft client jar in the Loom cache. Run ./gradlew build first.")


class Assets:
    def __init__(self):
        self.jar = zipfile.ZipFile(find_jar())
        self.cache = {}

    def read(self, namespace, path):
        if namespace == "minecraft":
            return self.jar.read(f"assets/minecraft/{path}")
        with open(os.path.join(MOD_ASSETS, namespace, path), "rb") as f:
            return f.read()

    def json(self, namespace, path):
        key = ("json", namespace, path)
        if key not in self.cache:
            self.cache[key] = json.loads(self.read(namespace, path))
        return self.cache[key]

    def texture(self, ref):
        namespace, path = ref.split(":") if ":" in ref else ("minecraft", ref)
        key = ("tex", namespace, path)
        if key not in self.cache:
            image = Image.open(io.BytesIO(self.read(namespace, f"textures/{path}.png"))).convert("RGBA")
            # An animated texture is a column of frames. Keep the first.
            if image.height > image.width:
                image = image.crop((0, 0, image.width, image.width))
            self.cache[key] = image
        return self.cache[key]

    def model(self, ref):
        """Return a model with its parents merged: its textures and its elements."""
        namespace, path = ref.split(":") if ":" in ref else ("minecraft", ref)
        data = self.json(namespace, f"models/{path}.json")
        textures, elements = {}, None
        if "parent" in data:
            parent = self.model(data["parent"])
            textures.update(parent["textures"])
            elements = parent["elements"]
        textures.update(data.get("textures", {}))
        if "elements" in data:
            elements = data["elements"]
        return {"textures": textures, "elements": elements or []}


def matches(condition, props):
    if "OR" in condition:
        return any(matches(c, props) for c in condition["OR"])
    if "AND" in condition:
        return all(matches(c, props) for c in condition["AND"])
    return all(props.get(k, "") in str(v).split("|") for k, v in condition.items())


def state_models(assets, name, props):
    """Return the models of a block state: (model ref, x turn, y turn) for each part."""
    namespace, path = name.split(":")
    state = assets.json(namespace, f"blockstates/{path}.json")
    chosen = []
    if "variants" in state:
        for key, variant in state["variants"].items():
            want = dict(part.split("=") for part in key.split(",") if part)
            if all(props.get(k) == v for k, v in want.items()):
                chosen = [variant[0] if isinstance(variant, list) else variant]
                break
    for part in state.get("multipart", []):
        if "when" not in part or matches(part["when"], props):
            apply = part["apply"]
            chosen.append(apply[0] if isinstance(apply, list) else apply)
    return [(v["model"], v.get("x", 0), v.get("y", 0)) for v in chosen]


def resolve(textures, ref):
    """Follow "#name" references to a texture. A texture can also be a dict
    with a "sprite", as some models of this version have."""
    seen = 0
    while True:
        if isinstance(ref, dict):
            ref = ref["sprite"]
        if not ref.startswith("#") or seen >= 10:
            return ref
        ref = textures.get(ref[1:], "minecraft:block/stone")
        seen += 1


def default_uv(side, a, b):
    x1, y1, z1 = a
    x2, y2, z2 = b
    return {"north": [16 - x2, 16 - y2, 16 - x1, 16 - y1], "south": [x1, 16 - y2, x2, 16 - y1],
            "west": [z1, 16 - y2, z2, 16 - y1], "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1],
            "up": [x1, z1, x2, z2], "down": [x1, 16 - z2, x2, 16 - z1]}[side]


def tinted(texture, color):
    r, g, b, a = texture.split()
    r = r.point(lambda v: v * color[0] // 255)
    g = g.point(lambda v: v * color[1] // 255)
    b = b.point(lambda v: v * color[2] // 255)
    return Image.merge("RGBA", (r, g, b, a))


def turn_point(p, x_turn, y_turn):
    if x_turn:
        p = render_block.rotate_point(p, (8, 8, 8), "x", -x_turn)
    if y_turn:
        p = render_block.rotate_point(p, (8, 8, 8), "y", -y_turn)
    return p


def shade_of(corners):
    (ax, ay, az), (bx, by, bz), _, (cx, cy, cz) = corners
    u = (bx - ax, by - ay, bz - az)
    v = (cx - ax, cy - ay, cz - az)
    n = (u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
    axis = max(range(3), key=lambda i: abs(n[i]))
    if axis == 1:
        return 1.0 if n[1] < 0 else 0.5
    return 0.6 if axis == 0 else 0.8


def is_full(assets, name, props):
    if any(word in name for word in CLEAR) or name in SKIP:
        return False
    try:
        parts = state_models(assets, name, props)
    except KeyError:
        return False
    if len(parts) != 1:
        return False
    elements = assets.model(parts[0][0])["elements"]
    return len(elements) == 1 and elements[0]["from"] == [0, 0, 0] and elements[0]["to"] == [16, 16, 16]


SIDES = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0),
         "up": (0, 1, 0), "down": (0, -1, 0)}


def box_faces(a, b, images, offset):
    """Faces of a simple box: images maps a side to its picture."""
    faces = []
    for side, image in images.items():
        corners = render_block.face_corners(side, a, b)
        corners = [(p[0] + offset[0], p[1] + offset[1], p[2] + offset[2]) for p in corners]
        faces.append({"corners": corners, "texture": image, "shade": render_block.SHADE[side]})
    return faces


def entity_faces(assets, name, props, offset):
    facing_turn = {"north": 0, "east": 90, "south": 180, "west": 270}
    if name == "minecraft:chest":
        tex = assets.texture("entity/chest/normal")
        k = tex.width // 64
        front = Image.new("RGBA", (14 * k, 15 * k))
        front.paste(tex.crop((14 * k, 14 * k, 28 * k, 19 * k)), (0, 0))
        front.paste(tex.crop((14 * k, 33 * k, 28 * k, 43 * k)), (0, 5 * k))
        side = Image.new("RGBA", (14 * k, 15 * k))
        side.paste(tex.crop((0, 14 * k, 14 * k, 19 * k)), (0, 0))
        side.paste(tex.crop((0, 33 * k, 14 * k, 43 * k)), (0, 5 * k))
        top = tex.crop((14 * k, 0, 28 * k, 14 * k))
        images = {"north": front, "south": side, "west": side, "east": side, "up": top}
        faces = box_faces((1, 0, 1), (15, 14, 15), images, (0, 0, 0))
    elif name.endswith("_bed"):
        color = name.split(":")[1][:-4]
        wool = assets.texture(f"block/{color}_wool")
        white = assets.texture("block/white_wool")
        top = wool.copy()
        if props.get("part") == "head":
            # The pillow at the head end. The head end faces north before the turn.
            top.paste(white.crop((0, 0, 16, 6)), (0, 0))
        frame = assets.texture("block/oak_planks")
        images = {"up": top, "north": wool, "south": wool, "west": wool, "east": wool}
        faces = box_faces((0, 3, 0), (16, 9, 16), images, (0, 0, 0))
        faces += box_faces((0, 0, 0), (16, 3, 16), {s: frame for s in ("north", "south", "west", "east")},
                           (0, 0, 0))
    else:
        return []
    turn = facing_turn.get(props.get("facing", "north"), 0)
    for face in faces:
        face["corners"] = [turn_point(p, 0, turn) for p in face["corners"]]
        face["corners"] = [(p[0] + offset[0], p[1] + offset[1], p[2] + offset[2]) for p in face["corners"]]
    return faces


def block_faces(assets, blocks, pos, name, props, full):
    if name in ("minecraft:chest",) or name.endswith("_bed"):
        return entity_faces(assets, name, props, tuple(v * 16 for v in pos))
    faces = []
    for ref, x_turn, y_turn in state_models(assets, name, props):
        model = assets.model(ref)
        textures = model["textures"]
        for element in model["elements"]:
            a, b = element["from"], element["to"]
            rotation = element.get("rotation")
            for side, face in element["faces"].items():
                # Cull a face on the edge of the block when a full block is next to it.
                if "cullface" in face:
                    d = SIDES[face["cullface"]]
                    if x_turn or y_turn:
                        probe = turn_point((8 + d[0] * 8, 8 + d[1] * 8, 8 + d[2] * 8), x_turn, y_turn)
                        d = tuple(round((probe[i] - 8) / 8) for i in range(3))
                    neighbor = (pos[0] + d[0], pos[1] + d[1], pos[2] + d[2])
                    if full.get(neighbor):
                        continue
                ref_tex = resolve(textures, face["texture"])
                texture = assets.texture(ref_tex.replace("minecraft:", ""))
                if "tintindex" in face:
                    texture = tinted(texture, GRASS)
                uv = face.get("uv", default_uv(side, a, b))
                part = render_block.face_texture(texture, uv, face.get("rotation", 0))
                if part is None:
                    continue
                corners = render_block.face_corners(side, a, b)
                if rotation:
                    corners = [render_block.rotate_point(p, rotation["origin"], rotation["axis"], rotation["angle"])
                               for p in corners]
                corners = [turn_point(p, x_turn, y_turn) for p in corners]
                corners = [(p[0] + pos[0] * 16, p[1] + pos[1] * 16, p[2] + pos[2] * 16) for p in corners]
                faces.append({"corners": corners, "texture": part, "shade": shade_of(corners)})
    return faces


def structure_faces(assets, blocks, keep=lambda pos: True):
    full = {pos: is_full(assets, name, props) for pos, (name, props) in blocks.items() if keep(pos)}
    faces = []
    for pos, (name, props) in blocks.items():
        if name in SKIP or not keep(pos):
            continue
        faces += block_faces(assets, blocks, pos, name, props, full)
    return faces


def with_ground(house, kind):
    blocks = {pos: (name, props) for pos, (name, props, _) in house.blocks.items()}
    xs = [p[0] for p in blocks]
    zs = [p[2] for p in blocks]
    ground = GROUND[kind]
    for x in range(min(xs) - 1, max(xs) + 2):
        for z in range(min(zs) - 1, max(zs) + 2):
            props = {"snowy": "false"} if ground in ("grass_block", "podzol") else {}
            below = "dirt" if ground in ("grass_block", "podzol") else ground
            blocks.setdefault((x, -1, z), ("minecraft:" + below, {}))
            if (x, 0, z) not in blocks:
                blocks[(x, 0, z)] = ("minecraft:" + ground, props)
    return blocks


def write_previews(houses):
    assets = Assets()
    font = ImageFont.load_default(size=16)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    for kind, house in houses.items():
        blocks = with_ground(house, kind)
        outside = render_block.render(structure_faces(assets, blocks), 235, 30, 2)
        # Inside: no roof, and no south wall and no west wall.
        def inside_keep(pos):
            x, y, z = pos
            return y <= 4 and z <= 6 and x >= 3 or y <= 0
        inside = render_block.render(structure_faces(assets, blocks, inside_keep), 215, 50, 3)
        width = outside.width + inside.width + 60
        height = max(outside.height, inside.height) + 60
        sheet = Image.new("RGBA", (width, height), (176, 204, 230, 255))
        sheet.alpha_composite(outside, (20, 20))
        sheet.alpha_composite(inside, (outside.width + 40, 20))
        draw = ImageDraw.Draw(sheet)
        draw.text((20, height - 30), f"{kind} study: outside", fill=(30, 30, 34), font=font)
        draw.text((outside.width + 40, height - 30), "inside, with the roof and two walls cut away",
                  fill=(30, 30, 34), font=font)
        sheet.convert("RGB").save(os.path.join(PREVIEW_DIR, f"study_{kind}.png"))
        print(f"wrote previews/royal_society/study_{kind}.png")
