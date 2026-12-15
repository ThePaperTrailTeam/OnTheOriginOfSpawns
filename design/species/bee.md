# Bee

This document defines the families and the genes of the bee.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
All values are first drafts. The beta stage balances them.

The bee is a small, flying, neutral mob of the flower forests, the plains,
and the meadows. It lives in a bee nest or a beehive. It has 10 health. Its
sting does 2 damage on Normal and gives Poison. After it stings, it loses its
stinger and dies soon. When a player hurts a bee or breaks its nest, the bees
near it get angry at that player. A player breeds bees with flowers. A bee is
an arthropod, so Bane of Arthropods hurts it more.
Its genes fit the sting, the venom, the swarm, the fast flight, and the hard
shell. It shares no genes and no families with the other species.

The bee is a neutral mob that fights the player.
[DESIGN.md](../DESIGN.md) gives the rules for these mobs: each death counts,
and babies spawn as in vanilla. A bred baby takes its genes from its
parents, and another baby from the pool. A player cannot
tame a bee, so the rules of tame mobs do not apply.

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

### Lancers

Lancers sting hard. Each sting takes longer.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more melee damage | It attacks 10% slower |
| Tier 2 | 20% more melee damage | It attacks 15% slower |
| Tier 1 | 15% more melee damage | It attacks 20% slower |

### Venomtails

Venomtails carry a strong venom. Their stings are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its hits give Hunger for 6 seconds | 10% less damage |
| Tier 2 | Its hits give Hunger for 4 seconds | 15% less damage |
| Tier 1 | Its hits give Hunger for 2 seconds | 20% less damage |

### Hivemates

Hivemates spread the anger of the hive far. Their bodies are weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When something hurts it, the anger reaches two times as far | 10% less maximum health |
| Tier 2 | When something hurts it, the anger reaches 1.5 times as far | 15% less maximum health |
| Tier 1 | When something hurts it, the anger reaches 1.25 times as far | 20% less maximum health |

### Skimmers

Skimmers fly fast at their prey. They cannot take a hit.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more flying speed while its target is a player | 10% more damage taken |
| Tier 2 | 15% more flying speed while its target is a player | 15% more damage taken |
| Tier 1 | 10% more flying speed while its target is a player | 20% more damage taken |

### Hardshells

Hardshells have a hard shell. The shell is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 more armor | 10% less flying speed |
| Tier 2 | 3 more armor | 15% less flying speed |
| Tier 1 | 2 more armor | 20% less flying speed |

## Pressures

The bee uses `projectile`, `melee`, `explosion`, `fire`, `unreached`,
`spotted`, `alone`, `crowd`, `critical`, `player_death`, `in_water`,
`night`, `shield`, and `bane`. A bee flies, so it does not use `fall`. An
iron golem does not attack a bee, so it does not use `golem`. It needs no
new pressure.

A bee that dies after it stings dies of its lost stinger, not of a player.
That death counts, but it matches no pressure of a player kill.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Lancer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Barbed Sting | Lancer | `melee` | 20% more damage | It attacks 15% slower | Tail: a swollen, dark root of the stinger |
| Second Sting | Lancer | `player_death` | It keeps its stinger after it stings, and it does not die of the lost stinger | 10% less maximum health | Tail: an amber base on the stinger |
| Needle Point | Lancer | `shield` | Its sting goes through a raised shield | 10% less maximum health | Tail: a pale tip on the stinger and a pale, worn root |
| Fury Sting | Lancer | `critical` | 30% more damage while its health is under half | 10% less maximum health | Body: red stripes on the back |
| Ambush Sting | Lancer | `spotted` | Its first hit on a player does 30% more damage | 10% less maximum health | Head: black rims round the eyes |
| Bitter Sting | Lancer, sub Venomtail | `bane` | Its hits give Nausea for 4 seconds | 10% less damage | Tail: a dull olive stain round the root of the stinger |

### Venomtail genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Venom | Venomtail | `melee` | The Poison of its sting lasts two times as long | 10% less maximum health | Body: a swollen, green tail end |
| Sap Venom | Venomtail | `crowd` | Its hits give Slowness for 3 seconds | 10% less damage | Body: amber stripes on the sides |
| Fog Venom | Venomtail | `alone` | Its hits give Blindness for 2 seconds | 10% less maximum health | Head: pale, gray antennae |
| Rot Venom | Venomtail | `critical` | Its hits give Wither for 2 seconds | 10% less maximum health | Body: black spots on the back |
| Venom Cloud | Venomtail | `explosion` | When it dies, it leaves a cloud of Poison | 10% less maximum health | Body: a pale cream belly at the back |
| Alarm Scent | Venomtail, sub Hivemate | `unreached` | When it hits a player, the bees in 16 blocks target that player | 10% less damage | Body: orange fuzz on the front of the back |

### Hivemate genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Hive Call | Hivemate | `spotted` | When something hurts it, it calls the bees in 24 blocks | Players hear it from two times farther | Head: dark antenna tips |
| Long Buzz | Hivemate | `melee` | Its anger lasts two times as long | 10% less maximum health | Head: red eyes |
| Hive Memory | Hivemate | `player_death` | After a player dies, it stays angry at that player for 5 minutes | 10% less flying speed | Head: a cream stripe down the face |
| Swarm Might | Hivemate | `crowd` | 5% more damage for each bee in 8 blocks, up to 20% | 10% less maximum health | Body: gold bands on the back |
| Smother | Hivemate | `alone` | Players in 3 blocks get Mining Fatigue | 10% less maximum health | Body: dark fuzz on the sides |
| Escort Flight | Hivemate, sub Skimmer | `unreached` | 20% more flying speed with 2 or more bees in 8 blocks | 10% less flying speed alone | Wings: dark veins in the wings |

### Skimmer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fast Wings | Skimmer | `unreached` | 20% more flying speed | 10% less maximum health | Wings: pale, bright wings |
| Zigzag | Skimmer | `projectile` | It steps aside from an aimed shot, one time each 8 seconds | 10% less maximum health | Body: zigzag stripes on the sides |
| Dive Sting | Skimmer | `alone` | It dives at its target from 4 to 8 blocks away | 10% less maximum health | Wings: black wing tips |
| Night Flight | Skimmer | `night` | 20% more flying speed at night | 10% less damage | Body: a dark blue sheen on the back |
| Flit | Skimmer | `melee` | It dodges a melee hit with a 15% chance | 10% less maximum health | Legs: pale legs and pale leg roots |
| Wet Wings | Skimmer, sub Hardshell | `in_water` | It takes no damage from drowning | 10% less flying speed | Body: a shiny, wet back |

### Hardshell genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Chitin | Hardshell | `melee` | 2 more armor | 10% less flying speed | Body: dark plates on the back |
| Soot Shell | Hardshell | `fire` | Half the damage from fire | 10% less maximum health | Body: soot on the back |
| Burst Shell | Hardshell | `explosion` | Half the damage from explosions | 10% less flying speed | Body: gray bands on the belly |
| Round Shell | Hardshell | `projectile` | 30% less damage from projectiles | 10% less flying speed | Body: a hard, round tail end |
| Bane Ward | Hardshell | `bane` | Half the extra damage of Bane of Arthropods | 10% less maximum health | Body: silver flecks on the back |
| Spiked Shell | Hardshell, sub Lancer | `critical` | A player that hits it in melee takes 1 damage | 10% less flying speed | Tail: short, stiff, pale hairs on the edge of the tail end |

## Display and parasite genes

- Display genes: Fury Sting, Swarm Might, and Hive Call. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Chitin.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Lancers, Barbed Sting | "Attacks slower" changes the time between two stings |
| Hivemates | The anger area of the vanilla bee grows by this multiplier, as for the wolf Bayers |
| Long Buzz, Hive Memory | They change the anger time of the bee, as for the wolf Hot Temper and Old Grudge |
| Skimmers, Hardshells, and the genes with flying speed | "Flying speed" is the `minecraft:flying_speed` attribute |
| Second Sting | The bee stings again after its attack time. A bee with this gene does not die of the lost stinger |
| Needle Point | It works as the pierce shields effect |
| Fury Sting | "Its health is under half" is the `wounded` state |
| Ambush Sting | It works as the first strike effect |
| Deep Venom | It multiplies the time of the Poison of the vanilla sting |
| Venom Cloud | It works as the zombie Bloat |
| Alarm Scent | It works as a call on a hit |
| Hive Call | It works as the vindicator Alarm Bell |
| Swarm Might | It works as the pillager Rally Cry, with bees |
| Smother | It works as an aura |
| Escort Flight | "2 or more bees in 8 blocks" is the `grouped` state |
| Zigzag | It works as the pillager Evasion |
| Dive Sting | It works as the phantom dive |
| Flit | It works as the dodge of a melee hit |
| Bane Ward | It works as the silverfish resist of Bane of Arthropods |
| Spiked Shell | It works as the thorns effect |
| All genes | A gain that acts on players works while the bee is angry, as for the wolf |

## Babies

- Baby bees spawn as in vanilla, from breeding. No gene is the only source
  of babies.
- A bred baby takes its genes from its two parents, as
  [milestone-6.md](../milestone-6.md) says. Another baby takes its genes
  from the pool.

## Body

- The bee has the bee model: a body with a stinger, two antennae, two
  wings, and three pairs of legs. Its texture is 64 x 64.
- The bee has an angry texture, a texture with nectar, and an angry texture
  with nectar. The gene marks go over each of these textures.
- It needs a new region map, `textures/region/bee.png`.
- No gene changes the model. The bee is small, so each mark must be bold
  and clear from the normal play distance.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Venom Lancers | Lancer | Venomtail | A hard sting with venom |
| Hive Lancers | Lancer | Hivemate | Hard stings in a swarm |
| Dart Lancers | Lancer | Skimmer | A hard sting from the air |
| Shell Lancers | Lancer | Hardshell | A hard sting behind a shell |
| Sharp Venoms | Venomtail | Lancer | Venom on a hard sting |
| Hive Venoms | Venomtail | Hivemate | Venom in a swarm |
| Dart Venoms | Venomtail | Skimmer | Venom from a fast flight |
| Shell Venoms | Venomtail | Hardshell | Venom behind a shell |
| Sting Hives | Hivemate | Lancer | A swarm that stings hard |
| Venom Hives | Hivemate | Venomtail | A swarm of venom |
| Dart Hives | Hivemate | Skimmer | A fast swarm |
| Shell Hives | Hivemate | Hardshell | A swarm in shells |
| Sting Darts | Skimmer | Lancer | A fast flight to a hard sting |
| Venom Darts | Skimmer | Venomtail | A fast flight with venom |
| Hive Darts | Skimmer | Hivemate | A fast flight in a swarm |
| Shell Darts | Skimmer | Hardshell | A fast flight in a shell |
| Sting Shells | Hardshell | Lancer | A shell with a hard sting |
| Venom Shells | Hardshell | Venomtail | A shell with venom |
| Hive Shells | Hardshell | Hivemate | Shells in a swarm |
| Dart Shells | Hardshell | Skimmer | A shell that flies fast |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Lancers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Hornet Kin | Lancer and Venomtail | Hard stings full of venom |
| War Hives | Lancer and Hivemate | A swarm of hard stings |
| Wasp Kin | Skimmer and Lancer | Fast, hard stings |
| Iron Hives | Hardshell and Lancer | Hard stings in shells |
| Plague Hives | Hivemate and Venomtail | A swarm of venom |
| Venom Darts Kin | Skimmer and Venomtail | Fast flights with venom |
| Bark Hives | Hardshell and Venomtail | Venom behind shells |
| Storm Hives | Skimmer and Hivemate | A fast, angry swarm |
| Armored Hives | Hardshell and Hivemate | A swarm in shells |
| Beetle Kin | Skimmer and Hardshell | A fast, hard shell |

## Neutral

A neutral bee has no genes, or no family points.
It is a plain bee, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A bee region map, and the gene textures over the normal, angry, nectar, and angry nectar textures, and on the baby | All visuals |
| The bee in the tag `#originofspawns:neutral_fighters` | All genes |
| The anger area and the anger time of the bee, and anger after the death of a player | Hivemates, Long Buzz, Hive Memory |
| A bee that keeps its stinger and does not die of the lost stinger | Second Sting |
| A multiplier on the time of the Poison of the sting | Deep Venom |
| `flying_speed` for a bee, also in `speed_when` | Skimmers, Hardshells, and the genes with flying speed |
| A check that the reused effects work on a bee: attack interval, pierce shields, first strike, damage dealt when, effect on hit, death cloud, call on hit, call on hurt, rally, aura, sidestep, dive, dodge melee, air loss, bane resist, thorns, and the damage taken effects | Many genes |
