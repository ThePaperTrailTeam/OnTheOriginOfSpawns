# Allay

This document defines the families and the genes of the allay.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The allay is a small, blue spirit of the pillager outposts and the woodland
mansions, where it sits in cages. It has 20 health, and it heals 1 health
each half second. It does not attack. It flies. When a player gives it an item,
it collects items of the same kind in 32 blocks and brings them to that
player, or to a note block that played near it. When it dances to a jukebox
and a player gives it an amethyst shard, it makes a copy of itself. Then it
waits 5 minutes before the next copy.
Its genes fit the collection, the copy, the song, the flight, and the
escape from the raiders. It shares no genes and no families with the other
species.

The allay is a wild mob. It evolves by habitat selection: each death of an
allay counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. The allay is a rare mob. Thus it
has 10 genes, not 30.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 10, 2 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.

### Collectors

Collectors find items from far. They fly slowly with a load.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It finds items in 64 blocks | 10% less speed while it carries items |
| Tier 2 | It finds items in 48 blocks | 15% less speed while it carries items |
| Tier 1 | It finds items in 40 blocks | 20% less speed while it carries items |

### Chimers

Chimers copy themselves often. Each copy is weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It waits only 2 minutes between two copies | Its copies have 10% less maximum health |
| Tier 2 | It waits only 3 minutes between two copies | Its copies have 15% less maximum health |
| Tier 1 | It waits only 4 minutes between two copies | Its copies have 20% less maximum health |

### Songkeepers

Songkeepers follow the music from far. They stay close to it.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It hears a note block in 32 blocks | It leaves a player to go to a note block that plays |
| Tier 2 | It hears a note block in 24 blocks | It leaves a player to go to a note block that plays, and 10% less speed |
| Tier 1 | It hears a note block in 20 blocks | It leaves a player to go to a note block that plays, and 20% less speed |

### Wisps

Wisps fly away from danger fast. They heal slowly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | It heals 1 health each 2 seconds |
| Tier 2 | 20% more speed while it flees | It heals 1 health each 3 seconds |
| Tier 1 | 15% more speed while it flees | It heals 1 health each 4 seconds |

### Freebirds

Freebirds escape from the raiders. They do not like cages.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Raiders and vexes target it only in 4 blocks | In a cage or a closed room, 10% less speed |
| Tier 2 | Raiders and vexes target it only in 8 blocks | In a cage or a closed room, 15% less speed |
| Tier 1 | Raiders and vexes target it only in 10 blocks | In a cage or a closed room, 20% less speed |

## Family points

The allay has 2 genes in each family, not 6. It uses the family rules for 2
genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The allay uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Raiders, vexes, and the hostile mobs that
it meets on its trips give the `predator` deaths. Lava gives the `heat`
deaths, as it follows items into lava. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Collector genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Wide Search | Collector | `hunger` | It finds items in 64 blocks | 10% less speed while it carries items | Head: large, bright eyes |
| Kin Sorter | Collector, sub Songkeeper | `player` | It also collects the items of the same kind as its item, for example all logs or all wool | 10% less maximum health | Arms: pale, bright tips on the hands |

### Chimer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Twin Chime | Chimer | `player` | It waits only 2 minutes between two copies | Its copies have 10% less maximum health | Body: a pale, violet band round the middle |
| Shard Saver | Chimer, sub Collector | `hunger` | When it makes a copy, it keeps the amethyst shard with a 50% chance | 10% less speed | Wings: violet flecks on the wings |

### Songkeeper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Note Follower | Songkeeper | `player` | It hears a note block in 32 blocks | It leaves a player to go to a note block that plays | Head: pale rings round the eyes |
| Lullaby | Songkeeper, sub Wisp | `predator` | While a jukebox plays in 16 blocks, it heals two times as fast | 10% less speed away from music | Body: a pale, soft patch on the chest |

### Wisp genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Ghost Flight | Wisp | `predator` | 30% more speed while it flees | It heals 1 health each 2 seconds | Wings: long, thin wings with clear edges |
| Phase Dodge | Wisp, sub Freebird | `player` | It steps aside from an attack, one time each 6 seconds | 10% less maximum health | Body: a faint, pale outline |

### Freebird genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Raider Ward | Freebird | `predator` | Raiders and vexes target it only in 4 blocks | In a cage or a closed room, 10% less speed | Head: a dark blue band across the brow |
| Sky Escape | Freebird, sub Wisp | `heat` | When something hurts it, or when its item falls into lava, it flies 8 blocks up and away | 10% less maximum health | Arms: dark blue arms |

## Gene details

| Gene | Rules |
|---|---|
| Collectors, Wide Search | They change the range in which it finds items. It still returns in 64 blocks of its player |
| Kin Sorter | It uses the item tags of vanilla, for example `#minecraft:logs`, `#minecraft:wool`, and `#minecraft:planks` |
| Chimers, Twin Chime | They change the vanilla wait of 5 minutes |
| Shard Saver | The shard stays in the hand of the player |
| Copies | A copy takes the genes of the allay that made it, by the parent rules with that allay as both parents. A mutation can happen |
| Songkeepers, Note Follower | They change the range in which it hears a note block |
| Lullaby | It works as a regeneration while music plays |
| Wisps, Ghost Flight | They work as a speed while it flees |
| Wisps | They change the vanilla heal of 1 health each half second |
| Phase Dodge | It works as the pillager Evasion, also against melee attacks |
| Freebirds, Raider Ward | They work as the camouflage effect against raiders and vexes |
| Sky Escape | It works as a jump on hurt, up. It also avoids lava when it goes to an item |
| All genes | The allay does not attack |

## Habitat selection

- Near outposts and mansions, Raider Ward, Phase Dodge, and Ghost Flight
  rise.
- Where allays follow items into lava, Sky Escape rises.
- A player with an allay farm selects too: the copies take the genes of the
  allay that made them. A line of Chimers fills a base with helpers.
- Darwin wrote of the use of a trait that the master likes, and of how the
  tame animal grows the trait. The allay is a helper that a player can grow.

## Spawning

- An allay takes its genes from the pool of the biome category where it
  spawns, in an outpost or a mansion.
- A copy takes the genes of the allay that made it.
- The allay has no babies.

## Body

- The allay has the allay model: a head, a body, two arms, and two wings.
  Its texture is 32 x 32.
- It needs a new region map, `textures/region/allay.png`. The design uses the
  regions head, body, arms, and wings.
- The marks keep the bright, soft colors of the vanilla texture.
- No gene changes the model.
- The two wings share their texture, so each wing mark shows on both wings.
  The same is true for the arms.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Chiming Collectors | Collector | Chimer | A far search and many copies |
| Song Collectors | Collector | Songkeeper | A far search that follows music |
| Wisp Collectors | Collector | Wisp | A far search and a fast escape |
| Free Collectors | Collector | Freebird | A far search, safe from raiders |
| Collecting Chimers | Chimer | Collector | Many copies that search far |
| Song Chimers | Chimer | Songkeeper | Many copies that follow music |
| Wisp Chimers | Chimer | Wisp | Many copies that escape fast |
| Free Chimers | Chimer | Freebird | Many copies, safe from raiders |
| Collecting Songkeepers | Songkeeper | Collector | Music and a far search |
| Chiming Songkeepers | Songkeeper | Chimer | Music and many copies |
| Wisp Songkeepers | Songkeeper | Wisp | Music and a fast escape |
| Free Songkeepers | Songkeeper | Freebird | Music, safe from raiders |
| Collecting Wisps | Wisp | Collector | A fast escape and a far search |
| Chiming Wisps | Wisp | Chimer | A fast escape and many copies |
| Song Wisps | Wisp | Songkeeper | A fast escape to the music |
| Free Wisps | Wisp | Freebird | A fast escape from raiders |
| Collecting Freebirds | Freebird | Collector | Safe from raiders, with a far search |
| Chiming Freebirds | Freebird | Chimer | Safe from raiders, with many copies |
| Song Freebirds | Freebird | Songkeeper | Safe from raiders, near music |
| Wisp Freebirds | Freebird | Wisp | Safe from raiders, with a fast escape |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Collectors".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Hoard Choirs | Collector and Chimer | Many copies that search far |
| Courier Spirits | Collector and Songkeeper | A courier to the note block |
| Scout Spirits | Collector and Wisp | A fast, far search |
| Outpost Runaways | Collector and Freebird | A far search, away from raiders |
| Bell Choirs | Chimer and Songkeeper | Many copies that sing |
| Echo Wisps | Chimer and Wisp | Many copies that escape fast |
| Free Choirs | Chimer and Freebird | Many copies, safe from raiders |
| Music Wisps | Songkeeper and Wisp | A fast escape to the music |
| Ballad Spirits | Songkeeper and Freebird | Music, safe from raiders |
| Will o' Wisps | Wisp and Freebird | A spirit that no raider catches |

## Neutral

A neutral allay has no genes, or no family points.
It is a plain allay, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| An allay region map, and the gene textures | All visuals |
| The family rules for 2 genes in each family | All families |
| The range to find items, a speed with a load, and items by tag | Collectors, Wide Search, Kin Sorter |
| The wait between two copies, the health of a copy, the genes of a copy, and a kept shard | Chimers, Twin Chime, Shard Saver |
| The range to hear a note block, a note block that wins over the player, and a regeneration near music | Songkeepers, Note Follower, Lullaby |
| A speed while it flees, the vanilla heal time, and a sidestep from melee | Wisps, Ghost Flight, Phase Dodge |
| The camouflage effect against raiders and vexes, a speed in a closed room, and a jump on hurt with lava avoidance | Freebirds, Raider Ward, Sky Escape |
