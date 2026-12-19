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
| Size | The hall: 15 blocks wide, 14 blocks deep, 10 blocks high. The compact form of desert and snowy villages: 11 blocks wide, 13 blocks deep, 8 blocks high. See "Template size" |
| Rarity | About 1 village in 8 |
| Forms | Plains, desert, savanna, snowy, and taiga |
| Display cases | The hall: 10, 2 with fossils and 8 empty, and the empty curator's case. The compact form: 5, 2 with fossils and 3 empty, and the curator's case |
| Chests | 1 storage chest |
| Advancement | "On the Imperfection of the Geological Record", for a full set |

## Placement

- The museum joins the house pools of each village type, as the study does.
- Its weight in the pool gives about 1 museum in 8 villages.
- Code makes the structure files, as for all art of the mod.
- The door is on the street side, at the middle of the front wall.

## Template size

These are the sizes of the built templates
(`structure/village/<type>/houses/<type>_museum.nbt`):

| Form | Wide | Deep | High |
|---|---|---|---|
| Hall: plains, savanna, taiga | 15 | 14 | 10 |
| Compact: desert, snowy | 11 | 13 | 8 |

- "Deep" counts the walls, the stair row, and one path row at the street.
  The path row holds the jigsaw block that joins the street.
- "High" counts the floor layer. The hall has 6 blocks of room, the flat
  roof, and the 2 layers of the skylight lantern on the roof. The compact
  form has 5 blocks of room, the flat roof, and 1 layer of its lantern.
- The compact form is 1 block deeper than before, for the row of the door
  pillars.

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

- The hall is one room, 13 x 11 blocks inside, with a flat roof. The
  ceiling is 6 blocks high, with 4 lanterns that hang from chains, and the
  skylight in the middle.
- Columns of stone bricks stand at the corners, 1 block wide.
- The front has 2 tall windows on each side of the door. Each side wall has
  3 tall windows. The back wall has none.
- See "The front and the roof" for the cornice, the door pillars, the
  pediment, the windows, and the skylight.

### The front and the roof

The museum looks like a small public building of the 1800s: a flat roof
with a cornice, a door between two pillars under a pediment, tall windows,
and a lantern of glass on the roof. The materials of each form are in
"Forms" and in the compact form "Materials".

| Part | Hall | Compact form |
|---|---|---|
| Roof | Flat, of the roof material of the form | The same |
| Cornice | One row of upside-down stairs of the trim material round the top of the walls, 1 block out from the wall face, under the roof edge. A row of slabs of the trim material on the roof edge above it | The same |
| Door pillars | 2 columns, 1 x 1, 4 blocks high, one on each side of the stairs to the street, in the stair row. Each has a base block and a top block of the chiseled trim block | The same, 3 blocks high, on the new pillar row |
| Pediment | Over the door, on the front wall face, from pillar to pillar: 5 blocks wide. A row of slabs of the trim material lies on the pillars. Over it, a triangle of trim stairs: 5, then 3, then 1 block wide, 3 rows high in all. The top of the triangle comes to the roof edge | 5 blocks wide, 2 rows: 5 stairs, then 3, with a slab at the tip |
| Windows | Tall windows: glass panes, 1 block wide and 4 blocks high, from 1 block over the floor. A slab of the trim material is the sill, and a trim block is the lintel | Tall windows, 1 wide and 3 high |
| Skylight | A lantern of glass in the middle of the roof, over the skeleton. The opening in the roof is 3 x 3 blocks. On it stands a ring of glass blocks 1 block high, 3 x 3 with no middle, and a cap of glass blocks 3 x 3 on top. Trim stairs frame the base of the ring | The opening is 1 x 1, with one glass block on it. No ring |

- The trim material is the stone of the form: stone bricks in plains,
  savanna, and snowy, cobblestone in taiga, and cut sandstone in the
  desert. The chiseled trim block is chiseled stone bricks, mossy
  cobblestone in taiga, and chiseled sandstone in the desert.
- The skylight lets in the day light. At night the 4 lanterns light the
  hall, as now.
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
- Desert and snowy villages do not use this hall. They use the compact form
  below.

## The compact form

- The streets of desert and snowy villages are too narrow for the hall.
  The Engine placed the hall in 0 of 150 of these villages.
- Desert and snowy villages use only the compact form. Plains, savanna, and
  taiga villages use only the hall.
- The compact form is 11 x 11 blocks with the stair, and 13 blocks deep
  with the pillar row and the path row at the street. It is 8 blocks high
  with its skylight.
- It keeps the parts that the rules need: 5 display cases, the curator's
  case, the lectern, and the storage chest. It has no storage room and no
  skeleton.
- Its weight in the house pool gives the same rarity as the hall: about 1
  village in 8.

### Layout

    Top view. The street is at the bottom.

    S S S S S S S S S S S
    S . D . D . D . . c S
    S . . . . . . . . . S
    S . . . . . . . k . S
    S . . . . . . . l . S
    S . D . . . . . . . S
    S . . . . . . . . . S
    S . D . . . . . . . S
    S . . . . . . . . . S
    S S S S S o S S S S S
    . . . . . s . . . . .

| Mark | Block |
|---|---|
| S | The wall, in the materials of the form |
| D | A display case. 2 of the 5 hold a fossil, by the loot rules below |
| k | The curator's case: an empty display case |
| l | A lectern with a book, next to the curator's case |
| c | The storage chest, `originofspawns:chests/museum_storage`, against the back wall |
| o | The door, at the middle of the front wall |
| s | One stair to the street |
| . | The floor, or air above it |

- The room is 9 x 8 blocks inside. The ceiling is 5 blocks high, with 2
  lanterns that hang from chains.
- The front has 1 tall window on each side of the door. Each side wall has
  2 tall windows.
- The roof is flat, with the cornice and the slab border of "The front and
  the roof".
- The door pillars stand in a new row in front of the wall, on each side of
  the stair, with the pediment over the door.
- Code makes the structure files from the same script as the hall.

### Materials

| Part | Desert | Snowy |
|---|---|---|
| Walls | Smooth sandstone, with cut sandstone at the base row | Stone bricks to 2 blocks, then spruce planks |
| Corners | Chiseled sandstone columns | Stripped spruce logs |
| Floor | Smooth sandstone | Polished diorite |
| Roof | Cut sandstone, with a border of smooth sandstone slabs | Spruce planks, with a border of spruce slabs |
| Door | An open doorway, 1 block wide and 2 high, with a cut sandstone lintel | A spruce door |
| Stair | Sandstone stairs | Stone brick stairs |
| Windows | Glass panes | Glass panes |

- The display cases, the lectern, the chest, and the lanterns are the same
  as in the hall.

## Loot

### The 2 filled cases

- 2 of the 10 cases hold a fossil when the village generates. In the
  compact form, 2 of the 5 cases hold a fossil.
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

- A Naturalist can take a display case as a second job site. It keeps the
  desk as its first job site.
- Only a Naturalist with a desk takes a case. A villager with no profession
  does not take a case, and a case does not give a profession.
- It looks for a case that is not filled, in 48 blocks of its desk, as a
  villager looks for a job site. The case can be in a museum or in any other
  place. One case is the job site of one curator only.
- The case stays its job site when a player fills it later. The curator
  loses the case only when the case breaks. Then it looks for a new case.
- A Naturalist with a case as job site is a curator. The name over its head
  and in the trade screen reads "Curator". It keeps its levels and its other
  trades.
- It does not need to walk to the case to work or to restock. It restocks at
  the desk, as before.
- It adds these trades. The curator gets the trades of each level that it
  has reached when it takes its first case, and the trades of each new level
  when it levels up. It keeps them when it loses the case.

| Level | Trade | Max uses | XP | Price change from reputation |
|---|---|---|---|---|
| Novice | Buys a Fossil for 2 emeralds | 12 | 2 | 0.05 |
| Novice | Sells a display case for 4 emeralds | 12 | 1 | 0.2 |
| Apprentice | Buys a Last or Boundary fossil for 4 emeralds | 8 | 10 | 0.05 |
| Apprentice | Sells a brush for 2 emeralds | 12 | 5 | 0.2 |
| Journeyman | Buys a lost fossil for 6 emeralds | 6 | 20 | 0.05 |
| Journeyman | Sells 2 specimen jars for 3 emeralds | 12 | 10 | 0.2 |
| Master | Sells a rare field note of a species with a full set, for 20 emeralds | 4 | 30 | 0.2 |

- The values of max uses, XP, and price change follow the Naturalist trades
  of the same kind.
- "A Fossil" is any fossil. "A Last or Boundary fossil" is a fossil of that
  kind. "A lost fossil" is a fossil that is lost at the moment of the trade.
  A fossil that fits a higher trade also fits the lower trades.
- The master trade comes only when the curator is at the master level and
  a set is full in its gallery. It names that species.
- Each species with a full set in the gallery adds its own master trade, at
  most 3. A new species after 3 takes the place of the oldest master trade.
- The rare field note of the master trade holds its species as data. It
  teaches that species, as [royal-society.md](../royal-society.md) says for
  rare field notes. A rare field note with no species keeps its present
  rule.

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
- The major family of a fossil is the first family of its result. A major
  family alone, a pure family, a minor family, and a hybrid all count, each
  for its first family. A neutral fossil does not count.
- Reason: a fossil with 3 or more genes is never a major family alone. Thus,
  a set that takes only that result almost never fills.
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
| The compact form in desert and snowy, in place of the hall | The compact form |
| The 2 fossils in the cases, from the record, when the village generates | Loot |
| The storage loot table | Loot |
| The display case as a second job site of the Naturalist | The curator |
| The curator trades, and a master trade for each species | The curator |
| The gallery and the set check | Sets |
