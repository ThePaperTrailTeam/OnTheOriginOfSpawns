# Beta play plan

This document is the play plan of the beta stage. Gametests show that the
code does what the design says. This plan shows that the mod plays well: a
player sees the change, understands it, and wants to go on.

A tester plays each scenario in a survival world and fills in a report.
All times are first drafts. The first round of play sets them.

## Rules for each scenario

- Play in survival mode, on Hard, unless the scenario says another
  difficulty. Hard makes selection 1.5 times faster than Normal.
- Use the mod jar of the release under test, with no other mods, unless the
  scenario says so.
- Commands: the tester uses a command only to move time forward. The only
  allowed command is `/time add 24000`, one day at a time, so that each dawn
  step runs. The tester does not use `/time set`.
- Exceptions:
  - The scenarios of milestone 0 test the debug commands.
  - After the end of a scenario, the tester can read a pool with
    `/originofspawns pool get <species> <category>` to check the pass rule.
    The tester never uses `pool set`.
- The gamerules stay at their defaults, unless the scenario says so. A
  scenario that changes a gamerule does it before the first step.
- The tester does not read the wiki or the design files before a scenario.
  The tester uses only what the game shows.
- One in-game day is 20 minutes of real time.

## The report

Each scenario gets one report, as a GitHub issue with the label `playtest`.

| Field | Content |
|---|---|
| Scenario | The id, for example P1.2 |
| Release | The mod version and the Minecraft version |
| Time | The real time that the scenario took |
| Notice | The in-game day and the moment when the tester first noticed the change, in the tester's own words |
| Source | What showed the change first: the mob, the chat, the notebook, or the mob info panel |
| Pass | Yes or no, by the pass rule |
| Feel | 1 to 5: 1 is "I did not care", 5 is "I wanted to play on" |
| Confusion | Each moment when the tester did not understand what happened |
| Bugs | Each fault, with steps |

- A scenario passes only when the pass rule passes and the feel is 3 or more.
- A feel of 2 or less is a design issue, also when the pass rule passes.
- Two testers play each scenario that has a feel rule. The lead reads both.

## Gametest marks

Each scenario has one of these marks:

- **Auto**: a gametest can check the pass rule. The name of the test that
  covers it now, or "new", follows the mark.
- **Part**: a gametest can check the mechanics, but not the notice moment or
  the feel. A person must still play it.
- **Manual**: only a person can check it.

The feel and the notice moment are never automatic. A scenario marked
"Auto" still needs one play by a person in each beta round. After that,
the gametest runs it in each build.

## Seed types

The scenarios ask for a kind of world, not one seed, so that the plan
does not depend on one world generator.

| Seed type | What the tester looks for at the start |
|---|---|
| Plains start | Spawn in plains or a meadow, with a village in 500 blocks |
| Desert start | A desert in 300 blocks of the spawn, with a desert village or a desert pyramid |
| Cold start | A snowy biome in 300 blocks of the spawn |
| Mixed start | At least 3 categories in 500 blocks: hot, cold, and temperate |
| Ocean start | A deep ocean in 500 blocks, for the Galapagos and the Beagle |

- The tester makes new worlds until one fits. The tester writes the seed in
  the report, so a second tester can play the same world.

## Milestone 0: Setup

### P0.1 The pools survive a restart

- Setup: any seed type. Commands allowed: `pool get`.
- Steps:
  1. Play 2 nights. Kill at least 30 zombies with a sword.
  2. Read the zombie pool of the category with `pool get`. Write it down.
  3. Save and quit. Open the world again.
  4. Read the pool again.
- Notice: the numbers are the same after the restart.
- Time: 50 minutes.
- Pass: each frequency is the same to 3 decimals.
- Gametest: **Auto** (SaveCompatibilityTest, GenePoolsTest).

### P0.2 A data pack gene loads

- Setup: any seed type. A test data pack that adds one zombie gene with a
  clear mark. Commands allowed: `pool get`.
- Steps: open the world with the data pack. Play 1 night.
- Notice: the gene shows in `pool get` and in the notebook gene list.
- Time: 25 minutes.
- Pass: the gene is in the pool and in the notebook. The log has no error.
- Gametest: **Auto** (DefinitionTest).

## Milestone 1: Core loop with zombies

### P1.1 Fire makes fireproof zombies

- Setup: Plains start. No other mods.
- Steps:
  1. Pick up the Beagle Notebook (the first start gives it).
  2. Each night, kill zombies with fire only: flint and steel, lava, and a
     Fire Aspect sword when the tester has one.
  3. Each morning, open the zombie page of the notebook.
  4. Go on until the notice, or for 8 nights at most.
- Notice: the tester sees zombies with the Cinder mark that walk through fire
  and set the tester on fire. The tester notices it on the mob before the
  notebook shows it.
- Time: 2 to 3 hours.
- Pass:
  - The Cinder frequency rises by 10 points or more in the temperate pool.
  - The tester names the mob as the first source of the notice.
  - The tester changes the way they fight because of it, for example with
    water or a bow.
- Gametest: **Part** (SelectionTest checks the rise). The notice and the
  change of play are manual.

### P1.2 Arrows make armored zombies

- Setup: Plains start.
- Steps: the same as P1.1, but kill with a bow only.
- Notice: zombies with the Ironhide mark take more arrows and do not get
  knocked back.
- Time: 2 to 3 hours.
- Pass: Ironhide rises by 10 points or more, and the tester notices the
  armored zombies.
- Gametest: **Part** (SelectionTest).

### P1.3 The rain hurts the fire zombies

- Setup: the world of P1.1 after its pass. Wait for rain (fast-forward).
- Steps: watch the Cinder zombies in the rain at night.
- Notice: the Cinder zombies take damage in the rain and die faster.
- Time: 30 minutes.
- Pass: the tester sees the downside of the gene with no help, and writes
  it in their own words.
- Gametest: **Part** (GeneEffectsTest checks the damage). The read of the
  downside is manual.

## Milestone 2: All hostile and neutral mobs

### P2.1 A zombie family at tier 3

- Setup: Plains start, Hard.
- Steps: fight zombies in one style for 5 nights, as in P1.1 or P1.2.
  Look at the mob info panel of each zombie that comes near.
- Notice: the panel shows a family name, and a tier 3 zombie looks and
  fights in a clearly different way.
- Time: 2 hours.
- Pass: the tester meets a zombie with a tier 2 or tier 3 family, and can
  say what its family does after one fight.
- Gametest: **Part** (FamilyTest).

### P2.2 Husks and drowned go their own way

- Setup: Desert start with a river or an ocean near.
- Steps: kill husks by day with melee, and drowned in water with a trident
  or a bow, for 5 days.
- Notice: the husks and the drowned show their own marks, not zombie marks.
- Time: 2 hours.
- Pass: the tester sees at least 2 different families across the two
  species.
- Gametest: **Part** (HuskDrownedWorldClientTest).

### P2.3 Each hostile species has a look

- Setup: Mixed start. Nether access from day 3.
- Steps: play a normal survival game for 7 days. Visit the Nether.
- Notice: the tester sees genes on at least 8 species with no notebook.
- Time: 2.5 hours.
- Pass:
  - The tester can tell a gene mob from a vanilla-looking mob at 8 blocks
    for at least 8 species.
  - No mark looks like a bug: a flat block of color, a texture that
    flickers, or a part that floats.
- Gametest: **Part** (GeneTextureClientTest, the effects tests). The look
  is manual.

### P2.4 The neutral mobs fight back with genes

- Setup: Cold start with wolves, goats, and polar bears in range.
- Steps: hit 5 neutral mobs of each species. Watch their genes in a fight.
- Notice: the genes of the neutral mobs change the fight, for example a
  goat that rams farther.
- Time: 40 minutes.
- Pass: the tester sees the effect of a gene on at least 3 neutral species.
- Gametest: **Auto** (WolfEffectsTest, GoatEffectsTest,
  PolarBearEffectsTest) for the effects. The notice is manual.

### P2.5 Gene flow and extinction

- Setup: Mixed start, Hard.
- Steps:
  1. Kill zombies in the cold biomes only, with fire, for 5 nights.
  2. Go to the temperate biomes. Look at the zombies there.
  3. Then kill all zombies in one category, for as long as it takes.
- Notice: the temperate zombies show some Cinder from the cold biomes. Then
  the chat says that the zombies of one category are rare, then extinct.
- Time: 4 hours.
- Pass: the flow shows in the notebook. The extinct category has no zombie
  spawns for 5 days. The tester understands why.
- Gametest: **Auto** (ExtinctionTest, GenePoolsTest) for the mechanics.
  The notice is manual.

## Milestone 3: Player perks and classes

### P3.1 Pick a family and grow it

- Setup: Plains start. A new player profile.
- Steps:
  1. Read the first start pages. Pick Warriors and the Darwin school.
  2. Fight in melee for 3 nights.
- Notice: the inherited gene shows its tier progress, and tier 2 comes.
- Time: 1.5 hours.
- Pass: the tester reaches tier 2 of the inherited gene, and feels the
  melee damage rise.
- Gametest: **Part** (PlayerEvolutionTest).

### P3.2 A perk and its cost

- Setup: the world of P3.1.
- Steps: open a perk slot by knowledge. Pick a perk with a clear cost, for
  example Lean frame. Play 1 night.
- Notice: the tester feels both the gain and the cost in play.
- Time: 30 minutes.
- Pass: the tester names the gain and the cost from play, not from the
  text.
- Gametest: **Auto** (PlayerPerksTest) for the effect. The feel is manual.

### P3.3 The mobs answer the class

- Setup: Plains start. Pick Fabers. Build a wall and shoot from it.
- Steps: play 6 nights from a wall or a tower.
- Notice: the mobs grow genes that answer the tower: armor against arrows,
  climbing, or blasts.
- Time: 2.5 hours.
- Pass: a gene that counters `projectile` rises by 10 points or more, and
  the tester sees the answer at the wall.
- Gametest: **Part** (PlayerPressureTest).

### P3.4 Lamarck against Darwin

- Setup: two worlds, same seed. One with Lamarck, one with Darwin.
- Steps: play 2 hours in each with the same perk plan.
- Notice: Lamarck perks grow slowly, and Darwin perks act at once.
- Time: 4 hours.
- Pass: the tester can say which school they like and why. Both get a feel
  of 3 or more.
- Gametest: **Manual**.

### P3.5 Epigenetics

- Setup: Desert start.
- Steps: live 3 hours of play in the desert.
- Notice: the notebook shows the hot buff, and fire hurts less.
- Time: 3 hours, or a part of another hot scenario.
- Pass: the buff comes, and the tester notices the message.
- Gametest: **Auto** (EpigeneticsTest).

## Milestone 4: Full notebook

### P4.1 The notebook tells the story

- Setup: the world of P1.1 after its pass.
- Steps: open each chapter and tab: Contents, Species, Genes, Families,
  History, Tree, and Records.
- Notice: the History chart shows the Cinder line go up on the days of the
  fire fights.
- Time: 20 minutes.
- Pass:
  - The tester finds the change in 3 clicks or fewer from the Contents.
  - The prediction names the right pressure.
  - The sketch shows the typical mob with the right marks.
- Gametest: **Part** (NotebookClientTest, NotebookHistoryTest).

### P4.2 The book at small and large sizes

- Setup: any world with a full notebook.
- Steps: open the notebook at GUI scale 1, 2, 3, and auto, in a window of
  854 x 480 and in full screen.
- Notice: nothing. The book keeps its look.
- Time: 15 minutes.
- Pass: no text leaves its page. No ribbon covers text.
- Gametest: **Auto** (NotebookClientTest, new cases for each scale).

## Milestone 5: Multiplayer and the Royal Society

### P5.1 Share notebooks at the desk

- Setup: a server with 2 players. Plains start.
- Steps:
  1. Each player studies different species for 2 nights.
  2. Find the Naturalist house in a village. Put both notebooks in the desk.
     Press Share.
- Notice: the desk shows the count of new pages for each notebook.
- Time: 1 hour.
- Pass: each notebook gets the pages of the other, and the XP cost is clear
  before the share.
- Gametest: **Auto** (RoyalSocietyDeskTest, MultiplayerTest).

## Milestone 6: Breeding, habitats, villages, and bosses

### P6.1 Breed a line

- Setup: Plains start. Sheep near the spawn.
- Steps:
  1. Breed sheep for 4 generations. Pick the parents by the trait that the
     tester likes, for example Dense Fleece.
  2. Put a name tag on a generation 2 sheep.
- Notice: the trait shows on more lambs in each generation.
- Time: 1.5 hours.
- Pass: the Pedigree tab shows the line, and the share of the trait rises
  over 3 generations.
- Gametest: **Auto** (BreedingTest, PedigreeTest) for the inheritance.
  The feel is manual.

### P6.2 The wild changes with no player

- Setup: Cold start.
- Steps: play far from one cold biome for 10 days. The tester can fast-forward.
  Then go back and look at its wild animals.
- Notice: the wild animals show habitat genes, for example thick fur in the
  snow.
- Time: 1 hour.
- Pass: a habitat gene of the cold pool rises by 5 points or more with no
  kills by players.
- Gametest: **Auto** (WildEffectsTest, HabitatSocialTest).

### P6.3 Villagers and the zombie villager

- Setup: Plains start with a village.
- Steps: trade with the villagers for 5 days. Let a zombie turn one
  villager, then cure it.
- Notice: the cured villager keeps its genes and its look.
- Time: 1.5 hours.
- Pass: the tester sees the villager genes on the trades or on the look,
  and the cure keeps them.
- Gametest: **Auto** (VillagerEffectsTest, TraderEffectsTest).

### P6.4 A boss comes back stronger

- Setup: a world with the End open, or with a wither setup. Normal.
- Steps: defeat the wither 2 times. Fight it a third time.
- Notice: the third wither has gene marks and names, and its fight is
  harder in a way that fits how the tester fought.
- Time: 2 hours.
- Pass: the Lineage tab shows 3 fights, and the tester names one new thing
  the wither does.
- Gametest: **Auto** (LineageTest, BossEffectsTest) for the genes.
  The feel is manual.

### P6.5 Hybrids at a border

- Setup: Mixed start, at a border of hot and cold biomes.
- Steps: kill zombies at the border for 3 nights.
- Notice: some zombies carry marks of both sides.
- Time: 1 hour.
- Pass: the tester sees a hybrid family in the mob info panel.
- Gametest: **Auto** (HybridTest).

## Milestone 7: Population genetics

### P7.1 A bottleneck

- Setup: Desert start. Hard.
- Steps: kill husks in the hot biomes at the highest rate the tester can,
  until the chat says "few, and all alike".
- Notice: the chat message, then husks that look alike.
- Time: 2 hours.
- Pass: the message comes, the marker shows on the species page, and the
  tester sees the same marks on most husks.
- Gametest: **Auto** (BottleneckTest).

### P7.2 Founders through a portal

- Setup: Mixed start. A Nether portal in the cold biomes and one in the hot
  biomes.
- Steps: lead 3 cold zombies through the Nether to the hot biomes.
- Notice: the chat says "3 zombies found a new population here", and the
  zombies near that place carry cold genes.
- Time: 1 hour.
- Pass: the founder pool shows in the notebook with its place.
- Gametest: **Auto** (FounderTest, LocalPoolsTest).

### P7.3 An invasion

- Setup: the world of P7.2.
- Steps: let the founder pool grow. Fast-forward 10 days, one day at a time.
- Notice: the invasion message, and the radius line in the notebook.
- Time: 1.5 hours.
- Pass: the invasion ends in a win or a fail, and the World history shows it.
- Gametest: **Auto** (InvasionTest).

### P7.4 Drift in a quiet place

- Setup: any seed type. A category where the tester does not go.
- Steps: fast-forward 15 days.
- Notice: the prediction of that category says "Drifting".
- Time: 30 minutes.
- Pass: the prediction shows drift. The tester understands that nothing
  pushes the change.
- Gametest: **Auto** (DriftTest). The understanding is manual.

### P7.5 Mass extinction and radiation

- Setup: a world of day 30 or more. The gamerule
  `originofspawns:mass_extinction` stays on. Kill a wither to force the
  trigger with its 25% chance, or play on until the random strike.
- Steps: after the strike, play 10 days in the struck category.
- Notice: the chat message, the bare mobs, then new forms in the radiation.
- Time: 3 hours.
- Pass: a family reaches tier 3 in the radiation, and the World history
  tells the story in order.
- Gametest: **Auto** (MassExtinctionTest, WorldHistoryTest).

## Milestone 8: Species against species

### P8.1 An arms race

- Setup: Cold start with wolves and skeletons.
- Steps: tame no wolf. Watch the wild wolves and skeletons for 5 nights.
  The tester can fast-forward between nights.
- Notice: the chat message "An arms race starts", then skeletons with genes
  that answer wolves.
- Time: 2 hours.
- Pass: the race shows on the Arms races page, with a lead chart that moves.
- Gametest: **Auto** (new: ArmsRaceTest).

### P8.2 Kin defend kin

- Setup: Plains start.
- Steps: hit a zombie from a pure pack of one family. Then hit a zombie of a
  mixed group.
- Notice: the pure pack turns on the tester. The mixed group does not.
- Time: 30 minutes.
- Pass: the tester feels the difference and changes how they pull mobs.
- Gametest: **Part** (new: KinHelpTest).

### P8.3 Bright mobs in quiet lands

- Setup: Mixed start. One category that the tester never visits.
- Steps: fast-forward 20 days. Then visit that category and a category
  where the tester hunts with a bow.
- Notice: more display marks in the quiet category.
- Time: 1 hour.
- Pass: the display genes are higher in the quiet category, and the tester
  sees it on the mobs.
- Gametest: **Auto** (new: DisplayGeneTest).

### P8.4 A parasite in the farm

- Setup: Plains start. A cow farm of 30 cows in a 6 x 6 pen.
- Steps: keep the farm for 3 days. Then cure the cows with milk.
- Notice: gray specks on cows, slow cows, and less leather.
- Time: 1.5 hours.
- Pass: the parasite shows, the drops fall, and the milk cure works. The
  tester decides to change the farm.
- Gametest: **Auto** (new: ParasiteTest) for the spread and the cure.

### P8.5 A vestigial mark

- Setup: the world of P1.1. Stop the fire kills.
- Steps: kill with a bow only for 10 nights, until Cinder falls under 5%.
- Notice: some zombies show a faint Cinder mark, and the panel says
  "Vestigial".
- Time: 3.5 hours.
- Pass: the faded mark shows. The tester understands that it is an old
  trait.
- Gametest: **Auto** (new: VestigialTest) for the state.

### P8.6 A mimic

- Setup: Plains start. Rabbits and cats in range.
- Steps: watch foxes and wolves near rabbits with Cat Ears.
- Notice: the foxes and wolves do not chase those rabbits.
- Time: 40 minutes.
- Pass: the tester sees it and connects it to the cat ears.
- Gametest: **Auto** (RabbitEffectsTest) for the effect.

## Milestone 9: The Galapagos

### P9.1 Find the Beagle and sail

- Setup: Ocean start.
- Steps: find the Beagle wreck. Read the first notebook. Follow the compass
  to the Galapagos.
- Notice: the 3 Darwin pages, then the first sight of the isles.
- Time: 1.5 hours.
- Pass: the tester reaches the isles with no help, and wants to explore.
- Gametest: **Part** (structure placement in a new test). The trip is
  manual.

### P9.2 Six beaks

- Setup: the world of P9.1.
- Steps: visit each isle. Look at the finches. Then find finches in the
  mainland biomes.
- Notice: each isle has its own beaks. The plate fills.
- Time: 2.5 hours.
- Pass: the tester fills 6 of 6 beaks and gets "Variation in a Natural
  State".
- Gametest: **Part** (beak pools in a new test). The collection is manual.

## Milestone 10: Fossils

### P10.1 Dig up the past

- Setup: Desert start. A world of day 30 or more.
- Steps: brush suspicious sand at a desert pyramid and in new fossil beds.
  Read the hover text. Open the Fossils ribbon.
- Notice: a fossil of a zombie family that the tester fought on an early
  day.
- Time: 1.5 hours.
- Pass: the tester finds 3 or more fossils, and one of them tells a story
  that the tester remembers.
- Gametest: **Part** (fossil loot in a new test). The story is manual.

### P10.2 Sequence and revive

- Setup: the world of P10.1, with a nether star.
- Steps: craft the sequencer and the lab. Read a fossil. Revive it.
- Notice: the genes of the fossil show, and a revived mob walks out with
  old marks.
- Time: 1.5 hours.
- Pass: each step is clear from the GUI with no wiki. The revived mob
  matches its fossil.
- Gametest: **Auto** (new: SequencerTest, LabTest) for the item flow.

### P10.3 Fill the museum

- Setup: Plains start with a museum village.
- Steps: put fossils and jars in the cases. Make one set.
- Notice: the curator trades change, and the set gives the advancement.
- Time: 2 hours.
- Pass: the tester understands what a set is from the game alone.
- Gametest: **Part** (gallery count in a new test).

## Milestone 11: End game

### P11.1 The dragon reads the world

- Setup: a world where the players kill mostly with bows for 7 days.
- Steps: fight the ender dragon a second time, after its first defeat.
- Notice: the message "The dragon reads the world", and Arrow Scales on the
  boss bar.
- Time: 1.5 hours.
- Pass: the world gene matches the main pressure. The tester sees the link
  to their own way of play.
- Gametest: **Auto** (new: BossWorldGeneTest).

### P11.2 A complete species

- Setup: a long world with a full notebook of one species.
- Steps: record the last gene of a species.
- Notice: the gold frame, "Recapitulation", and the last perk tier.
- Time: depends on the world. Use a world from earlier scenarios.
- Pass: the tester finds the 3 new perks with no help.
- Gametest: **Auto** (new: CompleteSpeciesTest).

### P11.3 The Red Queen

- Setup: Plains start, Hard.
- Steps: play 10 days. Kill many strong mobs for 5 days, then die often for
  5 days.
- Notice: the scale on the Contents page tilts to the players, then to the
  mobs.
- Time: 3.5 hours.
- Pass: the meter moves the right way in each half, and the tester can say
  why from the page.
- Gametest: **Auto** (new: RedQueenTest) for the value.

### P11.4 Lineage mode

- Setup: a new hardcore world with lineage mode on.
- Steps: play until the player dies 3 times.
- Notice: the offspring message, the kept perks, and the Family Tree.
- Time: 3 hours.
- Pass: each death continues the line, and the third death ends it when no
  perk stays. The tester wants to try again.
- Gametest: **Part** (new: LineageModeTest). The feel is manual.

## Milestone 12: Sharing and compatibility

### P12.1 Export the world

- Setup: a world of day 50 or more from earlier scenarios.
- Steps: press "Export the world" in the notebook. Open `index.html` in a
  browser with no internet. Open `poster.png`.
- Notice: the story of the world on one page.
- Time: 20 minutes.
- Pass: the page works offline. The poster shows the 10 species that
  changed most. No player name shows.
- Gametest: **Part** (new: ExportTest checks the files). The look is manual.

### P12.2 Seasons

- Setup: the mod with Serene Seasons, and then with Fabric Seasons, if each
  has a 26.3 build.
- Steps: play one winter in a temperate biome.
- Notice: the prediction says "In winter".
- Time: 2 hours for each mod.
- Pass: the season shows, and cold genes rise in winter.
- Gametest: **Manual**. The test needs the other mod.

### P12.3 Global pool scope

- Setup: a server with `pool_scope=global`.
- Steps: play 5 days.
- Notice: the evolution is faster and the same in all places.
- Time: 1.5 hours.
- Pass: one pool for each species, no local pools, and no error in the log.
- Gametest: **Auto** (new: PoolScopeTest).

### P12.4 A Fabric pack

- Setup: the mod with Sodium, Lithium, Iris, Jade, AppleSkin, Mod Menu, REI,
  and EMI.
- Steps: play 1 night. Look at mobs with genes. Open the Jade panel, the Mod
  Menu screen, and the recipes in REI and EMI.
- Notice: nothing breaks. The mob info shows in Jade.
- Time: 1 hour, then 30 minutes with a shader pack.
- Pass: the checks of [milestone-12-details.md](milestone-12-details.md)
  pass. The log has no error from this mod.
- Gametest: **Manual**. The other mods are not in the test run.

## The first hour

This scenario is for a tester who has never played the mod and has not read
the wiki. A second person watches and takes notes. The watcher does not
help.

- Setup: Plains start, Normal. The mod alone.
- Steps: the tester plays a normal survival game for 1 hour. The tester says
  aloud what they think when a thing surprises them.
- The watcher writes the time of each of these moments:

| Moment | Target time | Must happen |
|---|---|---|
| Opens the notebook for the first time | 0 to 2 minutes | Yes |
| Picks the inherited gene and the school | 0 to 5 minutes | Yes |
| Sees the first gene mark on a mob and says it is not vanilla | First night | Yes |
| Opens the mob info panel or the species page for that mob | First night | Yes |
| Understands that the mobs change because of how the player fights | 45 to 60 minutes | Yes |
| Gets the first advancement of the mod | First night | No |
| Asks "what does this gene do" and finds the answer in the game | First hour | No |

- Pass:
  - Each "Yes" moment comes by its target time.
  - The tester can say in one sentence what the mod does, at the end.
  - The feel is 3 or more.
  - The tester did not stop to search the web.
- Fail signs: the tester closes the first start pages and does not come
  back. The tester thinks a gene mark is a texture bug. The tester does not
  find the notebook.
- Gametest: **Manual**.

## The server

This scenario plays the mod with 3 players of different families on one
server, as players use it.

- Setup: a dedicated server, Plains start with a village, Hard. 3 players:
  - Player A: Warriors, Darwin. Fights in melee.
  - Player B: Fabers, Lamarck. Builds and shoots from walls.
  - Player C: Wayfarers, Darwin. Explores and runs past the mobs.
- Steps:
  1. Each player plays in their own style for 5 nights, mostly in the same
     temperate category.
  2. On day 3, they share their notebooks at the Royal Society desk.
  3. On day 6, they fight together at night in one place.
  4. On day 7, they compare the notebook pages and the Red Queen meter.
- Notice: the zombies of the temperate biomes get a mix of answers: armor
  against blades, climbers against walls, and fast chasers against runners.
  The players see that their styles pull the same pool in different ways.
- Time: 3 hours.
- Pass:
  - Each of the 3 players meets mobs that answer their own style.
  - The mob info panel and the notebook agree for all 3 players.
  - Each player keeps their own perks, and all players share the pools.
  - The server tick time stays under 50 ms on average with 3 players and
    the mod. Use the vanilla debug screen.
  - The log has no error and no desync.
- Gametest: **Part** (MultiplayerTest, TickCostTest). The mix of answers
  and the feel are manual.

## Summary

| Id | Scenario | Time | Gametest |
|---|---|---|---|
| P0.1 | The pools survive a restart | 50 min | Auto |
| P0.2 | A data pack gene loads | 25 min | Auto |
| P1.1 | Fire makes fireproof zombies | 2 to 3 h | Part |
| P1.2 | Arrows make armored zombies | 2 to 3 h | Part |
| P1.3 | The rain hurts the fire zombies | 30 min | Part |
| P2.1 | A zombie family at tier 3 | 2 h | Part |
| P2.2 | Husks and drowned go their own way | 2 h | Part |
| P2.3 | Each hostile species has a look | 2.5 h | Part |
| P2.4 | The neutral mobs fight back with genes | 40 min | Auto |
| P2.5 | Gene flow and extinction | 4 h | Auto |
| P3.1 | Pick a family and grow it | 1.5 h | Part |
| P3.2 | A perk and its cost | 30 min | Auto |
| P3.3 | The mobs answer the class | 2.5 h | Part |
| P3.4 | Lamarck against Darwin | 4 h | Manual |
| P3.5 | Epigenetics | 3 h | Auto |
| P4.1 | The notebook tells the story | 20 min | Part |
| P4.2 | The book at small and large sizes | 15 min | Auto |
| P5.1 | Share notebooks at the desk | 1 h | Auto |
| P6.1 | Breed a line | 1.5 h | Auto |
| P6.2 | The wild changes with no player | 1 h | Auto |
| P6.3 | Villagers and the zombie villager | 1.5 h | Auto |
| P6.4 | A boss comes back stronger | 2 h | Auto |
| P6.5 | Hybrids at a border | 1 h | Auto |
| P7.1 | A bottleneck | 2 h | Auto |
| P7.2 | Founders through a portal | 1 h | Auto |
| P7.3 | An invasion | 1.5 h | Auto |
| P7.4 | Drift in a quiet place | 30 min | Auto |
| P7.5 | Mass extinction and radiation | 3 h | Auto |
| P8.1 | An arms race | 2 h | Auto, new |
| P8.2 | Kin defend kin | 30 min | Part, new |
| P8.3 | Bright mobs in quiet lands | 1 h | Auto, new |
| P8.4 | A parasite in the farm | 1.5 h | Auto, new |
| P8.5 | A vestigial mark | 3.5 h | Auto, new |
| P8.6 | A mimic | 40 min | Auto |
| P9.1 | Find the Beagle and sail | 1.5 h | Part, new |
| P9.2 | Six beaks | 2.5 h | Part, new |
| P10.1 | Dig up the past | 1.5 h | Part, new |
| P10.2 | Sequence and revive | 1.5 h | Auto, new |
| P10.3 | Fill the museum | 2 h | Part, new |
| P11.1 | The dragon reads the world | 1.5 h | Auto, new |
| P11.2 | A complete species | varies | Auto, new |
| P11.3 | The Red Queen | 3.5 h | Auto, new |
| P11.4 | Lineage mode | 3 h | Part, new |
| P12.1 | Export the world | 20 min | Part, new |
| P12.2 | Seasons | 2 h each | Manual |
| P12.3 | Global pool scope | 1.5 h | Auto, new |
| P12.4 | A Fabric pack | 1.5 h | Manual |
| F1 | The first hour | 1 h | Manual |
| S1 | The server | 3 h | Part |

- The full plan is about 85 hours of play, from the upper times in the
  table, plus P11.2. Two testers play each scenario, so one full beta round
  is about 170 hours.
- A short round for each beta release plays the first hour, the server,
  and each scenario of the milestones that the release changed.
- The "Auto" scenarios run in each build after their first play by a
  person.
