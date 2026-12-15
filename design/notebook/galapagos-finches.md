# Galapagos and finches

The Voyage ribbon has two tabs: Galapagos and Finches. They hold the notes
of milestone 9: [galapagos.md](../structures/galapagos.md),
[finch.md](../species/finch.md), and [beagle.md](../structures/beagle.md).

## Unlock

- The Voyage ribbon shows when one of the two tabs opens.
- The Galapagos tab opens when the player enters an isle of a Galapagos,
  the same moment as the advancement "Geographical Distribution".
- The Finches tab opens when the player sees the first finch: the finch is
  in 16 blocks and in view for 1 second.
- Each beak place on the plate fills when the player sees a finch with that
  beak for the first time.

## Galapagos tab

```
 0 The Galapagos            ||  0 Rock isle 1               |
 1 ------------------------ ||  1 ######################### |
 2 Galapagos near 4120, -880||  2 #  ink map of the isle  # |
 3  Main island             ||  3 #  shape, from above    # |
 4  Rock isle 1           > ||  4 ######################### |
 5  Cactus isle 1           ||  5 Finches here:             |
 6  Scrub isle 1            ||  6 Vampire Finch     62%     |
 7                          ||  7 Large Ground F.   31%     |
 8 Galapagos near -2210, 75 ||  8 Ground Finch       7%     |
 9  Main island             ||  9                           |
10                          || 10 Other pools here:         |
11                          || 11 Turtles, zombies          |
12                          || 12                           |
13                          || 13 Pencil note, 3 lines.     |
14                          || 14                           |
15                          || 15                           |
16 ------------------------ || 16                           |
17 2 Galapagos, 5 isles     || 17                           |
18 seen                     || 18                           |
19 < 1 of 1 >               || 19                           |
```

- Left page: each Galapagos that the player entered, by its center, and its
  isles that the player entered.
- Right page: the selected isle. The map is a small ink outline of the top
  of the isle, from the structure, at 1 pixel for each 2 blocks.
- The finch lines show the beak shares of the local pool of the isle. They
  show only the beaks that the player has seen. The others add up as
  "Others".
- "Other pools here" lists the other species with a local pool on the isle
  that the player observed.
- A click on a finch line opens the Finches tab on that beak.

## Finches tab

```
 0 Finches                  ||  0 Plate: the beaks          |
 1 ------------------------ ||  1 ##########  ##########    |
 2 Ground Finch           > ||  2 # ground #  # large  #    |
 3 Large Ground Finch       ||  3 # 64x40  #  # ground #    |
 4 Cactus Finch             ||  4 ##########  ##########    |
 5 ???                      ||  5   Ground      Large Gr.   |
 6 Tree Finch               ||  6 ##########  ##########    |
 7 ???                      ||  7 # cactus #  # warbler#    |
 8 ------------------------ ||  8 #        #  # (empty)#    |
 9 It feeds on the open     ||  9 ##########  ##########    |
10 ground and cracks seeds. || 10   Cactus      ???         |
11 Lives: plains and        || 11 ##########  ##########    |
12 savannas.                || 12 #  tree  #  # vampire#    |
13                          || 13 #        #  # (empty)#    |
14 Feathers seen: Sooty,    || 14 ##########  ##########    |
15 Brown                    || 15   Tree        ???         |
16                          || 16                           |
17 4 of 6 beaks             || 17 Pencil note, 2 lines.     |
18                          || 18                           |
19                          || 19                           |
```

- Right page: the plate, 2 columns and 3 rows, in the order of
  [finch.md](../species/finch.md). Each place is a head drawing of 64 x 40
  pixels from `textures/gui/notebook/finch/<beak>.png`. An empty place uses
  `finch/empty.png`. The name goes under each drawing.
- The plate is 2 x 64 pixels wide, with a gap of 8 pixels. Each row is 40
  pixels of drawing and 9 pixels of name, so 3 rows are 147 pixels high.
- Left page: the 6 beaks, then the notes of the selected beak: what it eats,
  where it lives, and the feather colors that the player has seen on it.
- At 6 of 6, the plate gets a title in gold ink, and the advancement
  "Variation in a Natural State" comes.

## Text

| Key | en_us |
|---|---|
| `chapter.voyage` | Voyage |
| `tab.galapagos` | Galapagos |
| `tab.finches` | Finches |
| `galapagos.title` | The Galapagos |
| `galapagos.group` | Galapagos near %1$s, %2$s |
| `galapagos.isle.main` | Main island |
| `galapagos.isle.rock` | Rock isle %s |
| `galapagos.isle.cactus` | Cactus isle %s |
| `galapagos.isle.scrub` | Scrub isle %s |
| `galapagos.count` | %1$s Galapagos, %2$s isles seen |
| `galapagos.finches_here` | Finches here: |
| `galapagos.finches_none` | I have seen no finch on this isle yet. |
| `galapagos.others` | Others |
| `galapagos.other_pools` | Other pools here: |
| `galapagos.note.main` | The big island has a little of everything. The finches here are a mix of all the isles. |
| `galapagos.note.rock` | Bare rock and sea birds. Here the finches drink blood. I did not believe it until I saw it. |
| `galapagos.note.cactus` | Each small finch here lives on the cactus. Its beak is long to reach the flowers. |
| `galapagos.note.scrub` | In the low trees, the finches have thin beaks for insects and deep beaks for fruit. |
| `galapagos.note.change` | One kind of bird, and on each isle a different beak. Each isle shapes its own. |
| `finches.title` | Finches |
| `finches.plate` | Plate: the beaks |
| `finches.plate_full` | Plate: the beaks, complete |
| `finches.count` | %s of 6 beaks |
| `finches.unknown` | ??? |
| `finches.feathers` | Feathers seen: %s |
| `finches.lives` | Lives: %s |
| `finches.food.ground_beak` | It feeds on the open ground and cracks seeds. |
| `finches.food.large_ground_beak` | It cracks the hardest seeds with its great beak, and it pulls berries from the bush. |
| `finches.food.cactus_beak` | It sits on the cactus and drinks from its flowers. |
| `finches.food.warbler_beak` | It picks insects from the leaves, as a warbler does. |
| `finches.food.tree_beak` | It eats fruit in the jungle trees. |
| `finches.food.vampire_beak` | It pecks other animals and drinks their blood. |
| `finches.lives.ground_beak` | plains and savannas |
| `finches.lives.large_ground_beak` | windswept hills and stony shores |
| `finches.lives.cactus_beak` | deserts and badlands |
| `finches.lives.warbler_beak` | forests |
| `finches.lives.tree_beak` | jungles |
| `finches.lives.vampire_beak` | the rock isles of the Galapagos, and nowhere else |
| `finches.note.partial` | Each beak fits a food. I am sure that these birds share one ancestor. |
| `finches.note.full` | I see a slow change of beaks in one small group of birds. It is as if one kind came here, and each isle changed it for its own ends. |
| `message.originofspawns.finch.new_beak` | A new beak for my plate: the %s. |

- `finches.note.full` follows Darwin's own remark on the finches in "The
  Voyage of the Beagle" (1845), in plain words. The book is free to use.
- The finch names use the existing gene names of the beaks. The feather
  names use the variant names of [finch.md](../species/finch.md): Sooty,
  Brown, Streaked, Olive, and Pale.
