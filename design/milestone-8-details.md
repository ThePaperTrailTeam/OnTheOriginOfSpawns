# Milestone 8: detail numbers

This document gives the exact numbers of [milestone-8.md](milestone-8.md):
arms races, kin selection, display genes, vestigial traits, mimicry, and
parasites. The species designs in [species/](species/) name the display
genes and the parasite counter genes of each species.
All values are first drafts. The balance simulation checks them.

## Terms

- "A day" and "dawn" have the meaning of
  [milestone-7-events.md](milestone-7-events.md).
- "A point" is one percentage point of a gene frequency.
  A rise of 0.2 points takes a gene from 10% to 10.2%.
- "The selection step" is the rise of one death of
  [DESIGN.md](DESIGN.md): 0.1% of the distance to 100%.

## Daily order

The milestone 8 steps join the dawn order of
[milestone-7-events.md](milestone-7-events.md) at these places:

1. The kill counts of the last 3 days move on by one day. The arms race
   counts move with them, and races start or end (see "Arms races").
2. Extinction checks.
3. Bottleneck checks.
4. Gene flow and decay.
5. The display rise (see "Display genes").
6. The mimic fall (see "Mimicry").
7. Drift.
8. The vestigial check (see "Vestigial traits").
9. Invasion competition.
10. The mass extinction roll.
11. The timers of each event go down by 1 day.
12. The fossil record, each 5 days.

The caps of milestone 7 stay: the total selection multiplier is at most 3,
and the total mutation multiplier is at most 4.

## Arms races

### Mob kills

- A mob kill is a kill of a mob by a mob of another species.
  A kill by a tame mob, a mob that a player leads, or a mob that a player
  rides is not a mob kill. It counts as now: `wolf` for a tame wolf, and
  `player` for the others.
- At a mob kill, two things happen:
  - The prey death counts for the `predator` pressure in the pool of the
    prey, at weight 1. The `wolf` and `golem` pressures also count as now,
    when their conditions are true.
  - Each gene that the killer carries rises by 0.25 of the selection step
    in the pool of the killer.
- Reason: iron golems and wolves kill many mobs each day. A full step for
  each kill makes the killer genes rise faster than the genes that players
  select.

### Start and end

- The mod keeps a count for each pair: killer species, prey species, and
  the category of the prey death. The count holds the kills of the last 3
  days.
- A race starts when the count of a pair reaches 20.
- A race ends when the count of the pair falls under 5 at dawn.
- A pair that ends cannot start again for 5 days.
- The world has at most 10 races at a time. When an eleventh race starts,
  the race with the lowest count ends. A tie ends the older race.
- A race with a local pool of milestone 7 uses the category of the local
  pool, and the message names the place.

### Effects

- In a race, the killer genes rise by 3 selection steps at each kill of
  that pair, in place of 0.25 of a step. This is 12 times the normal step of
  a mob kill.
- In a race, each `predator` death of the prey counts 2 times for the prey
  genes that counter `predator`.
- The prey multiplier counts in the cap of 3.
- Reason: a killer gene rises only when the killer that kills carries it, so
  the killer side rises far more slowly than the prey side. With 3 steps,
  the balance run shows a race that swings and ends near even. The normal
  step of 0.25 stays, so the balance outside races does not change.

### Messages

- At the start, all players get this message:
  "An arms race starts in the cold biomes: wolves against skeletons."
- At the end, all players get this message:
  "The arms race of the cold biomes ends: wolves against skeletons."
- The order is the killer, then the prey.

### Who leads

- At the start of a race, the mod saves the frequencies of the killer genes
  and of the prey genes that counter `predator`, in the category of the race.
- Each day of a race, the mod finds two values in that category. Each value
  is a relative rise since the start: (today - start) / start. The start
  share has a floor of 1%, so a gene that started near 0 does not divide by
  0. A gene that fell counts as 0.
  - K: the mean relative rise of the 3 killer genes with the most rise.
  - P: the mean relative rise of the prey genes that counter `predator`.
    If the prey has no such gene, P is 0.
- The lead is 100 x (K - P) / (K + P), from -100 to +100.
  If K + P is 0, the lead is 0.
- Reason: the lead compares how fast each side answers the other in this
  race. A prey gene that was common before the race does not make the prey
  lead on the first day.
- A positive lead means that the killer leads. A negative lead means that the
  prey leads.

### Notebook

- The "Arms races" page lists each active race and the races of the last
  30 days.
- Each entry shows the killer and the prey, the category, the day of the
  start, the count of the last 3 days, the 3 killer genes, the prey counter
  genes, and the lead.
- A chart shows the lead of each day, with the killer face on the top edge
  and the prey face on the bottom edge.
- Example text: "Wolves against skeletons, cold biomes, since day 41.
  23 kills in 3 days. The wolves lead by 18."

## Kin selection

### Kin groups

- A kin group is a set of mobs of one species. The mod gives each group an
  id. The id stays on the mob in its save data.
- These mobs get the same kin group:
  - The mobs of one natural spawn pack.
  - The babies of one brood, egg clutch, or frogspawn.
  - The babies of the same two parents.
  - A baby and its two parents.
- A mob that spawns alone gets a new kin group with one member.
- A kin group has at most 16 members. A new baby in a full group starts a
  new group with its parents as the only other members.
- A mob that dies, despawns, or leaves the world for good leaves its group.
  A group with no members goes out of the save.
- The code calls this group `kin_group`. The data folder `kin` already
  holds the kin species of the border biomes, so the new code must not use
  the name `kin` alone.

### Kin help

- When a player hurts a mob, the mod finds its kin: the mobs of the same
  kin group, in 16 blocks, with the same major family.
- A mob with no major family (a neutral mob) calls no help, and gives no
  help.
- A mob that can attack targets the player for 20 seconds, or until the
  player dies or leaves 32 blocks.
- A mob that cannot attack (cow, sheep, chicken, and other passive mobs)
  runs from the player for 5 seconds, as from a hit.
- At most 6 kin help at one time. The nearest go first.
- A mob that helped kin cannot help again for 30 seconds after its help
  ends.
- A peaceful difficulty turns kin help off for the mobs that can attack.

### The kin pressure

- A death counts for the `kin` pressure when the mob died while it helped
  kin, or in the 5 seconds after its help ended.
- The species designs give no gene that counters `kin` by name. The genes
  that counter `crowd` also counter `kin`, at weight 1.
- Reason: a gene that keeps a mob alive in a group fight also keeps a helper
  alive.
- The data file `pressure/kin.json` uses the new death condition `KIN`.

## Display genes

### The daily rise

- At dawn, each display gene rises by 0.2 points in each pool of its
  species. It needs no pressure.
- The rise stops at 50%. Over 50%, only the normal selection acts.
- The rise acts after gene flow and decay, so decay alone does not cancel
  it. Decay takes 1% of the value: 0.2 points at 20%, and 0.5 points at 50%.
  Thus, a display gene with no other pressure settles near 20%.

### How a mate picks

- When a mob goes into love mode, it looks for a partner in 8 blocks, as in
  vanilla.
- If there are two or more partners in love mode, the mob scores each one:
  - 2 points for each display gene of the partner.
  - 1 point for each gene of the partner in its own major family.
  - The nearest partner gets 1 more point.
- The mob takes the partner with the highest score. A tie takes the nearer
  partner.
- In the baby, a display gene of one parent goes on with a chance of 65%,
  not 50%.
- When a baby has more genes than the cap, display genes stay after the
  genes of the main family and before the random genes.
- The breeding of villagers with no player uses the same rules.

### The cost

- A mob with one or more display genes takes 15% more damage from
  projectiles. More display genes do not add more.
- The mob info panel shows such a mob at 48 blocks, in place of its normal
  range.
- Each display mark reads by value at 8 blocks, as the art rules say.

### The fall under bows

- When a player kills a mob with a projectile, each display gene that the
  dead mob carried falls by one selection step in the pool of the death.
- The fall is the size of one rise: 0.1% of the distance to 100%. At 20%,
  the gene loses 0.08 points. The speed of evolution and the multipliers of
  the events act on it, as on a rise.
- Example: with 20 bow kills each day and 15% of the mobs with the gene,
  about 3 carriers die each day. The gene loses about 0.25 points, a little
  more than its daily rise of 0.2 points.
- A projectile kill by a mob, a tame wolf, or a trap does not count.
- A display gene of the pool that the dead mob did not carry does not fall.
- Reason: the 15% more damage alone does not change the pool. In the
  balance run, a display gene rose the same with 20 bow deaths each day as
  with none. Now a pool where players hunt with bows loses its bright mobs,
  as [milestone-8.md](milestone-8.md) says.

## Vestigial traits

- The mod keeps the highest frequency of each gene in each pool over the
  last 60 days.
- At dawn, a gene becomes vestigial in a pool when:
  - its highest frequency of the last 60 days is 30% or more, and
  - its frequency today is under 5%.
- A vestigial gene stays vestigial for 30 days. The timer starts again if
  the gene falls under 5% again after it came back.
- A vestigial gene stops being vestigial when its frequency rises to 15% or
  more. Then it is a normal gene again.
- Under its own pressure, a vestigial gene rises 2 times faster. This
  multiplier counts in the cap of 3.
- When a mob of the pool spawns, it can show each vestigial gene of the pool,
  with a chance of 25% for each gene.
  - It shows the gene mark at 35% of its strength. The mark has no effect.
  - The faded mark does not count for families, tiers, or the gene cap.
  - The mob info panel shows "Vestigial: Fuse Hiss" in gray.
- A bred baby shows a faded mark only if a parent showed it, with a chance
  of 50%.
- The notebook shows each vestigial gene in gray with the text
  "vestigial", and the day when it ends.

## Mimicry

- A mimic gene acts while the real mob lives in the same category. The real
  mob lives there while its pool in that category is not extinct.
- When the real mob goes extinct in a category, each mimic gene of it falls
  by 1 point at each dawn in that category. Decay also acts.
- When the real mob comes back, the fall stops.
- A mimic gene counters `unreached` at weight 1.

## Parasites

### The base state

- A parasite is a state of a mob. It is not a mob.
- The code keeps it as one value on the mob: the kind of parasite, or none.
- A mob with a parasite:
  - has 20% less maximum health,
  - moves 10% slower on land, in water, and in the air,
  - shows small specks in the color of its parasite kind, and
  - twitches for 10 ticks, at a random time, about one time in 30 seconds.
- Each kind adds one more effect to the base state. See "Parasite kinds".

### Spread

- Each 1,200 ticks, each mob with a parasite rolls one jump:
  - The target is one random mob of the same species, in 4 blocks, with no
    parasite.
  - The chance is 3.3%.
  - The chance is 10% when 8 or more mobs of the species are in 8 blocks of
    the host, the host included.
- A parasite never jumps to another species.

### A new parasite

- Each 1,200 ticks, the mod checks the dense groups: 12 or more mobs of one
  species in 8 blocks.
- A dense group gets a parasite in one random member with a chance of 5%,
  if no member has a parasite now.
- The check counts only loaded mobs. A mob in an unloaded chunk does not
  spread and does not catch.

### Counter genes

- A mob with one parasite counter gene catches a parasite with 1/8 of
  the chance. A mob with two or more counter genes catches it with 1/64 of
  the chance. This acts for jumps and for new parasites.
- A mob with a counter gene loses its parasite after 24,000 ticks.
  A mob with no counter gene keeps it until it dies or a player cures it.
- A mob that loses its parasite in any way cannot catch a parasite for
  24,000 ticks (1 in-game day). This counts for the counter gene timer, a
  milk cure, and the Parasite Pick cure. The mob saves the tick when the
  immunity ends.
- Reason: with no immunity, a mob with a counter gene catches the parasite
  again at once in a crowded farm. In the balance run, 85% of a farm stayed
  sick with a counter gene at 60%.
- A death of a mob with a parasite counts for the `parasite` pressure, at
  weight 1. The data file `pressure/parasite.json` uses the new death
  condition `PARASITE`.

### Cure

- A player uses a milk bucket on the mob. The parasite goes, and the player
  gets an empty bucket.
- A player in creative mode keeps the milk bucket.
- A tropical fish with the Parasite Pick gene cures one fish of another
  species in 4 blocks each 1,200 ticks, as its design says.
- A wandering trader drinks milk each morning. This removes a parasite.
- The cure gives the sound `entity.cow.milk`, and white particles.

### The gamerule

- The gamerule `originofspawns:parasites` is on by default.
- When it is off, no mob catches a parasite. The mobs that have one keep it,
  and a cure still acts.

## Parasite kinds

- Each species with a pool has one parasite kind. The bosses, the finch,
  the wandering trader, and the zombie villager have none.
- The specks of each kind have their own color.
  [art/milestone-8-art.md](art/milestone-8-art.md) gives the palette.

| Parasite | Hosts | More effect |
|---|---|---|
| Warble Fly | Furred land animals | A kill or a shear drops 1 less item of its main drop, at least 0 |
| Feather Louse | Birds and small fliers | A chicken lays eggs 2 times slower. A parrot does not dance. An allay moves items 25% slower |
| Gill Fluke | Water mobs | Out of water, the mob dries 2 times faster |
| Grave Worm | Undead mobs | The mob burns in the sun 1 second sooner after the sun touches it |
| Spore Blight | Arthropods | At the death of the host, the parasite jumps to one mob of the species in 4 blocks, with a chance of 100% |
| Ember Tick | Nether mobs | The mob takes 1 damage each 5 seconds in lava, also with fire immunity |
| Void Louse | End mobs | A teleport of the mob fails with a chance of 25% |
| Ague | Villagers and illagers | A villager restocks 1 time less each day. An illager casts or shoots 10% slower |
| Rot Mold | Plant, gel, and soft mobs | The mob drops 1 less item of its main drop, at least 0. A creeper fuse is 10 ticks longer |
| Rust Bloom | Iron and wind constructs | The mob takes 10% more damage from water and rain each second, and an iron golem drops 1 less iron ingot |

- "Main drop" is the first item of the vanilla loot table of the mob, for
  example leather for a cow and rotten flesh for a zombie.
- Reason for the drops: a mob farm of one species gets a parasite, and its
  drops fall. The player has a reason to keep mixed spawners.
- The Ague specks show only on the face, the sides of the head, and the
  hands. The face region holds only the front of the head, so the code also
  puts specks on the sides of the head. Thus a side view shows them too.

### Hosts and counter genes

The counter genes come from the species designs.

| Parasite | Host | Counter genes |
|---|---|---|
| Warble Fly | Armadillo | Night Forage and Fat Reserve |
| Warble Fly | Camel | Knee Calluses and Strong Back |
| Warble Fly | Cat | Nine Lives |
| Warble Fly | Cow | Oxhide and Marbled Flank |
| Warble Fly | Fox | Tail Wrap |
| Warble Fly | Goat | Horn Shell and Peak Born |
| Warble Fly | Horse | Trail Hardy |
| Warble Fly | Llama | Trail Rest and Thick Wool |
| Warble Fly | Panda | Bamboo Feast and Thick Fluff |
| Warble Fly | Pig | Boar Shield and Dried Mud |
| Warble Fly | Polar bear | Blubber and Ice Crust |
| Warble Fly | Rabbit | Plush Pelt |
| Warble Fly | Ravager | Plate Hide |
| Warble Fly | Sheep | Roman Nose |
| Warble Fly | Sniffer | Heavy Step |
| Warble Fly | Wolf | Grooming and Shaggy Fur |
| Feather Louse | Allay | Lullaby |
| Feather Louse | Bat | Huddle Roost |
| Feather Louse | Chicken | Hard Feather and Heavy Shank |
| Feather Louse | Parrot | Cookie Wise |
| Gill Fluke | Axolotl | Limb Regrowth and Deep Heal |
| Gill Fluke | Cod | Tight School |
| Gill Fluke | Dolphin | Tough Skin and Fat Layer |
| Gill Fluke | Frog | Lily Hop |
| Gill Fluke | Guardian | Coral Shell |
| Gill Fluke | Nautilus | Thick Whorl |
| Gill Fluke | Pufferfish | Coral Nook |
| Gill Fluke | Salmon | Thick Flesh |
| Gill Fluke | Squid | Pressure Skin |
| Gill Fluke | Tropical fish | Parasite Pick |
| Gill Fluke | Turtle | Sun Bask |
| Grave Worm | Bogged | Antivenom and Mossbed |
| Grave Worm | Camel husk | Thick Hide and Deep Reserve |
| Grave Worm | Drowned | Gills and Pressure Hide |
| Grave Worm | Husk | Embalmed and Sunbaked |
| Grave Worm | Parched | Sediment and Carapace |
| Grave Worm | Phantom | Dusk Mend and Ember Hide |
| Grave Worm | Skeleton | Marrowmend and Thickbone |
| Grave Worm | Skeleton horse | Bone Mend |
| Grave Worm | Stray | Iceplate and Permafrost |
| Grave Worm | Wither skeleton | Cauterize and Brickplate |
| Grave Worm | Zoglin | Bone Plates and Corpse Feeder |
| Grave Worm | Zombie | Mender and Ironhide |
| Grave Worm | Zombie horse | Rotten Hide and Undying Flesh |
| Grave Worm | Zombie nautilus | Spiral Rest and Layered Shell |
| Grave Worm | Zombified piglin | Gold Flesh |
| Spore Blight | Bee | Chitin |
| Spore Blight | Cave spider | Nest Mend and Amethyst Shell |
| Spore Blight | Endermite | Hard Shell and Blood Bite |
| Spore Blight | Silverfish | Feeding Bite and Cobble Skin |
| Spore Blight | Spider | Silk Armor |
| Ember Tick | Blaze | Fire Feed and Cinder Heart |
| Ember Tick | Ghast | Soul Tears |
| Ember Tick | Hoglin | Rock Hide and Scar Hide |
| Ember Tick | Magma cube | Lava Heal and Basalt Skin |
| Ember Tick | Piglin | Gilded Hide |
| Ember Tick | Piglin brute | Iron Hide and Battle Scars |
| Ember Tick | Strider | Lava Bath and Ash Hide |
| Void Louse | Enderman | Stone Skin and Pearl Heart |
| Void Louse | Shulker | Thick Lid |
| Ague | Evoker | Soul Mend and Totem Bearer |
| Ague | Pillager | Blast Proof and Formation |
| Ague | Villager | Herb Healer and Hard Knocks |
| Ague | Vindicator | Thick Blood |
| Ague | Witch | Healing Draught and Rain Dance |
| Rot Mold | Creaking | Hard Heart |
| Rot Mold | Creeper | Grounded and Snow Crust |
| Rot Mold | Slime | Thick Gel and Sun Gel |
| Rot Mold | Sulfur cube | Hard Rind |
| Rust Bloom | Breeze | Steel Core |
| Rust Bloom | Iron golem | Iron Mend and Thick Plating |

### Notebook

- The species page shows the share of mobs with a parasite in each pool,
  from the counts of the last 3 days, and the parasite kind.
- Example text: "Warble Fly: 14% of the cows of the temperate biomes. Oxhide
  and Marbled Flank resist it."
- The first parasite that a player sees adds the page "Parasites" with the
  table of kinds.

## Balance simulation

- The 100-day runs add these cases:
  - A cow farm of 40 cows in 6 blocks, with no counter gene. The run shows
    the share of cows with a parasite each day.
  - A wolf and skeleton arms race in the cold category with 10 kills each
    day. The run shows the lead each day.
  - A display gene with no pressure, and a display gene under a bow pressure
    of 20 deaths each day.
- The run fails in these cases:
  - The farm with no counter gene is not full by day 7. Full means 90% or
    more of the cows. The balance run fills it on day 6.
  - With a counter gene at 60%, the median share of the farm after day 10
    is over 40%. The balance run gives a median of 28% to 33%.
  - Single days may reach about 50% with a counter gene at 60%. This does
    not fail the run: the cows with no counter gene keep the parasite until
    they die, and only the cows with the gene get the immunity.
  - A display gene with no pressure rises over 30%.
  - An arms race lead stays at +100 or -100 for 10 days.
