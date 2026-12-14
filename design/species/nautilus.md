# Nautilus

This document defines the families and the genes of the nautilus.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The nautilus is a shelled swimmer of the oceans. It has 15 health, and its
charge does 3 damage. It resists a part of each push. It hunts pufferfish,
and poison does not hurt it. When something hurts it in water, it charges
its attacker. Out of water, it holds its breath for 15 seconds, and then it
drowns. A player tames it with a pufferfish, and breeds tame ones with fish.
A tame nautilus takes a saddle and nautilus armor. Its rider gets Breath of
the Nautilus, and the rider can make it dash forward. Then the dash needs 2
seconds to charge again.
Its genes fit the jet, the chambers of the shell, the breath, the hunt, and
the pearly shell. It shares no genes and no families with the other
species. The zombie nautilus is a different species with its own genes.

The nautilus is a bred mob. A bred baby takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild nautilus evolves by habitat
selection: each death of a wild nautilus counts in the pool. Drowned and
zombie nautiluses give most `predator` deaths.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 15, 3 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.
Each major family is a line that a breeder selects for.

### Siphoners

Siphoners dash far with a jet of water. Their bodies are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its dash is 30% stronger | 10% less maximum health |
| Tier 2 | Its dash is 20% stronger | 15% less maximum health |
| Tier 1 | Its dash is 15% stronger | 20% less maximum health |

### Chamberers

Chamberers control their depth with the gas in their shells. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It holds its breath out of water two times as long | 10% less speed |
| Tier 2 | It holds its breath out of water 1.5 times as long | 15% less speed |
| Tier 1 | It holds its breath out of water 1.25 times as long | 20% less speed |

### Breathgivers

Breathgivers share their breath. Their charge is weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its rider keeps Breath of the Nautilus for 30 seconds after it dismounts | 10% less damage |
| Tier 2 | Its rider keeps Breath of the Nautilus for 20 seconds after it dismounts | 15% less damage |
| Tier 1 | Its rider keeps Breath of the Nautilus for 15 seconds after it dismounts | 20% less damage |

### Pufferhunters

Pufferhunters charge hard. They are quick to anger.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more damage | A wild one charges a player that swims in 4 blocks |
| Tier 2 | 20% more damage | A wild one charges a player that swims in 6 blocks |
| Tier 1 | 15% more damage | A wild one charges a player that swims in 8 blocks |

### Nacreshells

Nacreshells grow a thick, pearly shell. The shell is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 6 armor | 10% less speed |
| Tier 2 | 4 armor | 15% less speed |
| Tier 1 | 3 armor | 20% less speed |

## Pressures

The nautilus uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the nautilus, `drown` counts a death
out of water. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Siphoner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Jet Siphon | Siphoner | `predator` | Its dash is 30% stronger | 10% less maximum health | Body: a pale rim on the low side of the body |
| Quick Jet | Siphoner | `player` | Its dash charges two times as fast | 10% less maximum health | Body: dark bands across the soft body |
| Ram Jet | Siphoner, sub Pufferhunter | `predator` | When it dashes into a hostile mob, the mob takes 3 damage | 10% less speed | Shell: a dark front edge of the shell |

### Chamberer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Chambers | Chamberer | `drown` | It holds its breath out of water two times as long | 10% less speed | Shell: many thin, pale lines of the chambers |
| Float Shell | Chamberer | `fall` | It rises two times as fast, and its rider takes no fall damage while it rides it | 10% less speed | Shell: a pale, light top of the shell |
| Abyss Shell | Chamberer, sub Nacreshell | `cold` | 20% more speed in a cold or a deep ocean, and it takes no damage from freezing | 10% less speed in a warm ocean | Shell: dark blue-gray bands |

### Breathgiver genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lingering Breath | Breathgiver | `player` | Its rider keeps Breath of the Nautilus for 30 seconds after it dismounts | 10% less maximum health | Body: a pale, soft body |
| Bubble Ring | Breathgiver | `drown` | Players in 4 blocks of it get Breath of the Nautilus, also when they do not ride it | 10% less speed | Body: pale spots round the eye |
| Lantern Eye | Breathgiver, sub Siphoner | `predator` | Its rider gets Night Vision while it rides it | 10% less maximum health | Body: a bright, pale ring round the eye |

### Pufferhunter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Puffer Bane | Pufferhunter | `hunger` | Two times the damage to pufferfish, and each pufferfish that it kills heals it 4 health | 10% less maximum health | Body: dark bands near the eye |
| Grudge Charge | Pufferhunter | `player` | It stays angry two times as long, and its charge is 30% faster | 10% less maximum health | Body: a red rim round the eye |
| Guard Charge | Pufferhunter, sub Breathgiver | `predator` | A tame one charges each mob that hurts its rider | 10% less speed | Shell: dark, wide stripes across the shell |

### Nacreshell genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Pearl Shell | Nacreshell | `player` | It drops 1 nautilus shell with a 25% chance | 10% less speed | Shell: a pearly, pale sheen |
| Thick Whorl | Nacreshell | `predator` | 4 armor | 10% less speed | Shell: a thick, dark whorl at the center |
| Armor Fit | Nacreshell, sub Chamberer | `predator` | Nautilus armor gives 50% more armor | 10% less speed | Shell: pale, worn marks where the armor sits |

## Display and parasite genes

- Display genes: Lantern Eye and Pearl Shell. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Thick Whorl.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Siphoners, Jet Siphon | They change the strength of the vanilla dash |
| Quick Jet | It changes the charge time of the vanilla dash |
| Ram Jet | It works as the camel Dash Kick, in water. It hurts only hostile mobs |
| Chamberers, Deep Chambers | They change the air supply of the nautilus out of water |
| Float Shell | It works as a speed up in water, and as the fall damage effect for the rider |
| Abyss Shell | It works as a speed in the cold and deep ocean biomes |
| Breathgivers, Lingering Breath | They give the effect for a time after the rider dismounts |
| Bubble Ring | It works as an aura with Breath of the Nautilus |
| Lantern Eye | The effect lasts while the player rides it |
| Pufferhunters | The downside works only for a wild nautilus |
| Puffer Bane | It works as a damage multiplier against pufferfish |
| Grudge Charge | It changes the anger time and the speed of the charge |
| Guard Charge | It adds the attacker of its rider to its targets |
| Nacreshells, Thick Whorl | They change the armor of the nautilus |
| Pearl Shell | It adds a nautilus shell to the drops |
| Armor Fit | It multiplies the armor of the nautilus armor. It does nothing with no armor |
| All genes | A gain that hurts acts on players only while a wild nautilus is angry, as in vanilla |

## Breeding

- A breeder selects for the dash, for long life out of water, for the
  breath of its rider, for a hard charge, or for a pearly shell.
- A Siphoner line is the fast mount of the sea. A pure Siphoner has a pale
  rim, dark body bands, and a dark shell edge.
- A Chamberer line goes deep and comes up fast. A pure Chamberer has pale
  chamber lines, a pale top, and blue-gray bands.
- A Breathgiver line is the diving bell of a player. A pure Breathgiver has
  a pale body, pale spots, and a bright eye ring.
- A Pufferhunter line clears the reefs. A pure Pufferhunter has dark bands,
  a red eye rim, and wide stripes. A wild one charges swimmers.
- A Nacreshell line carries a hard, pearly shell. A pure Nacreshell has a
  pearly sheen, a dark whorl, and worn armor marks.
- Darwin wrote of the nautilus as an old form that the sea kept with little
  change. Its chambered shell is the same since the time of the first
  fossils.

## Babies

- Babies spawn as in vanilla, from breeding and in the oceans.
- A bred baby takes its genes from its parents.
- A baby with no parents takes its genes from the pool.
- A baby keeps its genes, but it shows no gene marks until it grows up.

## Body

- The nautilus has the nautilus model: a coiled shell, a soft body with
  an eye, and a mouth. Its texture is 64 x 64.
- It needs a new region map, `textures/region/nautilus.png`. The design uses
  the regions shell and body. No mark goes on the mouth.
- The saddle and the nautilus armor draw over the gene marks.
- No gene changes the model.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Deep Siphoners | Siphoner | Chamberer | A fast dash in the deep |
| Breathing Siphoners | Siphoner | Breathgiver | A fast dash for a diver |
| Hunting Siphoners | Siphoner | Pufferhunter | A fast dash that strikes |
| Pearly Siphoners | Siphoner | Nacreshell | A fast dash in a hard shell |
| Jet Chamberers | Chamberer | Siphoner | The deep and a fast dash |
| Breathing Chamberers | Chamberer | Breathgiver | The deep with a diver |
| Hunting Chamberers | Chamberer | Pufferhunter | The deep and a hard charge |
| Pearly Chamberers | Chamberer | Nacreshell | The deep in a hard shell |
| Jet Breathgivers | Breathgiver | Siphoner | Breath and a fast dash |
| Deep Breathgivers | Breathgiver | Chamberer | Breath in the deep |
| Hunting Breathgivers | Breathgiver | Pufferhunter | Breath and a guard |
| Pearly Breathgivers | Breathgiver | Nacreshell | Breath in a hard shell |
| Jet Pufferhunters | Pufferhunter | Siphoner | A hard charge and a fast dash |
| Deep Pufferhunters | Pufferhunter | Chamberer | A hard charge in the deep |
| Breathing Pufferhunters | Pufferhunter | Breathgiver | A hard charge for a diver |
| Pearly Pufferhunters | Pufferhunter | Nacreshell | A hard charge in a hard shell |
| Jet Nacreshells | Nacreshell | Siphoner | A hard shell that dashes |
| Deep Nacreshells | Nacreshell | Chamberer | A hard shell in the deep |
| Breathing Nacreshells | Nacreshell | Breathgiver | A hard shell for a diver |
| Hunting Nacreshells | Nacreshell | Pufferhunter | A hard shell that charges |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Siphoners".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Trench Racers | Siphoner and Chamberer | A fast dash into the deep |
| Pearl Divers | Siphoner and Breathgiver | The mount of a diver |
| Reef Lancers | Siphoner and Pufferhunter | A dash that strikes |
| Armored Jets | Siphoner and Nacreshell | A fast, hard shell |
| Abyss Bells | Chamberer and Breathgiver | A diving bell for the deep |
| Depth Hunters | Chamberer and Pufferhunter | A hunter of the deep |
| Ammonite Kin | Chamberer and Nacreshell | An old, deep shell |
| Diver Guards | Breathgiver and Pufferhunter | Breath and a guard |
| Pearl Bells | Breathgiver and Nacreshell | Breath in a pearly shell |
| Reef Fortresses | Pufferhunter and Nacreshell | A hard charge in a hard shell |

## Neutral

A neutral nautilus has no genes, or no family points.
It is a plain nautilus, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A nautilus region map, and the gene textures under the saddle and the armor | All visuals |
| The strength and the charge time of the dash, and a hit on a dash | Siphoners, Jet Siphon, Quick Jet, Ram Jet |
| The air supply out of water | Chamberers, Deep Chambers |
| A speed up in water, and a speed in some ocean biomes | Float Shell, Abyss Shell |
| Breath of the Nautilus after the rider dismounts, as an aura, and Night Vision for the rider | Breathgivers, Lingering Breath, Bubble Ring, Lantern Eye |
| A charge at a swimming player, the anger time, the charge speed, and a charge at the attacker of its rider | Pufferhunters, Grudge Charge, Guard Charge |
| A nautilus shell in the drops, and a multiplier on the armor of nautilus armor | Pearl Shell, Armor Fit |
| A check that the reused effects work on a nautilus: fall damage, damage multiplier, and the damage taken effects | Many genes |
