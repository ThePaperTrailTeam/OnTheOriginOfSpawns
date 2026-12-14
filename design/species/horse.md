# Horse

This document defines the families and the genes of the horse.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for bred mobs.
All values are first drafts. The beta stage balances them.

The horse is a mount of the plains and the savannas. It has 15 to 30
health. Each horse has a random speed and a random jump strength, and a foal
gets stats near the mean of its parents. It does not attack. A player tames
it when the player rides it until it does not throw the player off. A tame
horse takes a saddle and horse armor. A player breeds tame horses with
golden carrots or golden apples, and heals them with wheat, sugar, apples,
and hay bales. It has 7 colors and 5 markings. When a mob hurts it, it rears.
Its genes fit the gallop, the jump, the draft, the war horse, and the long
ride. It shares no genes and no families with the other species.

The horse is a bred mob. A bred foal takes its genes from its parents, as
[milestone-6.md](../milestone-6.md) says. A wild horse evolves by habitat
selection: each death of a wild horse counts in the pool.

The donkey and the mule use the horse genes. See "Donkeys and mules".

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

### Racers

Racers run fast. Their bodies are light.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 20% more speed | 10% less maximum health |
| Tier 2 | 15% more speed | 15% less maximum health |
| Tier 1 | 10% more speed | 20% less maximum health |

### Steeplers

Steeplers jump high. They land hard.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 25% more jump strength | 10% more fall damage |
| Tier 2 | 15% more jump strength | 15% more fall damage |
| Tier 1 | 10% more jump strength | 20% more fall damage |

### Drafters

Drafters are big and strong. They are slow.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 8 more maximum health | 10% less speed |
| Tier 2 | 4 more maximum health | 15% less speed |
| Tier 1 | 3 more maximum health | 20% less speed |

### Warhorses

Warhorses stay calm in a fight. They jump badly.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It does not rear when something hurts it, and it takes 20% less damage while a player rides it | 10% less jump strength |
| Tier 2 | It does not rear when something hurts it, and it takes 10% less damage while a player rides it | 15% less jump strength |
| Tier 1 | It rears half as often when something hurts it | 20% less jump strength |

### Stayers

Stayers ride far and heal on the trail. They are slow to start.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It heals 1 health each 5 seconds | It needs 2 seconds to reach its full speed |
| Tier 2 | It heals 1 health each 8 seconds | It needs 3 seconds to reach its full speed |
| Tier 1 | It heals 1 health each 10 seconds | It needs 4 seconds to reach its full speed |

## Pressures

The horse uses the habitat pressures of
[milestone-6.md](../milestone-6.md): `predator`, `drown`, `cold`, `heat`,
`fall`, `hunger`, and `player`. A tame horse is a bred mob, so its death
does not count. It needs no new pressure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Racer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Swift Blood | Racer | `predator` | 15% more speed | 10% less maximum health | Body: a fine, glossy sheen on the coat |
| Path Gait | Racer | `fall` | 25% more speed on a dirt path, gravel, or a road of stone | 10% less speed in water | Legs: long, dark lines down the backs of the legs |
| Bolt | Racer, sub Steepler | `predator` | When something hurts it, it gets 30% more speed and 20% more jump strength for 5 seconds | 10% less maximum health | Head: wide, dark nostrils |

### Steepler genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Spring Hock | Steepler | `fall` | 20% more jump strength | 10% less maximum health | Legs: strong, pale hocks on the hind legs |
| Light Landing | Steepler | `fall` | Half the fall damage, for it and for its rider | 10% less speed | Legs: dark bands over the hooves |
| Clean Jump | Steepler, sub Racer | `predator` | It keeps its full speed through a jump | 10% less maximum health | Tail: a high, light tail |

### Drafter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Broad Chest | Drafter | `player` | 4 more maximum health | 10% less speed | Body: a broad, dark chest |
| Feathered Fetlocks | Drafter | `cold` | It takes no damage from freezing, and it walks on powder snow | 10% less speed in a hot biome | Legs: long, pale hair over the hooves |
| Steady Load | Drafter, sub Stayer | `hunger` | It heals 1 health each 10 seconds while a player rides it at a walk, and a donkey or a mule with a chest takes 20% less damage | 10% less speed | Body: a dark stripe down the spine |

### Warhorse genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Cool Head | Warhorse | `predator` | It does not rear and does not throw its rider when something hurts it | 10% less speed | Head: a dark, heavy brow |
| Ram Charge | Warhorse | `player` | While a player rides it at full speed, it pushes hostile mobs in its path 2 blocks aside for 2 damage | 10% less maximum health | Mane: a thick, dark mane |
| Barding Frame | Warhorse, sub Drafter | `predator` | Horse armor gives 50% more armor | 10% less speed | Body: pale, worn rub marks where the armor sits |

### Stayer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Trail Hardy | Stayer | `hunger` | It heals 1 health each 5 seconds | 10% less speed | Body: a lean, dark line on the flanks |
| Desert Blood | Stayer | `heat` | Half the damage from fire, and it does not burn longer than 2 seconds | 10% less maximum health | Head: a fine face with a pale muzzle |
| Homing Sense | Stayer, sub Racer | `predator` | When its rider leaves it more than 64 blocks from the last fence where it was on a lead, it walks back to that fence | 10% less maximum health | Head: dark tips on the ears |

## Display and parasite genes

- Display genes: Ram Charge and Clean Jump. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Trail Hardy.
  It counters the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| All speed and jump gains | They change the vanilla speed and jump strength of the horse. A foal still gets the vanilla stats of its parents, and then its genes change them |
| Racers, Swift Blood | It works as a speed |
| Path Gait | It works as a speed on the blocks of the tag `#originofspawns:horse_roads` |
| Bolt | It works as the speed on hurt effect, with jump strength |
| Clean Jump | It removes the loss of speed in the air |
| Light Landing | It works as the fall damage effect, for the horse and its rider |
| Feathered Fetlocks | It works as the stray walk on powder snow |
| Steady Load | The chest gain works for a donkey and a mule only |
| Warhorses, Cool Head | They change the vanilla rear of the horse |
| Ram Charge | It works as a knockback aura in front of the horse. It hurts only hostile mobs |
| Barding Frame | It multiplies the armor of the horse armor. It does nothing with no armor |
| Stayers, Trail Hardy | It works as a regeneration |
| Stayers | "Full speed" means the speed of the horse after its genes |
| Homing Sense | It works for a tame horse only. It does not walk back while a player rides it or while it is on a lead |
| All genes | The horse does not attack players |

## Breeding

- A breeder selects for speed, jump, size, calm, or a long ride.
- In vanilla, a breeder can only select the stats. The genes give the
  breeder a second goal: a line with a type.
- A Racer line is the race horse. A pure Racer has a glossy coat,
  dark leg lines, and wide nostrils.
- A Steepler line clears walls and fences. A pure Steepler has pale hocks,
  dark hoof bands, and a high tail.
- A Drafter line is the draft horse and the best donkey. A pure Drafter has a
  broad chest, hairy feet, and a dark stripe on the spine.
- A Warhorse line carries a player into a raid. A pure Warhorse has a heavy
  brow, a thick mane, and the rub marks of armor.
- A Stayer line goes far from home and comes back. A pure Stayer has lean
  flanks, a fine face, and dark ear tips.
- Darwin wrote of the race horse and the cart horse, two breeds from one
  wild stock, and of the dark stripe on the spine that comes back in many
  breeds. Steady Load shows that stripe.

## Donkeys and mules

- The donkey uses the horse genes, the horse families, and a donkey region
  map. It is a different species. It has its own pools.
- A mule is a baby of a horse and a donkey. It takes its genes from its
  parents, by the parent rules. It has no pool, and it cannot breed, as in
  vanilla. Its death does not count anywhere.
- The marks of a donkey and a mule take their colors from their own
  textures.
- A donkey with a chest shows its marks under the chest.
- The skeleton horse and the zombie horse have their own genes. They do not
  use these genes.

## Babies

- Foals spawn as in vanilla, from breeding and with the herds.
- A bred foal takes its genes from its parents.
- A foal with no parents takes its genes from the pool.
- A foal keeps its genes, but it shows no gene marks until it grows up.

## Body

- The horse has the horse model: a head with ears, a neck with a mane, a
  body, four legs, and a tail. Its texture is 64 x 64.
- It needs new region maps, `textures/region/horse.png` and
  `textures/region/donkey.png`. The mule uses the donkey map. The design
  uses the regions head, mane, body, legs, and tail.
- A horse has 7 colors and 5 markings. The gene marks go over each color
  and each marking. A mark keeps the white of a marking where the two meet.
- The saddle and the horse armor draw over the gene marks.
- No gene changes the model.
- The four legs share their texture, so each leg mark shows on all four
  legs.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Jumping Racers | Racer | Steepler | A fast horse that jumps |
| Heavy Racers | Racer | Drafter | A fast, big horse |
| War Racers | Racer | Warhorse | A fast, calm horse |
| Trail Racers | Racer | Stayer | A fast horse that rides far |
| Racing Steeplers | Steepler | Racer | A jumper that runs |
| Heavy Steeplers | Steepler | Drafter | A big jumper |
| War Steeplers | Steepler | Warhorse | A calm jumper |
| Trail Steeplers | Steepler | Stayer | A jumper that rides far |
| Racing Drafters | Drafter | Racer | A big horse that runs |
| Jumping Drafters | Drafter | Steepler | A big horse that jumps |
| War Drafters | Drafter | Warhorse | A big, calm horse |
| Trail Drafters | Drafter | Stayer | A big horse that rides far |
| Racing Warhorses | Warhorse | Racer | A calm horse that runs |
| Jumping Warhorses | Warhorse | Steepler | A calm horse that jumps |
| Heavy Warhorses | Warhorse | Drafter | A calm, big horse |
| Trail Warhorses | Warhorse | Stayer | A calm horse that rides far |
| Racing Stayers | Stayer | Racer | A far rider that runs |
| Jumping Stayers | Stayer | Steepler | A far rider that jumps |
| Heavy Stayers | Stayer | Drafter | A big far rider |
| War Stayers | Stayer | Warhorse | A calm far rider |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Racers".
It gives the tier 3 effects of that family.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Thoroughbreds | Racer and Steepler | Speed and jump |
| Trotters | Racer and Drafter | Speed and size |
| Andalusians | Racer and Warhorse | Speed and calm |
| Arabians | Racer and Stayer | Speed on a long ride |
| Hunters | Steepler and Drafter | A big horse over walls |
| Show Jumpers | Steepler and Warhorse | A calm jumper |
| Eventers | Steepler and Stayer | A jumper on a long ride |
| Shires | Drafter and Warhorse | A big, calm horse |
| Mustangs | Drafter and Stayer | A hardy horse of the plains |
| Cavalry Mounts | Warhorse and Stayer | A calm horse on a long ride |

## Neutral

A neutral horse has no genes, or no family points.
It is a plain horse, with no family effects.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| Horse and donkey region maps, and the gene textures over the 7 colors and the 5 markings, under the saddle and the armor | All visuals |
| Genes that change the vanilla speed and jump strength after the stats of the parents | Racers, Steeplers, Swift Blood, Spring Hock |
| A speed on a block tag, the tag `#originofspawns:horse_roads`, and a speed on hurt with jump strength | Path Gait, Bolt |
| No loss of speed in a jump | Clean Jump |
| Fall damage for the horse and the rider | Steeplers, Light Landing |
| The rear of a horse, and less damage while a player rides it | Warhorses, Cool Head |
| A knockback aura in front of a ridden horse | Ram Charge |
| A multiplier on the armor of horse armor | Barding Frame |
| A regeneration at a walk with a rider, and a time to reach full speed | Stayers, Steady Load |
| A tame horse that walks back to its last fence | Homing Sense |
| A mule with parent genes and no pool | Donkeys and mules |
| A check that the reused effects work on a horse, a donkey, and a mule: walk on powder snow, regeneration, and the damage taken effects | Many genes |
