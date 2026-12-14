# Sniffer

This document defines the families and the genes of the sniffer.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The sniffer is an ancient, gentle giant. It does not spawn in the world. A
player finds a sniffer egg in the suspicious sand of a warm ocean ruin, and
the egg hatches into a snifflet. It has 14 health and walks slowly. It does
not attack. It sniffs the ground and digs up torchflower seeds and pitcher
pods from dirt, grass, podzol, mud, and moss. After a dig, it waits 8
minutes before the next one. A player breeds it with torchflower seeds. A
bred sniffer lays a sniffer egg. The egg hatches in about 20 minutes, and
two times as fast on moss.
Its genes fit the dig, the ancient finds, the moss, the egg, and the great
body. It shares no genes and no families with the other species.

The sniffer is a bred mob. A bred snifflet takes its genes from its parents,
as [milestone-6.md](../milestone-6.md) says. The sniffer has no wild
population. A sniffer from an egg of a ruin takes its genes from the pool.
The pool changes only by mutation and by the deaths of sniffers that no
player bred.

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

### Seedfinders

Seedfinders dig often. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It waits only 4 minutes between two digs | 10% less speed |
| Tier 2 | It waits only 5 minutes between two digs | 15% less speed |
| Tier 1 | It waits only 6 minutes between two digs | 20% less speed |

### Relicseekers

Relicseekers find old things in the ground. They dig less often.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Each dig gives a pottery sherd with a 5% chance | It waits 10 minutes between two digs |
| Tier 2 | Each dig gives a pottery sherd with a 3% chance | It waits 11 minutes between two digs |
| Tier 1 | Each dig gives a pottery sherd with a 2% chance | It waits 12 minutes between two digs |

### Mossbacks

Mossbacks grow moss on their backs and blend into green land. Moss is heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | In a lush cave, a jungle, or a forest, hostile mobs target it only in 8 blocks | 10% less speed |
| Tier 2 | In a lush cave, a jungle, or a forest, hostile mobs target it only in 12 blocks | 15% less speed |
| Tier 1 | In a lush cave, a jungle, or a forest, hostile mobs target it only in 14 blocks | 20% less speed |

### Broodsitters

Broodsitters keep their eggs warm. Their bodies are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its eggs hatch two times as fast | 10% less maximum health |
| Tier 2 | Its eggs hatch 1.5 times as fast | 15% less maximum health |
| Tier 1 | Its eggs hatch 1.25 times as fast | 20% less maximum health |

### Lumberers

Lumberers are huge and strong. They are slow to move.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 14 more maximum health | 10% less speed |
| Tier 2 | 8 more maximum health | 15% less speed |
| Tier 1 | 6 more maximum health | 20% less speed |

## Pressures

The sniffer uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. Players breed most sniffers, so the pool moves
slowly. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Seedfinder genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Keen Snout | Seedfinder | `hunger` | It waits only 4 minutes between two digs | 10% less speed | Head: a broad, dark ridge on the nose |
| Deep Dig | Seedfinder | `hunger` | It also digs in sand, red sand, gravel, and clay | 10% less maximum health | Legs: dark earth on the front legs |
| Double Find | Seedfinder, sub Relicseeker | `player` | Each dig gives 2 items with a 25% chance | 10% less speed | Head: pale, worn fur on the tip of the nose |

### Relicseeker genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Sherd Sniff | Relicseeker | `player` | Each dig gives a pottery sherd with a 5% chance | It digs 25% less often | Head: pale, dusty fur round the eyes |
| Old Bloom | Relicseeker | `hunger` | Its digs give a pitcher pod two times as often as a torchflower seed | 10% less maximum health | Body: faded, pale stripes along the sides |
| Ancient Scent | Relicseeker, sub Seedfinder | `predator` | It finds suspicious sand and suspicious gravel in 16 blocks, walks to it, and sniffs at it | 10% less speed | Ears: long ears with dark tips |

### Mossback genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Moss Coat | Mossback | `predator` | In a lush cave, a jungle, or a forest, hostile mobs target it only in 8 blocks | 10% less speed | Body: green moss patches on the back |
| Moss Spread | Mossback | `hunger` | Each 5 minutes, it turns one block of dirt or stone under it to moss | 10% less maximum health | Legs: moss on the feet |
| Living Fossil | Mossback, sub Lumberer | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Body: long, gray-green fur that hangs from the belly |

### Broodsitter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Warm Clutch | Broodsitter | `cold` | Its eggs hatch two times as fast | 10% less maximum health | Body: a soft, pale patch on the belly |
| Twin Egg | Broodsitter | `predator` | When it breeds, it lays a second egg with a 25% chance | 10% less speed | Body: a round, full body with pale flanks |
| Snifflet Guide | Broodsitter, sub Seedfinder | `hunger` | Snifflets in 8 blocks grow up two times as fast, and they dig with it | 10% less speed | Ears: pale ears |

### Lumberer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Great Frame | Lumberer | `player` | 10 more maximum health | 10% less speed | Body: a broad, dark band on the shoulders |
| Heavy Step | Lumberer | `predator` | 80% knockback resistance, and 2 armor | 10% less speed | Legs: thick, gray legs |
| Shove | Lumberer, sub Mossback | `predator` | When a hostile mob comes in 2 blocks, it shoves the mob 3 blocks away, one time each 4 seconds | 10% less maximum health | Head: a dark, wide brow |

## Display and parasite genes

- Display genes: Living Fossil and Great Frame. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Heavy Step.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Seedfinders, Keen Snout | They change the vanilla wait of 8 minutes between two digs |
| Deep Dig | It adds blocks to the dig blocks of this sniffer |
| Double Find | The second item rolls the dig loot again |
| Relicseekers, Sherd Sniff | The sherd is a random pottery sherd of the vanilla list |
| Old Bloom | It changes the dig loot of the sniffer |
| Ancient Scent | It works as a goal. The sniffer does not dig the suspicious block. It sniffs at it for 5 seconds, so a player sees where it is |
| Mossbacks, Moss Coat | They work as the camouflage effect in these biomes |
| Moss Spread | It does not change a block under a building: only a block with sky above it or in a cave |
| Living Fossil | It works as the stray walk on powder snow |
| Broodsitters, Warm Clutch | They change the hatch time of its eggs. Moss still makes them two times as fast |
| Twin Egg | The second egg takes its genes from the same parents. Each snifflet rolls its own genes |
| Snifflet Guide | It works as a growth aura |
| Lumberers, Great Frame | They change the maximum health |
| Shove | It works as the knockback effect. It hurts no mob |
| All genes | The sniffer does not attack |

## Breeding

- A breeder selects for seeds, for ancient finds, for moss and cover, for
  fast eggs, or for a great body.
- A Seedfinder line fills the gardens with torchflowers. A pure Seedfinder
  has a dark nose ridge, earthy legs, and a worn nose tip.
- A Relicseeker line finds pottery sherds and points at the suspicious
  blocks. A pure Relicseeker has dusty eyes, faded stripes, and dark ear
  tips.
- A Mossback line greens the land. A pure Mossback has moss on its back and
  feet, and long hanging fur.
- A Broodsitter line fills the farm with snifflets. A pure Broodsitter is
  round and soft, with pale ears.
- A Lumberer line is the largest sniffer. A pure Lumberer has dark
  shoulders, thick legs, and a wide brow.
- Darwin wrote of living fossils, forms of old times that live on in a
  quiet corner of the world. The sniffer came back from an egg in the sand.

## Babies

- Snifflets hatch from sniffer eggs, as in vanilla.
- A sniffer egg from breeding keeps the genes of its two parents. The
  snifflet rolls its genes from them when it hatches.
- A sniffer egg from a ruin or a trade has no parents. Its snifflet takes
  its genes from the pool.
- A snifflet keeps its genes, but it shows no gene marks until it grows up.

## Body

- The sniffer has the sniffer model: a head with a long nose and two ears,
  a big body, and six legs. Its texture is 192 x 192.
- It needs a new region map, `textures/region/sniffer.png`. The design uses
  the regions head, ears, body, and legs.
- The snifflet has its own model.
- No gene changes the model.
- The six legs share their texture, so each leg mark shows on all six legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Relic Seedfinders | Seedfinder | Relicseeker | Many seeds and old finds |
| Mossy Seedfinders | Seedfinder | Mossback | Many seeds in green land |
| Brooding Seedfinders | Seedfinder | Broodsitter | Many seeds and fast eggs |
| Great Seedfinders | Seedfinder | Lumberer | Many seeds from a great body |
| Seeding Relicseekers | Relicseeker | Seedfinder | Old finds and many seeds |
| Mossy Relicseekers | Relicseeker | Mossback | Old finds in green land |
| Brooding Relicseekers | Relicseeker | Broodsitter | Old finds and fast eggs |
| Great Relicseekers | Relicseeker | Lumberer | Old finds from a great body |
| Seeding Mossbacks | Mossback | Seedfinder | Green land and many seeds |
| Relic Mossbacks | Mossback | Relicseeker | Green land and old finds |
| Brooding Mossbacks | Mossback | Broodsitter | Green land and fast eggs |
| Great Mossbacks | Mossback | Lumberer | Green land and a great body |
| Seeding Broodsitters | Broodsitter | Seedfinder | Fast eggs and many seeds |
| Relic Broodsitters | Broodsitter | Relicseeker | Fast eggs and old finds |
| Mossy Broodsitters | Broodsitter | Mossback | Fast eggs in green land |
| Great Broodsitters | Broodsitter | Lumberer | Fast eggs from a great body |
| Seeding Lumberers | Lumberer | Seedfinder | A great body that finds seeds |
| Relic Lumberers | Lumberer | Relicseeker | A great body that finds old things |
| Mossy Lumberers | Lumberer | Mossback | A great body in green land |
| Brooding Lumberers | Lumberer | Broodsitter | A great body with fast eggs |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Seedfinders".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Dig Masters | Seedfinder and Relicseeker | The best digger |
| Garden Giants | Seedfinder and Mossback | A garden on four legs |
| Nursery Sniffers | Seedfinder and Broodsitter | Seeds and snifflets |
| Plow Sniffers | Seedfinder and Lumberer | A great digger |
| Ruin Wardens | Relicseeker and Mossback | A finder in the old, green places |
| Egg Hunters | Relicseeker and Broodsitter | Old finds and new eggs |
| Elder Sniffers | Relicseeker and Lumberer | A great finder of old things |
| Moss Nests | Mossback and Broodsitter | Eggs in the moss |
| Moss Giants | Mossback and Lumberer | A great, green body |
| Herd Mothers | Broodsitter and Lumberer | A great body that guards the eggs |

## Neutral

A neutral sniffer has no genes, or no family points.
It is a plain sniffer, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A sniffer region map, and the gene textures | All visuals |
| Genes on a sniffer egg from its two parents | All genes |
| The wait between two digs, more dig blocks, and a second roll of the dig loot | Seedfinders, Relicseekers, Keen Snout, Deep Dig, Double Find |
| Pottery sherds and more pitcher pods in the dig loot | Relicseekers, Sherd Sniff, Old Bloom |
| A goal to find and sniff at suspicious blocks | Ancient Scent |
| A sniffer that turns dirt or stone to moss | Moss Spread |
| The hatch time of its eggs, and a second egg | Broodsitters, Warm Clutch, Twin Egg |
| A growth aura on snifflets, and snifflets that dig | Snifflet Guide |
| A shove that pushes a hostile mob | Shove |
| A check that the reused effects work on a sniffer: camouflage, walk on powder snow, knockback, and the damage taken effects | Many genes |
