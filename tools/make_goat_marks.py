"""Make the gene visuals of the goat, from design/species/goat.md.

Usage: python3 tools/make_goat_marks.py (from the root of the repository)

The goat texture is 64x64, and it uses the goat region map. The marks are for
the adult. The baby has its own model and texture. The parts, from
GoatModel:
- the head box ("nose"), 5x7x10 at uv (34, 46), turned by 55 degrees. Its top
  face is the face, from the brow (row 0) to the black nose (row 9). Each of
  its sides has an eye at column 3, row 2. The script counts the columns of a
  side from the brow (0) to the nose (9), and the rows from the edge of the
  face (0) to the jaw (6). Its front face is the end of the muzzle, and its
  back face is under the jaw.
- the horns, 2x7x2 at uv (12, 55). Row 0 is the tip. Rows 5 and 6 are the
  base.
- the ears, 3x2x1 at uv (2, 61), and the beard, a plane at uv (23, 52).
- the body: the back half, 9x11x16 at uv (1, 1), and the big, shaggy front
  half, 11x14x11 at uv (0, 28). On a side, the script counts the columns
  from the back end (0) and the rows from the top (0). The top face of each
  half is the back, and its row 0 is at the back end. The front face of the
  front half is the chest. The back face of the back half is the rump. The
  front half hides most of the back half.
- the legs: each leg has its own pixels. The front legs are 3x10x3. Their
  rows 0 to 3 are in the fleece. The hind legs are 3x6x3.
The goat is near white, so a white mark has a gray edge, so that it shows.

Each gene keeps to its own zone, so that the marks stack:
- The face (the top of the head box). Thick Skull has rows 0 and 1, Stone
  Brow row 2, Mad Charge the middle of rows 3 to 8, Dread Bleat the edges
  of rows 4 to 7, and Peak Grudge rows 8 and 9 at the edges and row 9.
- The sides of the head. Thick Skull has columns 0 and 1, and Stone Brow
  column 2. Mad Ram has the eye and the band of rows 1 to 3 in front of it.
  Dread Bleat has the rows over and under that band. Peak Grudge has the
  low row behind the eye and the front end of the side: a scar across the
  eye.
- The horns. Frost Ram has the back, and Shield Buster the sides, from the
  tip to row 4. Iron Horns has the front, from the tip to the base. Stone
  Brow has the base of the other faces.
- The ears: Echo Peak. The beard: Alarm Bleat, with the low rows of the end
  of the muzzle. Ice Beard has the face under the jaw and the high rows of
  the end of the muzzle.
- The back. Herd Bleat has a stripe down the middle of the top of the two
  halves. Snow Slide has the outer columns of the top of the front half, and
  Singed Fleece the outer columns of the top of the back half and the high
  rows of its sides. Ledge Leap has the high two rows of the sides of the
  front half. Horn Shell is a gene model: plates of horn on the back end of
  the back, at the two outer edges.
- The sides of the front half, under Ledge Leap: Crag Dodge (back columns)
  and Snow Blend (front columns) on rows 2 to 6, and Thick Fleece on rows 7
  to 13, the long fur.
- The chest: Peak Born has the high rows (the neck), and Hard Shove the
  low rows. The flanks of the back half: Ram Fury. The rump: Rock Coat.
- The front legs: Cliff Toss (rows 4 to 6, the knees) and Snow Step (rows 7
  and 8). The hind legs: Stiff Legs (rows 0, 1, and 4), Peak Jump (rows 2
  and 3), and Long Charge (a stripe down the middle column of each face).
  The hooves of all four legs: Soft Hooves.
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image, write_all

REGION_MAP = "originofspawns:textures/region/goat.png"


def Mark(tint, **kw):
    return TextureMark(tint, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def face(c, r):
    """A pixel of the face: column c (0 to 4) of row r (0 at the brow, 9 at the nose)."""
    return [(44 + c, 46 + r)]


def head_side(c, r):
    """A pixel of the two sides of the head: column c from the brow, row r from the face."""
    return [(34 + c, 56 + r), (58 - c, 56 + r)]


def muzzle(c, r):
    """A pixel of the end of the muzzle (5x7)."""
    return [(44 + c, 56 + r)]


def jaw(c, r):
    """A pixel of the face under the jaw (5x7)."""
    return [(59 + c, 56 + r)]


HORN_FACES = {"right": 12, "front": 14, "left": 16, "back": 18}


def horn(faces, rows):
    return [(HORN_FACES[f] + c, 57 + r) for f in faces for c in range(2) for r in rows]


def front_side(c, r):
    """A pixel of the two sides of the front half: column c from the back end, row r from the top."""
    return [(c, 39 + r), (32 - c, 39 + r)]


def back_side(c, r):
    """A pixel of the two sides of the back half."""
    return [(1 + c, 17 + r), (41 - c, 17 + r)]


def front_top(c, r):
    return [(11 + c, 28 + r)]


def back_top(c, r):
    return [(17 + c, 1 + r)]


def chest(c, r):
    return [(11 + c, 39 + r)]


def rump(c, r):
    return [(42 + c, 17 + r)]


FRONT_LEGS = [(49, 2), (35, 2)]
HIND_LEGS = [(36, 29), (49, 29)]


def leg(legs, row, cols=(0, 1, 2)):
    """The pixels of one row of the four side faces of the legs, in the given columns of each face."""
    return [(u + 3 * f + c, v + 3 + row) for u, v in legs for f in range(4) for c in cols]


def leg_bottom(legs):
    return [(u + 6 + c, v + r) for u, v in legs for c in range(3) for r in range(3)]


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# The face and the sides of the head.

def thick_skull():
    # A dark, thick brow: the brow is dark brown and heavy, over the top of
    # the face and down the back of each side of the head.
    dark = Mark("#3A2C20")
    edge = Mark("#6A5440")
    for c in range(5):
        dark.put(face(c, 0))
        edge.put(face(c, 1))
    for c in (0, 1):
        for r in range(7):
            (edge if c == 1 else dark).put(head_side(c, r))
    return [dark, edge]


def stone_brow():
    # A gray, stony brow: gray stone with dark cracks covers the low edge of
    # the brow, the column of each side next to it, and the base of the
    # horns, except at the front.
    stone = Mark("#8A8A86")
    crack = Mark("#4A4A48")
    for c in range(5):
        (crack if c == 2 else stone).put(face(c, 2))
    for c in (0, 4):
        stone.put(face(c, 3))
    for r in range(7):
        (crack if r in (2, 5) else stone).put(head_side(2, r))
    put(stone, horn(["right", "left", "back"], (5, 6)))
    return [stone, crack]


def mad_charge():
    # A red mark on the brow: a rust red blaze runs from the brow down the middle
    # of the face.
    red = Mark("#B87A64")
    dark = Mark("#946050")
    for c in (1, 2, 3):
        for r in range(3, 9):
            (dark if c != 2 and r in (3, 8) else red).put(face(c, r))
    return [red, dark]


def dread_bleat():
    # Dark rings round the eyes: dark gray brown rings run round each eye, over the
    # edges of the face and the sides of the head, over and under the line
    # of the eye.
    dark = Mark("#6A625A")
    for c in (0, 4):
        for r in range(4, 8):
            dark.put(face(c, r))
    for c in (3, 4, 5):
        for r in (0, 4, 5):
            dark.put(head_side(c, r))
    for r in (0, 4):
        dark.put(head_side(6, r))
    return [dark]


def mad_ram():
    # Red eyes: each eye glows red, and a red band runs from the eye toward
    # the nose.
    red = Mark("#A04A3E")
    hot = Mark("#C8705A")
    for c in range(3, 8):
        for r in (1, 2, 3):
            (hot if (c, r) == (3, 2) else red).put(head_side(c, r))
    return [red, hot]


def peak_grudge():
    # A scar across the eye: a long, pale pink scar runs across the head,
    # from under the eye, over the front of the side and across the muzzle.
    scar = Mark("#F4D8D4")
    pink = Mark("#B88078")
    for c in range(5):
        (scar if c in (1, 2, 3) else pink).put(face(c, 9))
    for c in (0, 4):
        pink.put(face(c, 8))
    for c in (3, 4, 5, 6):
        (scar if c % 2 else pink).put(head_side(c, 6))
    put(pink, head_side(6, 5))
    for r in (0, 4, 5, 6):
        (scar if r in (4, 5) else pink).put(head_side(7, r))
    for c in (8, 9):
        for r in range(7):
            (scar if r == c - 5 else pink).put(head_side(c, r))
    return [scar, pink]


# The horns, the ears, and the beard.

def frost_ram():
    # Frost on the horns: white frost with pale blue ice cover the back of
    # the horns.
    frost = Mark("#F2F6F6")
    ice = Mark("#C4DCEA")
    for x, y in horn(["back"], range(5)):
        (ice if noise100(x, y, 6701) < 40 else frost).put((x, y))
    return [frost, ice]


def iron_horns():
    # Gray horns with dark rings: the front of the horns is iron gray from
    # the tip to the base, with dark rings, and the tips are iron gray.
    gray = Mark("#9A9EA4")
    ring = Mark("#2A2C30")
    for x, y in horn(["front"], range(7)):
        (ring if (y - 57) % 2 else gray).put((x, y))
    put(gray, [(x, y) for x in (14, 15) for y in (55, 56)])
    return [gray, ring]


def shield_buster():
    # Chipped, dark horns: the sides of the horns are black, with pale chips.
    dark = Mark("#141414")
    chip = Mark("#D8D0C0")
    for x, y in horn(["right", "left"], range(5)):
        (chip if (x + 2 * y) % 5 == 0 else dark).put((x, y))
    return [dark, chip]


def echo_peak():
    # Wide, pale ears: the ears are pale cream with a pink inside and a gray
    # rim.
    pale = Mark("#FFF4DC")
    pink = Mark("#F0B0A8")
    rim = Mark("#9A9088")
    for x in range(2, 10):
        for y in range(61, 64):
            if (x, y) in ((3, 62), (4, 62), (7, 62), (8, 62)):
                pink.put((x, y))
            elif y == 61 or x in (2, 9):
                rim.put((x, y))
            else:
                pale.put((x, y))
    return [pale, pink, rim]


def alarm_bleat():
    # A long, pale beard: the beard is pale cream with gray streaks, and the
    # pale hair goes on to the low end of the muzzle.
    pale = Mark("#FFF0D0")
    streak = Mark("#A8A090")
    for x in range(23, 33):
        for y in range(57, 64):
            (streak if (x + y) % 3 == 0 else pale).put((x, y))
    for c in range(5):
        for r in range(3, 7):
            (streak if r == 3 else pale).put(muzzle(c, r))
    return [pale, streak]


def ice_beard():
    # Frost on the beard: white frost with pale blue ice covers the face under
    # the jaw, where the beard grows, and the high end of the muzzle.
    frost = Mark("#F2F6F6")
    ice = Mark("#BCD8EA")
    for c in range(5):
        for r in range(7):
            (ice if noise100(c, r, 6801) < 40 else frost).put(jaw(c, r))
        for r in range(3):
            (ice if noise100(c, r, 6802) < 40 else frost).put(muzzle(c, r))
    return [frost, ice]


# The back.

def herd_bleat():
    # A dark stripe down the back: a gray brown stripe runs down the middle of
    # the back.
    dark = Mark("#7A7064")
    edge = Mark("#958A7E")
    for r in range(11):
        for c in range(3, 8):
            (edge if c in (3, 7) else dark).put(front_top(c, r))
    for r in range(16):
        for c in range(2, 7):
            (edge if c in (2, 6) else dark).put(back_top(c, r))
    return [dark, edge]


def snow_slide():
    # Snow on the back: white snow with pale blue shade lies on the outer
    # parts of the top of the front half.
    snow = Mark("#FFFFFF")
    shade = Mark("#A8C8E0")
    for r in range(11):
        for c in (0, 1, 2, 8, 9, 10):
            (shade if noise100(c, r, 5801) < 30 else snow).put(front_top(c, r))
    return [snow, shade]


def singed_fleece():
    # Singed, brown fur on the back: the back half is singed brown, with
    # dark tips, on the outer parts of its top and the high rows of its
    # sides.
    brown = Mark("#9A7048")
    burnt = Mark("#5A4030")
    for r in range(16):
        for c in (0, 1, 7, 8):
            (burnt if noise100(c, r, 4401) < 35 else brown).put(back_top(c, r))
    for c in range(16):
        for r in (0, 1, 2):
            (burnt if noise100(c, r, 4402) < 35 or r == 2 and c % 2 else brown).put(back_side(c, r))
    return [brown, burnt]


def ledge_leap():
    # A long, lean back: a long, gray shade line runs along the high edge of
    # each side of the front half, so that the back looks long and lean.
    shade = Mark("#B0A898")
    deep = Mark("#787064")
    for c in range(11):
        deep.put(front_side(c, 0))
        shade.put(front_side(c, 1))
    return [shade, deep]


def horn_shell():
    # Plates of horn on the back: the gene model horn_shell_plates. The
    # marks are only on the model.
    return []


def horn_shell_model():
    # Hard plates of horn: six plates of gray brown horn lie in two rows
    # along the two outer edges of the back end of the back: one row over
    # the back edge of the front half, two over the back half. The middle of
    # the back stays open, so that the stripe of Herd Bleat shows, and the
    # front of the back stays open for the snow of Snow Slide. The bone body
    # has no turn: -y is up. The top of the front half is at y -18 (x -5 to
    # 6, z -8 to 3), and the top of the back half at y -17 (x -4 to 5, z -7 to
    # 9). Each plate is 3 wide, 1 high, and 3 long, and turns down 12 degrees
    # toward its side.
    im = model_image(32, 16)

    def plate(f, x, y):
        if f == "top":
            return "#8A7E70" if (x + y) % 3 else "#B0A494"
        if f == "bottom":
            return "#3A342C"
        return "#5A5248" if y == 0 else "#3A342C"
    paint_box(im, 0, 0, 3, 1, 3, plate)
    parts = []
    for z, top in ((0, -18), (3.2, -17), (6.2, -17)):
        for x, roll in ((-4.5, 12), (3.5, -12)):
            parts.append({"bone": "body", "uv": [0, 0], "from": [x, top - 1, z], "size": [3, 1, 3],
                          "pivot": [x + 1.5, top, z + 1.5], "rotation": [0, 0, roll]})
    save_model("horn_shell_plates", im, parts)


# The sides of the front half, the chest, the flanks, and the rump.

def crag_dodge():
    # Gray patches like rock on the sides: gray, rocky patches with dark
    # cracks cover the back part of each side of the front half. The edge of
    # the patch is ragged.
    rock = Mark("#8A8682")
    crack = Mark("#4A4644")
    for c in range(6):
        for r in range(2, 7):
            n = noise100(c, r, 5501)
            edge = c in (0, 5) or r in (2, 6)
            if edge and n < 30:
                continue
            (crack if (c + r) % 4 == 0 else rock).put(front_side(c, r))
    return [rock, crack]


def snow_blend():
    # White patches on the sides: a round, bright white patch of snow covers
    # the front part of each side of the front half, with pale blue shade and
    # a blue gray shadow at its low edge.
    snow = Mark("#FFFFFF")
    shade = Mark("#C4DAEE")
    line = Mark("#7A90A8")
    for c in range(6, 11):
        for r in range(2, 7):
            corner = c in (6, 10) and r in (2, 6)
            if corner:
                continue
            if r == 6:
                line.put(front_side(c, r))
            else:
                (shade if r == 5 or noise100(c, r, 5701) < 25 else snow).put(front_side(c, r))
    return [snow, shade, line]


def thick_fleece():
    # Long, shaggy fur on the sides: the low rows of the sides of the front
    # half are long, shaggy fur: cream locks with gray brown gaps that hang
    # down, under a gray brown line.
    lock = Mark("#E0D0B4")
    dark = Mark("#8A7A64")
    for c in range(11):
        for r in range(7, 14):
            (dark if c % 3 == 1 and r >= 8 or r == 7 else lock).put(front_side(c, r))
    return [lock, dark]


def peak_born():
    # Thick, white fur on the neck: the high rows of the chest are thick,
    # bright white fur in tufts, with gray shade lines between them.
    white = Mark("#FFFFFF")
    shade = Mark("#B8B4AC")
    for c in range(11):
        for r in range(5):
            (shade if (c + r) % 4 == 0 else white).put(chest(c, r))
    return [white, shade]


def hard_shove():
    # A broad, dark chest: the low rows of the chest are dark brown, broad
    # and strong.
    dark = Mark("#B4A48C")
    edge = Mark("#C8BCA6")
    for c in range(11):
        for r in range(5, 14):
            (edge if r == 5 or c in (0, 10) else dark).put(chest(c, r))
    return [dark, edge]


def ram_fury():
    # Red scars on the flanks: long, red scars run at a slant over the
    # flanks of the back half.
    red = Mark("#C08A80")
    dark = Mark("#8A5048")
    for off in (3, 6):
        for c in range(6):
            r = off + c // 2
            if r <= 10:
                red.put(back_side(c, r))
            if r + 1 <= 10:
                dark.put(back_side(c, r + 1))
    return [red, dark]


def rock_coat():
    # Gray, stony patches on the rump: gray stone patches with dark cracks
    # cover the rump.
    rock = Mark("#C4BEB4")
    crack = Mark("#9A948C")
    for c in range(9):
        for r in range(11):
            n = noise100(c, r, 5601)
            if n < 25:
                continue
            (crack if n < 45 else rock).put(rump(c, r))
    return [rock, crack]


# The legs.

def cliff_toss():
    # Dark knees: the knees of the front legs, rows 4 to 6, are dark brown.
    dark = Mark("#7A6A56")
    for r in (4, 5, 6):
        put(dark, leg(FRONT_LEGS, r))
    return [dark]


def snow_step():
    # White, furry legs: rows 7 and 8 of the front legs are bright white fur,
    # with gray shade between the tufts.
    white = Mark("#FFFFFF")
    shade = Mark("#B8B4AC")
    for r in (7, 8):
        for x, y in leg(FRONT_LEGS, r):
            (shade if (x + r) % 3 == 0 else white).put((x, y))
    return [white, shade]


def stiff_legs():
    # Thick, gray legs: the hind legs are gray on rows 0, 1, and 4, at the
    # outer columns of each face.
    gray = Mark("#6A6A70")
    for r in (0, 1, 4):
        put(gray, leg(HIND_LEGS, r, (0, 2)))
    return [gray]


def peak_jump():
    # Strong hind legs with dark bands: two dark bands cross the hind legs,
    # on rows 2 and 3, at the outer columns of each face.
    dark = Mark("#6E6458")
    for r in (2, 3):
        put(dark, leg(HIND_LEGS, r, (0, 2)))
    return [dark]


def long_charge():
    # Long, pale stripes on the legs: a long, cream stripe with a gray edge
    # runs down the middle column of each face of the hind legs.
    pale = Mark("#FFF0CC")
    for r in range(5):
        put(pale, leg(HIND_LEGS, r, (1,)))
    return [pale]


def soft_hooves():
    # Pale hooves: the hooves of the four legs are pale cream, with a gray
    # edge.
    pale = Mark("#F4E4C4")
    edge = Mark("#A89880")
    for x, y in leg(FRONT_LEGS, 9) + leg(HIND_LEGS, 5):
        (edge if (x % 3) == 1 else pale).put((x, y))
    put(pale, leg_bottom(FRONT_LEGS) + leg_bottom(HIND_LEGS))
    return [pale, edge]


GENES = {
    "thick_skull": thick_skull, "long_charge": long_charge, "shield_buster": shield_buster,
    "hard_shove": hard_shove, "ram_fury": ram_fury, "iron_horns": iron_horns,
    "peak_jump": peak_jump, "soft_hooves": soft_hooves, "cliff_toss": cliff_toss, "ledge_leap": ledge_leap,
    "crag_dodge": crag_dodge, "snow_step": snow_step,
    "alarm_bleat": alarm_bleat, "mad_ram": mad_ram, "peak_grudge": peak_grudge, "herd_bleat": herd_bleat,
    "dread_bleat": dread_bleat, "mad_charge": mad_charge,
    "horn_shell": horn_shell, "thick_fleece": thick_fleece, "rock_coat": rock_coat,
    "singed_fleece": singed_fleece, "stone_brow": stone_brow, "stiff_legs": stiff_legs,
    "ice_beard": ice_beard, "snow_blend": snow_blend, "frost_ram": frost_ram, "peak_born": peak_born,
    "snow_slide": snow_slide, "echo_peak": echo_peak,
}

MODEL_GENES = {
    "horn_shell": (horn_shell_model, "horn_shell_plates"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="goat genes",
              texture="assets/minecraft/textures/entity/goat/goat.png", fur=tuple(GENES))
