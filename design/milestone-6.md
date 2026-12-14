# Milestone 6: Breeding, habitats, villages, and bosses

This document gives the rules of milestone 6.
[DESIGN.md](DESIGN.md) gives the rules of genes, pools, and families.
All values are first drafts. The balance simulation checks them.

After this milestone, every mob in the game evolves.
The player sees evolution in the farm, in the sea, in the village, and in
each boss fight.

## The four new ways of evolution

| Way | What drives it | Mobs |
|---|---|---|
| Artificial selection | The player picks the parents. A bred baby gets the genes of its parents | The mobs that a player can breed |
| Habitat selection | The world kills the mobs: predators, drowning, cold, heat, falls, and hunger | The wild mobs that a player seldom kills |
| Social selection | Raids, zombies, the trades of the player, and the villagers that the player protects | Villagers, the wandering trader, and zombie villagers |
| Lineage | Each defeat of a boss makes its next fight stronger | The wither, the ender dragon, the warden, and the elder guardian |

## Species of this milestone

### Mobs that a player breeds

These mobs get 15 genes: 5 major families with 3 genes each.
Each family is a line that a breeder can select for.

| Species | Notes |
|---|---|
| Cow | The mooshroom uses the cow genes and adds its own colors |
| Sheep | Wool genes change the wool drop and the wool look |
| Pig | |
| Chicken | Egg genes change the egg rate |
| Horse | The donkey and the mule use the horse genes. A mule gets the genes of its parents and has no pool |
| Camel | |
| Cat | The ocelot has its own pool in the jungle, with the cat genes |
| Rabbit | |
| Fox | |
| Turtle | |
| Axolotl | |
| Frog | The tadpole carries the genes of the frog that it becomes |
| Sniffer | |
| Armadillo | |
| Strider | |
| Nautilus | |
| Sulfur cube | Its babies, its food, and the items that it swallows fit artificial selection |

The wolf, the llama, the goat, the bee, the panda, and the hoglin already
have genes. In this milestone, their bred babies also take the genes of the
parents.

### Wild mobs

These mobs get 10 genes: 5 major families with 2 genes each.

| Species | Notes |
|---|---|
| Cod | |
| Salmon | |
| Tropical fish | Its genes change the pattern colors in the range of vanilla |
| Pufferfish | |
| Squid | The glow squid uses the squid genes and adds its own glow |
| Bat | |
| Parrot | |
| Allay | |

### Villages

| Species | Genes | Notes |
|---|---|---|
| Villager | 30 | 5 major families, one for each group of professions |
| Wandering trader | 10 | 5 major families with 2 genes each |
| Zombie villager | Villager genes | See "Zombie villagers" |

### Bosses

| Boss | Genes | The pools that feed it |
|---|---|---|
| Wither | 10 | The wither skeletons and the skeletons of the Nether |
| Ender dragon | 10 | The endermen, the endermites, and the shulkers of the End |
| Warden | 10 | The players that the warden heard: each kill of a player in the deep dark |
| Elder guardian | 10 | The guardians of the ocean |

## Artificial selection

- A bred baby takes its genes from its two parents, not from the pool.
- Each gene that both parents carry goes to the baby.
- Each gene that one parent carries goes to the baby with a chance of 50%.
- A baby has at most 5 genes, as each mob does.
  When more genes pass, the baby keeps the genes of the family with the most
  points, and then random genes.
- Mutation: with a chance of 5%, the baby swaps one gene for a random gene
  of its pool. This lets a breeder find a new trait by luck.
- A bred baby gets its family from its genes, by the rules of families.
  Thus, a breeder can make a pure family in three or four generations.
- The death of a bred mob does not count in the pool.
  The death of a wild mob of the same species counts, by habitat selection.
- A mob that a player tames or breeds keeps its genes for life.
- A baby that spawns with no parents, for example from a spawn egg or a
  natural spawn, takes its genes from the pool.

### Selected traits

- Each major family of a bred species is a trait that a breeder selects:
  for example more wool, more milk, faster horses, or loyal cats.
- A gene of a bred species has a gain and a cost, as the other genes do.
  For example, a sheep with Dense Fleece drops one more wool, and it is 10%
  slower.
- A trait must be easy to see on the mob, so that a breeder can pick the
  parents with no menu.
  The mob info panel (see "Mob info on hover") also shows the genes.

### Pedigree

- Each bred mob keeps its parents, its generation, and the name of its line.
- The generation of a bred baby is one more than the higher generation of
  its parents. A mob from the pool has generation 0.
- When a player puts a name tag on a bred mob of generation 2 or more, the
  name becomes a line.
- The notebook gets a Pedigree chapter.
  It shows each named line of the player: a tree of 3 generations, with the
  face and the genes of each mob, and the share of the selected trait in
  each generation.
- The Royal Society share also shares the pedigree pages.

## Habitat selection

- The world kills wild mobs. Each death counts in the pool of the mob.
- These are the habitat pressures:

| Pressure | A death counts when |
|---|---|
| `predator` | Another mob kills it |
| `drown` | It drowns, or it dies out of water for a water mob |
| `cold` | It freezes, or it dies in a cold biome |
| `heat` | Fire, lava, or a hot biome kills it |
| `fall` | A fall kills it |
| `hunger` | It dies with no food near, for example a fish in a dry pond |
| `player` | A player kills it. This counts half |

- A wild mob that a player seldom kills still evolves, because predators,
  drowning, and the weather kill it.
- An example: axolotls hunt tropical fish. Tropical fish with a camouflage
  gene live longer near axolotls, so that gene rises in lush caves.

## Social selection

- Villagers do not die often. Thus, social selection counts events, not
  only deaths.

| Pressure | It counts when |
|---|---|
| `raid` | A raider kills a villager, or a raid starts in the village |
| `zombie` | A zombie kills a villager or turns it |
| `trade` | A player trades with a villager. Each trade counts one tenth of a death |
| `protected` | A villager lives a full day in a village with an iron golem and with beds for all villagers |
| `cure` | A player cures a zombie villager |

- The `trade` pressure raises the genes that the player likes to trade
  with. A village where the player trades a lot grows better traders.
- The `protected` pressure raises the genes of a calm, wealthy village.

### Villager families

The 5 major families of the villager match the groups of professions:

| Family | Professions | Theme |
|---|---|---|
| Tillers | Farmer, fisherman, shepherd, butcher | Food, crops, and animals |
| Smiths | Armorer, weaponsmith, toolsmith, mason | Metal, stone, and defense |
| Scholars | Librarian, cartographer, cleric | Books, maps, and potions |
| Crafters | Fletcher, leatherworker | Bows, leather, and trade goods |
| Wanderers | Nitwit and unemployed | Luck, flight, and survival |

- A villager gets genes of any family, but its profession gives a bonus of
  2 points to its own family. Thus, most farmers are Tillers.
- Gene effects change the trades (prices, restock, extra offers), the work
  (crop growth, golem summons), and the survival (flight from zombies, hiding
  in a raid).

### Zombie villagers

- A zombie villager uses the villager genes.
- The profession of a villager that turns sets the family of its genes.
  It keeps the genes that it had.
- A zombie villager that spawns naturally has a random profession, as in
  vanilla, and takes its genes from the villager pool.
- A cured zombie villager keeps its genes.

## Lineage

- The world keeps a lineage level for each boss: 0 at the start, and one
  more after each defeat, to 5 at most.
- A boss spawns with as many genes as its lineage level.
- The genes of a boss come from its own gene list. The pools that feed it
  set the odds: a boss gene that counters the strongest pressure of those
  pools is the most likely.
  For example, if the wither skeletons of the world resist fire, the next
  wither more likely gets a fire gene.
- Each boss gene has a big gain and a visible change, so the player sees the
  new threat at the start of the fight.
- The notebook gets a Lineage page for each boss that the player defeated:
  each fight, its date, and its genes.
- The gamerule `originofspawns:boss_lineage` turns lineage off.

## Hybrids in border biomes

- Two species with the same model are kin:
  zombie, husk, and drowned; skeleton, stray, bogged, and parched;
  spider and cave spider; hoglin and zoglin; cow and mooshroom.
- A mob that spawns in a border, where its category and another category
  meet within 32 blocks, can be a hybrid.
  The chance is 10%.
- A hybrid takes one gene from the pool of a related species of the other
  category.
  For example, a zombie near a desert can carry one husk gene.
- The notebook marks a hybrid with the names of both species.

## Mob info on hover

- When a player looks at a mob with genes, a small panel shows at the top of
  the screen.
- The panel shows the family of the mob and its genes, by their names.
- It shows only what the player knows: genes that the notebook has not
  recorded show as "unknown gene".
- The panel has an option to turn it off, and an option to show it only with
  the notebook in the hand.

## Order of the work

1. The systems: parent genes, pedigree, habitat pressures, social pressures,
   lineage, hybrids, and the mob info panel. Each with gametests.
2. The species designs, one file for each species in design/species/.
3. The art and the data for each species, in the order of the tables above.
4. The notebook chapters: Pedigree and Lineage.
5. The balance simulation for the new species.
6. The wiki pages and the 0.10.0 alpha release.
