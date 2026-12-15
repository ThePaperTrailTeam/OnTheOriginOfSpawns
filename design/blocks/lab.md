# Lab

This document defines the lab.
[milestone-10.md](../milestone-10.md) gives its rules. It calls the block
"the lab", so this file uses that name.
All values are first drafts. The beta stage balances them.

The lab is the late game block. It takes a fossil and 8 emeralds, and after
5 minutes it gives a spawn egg of that fossil. With a nether star, it can
also put the genes of a lost fossil back into the pool of its category.

## Recipe

A shaped recipe. It makes 1 lab.

    G G G
    B N Q
    I I I

| Mark | Item |
|---|---|
| G | Glass |
| B | Brewing stand |
| N | Nether star |
| Q | Sequencer |
| I | Block of iron |

## Block states

| State | Values |
|---|---|
| `facing` | north, east, south, west |
| `working` | true, false |
| `mode` | `revive`, `restore` |

- The lab is a full block. A pickaxe breaks it, as an iron block.
- With `working` = true, it gives a light of 7, from the liquid in its glass
  tank. The tank is the one part of the block that glows.
- Its blast resistance is 1,200, as an anvil. A wither cannot break it.

## GUI

A standard container of 176 x 166 pixels, with the inventory of the player
under it.

    +---------------------------------------+
    |  Lab                                  |
    |                                       |
    |  [Fossil]  [Emeralds]  ==>>==  [Egg]  |
    |                                       |
    |  [Star]    (Revive) (Restore)         |
    |                                       |
    +---------------------------------------+
    |  player inventory, 3 rows             |
    |  hot bar                              |
    +---------------------------------------+

| Part | Place (x, y in pixels) | Rule |
|---|---|---|
| Fossil slot | 26, 22 | One fossil, not a boss fossil |
| Emerald slot | 52, 22 | Emeralds. A run uses 8 |
| Star slot | 26, 50 | A nether star. Only the Restore mode uses it |
| Progress bar | 80, 26, 40 x 8 | Fills in 5 minutes |
| Egg slot | 134, 22 | The output |
| Revive button | 52, 50 | Sets `mode` to `revive` |
| Restore button | 98, 50 | Sets `mode` to `restore`. It is gray when the fossil is not lost, or when the game rule is off |

## Revive

1. A player puts a fossil and 8 or more emeralds in, and picks Revive.
2. The lab takes 8 emeralds and starts. The fossil stays in its slot.
3. After 5 minutes (6,000 ticks), the Egg slot gets one spawn egg:
   - It is the spawn egg of the species, with the genes, the family,
     and the variant of the fossil as data.
   - Its name is "Revived Zombie Spawn Egg", for each species.
   - The mob from the egg has the exact genes of the fossil. It is a wild
     mob of its species, so its death counts in the pool of the place.
   - The mob info panel shows the mark "Revived".
4. The fossil stays. A player can revive the same fossil again for 8 more
   emeralds.

- The lab does not revive a boss. A boss fossil does not go in the slot.

## Restore

1. A player puts a lost fossil, a nether star, and 8 emeralds in, and picks
   Restore.
2. The lab takes the star and the emeralds, and starts.
3. After 5 minutes, each gene of the fossil goes to 20% or more in the pool
   of the category of the fossil. A gene that is above 20% stays as it is.
4. The lab uses up the fossil. The Egg slot stays empty.
5. All players get a message: "The lost zombies of the hot biomes come back."
   The World history of the notebook gets a line, see
   [milestone-7-events.md](../milestone-7-events.md).

- The game rule `originofspawns:lab_revival` turns Restore off. It is on by
  default. It does not turn Revive off.
- A restore on a species that is extinct in the category now ends the
  extinction, and the species comes back with the restored genes.
- A fossil of a Galapagos isle restores into the local pool of that isle,
  not into a category pool. The message names the isle, for example "The
  lost zombies of Galapagos, rock isle 1 come back."
- [fossils.md](../items/fossils.md) gives the rules for a finch fossil.

## What "lost" means

A fossil is lost when its family no longer occurs in its category: no gene
of its major family is at 5% or more in the pool of its category today, or
the species is extinct there today. A fossil checks this each time a player
looks at its tooltip, so a fossil can become lost, or stop being lost.

## Sounds

| Action | Sound |
|---|---|
| Start | `block.brewing_stand.brew` |
| While it works, each 3 seconds | `block.bubble_column.upwards_ambient` at volume 0.4 |
| End of Revive | `entity.zombie_villager.cure` at pitch 1.2, volume 0.6 |
| End of Restore | `block.respawn_anchor.charge` and `block.beacon.power_select` |
| Place, break, step | The metal sound group |
