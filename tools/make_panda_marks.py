"""Make the gene visuals of the panda, from design/species/panda.md.

Usage: python3 tools/make_panda_marks.py (from the root of the repository)

The panda texture is 64x64, and it uses the panda region map. The seven
personality textures (normal, aggressive, brown, lazy, playful, weak, and
worried) use the same layout, so one set of marks fits all of them. They
differ at the eyes and the mouth. The marks are for the adult. The baby has
its own model and textures. The parts, from PandaModel:
- the head, 13x10x9 at uv (0, 6). The face is its front: the black eye
  patches are in rows 1 to 7, at the two sides, and the snout covers the
  middle of rows 5 to 9. On a side of the head, the script counts the
  columns from the back (0) to the front (8), and the rows from the top.
- the nose (the snout), 7x5x2 at uv (45, 16). The ears, 5x4x1 at uv (52, 25).
- the body, 19x26x13 at uv (0, 25), turned by 90 degrees round x. The back
  face is the back, the front face the belly, the top face the chest, and
  the bottom face the rump. On a side, the script counts the columns from
  the spine (0) to the belly (12), and the rows from the front (0) to the
  back (25). The black band over the shoulders is in rows 0 to 11.
- the four legs, 6x9x6 at uv (40, 0). All four legs use the same pixels. Row
  0 of each leg is in the body.
The legs, the ears, the eye patches, and the shoulder band are black, so a
dark mark on them has a gray or a colored edge, so that it shows.

Each gene keeps to its own zone, so that the marks stack:
- The face. Grumpy Snack has rows 0 and 1 (over the eyes). Sour Mood has the
  eyes and the inside of the eye patches. Glare has the edge of the
  patches. Snack Bite has the low corners of the face, beside the snout.
- The sides of the head. Grumble Call has the high back part, under the
  ears, and the top of the head. Hold Grudge has the high front part (the
  scar runs back from the eye). Bamboo Feast has the low front part (the
  cheek).
- The nose. Sneeze Fit has the high rows of the front (the nose). Crush Grip
  has the low rows of the front, but not the mouth, and the top. Snack Bite
  has the sides.
- The ears. Play Rough has the front of the ears (pale tips). Grumble Call
  has the other faces.
- The back (the back face of the body, and the high columns of the sides).
  Bully has a stripe down the middle and column 0 of the sides, Thorny Fur
  the columns beside it and column 1. Lazy Bones has the outer columns of
  the back half and column 2 there, and Tumble Tackle the same at the front
  half. Thick Fluff is a gene model: fluffy tufts on the back.
- The sides of the body. Shield Pry has columns 3 and 4 of the front rows
  (the shoulders), and Damp Fur the same at the back rows (the flanks).
  Arrow Fluff has columns 5 to 8 of the front rows, and Bamboo Armor the
  same at the back rows. Full Belly has columns 9 to 11 of the front rows,
  and Second Helping the same at the back rows.
- The chest (the top face): Roly Poly. The belly (the front face) and column
  12 of the sides: Sore Loser. The rump: Somersault (a spiral on its high
  part, at the back end of the back) and Rolling Fur (its low part).
- The legs, from the top: Pin Down (rows 1 and 2), Bounce (3 and 4), Sucker
  Punch (5), Bear Hug (6 and 7), and Quick Paws (8 and the bottom).
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image, write_all

REGION_MAP = "originofspawns:textures/region/panda.png"


def Mark(tint, **kw):
    return TextureMark(tint, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def face(c, r):
    return [(9 + c, 15 + r)]


def head_side(c, r):
    """A pixel of the two sides of the head. Column 0 is at the back."""
    return [(c, 15 + r), (30 - c, 15 + r)]


def head_top(c, r):
    return [(9 + c, 6 + r)]


def nose_front(c, r):
    return [(47 + c, 18 + r)]


NOSE_SIDES = [(x, y) for x in (45, 46, 54, 55) for y in range(18, 23)]
NOSE_TOP = [(x, y) for x in range(47, 54) for y in (16, 17)]
EAR_FRONT = [(x, y) for x in range(53, 58) for y in range(26, 30)]
EAR_OTHER = ([(52, y) for y in range(26, 30)] + [(x, y) for x in range(58, 64) for y in range(26, 30)]
             + [(x, 25) for x in range(53, 63)])


def body_side(c, r):
    """A pixel of the two sides of the body. Column 0 is at the spine, row 0 at the front."""
    return [(c, 38 + r), (44 - c, 38 + r)]


def back(c, r):
    """A pixel of the back: column c across (0 to 18), row r from the front (0) to the back (25)."""
    return [(45 + c, 38 + r)]


def belly(c, r):
    return [(13 + c, 38 + r)]


def chest(c, r):
    return [(13 + c, 25 + r)]


def rump(c, r):
    return [(32 + c, 25 + r)]


def leg_row(r):
    return [(40 + c, 6 + r) for c in range(24)]


LEG_BOTTOM = [(52 + c, r) for c in range(6) for r in range(6)]
EYES = [(11, 19), (12, 19), (18, 19), (19, 19)]
LEFT_PATCH = {(c, r) for c in range(5) for r in range(1, 8)}
RIGHT_PATCH = {(c, r) for c in range(8, 13) for r in range(1, 8)}


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# The face and the head.

def grumpy_snack():
    # Dark frown marks over the eyes: two thick, dark brown brows slant down
    # toward the middle, over the eye patches, with a pale edge above them.
    dark = Mark("#4A3A30")
    pale = Mark("#EEE8DC")
    for c in range(13):
        low = c in (3, 4, 5, 7, 8, 9)
        (pale if not low and c not in (0, 12) else dark).put(face(c, 0))
        dark.put(face(c, 1))
    return [dark, pale]


def sour_mood():
    # Red eyes: the eyes glow red, and a dark red glow fills the inside of
    # each eye patch round the eye and the gap between the patches.
    red = Mark("#A8443C")
    glow = Mark("#4A2422")
    for c, r in EYES:
        red.put((c, r))
    cells = ([(c, r) for c in (1, 2, 3, 4, 8, 9, 10, 11) for r in (3, 4, 5)]
             + [(c, r) for c in (5, 6, 7) for r in (2, 3, 4)]
             + [(c, r) for c in (1, 2, 10, 11) for r in (6, 7)])
    for c, r in cells:
        cell = face(c, r)[0]
        if cell not in EYES:
            glow.put(cell)
    return [red, glow]


def glare():
    # Red rims round the eye patches: a dark red rim runs round the top and
    # the outer side of each eye patch, and on along the front edge of each
    # side of the head.
    red = Mark("#8A3A36")
    for c in list(range(5)) + list(range(8, 13)):
        red.put(face(c, 2))
    for r in range(3, 8):
        red.put(face(0, r))
        red.put(face(12, r))
    for r in range(1, 7):
        put(red, head_side(8, r))
    return [red]


def snack_bite():
    # Dark bite marks: dark brown bite marks cover the sides of the snout and
    # the low, back part of each side of the head.
    dark = Mark("#6A5040")
    brown = Mark("#8A6A50")
    put(dark, NOSE_SIDES)
    for c in (1, 2, 3):
        for r in range(3, 10):
            (dark if (c + r) % 3 == 0 else brown).put(head_side(c, r))
    return [dark, brown]


def grumble_call():
    # Wide, dark ears: the ears are black with a dark gray rim, and a ring of
    # black fur round their base makes them look wide.
    dark = Mark("#101010")
    rim = Mark("#5A5A5A")
    put(rim, EAR_OTHER)
    for c in (0, 1, 2, 10, 11, 12):
        for r in range(9):
            dark.put(head_top(c, r))
    for c in (1, 2, 3):
        for r in (0, 1, 2):
            put(dark, head_side(c, r))
    return [dark, rim]


def hold_grudge():
    # A scar across the eye: a long, pink scar runs from the eye patch back
    # across the high front part of each side of the head.
    scar = Mark("#E4C4C4")
    pink = Mark("#B07078")
    for c in range(4, 8):
        for r in range(6):
            (scar if r in (2, 3) or (c + r) % 4 == 0 else pink).put(head_side(c, r))
    return [scar, pink]


def bamboo_feast():
    # Green stains on the cheeks: bamboo green stains cover the low front part
    # of each side of the head and the low outer corners of the face.
    green = Mark("#7A8A4A")
    dark = Mark("#586634")
    cells = ([(c, r) for c in range(4, 8) for r in range(6, 10)]
             + [(8, r) for r in (0, 7, 8, 9)])
    for c, r in cells:
        (dark if noise100(c, r, 3301) < 35 else green).put(head_side(c, r))
    for c in (0, 12):
        for r in (8, 9):
            green.put(face(c, r))
    return [green, dark]


def sneeze_fit():
    # A pink, sore nose: the nose and the face beside it are pink and sore,
    # with a red middle.
    pink = Mark("#E0A0A6")
    red = Mark("#B05058")
    for c in range(7):
        for r in (0, 1, 2):
            (red if c in (2, 3, 4) and r == 1 else pink).put(nose_front(c, r))
    for c in (1, 2, 10, 11):
        for r in (8, 9):
            pink.put(face(c, r))
    return [pink, red]


def crush_grip():
    # A scarred snout: pale scars with pink edges cross the low rows of the
    # snout, the top of the snout, and the middle of the top of the head.
    scar = Mark("#EEE2E0")
    pink = Mark("#B08080")
    for c in range(7):
        for r in (3, 4):
            if r == 4 or c in (0, 1, 5, 6):
                (scar if r == 3 else pink).put(nose_front(c, r))
    put(scar, NOSE_TOP)
    for c in range(3, 10):
        for r in range(9):
            (scar if (c + 2 * r) % 5 == 0 else pink).put(head_top(c, r))
    return [scar, pink]


def play_rough():
    # Ears with pale tips: the tips of the ears are pale cream, fading to gray
    # toward the base.
    pale = Mark("#FFF0D8")
    gray = Mark("#8A8478")
    for x, y in EAR_FRONT:
        (pale if y <= 27 else gray).put((x, y))
    return [pale, gray]


# The back.

def bully():
    # A dark stripe down the back: a wide, black stripe with gray edges runs
    # down the middle of the back and over the top column of each side.
    dark = Mark("#0A0A0A")
    edge = Mark("#5A5A5A")
    for r in range(26):
        for c in range(7, 12):
            (edge if c in (7, 11) else dark).put(back(c, r))
        dark.put(body_side(0, r))
    return [dark, edge]


def thorny_fur():
    # Stiff, dark bristles on the back: stiff bristles, dark brown with pale
    # tips, stand on the columns beside the stripe and on column 1 of each
    # side.
    dark = Mark("#2A1A10")
    tip = Mark("#C8B8A0")
    for r in range(26):
        for c in (5, 6, 12, 13):
            (tip if r % 3 == 0 else dark).put(back(c, r))
        (tip if r % 3 == 0 else dark).put(body_side(1, r))
    return [dark, tip]


def lazy_bones():
    # A dusty, gray back: gray dust covers the outer columns of the back half
    # of the back and column 2 of each side there.
    dust = Mark("#9A9690")
    dark = Mark("#6A6660")
    for r in range(13, 26):
        for c in (0, 1, 2, 3, 4, 14, 15, 16, 17, 18):
            (dark if noise100(c, r, 3401) < 30 else dust).put(back(c, r))
        dust.put(body_side(2, r))
    return [dust, dark]


def tumble_tackle():
    # Grass stains on the back: green grass stains on the outer columns of the
    # front half of the back and column 2 of each side there.
    green = Mark("#7E8C56")
    dark = Mark("#5E6A3E")
    for r in range(13):
        for c in (0, 1, 2, 3, 4, 14, 15, 16, 17, 18):
            n = noise100(c, r, 3501)
            if n < 25:
                continue
            (dark if n < 50 else green).put(back(c, r))
        (dark if r % 2 else green).put(body_side(2, r))
    return [green, dark]


def somersault():
    # A dark spiral on the back: a black spiral with a gray edge on the high
    # part of the rump, at the back end of the back.
    dark = Mark("#0A0A0A")
    edge = Mark("#6A6A6A")
    cx, cy = 9, 9
    for c in range(3, 16):
        for r in range(6, 13):
            dx, dy = c - cx, (r - cy) * 2
            d = max(abs(dx), abs(dy))
            ring = (d + (1 if dx >= 0 else 0) + (1 if dy >= 0 else 0)) % 3
            if ring == 0:
                dark.put(rump(c, r))
            elif ring == 1:
                edge.put(rump(c, r))
    return [dark, edge]


def thick_fluff():
    # Long, fluffy tufts on the back: the gene model thick_fluff_tufts. The
    # marks are only on the model.
    return []


def thick_fluff_model():
    # Long, fluffy tufts: a ridge of tall, fluffy tufts of fur stands along
    # the back. The tufts use the mob texture, so they have the coat of each
    # personality. Their uv is on the back of the head, which does not show
    # and has no marks. The bone body turns by 90 degrees round x. Each tuft
    # turns back by -90 degrees round x at its pivot on the top of the body
    # (z 6.5 of the bone), so the box is upright, and leans back by 30
    # degrees. Each tuft is 3 wide, 1 deep, and 3 or 4 high.
    parts = []
    for n, y in enumerate((-10, -6, -2, 2, 6, 10)):
        for k, x in enumerate((-5, 2)):
            tall = 3 + (n + k) % 2
            parts.append({"bone": "body", "uv": [31, 15], "from": [x, y - tall, 6], "size": [3, tall, 1],
                          "pivot": [x + 1.5, y, 6.5], "rotation": [-60, 0, 0]})
    save_mob_model("thick_fluff_tufts", parts)


def save_mob_model(name, parts):
    """Write a gene model that uses the baked texture of the mob."""
    import json
    import os
    from make_husk_marks import MODEL_DIR
    model = {"mob_texture": True, "texture_width": 64, "texture_height": 64, "parts": parts}
    with open(os.path.join(MODEL_DIR, name + ".json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


# The sides of the body.

def shield_pry():
    # Torn fur on the shoulders: tufts of fur are torn out of the shoulders,
    # columns 3 and 4 of rows 0 to 13, and gray and pink skin shows in the
    # gaps.
    skin = Mark("#9A8A88")
    raw = Mark("#B89090")
    for c in (3, 4):
        for r in range(14):
            n = noise100(c, r, 3601)
            if n < 10:
                continue
            (raw if n < 50 else skin).put(body_side(c, r))
    return [skin, raw]


def arrow_fluff():
    # Dense fur on the sides: dense, gray tufts of fur cover the middle of the
    # front rows of each side.
    fur = Mark("#8A8A90")
    dark = Mark("#4A4A50")
    for c in range(5, 9):
        for r in range(12):
            (dark if (c + r) % 3 == 0 else fur).put(body_side(c, r))
    return [fur, dark]


def damp_fur():
    # Wet, dark fur on the flanks: columns 3 and 4 of rows 14 to 25 of each
    # side are wet, dark gray fur.
    wet = Mark("#4C545C")
    dark = Mark("#2C3238")
    for c in (3, 4):
        for r in range(14, 26):
            (dark if noise100(c, r, 3701) < 35 else wet).put(body_side(c, r))
    return [wet, dark]


def bamboo_armor():
    # Bamboo leaves in the fur: green bamboo leaves stick in the fur of the
    # middle of the back rows of each side.
    leaf = Mark("#6E8A3E")
    dark = Mark("#4A6428")
    for c in range(5, 9):
        for r in range(12, 26):
            k = (c + 2 * r) % 5
            if k == 0:
                dark.put(body_side(c, r))
            elif k in (1, 2):
                leaf.put(body_side(c, r))
    return [leaf, dark]


def full_belly():
    # A round, full belly: the low part of the front rows of each side bulges,
    # pale cream with a gray shade line.
    pale = Mark("#FFF4DC")
    shade = Mark("#B8B0A0")
    for c in (9, 10, 11):
        for r in range(12):
            (shade if c == 9 else pale).put(body_side(c, r))
    return [pale, shade]


def second_helping():
    # A pale ring on the belly: a cream ring with a gray edge on the low part
    # of the back rows of each side.
    pale = Mark("#FFF0D0")
    edge = Mark("#9A9080")
    for c in (9, 10, 11):
        for r in range(12, 26):
            (edge if r in (12, 25) or c == 9 else pale).put(body_side(c, r))
    return [pale, edge]


def roly_poly():
    # A round, pale belly: a round, pale cream patch fills the chest, with a
    # soft shade ring round it.
    pale = Mark("#FFF6E4")
    shade = Mark("#C8C0B0")
    for c in range(19):
        for r in range(13):
            d = ((c - 9) / 9.5) ** 2 + ((r - 6) / 6.5) ** 2
            if d <= 0.62:
                pale.put(chest(c, r))
            elif d <= 1.0:
                shade.put(chest(c, r))
    return [pale, shade]


def sore_loser():
    # Red scars on the belly: long, red scars cross the belly and the low
    # column of each side.
    red = Mark("#B07068")
    dark = Mark("#7A4440")
    for c in range(19):
        for r in range(26):
            if (c + r) % 6 == 0:
                red.put(belly(c, r))
            elif (c + r) % 6 == 1:
                dark.put(belly(c, r))
    for r in range(26):
        if r % 3 == 0:
            red.put(body_side(12, r))
        elif r % 3 == 1:
            dark.put(body_side(12, r))
    return [red, dark]


def rolling_fur():
    # Thick fur on the rump: long, gray tufts of fur hang down over the low
    # part of the rump, each with a pale tip and a dark gap beside it.
    tuft = Mark("#A8A4A0")
    gap = Mark("#6E6A66")
    tip = Mark("#F4F0EA")
    for c in range(19):
        k = c % 4
        if k == 3:
            for r in range(1, 6):
                gap.put(rump(c, r))
            continue
        low = 0 if k == 1 else 1
        for r in range(low, 6):
            (tip if r == low else tuft).put(rump(c, r))
    return [tuft, gap, tip]


# The legs.

def pin_down():
    # Dark bands on the front legs: a black band with gray edges crosses
    # rows 1 and 2 of the legs. The four legs use the same pixels.
    dark = Mark("#000000")
    edge = Mark("#7A7A7A")
    put(edge, leg_row(1))
    put(dark, leg_row(2))
    return [dark, edge]


def bounce():
    # Strong hind legs with pale bands: pale bands cross rows 3 and 4 of the
    # legs.
    pale = Mark("#E8E4DC")
    gray = Mark("#9A968E")
    put(pale, leg_row(3))
    put(gray, leg_row(4))
    return [pale, gray]


def sucker_punch():
    # Scarred front paws: pink scars cross row 5 of the legs.
    scar = Mark("#D8A8A6")
    dark = Mark("#946068")
    for x, y in leg_row(5):
        (scar if x % 2 else dark).put((x, y))
    return [scar, dark]


def bear_hug():
    # Dark, heavy front paws: rows 6 and 7 of the legs are heavy and black,
    # with a dark gray edge on top.
    dark = Mark("#000000")
    edge = Mark("#5A5A5E")
    put(edge, leg_row(6))
    put(dark, leg_row(7))
    return [dark, edge]


def quick_paws():
    # Pale paws: the low row of the legs and the soles are pale pink cream.
    pale = Mark("#F0D8C8")
    put(pale, leg_row(8))
    put(pale, LEG_BOTTOM)
    return [pale]


GENES = {
    "bear_hug": bear_hug, "pin_down": pin_down, "shield_pry": shield_pry, "crush_grip": crush_grip,
    "sore_loser": sore_loser, "tumble_tackle": tumble_tackle,
    "roly_poly": roly_poly, "quick_paws": quick_paws, "somersault": somersault, "bounce": bounce,
    "play_rough": play_rough, "rolling_fur": rolling_fur,
    "thick_fluff": thick_fluff, "arrow_fluff": arrow_fluff, "damp_fur": damp_fur, "lazy_bones": lazy_bones,
    "thorny_fur": thorny_fur, "bamboo_armor": bamboo_armor,
    "bamboo_feast": bamboo_feast, "second_helping": second_helping, "snack_bite": snack_bite,
    "sneeze_fit": sneeze_fit, "full_belly": full_belly, "grumpy_snack": grumpy_snack,
    "grumble_call": grumble_call, "hold_grudge": hold_grudge, "sour_mood": sour_mood, "bully": bully,
    "glare": glare, "sucker_punch": sucker_punch,
}

MODEL_GENES = {
    "thick_fluff": (thick_fluff_model, "thick_fluff_tufts"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="panda genes",
              texture="assets/minecraft/textures/entity/panda/panda.png", fur=tuple(GENES))
