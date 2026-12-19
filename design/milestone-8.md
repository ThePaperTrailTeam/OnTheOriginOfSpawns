# Milestone 8: Species against species

This document gives the rules of milestone 8.
[DESIGN.md](DESIGN.md) gives the rules of genes, pools, and families.
All values are first drafts. The balance simulation checks them.

Until now, the player drives most of the evolution.
This milestone makes the mobs evolve against each other, also when no player
is near. Wolves and skeletons race, packs defend their own, bright mobs show
off, and a parasite moves through the crowded mob farm.

## Arms races

- When a mob kills a mob of another species, two things happen:
  - The genes of the killer rise by their selection rate, as when a mob
    kills a player.
  - The death counts for the `predator` pressure in the pool of the prey.
- An arms race starts when one species kills 20 or more of another species
  in one category in 3 days.
  Examples: wolves and skeletons, foxes and chickens, axolotls and tropical
  fish, iron golems and zombies, cats and creepers that flee.
- In an arms race, for as long as the kills go on:
  - The killer genes rise 3 selection steps at each kill of the race, 12
    times the normal step of a mob kill.
  - The prey genes that counter `predator` count each death 2 times.
  - All players get a message when it starts:
    "An arms race starts in the cold biomes: wolves against skeletons."
- The notebook has an "Arms races" page. It shows each race, the genes of
  both sides, and a chart of who leads.
- The Red Queen meter of milestone 11 uses these races.

## Kin selection

- Mobs that spawn in the same spawn group are kin.
  Babies of the same brood and bred mobs of the same parents are also kin.
- When a player hurts a mob, its kin within 16 blocks that share its major
  family come to its help. They target the player.
- A mob with no family (neutral) has no kin help.
- Thus, a pure pack is dangerous to hit, and a mixed group is not.
- The `kin` pressure counts a death when the mob died while it helped kin.
  Genes that counter `kin` make the helper survive: more armor, a call for
  more kin, a fast retreat.

## Sexual selection

- Some genes are display genes: bright marks, crests, glows, and calls.
  Each species design marks 2 or 3 of its genes as display genes.
- Each day, each display gene rises by 0.2% in each pool, with no pressure.
  Mates prefer them.
- A mob with a display gene is easy to find:
  - Players see its mark from far, and the mob info panel shows it at 48
    blocks.
  - It takes 15% more damage from arrows and other projectiles.
- Thus, display genes rise in the quiet parts of the world and fall where
  players hunt with bows.

## Vestigial traits

- A gene that falls from 30% or more to under 5% in a pool becomes vestigial
  in that pool.
- A mob of that pool can show the vestigial gene: a faded mark with no
  effect. The chance is 25% for each vestigial gene.
  The faded mark is the gene mark at 35% of its strength. The code makes it;
  it needs no new art.
- A vestigial gene rises two times faster under its own pressure. Thus, the
  old trait comes back fast when its pressure comes back.
- A vestigial gene stays vestigial for 30 days.
- The notebook shows vestigial genes in gray, with the text "vestigial".

## Mimicry

- A mimic gene copies the look or the sound of a more dangerous mob.
  Players and mobs take the mimic for the real thing.
- These are the first mimic genes, and each species design can add more:

| Species | Gene | It mimics |
|---|---|---|
| Zombie | Fuse Hiss | The hiss of a creeper, when a player is 4 blocks near |
| Spider | Eye Shine | The purple eyes of an enderman: players that look at it hear the enderman stare |
| Chicken | Cat Spots | The spots of a cat. Creepers and phantoms keep away from it, as they do from cats |
| Bat | Phantom Wing | The look and the cry of a phantom. Cats scare it, as they scare phantoms |
| Rabbit | Cat Ears | The pointed ears and the face mask of a cat. Wolves and foxes do not hunt it, as they do not hunt cats |

- A mimic gene counters `unreached`: a player that runs from the mimic does
  not kill it.
- A mimic works only while the real mob lives in the same category.
  If the real mob goes extinct there, the mimic gene falls by 1% each day.

## Parasites

- A parasite lives in mobs. It is not a new mob. It is a state of a mob.
- A mob with a parasite has 20% less maximum health and moves 10% slower.
  Small gray specks show on it, and it sometimes twitches.
- Each minute, the parasite jumps to a mob of the same species within 4
  blocks, with a chance of 3.3%. In a group of 8 or more mobs of the species
  within 8 blocks, the chance is 10%.
- A parasite jumps only to its own species. Thus, a mixed group spreads it
  less than a crowd of one species.
- Each species gets a parasite in a dense group: a group of 12 or more mobs
  of one species within 8 blocks gets a parasite in one mob, with a chance
  of 5% each minute.
- A death of a mob with a parasite counts for the `parasite` pressure.
  The genes of immunity, thick skin, and fast healing counter it.
  Each species gets the `parasite` counter on 1 or 2 existing genes whose
  theme fits.
- A player can cure a mob with a milk bucket.
- Reason: a mob farm of one species gets a parasite, and its drops fall.
  The player has a reason to keep mixed spawners, as DESIGN.md says.
- The gamerule `originofspawns:parasites` turns parasites off.

## Order of the work

1. Mob kills count for the killer and the prey, and the arms race tracker,
   with gametests.
2. Kin groups and kin help.
3. Display genes and their daily rise.
4. Vestigial genes and the faded mark.
5. The mimic genes: designs, data, art.
6. Parasites and the gamerule.
7. The notebook pages, the balance simulation, the wiki, and the 0.12.0
   alpha release.
