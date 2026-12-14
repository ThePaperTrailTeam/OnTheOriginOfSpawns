# Milestone 10: Fossils

This document gives the rules of milestone 10.
All values are first drafts.

Each world keeps a record of its own past.
The mobs that lived before the player changed them turn into fossils, and a
player can dig them up, show them, read their genes, and bring them back.

## Fossils

- A fossil is an item. It holds one mob of the past: its species, its genes,
  its family, and the day it lived.
- The world saves a "fossil record": once each 5 days, for each species and
  category, it keeps a copy of a typical mob of the pool at that day.
  It also keeps a copy when a species goes extinct in a category, and when a
  mass extinction strikes.
- Suspicious sand and suspicious gravel in deserts, beaches, rivers, and
  trail ruins can hold a fossil, as an extra entry of their loot. The chance
  is 1 in 8.
- The fossil comes from the record of the category of its place. Older
  records are more likely deeper in the ground.
- A fossil of an extinct variant is a "lost" fossil. Its name is gold.
- The item looks like a stone slab with the bones of the mob. Code draws one
  icon for each species, from its skeleton or its outline.
- Hover text: the species, the family, and the day, for example
  "Zombie, Cindermaw family, day 34".

## The museum

- The museum is a village building, as the study is: a hall of stone and
  dark oak with glass cases. About 1 village in 8 has one.
- A display case is a new block. A player puts a fossil or a specimen in it,
  and it shows a small model of the mob with its genes.
- A specimen is a mob that a player catches: a new item, the specimen jar,
  holds a mob of size 1 block or less, as a bucket holds an axolotl.
- The museum has a curator: the Naturalist of milestone 5 can take the museum
  as a second job site. A curator buys fossils for emeralds and sells display
  cases.
- A set is all fossils of one species from one category, with 3 or more
  families. A full set in display cases in one building gives:
  - The advancement "On the Imperfection of the Geological Record".
  - A Naturalist trade at the master level: a rare field note of that
    species.

## The sequencer

- The sequencer is a block. A player puts in a fossil, a specimen jar, or a
  mob drop with genes (for example a zombie's rotten flesh that drops from a
  mob with genes).
- Mob drops of a mob with genes carry its genes, as a hidden part of the item.
- The sequencer reads the genes in 30 seconds. Then the notebook gets the
  exact gene and family pages of that mob, as if the player saw them.
- It uses redstone dust as fuel: 1 dust for each read.
- Recipe: iron ingots, a spyglass, a book, and a redstone block.

## The lab

- The lab is the late game block. It needs a nether star in its recipe.
- The lab takes a fossil and 8 emeralds, and after 5 minutes it gives a
  spawn egg of that fossil: the mob spawns with the exact genes of the fossil.
- A lost fossil can bring back an extinct variant: the lab can also put the
  genes of the fossil back into the pool of its category, at 20% each.
  This costs a nether star.
- Mobs from the lab have a small mark on the hover panel: "Revived".
- The gamerule `originofspawns:lab_revival` turns the pool change off.

## Order of the work

1. The fossil record in the world save, and the fossil item, with gametests.
2. The fossils in suspicious sand and gravel.
3. The specimen jar, the display case, and the museum building.
4. The sequencer and the genes on mob drops.
5. The lab.
6. The art: fossil icons, blocks, the museum, the jar.
7. The wiki and the 0.14.0 alpha release.
