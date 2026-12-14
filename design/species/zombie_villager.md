# Zombie villager

This document gives the gene rules of the zombie villager.
[villager.md](villager.md) defines its families and its genes.
[milestone-6.md](../milestone-6.md) gives the rules for social selection.
All values are first drafts. The beta stage balances them.

The zombie villager is a villager that a zombie turned, or a zombie that
spawns with the look of a villager. It has 20 health and attacks as a
zombie does. It burns in the sun. It keeps the biome type and the
profession of the villager. A player cures it with a splash potion of
Weakness and a golden apple. The cure takes 3 to 5 minutes, and the cured
villager gives that player a discount.
It has no genes and no families of its own. It uses the villager genes.

## Genes

- A zombie villager uses the 30 genes and the 5 families of the villager.
- It has no pool of its own.
- A villager that turns keeps the genes that it had.
- The profession of a villager that turns sets the 2 profession points of
  its family, as for a villager.
- A zombie villager that spawns in a natural way has a random profession,
  as in vanilla, and takes its genes from the villager pool of its biome
  category.
- A cured zombie villager keeps its genes.

## Gene effects while it is a zombie

- The gains that change trades, work, crops, animals, and restocks do
  nothing while it is a zombie. They work again after a cure.
- The gains that change armor, health, and damage taken work, for example
  Mail Shirt and Hard Knocks.
- The gains that act on raiders and zombies do nothing. A zombie villager
  does not fight zombies.
- The gains of the Wanderers that make it flee do nothing. A zombie
  villager does not flee.
- The family effects follow the same rule: a buff or a debuff that needs a
  trade or a flight does nothing while it is a zombie.
- The downsides on health and speed work, so a cure is a gift for the
  village.

## Pressures

- The death of a zombie villager does not count in the villager pool.
- When a zombie turns a villager, it counts as `zombie` in the villager
  pool, as [milestone-6.md](../milestone-6.md) says.
- When a player cures a zombie villager, it counts as `cure` in the villager
  pool.
- The zombie villager does not use the pressures of the zombie.

## Display and parasite genes

- The zombie villager uses the display genes and the parasite counters of
  the villager, as [villager.md](villager.md) says.

## Body

- The zombie villager has the zombie villager model and texture.
- It needs a new region map, `textures/region/zombie_villager.png`, with
  the same regions as the villager: face, hands, arms, robe, and legs.
- The gene marks take their colors from the zombie villager texture, so a
  mark on the green skin looks as rotten as the skin. The shapes of the
  marks stay the same as on the villager.
- The marks go over the type layer and under the profession layer, as for
  the villager.

## Babies

- A baby zombie villager follows the same rules. It shows no gene marks.
- A baby villager that turns keeps its genes and gets no profession points.

## Hybrids

- The zombie villager is not kin to the zombie for hybrids. It does not take
  zombie genes in a border.

## New engine work

| Need | Used by |
|---|---|
| Villager genes on a zombie villager, kept through the turn and the cure | All genes |
| A zombie villager region map, and the villager gene textures in the colors of the zombie villager | All visuals |
| A check of each villager gene: which gains act on a zombie villager | All genes |
| The `zombie` and `cure` counts in the villager pool from a turn and a cure | Social selection |
