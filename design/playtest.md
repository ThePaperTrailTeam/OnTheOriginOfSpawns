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
- Steps: after the strike, play 15 days in the struck category.
- Notice: the chat message, the bare mobs, then new forms in the radiation.
- Time: 5 hours.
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
- Notice: the gold frame, "Morphology", and the last perk tier.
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
| P7.5 | Mass extinction and radiation | 5 h | Auto |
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

## Checklist

The scenarios above test the feel of long play. This checklist tests each
feature of milestones 1 to 12 one time, in a short step. A person can do
each check in game in a few minutes, with the commands of milestone 0 to
set a pool or spawn a mob. Each line is one check.

The column "Test" tells what checks the line now:

- **C**: a client test (`runClientGameTest`) checks it with a real client.
  The class follows.
- **C shot**: a client test makes a screenshot, but no code checks the
  image. A person reads the screenshot in the notes folder of the run.
- **G**: a server gametest (`runGametest`) checks the mechanics. A person
  still checks what the player sees.
- **Person**: no test checks it. A person plays it.

The names come from `src/gametest` on 2026-12-17. A line with C or G
needs a person only in the first beta round.

### Milestone 1: Core loop with zombies

| Id | Check | Test |
|---|---|---|
| C1.1 | Kill 20 zombies with fire in one category. `pool get` shows Cinder higher there, and not in another category. | G: SelectionTest |
| C1.2 | Kill zombies from a pillar where they cannot reach. The chase gene rises. | G: SelectionTest |
| C1.3 | A new zombie has at most 5 genes, and the common genes of its pool show more often. | G: GeneRollerTest |
| C1.4 | With no deaths for 3 days, each gene of a pool moves back toward its start. | G: SelectionTest |
| C1.5 | Cinder, Ironhide, and Bonerunner each show their mark on the zombie. | C: GeneTextureClientTest |
| C1.6 | Bonerunner shows its bone legs model, and the legs move with the walk. | C shot: GalleryClientTest |
| C1.7 | A Cinder zombie does not burn in the sun, sets the player on fire, and takes damage in rain. | G: BehaviorEffectsTest |
| C1.8 | The pools stay the same after the world closes and opens again. | G: GenePoolsTest |

### Milestone 2: All hostile and neutral mobs

| Id | Check | Test |
|---|---|---|
| C2.1 | Set a zombie pool to 3 genes of one family. A new zombie is pure, and its tier 3 effect acts. | G: FamilyTest |
| C2.2 | Two families with the same points make a hybrid, with the hybrid name in the mob info panel. | G: FamilyTest |
| C2.3 | Only a zombie with Runt is a baby. The baby shows its gene marks on the baby model. | C: BabyGenesClientTest |
| C2.4 | Bloat, Thickskull, and Sporebearer show their models. | C shot: GalleryClientTest |
| C2.5 | A husk that turns into a drowned gets new genes from the drowned pool and keeps none of the old ones. | C: HuskDrownedWorldClientTest |
| C2.6 | A drowned keeps its trident. A zombie with genes gets no random armor and picks up no item. | G: EquipmentTest |
| C2.7 | The drowned and the baby drowned show their marks also on the outer layer. | C: BabyGenesClientTest |
| C2.8 | A mob with a name tag keeps its genes. A mob that no player sees can change one gene. | G: LivingEvolutionTest |
| C2.9 | Each hostile species shows its gene marks and models. | C: SkeletonGenesClientTest |
| C2.10 | Shade is translucent at night, and Death Throes glows. | C shot: NightGenesClientTest |
| C2.11 | Each neutral mob (polar bear, bee, wolf, goat, dolphin, panda, llama, iron golem) has genes and one effect that a person can see. | G: the EffectsTest class of each species |
| C2.12 | Look at a mob with genes. The mob info panel shows its family and the genes that the notebook knows. | C: MobInfoClientTest |
| C2.13 | The key I changes the mode of the mob info panel, and the mode stays after a restart. | C: MobInfoClientTest |
| C2.14 | A gene flows to the neighbor category each day. | G: SelectionTest |
| C2.15 | Two species with the same answer to one pressure give a convergence message. | G: ConvergenceTest |
| C2.16 | 225 kills in 3 days give the extinction warning, and 300 make the species extinct in the category. It comes back later from a neighbor. | G: ExtinctionTest |
| C2.17 | The difficulty and the gamerule of the evolution speed change how fast a pool moves. | G: SelectionTest |

### Milestone 3: Player perks and classes

| Id | Check | Test |
|---|---|---|
| C3.1 | A new player sees the Darwin quote, then the inheritance page, then the pick of the family and the school. | C: PlayerNotebookClientTest |
| C3.2 | The inherited gene grows from tier 1 to tier 3 with its own use. | G: PlayerEvolutionTest |
| C3.3 | The knowledge opens the perk slots at 15%, 30%, and on. | C: PlayerNotebookClientTest |
| C3.4 | A perk costs its XP, a closed slot refuses it, and a perk of a pair refuses its other perk. | G: PlayerPerksTest |
| C3.5 | Lamarck: a perk grows from 25% to 100% in 2 hours of play. Darwin: a slot offers 3 perks, and a new set costs 3 levels. | G: PlayerPerksTest |
| C3.6 | Three hours in one category give its epigenetic buff and a message. One hour away takes it. | G: EpigeneticsTest |
| C3.7 | The play style gives the second family at tier 1. | G: PlayerEvolutionTest |
| C3.8 | The class and the perks of the player count as pressures, and the mobs of the category answer them. | G: PlayerPressureTest |
| C3.9 | Each perk shows its gain and its cost on the Player page in words. | C: PlayerNotebookClientTest |

### Milestone 4: Full notebook

| Id | Check | Test |
|---|---|---|
| C4.1 | The species page shows the chart of the 5 top genes for 60 days. | G: NotebookHistoryTest |
| C4.2 | The prediction names the pressure of the gene that rose most in 3 days. | G: NotebookHistoryTest |
| C4.3 | The Tree tab shows the family tree, with the split day of each family. | C: NotebookClientTest |
| C4.4 | The sketch of the mob shows its real gene textures. | C shot: NotebookClientTest |
| C4.5 | Each advancement of the mod comes with its record, and the Records page lists it. | G: RecordsTest |
| C4.6 | Each ribbon opens its chapter, and the open ribbon hangs lower. | C shot: NotebookClientTest |
| C4.7 | A tab change plays the page turn sound. | C: NotebookClientTest |
| C4.8 | At the GUI scales 2, 3, and auto, no text leaves its page and no ribbon covers text. | C: NotebookClientTest |
| C4.9 | Each chapter title sits on its own line under the ribbons. | C: NotebookClientTest |
| C4.10 | Each lang key of the notebook has an en_us text. | C: NotebookClientTest |

### Milestone 5: Multiplayer and the Royal Society

| Id | Check | Test |
|---|---|---|
| C5.1 | On a dedicated server, a new player gets the first start pages, and the notebook gets its owner. | C: DedicatedServerClientTest |
| C5.2 | Two players share the pools, and each keeps their own perks and notebook. | G: MultiplayerTest |
| C5.3 | The Royal Society desk shows the new pages and the XP cost. A share gives each notebook the pages of the other. | C: SocietyClientTest |
| C5.4 | The Naturalist takes the desk as its job site, and each level has its trades. | C: SocietyClientTest |
| C5.5 | About one village in three has a study with a desk. | G: StudyTest |
| C5.6 | The server tick stays under 50 ms with 3 players. | Person |

### Milestone 6: Breeding, habitats, villages, and bosses

| Id | Check | Test |
|---|---|---|
| C6.1 | Breed two animals with one gene. The gene of both parents always passes. | G: BreedingTest |
| C6.2 | Each species that a player breeds gives its genes to its baby. | G: BreedingTest |
| C6.3 | The Pedigree tab shows a named line from the second generation. | C: NotebookClientTest |
| C6.4 | The sulfur cube changes its inner layer with its genes. | C: SkeletonGenesClientTest |
| C6.5 | A wild flock adapts to its main habitat pressure over days, with no player. | G: BalanceTest |
| C6.6 | A trade, a cure, and a raid count in the pool of the villagers. | G: HabitatSocialTest |
| C6.7 | The villager and the zombie villager show the texture of their type with genes. | C: SkeletonGenesClientTest |
| C6.8 | Each boss spawns with as many genes as its line level, and a defeat raises the level. | G: LineageTest |
| C6.9 | A boss that the players leave for 60 seconds wins the fight. | G: LineageTest |
| C6.10 | A border of two biomes makes hybrids. | G: HybridTest |
| C6.11 | The mob info panel shows the selected traits and the pedigree of a bred mob. | C: MobInfoClientTest |

### Milestone 7: Population genetics

| Id | Check | Test |
|---|---|---|
| C7.1 | 60 kills in a local pool start a bottleneck: the message, and the marker on the species page. | G: BottleneckTest |
| C7.2 | Three mobs that come through a portal in one minute start a founder pool. | G: FounderTest |
| C7.3 | An invader that holds its radius for 10 days wins, and the World history shows it. | G: InvasionTest |
| C7.4 | A quiet pool drifts, and a busy pool does not. | G: DriftTest |
| C7.5 | A mass extinction resets the category and starts a radiation. | G: MassExtinctionTest |
| C7.6 | The species page shows a local pool. | C: NotebookClientTest |
| C7.7 | The World history lists the events with their day. | C: NotebookClientTest |

### Milestone 8: Species against species

| Id | Check | Test |
|---|---|---|
| C8.1 | 20 kills of one species by another in 3 days start an arms race on the Arms races page. | G: ArmsRaceTest |
| C8.2 | A hurt mob calls its kin of the same family. | G: KinHelpTest |
| C8.3 | A display gene rises in a quiet category, and a bow kill lowers it. | G: DisplayGeneTest |
| C8.4 | A parasite shows its specks, weakens the mob, and milk cures it. | G: ParasiteTest |
| C8.5 | The parasite specks show on the mob. | C: SkeletonGenesClientTest |
| C8.6 | A vestigial gene shows as a faded mark, and gray in the mob info panel. | G: VestigialTest |
| C8.7 | A rabbit with cat ears acts while cats live in the category. | G: MimicryTest |

### Milestone 9: The Galapagos

| Id | Check | Test |
|---|---|---|
| C9.1 | The Beagle wreck lies under the sea with its 4 chests. | G: BeagleTest |
| C9.2 | The captain's chest holds Darwin's notebook and the Beagle compass, and the compass points to the isles. | G: VoyageLootTest |
| C9.3 | The Galapagos has 3 to 5 isles, a camp, and finches on each isle. | G: GalapagosTest |
| C9.4 | Finches fly in flocks of 6 at most, and the flock flees from a cat. | G: FinchFlockTest |
| C9.5 | Each beak eats its own food, and each isle drifts to its own beaks. | G: BeakPoolTest |
| C9.6 | Six beaks fill the plate on the Finches tab and give the advancement. | G: VoyageTest |
| C9.7 | The finch shows its beak models and colors. | C: SkeletonGenesClientTest |
| C9.8 | The Voyage chapter shows the Galapagos and Finches tabs. | C: NotebookClientTest |

### Milestone 10: Fossils

| Id | Check | Test |
|---|---|---|
| C10.1 | A brush on suspicious sand or gravel gives a fossil, and deeper blocks give older fossils. | G: FossilLootTest |
| C10.2 | The desert has fossil beds, and a vanilla fossil has gravel with old fossils next to it. | G: FossilBedTest |
| C10.3 | The sequencer reads a fossil, marks it, and teaches its genes. | G: SequencerTest |
| C10.4 | The lab revives a fossil as an egg with its genes, and restores a lost fossil. | G: LabTest |
| C10.5 | About one village in eight has a museum with its cases, lectern, and chest. | G: MuseumTest |
| C10.6 | A Naturalist takes an empty case and becomes a curator. | G: CuratorTest |
| C10.7 | A display case shows the model of its fossil or jar on the block. | C: DisplayCaseClientTest |
| C10.8 | A display case gives a comparator signal, and drops its item when it breaks. | G: DisplayCaseTest |
| C10.9 | A specimen jar catches a small mob and releases it. | G: SpecimenJarTest |
| C10.10 | The Fossils chapter shows the found fossils. | C: NotebookClientTest |

### Milestone 11: End game

| Id | Check | Test |
|---|---|---|
| C11.1 | With 50 weighted arrow deaths in the week, the next wither spawns with the gene against arrows, and the players get the message. | G: WorldGenesTest |
| C11.2 | The boss bar names the genes, with the world gene last in gold. | G: WorldGenesTest |
| C11.3 | The first dragon has no genes. | G: WorldGenesTest |
| C11.4 | A complete species gets the gold frame and the word "Complete". | C: NotebookClientTest |
| C11.5 | The first complete species gives Morphology and opens the last tier for 20 levels. | G: LastTierTest |
| C11.6 | Descent with Modification makes the gains 10% larger, and Survival of the Fittest heals 2 after a tier 3 kill. | G: LastTierTest |
| C11.7 | Natural Philosopher shows the frequencies with one decimal. | C: PlayerNotebookClientTest |
| C11.8 | Three dawns at -60 or less make the mobs lead, with the message, and selection at 0.75. | G: RedQueenTest |
| C11.9 | The Red Queen tab shows the scale, the 30 day chart with the gold band, and the inputs. | C: NotebookClientTest |
| C11.10 | The Lineage chapter shows the fights of each boss, with the world gene in gold. | C: NotebookClientTest |
| C11.11 | The host picks lineage mode on the fifth first start page. The other players do not see the page. | C: PlayerNotebookClientTest |
| C11.12 | A death in lineage mode keeps half of the perks, can mutate a perk, and drops the items also with keepInventory. | G: LineageModeTest |
| C11.13 | In hardcore with lineage mode, 2 deaths go on as the offspring, and the death with no perk ends the game. | C: HardcoreLineageClientTest |
| C11.14 | The Family Tree tab shows the generations, the passed perks, and the stars of the mutations. | C: NotebookClientTest |

### Milestone 12: Sharing and compatibility

The compatibility checks run with `runClientGameTest -Pcompat`. That run
adds Sodium, Lithium, Iris, Jade, Mod Menu, REI, AppleSkin, and Serene
Seasons. EMI and Fabric Seasons have no 26.x build, so no check uses them.

| Id | Check | Test |
|---|---|---|
| C12.1 | `/originofspawns export` writes `index.html` and `poster.png`. The page works with no internet. | G: ExportTest |
| C12.2 | The button on the first notebook page makes the same export. | C: NotebookClientTest |
| C12.3 | The export has no player names, also of offline players, until `names_in_export` is on. | G: ExportTest |
| C12.4 | With Serene Seasons, a death in winter also counts for `cold`, and the prediction names the season. | G: SeasonsTest |
| C12.5 | With no seasonal mod, nothing changes. | G: SeasonsTest |
| C12.6 | `pool_scope` set to `global` gives one pool for each species, and merges the old pools at load. | G: PoolScopeTest |
| C12.7 | With Jade, the mob info shows in the Jade panel. | C: CompatClientTest |
| C12.8 | Mod Menu opens the options of the mod. | C: CompatClientTest |
| C12.9 | REI shows the categories of the sequencer and the lab. | C: CompatClientTest |
| C12.10 | The mod runs with Sodium, Lithium, Iris, AppleSkin, and REI, with no error in the log. | C: CompatClientTest |
| C12.11 | A mob of another mod gets no genes and no kin group, unless a data pack gives it genes. | G: KinHelpTest |
| C12.12 | With Iris and a shader pack, the glow parts glow and the baked gene textures show. Check again with no shader pack. | Person |
| C12.13 | REI shows the info page of each item of the mod, and the two lab categories with their texts. | C: CompatClientTest |
| C12.14 | The Mod Menu screen has the mob info row, the pool scope row, and the gamerules line. In a world on a server, the pool scope row is gray. | C: CompatClientTest. A person checks the gray row on a server |
| C12.15 | The export page in a window under 700 pixels wide: the species grid has 3 columns, and the charts stay readable. | Person |

### Count

- 122 checks: 71 G, 43 C, 5 C shot, and 3 Person.
- The 3 Person checks are C5.6 (the tick time with 3 players), C12.12 (Iris
  shaders), and C12.15 (the export page in a narrow window).
- The 5 C shot checks are C1.6, C2.4, C2.10, C4.4, and C4.6. A person reads
  their shots.
