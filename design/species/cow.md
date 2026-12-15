# Cow

This document defines the families and the genes of the cow.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The cow is a farm animal of the grass biomes. It has 10 health. It does not
attack. When something hurts it, it panics and runs. A player milks it with
a bucket. It drops 0 to 2 leather and 1 to 3 raw beef. A player breeds it
with wheat, and it follows a player that holds wheat. It has 3 vanilla
variants: temperate, warm, and cold.
Its genes fit the milk, the beef, the hide, the horns, and the herd. It
shares no genes and no families with the other species.

The cow is a bred mob. A bred calf takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild cow evolves by habitat
selection: each death of a wild cow counts in the pool.

The mooshroom uses the cow genes. See "Mooshroom".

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

### Dairies

Dairies give much milk. Their bodies are soft.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When a player milks it, a second empty bucket fills with a 50% chance | 10% less maximum health |
| Tier 2 | When a player milks it, a second empty bucket fills with a 30% chance | 15% less maximum health |
| Tier 1 | When a player milks it, a second empty bucket fills with a 20% chance | 20% less maximum health |

### Beefers

Beefers carry much meat. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more raw beef | 10% less speed |
| Tier 2 | It drops 1 more raw beef | 15% less speed |
| Tier 1 | It drops 1 more raw beef with a 50% chance | 20% less speed |

### Hiders

Hiders have a thick hide. Their meat is thin.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 2 more leather, and it has 4 armor | It drops 1 less raw beef |
| Tier 2 | It drops 1 more leather, and it has 2 armor | It drops 1 less raw beef |
| Tier 1 | It drops 1 more leather with a 50% chance, and it has 1 armor | It drops 1 less raw beef, and 10% less maximum health |

### Hornbearers

Hornbearers push back the mobs that hurt them. They are slow to calm down.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | When a mob hurts it in melee, it pushes the mob 3 blocks back | It panics two times as long |
| Tier 2 | When a mob hurts it in melee, it pushes the mob 2 blocks back | It panics 2.5 times as long |
| Tier 1 | When a mob hurts it in melee, it pushes the mob 1.5 blocks back | It panics 3 times as long |

### Drovers

Drovers walk far in a herd. They give little milk.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed on a lead and while it follows a player with wheat | It gives milk only one time each 30 seconds |
| Tier 2 | 20% more speed on a lead and while it follows a player with wheat | It gives milk only one time each 45 seconds |
| Tier 1 | 15% more speed on a lead and while it follows a player with wheat | It gives milk only one time each 60 seconds |

## Pressures

The cow uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. In vanilla, few mobs attack a cow, so
`predator` counts mostly the zombies and the wolves of other mods, and the
mobs that the player brings. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Dairy genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Full Udder | Dairy | `hunger` | When a player milks it, a second empty bucket in the stack also fills | 10% less speed | Udder: a full, deep pink udder with pale tips |
| Cream Milk | Dairy | `cold` | A bucket of its milk also gives Regeneration for 5 seconds | 10% less maximum health | Body: a cream belly that fades into the coat on the low sides |
| Wet Nurse | Dairy, sub Beefer | `predator` | Calves in 8 blocks grow up two times as fast | 10% less speed | Body: a pale band round the middle of the body |

### Beefer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Deep Brisket | Beefer | `player` | It drops 1 more raw beef | 10% less speed | Body: a deep, dark fold of skin on the low chest |
| Marbled Flank | Beefer | `hunger` | 4 more maximum health | 10% less speed | Body: pale, marbled streaks on the flanks |
| Quick Fattening | Beefer, sub Dairy | `predator` | Its calf grows up 50% faster, and wheat makes it grow two times as much | 10% less maximum health | Body: a round, light belly |

### Hider genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Oxhide | Hider | `predator` | 2 more armor, and it drops 1 more leather | 10% less speed | Body: dark creases on the shoulders |
| Sunbleached Hide | Hider | `heat` | Half the damage from fire, and it does not burn longer than 2 seconds | 10% less maximum health | Body: a pale, bleached back |
| Winter Shag | Hider, sub Drover | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Head: long, rough hair on the brow, over the top of the eyes |

### Hornbearer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Horns | Hornbearer | `predator` | When a mob hurts it in melee, it pushes the mob 3 blocks back | 10% less speed | Head: long, pale horns with dark tips. This changes the model |
| Bull Neck | Hornbearer | `fall` | 50% knockback resistance | 10% less speed | Body: a dark, thick crest on the top of the neck |
| Herd Guard | Hornbearer, sub Hider | `predator` | When a hostile mob comes in 4 blocks of a calf, it charges the mob for 2 damage, one time each 3 seconds | It panics two times as long | Head: a dark, curly forelock between the horns. This changes the model |

### Drover genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Drove Stride | Drover | `fall` | 20% more speed on a lead | 10% less maximum health | Legs: long, pale socks |
| Sure Hoof | Drover | `fall` | It takes no fall damage from 6 blocks or less | 10% less speed | Legs: dark bands over the hooves |
| Herd Panic | Drover, sub Hornbearer | `player` | When it panics, the cows in 12 blocks flee with it at 20% more speed | 10% less maximum health | Head: a pale ring round each eye |

## Display and parasite genes

- Display genes: Long Horns and Bull Neck. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Oxhide and Marbled Flank.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Dairies, Full Udder | The second bucket comes from the stack of empty buckets in the hand. With one bucket in the hand, nothing more happens |
| Cream Milk | The milk bucket keeps the vanilla effect: it removes all effects. Then it gives Regeneration I |
| Wet Nurse | It works as a growth aura on calves of the same species |
| Quick Fattening | It changes the growth of its own calves, and the growth from fed wheat |
| Beefers, Deep Brisket | The extra beef is raw beef. It cooks when the cow dies in fire, as in vanilla |
| Hiders | A Hider still drops at least 1 raw beef |
| Winter Shag | It works as the stray walk on powder snow |
| Hornbearers, Long Horns | The push works as the knockback effect of the iron golem, with less force |
| Herd Guard | It works as a charge. It is not angry at players |
| Drovers, Drove Stride | It works as a speed in the `on_lead` state, and while the cow follows a player with wheat |
| Sure Hoof | It works as the fall damage effect |
| Herd Panic | It works as a call on hurt. The cows that hear it panic |
| All genes | The cow does not attack players. A gain that hurts acts only on hostile mobs |

## Breeding

- A breeder selects for milk, beef, leather, defense, or a fast herd.
- A Dairy line gives two buckets of milk for one milking. A farm of pure
  Dairies has deep pink udders, cream bellies, and pale bands.
- A Beefer line gives more beef from fewer cows. A pure Beefer is slow and
  heavy, with a dark brisket and marbled flanks.
- A Hider line is the leather line. A pure Hider has a pale back, dark
  creases, and a shaggy brow.
- A Hornbearer line guards the calves. A pure Hornbearer has long horns, a
  thick neck, and a dark forelock. It is the cow of a farm with no fences.
- A Drover line moves fast on a lead. A pure Drover has pale socks, dark
  hoof bands, and pale eye rings.
- Darwin wrote of the cattle of the breeders of England, which they shaped
  for beef or for milk in a few generations. This line is that work.

## Mooshroom

- The mooshroom uses the cow genes, the cow families, and the cow region
  map.
- It is a different species. It has its own pools, in the mushroom fields.
- It is kin to the cow. In a border, a hybrid mooshroom can carry one gene
  of the cow pool, and a hybrid cow one gene of the mooshroom pool.
- Its marks take their colors from the red and the brown mooshroom
  textures, so they look red on a red mooshroom and brown on a brown one.
- The mushrooms on its back draw over the marks.
- The Dairy genes also work with a bowl: Full Udder fills a second empty
  bowl, and Cream Milk adds Regeneration to the stew.
- The Hider genes also add 1 more mushroom when a player shears it.
- A mooshroom that a player shears becomes a cow. The cow keeps its genes.

## Babies

- Calves spawn as in vanilla, from breeding and with the herds.
- A bred calf takes its genes from its parents.
- A calf with no parents takes its genes from the pool.
- A calf keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The cow has the cow model: a head with a muzzle and two horns, a body
  with an udder, and four legs. Its texture is 64 x 64.
- The 3 vanilla variants have their own models. The cold cow has a thick
  coat, and the warm cow has long horns. The gene marks go over each
  variant.
- It needs a new region map, `textures/region/cow.png`. The design uses
  the regions head, body, udder, and legs.
- One gene changes the model: Long Horns. The horns grow from the vanilla
  horns. On the warm cow, they grow longer than its own horns.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Milk Fatteners | Dairy | Beefer | Much milk from a big cow |
| Leather Dairies | Dairy | Hider | Much milk from a tough hide |
| Guarded Dairies | Dairy | Hornbearer | Much milk with horns |
| Roving Dairies | Dairy | Drover | Much milk on the trail |
| Cream Fatteners | Beefer | Dairy | A big cow with much milk |
| Tough Fatteners | Beefer | Hider | A big cow with a tough hide |
| Horned Fatteners | Beefer | Hornbearer | A big cow with horns |
| Trail Fatteners | Beefer | Drover | A big cow on the trail |
| Milky Hides | Hider | Dairy | A tough hide with much milk |
| Heavy Hides | Hider | Beefer | A tough hide on a big cow |
| Horned Hides | Hider | Hornbearer | A tough hide with horns |
| Trail Hides | Hider | Drover | A tough hide on the trail |
| Milky Horns | Hornbearer | Dairy | Horns that guard much milk |
| Heavy Horns | Hornbearer | Beefer | Horns on a big cow |
| Tough Horns | Hornbearer | Hider | Horns on a tough hide |
| Trail Horns | Hornbearer | Drover | Horns on the trail |
| Milk Drovers | Drover | Dairy | A fast herd with milk |
| Heavy Drovers | Drover | Beefer | A fast herd of big cows |
| Tough Drovers | Drover | Hider | A fast herd in tough hides |
| Horned Drovers | Drover | Hornbearer | A fast herd with horns |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Dairies".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Shorthorns | Dairy and Beefer | Milk and beef from one cow |
| Jerseys | Dairy and Hider | Milk and leather |
| Dexters | Dairy and Hornbearer | Milk with horns |
| Alpine Herds | Dairy and Drover | Milk on the trail |
| Herefords | Beefer and Hider | Beef and leather |
| Longhorns | Beefer and Hornbearer | Beef with long horns |
| Prairie Herds | Beefer and Drover | Beef on the trail |
| Glen Shags | Hider and Hornbearer | A shaggy hide with horns |
| Range Hides | Hider and Drover | Leather on the trail |
| Trail Bosses | Hornbearer and Drover | Horns at the head of the herd |

## Neutral

A neutral cow has no genes, or no family points.
It is a plain cow, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A cow region map, and the gene textures over the 3 variants and the 2 mooshroom colors | All visuals |
| The milk of a cow: a second bucket, and an effect on the milk bucket | Dairies, Full Udder, Cream Milk |
| The same rules for the bowl and the shears of a mooshroom | Mooshroom |
| More or less beef and leather in the drops | Beefers, Hiders, Deep Brisket, Oxhide |
| The growth of calves: an aura, and the growth from food | Wet Nurse, Quick Fattening |
| A push on a mob that hurts it, and a charge at a mob near a calf | Hornbearers, Long Horns, Herd Guard |
| The panic time of the cow, and a panic that spreads | Hornbearers, Herd Guard, Herd Panic |
| The time between two milkings | Drovers |
| The `on_lead` state for a speed | Drovers, Drove Stride |
| A gene model of the horns on each of the 3 cow models | Long Horns |
| A check that the reused effects work on a cow: walk on powder snow, fall damage, call on hurt, and the damage taken effects | Many genes |
