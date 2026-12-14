# Strider

This document defines the families and the genes of the strider.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The strider is a walker of the lava seas of the Nether. It has 20 health. It
does not attack. It walks on lava and does not burn. Out of lava, it gets
cold: it turns purple, shivers, and walks slowly. Water and rain hurt it. It
drops 2 to 5 string. A player breeds it with warped fungus. A player rides
it with a saddle and steers it with a warped fungus on a stick, which gives
a short boost. Some striders spawn with a zombified piglin or a baby
strider on their back.
Its genes fit the lava walk, the warm blood, the string, the ride, and the
cover from water. It shares no genes and no families with the other
species.

The strider is a bred mob. A bred baby takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild strider evolves by habitat
selection: each death of a wild strider counts in the pool. Its pool is in
the nether category.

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

### Lavaskaters

Lavaskaters cross the lava fast. They are slow on land.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed on lava | 10% less speed on land |
| Tier 2 | 20% more speed on lava | 15% less speed on land |
| Tier 1 | 15% more speed on lava | 20% less speed on land |

### Emberbloods

Emberbloods stay warm out of lava. Water hurts them more.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Out of lava, it gets cold only after 10 seconds | 10% more damage from water and rain |
| Tier 2 | Out of lava, it gets cold only after 6 seconds | 15% more damage from water and rain |
| Tier 1 | Out of lava, it gets cold only after 4 seconds | 20% more damage from water and rain |

### Stringers

Stringers grow long bristles that give string. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It drops 3 more string | 10% less speed |
| Tier 2 | It drops 2 more string | 15% less speed |
| Tier 1 | It drops 1 more string | 20% less speed |

### Ferriers

Ferriers carry a rider fast. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 25% more speed while a player rides it | 10% less maximum health |
| Tier 2 | 15% more speed while a player rides it | 15% less maximum health |
| Tier 1 | 10% more speed while a player rides it | 20% less maximum health |

### Raincloaks

Raincloaks resist water. Their skins are thick and stiff.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 50% less damage from water and rain | 10% less speed on lava |
| Tier 2 | 30% less damage from water and rain | 15% less speed on lava |
| Tier 1 | 20% less damage from water and rain | 20% less speed on lava |

## Pressures

The strider uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. For the strider, `drown` counts a death
from water or rain, and `cold` counts a death out of lava. Fire and lava do
not hurt it, so it does not use `heat`. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Lavaskater genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Lava Glide | Lavaskater | `fall` | 25% more speed on lava | 10% less speed on land | Legs: bright orange bands on the legs |
| Bank Step | Lavaskater | `fall` | It jumps 2 blocks up from lava onto land | 10% less maximum health | Legs: long, dark lower legs |
| Trail Blazer | Lavaskater, sub Ferrier | `player` | 30% more speed on lava while a player rides it | 10% less speed on land | Body: a pale stripe down the front |

### Emberblood genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Warm Core | Emberblood | `cold` | It does not get cold out of lava | 10% less maximum health | Body: its body stays red out of lava and does not turn purple |
| Soul Warmth | Emberblood | `cold` | On soul sand and soul soil, it stays warm and has 20% more speed | 10% less speed on other blocks | Legs: pale blue bands on the feet |
| Lava Bath | Emberblood, sub Lavaskater | `hunger` | In lava, it heals 1 health each 3 seconds | 10% less speed on land | Body: bright orange cracks on the low body |

### Stringer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Long Bristles | Stringer | `player` | It drops 2 more string | 10% less speed | Bristles: long, pale bristles. This changes the model |
| Shed Hair | Stringer | `hunger` | It drops 1 string each 10 minutes | 10% less maximum health | Bristles: frayed, pale tips |
| Thick Mane | Stringer, sub Raincloak | `drown` | 4 more maximum health, and rain does no damage to it while it stands still | 10% less speed | Bristles: dense, dark bristles at the base |

### Ferrier genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Steady Saddle | Ferrier | `player` | 20% more speed while a player rides it | 10% less maximum health | Body: a pale, worn patch on the top where the saddle sits |
| Fungus Rush | Ferrier | `hunger` | The boost from a warped fungus on a stick lasts two times as long | 10% less maximum health | Body: pale green flecks round the eyes |
| Rider Shelter | Ferrier, sub Emberblood | `player` | Its rider gets Fire Resistance while it rides it on lava | 10% less speed | Body: a dark band round the middle |

### Raincloak genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Oily Skin | Raincloak | `drown` | Half the damage from water and rain | 10% less maximum health | Body: a glossy, dark sheen |
| Ash Hide | Raincloak | `player` | 4 armor while it is out of lava | 10% less speed on lava | Body: gray, rough patches on the sides |
| Fever Blood | Raincloak, sub Emberblood | `drown` | When water or rain hurts it, it gets Speed for 3 seconds and runs to lava in 16 blocks | 10% less speed | Body: dark red spots on the top |

## Display and parasite genes

- Display genes: Warm Core and Lava Glide. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Lava Bath and Ash Hide.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Lavaskaters, Lava Glide | They work as a speed on lava |
| Bank Step | It works as a jump when it reaches the shore of the lava |
| Trail Blazer | It works as a speed on lava while a player rides it |
| Emberbloods | They delay the vanilla cold state out of lava |
| Warm Core | It turns off the vanilla cold state. The texture stays warm |
| Soul Warmth | It works as a speed on soul blocks, and as no cold state there |
| Lava Bath | It works as a regeneration in lava |
| Stringers, Long Bristles | They add string to the drops |
| Shed Hair | It works as the timed drop of the chicken egg, with string |
| Thick Mane | "Still" means it does not move for 2 seconds |
| Ferriers, Steady Saddle | They work as a speed while a player rides it |
| Fungus Rush | It changes the time of the vanilla boost |
| Rider Shelter | The effect lasts while the player rides it, and 3 seconds after |
| Raincloaks, Oily Skin | They change the damage from water and rain |
| Ash Hide | It changes the armor of the strider out of lava |
| Fever Blood | It works as the speed on hurt effect, with a goal to reach lava |
| All genes | The strider does not attack |

## Breeding

- A breeder selects for speed on lava, for warmth on land, for string, for
  a fast mount, or for a strider that the rain does not hurt.
- A Lavaskater line crosses the lava seas fast. A pure Lavaskater has
  orange leg bands, long dark legs, and a pale front stripe.
- An Emberblood line walks on land with no shiver. A pure Emberblood stays
  red out of lava, with blue bands on its feet and orange cracks.
- A Stringer line is the string farm of the Nether. A pure Stringer has
  long, frayed bristles with a dark base.
- A Ferrier line is the mount of the Nether. A pure Ferrier has a worn
  saddle patch, green flecks, and a dark band. Its rider does not burn.
- A Raincloak line comes to the Overworld. A pure Raincloak is glossy and
  gray, with dark red spots. It is the first strider that walks in the rain.
- Darwin wrote that animals change when they move to a new climate. A
  Raincloak strider in the Overworld is that change.

## Babies

- Babies spawn as in vanilla, from breeding, on the lava seas, and on the
  back of an adult strider.
- A bred baby takes its genes from its parents.
- A baby with no parents takes its genes from the pool. A baby on the back
  of an adult takes its genes from the pool too.
- A baby keeps its genes, but it shows no gene marks and no gene models
  until it grows up.

## Body

- The strider has the strider model: a body with bristles on the top, and
  two legs. Its texture is 64 x 128.
- It needs a new region map, `textures/region/strider.png`. The design uses
  the regions body, bristles, and legs.
- The strider has a warm texture and a cold texture. The gene marks go over
  both. Warm Core shows the warm texture out of lava.
- The saddle draws over the gene marks.
- One gene changes the model: Long Bristles. The bristles grow from the
  vanilla bristles and move with them.
- The two legs share their texture, so each leg mark shows on both legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Warm Lavaskaters | Lavaskater | Emberblood | Fast on lava, warm on land |
| Stringy Lavaskaters | Lavaskater | Stringer | Fast on lava with string |
| Ferry Lavaskaters | Lavaskater | Ferrier | Fast on lava with a rider |
| Cloaked Lavaskaters | Lavaskater | Raincloak | Fast on lava, safe in rain |
| Skating Emberbloods | Emberblood | Lavaskater | Warm on land, fast on lava |
| Stringy Emberbloods | Emberblood | Stringer | Warm on land with string |
| Ferry Emberbloods | Emberblood | Ferrier | Warm on land with a rider |
| Cloaked Emberbloods | Emberblood | Raincloak | Warm and safe in rain |
| Skating Stringers | Stringer | Lavaskater | String and speed on lava |
| Warm Stringers | Stringer | Emberblood | String and a warm body |
| Ferry Stringers | Stringer | Ferrier | String and a rider |
| Cloaked Stringers | Stringer | Raincloak | String and a dry skin |
| Skating Ferriers | Ferrier | Lavaskater | A mount that is fast on lava |
| Warm Ferriers | Ferrier | Emberblood | A mount that is warm on land |
| Stringy Ferriers | Ferrier | Stringer | A mount with string |
| Cloaked Ferriers | Ferrier | Raincloak | A mount for the rain |
| Skating Raincloaks | Raincloak | Lavaskater | A dry skin, fast on lava |
| Warm Raincloaks | Raincloak | Emberblood | A dry skin and a warm body |
| Stringy Raincloaks | Raincloak | Stringer | A dry skin with string |
| Ferry Raincloaks | Raincloak | Ferrier | A dry skin and a rider |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Lavaskaters".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Magma Rovers | Lavaskater and Emberblood | At home on lava and on land |
| Lava Weavers | Lavaskater and Stringer | String from the lava seas |
| Lava Ferries | Lavaskater and Ferrier | The fast ferry of the lava seas |
| Steam Walkers | Lavaskater and Raincloak | Fast on lava, safe in rain |
| Hearth Spinners | Emberblood and Stringer | Warm string on land |
| Ember Steeds | Emberblood and Ferrier | A warm mount on land |
| Overworld Striders | Emberblood and Raincloak | A strider for the Overworld |
| Silk Ferries | Stringer and Ferrier | A mount with string |
| Rain Spinners | Stringer and Raincloak | String in the rain |
| Storm Ferries | Ferrier and Raincloak | A mount for the storm |

## Neutral

A neutral strider has no genes, or no family points.
It is a plain strider, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A strider region map, and the gene textures over the warm and the cold textures, under the saddle | All visuals |
| A speed on lava, on land, on soul blocks, and while a player rides it | Lavaskaters, Ferriers, Lava Glide, Soul Warmth, Trail Blazer, Steady Saddle |
| The cold state: a delay, no cold state, and the warm texture out of lava | Emberbloods, Warm Core, Soul Warmth |
| The damage from water and rain | Emberbloods, Raincloaks, Oily Skin, Thick Mane |
| A jump at the shore of the lava, and a goal to reach lava | Bank Step, Fever Blood |
| More string in the drops, and a timed string drop | Stringers, Long Bristles, Shed Hair |
| The time of the boost, and Fire Resistance for the rider | Fungus Rush, Rider Shelter |
| Armor out of lava | Ash Hide |
| A gene model of the long bristles | Long Bristles |
| A check that the reused effects work on a strider: regeneration, speed on hurt, and the damage taken effects | Many genes |
