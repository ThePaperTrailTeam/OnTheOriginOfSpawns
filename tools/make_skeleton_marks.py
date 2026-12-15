"""Make the marks and the gene models of the skeleton genes.

Usage: python3 tools/make_skeleton_marks.py

The skeleton texture is 64x32. Its head and body have the humanoid layout,
but its arms and legs are 2x12x2, so each side face of a limb is 2 pixels
wide. The left limbs mirror the right limbs. Each visual names the skeleton
region map (textures/region/skeleton.png), from make_skeleton_region_map.py.
This script uses the helpers of make_gene_marks.py and make_husk_marks.py.

For each gene in GENES, the script writes:
- textures/gene_marks/<gene>_<n>.png, one pattern for each color of the mark.
- gene_visuals/<gene>.json, with one pattern layer for each pattern.
- The gene models in MODELS, with their textures.

The script prints the pixels that two skeleton genes share.

Texture plan of the skeleton:
- The face is x 8 to 15, y 8 to 15. The eye sockets are x 9, 10, 13, and 14
  of y 12. The jaw is y 14.
- The body: the front is x 20 to 27, the back x 32 to 39, the sides x 16 to
  19 and x 28 to 31, from y 20 to 31. The ribs are y 22 and y 24 on all
  faces, the shoulders y 20, and the pelvis y 30 and 31. The spine is x 35
  and 36 of the back.
- An arm is at uv (40, 16), a leg at uv (0, 16). The side faces are, from
  left to right: outer, front, inner, back, 2 pixels each, from y 18 to 29.

Pixel plan for the Marksmen.
- Eagle Eye has the eye sockets, and the pixels over and under them.
- Deadeye has a crack over the right eye: face x 9 to 11, y 8 to 10, and
  the top of the head over it.
- Longdraw: a leather bracer on the left forearm, the gene model
  longdraw_bracer.
- Quickdraw: three arrows strapped on the right forearm, the gene model
  quickdraw_arrows.
- Shieldbreaker has a notch in each rib, at y 22 and y 24.
- High Ground: a wide-brim ranger hat, the gene model high_ground_hat, and
  a soft shade on the upper face under it (y 8 to 11, order -1).

Pixel plan for the Rattlers.
- Skitter has cracks on the legs, rows 1 to 8, and a light shade on the
  outer and the inner faces of the legs.
- Backpedal: a bent spine that bows out of the back, the gene model
  backpedal_spine. The real spine is darker (order 0, the spine region).
- Bonedash has small bone wings on each side of the head, columns 1 to 7,
  rows 0 to 5.
- Hollow Bones has holes on the arms (rows 1 to 4, 7, and 8) and on the
  back of the head.
- Lightfoot has rags round the feet: leg rows 9 to 11, and the bottom of
  the leg.
- Fleetbone erases the left half of the rib cage (x 24 to 34, y 21 to
  26, order 2), and has cracks on the ribs that are left. The gene model
  fleetbone_trail hangs loose vertebrae back from the spine.

Pixel plan for the Ossified.
- Thickbone: thicker arms and legs with a knob at each elbow and knee, the
  gene model thickbone_bones. It uses the texture of the mob.
- Calcified has a chalk crust on all the bone, under the marks (order -1).
- Marrowmend has the joints: limb row 0 and the top of each limb, and the
  front and the back faces of row 5.
- Reassemble: loops of wire under the elbows, under the knees, and round
  the neck, the gene model reassemble_wire.
- Bonewall: a second rib cage over the chest, the gene model bonewall_ribs.
- Holy Ward has runes on the brow: x 12 to 15, y 8 to 10, and x 8, y 9
  and 10.

Pixel plan for the Legions. Four Legion genes are gene models.
- Barrage: a full quiver of arrows on the back, the gene model
  barrage_quiver.
- Bugler: a slim signal horn of bone on a leather cord across the chest,
  which hangs at the left hip, the gene model bugler_horn.
- Phalanx: the straps of a shield on the left arm, the gene model
  phalanx_straps.
- Muster has two red chevrons on the ribs in the middle of the chest: x 21
  to 26, y 21 to 26.
- Warcry has red war paint: rows 12 and 13 of the face beside the eye
  sockets (x 8, 11, 12, and 15), column 0 of the sides of the head (rows 4
  and 5), and stripes down the jaw (y 14 and 15).
- Spider Rider: spider silk round the knees, the gene model
  spider_rider_silk. The spider comes from the game.

Pixel plan for the Hexers. Two Hexer genes are gene models that glow.
- Venomtip has green stains on the hands (arm rows 10 and 11, and the
  bottom of the arm), with drips up to row 8.
- Frostnock has a frost-blue tint on all the bone, under the marks (order
  -1).
- Witherhex has black tips: arm and leg rows 10 and 11, and the bottom of
  each limb, under the marks (order -1).
- Blindshot has dark smoke in the eye sockets: face rows 10 to 13 at the
  sockets. It shares the socket pixels with Eagle Eye and Soulfire.
- Soulfire has blue flames in the eye sockets (rows 10 to 12), and the
  gene model soulfire_flames makes them glow.
- Hexmark has violet runes on the back of the head (x 25 to 29, y 10 to
  14) and on the outer faces of the upper arms (rows 1 to 4), and the gene
  model hexmark_runes makes them glow.

The new genes of the sunlight and the snow pressures.
- Bleached Bone (Ossified) bleaches the skull and the ribs a lighter color,
  under the marks (order -1).
- Rime Bones (Rattlers) has a rime of frost on the arms and the legs,
  thicker on the low rows, under the marks (order -1).
This script needs Pillow.
"""
import json
import os

from PIL import Image

from make_gene_marks import ASSETS, MARK_DIR, VISUAL_DIR, Mark, head_side, noise100, touched, write
from make_husk_marks import paint_box, save_model

REGION_MAP = "originofspawns:textures/region/skeleton.png"

# The side faces of a limb, as the x offset from the start of the limb UV.
OUTER, FRONT, INNER, BACK = 0, 2, 4, 6
SIDES = (OUTER, FRONT, INNER, BACK)
ARM, LEG = (40, 16), (0, 16)

BONE = ("#E8E4D8", "#C8C2B0", "#8E887A")


def arm(face, col, row):
    """Return the texture pixel of a pixel on a side face of the arm."""
    return (ARM[0] + face + col, ARM[1] + 2 + row)


def leg(face, col, row):
    return (LEG[0] + face + col, LEG[1] + 2 + row)


def eagle_eye():
    # A bright ring in each eye socket: the socket glows amber, and a thin
    # pale gold ring shows over and under it.
    ring = Mark("#FFD860")
    core = Mark("#B07A20")
    halo = Mark("#F2D890", alpha=150)
    for outer, inner in ((9, 10), (14, 13)):
        ring.put((outer, 12))
        core.put((inner, 12))
        halo.put((outer, 11)).put((inner, 11)).put((outer, 13)).put((inner, 13))
    return [ring, core, halo]


def houndshot():
    # Bite scars across both forearms, from wolves: 2 bands of dark tooth
    # pits round the forearm, the marks of the upper and the lower jaw, with
    # a pale, healed rim next to some pits. The 2 arms share the pixels, so
    # both arms have the scars. It is a shift of value on the bone only.
    pit = Mark("#4A443C", alpha=225)
    rim = Mark("#F0ECE0", alpha=170)
    for i, face in enumerate(SIDES):
        for band, top in ((0, 6), (1, 9)):
            # The teeth of a jaw do not sit in a clean row: each pit is a
            # row higher or lower at random, and one in each band is long.
            for col in (0, 1):
                r = top + (noise100(face + col, top, 6401) * 3) // 100
                pit.put(arm(face, col, r), 205 + noise100(face, r, 6403) * 50 // 100)
                if noise100(face + col, top, 6404) < 35 and r + 1 < top + 3:
                    pit.put(arm(face, col, r + 1), 190)
                elif noise100(face + col, r, 6402) < 60:
                    rim.put(arm(face, col, r + 1 if r + 1 < 12 else r - 1))
    return [pit, rim]


def deadeye():
    # A crack over the right eye (x 9 and 10 of the face): a dark, jagged
    # line from the top of the head down to the brow, with a pale chipped
    # edge. It stops at y 10, over the Eagle Eye ring.
    crack = Mark("#4C4852")
    chip = Mark("#E0DCD0")
    for p in ((10, 7), (10, 8), (10, 9), (9, 10)):
        crack.put(p)
    crack.put((11, 6), 220)
    chip.put((11, 8), 230).put((9, 9), 230).put((10, 10), 210)
    return [crack, chip]


LEATHER = ("#7A4E2C", "#5E3A20", "#B08A5A")


def longdraw():
    # The bracer is the gene model longdraw_bracer.
    return []


def longdraw_model():
    # A leather bracer round the left forearm, arm rows 6 to 9, with two
    # straps and a light stitch. On an arm bone, the arm is from x -1 to 1
    # and from y -2, so row 6 is at y 4.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def bracer(face, x, y):
        if face in ("top", "bottom"):
            return LEATHER[1]
        if y in (0, 3):
            return LEATHER[1]
        return LEATHER[2] if (x + y) % 3 == 0 else LEATHER[0]

    # The bracer: 2x4x2 at uv (0, 0).
    paint_box(im, 0, 0, 2, 4, 2, bracer)
    parts = [{"bone": "left_arm", "uv": [0, 0], "from": [-1, 4, -1], "size": [2, 4, 2], "inflate": 0.3}]
    save_model("longdraw_bracer", im, parts)


def quickdraw():
    # The arrows are the gene model quickdraw_arrows.
    return []


ARROW = ("#F2F0EA", "#B83A2E", "#8A6A44", "#6E7078")


def quickdraw_model():
    # Ready arrows on the right arm: a leather band round the forearm (arm
    # rows 5 to 7) with three arrows strapped on its outer side, head down,
    # so they are ready to draw. The left forearm keeps the Longdraw
    # bracer. On an arm bone, the right arm is from x -1 to 1 and from y -2,
    # and the hand ends at y 10.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def arrow(face, x, y):
        if y < 2:
            return ARROW[0] if (y + x) % 2 == 0 else ARROW[1]
        return ARROW[3] if y == 7 else ARROW[2] if (x + y) % 2 else "#A6845A"

    # The band: 2x3x2 at uv (0, 0). An arrow: 1x8x1 at uv (8, 0).
    paint_box(im, 0, 0, 2, 3, 2, lambda face, x, y: LEATHER[1] if y == 1 else LEATHER[0])
    paint_box(im, 8, 0, 1, 8, 1, arrow)
    parts = [{"bone": "right_arm", "uv": [0, 0], "from": [-1, 3, -1], "size": [2, 3, 2], "inflate": 0.3}]
    # The arrows sit in the band: each shaft goes through it, half inside the
    # band (from x -1.3), so the band holds the arrows. The fletchings rest
    # just over the top of the band (y 2.7), and the heads come out under
    # it. The arrows fan out a little from the middle of the band, so each
    # arrow reads.
    for tilt in (-14, 0, 14):
        parts.append({"bone": "right_arm", "uv": [8, 0], "from": [-1.8, 1, -0.5], "size": [1, 8, 1],
                      "pivot": [-1.3, 4.5, 0], "rotation": [tilt, 0, 0]})
    save_model("quickdraw_arrows", im, parts)


def shieldbreaker():
    # A notch cut in each rib: a dark V in the ribs at y 22 and y 24, on the
    # front, the sides, and the back (but the spine), with a light cut edge.
    notch = Mark("#4A4650")
    cut = Mark("#E0DCD0")
    for x in (21, 26, 17, 30, 33, 38):
        notch.put((x, 22))
    for x in (20, 27, 18, 29, 34, 37):
        notch.put((x, 24))
    for x in (22, 25, 16, 31):
        cut.put((x, 22), 230)
    return [notch, cut]


HAT = ("#8A6A44", "#7A5A38", "#A88A5E", "#3E2A1A")


def high_ground():
    # A wide-brim ranger hat, the gene model high_ground_hat. The brim puts
    # the eyes in shadow: a soft dark shade on the upper face, rows 8 to 11
    # (y 8 to 11), under the marks of other genes (order -1).
    shade = Mark("#1E1C18", alpha=90, order=-1)
    for x in range(8, 16):
        for y in (8, 9, 10):
            shade.put((x, y))
    soft = Mark("#1E1C18", alpha=50, order=-1)
    for x in range(8, 16):
        soft.put((x, 11))
    return [shade, soft]


def high_ground_model():
    # A wide-brim ranger hat of worn leather: a flat brim that sticks out 3
    # pixels past the head on all sides, and a low crown on the brim, with
    # a dark band at its foot and a dent in its top. The hat sits down on
    # the head: the brim is from y -7.6 to -6.6, so it crosses the forehead
    # 0.4 pixel under the top of the skull. The crown is as wide as the head
    # (0.3 pixel out), and it covers the top of the skull down to the brim,
    # so no part of the skull shows over the brim. The brim goes through
    # the head, so only the ring of it outside the head shows. The hat
    # hides the top row of the face and a part of the second. On the head
    # bone, the head is from y -8 to 0, and from -4 to 4 in x and z.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def leather(face, x, y):
        if face == "bottom":
            return HAT[3] if (x + y) % 5 == 0 else HAT[1]
        n = (x * 7 + y * 13) % 11
        return HAT[2] if n == 0 else HAT[1] if n < 4 else HAT[0]

    def crown(face, x, y):
        if face == "top":
            # The dent: a darker line from the front to the back.
            return HAT[1] if x in (3, 4) else leather(face, x, y)
        if face == "bottom":
            return HAT[3]
        return HAT[3] if y == 2 else leather(face, x, y)

    # The brim: 14x1x14 at uv (0, 0). The crown: 8x3x8 at uv (0, 16).
    paint_box(im, 0, 0, 14, 1, 14, leather)
    paint_box(im, 0, 16, 8, 3, 8, crown)
    parts = [
        {"bone": "head", "uv": [0, 0], "from": [-7, -7.6, -7], "size": [14, 1, 14]},
        {"bone": "head", "uv": [0, 16], "from": [-4, -10.6, -4], "size": [8, 3, 8], "inflate": 0.3},
    ]
    save_model("high_ground_hat", im, parts)


def skitter():
    # Thin, cracked leg bones: dark cracks that run down the legs at a
    # slant, with pale chips beside them, on leg rows 1 to 8. The outer and
    # the inner faces of the legs are a little darker, so the legs look
    # thinner from the front.
    crack = Mark("#4C4852")
    chip = Mark("#E0DCD0")
    shade = Mark("#5A564C", alpha=90)
    for face in SIDES:
        for col, row in ((0, 1), (1, 2), (1, 3), (0, 6), (1, 7)):
            if (face // 2 + row) % 2 == 0 or face == FRONT:
                crack.put(leg(face, col, row))
        chip.put(leg(face, 1, 1), 230).put(leg(face, 0, 7), 230)
    for face in (OUTER, INNER):
        for col in (0, 1):
            for row in (4, 5, 8):
                shade.put(leg(face, col, row))
    return [crack, chip, shade]


def backpedal():
    # The bent back is the gene model backpedal_spine. The real spine is
    # darker, so the bent spine stands out in front of it.
    shade = Mark("#4A4840", alpha=170, regions=["spine"])
    shade.fill()
    return [shade]


def backpedal_model():
    # A bent, curved spine that bows out of the back: a column of vertebrae
    # down the middle of the back. The top and the bottom vertebrae lie on
    # the back, and the middle ones stand out further, so the back looks
    # hunched. The vertebrae overlap, so the column has no gaps. On the
    # body bone, the back is at z 2, and the middle 2 columns of the back
    # are at x -1 to 1.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def vertebra(face, x, y):
        # A dark line between the vertebrae, on the lowest row.
        if face in ("right", "left", "back") and y == 1:
            return BONE[2]
        return BONE[0] if face in ("top", "back") else BONE[1]

    # A vertebra: 2x2x1 at uv (0, 0).
    paint_box(im, 0, 0, 2, 2, 1, vertebra)
    parts = []
    for y, z in ((0, 2.0), (2, 2.4), (4, 2.8), (6, 2.9), (8, 2.5), (10, 2.0)):
        parts.append({"bone": "body", "uv": [0, 0], "from": [-1, y, z], "size": [2, 2, 1]})
    save_model("backpedal_spine", im, parts)


def bonedash():
    # Small wings of bone on each side of the head, like the winged helmet
    # of Hermes: a white wing that rises from the ear up and back to the
    # top corner of the head, with a dark outline on its front edge and
    # under it, and two dark feather lines that run back. Each wing is on
    # columns 1 to 7 of the side of the head (column 0 is next to the
    # face), rows 0 to 6. The marks are on the texture only.
    feather = Mark("#E4E0D4")
    line = Mark("#5A564C")
    # The first and the last column of the wing in each row.
    # The back edge steps in and out, so the feather tips show.
    rows = ((5, 7), (4, 6), (3, 7), (2, 6), (2, 6), (2, 4))
    # The feather lines, as (row, first column, last column).
    feather_lines = ((1, 5, 6), (3, 4, 6))
    for side in (0, 1):
        for row, (first, last) in enumerate(rows):
            for col in range(first, last + 1):
                feather.put(head_side(side, col, row))
            line.put(head_side(side, first - 1, row), 230)
        for row, first, last in feather_lines:
            for col in range(first, last + 1):
                line.put(head_side(side, col, row), 220)
        for col in (2, 3, 4):
            line.put(head_side(side, col, 6), 230)
        line.put(head_side(side, 5, 5), 230).put(head_side(side, 6, 5), 230).put(head_side(side, 7, 5), 230)
    return [feather, line]


def hollow_bones():
    # Small holes in the bones, as in bird bones: dark round holes with a
    # pale rim under each, on the arms (rows 1 to 4 and 7 and 8) and on the
    # back of the skull.
    hole = Mark("#46424C")
    rim = Mark("#E0DCD0")
    for face in SIDES:
        for col, row in ((0, 1), (1, 3), (0, 7)):
            c = (col + face // 2) % 2
            hole.put(arm(face, c, row))
            rim.put(arm(face, c, row + 1), 225)
    for x, y in ((25, 9), (29, 10), (27, 12), (30, 13), (25, 14)):
        hole.put((x, y))
        rim.put((x, y + 1) if y < 15 else (x + 1, y), 225)
    return [hole, rim]


RAG = ("#9A8A6E", "#7E6E54", "#C2B494")


def lightfoot():
    # Feet wrapped in rags: strips of gray-brown cloth round the feet (leg
    # rows 9 to 11) and under them, with dark lines between the turns and a
    # loose end at the front.
    rag = Mark(RAG[0])
    light = Mark(RAG[2])
    line = Mark("#4A3E2E")
    for face in SIDES:
        for col in (0, 1):
            for row in (9, 10, 11):
                if (row + col + face // 2) % 3 == 0:
                    line.put(leg(face, col, row), 230)
                elif (col + row) % 2:
                    light.put(leg(face, col, row))
                else:
                    rag.put(leg(face, col, row))
    for x in (4, 5):
        for y in (16, 17):
            rag.put((x, y), 235)
    return [rag, light, line]


def fleetbone():
    # A frame that lost bones to run light: the left half of the rib cage is
    # gone (erased with a mask, at order 2, after the marks of other genes),
    # and the ribs that are left have cracks. The loose vertebrae that hang
    # back from the spine are the gene model fleetbone_trail. The left half
    # of the mob is the right half of the front in the texture: x 24 to 27
    # of the front, the left side (x 28 to 31), and x 32 to 34 of the back,
    # rows 1 to 6 (y 21 to 26).
    mask = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for y in range(21, 27):
        for x in list(range(24, 35)):
            mask.putpixel((x, y), (255, 255, 255, 255))
    name = "fleetbone_mask"
    mask.save(os.path.join(MARK_DIR, name + ".png"))
    gone = {"order": 2, "effect": {"type": "erase", "texture": f"originofspawns:textures/gene_marks/{name}.png"}}
    crack = Mark("#4C4852")
    chip = Mark("#E0DCD0")
    for p in ((23, 22), (22, 24), (19, 24), (39, 22), (38, 24)):
        crack.put(p)
    chip.put((23, 24), 230).put((19, 22), 220)
    return [crack, chip, gone]


def fleetbone_model():
    # A short trail of loose vertebrae that hang back and down from the foot
    # of the spine, like a tail, as if the bones fall away while it runs.
    # The first vertebra starts inside the pelvis (y 10 to 12), so the trail
    # comes out of it, and each vertebra overlaps the one before it. They
    # get smaller toward the end. On the body bone, the back is at z 2.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def vertebra(face, x, y):
        return BONE[0] if face in ("top", "back") else BONE[1] if face != "bottom" else BONE[2]

    # A large vertebra: 2x1x1 at uv (0, 0). A small vertebra: 1x1x1 at uv
    # (0, 4).
    paint_box(im, 0, 0, 2, 1, 1, vertebra)
    paint_box(im, 0, 4, 1, 1, 1, vertebra)
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [-1, 10, 1.4], "size": [2, 1, 1]},
        {"bone": "body", "uv": [0, 0], "from": [-1, 10.6, 2.1], "size": [2, 1, 1]},
        {"bone": "body", "uv": [0, 4], "from": [-0.5, 11.2, 2.8], "size": [1, 1, 1]},
        {"bone": "body", "uv": [0, 4], "from": [-0.5, 11.8, 3.5], "size": [1, 1, 1]},
    ]
    save_model("fleetbone_trail", im, parts)


def thickbone():
    # The thick bones are the gene model thickbone_bones.
    return []


def thickbone_model():
    # Thick, knobbed bones: each arm and leg is thicker (a shell 0.35 pixel
    # out, with the texture of the mob, so the marks of other genes show on
    # it), with a round knob of bone at each elbow and each knee. The knobs
    # also use the texture of the mob: their box UV at (16, 8) takes the
    # bone of the left side and the back of the head, where each pixel is
    # drawn. On an arm bone, the elbow (rows 5 and 6) is at y 3 to 5. On a
    # leg bone, the knee is at y 5 to 7.
    model = {"mob_texture": True, "parts": []}
    parts = model["parts"]
    for bone, mirror in (("right_arm", False), ("left_arm", True)):
        part = {"bone": bone, "uv": [40, 16], "from": [-1, -2, -1], "size": [2, 12, 2], "inflate": 0.35}
        knob = {"bone": bone, "uv": [16, 8], "from": [-1.5, 3, -1.5], "size": [3, 2, 3]}
        if mirror:
            part["mirror"] = True
        parts += [part, knob]
    for bone, mirror in (("right_leg", False), ("left_leg", True)):
        part = {"bone": bone, "uv": [0, 16], "from": [-1, 0, -1], "size": [2, 12, 2], "inflate": 0.35}
        knob = {"bone": bone, "uv": [16, 8], "from": [-1.5, 5, -1.5], "size": [3, 2, 3]}
        if mirror:
            part["mirror"] = True
        parts += [part, knob]
    path = os.path.join(ASSETS, "gene_models", "thickbone_bones.json")
    with open(path, "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


def calcified():
    # A crust of chalk-white mineral on all the bone: rough white patches
    # with light gray specks. They go under the marks of other genes
    # (order -1).
    crust = Mark("#E6E2D6", alpha=210, order=-1, materials=["bone"], size=16)
    speck = Mark("#B8B4A8", alpha=180, order=-1, materials=["bone"], size=16)
    for y in range(16):
        for x in range(16):
            n = noise100(x // 2, y // 2, 141)
            if n < 30:
                crust.put((x, y), 255 if noise100(x, y, 142) < 70 else 230)
            elif n < 36:
                speck.put((x, y))
    return [crust, speck]


def marrowmend():
    # Red marrow at each joint: dark red marrow and bright red drops at the
    # shoulders and the hips (row 0 and the top of each limb) and at the
    # elbows and the knees (row 5), on the front and the back faces.
    marrow = Mark("#7A2630")
    bright = Mark("#B04038")
    for at in (arm, leg):
        for face in SIDES:
            marrow.put(at(face, 0, 0)).put(at(face, 1, 0), 230)
        for face in (FRONT, BACK):
            marrow.put(at(face, 0, 5))
            bright.put(at(face, 1, 5))
    for u, v in (ARM, LEG):
        bright.put((u + 2, v)).put((u + 3, v + 1))
        marrow.put((u + 3, v)).put((u + 2, v + 1))
    return [marrow, bright]


WIRE = ("#9AA0A8", "#6A7078", "#D8DEE4")


def reassemble():
    # The wire is the gene model reassemble_wire.
    return []


def reassemble_model():
    # Wire that ties the joints together: twisted loops of wire round each
    # arm under the elbow (row 7) and round each leg under the knee (row 7),
    # and round the neck, on the top of the body. The loops are outside the
    # Thickbone shell (0.35 pixel), and under its knobs.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def wire(face, x, y):
        return WIRE[2] if (x + y) % 3 == 0 else WIRE[(x + y) % 2]

    # A limb loop: 2x1x2 at uv (0, 0). The neck loop: 8x1x4 at uv (0, 4).
    paint_box(im, 0, 0, 2, 1, 2, wire)
    paint_box(im, 0, 4, 8, 1, 4, wire)
    parts = [{"bone": "body", "uv": [0, 4], "from": [-4, 0, -2], "size": [8, 1, 4], "inflate": 0.3}]
    for bone in ("right_arm", "left_arm"):
        parts.append({"bone": bone, "uv": [0, 0], "from": [-1, 5, -1], "size": [2, 1, 2], "inflate": 0.45})
    for bone in ("right_leg", "left_leg"):
        parts.append({"bone": bone, "uv": [0, 0], "from": [-1, 7, -1], "size": [2, 1, 2], "inflate": 0.45})
    save_model("reassemble_wire", im, parts)


def bonewall():
    # The rib cage is the gene model bonewall_ribs.
    return []


def bonewall_model():
    # A second rib cage that grows over the chest: four thick bars of bone
    # across the front of the body, that bend round to the sides, and a
    # breastbone down the middle. It lies on the front of the body. On the
    # body bone, the chest is at z -2, and the body is from x -4 to 4.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def bar(face, x, y):
        return BONE[0] if face in ("top", "front") else BONE[2] if face == "bottom" else BONE[1]

    # A bar: 9x1x1 at uv (0, 0). A side of a bar: 1x1x3 at uv (0, 4). The
    # breastbone: 2x8x1 at uv (16, 4).
    paint_box(im, 0, 0, 9, 1, 1, bar)
    paint_box(im, 0, 4, 1, 1, 3, bar)
    paint_box(im, 16, 4, 2, 8, 1, lambda face, x, y: BONE[2] if y % 2 else BONE[0])
    parts = [{"bone": "body", "uv": [16, 4], "from": [-1, 1, -3.3], "size": [2, 8, 1]}]
    for y in (2, 4, 6, 8):
        parts.append({"bone": "body", "uv": [0, 0], "from": [-4.5, y, -3], "size": [9, 1, 1]})
        for x in (-4.5, 3.5):
            parts.append({"bone": "body", "uv": [0, 4], "from": [x, y, -2], "size": [1, 1, 3]})
    save_model("bonewall_ribs", im, parts)


def holy_ward():
    # Carved runes on the brow: two glyphs of dark carved lines on the left
    # side of the forehead (an L at x 12 and 13, and a hook at x 14 and 15,
    # y 8 to 10), and a short line at the right temple (x 8). Bone shows
    # between the lines, so each glyph reads. The cuts keep away from the
    # Deadeye crack (x 9 to 11) and the Eagle Eye ring (y 11).
    cut = Mark("#4C4852")
    for p in ((12, 8), (12, 9), (12, 10), (13, 10), (15, 8), (14, 9), (15, 10), (8, 9), (8, 10)):
        cut.put(p)
    return [cut]


QUIVER = ("#6E4A2C", "#5A3A22", "#8A6440")


def barrage():
    # The quiver is the gene model barrage_quiver.
    return []


def barrage_model():
    # A full quiver on the back, over the left shoulder: a leather tube that
    # leans to the side, with many arrows that stick out of its top, their
    # red and white fletchings at different heights. Its front lies on the
    # back of the body, beside the spine (x -1 to 1). On the body bone, the
    # back is at z 2.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def quiver(face, x, y):
        if face == "top":
            return "#2A1A10"
        if y in (1, 6):
            return QUIVER[1]
        return QUIVER[2] if (x + y) % 4 == 0 else QUIVER[0]

    def arrow(face, x, y):
        if y == 0:
            return ARROW[0]
        return ARROW[1] if y == 1 else ARROW[2]

    # The quiver: 3x8x2 at uv (0, 0). An arrow: 1x3x1 at uv (12, 0).
    paint_box(im, 0, 0, 3, 8, 2, quiver)
    paint_box(im, 12, 0, 1, 3, 1, arrow)
    lean = {"pivot": [2.5, 5, 3], "rotation": [0, 0, 25]}
    parts = [dict({"bone": "body", "uv": [0, 0], "from": [1, 1, 2.1], "size": [3, 8, 2]}, **lean)]
    for x, z, y in ((1, 2.1, -1.5), (2, 3.1, -2.2), (3, 2.1, -1.8), (1.5, 3.1, -1), (2.5, 2.6, -2.6)):
        parts.append(dict({"bone": "body", "uv": [12, 0], "from": [x, y, z], "size": [1, 3, 1]}, **lean))
    save_model("barrage_quiver", im, parts)


IVORY = ("#EAE2C8", "#C8BC98", "#8E8264", "#3A3428")


def bugler():
    # The horn is the gene model bugler_horn.
    return []


def bugler_model():
    # A slim signal horn of bone on a leather cord. The cord goes from the
    # right shoulder, across the chest to the left hip, and the same way on
    # the back, over the top of the shoulder. The horn hangs flat on the
    # front of the pelvis at the left hip: a thin tube that curves up to a
    # dark mouthpiece at one end, and a small bell at the other end, where
    # the cord ends. All parts touch the body, and they keep clear of the
    # left arm (x 4 to 6). On the body bone, the front is at z -2, the back
    # is at z 2, and the body is from x -4 to 4 and from y 0 to 12.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def cord(face, x, y):
        return LEATHER[1] if y % 4 == 3 else LEATHER[0]

    def tube(face, x, y):
        if face == "front":
            return IVORY[2] if x % 3 == 2 else IVORY[0]
        return IVORY[1] if face != "bottom" else IVORY[2]

    def tip(face, x, y):
        return IVORY[3] if face == "top" else IVORY[2]

    def bell(face, x, y):
        if face == "right":
            return IVORY[3]
        return IVORY[0] if face in ("front", "top") else IVORY[1]

    # The cord: 1x13x0 at uv (0, 0), and 1x0x4 at uv (4, 0). The tube: 3x1x1
    # at uv (0, 14). The tip: 1x1x1 at uv (10, 0). The bell: 1x2x1 at uv
    # (14, 0).
    paint_box(im, 0, 0, 1, 13, 0, cord)
    paint_box(im, 4, 0, 1, 0, 4, cord)
    paint_box(im, 0, 14, 3, 1, 1, tube)
    paint_box(im, 10, 0, 1, 1, 1, tip)
    paint_box(im, 14, 0, 1, 2, 1, bell)
    # The cord turns round the right shoulder by 30 degrees, so that its
    # lower end comes to x 3, y 11.
    sling = {"pivot": [-3, 0, 0], "rotation": [0, 0, -30]}
    parts = [
        dict({"bone": "body", "uv": [0, 0], "from": [-3.5, 0, -2.15], "size": [1, 13, 0]}, **sling),
        dict({"bone": "body", "uv": [0, 0], "from": [-3.5, 0, 2.15], "size": [1, 13, 0]}, **sling),
        {"bone": "body", "uv": [4, 0], "from": [-3.5, -0.15, -2], "size": [1, 0, 4]},
        {"bone": "body", "uv": [0, 14], "from": [0, 10, -3], "size": [3, 1, 1]},
        {"bone": "body", "uv": [10, 0], "from": [-1, 9, -3], "size": [1, 1, 1]},
        {"bone": "body", "uv": [14, 0], "from": [3, 9.5, -3], "size": [1, 2, 1]},
    ]
    save_model("bugler_horn", im, parts)


STRAP = ("#5A3A22", "#7A5230", "#B8B0A0")


def phalanx():
    # The shield straps are the gene model phalanx_straps.
    return []


def phalanx_model():
    # The straps of a shield on the left arm: a leather band round the upper
    # arm (arm rows 1 and 2) and a band round the wrist (row 10), each with
    # an iron buckle, and a strap that joins them down the outer side of the
    # arm, where the shield would hang. They keep clear of the Longdraw
    # bracer (rows 6 to 9). On an arm bone, the left arm is from x -1 to 1,
    # its outer side is at x 1, and row r is at y r - 2.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def band(face, x, y):
        if face == "left" and x == 0:
            return STRAP[2]
        return STRAP[0] if face in ("top", "bottom") else STRAP[1]

    # A band: 2x1x2 at uv (0, 0). The side strap: 0x10x1 at uv (8, 0).
    paint_box(im, 0, 0, 2, 1, 2, band)
    paint_box(im, 8, 0, 0, 10, 1, lambda face, x, y: STRAP[0] if y % 3 else STRAP[1])
    parts = [
        {"bone": "left_arm", "uv": [0, 0], "from": [-1, -1, -1], "size": [2, 1, 2], "inflate": 0.35},
        {"bone": "left_arm", "uv": [0, 0], "from": [-1, 8, -1], "size": [2, 1, 2], "inflate": 0.35},
        {"bone": "left_arm", "uv": [8, 0], "from": [1.4, -1, -0.5], "size": [0, 10, 1]},
    ]
    save_model("phalanx_straps", im, parts)


def muster():
    # A painted rank mark on the chest: two red chevrons, one over the
    # other, painted on the ribs in the middle of the chest. The paint is at
    # order 1, over the Shieldbreaker cut edges and the Fleetbone cracks.
    paint = Mark("#A8322E", order=1)
    edge = Mark("#6E1A16", order=1)
    for p in ((21, 21), (22, 22), (23, 23), (24, 23), (25, 22), (26, 21)):
        paint.put(p)
    for p in ((21, 23), (22, 24), (23, 25), (24, 25), (25, 24), (26, 23)):
        paint.put(p, 230)
    edge.put((23, 26)).put((24, 26))
    return [paint, edge]


def warcry():
    # War paint on the face: a dark red band across the eye sockets (rows
    # 12 and 13, between and beside the sockets, which keep the Eagle Eye
    # ring), that goes on round the sides of the head (column 0, rows 4 and
    # 5, in front of the Bonedash wings), and red stripes down the jaw. The
    # paint is red and flat, so it does not look like the dark carved Holy
    # Ward runes or the Hexer runes.
    paint = Mark("#9A1E18")
    bright = Mark("#B4382E")
    for y in (12, 13):
        for x in (8, 11, 12, 15):
            (bright if y == 12 else paint).put((x, y))
    for side in (0, 1):
        bright.put(head_side(side, 0, 4))
        paint.put(head_side(side, 0, 5))
    for x in (9, 11, 12, 14):
        paint.put((x, 15))
    for x in (8, 15):
        paint.put((x, 14)).put((x, 15), 230)
    return [paint, bright]


def spider_rider():
    # The silk is the gene model spider_rider_silk.
    return []


def spider_rider_model():
    # Spider silk wound round each knee: a loose wrap of white threads with
    # gaps, out past the Thickbone knob (1.5 pixels out), and a thread that
    # hangs from it. On a leg bone, the knee is at y 5 to 7, and the leg is
    # from x -1 to 1.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def silk(face, x, y):
        if face in ("top", "bottom"):
            return None
        # Threads at a slant, with gaps between them.
        if (x + y) % 3 == 0:
            return "#F4F4F0"
        if (x - y) % 4 == 0:
            return "#D8D8D0"
        return None

    # The wrap: 2x4x2 at uv (0, 0). A thread: 0x3x1 at uv (16, 0).
    paint_box(im, 0, 0, 2, 4, 2, silk)
    paint_box(im, 16, 0, 0, 3, 1, lambda face, x, y: "#E8E8E2")
    parts = []
    for bone, side in (("right_leg", -1), ("left_leg", 1)):
        parts.append({"bone": bone, "uv": [0, 0], "from": [-1, 4, -1], "size": [2, 4, 2], "inflate": 0.6})
        parts.append({"bone": bone, "uv": [16, 0], "from": [side * 1.6, 8.6, 0], "size": [0, 3, 1]})
    save_model("spider_rider_silk", im, parts)


VENOM = ("#6FB82E", "#2E6A1C", "#A8E060")


def venomtip():
    # Green poison stains on the fingers: the hands (arm rows 10 and 11) and
    # the bottom of each arm are stained, and drips run up from them to row
    # 8 on the front and the outer faces. The stain goes over the Witherhex
    # black.
    stain = Mark(VENOM[0])
    dark = Mark(VENOM[1])
    wet = Mark(VENOM[2])
    for face in SIDES:
        for col in (0, 1):
            (dark if (col + face // 2) % 2 else stain).put(arm(face, col, 11))
        stain.put(arm(face, face // 2 % 2, 10), 235)
        dark.put(arm(face, 1 - face // 2 % 2, 10), 220)
    for face, col, top in ((FRONT, 0, 8), (FRONT, 1, 9), (OUTER, 1, 9), (BACK, 0, 9)):
        wet.put(arm(face, col, top), 230)
        for row in range(top + 1, 10):
            stain.put(arm(face, col, row))
    for x in (44, 45):
        for y in (16, 17):
            (dark if (x + y) % 2 else stain).put((x, y))
    return [stain, dark, wet]


FROST = ("#9CC8F0", "#E8F6FF", "#5A8CC0")


def frostnock():
    # A frost-blue tint on all the bone, with white frost crystals and deep
    # blue cracks. The cracks are short lines of 2 or 3 pixels that run in
    # uneven directions, darker than the bone, so that the frost reads by
    # value and not only by hue. It goes under the marks of other genes
    # (order -1), as the Calcified crust does.
    tint = Mark(FROST[0], alpha=120, order=-1, materials=["bone"], size=16).fill()
    rime = Mark(FROST[1], alpha=200, order=-1, materials=["bone"], size=16)
    deep = Mark("#3E6A9A", alpha=190, order=-1, materials=["bone"], size=16)
    for y in range(16):
        for x in range(16):
            if noise100(x, y, 151) < 12:
                rime.put((x, y))
    for n in range(9):
        x, y = noise100(n, 0, 152) % 16, noise100(n, 1, 153) % 16
        dx, dy = ((1, 1), (1, 0), (0, 1), (1, -1))[noise100(n, 2, 154) % 4]
        for step in range(2 + noise100(n, 3, 155) % 2):
            p = ((x + dx * step) % 16, (y + dy * step) % 16)
            rime.pixels.pop(p, None)
            deep.put(p, 215 + noise100(*p, 156) * 40 // 100)
    return [tint, rime, deep]


def witherhex():
    # The tips of the bones are a very dark gray, as if the Wither burns them: the
    # hands and the feet (rows 10 and 11 and the bottom of each limb) are
    # black, and row 9 has dark gray specks where the black ends. The black
    # goes under the marks of other genes (order -1), so the Venomtip stains
    # and the Lightfoot rags go on top.
    black = Mark("#2C2A2E", order=-1)
    ash = Mark("#4A4444", order=-1)
    for at in (arm, leg):
        for face in SIDES:
            for col in (0, 1):
                black.put(at(face, col, 11))
                black.put(at(face, col, 10), 240 if (col + face) % 4 else 255)
            ash.put(at(face, face // 2 % 2, 9), 230)
    for u, v in (ARM, LEG):
        for x in (u + 4, u + 5):
            for y in (v, v + 1):
                black.put((x, y))
    return [black, ash]


def blindshot():
    # Dark smoke in the eye sockets: a dark gray cloud round each socket
    # (rows 11 and 13), a pale swirl in the outer half of the socket, and a
    # thin wisp that rises to row 10. The smoke is gray and dull, so it does
    # not look like the Eagle Eye ring or the Soulfire flames.
    cloud = Mark("#4E4A58", alpha=220)
    swirl = Mark("#A4A0B0")
    murk = Mark("#2E2A36")
    wisp = Mark("#6E6A7A", alpha=170)
    for outer, inner in ((9, 10), (14, 13)):
        swirl.put((outer, 12))
        murk.put((inner, 12))
        for x in (outer, inner):
            cloud.put((x, 11)).put((x, 13), 200)
        wisp.put((inner, 10))
    return [cloud, swirl, murk, wisp]


SOUL = ("#3CE0F0", "#C8FAFF", "#1E78B4")
# The pixels of the soul flames on the face, and their colors: a bright
# core in each socket, a flame that rises from the inner side of the socket,
# and a dark blue tip.
SOUL_PIXELS = (((9, 12), 0), ((10, 12), 1), ((10, 11), 0), ((10, 10), 2),
               ((14, 12), 0), ((13, 12), 1), ((13, 11), 0), ((13, 10), 2))


def soulfire():
    # The flames are on the texture, so they show in the day. The gene model
    # soulfire_flames makes them glow.
    marks = [Mark(color) for color in SOUL]
    for p, color in SOUL_PIXELS:
        marks[color].put(p)
    return marks


def glow_texture(colors):
    # One square of each color, at uv (4 * n, 0), as a face 1x1x0 and, at uv
    # (4 * n, 4), as a side 0x1x1.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    for n, color in enumerate(colors):
        paint_box(im, 4 * n, 0, 1, 1, 0, lambda face, x, y, c=color: c)
        paint_box(im, 4 * n, 4, 0, 1, 1, lambda face, x, y, c=color: c)
    return im


def soulfire_model():
    # A square that glows on each flame pixel, on the front of the head (z
    # -4), just in front of the face. Face pixel (x, y) is at x - 12, y - 16.
    parts = [{"bone": "head", "uv": [4 * color, 0], "from": [x - 12, y - 16, -4.05], "size": [1, 1, 0],
              "glow": True} for (x, y), color in SOUL_PIXELS]
    save_model("soulfire_flames", glow_texture(SOUL), parts)


HEX = ("#B060F0", "#E0B8FF")
# The runes of Hexmark. On the back of the head: an arrow rune (x 25 to 27,
# y 10 to 14) with a bright core where its arms meet, and a hook rune (x 28
# and 29, y 12 to 14). On the outer face of each upper arm: a step rune,
# rows 1 to 4. The runes keep clear of the Hollow Bones holes.
HEX_SKULL = ((26, 10), (25, 11), (26, 11), (27, 11), (26, 12), (26, 13), (26, 14),
             (29, 12), (28, 13), (29, 14))
HEX_CORE = (26, 11)
HEX_ARM = ((1, 1), (1, 2), (0, 3), (0, 4))


def hexmark():
    # Violet runes that glow, on the back of the skull and on the upper
    # arms. They are on the texture, so they show in the day, and the gene
    # model hexmark_runes makes them glow. They are bright violet lines, not
    # dark cuts as the Holy Ward runes are, and they keep off the face.
    rune = Mark(HEX[0])
    core = Mark(HEX[1])
    for p in HEX_SKULL:
        (core if p == HEX_CORE else rune).put(p)
    for col, row in HEX_ARM:
        rune.put(arm(OUTER, col, row))
    return [rune, core]


def hexmark_model():
    # A square that glows on each rune pixel. The back of the head is at z
    # 4. Seen from the back, the texture runs from x 4 to x -4, so back face
    # pixel (x, y) is at 27 - x, y - 16. The outer face of the right arm is
    # at x -1, and of the left arm at x 1. Arm row r is at y r - 2, and
    # column c of the outer face is at z -c.
    parts = []
    for x, y in HEX_SKULL:
        color = 1 if (x, y) == HEX_CORE else 0
        parts.append({"bone": "head", "uv": [4 * color, 0], "from": [27 - x, y - 16, 4.05],
                      "size": [1, 1, 0], "glow": True})
    for col, row in HEX_ARM:
        parts.append({"bone": "right_arm", "uv": [0, 4], "from": [-1.05, row - 2, -col],
                      "size": [0, 1, 1], "glow": True})
        parts.append({"bone": "left_arm", "uv": [0, 4], "from": [1.05, row - 2, -col],
                      "size": [0, 1, 1], "glow": True})
    save_model("hexmark_runes", glow_texture(HEX), parts)


def bleached_bone():
    # Bleached bone: the skull and the ribs are bleached a lighter color by
    # the sun, with the noise of the bone, and a few pale, dry specks. They
    # go under the marks of other genes (order -1).
    pale = Mark("#F6F4EE", alpha=170, order=-1, regions=["face", "scalp", "ribs"], materials=["bone"], size=16)
    speck = Mark("#FFFDF6", alpha=200, order=-1, regions=["face", "scalp", "ribs"], materials=["bone"], size=16)
    for y in range(16):
        for x in range(16):
            n = noise100(x, y, 161)
            pale.put((x, y), 215 + n * 40 // 100)
            if n > 90:
                speck.put((x, y))
    return [pale, speck]


def rime_bones():
    # A rime of frost on the arms and the legs: white rime in uneven patches,
    # with pale blue gray edges, thicker on the low part of each limb. It
    # goes under the marks of other genes (order -1).
    limbs = ["arms", "hands", "legs", "lower_legs", "feet"]
    rime = Mark("#EEF4F6", order=-1, regions=limbs, materials=["bone"])
    edge = Mark("#A8C0CC", alpha=170, order=-1, regions=limbs, materials=["bone"])
    for at in (arm, leg):
        for face in SIDES:
            for col in (0, 1):
                for row in range(12):
                    x, y = at(face, col, row)
                    n = noise100(x, y, 162)
                    if n < 18 + 3 * row:
                        rime.put((x, y), 225 + noise100(x, y, 163) * 30 // 100)
                    elif n < 26 + 3 * row:
                        edge.put((x, y))
    return [rime, edge]


GENES = {
    "houndshot": houndshot,
    "eagle_eye": eagle_eye,
    "deadeye": deadeye,
    "longdraw": longdraw,
    "quickdraw": quickdraw,
    "shieldbreaker": shieldbreaker,
    "high_ground": high_ground,
    "skitter": skitter,
    "backpedal": backpedal,
    "bonedash": bonedash,
    "hollow_bones": hollow_bones,
    "lightfoot": lightfoot,
    "fleetbone": fleetbone,
    "thickbone": thickbone,
    "calcified": calcified,
    "marrowmend": marrowmend,
    "reassemble": reassemble,
    "bonewall": bonewall,
    "holy_ward": holy_ward,
    "barrage": barrage,
    "bugler": bugler,
    "phalanx": phalanx,
    "muster": muster,
    "warcry": warcry,
    "spider_rider": spider_rider,
    "venomtip": venomtip,
    "frostnock": frostnock,
    "witherhex": witherhex,
    "blindshot": blindshot,
    "soulfire": soulfire,
    "hexmark": hexmark,
    "bleached_bone": bleached_bone,
    "rime_bones": rime_bones,
}

MODELS = {
    "longdraw": "originofspawns:longdraw_bracer",
    "quickdraw": "originofspawns:quickdraw_arrows",
    "backpedal": "originofspawns:backpedal_spine",
    "fleetbone": "originofspawns:fleetbone_trail",
    "high_ground": "originofspawns:high_ground_hat",
    "thickbone": "originofspawns:thickbone_bones",
    "reassemble": "originofspawns:reassemble_wire",
    "bonewall": "originofspawns:bonewall_ribs",
    "barrage": "originofspawns:barrage_quiver",
    "bugler": "originofspawns:bugler_horn",
    "phalanx": "originofspawns:phalanx_straps",
    "spider_rider": "originofspawns:spider_rider_silk",
    "soulfire": "originofspawns:soulfire_flames",
    "hexmark": "originofspawns:hexmark_runes",
}


def main():
    os.makedirs(MARK_DIR, exist_ok=True)
    longdraw_model()
    high_ground_model()
    quickdraw_model()
    backpedal_model()
    fleetbone_model()
    thickbone_model()
    reassemble_model()
    bonewall_model()
    barrage_model()
    bugler_model()
    phalanx_model()
    spider_rider_model()
    soulfire_model()
    hexmark_model()
    for gene, make in GENES.items():
        marks = make()
        write(gene, marks, MODELS, REGION_MAP)
        marked = [m for m in marks if not isinstance(m, dict) and m.order >= 0]
        print(gene, sum(len(m.pixels) for m in marked), "mark pixels")
    owners = {}
    for gene in GENES:
        with open(os.path.join(VISUAL_DIR, gene + ".json")) as fh:
            for p in touched(json.load(fh)):
                owners.setdefault(p, set()).add(gene)
    shared = {}
    for p, genes in owners.items():
        if len(genes) > 1:
            key = " and ".join(sorted(genes))
            shared[key] = shared.get(key, 0) + 1
    print("pixels that two or more skeleton genes share:", sum(shared.values()))
    for key, count in sorted(shared.items()):
        print(" ", key + ":", count)


if __name__ == "__main__":
    main()
