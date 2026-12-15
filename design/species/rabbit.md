# Rabbit

This document defines the families and the genes of the rabbit.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The rabbit is a small hopper of the grass, snow, and desert biomes. It has 3
health. It does not attack. It flees from players, wolves, and foxes. It
eats carrot crops. It drops rabbit hide, raw rabbit, and a rabbit foot with
a 10% chance. A player breeds it with dandelions, carrots, or golden
carrots. Wolves, foxes, and cats hunt it. It has 6 natural colors: brown,
white, black, black and white, gold, and salt and pepper. The color fits
the biome: white in the snow and gold in the desert. The Killer Bunny is a
seventh, hostile variant.
Its genes fit the litter, the bolt, the coat, the pelt, and the luck of
the rabbit foot. It shares no genes and no families with the other species.

The rabbit is a bred mob. A bred kit takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild rabbit evolves by habitat
selection: each death of a wild rabbit counts in the pool. Wolves and foxes
are its main predators.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 16: 4 for Shadecoat, and 3 for each other major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.
Each major family is a line that a breeder selects for.

### Kindlers

Kindlers have many kits. Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When it breeds, a second kit comes with a 50% chance | 10% less speed |
| Tier 2 | When it breeds, a second kit comes with a 30% chance | 15% less speed |
| Tier 1 | When it breeds, a second kit comes with a 20% chance | 20% less speed |

### Bolters

Bolters escape fast. They eat much.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | It eats carrot crops two times as often |
| Tier 2 | 20% more speed while it flees | It eats carrot crops 2.5 times as often |
| Tier 1 | 15% more speed while it flees | It eats carrot crops 3 times as often |

### Shadecoats

Shadecoats blend into their land. Out of it, they stand out.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In a biome that fits its color, predators target it only in 6 blocks | In a biome that does not fit its color, predators target it from 25% farther |
| Tier 2 | In a biome that fits its color, predators target it only in 9 blocks | In a biome that does not fit its color, predators target it from 40% farther |
| Tier 1 | In a biome that fits its color, predators target it only in 11 blocks | In a biome that does not fit its color, predators target it from 50% farther |

### Peltbearers

Peltbearers give hide and meat. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 1 more rabbit hide and 1 more raw rabbit | 10% less speed |
| Tier 2 | It drops 1 more rabbit hide | 15% less speed |
| Tier 1 | It drops 1 more rabbit hide with a 50% chance | 20% less speed |

### Charmers

Charmers carry luck. They are easy to catch.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops a rabbit foot with a 40% chance | It flees 2 blocks later |
| Tier 2 | It drops a rabbit foot with a 25% chance | It flees 3 blocks later |
| Tier 1 | It drops a rabbit foot with a 20% chance | It flees 4 blocks later |

## Pressures

The rabbit uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Wolves, foxes, and cats give most
`predator` deaths. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Kindler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Big Kindle | Kindler | `predator` | When it breeds, a second kit comes with a 50% chance | 10% less speed | Body: a soft, pale tuft of fur on the chest. This changes the model |
| Quick Kits | Kindler | `predator` | Its kits grow up two times as fast | 1 less maximum health | Ears: pink insides of the ears |
| Warren Digger | Kindler, sub Shadecoat | `cold` | When it flees on grass or dirt, it digs in, and the predators lose it as their target for 5 seconds | It eats carrot crops two times as often | Legs: dirt on the front paws |

### Bolter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Bound | Bolter | `predator` | Its hops go 30% farther while it flees | 1 less maximum health | Legs: long, dark hind feet. This changes the model |
| Jink | Bolter | `player` | It steps aside from an aimed shot, one time each 6 seconds | 10% less speed while it does not flee | Tail: a bright, pale tail that flashes when it hops |
| Hare Boxer | Bolter, sub Peltbearer | `predator` | When a fox, a wolf, or a cat attacks it, it strikes back for 2 damage | 1 less maximum health | Legs: dark, strong front legs |

### Shadecoat genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Snow Coat | Shadecoat | `cold` | In a snowy biome, predators target it only in 6 blocks, and it takes no damage from freezing | 10% less speed out of the snowy biomes | Body: white tips on the fur |
| Dust Coat | Shadecoat | `heat` | In a desert or a badlands, predators target it only in 6 blocks, and it takes half the damage from hot blocks | 10% less speed out of the hot biomes | Body: gold-brown tips on the fur |
| Still Freeze | Shadecoat, sub Bolter | `predator` | When a predator comes in 8 blocks while it sits in tall grass, ferns, or flowers, it freezes, and the predator does not see it | It flees 2 blocks later | Head: dark rings round the eyes |
| Cat Ears | Shadecoat | `predator` | Wolves and foxes do not hunt it | 1 less maximum health | Ears and head: short pointed ears and a dark face mask round the eyes and the nose, as the face of a cat |

### Peltbearer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Plush Pelt | Peltbearer | `cold` | It drops 1 more rabbit hide | 10% less speed | Body: dense, plush fur with soft, round tufts |
| Plump Haunch | Peltbearer | `player` | It drops 1 more raw rabbit | 10% less speed | Legs: thick, round haunches |
| Lop Ears | Peltbearer, sub Kindler | `heat` | It does not flee from players, and it follows a player with carrots from two times as far | It hears predators only in 4 blocks | Ears: long ears that hang down at the sides of the head. This changes the model |

### Charmer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lucky Foot | Charmer | `player` | It drops a rabbit foot with a 50% chance | 1 less maximum health | Legs: a pale hind foot |
| Clover Charm | Charmer | `hunger` | When a player feeds it a golden carrot, the player gets Luck for 5 minutes | It eats carrot crops two times as often | Head: a pale star on the brow |
| Moon Hare | Charmer, sub Shadecoat | `predator` | At night, hostile mobs do not target it, and a player in 4 blocks of it gets Luck | 20% less speed in the day | Body: a pale crescent on each flank |

## Display and parasite genes

- Display genes: Jink and Moon Hare. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Plush Pelt.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Kindlers, Big Kindle | The second kit takes its genes from the same parents, by the same rules. Each kit gets its own roll |
| Quick Kits | It changes the growth of its own kits |
| Warren Digger | It works as a target drop for the predators that chase it |
| Bolters, Long Bound | They work as a speed and a jump strength while it flees |
| Bolters | They change the chance that the rabbit eats a carrot crop |
| Jink | It works as the pillager Evasion |
| Hare Boxer | It works as a thorns effect against the attacker |
| Shadecoats | "A biome that fits its color" uses the vanilla color rules: white fits the snowy biomes, gold fits the desert, and the other colors fit the other biomes. "Predators" are wolves, foxes, cats, and hostile mobs |
| Snow Coat, Dust Coat | They work as the camouflage effect in their biomes |
| Still Freeze | It works as the camouflage effect in a plant block, at range 0 |
| Peltbearers, Plush Pelt, Plump Haunch | The extra meat is raw. It cooks when the rabbit dies in fire, as in vanilla |
| Lop Ears | It changes the flee rules of the rabbit and its tempt range |
| Charmers, Lucky Foot | They change the drop chance of the rabbit foot. Looting adds to it, as in vanilla |
| Charmers, Still Freeze | "It flees later" means the predator comes nearer before it runs |
| Clover Charm | A golden carrot still makes it ready to breed |
| Moon Hare | Luck works as an aura at night |
| The Killer Bunny | It uses the rabbit genes. A gain that acts on predators acts on players too while it is hostile |
| Cat Ears | A mimic gene. Wolves and foxes take it for a cat. Wolves leave cats alone, and foxes do not hunt cats, so they do not hunt it. Cats still hunt it. It works only while cats live in the same category, as [milestone-8.md](../milestone-8.md) says |

## Breeding

- A breeder selects for many kits, for escape, for camouflage, for hide and
  meat, or for luck.
- A Kindler line fills a hutch fast. A pure Kindler has a pale chest tuft,
  pink ears, and dirty paws.
- A Bolter line is hard to catch. A pure Bolter has long dark feet, a
  bright tail, and strong front legs.
- A Shadecoat line hides from wolves in its own biome. A pure Shadecoat has
  pale or gold tips and dark eye rings. Breed it for the biome of the farm.
- A Peltbearer line is the fur and meat line. A pure Peltbearer is plush and
  round, with lop ears. It does not run from the player.
- A Charmer line drops rabbit feet for potions of leaping. A pure Charmer
  has a pale foot, a pale star, and a pale crescent.
- Darwin wrote of the lop rabbits of the fanciers, with ears so long that
  the skull changed under them. Lop Ears is that breed.

## Babies

- Kits spawn as in vanilla, from breeding and with the wild rabbits.
- A bred kit takes its genes from its parents.
- A kit with no parents takes its genes from the pool.
- A kit keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The rabbit has the rabbit model: a head with two ears and a nose, a
  body, front legs, hind legs, and a tail. Its texture is 64 x 64.
- It needs a new region map, `textures/region/rabbit.png`. The design uses
  the regions head, ears, body, legs, and tail.
- A rabbit has 7 variants. The gene marks go over each of them. A mark is a
  shift of value on the colors of the variant, so it shows on the white
  rabbit and on the black rabbit.
- One gene changes the model: Lop Ears. The ears turn down from the vanilla
  ears and hang at the sides of the head.
- The legs share their texture by pair, so each leg mark shows on both legs
  of a pair.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Swift Kindlers | Kindler | Bolter | Many kits that escape |
| Hidden Kindlers | Kindler | Shadecoat | Many kits that hide |
| Plush Kindlers | Kindler | Peltbearer | Many kits with plush fur |
| Lucky Kindlers | Kindler | Charmer | Many kits with luck |
| Fertile Bolters | Bolter | Kindler | A fast escape and many kits |
| Hidden Bolters | Bolter | Shadecoat | A fast escape and a hide |
| Plush Bolters | Bolter | Peltbearer | A fast escape in plush fur |
| Lucky Bolters | Bolter | Charmer | A fast escape with luck |
| Fertile Shadecoats | Shadecoat | Kindler | A hide and many kits |
| Swift Shadecoats | Shadecoat | Bolter | A hide and a fast escape |
| Plush Shadecoats | Shadecoat | Peltbearer | A hide in plush fur |
| Lucky Shadecoats | Shadecoat | Charmer | A hide with luck |
| Fertile Peltbearers | Peltbearer | Kindler | Plush fur and many kits |
| Swift Peltbearers | Peltbearer | Bolter | Plush fur that escapes |
| Hidden Peltbearers | Peltbearer | Shadecoat | Plush fur that hides |
| Lucky Peltbearers | Peltbearer | Charmer | Plush fur with luck |
| Fertile Charmers | Charmer | Kindler | Luck and many kits |
| Swift Charmers | Charmer | Bolter | Luck that escapes |
| Hidden Charmers | Charmer | Shadecoat | Luck that hides |
| Plush Charmers | Charmer | Peltbearer | Luck in plush fur |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Kindlers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Field Hares | Kindler and Bolter | Many kits that run |
| Warren Rabbits | Kindler and Shadecoat | Many kits under the ground |
| Angoras | Kindler and Peltbearer | Many kits with long fur |
| Fortune Kits | Kindler and Charmer | Many kits with luck |
| Jackrabbits | Bolter and Shadecoat | A runner of the open land |
| Belgian Hares | Bolter and Peltbearer | A big runner |
| Hare Wizards | Bolter and Charmer | A lucky runner |
| Snowshoe Hares | Shadecoat and Peltbearer | Thick fur that hides |
| Moon Rabbits | Shadecoat and Charmer | A lucky rabbit of the night |
| Rex Rabbits | Peltbearer and Charmer | Fine fur with luck |

## Neutral

A neutral rabbit has no genes, or no family points.
It is a plain rabbit, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A rabbit region map, and the gene textures over the 7 variants | All visuals |
| A second baby from one breeding, and the growth of its own kits | Kindlers, Big Kindle, Quick Kits |
| A speed and a jump strength while it flees, and a target drop when it digs in | Bolters, Long Bound, Warren Digger |
| The chance to eat carrot crops | Bolters, Warren Digger, Clover Charm |
| The camouflage effect by the fit of the color to the biome, and in a plant block | Shadecoats, Snow Coat, Dust Coat, Still Freeze |
| The flee distance of a rabbit, and no flee from players | Charmers, Still Freeze, Lop Ears |
| More hide, meat, and rabbit feet in the drops | Peltbearers, Charmers, Plush Pelt, Plump Haunch, Lucky Foot |
| Luck for a player that feeds it, and a Luck aura at night | Clover Charm, Moon Hare |
| A gene model of the lop ears | Lop Ears |
| A check that the reused effects work on a rabbit: sidestep, thorns, camouflage, and the damage taken effects | Many genes |
