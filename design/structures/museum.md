# The museum

This document defines the museum village building, the curator, and the
sets.
[milestone-10.md](../milestone-10.md) gives its rules.
[royal-society.md](../royal-society.md) gives the study and the Naturalist.
All values are first drafts. The beta stage balances them.

The museum is a village building: a hall of stone and dark oak with glass
cases. The player fills the cases with fossils and specimens. A full set of
one species gives an advancement and a master trade.

## Summary

| Item | Value |
|---|---|
| Size | 15 blocks wide, 13 blocks deep, 8 blocks high |
| Rarity | About 1 village in 8 |
| Forms | Plains, desert, savanna, snowy, and taiga |
| Display cases | 10: 2 with fossils, 8 empty, and the empty curator's case |
| Chests | 1 storage chest |
| Advancement | "On the Imperfection of the Geological Record", for a full set |

## Placement

- The museum joins the house pools of each village type, as the study does.
- Its weight in the pool gives about 1 museum in 8 villages.
- Code makes the structure files, as for all art of the mod.
- The door is on the street side, at the middle of the front wall.

## Layout

    Top view. The street is at the bottom.

    S S S S S S S S S S S S S S S
    S . . . . . . . . . . W c . S
    S . D . D . D . D . . W . . S
    S . . . . . . . . . . W W d S
    S . . . . . . . . . . . . . S
    S . D . . . X . . . D . . k S
    S . . . . . . . . . . . . l S
    S . D . D . D . D . . . . . S
    S . . . . . . . . . . . . . S
    S . . . . . . . . . . . . . S
    S . . . . . . . . . . . . . S
    S S S S S S . . . S S S S S S
    . . . . . . s s s . . . . . .

| Mark | Block |
|---|---|
| S | The wall: stone bricks to 2 blocks, then dark oak planks with a row of glass panes |
| D | A display case |
| X | The skeleton in the middle of the hall, see below |
| W | The storage room walls: dark oak planks |
| k | The curator's case: an empty display case that the curator takes as a job site |
| l | A lectern with a book, next to the curator's case |
| c | The storage chest, in the storage room |
| d | The dark oak door of the storage room |
| s | Stone brick stairs to the street |
| . | Polished andesite floor, or air above it |

- The hall is one room, 13 x 11 blocks inside, with a roof of dark oak
  stairs and slabs. The ceiling is 6 blocks high, with 4 lanterns that hang
  from chains.
- Columns of stone bricks stand at the corners, 1 block wide.
- The front has 3 windows of glass panes on each side of the door.
- The storage room is 2 x 2 blocks inside, at the back right corner.

### The skeleton in the middle

- 3 bone blocks on a base of 3 polished andesite slabs: the bones of a large
  mob. A sign on the base says "Bones of an unknown beast".
- It is only decoration. It gives no fossil.

### Forms

| Village | Walls | Floor | Roof |
|---|---|---|---|
| Plains | Stone bricks and dark oak | Polished andesite | Dark oak |
| Desert | Cut sandstone and smooth sandstone | Smooth sandstone | Cut sandstone slabs |
| Savanna | Stone bricks and acacia | Polished andesite | Acacia |
| Snowy | Stone bricks and spruce | Polished diorite | Spruce |
| Taiga | Cobblestone and spruce | Spruce planks | Spruce |

- The display cases are the same in each form.

## Loot

### The 2 filled cases

- 2 of the 10 cases hold a fossil when the village generates.
- Each fossil comes from the record of the category of the village, by the
  depth rule of [fossils.md](../items/fossils.md) for Y 50 or more.
- In a new world, these are Day 0 fossils.

### The storage chest

The chest `originofspawns:chests/museum_storage`, with these fixed items:

| Item | Count |
|---|---|
| Brush | 1 |
| Specimen jar | 1 to 2 |

Then 3 to 5 rolls from this pool:

| Item | Count | Weight |
|---|---|---|
| Paper | 2 to 6 | 20 |
| Bone | 1 to 4 | 15 |
| Bone meal | 2 to 6 | 10 |
| Book | 1 | 10 |
| Fossil, from the category record | 1 | 8 |
| Glass | 2 to 4 | 8 |
| Field notes | 1 | 4 |

## The curator

- A Naturalist can take a display case as a second job site. It looks for a
  case that is not filled, in a museum or in any other place.
- A Naturalist with a case as job site is a curator. Its name tag reads
  "Curator". It keeps its levels and its other trades.
- It adds these trades:

| Level | The curator buys | The curator sells |
|---|---|---|
| Novice | A Fossil for 2 emeralds | A display case for 4 emeralds |
| Apprentice | A Last or Boundary fossil for 4 emeralds | A brush for 2 emeralds |
| Journeyman | A lost fossil for 6 emeralds | 2 specimen jars for 3 emeralds |
| Master | | A rare field note of a species with a full set, for 20 emeralds |

- The master trade comes only after the player completes a set in the
  gallery of this curator. It names that species.

## How the player fills it

1. The player brushes suspicious sand and gravel, and gets fossils.
   See [fossils.md](../items/fossils.md).
2. The player catches small mobs in specimen jars.
   See [specimen-jar.md](../blocks/specimen-jar.md).
3. The player puts each fossil or jar in a display case.
   See [display-case.md](../blocks/display-case.md).
4. The game checks the sets each time a case changes.

### The gallery

- The gallery of a curator is each display case in 16 blocks of the job site
  case of that curator.
- Thus, a player can also build a museum: a Naturalist, a job site case, and
  more cases in 16 blocks.

### Sets

- A set is fossils of one species from one category, with 3 or more
  different major families, each in its own case in one gallery.
- The fossils of a set can come from any day, and they can be lost or not.
- A specimen does not count for a set. It is for show only.
- A full set gives:
  - To each player in 32 blocks: the advancement "On the Imperfection of the
    Geological Record". The name is a chapter of Darwin's book.
  - To the curator of the gallery: the master trade for that species.
  - A line in the World history of the notebook: "Day 120: a full set of
    the zombies of the hot biomes in the museum."
- When a player takes a fossil out and the set is no longer full, the trade
  stays. The advancement stays.

## New engine work

| Need | Used by |
|---|---|
| The museum structure files in 5 forms, from a script | Layout |
| The 2 fossils in the cases, from the record, when the village generates | Loot |
| The storage loot table | Loot |
| The display case as a second job site of the Naturalist | The curator |
| The curator trades, and a master trade for each species | The curator |
| The gallery and the set check | Sets |
