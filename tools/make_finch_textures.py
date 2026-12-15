"""Make the 5 feather textures of the finch, from design/species/finch.md.

Usage: python3 tools/make_finch_textures.py (from the root of the repository)

The script writes textures/entity/finch/<variant>.png, 32x32, for the
variants sooty, brown, streaked, olive, and pale. The boxes are at the UV of
the finch model (make_finch_model.py). The adult and the baby use the same
texture: the baby body has its own box.

The look keeps to the vanilla birds:
- Each area has a soft noise of value, as the parrot and the chicken have.
- The back and the head are darker. The sides go to the belly color at
  their low row. The breast and the belly have the belly color.
- The wings are darker than the back, with pale feather edges at uneven
  places. The tail is the darkest part.
- The eye is 1 black pixel in the middle row of each side of the head, one
  pixel back from the front.
- The Streaked variant has 1-pixel dark streaks along the breast and the
  back, with a gap of 1 pixel between them. The streaks break at uneven
  places, so that they are not clean bars.
- The beaks have the same colors in each texture: the color comes from the
  beak, not from the variant.
This script needs Pillow.
"""
import os

from PIL import Image

from bred_marks import Box
from make_finch_model import (BODY, CACTUS_SHAFT, CACTUS_TIP, GROUND_BASE, GROUND_TIP, HEAD,
                              LARGE_BASE, LARGE_TIP, LEG, TAIL, TREE_BASE, TREE_HOOK, VAMPIRE_BASE,
                              VAMPIRE_NEEDLE, WARBLER_SHAFT, WING)
from make_gene_marks import noise100

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/originofspawns/textures/entity/finch")
FACES = ("top", "bottom", "right", "front", "left", "back")

# The colors of each variant: head, back, belly, wing, wing edge, tail.
VARIANTS = {
    "sooty": ("#2C2927", "#302C2A", "#4C4947", "#252220", "#45403B", "#1D1B1A"),
    "brown": ("#6C4E36", "#6A4B33", "#D2B98F", "#4C3625", "#8E6D4C", "#3C2B1D"),
    "streaked": ("#6E5139", "#6C4E36", "#BC9F78", "#4E3827", "#91704F", "#3E2D1F"),
    "olive": ("#676D3E", "#656C3C", "#C9C59B", "#484E2F", "#878C5A", "#3C4027"),
    "pale": ("#B3ADA1", "#B8B2A6", "#EDE9E1", "#99938A", "#D3CCC0", "#87827A"),
}
STREAK = "#33241A"
LEGS = "#3E3634"
EYE = "#0A0A0A"
EYE_RING = "#A39C90"


def rgb(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5))


def mix(a, b, t):
    return tuple(round(a[n] + (b[n] - a[n]) * t) for n in range(3))


def shade(color, x, y, seed, spread=0.14):
    """Return the color with a soft noise of value, as the vanilla birds have."""
    k = 1 + spread * (noise100(x, y, seed) - 50) / 100
    return tuple(max(0, min(255, round(c * k))) for c in color)


class Painter:
    def __init__(self, seed):
        self.im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
        self.seed = seed

    def put(self, x, y, color, spread=0.14):
        self.im.putpixel((x, y), shade(color, x, y, self.seed, spread) + (255,))

    def face(self, box, face, color_at, spread=0.14):
        """Paint a face. color_at(col, row, w, h) gives the color of each pixel."""
        x0, y0, w, h = box.faces[face]
        w, h = max(1, int(w + 0.99)), max(1, int(h + 0.99))
        for r in range(h):
            for c in range(w):
                self.put(x0 + c, y0 + r, color_at(c, r, w, h), spread)


def box(spec):
    u, v, w, h, d = spec
    # A thin part (0.5 pixel) takes a whole pixel of the texture.
    return Box(u, v, max(1, w), max(1, h), max(1, d))


def paint_bird(p, name):
    head, back, belly, wing, edge, tail = (rgb(c) for c in VARIANTS[name])
    streaked = name == "streaked"
    # The chin of the sooty finch stays dark: its head is black.
    chin = head if name == "sooty" else mix(head, belly, 0.45)

    hb = box(HEAD)
    p.face(hb, "top", lambda c, r, w, h: mix(head, back, 0.3))
    p.face(hb, "back", lambda c, r, w, h: head)
    p.face(hb, "bottom", lambda c, r, w, h: chin)
    p.face(hb, "front", lambda c, r, w, h: chin if r == 2 else head)
    for f in ("right", "left"):
        p.face(hb, f, lambda c, r, w, h: chin if r == 2 else head)
    # The eye: the middle row, one pixel back from the front.
    for x, y in hb.side(1, 1):
        p.put(x, y, rgb(EYE), 0.0)
    if name == "sooty":
        # A black eye does not read on a black head. A thin pale ring of
        # bare skin goes round it. It is palest above and behind the eye,
        # faint below and in front, so it is not a clean cross. The noise
        # sets how pale each pixel is.
        ring = rgb(EYE_RING)
        for (c, r), base in (((1, 0), 0.8), ((2, 1), 0.75), ((2, 0), 0.4), ((1, 2), 0.5), ((0, 1), 0.3)):
            for x, y in hb.side(c, r):
                t = base + 0.3 * (noise100(x, y, 9401) - 50) / 100
                p.put(x, y, mix(head, ring, t), 0.18)

    for spec in (BODY,):
        bb = box(spec)

        def side(c, r, w, h):
            return back if r == 0 else mix(back, belly, 0.55) if r == 1 else belly

        p.face(bb, "top", lambda c, r, w, h: back)
        p.face(bb, "back", lambda c, r, w, h: back if r < 2 else mix(back, belly, 0.5))
        p.face(bb, "bottom", lambda c, r, w, h: belly)
        p.face(bb, "front", lambda c, r, w, h: mix(chin, belly, 0.5) if r == 0 else belly)
        for f in ("right", "left"):
            p.face(bb, f, side)
        if streaked:
            streak = rgb(STREAK)
            # Along the back: columns 0 and 2 of the top, which runs from the
            # back (row 0) to the front. Along the breast and the belly:
            # columns 0 and 2 of the front and of the bottom. Each streak
            # breaks at uneven places.
            for f, cols in (("top", (0, 2)), ("bottom", (0, 2)), ("front", (0, 2))):
                x0, y0, w, h = bb.faces[f]
                for c in cols:
                    for r in range(h):
                        if f == "front" and r == 0:
                            continue
                        if noise100(x0 + c, y0 + r, 9101) < 72:
                            p.put(x0 + c, y0 + r, mix(streak, back if f == "top" else belly, 0.15), 0.2)
            # The flanks: short streaks on the low row of the sides.
            for f in ("right", "left"):
                x0, y0, w, h = bb.faces[f]
                for c in range(0, w, 2):
                    if noise100(x0 + c, y0, 9102) < 65:
                        p.put(x0 + c, y0 + 2, mix(streak, belly, 0.25), 0.2)

    # The wings: the coverts in the top row, the flight feathers in the low
    # row. Pale edges sit on some flight feathers, at uneven places.
    wb = box(WING)

    def wing_side(c, r, w, h):
        if r == 0:
            return mix(back, wing, 0.5)
        return edge if noise100(c, r, 9201 + len(VARIANTS[name][0])) < 35 else wing

    for f in FACES:
        p.face(wb, f, wing_side if f in ("right", "left") else (lambda c, r, w, h: wing))

    tb = box(TAIL)
    for f in FACES:
        p.face(tb, f, lambda c, r, w, h: tail)
    # A paler edge at the end of the tail feathers, broken.
    x0, y0, w, h = tb.faces["top"]
    for c in range(w):
        if noise100(c, 0, 9301) < 60:
            p.put(x0 + c, y0, mix(tail, edge, 0.5))

    lb = box(LEG)
    for f in FACES:
        p.face(lb, f, lambda c, r, w, h: rgb(LEGS))


def paint_beaks(p):
    """The beaks have the same colors on each variant."""

    def solid(spec, color, spread=0.12):
        b = box(spec)
        for f in FACES:
            p.face(b, f, lambda c, r, w, h: rgb(color), spread)
        return b

    def tip(b, color):
        # The front pixel of a shaft, on each face: the front face, the front
        # column of the sides, the front row of the top (its last row), and
        # the front row of the bottom (its first row).
        p.face(b, "front", lambda c, r, w, h: rgb(color))
        for x, y in b.side(0, 0) + [b.at("top", 0, b.d - 1), b.at("bottom", 0, 0)]:
            p.put(x, y, rgb(color))

    # Ground Beak: dark gray, with a pale tip.
    solid(GROUND_BASE, "#47423E")
    solid(GROUND_TIP, "#CEC5B3")
    # Large Ground Beak: black, with a pale shine along the top.
    for spec in (LARGE_BASE, LARGE_TIP):
        b = solid(spec, "#1C1A19")
        p.face(b, "top", lambda c, r, w, h: rgb("#A09D98"))
        for f in ("right", "left", "front"):
            x0, y0, w, h = b.faces[f]
            for c in range(w):
                p.put(x0 + c, y0, rgb("#64615D"))
    # Cactus Beak: black, the tip in the same black.
    solid(CACTUS_SHAFT, "#1F1D1C")
    solid(CACTUS_TIP, "#1F1D1C")
    # Warbler Beak: pale brown, with a dark tip pixel.
    b = solid(WARBLER_SHAFT, "#B8986C")
    tip(b, "#4A3626")
    # Tree Beak: gray horn, with a dark hook.
    solid(TREE_BASE, "#8E877A")
    solid(TREE_HOOK, "#2C2826")
    # Vampire Beak: a black base, and a needle with a pale gray point.
    solid(VAMPIRE_BASE, "#181615")
    b = solid(VAMPIRE_NEEDLE, "#2A2826")
    tip(b, "#D2D2CE")


def main():
    os.makedirs(OUT, exist_ok=True)
    for n, name in enumerate(VARIANTS):
        p = Painter(9000 + n)
        paint_bird(p, name)
        # The beaks have one noise for all the variants.
        p.seed = 8999
        paint_beaks(p)
        path = os.path.join(OUT, name + ".png")
        p.im.save(path)
        print(path)


if __name__ == "__main__":
    main()
