# Pedigree

The Pedigree tab of the Breeding ribbon shows the named lines of the player,
as [milestone-6.md](../milestone-6.md) says.

## Unlock

- A line starts when the player puts a name tag on a bred mob of generation
  2 or more. The tab opens with the first line.
- The tab shows only the lines of this player. The Royal Society share
  copies the lines of other notebooks, with the name of the breeder.
- A line stays in the notebook after its mobs die. A dead mob shows its face
  in gray with a small cross.

## Layout

```
 0 Pedigree                 ||  0 The Bluefleece line       |
 1 ------------------------ ||  1 Sheep, generation 4       |
 2 [face] Bluefleece      > ||  2 Trait: [Dense Fleece  v]  |
 3        sheep, gen. 4     ||  3 ######################### |
 4 [face] Swiftfoot         ||  4 #        [4] Bluefleece # |
 5        horse, gen. 2     ||  5 #        /         \    # |
 6 [face] Ironhorn          ||  6 #     [3]           [3] # |
 7        goat, gen. 3      ||  7 #    /   \         /   \# |
 8                          ||  8 #  [2]   [2]     [2] [2]# |
 9                          ||  9 ######################### |
10                          || 10 Gen. 2: 2 of 4 carry it   |
11                          || 11 Gen. 3: 2 of 2 carry it   |
12                          || 12 Gen. 4: it carries it     |
13                          || 13                           |
14                          || 14 Genes of Bluefleece:      |
15                          || 15 Dense Fleece, Piebald,    |
16 ------------------------ || 16 Winter Fleece             |
17 From the Royal Society:  || 17                           |
18 [face] Oakmane, by Alex  || 18 Pencil note, 2 lines.     |
19 < 1 of 1 >               || 19                           |
```

- Left page: the lines of the player, then the shared lines under "From the
  Royal Society". Each entry has the face of the named mob, its line name,
  the species, and its generation.
- Right page: a tree of 3 generations. The named mob is at the top, its
  parents under it, and their parents at the bottom. Each node is the face,
  16 x 16, with the generation number in its corner.
- A node with the selected trait has a gold ink ring. A node without it has
  no ring. A parent from the pool (generation 0) shows as a pencil face.
- A click on a node shows its genes in the lines under the tree.
- The trait menu lists the genes of the named mob. The default is its gene
  with the most carriers in the tree.

## Text

| Key | en_us |
|---|---|
| `chapter.breeding` | Breeding |
| `tab.pedigree` | Pedigree |
| `pedigree.title` | Pedigree |
| `pedigree.empty` | I have no line yet. When I breed a fine animal to the second generation, a name tag starts its line. |
| `pedigree.line` | The %s line |
| `pedigree.entry` | %1$s, gen. %2$s |
| `pedigree.species_generation` | %1$s, generation %2$s |
| `pedigree.trait` | Trait: %s |
| `pedigree.share` | Gen. %1$s: %2$s of %3$s carry it |
| `pedigree.share.self` | Gen. %s: it carries it |
| `pedigree.share.none` | Gen. %s: none carry it |
| `pedigree.genes_of` | Genes of %s: |
| `pedigree.wild_parent` | From the wild |
| `pedigree.dead` | Dead |
| `pedigree.shared` | From the Royal Society: |
| `pedigree.by` | %1$s, by %2$s |
| `pedigree.note.rising` | The trait grows stronger in each generation. Patience is the whole art of the breeder. |
| `pedigree.note.steady` | The trait holds, but it does not spread. I must choose the parents with more care. |
| `pedigree.note.falling` | The trait fades. The wild blood pulls the line back. |
| `message.originofspawns.pedigree.new_line` | A new line starts: the %s line. |

- The note is "rising" when the share of the trait grows from the oldest
  generation to the newest, "falling" when it drops, and "steady" when it
  stays the same.
- A breeder name shows only from the Royal Society share, as the desk
  already shows the owner of a notebook.
