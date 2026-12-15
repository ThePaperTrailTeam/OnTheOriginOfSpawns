"""Make the gene visuals of the nautilus, from design/species/nautilus.md.

Usage: python3 tools/make_nautilus_marks.py (from the root of the
repository)

The nautilus texture is 128x128, and it uses the nautilus region map. The
baby has its own model and shows no marks. The saddle and the nautilus
armor draw over the marks. No mark goes on the mouth. The parts
(make_zombie_nautilus_region_map.py gives the uv of each part):
- the shell: a high cube with the whorl on its sides, and a low cube under
  it. The vanilla texture draws red bands on the cream shell. The script
  finds the band pixels by their color. The back face of the high cube
  (the +z end) is the front edge of the shell, over the soft body.
- the soft body, under the front of the shell. The eye is on each side, at
  (7, 70) and (8, 70) on the right side and at (29, 70) and (30, 70) on the
  left side. The script draws rings round the eye by their distance from
  it.
Each gene keeps to its own zone, so that the marks stack:
- The shell. Ram Jet has the front edge. Guard Charge has stripes across
  the top. Thick Whorl has the middle of the whorl on the sides of the high
  cube, and Deep Chambers thin lines across the red bands round the whorl and
  between the stripes of Guard Charge. Armor Fit has the low row of
  the high cube and the high rows of the low cube. Pearl Shell has the other
  rows of the sides of the low cube and its bottom.
- The soft body. Lantern Eye has the ring next to the eye, Grudge Charge the
  next ring, Bubble Ring spots on the next ring, and Puffer Bane bands
  farther out. Jet Siphon has the low rows of the sides. Quick Jet has bands
  across the top, and on row 0 of the sides.
- From the side, Ram Jet also has the front column of the sides of the high
  cube, where it does not cross the lines of Deep Chambers.
Float Shell, Abyss Shell, and Lingering Breath change the color of a whole
part. They go under the marks of the other genes (order -1): the top of the
shell, the bands of the shell, and the soft body.
This script needs Pillow.
"""
from bred_marks import Box, Mark, noise100, put, vary, write_species
from make_gene_marks import vanilla

REGION_MAP = "originofspawns:textures/region/nautilus.png"
PATH = "assets/minecraft/textures/entity/nautilus/nautilus.png"
TEXTURES = [PATH]

HIGH = Box(0, 0, 14, 10, 16)
LOW = Box(0, 26, 14, 8, 20)
BODY = Box(0, 54, 10, 8, 14)
EYES = ((7.5, 70), (29.5, 70))
SIDES = ("right", "left")

DARK = "#3A1E1A"
PALE = "#F4ECDC"
BRIGHT = "#FFF8EC"
DEEP_RED = "#6A1018"


def opaque(cells):
    tex = vanilla(PATH)
    return [p for p in cells if tex.getpixel(p)[3]]


def shell_cells():
    return opaque(HIGH.cells() + LOW.cells())


def band(p):
    r, g, b, a = vanilla(PATH).getpixel(p)
    return a and r > g + 60


def body_sides():
    return opaque(BODY.cells(SIDES))


def ring(lo, hi):
    """The pixels of the sides of the body at a distance from lo to hi from an eye."""
    out = []
    for x, y in body_sides():
        d = min(max(abs(x - ex), abs(y - ey)) for ex, ey in EYES)
        if lo <= d <= hi and (x, y) not in ((7, 70), (8, 70), (29, 70), (30, 70)):
            out.append((x, y))
    return out


# The Siphoner genes.

def jet_siphon():
    # A pale rim on the low side of the body: the low rows of the sides of
    # the body are pale.
    pale = Mark(PALE, alpha=210)
    put(pale, [p for p in body_sides() if p[1] >= 74])
    return [pale]


def quick_jet():
    # Dark bands across the soft body: dark bands cross the top of the body.
    band_mark = Mark(DARK, alpha=190)
    x0, y0, w, h = BODY.faces["top"]
    put(band_mark, opaque([(x0 + c, y0 + r) for c in range(w) for r in (2, 5, 8, 11)]))
    # The bands go on down the high row of the sides of the body.
    rim = set(ring(2, 2))
    put(band_mark, opaque([p for c in (2, 5, 8, 11) for p in BODY.side(c, 0, "back") if p not in rim]))
    return [band_mark]


def ram_jet():
    # A dark front edge of the shell: the rim of the front edge of the shell,
    # over the soft body, is dark.
    # The dark is worn: it breaks up, and it is softer on the low rows.
    dark = Mark(DARK, alpha=190)
    soft_dark = Mark(DARK, alpha=105)
    x0, y0, w, h = HIGH.faces["back"]
    for c in range(w):
        for r in range(h):
            if r < 2 or c in (0, w - 1):
                n = noise100(c, r, 3401)
                if n < 85:
                    put(dark if n < 60 and (r < 2 or r < h // 2) else soft_dark, opaque([(x0 + c, y0 + r)]))
    # From the side, the dark edge shows on the front column of the sides of
    # the shell, over the soft body.
    # The lines of Deep Chambers and the low row of Armor Fit stay theirs.
    taken = {p for m in deep_chambers() + armor_fit() for p in m.pixels}
    put(dark, opaque([p for r in range(9) for p in HIGH.side(0, r, "back") if p not in taken]))
    return [vary(dark, 0.3, 3402), soft_dark]


# The Chamberer genes.

def deep_chambers():
    # Many thin, pale lines of the chambers: thin, pale lines cross the red
    # bands on the sides and the top of the high cube, as the walls of the
    # chambers inside.
    line = Mark(PALE, alpha=200)
    for face in SIDES:
        x0, y0, w, h = HIGH.faces[face]
        cells = [(x0 + c, y0 + r) for c in (0, 2, 13, 15) for r in range(9)]
        put(line, [p for p in opaque(cells) if band(p)])
    x0, y0, w, h = HIGH.faces["top"]
    cells = [(x0 + c, y0 + r) for c in range(0, w, 3) for r in range(h) if r not in (3, 4, 5, 10, 11, 12)]
    put(line, [p for p in opaque(cells) if band(p)])
    return [line]


def float_shell():
    # A pale, light top of the shell: the top of the shell is pale.
    pale = Mark(PALE, alpha=160, order=-1)
    put(pale, opaque(HIGH.cells("top")))
    return [pale]


def abyss_shell():
    # Dark blue-gray bands: the red bands of the shell are dark blue gray.
    blue = Mark("#3E4E62", alpha=200, order=-1)
    put(blue, [p for p in shell_cells() if band(p)])
    return [blue]


# The Breathgiver genes.

def lingering_breath():
    # A pale, soft body: the soft body is pale.
    pale = Mark("#F0C8B8", alpha=150, order=-1)
    put(pale, opaque(BODY.cells()))
    return [pale]


def bubble_ring():
    # Pale spots round the eye: small, pale spots lie round each eye, a
    # little out from it.
    spot = Mark(BRIGHT, alpha=235)
    put(spot, [p for p in ring(3, 3) if noise100(p[0], p[1], 3101) < 85])
    return [spot]


def lantern_eye():
    # A bright, pale ring round the eye: a bright, pale ring lies next to
    # each eye.
    ring_mark = Mark("#FFF4D0", alpha=225)
    put(ring_mark, ring(0, 1))
    return [ring_mark]


# The Pufferhunter genes.

def puffer_bane():
    # Dark bands near the eye: dark bands run down the sides of the body,
    # out past the rings round the eye.
    dark = Mark(DARK, alpha=200)
    put(dark, [p for p in ring(4, 9) if p[0] % 3 == 0 and p[1] < 74])
    return [dark]


def grudge_charge():
    # A red rim round the eye: a red rim lies round each eye, out past the
    # pale ring of Lantern Eye.
    # A deep red, darker than the red body, so that it reads in value.
    red = Mark(DEEP_RED, alpha=230)
    put(red, ring(2, 2))
    return [red]


def guard_charge():
    # Dark, wide stripes across the shell: wide, dark stripes cross the top
    # of the shell.
    # Each stripe wanders by a row, breaks in places, and has a soft edge.
    dark = Mark(DARK, alpha=170)
    soft_dark = Mark(DARK, alpha=95)
    x0, y0, w, h = HIGH.faces["top"]
    for rows in ((3, 4, 5), (10, 11, 12)):
        for c in range(w):
            shift = 1 if noise100(c // 3, rows[0], 3301) < 30 else 0
            for r in rows:
                n = noise100(c, r, 3302)
                if n < 85:
                    put(dark if r != rows[-1] or n < 50 else soft_dark, opaque([(x0 + c, y0 + r + shift)]))
    soft_dark.pixels = {p: g for p, g in soft_dark.pixels.items() if p not in dark.pixels}
    return [vary(dark, 0.3, 3303), soft_dark]


# The Nacreshell genes.

def pearl_shell():
    # A pearly, pale sheen: a pale sheen with a hint of blue and pink lies
    # on the low part of the shell.
    blue = Mark("#E4EEF4", alpha=180)
    pink = Mark("#F4E4EC", alpha=160)
    cells = opaque([p for f in SIDES for p in LOW.cells(f, rows=range(3, 8))] + LOW.cells("bottom"))
    for x, y in cells:
        (blue if (x + y) % 3 else pink).put((x, y))
    return [blue, pink]


def thick_whorl():
    # A thick, dark whorl at the center: the dark line of the whorl on each
    # side of the shell is darker and one pixel thicker near its middle.
    tex = vanilla(PATH)
    dark = Mark(DARK, alpha=210)
    for face in SIDES:
        x0, y0, w, h = HIGH.faces[face]
        area = [(x0 + c, y0 + r) for c in range(3, 13) for r in range(2, 9)]
        lines = {p for p in area if tex.getpixel(p)[0] < 0xA0}
        thick = {(x + 1, y) for x, y in lines if (x + 1, y) in area}
        put(dark, sorted(lines | thick))
    return [dark]


def armor_fit():
    # Pale, worn marks where the armor sits: pale, worn marks lie along the
    # low row of the high cube and the high rows of the low cube.
    worn = Mark(PALE, alpha=190)
    cells = opaque([p for f in SIDES for p in HIGH.cells(f, rows=[9])]
                   + [p for f in SIDES for p in LOW.cells(f, rows=[0, 1])])
    put(worn, [p for p in cells if noise100(p[0], p[1], 3201) < 70])
    return [worn]


GENES = {
    "jet_siphon": jet_siphon, "quick_jet": quick_jet, "ram_jet": ram_jet,
    "deep_chambers": deep_chambers, "float_shell": float_shell, "abyss_shell": abyss_shell,
    "lingering_breath": lingering_breath, "bubble_ring": bubble_ring, "lantern_eye": lantern_eye,
    "puffer_bane": puffer_bane, "grudge_charge": grudge_charge, "guard_charge": guard_charge,
    "pearl_shell": pearl_shell, "thick_whorl": thick_whorl, "armor_fit": armor_fit,
}


if __name__ == "__main__":
    write_species(GENES, {}, REGION_MAP, TEXTURES, "nautilus genes", depth=0.5,
                  keep=("#FFF4D0", DEEP_RED, "#E4EEF4", "#F4E4EC", BRIGHT))
