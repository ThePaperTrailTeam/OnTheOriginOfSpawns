# Milestone 9: Darwin content

This document gives the rules of milestone 9.
All values are first drafts.

This milestone brings Darwin's own voyage into the world: the finches that
made him think, the islands where they live, and the ship that took him
there.

## Finches

- The finch is a new small bird. It is a passive mob, a little smaller than
  a parrot.
- It lives in flocks of 3 to 6 in forests, the pale garden, plains,
  savannas, jungles, deserts, badlands, windswept hills, stony shores, stony
  peaks, and on the Galapagos island.
- It flies short hops, sits on leaves and fences, and eats seeds from the
  ground. It flees from players that run, and comes near to players that
  hold seeds.
- A player cannot tame it. A player can breed it with seeds.
- Its beak is its gene. The beak has 6 shapes:

| Beak | Fits | It eats |
|---|---|---|
| Ground (short, deep) | Plains and savannas | Seeds from the ground: it pecks grass and drops wheat seeds |
| Cactus (long, thin) | Deserts and badlands | Cactus flowers: it can sit on cactus with no damage |
| Warbler (thin, pointed) | Forests | Insects: it picks silverfish and endermites, and they flee from it |
| Tree (curved) | Jungles | Fruit: it drops a cocoa bean now and then |
| Vampire (sharp) | The Galapagos island | It pecks at other mobs for 1 damage. It is rare |
| Large ground (very deep) | Hills and stony places | Hard seeds: it can break a sweet berry bush to eat |

- Each biome category has a pool of beaks for the finches.
  The beak that fits the biome rises over time by habitat selection.
  The finch uses the habitat pressures of milestone 6.
- A finch that lives in a biome where its beak does not fit is hungry: it
  breeds less and dies faster in cold and hunger.
- The beak and the colors of the feathers make the look of each finch. Code
  makes all finch art, as for the other mobs.

### Finches in the notebook

- The notebook has a "Finches" chapter.
- When a player sees a finch for the first time with a new beak, the notebook
  draws it: a side view of the head with the beak, in the style of Darwin's
  plate of the Galapagos finches.
- The 6 beaks make a collection. A full collection gives the advancement
  "Variation in a Natural State".

## The Galapagos island

- The Galapagos is a rare island structure in deep oceans: a group of 3 to 5
  small islands of tuff, basalt, sand, and dry grass, with cactus and low
  trees.
- At most one Galapagos is in 4,000 blocks.
- Each island of the group has its own local pool for each species on it
  (see milestone 7). The pools start from the category pool, with 3 random
  genes raised to 40%.
- The local pools of the Galapagos evolve three times faster, and they have
  no gene flow with the rest of the world. Thus, each island gets its own
  kind of zombie, spider, and finch.
- The vampire finch lives only here.
- A Naturalist's camp on the main island has a tent, a desk of the Royal
  Society, a chest with field notes, and a broken telescope.
- The first visit gives the advancement "Galapagos Archipelago", with the
  id `galapagos_archipelago`. "Geographical Distribution" is already the
  name of an advancement of milestone 5.

## The HMS Beagle

- The Beagle is a shipwreck variant: a three-masted ship, larger than the
  vanilla wrecks, on its side in shallow water near beaches.
- At most one Beagle is in 2,000 blocks.
- The captain's cabin holds a chest with:
  - The first Beagle Notebook: a notebook with a signed name, "C. Darwin",
    and 3 pages of field notes in his voice.
  - A spyglass, paper, and a compass that points to the nearest Galapagos.
- The other chests hold ship loot, as in the vanilla wrecks, with a chance of
  rare field notes.
- The first visit gives the advancement "On the Voyage".

## Advancements

- Add "Variation in a Natural State", "Galapagos Archipelago", and "On the
  Voyage" to the advancement tab. Their names come from Darwin's books and
  his voyage. "Galapagos Archipelago" is the title of chapter 17 of "The
  Voyage of the Beagle".

## Order of the work

1. The finch: entity, model, the 6 beaks, the flock, the habitat pool, with
   gametests.
2. The finch art and the notebook chapter.
3. The Galapagos structure and its local pools.
4. The Beagle structure and its loot.
5. The advancements, the wiki, and the 0.13.0 alpha release.
