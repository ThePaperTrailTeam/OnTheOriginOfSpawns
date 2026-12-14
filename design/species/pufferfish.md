# Pufferfish

This document defines the families and the genes of the pufferfish.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The pufferfish is a small fish of the warm and the lukewarm oceans. It has 3
health. When a player or a mob comes in 2 blocks, it puffs up in two steps.
While it puffs, it hurts and poisons each mob and player that touches
it. The Poison lasts 3 seconds at the first step and 6 seconds at the
second. Out of water, it flops and dies after some seconds. It drops a
pufferfish, and bone meal with a 5% chance. A player uses the pufferfish in
potions of Water Breathing, and a player tames a nautilus with it.
Axolotls and nautiluses hunt it.
Its genes fit the puff, the venom, the warning colors, the hide, and the
drift. It shares no genes and no families with the other species.

The pufferfish is a wild mob. It evolves by habitat selection: each death of
a pufferfish counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. It is a small fish with a simple
life. Thus it has 10 genes, not 30.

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

### Swellers

Swellers puff up fast and big. A puffed fish is slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It puffs up when a mob or a player comes in 4 blocks, two times as fast | 10% less speed |
| Tier 2 | It puffs up when a mob or a player comes in 3 blocks, 1.5 times as fast | 15% less speed |
| Tier 1 | It puffs up when a mob or a player comes in 3 blocks | 20% less speed |

### Venomspines

Venomspines carry a strong venom. The venom costs them health.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its Poison lasts two times as long | 10% less maximum health |
| Tier 2 | Its Poison lasts 1.5 times as long | 15% less maximum health |
| Tier 1 | Its Poison lasts 1.25 times as long | 20% less maximum health |

### Glarers

Glarers show bright colors as a warning. Players see them from far.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Axolotls and nautiluses do not hunt it, with a 60% chance | Players see it 10 blocks farther under water |
| Tier 2 | Axolotls and nautiluses do not hunt it, with a 40% chance | Players see it 15 blocks farther under water |
| Tier 1 | Axolotls and nautiluses do not hunt it, with a 30% chance | Players see it 20 blocks farther under water |

### Rockhiders

Rockhiders rest on the sea floor. They are slow to puff up.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | On the sea floor, predators target it only in 4 blocks | It puffs up 10% slower |
| Tier 2 | On the sea floor, predators target it only in 7 blocks | It puffs up 15% slower |
| Tier 1 | On the sea floor, predators target it only in 9 blocks | It puffs up 20% slower |

### Tidedrifters

Tidedrifters ride the warm currents. They cannot swim against them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Flowing water moves it 50% faster, and it lives two times as long out of water | 10% less speed against flowing water |
| Tier 2 | Flowing water moves it 30% faster, and it lives 1.5 times as long out of water | 15% less speed against flowing water |
| Tier 1 | Flowing water moves it 20% faster, and it lives 1.25 times as long out of water | 20% less speed against flowing water |

## Family points

The pufferfish has 2 genes in each family, not 6. It uses the family rules
for 2 genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The pufferfish uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the pufferfish, `drown` counts a death
out of water. Axolotls and nautiluses give most `predator` deaths. It needs
no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Sweller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Quick Puff | Sweller | `predator` | It puffs up two times as fast, when a mob or a player comes in 4 blocks | 10% less speed | Body: pale, stretched skin on the belly |
| Long Puff | Sweller, sub Venomspine | `player` | It stays puffed up two times as long | 10% less speed | Spines: long, pale spines on the full puff |

### Venomspine genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Sting | Venomspine | `predator` | Its Poison is Poison II | 10% less maximum health | Spines: dark tips on the spines |
| Nerve Toxin | Venomspine, sub Glarer | `player` | Its sting also gives Slowness for 3 seconds | 10% less maximum health | Body: dark purple spots on the back |

### Glarer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Warning Yellow | Glarer | `predator` | Axolotls and nautiluses do not hunt it, with a 60% chance | Players see it 10 blocks farther under water | Body: a bright yellow body with pale bands |
| Bright Spines | Glarer, sub Sweller | `predator` | When it puffs up fully, mobs in 4 blocks that hunt fish flee from it | 10% less speed | Spines: bright orange bases on the spines |

### Rockhider genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sand Rest | Rockhider | `predator` | On the sea floor, predators target it only in 4 blocks | It puffs up 20% slower | Body: sandy, mottled spots on the back |
| Coral Nook | Rockhider, sub Tidedrifter | `hunger` | In 2 blocks of coral, it heals 1 health each 4 seconds | 10% less speed away from coral | Fins: pink-tinted fins |

### Tidedrifter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Air Gulp | Tidedrifter | `drown` | It lives two times as long out of water, and out of water it puffs up to roll back into water | 10% less speed in water | Head: a wide, pale mouth line |
| Warm Drift | Tidedrifter, sub Rockhider | `cold` | It takes no damage from freezing, and flowing water moves it 50% faster | 10% less speed against flowing water | Tail: a pale tail fin with dark bars |

## Gene details

| Gene | Rules |
|---|---|
| Swellers, Quick Puff | They change the range and the speed of the vanilla puff |
| Long Puff | It changes the time before it deflates |
| Venomspines | They change the time of the vanilla Poison |
| Deep Sting | It changes the level of the vanilla Poison |
| Nerve Toxin | It adds Slowness to the vanilla sting |
| Glarers, Warning Yellow | The chance rolls when a predator first targets it. A predator that does not hunt it ignores it for 30 seconds |
| Glarers | The downside works as the camouflage effect, in reverse, for players |
| Bright Spines | It works as the creeper fear of the cat, with the mobs that hunt fish |
| Rockhiders, Sand Rest | They work as the camouflage effect while it touches the sea floor |
| Coral Nook | It works as a regeneration near coral |
| Tidedrifters, Warm Drift | They change the push of flowing water on the pufferfish |
| Air Gulp | The roll moves it 1 block toward the nearest water each 2 seconds |
| All genes | The pufferfish does not attack. Its sting hurts players as in vanilla. "Predators" are axolotls and nautiluses |

## Habitat selection

- Near axolotls and nautiluses, Warning Yellow, Bright Spines, and Sand Rest
  rise.
- Where players swim, Long Puff and Nerve Toxin rise. Reefs where players
  swim a lot grow stronger pufferfish.
- In shallow water and at the shore, Air Gulp rises.
- Darwin and Wallace wrote that bright colors can warn a hunter that the
  prey is bad to eat. Warning Yellow is a true warning, and the bluff of the
  tropical fish copies it.

## Spawning

- A pufferfish takes its genes from the pool of the biome category where it
  spawns.
- The pufferfish has no babies. A pufferfish from a bucket keeps its genes.

## Body

- The pufferfish has 3 models, one for each puff state: small, middle, and
  big. The big model has spines. Its texture is 32 x 32.
- It needs a new region map, `textures/region/pufferfish.png`. The design
  uses the regions head, body, spines, fins, and tail.
- The spine marks show on the middle and the big states. The other marks
  show on all states.
- No gene changes the model.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Venom Swellers | Sweller | Venomspine | A fast puff with strong venom |
| Bright Swellers | Sweller | Glarer | A fast puff in warning colors |
| Hidden Swellers | Sweller | Rockhider | A fast puff on the sea floor |
| Drifting Swellers | Sweller | Tidedrifter | A fast puff on the current |
| Puffing Venomspines | Venomspine | Sweller | Strong venom and a fast puff |
| Bright Venomspines | Venomspine | Glarer | Strong venom in warning colors |
| Hidden Venomspines | Venomspine | Rockhider | Strong venom on the sea floor |
| Drifting Venomspines | Venomspine | Tidedrifter | Strong venom on the current |
| Puffing Glarers | Glarer | Sweller | A warning and a fast puff |
| Venom Glarers | Glarer | Venomspine | A warning with strong venom |
| Hidden Glarers | Glarer | Rockhider | A warning on the sea floor |
| Drifting Glarers | Glarer | Tidedrifter | A warning on the current |
| Puffing Rockhiders | Rockhider | Sweller | A hide and a fast puff |
| Venom Rockhiders | Rockhider | Venomspine | A hide with strong venom |
| Bright Rockhiders | Rockhider | Glarer | A hide with a warning |
| Drifting Rockhiders | Rockhider | Tidedrifter | A hide on the current |
| Puffing Tidedrifters | Tidedrifter | Sweller | A drift and a fast puff |
| Venom Tidedrifters | Tidedrifter | Venomspine | A drift with strong venom |
| Bright Tidedrifters | Tidedrifter | Glarer | A drift in warning colors |
| Hidden Tidedrifters | Tidedrifter | Rockhider | A drift that hides |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Swellers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Porcupinefish | Sweller and Venomspine | A big puff with strong venom |
| Sun Puffers | Sweller and Glarer | A big, bright puff |
| Stone Puffers | Sweller and Rockhider | A puff from the sea floor |
| Balloon Drifters | Sweller and Tidedrifter | A puff on the current |
| Fugu | Venomspine and Glarer | Strong venom in warning colors |
| Stonefish Kin | Venomspine and Rockhider | Strong venom on the sea floor |
| Toxic Drifters | Venomspine and Tidedrifter | Strong venom on the current |
| Lantern Puffers | Glarer and Rockhider | A warning on the sea floor |
| Beacon Drifters | Glarer and Tidedrifter | A warning on the current |
| Reef Tumblers | Rockhider and Tidedrifter | A hide on the current |

## Neutral

A neutral pufferfish has no genes, or no family points.
It is a plain pufferfish, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A pufferfish region map for the 3 puff states, and the gene textures | All visuals |
| The family rules for 2 genes in each family | All families |
| The range, the speed, and the time of the puff | Swellers, Quick Puff, Long Puff, Rockhiders |
| The time and the level of the Poison, and Slowness with the sting | Venomspines, Deep Sting, Nerve Toxin |
| A chance that a predator does not hunt it, and a fear of the puffed fish | Glarers, Warning Yellow, Bright Spines |
| A view range for players under water | Glarers |
| The camouflage effect on the sea floor, and a regeneration near coral | Rockhiders, Sand Rest, Coral Nook |
| The push of flowing water, the time out of water, and a roll toward water | Tidedrifters, Air Gulp, Warm Drift |
| Genes kept in a bucket of pufferfish | All genes |
