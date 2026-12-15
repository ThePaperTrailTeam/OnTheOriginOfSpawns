# Goat

This document defines the families and the genes of the goat.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The goat is a neutral mob of the snowy slopes and the high peaks. It has 10
health. It jumps high and takes less damage from falls. From time to time it
lowers its head and rams a player or a mob, with a hard push. A screaming
goat rams more often. When its horns hit a hard block, a horn can fall off.
A player breeds goats with wheat.
Its genes fit the ram, the climb, the scream, the hard body, and the cold of
the peaks. It shares no genes and no families with the other species.

The goat is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and babies spawn as in vanilla. A bred baby takes its genes from its
parents, and another baby from the pool. A player cannot
tame a goat, so the rules of tame mobs do not apply.

A goat is not angry as a wolf is. It rams when its ram is ready. So a gain
that acts on players works on the target of its ram, and on a player that
hurt it.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 30, 6 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.

### Headbutters

Headbutters ram very hard. Their bodies are small.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more ram damage | 10% less maximum health |
| Tier 2 | 20% more ram damage | 15% less maximum health |
| Tier 1 | 15% more ram damage | 20% less maximum health |

### Crags

Crags jump very high. They cannot take a hit.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% higher jumps | 10% more damage taken |
| Tier 2 | 20% higher jumps | 15% more damage taken |
| Tier 1 | 15% higher jumps | 20% more damage taken |

### Screamers

Screamers ram often. Each ram is soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It rams 1.5 times as often | 10% less damage |
| Tier 2 | It rams 1.3 times as often | 15% less damage |
| Tier 1 | It rams 1.2 times as often | 20% less damage |

### Hornplates

Hornplates have hard plates of horn in their skin. The plates are heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less speed |
| Tier 2 | 3 more armor | 15% less speed |
| Tier 1 | 2 more armor | 20% less speed |

### Snowfoots

Snowfoots run fast on snow. Off the snow they are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more speed on snow | 10% less speed off snow |
| Tier 2 | 15% more speed on snow | 15% less speed off snow |
| Tier 1 | 10% more speed on snow | 20% less speed off snow |

## Pressures

The goat uses `projectile`, `melee`, `explosion`, `fall`, `fire`,
`unreached`, `spotted`, `alone`, `crowd`, `critical`, `player_death`,
`cold`, `snow`, `warm`, and `shield`. An iron golem does not attack a goat,
so it does not use `golem`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Headbutter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Skull | Headbutter | `melee` | 20% more ram damage | 10% less speed | Head: a dark, thick brow |
| Long Charge | Headbutter | `unreached` | It rams from two times as far | 10% less maximum health | Hind legs: a long, pale stripe |
| Shield Buster | Headbutter | `shield` | Its ram disables a raised shield for 5 seconds | 10% less maximum health | Head: chipped, dark horns |
| Hard Shove | Headbutter | `spotted` | Its ram pushes the target 50% farther | 10% less damage | Body: a broad, dark chest |
| Ram Fury | Headbutter | `alone` | 30% more damage while its health is under half | 10% less maximum health | Body: red scars on the flanks |
| Iron Horns | Headbutter, sub Hornplate | `crowd` | Its ram damages armor two times as much | 10% less speed | Head: gray horns with dark rings |

### Crag genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Peak Jump | Crag | `unreached` | 30% higher jumps | 10% less maximum health | Legs: strong hind legs with dark bands |
| Soft Hooves | Crag | `fall` | It takes no damage from falls | 10% less speed | Legs: pale hooves |
| Cliff Toss | Crag | `crowd` | Its ram also throws the target 2 blocks up | 10% less damage | Legs: dark knees |
| Ledge Leap | Crag | `alone` | It leaps at its target from 3 to 6 blocks away | 10% less maximum health | Body: a long, lean back |
| Crag Dodge | Crag | `projectile` | It steps aside from an aimed shot, one time each 8 seconds | 10% less maximum health | Body: gray patches like rock on the sides |
| Snow Step | Crag, sub Snowfoot | `snow` | It walks on powder snow and does not sink | 10% less damage | Legs: white, furry legs |

### Screamer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Alarm Bleat | Screamer | `spotted` | When something hurts it, the goats in 24 blocks ram the attacker | Players hear it from two times farther | Head: a long, pale beard |
| Mad Ram | Screamer | `melee` | It rams two times as often | 10% less maximum health | Head: red eyes |
| Peak Grudge | Screamer | `player_death` | After it kills a player, it rams the nearest other player in 24 blocks | 10% less speed | Head: a pink scar from the eye across the muzzle |
| Herd Bleat | Screamer | `crowd` | 5% more damage for each goat in 8 blocks, up to 20% | 10% less maximum health | Body: a dark stripe down the back |
| Dread Bleat | Screamer | `alone` | Players in 4 blocks get Weakness | 10% less maximum health | Head: dark rings round the eyes |
| Mad Charge | Screamer, sub Headbutter | `critical` | Its first hit on a player does 30% more damage | 10% less maximum health | Head: a red mark on the brow |

### Hornplate genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Horn Shell | Hornplate | `melee` | 2 more armor | 10% less speed | Body: hard plates of horn on the back. This changes the model |
| Thick Fleece | Hornplate | `projectile` | 30% less damage from projectiles | 10% less speed | Body: long, shaggy fur on the sides |
| Rock Coat | Hornplate | `explosion` | Half the damage from explosions | 10% less speed | Body: gray, stony patches on the rump |
| Singed Fleece | Hornplate | `fire` | Half the damage from fire | 10% less maximum health | Body: singed, brown fur on the back |
| Stone Brow | Hornplate | `critical` | A critical hit does no extra damage to it | 10% less speed | Head: a gray, stony brow |
| Stiff Legs | Hornplate, sub Crag | `fall` | Half the damage from falls | 10% less speed | Hind legs: thick, gray bands |

### Snowfoot genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Ice Beard | Snowfoot | `cold` | It takes no damage from freezing | 10% less speed | Head: frost under the jaw and on the muzzle |
| Snow Blend | Snowfoot | `snow` | Players more than 16 blocks away cannot see it while it snows | 10% less maximum health | Body: white patches on the sides |
| Frost Ram | Snowfoot | `warm` | Its ram freezes the target for 2 seconds | 10% less damage | Head: frost on the horns |
| Peak Born | Snowfoot | `unreached` | 20% more maximum health in a cold biome | 10% less speed | Body: thick, white fur on the neck |
| Snow Slide | Snowfoot | `explosion` | When it dies, it leaves powder snow round it | 10% less maximum health | Body: snow on the back |
| Echo Peak | Snowfoot, sub Screamer | `spotted` | When it first targets a player, the goats in 24 blocks target that player | Players hear it from two times farther | Head: wide, pale ears |

## Display and parasite genes

- Display genes: Iron Horns and Alarm Bleat. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Horn Shell and Peak Born.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Headbutters, Thick Skull | "Ram damage" is the damage of the vanilla ram |
| Screamers, Mad Ram | "Rams more often" makes the cooldown of the vanilla ram shorter |
| Crags, Peak Jump | They change the jump of the goat, also its long jump |
| Snowfoots | "On snow" is the `on_snow` state |
| Long Charge | It doubles the largest distance at which the goat starts a ram |
| Shield Buster | It works as the shield break of the creaking |
| Hard Shove | It multiplies the push of the vanilla ram |
| Ram Fury | "Its health is under half" is the `wounded` state |
| Iron Horns | It works as the cave spider Corrosive, with the ram |
| Soft Hooves, Stiff Legs | They change the fall damage after the vanilla fall rule of the goat |
| Cliff Toss | It works as the breeze wind lift, on a ram |
| Ledge Leap | It works as the zombie Lunger |
| Crag Dodge | It works as the pillager Evasion |
| Snow Step | It works as the stray walk on powder snow |
| Alarm Bleat | It works as the vindicator Alarm Bell. The called goats ram the attacker when their ram is ready |
| Peak Grudge | It works as the target after kill effect |
| Herd Bleat | It works as the pillager Rally Cry, with goats |
| Dread Bleat | It works as an aura |
| Mad Charge | It works as the first strike effect |
| Stone Brow | It works as the critical immunity effect |
| Snow Blend | It works as the hide from afar effect, in the `snowing` state |
| Frost Ram | It works as the stray freeze on hit, with the ram |
| Peak Born | It works as an attribute in the `cold_biome` state |
| Snow Slide | It works as a death block, with powder snow, only on air blocks |
| Echo Peak | It works as a call on sight |
| All genes | A gain that acts on players works on the target of its ram and on a player that hurt it |

## Babies

- Baby goats spawn as in vanilla, from breeding and with the adults. No gene
  is the only source of babies.
- A bred baby takes its genes from its two parents, as
  [milestone-6.md](../milestone-6.md) says. Another baby takes its genes
  from the pool.

## Body

- The goat has the goat model: a head with two horns, a beard, and ears, a
  body, and four legs. Its texture is 64 x 64.
- A goat can lose its horns. The marks on the horns show only while it has
  them.
- It needs a new region map, `textures/region/goat.png`.
- One gene changes the model: Horn Shell. No gene model is in the mouth. No
  gene has claws or nails.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Cliff Headbutters | Headbutter | Crag | A hard ram from the cliffs |
| Loud Headbutters | Headbutter | Screamer | A hard ram, again and again |
| Plated Headbutters | Headbutter | Hornplate | A hard ram in hard plates |
| Snow Headbutters | Headbutter | Snowfoot | A hard ram on the snow |
| Ramming Crags | Crag | Headbutter | A jump to a hard ram |
| Loud Crags | Crag | Screamer | A loud jumper |
| Plated Crags | Crag | Hornplate | A jumper in hard plates |
| Snow Crags | Crag | Snowfoot | A jumper on the snow |
| Hard Screamers | Screamer | Headbutter | Loud, hard rams |
| Cliff Screamers | Screamer | Crag | A loud jumper that rams |
| Plated Screamers | Screamer | Hornplate | Loud rams in hard plates |
| Snow Screamers | Screamer | Snowfoot | Loud rams on the snow |
| Ramming Plates | Hornplate | Headbutter | Hard plates with a hard ram |
| Cliff Plates | Hornplate | Crag | Hard plates that jump |
| Loud Plates | Hornplate | Screamer | Hard plates that ram often |
| Snow Plates | Hornplate | Snowfoot | Hard plates on the snow |
| Ramming Snowfoots | Snowfoot | Headbutter | A fast ram on the snow |
| Cliff Snowfoots | Snowfoot | Crag | A fast jumper on the snow |
| Loud Snowfoots | Snowfoot | Screamer | A fast, loud goat on the snow |
| Plated Snowfoots | Snowfoot | Hornplate | Hard plates that run on the snow |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Headbutters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Mountain Rams | Crag and Headbutter | Hard rams from the cliffs |
| Thunder Rams | Headbutter and Screamer | Hard rams, again and again |
| Plated Rams | Hornplate and Headbutter | Hard rams in hard plates |
| Glacier Rams | Headbutter and Snowfoot | Hard rams on the snow |
| Echo Cliffs | Crag and Screamer | Loud jumpers |
| Stone Cliffs | Crag and Hornplate | Jumpers in hard plates |
| Snow Cliffs | Crag and Snowfoot | Jumpers on the snow |
| Iron Bleats | Hornplate and Screamer | Loud rams in hard plates |
| Blizzard Bleats | Screamer and Snowfoot | Loud rams in the snow |
| Frost Shields | Hornplate and Snowfoot | Hard plates in the snow |

## Neutral

A neutral goat has no genes, or no family points.
It is a plain goat, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A goat region map, and the gene textures and gene models on the goat model, with the horns and the baby | All visuals |
| The goat in the tag `#originofspawns:neutral_fighters` | All genes |
| The damage, the push, the cooldown, and the start distance of the vanilla ram | Headbutters, Screamers, Thick Skull, Long Charge, Hard Shove, Mad Ram |
| The jump of the goat, also its long jump | Crags, Peak Jump |
| Shield break, armor break, wind lift, and freeze on hit with the ram | Shield Buster, Iron Horns, Cliff Toss, Frost Ram |
| Gains that act on players work on the target of the ram and on a player that hurt it | All genes |
| A call that makes the goats ram the attacker | Alarm Bleat |
| A check that the reused effects work on a goat: leap, sidestep, walk on powder snow, target after kill, rally, aura, first strike, critical immunity, hide from afar, attribute when, death block, call on sight, and the damage taken effects | Many genes |
