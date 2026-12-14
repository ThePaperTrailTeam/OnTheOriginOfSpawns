# Wandering trader

This document defines the families and the genes of the wandering trader.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for social selection.
All values are first drafts. The beta stage balances them.

The wandering trader is a lone merchant. It spawns near a player from time
to time, with 2 trader llamas on leads, and it leaves after 40 minutes. It
has 20 health. It does not attack. It sells plants, dyes, and other rare
goods for emeralds, and it buys some goods from players. It does not
restock. At night it drinks a potion of Invisibility, and in the morning it
drinks milk. Zombies and illagers attack it, and it flees from them. Its
llamas spit at the mobs that attack it.
The wandering trader is a rare mob. Thus it has 10 genes, not 30. Its genes
fit the llamas, the bargain, the veil, the rare goods, and the road. It
shares no genes and no families with the other species. The trader llama
gets no genes.

The wandering trader evolves by social selection. Its pools count the
events of [milestone-6.md](../milestone-6.md): raids, zombies, trades, and
a protected stay.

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

### Packmasters

Packmasters keep strong llamas. They walk slowly with them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its llamas have 50% more maximum health | 10% less speed |
| Tier 2 | Its llamas have 30% more maximum health | 15% less speed |
| Tier 1 | Its llamas have 20% more maximum health | 20% less speed |

### Bargainers

Bargainers sell cheaply. They do not stay long.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its prices are 20% less | It leaves 5 minutes sooner |
| Tier 2 | Its prices are 15% less | It leaves 8 minutes sooner |
| Tier 1 | Its prices are 10% less | It leaves 10 minutes sooner |

### Veilwalkers

Veilwalkers hide well. Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drinks Invisibility when a hostile mob comes in 8 blocks, also in the day | 10% less maximum health |
| Tier 2 | It drinks Invisibility when a hostile mob comes in 6 blocks, also in the day | 15% less maximum health |
| Tier 1 | It drinks Invisibility when a hostile mob comes in 4 blocks, also in the day | 20% less maximum health |

### Curators

Curators carry rare goods. The goods are dear.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It has 2 more trades | Its trades cost 1 more emerald |
| Tier 2 | It has 1 more trade | Its trades cost 1 more emerald |
| Tier 1 | It has 1 more trade with a 50% chance | Its trades cost 2 more emeralds |

### Wayrunners

Wayrunners flee fast. They leave the llamas behind.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | When it flees, it drops the lead of one llama with a 25% chance |
| Tier 2 | 20% more speed while it flees | When it flees, it drops the lead of one llama with a 40% chance |
| Tier 1 | 15% more speed while it flees | When it flees, it drops the lead of one llama with a 50% chance |

## Family points

The wandering trader has 2 genes in each family, not 6. Thus, a family can
have at most 4 points from main tags, and the rules of
[DESIGN.md](../DESIGN.md) never make a pure family. The trader uses these
rules for 2 genes in each family:

| Points of the genes | Result |
|---|---|
| One family has 4 or more points (2 genes), and each other family has fewer than 2 points | Pure family: tier 3 effects from the major |
| The major family has 4 or more points, and a second family has 2 or more | Minor family: tier 2 effects from the major, tier 1 effects from the sub |
| Two families have the same points, 4 or more each | Hybrid: tier 2 effects from each of the two |
| The major family has fewer than 4 points | Neutral: no family effects |

- "Major family alone" does not occur. It becomes the pure family.
- Thus, a trader with both genes of one family, and no gene of a second
  family, is pure. A sub tag gives only 1 point, so it does not stop a pure
  family.

## Pressures

The wandering trader uses the social pressures of
[milestone-6.md](../milestone-6.md): `raid`, `zombie`, `trade`, and
`protected`. For the trader, `protected` counts when it stays its full time
in a village with an iron golem. A player cannot cure it, so it does not
use `cure`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Packmaster genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Third Llama | Packmaster | `trade` | It comes with 3 trader llamas, and the third llama carries a chest with 4 random goods of its trades | 10% less speed | Robe: a pale rope belt |
| Llama Guard | Packmaster, sub Wayrunner | `zombie` | Its llamas spit two times as often, and their spit does 2 more damage | 10% less maximum health | Hands: tan leather wraps on the hands |

### Bargainer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fair Price | Bargainer | `trade` | Its prices are 20% less | It leaves 10 minutes sooner | Face: a wide, friendly brow |
| Buyers Market | Bargainer, sub Curator | `trade` | It buys 2 more kinds of goods, and it pays 1 more emerald for each | 10% less maximum health | Hands: gold rings on the fingers |

### Veilwalker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Veil | Veilwalker | `zombie` | Its Invisibility also gives it Speed, and it drinks it when a hostile mob comes in 8 blocks | 10% less maximum health | Hood: a dark, deep shade in the hood |
| Shared Veil | Veilwalker, sub Packmaster | `raid` | When it turns invisible, its llamas turn invisible too | 10% less speed | Robe: faint, pale swirls on the robe |

### Curator genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Rare Stock | Curator | `protected` | It has 1 more trade from a list of rare goods: a nautilus shell, a heart of the sea, a music disc, or a pottery sherd | Its trades cost 1 more emerald | Robe: bright, colored patches on the robe |
| Map Trade | Curator, sub Bargainer | `trade` | It sells a map to a rare biome: a mushroom field, a badlands, or an ice spikes | 10% less maximum health | Face: ink spots on the cheek |

### Wayrunner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fast Escape | Wayrunner | `zombie` | 30% more speed while it flees | When it flees, it drops the lead of one llama | Legs: dusty, worn hems on the legs |
| Smoke Step | Wayrunner, sub Veilwalker | `raid` | When something hurts it, it drinks Invisibility at once, one time each 2 minutes | 10% less maximum health | Hood: a gray, sooty edge on the hood |

## Gene details

| Gene | Rules |
|---|---|
| Packmasters | They change the health of its trader llamas |
| Third Llama | The chest goods are items of its own trades. A player gets them when the llama dies or when the player takes the chest |
| Llama Guard | It changes the spit of its trader llamas only |
| Bargainers, Fair Price | They change the vanilla prices |
| Buyers Market | The goods come from the vanilla list of goods that a trader buys |
| Bargainers | They change the vanilla time before it leaves |
| Veilwalkers, Deep Veil | They add a drink of the potion when a hostile mob is near |
| Shared Veil | The llamas turn visible when the trader drinks milk |
| Curators, Rare Stock | It adds a trade from the tag `#originofspawns:trader_rare_goods` |
| Map Trade | It works as the explorer map of the cartographer |
| Wayrunners, Fast Escape | They work as a speed while it flees |
| Smoke Step | It drinks a potion that it does not lose. It drinks milk again at the next morning |
| All genes | The trader does not attack. A gain that hurts acts only through its llamas |

## Social selection

- A player that trades with each wandering trader raises Third Llama, Fair
  Price, Buyers Market, and Map Trade.
- A trader that zombies or raids kill raises Llama Guard, Deep Veil, Shared
  Veil, Fast Escape, and Smoke Step.
- A trader that stays its full time in a safe village raises Rare Stock.
- Darwin wrote of the traders of the Pampas, who lived by their speed and
  their wits on long, lonely roads.

## Spawning

- The wandering trader takes its genes from the pool of the biome category
  where it spawns.
- It has no babies.
- Its death counts in the pool, as the social pressures say.
- When it leaves, it does not count as a death.

## Body

- The wandering trader has the villager model with a hood. Its texture is
  64 x 64.
- It needs a new region map, `textures/region/wandering_trader.png`. The
  design uses the regions face, hands, robe, hood, and legs.
- No gene changes the model.
- While it is invisible, its marks do not show, as in vanilla.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Thrifty Packmasters | Packmaster | Bargainer | Strong llamas and cheap goods |
| Veiled Packmasters | Packmaster | Veilwalker | Strong llamas that hide |
| Curio Packmasters | Packmaster | Curator | Strong llamas with rare goods |
| Running Packmasters | Packmaster | Wayrunner | Strong llamas on the run |
| Caravan Bargainers | Bargainer | Packmaster | Cheap goods and strong llamas |
| Veiled Bargainers | Bargainer | Veilwalker | Cheap goods from a hidden trader |
| Curio Bargainers | Bargainer | Curator | Cheap goods and rare goods |
| Running Bargainers | Bargainer | Wayrunner | Cheap goods on the run |
| Caravan Veilwalkers | Veilwalker | Packmaster | A hidden trader with strong llamas |
| Thrifty Veilwalkers | Veilwalker | Bargainer | A hidden trader with cheap goods |
| Curio Veilwalkers | Veilwalker | Curator | A hidden trader with rare goods |
| Running Veilwalkers | Veilwalker | Wayrunner | A hidden trader on the run |
| Caravan Curators | Curator | Packmaster | Rare goods and strong llamas |
| Thrifty Curators | Curator | Bargainer | Rare goods, cheaply |
| Veiled Curators | Curator | Veilwalker | Rare goods from a hidden trader |
| Running Curators | Curator | Wayrunner | Rare goods on the run |
| Caravan Wayrunners | Wayrunner | Packmaster | A runner with strong llamas |
| Thrifty Wayrunners | Wayrunner | Bargainer | A runner with cheap goods |
| Veiled Wayrunners | Wayrunner | Veilwalker | A runner that hides |
| Curio Wayrunners | Wayrunner | Curator | A runner with rare goods |

## Pure families

A pure family has all its points in one major family, by the rules of
"Family points".
It has the name of its major family, for example "Packmasters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Drovers of the Road | Packmaster and Bargainer | A cheap caravan |
| Ghost Caravans | Packmaster and Veilwalker | A caravan that hides |
| Treasure Caravans | Packmaster and Curator | A caravan of rare goods |
| Fleeing Caravans | Packmaster and Wayrunner | A caravan on the run |
| Night Markets | Bargainer and Veilwalker | Cheap goods at night |
| Bazaar Keepers | Bargainer and Curator | Rare goods, cheaply |
| Hawk Peddlers | Bargainer and Wayrunner | Cheap goods on the run |
| Smugglers | Veilwalker and Curator | Rare goods from a hidden trader |
| Vanishers | Veilwalker and Wayrunner | A trader that is gone in a blink |
| Relic Runners | Curator and Wayrunner | Rare goods on the run |

## Neutral

A neutral wandering trader has no genes, or no family points.
It is a plain wandering trader, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A wandering trader region map, and the gene textures | All visuals |
| The family rules for 2 genes in each family | All families |
| The social pressures for the trader, and `protected` for a full stay | All genes |
| The health and the spit of its trader llamas, a third llama with a chest, and invisible llamas | Packmasters, Third Llama, Llama Guard, Shared Veil |
| The prices, the time before it leaves, the goods that it buys, and extra trades | Bargainers, Curators, Fair Price, Buyers Market, Rare Stock, Map Trade |
| The tag `#originofspawns:trader_rare_goods` | Rare Stock |
| A drink of Invisibility near a hostile mob and on hurt, with Speed | Veilwalkers, Deep Veil, Smoke Step |
| A flee speed, and a dropped lead | Wayrunners, Fast Escape |
