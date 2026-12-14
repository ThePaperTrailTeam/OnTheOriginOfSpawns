# Bat

This document defines the families and the genes of the bat.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The bat is a small flier of the dark caves. It has 6 health. It does not
attack. It flies in random paths in the dark, and it hangs upside down from
the ceiling to rest. When a player comes in 4 blocks of a resting bat, the
bat wakes and flies off. It drops nothing. It spawns in the dark, below the
sea level.
Its genes fit the echo, the roost, the flight, the guano, and the colony.
It shares no genes and no families with the other species.

The bat is a wild mob. It evolves by habitat selection: each death of a bat
counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. Lava, water, and players kill
most bats. It is a small animal with a simple life. Thus it has 10 genes,
not 30.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 11: 3 for Flitter, and 2 for each other major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.

### Echoers

Echoers hear the cave around them. Players hear them from far.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It never flies into lava, fire, or water | Players hear it from two times as far |
| Tier 2 | It flies into lava, fire, or water 75% less often | Players hear it from 2.5 times as far |
| Tier 1 | It flies into lava, fire, or water 50% less often | Players hear it from 3 times as far |

### Hangers

Hangers rest safely on the ceiling. They wake slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | While it hangs, it takes 50% less damage | After it wakes, it flies 10% slower for 3 seconds |
| Tier 2 | While it hangs, it takes 30% less damage | After it wakes, it flies 15% slower for 3 seconds |
| Tier 1 | While it hangs, it takes 20% less damage | After it wakes, it flies 20% slower for 3 seconds |

### Flitters

Flitters fly fast. Their wings are thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed | 10% less maximum health |
| Tier 2 | 20% more speed | 15% less maximum health |
| Tier 1 | 15% more speed | 20% less maximum health |

### Guanobats

Guanobats feed the cave below their roost. They are heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | While it hangs, it drops bone meal one time each 20 minutes | 10% less speed |
| Tier 2 | While it hangs, it drops bone meal one time each 30 minutes | 15% less speed |
| Tier 1 | While it hangs, it drops bone meal one time each 40 minutes | 20% less speed |

### Colonials

Colonials live in big colonies. Alone, they are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | With 3 or more bats in 6 blocks, it heals 1 health each 5 seconds | 10% less speed alone |
| Tier 2 | With 3 or more bats in 6 blocks, it heals 1 health each 8 seconds | 15% less speed alone |
| Tier 1 | With 3 or more bats in 6 blocks, it heals 1 health each 10 seconds | 20% less speed alone |

## Family points

The bat has 2 genes in each family, not 6. It uses the family rules of
[DESIGN.md](../DESIGN.md) for these species: see "Species with 2 genes in
each family". A family with both of its genes, and no gene of a second
family, is pure. "Major family alone" does not occur.

## Pressures

The bat uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `cold`, `heat`, `hunger`, and
`player`. In vanilla, no mob hunts the bat and it seldom falls, so no bat
gene uses `predator` or `fall`. Lava gives most `heat` deaths, and players
give most `player` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Echoer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sonar Ping | Echoer | `player` | It wakes when a player comes in 8 blocks, also a player that sneaks, and it flies away from the player | Players hear it from two times as far | Ears: tall ears with pale insides |
| Wall Sense | Echoer, sub Flitter | `heat` | It never flies into lava, fire, or water | 10% less speed | Head: a wide, folded nose leaf |

### Hanger genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Tight Grip | Hanger | `player` | While it hangs, it takes 50% less damage | After it wakes, it flies 20% slower for 3 seconds | Feet: dark, strong feet |
| Deep Roost | Hanger, sub Colonial | `cold` | It takes no damage from freezing, and it roosts only at light level 0 | 10% less speed in light | Body: long, dark fur on the back |

### Flitter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Membrane Dart | Flitter | `player` | 30% more speed | 10% less maximum health | Wings: long, thin wings with pale edges |
| Zig Flight | Flitter, sub Echoer | `player` | It steps aside from an aimed shot, one time each 6 seconds | 10% less maximum health | Wings: dark bars across the wing tips |
| Phantom Wing | Flitter | `player` | When a player comes in 8 blocks, it cries as a phantom, and the player takes it for a phantom | Cats scare it, as they scare phantoms, and 10% less maximum health | Wings: blue-gray wings with pale, ragged edges, as of a phantom |

### Guanobat genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Guano Drop | Guanobat | `hunger` | While it hangs, it drops bone meal one time each 20 minutes | 10% less speed | Body: a round, pale belly |
| Mushroom Bed | Guanobat, sub Hanger | `hunger` | One time each 10 minutes, a brown or a red mushroom grows on a dark block under its roost | 10% less maximum health | Body: brown flecks on the fur |

### Colonial genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Huddle Roost | Colonial | `cold` | With 3 or more bats in 6 blocks, it heals 1 health each 5 seconds | 10% less speed alone | Body: a pale collar of fur on the neck |
| Colony Alarm | Colonial, sub Echoer | `player` | When something hurts it, the bats in 16 blocks wake and fly away | Players hear the alarm from 32 blocks | Head: a pale, short face |

## Display and parasite genes

- Display genes: Sonar Ping and Colony Alarm. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Huddle Roost.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Echoers, Wall Sense | They change the random flight of the bat: it picks a new path that does not end in these blocks |
| Sonar Ping | It changes the wake range of a resting bat. It does not change the sound volume of other bats |
| Hangers, Tight Grip | They work as a damage taken effect while it rests |
| Deep Roost | It picks a roost with light level 0 |
| Flitters, Membrane Dart | They work as a speed in flight |
| Zig Flight | It works as the pillager Evasion |
| Guanobats, Guano Drop | They work as the timed drop of the chicken egg, with bone meal |
| Mushroom Bed | The mushroom grows on a block where a mushroom can stay, in 4 blocks below the roost |
| Colonials, Huddle Roost | "3 or more bats in 6 blocks" is a `grouped` state with a count of 3 |
| Colony Alarm | It works as a call on hurt. The called bats wake |
| All genes | The bat does not attack |
| Phantom Wing | A mimic gene. It plays the cry of a phantom, and the mob info panel shows a phantom to a player that does not know the gene. It works only while phantoms live in the same category, as [milestone-8.md](../milestone-8.md) says |

## Habitat selection

- In caves with lava, Wall Sense rises fast.
- Where players mine and kill bats, Sonar Ping, Membrane Dart, and Zig Flight
  rise.
- In the cold caves of the mountains, Deep Roost and Huddle Roost rise.
- A player who keeps a cave with many bats gets bone meal and mushrooms
  from the Guanobats.
- Darwin wrote that bats are the only mammals that reached the far islands
  of the ocean, as their wings carried them where no other mammal came.

## Spawning

- A bat takes its genes from the pool of the biome category where it
  spawns.
- The bat has no babies.

## Body

- The bat has the bat model: a head with two ears, a body, two wings with
  tips, and feet. Its texture is 32 x 32.
- It needs a new region map, `textures/region/bat.png`. The design uses the
  regions head, ears, body, wings, and feet.
- The two wings share their texture, so each wing mark shows on both wings.
- No gene changes the model.
- The bat is small and dark, so each mark uses a pale value to show at game
  scale.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Roosting Echoers | Echoer | Hanger | A safe roost that hears |
| Flitting Echoers | Echoer | Flitter | A fast flier that hears |
| Guano Echoers | Echoer | Guanobat | A roost that hears and feeds |
| Colony Echoers | Echoer | Colonial | A colony that hears |
| Echo Hangers | Hanger | Echoer | A safe roost that hears |
| Flitting Hangers | Hanger | Flitter | A safe roost and a fast flight |
| Guano Hangers | Hanger | Guanobat | A safe roost that feeds the cave |
| Colony Hangers | Hanger | Colonial | A safe roost in a colony |
| Echo Flitters | Flitter | Echoer | A fast flier that hears |
| Roosting Flitters | Flitter | Hanger | A fast flier with a safe roost |
| Guano Flitters | Flitter | Guanobat | A fast flier that feeds the cave |
| Colony Flitters | Flitter | Colonial | A fast flier in a colony |
| Echo Guanobats | Guanobat | Echoer | A cave feeder that hears |
| Roosting Guanobats | Guanobat | Hanger | A cave feeder with a safe roost |
| Flitting Guanobats | Guanobat | Flitter | A cave feeder that flies fast |
| Colony Guanobats | Guanobat | Colonial | A cave feeder in a colony |
| Echo Colonials | Colonial | Echoer | A colony that hears |
| Roosting Colonials | Colonial | Hanger | A colony with a safe roost |
| Flitting Colonials | Colonial | Flitter | A colony that flies fast |
| Guano Colonials | Colonial | Guanobat | A colony that feeds the cave |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Echoers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Horseshoe Bats | Echoer and Hanger | A roost that hears |
| Swift Echoes | Echoer and Flitter | A fast flier that hears |
| Fruit Bats | Echoer and Guanobat | A cave feeder that hears |
| Cave Choirs | Echoer and Colonial | A colony that hears |
| Ledge Darters | Hanger and Flitter | A safe roost and a fast flight |
| Guano Caves | Hanger and Guanobat | A safe roost that feeds the cave |
| Cluster Roosts | Hanger and Colonial | A safe roost in a colony |
| Moth Hunters | Flitter and Guanobat | A fast cave feeder |
| Dusk Swarms | Flitter and Colonial | A fast colony at dusk |
| Mushroom Colonies | Guanobat and Colonial | A colony that feeds the cave |

## Neutral

A neutral bat has no genes, or no family points.
It is a plain bat, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A bat region map, and the gene textures | All visuals |
| The family rules for 2 genes in each family | All families |
| A flight path that avoids lava, fire, and water | Echoers, Wall Sense |
| The wake range of a resting bat, and a roost by light level | Sonar Ping, Deep Roost |
| Less damage while it rests, and a slow flight after it wakes | Hangers, Tight Grip |
| A speed in flight | Flitters, Membrane Dart |
| A timed bone meal drop, and a mushroom that grows under the roost | Guanobats, Guano Drop, Mushroom Bed |
| A `grouped` state with a count of 3, with bats | Colonials, Huddle Roost |
| A check that the reused effects work on a bat: sidestep, regeneration, call on hurt, and the damage taken effects | Many genes |
