# Fox

This document defines the families and the genes of the fox.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The fox is a small hunter of the taigas and the groves. It has 10 health,
and its bite does 2 damage. It sleeps in the day and hunts at night. It
hunts chickens, rabbits, fish, and baby turtles, and it pounces on its prey
from a high leap. It picks up items and carries one in its mouth. It eats
sweet berries from the bushes. It flees from players, wolves, and polar
bears. A player breeds foxes with sweet berries or glow berries, and a bred
kit trusts that player. It has 2 vanilla variants: red and snow.
Its genes fit the pounce, the fetch, the berries, the night, and the tail.
It shares no genes and no families with the other species.

The fox is a bred mob. A bred kit takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild fox evolves by habitat
selection: each death of a wild fox counts in the pool. Wolves and polar
bears are its main predators.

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

### Snowdivers

Snowdivers pounce hard. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its pounce does 3 more damage | 10% less maximum health |
| Tier 2 | Its pounce does 2 more damage | 15% less maximum health |
| Tier 1 | Its pounce does 1 more damage | 20% less maximum health |

### Fetchers

Fetchers bring items to the player that they trust. They are bold thieves.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It brings the items that it picks up to the player that it trusts | It picks up items that players drop, in 4 blocks |
| Tier 2 | It brings the items that it picks up to the player that it trusts, with a 50% chance | It picks up items that players drop, in 6 blocks |
| Tier 1 | It brings the items that it picks up to the player that it trusts, with a 30% chance | It picks up items that players drop, in 8 blocks |

### Berrypickers

Berrypickers gather berries. They strip the bushes.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When it eats from a berry bush, it drops 2 sweet berries on the ground | It eats from berry bushes two times as often |
| Tier 2 | When it eats from a berry bush, it drops 1 sweet berry on the ground | It eats from berry bushes 2.5 times as often |
| Tier 1 | When it eats from a berry bush, it drops 1 sweet berry on the ground with a 50% chance | It eats from berry bushes 3 times as often |

### Duskers

Duskers own the night. They are weak in the day.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | At night, 20% more speed and 20% more damage | In the day, 10% less speed |
| Tier 2 | At night, 15% more speed and 15% more damage | In the day, 15% less speed |
| Tier 1 | At night, 10% more speed and 10% more damage | In the day, 20% less speed |

### Brushtails

Brushtails have a thick coat and tail. The coat is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 armor | 10% less speed |
| Tier 2 | 2 armor | 15% less speed |
| Tier 1 | 1 armor | 20% less speed |

## Pressures

The fox uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Wolves and polar bears give most
`predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Snowdiver genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| High Pounce | Snowdiver | `hunger` | Its pounce does 2 more damage, and it pounces from 2 blocks farther | 10% less maximum health | Legs: pale lines on the backs of the legs |
| Snow Ear | Snowdiver | `cold` | It finds its prey from two times as far, also under snow | 10% less speed in the day | Ears: large ears with dark backs. This changes the model |
| Coop Raider | Snowdiver, sub Fetcher | `player` | A fox that trusts a player brings that player the drops of each animal that it kills | It hunts the chickens that players bred | Body: a dark saddle on the back |

### Fetcher genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Soft Mouth | Fetcher | `player` | It brings the items that it picks up to the player that it trusts | 10% less maximum health | Head: a pale, clean muzzle |
| Magpie Eye | Fetcher | `hunger` | It picks up items from two times as far, and it picks gold, emeralds, and diamonds first | It picks up items that players drop, in 12 blocks | Head: bright, pale eyes with a dark ring |
| Den Cache | Fetcher, sub Dusker | `hunger` | Each morning, a fox that trusts a player leaves the item that it holds at the bed of that player | It sleeps 2 hours longer each day | Tail: a pale band near the base of the tail |

### Berrypicker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Berry Gatherer | Berrypicker | `hunger` | When it eats from a berry bush, it drops 1 more sweet berry on the ground | It eats from berry bushes two times as often | Head: a red stain round the nose |
| Seed Spreader | Berrypicker | `hunger` | When it eats a berry, it plants a sweet berry bush on grass in 4 blocks, with a 10% chance | 10% less maximum health | Body: burrs in the fur of the flanks |
| Bramble Hide | Berrypicker, sub Brushtail | `predator` | While it stands in a berry bush, wolves and polar bears do not see it | 10% less speed | Legs: dark, rough fur on the legs |

### Dusker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Night Sight | Dusker | `predator` | At night, 20% more speed, and it finds its prey from two times as far | 10% less speed in the day | Head: a dark band from each eye to the nose |
| Light Sleeper | Dusker | `player` | When it sleeps, it wakes when a player comes in 16 blocks, also a player that sneaks | 10% less maximum health | Ears: tall, pale ears. This changes the model |
| Moon Trot | Dusker, sub Snowdiver | `predator` | At night, its first bite on a target does 3 more damage | 10% less damage in the day | Body: a dark stripe down the back |

### Brushtail genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Thick Brush | Brushtail | `cold` | It takes no damage from freezing, and it has 2 armor | 10% less speed in a hot biome | Tail: a thick, full tail with a white tip |
| Silver Coat | Brushtail | `predator` | In a snowy biome, wolves and polar bears target it only in 6 blocks | 10% less speed | Body: silver-gray tips on the fur |
| Tail Wrap | Brushtail, sub Dusker | `cold` | While it sleeps, it heals 1 health each 3 seconds | 10% less speed | Head: a soft, pale ruff on the cheeks |

## Display and parasite genes

- Display genes: Thick Brush and Magpie Eye. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Tail Wrap.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Snowdivers, High Pounce | They change the damage and the range of the vanilla pounce |
| Snow Ear, Night Sight | They work as the follow range for prey |
| Coop Raider | The drops fly to the trusted player, as the items of a Fetcher do |
| Fetchers, Soft Mouth | The fox walks to the player that it trusts and drops the item there. A wild fox with no trusted player keeps the item |
| Fetchers, Magpie Eye | "Items that players drop" means items that a player threw or that a player dropped on death. A fox does not take items from a chest |
| Den Cache | It works with the vanilla sleep of the fox |
| Berrypickers, Berry Gatherer | The berry drops next to the bush |
| Seed Spreader | It plants a bush of age 0 |
| Bramble Hide | It works as the camouflage effect in a berry bush, at range 0 |
| Duskers, Night Sight, Moon Trot | "Night" means the time when a fox does not sleep |
| Moon Trot | It works as the first strike effect |
| Light Sleeper | It changes the vanilla wake rule of the fox |
| Brushtails | They change the armor of the fox |
| Silver Coat | It works as the camouflage effect in the snowy biomes |
| Tail Wrap | It works as a regeneration while it sleeps |
| All genes | The fox does not attack players. A trusted fox acts for its player, as in vanilla |

## Breeding

- A breeder selects for a hunter, for a fetcher, for a berry farm, for a
  night guard, or for a thick coat.
- A Snowdiver line is the hunter of the snow. A pure Snowdiver has pale
  leg lines, big dark ears, and a dark saddle.
- A Fetcher line brings items home. A pure Fetcher has a pale muzzle,
  bright eyes, and a pale tail band. A wild Fetcher steals from players.
- A Berrypicker line gathers and plants berries. A pure Berrypicker has a
  red nose, burrs in its fur, and rough legs.
- A Dusker line hunts at night. A pure Dusker has dark eye bands, tall
  ears, and a dark back stripe.
- A Brushtail line is the fur of the snow. A pure Brushtail has a full,
  white-tipped tail, silver tips, and a pale ruff.
- Darwin met the fox of the Falkland Islands. It had no fear of man, and a
  sailor could kill it with a knife. A bred kit of any line trusts its
  breeder. A Light Sleeper does not.

## Babies

- Kits spawn as in vanilla, from breeding and with the wild foxes.
- A bred kit takes its genes from its parents, and it trusts the player that
  bred it, as in vanilla.
- A kit with no parents takes its genes from the pool.
- A kit keeps its genes, but it shows no gene marks until it grows up.

## Body

- The fox has the fox model: a head with ears and a nose, a body, four
  legs, and a tail. Its texture is 48 x 32.
- It needs a new region map, `textures/region/fox.png`. The design uses the
  regions head, ears, body, legs, and tail.
- The fox has 2 variants, red and snow, and a sleep texture for each. The
  gene marks go over each of these textures.
- The item in its mouth is the vanilla item. No gene adds a model to the
  mouth.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Fetching Snowdivers | Snowdiver | Fetcher | A hunter that brings the catch |
| Bramble Snowdivers | Snowdiver | Berrypicker | A hunter of the berry fields |
| Night Snowdivers | Snowdiver | Dusker | A hunter of the night |
| Brushed Snowdivers | Snowdiver | Brushtail | A hunter in a thick coat |
| Hunting Fetchers | Fetcher | Snowdiver | A fetcher that hunts |
| Berry Fetchers | Fetcher | Berrypicker | A fetcher of berries |
| Night Fetchers | Fetcher | Dusker | A fetcher of the night |
| Brushed Fetchers | Fetcher | Brushtail | A fetcher in a thick coat |
| Hunting Berrypickers | Berrypicker | Snowdiver | A berry picker that hunts |
| Fetching Berrypickers | Berrypicker | Fetcher | A berry picker that brings berries |
| Night Berrypickers | Berrypicker | Dusker | A berry picker of the night |
| Brushed Berrypickers | Berrypicker | Brushtail | A berry picker in a thick coat |
| Hunting Duskers | Dusker | Snowdiver | A night fox that hunts |
| Fetching Duskers | Dusker | Fetcher | A night fox that brings items |
| Bramble Duskers | Dusker | Berrypicker | A night fox in the brambles |
| Brushed Duskers | Dusker | Brushtail | A night fox in a thick coat |
| Hunting Brushtails | Brushtail | Snowdiver | A thick coat that hunts |
| Fetching Brushtails | Brushtail | Fetcher | A thick coat that brings items |
| Bramble Brushtails | Brushtail | Berrypicker | A thick coat in the brambles |
| Night Brushtails | Brushtail | Dusker | A thick coat of the night |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Snowdivers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Coop Thieves | Snowdiver and Fetcher | A hunter that steals |
| Hedge Foxes | Snowdiver and Berrypicker | A hunter of the hedges |
| Moon Hunters | Snowdiver and Dusker | A hunter under the moon |
| Arctic Foxes | Snowdiver and Brushtail | A hunter of the deep snow |
| Orchard Foxes | Fetcher and Berrypicker | A fetcher of fruit |
| Midnight Thieves | Fetcher and Dusker | A thief of the night |
| Silver Fetchers | Fetcher and Brushtail | A fetcher in a fine coat |
| Bramble Ghosts | Berrypicker and Dusker | A berry thief of the night |
| Briar Foxes | Berrypicker and Brushtail | A thick coat in the briars |
| Tundra Foxes | Dusker and Brushtail | A night fox of the snow |

## Neutral

A neutral fox has no genes, or no family points.
It is a plain fox, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A fox region map, and the gene textures over the 2 variants and their sleep textures | All visuals |
| The damage and the range of the pounce | Snowdivers, High Pounce |
| A fox that brings items and drops to a trusted player, and the pickup range and order | Fetchers, Soft Mouth, Magpie Eye, Coop Raider |
| A fox that picks up items that players drop | Fetchers, Magpie Eye |
| An item at the bed of the trusted player, and the sleep time of the fox | Den Cache |
| More berries from a bush, the chance to eat from a bush, and a bush that a fox plants | Berrypickers, Berry Gatherer, Seed Spreader |
| The wake rule of a sleeping fox | Light Sleeper |
| A speed and a damage by the time of day | Duskers, Night Sight, Moon Trot |
| A hunt of bred chickens | Coop Raider |
| A check that the reused effects work on a fox: follow range, camouflage, first strike, regeneration, and the damage taken effects | Many genes |
