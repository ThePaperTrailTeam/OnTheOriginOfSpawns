# The full notebook

This file gives the design of milestone 4: the Beagle Notebook as an open
book, with sketches, charts, trees, predictions, and advancements.
The rules are in [DESIGN.md](DESIGN.md), in "Beagle Notebook" and "Darwin
content".
The art rules are in [art-guidelines.md](art-guidelines.md).

## The book

- The notebook is an open book: two facing pages of paper, with a leather
  edge round them and a fold in the middle.
- The left page lists, and the right page shows.
  For example, the left page lists the families, and the right page shows the
  family that the player selected.
- Code draws the art of the book: the leather, the paper, the fold, the
  ribbons, and the ink marks.
  The paper has a soft grain of fibers. It is not a flat color.
- The text is dark brown ink. Unknown things are gray pencil, with "???".
- The book keeps its size and look at each GUI scale.
  At a small window, the book gets smaller. It does not lose a page.
- A tab change, a page change, and a new species play the vanilla sound of a
  book page.

## Ribbons and chapters

- Bookmark ribbons hang from the top edge of the book. They are the
  chapters:
  - Contents
  - Species: the species that is open now
  - Player
  - Convergence
  - Records: the advancements of the mod
- A species does not get its own ribbon.
  Reason: 45 ribbons do not fit, and the Contents page finds a species
  faster.
- The ribbon of the open chapter hangs lower than the others.
- The page tabs of a chapter are small paper tabs on the outer edge of the
  right page. For example, the Species chapter has the tabs Genes, Families,
  History, and Tree.

## Contents

- The Contents chapter lists the species in groups:
  - The undead: the zombie, the husk, the drowned, the skeleton, the stray,
    the bogged, the parched, and the four undead mounts.
  - Creepers and arthropods: the creeper, the spiders, the silverfish, and
    the endermite.
  - Illagers: the pillager, the vindicator, the evoker, and the witch.
  - The Nether: the piglins, the hoglin, the zoglin, the blaze, the ghast,
    the magma cube, and the wither skeleton.
  - The sky and the sea: the phantom, the breeze, the guardian, and the
    slime.
  - The End: the enderman and the shulker.
  - Odd beasts: the ravager and the creaking.
  - Neutral mobs: the eight neutral mobs.
  - Farm and wild animals: the cow, the mooshroom, the sheep, the pig, the
    chicken, the horse, the donkey, the mule, the camel, the cat, the ocelot,
    the rabbit, the fox, the turtle, the axolotl, the frog, the tadpole, the
    sniffer, the armadillo, the strider, the nautilus, and the sulfur cube.
  - Water life: the cod, the salmon, the pufferfish, the tropical fish, the
    squid, and the glow squid.
  - Small flyers: the allay, the bat, and the parrot.
  - Villagers: the villager and the wandering trader. The zombie villager
    uses the villager page.
  - Bosses: the elder guardian, the warden, the wither, and the ender
    dragon.
  - The finch has the group of the Galapagos, "Galapagos".
- A data pack species with no group goes in a last group, "Other". No
  species of the game or of this mod goes there.
- Each entry shows the face of the mob, 16 by 16 pixels, and its name.
  Code makes each face from the vanilla texture of the mob.
- A species that the player has not observed shows a gray silhouette and
  "???".
- An extinct species shows a small dagger mark after its name, as the tabs
  do now.
- The Contents chapter also shows the knowledge percentage and the next
  slot.

## The Species chapter

### Left page: the field sketch

- The left page shows a live sketch of the mob: the real model, with the
  real gene textures and gene models.
- The sketch mob carries the 5 genes with the highest frequency in the
  selected category, so the sketch shows the typical mob of that place.
  Its family comes from those genes, as for a real mob.
- The player can turn the sketch with the mouse.
- Under the sketch: the 6 category buttons, the family of the sketch, and
  the prediction.
- A frame of ink lines and the name of the species, as a field note, go round
  the sketch.

### Genes

- A table of the genes of the species, with a bar for each category.
  The bar shows the frequency in ink.
- A known gene shows its name. An unknown gene shows "???".
- The genes sort by their frequency in the selected category.

### Families

- The family tree: the species at the root, the 5 major families as
  branches, the minor families as twigs on each branch, and the hybrids as
  links between two branches.
- Ink draws a known family, with its name. Ink also draws a seen family,
  with its name, but its genes show "???". An unknown family is a pencil
  line with no name.
- A click on a family shows its tiers, its buff and its debuff, and its
  genes.

### History

- A chart of change over time: the frequency of the 5 genes with the
  highest frequency in the selected category, over the last 60 in-game
  days.
- The world saves one sample of each pool for each in-game day, for 60 days.
- Each line has its own ink color and a label at its end.
- An extinction shows as a gray band in the chart, with the word "Extinct".

### Tree

- The phylogenetic tree shows when each family split from its species.
- A family splits on the first day that a mob of that family spawns in the
  category.
  The world saves that day for each family and category.
- The tree has a time line from the first day of the world to today.
  Each family leaves its branch at its day of split.
- Only known and seen families show their names.

## Predictions

- Each species and category has one prediction.
  The notebook makes it from the change of the pools over the last 3 days.
- The prediction names the pressure of the gene that rose the most:
  "Zombies in the hot biomes move toward: resist fire."
- If no gene rose by 0.5% or more: "The zombies of the hot biomes are stable."
- If the species is rare or extinct, the prediction says so.
- The prediction uses the text of the pressure, so a data pack pressure
  needs no new text.

## Records: the advancements

- The mod has its own advancement tab, "On the Origin of Spawns".
  Its root is the first pick of the notebook.
- The names come from the chapters of "On the Origin of Species".

| Advancement | Chapter | Condition |
|---|---|---|
| Variation under Nature | 2 | See the family of a mob |
| Struggle for Existence | 3 | Kill a mob that carries genes |
| Natural Selection | 4 | A gene reaches 50% in a pool where the player plays |
| Laws of Variation | 5 | Know a hybrid family |
| Difficulties on Theory | 6 | A mob kills the player with a gene that counters the perks of the player |
| Instinct | 7 | Pick an inherited gene |
| Hybridism | 8 | Know 10 hybrid families |
| Geological Succession | 11 | See a species come back after its extinction |
| Geographical Distribution | 12 | Observe one species in all six categories |
| Mutual Affinities | 14 | See a convergent evolution |
| Morphology | 14 | Complete a species: record all its families and genes |
| Extinction | 4 | Make a species extinct in a category |
| Recapitulation and Conclusion | 15 | Reach 90% knowledge |

- The Records chapter shows the same advancements as pages of the book,
  with the date of each in in-game days.

## Art

- The book art is a texture that code makes: the leather edge, the paper,
  the fold, the ribbons, and the page tabs.
- Code makes the mob faces of the Contents chapter from the vanilla
  textures.
- The charts and the trees use ink lines of 1 pixel, with no smooth lines.
