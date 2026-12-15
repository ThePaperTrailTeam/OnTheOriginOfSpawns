<div align="center">

<img src="assets/brand/banner.png" alt="On the Origin of Spawns: an open notebook in front of a strand of DNA" width="760">

### Adapt or go extinct

_A Fabric mod where the mobs evolve from how you kill them_

**The most in-depth evolution mod for Minecraft.** Each kill is a vote in
natural selection. Burn the zombies, and their children resist fire. Shoot
them, and they grow armor plates. Every gene changes how a mob looks, so you
can read the evolution of your world on the bodies of its mobs.

| 83 | 1,774 | 380 | 2,490 | 44 | 6 | 8,858,156 |
|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| species | genes | families | named family mixes | causes of death | biome pools for each species | possible gene mixes |

![Minecraft](https://img.shields.io/badge/minecraft-26.3-5b8c32?style=for-the-badge)
![Fabric](https://img.shields.io/badge/fabric-0.19.5-dbd0b4?style=for-the-badge)
![Java](https://img.shields.io/badge/java-25-e76f00?style=for-the-badge&logo=openjdk&logoColor=ffffff)
[![GPL-3.0 licence](https://img.shields.io/badge/gpl--3.0_licence-3a3f47?style=for-the-badge)](LICENSE)
[![Release](https://img.shields.io/github/v/release/ThePaperTrailTeam/OnTheOriginOfSpawns?style=for-the-badge&label=release&color=16181c)](https://github.com/ThePaperTrailTeam/OnTheOriginOfSpawns/releases/latest)
[![Modrinth](https://img.shields.io/badge/modrinth-download-00af5c?style=for-the-badge&logo=modrinth&logoColor=ffffff)](https://modrinth.com/mod/tvKIdALe)
[![CurseForge](https://img.shields.io/badge/curseforge-download-f16436?style=for-the-badge&logo=curseforge&logoColor=ffffff)](https://www.curseforge.com/minecraft/mc-mods/on-the-origin-of-spawns)
[![Ko-fi](https://img.shields.io/badge/ko--fi-support_this_project-f26a1b?style=for-the-badge&logo=ko-fi&logoColor=ffffff)](https://ko-fi.com/stivengjekaj)

<p align="center">
  <a href="#overview"><b>Overview</b></a> |
  <a href="#gallery"><b>Gallery</b></a> |
  <a href="#download"><b>Download</b></a> |
  <a href="#features"><b>Features</b></a> |
  <a href="#build"><b>Build</b></a> |
  <a href="#release"><b>Release</b></a> |
  <a href="design/DESIGN.md"><b>Design</b></a> |
  <a href="design/ROADMAP.md"><b>Roadmap</b></a>
</p>

</div>

---

> [!NOTE]
> **The mod is in development.** Version 0.4.0-alpha is out: the zombie, the
> husk, the drowned, the skeleton, the stray, the bogged, the wither skeleton,
> and the parched are complete. The main branch adds the creeper, the spider,
> the cave spider, the pillager, the vindicator, the evoker, the witch, the
> enderman, the endermite, the slime, the magma cube, the zombified piglin,
> the piglin, the piglin brute, the hoglin, the zoglin, the phantom, the
> ghast, the blaze, the breeze, the guardian, the camel husk, the zombie
> nautilus, the zombie horse, the skeleton horse, the silverfish, the
> shulker, the ravager, the creaking, the wolf, the polar bear, the bee, the
> goat, the dolphin, the panda, the llama, and the iron golem.
> Each species has 5 families, 20 minor families, and 10 hybrids. Most
> species have 30 genes. Ten species have 31, four have 32, and the shulker
> has 15. Run `python3 tools/count_content.py` for the counts.
> The numbers above count the main branch.
> The Beagle Notebook shows the gene pools and what you know of each family.
> The last eight are neutral mobs that fight the player.
> A tame mob keeps its genes, and a built iron golem gets no genes.
> The [wiki](https://stiven-gjekaj.github.io/OnTheOriginOfSpawns/) shows each
> gene and family.
> [ROADMAP.md](design/ROADMAP.md) lists the milestones to version 1.0.0.
> [DESIGN.md](design/DESIGN.md) holds each decision of the design.

> [!WARNING]
> **Content warning: body horror.** Mobs change how they look as they evolve.
> Some gene mixes show bare bone, open wounds, blood, rot, fungus, and veins on
> the skin. A mob can carry 5 genes, so a mix can look disturbing. Do not
> play this mod if body horror upsets you.

---

## Overview

**On the Origin of Spawns** makes the mobs in your world evolve. Each mob
that you kill changes the next generation. Burn many zombies, and their
offspring start to resist fire. Outrun them, and their offspring get faster.

You evolve too, but you choose how. Select small adaptations, each with a
trade-off. Then watch the mobs adapt to counter you. Record each species in
your Beagle Notebook while natural selection and artificial selection race
each other.

## Gallery

![All 15 families from above: zombies on grass, husks on sand, and drowned on prismarine](assets/gallery/all_families.png)

![All 25 skeleton families from above: skeletons, strays, bogged, parched, and wither skeletons, each on its own floor](assets/gallery/skeleton_families.png)

![The families of four neutral mobs from above: polar bears on snow, dolphins on prismarine, wolves on podzol, and bees on grass](assets/gallery/neutral_families_small.png)

![The families of four more neutral mobs from above: goats on stone, llamas on mud, pandas on moss, and iron golems on stone bricks](assets/gallery/neutral_families_large.png)

| | |
|:---:|:---:|
| ![Five zombies, one of each family, each with three genes](assets/gallery/zombies.png) | ![Five husks, one of each family, each with three genes](assets/gallery/husks.png) |
| Zombies: Predators, Stalkers, Tanks, Hordes, and Blights | Husks: Scorchers, Dunecrawlers, Mummies, Caravans, and Parchers |
| ![Five drowned, one of each family, each with three genes](assets/gallery/drowned.png) | ![The mob info panel over a husk of the Mummies family](assets/gallery/info_panel.png) |
| Drowned: Riptides, Harpooners, Abyssals, Barnacled, and Sirens | The mob info panel shows what you know of a mob |
| ![Five skeletons, one of each family, each with three genes](assets/gallery/skeletons.png) | ![Five strays, one of each family, each with three genes](assets/gallery/strays.png) |
| Skeletons: Marksmen, Rattlers, Ossified, Legions, and Hexers | Strays: Glaciers, Blizzards, Drifters, Frostbiters, and Wailers |
| ![Five bogged, one of each family, each with three genes](assets/gallery/bogged.png) | ![Five wither skeletons, one of each family, each with three genes](assets/gallery/wither_skeletons.png) |
| Bogged: Sporecaps, Mirefolk, Venomers, Vinebound, and Mosshides | Wither skeletons: Blademasters, Ashborn, Witherlords, Ramparts, and Soul Reapers |
| ![Five parched, one of each family, each with three genes](assets/gallery/parched.png) | ![Five wolves, one of each family, each with three genes](assets/gallery/wolves.png) |
| Parched: Enfeeblers, Windcarvers, Vultures, Scorpions, and Fossils | Wolves: Biters, Coursers, Thickcoats, Denmates, and Bayers |
| ![Five polar bears, one of each family, each with three genes](assets/gallery/polar_bears.png) | ![Five bees, one of each family, each with three genes](assets/gallery/bees.png) |
| Polar bears: Brawlers, Icehides, Cubkeepers, Seafarers, and Towerers | Bees: Lancers, Venomtails, Hivemates, Skimmers, and Hardshells |
| ![Five goats, one of each family, each with three genes](assets/gallery/goats.png) | ![Five dolphins, one of each family, each with three genes](assets/gallery/dolphins.png) |
| Goats: Headbutters, Crags, Screamers, Hornplates, and Snowfoots | Dolphins: Podkin, Divers, Snouts, Thickskins, and Wavemakers |
| ![Five pandas, one of each family, each with three genes](assets/gallery/pandas.png) | ![Five llamas, one of each family, each with three genes](assets/gallery/llamas.png) |
| Pandas: Grapplers, Rollers, Fluffcoats, Grazers, and Grumps | Llamas: Spitters, Caravaners, Woolcoats, Packbeasts, and Highlanders |
| ![Five iron golems, one of each family, each with three genes](assets/gallery/iron_golems.png) | |
| Iron golems: Smashers, Tossers, Plateborn, Forgeborn, and Villagewards | |

## Download

- **Modrinth:** [modrinth.com/mod/tvKIdALe](https://modrinth.com/mod/tvKIdALe)
- **CurseForge:** [curseforge.com/minecraft/mc-mods/on-the-origin-of-spawns](https://www.curseforge.com/minecraft/mc-mods/on-the-origin-of-spawns)
- **GitHub:** [the latest release](https://github.com/ThePaperTrailTeam/OnTheOriginOfSpawns/releases/latest)

The mod needs Minecraft 26.3, Fabric Loader 0.19.5 or later, and Fabric API.

## Features

These features are for version 1.0.0. Some are not complete.

- A gene pool for each species in each biome category: hot, cold, wet,
  temperate, nether, and end
- The cause of each death changes the pool: fire, arrows, melee, explosions,
  falls, sunlight, critical hits, iron golems, mobs that die alone or in a
  crowd, and mobs that die before they reach you
- Genes that change how mobs look, fight, sense, and spawn
- A downside for each gene, and a maximum of 5 genes for each mob
- 5 major families and 20 minor families for each species, with hybrids
- Gene flow between neighbor biome categories, and an End that evolves
  alone
- A speed of evolution from the difficulty, or from the gamerule
  `originofspawns:evolution_speed`. Peaceful has no evolution
- Extinction of a species in a biome category after 300 kills in 3 days,
  and its return with the genes of a neighbor category. The gamerule
  `originofspawns:extinction` turns it off
- Convergent evolution: a message when two species grow genes against the
  same pressure, and a Convergence page in the notebook
- A first start in the notebook: pick one of 5 inherited genes, which grows
  from tier 1 to tier 3 as you use it, and pick the Lamarck or the Darwin
  school
- 5 evolution classes: the main family from your inherited gene, and a second
  family from your play style
- 30 player perks, each with a gain and a cost, and 5 pairs that cannot go
  together
- 1 to 7 perk slots, from the knowledge percentage of your notebook
- Lamarck perks that cost no XP and grow with use, or Darwin perks that act
  at once from 3 random offers
- Epigenetics: 3 hours in one biome category gives you its buff
- Mobs that evolve against the classes and the perks of the players
- A Player chapter in the notebook for your gene, your families, and your
  slots
- A panel that shows the family and the genes of the mob that you look at
- The Beagle Notebook, an open book with ribbons for its chapters: Contents
  with the face of each species, Species, Player, Convergence, and Records
- For each species: a live field sketch of the typical mob of each biome
  category, the genes, the family tree, a chart of the last 60 days, the
  day when each family split, and a prediction of the change to come
- 12 advancements named after the chapters of "On the Origin of Species"
- The Royal Society desk: put in the notebooks of two or more players, and
  each notebook gets the pages of the others, for XP
- A notebook that keeps the name of its owner, and that other players can
  read but not learn from
- The Naturalist villager, with the desk as its job site, and field notes and
  rare field notes that teach a family, a gene, or a species
- A study in about one village in three, with a desk, a lectern, and a chest
- Gene pools that all players in a world share
- Genes, families, perks, player families, inherited genes, and pressures in
  data packs

## Build

You need Java 21 or later to start Gradle. Gradle runs the build on Java 25,
and downloads Java 25 if it is not on the computer.

| Command | Result |
| ------- | ------ |
| `./gradlew build` | The mod file in `build/libs/`, after the game tests pass |
| `./gradlew runClientGameTest` | Starts the game, runs the client tests, and saves screenshots in `build/run/clientGameTest/screenshots/` |
| `./gradlew runClient` | Starts Minecraft with the mod |
| `./gradlew runServer` | Starts a server with the mod |

## Release

### Versions

The versions follow Semantic Versioning, with a stage at the end.

| Stage | Version | Example |
|---|---|---|
| Alpha | `0.<number>.0-alpha` for each finished milestone or part | `0.1.0-alpha` for milestone 1, `0.2.0-alpha` for milestone 2a |
| Beta | `0.<number>.0-beta` for each beta release | `0.6.0-beta` |
| Full release | `1.0.0`, then `1.<number>.0` for new features | `1.1.0` |
| Fix | Add 1 to the last number | `0.1.1-alpha` |

Modrinth and CurseForge show the stage from the version: alpha, beta, or
release. The Minecraft version is not in the mod version. The release pages
show it.

### Steps

1. Set `mod_version` in `gradle.properties`.
2. Commit the change.
3. Publish a GitHub release with the tag `v` and the version, for example
   `v0.1.0`. The text of the release becomes the changelog.

The `release` workflow then builds the mod. It uploads the mod file to
Modrinth, CurseForge, and the GitHub release. The workflow uses the
`MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` repository secrets.

## Support

If you like On the Origin of Spawns, you can support its development here.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/stivengjekaj)

## Licence

The mod is under the GPL-3.0-or-later licence. Each copy and fork must keep this licence and publish its source. See [LICENSE](LICENSE). This is not an official Minecraft product. Mojang and Microsoft do not
approve it, and it has no connection with them.
