# Display case

This document defines the display case.
[milestone-10.md](../milestone-10.md) gives its rules.
[museum.md](../structures/museum.md) gives the museum and the sets.
All values are first drafts. The beta stage balances them.

The display case is a glass case on a dark oak base. A player puts a fossil
or a specimen jar with a mob in it. The case shows a small model of the mob
with its gene marks.

## Recipe

A shaped recipe. It makes 1 case.

    G G G
    G . G
    P S P

| Mark | Item |
|---|---|
| G | Glass |
| P | Dark oak planks |
| S | Dark oak slab |

The curator also sells a display case for 4 emeralds.

## Block states

| State | Values |
|---|---|
| `facing` | north, east, south, west: the front of the case looks to the player that places it |
| `filled` | true, false |
| `kind` | `none`, `fossil`, `specimen` |

- The case takes one block space: a base of 16 x 4 x 16 pixels and a glass top of
  14 x 12 x 14 pixels.
- A block entity keeps the item in the case.
- It gives no light. It does not burn.
- Mobs cannot see through it, as through glass.

## Use

| Action | Result |
|---|---|
| Use a fossil on an empty case | The fossil goes in |
| Use a jar with a mob on an empty case | The jar goes in |
| Use an empty hand on a filled case | The item comes out to the hand |
| Sneak and use an empty hand | Nothing: a protection from a wrong click |
| Use any other item | Nothing |
| Break a filled case | The case and the item drop |

- A case holds 1 item.
- Hoppers do not put items in a case and do not take items out.

## The model in the case

- A specimen: the renderer draws the mob from the jar, alive in its idle
  pose, with its colors and its gene marks. It turns slowly, one turn each
  20 seconds.
- A fossil: the renderer draws the same model in the colors of bone, as a
  statue. The gene marks show as darker values on the bone. It does not
  turn.
- The scale fits the model in a box of 10 x 10 x 10 pixels. Thus, a fossil of
  a ghast and a fossil of a bat both fit.
- A boss fossil shows its head only.

## Label

- When a player looks at a filled case in 6 blocks, the mob info panel of
  [DESIGN.md](../DESIGN.md) shows the item in it:
  - A fossil: the species, the family, the day, and the category.
    A sequenced fossil also shows its genes.
  - A specimen: the species, the variant, the family, and the genes.
- A lost fossil shows its name in gold.

## Gene data

- A case does not change any pool. It only shows.
- A case in a museum counts for a set. See
  [museum.md](../structures/museum.md).
- A comparator next to a case gives 15 when the case holds a lost fossil,
  10 when it holds a fossil, 5 when it holds a specimen, and 0 when it is
  empty.

## Sounds

| Action | Sound |
|---|---|
| Put an item in | `entity.item_frame.add_item` at pitch 0.8 |
| Take an item out | `entity.item_frame.remove_item` at pitch 0.8 |
| Place, break, step | The glass sound group |
