# Player evolution

This file gives the numbers for milestone 3: the inherited genes, the
evolution classes, the perks, the two schools, and epigenetics.
The rules are in [DESIGN.md](DESIGN.md), in "Player adaptations",
"First start", "Evolution classes", and "Player evolution modes".
This file adds the values that the code needs.

## Knowledge

- The knowledge percentage counts two kinds of entries: the known families
  and the known genes of all species that carry genes.
  With 76 species, this is 380 families and 1,774 genes, 2,154 entries.
- A seen family counts as half an entry.
- The value is the sum of the entries, divided by the total, rounded down to
  a tenth of a percent. The slots use this value.
- Data packs that add species also add entries.
  Thus, the percentage can fall when a pack adds a species.
  The slots that are open stay open.
- Reason: a family and its genes are what the player learns in a fight.
  90% is the work of a long world.

## Perk slots

- Slot 2 is open from the first start.
- Slot 3 opens at the first known family.
- Slots 4 to 8 open at these values of the knowledge, in tenths of a
  percent:

| Slot | Knowledge | Hour of normal play |
|---|---|---|
| 4 | 0.4% | About 3 |
| 5 | 1.3% | About 8 |
| 6 | 5% | About 15 |
| 7 | 14% | About 25 |
| 8 | 31% | About 50 |

- The values come from a model of normal play: kills, sightings, field
  notes, rare field notes, sequences, and pools that fill over time. The
  test KnowledgeModel holds the model. The table is SLOT_PER_MILLE in
  PlayerKnowledge.
- Reason: the knowledge grows slowly, about 1% in the first 10 hours.
  Steps of 15% left slot 3 out of a normal game. The last slot stays a long
  goal.

## First start

- Three pages of DESIGN.md come first: the quote, the inheritance page,
  and the pick of the inherited gene.
- A fourth page lets the player pick the school: Lamarck or Darwin.
  The page shows the two schools side by side, with one sentence each.
- Escape closes the notebook. The pages come back the next time, until the
  player picks the gene and the school.
  If the player presses Escape, the notebook closes, and the pages come
  back the next time.
- Page 1 shows this quote from "On the Origin of Species", chapter 3: "I
  have called this principle, by which each slight variation, if useful, is
  preserved, by the term of Natural Selection."
- Do not use the quote "It is not the strongest of the species that
  survives". Darwin did not write it.

## Inherited genes

Each player family has one inherited gene.
An inherited gene has no cost.
It grows from tier 1 to tier 3 with use.
Each gene counts its own use.

| Family | Gene | Tier 1 | Tier 2 | Tier 3 | Use | To tier 2 | To tier 3 |
|---|---|---|---|---|---|---|---|
| Fabers | Mason's Reach | 1 more block of block reach | 1.5 more | 2 more, and the player places blocks two times as fast when it holds the use key | Blocks placed | 1,000 | 8,000 |
| Warriors | Battle Blood | 6% more melee damage | 12% more | 18% more, and a kill heals 1 heart | Melee damage dealt | 1,000 | 8,000 |
| Wayfarers | Long Stride | 6% more speed | 10% more | 14% more, and a step height of 1 block when sprinting | Blocks traveled | 20,000 | 150,000 |
| Fossors | Stone Sense | 15% faster mining under the surface | 30% faster | 45% faster, and ores in 4 blocks glow for 2 seconds after a mined block | Blocks mined under the surface | 1,000 | 8,000 |
| Cultors | Green Thumb | Crops in 6 blocks grow 15% faster | 30% faster | 45% faster, and a harvested crop drops one more item 25% of the time | Crops harvested and animals bred | 300 | 2,500 |

- "Under the surface" means that the block has no view of the sky, or it is
  under y 40.
- The glow of Stone Sense shows only to the player that has the gene.
- A tier never goes down.

## Evolution classes

- The main family comes from the inherited gene. It acts at tier 2.
- The second family comes from the play style. It acts at tier 1.
- The family of the inherited gene can never be the second family.

| Family | Tier 1 gain | Tier 1 cost | Tier 2 gain | Tier 2 cost |
|---|---|---|---|---|
| Fabers | 0.5 more block reach | 5% slower attack speed | 1 more block reach | 8% slower attack speed |
| Warriors | 0.5 more melee damage | 5% slower mining | 1 more melee damage | 8% slower mining |
| Wayfarers | 3% more speed | Half a heart less | 6% more speed | 1 heart less |
| Fossors | 10% faster mining | Takes fall damage from 0.5 blocks lower | 20% faster mining | 1 block lower |
| Cultors | Hunger drops 10% more slowly | 5% less melee damage | 20% more slowly | 8% less melee damage |

### Activity

- The mod counts points in the five categories of DESIGN.md.
- One point is: one block placed, 2 damage dealt, 20 blocks traveled, one
  block mined under the surface, or one crop harvested or animal bred.
- Each point loses half of its weight after 2 hours of play.
  The weight uses the play time of the player, not the time of the world.
- The second family is the category with the most weight, after the main
  family.
- A player with less than 100 points of total weight has no second family.
- The second family changes only when another category leads by 10% or more
  of the total weight.
  Thus, the class does not flip back and forth.

### Mobs against the classes

- Each in-game day, each player that was online that day counts as a
  pressure for the main and the second family.
- The pressure raises the genes of all species that counter it, in the
  category where the player spent the most time that day.
- The raise is the selection rate of the gene, times 3 for the main family
  and times 1 for the second family.
- Each family also has a pressure weight, which multiplies its raise.
  Each pressure has a different number of genes that counter it. The
  weights make the mobs adapt to each class at the same speed. The balance
  simulation set them.

| Family | Pressure | Weight | Reason |
|---|---|---|---|
| Fabers | `projectile` | 1 | Builders shoot from walls and towers |
| Warriors | `melee` | 0.7 | Fighters hit up close |
| Wayfarers | `unreached` | 1 | Explorers run past the mobs |
| Fossors | `alone` | 1.15 | Miners dig alone in the caves |
| Cultors | `crowd` | 1 | Farms and villages are full of animals and people, so the mobs come in groups to break through |

- The same rule applies to the inherited family, through the main family.

## Perks

- A perk takes a slot from 2 to 8.
- The XP cost of a perk is in the table: 5, 10, or 15 levels.
- To remove a perk from a slot costs nothing.
  To put a perk in a slot costs its full XP cost, each time.
  This is the change cost.
- A player with the Lamarck school pays no XP. See "Schools".
- A player cannot have the two perks of these pairs at the same time:
  - Ruminant and Carnivore.
  - Night eyes and Bioluminescence.
  - Gills and Hard shell.
  - Lean frame and Thick hide.
  - Nocturnal and Hibernation.

| Perk | XP | Gain | Cost |
|---|---|---|---|
| Thick hide | 10 | 10% less damage taken | 10% less speed |
| Night eyes | 10 | Night vision in the dark | Blindness for 3 seconds when the player first stands in full sun |
| Cold blood | 10 | Hunger drops 20% more slowly | Weakness in snowy biomes |
| Gills | 10 | Two times the air under water | After 10 minutes in the sun on land, the air bar does not fill. It drops 10 air each second, and at 0 the player takes 2 drown damage each second. Water or rain sets the time back to 0 |
| Lean frame | 10 | 15% more sprint speed | 2 fewer hearts |
| Scent mask | 10 | Mobs notice the player from 25% nearer | Animals run from the player |
| Hollow bones | 5 | 40% less fall damage | 30% more knockback taken |
| Hard shell | 10 | 2 more armor points | The player sinks in water and swims 30% more slowly |
| Heat sink | 10 | 40% less fire and lava damage | Powder snow freezes the player two times as fast |
| Ruminant | 10 | Eat grass and leaves by use on the block: 1 food each | Meat gives half food |
| Carnivore | 5 | Raw meat gives the food of cooked meat, with no hunger effect | Plant food gives half food |
| Fat stores | 10 | Saturation drops 30% more slowly | 20% slower swim speed |
| Adrenaline | 15 | Under 4 hearts: Speed I and Strength I for 8 seconds, once each 60 seconds | Slowness I and Hunger I for 8 seconds after the burst |
| Axolotl blood | 10 | Natural healing is 50% faster | Natural healing uses 50% more hunger |
| Venom glands | 15 | Melee hits give Poison I for 3 seconds | Healing potions heal 50% less |
| Echolocation | 15 | When sneaking, mobs in 16 blocks glow for the player | Mobs hear the player from 50% farther |
| Keen nose | 10 | The player sees particle trails of mobs in 24 blocks | Rotten flesh and a zombie in 4 blocks give Nausea |
| Long arms | 10 | 1 more block of reach | 10% slower attack speed |
| Claws | 5 | An empty hand digs dirt, sand, and gravel as fast as a stone shovel | Tools lose durability 25% faster |
| Gecko pads | 15 | Climb walls while sneaking against them | 30% more fall damage |
| Spring legs | 5 | Jump boost of half a block | Each jump uses 50% more hunger |
| Camouflage skin | 15 | Invisible after 2 seconds still in grass, ferns, or leaves | Works only with no chestplate |
| Nocturnal | 10 | 20% more damage at night | 20% less damage in the day |
| Hibernation | 10 | Sleep restores all hunger and health | Slowness I for 60 seconds after sleep |
| Pack instinct | 10 | 15% more damage with a tame wolf or another player in 12 blocks | 15% less damage alone |
| Symbiosis | 10 | Tame animals in 8 blocks heal the player half a heart each 10 seconds | The player takes 25% of the damage of those tame animals |
| Immune memory | 10 | Each bad effect that the player survives is 20% shorter the next time, to 60% at most | Good effects are 20% shorter |
| Tough stomach | 10 | No bad effect from rotten flesh, spider eyes, raw chicken, or pufferfish | Golden apples give half their effects |
| Bioluminescence | 10 | The player gives light level 10. The light block removes itself 2 seconds after its player leaves it | Mobs notice the player from 50% farther at night |
| Mimic scent | 15 | Zombies, husks, and drowned do not target the player. After the player hits one of them, they target it again for 2 minutes | Villagers trade 20% worse, and iron golems are angry at the player |
| Natural Philosopher | 20 | The notebook shows the frequency of each gene in each pool, to one decimal. Last tier: the first complete species opens it | None. It takes a slot |
| Descent with Modification | 20 | Each number in the gain of each other perk is larger by 0.1 times its strength. Last tier | Each bad effect on the player lasts longer by 0.1 times the strength of the perk |
| Survival of the Fittest | 20 | The player regains 2 health after each kill of a mob with a tier 3 family, one time each 2 seconds at most. Last tier | 2 less maximum health |

- "Notice" and "hear" use the vanilla visibility of the player. A range
  over 100% cannot reach past the follow range of a mob, so "50% farther"
  is less for most mobs.
- Each perk counts as a pressure, as the classes do. A perk has the weight
  1, times its pressure weight. The weights of the same pressure add.
- The pressure weight of a perk is more than 1 when few species have a gene
  that counters its pressure. Then those species adapt faster, so that the
  mobs answer the perk at all. The highest pressure weight is 10.

| Perk | Pressure | Weight | Reason |
|---|---|---|---|
| Thick hide | `melee` | 1 | The player stands and fights up close |
| Night eyes | `night` | 7 | The player hunts in the dark |
| Cold blood | `cold` | 10 | The player lives in the cold |
| Gills | `in_water` | 5 | The player fights in water |
| Lean frame | `unreached` | 1 | The player runs past the mobs |
| Scent mask | `unreached` | 1 | The mobs notice the player late |
| Hollow bones | `critical` | 1 | The player jumps on the mobs from above |
| Hard shell | `shield` | 2 | The player takes the hits as a shield does |
| Heat sink | `fire` | 1 | The player fights in fire and lava |
| Ruminant | `day` | 10 | The player grazes in the open by day |
| Carnivore | `crowd` | 1 | The player hunts the herds |
| Fat stores | `snow` | 10 | The player lives in long winters |
| Adrenaline | `player_death` | 3 | The player fights at the edge of death |
| Axolotl blood | `alone` | 1 | The player heals in long fights alone |
| Venom glands | `melee` | 1 | The poison comes with a melee hit |
| Echolocation | `night` | 7 | The player finds the mobs in the dark |
| Keen nose | `spotted` | 1 | The player tracks the mobs before the kill |
| Long arms | `melee` | 1 | The player hits from farther, but still in melee |
| Claws | `alone` | 1 | The player digs alone |
| Gecko pads | `fall` | 3 | The mobs fall when they follow the player up walls |
| Spring legs | `critical` | 1 | The player hits on the jump |
| Camouflage skin | `spotted` | 1 | The player waits unseen and watches |
| Nocturnal | `night` | 7 | The player fights at night |
| Hibernation | `day` | 10 | The player sleeps at night and is out by day |
| Pack instinct | `wolf` | 10 | The player hunts with wolves |
| Symbiosis | `wolf` | 10 | Tame animals fight next to the player |
| Immune memory | `raid` | 10 | The player survives the potions of witches in raids |
| Tough stomach | `dry` | 10 | The player lives in dry, poor land |
| Bioluminescence | `night` | 7 | The light of the player shows the mobs at night |
| Mimic scent | `sunlight` | 10 | The undead walk next to the player until the sun burns them |
| Survival of the Fittest | `critical` | 1 | The player finishes the strongest mobs |

## Schools

- The player picks a school on page 4 of the first start.
- The school never changes.
- Lamarck: perks cost no XP.
  A new perk starts at 25% of its gain and its cost, and grows to 100% with
  use: 2 hours of play with the perk in a slot.
  A perk that leaves its slot keeps its growth for 1 hour of play, then
  starts again at 25%.
- Darwin: perks cost XP, and act at 100% at once.
  When a slot opens, the notebook offers 3 random perks for it.
  The player picks one of the three.
  A new set of 3 costs 3 levels.
  The offer of a slot stays until the player picks.
  When the player removes the perk, the slot gets the same offer again.
  Thus, a removal is not a free new set.
- The perks that a pair forbids are never in an offer.
- Reason: Lamarck is slow and free. Darwin is fast, but the player must
  take what the dice give.

## Epigenetics

- The mod counts the play time of the player in each biome category.
- After 3 hours of play in one category, in the last 6 hours of play, the
  player gets the buff of that category.
- A player has one buff at a time: the category with the most time.
- The buff fades after 1 hour of play away from its category.

| Category | Buff |
|---|---|
| Hot | 15% less fire damage |
| Cold | Powder snow freezes the player 50% more slowly |
| Wet | 30% more air under water |
| Temperate | 5% faster natural healing |
| Nether | 15% less damage from lava |
| End | 20% less fall damage |

- The notebook shows the buff and the time in each category.

## Notebook

- A new "Player" tab opens the page of the player.
- The page shows the inherited gene and its tier with the progress to the
  next tier, the main and the second family, the 8 slots, the knowledge
  percentage with the next slot, the school, and the epigenetic buff.
- A slot shows its perk with the gain and the cost.
  A closed slot shows the knowledge that opens it.
- The perk list shows all 33 perks, the 3 of the last tier too, with their XP cost.
  A perk that a pair forbids shows the name of the other perk.

## Visuals

- Each perk, each player family, and each inherited gene has an icon of 16
  by 16 pixels, in the style of the family icons of the mobs.
- Code makes the art, as for all art of the mod.
