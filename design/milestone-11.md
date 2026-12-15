# Milestone 11: End game

This document gives the rules of milestone 11.
All values are first drafts.

The end game asks one question: who wins the race, the players or the mobs?

## Bosses from the pools

- Milestone 6 gives the bosses lineage: a boss gets more genes after each
  defeat. This milestone adds the genes of the world.
- When the wither or the ender dragon spawns, it reads the pools of the
  whole world. It takes the gene of its own list that counters the strongest
  pressure of all pools, on top of its lineage genes.
  For example, in a world where the players fight with bows, the dragon
  spawns with Arrow Scales.
- The boss bar shows the name of each gene of the boss, so the player knows
  the threat.

## The complete notebook

- A player completes a species when the notebook records all its major
  families, all its minor families, and all its genes.
- The first complete species opens the last perk tier: 3 new perks, each
  with a cost of 20 levels.

| Perk | Gain | Cost |
|---|---|---|
| Natural Philosopher | The notebook shows the exact frequency of each gene in each pool | None, but it takes a perk slot |
| Descent with Modification | Each perk of the player gets 10% more of its gain | Each bad effect on the player lasts 10% longer |
| Survival of the Fittest | The player regains 1 heart after each kill of a mob with a tier 3 family | 10% less maximum health |

- The advancement "Morphology" comes with the first complete species.
  Its name comes from chapter 14 of Darwin's book, "Mutual Affinities of
  Organic Beings: Morphology: Embryology: Rudimentary Organs". The advancement
  "Recapitulation and Conclusion" already exists for 90% knowledge.

## The Red Queen meter

- "It takes all the running you can do, to keep in the same place."
  The Red Queen meter shows who leads the arms race of the world.
- It is one value for the world, from -100 (the mobs lead) to +100 (the
  players lead).
- Each day, it compares two numbers from the last 3 days:
  - Player pressure: the kills by players of mobs with a tier 2 or tier 3
    family, and the perks that the players have.
  - Mob pressure: the share of mobs with a counter gene against the main
    damage of the players, and the deaths of players.
- The notebook shows the meter on the first page as a scale: a player on one
  side, a mob on the other.
- When the meter stays at -60 or less for 3 days, the mobs lead.
  The players get a message, and selection is 25% weaker until the meter
  rises.
- When the meter stays at +60 or more for 3 days, the players lead.
  Selection is 25% stronger until the meter falls.
- Thus, the race never ends.

## Lineage mode

- Lineage mode is a world option for hardcore play. A player selects it on
  the first start screen.
- When the player dies, the player continues as their own offspring:
  - The offspring keeps the inherited family and half of the perks, at
    random. Each kept perk can mutate to the other perk of its pair, with a
    chance of 10%.
  - The offspring keeps the notebook.
  - The offspring spawns at the bed or the spawn point, with no items.
- The notebook has a "Lineage" chapter: a family tree of the past players,
  with the name, the days of life, the perks, and the cause of death of
  each.
- In a hardcore world with lineage mode, the death of the player does not
  end the world. The lineage ends when a player dies with no perks to pass.

## Order of the work

1. Bosses that read the world pools, and the boss bar names.
2. The complete species check, the last perk tier, and its advancement.
3. The Red Queen meter, its notebook page, and its effects.
4. Lineage mode, its option, and its notebook chapter.
5. The wiki and the 0.15.0 alpha release.
