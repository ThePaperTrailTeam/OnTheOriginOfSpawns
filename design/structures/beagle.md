# The HMS Beagle

This document defines the Beagle shipwreck structure.
[milestone-9.md](../milestone-9.md) gives its rules.
All values are first drafts. The beta stage balances them.

The Beagle is a shipwreck variant: a three-masted ship that lies on its side
in shallow water near a beach. It is larger than the vanilla wrecks. The
captain's cabin holds the first Beagle Notebook, with the name "C. Darwin",
and a compass that points to the nearest Galapagos.

The real HMS Beagle was a small ship of the Royal Navy, about 27 metres
long, with three masts. It left Plymouth on 27 December 1831 with Darwin on
board, and it came back to England in October 1836. Darwin worked and slept
in the poop cabin, at the chart table. The ship had a library of books, and
copper sheets covered its hull under the water line.

## Summary

| Item | Value |
|---|---|
| Biomes | Ocean, lukewarm ocean, warm ocean, and cold ocean, near a beach |
| Rarity | At most one in 2,000 blocks |
| Size of the hull | 42 blocks long, 11 blocks wide, 10 blocks from keel to deck |
| Size as it lies | 42 blocks long, 13 blocks across the ground, and 11 blocks high, with the masts out to 26 blocks to one side |
| Water depth | 4 to 9 blocks |
| Chests | 4: the captain's chest, the map chest, and 2 supply chests |
| Advancement | "On the Voyage", at the first visit |

## Placement

- The structure set uses a random spread with a spacing of 125 chunks and a
  separation of 90 chunks. Thus, at most one Beagle is in 2,000 blocks.
- The start must be in an ocean biome that is not deep, with a beach biome in
  24 blocks.
- The sea floor at the start must be 4 to 9 blocks under the sea. The
  structure tries 8 places in the chunk, and it does not generate when no
  place fits.
- The ship lies with its keel to the sea and its deck to the beach. Thus, a
  player on the beach sees the deck and the open hatches.
- The Beagle has no distance from the world spawn, so a new player can find
  it early.

## Layout

The ship lies on its port side. Thus, the port side of the hull is the floor
of each room, and the deck is a wall that looks to the beach. The vanilla
shipwrecks also have wrecks on their side.

    Side view of the ship before the wreck, not to scale.
    The bow is on the left.

           |          |        |
           |          |        |
       ____|__________|________|___
    --<____:____:____:____:____|___]   <- poop deck at the stern
        bow  fore    main    poop  captain
             hold    hold    cabin cabin

| Part | Place from the bow | Size (length x width x height) |
|---|---|---|
| Bowsprit | Out of the bow | 8 x 1 x 1, at an angle up |
| Forecastle | Blocks 0 to 6 | 7 x 11 x 10 |
| Fore hold | Blocks 7 to 16 | 10 x 11 x 10 |
| Main hold | Blocks 17 to 28 | 12 x 11 x 10 |
| Poop cabin | Blocks 29 to 35 | 7 x 11 x 4, under the poop deck |
| Captain's cabin | Blocks 36 to 41 | 6 x 11 x 4, under the poop deck, at the stern |
| Poop deck | Blocks 29 to 41 | 13 x 11, 3 blocks above the main deck |

### The masts

| Mast | Place from the bow | Height above the deck | As it lies |
|---|---|---|---|
| Foremast | Block 10 | 22 | Broken at 8 blocks. The broken part lies in the water, 14 blocks long |
| Mainmast | Block 22 | 26 | Whole. It lies on the water, and its top rests on the sea floor |
| Mizzenmast | Block 33 | 18 | Broken at 5 blocks. Only the stump stays |

- The masts point to the beach, out of the deck side.
- Each mast has 1 or 2 yards of stripped spruce logs, 9 blocks long, across
  the mast.
- Torn sails hang from the yards: white wool and white carpet, with gaps.
- Rigging runs from the masts to the hull: chains, with cobwebs where the
  rigging tangles.

### The hull

| Part | Blocks |
|---|---|
| Hull over the water line | Spruce planks, with spruce stairs and slabs for the curves |
| A band at the water line | Dark oak planks |
| Hull under the water line | Weathered cut copper and oxidized cut copper, the copper sheets of the hull |
| Keel | Stripped dark oak logs |
| Deck | Spruce planks, with spruce trapdoors for the hatches |
| Rails | Spruce fences |
| Stern windows | Glass panes in a frame of dark oak, 2 of the 5 broken |
| Masts | Stripped spruce logs |

- The wreck removes 15% of the blocks of the hull at random, as the vanilla
  wrecks do. It does not remove blocks of the captain's cabin.
- A hole of 5 x 4 blocks is in the hull of the main hold, on the deck side.
  It is the main way in.
- The water fills the parts under the sea level. Kelp and seagrass grow round
  the ship.

## Rooms

All rooms have their floor on the port hull, as the ship lies.

### Forecastle

- The anchor chain runs out of the bow: a line of chains to an anvil on the
  sea floor, the anchor.
- 1 supply chest, 2 barrels, cobwebs.

### Fore hold

- Barrels in rows, some broken. Hay bales. A supply chest.

### Main hold

- The base of the mainmast, the hole in the hull, and the main hatch.
- Iron bars and barrels. Water fills half of it.

### Poop cabin

This was Darwin's room.

- A cartography table: the chart table.
- The map chest.
- A hammock over the table: 3 white carpets on a line of chains.
- 2 chiseled bookshelves with 3 to 6 books each: the library of the ship.
- 1 lantern.

### Captain's cabin

- The captain's chest, under the stern windows.
- A dark oak table: a dark oak fence post with a dark oak pressure plate.
- A red bed.
- 2 lanterns.
- The stern windows, with light from the sea.

## Loot

### The captain's chest

The chest `originofspawns:chests/beagle_captain`. These items are always in
it:

| Item | Count |
|---|---|
| The first Beagle Notebook | 1 |
| Spyglass | 1 |
| Paper | 4 to 8 |
| The Beagle compass | 1 |

Then 1 to 2 rolls from this pool:

| Item | Count | Weight |
|---|---|---|
| Emerald | 1 to 3 | 10 |
| Gold ingot | 1 to 2 | 6 |
| Book | 1 | 6 |
| Map | 1 | 4 |

### The first Beagle Notebook

- It is a Beagle Notebook item with the author name "C. Darwin".
- It has 3 pages of field notes in the voice of Darwin before its normal
  pages. These are the first drafts:
  - Page 1, Plymouth, 27 December 1831: "We sail today. The ship is small,
    and I work in the poop cabin at the chart table. I sleep in a hammock
    over it. I must collect each rock, each bone, and each bird that I see."
  - Page 2, Punta Alta, 1832: "I found the bones of great animals in the low
    cliffs. They are not the animals that live here now, but they are like
    them. Why does one land hold species that are near, but not the same?"
  - Page 3, the Galapagos, September 1835: "Each island has its own birds.
    The finches are many, and their beaks are not the same. Some are deep,
    for seeds. Some are thin. I did not mark the island of each bird. I must
    do better."
- These texts are new. They are not quotes. The facts in them are true:
  Darwin did find fossils at Punta Alta, and he did not mark the island of
  each finch at first.
- A player that already has a Beagle Notebook can still read and keep this
  one. It shares the pages of the world, as each notebook does.

### The Beagle compass

- It is a compass that points to the center of the nearest Galapagos.
- The loot function finds the Galapagos when the chest fills, in up to
  6,400 blocks, as an explorer map finds its structure.
- Its name is "Beagle Compass". Its tooltip says "It points to the
  Galapagos".
- When no Galapagos is in 6,400 blocks, it is a normal compass.

### The other chests

| Chest | Loot table | Added to it |
|---|---|---|
| Map chest, in the poop cabin | `minecraft:chests/shipwreck_map` | Field notes: 1, with a chance of 15% |
| Supply chest, in the forecastle | `minecraft:chests/shipwreck_supply` | Rare field notes: 1, with a chance of 5% |
| Supply chest, in the fore hold | `minecraft:chests/shipwreck_supply` | Rare field notes: 1, with a chance of 5% |

- Each of these tables is a mod table that calls the vanilla table and adds
  one pool for the field notes. Thus, a data pack that changes the vanilla
  shipwreck loot changes these chests too.

## Advancement

- "On the Voyage": the player enters the Beagle for the first time.
  The check is a location trigger on the pieces of the structure.
- The name comes from the voyage of the Beagle.

## New engine work

| Need | Used by |
|---|---|
| The ship templates: the hull, the rooms, and the masts, from a script | Layout |
| The rotation on the port side, and the 15% of removed blocks | Layout |
| A placement near a beach, in water of 4 to 9 blocks | Placement |
| The four loot tables | Loot |
| The first Beagle Notebook: an author name and 3 extra pages | Loot |
| A loot function that sets the compass to the nearest Galapagos | The Beagle compass |
| A location trigger for the advancement | Advancement |
