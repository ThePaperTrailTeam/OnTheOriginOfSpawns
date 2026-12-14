# Villager

This document defines the families and the genes of the villager.
[DESIGN.md](../DESIGN.md) gives the rules for families and genes.
[milestone-6.md](../milestone-6.md) gives the rules for social selection.
All values are first drafts. The beta stage balances them.

The villager lives in the villages of 7 biome types. It has 20 health. It
does not attack. It takes a profession from a workstation, and it trades
with players. Its trades open in 5 levels, from novice to master, and it
restocks at its workstation up to 2 times each day. Its prices change with
the demand and with its gossip about each player. Farmers plant and harvest
crops and give food to other villagers. Villagers breed when they have food
and free beds. When villagers panic or meet in a group, they can summon an
iron golem. Zombies attack them. On Normal, a zombie turns a villager into a
zombie villager with a 50% chance, and on Hard always. A player cures a
zombie villager with a splash potion of Weakness and a golden apple. Raids
come to a village when a player with Bad Omen enters it.
Its genes fit the food, the metal, the books, the trade goods, and the
luck of the village. It shares no genes and no families with the other
species. The zombie villager uses these genes, as
[zombie_villager.md](zombie_villager.md) says.

The villager evolves by social selection. Its pools count the events of
[milestone-6.md](../milestone-6.md): raids, zombies, trades, a protected
life, and cures.

## Summary

| Item | Number |
|---|---|
| Major families | 5 |
| Genes | 30, 6 for each major family |
| Genes with a sub tag | 5 |
| Minor families | 20 |
| Pure families | 5 |
| Hybrids | 10 |

## Major families

Each major family has one big buff and one big debuff, at 3 tiers.
A higher tier makes the buff stronger and the debuff weaker.
Each family matches a group of professions, as
[milestone-6.md](../milestone-6.md) says.

### Tillers

Tillers grow food for the village. Their bodies are worn by the work.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Crops in 8 blocks of it grow 30% faster | 10% less maximum health |
| Tier 2 | Crops in 8 blocks of it grow 20% faster | 15% less maximum health |
| Tier 1 | Crops in 8 blocks of it grow 15% faster | 20% less maximum health |

### Smiths

Smiths are strong and stand their ground. They are slow to flee.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 6 armor | It flees from zombies and raiders only in 6 blocks |
| Tier 2 | 4 armor | It flees from zombies and raiders only in 5 blocks |
| Tier 1 | 3 armor | It flees from zombies and raiders only in 4 blocks |

### Scholars

Scholars sell knowledge cheaply. Their bodies are frail.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | Its enchanted books, maps, and potions cost 25% less | 10% less maximum health |
| Tier 2 | Its enchanted books, maps, and potions cost 15% less | 15% less maximum health |
| Tier 1 | Its enchanted books, maps, and potions cost 10% less | 20% less maximum health |

### Crafters

Crafters keep their stalls full. Their prices rise fast with demand.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | It restocks 2 more times each day | Its prices rise 10% faster with demand |
| Tier 2 | It restocks 1 more time each day | Its prices rise 15% faster with demand |
| Tier 1 | It restocks 1 more time each day with a 50% chance | Its prices rise 20% faster with demand |

### Wanderers

Wanderers survive by luck and by flight. They do little work.

| Tier | Buff | Debuff |
|---|---|---|
| Tier 3 | 30% more speed while it flees | It restocks one time less each day |
| Tier 2 | 20% more speed while it flees | It restocks one time less each day, and 10% less maximum health |
| Tier 1 | 15% more speed while it flees | It restocks one time less each day, and 20% less maximum health |

## Professions

- A villager gets genes of any family.
- Its profession gives 2 points to the family of the profession. The
  points count for the minor family, the hybrid, and the major family
  alone, as [DESIGN.md](../DESIGN.md) says in "Profession points of
  villagers". They do not make a pure family.
- These are the groups:

| Family | Professions |
|---|---|
| Tillers | Farmer, fisherman, shepherd, butcher |
| Smiths | Armorer, weaponsmith, toolsmith, mason |
| Scholars | Librarian, cartographer, cleric |
| Crafters | Fletcher, leatherworker |
| Wanderers | Nitwit and unemployed |

- When a villager changes its profession, the mod finds its family again.
- A gene that changes a trade works only for the trades that the villager
  has. For example, Bookworm does nothing for a farmer.

## Pressures

The villager uses the social pressures of
[milestone-6.md](../milestone-6.md): `raid`, `zombie`, `trade`,
`protected`, and `cure`. It does not use the habitat pressures. It needs no
new pressure.

- `trade` raises the genes that make the trades of the player better. A
  village where a player trades a lot grows better traders.
- `protected` raises the genes of a calm, rich village.
- `raid` and `zombie` raise the genes of defense and flight.
- `cure` raises the genes that reward a cure.

## Genes

Each gene has a main tag. Five genes also have a sub tag.
The visual column gives the region and the mark.

### Tiller genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Green Thumb | Tiller | `protected` | Crops in 8 blocks of it grow 25% faster | 10% less speed | Hands: green stains on the hands |
| Full Harvest | Tiller | `trade` | When it harvests a crop, it gets 1 more crop item, and it gives food to other villagers two times as often | 10% less maximum health | Robe: straw bits on the hem |
| Bulk Buyer | Tiller | `trade` | Its trades that buy crops, fish, wool, or meat take 25% fewer items | It restocks one time less each day | Face: ruddy, red cheeks |
| Herd Keeper | Tiller | `protected` | Passive animals in 16 blocks of its workstation grow up 25% faster | 10% less speed | Arms: tufts of wool on the sleeves |
| Seed Saver | Tiller | `raid` | After a raid, it plants the crops again on the farmland in 16 blocks | 10% less maximum health | Hands: dark earth on the hands |
| Smokehouse | Tiller, sub Crafter | `trade` | Its trades that sell food give 1 more item | Its other trades cost 1 more emerald | Face: a sooty brow |

### Smith genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Forge Arm | Smith | `raid` | When a raider or a zombie hits it, it strikes back for 3 damage | It flees from zombies only in 4 blocks | Arms: thick, sooty forearms |
| Golem Caller | Smith | `zombie` | It can summon an iron golem alone, with no group | 10% less maximum health | Robe: an iron-gray belt |
| Tempered Steel | Smith | `trade` | Its enchanted armor and tools have 5 more enchantment levels | Its trades cost 1 more emerald | Hands: pale burn scars on the backs of the hands |
| Door Bar | Smith | `raid` | In a raid, it closes the doors in 8 blocks, and raiders need two times as long to break them | 10% less speed | Robe: a stone-gray hem |
| Mail Shirt | Smith | `zombie` | 4 armor | 10% less speed | Robe: gray rings of chain on the chest |
| Bell Ringer | Smith, sub Wanderer | `raid` | When it sees a raider, it rings the bell of the village, and the villagers in 32 blocks go inside | It flees from raiders only in 4 blocks | Arms: bronze bands round the wrists |

### Scholar genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Bookworm | Scholar | `trade` | Its enchanted books are one level higher with a 25% chance | 10% less speed | Face: thin, dark rings round the eyes, as of spectacles |
| Map Reader | Scholar | `trade` | Its explorer maps cost 25% less, and each map shows 2 structures | It restocks one time less each day | Hands: ink stains on the fingers |
| Herb Healer | Scholar | `zombie` | It heals the villagers in 8 blocks 1 health each 4 seconds | 10% less maximum health | Robe: a white sash across the chest |
| Cure Lore | Scholar | `cure` | A zombie villager in 8 blocks of it cures two times as fast | 10% less maximum health | Face: a gold band on the brow |
| Archivist | Scholar | `protected` | It keeps its trades and its level when it loses its workstation | 10% less speed | Face: a long, pale brow |
| Star Chart | Scholar, sub Wanderer | `raid` | It sees raiders from 32 blocks, and then the villagers in 32 blocks go inside | 10% less maximum health | Arms: dark blue cuffs with pale dots |

### Crafter genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Fine Fletching | Crafter | `raid` | Its trades that sell arrows give 4 more arrows, and its bows have 3 more enchantment levels | Its other trades cost 1 more emerald | Arms: small feathers stuck to the cuffs |
| Supple Leather | Crafter | `trade` | Its leather items have Unbreaking I | Its trades cost 1 more emerald | Hands: brown, stained hands |
| Haggler | Crafter | `trade` | Its prices fall two times as far when a player has a good name with it | Its prices rise two times as fast with demand | Face: a raised, dark brow |
| Market Day | Crafter | `protected` | It restocks 3 times each day | 10% less speed | Robe: a bright, patched hem |
| Peddler | Crafter | `protected` | It has 1 more trade at each level | 10% less maximum health | Robe: a pale cloth bag at the belt |
| Trap Maker | Crafter, sub Smith | `raid` | In a raid, raiders in 8 blocks of it get Slowness for 3 seconds, one time each 10 seconds | It flees from raiders only in 4 blocks | Robe: a coil of pale rope at the belt |

### Wanderer genes

| Gene | Tags | Pressure | Gains | Downsides | Visual |
|---|---|---|---|---|---|
| Quick Feet | Wanderer | `zombie` | 30% more speed while it flees | 10% less maximum health | Legs: dusty legs |
| Hide Away | Wanderer | `raid` | In a raid, it hides in a house, and raiders do not target it while it is inside | It does no work while a raid is near | Face: a pale, worried face |
| Lucky Find | Wanderer | `protected` | Each morning, it drops a flower, a seed, or an emerald with a 5% chance | 10% less speed | Robe: a green patch on the chest |
| Strange Tales | Wanderer | `trade` | One time each day, when a player talks to it, it points to the nearest structure | 10% less maximum health | Face: wide, bright eyes |
| Hard Knocks | Wanderer | `zombie` | 2 armor, and a zombie turns it on Normal only with a 25% chance | 10% less speed | Face: an old scar on the cheek |
| Second Chance | Wanderer, sub Scholar | `cure` | When a player cures it, it gives the player 3 emeralds, and its prices fall two times as far | 10% less maximum health | Face: pale, healed skin round the eyes |

## Display and parasite genes

- Display genes: Bell Ringer and Cure Lore. Mates prefer them, as
  [milestone-8.md](../milestone-8.md) says in "Sexual selection".
- Parasite counters: Herb Healer and Hard Knocks.
  They counter the `parasite` pressure of [milestone-8.md](../milestone-8.md).

## Gene details

| Gene | Rules |
|---|---|
| Tillers, Green Thumb | They work as a growth aura on crops. The aura works while the villager is in the village |
| Full Harvest | The extra crop goes to the inventory of the villager, as in vanilla |
| Bulk Buyer | It changes the count of the items that the villager wants |
| Herd Keeper | It works as a growth aura on passive animals round the workstation |
| Seed Saver | It plants seeds of the crops that grew there before the raid |
| Smokehouse | It works on the trades that sell bread, pies, stew, cooked meat, cooked fish, and cookies |
| Smiths | They change the flee range of the villager |
| Forge Arm | It works as the thorns effect against raiders and zombies |
| Golem Caller | It summons a golem when it panics, as a group of 3 does in vanilla, with the vanilla wait |
| Tempered Steel, Fine Fletching | They add levels to the vanilla enchantment of the item |
| Door Bar | It works as the door rules of the raid. It closes only doors of wood |
| Bell Ringer | It walks to the bell and rings it. The bell works as in vanilla |
| Scholars, Bookworm, Map Reader | They change the price and the level of the vanilla trades |
| Map Reader | The second structure is the next one of the same kind |
| Herb Healer | It works as a regeneration aura, with villagers |
| Cure Lore | It changes the cure time of the zombie villager |
| Archivist | It keeps the profession while the villager is far from a free workstation |
| Star Chart | It works as the vanilla raid alarm, from farther |
| Crafters, Market Day | They change the count of restocks each day |
| Haggler | It changes the gossip discount and the demand of the vanilla prices |
| Peddler | The extra trade comes from the vanilla trade list of the profession |
| Trap Maker | It works as an aura with Slowness on raiders |
| Wanderers, Quick Feet | They work as a speed while it flees |
| Hide Away | "Inside" means under a roof, in a house with a door |
| Lucky Find | It works as the timed drop of the chicken egg |
| Strange Tales | It points with particles for 10 seconds. It points to a structure in 256 blocks |
| Hard Knocks | It changes the chance to turn. On Hard, a zombie still turns it |
| Second Chance | It works with the vanilla cure discount |
| All genes | The villager does not attack players. A gain that hurts acts only on raiders and zombies |

## Social selection

- A village where a player trades a lot raises Bulk Buyer, Tempered Steel,
  Bookworm, Map Reader, Supple Leather, and Haggler. The traders of that
  village get better at the trades that the player uses.
- A village with an iron golem and beds for all villagers raises Green
  Thumb, Herd Keeper, Archivist, Market Day, Peddler, and Lucky Find. A safe
  village grows rich.
- A village that raids hit raises Forge Arm, Door Bar, Bell Ringer, Star
  Chart, Trap Maker, and Hide Away. It learns to defend itself.
- A village that zombies hit raises Golem Caller, Mail Shirt, Herb Healer,
  Quick Feet, and Hard Knocks.
- A village where a player cures zombie villagers raises Cure Lore and
  Second Chance.
- Darwin wrote that the social instincts of man came from selection in
  groups that helped each other. A village that helps itself survives.

## Babies

- A baby of two villagers takes its genes from its parents, by the parent
  rules of [milestone-6.md](../milestone-6.md).
- A villager of a new village, and a villager from a spawn egg, takes its
  genes from the pool.
- A baby keeps its genes, but it shows no gene marks until it grows up.
- A baby has no profession, so it gets no profession points until it takes
  a profession.

## Body

- The villager has the villager model: a head with a big nose, a body in a
  robe, two crossed arms, and two legs. Its texture is 64 x 64.
- It needs a new region map, `textures/region/villager.png`. The design uses
  the regions face, hands, arms, robe, and legs.
- A villager has 3 texture layers: the skin, the type of its biome, and the
  profession with the level badge. The gene marks on the face and the hands
  go over the skin. The gene marks on the robe, the arms, and the legs go
  over the type layer and under the profession layer.
- The profession layer can hide a robe mark, for example under the apron
  of the butcher. Thus, most genes of each family put their mark on the
  face, the hands, or the arms.
- The marks must show on each of the 7 biome types.
- No gene changes the model.

## Minor families

The major family comes first, and the sub family comes second.

| Minor family | Major | Sub | Play style |
|---|---|---|---|
| Hedge Tillers | Tiller | Smith | Food and a strong guard |
| Almanac Tillers | Tiller | Scholar | Food and knowledge |
| Market Tillers | Tiller | Crafter | Food and full stalls |
| Gleaning Tillers | Tiller | Wanderer | Food and luck |
| Plowing Smiths | Smith | Tiller | Metal and food |
| Learned Smiths | Smith | Scholar | Metal and knowledge |
| Guild Smiths | Smith | Crafter | Metal and full stalls |
| Wandering Smiths | Smith | Wanderer | Metal and flight |
| Garden Scholars | Scholar | Tiller | Knowledge and food |
| Warden Scholars | Scholar | Smith | Knowledge and a strong guard |
| Bookseller Scholars | Scholar | Crafter | Knowledge and full stalls |
| Pilgrim Scholars | Scholar | Wanderer | Knowledge and luck |
| Harvest Crafters | Crafter | Tiller | Full stalls of food |
| Armed Crafters | Crafter | Smith | Full stalls and a strong guard |
| Lettered Crafters | Crafter | Scholar | Full stalls and knowledge |
| Traveling Crafters | Crafter | Wanderer | Full stalls and luck |
| Hedge Wanderers | Wanderer | Tiller | Luck and food |
| Sturdy Wanderers | Wanderer | Smith | Luck and a strong guard |
| Storytelling Wanderers | Wanderer | Scholar | Luck and knowledge |
| Busking Wanderers | Wanderer | Crafter | Luck and full stalls |

## Pure families

A pure family has all its points in one major family.
It has the name of its major family, for example "Tillers".
It gives the tier 3 effects of that family.
The 2 points of the profession do not count for a pure family. A pure
villager needs 3 genes of its family, for example a farmer with 3 Tiller
genes. A farmer with 2 Tiller genes and no other gene is a Tiller alone:
tier 2 effects.

## Hybrids

| Hybrid | Families | Play style |
|---|---|---|
| Yeomen | Tiller and Smith | A farmer who fights |
| Herbalists | Tiller and Scholar | A farmer who heals |
| Grocers | Tiller and Crafter | A farmer who sells |
| Cottagers | Tiller and Wanderer | A farmer with luck |
| Alchemist Smiths | Smith and Scholar | Metal and lore |
| Merchant Smiths | Smith and Crafter | Metal for sale |
| Tinkers | Smith and Wanderer | Metal on the road |
| Notaries | Scholar and Crafter | Lore for sale |
| Pilgrims | Scholar and Wanderer | Lore on the road |
| Hawkers | Crafter and Wanderer | Goods on the road |

## Neutral

A neutral villager has no genes, or no family points.
It is a plain villager, with no family effects.
An unemployed villager with no genes gets the 2 points of its profession
group, but that is not enough for a family. It is neutral.

## New engine work

These genes and families need parts that the mod does not have yet.

| Need | Used by |
|---|---|
| A villager region map, and the gene textures between the type layer and the profession layer | All visuals |
| The social pressures and their pools: raid, zombie, trade, protected, and cure | All genes |
| 2 family points from the profession, and a new family when the profession changes | All families |
| A growth aura on crops and on passive animals, and a second crop on harvest | Tillers, Green Thumb, Herd Keeper, Full Harvest |
| The count, the price, the level, and the enchantment of the trades, and an extra trade | Scholars, Bulk Buyer, Smokehouse, Tempered Steel, Bookworm, Map Reader, Fine Fletching, Supple Leather, Peddler |
| The count of restocks each day, the demand, and the gossip discount | Crafters, Wanderers, Market Day, Haggler, Second Chance |
| The flee range and the flee speed of a villager | Smiths, Wanderers, Quick Feet |
| A golem summon by one villager | Golem Caller |
| Raid actions: close doors, ring the bell, send the villagers inside, plant crops, and hide | Door Bar, Bell Ringer, Star Chart, Seed Saver, Hide Away |
| A regeneration aura with villagers, and a Slowness aura on raiders | Herb Healer, Trap Maker |
| The cure time and the chance to turn | Cure Lore, Hard Knocks |
| A villager that keeps its profession with no workstation | Archivist |
| A timed item drop, and particles that point to a structure | Lucky Find, Strange Tales |
| A check that the reused effects work on a villager: thorns, regeneration, and the damage taken effects | Many genes |
