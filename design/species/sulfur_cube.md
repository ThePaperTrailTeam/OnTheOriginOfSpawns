# Sulfur cube

This document defines the families and the genes of the sulfur cube.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The sulfur cube is a soft cube of the sulfur caves. An adult has 8 health,
and a baby has 4. It does not attack. It picks up a block item from the
ground, or a player gives it one, and it swallows the block. The block sets
how the cube moves: wood makes it bouncy, wool makes it light and floaty,
honeycomb makes it sticky, soul sand makes it heavy, a magma block makes it
hot so that it burns what it touches, and TNT makes it explosive. There are
12 kinds of block. A player pushes the cube as a ball. Shears take the block
out. Fire, an explosion, or redstone primes an explosive cube. When a cube
that is not primed dies, it splits into 2 babies. A player breeds it with
slimeballs, and slimeballs make a baby grow. A player catches it with a
bucket.
Its genes fit the gulp, the bounce, the split, the sulfur, and the crust. It
shares no genes and no families with the other species.

The sulfur cube is a bred mob. A bred baby takes its genes from its parents,
as [milestone-6.md](../milestone-6.md) says. A wild sulfur cube evolves by
habitat selection: each death of a wild sulfur cube counts in the pool. Its
babies, its food, and the blocks that it swallows give a breeder many ways
to select it.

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

### Gulpers

Gulpers take the power of their block in full. They are slow to let it go.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | The effects of its block are 50% stronger | Shears need 3 cuts to take the block out |
| Tier 2 | The effects of its block are 30% stronger | Shears need 4 cuts to take the block out |
| Tier 1 | The effects of its block are 20% stronger | Shears need 5 cuts to take the block out |

### Rebounders

Rebounders bounce and fly far. They break easily.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | A push or a hit sends it 50% farther | 10% more damage from falls and from hits |
| Tier 2 | A push or a hit sends it 30% farther | 15% more damage from falls and from hits |
| Tier 1 | A push or a hit sends it 20% farther | 20% more damage from falls and from hits |

### Fissioners

Fissioners split into more babies. Each baby is small and weak.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When it dies, it splits into 3 babies, not 2 | Its babies have 1 less maximum health |
| Tier 2 | When it dies, it splits into 3 babies with a 50% chance | Its babies have 1 less maximum health, and they grow up 10% slower |
| Tier 1 | When it dies, it splits into 3 babies with a 30% chance | Its babies have 1 less maximum health, and they grow up 20% slower |

### Brimstoners

Brimstoners are full of sulfur. They smell, and mobs avoid them.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Hostile mobs stay 6 blocks away from it | It catches fire from fire or lava two times as fast |
| Tier 2 | Hostile mobs stay 4 blocks away from it | It catches fire from fire or lava 2.5 times as fast |
| Tier 1 | Hostile mobs stay 3 blocks away from it | It catches fire from fire or lava 3 times as fast |

### Crusters

Crusters grow a hard crust. The crust makes them heavy.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 4 armor | A push sends it 10% less far |
| Tier 2 | 2 armor | A push sends it 15% less far |
| Tier 1 | 1 armor | A push sends it 20% less far |

## Pressures

The sulfur cube uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. The lava and the sulfur pools of its caves
give most `heat` deaths. An explosive cube that explodes counts as a `heat`
death. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Gulper genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Gulp | Gulper | `hunger` | It finds block items in two times the range, and it swallows them at once | It swallows a block item that a player drops, also when it holds a block | Face: a wide, dark mouth line |
| Strong Digest | Gulper | `player` | The effects of its block are 50% stronger | Shears need 3 cuts to take the block out | Shell: a yellow haze round the inner cube |
| Tight Seal | Gulper, sub Cruster | `heat` | When it dies, it drops its block, also when it explodes | 10% less speed | Shell: a thick, pale rim on the edges |

### Rebounder genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Rubber Skin | Rebounder | `fall` | It bounces 30% higher, and it takes no fall damage | 10% more damage from hits | Shell: glossy, light streaks on the top |
| Slick Skin | Rebounder | `player` | A push sends it 50% farther on the ground | It slides off the edges of blocks | Shell: a wet sheen on the bottom |
| Air Pocket | Rebounder, sub Gulper | `drown` | It floats in water with any block | 10% less maximum health | Shell: pale bubbles in the low corners |

### Fissioner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Triple Split | Fissioner | `predator` | When it dies, it splits into 3 babies | Its babies have 1 less maximum health | Shell: a thin, dark line down the middle of each side |
| Heir Split | Fissioner | `player` | The babies of its split take its genes, not the genes of the pool | 10% less maximum health | Face: two small, pale spots under the eyes |
| Slime Fed | Fissioner, sub Gulper | `hunger` | A slimeball makes its babies grow up two times as much, and its babies grow 10% faster | It needs 2 slimeballs to breed | Shell: green-yellow flecks on the sides |

### Brimstoner genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Ember Core | Brimstoner | `heat` | With no block, its touch burns mobs for 1 damage, as a hot cube does | It catches fire from fire or lava two times as fast | Shell: an orange tint in the inner cube |
| Steady Fuse | Brimstoner | `heat` | When it holds TNT, its fuse is two times as long, and fire does not prime it | 10% less maximum health | Face: dark, calm eyes |
| Stink Cloud | Brimstoner, sub Cruster | `predator` | Hostile mobs stay 6 blocks away from it | Players see a faint yellow cloud round it, and its sound reaches two times as far | Shell: dark yellow blotches on the top |

### Cruster genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Hard Rind | Cruster | `predator` | 4 armor | A push sends it 20% less far | Shell: a rough, gray crust on the sides |
| Fire Crust | Cruster | `heat` | It takes no damage from fire, lava, and hot blocks | 10% less speed | Shell: a dark brown, burnt crust on the bottom |
| Heavy Core | Cruster, sub Rebounder | `fall` | 50% knockback resistance, and it does not slide on ice | It bounces 30% less high | Shell: a dense, dark inner cube |

## Display and parasite genes

- Display genes: Ember Core and Strong Digest. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Hard Rind.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Gulpers, Strong Digest | They multiply the attribute changes of the block: bounce, friction, drag, and push. They also make the burn of a hot cube and the blast of an explosive cube 50% stronger |
| Gulpers | A cut with the shears plays the vanilla sound. The last cut takes the block out |
| Deep Gulp | The downside swaps the held block for the new block. The old block drops |
| Tight Seal | The block drops whole. In vanilla, an exploded cube loses its TNT |
| Rebounders, Rubber Skin | They change the bounce and the push of the cube |
| Slick Skin | It changes the friction of the cube on the ground |
| Air Pocket | It makes the cube buoyant, as the vanilla wool cube |
| Fissioners, Triple Split | They change the count of the vanilla split. A primed cube still does not split |
| Heir Split | Each baby of the split takes the genes of the parent, as a bred baby of two parents with the same genes |
| Slime Fed | It changes the growth from slimeballs |
| Brimstoners, Stink Cloud | They work as the creeper fear of the cat, with all hostile mobs |
| Ember Core | It works as the contact damage of the vanilla hot cube. With a block, the block sets the effect |
| Steady Fuse | It changes the fuse of the vanilla explosive cube. Redstone and explosions still prime it |
| Crusters, Hard Rind | They change the armor of the cube |
| Heavy Core | It changes the knockback resistance and the bounce |
| All genes | The sulfur cube does not attack. A gain that burns mobs burns players too, as the vanilla hot cube does |

## Breeding

- A breeder selects for the power of the block, for a bouncy ball, for
  many babies, for a cube that keeps mobs away, or for a hard cube.
- A Gulper line makes each block count. A pure Gulper has a wide mouth, a
  yellow haze, and a pale rim. A bouncy pure Gulper is the best ball.
- A Rebounder line flies far when a player kicks it. A pure Rebounder is
  glossy and wet, with bubbles in its corners. It floats with any block.
- A Fissioner line fills a cave. A pure Fissioner has split lines, pale
  cheek spots, and green flecks. Its babies keep its genes.
- A Brimstoner line guards a base: zombies and skeletons do not come near.
  A pure Brimstoner has an orange core, calm eyes, and yellow blotches.
- A Cruster line is hard to kill and hard to push. A pure Cruster has a
  gray, burnt crust and a dark core.
- Heir Split makes a clone line: a breeder who kills a cube gets babies with
  its genes, as a gardener takes cuttings from one plant.

## Babies

- Babies come from breeding and from the split of a cube that dies.
- A bred baby takes its genes from its parents.
- A baby from a split takes its genes from the pool, as in vanilla. With
  Heir Split, it takes the genes of the cube that split.
- A baby with no parents takes its genes from the pool.
- A baby keeps its genes, but it shows no gene marks until it grows up.
- A cube in a bucket keeps its genes.

## Body

- The sulfur cube has the cube model: an outer cube with a face, and an
  inner cube. The block that it holds shows inside. Its texture is
  128 x 128.
- The baby has its own model and a 64 x 64 texture.
- It needs a new region map, `textures/region/sulfur_cube.png`. The design
  uses the regions face, shell, and core. The shell is the outer cube, and
  the core is the inner cube.
- The block inside draws over the core marks. The shell marks stay on the
  outside.
- No gene changes the model.
- The outer cube is half clear, so each shell mark uses more value contrast
  than on a solid mob.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Bouncing Gulpers | Gulper | Rebounder | A strong block in a bouncy ball |
| Splitting Gulpers | Gulper | Fissioner | A strong block and many babies |
| Sulfur Gulpers | Gulper | Brimstoner | A strong block that keeps mobs away |
| Crusted Gulpers | Gulper | Cruster | A strong block in a hard cube |
| Gulping Rebounders | Rebounder | Gulper | A bouncy ball with a strong block |
| Splitting Rebounders | Rebounder | Fissioner | A bouncy ball with many babies |
| Sulfur Rebounders | Rebounder | Brimstoner | A bouncy ball that keeps mobs away |
| Crusted Rebounders | Rebounder | Cruster | A hard, bouncy ball |
| Gulping Fissioners | Fissioner | Gulper | Many babies with a strong block |
| Bouncing Fissioners | Fissioner | Rebounder | Many bouncy babies |
| Sulfur Fissioners | Fissioner | Brimstoner | Many babies that keep mobs away |
| Crusted Fissioners | Fissioner | Cruster | Many hard babies |
| Gulping Brimstoners | Brimstoner | Gulper | A guard with a strong block |
| Bouncing Brimstoners | Brimstoner | Rebounder | A bouncy guard |
| Splitting Brimstoners | Brimstoner | Fissioner | A guard with many babies |
| Crusted Brimstoners | Brimstoner | Cruster | A hard guard |
| Gulping Crusters | Cruster | Gulper | A hard cube with a strong block |
| Bouncing Crusters | Cruster | Rebounder | A hard cube that bounces |
| Splitting Crusters | Cruster | Fissioner | A hard cube with many babies |
| Sulfur Crusters | Cruster | Brimstoner | A hard cube that keeps mobs away |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Gulpers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Pinball Cubes | Gulper and Rebounder | A strong block in a bouncy ball |
| Seed Cubes | Gulper and Fissioner | A strong block and many babies |
| Charge Cubes | Gulper and Brimstoner | A strong, hot or explosive block |
| Vault Cubes | Gulper and Cruster | A block that it never loses |
| Jelly Swarms | Rebounder and Fissioner | Many bouncy babies |
| Geyser Cubes | Rebounder and Brimstoner | A hot, bouncy ball |
| Cannon Balls | Rebounder and Cruster | A hard ball that flies far |
| Spring Broods | Fissioner and Brimstoner | Many babies that keep mobs away |
| Hard Broods | Fissioner and Cruster | Many hard babies |
| Brimstone Rocks | Brimstoner and Cruster | A hard cube that keeps mobs away |

## Neutral

A neutral sulfur cube has no genes, or no family points.
It is a plain sulfur cube, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A sulfur cube region map for the adult, with the regions face, shell, and core, and the gene textures under the block | All visuals |
| A multiplier on the effects of the swallowed block, and shears that need many cuts | Gulpers, Strong Digest |
| The search range for block items, and a swap of the held block | Deep Gulp |
| A drop of the block on death, also after a blast | Tight Seal |
| The bounce, the friction, the push, the buoyancy, and the knockback resistance of the cube | Rebounders, Crusters, Rubber Skin, Slick Skin, Air Pocket, Heavy Core |
| The count of the split, the health and the growth of split babies, and split babies with the genes of the parent | Fissioners, Triple Split, Heir Split |
| The growth from slimeballs, and 2 slimeballs to breed | Slime Fed |
| A fear of the cube for hostile mobs, and a cloud particle | Brimstoners, Stink Cloud |
| A contact damage with no block, the time to catch fire, and the fuse of an explosive cube | Brimstoners, Ember Core, Steady Fuse |
| Genes kept in a bucket of sulfur cube | All genes |
| A check that the reused effects work on a sulfur cube: creeper fear, fall damage, and the damage taken effects | Many genes |
