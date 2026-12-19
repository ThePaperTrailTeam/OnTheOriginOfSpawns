# Sequencer

This document defines the sequencer.
[milestone-10.md](../milestone-10.md) gives its rules.
All values are first drafts. The beta stage balances them.

The sequencer reads the genes of a fossil, of a mob in a specimen jar, or of
a mob drop that carries genes. After 30 seconds, the notebook of the player
gets the exact gene and family pages of that mob.

## Recipe

A shaped recipe. It makes 1 sequencer.

    I S I
    I B I
    I R I

| Mark | Item |
|---|---|
| I | Iron ingot |
| S | Spyglass |
| B | Book |
| R | Block of redstone |

## Block states

| State | Values |
|---|---|
| `facing` | north, east, south, west: the front looks to the player that places it |
| `working` | true, false |

- The sequencer is a full block. A pickaxe breaks it, as an iron block.
- With `working` = true, it gives a light of 4, from the lit lens on its
  front. The lens is the one part of the block that glows.

## GUI

The screen is a standard container of 176 x 166 pixels, with the inventory
of the player under it.

    +---------------------------------------+
    |  Sequencer                            |
    |                                       |
    |   [In]   ====>>>====   [Out]          |
    |                                       |
    |   [Dust]   (lens)   "Zombie, day 34"  |
    |                                       |
    +---------------------------------------+
    |  player inventory, 3 rows             |
    |  hot bar                              |
    +---------------------------------------+

| Part | Place (x, y in pixels) | Rule |
|---|---|---|
| In slot | 44, 26 | A fossil, a jar with a mob, or a mob drop with genes |
| Out slot | 116, 26 | The fossil or the jar comes back here after the read |
| Dust slot | 44, 54 | Redstone dust only |
| Progress bar | 68, 30, 40 x 8 | Fills from left to right in 30 seconds |
| Lens | 80, 52, 16 x 16 | Dark when idle, lit while it reads |
| Text | 100, 56 | The species and the day of the item in the In slot |

- Shift-click puts redstone dust in the Dust slot, and a valid item in the
  In slot.
- Hoppers: from the top into the In slot, from the side into the Dust slot,
  and from the bottom out of the Out slot.

## What it does with gene data

1. A player puts an item with genes in the In slot, and 1 redstone dust or
   more in the Dust slot.
2. The sequencer takes 1 dust and starts. `working` becomes true.
3. After 30 seconds (600 ticks), the read ends:
   - The player that put the item in gets what a sight of the mob gives,
     as [notebook.md](../notebook.md) says: the family is "seen", the
     species counts as observed in the category of the item, and the record
     "Variation under Nature" comes.
   - A finch has no family. Its read puts its beak and its color on the
     plate of the Finches tab.
   - The notebook has no "seen" state for a gene. Thus, the read also makes
     each gene of the mob "known". This is what a sight cannot give, and the
     reason to use a sequencer.
   - The family does not become "known". Only a kill of the mob, or a death
     of the player to the mob, makes a family known.
   - A fossil gets the `sequenced` mark. Its tooltip now shows its genes.
   - A fossil or a jar goes to the Out slot.
   - The sequencer uses up a mob drop. It does not go to the Out slot.
4. The action bar of that player says "Sequenced: Zombie, Stalker family".
5. When that player is not online, the pages wait in the block. The player
   gets them at the next open of the screen.

- A read with no player name, for example from a hopper, gives its pages to
  the last player that opened the screen.
- An item with no genes does not go in the In slot.
- When the Out slot is full, the read waits at 100%.

## Mob drops with genes

- When a mob with genes dies, one item of its drops gets its genes, with a
  chance of 25%. The genes are a data component.
- The tooltip of that item says "Carries genes". It does not show the genes.
- An item with genes does not stack with the same item with no genes.
  It stacks with an item with the same genes only.
- A furnace, a crafting table, and a composter remove the genes.

## Sounds

| Action | Sound |
|---|---|
| Start a read | `block.beacon.activate` at pitch 1.8, volume 0.5 |
| While it reads, each 2 seconds | `block.note_block.hat` at pitch 1.5, volume 0.3 |
| End of a read | `ui.cartography_table.take_result` |
| Place, break, step | The metal sound group |
