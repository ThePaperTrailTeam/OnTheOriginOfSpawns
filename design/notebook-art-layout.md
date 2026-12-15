# Notebook art layout

This file gives the size of each part of the notebook art, and the place
where the content starts.
`tools/make_notebook_art.py` makes the parts in
`textures/gui/notebook/`.
The sizes are in GUI pixels at 1 texture pixel for each GUI pixel.

## The parts

| Part | Size | Use |
|---|---|---|
| `book.png` | 84 x 84 | A 9-slice with a border of 10. Tile the middle and the edges. Do not stretch them. |
| `paper.png` | 64 x 64 | The paper of the middle of `book.png`, alone. It tiles. |
| `fold.png` | 12 x 64 | The shadow of the fold, with alpha. Draw it over the full height of the book, and tile it in y. |
| `ribbon_<chapter>.png` | 9 x 26 | A hanging ribbon. The chapters are contents, species, player, convergence, and records. |
| `ribbon_<chapter>_open.png` | 9 x 38 | The ribbon of the open chapter. It hangs lower. |
| `tab.png` | 24 x 14 | A page tab, a 9-slice with a border of 4. Its left side joins the page. |
| `tab_open.png` | 24 x 14 | The tab of the open page. Its paper has the color of the page. |
| `face/<species>.png` | 16 x 16 | The face of a species. |
| `face/unknown/<species>.png` | 16 x 16 | The gray silhouette of a species that the player has not observed. |

- The border of `book.png` has three bands, from the outside in: the
  leather (pixels 0 to 6), the dark seam (pixel 7), and the edge of the
  page stack (pixels 8 and 9).
- The last column of each ribbon is a soft shadow on the page. The first 3
  rows of a ribbon are dark, because the ribbon goes over the top edge of
  the book there.
- The art has no pure black and no pure white, so that it follows
  `design/art-guidelines.md`.

## The book at the default size

The default book is 368 x 224.
The values below have their origin at the top left corner of the book.

| Area | x | y | Width | Height |
|---|---|---|---|---|
| Paper of the two pages | 10 | 10 | 348 | 204 |
| Fold | 178 | 0 | 12 | 224 |
| Left page paper | 10 | 10 | 168 | 204 |
| Right page paper | 190 | 10 | 168 | 204 |
| Left content area | 18 | 18 | 152 | 188 |
| Right content area | 198 | 18 | 152 | 188 |

- The content area has a margin of 8 pixels in the paper of each page.
- For another size, keep the border of 10, the fold of 12 in the middle,
  and the margin of 8. Each page is half of the paper, less half of the
  fold.

## Ribbons and tabs

- The preview puts the ribbons at x = 24 + 13 * n, with n from 0 to 4 in
  the order of the chapters, and at y = -2.
  Thus the dark top of each ribbon covers the top edge of the leather.
- The preview puts the tabs on the outer edge of the right page, at
  x = 350, y = 26 + 18 * n.
  A tab is 24 pixels wide, so it goes 6 pixels past the book.
  The open tab is 28 pixels wide, so it goes 10 pixels past the book.
  Draw the label of a tab on the part over the page.
- The engine can change these places. The parts do not depend on them.

## Chapter titles

- The title of a chapter sits on its own line under the ribbon row. It is
  never next to the ribbons.
- The open ribbon ends at y = 36. The title line starts at y = 38, at the
  left edge of the left content area (x = 18).
- The title has the full width of the left content area: 152 pixels. A
  title never gets cut. A title that is wider than 152 pixels wraps to a
  second line.
- The rest of the left page starts on the line under the title. A page
  Row 0 of a left page grid is this title line. When a left page has
  more rows than fit, the blank rows go first, then the pencil note gets
  fewer lines.
- The right page has no ribbons over it. Its rows do not move.
