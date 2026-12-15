# Data packs

Data packs define the pressures, the genes, the families, the perks, the
player families, the inherited genes, the bosses, and the kin groups of the
mod.
Each entry is a JSON file at this path:

    data/<namespace>/originofspawns/<registry>/<name>.json

The registries are `pressure`, `gene`, `family`, `perk`, `player_family`,
`inherited_gene`, `boss`, and `kin`.
The world reads these files when it loads.
A file with an error stops the world from loading, and the log names the file.

## Pressure

A pressure is a cause of death.
A death counts for a pressure when it matches all the parts of the pressure.

    { "damage_types": "#minecraft:is_fire" }
    { "conditions": ["unreached"] }

| Field | Type | Default | Description |
|---|---|---|---|
| `damage_types` | damage type tag, with `#` | none | The damage types that count for this pressure |
| `conditions` | list of conditions | `[]` | The conditions of the death that must all be true |
| `weight` | number, 0 to 10 | `1` | Multiplies the selection rate of each gene that counters this pressure. Use a low weight for an event that occurs many times, for example a trade |
| `species_weights` | map of species id to number, 0 to 100 | none | A weight for a species in place of `weight`. For example, `{"minecraft:bat": 1}` makes a player kill of a bat count in full |

A pressure needs `damage_types`, `conditions`, or both.

| Condition | True when |
|---|---|
| `unreached` | The mob targeted a player, but did not damage a player before it died |
| `sunlight` | The sun set the mob on fire, and the fire killed it |
| `spotted` | The killer saw the mob from more than 8 blocks, for 2 seconds or more before the death |
| `alone` | No other mob of the same species was in 8 blocks |
| `crowd` | 3 or more mobs of the same species died in 8 blocks in 5 seconds. The condition is true for each of them |
| `critical` | A critical hit of a player killed the mob |
| `golem` | An iron golem killed the mob |
| `kin` | The mob died while it helped its kin against a player, or in the 5 seconds after its help ended |
| `parasite` | The mob had a parasite when it died |
| `player_death` | The mob killed a player. This is not a death of the mob. Each gene of the killer gets stronger |
| `in_water` | The mob died in water |
| `on_land` | The mob died out of water |
| `cold` | The mob died in a cold biome, or freezing killed it |
| `night` | The mob died while it was dark outside |
| `boat` | The killer was in a boat |
| `wolf` | A wolf killed the mob |
| `shield` | The killer blocked a hit with a shield in the 10 seconds before the death, or holds its shield up |
| `snow` | It snowed on the mob when it died |
| `warm` | The mob died in a biome that is not cold |
| `dry` | The mob died in a biome that is not wet |
| `shears` | Someone sheared the mob before its death, for example the mushrooms of a bogged |
| `smite` | The killer hit the mob with a weapon with the Smite enchantment |
| `day` | The mob died while it was bright outside |
| `fuse` | The mob is a creeper, and it died while its fuse burned |
| `bane` | The killer hit the mob with a weapon with the Bane of Arthropods enchantment |
| `raid` | The mob died as a part of a raid |
| `heart_far` | The heart of a creaking broke from a player or a blast, and the creaking was more than 16 blocks from its heart |
| `heart_trail` | The heart of a creaking broke from a player or a blast, and in the 30 seconds before, a player hurt the creaking and the heart showed the trail |
| `predator` | Another mob killed the mob |
| `player` | A player killed the mob |
| `zombie` | A zombie, or a mob of a zombie kind, killed the mob |
| `heat` | Fire killed the mob, or the mob died in a hot or a nether biome |
| `trade` | A player traded with the villager or the wandering trader. This is not a death. Each trade counts one time |
| `cure` | A player cured a zombie villager. This is not a death. It counts in the villager pool of the biome category of the cure |
| `protected` | At the end of each in-game day, the villager lives in a protected village. This is not a death. A protected village has an iron golem in 32 blocks of the villager, and a bed for each villager in 48 blocks |

The `raid` condition is also true when a raid starts. Each villager in 48
blocks of the center of the raid counts one time for each raid. A death from
a raider in an active raid also counts for `raid`.

The mod has these pressures: `fire`, `projectile`, `melee`, `explosion`,
`fall`, `unreached`, `sunlight`, `spotted`, `alone`, `crowd`, `critical`,
`golem`, `player_death`, `in_water`, `on_land`, `cold`, `night`, `boat`,
`contact`, `trident`, `wolf`, `shield`, `snow`, `warm`, `dry`, `shears`, `smite`, `day`,
`fuse`, `bane`, `raid`, `heart_far`, `heart_trail`, `predator`, `drown`,
`heat`, `hunger`, `player`, `zombie`, `trade`, `protected`, and `cure`.
The `player` pressure has the weight 0.5, and the `trade` pressure has the
weight 0.1.
A creeper that explodes does not die, so its blast does not count for a
pressure. A blast that kills a player counts for `player_death`.
The `contact` pressure uses the tag `#originofspawns:contact`: cacti and sweet
berry bushes. The `trident` pressure uses the tag `#originofspawns:trident`.
The `melee` pressure uses the tag `#originofspawns:melee`.
The `drown` pressure uses the tag `#originofspawns:drown`: drowning, and a
water mob that dries out. The `hunger` pressure uses the tag
`#originofspawns:hunger`: starvation.

A creaking that a heart protects takes no damage. It dies when its heart
breaks. The player that breaks the heart is the killer, so the death counts
for the pressures of a player kill, for example `alone` and `shield`. A blast
that breaks the heart counts for `explosion`. A heart that breaks for another
cause, for example when the creaking goes too far from it, gives no death
that counts.

## Gene

A gene is a trait that a species can carry.
It has gains and downsides, like a player perk.

    {
        "species": "minecraft:zombie",
        "counters": "originofspawns:fire",
        "family": "originofspawns:zombie/stalker",
        "sub_family": "originofspawns:zombie/predator",
        "gains": [
            { "type": "damage_taken", "damage_types": "#minecraft:is_fire", "multiplier": 0 }
        ],
        "downsides": [
            { "type": "attribute", "attribute": "minecraft:max_health", "amount": -4, "operation": "add_value" }
        ]
    }

| Field | Type | Default | Description |
|---|---|---|---|
| `species` | entity type, list, or tag | | The mobs that can carry the gene |
| `counters` | pressure id | | The pressure that makes the gene stronger |
| `family` | family id | | The main family tag. It gives 2 points |
| `sub_family` | family id | none | The sub family tag. It gives 1 point. Only a few genes have one |
| `gains` | list of effects | `[]` | The effects that help the mob |
| `downsides` | list of effects | `[]` | The effects that hurt the mob |
| `selection_rate` | number, 0 to 1 | `0.001` | The rise for each death, as a part of the distance to 100%. The fire genes of the mod use `0.003` |
| `mutation_rate` | number, 0 to 1 | `0.003` | The smallest chance that a new mob gets the gene |
| `decay_rate` | number, 0 to 1 | `0.01` | The loss for each Minecraft day, as a part of the frequency |
| `also_counters` | list of pressure ids | `[]` | More pressures that make the gene stronger, at the same rate. The parasite counter genes use `originofspawns:parasite` |
| `display` | boolean | `false` | A display gene: it rises each day with no pressure, mates prefer it, and it costs the mob (see "Species against species") |
| `mimics` | entity type, list, or tag | none | For a mimic gene, the real mobs that it copies. Its effects act only while one of them lives in the category, and it falls each day where all of them are extinct |

A gene that counters `crowd` also counters `kin`, at the same weight.

### Effects

Each effect has a `type` field.
A field with a value in parentheses is optional, and the value is its default.
Times are in seconds, and distances are in blocks.

#### Body and damage

| Type | Fields | Result |
|---|---|---|
| `attribute` | `attribute`, `amount`, `operation` | Changes an attribute of the mob. `operation` is `add_value`, `add_multiplied_base`, or `add_multiplied_total`. The `scale` attribute changes the size of the mob from the next tick |
| `damage_taken` | `damage_types`, `multiplier` | Multiplies the damage from these damage types. `0` makes the mob immune |
| `damage_taken_when` | `when`, `multiplier`, `radius` (`8`), `damage_types` (all) | Multiplies the damage that the mob takes while the state is true. The states `alone` and `grouped` use the radius. With `damage_types`, only the damage of this tag counts |
| `damage_dealt_when` | `when`, `multiplier`, `players_only` (`false`), `hits` (`any`) | Multiplies the damage that the mob deals while the state is true. With `players_only`, only the damage to players. `hits` is `melee`, `projectile`, or `any` |
| `damage_from` | `attackers`, `multiplier` | Multiplies the damage from these entity types, for example `minecraft:iron_golem` |
| `damage_from_item` | `items`, `multiplier` | Multiplies the melee damage from an attacker that holds an item of this tag, for example `#minecraft:pickaxes` |
| `sunburn` | `multiplier` | Multiplies the fire damage while the sun burns the mob. Other fire does normal damage |
| `sun_proof` | `when` (`always`), `after_water_seconds` (`0`) | The sun does not set the mob on fire while the state is true. With `after_water_seconds` above 0, only in the seconds after the mob was last in water |
| `freeze_immune` | | The mob does not freeze in powder snow, and a skeleton does not become a stray |
| `critical_immunity` | | A critical hit of a player does no extra damage to the mob |
| `speed_when` | `when`, `multiplier` | Multiplies the speed of the mob while the state is true |
| `attribute_when` | `when`, `attribute`, `amount`, `operation` | Changes an attribute of the mob while the state is true |
| `dodge_projectiles` | `chance`, `when` (`always`) | Each projectile has this chance to miss the mob. A missed projectile goes through the mob |
| `undying` | `health` (`4`) | One time in its life, a lethal hit leaves the mob with this health |
| `effect_immunity` | `effects` | These status effects do not affect the mob |
| `heal_multiplier` | `multiplier` | Multiplies each heal of the mob |
| `attack_interval` | `multiplier` | Multiplies the time between two melee attacks. `0.7` attacks faster |
| `water_damage` | `amount`, `interval` (`20`) | Damages the mob each `interval` ticks in water or rain |
| `air_loss` | `extra` | The mob loses this much more air each tick under water. Mobs that breathe under water, such as zombies, do not drown |
| `regenerate` | `amount`, `interval_seconds` (`3`), `idle_seconds` (`5`), `when` (`always`), `radius` (`8`), `others` (`0`) | Heals the mob after it was out of combat for `idle_seconds`, while the state is true. The group states use `radius`. With `others` above 0, the mob also needs that count of other mobs of its species in `radius` |
| `harm_when` | `when`, `amount`, `interval_seconds` (`4`) | Hurts the mob after each interval while the state is true. The damage is drying out, so fire resistance does not stop it |
| `damage_from_behind` | `multiplier` | Multiplies the damage from an attacker behind the mob |
| `damage_from_front` | `multiplier`, `hits` (`any`) | Multiplies the damage from an attacker in front of the mob |
| `damage_from_enchantment` | `enchantment`, `multiplier` | Multiplies the damage from a weapon with the enchantment, for example `minecraft:smite` |
| `reassemble` | `seconds` (`3`), `health` (`0.5`) | One time in its life, the mob falls apart in place of its death, and stands up again after `seconds` with this part of its health. While it is down, only a weapon with Smite hurts it, and a Smite hit stops the return |
| `thorns` | `damage`, `when` (`always`), `attackers` (all) | An attacker that hits the mob in melee takes this damage. With `attackers`, only the mobs of the list take it |
| `heal_once` | `threshold` (`0.5`), `amount` (none) | One time in its life, the mob heals when its health drops under this part of its maximum. With `amount`, it heals that much health. With no `amount`, it heals to full health |
| `swim_vertical` | `down` (`1`), `up` (`1`) | In water, the mob sinks faster with a `down` above 1, and swims up slower with an `up` under 1 |

The states for `when` are:

| State | True when |
|---|---|
| `always` | Always |
| `alone` | No other mob of the same species is in 8 blocks |
| `ambush` | The mob was not in combat for 10 seconds |
| `dark` | The light level at the mob is 6 or less |
| `bright` | The light level at the mob is 12 or more |
| `hunting_wounded` | The mob targets a player under half health |
| `in_water` | The mob is in water |
| `on_sand` | The mob stands on a block in the tag `#minecraft:sand` |
| `off_sand` | The mob does not stand on sand |
| `grouped` | Another mob of the same species is in 8 blocks |
| `on_land` | The mob is not in water |
| `deep` | The mob is 10 or more blocks under the sea level of the world |
| `above_sea_level` | The mob is at the sea level of the world or above it |
| `storm` | A thunderstorm is in the world |
| `on_fire` | The mob burns |
| `target_far` | The target of the mob is farther than 11 blocks |
| `falling` | The mob is in the air, out of water, and it fell more than 2 blocks |
| `sees_player` | The target of the mob is a player, and the mob sees the player |
| `in_rain` | Rain falls on the mob: the world has rain, the biome has rain and not snow, and nothing is above the mob. `storm` is different: it is true in a thunderstorm, also under a roof |
| `target_unreachable` | The mob has a target, and it finds no path that reaches it |
| `wet` | The mob is in water, or rain falls on it |
| `carrying_block` | The mob is an enderman that carries a block |
| `in_air` | The mob does not stand on the ground, and it is not in water or in lava |
| `not_shooting` | The mob did not shoot a fireball or a shulker bullet in the last 2 seconds |
| `mount_running` | The mob rides a mount that moves faster than half of the speed of the mount |
| `target_player` | The target of the mob is a player |
| `target_gold_armor` | The target is a player with at least one piece of gold armor |
| `target_no_shield` | The target is a player that does not hold a shield up |
| `chasing_player` | The target is a player farther than 4 blocks |
| `target_holds_warped_fungus` | The target is a player that holds warped fungus in a hand |
| `near_home` | The mob is in 16 blocks of the place where it spawned |
| `far_from_home` | The mob is farther than 32 blocks from the place where it spawned |
| `sunlit` | The mob is out of water and rain, in the daylight, under the open sky |
| `target_below` | The target of the mob is 2 or more blocks lower than the mob |
| `target_above` | The target of the mob is 2 or more blocks higher than the mob |
| `wounded` | The health of the mob is under half of its maximum |
| `snowing` | It snows on the mob: a storm in a biome where the storm is snow, with open sky above the mob |
| `not_snowing` | It does not snow on the mob |
| `on_snow` | The mob stands on snow or ice, or in a snow layer or powder snow |
| `off_snow` | The mob does not stand on snow or ice |
| `on_ice` | The mob stands on ice |
| `cold_biome` | The mob is in a biome that is cold enough for snow |
| `night` | It is dark outside |
| `target_frozen` | The target of the mob freezes, as in powder snow |
| `wet_ground` | The mob is in water, or stands on a block in the tag `#originofspawns:mud` |
| `dry_ground` | The mob is not in water and does not stand on mud |
| `on_rot_ground` | The mob stands on a block in the tag `#originofspawns:rot_ground`: mud, moss, or mycelium |
| `target_in_water` | The target of the mob is in water |
| `in_lava` | The feet of the mob are in lava |
| `out_of_lava` | The feet of the mob are not in lava |
| `in_fire` | The feet of the mob are in fire, soul fire, or lava |
| `on_soul_ground` | The mob stands on soul sand or soul soil, the blocks in the tag `#minecraft:soul_speed_blocks` |
| `off_soul_ground` | The mob does not stand on soul sand or soul soil |
| `day` | It is bright outside |
| `healthy` | The health of the mob is half of its maximum or more |
| `hunting_healthy` | The mob targets a player with half health or more |
| `target_weakened` | The target of the mob has the Weakness effect |
| `charged` | The mob is a charged creeper |
| `unseen` | The mob is behind the player, or the player did not look at it in the last 3 seconds. In `damage_dealt_when`, it asks this of each player that the mob damages. In other effects, it asks it of the target |
| `near_spawner` | A monster spawner is in 16 blocks of the mob |
| `far_from_spawner` | No monster spawner is in 16 blocks of the mob |
| `shell_open` | The mob is a shulker with its lid open, also a little |
| `shell_closed` | The mob is a shulker with its lid closed. A closed vanilla shulker has 20 armor, and arrows do not hurt it |
| `ridden` | A mob rides the mob, for example a pillager on a ravager |
| `raider_group` | 2 or more other raiders are in 8 blocks. A raider is a pillager, a vindicator, an evoker, a witch, an illusioner, or a ravager. The rider counts |
| `no_raider` | No other raider is in 8 blocks |
| `baby_near` | A baby of the same species is in 8 blocks, for example a polar bear cub near a polar bear. An effect with a radius, such as `damage_taken_when`, uses its radius in place of 8 blocks |
| `near_villager` | A villager is in 16 blocks. The wandering trader does not count |
| `no_villager_near` | No villager is in 16 blocks |
| `sprinting` | The entity sprints |
| `underground` | No sky is above the entity, or it is under y 40 |
| `pack_near` | A tame wolf or another player is in 12 blocks. It is for the player effects |
| `no_pack` | No tame wolf and no other player is in 12 blocks |
| `hot_biome` | The mob is in a hot biome, or in the Nether |
| `not_cold_biome` | The mob is in a biome that is not cold enough for snow |
| `in_raid` | The mob is a raider in an active raid |
| `not_in_raid` | The mob is not a raider in an active raid |
| `on_lead` | The mob is on a lead, or it follows a player that holds its food |
| `ridden_by_player` | A player rides the mob |
| `forest` | The mob is in a forest or a taiga biome |
| `on_road` | The mob stands on a block of the tag `#originofspawns:horse_roads`: a dirt path, gravel, or a road of stone |
| `has_chest` | The mob carries a chest, as a donkey, a mule, or a llama can |
| `on_camel_sand` | The mob stands on a block of the tag `#originofspawns:camel_sand`: sand, red sand, or sandstone |
| `off_camel_sand` | The mob does not stand on a block of the tag `#originofspawns:camel_sand` |
| `desert` | The mob is in a desert or a badlands biome |
| `flat_ground` | The mob stands on the ground, and the four blocks next to the block under it are solid: it is not on an edge or a perch |
| `fleeing` | The mob panics, or it runs from a mob or a player that it avoids. A villager in its panic activity flees |
| `not_fleeing` | The mob does not flee |
| `fits_color` | The color of the rabbit fits the biome: white in a biome of white rabbits, gold in a biome of gold rabbits, an other color in an other biome. A mob that is not a rabbit does not fit |
| `not_fits_color` | The color of the rabbit does not fit the biome |
| `in_plant` | The mob is in tall grass, a fern, a bush, or a flower |
| `not_desert` | The mob is not in a desert or a badlands biome |
| `in_berry_bush` | The mob stands in a sweet berry bush |
| `sleeping` | The mob sleeps, as a fox in the day |
| `baby` | The mob is a baby |
| `baby_on_land` | The mob is a baby out of water |
| `going_home` | A turtle goes to its home beach to lay its eggs |
| `playing_dead` | An axolotl plays dead |
| `woke_from_play_dead` | An axolotl stopped to play dead in the last 10 seconds |
| `lush_cave` | The mob is in a lush cave |
| `on_lily_pad` | The mob sits on a lily pad |
| `mossy_biome` | The mob is in a lush cave, a jungle, or a forest |
| `rolled_up` | An armadillo is rolled up, or it rolls up or out |
| `just_unrolled` | An armadillo unrolled in the last 3 seconds |
| `still_in_day` | It is day, and the mob does not move |
| `scrubland` | The mob is in a savanna or a badlands biome |
| `on_lava` | The mob is on or in lava |
| `off_lava` | The mob is not on or in lava |
| `ridden_on_lava` | A player rides the mob on lava |
| `still` | The mob does not move |
| `angry` | The mob has a target, or it is angry at a mob in its brain |
| `cold_ocean` | The mob is in a cold, a frozen, or a deep ocean |
| `warm_ocean` | The mob is in a warm or a lukewarm ocean |
| `in_village` | The mob is in a village: near a bed, a workstation, or a bell that a villager uses |
| `near_raid` | An active raid is at the position of the mob |
| `no_raid_near` | No active raid is at the position of the mob |
| `under_roof` | A block above the mob hides the sky |
| `school` | 3 or more other mobs of the same species are in the radius of the effect |
| `in_sea_plant` | The mob is in kelp or seagrass |
| `not_in_sea_plant` | The mob is not in kelp or seagrass |
| `near_surface` | The mob is in water, and the water surface is 3 or fewer blocks above it |
| `warm_day` | It is day, and the mob is in a warm or a hot biome |
| `in_river` | The mob is in a river biome |
| `in_ocean` | The mob is in an ocean biome |
| `still_water` | The mob is in water that does not flow |
| `near_coral` | A coral block, a coral, or a coral fan is in 8 blocks of the mob |
| `away_from_coral` | No coral is in 8 blocks of the mob |
| `over_sand` | Sand, gravel, or mud is under the mob, in 3 blocks |
| `mixed_school` | 3 or more other fish of the tag `#originofspawns:fish` are in the radius of the effect |
| `on_sea_floor` | The mob is in water and touches the floor under the water |
| `coral_nook` | A coral block, a coral, or a coral fan is in 2 blocks of the mob |
| `against_flow` | The mob swims against the flow of the water |
| `dark_water` | The mob is in water with a light level of 7 or less |
| `bright_water` | The mob is in water with a light level above 7 |
| `resting` | The mob is a bat that hangs and rests |
| `dancing` | The mob is a parrot that dances: a jukebox plays in 4 blocks of it |
| `flying` | The mob is a parrot or an allay that is not on the ground, or an ender dragon that does not sit on the portal |
| `in_jungle` | The mob is in a jungle biome |
| `not_in_jungle` | The mob is not in a jungle biome |
| `holding_item` | The mob holds an item in its main hand |
| `music_near` | A jukebox plays in 16 blocks of the mob |
| `no_music` | No jukebox plays in 16 blocks of the mob |
| `river_school` | The mob is in a river, and 3 or more other mobs of the same species are in the radius of the effect |
| `wither_armor` | The mob is a wither with its wither armor |

#### Hits

| Type | Fields | Result |
|---|---|---|
| `ignite_target` | `chance`, `seconds`, `hits` (`melee`) | Each hit has this chance to set the target on fire |
| `pierce_shields` | `blasts` (`false`), `melee` (`false`) | The projectiles of the mob go through shields, with their full damage. With `blasts`, the blast of a creeper also goes through shields, and the shield takes no damage. With `melee`, the melee hits of the mob also go through shields, for example the sting of a bee. The shield takes no damage from them |
| `effect_on_hit` | `effect`, `seconds`, `amplifier` (`0`), `chance` (`1`), `when` (`always`), `hits` (`melee`) | Each hit gives the target a status effect, while the state is true. `hits` is `melee`, `projectile`, or `any`. A thrown trident is a projectile. A projectile that a shield blocks gives no effect |
| `pull_down_on_hit` | `blocks` | Each hit on a player in water pulls the player down by up to this many blocks. A block stops the pull |
| `drag_under` | `seconds`, `sink_speed` (`0.12`) | When the mob hits a player in water, it holds on, and both sink. The player breaks free with a hit on the mob, or when the player leaves the water |
| `break_boats` | `hits` (`3`) | The hits on a boat or on its rider break the boat after this many hits. The riders fall out |
| `lightning_on_hit` | `storm_only` (`true`) | A projectile hit calls lightning on a target under the open sky. With `storm_only`, only in a thunderstorm |
| `drain_food` | `amount`, `heal` (`0`), `chance` (`1`), `hits` (`melee`) | Each hit of the kind in `hits` has the chance to take food points from a player, and heals the mob |
| `leech_xp` | `amount`, `hits` (`melee`) | Each hit of the kind in `hits` takes XP points from a player. The mob drops the XP that it took when it dies, and no other XP |
| `rally` | `per_ally`, `max`, `radius` (`6`) | Adds damage for each mob of the same species in the radius, up to `max`. `0.1` is 10% |
| `convert_villagers` | | A villager that the mob kills always becomes a zombie villager |

#### Groups

| Type | Fields | Result |
|---|---|---|
| `effect_on_hurt` | `effect`, `seconds`, `amplifier` (`0`), `cooldown_seconds` (`0`), `ink` (`false`), `ally_radius` (`0`), `player_radius` (`0`), `hits` (`any`), `when` (`always`), `attackers` (all) | When an attacker hurts the mob with a hit of the kind in `hits`, the attacker gets a status effect, after each cooldown. `ink` also sprays a cloud of ink. With an `ally_radius` above 0, the mobs of its species in the radius get the effect, and the attacker does not. With a `player_radius` above 0, the players in the radius get the effect, and the attacker does not |
| `barrage` | `group` (`3`), `radius` (`16`) | When the mob shoots at a player, and this many skeletons of its species in the radius target that player and see the player, they get the same wait to the next shot. Then they all shoot at the same time |
| `call_on_hurt` | `radius`, `smoke` (`false`), `cooldown_seconds` (`0`), `mobs` (none) | When the mob is hurt, the mobs of its species in the radius attack the attacker. With `mobs`, the mobs of the list answer in place of its species. `smoke` also makes a column of smoke. The call waits for its cooldown |
| `share_damage` | `fraction`, `radius` (`8`) | A part of the damage that the mob takes goes to the mobs of its species in the radius |
| `share_healing` | `radius` (`6`) | When the mob heals, the mobs of its species in the radius heal by the same amount |
| `call_on_hit` | `radius`, `hits` (`melee`) | When the mob hits a player, the mobs of its species in the radius target that player |
| `ally_effect_on_hit` | `effect`, `seconds`, `amplifier` (`0`), `radius` (`12`), `hits` (`melee`) | When the mob hits a player, the other mobs of its species in the radius get the status effect. The mob itself does not get it |
| `call_on_sight` | `radius`, `cooldown_seconds` (`30`), `when` (`always`) | When the mob first targets a player, the mobs of its species in the radius target that player. The call comes only while the state is true |
| `grave_call` | `chance`, `max_calls` (`2`), `radius` (`8`) | When the mob is hurt, it has a chance to call a new mob of its species, with no genes |
| `jockey` | `chance`, `mount` | When the mob spawns in a natural way, it has this chance to ride a new mob of the mount type |
| `brood` | `extra` | When the mob spawns in a natural way, this many more mobs with the same genes spawn near it |
| `runt` | `chance`, `baby_health_multiplier` (`0.5`) | The mob has a chance to spawn as a baby. Baby zombies spawn only through this effect |

#### Behavior

| Type | Fields | Result |
|---|---|---|
| `leap` | `min_distance` (`3`), `max_distance` (`5`), `cooldown_seconds` (`5`), `miss_stun_seconds` (`1`), `medium` (`ground`), `when` (`always`) | The mob leaps at its target while the state is true. A leap that reaches the target does a normal hit. After a missed leap, it cannot move for a short time. `medium` is `ground`, `water` for a dash through water at a target in water, or `breach` for a jump out of the water at a target on land up to 3 blocks higher |
| `water_pull` | `radius`, `strength` (`0.01`) | Pulls the players in water in the radius slowly toward the mob. Players in creative or spectator mode do not move |
| `trident_chance` | `chance` | The mob has this chance to spawn with a trident in an empty hand or in place of a fishing rod. This adds to the vanilla chance |
| `throw_rate` | `multiplier`, `when` (`always`) | While the state is true, multiplies how often the mob throws or shoots with a ranged attack, also with a bow. `2` throws two times as often. With a bow, it changes the draw and the wait together |
| `draw_time` | `multiplier` | Multiplies the time that the mob draws its bow, or loads its crossbow. `1.25` draws 25% slower |
| `throw_range` | `multiplier`, `target`, `when` (`always`) | While the state is true, multiplies the throw range at a target. A range past the follow range of the mob needs more follow range too. `target` is `wet`, for a target in water or in a boat, `dry`, or `any` |
| `keep_distance` | `blocks` | While the mob shoots with a bow, it walks back from a target nearer than this. A mob with the vanilla ranged attack, such as the llama, walks away from the target: first in a straight line, then to a random place away from it. It still attacks |
| `arrow_spread` | `multiplier` | Multiplies the spread of the arrows of the mob. `0` makes each arrow fly straight |
| `scavenge_tridents` | `radius` (`2`) | The mob takes a trident that a player threw near it into its empty hand, and keeps it |
| `no_weapon_drop` | | The item in the hand of the mob does not drop when the mob dies |
| `hunt` | `invisible_radius` (`0`), `wounded_range_multiplier` (`1`) | The mob finds invisible players in the radius, and players under half health farther away |
| `frenzied_targeting` | `chance`, `interval_seconds` (`10`), `radius` (`8`) | Now and then, the mob targets the nearest mob of a different species. A zombie, husk, or drowned does not target its kin |
| `lurk` | `radius` (`6`), `ignite` (`false`) | The mob does not move while its target player faces it, until the player is in the radius. With `ignite`, a creeper lights its fuse when its target is in the radius and in sight |
| `burrow` | `player_radius` (`24`), `rise_seconds` (`2`), `blocks` (`#originofspawns:burrowable`), `night_only` (`true`), `stun_seconds` (`0`), `near_player` (`false`) | The mob can spawn 2 blocks under the ground near a player and rise. It rises only through the blocks in the tag. After it rises, it cannot move for `stun_seconds`. With `near_player`, it rises next to the nearest player |
| `sidestep` | `range` (`12`), `distance` (`4`), `cooldown_seconds` (`10`), `aimed` (`false`) | When a player looks at the mob from farther than the range, the mob moves to the side. With `aimed`, it moves when a player in the range draws a bow, a crossbow, or a trident and looks at it |
| `climb` | | The mob climbs walls, like a spider. It cannot climb glass |
| `throw_effect` | `effect`, `seconds`, `amplifier` (`0`), `min_range` (`0`), `range` (`8`), `cooldown_seconds` (`8`) | The mob throws at its target, which gives a status effect. The target must be between `min_range` and `range` |
| `pick_up_items` | | The mob picks up items. A raider with no inventory of its own, such as a pillager or a vindicator, keeps them in a sack of 5 slots, and drops them when it dies. A vindicator keeps its axe |
| `no_conversion` | | The mob does not convert to a different species in water |
| `siege` | `break_seconds` (`10`), `door_seconds` (`12`), `also_breaks` (none) | The mob breaks doors on each difficulty, and breaks the blocks in the tag `#originofspawns:siege_breakable`. A block takes `break_seconds`, and a door takes `door_seconds`. The vanilla door time is 12 seconds. `also_breaks` is a block tag that the mob also breaks, for example `#originofspawns:shatterable`. It obeys the `mobGriefing` gamerule |
| `raise_victim` | | A player that the mob kills rises as a mob of its species, with its genes |
| `attract_golems` | `radius` (`16`) | Iron golems in the radius attack the mob before other targets |

#### Senses

| Type | Fields | Result |
|---|---|---|
| `silence` | `idle` (`false`), `hurt` (`false`), `steps` (`false`), `death` (`false`) | Stops these sounds of the mob |
| `loud` | `multiplier` | Multiplies the volume of the sounds of the mob, also its steps, the fuse of a creeper, and the sounds of a wolf and a bee. The steps of the polar bear, the goat, the panda, the llama, and the iron golem also get louder. The buzz of a bee does not change |
| `translucent` | `max_light` (`7`), `opacity` (`0.1`), `blocks` (none), `night_only` (`false`), `when` (`always`), `also` (`always`) | The client draws the mob translucent at this light level or lower. With `blocks`, only while its feet or its eyes are in a block of this tag. With `night_only` (`false`), only while it is dark outside. With `when` (`always`) and `also` (`always`), only while both states are true. Other mobs still see it |
| `glowing` | `when` (`always`), `player_radius` (`0`) | The mob glows while the state is true, so that players see it through walls. With `player_radius` above 0, it glows only while a player is in that radius |
| `aura` | `effect`, `amplifier` (`0`), `radius`, `interval_seconds` (`2`), `particles` (`false`), `in_water_only` (`false`), `seconds` (none), `allies` (`false`), `when` (`always`) | While the state is true, gives a status effect to the players near the mob. The effect lasts `seconds`, or until the next renewal when there is no `seconds`. With `in_water_only`, only the players in water get it. With `allies`, the mobs of its species get it instead of the players |
| `ignored_by` | `mobs`, `when` (`always`) | Mobs of these types do not target the mob while the state is true |
| `see_invisible` | `radius` | The mob sees invisible entities in the radius as if they were visible |
| `sneak_blind` | `radius` | The mob does not see a sneaking entity farther than the radius |
| `lure` | `radius` (`6`), `reset_seconds` (`20`), `multiplier` (`2`) | A light hangs in front of the mob. When a player comes into the radius, the light goes out, and the next hit does more damage. The light shows again after `reset_seconds` with no player near |

#### Death

| Type | Fields | Result |
|---|---|---|
| `death_burst` | `damage`, `radius` | When the mob dies, it damages the players in the radius |
| `death_cloud` | `effect`, `seconds`, `amplifier` (`0`), `radius`, `cloud_seconds` (`5`) | When the mob dies, it leaves a cloud that gives a status effect |
| `freeze_on_hit` | `seconds`, `chance` (`1`), `hits` (`melee`) | Each hit freezes the target as powder snow does. The freeze stays full for `seconds`. Leather armor stops it |
| `freeze_attacker` | `seconds` | An entity that hits the mob in melee freezes for `seconds` |
| `freeze_aura` | `radius`, `rate` (`60`), `when` (`always`) | While the state is true, the players in the radius start to freeze. The freeze grows each second by `rate` ticks. The game takes away 40 ticks each second, so a `rate` above 40 makes it grow. It stops 1 second past full |
| `fan_shot` | `arrows` (`3`), `angle` (`15`), `cooldown_seconds` (`10`), `when` (`always`) | When the mob shoots its bow while the state is true, it also shoots more arrows in a fan, one time in each cooldown. `arrows` includes the normal shot. A llama spits gobs in a fan in the same way |
| `arrow_knockback` | `multiplier` | The projectiles of the mob push the target back more. `2` pushes two times as far |
| `walk_on_powder_snow` | | The mob walks on powder snow and does not sink, as with leather boots. It also finds paths on top of powder snow |
| `arrow_effect` | `effect`, `seconds`, `amplifier` (`0`) | The arrows of the mob carry a status effect, as a tipped arrow does. A stronger effect of the same kind replaces a weaker one |
| `death_block` | `block` | When the mob dies, the block goes where it died. It goes only in air, and not where a player stands |
| `armor_break` | `multiplier`, `frozen_only` (`false`), `hits` (`projectile`) | The hits of the mob of the kind in `hits` damage the armor of a player more. `2` damages it two times as much. With `frozen_only`, only on a player that freezes |
| `gaze_effect` | `effect`, `seconds`, `amplifier` (`0`), `range` (`16`), `interval_seconds` (`2`) | A player in the range that looks at the mob gets the status effect, as the enderman checks a look, with a clear line of sight |
| `call_on_death` | `radius` | When the mob dies, the mobs of its species in the radius target the player that killed it |
| `heal_on_ally_death` | `amount`, `radius` | The mob heals by the amount when another mob of its species dies in the radius |
| `hidden_from_afar` | `blocks`, `when` (`always`) | While the state is true, players farther than `blocks` do not see the mob. It is not the invisibility effect |
| `ghost_arrows` | `blocks` | Players farther than `blocks` do not see the arrows of the mob while they fly |
| `heal_on_hit` | `amount`, `hits` (`melee`), `when` (`always`) | Each hit of the mob heals it by the amount, while the state is true |
| `regrow` | `seconds`, `heal` (`0`) | After a shear, the mushrooms of a bogged grow back after the seconds, and it heals by `heal` |
| `parry` | `cooldown_seconds` (`6`) | The mob takes no damage from one melee hit, one time in each cooldown. A shield sound plays |
| `cleave` | `part` (`0.5`), `radius` (`2`), `targets` (none) | Each melee hit also hurts the other players in the radius of the target, with this part of the attack damage of the mob. With `targets`, a list or a tag of entity types, it hurts the other entities of the list instead of the players. The mob itself and the target do not take it. A cleave does not cleave again |
| `skull_shot` | `cooldown_seconds` (`10`), `min_range` (`6`), `max_range` (`16`) | One time in each cooldown, the mob shoots a wither skull at its target player in the range, if it can see the player |
| `death_spawn` | `entity`, `count` (`1`), `life_seconds` (`30`) | When the mob dies, this many mobs of this type come out and attack the killer. A vex lives for `life_seconds` |
| `soul_hunger` | `per_player`, `max`, `seconds` (`10`) | The mob does more melee damage for each player that it hit in melee in the last `seconds`, up to `max`. `0.2` is 20% for each player |
| `damage_to` | `targets`, `multiplier` (`1`), `fire_seconds` (`0`) | The hits of the mob do more damage to entities of the tag in `targets`, and set them on fire for `fire_seconds` |
| `knockback` | `multiplier`, `hits` (`melee`) | The hits of the mob push the target back more. `2` pushes two times as far |
| `snowball_damage` | `damage` | Snowballs do this damage to the mob, as they do to a blaze |
| `water_sensitive` | | Water hurts the mob, as it hurts a blaze or an enderman: splash water, rain, and water |
| `disarm` | `chance`, `cooldown_seconds` (`10`), `hits` (`projectile`) | Each hit has the chance to make a player drop the item in the main hand. A player loses an item one time in each cooldown at most. An item with Curse of Binding does not drop |
| `death_effect` | `effect`, `seconds`, `amplifier` (`0`), `radius`, `when` (`always`), `allies` (`false`) | When the mob dies while the state is true, the players in the radius get a status effect. With `allies`, the mobs of its species get it instead |

#### Pillagers

The bow and arrow effects of the skeletons also act on the crossbow of a
pillager: `draw_time`, `throw_rate`, `throw_range`, `arrow_spread`,
`arrow_effect`, `arrow_knockback`, `ghost_arrows`, and `pierce_shields`. A bolt
that hits counts as a `projectile` hit. `throw_rate` divides both the load and
the wait after the load.

| Type | Fields | Result |
|---|---|---|
| `rocket_chance` | `chance` | Each crossbow shot has this chance to be a firework rocket with one red star. The rocket breaks no blocks |
| `rocket_shot` | `cooldown_seconds` (`10`), `range` (`16`) | After each cooldown, the mob shoots a firework rocket at a target in the range |
| `rocket_blast` | `multiplier` | Multiplies the blast radius of the rockets of the mob. The vanilla radius is 5 |
| `patrol_size` | `extra` (`1`) | A patrol that this mob spawns in gets this many more pillagers. A raid does not change |

#### Evokers

The fang effects change the evoker fangs of the attack spell. The vex
effects change the vexes that the mob summons with its vex spell or with
`decoy`. The vexes of `death_spawn` have no owner, so the vex effects do not
change them. A vex has no genes of its own.

| Type | Fields | Result |
|---|---|---|
| `fang_damage` | `multiplier`, `targets` (none) | Multiplies the damage of the fangs of the mob. The fangs do 6 damage in vanilla. With `targets`, only the damage to the entities of this tag changes |
| `fang_effect` | `effect`, `seconds`, `amplifier` (`0`), `chance` (`1`) | Gives the status effect to each target that the fangs hurt |
| `fang_launch` | `blocks` (`1`) | Each fang hit throws the target this many blocks up |
| `fang_heal` | `amount` | Each fang hit heals the mob this much health |
| `spell_interval` | `multiplier` | Multiplies the time between the fang spell (vanilla 5 seconds) and the vex spell (vanilla 17 seconds). `0.7` is 30% less time. The sheep spell does not change. More than one effect multiplies together |
| `fang_line` | `fangs` | The number of fangs in the line. Vanilla has 16 fangs, one each 1.25 blocks. With more than one effect, the largest number counts |
| `fang_ring` | `range` | The mob casts the ring of fangs in place of the line when its target is in this range. Vanilla is 3 blocks. With more than one effect, the largest range counts |
| `vex_count` | `count`, `when` (`always`) | The number of vexes of the vex spell. Vanilla is 3. With more than one effect, the largest number counts |
| `vex_health` | `multiplier` | Multiplies the maximum health of the vexes of the mob. A vex has 14 health |
| `vex_damage` | `multiplier` | Multiplies the attack damage of the vexes of the mob |
| `vex_life` | `multiplier`, `when` (`always`) | Multiplies the life of the vexes of the mob. A vex lives 30 to 119 seconds in vanilla |
| `vex_effect` | `effect`, `seconds`, `amplifier` (`0`), `chance` (`1`) | Gives the status effect to each target that a vex of the mob hits |
| `vex_heal` | `amount` | Each hit of a vex of the mob heals the mob this much health |
| `hex` | `effect`, `seconds`, `amplifier` (`0`), `range` (`16`), `cooldown_seconds` (`15`) | One time in each cooldown, the mob gives its target the effect, if the target is in the range and the mob sees it. It throws no item. The mob and the target show the spell particles of the evoker, in the color of the effect. Each hex has its own cooldown |
| `decoy` | `count` (`1`), `cooldown_seconds` (`20`) | When an attacker hurts the mob, the mob summons this many vexes that attack the attacker, one time in each cooldown |

#### Witches

"Thrown potions" are the potions that a witch throws at a target. The
potions that heal a raider in a raid do not change. `throw_rate` changes the
time between two throws (vanilla 3 seconds), `throw_range` multiplies the
range of the throw (vanilla 10 blocks), and `arrow_spread` multiplies the
spread of the thrown potions.

| Type | Fields | Result |
|---|---|---|
| `potion_duration` | `multiplier` | Multiplies the time of the effects of the thrown potions. An effect with no time, such as Harming or Healing, does not change. More than one effect multiplies together. It also changes the effect of `potion_extra` |
| `potion_level` | `levels` (`1`) | Makes the effects of the thrown potions this many levels stronger. An effect with no time, such as Harming, does not change |
| `potion_swap` | `from`, `to`, `seconds` (none) | The effect `to` takes the place of the effect `from`. It keeps the time and the level, or it lasts `seconds` |
| `potion_extra` | `with`, `effect`, `seconds`, `amplifier` (`0`) | A thrown potion with the effect `with` also gives `effect` |
| `potion_lingering` | | The thrown potions are lingering potions. They leave a cloud, as the lingering potion of a player does |
| `potion_count` | `count` (`2`), `spread_degrees` (`8`) | The mob throws this many potions in one throw, this many degrees apart. With more than one effect, the largest number counts |
| `potion_splash` | `multiplier` | Multiplies the radius of the splash (vanilla 4 blocks) and the start radius of a lingering cloud (vanilla 3 blocks) |
| `potion_damage` | `multiplier`, `targets` (none), `when` (`always`) | Multiplies the damage of the potions of the mob, for example Harming. With `targets`, only the damage to the entities of this tag changes |
| `potion_shards` | `damage` | A thrown potion that breaks on a living entity does this much damage to it |
| `potion_heal` | `amount` | A thrown potion that breaks on a living entity heals the mob this much health |
| `drink` | `potion`, `when`, `cooldown_seconds` (`0`), `seconds` (none) | The mob drinks the potion while the state is true, one time in each cooldown. It does not drink when it already has each lasting effect of the potion. A drink takes the vanilla time, and the mob is slow while it drinks. With `seconds`, the effects last this long. `potion` is a potion id, such as `minecraft:strong_swiftness` |
| `shared_drink` | `radius` (`4`) | When the mob ends a drink, the monsters in the radius get the same effects. Each drink counts, also a vanilla drink. A monster is a hostile mob |
| `heal_throw` | `radius` (`8`), `cooldown_seconds` (`15`), `when` (`always`) | One time in each cooldown, the mob throws a splash potion of Healing at the nearest hurt monster in the radius that it sees. It does not throw at its own target. An undead monster gets Harming, which heals it. The vanilla raid heal stays |
| `heal_drink_rate` | `multiplier`, `when` (`always`) | Multiplies the chance that a hurt witch drinks a potion of Healing while the state is true. The vanilla chance is 5% in each tick |

#### Endermen

A teleport goes to a free place: the mob fits there, on a block that it can
stand on, out of liquid. If a teleport finds no free place, it does not
teleport, and its cooldown does not start. The teleports work on each mob.

| Type | Fields | Result |
|---|---|---|
| `teleport_to_target` | `cooldown_seconds` (`6`), `when` (`always`), `min_distance` (`4`) | One time in each cooldown, while the state is true, the mob teleports next to its target, 1.5 or 2.5 blocks from it. Only when the target is farther than `min_distance` |
| `teleport_behind` | `cooldown_seconds` (`10`) | After a melee hit, the mob teleports behind its target, one time in each cooldown |
| `escape_teleport` | `threshold` (`0.25`), `heal` (`10`), `range` (`16`) | One time in the life of the mob, under this part of its maximum health, it teleports to a random place in the range and heals |
| `blast_teleport` | `cooldown_seconds` (`20`), `range` (`16`) | When an explosion hurts the mob, it teleports to a random place in the range and takes no damage, one time in each cooldown |
| `aimed_teleport` | `when` (`always`) | While the state is true, each random teleport of an enderman goes next to its target |
| `projectile_teleport` | `cooldown_seconds` (`8`), `range` (`16`) | When a projectile hurts the mob, it teleports to a random place in the range, one time in each cooldown |
| `teleport_strike` | `multiplier`, `seconds` (`5`) | The first melee hit in `seconds` after a teleport does more damage. The vanilla teleports of an enderman also count |
| `teleport_target_on_hit` | `chance`, `range` (`8`) | Each melee hit has this chance to teleport the target to a random place in the range, as a chorus fruit does |
| `stare_effect` | `effect`, `seconds`, `amplifier` (`0`), `range` (none) | A player that stares at the face of the mob gets the effect. The stare is the vanilla stare test of the enderman, in the follow range of the mob. With `range`, the stare counts only in that many blocks, and the follow range and `stare_range` do not change it. A carved pumpkin stops it |
| `stare_range` | `multiplier` | Multiplies the stare range, which is the follow range of the mob, 64 blocks for an enderman. It changes the anger and `stare_effect` |
| `stare_through_pumpkin` | | A carved pumpkin does not stop the stare |
| `block_throw` | `damage` (`4`), `min_range` (`4`), `range` (`12`), `cooldown_seconds` (`8`) | One time in each cooldown, an enderman throws its carried block at its target in the range, if it sees it. The block hurts the first entity that it hits. Where it lands, it puts the block down if `mobGriefing` is on, else it drops nothing. `throw_rate` changes the cooldown |
| `thrown_block_damage` | `multiplier` | Multiplies the damage of the thrown block |
| `thrown_block_effect` | `effect`, `seconds`, `amplifier` (`0`), `when` (`always`) | The thrown block gives the effect to the entity that it hits, if the state of the thrower is true at the hit |
| `thrown_block_shield` | `seconds` | A shield that stops the thrown block is useless for this many seconds |
| `pickup_blocks` | `blocks` | An enderman can also pick up the blocks of this tag. It obeys `mobGriefing` |
| `water_damage_taken` | `multiplier`, `splash_only` (`false`) | Multiplies the damage that water does to a mob that water hurts: water, rain, and a splash potion of water. With `splash_only`, only the splash potion. `water_damage` is different: it makes water hurt a mob |
| `pearl_chance` | `chance` | A thrown ender pearl makes an endermite with this gene with this chance, not 5% |
| `lifespan` | `seconds` (none), `multiplier` (`1`), `endless` (`false`) | Sets the life of an endermite. Vanilla is 2 minutes. With `seconds`, it lives this long, else the multiplier changes the vanilla life. With `endless`, it does not die of age. The longest life counts |
| `life_on_hit` | `seconds` | Each melee hit of an endermite adds this many seconds to its life |
| `age_spawn` | `count` (`2`) | When an endermite dies of age, this many endermites come out, with genes from the pool |
| `call_others` | `mobs`, `radius` (`16`) | When the mob hits a player, the mobs of this list or tag in the radius that have no target attack the player |

`brood` has the option `pool_genes` (`false`). With it, the extra mobs get
genes from the pool, as new mobs. A brood and a burrow also start at an
event, such as an endermite from an ender pearl.

#### Cubes

A cube is a slime or a magma cube. The pieces of a split have the genes of
the cube that split. They are not new mobs, so they get no genes from the
pool. A gene acts at each size. A cube hits with a touch, and the hit
effects of the mob, such as `effect_on_hit`, work on a touch hit.

| Type | Fields | Result |
|---|---|---|
| `split_count` | `count` (none), `extra` (`0`) | Changes the number of pieces. Vanilla makes 2 to 4. With `count`, the split always makes this many. Else it makes `extra` more. The fixed count counts first, and the extras add up |
| `split_effect` | `effect`, `seconds`, `amplifier` (`0`) | The pieces get the status effect |
| `split_jump` | `blocks` (`3`), `toward_killer` (`false`) | The pieces jump about this many blocks away from the place of the cube, or toward the killer |
| `split_area_effect` | `effect` (none), `seconds` (`0`), `amplifier` (`0`), `fire_seconds` (`0`), `radius` (`3`) | At the split, the players in the radius get the status effect, or burn, or both |
| `spawn_size` | `size` (`4`), `chance` | When a cube spawns in a natural way or from a spawner, it has this size with this chance. The other sizes share the rest of the chance |
| `tiny_damage` | | A cube of size 1 does damage with its touch |
| `grow` | `seconds` (`60`), `max_size` (`4`) | After this many seconds out of combat, the cube grows one size, up to `max_size`, and heals to the health of its new size |
| `bud` | `seconds` (`30`) | Each this many seconds out of combat, a cube of size 1 buds off the cube. The bud has its genes, but it makes no buds |
| `hop` | `wait_multiplier` (`1`), `distance_multiplier` (`1`), `height_multiplier` (`1`) | Changes the hop. `0.77` as the wait hops 30% more often. More than one effect multiplies together |
| `landing_damage` | `damage`, `radius` (`2`) | When the cube lands, it does this damage to the players in the radius |
| `landing_effect` | `effect`, `seconds`, `amplifier` (`0`), `radius` (`2`) | When the cube lands, the players in the radius get the status effect |
| `landing_armor_damage` | `amount`, `radius` (`2`) | When the cube lands, each armor piece of the players in the radius takes this much damage |
| `landing_shield_stop` | `seconds` | When the cube lands on a player that holds up a shield, the shield is useless for this many seconds |
| `touch_reach` | `blocks` (`1`) | The touch attack reaches this many blocks farther. More than one effect adds up |
| `shield_break` | `seconds` (`5`) | A touch hit on a player that holds up a shield makes the shield useless for this many seconds |
| `hop_back` | `blocks` (`3`) | After a melee hit, the mob hops about this many blocks back. It works on each mob |
| `fire_trail` | `interval_seconds` (`3`), `seconds` (`4`) | The mob leaves fire at its place one time in each interval. The fire does not spread or burn blocks, and it goes away. It obeys `mobGriefing` |
| `fire_aura` | `seconds` (`2`), `radius` (`2`), `interval_seconds` (`5`) | One time in each interval, the players in the radius burn for the seconds |
| `fireball_shot` | `cooldown_seconds` (`10`), `min_range` (`6`), `range` (`16`) | One time in each cooldown, the mob shoots the small fireball of a blaze at its target in the range, if it sees it |
| `fire_on_hurt` | `seconds` (`3`) | An attacker that hits the mob in melee burns for this many seconds |
| `lava_exit_fire` | `fire_seconds` (`8`), `seconds` (`10`) | For `seconds` after the mob leaves lava, its melee hits set the target on fire for `fire_seconds` |
| `lava_pool` | `seconds` (`3`) | When the mob dies, it leaves a lava source at its place for the seconds. The lava does not flow. It obeys `mobGriefing` |
| `blast_heal` | `fraction` (`0.5`) | An explosion does no damage to the mob. It heals the mob for this part of the damage |

`death_burst` has the option `fire_seconds` (`0`): the players in the radius
also burn. `water_damage` stops while a fire immune mob has Fire Resistance.
`water_damage_taken` also works on a mob that `water_damage` hurts.

#### Nether mobs

A piglin, a piglin brute, a hoglin, and a zoglin keep their target in their
brain, and the target that a gene gives them goes there too, so the calls of
the genes work on them. The tusk hit of a hoglin and of a zoglin runs the hit
effects of the mob. `attack_interval` also changes the attack cooldown of a
mob with a brain. `shield_break` works on each melee hit. The zombified piglin
is its own species for the genes: no zombie gene and no zombie family goes to
it. `runt` works on each species that has babies.

| Type | Fields | Result |
|---|---|---|
| `anger_range` | `multiplier` | When something hurts the mob, its call for help reaches this many times as far. A llama with this gene calls the llamas in its follow range times the multiplier. A vanilla llama calls no one. On a polar bear, an adult with the gene hears a hurt cub from this many times as far |
| `anger_time` | `multiplier` | Multiplies the time that the mob stays angry. On a mob with an anger timer, such as the zombified piglin, the wolf, the bee, the polar bear, and the iron golem, it multiplies the timer. On a mob with no anger timer, such as the dolphin and the panda, it multiplies the time that the mob keeps its target out of sight (15 seconds in vanilla). On a llama, it multiplies the number of spits before the llama forgets the attacker (1 in vanilla) |
| `anger_after_death` | `seconds` (`300`) | When a player dies, a mob that is angry at the player stays angry at the player for this many seconds. A mob with no anger timer, such as the dolphin, the panda, and the llama, gets a grudge: when the mob fought the player in 32 blocks of the death, it targets the player again when it sees the player in its follow range, until the time ends. The grudge stays when the world saves |
| `self_effect_on_hurt` | `effect`, `seconds`, `amplifier` (`0`), `damage_types` (none) | When something hurts the mob, the mob itself gets the effect. With `damage_types`, only that damage counts |
| `self_effect_on_hit` | `effect`, `seconds`, `amplifier` (`0`) | After each melee hit, the mob itself gets the effect |
| `effect_on_ally_death` | `effect`, `seconds`, `amplifier` (`0`), `radius` (`16`) | When another mob of its species dies in the radius, the mob gets the effect |
| `spawn_enchantment` | `enchantment`, `level` (`1`) | When the mob spawns, the item in its main hand gets the enchantment |
| `conversion_time` | `seconds` | The time in the Overworld after which a piglin or a piglin brute turns into a zombified piglin, and a hoglin into a zoglin. Vanilla is 15 seconds. The longest time counts |
| `gold_armor_attack` | `chance` | The piglin attacks a player in gold armor with this chance. It rolls one time for each player that it sees |
| `no_fear` | `fears` | Stops vanilla fears: `soul_fire`, `zombified_piglin`, `warped_fungus`, `nether_portal`, `respawn_anchor`, and `piglin` |
| `fear_guard` | `fear`, `radius` (`8`) | The mobs of its species in the radius act as if they had no fear of this kind, while they are near the mob |
| `guard_gold` | `radius` (`16`) | When a player breaks a gold block or opens a chest in the radius, the mob attacks the player |
| `shatter_armor` | `threshold` (`0.25`) | Each melee hit breaks each worn armor piece of the target with less than this part of its durability left |
| `hit_throw` | `height_multiplier` (`1`), `distance_multiplier` (`1`) | Changes the throw of the hit of a hoglin or a zoglin. More than one effect multiplies together |
| `run_strike` | `blocks` (`6`), `multiplier` | The first melee hit after a run of this many blocks does more damage |
| `eat_items` | `items`, `heal` (`2`) | The mob eats the items of the list on the ground next to it, and heals for each |
| `hunt_mobs` | `mobs` | While the mob has no target, it attacks the nearest mob of the list that it sees. A creeper runs from a mob that hunts creepers |
| `player_first` | `radius` (`16`) | In its target choice, the mob takes a player in the radius first |
| `smite_resist` | `multiplier` | Multiplies the extra damage that Smite does to the mob |

New options: `rally` has `angry_only` (`false`), so that only the angry mobs
of the species count. `brood` has `baby_chance` (`0`). `effect_on_hit` has
`targets` (none), a list or tag of the mobs that get the effect.
`call_on_sight` has `mobs` (none), the mobs that answer the call in place of
the species. The bow genes work on the crossbow of a piglin: `draw_time`,
`throw_rate`, `throw_range` (8 blocks in vanilla), `fan_shot`, and the arrow
effects. The game saves the place where a mob spawned with the mob.

#### Flyers

The phantom, the ghast, the blaze, and the breeze fly. The bite of a phantom
and the touch of a blaze are melee hits, so the hit effects run on them.

The blast effects of a mob also act on the blast of each large fireball of a
ghast and on the blast of each wind charge of a breeze: `blast_size`,
`blast_effect`, `blast_cloud`, `aftershock`, `blast_lightning`,
`pierce_shields` with `blasts`, and `damage_to`. The genes come from the
owner of the projectile when it hits. A fireball that a player hits back has
the player as its owner, so its blast has no genes. The projectiles of one mob
with genes do not hit each other.

| Type | Fields | Result |
|---|---|---|
| `flying_speed` | `multiplier` | Multiplies the speed of the mob in the air. On a phantom, it is the speed of the circle and of the swoop. On an ender dragon, it is the speed of each flight phase. More than one effect multiplies together |
| `sun_shade` | `interval_seconds` (`4`) | The sun burns the mob only one time in each interval. The mob still catches fire in the sun |
| `swoop_call` | `radius` (`16`) | When a phantom starts a swoop at its target, the phantoms in the radius target the same mob. Each one swoops after its own wait |
| `float_height` | `blocks` (`4`) | While the mob has a target, it stays at least this many more blocks above the target |
| `keep_above` | `mobs`, `blocks` (`4`), `radius` (`16`) | A blaze rises to this many blocks above the top of the nearest mob of the list in the radius |
| `dive` | `cooldown_seconds` (`10`), `damage` (`4`), `range` (`12`), `speed` (`1`) | One time in each cooldown, the mob dives at its target, if the target is in the range, lower than the mob, and in sight. For 3 seconds after a dive, each melee hit does `damage` more |
| `flee` | `threshold` (`0.3`), `seconds` (`4`), `speed` (`1.5`), `cooldown_seconds` (`30`) | When something hurts the mob under the threshold of its maximum health, it moves away from its target for this many seconds, with this many times its speed, one time in each cooldown |
| `blast_shield_stop` | `seconds` (`5`) | After each blast of the mob, the shields of the players in two times the blast radius are useless for this many seconds, if the players hold them up |
| `blast_fire` | `blocks` (`8`) | After each blast of the mob, the blast sets up to this many more blocks on fire, in and next to its radius. It obeys the `mobGriefing` gamerule |
| `small_fireball_fan` | `count` (`3`), `angle` (`15`) | With each large fireball, the mob also shoots this many small fireballs in a fan |
| `hard_fireball` | none | A player cannot hit the large fireballs of the mob back |
| `return_ward` | `multiplier` (`0.5`) | A fireball that a player hits back at the mob, and its blast, do their normal damage times the multiplier. A vanilla ghast takes 1000 damage from them |
| `fireball_speed` | `multiplier` | Multiplies the speed of the fireballs and the wind charges of the mob |
| `burst_count` | `extra` | A blaze shoots this many more fireballs in each burst. Vanilla is 3. More than one effect adds up |
| `burst_fan` | `angle` (`30`) | A blaze shoots each burst in a fan of this full width |
| `fireball_ring` | `count` (`8`), `cooldown_seconds` (`10`) | While the mob has a target, it shoots this many small fireballs in a level ring, one time in each cooldown |
| `seeker_fireballs` | `degrees` (`5`) | Each tick, the fireballs of the mob turn to its target, at most this many degrees |
| `fireball_fire_time` | `seconds` | Adds this many seconds to the fire of the small fireballs of the mob. Vanilla is 5 seconds. A negative number makes it shorter. More than one effect adds up |
| `fireball_blast` | `power` (`0.5`) | Each small fireball makes a blast of this power where it hits. The blast breaks no blocks and starts no fire |
| `fireball_cloud` | `effect`, `seconds`, `amplifier` (`0`), `cloud_seconds` (`3`), `radius` (`2`) | Each small fireball leaves a cloud of the effect where it hits |
| `fireball_fire_spread` | `radius` (`1`) | Each small fireball sets fire to the blocks in the radius round the place where it hits. It obeys the `mobGriefing` gamerule |
| `burn_pain` | `multiplier` | While the target of the mob burns, it takes this many times the damage from each source. The mob must be in 32 blocks of its target |
| `fire_feed` | `amount` (`1`), `radius` (`8`) | Each second that the target of the mob burns in the radius, the mob heals this much |
| `snowball_damage_taken` | `multiplier` | Multiplies the damage that a snowball does to the mob. Vanilla is 3 to a blaze |
| `boil_off` | `radius` (`2`) | Each second, the water source blocks in the radius become air. It obeys the `mobGriefing` gamerule |
| `push_on_hurt` | `radius` (`3`), `strength` (`1.2`), `melee_only` (`false`), `attacker_only` (`false`), `threshold` (`1`), `once` (`false`) | When something hurts the mob under the threshold of its maximum health, it pushes the other mobs and the players in the radius away. With `melee_only`, a projectile does not count. With `attacker_only`, it pushes only the attacker. With `once`, it pushes one time in its life |
| `wind_push` | `multiplier`, `targets` (none) | Multiplies the push of the blasts of the wind charges of the mob. With `targets`, only the push of those mobs changes |
| `wind_lift` | `blocks` (`4`) | The wind charge blasts also throw each living entity that they push up, about this many blocks |
| `wind_charge_damage` | `extra` | The wind charges do this much more damage to the entity that they hit. Vanilla is 1 |
| `spin_up` | `per_hit` (`0.1`), `max` (`0.4`), `seconds` (`10`) | Each hit that the mob takes raises its throw rate by `per_hit`, up to `max`, while each new hit comes in `seconds` of the last one |
| `charge_each_player` | `radius` (`16`), `cooldown_seconds` (`10`) | One time in each cooldown, a breeze shoots a wind charge at each player in the radius that it sees |
| `lightning_call` | `radius` (`16`), `cooldown_seconds` (`30`) | One time in each cooldown, lightning hits the nearest player in the radius under an open sky |
| `jump_shot` | none | At the top of each long jump, a breeze shoots a wind charge at its target |
| `escape_jump` | `threshold` (`0.3`), `speed` (`1.2`) | One time in its life, when something hurts the mob under the threshold, it jumps far away from the attacker |
| `swim_hop` | none | Water and lava do not slow the long jump of a breeze |
| `rebound` | `damage_multiplier` (`2`) | A projectile that the mob sends back flies straight at its shooter, at its old speed, and does this many times its damage |

New options: `silence` has `all` (`false`), which stops each sound of the
mob, and `warning` (`false`), which stops the warning sound of a ghast before
it shoots. `sidestep` works in the air, and it has `on_hurt` (`false`), so
that the mob also steps aside after a melee hit hurts it. `shield_break` has
`hits` (`melee`). With `projectile` or `any`, a projectile of the mob that a
shield stops also stops the shield. `blast_effect` has `radius` (none). With
it, each player in the radius of the blast gets the effect. `disarm` has
`off_hand` (`false`). `landing_damage` has `mobs` (`false`), so that the
other mobs in the radius take the damage too. `throw_rate` also changes the
time between the fireballs of a ghast, the rest of a blaze after a burst, and
the shot of a breeze. `fan_shot` works on a ghast and on a breeze. `hop`
changes the long jump of a breeze. `arrow_spread` changes the spread of the
wind charges. `brood` works on a phantom.

#### Guardians

The laser of a guardian is a melee hit, so the hit effects of the guardian
act on it. The guardian swims with its movement speed. The elder guardian is a
different species, and it gets no guardian genes.

| Type | Fields | Result |
|---|---|---|
| `laser_damage` | `multiplier`, `when` (`always`) | Multiplies the damage of the laser while the state is true. More than one effect multiplies together. The vanilla laser does 6 damage on Normal |
| `laser_charge` | `speed` | Multiplies the speed of the charge. The vanilla charge takes 80 ticks |
| `close_snap` | `radius` (`3`) | The guardian keeps its laser on a target in the radius, and then the laser fires at once with its full damage. A vanilla guardian stops its laser at 3 blocks |
| `charge_after_kill` | none | After the guardian kills a player, its next laser fires one tick after the lock |
| `laser_split` | `radius` (`8`), `damage_fraction` (`0.5`) | The laser also hits the nearest second target in the radius of the first one, with this part of the damage. The second target is a player, a squid, or an axolotl that the guardian sees |
| `laser_lock` | `seconds` (`1`) | The laser keeps its lock and its charge while the target is out of sight for this many seconds or less |
| `charge_damage` | `damage` (`1`), `interval_seconds` (`1`) | While the laser charges, the target takes this much magic damage one time in each interval |
| `spike_damage` | `extra` | The spikes do this much more damage to a melee attacker. Vanilla is 2. More than one effect adds up |
| `spike_effect` | `effect`, `seconds`, `amplifier` (`0`) | Each attacker that the spikes hurt gets the effect |
| `shore_hop` | `radius` (`8`) | While the mob is on land, it hops to the nearest water in the radius, one time each second |
| `ram` | `damage` (`4`), `cooldown_seconds` (`5`), `range` (`8`), `speed` (`0.8`) | One time in each cooldown, the mob darts at its target in the range. A touch in 2 seconds does the damage and pushes the target back a little |

New behavior: `swoop_call` also acts when a guardian locks its laser on its
target. `sidestep` works in water, and a player that draws a trident counts
as aimed. `flee` gives the mob a path away from its target, so a mob that
swims along a path also flees. `break_boats` acts on the laser.

#### Mounts

The camel husk, the zombie nautilus, the zombie horse, and the skeleton horse
are mounts. A mob rides each of them. The camel husk and the horses do not
attack: their riders fight. "Riders" in these effects are the mobs that ride
the mount. A player that rides it does not count.

| Type | Fields | Result |
|---|---|---|
| `riders` | `effects` (a list of 1 to 16 effects) | Each mob that rides the mount acts as if it carried these effects. A rider that gets off loses them. Only these types can go in the list: `damage_taken`, `damage_taken_when`, `damage_from`, `damage_to`, `damage_dealt_when`, `smite_resist`, and `translucent` |
| `rider_effect_when_wounded` | `heal` (`0`), `effect` (none), `seconds` (`5`), `amplifier` (`0`), `threshold` (`0.5`), `cooldown_seconds` (`30`) | When a rider is under the threshold of its maximum health, it heals the health at once, and with `effect` it gets the status effect, one time in each cooldown. The undead ignore Regeneration, so use `heal` for undead riders |
| `kick` | `damage` (`4`), `push` (`0.6`) | When a melee hit hurts the mob, it kicks the attacker: the attacker takes the damage and moves back. It also acts with no rider. A rider that hits its own mount gets no kick |
| `kick_damage` | `extra` (`0`), `multiplier` (`1`), `targets` (none) | Adds the extra damage to the kick, then multiplies it. With `targets`, it acts only on those mobs |
| `kick_effect` | `effect`, `seconds`, `amplifier` (`0`) | Each target of the kick gets the status effect |
| `kick_shield_stop` | `seconds` (`4`) | The kick first stops the shield of each target that holds a shield up |
| `kick_push` | `multiplier` (`2`) | Multiplies the push of the kick |
| `kick_area` | `radius` (`2`) | The kick also hits the other mobs and players in the radius. The riders are safe |
| `mount_dash` | `interval_seconds` (`12`), `range` (`16`) | A camel dashes at the target of its rider, one time in each interval, when the target is in the range. A vanilla camel dashes only for a player rider |
| `dash_rate` | `multiplier` (`1.5`) | Divides the interval of the mount dash by the multiplier |
| `dash_length` | `multiplier` (`2`) | Multiplies the length of the mount dash |
| `dash_leap` | `height` (`2`) | Each dash goes this many blocks higher, and the camel takes no fall damage for 5 seconds after it |
| `dash_hit` | `damage` (`4`) | In the first second of a dash, each mob and player that the camel touches takes the damage, one time. The riders are safe |
| `dash_cloud` | `effect`, `seconds` (`2`), `amplifier` (`0`), `radius` (`3`) | When a dash starts, the mobs and players in the radius get the status effect. The camel and its riders do not |
| `dash_strike` | `multiplier` (`1.5`), `seconds` (`5`) | After a dash, the next melee hit of each mob rider does more damage, if it comes in the seconds |
| `rider_target_spit` | `interval_seconds` (`6`), `damage` (`2`), `range` (`16`), `effect` (none), `seconds` (`2`), `amplifier` (`0`) | One time in each interval, the mob spits at the target of its rider |
| `rider_target_charge` | `range` (`11`) | A mob with the vanilla nautilus charge charges at the target of its rider, in water and on land. A vanilla zombie nautilus charges only a pufferfish, or something that hurt it in water |
| `charge_rate` | `multiplier` (`1.5`) | Divides the time between the charges by the multiplier. Vanilla is 80 ticks. On a goat, it divides the time between rams and the wait after a ram that failed |
| `charge_push` | `multiplier` (`2`) | Multiplies the push of the charge, also of the ram of a goat |
| `charge_lift` | `blocks` (`2`) | The ram of a goat also throws its target up, about this many blocks high. The largest number counts |
| `charge_range` | `multiplier` | Multiplies the largest distance from which a goat starts its ram. The vanilla distance is 7 blocks, and the least distance stays 4 blocks. More than one effect multiplies together |
| `drain_air` | `seconds` (`3`) | Each melee hit on a target in water takes the seconds of air from it |
| `self_effect_after` | `action`, `effect`, `seconds`, `amplifier` (`0`) | After the action, the mob itself gets the status effect. The actions are `charge`, `ink`, `jump`, `kill` (the mob kills a player), `player_hit` (a melee hit of the mob hurts a player), and `look_away` (a player stops holding a creaking still with a look) |
| `ink_effect` | `effect`, `seconds`, `amplifier` (`0`) | The ink also gives this status effect |
| `ink_reach` | `multiplier` (`2`) | Multiplies the reach of the ink |
| `ink_rate` | `multiplier` (`2`) | Divides the cooldown of the ink by the multiplier |
| `translucent_on_hurt` | `seconds` (`4`), `opacity` (`0.1`), `damage_types` (none) | After something hurts the mob, it is translucent for the seconds |
| `swim_speed` | `multiplier` | Multiplies the push of the mob in water. A vanilla horse swims with no regard to its movement speed. It also acts on the dolphin, which has its own swim |
| `trap_range` | `range` (`20`) | A skeleton horse trap opens when a player comes in the range. Vanilla is 10 blocks |
| `trap_life` | `multiplier` (`2`) | Multiplies the time before a trap that no player finds goes away. Vanilla is 15 minutes |
| `trap_horsemen` | `extra` (`1`) | When the trap opens, this many more horsemen appear. They get genes as new mobs |
| `trap_effect` | `effect`, `seconds`, `amplifier` (`0`) | When the trap opens, each horse of the trap gets the status effect |
| `trap_lightning` | `distance` (`3`) | When the trap opens, a real lightning bolt strikes this far past the nearest player, away from the horsemen |
| `horsemen_rally` | `multiplier` (`1.3`), `seconds` (`10`), `radius` (`16`) | When the rider of this horse dies, the projectiles of the riders of the other horses of the same trap do more damage for the seconds |

The ink genes change the ink of an `effect_on_hurt` with `ink`, so a mob
needs such an effect for them to act. The trap genes act only on the horse
that was the trap. The charge of a nautilus is a melee hit for the genes, so
`shield_break`, `break_boats`, and `effect_on_hit` act on it.

New options: `death_effect` has `riders` (`false`), so that only the riders
get the effect. `effect_on_hurt` has `when` (`always`). `sidestep` has `jump`
(`false`), so that the mob jumps aside. `landing_shield_stop` has `radius`.
The landing effects act when a horse lands from a jump, and they never hurt
the riders. `flee` on a mount with no target flees from the target of its
rider.

#### Spiders

These effects suit a spider, but other mobs can also use them. A gene cobweb
does not replace a block. It goes away after its time and drops no string,
also after a restart of the server.

| Type | Fields | Result |
|---|---|---|
| `web_on_hit` | `chance`, `seconds` (`30`), `hits` (`melee`) | Each hit has this chance to put a cobweb at the target |
| `web_trail` | `interval_seconds` (`10`), `seconds` (`30`) | While the mob walks, it leaves a cobweb behind it after each interval |
| `web_shot` | `min_range` (`4`), `range` (`12`), `cooldown_seconds` (`8`), `seconds` (`30`) | The mob spits silk at a player between the two ranges. The silk makes a cobweb where it lands |
| `leap_strike` | `multiplier`, `seconds` (`2`) | The first hit in this time after a leap does more damage. A leap is the vanilla leap of a spider or a wolf, or a gene leap |
| `first_strike` | `multiplier`, `reset_seconds` (`10`) | The first hit of the mob on a player does more damage. It counts again after this time with no hit on that player |
| `hunt_in_light` | | A spider attacks players in bright light too |
| `bite_poison` | `duration_multiplier` (`1`), `extra_levels` (`0`) | Changes the Poison of the vanilla bite of a cave spider: a longer time, and more levels. On Easy the bite gives no Poison, so this does nothing |

#### Creepers

These effects act only on a creeper. The vanilla blast has a radius of 3, or
6 for a charged creeper. The vanilla fuse burns for 30 ticks. A gene fuse
burns for 3 ticks or more.

The creeper causes its own blast. So `damage_dealt_when` and `damage_to`
change the blast damage, and the `hits` field counts a blast as `melee`.

| Type | Fields | Result |
|---|---|---|
| `blast_size` | `multiplier`, `when` (`always`) | Multiplies the radius of the blast while the state is true. It also multiplies the radius of a charged creeper |
| `fuse_time` | `multiplier`, `when` (`always`) | Multiplies the time that the fuse burns while the state is true |
| `blast_cloud` | `effect`, `seconds`, `amplifier` (`0`), `effect_seconds` (the value of `seconds`) | The blast leaves a cloud of the status effect, with the radius of the blast. The cloud stays for `seconds`. It comes in addition to the vanilla cloud of a creeper with status effects |
| `blast_effect` | `effect`, `seconds`, `amplifier` (`0`) | Each living entity that the blast damages gets the status effect. A shield that stops the blast also stops the effect. Use one entry for each effect |
| `chain_reaction` | `radius` (`5`) | The blast lights the fuses of the creepers in the radius whose fuses do not burn yet. A creeper that a chain lit does not light more creepers |
| `aftershock` | `seconds` (`2`), `fraction` (`0.5`) | After the time, a second blast goes off at the same place, with this part of the radius. It makes no more aftershocks, clouds, chains, or lightning. The damage genes and `blast_effect` of the creeper still act on it. A save and quit before the second blast loses it |
| `silent_fuse` | | The fuse makes no sound, also when flint and steel or a fire charge lights it. Sculk sensors still detect it |
| `charged_spawn` | `chance` | The creeper has this chance to spawn charged |
| `charge_when` | `when` (`storm`) | The creeper becomes charged when the state is true, and it stays charged |
| `blast_lightning` | | Lightning strikes the place of the blast. This lightning does not charge creepers |
| `lightning_immunity` | | A lightning strike does no damage to the mob and sets no fire on it. A creeper still becomes charged. A fire block from the lightning can still burn it |

#### Silverfish

These effects suit a silverfish. Other mobs can use the effects that do not
name a silverfish.

A wake starts at the place of the mob and goes out. Each infested block in
the range breaks and lets its silverfish out. With no `mobGriefing`, the block
becomes its normal block again, and no silverfish comes out. After each block,
the wake stops with a chance of one half. The range goes to each side, and
half as far up and down. The vanilla range is 10 to each side and 5 up and
down.

| Type | Fields | Result |
|---|---|---|
| `wake_range` | `range` (`10`) | When something hurts the silverfish, its wake reaches this many blocks to each side, and half as far up and down. With more than one, the largest range counts |
| `wake_on_sight` | `range` (`8`), `cooldown_seconds` (`10`) | When the mob sees its target player, it makes a wake with this range, one time in each cooldown |
| `wake_on_death` | `range` (`10`) | When the mob dies, it makes a wake with this range. It acts on each death, also from a projectile or a blast |
| `hide_in_stone` | `threshold` (`0.5`), `cooldown_seconds` (`30`) | When a hit takes the mob under the threshold of its maximum health, it hides in a stone block next to it, one time in each cooldown. The block becomes an infested block. The silverfish that comes out has the genes of the mob and full health, and the cooldown goes on from the hide. It needs `mobGriefing`, as the vanilla hide |
| `hide_brood` | `extra` (`1`) | When the mob hides in a block, in the vanilla way or with a gene, this many more silverfish come out of the block. They get genes from the pool. More than one effect adds up |
| `stone_seed` | `count` (`2`) | When the mob hides in a block, it also infests up to this many blocks next to that block. Plain silverfish with genes from the pool come out of them. It needs `mobGriefing` |
| `gnaw` | `interval_seconds` (`2`) | When the mob finds no path to its target, it gnaws through a block in its way, one block in each interval: the block in front of it toward the target, or the block above or below it when the target is higher or lower. It gnaws only the blocks that a silverfish can infest, and the block drops nothing. It needs `mobGriefing` |
| `dodge_melee` | `chance` | Each melee hit has this chance to miss the mob. A missed hit does no damage and no knockback. A projectile always hits |
| `bane_resist` | `multiplier` (`0`), `no_slowness` (`true`) | Multiplies the extra damage of Bane of Arthropods (2.5 for each level). With `no_slowness`, the hit of the enchantment gives no Slowness. Other Slowness still acts |
| `brood_on_hurt` | `count` (`1`), `cooldown_seconds` (`10`), `hits` (`any`) | When a hit of this kind hurts the mob, this many new mobs of its species come out of it, one time in each cooldown. They get genes from the pool and attack the attacker. A projectile counts also with no shooter |
| `emerge_strike` | `damage` (`2`), `seconds` (`10`) | The first melee hit after the mob comes out of an infested block does this much more damage, if it comes in the seconds. Each block counts, also a block where no silverfish hid |
| `spit` | `cooldown_seconds` (`6`), `range` (`6`), `damage` (`1`), `effect` (none), `seconds` (`2`), `amplifier` (`0`) | One time in each cooldown, the mob spits a llama spit at its own target in the range and in sight. The spit does the damage, and with `effect` it gives the status effect. `rider_target_spit` is different: it spits at the target of the rider |

A silverfish that hides in a block, in the vanilla way or with a gene, keeps
its genes in the block. The silverfish that comes out of that block has the
same genes and full health. A block where no silverfish with genes hid gives
a silverfish with genes from the pool. The world saves the hidden silverfish
in `data/originofspawns/hidden_silverfish.dat`.

#### Shulkers

A bullet hit is a `projectile` hit, so `damage_dealt_when` and
`effect_on_hit` with `hits` `projectile` act on the bullets. `throw_rate` also
changes the time between two shots of a shulker. Vanilla is 1 to 5.5 seconds.

| Type | Fields | Result |
|---|---|---|
| `bullet_damage` | `extra` | The bullets do this much more damage. The extra comes before the multipliers. More than one effect adds up. The vanilla bullet does 4 damage |
| `bullet_speed` | `multiplier` | Multiplies the speed of the bullets. The vanilla bullet flies 0.15 blocks each tick. More than one effect multiplies together |
| `bullet_levitation` | `seconds` (none), `amplifier` (none) | Changes the Levitation of a bullet hit: it lasts `seconds`, and it has the level `amplifier` (0 is Levitation I). The longest time and the highest level count. The vanilla bullet gives Levitation I for 10 seconds |
| `double_shot` | `every` (`3`) | Each attack with this number shoots two bullets at the same target. The smallest number counts |
| `lid_snap` | `damage` (`4`), `cooldown_seconds` (`3`) | When a player is in 1 block of the body of the shulker, the shulker snaps its lid on the player for the damage, one time in each cooldown. Only while the lid is open, and not in the second after a shot. The snap is a melee hit, so the hit effects act on it |
| `teleport_on_hurt` | `chance` | When something hurts the mob, it teleports with this chance, at any health. A shulker uses its vanilla teleport in 8 blocks. Another mob teleports to a free place in 8 blocks. It teleports one time at most for each hurt |
| `shut_after_teleport` | `seconds` (`3`) | After each teleport, also a vanilla one, the shulker stays closed for the seconds, with the 20 armor of a closed shell. Then a shulker with a target opens again. The longest time counts |
| `sight_teleport` | `seconds` (`5`) | When the shulker does not see its target for the seconds, it teleports to a place in 8 blocks that sees the target, with the checks of the vanilla teleport. It keeps its target. With no such place, it tries again the next second |
| `split_on_hurt` | `chance` | When something hurts the shulker, it splits with this chance. The split is the vanilla split from a bullet: the shulker must be open and teleport away, the new shulker comes at the old place with the same color, and it gets genes from the pool. It splits one time at most for each hurt |
| `split_limit` | `limit` (`8`) | Each other shulker in 8 blocks adds one part in the limit to the chance that a split fails. Vanilla is 5, so the vanilla split stops at 5 shulkers. It acts on each split, also from a bullet. The largest limit counts |
| `split_heir` | none | A shulker that splits off gets the genes of this shulker, not genes from the pool. It acts on each split, also from a bullet |
| `split_scatter` | none | A shulker that splits off teleports at once with the vanilla teleport, in 8 blocks. It acts on each split, also from a bullet |

#### Ravagers

The roar of a vanilla ravager comes at the end of a stun. It does 6 damage to
each mob and player in 4 blocks, but not to an illager, and it pushes them
hard. The roar is a hit of the ravager with no projectile, so
`damage_dealt_when` with `hits` `melee` also changes the roar.
`minecraft:attack_damage` does not change it.

| Type | Fields | Result |
|---|---|---|
| `roar_range` | `blocks` (`4`) | The roar reaches this many blocks. The largest range counts |
| `roar_damage` | `multiplier`, `when` (`always`) | Multiplies the damage of the roar while the state is true. More than one effect multiplies together |
| `roar_effect` | `effect`, `seconds`, `amplifier` (`0`), `allies` (`false`), `radius` (`8`) | The roar gives the status effect to each mob and player that it hurts. With `allies`, it gives it to the other raiders in the radius instead, one time for each roar. The ravager itself does not get it |
| `roar_on_hurt` | `cooldown_seconds` (`10`), `hits` (`any`) | When a hit of this kind hurts the ravager, it roars at once, with no stun, one time in each cooldown |
| `roar_on_kill` | `heal` (`0`) | After the ravager kills a player, it roars at once, with no stun, and heals this much at once |
| `no_roar` | none | The ravager does not roar at the end of a stun, and makes no roar sound then. `roar_on_hurt` and `roar_on_kill` still roar |
| `stun_chance` | `chance` | The chance that a shield block stuns the ravager. Else it pushes the player back hard. The largest chance counts. Vanilla is 0.5 |
| `no_stun` | none | A shield block never stuns the ravager. It counts before each `stun_chance` |
| `ground_charge` | `min_range` (`8`), `range` (`16`), `cooldown_seconds` (`8`), `damage` (`6`), `speed` (`0.6`), `seconds` (`2`) | One time in each cooldown, the mob charges along the ground at its target between the two ranges and in sight. It runs at the speed in blocks each tick, for the seconds at most. A wall stops it. A touch hurts the target, pushes it back, and ends the charge |
| `trample` | `blocks` (`#originofspawns:shatterable`) | When the mob walks into a wall, it breaks the blocks of the tag that it touches, as a vanilla ravager breaks leaves. They drop their items. It needs `mobGriefing`. The tag holds fences, fence gates, glass, and glass panes |
| `speed_after` | `action`, `multiplier`, `seconds` | After the action, the multiplier multiplies the movement speed of the mob for the seconds. A new action starts the time again |
| `heal_on_rider_hit` | `amount`, `cooldown_seconds` (`4`) | When a mob that rides the mount hurts a target, with a melee hit or a projectile, the mount heals the amount at once, one time in each cooldown |
| `rider_strike` | none | When the mount hits a target in melee, the mob that rides it also attacks that target with its melee attack, one time for each hit |
| `raid_rider` | `entity` (`minecraft:pillager`) | When the mob spawns in a raid with no rider, a raider of this type spawns on its back in the same wave. It gets genes as a new mob |
| `raid_hunt` | `range` (`48`) | While the mob is in an active raid with no target, it targets the nearest player in the range, also out of sight. Creative and spectator players do not count |

#### Creakings

A vanilla creaking does 3 damage, one time each 2 seconds. A look from 12
blocks or less wakes it. While it is awake, a look from any distance holds it
still. It walks in 32 blocks of its heart.

The wake types (`heart_sense`, `blast_sense`, `lone_watch`) wake the creaking
as a vanilla look wakes it: it makes the wake sound and targets the player.
`attack_interval` also changes the attack time of a creaking, and a melee hit
of a creaking uses `shield_break`.

| Type | Fields | Result |
|---|---|---|
| `watched_step` | `interval_seconds` (`3`) | While a player looks at the creaking and holds it still, it takes one step toward its target in each interval. A step is one block, and walls stop it. The shortest interval counts |
| `twitch_on_hurt` | `seconds` (`1`), `cooldown_seconds` (`10`) | When a player hurts the creaking, it moves for the seconds, also while a player looks at it, one time in each cooldown |
| `heart_twitch` | `radius` (`8`), `seconds` (`3`), `cooldown_seconds` (`10`) | When a player comes in the radius of the heart, the creaking moves for the seconds, also while a player looks at it, one time in each cooldown. A creaking with no heart does nothing |
| `ignore_far_look_in_dark` | `distance` (`6`), `max_light` (`4`) | While the block light at the awake creaking is at most `max_light`, the look of a player farther than the distance does not hold it still. A nearer look still holds it. The look still wakes it |
| `ignore_look_after_hit` | `seconds` (`2`) | After the creaking hits a player, the look of that player does not hold it still for the seconds. The look of other players still holds it |
| `ignore_shield_look` | none | The look of a player that holds a shield up does not hold the awake creaking still |
| `blink_strike` | `range` (`2`) | When a player in the range looks away from the creaking that the look held still, the next hit comes at once: the attack cooldown ends |
| `hard_heart` | `break_time` (`1`), `blast_proof` (`false`) | The heart takes this many times as long to break, for the player that breaks it, for example with an axe. With `blast_proof`, an explosion does not break the heart. Only while the heart protects the creaking. More than one effect multiplies together |
| `heart_thorns` | `damage` (`4`) | The player that breaks the heart takes the damage when the heart breaks. The damage does not stop the break |
| `heart_burst` | `damage` (`4`), `radius` (`3`) | When the heart breaks from a player or a blast, splinters fly out of the creaking and do the damage to each player in the radius (a sphere). Other creakings take no damage |
| `heart_leash` | `less` (`4`) | The creaking stays in this many fewer blocks of its heart. Vanilla walks in 32 blocks, and the heart lets it go to 34 blocks. Both get smaller. More than one effect adds up. The range is 4 blocks at least |
| `heart_guard` | `radius` (`8`), `speed` (`1.5`), `cooldown_seconds` (`10`) | When a player comes in the radius of the heart, the creaking stops its attack and walks back to the heart, with the speed as a multiplier of its movement speed, one time in each cooldown. A look wakes it again |
| `hidden_heart` | none | When a player hurts the creaking, its heart shows no trail and grows no resin. With no trail, the death does not count for `heart_trail` |
| `dark_heart` | none | While the heart protects the creaking at night, the heart looks as a dormant heart: it does not glow. It still works as an awake heart, and it still grows resin |
| `heart_sense` | `radius` (`16`) | When a player is in the radius of the heart of the sleeping creaking, the creaking wakes and targets the nearest such player, also with no look. A creaking with no heart does nothing |
| `blast_sense` | `radius` (`16`) | When TNT is lit in the radius of the heart, the creaking wakes and targets the nearest player in its follow range (32), also with no look. A creaking with no heart does nothing |
| `lone_watch` | `radius` (`16`) | When the creaking sleeps and only one player is in the radius of the creaking, it wakes and targets that player, also with no look |
| `look_wake_range` | `blocks` | A look from this many blocks or less wakes the sleeping creaking. Vanilla is 12. The largest range counts. A value under 12 makes the range smaller |
| `still_after_look` | `seconds` | After a look stops holding the awake creaking still, it stays still for the seconds. The longest time counts. A gene that lets it move while watched still lets it move |
| `dark_eyes` | none | The eyes of the creaking do not glow while it can move, that is, while no player holds it still. The eyes of a creaking that dies with its heart still flicker |
| `quiet_steps` | `blocks` | Players hear the steps of the creaking only from this many blocks or less. Its other sounds do not change. The smallest range counts. Only the creaking reads it |
| `flank_shield` | `range` (`8`), `distance` (`1.5`) | When the target of the creaking is a player in the range that holds a shield up toward it, the creaking walks to a place at the side of the player, the distance away. There it attacks as usual |
| `attack_reach` | `blocks` | The melee hit of the mob reaches this many blocks farther to each side. More than one effect adds up. The vanilla reach of a mob with no reach item is about 0.83 blocks past its body. Any mob with a melee attack can use it |
| `target_after_kill` | `range` (`24`) | After the mob kills a player, it targets the nearest other player in the range, also out of sight. Creative and spectator players do not count. A creaking wakes at that player. The largest range counts. Any mob can use it |

#### Neutral mobs

These types are for the neutral mobs that fight the player. The section
[Neutral mobs that fight the player](#neutral-mobs-that-fight-the-player)
gives their rules.

| Type | Fields | Result |
|---|---|---|
| `keep_stinger` | none | A bee keeps its stinger after a sting. It does not die of the lost stinger, it stays angry, and it stings again after its attack time. A vanilla bee stings one time, calms down, and dies some time later |
| `sting_poison` | `multiplier` | Multiplies the time of the Poison of the vanilla sting of a bee. The vanilla Poison lasts 10 seconds on Normal and 18 seconds on Hard. A sting gives no Poison on Easy. More than one effect multiplies together |
| `air_time` | `multiplier` | Multiplies the time that a dolphin stays under water before it must come up for air (4 minutes in vanilla), and the time that it stays on land before it dries out (2 minutes in vanilla). More than one effect multiplies together |
| `fight_back` | none | The panda fights back as an aggressive panda does, with any personality: it does not stop after its first bite. When something hurts it, the pandas near it join the fight, with any personality. It also answers the call of a hurt panda |
| `hit_lift` | `multiplier` | Multiplies the up push of the hit of an iron golem. The vanilla hit throws the target up by 0.4, less its knockback resistance. More than one effect multiplies together |
| `heal_on_kill` | `amount`, `mobs` (none) | The mob heals by the amount each time it kills a mob. With `mobs`, an entity type tag, only a kill of a mob of the tag counts |

The bee and the iron golem have their own melee hit. The hit effects
(`effect_on_hit`, `call_on_hit`, `ally_effect_on_hit`, `freeze_on_hit`,
`heal_on_hit`, `armor_break`, `cleave`, and the others) and `shield_break`
act on a sting that hurts its target and on each hit of a golem. The spit of
a llama is a projectile hit, so the effects with `hits` `projectile` act on
it: `damage_dealt_when` changes the spit damage (1 in vanilla). `throw_rate`
and `throw_range` change the time and the range of the spit.

#### Farm animals

| Type | Fields | Result |
|---|---|---|
| `extra_milk` | `chance` | When a player milks the mob with a bucket, or fills a bowl at a mooshroom, a second empty container of the stack in the hand also fills, with this chance. With one container in the hand, nothing more happens. The largest chance counts |
| `milk_effect` | `effect`, `seconds`, `amplifier` (`0`) | The milk bucket or the stew from the mob also gives the status effect. The milk first removes all effects, as in vanilla |
| `milk_cooldown` | `seconds` | The mob gives milk or stew only one time in this many seconds. The largest time counts |
| `drops` | `item`, `count`, `chance` (`1`) | Changes the death drops. A positive count adds this many of the item, with the chance. A negative count takes this many away, but the mob still drops at least one. A mob that dies on fire drops the smelted item |
| `shear_drops` | `count` (`1`), `chance` (`1`) | The shears give this many more of the item that they give, with the chance, for example a mushroom of a mooshroom or wool. A negative count gives fewer, but at least one |
| `shear_second_color` | `count` (`1`) | The shears also give this much wool of the second color of the sheep: the natural color of its other parent, or a random natural color of its biome |
| `wool_color` | `color` (none), `chance` (`1`) | When the wool of a sheared sheep grows back, it has this color with the chance. With no color, it has the natural color: the color before a player dyed it |
| `regrow_meals` | `count` | A sheared sheep must eat grass this many times before its wool grows back |
| `feed_regrow` | none | Food from a player makes the wool of a sheared sheep grow back at once |
| `graze_rate` | `multiplier` | The mob starts to eat grass this many times as often |
| `graze_strip` | `chance` (`1`), `radius` (`1`) | When the mob eats a grass block, each grass block in the radius also turns to dirt, with the chance |
| `hidden_from_hunters` | `blocks`, `hunters` (wolves), `hostile` (`false`), `when` (`always`), `vertical` (`0`) | The hunters, and with `hostile` the hostile mobs, target the mob only in this many blocks while the state is true. With `vertical`, only a hunter this many blocks or more above or below the mob counts |
| `calm_near_tempter` | `radius` (`8`) | The mob does not panic while a player that holds its food is in the radius |
| `tempt_call` | `radius` (`16`) | While the mob follows a player with its food, the mobs of its species in the radius walk to that player too |
| `panic_jump` | `chance`, `blocks` (`1.5`) | When the mob starts to panic, it gets one jump with the chance: when it runs into a block on the ground, it jumps this high |
| `extra_litter` | `chance` | When the mob breeds, a second baby comes with this chance. It takes its genes from the same parents, with its own roll |
| `dig_up` | `interval_seconds`, `items` (potato, carrot, brown mushroom), `blocks` (`#originofspawns:rootable`) | On a block of the tag, the mob digs up one of the items, one time in this many seconds. It does not dig while a player rides it |
| `dig_scar` | `strip` (`0`) | When the mob digs, the block turns to coarse dirt, and this many grass blocks next to it turn to dirt |
| `fattening` | `item`, `max` (`3`) | Each item that the mob digs up or eats from the ground gives it one more of the item in its death drops, up to the max |
| `glean` | `radius` (`8`), `heal` (`2`), `items` (`#originofspawns:gleanable`) | The mob walks to the items of the tag on the ground and eats them. Each one heals it |
| `trample_farmland` | none | Farmland under the mob turns to dirt when it walks on it |
| `boost_time` | `multiplier` | Multiplies the time of the boost from a carrot on a stick |
| `breath` | `multiplier` | The mob holds its breath under water this many times as long |
| `egg_rate` | `multiplier` | The mob lays eggs this many times as often. More than one effect multiplies together |
| `no_egg_near_young` | `radius` (`8`) | The mob lays no egg while a baby of its species is in the radius |
| `egg_hatch` | `chance` | The eggs of the mob hatch a chick with this chance when a player throws them, not 1 in 8. The egg keeps the chance |
| `timed_drop` | `item`, `interval_seconds` | An adult mob drops one of the item each time the interval passes |
| `flee_flight` | `blocks` | When something hurts the mob, it flies this many blocks up and away from the attacker |
| `no_flap` | none | A chicken does not flap: it falls as other mobs do |
| `glide` | `fall_multiplier` (`0.5`), `forward` (`3`) | A chicken falls slower by the multiplier and moves forward this many blocks for each block down |
| `roost` | `radius` (`4`) | At night, the mob flies up onto a fence or leaves in the radius. At dawn, it comes down |
| `peck_back` | `damage`, `chance` (`1`), `attackers` (fox, cat, ocelot) | When one of the attackers hits the mob in melee, the mob hits it back for the damage |
| `alarm_call` | `threats` (fox), `radius` (`8`), `call_radius` (`16`), `seconds` (`4`) | When a threat comes in the radius, the mobs of its species in the call radius panic |
| `predator_sight` | `blocks` | The mob sees a threat of its alarm call only in this many blocks |
| `dawn_call` | `radius` (`48`) | The mob calls one time at each dawn. Players in the radius hear it |
| `attribute_after` | `action`, `attribute`, `amount`, `operation`, `seconds` | After the action, the attribute changes by the amount for the seconds |
| `rear_chance` | `multiplier` | Multiplies the chance of 1 in 3 that a horse rears when something hurts it. 0 stops the rear |
| `rider_fall` | `multiplier` | Multiplies the fall damage of the riders when the horse lands |
| `air_speed` | `multiplier` | Multiplies the push of the mob in the air. 2.6 keeps the speed of a ridden horse through a jump |
| `ram_path` | `damage` (`2`), `blocks` (`2`), `min_speed` (`0.2`) | While a player rides the mob at the minimum speed or more, it pushes the hostile mobs in its path aside and hurts them |
| `barding` | `multiplier` | Multiplies the armor that horse armor gives |
| `acceleration` | `seconds` | A ridden mob starts at 40% of its speed and needs this many seconds to reach its full speed |
| `homing` | `blocks` (`64`) | A tame mob farther than the blocks from the fence where it last stood on a lead walks back to it |
| `dash_charge` | `multiplier` | The dash of a camel charges this many times as fast |
| `stand_time` | `multiplier` | A camel needs this many times as long to stand up |
| `sit_rate` | `multiplier` | A camel sits down this many times as often |
| `rider_protection` | `multiplier`, `melee_only` (`false`) | The riders take this part of the damage from mobs |
| `rider_guard` | `damage`, `push` (`0.5`) | When a mob hurts a rider, the mount kicks that mob |
| `mount_lock` | `seconds` | After something hurts the mount, a player cannot get on it for the seconds |

Changed types: `dash_length` takes a `when` state and acts on the dash of a
player that rides the camel. `dash_hit` takes `hostile_only` and `push`.
`kick` takes `behind` (only a hit from behind) and `mobs_only` (no kick at a
player).

| Type | Fields (default) | What it does |
|---|---|---|
| `scare` | `mobs`, `radius` | The mobs in the radius run from the mob. A phantom flies away |
| `owner_regen` | `interval_seconds`, `amount` (`1`), `radius` (`4`), `still` (`false`) | The owner in the radius heals the amount each interval. With `still`, the owner must not move for 2 seconds |
| `owner_aura` | `effect`, `seconds`, `radius` (`4`), `cooldown_seconds` (`10`), `owner_range` (`8`) | While the mob is in the owner range of its owner, the hostile mobs in the radius of the owner get the effect, one time each cooldown |
| `owner_teleport` | `blocks` | A tame mob teleports to its owner from this many blocks, not from 12 |
| `wake_effect` | `effect`, `seconds`, `amplifier` (`0`) | When the owner wakes up next to the cat, the owner gets the effect |
| `night_wander` | `blocks` | At night, the mob walks up to this many blocks from its owner |
| `rare_gift` | `chance`, `items` (a phantom membrane and a rabbit foot) | The morning gift is one of the items, with the chance |
| `daily_gift` | none | At dawn, the cat brings its morning gift to its owner, also when the owner did not sleep. One gift each day |
| `kill_gift` | none | When the mob kills a mob at night, it keeps one drop of it. Its next morning gift is that drop |
| `strike_from_above` | `extra`, `min_height` (`0.25`) | A hit in the air, from this height or more above the victim, does the extra damage |
| `rest_rate` | `multiplier` | A cat rests on a bed, a chest, or a furnace this many times as often |
| `flee_range` | `later` (`0`), `max` (`64`), `from_players` (`true`), `mobs` (all) | The mob runs from what it avoids only in the vanilla distance minus `later`, and not farther than `max`. With `from_players` false, it does not run from players. With `mobs`, the effect acts only on the mobs of the list. For a villager, it acts on the zombies and the raiders that it runs from |
| `crop_raid` | `multiplier` | A rabbit eats carrot crops this many times as often |
| `conspicuous` | `multiplier`, `hunters` (the wolf), `chance` (`0.1`), `when` (`always`) | Each second, a hunter with no target that sees the mob out of its follow range, but in the multiplier times that range, targets it with the chance |
| `dig_in` | `seconds`, `cooldown_seconds` (`30`) | When the mob flees on a block of `#originofspawns:warren_ground` and a mob targets it, the mobs lose it, and no mob targets it for the seconds |
| `feed_effect` | `item`, `effect`, `seconds`, `amplifier` (`0`) | When a player feeds the item to the mob, the player gets the effect |
| `pounce` | `extra` (`0`), `range` (`0`) | The pounce of a fox does the extra damage, and it starts from 6 plus the range blocks |
| `fetch` | `chance` (`1`) | A fox brings an item that it picks up to the player that it trusts, with the chance |
| `fetch_kills` | none | The drops of each mob that the mob kills go to its owner |
| `item_search` | `multiplier` (`1`), `prefer` (none) | A fox looks for items in the multiplier times 8 blocks, and it goes to the items of the tag first |
| `steal_drops` | `radius` | The mob goes at once to an item that a player dropped in the radius, while its mouth is empty |
| `berry_drop` | `count`, `chance` (`1`) | When the mob eats from a berry bush, more sweet berries drop |
| `seed_spread` | `chance`, `radius` (`4`) | When the mob eats from a berry bush, it plants a new bush on a grass block in the radius, with the chance |
| `den_cache` | none | Each morning, a fox leaves the item in its mouth at the bed of the player that it trusts |
| `sleep_longer` | `hours` | A fox can sleep until the hours after dusk |
| `light_sleep` | `radius` | A sleeping fox wakes when a player that it does not trust comes in the radius, also a player that sneaks |
| `extra_eggs` | `count`, `chance` (`1`) | A turtle lays more eggs. The eggs over 4 go to a second block |
| `nest_guard` | none | Mobs do not target or break the eggs of the turtle. A player still breaks them |
| `nest_time` | `multiplier` | A turtle needs this many times as long to dig its nest |
| `hatch_rate` | `multiplier` | The eggs of the turtle hatch this many times as fast |
| `grow_drops` | `item`, `count`, `chance` (`1`) | When a baby of the mob grows up, it drops more of the item |
| `water_graze` | `amount`, `interval_seconds` (`5`) | A hurt mob in water eats from seagrass or kelp in 2 blocks and heals, one time in each interval |
| `dive_on_hurt` | `blocks`, `speed` (`2`) | When something hurts the mob in water, it dives this many blocks down |
| `breed_home` | none | After a player breeds the turtle, its home beach becomes the place where it bred |
| `play_dead_rate` | `multiplier` | An axolotl plays dead this many times as often |
| `play_dead_time` | `multiplier` | An axolotl plays dead this many times as long |
| `support_regen` | `multiplier` (`1`), `amplifier` (`0`) | The Regeneration that an axolotl gives to a player lasts this many times as long, with the amplifier |
| `support_effect` | `effect`, `seconds` | When an axolotl gives Regeneration to a player, the player also gets the effect |
| `dry_rate` | `multiplier` | An axolotl, a fish, or a squid out of water dries out this many times as slowly. Below 1, it dries out faster. The dry rates multiply |
| `pack_hunt` | `radius` | When the mob hurts a mob, the mobs of its species in the radius attack that mob |
| `guard_players` | `radius` | When a mob hurts a player in the radius, the mob attacks that mob |
| `tongue_reach` | `blocks` | The tongue of a frog reaches this many blocks farther than 1.75 |
| `extra_prey` | `mobs`, `max_size` (`1`), `heal` (`0`) | A frog also eats the mobs, and slimes and magma cubes up to the size. Each one heals the amount. A medium slime gives 2 slimeballs, and a medium magma cube 2 froglights |
| `prey_preference` | `prefer`, `avoid`, `radius` (`16`) | The mob does not target the mobs of `avoid` while a mob of `prefer` is in the radius |
| `kill_drop_bonus` | `mobs`, `count`, `chance` (`1`) | When the mob kills one of the mobs, each drop comes the count more |
| `ember_charge` | `mobs`, `hits`, `seconds` | After the mob kills one of the mobs, its next hits set the target on fire |
| `croak_lure` | `radius` | Each 3 seconds, the small slimes and magma cubes in the radius move to the mob |
| `dig_wait` | `multiplier` | The wait of a sniffer between two digs is this many times the vanilla 8 minutes |
| `dig_loot` | `sherd_chance` (`0`), `double_chance` (`0`), `pitcher_weight` (`1`) | A dig of a sniffer gives a pottery sherd, a second item, or more pitcher pods |
| `dig_blocks` | `blocks` | A sniffer also digs in the blocks of the tag |
| `scent_find` | `radius` | A sniffer walks to suspicious sand or gravel in the radius and sniffs at it. It does not dig it |
| `moss_spread` | `interval_seconds` | Each interval, the dirt or stone under the mob turns to moss, under the sky or in a cave |
| `shove` | `radius`, `push` (`3`), `cooldown_seconds` (`4`) | The mob shoves a hostile mob in the radius away. It hurts no mob |
| `shed_rate` | `multiplier` | An armadillo drops a scute this many times as often |
| `brush_drops` | `count` | A brush on an armadillo gives this many scutes more |
| `roll_time` | `multiplier` | An armadillo stays rolled up this many times as long after the danger goes |
| `roll_delay` | `seconds` | An armadillo needs this many seconds more to roll up |
| `bug_lick` | `mobs`, `radius`, `damage` | The mob goes to the mobs in the radius and hits them, one time each second |
| `mob_aura` | `mobs`, `effect`, `seconds`, `radius`, `interval_seconds` (`1`), `when` (`always`), `amplifier` (`0`) | While the state is true, the mobs in the radius get the effect, each interval |
| `den_run` | `radius`, `seconds` (`10`), `blocks` (`#originofspawns:den_ground`) | Before an armadillo rolls up, it runs to a block of the tag in the radius. On such a block, it digs in |
| `stay_warm` | `seconds` (`0`), `when` (none) | Out of lava, a strider gets cold only after the seconds, and never while the state is true |
| `rider_effect` | `effect`, `seconds` (`3`), `when` (`always`) | While the state is true, a player that rides the mob gets the effect |
| `fever_run` | `radius` (`16`), `seconds` (`3`) | When water or rain hurts the mob, it gets Speed and runs to lava in the radius |
| `dismount_effect` | `effect`, `seconds` | When a player gets off the mob, the player gets the effect |
| `charge_swimmers` | `radius` | A wild nautilus gets angry at a player that swims in the radius |
| `push_power` | `multiplier` | A push or a hit sends a sulfur cube this many times as far |
| `block_power` | `multiplier` | The attribute changes of the block in a sulfur cube are this many times as strong |
| `shear_cuts` | `cuts` | Shears need this many cuts to take the block out of a sulfur cube |
| `seal_block` | none | An explosive sulfur cube drops its block when it explodes |
| `buoyant` | none | A sulfur cube floats in water with any block |
| `breed_cost` | `count` | A breed of the mob takes this many of its food |
| `contact_burn` | `damage` | A sulfur cube with no block burns what touches it, each second |
| `steady_fuse` | `multiplier` | The fuse of an explosive sulfur cube burns this many times as long, and fire does not prime it |

Changed types: `scare` takes `hostile` (all hostile mobs flee), and its
`mobs` is now optional. `split_count` takes a `chance`. The babies of a
sulfur cube split take genes from the pool, unless the cube has
`split_heir`. `item_search` also acts on a sulfur cube.

`dash_length`, `dash_charge`, and `dash_hit` also act on the dash of a
nautilus. `breath` also acts on a nautilus out of water, and `anger_time` on
its anger. `rider_fall` also acts on the rider of a mob that is not a horse.

`boost_time` also acts on a strider. A gene visual layer can have the target
`inner`, for the inner cube of a sulfur cube.

Changed types: `thorns` takes `when`. `dig_in` takes `blocks`, with the
default `#originofspawns:warren_ground`. The state `fleeing` also counts a
scared armadillo and a mob that panics in its brain.

A sniffer egg item keeps its parents and its hatch rate. When a player places
it, the egg block keeps them, and the snifflet takes their genes.
`extra_eggs` lays more egg items, and `hatch_rate` makes the hatch faster.

A frog records the parents of its frogspawn. Each tadpole takes their genes,
and `extra_eggs` adds tadpoles to the frogspawn. `calf_growth` also acts on a
tadpole.

A turtle egg block keeps the parents of its eggs. Each turtle that hatches
from it takes the genes of those parents, also when the parents are not in
the world.

Changed types: `calf_growth` takes a `multiplier` under 1, for a slower
growth, and it also acts on a turtle hatchling. `timed_drop` takes `when`.

`crop_raid` also acts on the walks of a fox to a berry bush. For a fox, the
owner is the nearest player in 32 blocks that it trusts.

Changed type: `first_strike` takes `extra` (a damage that it adds before the
multiplier), `any_target` (the first hit on any target counts, not only on a
player), and `when`. Its `multiplier` is now optional, with the default 1.

For an ocelot, the owner is the nearest player in 16 blocks that it trusts.

Changed types: `hunt_mobs` takes a `range`, and a sitting tame mob does not
hunt. `damage_to` takes `extra`, a damage that it adds before the
multiplier. `undying` takes `cooldown_seconds` and `regeneration_seconds`,
and it does not act on a damage that goes through invulnerability, as the
void or `/kill`.

The action `hurt` counts each time something hurts the mob, for
`speed_after`, `attribute_after`, and `self_effect_after`.

A species in the entity tag `#originofspawns:no_pool` has no pool. A mob of
it gets genes only from its parents, and its death does not count. The mule
is in the tag.
| `growth_aura` | `radius` (`8`), `multiplier`, `all_animals` (`false`), `at_workstation` (`false`) | The babies of the same species in the radius grow this many times as fast. A baby takes the aura one time each second, also near more than one mob with it. With `all_animals`, the babies of all animals take it. With `at_workstation`, the radius is round the workstation of the villager, and a villager with no workstation gives no aura |
| `calf_growth` | `multiplier` (`1`), `food_multiplier` (`1`) | A bred baby of the mob starts with its age divided by the multiplier. Food that a player gives to a baby with this effect makes it grow the food multiplier times as much |
| `panic_time` | `multiplier` | Multiplies the time that the mob panics after a hurt. A vanilla mob panics while the hurt is less than 2 seconds old |
| `panic_call` | `radius` (`12`), `speed` (`0`), `seconds` (`4`) | When something hurts the mob, the mobs of its species in the radius panic for the seconds, and run faster by the speed part |
| `guard_young` | `radius` (`4`), `damage` (`2`), `cooldown_seconds` (`3`), `range` (`12`) | When a hostile mob comes in the radius of a baby of the same species in the range, the mob charges it and hits it for the damage, one time each cooldown. It does not attack players |
| `burn_limit` | `seconds` | The mob does not burn longer than this after it leaves the fire. The smallest time counts |

A mob that converts into a species that carries all of its genes keeps them,
and its pedigree. A sheared mooshroom becomes a cow with the same genes.
For `push_on_hurt`, a `strength` of 0.5 pushes a mob about 3 blocks.
The tag `#originofspawns:hot_blocks` holds the damage of a magma block and a
campfire. The tag `#originofspawns:wallow` holds fire, freezing, and
hot blocks. The tag `#originofspawns:scorch` holds fire and hot blocks. The block tag `#originofspawns:rootable` holds grass, podzol, and
rooted dirt. The item tag `#originofspawns:gleanable` holds carrots,
potatoes, beetroots, and apples. The vanilla attribute `minecraft:tempt_range` sets how far a mob
follows a player with its food.

#### Wild mobs

| Type | Fields (default) | Effect |
|---|---|---|
| `dart_on_hurt` | `distance`, `cooldown_seconds` (`2`) | When something hurts the mob, it darts this many blocks to the side, one time each cooldown |
| `seek_depth` | `blocks`, `when` (`always`), `hunters` (none) | While the state is true, and a hunter of the list is in 8 blocks when the list is set, the mob in water swims this many blocks deeper |
| `current_push` | `multiplier` | Multiplies the push of flowing water on the mob. The multipliers multiply |
| `climb_water` | `blocks` | Each second, the mob in water swims up the column of water above it, as far as this many blocks |
| `breach` | `height`, `distance`, `cooldown_seconds` (`4`) | When a mob that targets it is in 16 blocks, the mob in water leaps out of the water, `height` blocks up and `distance` blocks ahead, one time each cooldown |
| `big_spawn` | `chance` | A salmon that spawns in a natural way is large with the chance |
| `fish_colors` | `base` (none), `pattern` (none), `from_coral` (`false`) | Sets the dye colors of a tropical fish when it spawns. Each field takes one dye color or a list, and the fish takes one of the list. With `from_coral`, the base color comes from the nearest coral in 8 blocks: tube blue, brain pink, bubble purple, fire red, and horn yellow. The first gene that sets a color wins |
| `first_hit_shield` | `multiplier`, `hunters` | The first hit of each hunter of the list does this many times its damage |
| `bluff` | `chance`, `hunters`, `seconds` (`30`) | When a hunter of the list first targets the mob, it gives up with the chance, and it does not target the mob for the seconds |
| `shake_off` | `seconds` | When something hurts the mob, the attacker loses it as target and does not target it for the seconds |
| `fin_flare` | `radius` (`2`), `chance`, `hunters`, `seconds` (`3`) | Each second, each hunter of the list in the radius that targets the mob loses it with the chance, for the seconds |
| `follow_mobs` | `radius`, `mobs` | The mob moves to the nearest mob of the list in the radius, and stays in 3 blocks of it |
| `remove_effect_aura` | `effect`, `radius` (`3`), `interval_seconds` (`5`) | Each interval, the mobs and the players in the radius lose the status effect |
| `coral_home` | `radius` (`16`) | The mob remembers the coral nearest to its spawn, and it swims back when it is farther than the radius |
| `puff` | `radius` (`0`), `rate` (`1`) | A pufferfish puffs up when a mob or a player comes in the radius, with 0 for the vanilla 2 blocks, and it puffs up this many times as fast. The largest radius counts, and the rates multiply |
| `puff_time` | `multiplier` | A pufferfish stays puffed up this many times as long |
| `sting` | `duration_multiplier` (`1`), `amplifier` (`0`), `effect` (none), `seconds` (`3`) | The Poison of the sting of a pufferfish lasts this many times as long, at the amplifier, and the sting also gives the effect for the seconds |
| `spine_scare` | `radius` (`4`), `hunters`, `seconds` (`3`) | While a pufferfish is puffed up fully, the hunters of the list in the radius lose it and flee from it |
| `ink_cloud` | `effect`, `seconds`, `radius` (`3`) | When a squid squirts ink, the mobs and the players in the radius get the effect for the seconds |
| `hazard_avoid` | `chance` | When a bat picks a flight target in lava, fire, or water, it picks a new one with the chance |
| `roost_wake` | `radius` | A resting bat wakes when a player comes in the radius, also a player that sneaks, and it flies away from the player |
| `dark_roost` | none | A bat roosts only where the light level is 0 |
| `roost_mushroom` | `interval_seconds` (`600`), `depth` (`4`) | While a bat rests, a brown or a red mushroom grows one time each interval on a block under its roost where a mushroom can stay |
| `colony_alarm` | `radius` (`0`), `sound_blocks` (`0`) | When something hurts the mob, the resting bats of its species in the radius wake. Players in `sound_blocks` blocks hear the alarm |
| `mimic_range` | `blocks` | A parrot mimics the hostile mobs in this many blocks. Vanilla mimics in 20 blocks. On a shoulder, it mimics in this range too |
| `hiss_warning` | `radius` (`4`), `cooldown_seconds` (`5`), `sound` (the creeper hiss), `pitch` (`0.5`), `flee` (`true`), `looked_at` (`false`) | When a player that is not its owner comes in the radius, the mob plays the sound, and with `flee` a wild mob flies away. With `looked_at`, only a player that looks at the mob starts the sound |
| `cure_parasite` | `radius` (`4`), `interval_seconds` (`60`) | Each interval, the mob cures the parasite of one mob of another species in the radius |
| `flee_from` | `mobs`, `radius` (`6`), `speed` (`0.3`) | The mob moves away from the nearest mob of the list in the radius, as a phantom keeps away from a cat |
| `turn_on_hunters` | `mobs`, `range` (`16`) | A mob of the list in the range that targets this mob becomes its target, also when this mob has another target |
| `shoulder_guard` | `multiplier` | While the parrot sits on the shoulder of a player, the player takes this many times the damage |
| `shoulder_glow` | `radius` (`16`), `seconds` (`2`), `interval_seconds` (`10`) | While the parrot sits on the shoulder of a player, the hostile mobs in the radius glow for the seconds, one time each interval |
| `feather_fall` | `multiplier` | While the parrot sits on the shoulder of a player, the player takes this many times the fall damage, and the parrot stays on the shoulder in a fall |
| `shoulder_mimic` | none | While the parrot sits on the shoulder of a player, it mimics each hostile mob that starts to target the player |
| `seek_jukebox` | `radius` | The parrot flies to a jukebox that plays in the radius |
| `dance_call` | `radius` (`24`) | While the parrot dances, the parrots in the radius fly to it |
| `cookie_safe` | none | The parrot does not eat a cookie, and a cookie does not hurt it |
| `item_range` | `blocks` | An allay finds items in this many blocks. Vanilla finds them in 32 blocks |
| `kin_sorter` | `tags` | An allay also collects the items that share an item tag of the list with its item |
| `duplicate_wait` | `seconds` | An allay waits this many seconds between two copies. Vanilla waits 300 seconds |
| `copy_health` | `multiplier` | The copies of an allay have this many times their maximum health. A copy takes the genes of the allay, as a baby of the allay and itself |
| `shard_saver` | `chance` | When an allay makes a copy, the player keeps the amethyst shard with the chance |
| `note_range` | `blocks` | An allay hears a note block in this many blocks. Vanilla hears it in 16 blocks |
| `heal_interval` | `seconds`, `when` (`always`) | While the state is true, an allay heals 1 health each this many seconds, in place of the vanilla 0.5 seconds. A wither heals 1 health each this many whole seconds, in place of the vanilla 1 second. The shortest wait counts |
| `evade` | `cooldown_seconds` (`6`) | One hit, melee or projectile, misses the mob each cooldown, and the mob steps aside |
| `escape_flight` | `blocks` | When something hurts the mob, it flies this many blocks up and away |
| `flop_to_water` | `radius` (`6`), `blocks` (`1`), `interval_seconds` (`1`) | Out of water, the mob jumps toward the nearest water in the radius, one time each interval |

A fish in a bucket keeps its genes. A salmon with the gene `originofspawns:run_red`
shows the visual `originofspawns:run_red_ocean` in place of it in an ocean. The marks
of a tropical fish go on its base texture, under its pattern. The entity tags
`#originofspawns:cleaner_clients` and `#originofspawns:cleaner_hosts` hold the mobs
that a cleaner fish heals and follows. The entity tag `#originofspawns:puffer_hunters`
holds the axolotl and the nautilus, and `#originofspawns:squid_hunters` holds the
guardian and the axolotl. A squid swims with its own push, so its speed genes scale
the push. A squid in its flee goal counts as `fleeing`. A bat flies with its own push
too, and its speed genes scale its step toward its flight target. The action `wake`
of `speed_after` is the moment that a bat stops resting. The genes of a parrot on a
shoulder act for the player, and a `timed_drop` of a shoulder parrot goes to the
player. A shoulder parrot shows no gene marks. The entity tag
`#originofspawns:dance_friends` holds the player and the parrot, and
`#originofspawns:allay_hunters` holds the raiders and the vex. The entity tag `#originofspawns:fish_hunters`
holds the axolotl and the fox, and `#originofspawns:fish` holds the cod, the
salmon, the tropical fish, and the pufferfish.

#### Bosses

| Type | Fields (default) | Effect |
|---|---|---|
| `curse` | `interval_seconds` (`0`), `radius` (`0`), `effect` (none), `seconds` (`60`) | Changes the curse of an elder guardian. It comes each interval, and it reaches the radius; 0 keeps the vanilla 60 seconds and 50 blocks. The shortest interval and the largest radius count. The curse also gives the effect for the seconds |
| `spike_reach` | `radius` | Each second, the spikes of a guardian hurt the players in the radius, with the damage of the spikes |
| `spike_volley` | `count` (`5`), `damage` (`3`), `interval_seconds` (`8`), `range` (`12`) | When a player is in the range, the mob shoots this many spikes at the player each interval, each with the damage |
| `bubble_snare` | `interval_seconds` (`15`), `seconds` (`3`) | Each interval, a column of bubbles pulls the target of the mob down for the seconds, while the target is in water |
| `ally_shield` | `mobs`, `multiplier`, `radius` (`16`) | The mobs of the list in the radius take this many times the damage |
| `call_at_health` | `threshold` (`0.5`), `count` (`3`), `mob` | One time, when the health of the mob falls under the threshold, the mobs of the type in 32 blocks come to its side and attack its attacker. New ones spawn for the rest of the count |
| `skull_volley` | `rate` (`1`), `extra` (`0`) | The three heads of a wither shoot this many times as often. Each shot of a head also shoots `extra` more skulls, with a small spread |
| `skulls` | `damage` (`1`), `blast` (`1`), `wither_duration` (`1`), `extra_amplifier` (`0`), `when` (`always`) | While the state is true, the skulls of the mob do this many times the damage, explode with this many times the power, and give Wither for this many times as long. `extra_amplifier` makes the Wither this many levels higher |
| `armor_threshold` | `threshold` | A wither gets its wither armor when its health is at or under this part of its maximum health. Vanilla is 0.5. The highest threshold counts |
| `rending_charge` | `interval_seconds` (`10`), `damage` (`15`) | While a wither has its armor, it charges at its target one time each interval. The charge lasts 1 second, breaks the blocks in its path when the mob griefing rule is on, and does the damage on the first hit |
| `quake` | `spawn_power` (`7`), `armor_power` (`0`) | The spawn explosion of a wither has this power. When it gets its armor, it explodes one time with `armor_power`. 0 is no explosion. The highest power counts |
| `summon_at_health` | `steps`, `count` (`3`), `mob` | The mob summons `count` mobs of the type at each step of its health, one time for each step. 1 step is 50%; 2 steps are 50% and 25%; 3 steps are 75%, 50%, and 25%. The mobs attack its attacker |
| `bone_command` | `radius` (`32`), `mobs` | Each second, the mobs of the list in the radius get Strength I and Resistance I for 3 seconds, and they attack the target of the mob |

The `seeker_fireballs`, `fire_aura`, and `water_damage` types also act on a
wither and on its skulls. The entity tag `#originofspawns:wither_command`
holds the mobs of the Bone Command gene. The gene marks of a wither go on its
normal and its blue texture, and the wither armor draws over them.

These types act on a warden.

| Type | Fields (default) | Effect |
|---|---|---|
| `listen_range` | `blocks` | The mob hears vibrations in this many blocks. Vanilla is 16. The largest range counts |
| `deep_hearing` | `sneak_radius` (`4`) | Wool does not stop the vibrations that the mob hears. The mob also hears a player that sneaks and moves in the radius |
| `dig_delay` | `seconds` | The mob digs back into the ground after this many seconds with no sound. Vanilla is 60 |
| `sniff` | `rate` (`1`), `range` (`1`) | The mob sniffs this many times as often, and its sniff angers it at a target in this many times the vanilla 6 blocks |
| `trail_scent` | `seconds` (`30`) | When the mob loses its target, it walks to the last place where the target stood. It keeps that place for the seconds |
| `sonic_boom` | `damage` (`0`), `rate` (`1`), `width` (`0`) | A damage above 0 replaces the vanilla 10 damage of the sonic boom. The boom comes this many times as often. A width above 0 makes the boom also hit each other player in a line of this width |
| `darkness_pulse` | `radius` (`0`), `interval_seconds` (`0`) | The Darkness of the mob reaches this many blocks, and it comes each interval. 0 keeps the vanilla 20 blocks and 6 seconds |
| `sculk_bloom` | `radius` (`8`), `shrieker_seconds` (`60`) | Each second, the block under the mob turns to sculk when it is in the block tag `#originofspawns:sculk_bloom_blocks`. Each interval, a sculk shrieker that cannot summon grows in the radius. Both follow the mob griefing rule |
| `burrow_ambush` | `seconds` (`10`), `radius` (`2`) | When the target of the mob is out of reach for the seconds, the mob digs and comes up in the radius of the target. A target is out of reach when it is more than 3 blocks away and the mob has no full path to it |

The `shield_break` and `armor_break` types also act on the melee hits of a
warden. A gene visual can have a `glow_mask` texture. The vanilla glow of
the pulsating spots of a warden does not show on the pixels of the mask that
have an alpha above 0.

These types act on an ender dragon.

| Type | Fields (default) | Effect |
|---|---|---|
| `crystal_heal` | `multiplier` | The end crystals heal the dragon this many times as fast |
| `caged_crystals` | none | In the End, each end crystal on a pillar gets a cage of iron bars one time. The bars go only in air |
| `crystal_regrowth` | `seconds` (`60`) | In the End, each end crystal on a pillar grows back one time, the seconds after it breaks |
| `breath_cloud` | `radius` (`1`), `duration` (`1`), `damage` (`1`), `mites` (`0`) | The breath clouds of the mob have this many times the radius, last this many times as long, and do this many times the damage. Each cloud hatches `mites` endermites |
| `strafe` | `rate` (`1`), `fireballs` (`1`) | The dragon starts to strafe a player this many times as often, and each strafe shoots this many fireballs with a small spread |
| `wing_sweep` | `knockback` (`1`), `lift` (`1`) | The wing sweep throws players this many times as far and as high |
| `part_damage` | `divisor` | The parts of the dragon other than the head and the neck take the damage divided by this number, and 1 more. Vanilla is 4. The smallest divisor counts |
| `sit_damage_limit` | `fraction` | The dragon flies up after it takes this part of its maximum health while it sits. Vanilla is 0.25. The largest part counts |
| `head_damage_taken` | `multiplier` | The head of the dragon takes this many times the damage |
| `dive_strike` | `height` (`30`), `damage` (`2`) | At the start of a charge, the dragon moves up to this many blocks above the place that it charges at, and dives. Its head does this many times the damage while it charges |
| `lift_roar` | `radius` (`12`), `seconds` (`3`) | When the dragon lands on the portal, it roars, and the players in the radius get Levitation for the seconds |
| `sit_time` | `extra_seconds` | The dragon looks for a target this many seconds longer while it sits on the portal. Vanilla is 5 seconds |

The gene marks of an ender dragon go on its texture, under the eye glow.
The dying dragon shows no marks.

#### Villagers

These types act on a villager. Some also act on other mobs.

| Type | Fields (default) | Effect |
|---|---|---|
| `trade_price` | `items` (all), `others` (`false`), `multiplier` (`1`), `extra` (`0`) | Changes the price of the trades each time a player starts to trade. It acts on the trades whose first cost or result is in `items`, or with `others` on the other trades. The multiplier changes the count of the first cost. `extra` adds to the first cost when it is emeralds |
| `trade_goods` | `items` (all), `others` (`false`), `extra_result` (`0`), `enchant_levels` (`0`), `enchantment` (none), `level` (`1`), `upgrade_chance` (`0`), `second_map_target` (`false`) | Changes the goods of a new trade when the villager gets it. The filter is as in `trade_price`. `extra_result` adds to the count of the result. `enchant_levels` enchants an enchanted result again with this many more levels. `enchantment` adds an enchantment at `level`. `upgrade_chance` is the chance that each enchantment of an enchanted book is one level higher. With `second_map_target`, an explorer map also shows the next structure of the same kind |
| `extra_trade` | `count` (`1`), `chance` (`1`) | The villager gets this many more trades at each level, from the vanilla trade list of its profession. A wandering trader gets them from its own trade lists. Each extra trade comes with the chance |
| `restocks` | `extra`, `chance` (`1`) | Changes the count of restocks each day. Vanilla allows 2. The extra restocks come on a day with the chance. The minimum is 1 |
| `demand_rate` | `multiplier` | Multiplies the price rise of the trades from demand |
| `reputation_rate` | `multiplier`, `cure_only` (`false`) | Multiplies the price fall of the trades from a good name with the player. With `cure_only`, only the good name from a cure counts |
| `heal_aura` | `mobs`, `amount`, `interval_seconds` (`4`), `radius` (`8`), `when` (`always`) | Heals the mobs of the list in the radius each interval, while the state is true |
| `golem_call` | `villagers` (`1`) | The villager needs only this many villagers, itself included, to summon an iron golem when it panics. Vanilla needs 3 |
| `cure_aid` | `radius` (`8`), `multiplier` | A zombie villager in the radius cures this many times as fast |
| `turn_chance` | `chance` | The chance that a zombie turns the villager when it kills it on Normal. Vanilla is 0.5. On Hard, a zombie always turns it |
| `cure_reward` | `item` (`minecraft:emerald`), `count` | When a player cures the zombie villager, the player gets the items |
| `keep_profession` | none | The villager keeps its profession, its trades, and its level when it loses its workstation |
| `raid_alarm` | `radius` (`32`) | When a raider is in the radius, the villagers in the radius go inside, as when a bell rings |
| `ring_bell` | `radius` (`32`) | When the villager sees a raider in 16 blocks, it walks to the nearest bell in the radius and rings it |
| `hide_in_raid` | none | While a raid is near, the villager hides in a house, as when a bell rings. It does no work while it hides |
| `door_bar` | `radius` (`8`), `multiplier` (`2`) | While a raid is near, the villager closes the wooden doors in the radius. A raider needs this many times as long to break a door in the radius |
| `replant` | `radius` (`16`) | While a raid is near, the villager remembers the crops on the farmland in the radius. After the raid, it plants them again where they are gone |
| `harvest_bonus` | `extra` (`1`) | When the villager harvests a mature crop, it gets this many more crop items |
| `share_food` | `interval_seconds` (`30`) | Each interval, a villager with too much food throws half of a food stack to a villager in 8 blocks that wants food. This comes in addition to the vanilla food share |
| `morning_drop` | `items`, `chance` | Each morning, the mob drops one random item of the list with the chance |
| `point_structure` | `structures`, `radius` (`256`), `seconds` (`10`) | One time each day, when a player talks to the villager, it points with particles to the nearest structure of the tag in the radius |

These types act on a wandering trader. A trader keeps its prices, so
`trade_price` acts on it one time, when it gets its trades.

| Type | Fields (default) | Effect |
|---|---|---|
| `extra_buy` | `count` (`2`), `extra_pay` (`1`) | The trader buys this many more kinds of goods, from the vanilla list of goods that a trader buys, and it pays `extra_pay` more emeralds for each good that it buys |
| `rare_trade` | `items`, `price` (`8`) | The trader gets one more trade that sells one random item of the list for the price in emeralds |
| `biome_map_trade` | `biomes`, `price` (`12`) | The trader gets one more trade that sells a map to the nearest biome of the tag in 3200 blocks, for the price in emeralds and a compass |
| `leave_sooner` | `seconds` | The trader leaves this many seconds sooner |
| `pack_health` | `multiplier` | The trader llamas on the leads of the mob have this many times their maximum health |
| `llama_guard` | `rate` (`2`), `damage` (`2`) | The trader llamas on the leads of the mob spit this many times as often, and their spit does `damage` more damage |
| `extra_llama` | `count` (`1`), `goods` (`4`) | The trader comes with this many more trader llamas. Each one carries a chest with `goods` random results of the trades of the trader |
| `shared_veil` | none | While the mob is invisible, the trader llamas on its leads are invisible too |
| `drop_lead` | `chance` | When the mob starts to flee, it drops the lead of one llama with the chance |
| `veil` | `radius`, `speed` (`false`), `seconds` (`180`) | When a hostile mob comes in the radius, the mob drinks Invisibility, also in the day. With `speed`, it also gets Speed |
| `veil_on_hurt` | `cooldown_seconds` (`120`) | When something hurts the mob, it drinks Invisibility at once, one time each cooldown. The effect lasts until the mob drinks milk |

A wandering trader that stays its full time in a village with an iron golem
in 32 blocks counts as `protected`. The item tag
`#originofspawns:trader_rare_goods` and the biome tag
`#originofspawns:rare_map_biomes` hold the rare goods and the map biomes of
the trader genes.

A zombie villager carries the villager genes. It takes its genes from the
villager pool, and it has no pool of its own: its death and its kills do
not count. While it is a zombie, only its `attribute`, `damage_taken`,
`damage_taken_when`, and `cure_reward` effects act. Its marks come from the
visual `<namespace>:zombie_villager/<gene>`.

A family can list the villager professions that give it 2 points, as the
`professions` field of the family says. The item tags `#originofspawns:scholar_goods`,
`#originofspawns:bulk_goods`, `#originofspawns:cooked_food`, `#originofspawns:smith_goods`,
`#originofspawns:explorer_maps`, `#originofspawns:bows`, `#originofspawns:fletcher_goods`,
`#originofspawns:leather_goods`, and `#originofspawns:lucky_finds` hold the goods of the villager genes.
The entity tag `#originofspawns:villager_threats` holds the zombies and the raiders. The structure tag
`#originofspawns:strange_tales` holds the structures that a villager tells of.

#### Players

These types act on a player. A perk, a player family, an inherited gene, or
an epigenetic buff gives them. The types of the mobs, such as `attribute`,
`damage_taken`, `damage_taken_when`, `damage_dealt_when`, `effect_on_hit`,
and `swim_speed`, also act on a player.

| Type | Fields | Result |
|---|---|---|
| `place_speed` | `multiplier` | The player places blocks faster while it holds the use key. The multiplier divides the vanilla wait of 4 ticks |
| `ore_glow` | `radius` (`4`), `seconds` (`2`) | After the player mines a block under the surface, the ores in the radius glow. Only that player sees the glow |
| `crop_growth` | `radius` (`6`), `multiplier`, `when` (`always`) | The crops in the radius grow faster. `0.15` gives 15% more random ticks. A mob can have it too, and for a mob it acts while the state is true |
| `extra_harvest` | `chance` | A mature crop that the player harvests has this chance to drop one more item |
| `hunger_rate` | `multiplier` | Multiplies the exhaustion of the player. `0.8` makes hunger drop 20% more slowly |
| `night_vision_in_dark` | `max_light` (`7`) | The player has Night Vision while the light at its eyes is this level or lower. A Night Vision potion stays |
| `sun_blind` | `seconds` (`3`) | Blindness for the seconds when the player first stands in full sun |
| `status_when` | `effect`, `amplifier` (`0`), `when` | The player has the status effect while the state is true |
| `sun_air_loss` | `after_seconds` (`600`) | After this time in the sun on land, the air of the player does not fill. It drops 10 each second, and at 0 the player drowns. Water or rain sets the time back to 0 |
| `notice_range` | `multiplier`, `when` (`always`) | Multiplies the range from which mobs notice the player, while the state is true. It cannot reach past the follow range of a mob |
| `animals_flee` | `radius` (`8`) | Animals that are not tame and not on a lead walk away from the player |
| `knockback_taken` | `multiplier` | Multiplies the knockback that the player takes |
| `sink` | `speed` (`0.03`) | The player sinks in water by this speed each tick |
| `freeze_rate` | `multiplier` | Multiplies how fast powder snow freezes the player |
| `graze` | `food` (`1`) | A hungry player eats grass, ferns, and leaves (the block tag `#originofspawns:graze`) by use with an empty hand. A grass block becomes dirt |
| `food_value` | `items`, `multiplier` | Multiplies the food and the saturation of the items of the tag |
| `raw_meat` | | Raw beef, porkchop, chicken, mutton, rabbit, cod, and salmon give the food of their cooked item, with no bad effect |
| `saturation_rate` | `multiplier` | Multiplies how fast the saturation drops. `0.7` drops 30% more slowly |
| `adrenaline` | `health` (`8`), `seconds` (`8`), `cooldown_seconds` (`60`) | At this health or lower, Speed I and Strength I for the seconds, one time in each cooldown |
| `adrenaline_crash` | `seconds` (`8`) | Slowness I and Hunger I for the seconds after an `adrenaline` burst |
| `natural_healing` | `speed` (`1`), `hunger` (`1`) | Multiplies the speed of the natural healing, and the hunger that it uses |
| `potion_healing` | `multiplier` | Multiplies the health that the Instant Health effect gives |
| `echolocation` | `radius` (`16`) | While the player sneaks, the mobs in the radius glow on its screen |
| `mob_trails` | `radius` (`24`) | The player sees particles at the mobs that move in the radius |
| `nausea_triggers` | `radius` (`4`) | A zombie or a dropped rotten flesh in the radius gives Nausea |
| `claws` | `speed` (`4`) | An empty hand digs the blocks of the tag `#originofspawns:claw_diggable` at this speed. A stone shovel digs at 4 |
| `tool_wear` | `multiplier` | Multiplies the durability that the tools in the hands lose |
| `wall_climb` | | The player climbs a wall while it sneaks against it |
| `jump_hunger` | `multiplier` | Multiplies the hunger of each jump |
| `camouflage` | `seconds` (`2`) | After this time still, with leaves, grass, or a fern at the feet or the eyes, and no chestplate, the player is invisible |
| `sleep_restore` | | A sleep that ends in the day restores all hunger and health |
| `after_sleep` | `effect`, `seconds` (`60`), `amplifier` (`0`) | A status effect after a sleep that ends in the day |
| `symbiosis` | `radius` (`8`), `heal` (`1`), `interval_seconds` (`10`) | While a tame animal of the player is in the radius, the player heals after each interval |
| `shared_damage` | `part` (`0.25`), `radius` (`8`) | The player takes this part of the damage of its tame animals in the radius |
| `immune_memory` | `step` (`0.2`), `max` (`0.6`) | Each bad effect that the player survives makes that effect shorter by the step, to the maximum |
| `good_effects` | `multiplier` | Multiplies the time of the good effects |
| `tough_stomach` | | No bad effect from the foods of the tag `#originofspawns:tough_stomach` |
| `golden_apple` | `multiplier` | Multiplies the time of the effects of golden apples |
| `glow_light` | `level` (`10`) | A light block of this level follows the eyes of the player |
| `mimic_scent` | `mobs` | The mobs of the tag do not target the player. After the player hits one of them, they target it again for 2 minutes |
| `trade_penalty` | `multiplier` | Villagers add this part of the base cost to each trade. `1.2` adds 20% |
| `golem_anger` | `radius` (`16`) | Iron golems in the radius that no player built attack the player |

A perk of the Lamarck school acts at a part of its strength while it grows.
A multiplier then moves toward 1, and an amount moves toward 0. Effects with
no strength, such as `wall_climb`, act in full.

### Gene visuals

The look of a gene is in the resource packs, not in the data packs.
The file `assets/<namespace>/gene_visuals/<name>.json` is the visual of the
gene `<namespace>:<name>`.
For a horse, a donkey, a mule, a skeleton horse, or a zombie horse, the file
`assets/<namespace>/gene_visuals/<species>/<name>.json` comes first when it
exists. The donkey and the mule use it for Ram Charge, because they have no
mane.
A resource pack can change the look of any gene.

    {
        "region_map": "originofspawns:textures/region/humanoid.png",
        "layers": [
            { "materials": ["skin"], "effect": { "type": "desaturate", "amount": 0.4, "darken": 0.15 } },
            { "regions": ["hands", "feet"], "effect": { "type": "spots", "colors": ["#1A1A1A", "#8B2E1F"], "density": 0.35 } }
        ],
        "model": "originofspawns:bone_legs"
    }

| Field | Default | Description |
|---|---|---|
| `region_map` | `originofspawns:textures/region/humanoid.png` | The map that labels the pixels of the mob texture |
| `layers` | | The changes to the texture, in order. A layer with no `regions` or no `materials` covers all of them. A layer can have an `order`, an integer with the default `0`. A layer can have a `target`: `body` (the default), `outer`, or `wind`. An `outer` layer goes on the outer layer of the mob, such as the cloth of the stray, and covers all of its pixels. A `wind` layer goes on the wind texture of a breeze in the same way |
| `model` | none | A gene model that adds cubes to the mob, for example `originofspawns:bone_legs` |
| `glow_mask` | none | A texture whose pixels with an alpha above 0 clear the vanilla glow of the mob at the same place. The pulsating spots of a warden and the eyes of a spider use it now |
| `glow_layer` | none | A texture of the size of the mob texture that draws on the model of the mob at full light, as the vanilla eyes of a spider do. The ender dragon and the spider use it now, for the throat of Wide Breath and the eyes of Eye Shine |

The layers of all the genes of a mob go on in sequence of their `order`.
A layer with a lower order goes on first, so a higher order puts a mark on top
of the marks of other genes.
Layers with the same order keep the order of the gene ids, and the order in
their recipe.

The regions are `face`, `scalp`, `torso`, `arms`, `hands`, `legs`,
`lower_legs`, and `feet`. The materials are `skin`, `cloth`, and `eyes`.
The skeleton map, `originofspawns:textures/region/skeleton.png`, also has the
regions `ribs`, `spine`, `pelvis`, `joints`, and `eye_sockets`, and the
material `bone`.

| Effect | Fields | Result |
|---|---|---|
| `desaturate` | `amount`, `darken` | Moves the color toward gray, and makes it darker |
| `spots` | `colors`, `density` | Puts spots of the colors on a part of the pixels |
| `pattern` | `texture`, `tint` | Stamps a tiled grayscale texture in the tint color |
| `erase` | `texture` (none) | Makes the pixels transparent. With a texture, it erases only the pixels where the tiled texture has an alpha above 0. A 64 x 64 texture moves to the baby and split layouts, as a pattern does |

### Gene models

A gene model adds cubes to the model of a mob.
The file `assets/<namespace>/gene_models/<name>.json` is the model
`<namespace>:<name>`.
Each cube moves with one bone: `head`, `body`, `right_arm`, `left_arm`,
`right_leg`, or `left_leg`. A creeper has `head`, `body`, `right_hind_leg`,
`left_hind_leg`, `right_front_leg`, and `left_front_leg`. A spider has `head`,
`body` (the front part), `abdomen`, and the eight legs: `right_hind_leg`,
`left_hind_leg`, `right_middle_hind_leg`, `left_middle_hind_leg`,
`right_middle_front_leg`, `left_middle_front_leg`, `right_front_leg`, and
`left_front_leg`. A cave spider has the same bones as the spider.
A pillager, a vindicator, and an evoker have the humanoid bones. The crossed
arms of a vindicator or an evoker are a different part, so a model on an arm
shows only while the arms are apart, when it attacks or casts a spell.
A witch has `head`, `body`, `arms`, `right_leg`, `left_leg`, `hat`, and
`nose`. The arms are one part, and they are always crossed. The `hat` is the
flat brim of the hat. It is a part of the head, so a cube on it moves with
the head. The cube is in the coordinates of the brim, which start at the
corner of the brim, 5 pixels left, 10 pixels up, and 5 pixels to the front
of the head pivot. The higher parts of the hat do not have a bone. The
`nose` is also a part of the head. The gene marks of a witch are 64 x 128,
the size of the witch texture.
An enderman has the humanoid bones. The vanilla eyes layer draws over its
eyes, so a gene that changes the eyes uses a gene model with `glow`. An
endermite has `segment0` (the head), `segment1` (the body), `segment2` (the
tail), and `segment3` (the tip of the tail).
A slime has `cube` (the inner cube), `right_eye`, `left_eye`, and `mouth`.
The outer gel has the same place as the inner cube, and it also draws with
the gene marks. A magma cube has `cube0` to `cube7`, the eight layers from
the top, and `inside_cube`. The marks and the models grow with the size of
the cube.
A piglin, a piglin brute, and a zombified piglin have the humanoid bones and
`right_ear` and `left_ear`, parts of the head. A hoglin and a zoglin have
`head`, `body`, the four leg bones of the creeper, `right_ear`, `left_ear`,
`right_horn` and `left_horn` (the tusks), parts of the head, and `mane`, a
part of the body. A baby of these mobs has its own vanilla texture, so it gets
no marks.
The coordinates are in pixels, in the coordinates of the bone, as in the
vanilla models.
A phantom has `body`, `head`, `tail_base`, `tail_tip`, `left_wing_base`,
`left_wing_tip`, `right_wing_base`, and `right_wing_tip`. Each tip is a part
of its base, so a cube on a tip moves with the wing. A ghast has `body` and
`tentacle0` to `tentacle8`. A blaze has `head` and `part0` to `part11`, the
twelve rods. A breeze has `body`, `head`, and `rod_1` to `rod_3`. The vanilla
eyes layer of a phantom and of a breeze draws over the eyes, so a gene that
changes the eyes uses a gene model with `glow`. A gene model bone can be at
each depth in the model.
A guardian has `head`, `eye`, `tail0`, `tail1`, `tail2`, and `spike0` to
`spike11`. The eye, the first tail part, and the spikes are parts of the
head. Each next tail part is a part of the one before it. The twelve spikes
share one place on the texture, so a spike mark shows on each spike.
A camel husk has `body`, `head`, the two ears, and the four legs. A zombie
nautilus has `shell`, `upper_mouth`, `inner_mouth`, and `lower_mouth`. A
zombie horse and a skeleton horse have the horse bones and `tail`. A baby
horse has another texture layout, so it gets no gene marks and no gene
models.
A silverfish has `segment0` to `segment6`, the seven segments from the head,
and `layer0` to `layer2`, the three back layers from the front. Most pixels
of the back layers are clear, so a mark on a layer colors its bristles. A
shulker has `lid`, `base`, and `head`. A ravager has `neck`, `head` (a part
of the neck), `right_horn`, `left_horn`, and `mouth` (parts of the head),
`body`, and the four leg bones of the creeper. A creaking has `root`, which
holds `upper_body` and the two legs, and `upper_body` holds `head`, `body`,
`right_arm`, and `left_arm`. The eye glow layer of a creaking draws over its
eyes, so a gene that changes the eyes uses a gene model with `glow`.
A wolf has `head`, `body` (the back half of the body), `upper_body` (the
mane), the four leg bones of the creeper, and `tail`. `body` and
`upper_body` turn 90 degrees round X. The collar and the wolf armor draw over
the marks. A wolf in wolf armor draws no gene models. A baby wolf has its own
model and texture, so it draws no gene marks and no gene models until it
grows up. It keeps its genes.
A polar bear has `head`, `body`, and the four leg bones of the creeper.
`body` turns 90 degrees round X. The game builds the polar bear mesh 1.2
times larger, on the root of the model, so the gene models grow with it.
Write the parts in the unscaled coordinates of the vanilla model. Ice Crust
uses `body`. A cub has its own model and texture, so it draws no gene marks
and no gene models until it grows up. It keeps its genes.
A bee has no gene model. Its marks go on the four adult textures: plain,
angry, nectar, and angry nectar. A baby bee has its own model and textures,
so it draws no gene marks until it grows up. It keeps its genes.
A goat has `head`, `body`, and the four leg bones of the creeper. `body`
turns 90 degrees round X. The horns are parts of the head and use the same
texture, so the marks on a horn go away with a lost horn. Horn Shell uses
`body`. A baby goat has its own model and texture, so it draws no gene marks
and no gene models until it grows up. It keeps its genes.
A dolphin has `head` and `body`. The fins and the tail are parts of the
body. Barnacles uses `body`. The item that a dolphin carries in its mouth
draws over the marks. A baby dolphin has its own model and texture, so it
draws no gene marks and no gene models until it grows up. It keeps its
genes.
A panda has `head`, `body`, and the four leg bones of the creeper. `body`
turns 90 degrees round X. The 7 personality textures have one layout, so
one region map and one set of marks serve all 7. Thick Fluff uses `body` and
the texture of the mob. A baby panda has its own model and textures, so it
draws no gene marks and no gene models until it grows up. It keeps its
genes.
A llama has `head`, `body`, and the four leg bones of the creeper. `body`
turns 90 degrees round X. The 4 colors have one layout, so one region map
and one set of marks serve all 4. The carpet draws over the marks, and no
mark goes on a chest. Thick Wool uses `body` and the texture of the mob
(128 x 64). A trader llama has no genes, so it keeps its texture. A baby
llama has its own model and textures, so it draws no gene marks and no gene
models until it grows up. It keeps its genes.
An iron golem has `head`, `body`, the two arms, and the two legs. `body`
does not turn. Thick Plating uses `body`. The cracks of a hurt golem and the
poppy draw over the marks. A golem that a player builds has no genes, so it
keeps its texture. The golem has no baby.

    {
        "texture": "originofspawns:textures/entity/bone_leg.png",
        "texture_width": 16,
        "texture_height": 16,
        "parts": [
            { "bone": "right_leg", "uv": [0, 0], "from": [-1.5, 6, -1.5], "size": [3, 6, 3] }
        ]
    }

| Field | Default | Description |
|---|---|---|
| `texture` | | The texture of the cubes. It is optional when `mob_texture` is `true` |
| `mob_texture` | `false` | The cubes use the texture of the mob, with the marks of all its genes. A swollen copy of a body part keeps the marks of the other genes this way |
| `texture_width`, `texture_height` | `64` | The size of the texture |
| `parts` | | The cubes |

| Part field | Default | Description |
|---|---|---|
| `bone` | | The bone that the cube moves with |
| `uv` | | The top left corner of the box UV in the texture |
| `from` | | The corner of the cube with the smallest coordinates |
| `size` | | The size of the cube |
| `inflate` | `0` | Makes the cube larger on each side, with no change to its UV |
| `mirror` | `false` | Mirrors the UV |
| `pivot` | `[0, 0, 0]` | The point that the cube turns around, in the coordinates of the bone |
| `rotation` | `[0, 0, 0]` | The angles around the X, Y, and Z axes of the pivot, in degrees |
| `glow` | `false` | Gives the cube full light, so that it is bright in the dark |

### Baby zombies

Baby zombies use a smaller model with another texture layout.
Draw the marks and the models for the adult only.
The game moves each adult face of the region map and of the marks to the same
baby face, and it moves and scales the cubes of gene models from the adult
bones to the baby bones.
A pattern smaller than 64 x 64 is a tile, and it stays as it is.
Thin marks can lose detail, because an adult limb of 12 rows becomes 5 rows.

### Genes on mobs

- A mob gets its genes one time, when it first joins a world.
- Each gene has a chance equal to its frequency in the pool of the biome
  category, or its mutation rate if that is higher.
- A mob carries a maximum of 5 genes. The genes with the highest frequency
  stay.
- A baby that a player breeds takes the genes of its parents, not the pool.
  A gene of both parents always passes. A gene of one parent passes with a
  chance of 50%. A gene that is not in the pool of the species goes. Over 5
  genes, the genes of the family with the most points stay first. Then, with
  a chance of 5%, one gene mutates: a gene from the pool takes the place of
  one gene. This is true for each species that a player can breed and that
  has genes. A new species needs no code for it.
- A bred baby does not count for the pool when it dies.

### Mobs of other mods

- A mob of another mod gets no genes, no parasite, and no kin group.
- A data pack can give it genes: a gene that names its entity type in
  `species` makes a pool for it. Then the mob also joins kin groups.
- A data pack gives a parasite kind to a mob of another mod with the entity
  type tag `originofspawns:parasite/<kind>`. The kinds are `warble_fly`,
  `feather_louse`, `gill_fluke`, `grave_worm`, `spore_blight`, `ember_tick`,
  `void_louse`, `ague`, `rot_mold`, and `rust_bloom`. A species of the game
  keeps its own kind. When a species is in more tags, the first kind in this
  list wins.

      // data/originofspawns/tags/entity_type/parasite/warble_fly.json
      { "values": ["othermod:deer"] }

- The export and the poster show such a species with a gray face.

### Neutral mobs that fight the player

These rules are for the species in the tag
`#originofspawns:neutral_fighters`. Now it holds the wolf, the polar bear,
the bee, the goat, the dolphin, the panda, the llama, and the iron golem.

- Each death of a wild mob counts in the pool, angry or not.
- A tame mob is a mob of the tag with an owner, for example a tame wolf.
  It keeps its genes and gets no new genes. Living evolution does not change
  it.
- The death of a tame mob does not count in the pool. Its kills of players
  do not count either.
- A bred baby gets genes from the pool, also when it is tame at birth.
- A call of a tame mob (`call_on_hurt`, `call_on_sight`, `call_on_hit`,
  `call_on_death`, and `ally_effect_on_hit`) reaches only the mobs of the
  same owner. A call of a wild mob reaches only wild mobs. A tame mob never
  calls its pack at its owner or at a mob of its owner.
- The vanilla call of a hurt mob of the tag, for example of a dolphin or a
  panda, follows the same rule.
- A wild mob uses a gain that acts on players only on a player that it
  targets, that it is angry at, or that hurt it. A tame mob uses such a gain
  on each living entity that it targets or that hurt it, but never on its
  owner or on a mob of the same owner. This covers `aura` (not `allies`),
  `first_strike`, `thorns`, the calls, `ally_effect_on_hit`,
  `damage_dealt_when` with `players_only`, and the states `target_player`,
  `chasing_player`, and `sees_player`.

The species of the tag add these rules:

- The polar bear: each death counts. A player cannot tame or breed it, so
  the rules of tame mobs never act on it. A cub gets genes from the pool. A
  vanilla adult calls no other bear when something hurts it. A hurt cub
  calls the adults near it, and `anger_range` on an adult makes it hear the
  cub from farther.
- The bee: each death counts. A player cannot tame a bee. A bred baby gets
  genes from the pool. A bee that answers a call needs to see the attacker,
  as in vanilla.
- The goat: each death counts. A player cannot tame a goat. A bred baby
  gets genes from the pool. A goat with genes has a target: the mob or the
  player that it prepares to ram. It rams its target first, also a target
  that a call gives it, and it forgets the target after the ram. A goat with
  no genes rams as in vanilla. A higher `minecraft:jump_strength` also makes
  a goat look farther for the place of its long jump, in the same ratio.
- The dolphin: each death counts. A player cannot tame a dolphin. A baby
  gets genes from the pool. On a dolphin, `minecraft:movement_speed` is also
  its swim speed.
- The panda: each death counts. A player cannot tame a panda. A bred baby
  gets genes from the pool and its personality as in vanilla. In vanilla,
  only an aggressive panda keeps a fight, and only aggressive pandas answer
  a call. A panda with `fight_back`, the gain of the Grumps family, fights
  with any personality.
- The llama: a tame llama uses the rules of tame mobs above, as a tame
  wolf. The llamas of its caravan are the llamas of the same owner. Each
  death of a wild llama counts. The trader llama is not in the tag, and it
  gets no genes. The llama has no melee hit: its genes change its spit.
- The iron golem: a golem that a player builds gets no genes, and its
  death does not count. A golem that spawns in a village, also one that
  villagers call, gets genes from the pool. Each death of a golem with genes
  counts. Against mobs, the golem uses its gains as in vanilla. The snow
  golem is not in the tag.

### Entity tags

These tags of entity types change vanilla spawns. A data pack can add a
species to them.

| Tag | Effect |
|---|---|
| `#originofspawns:no_random_equipment` | The species spawns with no random weapon, no random armor, and no random enchantments. A natural weapon, such as the bow of a skeleton, stays |
| `#originofspawns:no_item_pickup` | The species does not pick up items, unless a gene gives it pickup |
| `#originofspawns:no_vanilla_babies` | The species spawns no babies in vanilla ways. Its babies come only from a gene |
| `#originofspawns:neutral_fighters` | The species is a neutral mob that fights the player. The rules of these mobs apply to it. It holds the wolf, the polar bear, the bee, the goat, the dolphin, the panda, the llama, and the iron golem |
| `#originofspawns:no_vanilla_jockeys` | The species spawns with no rider in vanilla ways, for example the spider that carries a skeleton. A rider comes only from a gene |

These tags are for the fields of effects, such as the `targets` of
`damage_to`.

| Tag | Contents |
|---|---|
| `#originofspawns:golems` | The iron golem |
| `#originofspawns:all_golems` | The iron golem and the snow golem |
| `#originofspawns:villagers` | The villager and the wandering trader |
| `#originofspawns:ravager_targets` | The player, the villager, the wandering trader, and the iron golem: the targets of a vanilla ravager |
| `#originofspawns:siege_breakable` (block) | Glass blocks and glass panes, the weak blocks that `siege` breaks |
| `#originofspawns:shatterable` (block) | Fences, fence gates, glass blocks, and glass panes |
| `#originofspawns:mimic_scent` | The zombie, the husk, and the drowned |
| `#originofspawns:claw_diggable` (block) | Dirt, sand, gravel, clay, farmland, dirt path, soul sand, and soul soil |
| `#originofspawns:graze` (block) | The grass block, short and tall grass, ferns, and leaves |
| `#originofspawns:tough_stomach` (item) | Rotten flesh, spider eye, raw chicken, and pufferfish |
| `#originofspawns:meat` (item) | Raw and cooked meat and fish, rabbit stew, and rotten flesh |
| `#originofspawns:plant_food` (item) | Fruit, vegetables, berries, bread, cookies, and plant soups |
| `#originofspawns:lava` (damage type) | Lava. The Nether buff of epigenetics uses it |

## Family

A family is a major family of a species.
The genes of a mob give points to families, and the points decide the family
of the mob.

    {
        "species": "minecraft:zombie",
        "tiers": [
            { "buffs": [...], "debuffs": [...] },
            { "buffs": [...], "debuffs": [...] },
            { "buffs": [...], "debuffs": [...] }
        ]
    }

| Field | Type | Description |
|---|---|---|
| `species` | entity type, list, or tag | The mobs that the family is for |
| `tiers` | list of 3 tiers | The effects of tier 1, tier 2, and tier 3. Each tier has `buffs` and `debuffs`, which are lists of effects |
| `professions` | villager profession, list, or tag | Optional. The professions that give 2 points to the family. The default is no profession |
| `color` | text | Optional. The color of the lines of the family on the notebook History chart and in the export, as `#rrggbb`. A color with a contrast under 3 to 1 on the paper becomes darker. On a chart, each family with no color gets the next of 5 inks: `#3b2f22`, `#8c2a1e`, `#2e4a7a`, `#3e6b35`, and `#6a3e78`. After the 5 inks, a family with no color is the gray `#5d5d5d` |

A main family tag gives 2 points, and a sub family tag gives 1 point.

| Result | Rule | Effects |
|---|---|---|
| Neutral | No family has 4 points | None |
| Major | One family has 4 points or more, and no other family has 2 | Tier 2 of the major |
| Pure | One family has 6 points or more, and each other family has less than 4 points | Tier 3 of the family |
| Minor | The major has 4 points or more, and a sub family has 2 or more | Tier 2 of the major, and tier 1 of the sub |
| Hybrid | Two families have the same points, 4 or more | Tier 2 of each |

- A family with 2 genes or fewer for the species has a different pure rule.
  This is true for a species with 2 genes in each family.
  4 points or more make a pure family when each other family has less than
  2 points.
  The result "major" does not occur for it.
- An adult villager gets 2 points for the family that lists its profession
  in `professions`.
  These points count for the major, the minor, and the hybrid results.
  They do not make a pure family.
  A baby gets no profession points.
- A villager finds its family again when its profession changes and when it
  grows up.

The names of the families are in the language files:

| Result | Key |
|---|---|
| Pure or major | `family.<namespace>.<path>`, for example `family.originofspawns.zombie.predator` |
| Minor | The key of the major, then the last part of the sub, for example `family.originofspawns.zombie.predator.stalker` |
| Hybrid | The key of the first family by id, then `and`, then the last part of the second, for example `family.originofspawns.zombie.predator.and.stalker` |
| Neutral | `family.originofspawns.neutral` |

## Perk

A perk is a player adaptation. It takes one of the perk slots 2 to 8.

    {
        "xp_cost": 10,
        "incompatible_with": ["originofspawns:lean_frame"],
        "pressure": "originofspawns:melee",
        "gains": [
            { "type": "damage_taken_when", "when": "always", "multiplier": 0.9 }
        ],
        "costs": [
            { "type": "attribute", "attribute": "minecraft:movement_speed", "amount": -0.1, "operation": "add_multiplied_total" }
        ]
    }

| Field | Type | Default | Description |
|---|---|---|---|
| `xp_cost` | integer, 0 or more | | The XP levels that the player pays to put the perk in a slot. The Lamarck school pays nothing |
| `incompatible_with` | list of perk ids | `[]` | The perks that the player cannot have at the same time. Name the pair in both perks |
| `pressure` | pressure id | none | The daily pressure of a player with the perk |
| `pressure_weight` | number, 0 to 10 | `1` | Multiplies the daily pressure of the perk. A pressure with few counter genes needs a higher weight |
| `gains` | list of effects | `[]` | The effects that help the player |
| `costs` | list of effects | `[]` | The effects that hurt the player |
| `last_tier` | boolean | `false` | A perk of the last tier. It opens when the player completes a species in the notebook, and it is never in a Darwin offer |

In lineage mode, a perk in `incompatible_with` is also the pair of the perk.
A kept perk of an offspring turns into the first perk of this list with a
chance of 10%.

The language files name a perk with `perk.<namespace>.<path>`, and its texts
with `.gain` and `.cost` after the key. The icon is
`assets/<namespace>/textures/gui/player/perk/<path>.png`, 16 by 16 pixels.

## Player family

A player family is an evolution class.
The inherited gene sets the main family, which acts at tier 2. The activity
of the player sets the second family, which acts at tier 1.

    {
        "activity": "fight",
        "pressure": "originofspawns:melee",
        "tiers": [
            { "gains": [...], "costs": [...] },
            { "gains": [...], "costs": [...] }
        ]
    }

| Field | Type | Description |
|---|---|---|
| `activity` | `place`, `fight`, `travel`, `mine`, or `farm` | The activity that gives points to the family |
| `pressure` | pressure id | The daily pressure of a player in the family. The main family counts 3 times, and the second family 1 time |
| `pressure_weight` | number, 0 to 10, optional, default `1` | Multiplies the daily pressure of the family, as a main and as a second family |
| `tiers` | list of 2 tiers | The effects of tier 1 and tier 2. Each tier has `gains` and `costs` |

One point is one block placed, 2 damage dealt, 20 blocks traveled, one block
mined under the surface, or one crop harvested or animal bred. Each point
loses half of its weight after 2 hours of play.

## Inherited gene

An inherited gene takes gene slot 1. The player picks it at the first start,
and it never changes.

    {
        "family": "originofspawns:warriors",
        "use": "fight",
        "melee_only": true,
        "uses": [1000, 8000],
        "tiers": [[...], [...], [...]]
    }

| Field | Type | Default | Description |
|---|---|---|---|
| `family` | player family id | | The main family of the player |
| `use` | activity | | The activity that makes the gene grow |
| `melee_only` | boolean | `false` | Only melee damage counts, for the `fight` activity |
| `uses` | list of 2 numbers | | The use that reaches tier 2 and tier 3 |
| `tiers` | list of 3 lists of effects | | The effects of tier 1, tier 2, and tier 3 |

The language files name it with `inherited_gene.<namespace>.<path>`, and the
text of page 3 of the first start with `.desc` after the key.

## Boss

A boss has a lineage. Each time that a player defeats the boss, its lineage
level goes up by one, to its highest level. The boss spawns with as many
genes as its level, from its own genes. The pools of its feeders set which
genes are the most likely.

    { "entity": "minecraft:wither", "feeders": ["minecraft:wither_skeleton", "minecraft:skeleton"], "category": "nether" }

| Field | Type | Default | Description |
|---|---|---|---|
| `entity` | entity type | none | The boss |
| `feeders` | list of entity types | `[]` | The species whose pools feed the boss |
| `category` | biome category | none | The category of the feeder pools. With no category, the pools of all categories count |
| `max_level` | integer, 0 to 5 | `5` | The highest lineage level |

The strength of a pressure is the sum of the frequencies of the feeder genes
that counter it. Each gene of the boss has the weight 1, plus 4 times the
strength of its pressure as a part of the strongest pressure. So a boss
mostly gets the genes that counter what its feeders fight most.

The mod has these bosses: `wither`, `ender_dragon`, `warden`, and
`elder_guardian`.

A wither or an ender dragon can also get one world gene: the boss gene that
counters the pressure that killed the most mobs of the world in the last 7
days. The world needs 50 weighted deaths first, and the first dragon gets no
gene.

A fight starts when a player hurts a boss. The boss wins the fight when it
lives and no player that hurt it is alive in 128 blocks for 60 seconds, or
when it unloads or despawns. A won fight does not raise the level.

A player takes part in a fight when the player hurt the boss, or is in 64
blocks at its defeat. The notebook then has a Lineage tab for that boss,
with all fights of the boss in the world: Fell or Won.

## Kin

A kin group is a list of species that are near family. A mob that spawns in
a border biome can be a hybrid: it carries one gene of a kin species.

    { "species": ["minecraft:cow", "minecraft:mooshroom"] }

| Field | Type | Default | Description |
|---|---|---|---|
| `species` | list of entity types | none | The species of the group |

- A border is a place with another biome category in 32 blocks.
- A new mob in a border is a hybrid with a chance of 10%.
- The gene comes from the pool of a kin species in the other category.
- When the mob already has 5 genes, the kin gene takes the place of the last
  gene.

The mod has these kin groups: `zombies`, `skeletons`, `spiders`, `hoglins`,
and `cows`.

## World rules

These rules act on all pools of a world. They are not in data packs.

### Speed of evolution

The speed multiplies the selection rate of each gene at each death. It is 0
on Peaceful, 0.5 on Easy, 1 on Normal, and 1.5 on Hard. Peaceful has no
selection. The speed does not change the decay or the gene flow.

### The day

A new in-game day of the evolution starts at each dawn of the overworld
clock. A sleep through the night and the command `/time add 24000` both
start a new day. The dawn steps (the decay, the gene flow and the population
events) run one time for each day. A skip of more days runs the steps one
time for each day, at most 10 days in each server tick. When the clock goes
back, no day starts until the clock passes a new dawn. When the gamerule
`advance_time` is false, the clock stands still, and a day starts each 24000
server ticks. A command that moves the clock still starts its days.

### Gene flow

Each in-game day, after the decay, each gene in a pool moves 2% of the way
to its frequency in each neighbor pool of the same species. A pool that does
not exist yet takes no part.

| Category | Neighbors |
|---|---|
| `temperate` | `hot`, `cold`, `wet` |
| `hot` | `temperate`, `wet`, `nether` |
| `cold` | `temperate`, `wet` |
| `wet` | `temperate`, `hot`, `cold` |
| `nether` | `hot` |
| `end` | None |

### Extinction

- Each kill of a mob by a player counts for its species in the category of
  the biome of the death. Only a species that can carry genes counts. A tame
  mob and a built iron golem do not count.
- A count goes away after 3 in-game days.
- At 225 kills in 3 days, all players get a warning, one time.
- At 300 kills in 3 days, the species goes extinct in the category for 5
  in-game days. Its natural spawns stop there, also the spawns of new
  chunks. Spawners, spawn eggs, commands, raids, structures, and babies
  still make the mob. The kills of an extinct species do not count.
- After 5 days, the species comes back. Its pool becomes a copy of the
  neighbor pool with the most genes over 0. With the same number of genes,
  the pool with the higher sum of frequencies wins. A species in the End, or
  with no neighbor pool, comes back with its own pool.
- All players get a message when the species goes extinct and when it comes
  back. The notebook marks the species on its tab, and the category on its
  genes page.

### Convergent evolution

Each in-game day, after the decay and the gene flow, the mod looks for
matches. A match is two species in the same category, each with a gene at
50% or more that counters the same pressure. For each species, the gene with
the highest frequency stands for the pressure. When a new match starts, all
players get a message, for example "Convergent evolution: the spiders and
the zombies of the hot biomes both resist fire." The text of a pressure is
the translation key `pressure.<namespace>.<path>.text`. A match ends when a
gene falls under 50%. The Convergence page of the notebook shows each match
of now, with only the species that the player discovered: a species with a
known or a seen family, other than the neutral family.

### Pool scope

The server option file `config/originofspawns.properties` has the key
`pool_scope`. The mod writes the file with the default at the first start.

    pool_scope=per_category

| Value | Result |
|---|---|
| `per_category` | Each species has one pool in each biome category. This is the default |
| `global` | Each species has one pool for all categories |

- A wrong value writes a warning in the log and gives `per_category`.
- The change takes effect at the next world load.
- From `per_category` to `global`, the category pools merge into one pool.
  The weight of each category pool is its deaths of the last 3 days plus 1.
  The world keeps a copy of each category pool.
- From `global` to `per_category`, each category pool becomes the mean of
  its saved copy and the global pool. A category with no copy takes a copy of
  the global pool.
- In `global`, no gene flow occurs, the local pools end,
  and no new local pool starts.
- The finch beak pools follow the same scope. The isles of the Galapagos keep
  their own beak pools.
- The Mod Menu options screen shows the option. On a server, only the server
  file changes it.

### Seasons

With Serene Seasons, the season of the overworld adds a pressure to each
death. The selection of this pressure has half the weight of the pressure of
the death.

| Season | Categories | Pressure |
|---|---|---|
| Winter | `cold`, `temperate` | `originofspawns:cold` |
| Summer | `hot`, `temperate` | `originofspawns:heat` |
| Dry season of the tropics | `hot` | `originofspawns:dry` |

- The Nether and the End have no seasons.
- The mod reads the season one time each 1200 ticks.
- The notebook shows the season on the Contents page, and a prediction when
  the season pressure is the main direction.
- Fabric Seasons has no build for this version of the game.

### Gamerules

| Gamerule | Default | Result |
|---|---|---|
| `originofspawns:evolution_speed` | `-1` | The speed of evolution in percent. 100 is the speed on Normal. The default, -1, follows the difficulty. For example, 200 makes evolution two times as fast as on Normal, and 0 stops it |
| `originofspawns:extinction` | `true` | With `false`, no kill counts, no species goes extinct, and an extinct species spawns again |
| `originofspawns:boss_lineage` | `true` | With `false`, a boss spawns with no genes, and a defeat does not raise its level. The world still keeps each fight |
| `originofspawns:boss_world_gene` | `true` | With `false`, a wither or an ender dragon gets no world gene |
| `originofspawns:mass_extinction` | `true` | With `false`, no mass extinction strikes: neither the random one nor the one after a wither |
| `originofspawns:names_in_export` | `false` | With `true`, the export shows the names of the players that are online. With `false`, each name is "a player" |

### World data

| File | Contents |
|---|---|
| `data/originofspawns/gene_pools.dat` | The gene pools, the day of the last decay, the day of the evolution, the clock day of the last dawn, and the ticks since the last day of a stopped clock |
| `data/originofspawns/extinctions.dat` | The kills of players of the last 3 days, the extinct species with the day when they come back, and the warnings that the players got |
| `data/originofspawns/convergences.dat` | The matches of convergent evolution of now |
| `data/originofspawns/pool_history.dat` | One sample of each pool for each of the last 60 in-game days, with the days when the species was extinct |
| `data/originofspawns/split_days.dat` | The first day that a mob of each family spawned in each category |
| `data/originofspawns/player_days.dat` | The day of now for the daily pressure of the players, and what each player did in it |
| `data/originofspawns/lineage.dat` | The lineage level of each boss, each fight of a boss, with its day, its level, its genes, its world gene, its family, and if the boss won, and the bosses in whose defeat each player took part |
| `data/originofspawns/boss_death_log.dat` | The mob deaths of each day by pressure, for the world gene of a boss |
| `data/originofspawns/red_queen.dat` | The Red Queen meter: the counts of each day, the filled perk slots of each player, the meter, its history and the state of each dawn for 30 days, and the state now |
| `data/originofspawns/player_lineages.dat` | Lineage mode of the world, and the lineages of each player with each generation: the days, the inherited gene, the perks, the mutations, the perks that went on, and the cause of death |
| `data/originofspawns/breeding_lines.dat` | The named lines of each breeder, with each bred mob of a line: its parents, its generation, its genes, and its day. It also keeps each bred mob and each parent of a bred mob for 40 days, and longer when the mob is in the tree of a line |
| `data/originofspawns/local_pools.dat` | The local pools: the species, the category, the dimension, the center, the radius, the genes, the deaths of the last 10 days, and the founders and the invasion of each pool |
| `data/originofspawns/population_events.dat` | The bottlenecks with their cooldowns, the radiations, the days of the last mass extinctions, the founder pools of each day, the invasion wins, the deaths and the drift days of the last 3 days, the base genes, and the days of half spawns |
| `data/originofspawns/world_history.dat` | The entries of the World history: the day, the kind, the species, the category, and the text of each event |
| `data/originofspawns/arms_races.dat` | The mob kills of each pair of species of the last 3 days, the races with the lead of each day, and the cooldowns |
| `data/originofspawns/kin_groups.dat` | The next kin group id and the count of members of each group |
| `data/originofspawns/vestigial_genes.dat` | The vestigial genes of each pool, with the day of their end |
| `data/originofspawns/parasite_counts.dat` | The deaths of each pool of the last 3 days, and how many had a parasite |
| `data/originofspawns/beak_pools.dat` | The beak shares of the finches in each category and on each isle of each Galapagos |
| `data/originofspawns/fossil_record.dat` | The fossil record: the entries of each species in each category and on each isle |
| `data/originofspawns/export_history.dat` | One sample of each pool for each day of the last 100 days, and one sample each 7 days before that, for the export |

### Species against species

These rules come from milestone 8. The numbers are first drafts.

- **Mob kills and arms races.** A kill of a mob by a mob of another species
  that no player controls is a mob kill. It counts for the `predator`
  pressure of the prey, and each gene of the killer rises by 0.25 of the
  selection step. A pair of killer and prey species with 20 kills in one
  category in 3 days starts an arms race. In the race, the killer genes rise
  by 3 times the step, and each predator death of the prey counts 2 times.
  The killer step is larger because a killer gene rises only when the killer
  carries it. A race ends at dawn under 5 kills, and its pair waits 5 days.
  The world has 10 races at most. The lead of a race is
  100 x (K - P) / (K + P). It measures who adapts faster. Each side counts
  the relative rise of its genes since the start of the race:
  (now - start) / start. A start under 1% counts as 1%, and a fall counts as
  0. K is the mean relative rise of the 3 killer genes that rose the most. P
  is the mean relative rise of the prey genes that counter `predator`.
- **Kin groups.** The mobs of one natural spawn pack, and a bred baby with
  its parents, are kin. A group has 16 members at most. When a player hurts
  a mob, its kin in 16 blocks with the same major family help it: at most 6,
  the nearest first. A mob that can attack targets the player for 20
  seconds. A passive mob runs. A helper waits 30 seconds before it helps
  again. On Peaceful, the mobs that attack do not help.
- **Display genes.** At dawn, after the decay, each display gene rises by
  0.2 points in each pool of its species, up to 50%. A mob in love picks the
  partner with the highest score: 2 points for each display gene, 1 point
  for each gene in its own major family, and 1 point for the nearest. A
  display gene of one parent goes to the baby with a chance of 65%. A mob
  with a display gene takes 15% more damage from projectiles, and the mob
  info panel shows it from 48 blocks. When a player kills a mob with a
  projectile, each display gene of the mob loses one selection step in its
  pool. Villagers that breed with no player pick mates in the same way.
- **Vestigial genes.** A gene that was at 30% or more in the last 60 days
  and falls under 5% becomes vestigial in its pool for 30 days, or until it
  is back at 15%. Under its own pressure it rises 2 times faster. A new mob
  of the pool shows each vestigial gene as a faded mark with a chance of
  25%. The mark has no effect. The file
  `assets/originofspawns/vestigial_strength.json` gives the strength of each
  faded mark. A gene whose look is only a model shows its model at 60%
  scale.
- **Mimicry.** A mimic gene acts only while its real mob lives in the
  category. Where the real mob is extinct, the gene falls by 1 point at
  each dawn.
- **Parasites.** A parasite is a state of a mob. Each species with a pool
  has one kind. A mob with a parasite has 20% less maximum health and moves
  10% slower. Each 1200 ticks, a parasite jumps to one mob of the same
  species in 4 blocks, with a chance of 3.3%, or 10% when 8 or more mobs of
  the species are in 8 blocks. A group of 12 or more mobs of one species in
  8 blocks with no parasite gets one, with a chance of 5% each 1200 ticks.
  Each counter gene divides the chance by 8, for 2 genes at most, and a mob
  with a counter gene loses its parasite after 24000 ticks. A milk bucket cures a
  mob. A mob that loses a parasite cannot catch any parasite for 24000 ticks. The gamerule `originofspawns:parasites` turns off new parasites. The
  file `assets/originofspawns/parasite_visuals/<kind>.json` gives the specks
  of each kind.

### Population events

These rules come from milestone 7. The numbers are first drafts.

- **Local pools.** A local pool holds the genes of one species in one place:
  a center, a radius from 48 to 256 blocks, and its own gene table. The
  radius is a column, so a cave under it is in the pool. A mob that spawns in
  the radius takes its genes from the local pool, and a death in the radius
  counts there. A species has 8 local pools at most: a new pool ends the pool
  with the fewest deaths in the last 10 days. A pool with no deaths for 20
  days ends. An ended pool moves the pool of its category one step of gene
  flow toward its genes. Each local pool decays as a category pool does.
- **Bottleneck.** 225 player kills in a category in 3 days, or the return of
  a species after an extinction, start a bottleneck of 5 days. In a local
  pool, 60 player kills in 3 days start it. The 3 most common genes keep
  their frequency, and each other gene falls to half, one time. Selection is
  two times stronger, and mutation stops. The kills count again from the
  start, and 150 kills make the species extinct (40 kills end a local pool).
  The bottleneck message replaces the extinction warning. A new bottleneck
  in the same pool waits 10 days after the end, except after a return.
- **Founder effect.** 3 mobs of one species that took genes from a pool
  found a local pool when they arrive together: through a dimension change
  in 1 minute, or after a player moved each of them 256 blocks or more on a
  lead, in a boat, or in a minecart. They must be in 16 blocks of each other.
  The travel check comes when the mob leaves the lead or the vehicle, and 60
  seconds later. Each gene starts at the share of the founders that carry it.
  No pool starts in 128 blocks of the edge of another local pool of the
  species, and a species gets one founder pool each day (2 in a radiation).
- **Invasion.** A founder pool in another category than the home of most of
  its founders is an invasion. At dawn, it and the category pool score the
  sum of the frequencies of their genes that counter the 3 main pressures of
  the deaths in the radius in the last 3 days. A higher score grows the
  radius by 16 blocks, and a lower score shrinks it by 16. At 0 the invasion
  fails. At 256 blocks for 10 days it wins: the category pool becomes the
  mean of the two pools, once in 30 days for a species in a category.
- **Drift.** At dawn, a category pool with fewer than 15 deaths in the last 3
  days moves each gene by up to 1 point, and each local pool by up to 2
  points (two times as far in a bottleneck). A gene at 0 rises only on 1 day
  in 10. The random source comes from the world seed, the pool, and the day.
  A gene that drift takes past 25% gets a line in the World history.
- **Mass extinction.** From day 30, a chance of 1 in 300 at each dawn, with
  100 days between two, strikes the hot, cold, wet, or temperate biomes. A
  player that kills a wither in the Overworld strikes its category with a
  chance of 25%, with 20 days between two. Each pool of the category goes
  back to its base genes (the pools of the first day of the world), the
  local pools there end, and the natural spawns stop at half the rate for 1
  day. A radiation of 15 days follows: selection is three times stronger, and
  mutation four times. These are the caps: the total multipliers are 3 for
  selection and 4 for mutation at most.
- The advancement Endless Forms comes when the player watches a mob with a
  pure family in a radiating category for 1 second.

### Pedigree

- Each bred mob keeps its pedigree: its two parents and its generation. A
  mob from the wild has the generation 0. A baby has the generation of its
  older parent, plus one.
- A player can start a line with a name tag. The mob must be of generation 2
  or more, and must have no line. The name of the tag is the name of the
  line, and the player is its breeder.
- A baby takes the line of a parent with a line.
- The Pedigree tab of the notebook shows the tree of the named mob of each
  line: the mob, its 2 parents, and its 4 grandparents.

### Advancements

The tab "On the Origin of Spawns" has 16 advancements in
`data/originofspawns/advancement/`. The trigger `originofspawns:record` fires
when a player gets a record. A data pack can use it in its own advancements:

    "criteria": {
        "record": { "trigger": "originofspawns:record", "conditions": { "record": "natural_selection" } }
    }

The records are `variation_under_nature`, `struggle_for_existence`,
`natural_selection`, `laws_of_variation`, `difficulties_on_theory`,
`instinct`, `hybridism`, `geological_succession`,
`geographical_distribution`, `mutual_affinities`, `extinction`,
`recapitulation_and_conclusion`, `variation_in_a_natural_state` (the finches
of all 6 beaks), `galapagos_archipelago` (the player stands on an isle of a
Galapagos), `on_the_voyage` (the player enters the Beagle), and
`imperfection_of_the_geological_record` (a full set of fossils in a museum).

### Notebook texts

- The family page of the notebook shows each effect of a tier as one line.
  The key `gene_effect.<type>` in the language files gives the line. Its
  arguments are the fields of the effect, in the order of the record. With
  no key, the line is the type and its main value. An effect that changes
  nothing has no line.
- The notebook puts each species in a group of the Contents chapter. A data
  pack species goes in the group "Other".
- The face of a species is `assets/originofspawns/textures/gui/notebook/face/<path>.png`,
  with the path of the entity type, and its silhouette is
  `face/unknown/<path>.png`. Both are 16 by 16 pixels. A resource pack can
  add them.

## The voyage

These parts come from milestone 9.

### The finch

The finch `originofspawns:finch` is a small passive bird. Its beak is its one
gene. The beak is not in the gene registry: each finch has one beak, and the
beak pools give the beaks.

| Tag | Use |
|---|---|
| `originofspawns:spawns_finch` (biome) | The biomes where flocks of 3 to 6 finches spawn, with the weight 10 |
| `originofspawns:finch_spawnable_on` (block) | The blocks that a flock spawns on, at light 9 or more |
| `originofspawns:finch_seeds` (item) | The seeds that breed, feed, and tempt a finch |
| `originofspawns:finch_fits/<beak>` (biome) | The biomes that each beak fits. The beaks are `ground_beak`, `large_ground_beak`, `cactus_beak`, `warbler_beak`, `tree_beak`, and `vampire_beak` |

- A finch in a biome that its beak does not fit is hungry. A seed from a
  player feeds it for 5 minutes in each biome.
- A hungry finch needs one more seed to breed, and it takes 1.5 times the
  damage of the cold. At each dawn, a wild hungry finch dies of hunger with a
  chance of 10%.
- A death of a hungry wild finch by hunger or by the cold raises the beaks
  that fit the place by 0.1% of their distance to 100%, divided by the number
  of these beaks. The other shares fall in proportion. The speed of
  evolution scales the step.
- Each day, each category pool moves 1% of the way to its start shares, and
  gene flow moves it 2% of the way to each neighbor category. The Vampire
  Beak is 0% in each category.
- A baby takes the beak of one parent. With a chance of 5%, it takes a beak
  from the pool of its place.

### The Galapagos

| File | Contents |
|---|---|
| `worldgen/structure/galapagos.json` | The structure of the type `originofspawns:galapagos`, with the spawn overrides of each isle: finches and turtles |
| `worldgen/structure_set/galapagos.json` | A random spread of 250 chunks, with a separation of 200 chunks, 5 chunks or more from an ocean monument |
| `tags/worldgen/biome/has_structure/galapagos.json` | The deep ocean and the deep lukewarm ocean |
| `loot_table/chests/galapagos_camp.json` | The chest of field notes of the camp |
| `loot_table/chests/galapagos_supplies.json` | The barrel of supplies of the camp |
| `structure/galapagos/camp.nbt` and `structure/galapagos/features/` | The camp, the trees, the bush, the outcrops, and the crater |

- The center of a Galapagos is 1,000 blocks or more from the origin of the
  world. The world spawn is near the origin.
- Each group has a main island, a rock isle, and 1 to 3 more isles. Each isle
  is one piece of the structure. 12 blocks or more of water are between the
  edges of two isles, and the group fits in 160 x 160 blocks.
- Each isle has its own local pool for each species that spawns or dies on
  it. The pool reaches 8 blocks past the edge of the isle. It starts from the
  category pool with 3 random genes raised to 40%. It evolves 3 times
  faster: each death counts 3 times, and its decay and its drift are 3 times
  as strong. It does not end, and it does not count against the 8 local
  pools of a species. In `local_pools.dat`, its state has the id of its isle
  in the field `isle`.
- The finches of an isle use the beak pool of the isle, with the start
  shares of its kind of isle. The isles do not flow into the other pools.
- When the world makes an isle, the isle gets 1 or 2 flocks of finches.

### The Beagle

| File | Contents |
|---|---|
| `worldgen/structure/beagle.json` | The structure of the type `originofspawns:beagle` |
| `worldgen/structure_set/beagle.json` | A random spread of 125 chunks, with a separation of 90 chunks |
| `tags/worldgen/biome/has_structure/beagle.json` | The oceans that are not deep |
| `loot_table/chests/beagle_captain.json` | The notebook of C. Darwin, a spyglass, paper, the Beagle compass, and 1 or 2 more items |
| `loot_table/chests/beagle_map.json` | The table `minecraft:chests/shipwreck_map`, and field notes with a chance of 15% |
| `loot_table/chests/beagle_supply.json` | The table `minecraft:chests/shipwreck_supply`, and rare field notes with a chance of 5% |
| `structure/beagle/wreck.nbt` | The wreck on its side |

- The start is in water of 4 to 9 blocks, with a beach in 24 blocks. The
  structure tries 8 places in the chunk.
- The wreck rests on the highest sea floor under its hull, and its bottom
  row is at most 7 blocks under the sea level. The deck looks to the beach.
  The wreck keeps its air, and its water under the sea level. It loses no
  blocks at random.
- The loot function `originofspawns:beagle_compass` makes a compass point to
  the center of the nearest Galapagos in `search_blocks` blocks (default
  6400). With no Galapagos there, the compass stays a normal compass.

## The fossil record

These parts come from milestone 10.

### The record and the fossil item

- The world keeps up to 40 entries for each species and place. A place is a
  category or an isle of a Galapagos. At dawn, a place with no entry gets
  one, and each 5th day adds a Common entry. An extinction adds a Last entry,
  and a mass extinction adds a Boundary entry before the pools reset.
- An entry keeps the day, the kind, the 5 most common genes at 10% or more,
  and the family. A finch entry keeps the most common beak.
- The item `originofspawns:fossil` keeps its entry in the component
  `originofspawns:fossil`. A fossil is lost when no gene of its major family
  is at 5% or more in the pool of its place, or the species is extinct there.
  A finch fossil is lost when its beak is under 5%.

### Where fossils come from

- The loot function `originofspawns:fossil_from_record` turns the item into a
  fossil of the record of its place. With an empty record, the item stays.
  Old entries are more common deep down. Last and Boundary entries have 2
  times the weight.
- 1 roll in 8 of the 5 vanilla archaeology tables gives a fossil.
- The feature `originofspawns:fossil_bed` puts suspicious sand or gravel with
  the table `originofspawns:archaeology/fossil_bed` in the biome tags
  `originofspawns:has_fossil_bed/desert`, `beach`, and `river`. Each isle of
  a Galapagos has 1 to 3 blocks under its beach.

### Blocks

| Block | Use |
|---|---|
| `originofspawns:specimen_jar` | Catches a mob of 1 block or less, not a boss. A water mob needs water in the jar. Component `originofspawns:specimen` |
| `originofspawns:display_case` | Holds a fossil or a jar with a mob, and shows it. A comparator gives 15 (lost fossil), 10 (fossil), 5 (specimen), or 0 |
| `originofspawns:sequencer` | Reads the genes of a fossil, a jar, or a drop with the component `originofspawns:drop_genes` in 600 ticks for 1 redstone dust |
| `originofspawns:lab` | Revive: a fossil and 8 emeralds give a revived spawn egg in 6000 ticks. Restore: a lost fossil, a nether star, and 8 emeralds raise its genes to 20% in its pool |

- A mob with genes puts its genes on one of its drops with a chance of 25%.
- The game rule `originofspawns:lab_revival` turns Restore off.

### The museum and the curator

- The museum `originofspawns:village/<type>/houses/<type>_museum` joins the
  house pools. It fits in plains, savanna, and taiga villages, about 1 in 8.
  It does not fit in the streets of desert and snowy villages.
- A Naturalist with a desk takes an empty display case in 48 blocks as its
  second job site. It trades with the sets `originofspawns:curator/level_1`
  to `level_3`. A trade cost with the component
  `originofspawns:fossil_grade` (`rare` or `lost`) takes only fossils of that
  grade.
- Fossils of one species and one place with 3 major families in the cases in
  16 blocks of the curator case make a full set. A full set gives the record,
  a line in the world history, and a master trade of rare field notes with
  the component `originofspawns:notes_species`.
- The chest of the museum has the table `originofspawns:chests/museum_storage`.

## Royal Society

The Royal Society uses the vanilla data formats.
A data pack can replace each of these files.

### Naturalist trades

The Naturalist has one trade set for each level, from 1 (Novice) to 5
(Master):

    data/originofspawns/trade_set/naturalist/level_<N>.json

Each trade set offers all the trades of its tag, so `amount` is the count of
trades in the tag.
The tag is at:

    data/originofspawns/tags/villager_trade/naturalist/level_<N>.json

Each trade is a vanilla villager trade, with `wants`, `gives`, `max_uses`,
`xp`, and `reputation_discount`:

    data/originofspawns/villager_trade/naturalist/<N>/<name>.json

| Level | Buys, for 1 emerald | Sells |
|---|---|---|
| 1 | 32 rotten flesh, or 16 bones | Beagle Notebook for 3 emeralds |
| 2 | 12 spider eyes, or 12 string | spyglass for 5 |
| 3 | 8 gunpowder, or 8 ender pearls | field notes for 8 |
| 4 | 4 blaze rods, or 4 phantom membranes | Royal Society desk for 12 |
| 5 | 2 shulker shells | rare field notes for 20 |

The job site of the Naturalist is the point of interest
`originofspawns:royal_society_desk`.
It is in the vanilla tag `point_of_interest_type/acquirable_job_site`.

### The desk

- The recipe is `data/originofspawns/recipe/royal_society_desk.json`.
- The block drops itself with
  `data/originofspawns/loot_table/blocks/royal_society_desk.json`.
- The cost of a share is in the code: 1 level for each 20 new pages, rounded
  up, and 30 levels at most.

### The study

- The five studies are the structure files
  `data/originofspawns/structure/village/<type>/houses/<type>_study.nbt`.
  The types are `plains`, `desert`, `savanna`, `snowy`, and `taiga`.
- When the server starts, the mod adds each study to the pool
  `minecraft:village/<type>/houses`.
  The pool files do not change, so a data pack that replaces a pool still
  gets the study.
  The log shows the weight of the study in each pool.
- The weight comes from a chance for each type, so that about one village in
  three has a study.
- The chest of the study uses the loot table
  `data/originofspawns/loot_table/chests/village/study.json`: paper, a book,
  and a spyglass.

### Notebook items

A Beagle Notebook item keeps two data components:

| Component | Value |
|---|---|
| `originofspawns:notebook_owner` | `id` (the UUID of the owner) and `name` |
| `originofspawns:notebook_pages` | `families`, `genes`, and `observed`: the copy of the pages of the owner |
| `originofspawns:voyage_author` | The name of the author of a notebook from the voyage, for example `C. Darwin`. The notebook shows the 3 pages of its author, then the pages of the reader. It gets no owner |

## Export

The export writes a web page and a poster of the world. The button "Export
the world" on the Contents page of the notebook and the command
`/originofspawns export` start it.

- An operator with permission level 2 can export. In a single player world,
  the owner can also export.
- A server can export one time each 60 seconds.
- The files go to `originofspawns-export/<world>/` in the game folder.

| File | Contents |
|---|---|
| `index.html`, `style.css`, `export.js` | The page. It opens in a browser with no server |
| `data.js` | The data of the world: the species, the pools and their history, the families, the races, and the bosses |
| `poster.png` | A poster of 1920 by 1080 pixels with the species that changed most |
| `faces/` | The face of each species |

- The data has no seed of the world.
- The gamerule `originofspawns:names_in_export` controls the player names.
- The change score of a species is 50 times the sum of the changes of its
  gene frequencies.
- Each gene line has the color of its family. A second line of the same
  family has a darker color.
- The export also keeps the beak pools of the finch: each category pool, and
  the pool of each Galapagos isle. The data names an isle by its number and
  its kind, not by its position.
- With the gamerule `originofspawns:names_in_export` off, the export changes
  the name of each player that the world knows to "a player": the players
  online, and each player with a player file in the world.

## Debug commands

The commands need permission level 2.

| Command | Result |
|---|---|
| `/originofspawns pool get <species> <category>` | Shows the gene frequencies of a pool |
| `/originofspawns pool set <species> <category> <gene> <frequency>` | Sets one gene frequency, from 0 to 1 |

The categories are `hot`, `cold`, `wet`, `temperate`, `nether`, and `end`.
The world saves the pools in `data/originofspawns/gene_pools.dat`.
