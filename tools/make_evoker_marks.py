"""Make the gene visuals of the evoker, from design/species/evoker.md.

Usage: python3 tools/make_evoker_marks.py (from the root of the repository)

The evoker texture is 64x64, with the illager layout, and it uses the illager
region map. make_pillager_marks.py gives the faces of the parts, and
make_vindicator_marks.py gives the pixels of the arms, which the evoker also
crosses. On the evoker:
- The robe (the coat) covers the body and reaches to the ankles: rows 0 to 19
  of its sides are drawn, with a V neck at the top of the front and a gold
  trim down the middle of the front. So the marks on the body go on the robe.
- Only rows 8 to 11 of the legs show under the robe: the boots.
- When it does not cast, it crosses its arms, and its hands stay in the
  sleeves. When it casts, it raises its arms, and its hands show.
The gene models use the bones head, body, right_arm, left_arm, right_leg, and
left_leg. A model on an arm shows only while the arms are apart.

Pixel plan for the Fangcallers.
- Fang Line has a row of teeth on the robe: a dark red gum line round the
  lower robe, with pale teeth that hang from it.
- Fang Ring has rings of teeth on the sleeves: two rings of pale teeth round
  each sleeve.
- Barbed Fangs has barbed bone studs on the backs of the hands: pale points
  on hand row 10 with dark tips on row 11.
- Swift Cast has bright, glowing eyes: the gene model swift_cast_eyes, two
  white plates with full light on the eyes.
- Golem Jaws: the iron jaw of a golem on the belt at the right hip, the gene
  model golem_jaws_jaw.
- Upheaval has cracked earth on the boots: brown earth with dark cracks and
  gray stones.

Pixel plan for the Conjurers.
- Vex Swarm: two pale vex wings on the back, the gene model vex_swarm_wings.
- Iron Vexes has iron bands on the sleeves: three bands of iron with a pale
  upper edge.
- Long Bond has a pale thread at each wrist: a pale thread round each wrist,
  with a loose end, and two threads where the crossed forearms meet.
- Sharp Vexes: a small vex skull on the top of the head, the gene model
  sharp_vexes_skull.
- Vengeful Vexes has a cage of bone on the chest: pale ribs across the front
  of the robe, with a breastbone down the middle.
- Venom Vexes has green runes on the sleeves: small green signs on each face
  of the sleeves.

Pixel plan for the Cursers.
- Wither Hex has black runes on the face: small black signs on the brow and
  on the cheeks, with gray edges.
- Blind Hex: a dark cloth over the right eye, tied round the head, the gene
  model blind_hex_cloth.
- Weak Hex has gray, withered hands: pale, dry hands with dark wrinkles.
- Hunger Hex has a belt of dry bones: a dark belt round the robe, with pale
  bones that hang from it.
- Drain Hex has red runes on the robe: small red signs on the lower robe.
- Float Hex has feathers on the sleeves: white feathers with gray quills
  along the sleeves.

Pixel plan for the Lifebinders.
- Totem Bearer: a gold totem of undying on a cord on the front of the robe,
  the gene model totem_bearer_totem, under the crossed arms.
- Soul Mend has green, glowing eyes: the gene model soul_mend_eyes, two green
  plates with full light on the eyes.
- Life Siphon has a green glow on the hands: pale green hands with bright
  points, and a green cuff on the wrist.
- Arrow Ward has gold bracers: gold on the forearms, with dark edges.
- Fire Ward has a gold sash: a gold sash from the left shoulder to the right
  hip on the front of the robe, and back up on the back.
- Blast Ward has gold greaves: gold plates on the boots, with a pale upper
  edge.

Pixel plan for the Tricksters.
- Blink has a purple glint in the eyes: purple pupils, and pale lavender eye
  whites.
- Smoke Veil has a gray smoke on the robe: wisps of gray smoke on the lower
  robe, thicker at the hem.
- Fleet has light, soft boots: the boots are pale tan, with soft folds.
- Shimmer has a shimmer on the robe: small points of pale violet and pale
  blue light all over the robe.
- Decoy: a small vex charm in the right hand, the gene model decoy_charm. It
  shows while the arms are raised.
- Mind Trick: a purple mask over the eyes, tied round the head, the gene
  model mind_trick_mask.

The new gene of the raid pressure.
- Raid Captain (Conjurers) has a gold trim on the collar of the robe: along
  the edges of the V neck on the front, and round row 0 of the sides and the
  back.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from make_gene_marks import MARK_DIR, VISUAL_DIR, Mark, follow, noise100, vanilla, write
from make_husk_marks import paint_box, save_model
from make_pillager_marks import ARM, COAT, HEAD, LEG, SIDES, STEEL, pixels
from make_stray_marks import changed_pixels
from make_vindicator_marks import CROSSED_BAR, V_NECK, hand_pixels, sleeve_pixels

REGION_MAP = "originofspawns:textures/region/illager.png"

# The rows of the robe that the evoker draws.
ROBE_ROWS = range(0, 20)

BONE = ("#E8E4D8", "#B8B0A0")
GOLD = ("#C8A03A", "#E0CC80", "#7A5E1C")


def robe_pixels(faces=SIDES):
    """Return each pixel (x, y, face, col, row) of the sides of the robe, without the V neck."""
    for x, y, face, col, row in pixels(COAT, faces):
        if row in ROBE_ROWS and not (face == "front" and (col, row) in V_NECK):
            yield x, y, face, col, row


def boot_pixels(faces=SIDES):
    """Return each pixel (x, y, face, col, row) of the boots, rows 8 to 11 of the legs, which show under the robe."""
    for x, y, face, col, row in pixels(LEG, faces):
        if row >= 8:
            yield x, y, face, col, row


def eye_plates(name, color):
    """Save a gene model of two thin plates with full light on the eyes of the face. On the head bone, the face is at
    z -4, and the eyes are on row -4 of the head, from x -3 to -1 and from x 1 to 3."""
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    paint_box(im, 0, 0, 2, 1, 1, lambda face, x, y: color)
    parts = [{"bone": "head", "uv": [0, 0], "from": [x, -4, -4.5], "size": [2, 1, 1], "inflate": -0.45, "glow": True}
             for x in (-3, 1)]
    save_model(name, im, parts)


def fang_line():
    # A row of teeth on the robe: a dark red gum line on row 13 round the
    # robe, and pale teeth that hang from it, on all of row 14 and on every
    # other pixel of row 15.
    gum = Mark("#5A1A1A")
    tooth = Mark(BONE[0])
    for x, y, face, col, row in robe_pixels():
        if row == 13:
            gum.put((x, y))
        elif row == 14 or row == 15 and col % 2 == 0:
            tooth.put((x, y))
    return [gum, tooth]


def fang_ring():
    # Rings of teeth on the sleeves: on rows 2 and 6 of the sleeves, a pale
    # ring, with teeth on every other pixel of the row under it.
    tooth = Mark(BONE[0])
    shade = Mark(BONE[1])
    for x, y, face, col, row in sleeve_pixels(0, 9):
        if row in (2, 6):
            tooth.put((x, y))
        elif row in (3, 7) and col % 2 == 0:
            shade.put((x, y))
    return [tooth, shade]


def barbed_fangs():
    # Barbed bone studs on the backs of the hands: small pale bone points in
    # a row on hand row 10, each with a dark tip under it on row 11. They
    # are on the texture, and they are not claws.
    stud = Mark(BONE[1])
    tip = Mark("#4A3A30")
    for x, y, face, col, row in hand_pixels():
        if face in ("front", "right", "left") and col % 2 == 0:
            (stud if row == 10 else tip).put((x, y), 235 if row == 10 else 225)
    return [stud, tip]


def swift_cast():
    # Bright, glowing eyes: the eye pixels are bright white, and the gene
    # model swift_cast_eyes puts plates with full light on them.
    bright = Mark("#E2F2F2")
    bright.put([(9, 14), (10, 14), (13, 14), (14, 14)])
    return [bright]


def swift_cast_model():
    eye_plates("swift_cast_eyes", "#E8FFFF")


def golem_jaws():
    # The jaw is the gene model golem_jaws_jaw.
    return []


def golem_jaws_model():
    # An iron jaw on the belt: the pale iron jaw of an iron golem, with a row
    # of dark teeth and a green vine, that hangs at the right hip of the
    # robe. On the body bone, the right side of the robe is at x -4.5.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def jaw(face, x, y):
        if face in ("right", "front", "left", "back") and y == 0:
            return "#3A3A3A" if x % 2 else "#C8C8C0"
        if face == "right" and (x, y) in ((1, 1), (2, 2)):
            return "#4A8A3A"
        return "#C8C8C0" if face in ("top", "right", "front") else "#9A9A94"

    # The jaw: 2x3x4 at uv (0, 0).
    paint_box(im, 0, 0, 2, 3, 4, jaw)
    parts = [{"bone": "body", "uv": [0, 0], "from": [-6.5, 7, -2], "size": [2, 3, 4]}]
    save_model("golem_jaws_jaw", im, parts)


def upheaval():
    # Cracked earth on the boots: the boots are brown earth, with dark cracks
    # and gray stones.
    earth = Mark("#6A4A2A")
    crack = Mark("#2A1A10")
    stone = Mark("#8A8A84")
    for x, y, face, col, row in boot_pixels():
        n = noise100(x, y, 1301)
        (crack if (col + row) % 4 == 0 else stone if n < 15 else earth).put((x, y))
    for x, y, face, col, row in pixels(LEG, ("bottom",)):
        earth.put((x, y))
    return [earth, crack, stone]


def vex_swarm():
    # The wings are the gene model vex_swarm_wings.
    return []


def vex_swarm_model():
    # Vex wings on the back: two pale, thin wings, as the wings of a vex, that
    # spread out from the top of the back, each with dark veins. On the body
    # bone, the back of the robe is at z 3.5.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def wing(face, x, y):
        if face in ("front", "back"):
            if y == 0 or (x + y) % 3 == 0:
                return "#8A9AB0"
            return "#D8E4F0"
        return "#B8C4D4"

    # A wing: 5x6x1 at uv (0, 0).
    paint_box(im, 0, 0, 5, 6, 1, wing)
    parts = [
        {"bone": "body", "uv": [0, 0], "from": [-5.5, 0.5, 3.6], "size": [5, 6, 1], "pivot": [-0.5, 1, 4],
         "rotation": [0, 30, -15]},
        {"bone": "body", "uv": [0, 0], "from": [0.5, 0.5, 3.6], "size": [5, 6, 1], "mirror": True,
         "pivot": [0.5, 1, 4], "rotation": [0, -30, 15]},
    ]
    save_model("vex_swarm_wings", im, parts)


def iron_vexes():
    # Iron bands on the sleeves: three bands of iron round each sleeve, on
    # rows 1, 4, and 7, with a pale upper row on rows 0, 3, and 6.
    iron = Mark(STEEL[1])
    bright = Mark(STEEL[0])
    for x, y, face, col, row in sleeve_pixels(0, 9):
        if row in (1, 4, 7):
            iron.put((x, y))
        elif row in (0, 3, 6):
            bright.put((x, y))
    return [iron, bright]


def long_bond():
    # A pale thread at each wrist: a pale thread round the wrist (row 9 of
    # the arms), with a loose end that hangs onto the hand, and two threads
    # across the front of the crossed forearms, where the wrists are.
    thread = Mark("#D4D4DA")
    for x, y, face, col, row in pixels(ARM, SIDES):
        if row == 9 or row == 10 and face == "front" and col == 1:
            thread.put((x, y))
    x0, y0 = CROSSED_BAR["front"][:2]
    thread.put([(x0 + c, y0 + r) for c in (2, 5) for r in range(4)])
    return [thread]


def sharp_vexes():
    # The skull is the gene model sharp_vexes_skull.
    return []


def sharp_vexes_model():
    # A vex skull on the hood: a small, pale skull of a vex on the top of the
    # head, with dark eye holes on its front and two short horns. On the head
    # bone, the top of the head is at y -10.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def skull(face, x, y):
        if face == "front" and y == 1 and x in (0, 2):
            return "#201818"
        return BONE[0] if face in ("top", "front", "left") else BONE[1]

    # The skull: 3x3x3 at uv (0, 0). A horn: 1x2x1 at uv (16, 0).
    paint_box(im, 0, 0, 3, 3, 3, skull)
    paint_box(im, 16, 0, 1, 2, 1, lambda face, x, y: BONE[1])
    parts = [
        {"bone": "head", "uv": [0, 0], "from": [-1.5, -12.8, -2.5], "size": [3, 3, 3]},
        {"bone": "head", "uv": [16, 0], "from": [-2, -14, -1.5], "size": [1, 2, 1], "pivot": [-1.5, -12.5, -1],
         "rotation": [0, 0, -25]},
        {"bone": "head", "uv": [16, 0], "from": [1, -14, -1.5], "size": [1, 2, 1], "pivot": [1.5, -12.5, -1],
         "rotation": [0, 0, 25]},
    ]
    save_model("sharp_vexes_skull", im, parts)


def vengeful_vexes():
    # A cage of bone on the chest: on the front of the robe, pale ribs across
    # rows 3, 5, 7, and 9, and a breastbone down the middle (columns 3 and 4)
    # from row 3 to row 9. The sides of the robe show the ends of the ribs.
    rib = Mark(BONE[0])
    shade = Mark(BONE[1])
    for x, y, face, col, row in robe_pixels(("front", "right", "left")):
        if face == "front":
            if row in (3, 5, 7, 9) and 1 <= col <= 6:
                rib.put((x, y))
            elif 3 <= row <= 9 and col in (3, 4):
                shade.put((x, y))
        elif row in (3, 5, 7, 9) and col in ((0, 1) if face == "left" else (4, 5)):
            shade.put((x, y))
    return [rib, shade]


def venom_vexes():
    # Green runes on the sleeves: on each face of the sleeves, two small
    # green signs, each an L of 3 pixels, on rows 2 and 3 and on rows 6 and 7.
    rune = Mark("#5AAE40")
    for x, y, face, col, row in sleeve_pixels(0, 9):
        if (row, col) in ((2, 1), (3, 1), (3, 2), (6, 2), (7, 2), (7, 1)):
            rune.put((x, y))
    return [rune]

def wither_hex():
    # Black runes on the face: a small black sign on the brow, and a short
    # black sign on each cheek, with gray edges. They keep off the eyes, and
    # no sign is a long line, so that none looks like a tear.
    rune = Mark("#222024")
    edge = Mark("#4A4A4A")
    rune.put([(10, 9), (11, 10), (12, 10), (13, 9), (8, 15), (9, 16), (15, 15), (14, 16)])
    edge.put([(11, 9), (12, 9), (8, 16), (15, 16)])
    return [rune, edge]


def blind_hex():
    # The cloth is the gene model blind_hex_cloth.
    return []


def blind_hex_model():
    # A cloth over one eye: a pad of dark cloth over the right eye, and a band
    # of the same cloth that goes round the head at a slant. The band is 1
    # pixel wider than the head, so that its slanted sides do not cut into the
    # head. It has no top and no bottom. On the head bone, the face is at z -4, and the right
    # eye is from x -3 to -1 on row -4.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def cloth(face, x, y):
        n = noise100(x, y, 3521)
        return "#2E282C" if n < 30 else "#4A4448" if n < 80 else "#625A60"

    def band(face, x, y):
        return None if face in ("top", "bottom") else cloth(face, x, y)

    # The pad: 3x2x1 at uv (0, 0). The band: 9x1x8 at uv (0, 8).
    paint_box(im, 0, 0, 3, 2, 1, cloth)
    paint_box(im, 0, 8, 9, 1, 8, band)
    parts = [
        {"bone": "head", "uv": [0, 0], "from": [-3.5, -4.5, -4.7], "size": [3, 2, 1]},
        {"bone": "head", "uv": [0, 8], "from": [-4.5, -5.5, -4], "size": [9, 1, 8], "inflate": 0.3,
         "pivot": [0, -5, 0], "rotation": [0, 0, -20]},
    ]
    save_model("blind_hex_cloth", im, parts)


def weak_hex():
    # Gray, withered hands: the hands are pale and dry, with dark wrinkles
    # on a slant.
    dry = Mark("#B8B4A0")
    wrinkle = Mark("#6A6A60")
    for x, y, face, col, row in hand_pixels():
        (wrinkle if (row + col) % 3 == 0 else dry).put((x, y))
    return [dry, wrinkle]


def hunger_hex():
    # A belt of dry bones: a dark belt on row 9 round the robe, and pale bones
    # that hang from it on rows 10 and 11.
    belt = Mark("#3A2A1A")
    bone = Mark(BONE[0])
    for x, y, face, col, row in robe_pixels():
        if row == 9:
            belt.put((x, y))
        elif row == 10 and col % 2 == 0 or row == 11 and col % 4 == 0:
            bone.put((x, y))
    return [belt, bone]


def drain_hex():
    # Red runes on the robe: small red signs of 3 pixels on the lower robe,
    # on each face.
    rune = Mark("#9A2A2A")
    spots = {"front": ((1, 12), (5, 15), (1, 17)), "back": ((1, 11), (5, 13), (2, 16)), "right": ((2, 12), (1, 16)),
             "left": ((2, 13), (3, 17))}
    for face, places in spots.items():
        x0, y0 = COAT[face][:2]
        for c, r in places:
            rune.put([(x0 + c, y0 + r), (x0 + c, y0 + r + 1), (x0 + c + 1, y0 + r + 1)])
    return [rune]


def float_hex():
    # Feathers on the sleeves: on each face of the sleeves, a feather with a
    # gray quill down column 1 from row 1 to row 8, and white vanes on each
    # side of it on every other row.
    quill = Mark("#9A9A9A")
    vane = Mark("#DCDCD8")
    for x, y, face, col, row in sleeve_pixels(1, 8):
        if col == 1:
            quill.put((x, y))
        elif col in (0, 2) and row % 2 == 0:
            vane.put((x, y))
    return [quill, vane]


def totem_bearer():
    # The cord of the totem of the gene model totem_bearer_totem: a gold cord
    # down the front of the robe from the neck to the totem, on columns 2 and
    # 5, from row 1 to row 9.
    cord = Mark(GOLD[0])
    x0, y0 = COAT["front"][:2]
    cord.put([(x0 + c, y0 + r) for c in (2, 5) for r in range(1, 10)])
    return [cord]


def totem_bearer_model():
    # A gold totem on the chest: a small totem of undying of gold, with green
    # eyes and a dark mouth, that hangs on its cord on the front of the robe.
    # It hangs under the crossed arms, so that the arms and the nose do not
    # hide it. On the body bone, the front of the robe is at z -3.5.
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))

    def totem(face, x, y):
        if face == "front":
            if y == 1 and x in (0, 2):
                return "#40C060"
            if y == 2 and x == 1:
                return GOLD[2]
            return GOLD[1] if y == 0 else GOLD[0]
        return GOLD[2] if face in ("bottom", "back") else GOLD[0]

    # The totem: 3x4x1 at uv (0, 0).
    paint_box(im, 0, 0, 3, 4, 1, totem)
    parts = [{"bone": "body", "uv": [0, 0], "from": [-1.5, 9.5, -4.6], "size": [3, 4, 1]}]
    save_model("totem_bearer_totem", im, parts)


def soul_mend():
    # Green, glowing eyes: the eye pixels are bright green, and the gene model
    # soul_mend_eyes puts green plates with full light on them.
    green = Mark("#68D48A")
    green.put([(9, 14), (10, 14), (13, 14), (14, 14)])
    return [green]


def soul_mend_model():
    eye_plates("soul_mend_eyes", "#60FF90")


def life_siphon():
    # A green glow on the hands: the hands are pale green, with bright points,
    # and a green cuff on the wrist (row 9 of the arms).
    glow = Mark("#62C482")
    bright = Mark("#B8E2C4")
    for x, y, face, col, row in hand_pixels():
        (bright if (row + col) % 3 == 0 else glow).put((x, y))
    for x, y, face, col, row in pixels(ARM, SIDES):
        if row == 9:
            glow.put((x, y))
    return [glow, bright]


def arrow_ward():
    # Gold bracers: the forearms (rows 5 to 8, and the crossed forearms) are
    # gold, with dark edges on rows 5 and 8.
    gold = Mark(GOLD[0])
    edge = Mark(GOLD[2])
    for x, y, face, col, row in sleeve_pixels(5, 9):
        if row <= 8:
            (edge if row in (5, 8) else gold).put((x, y))
    return [gold, edge]


def fire_ward():
    # A gold sash: a gold sash, 2 pixels wide, from the left shoulder to the
    # right hip on the front of the robe, and from the right shoulder to the
    # left hip on the back, with a pale upper edge.
    gold = Mark(GOLD[0])
    pale = Mark(GOLD[1])
    for face, flip in (("front", False), ("back", True)):
        x0, y0, w, h = COAT[face]
        for row in range(3, 12):
            c = 7 - ((row - 3) * 7) // 8
            if flip:
                c = 7 - c
            pale.put((x0 + c, y0 + row))
            other = c - 1 if not flip else c + 1
            if 0 <= other < w:
                gold.put((x0 + other, y0 + row))
    return [gold, pale]


def blast_ward():
    # Gold greaves: gold plates on the front and the sides of the boots (rows
    # 8 to 10 of the legs), with a pale upper edge.
    gold = Mark(GOLD[0])
    pale = Mark(GOLD[1])
    for x, y, face, col, row in boot_pixels(("right", "front", "left")):
        if row <= 10:
            (pale if row == 8 else gold).put((x, y))
    return [gold, pale]


PURPLE = ("#6E3A8E", "#4E2A66", "#A262C8")


def blink():
    # A purple glint in the eyes: the pupils are bright purple, and the eye
    # whites are pale lavender.
    pupil = Mark(PURPLE[2])
    white = Mark("#E8D0FF")
    pupil.put([(10, 14), (13, 14)])
    white.put([(9, 14), (14, 14)])
    return [pupil, white]


def smoke_veil():
    # A gray smoke on the robe: wisps of gray smoke on the lower robe (rows 11
    # to 19), thicker toward the hem.
    smoke = Mark("#6A6A6A")
    pale = Mark("#9A9A9A")
    for x, y, face, col, row in robe_pixels():
        if row >= 11:
            n = noise100(x // 2 + row % 2, y, 1401)
            thick = (row - 10) * 5
            if n < thick // 2:
                pale.put((x, y))
            elif n < thick:
                smoke.put((x, y))
    return [smoke, pale]


def fleet():
    # Light, soft boots: the boots are pale tan, with soft folds on rows 9 and
    # 11.
    tan = Mark("#C8B898")
    fold = Mark("#9A8A6A")
    for x, y, face, col, row in boot_pixels():
        (fold if row in (9, 11) and col % 2 == 0 else tan).put((x, y))
    for x, y, face, col, row in pixels(LEG, ("bottom",)):
        fold.put((x, y))
    return [tan, fold]


def shimmer():
    # A shimmer on the robe: small points of pale violet and pale blue light
    # all over the robe.
    violet = Mark("#E0D0FF")
    blue = Mark("#A0C0FF")
    for x, y, face, col, row in robe_pixels():
        n = noise100(x, y, 1403)
        if n < 6:
            violet.put((x, y))
        elif n < 11:
            blue.put((x, y))
    return [violet, blue]


def decoy():
    # The charm is the gene model decoy_charm.
    return []


def decoy_model():
    # A vex charm: a charm in the shape of a vex, pale gray blue with dark
    # eyes, in a gold frame, with two small pale wings, on a short dark cord
    # from the right hand. The gold frame and the dark cord give it value
    # against the pale hand and the dark sky. It shows while the arms are
    # raised. On the right arm bone, the hand ends at y 10, and the arm is
    # from x -3 to 1.
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))

    def charm(face, x, y):
        if face != "front" and face != "back":
            return "#8A6420"
        if x in (0, 2) or y in (0, 3):
            return "#D8A838" if (x + y) % 2 else "#A87C24"
        if y == 1:
            return "#201830"
        return "#C8D4E4"

    def wing(face, x, y):
        return "#EEF2F8" if y == 0 else "#B8C4D4"

    # The cord: 1x1x1 at uv (0, 0). The charm: 3x4x1 at uv (4, 0). A wing:
    # 1x2x1 at uv (14, 0).
    paint_box(im, 0, 0, 1, 1, 1, lambda face, x, y: "#2A2018")
    paint_box(im, 4, 0, 3, 4, 1, charm)
    paint_box(im, 14, 0, 1, 2, 1, wing)
    parts = [
        {"bone": "right_arm", "uv": [0, 0], "from": [-1.5, 10, -0.5], "size": [1, 1, 1], "inflate": -0.2},
        {"bone": "right_arm", "uv": [4, 0], "from": [-2.5, 10.8, -0.5], "size": [3, 4, 1]},
        {"bone": "right_arm", "uv": [14, 0], "from": [-3.5, 11, -0.5], "size": [1, 2, 1], "inflate": -0.1},
        {"bone": "right_arm", "uv": [14, 0], "from": [0.5, 11, -0.5], "size": [1, 2, 1], "inflate": -0.1},
    ]
    save_model("decoy_charm", im, parts)


def mind_trick():
    # The mask is the gene model mind_trick_mask.
    return []


def mind_trick_model():
    # A purple mask: a mask of purple cloth over the upper face, with holes
    # for the eyes and a pale trim on its top edge, and a dark purple band
    # that ties it round the head. The band has no top and no bottom. The
    # nose sticks out under the mask. On the head bone, the face is at z -4,
    # and the eyes are on row -4, from x -3 to -1 and from x 1 to 3.
    im = Image.new("RGBA", (64, 32), (0, 0, 0, 0))

    def mask(face, x, y):
        if face == "front" and y == 1 and x in (1, 2, 5, 6):
            return None
        if face == "front" and y == 0:
            return "#D8B8F0"
        return PURPLE[0] if face == "front" else PURPLE[1]

    # The band has no front either, so that it does not cover the eye holes
    # of the mask.
    def band(face, x, y):
        return None if face in ("top", "bottom", "front") else PURPLE[1]

    # The mask: 8x3x1 at uv (0, 0). The band: 8x2x8 at uv (0, 8).
    paint_box(im, 0, 0, 8, 3, 1, mask)
    paint_box(im, 0, 8, 8, 2, 8, band)
    parts = [
        {"bone": "head", "uv": [0, 0], "from": [-4, -5, -4.7], "size": [8, 3, 1]},
        {"bone": "head", "uv": [0, 8], "from": [-4, -5, -4], "size": [8, 2, 8], "inflate": 0.3},
    ]
    save_model("mind_trick_mask", im, parts)



def raid_captain():
    # Gold trim on the collar of the robe: a gold trim runs along the edges
    # of the V neck on the front, with a bright inner edge, and round the
    # top row of the sides and the back of the robe, darker at the back.
    gold = Mark(GOLD[0])
    bright = Mark(GOLD[1])
    shade = Mark(GOLD[2])
    edge = {(0, 0), (7, 0), (1, 1), (6, 1), (2, 2), (5, 2)}
    for x, y, face, col, row in robe_pixels():
        if face == "front" and (col, row) in edge:
            (bright if row == 0 else gold).put((x, y))
        elif face != "front" and row == 0:
            (shade if face == "back" else gold).put((x, y))
    return [gold, bright, shade]


GENES = {
    "fang_line": fang_line,
    "fang_ring": fang_ring,
    "barbed_fangs": barbed_fangs,
    "swift_cast": swift_cast,
    "golem_jaws": golem_jaws,
    "upheaval": upheaval,
    "vex_swarm": vex_swarm,
    "iron_vexes": iron_vexes,
    "long_bond": long_bond,
    "sharp_vexes": sharp_vexes,
    "vengeful_vexes": vengeful_vexes,
    "venom_vexes": venom_vexes,
    "wither_hex": wither_hex,
    "blind_hex": blind_hex,
    "weak_hex": weak_hex,
    "hunger_hex": hunger_hex,
    "drain_hex": drain_hex,
    "float_hex": float_hex,
    "totem_bearer": totem_bearer,
    "soul_mend": soul_mend,
    "life_siphon": life_siphon,
    "arrow_ward": arrow_ward,
    "fire_ward": fire_ward,
    "blast_ward": blast_ward,
    "blink": blink,
    "smoke_veil": smoke_veil,
    "fleet": fleet,
    "shimmer": shimmer,
    "decoy": decoy,
    "mind_trick": mind_trick,
    "raid_captain": raid_captain,
}

MODELS = {
    "swift_cast": "originofspawns:swift_cast_eyes",
    "golem_jaws": "originofspawns:golem_jaws_jaw",
    "vex_swarm": "originofspawns:vex_swarm_wings",
    "sharp_vexes": "originofspawns:sharp_vexes_skull",
    "blind_hex": "originofspawns:blind_hex_cloth",
    "totem_bearer": "originofspawns:totem_bearer_totem",
    "soul_mend": "originofspawns:soul_mend_eyes",
    "decoy": "originofspawns:decoy_charm",
    "mind_trick": "originofspawns:mind_trick_mask",
}

MODEL_MAKERS = [swift_cast_model, golem_jaws_model, vex_swarm_model, sharp_vexes_model,
                blind_hex_model, totem_bearer_model, soul_mend_model, decoy_model, mind_trick_model]


EVOKER = vanilla("assets/minecraft/textures/entity/illager/evoker.png")

# The genes whose marks keep the noise of the robe, with the depth of the
# noise. A flat mark on the robe looks pasted on.
FOLLOW = {"arrow_ward": 0.6, "blast_ward": 0.6, "fire_ward": 0.6, "drain_hex": 0.6, "venom_vexes": 0.6,
          "life_siphon": 0.5, "mind_trick": 0.6, "totem_bearer": 0.5, "upheaval": 0.7, "fleet": 0.7,
          "weak_hex": 0.7, "smoke_veil": 0.6}


def main():
    os.makedirs(MARK_DIR, exist_ok=True)
    for make in MODEL_MAKERS:
        make()
    for gene, make in GENES.items():
        marks = make()
        if gene in FOLLOW:
            for mark in marks:
                if isinstance(mark, Mark):
                    follow(mark, EVOKER, FOLLOW[gene])
        write(gene, marks, MODELS, REGION_MAP)
    owners = {}
    for gene in GENES:
        with open(os.path.join(VISUAL_DIR, gene + ".json")) as fh:
            for p in changed_pixels(json.load(fh)):
                owners.setdefault(p, set()).add(gene)
    shared = {}
    for (where, _), genes in owners.items():
        if len(genes) > 1:
            key = where + ": " + " and ".join(sorted(genes))
            shared[key] = shared.get(key, 0) + 1
    print("pixels that two or more evoker genes share:", sum(shared.values()))
    for key, count in sorted(shared.items()):
        print(" ", key + ":", count)


if __name__ == "__main__":
    main()
