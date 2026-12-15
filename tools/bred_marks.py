"""Shared helpers for the gene marks of the bred species of milestone 6.

The bred species have many vanilla variants: cow colors, sheep wool
colors, horse coats, cat breeds, and more. One region map and one set of
marks serve all the variants of a species. So the marks here follow these
rules:
- A mark takes the noise of the mean of the variant textures, not of one
  texture. A pattern of one variant (for example the white patches of the
  temperate cow) does not print on the other variants.
- Most marks have an alpha under 255. The color of the variant then shows
  through, so that a dark mark is dark red on a red mooshroom and dark brown
  on a brown one.

A Box gives the pixels of one cube of a model in the box UV layout of
vanilla. The faces are top, bottom, right, front, left, and back.
This script needs Pillow.
"""
import json
import os

from PIL import Image

from make_gene_marks import MARK_DIR, VISUAL_DIR, Mark, follow, furry, luma, noise100, settle, vanilla, write
from make_region_map import box as box_pixels

ALL = ("top", "bottom", "right", "front", "left", "back")
SIDES = ("right", "front", "left", "back")


class Box:
    """One cube of a model on its texture: uv (u, v) and size w x h x d."""

    def __init__(self, u, v, w, h, d):
        self.u, self.v, self.w, self.h, self.d = u, v, w, h, d
        self.faces = {
            "top": (u + d, v, w, d),
            "bottom": (u + d + w, v, w, d),
            "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h),
            "back": (u + 2 * d + w, v + d, w, h),
        }

    def size(self, face):
        return self.faces[face][2:]

    def at(self, face, col, row):
        x0, y0, w, h = self.faces[face]
        return x0 + col, y0 + row

    def cells(self, faces=ALL, cols=None, rows=None):
        """Return the pixels of the faces, as a list of (x, y). cols and rows limit them."""
        out = []
        for face in (faces,) if isinstance(faces, str) else faces:
            x0, y0, w, h = self.faces[face]
            for row in range(h):
                for col in range(w):
                    if (cols is None or col in cols) and (rows is None or row in rows):
                        out.append((x0 + col, y0 + row))
        return out

    def side(self, col, row, start="front"):
        """Return the pixel of the right side and of the left side at the same place.

        col counts from the edge of the side next to the start face (front or
        back), so the same col is at the same place on the two sides.
        """
        d = self.d
        xr, yr = self.faces["right"][:2]
        xl, _ = self.faces["left"][:2]
        if start == "front":
            return [(xr + d - 1 - col, yr + row), (xl + col, yr + row)]
        return [(xr + col, yr + row), (xl + d - 1 - col, yr + row)]

    def sides(self, cols, rows, start="front"):
        return [p for c in cols for r in rows for p in self.side(c, r, start)]


def put(mark, cells, gray=255):
    """Put the cells on the mark. cells is one pixel (x, y) or a list of pixels."""
    if isinstance(cells, tuple) and len(cells) == 2 and isinstance(cells[0], int):
        cells = [cells]
    mark.put(list(cells), gray)
    return mark


def scatter(marks, cells, share, seed):
    """Put a share (0 to 100) of the cells on the marks, at random.

    With two marks, the second takes a third of the pixels.
    """
    for x, y in cells:
        n = noise100(x, y, seed)
        if n < share:
            (marks[1] if len(marks) > 1 and n < share / 3 else marks[0]).put((x, y))
    return marks


def vary(mark, amount, seed):
    """Give the pixels of a mark an uneven gray, in place, so that it is not a flat area.

    amount is the spread, 0 to 1: a pixel keeps from 1 - amount to 1 of its gray.
    """
    for (x, y), gray in list(mark.pixels.items()):
        k = 1 - amount * noise100(x, y, seed) / 100
        mark.pixels[(x, y)] = max(60, min(255, round(gray * k)))
    return mark


def blob(cc, cr, rc, rr, seed, rough=0.35):
    """Return the (c, r) cells of a round blob with a ragged edge.

    The blob is centered on (cc, cr), with the radii rc and rr. rough is how
    far the edge moves in and out, as a part of the radius.
    """
    out = []
    for c in range(int(cc - rc - 1), int(cc + rc + 2)):
        for r in range(int(cr - rr - 1), int(cr + rr + 2)):
            d = ((c - cc) / rc) ** 2 + ((r - cr) / rr) ** 2
            if d <= 1 + rough * (noise100(c, r, seed) / 50 - 1):
                out.append((c, r))
    return out

def ragged(cells, edge, share, seed):
    """Return the cells without some of the cells in edge, so that the edge is not straight."""
    edge = set(edge)
    return [p for p in cells if p not in edge or noise100(p[0], p[1], seed) < share]


def soft(core, cells, alpha, seed=0, share=100):
    """Make a blend mark of the same tint round a core mark.

    It covers the cells that touch the core and are not in it. Give it a
    lower alpha than the core, so that the edge of the mark is soft.
    """
    have = set(core.pixels)
    ring = Mark(core.tint, alpha=alpha, order=core.order, regions=core.regions, materials=core.materials,
                size=core.size, height=core.height)
    for x, y in cells:
        if (x, y) in have:
            continue
        if any((x + dx, y + dy) in have for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            if noise100(x, y, seed) < share:
                ring.put((x, y))
    return ring


def mean_texture(paths):
    """Return one texture with, at each pixel, the mean color of the variant textures."""
    texs = [vanilla(p) for p in paths]
    w, h = texs[0].size
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for y in range(h):
        for x in range(w):
            cs = [t.getpixel((x, y)) for t in texs if t.size == (w, h) and t.getpixel((x, y))[3]]
            if cs:
                out.putpixel((x, y), tuple(sum(c[i] for c in cs) // len(cs) for i in range(3)) + (255,))
    return out


def changed_pixels(visual):
    from make_gene_marks import touched
    return touched(visual)


def write_species(genes, model_genes, region_map, textures, label, depth=0.5, fur=(), keep=()):
    """Write the visuals and the models of the genes of a species.

    textures are the vanilla variant textures. Each mark goes into the value
    range of their mean texture, and it keeps the noise of that texture with
    the depth. The marks of the genes in fur are drawn as strands of fur. The
    marks with a tint in keep do not move into the value range.
    """
    os.makedirs(MARK_DIR, exist_ok=True)
    # textures can also be a dict: the textures of each target, as
    # {None: [...], "outer": [...]}. A mark on a target other than None
    # keeps its tint, because the color of that layer comes later, as the
    # dye of the wool.
    by_target = textures if isinstance(textures, dict) else {None: textures}
    texs = {target: mean_texture(paths) for target, paths in by_target.items()}
    for make, _ in model_genes.values():
        make()
    models = {gene: "originofspawns:" + name for gene, (_, name) in model_genes.items()}
    for gene, make in genes.items():
        marks = make()
        if gene in fur:
            for n, mark in enumerate(list(marks)):
                if isinstance(mark, Mark):
                    marks += furry(mark, 3000 + 37 * n + len(gene))
        for mark in marks:
            if isinstance(mark, Mark):
                tex = texs.get(mark.target, texs[None])
                if mark.size == 64 and mark.height == 64 and tex.size != (64, 64):
                    # A mark covers the whole texture of the species.
                    mark.size, mark.height = tex.size
                if mark.tint not in keep and mark.target is None:
                    settle(mark, tex)
                follow(mark, tex, depth)
        write(gene, marks, models, region_map)
    owners = {}
    for gene in genes:
        with open(os.path.join(VISUAL_DIR, gene + ".json")) as fh:
            for p in changed_pixels(json.load(fh)):
                owners.setdefault(p, set()).add(gene)
    shared = {}
    for p, at in owners.items():
        if len(at) > 1:
            key = " and ".join(sorted(at))
            shared[key] = shared.get(key, 0) + 1
    print(f"pixels that two or more {label} share:", sum(shared.values()))
    for key, count in sorted(shared.items()):
        print(" ", key + ":", count)


def region_image(width, height, parts, eyes=(), eye_material=3):
    """Return a region map. parts is a list of (Box, rule, material).

    rule(face, row) gives the region id of a pixel. row is None on the top
    and the bottom faces. A later part writes over an earlier part.
    """
    im = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    for b, rule, material in parts:
        for x, y, face, row in box_pixels(b.u, b.v, b.w, b.h, b.d):
            if 0 <= x < width and 0 <= y < height:
                m = eye_material if (x, y) in eyes else material
                im.putpixel((x, y), (rule(face, row), m, 0, 255))
    return im


def leg_rule(height, legs=6, lower=7, feet=8, hoof=1):
    """The region rule of a leg: legs at the top, lower legs under the middle, feet at the low rows."""
    def rule(face, row):
        if face == "bottom" or face != "top" and row >= height - hoof:
            return feet
        if face == "top":
            return legs
        return lower if row >= height // 2 else legs
    return rule


__all__ = ["ALL", "SIDES", "Box", "Mark", "put", "scatter", "ragged", "soft", "mean_texture", "write_species",
           "region_image", "leg_rule", "noise100", "luma"]
