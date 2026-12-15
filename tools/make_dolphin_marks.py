"""Make the gene visuals of the dolphin, from design/species/dolphin.md.

Usage: python3 tools/make_dolphin_marks.py (from the root of the repository)

The dolphin texture is 64x64, and it uses the dolphin region map. The marks
are for the adult. The baby has its own model and texture. The parts, from
DolphinModel:
- the head, 8x7x6 at uv (0, 0). Its front is the face, round the base of
  the snout. Its top has the blowhole. Each side has an eye at column 3, row
  4. On a side of the head, of the body, and of the tail, the script counts
  the columns from the back end (0), and the rows from the top (0).
- the nose (the snout), 2x2x4 at uv (0, 13). A dolphin carries an item under
  the nose, in its mouth. No mark is on the bottom of the nose.
- the body, 8x7x13 at uv (22, 0). Its top is the back, its bottom the belly.
  Row 0 of the top is at the tail end. Its back face is round the root of
  the tail.
- the back fin, 1x4x5 at uv (51, 0), and the two side fins, 1x4x7 at
  uv (48, 20). The two side fins use the same pixels.
- the tail, 4x5x11 at uv (0, 19), and the tail fin, 10x1x6 at uv (19, 20).

Each gene keeps to its own zone, so that the marks stack:
- The face (the front of the head). Sonar has the middle of rows 0 to 3 (the
  forehead), and Pod Call spots on the outer columns of rows 0 to 3. Shell
  Crack has row 4, over the base of the snout. Ram Dive has the inner parts
  of rows 5 and 6, round the snout, and Breath Steal the outer corners.
- The sides of the head. Sore Temper has the eye and the cells round it.
  Bruise has the shade round that, except the front column, which Ram Dive
  has. Sea Grudge has the top two rows over the eye. Breath Steal has the
  back column (the cheek).
- The top of the head: Spray, round the blowhole. The bottom of the head
  (the chest under the head): Blast Fat.
- The nose. Ambush Snout has the tip and the front column of the sides.
  Hard Snout has the rest of the sides and the top.
- The back. Pod Strength has a wide stripe down the middle of the top of the
  body, and on along the top of the tail. Slip Away has the columns beside
  it and the sides of the back fin. Tough Skin has the outer columns of the
  front half and row 0 of the sides there, and Wake the same at the back
  half. Play Fight has row 1 of the sides. Barnacles is a gene model:
  barnacles on the back.
- The sides of the body. Rows 2 and 3: Escort Swim (front half) and Trident
  Scar (back half). Rows 4 and 5: Weave Swim (front half) and Whirl (back
  half). Row 6: Blast Fat (front half) and Deep Pull (back half).
- The belly. Deep Lung has the front half of the bottom of the body (the
  chest). Deep Pull has two bands across the back half, and Fat Layer the
  rest of the back half and the bottom of the tail. Breach Strike has the
  back face of the body, round the root of the tail.
- The fins. Backwash has the side fins, except their tips. Swift Fin has the
  tips of the side fins, the edges of the back fin, and the tips of the tail
  fin.
- The tail. Tail Slap has pale bands on the sides, the top, and the end of
  the tail. Heavy Tail has the tail fin, except its tips.
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_husk_marks import paint_box, save_model
from make_zombified_piglin_marks import model_image, write_all

REGION_MAP = "originofspawns:textures/region/dolphin.png"


def Mark(tint, **kw):
    return TextureMark(tint, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def head_side(c, r):
    """A pixel of the two sides of the head. Column 0 is at the back."""
    return [(c, 6 + r), (19 - c, 6 + r)]


def face(c, r):
    return [(6 + c, 6 + r)]


def head_top(c, r):
    return [(6 + c, r)]


def head_bottom(c, r):
    return [(14 + c, r)]


def nose_side(c, r):
    """A pixel of the two sides of the nose. Column 0 is at the back, 3 at the tip."""
    return [(c, 17 + r), (9 - c, 17 + r)]


def nose_tip(c, r):
    return [(4 + c, 17 + r)]


def nose_top(c, r):
    return [(4 + c, 13 + r)]


def body_side(c, r):
    """A pixel of the two sides of the body. Column 0 is at the tail end, 12 at the head."""
    return [(22 + c, 13 + r), (55 - c, 13 + r)]


def back(c, r):
    """A pixel of the top of the body: column c across, row r (0 at the tail end, 12 at the head)."""
    return [(35 + c, r)]


def belly(c, r):
    return [(43 + c, r)]


def tail_root(c, r):
    return [(56 + c, 13 + r)]


def tail_side(c, r):
    """A pixel of the two sides of the tail. Column 0 is at the fin end."""
    return [(c, 30 + r), (25 - c, 30 + r)]


def tail_top(c, r):
    return [(11 + c, 19 + r)]


def tail_bottom(c, r):
    return [(15 + c, 19 + r)]


def tail_end(c, r):
    return [(26 + c, 30 + r)]


def fin_cells():
    """The pixels of the side fins: (x, y, face, col, row)."""
    faces = {"top": (55, 20, 1, 7), "bottom": (56, 20, 1, 7), "right": (48, 27, 7, 4),
             "front": (55, 27, 1, 4), "left": (56, 27, 7, 4), "back": (63, 27, 1, 4)}
    for f, (x0, y0, w, h) in faces.items():
        for r in range(h):
            for c in range(w):
                yield x0 + c, y0 + r, f, c, r


def fin_tip(f, c, r):
    """True for the outer end of a side fin."""
    if f in ("right", "left"):
        return (c if f == "right" else 6 - c) == 0
    if f in ("top", "bottom"):
        return r == 0
    return False


TAIL_FIN_TOP = [(25 + c, 20 + r) for c in range(10) for r in range(6)]
TAIL_FIN_BOTTOM = [(35 + c, 20 + r) for c in range(10) for r in range(6)]
TAIL_FIN_EDGES = [(x, 26) for x in list(range(19, 41)) + list(range(45, 55))]


def tail_fin_tip(x, y):
    """True for the two outer tips of the tail fin."""
    c = (x - 25) % 10
    return c in (0, 1, 8, 9)


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# The head.

def sonar():
    # A pale bump on the forehead: the middle of the forehead is pale and
    # round, with a soft shade at its edge.
    pale = Mark("#E8EEF4")
    shade = Mark("#B8C8DC")
    for c in range(2, 6):
        for r in range(4):
            (shade if r == 3 or c in (2, 5) and r == 0 else pale).put(face(c, r))
    return [pale, shade]


def pod_call():
    # Pale spots on the head: round, white spots on the outer parts of the
    # forehead.
    pale = Mark("#EEF2F6")
    spots = {(0, 0), (1, 1), (0, 2), (1, 3), (0, 3), (7, 0), (6, 1), (7, 2), (6, 3), (7, 3), (1, 0), (6, 0)}
    for c, r in spots:
        pale.put(face(c, r))
    return [pale]


def shell_crack():
    # A chipped, gray snout: a band of gray, chipped skin with dark cracks
    # runs over the base of the snout.
    gray = Mark("#8A8E96")
    crack = Mark("#3A3E46")
    for c in range(8):
        (crack if c in (2, 5) else gray).put(face(c, 4))
    return [gray, crack]


def ram_dive():
    # A scarred snout: pale pink scars cross the face round the base of the
    # snout, and the front column of each side of the head.
    scar = Mark("#E0E4EC")
    pink = Mark("#9C8A98")
    for c in (1, 2, 5, 6):
        for r in (5, 6):
            (scar if (c + r) % 2 else pink).put(face(c, r))
    for r in range(2, 7):
        (scar if r % 2 else pink).put(head_side(5, r))
    return [scar, pink]


def breath_steal():
    # Blue marks on the cheeks: bright blue marks on the low corners of the
    # face and on the back column of each side of the head.
    blue = Mark("#5A7AA8")
    light = Mark("#8AA8CC")
    for c in (0, 7):
        for r in (5, 6):
            blue.put(face(c, r))
    for r in range(7):
        (light if r % 2 else blue).put(head_side(0, r))
    return [blue, light]


def sore_temper():
    # Red eyes: each eye glows red, with a dark red rim.
    red = Mark("#A84A44")
    rim = Mark("#6A5060")
    for c in (2, 3, 4):
        for r in (3, 4, 5):
            (red if (c, r) == (3, 4) or c == 3 or r == 4 else rim).put(head_side(c, r))
    return [red, rim]


def bruise():
    # Dark shade round the eyes: soft, dark gray blue shade lies round each
    # eye, darker under and behind it, with an uneven edge.
    dark = Mark("#4E5A70")
    soft = Mark("#6A768A")
    for c in range(1, 5):
        for r in range(2, 7):
            if 2 <= c <= 4 and 3 <= r <= 5:
                continue
            x, y = head_side(c, r)[0]
            n = noise100(x, y, 5101)
            if r >= 5 or c == 1:
                dark.put(head_side(c, r))
            elif n < 55:
                soft.put(head_side(c, r))
    return [dark, soft]


def sea_grudge():
    # A scar over the eye: a long, pale scar with pink edges runs along the
    # top of each side of the head, over the eye.
    scar = Mark("#E4E8EE")
    pink = Mark("#A88A98")
    for c in range(1, 6):
        scar.put(head_side(c, 0))
        pink.put(head_side(c, 1))
    return [scar, pink]


def spray():
    # A pale ring round the blowhole: a white ring round the blowhole, and a
    # pale wash over the rest of the top of the head. The dolphin is pale,
    # so the blowhole darkens and a soft gray shade rims the ring in places,
    # so that the ring reads by value.
    ring = Mark("#EEF2F6")
    wash = Mark("#D8E8F8")
    hole = Mark("#4A5668")
    shade = Mark("#7A8698", alpha=170)
    holes = {(3, 1), (4, 1), (3, 2), (4, 2)}
    for c in range(8):
        for r in range(6):
            if (c, r) in holes:
                hole.put(head_top(c, r), 215 + noise100(c, r, 5111) * 40 // 100)
                continue
            near = 2 <= c <= 5 and 0 <= r <= 3
            rim = (c in (1, 6) and r <= 4) or (r == 4 and 1 <= c <= 6)
            if rim and noise100(c, r, 5112) < 60:
                shade.put(head_top(c, r), 210 + noise100(c, r, 5113) * 45 // 100)
            else:
                (ring if near else wash).put(head_top(c, r))
    return [ring, wash, hole, shade]


def ambush_snout():
    # A pale snout tip: the tip of the snout is pale, near white.
    pale = Mark("#EEF2F6")
    for c in (0, 1):
        for r in (0, 1):
            pale.put(nose_tip(c, r))
    for r in (0, 1):
        pale.put(nose_side(3, r))
    return [pale]


def hard_snout():
    # A dark snout: the sides and the top of the snout are dark gray blue.
    dark = Mark("#4E5A70")
    for c in (0, 1, 2):
        for r in (0, 1):
            dark.put(nose_side(c, r))
    for c in (0, 1):
        for r in range(4):
            dark.put(nose_top(c, r))
    return [dark]


# The back.

def pod_strength():
    # A dark stripe down the back: a wide, dark blue gray stripe runs down the
    # middle of the back and on along the top of the tail.
    dark = Mark("#4E5A70")
    for r in range(13):
        for c in (2, 3, 4, 5):
            dark.put(back(c, r))
    for r in range(11):
        for c in (1, 2):
            dark.put(tail_top(c, r))
    return [dark]


def slip_away():
    # Slick, shiny skin on the back: the skin beside the stripe and the sides
    # of the back fin are slick, with white shine lines.
    slick = Mark("#6A8AB0")
    shine = Mark("#EEF2F6")
    for r in range(13):
        for c in (1, 6):
            (shine if r % 3 == 0 else slick).put(back(c, r))
    for x in list(range(51, 56)) + list(range(57, 62)):
        for y in range(5, 9):
            (shine if (x + y) % 4 == 0 else slick).put((x, y))
    return [slick, shine]


def tough_skin():
    # Gray plates on the back: hard, gray plates with dark edges cover the
    # outer edges of the front half of the back and the top row of each side
    # there.
    plate = Mark("#8A8E94")
    edge = Mark("#6A7080")
    for r in range(6, 13):
        for c in (0, 7):
            (edge if r % 3 == 0 else plate).put(back(c, r))
    for c in range(6, 13):
        (edge if c % 3 == 0 else plate).put(body_side(c, 0))
    return [plate, edge]


def wake():
    # White foam marks on the back: white foam with pale blue bubbles on the
    # outer edges of the back half of the back and the top row of each side
    # there.
    foam = Mark("#EEF2F6")
    bubble = Mark("#B8CCDE")
    for r in range(6):
        for c in (0, 7):
            (bubble if noise100(c, r, 9201) < 35 else foam).put(back(c, r))
    for c in range(6):
        (bubble if c % 2 else foam).put(body_side(c, 0))
    return [foam, bubble]


def play_fight():
    # Rake marks on the back: thin, pale tooth rakes from play, on the upper
    # rows of the two sides of the body. Each rake is a short pale line that
    # slopes down to the tail, with a dark groove under it. The dolphin skin
    # is pale, so the groove gives the value of the mark. The rakes come in
    # a group of 3, at uneven places and lengths.
    pale = Mark("#DCE4EC")
    groove = Mark("#6E7A8E")
    for start, length in ((2, 4), (5, 3), (8, 4)):
        c0 = start + noise100(start, 0, 5103) // 50
        for i in range(length):
            c = c0 + i
            r = 1 if i == length - 1 else 0
            if c > 12 or noise100(c, r, 5102) < 12:
                continue
            pale.put(body_side(c, r), 225 + noise100(c, r, 5104) * 30 // 100)
            groove.put(body_side(c, r + 1), 200 + noise100(c, r, 5105) * 55 // 100)
    return [pale, groove]


def barnacles():
    # Barnacles on the back: the gene model barnacles_clusters. The marks are
    # only on the model.
    return []


def barnacles_model():
    # Barnacles: small clusters of pale barnacles sit on the back, on the two
    # outer parts of the back half and beside the back fin. The bone body has
    # no turn: -y is up, and the top of the body is at y -7 (x -4 to 4, z 0
    # to 13). Each barnacle is a short cone: a box of 2x1x2 with a box of
    # 1x1x1 on it.
    im = model_image(16, 16)

    def shell(f, x, y):
        if f == "top":
            return "#3A3430"
        return "#E8E0D0" if (x + y) % 2 else "#B8AC98"
    paint_box(im, 0, 0, 2, 1, 2, shell)
    paint_box(im, 8, 0, 1, 1, 1, lambda f, x, y: "#2A2420" if f == "top" else "#D8CCB8")
    parts = []
    for x, z in ((-3.5, 9), (-2, 11), (1.5, 9.5), (2.5, 11.5), (-3, 3), (2, 2.5)):
        parts.append({"bone": "body", "uv": [0, 0], "from": [x, -8, z], "size": [2, 1, 2]})
        parts.append({"bone": "body", "uv": [8, 0], "from": [x + 0.5, -9, z + 0.5], "size": [1, 1, 1]})
    save_model("barnacles_clusters", im, parts)


# The sides of the body.

def escort_swim():
    # Pale streaks on the sides: long, pale streaks run along rows 2 and 3 of
    # the front half of each side.
    pale = Mark("#E4EAF0")
    for c in range(6, 13):
        pale.put(body_side(c, 2))
        if c % 2 == 0:
            pale.put(body_side(c, 3))
    return [pale]


def trident_scar():
    # Old, pale scars on the sides: three short, pale scars side by side, as
    # from the three prongs of a trident, on rows 2 and 3 of the back half of
    # each side, with pink healed skin beside them.
    scar = Mark("#EEF0F4")
    pink = Mark("#A8909C")
    for c in (0, 2, 4):
        scar.put(body_side(c, 2))
        scar.put(body_side(c, 3))
        pink.put(body_side(c + 1, 3))
    return [scar, pink]


def weave_swim():
    # Dappled sides: soft, dark dapples cover rows 4 and 5 of the front half
    # of each side, in an uneven pattern.
    dark = Mark("#5A667C")
    soft = Mark("#7A869A")
    for c in range(6, 13):
        for r in (4, 5):
            x, y = body_side(c, r)[0]
            n = noise100(x, y, 5103)
            if n < 30:
                dark.put(body_side(c, r))
            elif n < 55:
                soft.put(body_side(c, r))
    return [dark, soft]


def whirl():
    # Mottled flanks: pale and dark mottles cover rows 4 and 5 of the back
    # half of each side, as the skin of an old dolphin.
    pale = Mark("#D8E0EA")
    dark = Mark("#5E6A80")
    for c in range(6):
        for r in (4, 5):
            x, y = body_side(c, r)[0]
            n = noise100(x, y, 5104)
            if n < 30:
                pale.put(body_side(c, r))
            elif n < 55:
                dark.put(body_side(c, r))
    return [pale, dark]


# The belly and the root of the tail.

def deep_lung():
    # A wide, pale chest: the front half of the belly is pale cream white.
    pale = Mark("#FFF8EC")
    for c in range(8):
        for r in range(6, 13):
            pale.put(belly(c, r))
    return [pale]


def fat_layer():
    # A thick, pale belly: the back half of the belly and the bottom of the
    # tail are thick and pale, with soft fold lines.
    pale = Mark("#F4F0E4")
    fold = Mark("#B8B4A8")
    for c in range(8):
        for r in (0, 2, 3, 5):
            (fold if r == 3 else pale).put(belly(c, r))
    for c in range(4):
        for r in range(11):
            (fold if r % 4 == 3 else pale).put(tail_bottom(c, r))
    return [pale, fold]


def blast_fat():
    # A dense, dark patch on the chest: a dense, dark patch covers the chest
    # under the head, and the low row of the front half of each side.
    dark = Mark("#4E5A70")
    edge = Mark("#6A768A")
    for c in range(8):
        for r in range(6):
            (edge if c in (0, 7) or r == 0 else dark).put(head_bottom(c, r))
    for c in range(6, 13):
        dark.put(body_side(c, 6))
    return [dark, edge]


def deep_pull():
    # Dark bands on the belly: dark bands cross the back half of the belly,
    # and run along the low row of the back half of each side.
    dark = Mark("#4E5A70")
    for c in range(8):
        for r in (1, 4):
            dark.put(belly(c, r))
    for c in range(6):
        dark.put(body_side(c, 6))
    return [dark]


def breach_strike():
    # Dark bands near the tail: dark bands cross the back end of the body,
    # round the root of the tail.
    dark = Mark("#4E5A70")
    pale = Mark("#B8C4D4")
    for c in range(8):
        for r in range(7):
            (dark if r % 3 != 2 else pale).put(tail_root(c, r))
    return [dark, pale]


# The fins and the tail.

def backwash():
    # Wide, dark fins: the side fins are dark gray blue, except their tips.
    dark = Mark("#4E5A70")
    for x, y, f, c, r in fin_cells():
        if not fin_tip(f, c, r):
            dark.put((x, y))
    return [dark]


def swift_fin():
    # Dark tips on the fin and the tail: the edges of the back fin, the tips
    # of the side fins, and the tips of the tail fin are dark gray blue.
    dark = Mark("#46526A")
    put(dark, [(56, y) for y in range(5)] + [(57, y) for y in range(5)] + [(56, y) for y in range(5, 9)]
        + [(62, y) for y in range(5, 9)])
    for x, y, f, c, r in fin_cells():
        if fin_tip(f, c, r):
            dark.put((x, y))
    for x, y in TAIL_FIN_TOP + TAIL_FIN_BOTTOM:
        if tail_fin_tip(x, y):
            dark.put((x, y))
    return [dark]


def heavy_tail():
    # A broad, dark tail: the tail fin is dark gray blue, except its tips.
    dark = Mark("#4E5A70")
    edge = Mark("#6A768A")
    for x, y in TAIL_FIN_TOP + TAIL_FIN_BOTTOM:
        if not tail_fin_tip(x, y):
            dark.put((x, y))
    put(edge, TAIL_FIN_EDGES)
    return [dark, edge]


def tail_slap():
    # Pale bands on the tail: white bands cross the sides and the top of the
    # tail, and the end of the tail.
    pale = Mark("#EEF2F6")
    shade = Mark("#B8C8DC")
    for c in range(11):
        if c % 3 == 0:
            for r in range(5):
                pale.put(tail_side(c, r))
        elif c % 3 == 1:
            for r in range(5):
                shade.put(tail_side(c, r))
    for r in range(11):
        if r % 3 == 0:
            for c in (0, 3):
                pale.put(tail_top(c, r))
    for c in range(4):
        for r in range(5):
            (pale if r % 2 == 0 else shade).put(tail_end(c, r))
    return [pale, shade]


GENES = {
    "pod_call": pod_call, "sea_grudge": sea_grudge, "sore_temper": sore_temper,
    "pod_strength": pod_strength, "sonar": sonar, "escort_swim": escort_swim,
    "swift_fin": swift_fin, "deep_lung": deep_lung, "breach_strike": breach_strike,
    "weave_swim": weave_swim, "slip_away": slip_away, "ram_dive": ram_dive,
    "hard_snout": hard_snout, "bruise": bruise, "ambush_snout": ambush_snout, "deep_pull": deep_pull,
    "breath_steal": breath_steal, "shell_crack": shell_crack,
    "fat_layer": fat_layer, "tough_skin": tough_skin, "barnacles": barnacles,
    "trident_scar": trident_scar, "blast_fat": blast_fat, "heavy_tail": heavy_tail,
    "tail_slap": tail_slap, "wake": wake, "whirl": whirl, "backwash": backwash, "spray": spray,
    "play_fight": play_fight,
}

MODEL_GENES = {
    "barnacles": (barnacles_model, "barnacles_clusters"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="dolphin genes",
              texture="assets/minecraft/textures/entity/dolphin/dolphin.png")
