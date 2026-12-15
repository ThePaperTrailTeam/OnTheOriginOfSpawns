# Cat

This document defines the families and the genes of the cat.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The cat is a small hunter of the villages and the swamp huts. It has 10
health. A stray cat hunts rabbits and baby turtles. Creepers flee from a cat
in 6 blocks, and phantoms stay away from it. A player tames it with raw cod
or raw salmon, and breeds tame cats with the same fish. A tame cat follows
its owner, sits on beds and chests, and sleeps on the bed of its owner. When
its owner sleeps, it can bring a gift in the morning: rabbit hide, a rabbit
foot, string, a feather, raw chicken, rotten flesh, or a phantom membrane. It
takes no fall damage. It has 11 vanilla variants.
Its genes fit the hunt, the gift, the hiss, the hearth, and the perch. It
shares no genes and no families with the other species.

The cat is a bred mob. A bred kitten takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A stray cat evolves by habitat
selection: each death of a stray cat counts in the pool.

The ocelot uses the cat genes, with its own pool in the jungle. See
"Ocelot".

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

### Mousers

Mousers hunt pests. They also hunt the farm birds.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It hunts silverfish and endermites in 12 blocks, and its hits do 3 more damage to them | It hunts chickens in 4 blocks |
| Tier 2 | It hunts silverfish and endermites in 8 blocks, and its hits do 2 more damage to them | It hunts chickens in 6 blocks |
| Tier 1 | It hunts silverfish and endermites in 6 blocks, and its hits do 1 more damage to them | It hunts chickens in 8 blocks |

### Gifters

Gifters bring rich gifts. They wander from home.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its morning gift is a rare gift with a 40% chance | At night, it wanders up to 8 blocks from its owner |
| Tier 2 | Its morning gift is a rare gift with a 25% chance | At night, it wanders up to 12 blocks from its owner |
| Tier 1 | Its morning gift is a rare gift with a 15% chance | At night, it wanders up to 16 blocks from its owner |

### Hissers

Hissers drive away creepers and phantoms. They are small.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Creepers flee from it in 12 blocks | 10% less maximum health |
| Tier 2 | Creepers flee from it in 9 blocks | 15% less maximum health |
| Tier 1 | Creepers flee from it in 8 blocks | 20% less maximum health |

### Hearthcats

Hearthcats stay by their owner and heal the owner. They are lazy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its owner heals 1 health each 6 seconds while in 4 blocks of it | 10% less speed |
| Tier 2 | Its owner heals 1 health each 8 seconds while in 4 blocks of it | 15% less speed |
| Tier 1 | Its owner heals 1 health each 10 seconds while in 4 blocks of it | 20% less speed |

### Perchers

Perchers climb, leap, and hunt from above. They are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It jumps 2 blocks high, and its first hit from above does 3 more damage | 10% less maximum health |
| Tier 2 | It jumps 2 blocks high, and its first hit from above does 2 more damage | 15% less maximum health |
| Tier 1 | It jumps 1.5 blocks high, and its first hit from above does 1 more damage | 20% less maximum health |

## Pressures

The cat uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `cold`, `hunger`, and
`player`. A cat takes no fall damage, so no cat gene uses `fall`. Hostile
mobs give the `predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Mouser genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Mouse Pounce | Mouser | `hunger` | It hunts silverfish and endermites in 8 blocks | It hunts chickens in 8 blocks | Head: dark whisker spots on the muzzle |
| Slit Eyes | Mouser | `predator` | At night, 30% more speed, and it sees its prey from two times as far | 10% less maximum health | Head: pale yellow eyes with thin, dark pupils |
| Pest Patrol | Mouser, sub Hisser | `predator` | Spiders and cave spiders flee from it in 6 blocks | 10% less speed | Tail: dark rings round the tail |

### Gifter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Rich Gift | Gifter | `player` | Its morning gift is a rare gift with a 25% chance | 10% less maximum health | Body: a pale bib on the chest |
| Daily Gift | Gifter | `hunger` | It brings a gift each morning, also when its owner did not sleep | 10% less speed | Legs: pale mittens on the front paws |
| Moonlit Gift | Gifter, sub Mouser | `predator` | When it kills a mob at night, its owner gets one drop of that mob in the morning | At night, it wanders up to 16 blocks from its owner | Head: a dark "M" mark on the brow |

### Hisser genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Arched Back | Hisser | `predator` | Creepers flee from it in 12 blocks | 10% less maximum health | Body: a ridge of raised fur along the spine. This changes the model |
| Phantom Ward | Hisser | `predator` | Phantoms stay 32 blocks away from it | 10% less speed | Head: pale, wide ears with dark tips. This changes the model |
| Spit Hiss | Hisser, sub Hearthcat | `predator` | When a hostile mob comes in 4 blocks of its owner, the mob gets Slowness for 3 seconds, one time each 10 seconds | 10% less maximum health | Tail: a bushy tail with a dark tip. This changes the model |

### Hearthcat genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Purr | Hearthcat | `hunger` | Its owner heals 1 health each 6 seconds while in 3 blocks of it and still | It sits on beds and chests two times as often | Body: soft, long fur on the chest. This changes the model |
| Faithful | Hearthcat | `player` | It teleports to its owner from 6 blocks, not 12, and it never stays lost | 10% less speed | Head: a pale stripe down the nose |
| Bed Warmer | Hearthcat, sub Gifter | `cold` | When its owner sleeps next to it, the owner wakes with Regeneration for 30 seconds | 10% less speed | Body: a round, pale belly |

### Percher genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Nine Lives | Percher | `predator` | When a hit would kill it, it stays at 1 health and gets Regeneration for 5 seconds, one time each day | 10% less maximum health | Tail: a long, thin tail with a pale tip. This changes the model |
| Tree Leap | Percher | `predator` | It jumps 2 blocks high, and it follows its owner up walls of 2 blocks | 10% less maximum health | Legs: dark stripes on the legs |
| Ambush Perch | Percher, sub Mouser | `predator` | From 2 or more blocks above its prey, its pounce does 2 more damage | 10% less speed on flat ground | Body: dark stripes across the back |

## Display and parasite genes

- Display genes: Spit Hiss and Arched Back. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Nine Lives.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Mousers, Mouse Pounce | They add silverfish and endermites to the targets of the cat. The cat does not attack players |
| Mousers | The chicken hunt works as the vanilla hunt of the ocelot, on all chickens. A tame cat that sits does not hunt |
| Slit Eyes | It works as a speed at night, and as the follow range at night |
| Pest Patrol | It works as the creeper fear of vanilla, on spiders and cave spiders |
| Gifters, Rich Gift | A rare gift is a phantom membrane or a rabbit foot. The other gifts are as in vanilla |
| Daily Gift | The gift comes at dawn, to the place where its owner is |
| Moonlit Gift | The cat stores one drop of the last mob that it killed. It gives the drop as the gift, in place of a vanilla gift |
| Hissers, Arched Back | They change the range of the vanilla creeper fear |
| Phantom Ward | It changes the range of the vanilla phantom fear |
| Spit Hiss | It works as an aura round the owner, while the cat is in 8 blocks of the owner |
| Hearthcats, Purr | It works as a regeneration on the owner. "Still" means the owner does not move for 2 seconds |
| Faithful | It changes the teleport range of a tame cat |
| Bed Warmer | The cat must lie on the bed of the owner when the owner wakes |
| Nine Lives | It works as the totem effect, with no totem. It does not work against the void or `/kill` |
| Perchers, Tree Leap | It works as the jump strength |
| Ambush Perch | It works as the first strike effect, from above |
| Ocelot | "Owner" means a player that the ocelot trusts |

## Breeding

- A breeder selects for a pest hunter, for rich gifts, for a guard against
  creepers, for a cat that heals, or for an agile hunter.
- A Mouser line clears a mine of silverfish. A pure Mouser has whisker
  spots, slit eyes, and a ringed tail. Keep it away from the chickens.
- A Gifter line brings phantom membranes. A pure Gifter has a pale bib,
  pale mittens, and the dark "M" of the tabby.
- A Hisser line guards a base from creepers and phantoms. A pure Hisser
  has a raised ridge, wide ears, and a bushy tail.
- A Hearthcat line heals the player at home. A pure Hearthcat has a soft
  chest, a pale nose stripe, and a round belly. It is lazy.
- A Percher line climbs the roofs. A pure Percher has a long, thin tail,
  striped legs, and a striped back.
- Darwin wrote that cats wander at night, so a breeder cannot choose their
  mates, and that is why cats differ less than dogs. A tame cat in a closed
  room lets the player do what the breeders of old could not.

## Ocelot

- The ocelot uses the cat genes, the cat families, and an ocelot region
  map.
- It is a different species. It has its own pools, in the jungle.
- For an ocelot, "owner" means a player that it trusts. Thus, the Gifter
  and the Hearthcat genes work for a player that feeds it fish.
- An ocelot hunts chickens in vanilla. The Mouser downside does not change
  this.
- The marks of an ocelot take their colors from the ocelot texture, so they
  sit on its spots.

## Babies

- Kittens spawn as in vanilla, from breeding and with the stray cats.
- A bred kitten takes its genes from its parents.
- A kitten with no parents takes its genes from the pool.
- A kitten keeps its genes, but it shows no gene marks until it grows up.

## Body

- The cat has the feline model: a head with ears and a nose, a body, four
  legs, and a tail in two parts. Its texture is 64 x 32.
- It needs new region maps, `textures/region/cat.png` and
  `textures/region/ocelot.png`. The design uses the regions head, body,
  legs, and tail.
- A cat has 11 variants. The gene marks go over each of them. A mark is a
  shift of value on the colors of the variant, so it shows on the black cat
  and on the white cat.
- The collar of a tame cat draws over the gene marks.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs. Daily Gift shows on the front legs only, as the vanilla texture has
  a separate front leg.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Gift Mousers | Mouser | Gifter | A pest hunter that brings gifts |
| Hissing Mousers | Mouser | Hisser | A pest hunter that guards |
| Hearth Mousers | Mouser | Hearthcat | A pest hunter that stays home |
| Roof Mousers | Mouser | Percher | A pest hunter from above |
| Hunting Gifters | Gifter | Mouser | Gifts from the hunt |
| Hissing Gifters | Gifter | Hisser | Gifts from a guard |
| Hearth Gifters | Gifter | Hearthcat | Gifts by the bed |
| Roof Gifters | Gifter | Percher | Gifts from the roofs |
| Hunting Hissers | Hisser | Mouser | A guard that hunts pests |
| Gift Hissers | Hisser | Gifter | A guard that brings gifts |
| Hearth Hissers | Hisser | Hearthcat | A guard by the bed |
| Roof Hissers | Hisser | Percher | A guard on the roof |
| Hunting Hearthcats | Hearthcat | Mouser | A healer that hunts pests |
| Gift Hearthcats | Hearthcat | Gifter | A healer that brings gifts |
| Hissing Hearthcats | Hearthcat | Hisser | A healer that guards |
| Roof Hearthcats | Hearthcat | Percher | A healer that climbs |
| Hunting Perchers | Percher | Mouser | A climber that hunts pests |
| Gift Perchers | Percher | Gifter | A climber that brings gifts |
| Hissing Perchers | Percher | Hisser | A climber that guards |
| Hearth Perchers | Percher | Hearthcat | A climber that stays home |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Mousers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Barn Cats | Mouser and Gifter | A hunter with gifts |
| Ship Cats | Mouser and Hisser | A hunter that guards the hold |
| Kitchen Cats | Mouser and Hearthcat | A hunter by the stove |
| Alley Cats | Mouser and Percher | A hunter on the walls |
| Temple Cats | Gifter and Hisser | Gifts and a guard |
| Parlor Cats | Gifter and Hearthcat | Gifts by the bed |
| Moon Cats | Gifter and Percher | Gifts from the night roofs |
| Hearth Wardens | Hisser and Hearthcat | A guard that heals |
| Tower Cats | Hisser and Percher | A guard on the roof |
| Window Cats | Hearthcat and Percher | A healer on the sill |

## Neutral

A neutral cat has no genes, or no family points.
It is a plain cat, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| Cat and ocelot region maps, and the gene textures over the 11 cat variants and the ocelot, under the collar | All visuals |
| New targets for the cat hunt: silverfish, endermites, and chickens | Mousers, Mouse Pounce |
| The range of the creeper fear and the phantom fear, and a fear of the cat for spiders | Hissers, Arched Back, Phantom Ward, Pest Patrol |
| The chance and the kind of the morning gift, a gift with no sleep, and a gift of a stored drop | Gifters, Rich Gift, Daily Gift, Moonlit Gift |
| A wander range at night for a tame cat | Gifters, Moonlit Gift |
| A regeneration on the owner, an aura round the owner, and an effect when the owner wakes | Hearthcats, Purr, Spit Hiss, Bed Warmer |
| The teleport range of a tame cat, and the chance to sit on beds and chests | Faithful, Purr |
| The jump strength of a cat, and a first strike from above | Perchers, Tree Leap, Ambush Perch |
| A totem effect with no totem, one time each day | Nine Lives |
| The trust of an ocelot as the owner for genes | Ocelot |
| A check that the reused effects work on a cat: speed at night, follow range, regeneration, aura, first strike, and the damage taken effects | Many genes |
