# Fossils

This document defines the fossil record, the fossil items, and where they
generate.
[milestone-10.md](../milestone-10.md) gives the rules.
[milestone-7-events.md](../milestone-7-events.md) gives the events that
leave fossils.
All values are first drafts. The beta stage balances them.

A fossil is an item. It holds one mob of the past: its species, its genes,
its family, its category, and the day it lived. A player digs it up with a
brush, shows it in a display case, reads it in a sequencer, and brings it
back in the lab.

## The fossil record

- The world save keeps a fossil record for each species and each category.
- A record entry holds: the species, the category, the day, the kind, the 5
  genes, the family, and the variant.
- These events make an entry:

| Event | Kind of entry |
|---|---|
| Day 0, when the world starts | Common |
| Each 5 days, at dawn | Common |
| A species goes extinct in a category | Last |
| A mass extinction strikes a category | Boundary, one for each species of the category |

- The typical mob of an entry: it takes the 5 genes with the highest
  frequency in the pool, from the genes at 10% or more. Its family comes
  from these genes, by the family rules. Its variant is the most common
  variant of the category.
- The record keeps at most 40 entries for each species and category.
  When a new entry comes and 40 are there, the record removes the second
  oldest Common entry. It keeps the Day 0 entry, and each Last and Boundary
  entry.
- Thus, a world of 500 days keeps about 40 entries for each pair, and the
  save stays small.
- Local pools do not make entries. The Galapagos is the one exception: each
  isle makes an entry each 5 days, with the category name "Galapagos".

## Fossil kinds

| Kind | Name | From | Look |
|---|---|---|---|
| Fossil | "Zombie Fossil" | A Common entry | The species outline in bone on a slab of stone |
| Lost fossil | "Lost Zombie Fossil", in gold | Any entry whose family is lost today | The same, with a gold name |
| Last fossil | "Last Zombie Fossil" | A Last entry | The outline on a slab of dark stone, with a crack |
| Boundary fossil | "Boundary Zombie Fossil" | A Boundary entry | The outline on a slab of stone with a thin black layer across it |

- "Lost" is a state, not an entry. A Common, Last, or Boundary fossil is
  lost when no gene of its major family is at 5% or more in the pool of its
  category today, or when its species is extinct there today. The game
  checks this when a player looks at the tooltip, when the fossil goes in a
  case, and when it goes in the lab.
- The black layer of the Boundary fossil is the ash of the mass extinction.
  Real rocks keep such a layer at the end of the age of the dinosaurs.
- A Boss fossil is possible from a Common entry of a boss. The lab does not
  revive it.

## Where fossils generate

A fossil is not a block. It is a result of brushing suspicious sand or
suspicious gravel.

### In the vanilla suspicious blocks

- These vanilla archaeology loot tables get a fossil, with a chance of 1 in 8
  (12.5%). When the fossil wins, it takes the place of the vanilla item:

| Loot table | Block | Where |
|---|---|---|
| `archaeology/desert_pyramid` | Suspicious sand | Desert pyramids |
| `archaeology/desert_well` | Suspicious sand | Desert wells |
| `archaeology/trail_ruins_common` | Suspicious gravel | Trail ruins |
| `archaeology/ocean_ruin_warm` | Suspicious sand | Warm ocean ruins |
| `archaeology/ocean_ruin_cold` | Suspicious gravel | Cold ocean ruins |

- The mod adds the fossil to these tables with a loot modifier. It does not
  replace the vanilla files.

### In new fossil beds

- A new worldgen feature, the fossil bed, places suspicious sand or gravel in
  deserts, beaches, and rivers. The archaeology table of a fossil bed is
  `originofspawns:archaeology/fossil_bed`. Its result is always a fossil.

| Biome | Block | Depth under the surface | Count |
|---|---|---|---|
| Desert, badlands | Suspicious sand | 2 to 12 blocks, in the sand and sandstone | 1 bed in 6 chunks, 2 to 4 blocks in each bed |
| Beach, snowy beach | Suspicious sand | 1 to 4 blocks | 1 bed in 8 chunks, 1 to 3 blocks |
| River, frozen river | Suspicious gravel | In the river bed, 0 to 2 blocks under the floor | 1 bed in 6 chunks, 1 to 3 blocks |
| Near a vanilla fossil | Suspicious gravel | Next to the bones, under ground | 2 to 4 blocks round each vanilla fossil |

- A bed replaces only sand, sandstone, gravel, or stone that has a solid
  block on each side. Thus, a bed does not float.
- The vanilla fossils of bone blocks are deep in deserts and swamps. The beds
  next to them give the oldest fossils, by the depth rule below.

### Depth and age

- The fossil comes from the record of the category of its place.
- When a player brushes the block, the game picks one entry of that record. The
  depth sets the weight of each entry by its age:

| Y level of the block | Weight of the oldest third | Middle third | Newest third |
|---|---|---|---|
| 50 or more | 1 | 2 | 5 |
| 0 to 49 | 2 | 4 | 2 |
| Under 0 | 5 | 2 | 1 |

- Each Last entry and each Boundary entry has 2 times the weight of a Common
  entry in its third.
- The species of the fossil: first the game picks a species of the category
  at random, with the weight of its spawn weight. Then it picks the entry.
- A record with only the Day 0 entry gives that entry.
- The game picks the fossil when a player brushes the block, not when the world
  generates. Thus, a bed in a new chunk gives fossils of the record as it is
  now.

## What the player reads

### Hover text

| Line | Text | Example |
|---|---|---|
| 1 | The name of the kind, in gold when lost | Lost Zombie Fossil |
| 2 | The family | Stalker family |
| 3 | The day and the category | Day 34, the hot biomes |
| 4 | Only when sequenced: the 5 genes | Cinder, Fuse Hiss, and 3 more |
| 5 | Only when it is Last or Boundary | "The last of its kind here" or "From a mass extinction" |

- Before a sequencer reads it, the fossil shows its family but not its genes.
- With the notebook in the off hand, line 2 also shows the tier: "Stalker
  family, pure".

### In the notebook

- Each fossil that the player picks up adds a point to the chart of its
  species page: the family of the fossil at its day. The chart of change over
  time thus gets points from before the player came.
- A sequenced fossil adds its genes to the gene pages as "seen".
- A lost fossil adds a line to the species page: "A lost family: Stalkers of
  the hot biomes, last seen on day 34."

## Trades

- The curator buys a Fossil for 2 emeralds, a Last or Boundary fossil for 4,
  and a lost fossil for 6. See [museum.md](../structures/museum.md).

## Item data

| Component | Content |
|---|---|
| `originofspawns:fossil` | Species, category, day, kind, the 5 genes, family, variant, and the `sequenced` mark |

- Two fossils stack only when all their data is the same. The stack size is
  16.
- The icon: code draws one icon for each species, as
  [milestone-10.md](../milestone-10.md) says. See
  [milestone-10-art.md](../art/milestone-10-art.md).
