# Finch

This document defines the beaks, the colors, and the flock of the finch.
[DESIGN.md](../DESIGN.md) gives the rules for genes.
[milestone-6.md](../milestone-6.md) gives the rules for habitat selection.
[milestone-9.md](../milestone-9.md) gives the rules of the finch.
All values are first drafts. The beta stage balances them.

The finch is a new small bird. It is a passive mob, a little smaller than a
parrot. It has 4 health. It does not attack, except with the vampire beak.
It lives in flocks of 3 to 6 in forests, the pale garden, plains, savannas,
jungles, deserts, badlands, windswept hills, stony shores, stony peaks, and on
the Galapagos island. It flies short hops, sits on leaves and
fences, and eats from the ground. It flees from players that run. It comes
near to players that hold seeds. A player cannot tame it. A player breeds it
with seeds. It drops 0 to 1 feather.

The finch is a wild mob. It evolves by habitat selection, as
[milestone-6.md](../milestone-6.md) says. Its beak is its gene.
Darwin saw the finches of the Galapagos, and their beaks made him think
about how species change.

## Summary

| Item | Number |
|---|---|
| Beaks (genes) | 6, one on each finch |
| Feather colors (variants) | 5 |
| Major families | 0 |
| Minor families, pure families, hybrids | 0 |

## Structure of the genes

The finch does not use the 5 families of the other species. Its 6 beaks are
6 forms of one gene. Each finch has one beak, and only one.

- These are the reasons:
  - A finch has one head and one beak. The family rules roll each gene
    alone, so a finch could get 2 beaks or no beak.
  - 6 beaks do not make 5 families of 2 genes.
  - With one beak on each finch, no finch gets the points of a pure family
    or a hybrid. Each finch is a "major family alone" or neutral.
- Thus, the finch uses a beak pool:
  - Each pool of the finch has a share for each of the 6 beaks.
    The 6 shares make 100%.
  - A new finch takes one beak. The chance of each beak is its share.
  - The beak gives its gains and its downsides. It gives no family points.
    It has no tiers.
- The notebook and the mob info panel name the finch by its beak, for
  example "Cactus Finch". These are the 6 kinds of finch.
- The engine can use this beak pool for other one-of-a-kind traits later.

## Beaks

Each beak fits some biomes. In a biome that its beak fits, the finch is fed.
In other biomes, it is hungry. "Hungry" is a state, as
[milestone-9.md](../milestone-9.md) says.

| Gene | Finch | Fits | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|---|
| Ground Beak | Ground Finch | Plains and savannas | `hunger`, `cold` | It pecks grass blocks, and it drops 1 wheat seeds each 5 minutes. It breeds with 1 seed | It feeds on the open ground: cats, ocelots, and foxes target it from 2 more blocks | Beak: short and deep, dark gray, with a pale tip |
| Large Ground Beak | Large Ground Finch | Windswept hills, stony shores, and stony peaks | `hunger`, `cold` | It eats hard seeds: it breaks the berries off a sweet berry bush of age 2 or 3, and the bush goes back to age 1. It takes no damage from the bush. It breeds with 1 seed | Its heavy beak makes it slow: 25% less speed in flight, and its hops are 2 blocks shorter | Beak: very deep, as high as the head, black, with a pale shine on the top |
| Cactus Beak | Cactus Finch | Deserts and badlands | `hunger`, `cold` | It eats cactus flowers. It sits on a cactus and takes no damage from it. It breaks a cactus flower with a chance of 10% each time it eats | It cannot crack seeds well: it needs 2 seeds to breed | Beak: long, thin, and black, with a tip that bends down |
| Warbler Beak | Warbler Finch | Forests | `hunger`, `cold` | It eats insects: it eats while it sits on leaves, and it pecks silverfish and endermites for 1 damage. Silverfish and endermites flee from it | It cannot crack seeds well: it needs 2 seeds to breed | Beak: short, very thin, and pointed, pale brown |
| Tree Beak | Tree Finch | Jungles | `hunger`, `cold` | It eats fruit: it drops a cocoa bean each 10 minutes while it is in a jungle | It cannot crack seeds well: it needs 2 seeds to breed | Beak: deep and curved, with a top that hooks down, gray horn with a dark tip |
| Vampire Beak | Vampire Finch | The rock isles of the Galapagos | `hunger`, `cold` | It pecks other mobs for 1 damage, one time each 3 seconds, and each peck heals it by 1. It pecks no player and no finch | A mob that it pecks attacks it back if it can. It needs 2 seeds to breed. It lives only on the Galapagos | Beak: deep at the base and very sharp, black, with a pale point |

### Biomes of each beak

| Beak | Biomes that it fits |
|---|---|
| Ground Beak | Plains, sunflower plains, meadow, savanna, savanna plateau, windswept savanna. On the Galapagos: the main island and the cactus isles |
| Large Ground Beak | Windswept hills, windswept gravelly hills, windswept forest, stony shore, stony peaks. On the Galapagos: the main island and the rock isles |
| Cactus Beak | Desert, badlands, eroded badlands, wooded badlands. On the Galapagos: the cactus isles |
| Warbler Beak | Forest, flower forest, birch forest, old growth birch forest, dark forest, pale garden. On the Galapagos: the scrub isles |
| Tree Beak | Jungle, sparse jungle, bamboo jungle. On the Galapagos: the scrub isles |
| Vampire Beak | On the Galapagos: the rock isles. No biome out of the Galapagos |

- [galapagos.md](../structures/galapagos.md) gives the kinds of isles.
- A biome tag holds the biomes of each beak, so a data pack can change them.

## Hunger

- A fed finch eats when it does the action of its beak in the table above.
  A finch eats each 2 minutes while it is fed.
- A hungry finch has these downsides:
  - It needs one more seed to breed.
  - It takes 50% more damage from freezing and from powder snow.
  - At each dawn, a wild hungry finch dies of hunger with a chance of 10%.
    This death counts as `hunger`.
- A finch that a player feeds with a seed is fed for 5 minutes, in each
  biome.
- A tame or bred finch does not die of hunger. It is still hungry out of its
  biomes, and it still needs one more seed to breed.

## Feather colors

The feather colors are variants. They are not genes, and they do not
evolve. Darwin's finches are plain birds: black, brown, and olive.

| Variant | Chance | Look |
|---|---|---|
| Sooty | 25% | Black body and head, a dark gray belly |
| Brown | 25% | Brown body, a pale buff belly |
| Streaked | 25% | Brown body with dark streaks on the breast and the back |
| Olive | 20% | Olive green body, a pale yellow-gray belly |
| Pale | 5% | Cream-gray body, a white belly |

- A finch from the pool takes a color by the chances above.
- A baby takes the color of one parent, with a chance of 50% for each.
- The beak and the color are independent. Thus, a Sooty Cactus Finch and an
  Olive Cactus Finch can be in one flock.

## Flock

- A flock has 3 to 6 finches. One finch is the leader. The other finches stay
  in 6 blocks of the leader.
- A finch moves in two ways:
  - It hops on the ground, 1 block at a time.
  - It flies short flights of 3 to 8 blocks from one perch to the next.
    A perch is leaves, a fence, a fence post, a wall, or the ground.
    A finch with the Cactus Beak also perches on a cactus. A finch with the
    Large Ground Beak also perches on a sweet berry bush.
- It flies at most 6 blocks above the ground. It does not fly over the ocean.
  Thus, the finches of each isle of the Galapagos stay on their isle.
- When the leader flies, the flock flies after it, one finch at a time, with
  a gap of 5 to 10 ticks.
- It flees in these cases. When one finch flees, the whole flock flees:
  - A player sprints in 8 blocks.
  - A player that does not hold seeds comes in 3 blocks.
  - A cat, an ocelot, or a fox comes in 10 blocks.
- A player that holds seeds tempts it from 10 blocks. Seeds are wheat seeds,
  melon seeds, pumpkin seeds, beetroot seeds, torchflower seeds, and pitcher
  pods. The finch comes to 2 blocks and follows the player. A player that
  holds seeds does not scare it, also when the player sprints.
- At night, the flock perches close together in leaves or on fences, and it
  does not move. A flock with no leaves near perches on the ground.
- A flock that loses its leader picks a new leader at random.
- Two flocks of fewer than 3 finches each join when they meet.
- Cats, ocelots, and foxes hunt finches, as they hunt chickens and rabbits.

## Pressures

The finch uses the habitat pressures of [milestone-6.md](../milestone-6.md):
`predator`, `drown`, `cold`, `heat`, `fall`, `hunger`, and `player`.
It needs no new pressure.

- Only `hunger` and `cold` deaths change the beak pool.
- When a hungry wild finch dies by `hunger` or by `cold`, the death counts
  for the beak that fits the biome where it died. That beak rises by 0.1% of
  the distance to 100%, as [DESIGN.md](../DESIGN.md) says in "Selection".
- When more than one beak fits the biome, each one rises by half of that.
- The other shares fall in proportion, so the 6 shares still make 100%.
- A death of a fed finch does not change the beak pool.
- `predator`, `drown`, `heat`, `fall`, and `player` deaths do not change the
  beak pool. They are the same for each beak.

## Habitat selection

- Each biome category has a beak pool. Plains and forests are in the
  temperate category. Savannas, deserts, badlands, and jungles are in the hot
  category, by the tag `c:is_hot/overworld`.
- Thus, the beak that fits the biomes of a category rises over time.
  The hot pool gets more Cactus Beaks in a world with many deserts, and more
  Tree Beaks in a world with many jungles.
- These are the shares at the start:

| Category | Ground | Large Ground | Cactus | Warbler | Tree | Vampire |
|---|---|---|---|---|---|---|
| Temperate | 30% | 20% | 10% | 30% | 10% | 0% |
| Hot | 30% | 10% | 30% | 10% | 20% | 0% |
| Cold | 25% | 40% | 5% | 25% | 5% | 0% |
| Wet | 25% | 10% | 10% | 25% | 30% | 0% |

- The Vampire Beak is 0% in each category pool. Gene flow and mutation do not
  move it out of the Galapagos.
- Each day, decay moves each share 1% of the way to the start share. Thus, a
  beak with no deaths does not drift to 0%.
- Gene flow between neighbor categories moves the shares, as for the other
  genes.
- Darwin saw a gradation of beak sizes in one small group of birds on the
  Galapagos. In the mod, the player sees this gradation grow in the pools.

## The Galapagos

- Each isle of a Galapagos has its own local pool for the finch, as
  [milestone-7.md](../milestone-7.md) says. The local pools evolve three
  times faster, and they have no gene flow with the rest of the world.
- These are the shares at the start of the local pools:

| Isle | Ground | Large Ground | Cactus | Warbler | Tree | Vampire |
|---|---|---|---|---|---|---|
| Main island | 30% | 30% | 10% | 10% | 10% | 10% |
| Cactus isle | 35% | 10% | 35% | 5% | 5% | 10% |
| Scrub isle | 10% | 5% | 5% | 35% | 35% | 10% |
| Rock isle | 10% | 30% | 5% | 5% | 5% | 45% |

- Thus, each isle gets its own beaks in a few days. This is the change that
  Darwin saw from island to island.
- The rule of milestone-9.md, "3 random genes raised to 40%", does not fit a
  beak pool. The table above takes its place for the finch.

## Breeding

- A player breeds two finches with seeds. The number of seeds comes from the
  beak and from hunger.
- The baby takes the beak of one parent, with a chance of 50% for each.
  When the parents have the same beak, the baby has that beak.
- Mutation: with a chance of 5%, the baby takes a beak from the pool of the
  category where it is born, by the shares of that pool.
- The death of a bred finch does not count in the pool.
- A baby grows up in 20 minutes, as the vanilla animals do.

## Spawning

- A flock spawns on grass blocks, sand, red sand, and leaves, at light 9 or
  more. The spawn weight is 10, the same as the parrot.
- The flock spawns in each biome of the table "Biomes of each beak", out of
  the Galapagos: 24 biomes. These include the desert, the 3 badlands, the
  stony peaks, and the pale garden. Without them, the Cactus Beak gets no
  death in a desert and cannot rise by selection.
- The flock takes its beaks from the pool of the biome category, or from the
  local pool on the Galapagos. Each finch takes its own beak.
- A finch does not spawn in a biome where no beak of its pool fits. The
  spawn tries again with a new beak, up to 3 times.

## Display and parasite genes

- Display genes: none. The beak is a tool for food, not a sign for a mate.
  Mates do not prefer a beak.
- Parasite counters: none. No beak gives immunity, and a flock of 3 to 6 is
  seldom in a group of 12.

## Body

- The finch has a new model that code makes. Its texture is 32 x 32.
  1 pixel is 1/16 of a block.

| Part | Size in pixels (width x height x length) |
|---|---|
| Head | 3 x 3 x 3 |
| Body | 3 x 3 x 5 |
| Tail | 2 x 1 x 3, at an angle of 20 degrees down |
| Wings | 1 x 2 x 4 each, on the sides of the body |
| Legs | 1 x 2 x 1 each |
| Beak | One of 6 beak parts on the front of the head |

- The hit box is 0.4 blocks wide and 0.5 blocks high.
- The model holds the parts of all 6 beaks. It shows only the beak of the
  finch. This is the one place where a gene changes the model, because the
  shape of the beak is the gene.
- The beak parts are not in the mouth. They are the mouth.
- The eye is 1 pixel, black, in the middle row of the head, one pixel back
  from the front face.
- A baby has a head of the same size and a body of half the length. It has
  the beak of an adult at half the length. It shows the beak, so a player
  can pick the parents from the babies too.

### Beaks in pixels

These are side views. The finch looks to the right. Each row is one pixel
high. "H" is the head, "E" is the eye, "B" is the beak, "t" is the tip of the
beak in its own color, and "." is empty. The head is 3 pixels high and 3
pixels long. The rows are top, middle, and bottom.

Ground Beak: short and deep. A base of 1 x 2 x 2 (length x height x width)
on the middle and the bottom rows, and a tip of 1 x 1 x 1 on the middle row.
It is a short cone.

    HHH..
    HEHBt
    HHHB.

Large Ground Beak: very deep. A base of 1 x 3 x 2, as high as the head, and
a tip of 1 x 2 x 1 on the top and the middle rows. A pale line of shine runs
along the top. It is a big, blunt cone.

    HHHBt
    HEHBt
    HHHB.

Cactus Beak: long and thin. A shaft of 2 x 1 x 1 on the middle row, and a
tip of 1 x 1 x 1 that bends down 20 degrees. The tip is in the same black as
the shaft.

    HHH...
    HEHBBt
    HHH...

Warbler Beak: short and very thin. A shaft of 2 x 0.5 x 0.5 on the middle
row. It is the thinnest beak. Its color is pale brown, with a dark tip pixel
in the texture.

    HHH..
    HEHBt
    HHH..

Tree Beak: deep and curved, as the beak of a small parrot. A base of
1 x 2 x 2 on the top and the middle rows, and a hook of 1 x 2 x 1 in front of
it on the middle and the bottom rows. The hook is dark.

    HHHB.
    HEHBt
    HHH.t

Vampire Beak: deep at the base and very sharp. A base of 1 x 2 x 1 on the
middle and the bottom rows, and a needle of 2 x 0.5 x 0.5 on the middle row.
The base is black and the point is pale gray.

    HHH...
    HEHBBt
    HHHB..

- The Warbler Beak and the Cactus Beak are both thin. A player tells them
  apart by length and by color: the cactus beak is 3 pixels long and black,
  the warbler beak is 2 pixels long and pale.
- The Ground Beak and the Large Ground Beak are both deep. The large one is
  as high as the head.
- Each beak shows from 8 blocks, because each one has its own outline.

### Feathers in pixels

- Each color variant has its own texture. The beak parts take their colors
  from the beak, not from the variant.
- A mark is a shift of value on the colors of the variant, as for the other
  birds of the mod.
- The Streaked variant has 1-pixel dark streaks on the breast and the back,
  in rows with a gap of 1 pixel.

## The notebook

- The notebook has a "Finches" chapter, as
  [milestone-9.md](../milestone-9.md) says.
- The chapter has a page with 6 places, one for each beak, in a grid of
  2 x 3, as in Darwin's plate of the heads of 4 finches.
- When a player sees a finch with a new beak for the first time, the notebook
  draws its head in its place: a side view of the head with the beak, in ink
  lines, at 4 times the size of the pixel view above. The name of the finch
  goes under it.
- An empty place shows an ink outline of a head with no beak.
- The 6 beaks make a collection. A full collection gives the advancement
  "Variation in a Natural State".
- To see a finch is to look at it in 16 blocks for 1 second, as for the
  other notebook pages.

## Gene details

| Gene | Rules |
|---|---|
| All beaks | One beak on each finch. The beak does not change after spawn, also where no player sees the finch |
| Ground Beak | It drops the seed when it pecks a grass block. It drops at most 1 seed each 5 minutes |
| Large Ground Beak | It does not break a bush of age 0 or 1. It respects the mob griefing game rule, as a fox does |
| Cactus Beak | It respects the mob griefing game rule. With mob griefing off, it eats the flower and the flower stays |
| Warbler Beak | Silverfish and endermites flee from it, as creepers flee from cats |
| Tree Beak | It drops the cocoa bean as the chicken drops an egg |
| Vampire Beak | It pecks only mobs in 2 blocks that are not players and not finches. It pecks a mob that is in a fight with it first |

## Neutral

The finch has no families, so the neutral result of
[DESIGN.md](../DESIGN.md) does not apply to it. Each finch has one beak, and
the beak always gives its gains and its downsides.

## New engine work

These parts are new.

| Need | Used by |
|---|---|
| A beak pool: one gene of 6 forms, with shares that make 100% | All beaks |
| The hungry state, the beak fit tags, and the death at dawn | Hunger |
| A death that counts for the beak that fits the biome, not for the beak of the dead finch | Pressures |
| The finch model, with 6 beak parts and one shown | Body |
| The flock: a leader, short hops, perches, and a flock that flees together | Flock |
| Cats, ocelots, and foxes that hunt finches | Flock |
| Local beak pools for each isle of the Galapagos | The Galapagos |
| The Finches chapter of the notebook, and the advancement | The notebook |
| The sounds: the parrot sounds at a higher pitch, as first drafts | All finches |
