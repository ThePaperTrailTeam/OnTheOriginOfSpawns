# Milestone 12: detail rules

This document gives the exact rules of [milestone-12.md](milestone-12.md):
the export, the poster, the seasons, the pool scope, and each compatible
mod.
All values are first drafts.

## The export

### Who can export

- The command is `/originofspawns export`. It needs permission level 2.
  In a single player world, the player always has it.
- The notebook button "Export the world" is on the first page (the
  Contents page), under the knowledge text. It sends the same request to
  the server. A read only copy of a notebook has no button.
  - A player with permission level 2 gets the export.
  - Another player gets the message: "An operator of the server can export
    the world."
- One export can run each 60 seconds in a world. A second request in that
  time gets the message: "An export is running. Try again in a minute."
- The export runs on a worker thread. It reads a copy of the pool history
  that the server thread makes at the start. The game does not stop.

### The folder

- The folder is `originofspawns-export/<world name>/` in the game folder.
  On a dedicated server, the game folder is the server folder.
- Characters that a file name cannot hold become `_`.
- A new export writes over the old files of the same world.
- At the end, the player gets a message with a link that opens the folder:
  "The export is ready: originofspawns-export/New World/".

| File | Content |
|---|---|
| `index.html` | The page. It loads the other files by relative paths |
| `style.css` | The look of the page |
| `export.js` | The code of the charts and the trees, with no library |
| `data.js` | The data, as `window.ORIGIN_EXPORT = {...};` |
| `faces/<species>.png` | The face icon of each species, 64 x 64 pixels |
| `poster.png` | The poster, 1920 x 1080 pixels |

- The data is in a script file, not a JSON file. A browser does not let a
  page read a JSON file from the disk, but it runs a script file.
- The page needs no internet. It loads no font, no script, and no image
  from a server.
- The face icons are the notebook faces, scaled 4 times with no smoothing.

### The export history

- The notebook keeps only 60 days of samples. The export needs more, so the
  world data keeps an export history from the first day of the world:
  - one sample of each pool each day, for the last 100 days,
  - one sample each 7 days for the older days, on the days that divide by
    7,
  - the first sample of each pool, always. This is "day 0" of the pool.
- A sample holds the frequency of each gene of the pool.
- The same history keeps the Red Queen meter and the lead of each arms
  race, one value for each day, with the same thinning.
- A local pool keeps its samples after it ends, so the export can show it.
- The history starts when this version first loads a world. An older world
  has no samples before that day, and its day 0 is that day.

### What the data holds

- The world name, the day of the export, and the version of the mod.
- The world seed is not in the export.
- For each species with genes:
  - the frequency of each gene in each pool at each day of the history. After
    day 100, the export keeps one value each 7 days for the older days,
  - the families: the major families, the minor families, and the hybrids,
    with the first day each reached tier 1,
  - the extinctions and the returns.
- The events of milestone 7, with day, kind, species, and place.
- The arms races of milestone 8, with the lead of each day.
- The Red Queen meter of each day.
- The boss fights: day, boss, lineage level, genes, and the result.
- The data holds no player name, unless the gamerule
  `originofspawns:names_in_export` is on. It is off by default. With the
  rule off, the page writes "a player" in place of each name.
- The rule acts on each player name in the data, also the names of the
  players that are not online. Today no entry of the world history holds a
  player name, so the rule changes nothing yet. It is for later entries.
- The data holds no position of a player. Local pools show their place,
  because a pool is not a player.

### The page layout

The page is one column, at most 1,100 pixels wide, with a light paper
background (#f4eedc) and dark brown text (#3b2a1a).

```
+------------------------------------------------------------+
| On the Origin of Spawns: New World            Day 214       |
| [Species] [History] [Arms races] [Bosses]                   |
+------------------------------------------------------------+
| Red Queen meter: scale image, value, state                  |
+------------------------------------------------------------+
| Species grid: 6 columns of face cards                       |
| +------+ +------+ +------+ +------+ +------+ +------+       |
| | face | | face | | face | | face | | face | | face |       |
| | name | | name | | name | | name | | name | | name |       |
| +------+ +------+ +------+ +------+ +------+ +------+       |
+------------------------------------------------------------+
| Species detail (opens under the grid on a click)            |
|  face 128 | name, main family, change score                 |
|  [Hot] [Cold] [Wet] [Temperate] [Nether] [End] tabs         |
|  line chart: the 5 genes with the highest frequency         |
|  family tree: major -> minor -> hybrid, first day of each   |
+------------------------------------------------------------+
| History: a time line of the events, newest first            |
+------------------------------------------------------------+
| Arms races: one row each, with a small lead chart           |
+------------------------------------------------------------+
| Bosses: one row each fight                                  |
+------------------------------------------------------------+
```

- The charts are SVG that `export.js` builds. The x axis is the day, and the
  y axis is the frequency, from 0% to 100%.
- A point on a chart shows the gene, the day, and the value when the mouse
  is on it.
- The colors of the gene lines come from the colors of the families in the
  notebook. [family-colors.md](family-colors.md) gives the color of each
  family. A family color with too little contrast on the paper (#f4eedc)
  becomes darker, to a contrast of 3 to 1 or more. Two lines of the same
  family use the same hue, one of them darker.
- The page works in a narrow window: the grid goes to 3 columns under 700
  pixels.

### The change score

- The change score of a species in one pool is the half sum of the
  differences of each gene frequency between day 0 and today:
  0.5 x sum of |today - day 0|, as a percent.
- The change score of a species is its highest score in any of its pools.
  This pool is the "main pool" of the species.
- Day 0 of a pool is its first sample in the export history. A local pool
  starts on the day it was founded.
- A species that went extinct and came back uses its pool of today.
- The main family of a species is the major family whose 2 genes have the
  highest sum of frequencies in the main pool. A tie takes the family that
  comes first in the gene table of the species.
- The main gene is the gene with the most rise since day 0 in the main
  pool. A tie takes the gene that comes first in the gene table.

### The beak pools of the finch

- The beak of the finch is not a gene, so the gene pools do not hold it.
  The export history also keeps the beak pools, with the same thinning:
  - each category beak pool, or the one global beak pool in the scope
    `global`,
  - the beak pool of each Galapagos isle, with the kind of the isle (main,
    rock, cactus, or scrub). An isle pool keeps its samples after the isle
    is gone.
- A sample holds the share of each beak.
- On the web page, the species detail of the finch has one more tab for
  each isle: "Isle 1, cactus". The tab shows a line chart of the beak
  shares, with the same rules as a gene chart. The category beak pools show
  in the tabs of their categories, under the gene chart.
- The beak lines use the beak colors of [family-colors.md](family-colors.md).
  The notebook has no beak colors.
- The change score of the finch also counts its beak pools, with the same
  formula. A beak pool can be the main pool of the finch.
- On the poster, the beak shows only if the room allows it. The finch plate
  has no extra line. When the main pool of the finch is a beak pool, the
  line of the main gene shows the beak with the most rise in its place:
  "Vampire Beak, 34%". In all other cases the poster shows no beak.
- The data holds the place of an isle pool as its isle number and kind, not
  as a position.

### The poster

- The poster is 1920 x 1080 pixels, in the style of a plate of a natural
  history book.
- It shows the 10 species with the highest change score. A tie goes to the
  name in alphabet order.
- A world with fewer than 10 species with genes shows the ones it has, and
  centers them.

```
x:    0                                                         1920
y: 0  +-----------------------------------------------------------+
      | outer frame, 24 px, double line                           |
  60  |        ON THE ORIGIN OF SPAWNS          (title, 56 px)     |
 130  |        New World, day 0 to day 214      (subtitle, 28 px)  |
 180  | +-------+ +-------+ +-------+ +-------+ +-------+          |
      | |  I    | |  II   | |  III  | |  IV   | |  V    |  row 1   |
      | | face  | | face  | | face  | | face  | | face  |          |
      | | name  | | name  | | name  | | name  | | name  |          |
      | | gene  | | gene  | | gene  | | gene  | | gene  |          |
      | |family | |family | |family | |family | |family |          |
 590  | +-------+ +-------+ +-------+ +-------+ +-------+          |
 610  | +-------+ +-------+ +-------+ +-------+ +-------+          |
      | |  VI   | |  VII  | |  VIII | |  IX   | |  X    |  row 2   |
1020  | +-------+ +-------+ +-------+ +-------+ +-------+          |
1040  |  Plate I. The ten species that changed the most. (20 px)   |
1080  +-----------------------------------------------------------+
```

- Each plate is 320 x 410 pixels. The gap between plates is 40 pixels. The
  5 plates of a row are 1,760 pixels wide, so the margin is 80 pixels on
  each side.
- In each plate, from the top:
  - the number in roman numerals, 24 px,
  - the face icon, 192 x 192 pixels (12 times the 16 pixel face), with no
    smoothing, centered,
  - the species name, 28 px,
  - the main gene: the gene with the most rise since day 0, and its
    frequency, 22 px: "Fuse Hiss, 61%",
  - the main family and its category, 20 px: "Stalker family, temperate".
- Colors: paper #f4eedc, ink #3b2a1a, frame lines #6f4d1b, plate frame
  #9c795a.
- The paper has a light noise of 3 values, so it is not one flat color.
- The text uses a pixel font that the mod draws with code. The export does
  not use the system fonts, so a server with no screen can make the poster.
- The font has capital letters of 5 x 7 cells, at scale 2 or more. A small
  letter shows as its capital. A text that is too long is cut, not made
  smaller.
- A species with genes and no face icon of this mod gets the gray face
  `face/other_mod.png`. Each species of the game with a pool has its own
  face icon.
- The code writes the PNG with `javax.imageio.ImageIO`, which works on a
  server with no screen.

## Seasons

### The hooks

- The mod reads the season by reflection. It has no compile dependency on a
  season mod, so the game starts with no season mod.
- At each death in the overworld, and when the notebook opens, the mod reads
  the season of the overworld. It keeps the value for 1,200 ticks.

| Mod | Mod id | Call | Values |
|---|---|---|---|
| Serene Seasons | `sereneseasons` | `sereneseasons.api.season.SeasonHelper.getSeasonState(level).getSeason()` | `SPRING`, `SUMMER`, `AUTUMN`, `WINTER` |
| Serene Seasons, tropical | `sereneseasons` | `SeasonHelper.getSeasonState(level).getTropicalSeason()` | `EARLY_DRY` to `LATE_WET`: dry or wet |
| Fabric Seasons | `seasons` | `io.github.lucaargolo.seasons.FabricSeasons.getCurrentSeason(level)` | `SPRING`, `SUMMER`, `FALL`, `WINTER` |

- Fabric Seasons has no build for 26.3. The code keeps its row, but no test
  checks it. The wiki writes "no build" for it.
- If both mods are present, Serene Seasons wins.
- If a call fails, the mod writes one warning to the log and reads no season
  again until the next world load.
- The class names and the calls come from the builds before 26.3. The
  compatibility test must check them in the 26.3 builds.

### The pressure

| Season | Categories | The death also counts for | Weight |
|---|---|---|---|
| Winter | Cold, temperate | `cold` | 0.5 |
| Summer | Hot, temperate | `heat` | 0.5 |
| Tropical dry season (Serene Seasons only) | Hot | `dry` | 0.5 |
| Spring, autumn | All | Nothing more | |

- The extra count adds to the normal pressures of the death. It does not
  take the place of one.
- The Nether and the End have no seasons.
- Weight 0.5 keeps the season smaller than a real cold or heat death.

### The notebook

- The prediction names the season when the season changes the main
  direction of a pool:
  "In winter, the zombies of the temperate biomes move toward: resist cold."
- The first page shows the day and the season under the export button:
  "Day 214, winter (Serene Seasons)".
- With no season mod, the notebook shows no season.

## The pool scope

### The option

- The server option file is `config/originofspawns.properties`. The client
  file `config/originofspawns-client.properties` stays as it is.
- The key is `pool_scope`.

| Value | Pools | Gene flow | Local pools | Events of milestone 7 |
|---|---|---|---|---|
| `per_category` | One pool for each species and biome category. The default | On | On | All |
| `global` | One pool for each species in all dimensions | Off | Off | Bottleneck, drift, mass extinction, and radiation. No founder effect and no invasion |

- A wrong value writes a warning to the log and uses `per_category`.
- In `global`, a mob of the Nether and a mob of the overworld use the same
  pool. The category of a death still sets the category pressures, for
  example `cold` and the seasons.
- In `global`, the Galapagos isles of milestone 9 have no local pools for
  the zombie and the spider. They use the global pool.
- The finch beak pools are an exception. The 6 category beak pools of the
  finch merge into one global beak pool, by the rules of "The change". The
  beak pools of the Galapagos isles stay, with no gene flow, because the
  Vampire Beak lives only there. Without them, the Vampire Finch is lost.

### The change

- The mod writes the scope of each world into its world data.
- When the option and the world data do not agree at world load, the mod
  changes the pools, then writes the new scope.
- From `per_category` to `global`:
  - The weight of each category pool is its deaths in the last 3 days,
    plus 1, so a pool with no deaths still counts. The world keeps only 3
    days of deaths.
  - The frequency of each gene is the weighted mean of its frequencies in
    the category pools.
  - The mod saves a copy of the category pools in the world data.
  - The local pools end.
- From `global` to `per_category`:
  - If a saved copy exists, each category pool is the mean of its saved
    copy and the global pool, 50% each.
  - If no copy exists, each category pool starts as a copy of the global
    pool.
- The kill counts, the extinction counts, and the event timers start
  again from 0 after a change.
- The log gets one line: "Pool scope: per_category to global, 74 species
  merged."

## Compatibility

### Test list

The compatibility test loads each mod with this mod in a client and in a
dedicated server, and plays the checks in the table. The mods need a 26.3
build. A mod with no 26.3 build gets the note "no build" in the wiki.

| Mod | What to check |
|---|---|
| Sodium | Gene marks, gene models, glow parts, parasite specks, and the faded marks draw with no error |
| Lithium | The changed AI goals act: the creeper flee, the siege goals, the kin help, and the mate pick |
| Iris | With a shader pack and with none: the glow parts glow, and the baked textures show |
| Jade | The panel (see "Jade") |
| AppleSkin | The food values show the perk changes (see "AppleSkin") |
| Mod Menu | The configuration screen (see "Mod Menu") |
| REI | The recipes and the info pages (see "REI") |
| EMI | No build for 26.x. No plugin |
| Serene Seasons | The mod reads the season (see "Seasons") |
| Fabric Seasons | No build for 26.3. No check |

- Each conflict gets an issue, a fix, and a gametest where a gametest can
  see it.
- The fix goes into this mod. This mod does not change the other mod.

### Jade

- When Jade is present, this mod adds a Jade entity provider. The mob info
  shows in the Jade panel, under the vanilla health line.
- The own panel of this mod (`MobInfoHud`) does not draw while Jade is
  present. The mode key still changes the mode, and the mode also acts on
  the Jade lines.
- The Jade lines:
  1. The family and its kind, as in the own panel: "Stalker family (Major
     family)".
  2. The genes, at most 4, then "+2 more".
  3. The parasite, if the mob has one: "Parasite: Warble Fly".
  4. The vestigial marks: "Vestigial: Fuse Hiss", in gray.
  5. For a boss: the world gene, in gold.
- The lines show only what the player knows. An unknown gene shows as "?",
  as in the own panel.
- The Jade configuration screen has the entry "Origin of Spawns: mob info",
  on by default.
- The display gene rule of milestone 8 (the panel at 48 blocks) uses the
  Jade range when Jade is present.

### AppleSkin

- AppleSkin shows the food values from the food components. The perks
  Ruminant, Carnivore, and Tough stomach change food in this mod.
- The check: the AppleSkin values in the tooltip and on the hunger bar equal
  the food that the player gets with the perk.
- If they do not agree, this mod sends its values through the AppleSkin
  food values event, when AppleSkin is present.
- Ruminant grass and leaves are not food items. AppleSkin shows nothing for
  them. That is correct.

### Mod Menu

- The Mod Menu entry has the mod icon and the description of
  `fabric.mod.json`.
- The configuration button opens a screen with these rows:

| Row | Kind | File | Note |
|---|---|---|---|
| Mob info | Off, notebook, always | Client file | As the mode key: `I`, or `J` when Iris is present |
| Pool scope | Per category, global | Server file | Shows "Takes effect at the next world load" |

- Iris opens its shader pack screen with `I`. So the default mode key is `J`
  when Iris is present. A player can change the key in the vanilla controls
  screen.
- In a world on a server, the pool scope row is gray and shows the text
  "The server file of the server sets the pool scope." The client cannot
  read the value of the server file. Only the server file changes it.
- The gamerules are not on this screen. The screen shows one line: "The
  gamerules of the mod are in the vanilla Edit Game Rules screen."

### REI

- EMI has no build for 26.x, so only REI gets a plugin. When EMI has a 26.x
  build, it gets the same categories and info pages.
- REI shows the vanilla crafting recipes of the mod with no code: the desk,
  the specimen jar, the display case, the sequencer, and the lab.
- The plugin adds these custom categories. Each category is a display only,
  with no transfer of items.

| Category | Inputs | Output | Text |
|---|---|---|---|
| Sequencer | A fossil, a full specimen jar, or a mob drop with genes, and 1 redstone dust | A fossil or a jar: the same item, sequenced. A mob drop: no item. The notebook gets the gene pages | "30 seconds. Jars and fossils come back." |
| Lab: revive | A fossil and 8 emeralds | A revived spawn egg | "5 minutes. The fossil stays." |
| Lab: restore | A lost fossil, a nether star, and 8 emeralds | Each gene of the fossil at 20% or more in its pool | "Off when the gamerule lab_revival is off." |

- Each item of the mod gets an info page: the specimen jar, the display
  case, the fossils, the Beagle Notebook, the field notes, the rare field
  notes, and the finch spawn egg. The text comes from the language file.
- The Beagle compass gets no info page. It is a vanilla compass with a name
  and a target, not an item of the mod.
- A plugin loads only when its mod is present, by the entry point
  `rei_client` in `fabric.mod.json`.

### Mobs of other mods

- A mob of another mod gets no genes, no parasite, and no kin group.
- A data pack can give it genes, as `docs/data-packs.md` says. Then it also
  gets kin groups.
- A data pack can also give its species a parasite kind, with a data pack
  field. The Engine adds this field and describes it in
  `docs/data-packs.md`. With no such field, the mob gets no parasite.
- The export and the poster show such a species with a gray face, because
  the mod has no face icon for it.
