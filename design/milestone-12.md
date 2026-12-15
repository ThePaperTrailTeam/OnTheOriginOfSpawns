# Milestone 12: Sharing and compatibility

This document gives the rules of milestone 12.
All values are first drafts.

A player wants to show the story of the world, and to play the mod with the
other mods of a pack.

## Export the evolution of a world

- The command `/originofspawns export` writes the history of the world to a
  folder in the game folder: `originofspawns-export/<world name>/`.
- The export has:
  - A web page, `index.html`, that works with no internet. It shows each
    species with its face, the chart of its main genes over time, its family
    tree, the events of the world history, and the arms races.
  - An image, `poster.png`, 1920 by 1080 pixels: the faces of the 10 species
    that changed the most, with their main gene and family, in the style of a
    plate of a natural history book.
- A button on the first page of the notebook does the same export.
- The export holds no player names unless the gamerule
  `originofspawns:names_in_export` is on.

## Seasons

- Seasons from seasonal mods add pressure.
- The mod reads the season from the mods that it knows: Serene Seasons.
  With no seasonal mod, nothing changes.
- Fabric Seasons has no build for 26.3. The mod does not read it until it
  has one.
- In winter, each death in a cold or temperate category also counts for the
  `cold` pressure. In summer, each death in a hot or temperate category also
  counts for the `heat` pressure.
- The notebook prediction names the season: "In winter, the zombies of the
  temperate biomes move toward: resist cold."

## The pool scope option

- The configuration option `pool_scope` sets the pools:
  - `per_category` (the default): one pool for each species and biome
    category, as now.
  - `global`: one pool for each species in the whole world. Gene flow and
    local pools stop. A small server or a quick game gets fast, clear
    evolution.
- A change of the option takes effect when the world loads. The mod merges
  the category pools into one, with the weights of their deaths.

## Compatibility

- Test the mod with the most used mods of the Fabric packs on Modrinth for
  26.3, at least: Sodium, Lithium, Iris, Jade, AppleSkin, Mod Menu, and REI.
  Fix each conflict.
- EMI has no build for 26.x. It gets no plugin until it has one. The wiki
  writes "no build" for EMI and Fabric Seasons.
- Jade: the mob info of the mod shows in the Jade panel when Jade is
  present, in place of the own panel of the mod.
- Mod Menu: a configuration screen with the options of the mod.
- REI: the recipes of the desk, the sequencer, the lab, and the display case
  show.
- A mob of another mod gets no genes. A data pack can give it genes, as
  docs/data-packs.md says.

## Order of the work

1. The pool scope option and the merge.
2. The export command, the web page, and the poster.
3. The seasons.
4. The compatibility tests and fixes, Jade, Mod Menu, REI, and AppleSkin.
5. The wiki and the 0.16.0 alpha release. Then the beta stage starts.
