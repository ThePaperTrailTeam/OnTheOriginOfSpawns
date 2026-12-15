# Family colors

This document gives the color of each gene family.
The notebook History chart and the export use the color for the line of a
family.

## Rules

- Each family has the field `color`, one hex value such as `#b33a1a`.
- The color shows the theme of the family: fire is warm, frost is cold, and
  so on. The theme comes from the name of the family, and else from the
  pressures that its genes counter.
- The 5 families of one species have 5 different colors. Two colors of one
  species are at least 17 apart in CIE76 delta E, so a reader can tell them
  apart.
- Each color has a contrast of 3 to 1 or more on the paper (#f4eedc). The
  code makes a color darker until it has this contrast, so a data pack
  color with too little contrast still works. The colors of this table do
  not need it.
- On each chart, a family with no `color` takes the next of 5 inks, in this
  order: `#3b2f22`, `#8c2a1e`, `#2e4a7a`, `#3e6b35`, `#6a3e78`. Only when the
  5 inks run out does a family with no color get the gray `#5d5d5d`.
- A second line of the same family on one chart is a darker color of the
  same hue.
- A gene with no family is gray (`#5d5d5d`).
- The player families have no color. No chart shows them.

## The 15 theme colors

| Theme | Hex | Contrast on paper | Use |
|---|---|---|---|
| Fire | `#b33a1a` | 5.1 to 1 | Fire, heat, lava |
| Blood | `#8e1b34` | 7.7 to 1 | Attack, blood, horns and tusks |
| Pink | `#a3336f` | 5.6 to 1 | Young, care, charm, dye |
| Sand | `#93651a` | 4.4 to 1 | Desert, sand, embers, burrows |
| Gold | `#7d6f0a` | 4.4 to 1 | Herd, pack, trade, treasure, lightning |
| Toxic | `#5c7a12` | 4.3 to 1 | Venom, rot, acid, potions |
| Plant | `#2f7a35` | 4.6 to 1 | Plants, moss, seeds, food |
| Teal | `#1f7470` | 4.8 to 1 | Reef, marsh, spirit, sculk |
| Frost | `#2b6f99` | 4.7 to 1 | Ice, snow, cold water |
| Water | `#2a4f9a` | 6.7 to 1 | Sea, rivers, rain |
| Void | `#6a3a9e` | 6.7 to 1 | Magic, the End, curses, spores |
| Night | `#3b3566` | 9.6 to 1 | Dark, stealth, sound, fear |
| Stone | `#6e4b30` | 6.7 to 1 | Armor, shells, hide, stone |
| Bone | `#5d5d5d` | 5.7 to 1 | Bone, ash, gray hide |
| Air | `#56708a` | 4.4 to 1 | Speed, jumps, wings, wind |

## The color of each finch beak

The beak of the finch is not a family, but the beak lines of the export use
these colors. The 6 beaks have 6 different theme colors.

| Beak | Theme | Hex |
|---|---|---|
| Ground Beak | Sand | `#93651a` |
| Large Ground Beak | Stone | `#6e4b30` |
| Cactus Beak | Plant | `#2f7a35` |
| Warbler Beak | Air | `#56708a` |
| Tree Beak | Toxic | `#5c7a12` |
| Vampire Beak | Blood | `#8e1b34` |

## The color of each family

The family id is `originofspawns:<species>/<family>`.

| Species | Families and colors |
|---|---|
| allay | chimer `#6a3a9e`, collector `#7d6f0a`, freebird `#56708a`, songkeeper `#a3336f`, wisp `#1f7470` |
| armadillo | curler `#6e4b30`, denner `#93651a`, grubber `#2f7a35`, scrubrunner `#56708a`, shedder `#5d5d5d` |
| axolotl | feigner `#6e4b30`, gillhunter `#2a4f9a`, mudwalker `#1f7470`, regrower `#2f7a35`, swimmate `#7d6f0a` |
| bat | colonial `#7d6f0a`, echoer `#3b3566`, flitter `#56708a`, guanobat `#2f7a35`, hanger `#8e1b34` |
| bee | hardshell `#6e4b30`, hivemate `#7d6f0a`, lancer `#8e1b34`, skimmer `#3b3566`, venomtail `#5c7a12` |
| blaze | hoverer `#56708a`, searer `#b33a1a`, smolderer `#93651a`, steamhide `#5d5d5d`, volleyer `#8e1b34` |
| bogged | mirefolk `#1f7470`, mosshide `#6e4b30`, sporecap `#6a3a9e`, venomer `#5c7a12`, vinebound `#2f7a35` |
| breeze | bounder `#56708a`, deflector `#6e4b30`, guster `#5d5d5d`, tempest `#6a3a9e`, whirler `#1f7470` |
| camel | burdener `#93651a`, kicker `#8e1b34`, loper `#56708a`, sandtreader `#6e4b30`, trekker `#2f7a35` |
| camel_husk | bearer `#7d6f0a`, dasher `#56708a`, dunewalker `#93651a`, humpback `#6e4b30`, sandkicker `#8e1b34` |
| cat | gifter `#7d6f0a`, hearthcat `#a3336f`, hisser `#6e4b30`, mouser `#2f7a35`, percher `#56708a` |
| cave_spider | broodkeeper `#a3336f`, geode `#6e4b30`, gloomer `#3b3566`, scurrier `#56708a`, toxin `#5c7a12` |
| chicken | broiler `#6e4b30`, flutterer `#56708a`, gamecock `#8e1b34`, layer `#a3336f`, plumer `#93651a` |
| cod | deepdweller `#2a4f9a`, schooler `#6e4b30`, shadowback `#3b3566`, shorehugger `#2f7a35`, swiftfin `#56708a` |
| cow | beefer `#8e1b34`, dairy `#a3336f`, drover `#93651a`, hider `#3b3566`, hornbearer `#6e4b30` |
| creaking | heartkeeper `#b33a1a`, slinker `#3b3566`, starer `#6a3a9e`, thornwood `#2f7a35`, twitcher `#56708a` |
| creeper | ambusher `#3b3566`, blaster `#b33a1a`, fumer `#5c7a12`, rusher `#56708a`, thunderhead `#7d6f0a` |
| dolphin | diver `#2a4f9a`, podkin `#7d6f0a`, snout `#8e1b34`, thickskin `#6e4b30`, wavemaker `#1f7470` |
| drowned | abyssal `#2a4f9a`, barnacled `#93651a`, harpooner `#8e1b34`, riptide `#1f7470`, siren `#a3336f` |
| elder_guardian | beamlord `#6a3a9e`, cursekeeper `#3b3566`, monumentkeeper `#7d6f0a`, spinewarden `#6e4b30`, tidecaller `#2a4f9a` |
| ender_dragon | breathbearer `#8e1b34`, crystalwarden `#6a3a9e`, scaleguard `#6e4b30`, voidcaller `#3b3566`, wingstorm `#56708a` |
| enderman | bruiser `#8e1b34`, gazer `#6a3a9e`, hauler `#6e4b30`, phaser `#1f7470`, rainwalker `#2a4f9a` |
| endermite | elder `#5d5d5d`, leech `#5c7a12`, swarmer `#7d6f0a`, tunneler `#3b3566`, warper `#6a3a9e` |
| evoker | conjurer `#6a3a9e`, curser `#3b3566`, fangcaller `#8e1b34`, lifebinder `#2f7a35`, trickster `#a3336f` |
| fox | berrypicker `#2f7a35`, brushtail `#6e4b30`, dusker `#3b3566`, fetcher `#8e1b34`, snowdiver `#2b6f99` |
| frog | croaker `#6e4b30`, hopper `#56708a`, lightcatcher `#7d6f0a`, spawnkeeper `#1f7470`, tonguer `#2f7a35` |
| ghast | barrager `#7d6f0a`, bomber `#b33a1a`, driftwing `#56708a`, moaner `#3b3566`, weeper `#5d5d5d` |
| goat | crag `#6e4b30`, headbutter `#8e1b34`, hornplate `#5d5d5d`, screamer `#3b3566`, snowfoot `#2b6f99` |
| guardian | beamer `#8e1b34`, darter `#56708a`, focuser `#3b3566`, shoaler `#2a4f9a`, spikeback `#6e4b30` |
| hoglin | charger `#8e1b34`, fearless `#7d6f0a`, herdkin `#93651a`, thickhide `#6e4b30`, tusker `#5d5d5d` |
| horse | drafter `#6e4b30`, racer `#56708a`, stayer `#93651a`, steepler `#7d6f0a`, warhorse `#8e1b34` |
| husk | caravan `#7d6f0a`, dunecrawler `#6e4b30`, mummy `#5d5d5d`, parcher `#93651a`, scorcher `#b33a1a` |
| iron_golem | forgeborn `#b33a1a`, plateborn `#6e4b30`, smasher `#8e1b34`, tosser `#56708a`, villageward `#7d6f0a` |
| llama | caravaner `#93651a`, highlander `#2b6f99`, packbeast `#8e1b34`, spitter `#5c7a12`, woolcoat `#6e4b30` |
| magma_cube | erupter `#b33a1a`, inferno `#8e1b34`, ironclad `#6e4b30`, lavaborn `#93651a`, springer `#56708a` |
| nautilus | breathgiver `#1f7470`, chamberer `#2a4f9a`, nacreshell `#6e4b30`, pufferhunter `#8e1b34`, siphoner `#2b6f99` |
| panda | fluffcoat `#6e4b30`, grappler `#8e1b34`, grazer `#2f7a35`, grump `#3b3566`, roller `#56708a` |
| parched | enfeebler `#5c7a12`, fossil `#5d5d5d`, scorpion `#93651a`, vulture `#8e1b34`, windcarver `#56708a` |
| parrot | brightplume `#56708a`, canopyflier `#2f7a35`, dancer `#a3336f`, mimer `#1f7470`, shouldermate `#7d6f0a` |
| phantom | glider `#56708a`, nightwing `#3b3566`, shrieker `#8e1b34`, swarmwing `#7d6f0a`, swooper `#6e4b30` |
| pig | bristleback `#5d5d5d`, porker `#a3336f`, rooter `#2f7a35`, saddleback `#6e4b30`, wallower `#93651a` |
| piglin | firewalker `#b33a1a`, hoarder `#7d6f0a`, huntsman `#8e1b34`, packmate `#3b3566`, sharpshot `#6e4b30` |
| piglin_brute | axeman `#8e1b34`, colossus `#6e4b30`, gatekeeper `#3b3566`, guardbreaker `#b33a1a`, mauler `#7d6f0a` |
| pillager | bombardier `#b33a1a`, captain `#7d6f0a`, crossbowman `#8e1b34`, looter `#6e4b30`, scout `#3b3566` |
| polar_bear | brawler `#8e1b34`, cubkeeper `#a3336f`, icehide `#2b6f99`, seafarer `#2a4f9a`, towerer `#6e4b30` |
| pufferfish | glarer `#6e4b30`, rockhider `#3b3566`, sweller `#8e1b34`, tidedrifter `#2a4f9a`, venomspine `#5c7a12` |
| rabbit | bolter `#56708a`, charmer `#a3336f`, kindler `#b33a1a`, peltbearer `#93651a`, shadecoat `#3b3566` |
| ravager | impaler `#8e1b34`, ironback `#6e4b30`, roarer `#3b3566`, trampler `#56708a`, warbeast `#7d6f0a` |
| salmon | bulkfin `#6e4b30`, searunner `#1f7470`, silverskin `#7d6f0a`, skyleaper `#56708a`, upstreamer `#2a4f9a` |
| sheep | cropper `#2f7a35`, fleecer `#2b6f99`, flocker `#7d6f0a`, muttoner `#8e1b34`, tinter `#a3336f` |
| shulker | budder `#7d6f0a`, bunker `#6e4b30`, gunner `#8e1b34`, lifter `#3b3566`, shifter `#56708a` |
| silverfish | gnawer `#8e1b34`, infester `#5c7a12`, lodger `#5d5d5d`, skitterer `#56708a`, waker `#3b3566` |
| skeleton | hexer `#6a3a9e`, legion `#5d5d5d`, marksman `#8e1b34`, ossified `#6e4b30`, rattler `#56708a` |
| skeleton_horse | ossifier `#5d5d5d`, squire `#8e1b34`, thunderhoof `#7d6f0a`, tidestrider `#2a4f9a`, wraithrunner `#3b3566` |
| slime | acid `#5c7a12`, bouncer `#56708a`, giant `#6e4b30`, gluer `#3b3566`, splitter `#8e1b34` |
| sniffer | broodsitter `#a3336f`, lumberer `#2f7a35`, mossback `#6e4b30`, relicseeker `#93651a`, seedfinder `#7d6f0a` |
| spider | fang `#8e1b34`, jumper `#56708a`, swarm `#7d6f0a`, trapdoor `#3b3566`, weaver `#6e4b30` |
| squid | chromatic `#1f7470`, clinger `#6e4b30`, gloomdweller `#3b3566`, murker `#2a4f9a`, pulser `#8e1b34` |
| stray | blizzard `#2b6f99`, drifter `#5d5d5d`, frostbiter `#8e1b34`, glacier `#6e4b30`, wailer `#3b3566` |
| strider | emberblood `#b33a1a`, ferrier `#8e1b34`, lavaskater `#93651a`, raincloak `#2a4f9a`, stringer `#2f7a35` |
| sulfur_cube | brimstoner `#b33a1a`, cruster `#93651a`, fissioner `#8e1b34`, gulper `#2f7a35`, rebounder `#56708a` |
| tropical_fish | bluffer `#1f7470`, cleaner `#93651a`, falseye `#6e4b30`, reefblender `#2b6f99`, reefschooler `#2a4f9a` |
| turtle | domeback `#6e4b30`, homer `#7d6f0a`, nester `#93651a`, scuter `#8e1b34`, voyager `#2a4f9a` |
| villager | crafter `#7d6f0a`, scholar `#a3336f`, smith `#6e4b30`, tiller `#2f7a35`, wanderer `#56708a` |
| vindicator | berserker `#b33a1a`, butcher `#8e1b34`, guardsman `#6e4b30`, ransacker `#3b3566`, sapper `#93651a` |
| wandering_trader | bargainer `#7d6f0a`, curator `#a3336f`, packmaster `#93651a`, veilwalker `#6a3a9e`, wayrunner `#56708a` |
| warden | crusher `#8e1b34`, darkbringer `#3b3566`, listener `#1f7470`, resonator `#6a3a9e`, scenter `#2a4f9a` |
| witch | alchemist `#6a3a9e`, bog_hag `#1f7470`, brewer `#5c7a12`, coven `#a3336f`, slinger `#56708a` |
| wither | ashshield `#5d5d5d`, legionlord `#8e1b34`, ruiner `#6e4b30`, skullcaster `#3b3566`, soulburner `#b33a1a` |
| wither_skeleton | ashborn `#5d5d5d`, blademaster `#8e1b34`, rampart `#6e4b30`, soul_reaper `#6a3a9e`, witherlord `#3b3566` |
| wolf | bayer `#3b3566`, biter `#8e1b34`, courser `#56708a`, denmate `#7d6f0a`, thickcoat `#6e4b30` |
| zoglin | boneback `#5d5d5d`, gorer `#8e1b34`, maddened `#3b3566`, rotter `#5c7a12`, stampeder `#56708a` |
| zombie | blight `#5c7a12`, horde `#7d6f0a`, predator `#8e1b34`, stalker `#3b3566`, tank `#6e4b30` |
| zombie_horse | destrier `#7d6f0a`, galloper `#56708a`, revenant `#3b3566`, stomper `#8e1b34`, vaulter `#6e4b30` |
| zombie_nautilus | inker `#2a4f9a`, jetter `#56708a`, rammer `#8e1b34`, tidebearer `#1f7470`, whorlback `#6e4b30` |
| zombified_piglin | bladesman `#8e1b34`, chaser `#56708a`, fester `#5c7a12`, gilded `#7d6f0a`, vengeful `#3b3566` |
