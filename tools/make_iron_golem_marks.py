"""Make the gene visuals of the iron golem, from design/species/iron_golem.md.

Usage: python3 tools/make_iron_golem_marks.py (from the root of the
repository)

The iron golem texture is 128x128, and it uses the iron golem region map.
The golem has no baby. The cracks of a hurt golem draw over the marks. The
parts, from IronGolemModel:
- the head, 8x10x8 at uv (0, 0), with the nose, 2x4x2 at uv (24, 0). The
  eyes are in rows 5 and 6 of the front, and the nose covers the middle of
  rows 7 to 9. On a side of the head, the script counts the columns from the
  back (0) to the front (7), and the rows from the top.
- the body, 18x12x11 at uv (0, 40), and the waist, 9x5x6 at uv (0, 70).
- the two arms, 4x30x6, at uv (60, 21) (right) and (60, 58) (left). Each
  arm has its own pixels. The script puts the same mark on the two arms.
- the two legs, 6x16x5, at uv (37, 0) (right) and (60, 0) (left). Each leg
  has its own pixels. The script puts the same mark on the two legs.
The head is small for its six genes, so some head marks run onto the sides
and the back of the head. Each gene keeps to its own zone, so that the marks
stack:
- The head. Village Watch has rows 0 to 2 of the front and of the sides (a
  dark, wide brow). Second Forge has rows 3 and 4 of the front and of the
  back, and the top (a bright brow). Iron Grudge has rows 5 and 6 of the
  front (the eyes) and columns 5 to 7 of rows 3 to 8 of the sides. Bell
  Call has the nose and rows 7 to 9 of the front. Hearth Bond has columns 3
  and 4 of rows 3 to 9 of the sides, row 9 of column 5, and rows 0 to 2 of
  the back. Sworn Foe
  has columns 0 to 2 of rows 3 to 9 of the sides, and rows 5 to 9 of the
  back.
- The chest (the front of the body). Village Wrath has columns 6 to 11 (a
  ridge). Column 0 is at the right of the golem. Rage Core has rows 0 to 5
  of the outer columns, Crack Seal rows 6 to 11 of columns 0 to 5, and Raid
  Mend rows 6 to 11 of columns 12 to 17. Thick Plating is a gene model: plates
  of iron on the high outer corners of the chest.
- The other faces of the body. Living Vines has the top and rows 0 to 5 of
  the sides, and Crack Seal rows 6 to 11 of the sides. Heat Shield has
  columns 5 to 12 of the back, Cold Iron columns 3, 4, 13, and 14, and
  Riveted the outer columns.
- The waist. Belly Plate has the front and the sides. Iron Mend has the back.
- The arms, from the top: Iron Sweep (rows 0 to 2 and the top). Launch Swing
  (the front and the back of rows 3 to 12) and Raid Breaker (the sides of
  rows 3 to 12). Iron Reach (the front and the back of rows 13 to 19) and
  Shield Smash (the sides of rows 13 to 19). Iron Grip (rows 20 and 21).
  Uppercut (the front of rows 22 to 27), Plate Breaker (the back of rows 22
  to 27), Scrap Feed (the sides of rows 22 to 27), and Sledge Fist (rows 28
  and 29, and the bottom).
- The legs, from the top: Fling (rows 1 to 4, wide plates on the hips), Hurl
  (rows 5 to 10), and Quake Step (rows 11 to 15 and the bottom).
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image, write_all

REGION_MAP = "originofspawns:textures/region/iron_golem.png"


def Mark(tint, **kw):
    return TextureMark(tint, size=128, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def head_front(c, r):
    return [(8 + c, 8 + r)]


def head_side(c, r):
    """A pixel of the two sides of the head. Column 0 is at the back."""
    return [(c, 8 + r), (23 - c, 8 + r)]


def head_back(c, r):
    return [(24 + c, 8 + r)]


HEAD_TOP = [(x, y) for x in range(8, 16) for y in range(0, 8)]
NOSE = [(x, y) for x in range(24, 32) for y in range(2, 6)] + [(x, y) for x in (26, 27) for y in (0, 1)]
EYES = [(9, 13), (10, 13), (9, 14), (10, 14), (13, 13), (14, 13), (13, 14), (14, 14)]
# The nose covers these pixels of the front of the head.
UNDER_NOSE = {(c, r) for c in (3, 4) for r in (7, 8, 9)}


def chest(c, r):
    """A pixel of the chest: column c from the right of the golem (0) to its
    left (17), row r from the top (0) to the bottom (11)."""
    return [(11 + c, 51 + r)]


def body_back(c, r):
    return [(40 + c, 51 + r)]


def body_side(c, r):
    """A pixel of the two sides of the body. Column 0 is at the back."""
    return [(c, 51 + r), (39 - c, 51 + r)]


BODY_TOP = [(x, y) for x in range(11, 29) for y in range(40, 51)]
WAIST_FRONT = [(x, y) for x in range(6, 15) for y in range(76, 81)]
WAIST_SIDES = [(x, y) for x in list(range(0, 6)) + list(range(15, 21)) for y in range(76, 81)]
WAIST_BACK = [(x, y) for x in range(21, 30) for y in range(76, 81)]

# The faces of an arm: the x of the first column of each face, and its width.
ARM_FACES = {"right": (60, 6), "front": (66, 4), "left": (70, 6), "back": (76, 4)}
ARM_ROW0 = (27, 64)


def arm(faces, r):
    """The pixels of row r of the faces of the two arms."""
    out = []
    for face in faces:
        x0, w = ARM_FACES[face]
        for y0 in ARM_ROW0:
            out += [(x0 + c, y0 + r) for c in range(w)]
    return out


ALL_ARM = ("right", "front", "left", "back")
ARM_SIDES = ("right", "left")
ARM_FRONT_BACK = ("front", "back")
ARM_TOPS = [(x, y) for x in range(66, 70) for y in list(range(21, 27)) + list(range(58, 64))]
ARM_BOTTOMS = [(x, y) for x in range(70, 74) for y in list(range(21, 27)) + list(range(58, 64))]


def leg_row(r):
    """Row r of all the faces of the two legs."""
    return [(37 + c, 5 + r) for c in range(22)] + [(60 + c, 5 + r) for c in range(22)]


LEG_BOTTOMS = [(x, y) for x in list(range(48, 54)) + list(range(71, 77)) for y in range(0, 5)]


def crack_paths(w, h, starts, seed):
    """Return the cells (c, r) of jagged cracks in a zone of w x h cells.

    Each crack starts at the top of a column in starts, and walks down one
    row at a time. At each row it can step one column to the left or the
    right.
    """
    cells = set()
    for s in starts:
        c = s
        for r in range(h):
            cells.add((c, r))
            n = noise100(s, r, seed)
            if n < 30 and c > 0:
                c -= 1
                cells.add((c, r))
            elif n > 70 and c < w - 1:
                c += 1
                cells.add((c, r))
    return cells



def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# The head.

def village_watch():
    # A dark, wide brow: a dark, heavy brow ridge runs over the eyes and
    # round the high part of the sides of the head.
    dark = Mark("#3A3430")
    edge = Mark("#6A625A")
    for c in range(8):
        for r in range(3):
            (edge if r == 0 else dark).put(head_front(c, r)[0])
            put(edge if r == 0 else dark, head_side(c, r))
    return [dark, edge]


def second_forge():
    # A bright brow: a band of bright, new iron with a hot orange edge runs
    # round the brow, and the top of the head shines.
    bright = Mark("#F0EEEA")
    hot = Mark("#D89050")
    shine = Mark("#E8F0F8")
    for c in range(8):
        hot.put(head_front(c, 3)[0])
        bright.put(head_front(c, 4)[0])
        hot.put(head_back(c, 3)[0])
        bright.put(head_back(c, 4)[0])
    for x, y in HEAD_TOP:
        (bright if (x + y) % 3 == 0 else shine).put((x, y))
    return [bright, hot, shine]


def iron_grudge():
    # Red eyes: the eyes glow red, and a dark red glow fills the eye
    # row and the front edge of each side of the head.
    red = Mark("#A83A2A")
    glow = Mark("#6A2A22")
    put(red, EYES)
    for c in range(8):
        for r in (5, 6):
            cell = head_front(c, r)[0]
            if cell not in EYES:
                glow.put(cell)
    for c in (5, 6, 7):
        for r in range(3, 9):
            put(red if c == 7 and r in (5, 6) else glow, head_side(c, r))
    return [red, glow]


def bell_call():
    # A bright mark on the nose: the nose is bright gold, with a pale shine,
    # and a gold ring lies round its root on the face.
    gold = Mark("#D8B850")
    shine = Mark("#F0E0A0")
    put(gold, NOSE)
    for x in (26, 27):
        shine.put((x, 2))
    for c in range(8):
        for r in (7, 8, 9):
            if (c, r) not in UNDER_NOSE:
                gold.put(head_front(c, r)[0])
    return [gold, shine]


def hearth_bond():
    # Orange marks round the eyes: warm orange marks run back from the eyes
    # over the middle of each side of the head, and a warm orange band
    # crosses the high back of the head.
    orange = Mark("#B86A3A")
    dark = Mark("#8A5A3A")
    for c in (3, 4):
        for r in range(3, 10):
            put(dark if c == 3 or r in (3, 9) else orange, head_side(c, r))
    put(orange, head_side(5, 9))
    for c in range(8):
        for r in range(3):
            (dark if r == 2 else orange).put(head_back(c, r)[0])
    return [orange, dark]


def sworn_foe():
    # A scar across the eye: a long, pale scar with a dark edge runs from
    # the eye back over each side of the head, and across the back of the
    # head.
    scar = Mark("#F4E8E0")
    dark = Mark("#4A2A20")
    torn = Mark("#8A7A70")
    for c in (0, 1, 2):
        for r in range(3, 10):
            k = r - 3 - 2 * c
            put(scar if k in (1, 2) else dark if k in (0, 3) else torn, head_side(c, r))
    for c in range(8):
        for r in range(5, 10):
            k = (r - 5) - (c % 4)
            (scar if k == 0 else dark if k in (-1, 1) else torn).put(head_back(c, r)[0])
    return [scar, dark, torn]


# The chest.

def village_wrath():
    # A forged ridge on the chest: a raised ridge of thick, dark iron runs
    # down the middle of the chest, with a bright, worn top where it catches
    # the light, and a deep shade at each side.
    ridge = Mark("#8A847C")
    top = Mark("#E0DCD6")
    shade = Mark("#5E5852")
    for c in range(6, 12):
        for r in range(12):
            x, y = chest(c, r)[0]
            if c in (6, 11):
                if noise100(x, y, 6101) < 60:
                    shade.put((x, y))
            elif c in (8, 9):
                top.put((x, y))
            else:
                ridge.put((x, y))
    return [ridge, top, shade]


def rage_core():
    # Red cracks on the chest: glowing red cracks with a dark red glow split
    # the dark, hot iron of the high outer parts of the chest.
    red = Mark("#C8502A")
    glow = Mark("#8A3A22")
    iron = Mark("#6A5852")
    cracks = crack_paths(6, 6, (4,), 5301)
    for c in range(6):
        for r in range(6):
            mark = red if (c, r) in cracks else glow if (c - 1, r) in cracks else iron
            mark.put(chest(c, r)[0])
            mark.put(chest(17 - c, r)[0])
    return [red, glow, iron]


def crack_seal():
    # Sealed cracks on the chest: cracks closed with seams of bright, new
    # iron with a dark edge cross the low part of the chest at the right of
    # the golem, and the low part of each side.
    seam = Mark("#F8F8FF")
    dark = Mark("#5A5A60")
    iron = Mark("#9A9294")
    front = crack_paths(6, 6, (2,), 5302)
    side = crack_paths(11, 6, (2, 7), 5303)
    for c in range(6):
        for r in range(6):
            (seam if (c, r) in front else dark if (c - 1, r) in front else iron).put(chest(c, 6 + r)[0])
    for c in range(11):
        for r in range(6):
            put(seam if (c, r) in side else dark if (c - 1, r) in side else iron, body_side(c, 6 + r))
    return [seam, dark, iron]


def raid_mend():
    # A green flower on the chest: a large, green flower with a gold middle
    # grows on the low part of the chest at the left of the golem, with a few
    # leaves round it.
    leaf = Mark("#5A8A2A")
    petal = Mark("#7AA838")
    middle = Mark("#E0C040")
    dark = Mark("#3A5A22")
    for c in range(12, 18):
        for r in range(6, 12):
            dx, dy = c - 14.5, r - 8.5
            d = dx * dx + dy * dy
            if d <= 0.6:
                middle.put(chest(c, r)[0])
            elif d <= 3.3:
                petal.put(chest(c, r)[0])
            elif d <= 6.5:
                x, y = chest(c, r)[0]
                n = noise100(x, y, 6103)
                if n < 45:
                    leaf.put((x, y))
                elif n < 60:
                    dark.put((x, y))
    return [leaf, petal, middle, dark]


def thick_plating():
    # Extra plates of iron on the chest: the gene model thick_plating_plates.
    # The marks are only on the model.
    return []


def thick_plating_model():
    # Extra plates of iron: two thick plates of dark iron with bright rivets
    # lie on the high outer corners of the chest, over the shoulders, each
    # turned a little out. The middle of the chest stays open for the ridge
    # of Village Wrath.
    # Each plate is 4 wide, 3 high, and 1 thick, on the bone body.
    im = model_image(32, 16)

    def plate(f, x, y):
        if f == "front":
            if (x, y) in ((0, 0), (3, 0), (0, 2), (3, 2)):
                return "#F4F4FA"
            return "#6A6A72" if x in (0, 3) or y in (0, 2) else "#8E8E96"
        return "#4A4A52"
    paint_box(im, 0, 0, 4, 3, 1, plate)
    parts = []
    for side in (-1, 1):
        x = -9.5 if side < 0 else 5.5
        parts.append({"bone": "body", "uv": [0, 0], "from": [x, -2.5, -7], "size": [4, 3, 1],
                      "pivot": [x + 2, 0, -6], "rotation": [0, 10 * side, 0]})
    save_model("thick_plating_plates", im, parts)


# The other faces of the body.

def living_vines():
    # Thick vines on the chest: thick, dark green vines with bright leaves
    # grow over the mossy shoulders and down the high part of each side.
    vine = Mark("#2A6A18")
    leaf = Mark("#6AC838")
    moss = Mark("#A8B098")
    top = crack_paths(11, 18, (2, 8), 5304)
    for x, y in BODY_TOP:
        c, r = y - 40, x - 11
        if (c, r) in top:
            vine.put((x, y))
        elif ((c - 1, r) in top or (c + 1, r) in top) and noise100(c, r, 5305) < 45:
            leaf.put((x, y))
        else:
            moss.put((x, y))
    side = crack_paths(11, 6, (3, 8), 5306)
    for c in range(11):
        for r in range(6):
            if (c, r) in side:
                put(vine, body_side(c, r))
            elif (c - 1, r) in side and noise100(c, r, 5307) < 50:
                put(leaf, body_side(c, r))
            else:
                put(moss, body_side(c, r))
    return [vine, leaf, moss]


def heat_shield():
    # Dark, scorched iron on the back: the middle of the back is dark,
    # scorched iron, darkest at the middle and brown at the edges.
    black = Mark("#3A302A")
    burnt = Mark("#6A5040")
    for c in range(5, 13):
        for r in range(12):
            if (c in (5, 12) or r in (0, 11)) and noise100(c, r, 5102) < 50:
                continue
            (black if 7 <= c <= 10 and noise100(c, r, 5101) < 70 else burnt).put(body_back(c, r)[0])
    return [black, burnt]


def cold_iron():
    # Frost on the iron: white frost with ice blue edges covers two strips
    # of the back, beside the scorched middle.
    frost = Mark("#EEF2F4")
    ice = Mark("#C4D8E2")
    for c in (3, 4, 13, 14):
        for r in range(12):
            (ice if (c + r) % 3 == 0 else frost).put(body_back(c, r)[0])
    return [frost, ice]


def riveted():
    # Rows of rivets on the back: rows of bright rivets on dark iron strips
    # run down the outer parts of the back.
    strip = Mark("#5A5A60")
    rivet = Mark("#F8F8FF")
    for c in (0, 1, 2, 15, 16, 17):
        for r in range(12):
            (rivet if c in (1, 16) and r % 2 == 0 else strip).put(body_back(c, r)[0])
    return [strip, rivet]


# The waist.

def belly_plate():
    # A thick plate on the belly: a thick plate of dark iron with bright
    # rivets at its corners covers the front and the sides of the waist.
    plate = Mark("#6A6A72")
    edge = Mark("#3A3A40")
    rivet = Mark("#F4F4FA")
    for x, y in WAIST_FRONT:
        if (x, y) in ((6, 76), (14, 76), (6, 80), (14, 80)):
            rivet.put((x, y))
        elif y in (76, 80) or x in (6, 14):
            edge.put((x, y))
        else:
            plate.put((x, y))
    for x, y in WAIST_SIDES:
        (edge if y in (76, 80) else plate).put((x, y))
    return [plate, edge, rivet]


def iron_mend():
    # Bright, new iron patches: bright patches of new iron with dark seams
    # cover the back of the waist.
    bright = Mark("#F0EEEA")
    seam = Mark("#8A8A90")
    for x, y in WAIST_BACK:
        if x in (21, 25, 29) or y == 78:
            if noise100(x, y, 6104) >= 30:
                seam.put((x, y))
        else:
            bright.put((x, y))
    return [bright, seam]


# The arms.

def iron_sweep():
    # Wide, heavy shoulders: the tops of the arms are heavy, dark iron caps
    # with a bright rim.
    dark = Mark("#4A4A52")
    rim = Mark("#E8E8F0")
    put(dark, ARM_TOPS)
    put(dark, arm(ALL_ARM, 0))
    put(dark, arm(ALL_ARM, 1))
    put(rim, arm(ALL_ARM, 2))
    return [dark, rim]


def launch_swing():
    # Pale stripes down the arms: white stripes run down the front and the
    # back of the upper arms.
    white = Mark("#FFFFFF")
    gray = Mark("#8A8A90")
    for r in range(3, 13):
        for x, y in arm(ARM_FRONT_BACK, r):
            (white if x % 4 in (1, 2) else gray).put((x, y))
    return [white, gray]


def raid_breaker():
    # Battered upper arms: the sides of the upper arms are dented and
    # scratched from many raids, with dark dents and bright scratches.
    dent = Mark("#7A746E")
    scratch = Mark("#DCD8D0")
    for r in range(3, 13):
        for x, y in arm(ARM_SIDES, r):
            n = noise100(x, y, 6102)
            if n < 30:
                dent.put((x, y))
            elif n < 45:
                scratch.put((x, y))
    return [dent, scratch]


def iron_reach():
    # Long, rusty forearms: the front and the back of the forearms are rusty
    # orange brown.
    rust = Mark("#A0521E")
    dark = Mark("#5A2A10")
    for r in range(13, 20):
        for x, y in arm(ARM_FRONT_BACK, r):
            (dark if noise100(x, y, 5201) < 30 else rust).put((x, y))
    return [rust, dark]


def shield_smash():
    # Scraped forearms: long, bright scrapes with a dark low edge run along
    # the sides of the forearms.
    bright = Mark("#FFFFFF")
    dark = Mark("#4A4A52")
    iron = Mark("#A8A0A0")
    for r in range(13, 20):
        for x, y in arm(ARM_SIDES, r):
            k = (r - 13) % 3
            gap = noise100(x, y, 5308) < 20
            (bright if k == 0 and not gap else dark if k == 1 and not gap else iron).put((x, y))
    return [bright, dark, iron]


def iron_grip():
    # Thick iron bands on the wrists: a thick band of dark iron with a
    # bright edge rings each wrist.
    dark = Mark("#3A3A40")
    rim = Mark("#E8E8F0")
    put(rim, arm(ALL_ARM, 20))
    put(dark, arm(ALL_ARM, 21))
    return [dark, rim]


def uppercut():
    # Bright iron knuckles: the fronts of the hands are bright, new iron,
    # and the bright iron wraps onto the low rows of the sides. The golem
    # is pale, so dark creases between the knuckles give the mark its
    # value. The creases run across the hand and break at uneven places.
    bright = Mark("#FFFFFF")
    shine = Mark("#C8D8E8")
    crease = Mark("#5E5A56")
    cells = [p for r in range(22, 28) for p in arm(("front",), r)]
    cells += [p for r in range(25, 28) for p in arm(ARM_SIDES, r)]
    for x, y in cells:
        (shine if noise100(x, y, 7101) < 30 else bright).put((x, y), 225 + noise100(x, y, 7102) * 30 // 100)
    for r in (23, 25):
        for x, y in arm(("front",), r):
            if noise100(x, y, 7103) < 70:
                crease.put((x, y), 200 + noise100(x, y, 7104) * 55 // 100)
    for x, y in arm(ARM_SIDES, 26):
        if noise100(x, y, 7105) < 55:
            crease.put((x, y), 200 + noise100(x, y, 7106) * 55 // 100)
    for p in crease.pixels:
        bright.pixels.pop(p, None)
        shine.pixels.pop(p, None)
    return [bright, shine, crease]


def plate_breaker():
    # Dented knuckles: dark dents cover the backs of the hands, over the
    # knuckles.
    iron = Mark("#8A8488")
    dent = Mark("#3A3438")
    for r in range(22, 28):
        for x, y in arm(("back",), r):
            (dent if (x + 2 * y) % 3 == 0 else iron).put((x, y))
    return [iron, dent]


def scrap_feed():
    # Iron filings on the hands: dark iron filings with a few bright
    # sparkles stick to the sides of the hands.
    dark = Mark("#3A3A40")
    spark = Mark("#E8E8F0")
    for r in range(22, 28):
        for x, y in arm(ARM_SIDES, r):
            (spark if noise100(x, y, 5309) < 14 else dark).put((x, y))
    return [dark, spark]


def sledge_fist():
    # Dark, heavy fists: the ends of the fists are dark, heavy iron.
    black = Mark("#3E3A3E")
    edge = Mark("#4A4A52")
    put(edge, arm(ALL_ARM, 28))
    put(black, arm(ALL_ARM, 29))
    put(black, ARM_BOTTOMS)
    return [black, edge]


# The legs.

def fling():
    # Wide plates on the hips: wide plates of dark iron with bright rivets
    # cover the high part of the legs.
    plate = Mark("#6A6A72")
    rivet = Mark("#F4F4FA")
    edge = Mark("#3A3A40")
    for r in range(1, 5):
        for x, y in leg_row(r):
            if r == 4:
                edge.put((x, y))
            elif r == 2 and x % 3 == 0:
                rivet.put((x, y))
            else:
                plate.put((x, y))
    return [plate, rivet, edge]


def hurl():
    # Dark bands on the legs: two dark bands with gray edges cross the
    # middle of the legs.
    dark = Mark("#4A4A50")
    gray = Mark("#6A6A72")
    for r, mark in zip(range(5, 11), (gray, dark, gray, gray, dark, gray)):
        put(mark, leg_row(r))
    return [dark, gray]


def quake_step():
    # Cracked feet: deep, dark cracks with pale dust in them run up the feet
    # from the ground.
    iron = Mark("#8A8076")
    crack = Mark("#3E3630")
    dust = Mark("#D8C8B0")
    cracks = crack_paths(44, 5, tuple(range(1, 44, 4)), 5310)
    for r in range(11, 16):
        for c, (x, y) in enumerate(leg_row(r)):
            k = (c, 15 - r)
            if k in cracks:
                crack.put((x, y))
            elif (c - 1, 15 - r) in cracks and r >= 14:
                dust.put((x, y))
            else:
                iron.put((x, y))
    put(crack, LEG_BOTTOMS)
    return [iron, crack, dust]


GENES = {
    "sledge_fist": sledge_fist, "plate_breaker": plate_breaker, "shield_smash": shield_smash,
    "rage_core": rage_core, "iron_sweep": iron_sweep, "uppercut": uppercut,
    "launch_swing": launch_swing, "iron_reach": iron_reach, "fling": fling, "hurl": hurl,
    "quake_step": quake_step, "iron_grip": iron_grip,
    "thick_plating": thick_plating, "riveted": riveted, "belly_plate": belly_plate, "crack_seal": crack_seal,
    "heat_shield": heat_shield, "living_vines": living_vines,
    "iron_mend": iron_mend, "second_forge": second_forge, "scrap_feed": scrap_feed, "cold_iron": cold_iron,
    "raid_mend": raid_mend, "hearth_bond": hearth_bond,
    "village_watch": village_watch, "village_wrath": village_wrath, "bell_call": bell_call,
    "sworn_foe": sworn_foe, "iron_grudge": iron_grudge, "raid_breaker": raid_breaker,
}

MODEL_GENES = {
    "thick_plating": (thick_plating_model, "thick_plating_plates"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="iron golem genes",
              texture="assets/minecraft/textures/entity/iron_golem/iron_golem.png")
