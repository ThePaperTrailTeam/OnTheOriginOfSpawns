"""Make the gene visuals of the llama, from design/species/llama.md.

Usage: python3 tools/make_llama_marks.py (from the root of the repository)

The llama texture is 128x64, and it uses the llama region map. The four
colors (creamy, white, brown, and gray) use the same layout, so one set of
marks fits all of them. The marks are for the adult. The baby has its own
model and textures. The carpet of a tame llama draws over the marks. The
parts, from LlamaModel:
- the head bone: the snout, 4x4x9 at uv (0, 0), the neck, 8x18x6 at
  uv (0, 14), and the two ears, 3x3x2, both at uv (17, 0). Rows 0 to 5 of the
  neck are the head. The eyes are at (7, 22) and (12, 22), on the front of
  the neck, beside the snout. The back half of the snout is in the neck. On a
  side of the neck or of the snout, the script counts the columns from the
  front (0), and the rows from the top.
- the body, 12x18x10 at uv (29, 0), turned by 90 degrees round x. The back
  face is the back, the front face the belly, the top face the chest, and
  the bottom face the rump. On a side, the script counts the columns from
  the spine (0) to the belly (9), and the rows from the front (0) to the
  back (17).
- the four legs, 4x14x4 at uv (29, 29). All four legs use the same pixels.
  Rows 0 and 1 of each leg are in the body.
The head is small, so some head marks go on the neck. Each gene keeps to its
own zone, so that the marks stack:
- The ears. Rally Spit has the front and the top (bright tufts). Caravan
  Call has the back and the sides (dark tips).
- The head (rows 0 to 5 of the neck). Lead Llama has the top, row 0 of the
  front and of the sides (the brow). Bad Mood has the eyes, row 1 of the
  front, the sides of the snout on the front, and column 0 of the sides.
  Blinding Spit has columns 1 to 5 of rows 1 to 4 of the sides (wide, pale
  eyes). Acid Spit has row 5 of the sides and the sides of the snout (the
  cheeks). Stubborn has rows 0 to 2 of the back (a hard, gray poll), and
  Retreat Spit rows 3 to 6 of the back (dark fur behind the ears).
- The snout. Rapid Spit has the front and the top.
- The neck. Far Spit has rows 6 and 7 of the front and the sides (a dark
  ring under the eyes). Old Feud has rows 8 to 10 of the sides (a scar down
  the neck from the eye). Peak Runner has rows 8 to 10 of the front and
  rows 7 to 10 of the back (a pale ruff). Packed Wool has rows 11 to 17 of
  the front and the sides (a thick wool collar).
- The back (the back face of the body, and columns 0 to 2 of the sides).
  Herd Pride has a wide stripe down the middle, columns 3 to 8. Big Frame
  has the outer columns, 0 and 11, and column 0 of the sides. Frost Wool
  has columns 1, 2, 9, and 10, and rows 7 to 9 of the rump (its high edge).
  Felted Wool has columns 1 and 2 of the sides in the front rows, and Burr
  Wool the same in the back rows. Thick Wool is a gene model: long, shaggy
  locks of wool that hang from the top edges of the back over the sides.
- The sides of the body, columns 3 to 9. Trail Rest has columns 3 to 5 of
  rows 4 to 13 (the saddle). Felted Wool has columns 3 to 5 of rows 0 to 3,
  and Burr Wool the same at rows 14 to 17. Dodge Step has columns 6 to 9 of
  the front rows, and Close Caravan the same at the back rows (the flanks).
- The chest (the top face): Spit Spray. The rump, rows 0 to 6: Damp Wool.
- The legs, from the top: Steady Legs (rows 2 and 3), Snow Trek (4 and 5),
  Fleet Hooves (6 and 7), Cliff Spring (8 and 9), Kick Back (10 and 11), and
  Heavy Load (12, 13, and the bottom).
The gene model uses the bone body.
This script needs Pillow.
"""
from make_gene_marks import Mark as TextureMark, noise100
from make_zombified_piglin_marks import write_all

REGION_MAP = "originofspawns:textures/region/llama.png"


def Mark(tint, **kw):
    return TextureMark(tint, size=128, height=64, **kw)


# The pixels of the parts. Each helper returns a list of (x, y).

def neck_side(f, r):
    """A pixel of the two sides of the neck. Column f 0 is at the front."""
    return [(5 - f, 20 + r), (14 + f, 20 + r)]


def neck_front(c, r):
    return [(6 + c, 20 + r)]


def neck_back(c, r):
    return [(20 + c, 20 + r)]


NECK_TOP = [(x, y) for x in range(6, 14) for y in range(14, 20)]


def snout_side(f, r):
    """A pixel of the two sides of the snout. Column f 0 is at the front.
    Columns 0 to 3 show. The others are in the neck."""
    return [(8 - f, 9 + r), (13 + f, 9 + r)]


def snout_front(c, r):
    return [(9 + c, 9 + r)]


SNOUT_TOP = [(x, y) for x in range(9, 13) for y in range(5, 9)]
EAR_TOP = [(x, y) for x in range(19, 22) for y in (0, 1)]
EAR_FRONT = [(x, y) for x in range(19, 22) for y in range(2, 5)]
EAR_BACK = [(x, y) for x in range(24, 27) for y in range(2, 5)]
EAR_SIDES = [(x, y) for x in (17, 18, 22, 23) for y in range(2, 5)]
EYES = [(7, 22), (12, 22)]


def body_side(c, r):
    """A pixel of the two sides of the body. Column 0 is at the spine, row 0
    at the front."""
    return [(29 + c, 10 + r), (60 - c, 10 + r)]


def back(c, r):
    """A pixel of the back: column c across (0 to 11), row r from the front
    (0) to the back (17)."""
    return [(61 + c, 10 + r)]


def chest(c, r):
    """A pixel of the chest: column c across (0 to 11), row r from the top
    (0) to the bottom (9)."""
    return [(39 + c, r)]


def rump(c, r):
    """A pixel of the rump: column c across (0 to 11), row r from the bottom
    (0) to the top (9)."""
    return [(51 + c, r)]


def leg_row(r):
    return [(29 + c, 33 + r) for c in range(16)]


LEG_BOTTOM = [(37 + c, 29 + r) for c in range(4) for r in range(4)]


def put(mark, cells):
    for cell in cells:
        mark.put(cell)
    return mark


# The ears.

def rally_spit():
    # Bright tufts on the ears: bright orange tufts with yellow tips cover the
    # front and the top of the ears.
    orange = Mark("#D8944A")
    yellow = Mark("#EAC878")
    put(yellow, EAR_TOP)
    for x, y in EAR_FRONT:
        (yellow if y == 2 else orange).put((x, y))
    return [orange, yellow]


def caravan_call():
    # Wide ears with dark tips: the back and the sides of the ears are dark
    # brown, with black tips.
    dark = Mark("#8A6A4C")
    black = Mark("#5A4434")
    for x, y in EAR_BACK + EAR_SIDES:
        (black if y == 2 else dark).put((x, y))
    return [dark, black]


# The head.

def lead_llama():
    # A red mark on the brow: a rust red band crosses the brow, over the
    # eyes, and the top of the head, with a dark red edge.
    red = Mark("#A84A3C")
    dark = Mark("#743A30")
    for x, y in NECK_TOP:
        (red if 2 <= x - 6 <= 5 else dark).put((x, y))
    for c in range(8):
        red.put(neck_front(c, 0)[0])
    for f in range(6):
        put(dark, neck_side(f, 0))
    return [red, dark]


def bad_mood():
    # Red eyes: the eyes glow red, and a dark red glow fills the space round
    # them, over them, and at the front edge of each side of the head.
    red = Mark("#B85440")
    glow = Mark("#7A3A2C")
    put(red, EYES)
    for c in range(8):
        glow.put(neck_front(c, 1)[0])
    for c in (0, 1, 6, 7):
        for r in range(2, 6):
            cell = neck_front(c, r)[0]
            if cell not in EYES:
                (red if r == 2 else glow).put(cell)
    for r in range(1, 5):
        put(glow, neck_side(0, r))
    return [red, glow]


def blinding_spit():
    # Pale, wide eyes: a wide, pale blue white eye with a gray rim and a
    # small dark middle fills the high part of each side of the head.
    pale = Mark("#E4F0FF")
    rim = Mark("#8A8A84")
    mid = Mark("#2A2A30")
    for f in range(1, 6):
        for r in range(1, 5):
            if f in (2, 3) and r in (2, 3):
                put(mid, neck_side(f, r))
            elif f == 5 or r in (1, 4) and f in (1, 4):
                put(rim, neck_side(f, r))
            else:
                put(pale, neck_side(f, r))
    return [pale, rim, mid]


def acid_spit():
    # Green stains on the cheeks: acid green stains cover the sides of the
    # snout and the low row of each side of the head.
    green = Mark("#9AA858")
    dark = Mark("#6E7A3C")
    for f in range(4):
        for r in range(4):
            (dark if noise100(f, r, 4101) < 35 else green).put(snout_side(f, r)[0])
            (dark if noise100(f, r, 4102) < 35 else green).put(snout_side(f, r)[1])
    for f in range(6):
        put(dark if f % 3 == 0 else green, neck_side(f, 5))
    return [green, dark]


def stubborn():
    # A hard, gray brow: a hard, gray plate with dark cracks covers the high
    # back of the head, behind the ears.
    gray = Mark("#8A8A90")
    dark = Mark("#6A6660")
    for c in range(8):
        for r in range(3):
            (dark if (c + 2 * r) % 5 == 0 or r == 2 else gray).put(neck_back(c, r)[0])
    return [gray, dark]


def retreat_spit():
    # Dark ears: the dark fur of the ears runs down behind them, over the
    # back of the head, to the top of the neck.
    dark = Mark("#6A5038")
    brown = Mark("#8A6C4E")
    for c in range(8):
        for r in range(3, 7):
            (brown if r == 6 and c % 2 else dark).put(neck_back(c, r)[0])
    return [dark, brown]


# The snout.

def rapid_spit():
    # A pale stripe down the nose: a white stripe runs down the top of the
    # snout and over its front, with pale gray beside it.
    white = Mark("#FFFFFF")
    gray = Mark("#C8C4BC")
    for x, y in SNOUT_TOP:
        (white if x in (10, 11) else gray).put((x, y))
    for c in range(4):
        for r in range(4):
            (white if c in (1, 2) else gray).put(snout_front(c, r)[0])
    return [white, gray]


# The neck.

def far_spit():
    # Dark rings round the eyes: the dark rings run down from the eyes and
    # close round the neck under the head, black with a gray edge.
    dark = Mark("#2E2620")
    edge = Mark("#9A8A72")
    for c in range(8):
        edge.put(neck_front(c, 6)[0])
        dark.put(neck_front(c, 7)[0])
    for f in range(6):
        put(edge, neck_side(f, 6))
        put(dark, neck_side(f, 7))
    return [dark, edge]


def old_feud():
    # A scar across the eye: a long, pink scar runs down each side of the
    # neck from the eye, on a band of torn, gray fur.
    scar = Mark("#F4C0C8")
    pink = Mark("#B07070")
    torn = Mark("#8A8078")
    for f in range(6):
        for r in range(8, 11):
            if f + (r - 8) * 2 in (1, 2, 3):
                put(scar, neck_side(f, r))
            elif f + (r - 8) * 2 in (0, 4):
                put(pink, neck_side(f, r))
            else:
                put(torn, neck_side(f, r))
    return [scar, pink, torn]


def peak_runner():
    # A pale ruff on the neck: a ring of long, white fur with pale gray tips
    # stands round the front and the back of the neck. A gray shadow lies
    # under the ruff in places, so that it also reads on a pale coat.
    white = Mark("#F4F2EE")
    gray = Mark("#C8CCD0")
    shadow = Mark("#7E7A76", alpha=190)
    for c in range(8):
        for r in range(8, 11):
            (gray if noise100(c, r, 8211) < 30 else white).put(neck_front(c, r)[0])
        for r in range(7, 11):
            (gray if noise100(c, r + 20, 8211) < 30 else white).put(neck_back(c, r)[0])
        for p, r in ((neck_front(c, 11)[0], 11), (neck_back(c, 11)[0], 11)):
            if noise100(c, r + p[0], 8212) < 60:
                shadow.put(p, 200 + noise100(*p, 8213) * 55 // 100)
    return [white, gray, shadow]


def packed_wool():
    # A thick wool collar on the neck: a thick collar of dense, gray brown
    # wool rolls covers the low part of the neck. Dark lines part the rolls.
    wool = Mark("#9A8670")
    dark = Mark("#5A4A3A")
    light = Mark("#C8B49A")
    for r in range(11, 18):
        k = (r - 11) % 3
        for c in range(8):
            (dark if k == 2 else light if k == 0 and c % 3 != 1 else wool).put(neck_front(c, r)[0])
        for f in range(6):
            put(dark if k == 2 else light if k == 0 and f % 3 != 1 else wool, neck_side(f, r))
    return [wool, dark, light]


# The back.

def herd_pride():
    # A dark stripe down the back: a wide, dark brown stripe with a darker
    # middle runs down the middle of the back.
    dark = Mark("#6A5240", alpha=215)
    black = Mark("#43332A", alpha=225)
    for c in range(3, 9):
        for r in range(18):
            (black if c in (5, 6) else dark).put(back(c, r)[0])
    return [dark, black]


def big_frame():
    # A broad, dark back: the outer edges of the back and the top rows of
    # each side are a dark gray brown, darker than each coat. The band is 2
    # pixels wide on the back and 2 rows deep on the sides, with a ragged
    # inner and lower edge. The noise sets the gray of each pixel.
    dark = Mark("#4A382B", alpha=200)
    for r in range(18):
        for c in (0, 11):
            dark.put(back(c, r)[0], 215 + noise100(c, r, 8101) * 40 // 100)
        for c in (1, 10):
            if noise100(c, r, 8102) < 60:
                dark.put(back(c, r)[0], 200 + noise100(c, r, 8103) * 40 // 100)
        for row in (0, 1, 2):
            if row < 2 or noise100(r, row, 8104) < 40:
                for p in body_side(row, r):
                    dark.put(p, (225 if row == 0 else 205) + noise100(p[0], p[1], 8105) * 30 // 100)
    return [dark]


def frost_wool():
    # Frost in the wool of the back: white frost with ice blue edges covers
    # the wool of the back, between the edges and the middle, and runs over
    # the high edge of the rump.
    frost = Mark("#F0F4F2")
    ice = Mark("#BCD4E0")
    for r in range(18):
        for c in (1, 2, 9, 10):
            (ice if (c + r) % 3 == 0 else frost).put(back(c, r)[0])
    for c in range(12):
        for r in (7, 8, 9):
            (ice if r == 7 or (c + r) % 3 == 0 else frost).put(rump(c, r)[0])
    return [frost, ice]


def trail_rest():
    # Pale saddle marks on the back: pale, worn patches with a brown edge
    # mark the middle of each side, where the saddle blanket hangs.
    pale = Mark("#FFF8EC")
    edge = Mark("#7A5A3A")
    for c in (3, 4, 5):
        for r in range(4, 14):
            put(edge if r in (4, 13) or c == 5 else pale, body_side(c, r))
    return [pale, edge]


def thick_wool():
    # Long, shaggy wool on the back: the gene model thick_wool_tufts. The
    # marks are only on the model.
    return []


def thick_wool_model():
    # Long, shaggy wool: long locks of wool hang down from the two top edges
    # of the back over the sides, with gaps between them. The middle of the
    # back stays clear. The locks use the mob texture, so they have the coat
    # of each llama. Their uv is on the back of the neck, in the body, which
    # does not show and has no marks. The bone body turns by 90 degrees round
    # x, so its +z is up. Each lock is 2 by 2, and 3 or 4 long. It turns by
    # -90 degrees round x at its pivot on the top edge, so it hangs down, and
    # leans out a little.
    parts = []
    for n, y in enumerate((-9.5, -5.5, -1.5, 2.5, 6.5)):
        for side in (-1, 1):
            x = 5.5 if side > 0 else -7.5
            long = 3 + (n + (side > 0)) % 2
            parts.append({"bone": "body", "uv": [20, 31], "from": [x, y, 2], "size": [2, long, 2],
                          "pivot": [x + 1, y, 3], "rotation": [-90, 0, 15 * side]})
    save_mob_model("thick_wool_tufts", parts)


def save_mob_model(name, parts):
    """Write a gene model that uses the baked texture of the mob."""
    import json
    import os
    from make_husk_marks import MODEL_DIR
    model = {"mob_texture": True, "texture_width": 128, "texture_height": 64, "parts": parts}
    with open(os.path.join(MODEL_DIR, name + ".json"), "w") as fh:
        json.dump(model, fh, indent="\t")
        fh.write("\n")


# The sides of the body.

def felted_wool():
    # Dense, matted wool on the sides: dense, gray brown mats of wool with
    # dark gaps cover the high front part of each side.
    mat = Mark("#A08C74")
    dark = Mark("#5E4E3E")
    cells = [(c, r) for c in (1, 2) for r in range(9)] + [(c, r) for c in (3, 4, 5) for r in range(4)]
    for c, r in cells:
        put(dark if (c + 2 * r) % 4 == 0 else mat, body_side(c, r))
    return [mat, dark]


def burr_wool():
    # Burrs in the wool of the sides: dark green burrs with brown spines
    # stick in tangled, gray brown wool on the high back part of each side.
    burr = Mark("#3A5A18")
    spine = Mark("#6A4A20")
    tangle = Mark("#A8967C")
    cells = [(c, r) for c in (1, 2) for r in range(9, 18)] + [(c, r) for c in (3, 4, 5) for r in range(14, 18)]
    for c, r in cells:
        k = (c + 2 * r) % 4
        put(burr if k == 0 else spine if k == 1 else tangle, body_side(c, r))
    return [burr, spine, tangle]


def dodge_step():
    # Zigzag marks on the sides: a dark brown zigzag line with a pale edge
    # runs along the low part of the front half of each side.
    dark = Mark("#7A5E44")
    pale = Mark("#F0E4CC")
    for r in range(9):
        top = 6 + (r % 4 if r % 4 < 2 else 4 - r % 4)
        for c in range(6, 10):
            if c == top or c == top + 1:
                put(dark, body_side(c, r))
            else:
                put(pale, body_side(c, r))
    return [dark, pale]


def close_caravan():
    # Thick wool on the flanks: thick, tan locks of wool with dark curls in
    # rows cover the low part of the back half of each side.
    wool = Mark("#B89870")
    curl = Mark("#6E5640")
    for c in range(6, 10):
        for r in range(9, 18):
            put(curl if (r + (c % 2) * 2) % 4 == 0 else wool, body_side(c, r))
    return [wool, curl]


# The chest and the rump.

def spit_spray():
    # A dark patch on the chest: a round, dark brown patch with a darker middle
    # fills the chest.
    dark = Mark("#6A5240", alpha=215)
    black = Mark("#43332A", alpha=225)
    for c in range(12):
        for r in range(10):
            d = ((c - 5.5) / 6) ** 2 + ((r - 4.5) / 5) ** 2
            if d <= 0.35:
                black.put(chest(c, r)[0])
            elif d <= 1.0:
                dark.put(chest(c, r)[0])
    return [dark, black]


def damp_wool():
    # Wet, dark wool on the rump: the wool of the rump is wet and dark tan,
    # with darker streaks where the water runs down.
    wet = Mark("#BCAC8A")
    dark = Mark("#A08E70")
    for c in range(12):
        for r in range(7):
            (dark if c % 3 == 1 or noise100(c, r, 4201) < 15 else wet).put(rump(c, r)[0])
    return [wet, dark]


# The legs.

def steady_legs():
    # Thick, gray legs: the high part of the legs is thick, gray wool.
    gray = Mark("#8A8A8E")
    dark = Mark("#5A5A60")
    put(dark, leg_row(2))
    put(gray, leg_row(3))
    return [gray, dark]


def snow_trek():
    # White, furry legs: white, furry tufts cover rows 4 and 5 of the legs,
    # with pale gray tips at uneven places. Under the tufts, row 6 has a
    # gray shadow in places, so that the tufts also read on a pale coat.
    white = Mark("#F4F2EE")
    gray = Mark("#C8CCD4")
    shadow = Mark("#7E7A76", alpha=190)
    for x, y in leg_row(4) + leg_row(5):
        (gray if noise100(x, y, 8201) < 30 else white).put((x, y))
    for x, y in leg_row(6):
        if noise100(x, y, 8202) < 60:
            shadow.put((x, y), 200 + noise100(x, y, 8203) * 55 // 100)
    return [white, gray, shadow]


def fleet_hooves():
    # Pale stripes on the legs: pale cream stripes with a brown edge cross
    # rows 6 and 7 of the legs.
    pale = Mark("#FFF4DC")
    brown = Mark("#7A5A3A")
    put(pale, leg_row(6))
    put(brown, leg_row(7))
    return [pale, brown]


def cliff_spring():
    # Strong legs with dark bands: two dark brown bands cross rows 8 and 9 of the
    # legs.
    dark = Mark("#7A6048")
    put(dark, leg_row(8))
    put(dark, leg_row(9))
    return [dark]


def kick_back():
    # Dark, hard hooves: tall, dark brown hooves with pale cracks cover rows
    # 10 and 11 of the legs.
    hoof = Mark("#6A5444")
    crack = Mark("#B89A78")
    for x, y in leg_row(10) + leg_row(11):
        (crack if (x + 2 * y) % 5 == 0 else hoof).put((x, y))
    return [hoof, crack]


def heavy_load():
    # Dark hooves: the low rows of the legs and the soles are dark hooves.
    dark = Mark("#4A3E36")
    gray = Mark("#6E6258")
    put(gray, leg_row(12))
    put(dark, leg_row(13))
    put(dark, LEG_BOTTOM)
    return [dark, gray]


GENES = {
    "acid_spit": acid_spit, "rapid_spit": rapid_spit, "far_spit": far_spit, "spit_spray": spit_spray,
    "blinding_spit": blinding_spit, "rally_spit": rally_spit,
    "caravan_call": caravan_call, "old_feud": old_feud, "bad_mood": bad_mood, "herd_pride": herd_pride,
    "lead_llama": lead_llama, "close_caravan": close_caravan,
    "thick_wool": thick_wool, "felted_wool": felted_wool, "damp_wool": damp_wool, "frost_wool": frost_wool,
    "burr_wool": burr_wool, "packed_wool": packed_wool,
    "big_frame": big_frame, "steady_legs": steady_legs, "heavy_load": heavy_load, "trail_rest": trail_rest,
    "stubborn": stubborn, "snow_trek": snow_trek,
    "fleet_hooves": fleet_hooves, "cliff_spring": cliff_spring, "dodge_step": dodge_step,
    "kick_back": kick_back, "peak_runner": peak_runner, "retreat_spit": retreat_spit,
}

MODEL_GENES = {
    "thick_wool": (thick_wool_model, "thick_wool_tufts"),
}


if __name__ == "__main__":
    write_all(GENES, MODEL_GENES, REGION_MAP, label="llama genes",
              texture="assets/minecraft/textures/entity/llama/llama_creamy.png", fur=tuple(GENES))
