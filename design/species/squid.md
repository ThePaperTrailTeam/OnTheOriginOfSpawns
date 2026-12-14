# Squid

This document defines the families and the genes of the squid.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
All values are first drafts. The beta stage balances them.

The squid is a soft swimmer of the oceans and the rivers. It has 10 health.
It does not attack. It swims with pulses of its body and its eight arms.
When something hurts it, it squirts a cloud of ink and flees. Out of water,
it dies after some seconds. It drops ink sacs. Baby squid spawn with the
adults. Guardians and axolotls hunt it.
Its genes fit the ink, the pulse, the dark water, the grip, and the skin
colors. It shares no genes and no families with the other species.

The squid is a wild mob. It evolves by habitat selection: each death of a
squid counts in its pool. A death by a player counts half, as
[milestone-6.md](../milestone-6.md) says. It is a common animal with a
simple life. Thus it has 10 genes, not 30.

The glow squid uses the squid genes and adds its own glow. See "Glow
squid".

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

### Murkers

Murkers squirt thick ink. The ink costs them health.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its ink gives Blindness for 4 seconds to the mobs and players in 3 blocks | 10% less maximum health |
| Tier 2 | Its ink gives Blindness for 3 seconds to the mobs and players in 3 blocks | 15% less maximum health |
| Tier 1 | Its ink gives Blindness for 2 seconds to the mobs and players in 3 blocks | 20% less maximum health |

### Pulsers

Pulsers flee fast. Their bodies are thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | 10% less maximum health |
| Tier 2 | 20% more speed while it flees | 15% less maximum health |
| Tier 1 | 15% more speed while it flees | 20% less maximum health |

### Gloomdwellers

Gloomdwellers hide in dark water. In bright water, they are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In dark water, predators target it only in 6 blocks | 10% less speed in bright water |
| Tier 2 | In dark water, predators target it only in 9 blocks | 15% less speed in bright water |
| Tier 1 | In dark water, predators target it only in 11 blocks | 20% less speed in bright water |

### Clingers

Clingers grip the mobs that hurt them. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | A mob that hurts it gets Slowness for 3 seconds | 10% less speed |
| Tier 2 | A mob that hurts it gets Slowness for 2 seconds | 15% less speed |
| Tier 1 | A mob that hurts it gets Slowness for 1 second | 20% less speed |

### Chromatics

Chromatics change the color of their skin to match the water. The skin is
thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | While it does not flee, predators target it only in 6 blocks | 10% more damage taken |
| Tier 2 | While it does not flee, predators target it only in 9 blocks | 15% more damage taken |
| Tier 1 | While it does not flee, predators target it only in 11 blocks | 20% more damage taken |

## Family points

The squid has 2 genes in each family, not 6. It uses the family rules for 2
genes in each family, as the wandering trader does:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

## Pressures

The squid uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the squid, `drown` counts a death out
of water. Guardians and axolotls give most `predator` deaths. It needs no
new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Murker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Dense Ink | Murker | `predator` | Its ink gives Blindness for 4 seconds to the mobs and players in 3 blocks | 10% less maximum health | Body: a dark, ink-stained underside |
| Decoy Ink | Murker, sub Chromatic | `predator` | When it squirts ink, the attacker loses it as target for 4 seconds | 10% less speed | Body: a pale ring round the base of the arms |

### Pulser genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Jet Pulse | Pulser | `predator` | 30% more speed while it flees | 10% less maximum health | Body: long, pale streaks down the mantle |
| Shore Jet | Pulser, sub Gloomdweller | `drown` | Out of water, it jumps 2 blocks toward the nearest water, one time each 2 seconds | 10% less maximum health | Arms: pale tips on the arms |

### Gloomdweller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Eyes | Gloomdweller | `cold` | In dark water, predators target it only in 6 blocks, and it has 20% more speed | 10% less speed in bright water | Body: large, dark eyes with a pale rim |
| Pressure Skin | Gloomdweller, sub Clinger | `cold` | It takes no damage from freezing, and it has 2 armor | 10% less speed | Body: a thick, dark red mantle |

### Clinger genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sucker Grip | Clinger | `predator` | A mob that hurts it gets Slowness for 3 seconds | 10% less speed | Arms: rows of pale suckers on the arms |
| Ink Lash | Clinger, sub Murker | `player` | A player that hurts it gets Weakness for 3 seconds | 10% less maximum health | Arms: dark bands across the arms |

### Chromatic genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Skin Flash | Chromatic | `predator` | While it does not flee, predators target it only in 6 blocks | 10% more damage taken | Body: fine, shifting spots in the colors of the water |
| Dazzle Bands | Chromatic, sub Pulser | `player` | When a predator comes in 4 blocks, it flashes its bands, and the predator stops for 1 second, one time each 8 seconds | 10% less maximum health | Body: bright, pale bands across the mantle |

## Gene details

| Gene | Rules |
|---|---|
| Murkers, Dense Ink | They add Blindness to the vanilla ink cloud |
| Decoy Ink | It works as a target drop when it squirts ink |
| Pulsers, Jet Pulse | They work as a speed while it flees |
| Shore Jet | It works as a goal out of water |
| Gloomdwellers, Deep Eyes | "Dark water" is water with a light level of 7 or less. They work as the camouflage effect in dark water |
| Pressure Skin | It changes the armor of the squid |
| Clingers, Sucker Grip, Ink Lash | They work as a thorns effect with an effect and no damage |
| Chromatics, Skin Flash | They work as the camouflage effect while it does not flee |
| Skin Flash | The spots take the color of the water of the biome |
| Dazzle Bands | It works as a short Slowness V on the predator |
| All genes | The squid does not attack. "Predators" are guardians and axolotls |

## Glow squid

- The glow squid uses the squid genes, the squid families, and a glow squid
  region map.
- It is a different species. It has its own pools, in the dark water of the
  caves and the deep oceans.
- It adds its own glow: the gene marks of the glow squid glow where the
  vanilla glow squid glows. A mark that changes the glow keeps it bright, as
  the glow squid gives light.
- The Murker genes work with its glow ink.
- When something hurts a glow squid, it stops glowing for a while, as in
  vanilla. The marks stop glowing too.
- The glow squid is kin to the squid for hybrids. In a border, a hybrid can
  carry one gene of the other pool.

## Habitat selection

- Near ocean monuments, where guardians hunt, Dense Ink, Decoy Ink, and
  Jet Pulse rise.
- Near axolotls, Sucker Grip and Skin Flash rise.
- In the deep, dark oceans, Deep Eyes and Pressure Skin rise.
- Darwin wrote of the squid and the octopus that change color as they move
  over the rocks. He watched an octopus in a pool of the Cape Verde Islands
  change its color to hide. Skin Flash is that trick.

## Babies

- Baby squid spawn with the adults, as in vanilla.
- A baby takes its genes from the pool.
- A baby keeps its genes, but it shows no gene marks until it grows up.

## Body

- The squid has the squid model: a body and eight arms. Its texture is
  64 x 32.
- It needs new region maps, `textures/region/squid.png` and
  `textures/region/glow_squid.png`. The design uses the regions body and
  arms.
- The eight arms share their texture, so each arm mark shows on all arms.
- The baby squid has its own model.
- No gene changes the model.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Pulsing Murkers | Murker | Pulser | Ink and a fast escape |
| Gloom Murkers | Murker | Gloomdweller | Ink in the dark |
| Clinging Murkers | Murker | Clinger | Ink and a grip |
| Painted Murkers | Murker | Chromatic | Ink and a color change |
| Inking Pulsers | Pulser | Murker | A fast escape behind ink |
| Gloom Pulsers | Pulser | Gloomdweller | A fast escape into the dark |
| Clinging Pulsers | Pulser | Clinger | A fast escape and a grip |
| Painted Pulsers | Pulser | Chromatic | A fast escape and a color change |
| Inking Gloomdwellers | Gloomdweller | Murker | The dark and the ink |
| Pulsing Gloomdwellers | Gloomdweller | Pulser | The dark and a fast escape |
| Clinging Gloomdwellers | Gloomdweller | Clinger | The dark and a grip |
| Painted Gloomdwellers | Gloomdweller | Chromatic | The dark and a color change |
| Inking Clingers | Clinger | Murker | A grip and ink |
| Pulsing Clingers | Clinger | Pulser | A grip and a fast escape |
| Gloom Clingers | Clinger | Gloomdweller | A grip in the dark |
| Painted Clingers | Clinger | Chromatic | A grip and a color change |
| Inking Chromatics | Chromatic | Murker | A color change and ink |
| Pulsing Chromatics | Chromatic | Pulser | A color change and a fast escape |
| Gloom Chromatics | Chromatic | Gloomdweller | A color change in the dark |
| Clinging Chromatics | Chromatic | Clinger | A color change and a grip |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Murkers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Smoke Darters | Murker and Pulser | Ink and a fast escape |
| Abyss Inkers | Murker and Gloomdweller | Ink in the deep dark |
| Kraken Kin | Murker and Clinger | Ink and a hard grip |
| Cuttle Kin | Murker and Chromatic | Ink and a color change |
| Night Rockets | Pulser and Gloomdweller | A fast escape into the dark |
| Whip Arms | Pulser and Clinger | A fast escape and a grip |
| Flash Squid | Pulser and Chromatic | A fast escape that flashes |
| Vampire Squid | Gloomdweller and Clinger | A grip in the deep dark |
| Firefly Squid | Gloomdweller and Chromatic | Colors in the deep dark |
| Mimic Octopods | Clinger and Chromatic | A grip and a color change |

## Neutral

A neutral squid has no genes, or no family points.
It is a plain squid, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| Squid and glow squid region maps, and the gene textures. The glow squid marks glow | All visuals |
| The family rules for 2 genes in each family | All families |
| Blindness from the ink cloud, and a target drop when it squirts ink | Murkers, Dense Ink, Decoy Ink |
| A speed while it flees, and a jump toward water | Pulsers, Jet Pulse, Shore Jet |
| The camouflage effect in dark water and while it does not flee | Gloomdwellers, Chromatics, Deep Eyes, Skin Flash |
| A thorns effect with an effect and no damage | Clingers, Sucker Grip, Ink Lash |
| A flash that stops a predator | Dazzle Bands |
| Spots that take the color of the water | Skin Flash |
| A check that the reused effects work on a squid and a glow squid: camouflage, speed when, and the damage taken effects | Many genes |
