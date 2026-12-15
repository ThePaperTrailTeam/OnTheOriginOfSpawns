# The Galapagos

This document defines the Galapagos island structure.
[milestone-9.md](../milestone-9.md) gives its rules.
[milestone-7.md](../milestone-7.md) gives the rules for local pools.
[species/finch.md](../species/finch.md) gives the finches that live on it.
All values are first drafts. The beta stage balances them.

The Galapagos is a rare group of 3 to 5 small islands in a deep ocean. Each
island has its own local pools, so each island gets its own kind of zombie,
spider, and finch. A Naturalist's camp is on the main island.

## Summary

| Item | Value |
|---|---|
| Biomes | Deep ocean and deep lukewarm ocean |
| Rarity | At most one in 4,000 blocks |
| Isles | 3 to 5: one main island and 2 to 4 small isles |
| Area of the group | At most 160 x 160 blocks |
| Height | The main island rises 14 to 20 blocks above the sea |
| Camp | On the main island, near the beach |
| Advancement | "Galapagos Archipelago", at the first visit |

## Placement

- The structure set uses a random spread with a spacing of 250 chunks and a
  separation of 200 chunks. Thus, at most one Galapagos is in 4,000 blocks.
- The center of the group must be in a deep ocean or a deep lukewarm ocean.
  Each isle must be in an ocean biome. The structure does not change the
  biome.
- The center must be 1,000 blocks or more from the origin of the world
  (x 0, z 0). Structure generation cannot read the world spawn, and the
  world spawn is near the origin. Thus, a new player finds the Beagle first,
  and the Beagle compass leads to the Galapagos.
- The isles do not cover an ocean monument. When a monument is in 80 blocks
  of the center, the structure moves to the next start.

## Layout

The group has one main island in the middle and 2 to 4 isles round it.
Code makes the shape of each isle from noise, so no two isles are the same.

    Top view, not to scale. "~" is the sea.

    ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~
    ~ ~ (rock) ~ ~ ~ ~ ~ ~ (scrub) ~
    ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~
    ~ ~ ~ ~ ~ (  MAIN  ) ~ ~ ~ ~ ~ ~
    ~ ~ ~ ~ ~ (  camp  ) ~ ~ ~ ~ ~ ~
    ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~
    ~ ~ ~ ~ (cactus) ~ ~ ~ ~ ~ ~ ~ ~
    ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~

| Isle | Number | Width | Height above the sea | Distance from the center |
|---|---|---|---|---|
| Main island | 1 | 40 to 48 blocks | 14 to 20 blocks | 0 |
| Rock isle | 1 to 2 | 16 to 24 blocks | 8 to 14 blocks | 45 to 70 blocks |
| Cactus isle | 0 to 2 | 18 to 26 blocks | 3 to 6 blocks | 40 to 70 blocks |
| Scrub isle | 0 to 2 | 18 to 26 blocks | 5 to 9 blocks | 40 to 70 blocks |

- Each group has the main island and one rock isle. The other 1 to 3 isles
  are cactus, scrub, or rock isles, at random. Thus, each Galapagos has the
  Vampire Finch.
- 12 blocks or more of water are between two isles. The widths in the
  table keep this gap inside 160 x 160 blocks. Finches do not fly over
  the sea, so each isle keeps its own finches.
- The isles are at different angles round the center, with 60 degrees or
  more between two isles.
- Each isle is one piece of the structure, with its own bounding box.

## Shape of an isle

Each isle is a mound from the sea floor up. From the bottom to the top:

| Layer | Height | Blocks |
|---|---|---|
| Base | From the sea floor to 4 blocks under the sea | Tuff and basalt, in patches of noise |
| Shelf | From 4 blocks under the sea to the sea level | Sand, with gravel patches. On a rock isle: basalt and tuff |
| Beach | A ring 2 to 4 blocks wide, at the sea level and 1 block above | Sand. On a rock isle: smooth basalt and gravel |
| Low slope | Up to half the height of the isle | Coarse dirt and dirt, under short dry grass and tall dry grass |
| High slope | The upper half of the isle | Tuff, with outcrops of basalt that stand 2 to 4 blocks high |

- The slope of an isle is gentle near the beach and steep near the top.
  A player can walk to the top of each isle with no blocks to place.
- The rock isle has cliffs of 4 to 6 blocks on one side, over the sea.

### The main island

- The main island is a low cone of tuff, as a small old volcano.
- At the top is a crater 7 to 9 blocks wide and 3 blocks deep. Its floor is
  smooth basalt with 3 to 5 magma blocks. Its walls are tuff.
- The low slope has dry grass, 4 to 8 sweet berry bushes, 2 to 3 small
  acacia trees, and 3 to 6 cacti.
- The camp is on a flat part of the low slope, 3 to 6 blocks from the beach,
  on the side that looks away from the other isles.

### The rock isle

- Almost bare: tuff, basalt, smooth basalt, and gravel.
- 2 to 4 sweet berry bushes grow in hollows. 1 to 3 dead bushes.
- Vampire Finches live here.

### The cactus isle

- Low and dry: sand and coarse dirt, with short dry grass.
- A cactus 1 to 3 blocks high on each 30 blocks of the top, with a cactus
  flower on 30% of the cacti. Dead bushes.
- Cactus Finches and Ground Finches live here.

### The scrub isle

- Low trees: small acacia trees with a trunk of 3 to 4 blocks and a flat
  crown of 5 x 5 leaves, and oak bushes of one log and leaves.
- Leaf litter and tall dry grass under the trees.
- Warbler Finches and Tree Finches live here.

## Mobs

- At generation, each isle gets 1 to 2 flocks of finches. Their beaks come
  from the local pool of the isle. See [species/finch.md](../species/finch.md).
- The structure overrides the creature spawns in its pieces: finches with a
  weight of 10 in groups of 3 to 6, and turtles with a weight of 4 in groups
  of 2 to 3. The turtles lay eggs on the beaches.
- Hostile mobs spawn at night with the normal rules.

## Local pools

- Each isle has its own local pool for each species that lives on it.
  The radius of the local pool is the radius of the isle plus 8 blocks.
- A local pool starts when the first mob of its species spawns or dies on
  the isle.
- A local pool starts from the category pool of the biome, with 3 random
  genes raised to 40%. The finch uses its own start table, in
  [species/finch.md](../species/finch.md).
- The local pools of the Galapagos evolve three times faster:
  - Each death raises the gene that counters it by 3 times the normal step.
  - Decay and drift act 3 times as strongly.
- They have no gene flow with the category pools or with the other isles.
- A mob that spawns on an isle takes its genes from the local pool of that
  isle.
- The notebook shows each local pool of the Galapagos with the name of its
  isle, for example "Galapagos, rock isle 1".

## The Naturalist's camp

The camp is a small template that a script makes. It is 11 blocks wide and
9 blocks deep. Its front looks to the sea.

    Top view. The sea is at the bottom.

    . . . . . . . . . . .
    . F w w w w w w F . .
    . w D . . . C . w . .
    . w . . L . . . w B .
    . w . . . . . . w . .
    . F . . . . . . F . .
    . . . . . . . . . . .
    . . R . . O . . . T .
    . . . . . . . . . . .

| Mark | Block |
|---|---|
| F | A spruce fence post, 3 blocks high, a corner of the tent |
| w | The tent: white wool walls, 2 blocks high, with a roof of white wool slopes. The front is open |
| D | The Royal Society desk, with no notebooks in it |
| C | The chest of field notes |
| L | A lantern that hangs from the ridge of the tent |
| B | A barrel of supplies |
| O | A campfire that does not burn |
| R | A rack of 3 spruce fences with 2 flower pots of dead bushes: plant samples |
| T | The broken telescope |

### The tent

- The tent is 8 blocks wide, 5 blocks deep, and 4 blocks high.
- A ridge of stripped spruce logs runs along the top, from front to back.
- The roof is white wool stairs on both sides of the ridge. 2 blocks of the
  roof are gone, as if the wind took them.
- The floor is spruce planks, with a brown carpet in the middle.
- A sign on the desk says "C. D., 1835". Darwin came to the Galapagos in
  September 1835.

### The broken telescope

- 2 spruce fences stack as a stand.
- A weathered lightning rod lies on its side on top, and points to the sea.
  It is the tube of the telescope.
- A second weathered lightning rod lies on the ground next to the stand, as
  a broken part.
- A player can break the rods and get them. The telescope gives no other
  item.

### Loot of the camp

The chest `originofspawns:chests/galapagos_camp`:

| Item | Count | Chance or weight |
|---|---|---|
| Field notes | 1 to 2 | Always |
| Rare field notes | 1 | 10% |
| Then 4 to 7 rolls from this pool: | | |
| Paper | 2 to 6 | Weight 20 |
| Feather | 1 to 4 | Weight 15 |
| Wheat seeds | 2 to 8 | Weight 15 |
| Glass bottle | 1 to 3 | Weight 10 |
| Ink sac | 1 to 2 | Weight 10 |
| Book | 1 | Weight 8 |
| Bread | 1 to 3 | Weight 8 |
| String | 1 to 4 | Weight 6 |
| Compass | 1 | Weight 4 |

The barrel `originofspawns:chests/galapagos_supplies`, 2 to 4 rolls:

| Item | Count | Weight |
|---|---|---|
| Dried kelp | 2 to 6 | 20 |
| Glass bottle | 1 to 4 | 15 |
| Bone | 1 to 3 | 10 |
| Bone meal | 2 to 5 | 10 |
| Cod | 1 to 3 | 10 |
| Melon seeds | 1 to 4 | 5 |

- The field notes of the camp work as the field notes of
  [royal-society.md](../royal-society.md): each teaches the genes of one
  family that the player saw.
- The desk drops itself when a player breaks it, as a placed desk does.

## Advancement

- "Galapagos Archipelago", with the id `galapagos_archipelago`: the player
  enters a piece of the Galapagos for the first time. Each isle is a piece,
  so a player in a boat near an isle does not get it. The player must stand
  on an isle.
- The name is the title of chapter 17 of "The Voyage of the Beagle".
  "Geographical Distribution" is already the name of an advancement of
  milestone 5, so the Galapagos does not use it.

## New engine work

| Need | Used by |
|---|---|
| A structure that code makes from noise, with one piece for each isle | Layout |
| The camp template, from a script | The camp |
| The spawn overrides of the structure | Mobs |
| Local pools for each isle, that evolve three times faster and have no gene flow | Local pools |
| The two loot tables | Loot |
| A location trigger for the advancement | Advancement |
| The target of the Beagle compass | [beagle.md](beagle.md) |
