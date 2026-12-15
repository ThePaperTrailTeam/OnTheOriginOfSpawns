# Notebook chapters of milestones 6 to 12

This document is the index of the new notebook chapters. Each chapter has
its own file in this folder. [notebook.md](../notebook.md) gives the book,
and [notebook-art-layout.md](../notebook-art-layout.md) gives the sizes.

## Voice

- The text is the field notes of a naturalist: warm, short, and plain.
- The notes use "I" for the writer, and the present tense.
- One sentence says one thing. A note has 3 sentences at most.
- The notes do not explain the game rules with numbers when a picture shows
  them. A number shows only where the player needs it to act.
- No em-dash and no emoji. The text follows ASD-STE100.

## Ribbons

The book has 5 ribbons now. These chapters add 5 more, so the book has 10.

| n | Ribbon | Lang key | Tabs | File |
|---|---|---|---|---|
| 0 | Contents | `chapter.contents` | | [notebook.md](../notebook.md) |
| 1 | Species | `chapter.species` | Genes, Families, History, Tree | [notebook.md](../notebook.md) |
| 2 | Player | `chapter.player` | | [player.md](../player.md) |
| 3 | Convergence | `chapter.convergence` | | [notebook.md](../notebook.md) |
| 4 | Records | `chapter.records` | | [notebook.md](../notebook.md) |
| 5 | World | `chapter.world` | History, Arms races, Red Queen, Parasites | [world-history.md](world-history.md), [events.md](events.md), [arms-races.md](arms-races.md), [red-queen.md](red-queen.md), [parasites.md](parasites.md) |
| 6 | Breeding | `chapter.breeding` | Pedigree, Family Tree | [pedigree.md](pedigree.md), [family-tree.md](family-tree.md) |
| 7 | Lineage | `chapter.lineage` | One tab for each boss | [boss-lineage.md](boss-lineage.md) |
| 8 | Voyage | `chapter.voyage` | Galapagos, Finches | [galapagos-finches.md](galapagos-finches.md) |
| 9 | Fossils | `chapter.fossils` | | [fossil-record.md](fossil-record.md) |

- All lang keys in these files start with `screen.originofspawns.notebook.`,
  unless the key starts with `message.`, `biome_category.`, or `species.`,
  or the table marks it "(full key)". The tables write only the rest of the
  key.
- The ribbons go at x = 24 + 13 x n, as now. The tenth ribbon ends at
  x = 150, before the fold at 178.
- A ribbon shows only when its chapter has at least one page that the
  player unlocked. The other ribbons keep their place, so a ribbon never
  moves.
- The title of a chapter sits on its own line under the ribbon row, never
  next to the ribbons. See "Chapter titles" in
  [notebook-art-layout.md](../notebook-art-layout.md).
- The Modeller makes `ribbon_<chapter>.png` and `ribbon_<chapter>_open.png`
  for world, breeding, lineage, voyage, and fossils.

## Grids

- Each page grid is the content area of one page: 152 x 188 pixels.
- One grid row is one text line: 9 pixels. A page has 20 rows, 0 to 19.
- One grid column is about 6 pixels, the width of a vanilla letter. A page
  has 25 columns.
- The left page is on the left of the grid, and the right page is on the
  right, with `||` for the fold.
- A box of `#` is a picture: a face, a chart, a tree, or a sketch.

## Key names

- The species History tab already uses the keys `history.*`. The World
  history uses `world_history.*`, so the two do not clash.
- A key with `%s` takes values in order. A key with `%1$s` and `%2$s` names
  the order, so a translation can move the values.
