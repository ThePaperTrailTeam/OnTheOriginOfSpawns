"""Make preview images of the gene visuals of the zombie or the husk.

Usage: python3 tools/preview_genes.py [zombie | husk | drowned | skeleton]

The script reads the vanilla texture of the species from the Minecraft jar in
the Gradle cache of Loom. The default species is the zombie. It reads the visual of each gene from
assets/originofspawns/gene_visuals/, applies the layers with the region map,
and adds the cubes of the gene model from assets/originofspawns/gene_models/.
It writes PNG files on a white background to previews/, which Git ignores.
The folder is not in build/, so that "gradlew clean" does not delete it:
- previews/genes/<species>_<gene>.png: the front and the back of one gene.
- previews/families/<family>.png: a plain zombie, each gene of the
  family, and one zombie with all the genes of the family. The front views
  are on top, and the back views are under them.
Each preview uses the vanilla texture. Do not commit a preview.
This script needs Pillow.

The effects here copy TextureBaker in the mod, so that the previews show the
same pixels as the game. If TextureBaker changes, change this script too.
tools/render3d.py draws the views.
"""
import glob
import io
import json
import math
import os
import sys
import zipfile

from PIL import Image, ImageDraw, ImageFont

import render3d

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RESOURCES = os.path.join(ROOT, "src/main/resources")
ASSETS = os.path.join(RESOURCES, "assets")
VISUAL_DIR = os.path.join(ASSETS, "originofspawns/gene_visuals")
MODEL_DIR = os.path.join(ASSETS, "originofspawns/gene_models")
GENE_OUT = os.path.join(ROOT, "previews/genes")
FAMILY_OUT = os.path.join(ROOT, "previews/families")
ZOMBIE_PATH = "assets/minecraft/textures/entity/zombie/zombie.png"
BABY_PATH = "assets/minecraft/textures/entity/zombie/zombie_baby.png"
HUSK_PATH = "assets/minecraft/textures/entity/zombie/husk.png"
HUSK_BABY_PATH = "assets/minecraft/textures/entity/zombie/husk_baby.png"
DROWNED_PATH = "assets/minecraft/textures/entity/zombie/drowned.png"
DROWNED_BABY_PATH = "assets/minecraft/textures/entity/zombie/drowned_baby.png"
DROWNED_OUTER_PATH = "assets/minecraft/textures/entity/zombie/drowned_outer_layer.png"
DROWNED_OUTER_BABY_PATH = "assets/minecraft/textures/entity/zombie/drowned_outer_layer_baby.png"
SKELETON_PATH = "assets/minecraft/textures/entity/skeleton/skeleton.png"
STRAY_PATH = "assets/minecraft/textures/entity/skeleton/stray.png"
STRAY_OUTER_PATH = "assets/minecraft/textures/entity/skeleton/stray_overlay.png"
BOGGED_PATH = "assets/minecraft/textures/entity/skeleton/bogged.png"
WITHER_SKELETON_PATH = "assets/minecraft/textures/entity/skeleton/wither_skeleton.png"
PARCHED_PATH = "assets/minecraft/textures/entity/skeleton/parched.png"
CREEPER_PATH = "assets/minecraft/textures/entity/creeper/creeper.png"
SPIDER_PATH = "assets/minecraft/textures/entity/spider/spider.png"
SPIDER_EYES_PATH = "assets/minecraft/textures/entity/spider/spider_eyes.png"
CAVE_SPIDER_PATH = "assets/minecraft/textures/entity/spider/cave_spider.png"
PILLAGER_PATH = "assets/minecraft/textures/entity/illager/pillager.png"
VINDICATOR_PATH = "assets/minecraft/textures/entity/illager/vindicator.png"
EVOKER_PATH = "assets/minecraft/textures/entity/illager/evoker.png"
WITCH_PATH = "assets/minecraft/textures/entity/witch/witch.png"
ENDERMAN_PATH = "assets/minecraft/textures/entity/enderman/enderman.png"
ENDERMAN_EYES_PATH = "assets/minecraft/textures/entity/enderman/enderman_eyes.png"
ENDERMITE_PATH = "assets/minecraft/textures/entity/endermite/endermite.png"
SLIME_PATH = "assets/minecraft/textures/entity/slime/slime.png"
MAGMA_CUBE_PATH = "assets/minecraft/textures/entity/slime/magmacube.png"
ZOMBIFIED_PIGLIN_PATH = "assets/minecraft/textures/entity/piglin/zombified_piglin.png"
PIGLIN_PATH = "assets/minecraft/textures/entity/piglin/piglin.png"
PIGLIN_BRUTE_PATH = "assets/minecraft/textures/entity/piglin/piglin_brute.png"
HOGLIN_PATH = "assets/minecraft/textures/entity/hoglin/hoglin.png"
ZOGLIN_PATH = "assets/minecraft/textures/entity/hoglin/zoglin.png"
PHANTOM_PATH = "assets/minecraft/textures/entity/phantom/phantom.png"
PHANTOM_EYES_PATH = "assets/minecraft/textures/entity/phantom/phantom_eyes.png"
GHAST_PATH = "assets/minecraft/textures/entity/ghast/ghast.png"
GHAST_SHOOTING_PATH = "assets/minecraft/textures/entity/ghast/ghast_shooting.png"
BLAZE_PATH = "assets/minecraft/textures/entity/blaze/blaze.png"
BREEZE_PATH = "assets/minecraft/textures/entity/breeze/breeze.png"
BREEZE_WIND_PATH = "assets/minecraft/textures/entity/breeze/breeze_wind.png"
BREEZE_EYES_PATH = "assets/minecraft/textures/entity/breeze/breeze_eyes.png"
GUARDIAN_PATH = "assets/minecraft/textures/entity/guardian/guardian.png"
CAMEL_HUSK_PATH = "assets/minecraft/textures/entity/camel/camel_husk.png"
ZOMBIE_HORSE_PATH = "assets/minecraft/textures/entity/horse/horse_zombie.png"
SKELETON_HORSE_PATH = "assets/minecraft/textures/entity/horse/horse_skeleton.png"
ZOMBIE_NAUTILUS_PATH = "assets/minecraft/textures/entity/nautilus/zombie_nautilus.png"
ZOMBIE_NAUTILUS_WARM_PATH = "assets/minecraft/textures/entity/nautilus/zombie_nautilus_coral.png"
SILVERFISH_PATH = "assets/minecraft/textures/entity/silverfish/silverfish.png"
SHULKER_PATH = "assets/minecraft/textures/entity/shulker/shulker.png"
# The shulker has 17 colors with one layout. The previews show the default
# (purple) shulker and three more colors: white, black, and yellow.
SHULKER_COLOR_PATH = "assets/minecraft/textures/entity/shulker/shulker_{}.png"
SHULKER_COLORS = ("white", "black", "yellow")
RAVAGER_PATH = "assets/minecraft/textures/entity/illager/ravager.png"
CREAKING_PATH = "assets/minecraft/textures/entity/creaking/creaking.png"
CREAKING_EYES_PATH = "assets/minecraft/textures/entity/creaking/creaking_eyes.png"
# The wolf has 9 variants with one layout, and each variant has a wild, a
# tame, and an angry texture. The families show the pale wolf. The close-ups
# show the pale wolf wild, tame with a red collar, and angry, and the other 8
# variants wild.
WOLF_PATH = "assets/minecraft/textures/entity/wolf/wolf.png"
WOLF_VARIANT_PATH = "assets/minecraft/textures/entity/wolf/wolf_{}.png"
WOLF_VARIANTS = ("ashen", "black", "chestnut", "rusty", "snowy", "spotted", "striped", "woods")
WOLF_COLLAR_PATH = "assets/minecraft/textures/entity/wolf/wolf_collar.png"
# The red dye: DyeColor.RED, texture diffuse color.
WOLF_COLLAR_RED = (0xB0, 0x2E, 0x26)
POLAR_BEAR_PATH = "assets/minecraft/textures/entity/bear/polarbear.png"
# The bee has a plain, an angry, a nectar, and an angry nectar texture, with
# one layout. The families show the plain bee. The close-ups show all four.
BEE_PATH = "assets/minecraft/textures/entity/bee/bee.png"
GOAT_PATH = "assets/minecraft/textures/entity/goat/goat.png"
DOLPHIN_PATH = "assets/minecraft/textures/entity/dolphin/dolphin.png"
# The panda has a texture for each personality, with one layout. The
# families show the normal panda. The close-ups show all seven.
PANDA_PATH = "assets/minecraft/textures/entity/panda/panda.png"
PANDA_TEXTURES = {"panda": "panda", **{"panda_" + p: "panda_" + p for p in (
    "aggressive", "brown", "lazy", "playful", "weak", "worried")}}
# The llama has 4 colors, with one layout. The families show the creamy
# llama. "llama_carpet" is a tame creamy llama with a red carpet, which
# LlamaDecorLayer draws over the marks.
LLAMA_TEXTURES = {"llama": "llama_creamy", "llama_white": "llama_white", "llama_brown": "llama_brown",
                  "llama_gray": "llama_gray", "llama_carpet": "llama_creamy"}
LLAMA_CARPET_PATH = "assets/minecraft/textures/entity/equipment/llama_body/red.png"
# The iron golem. "iron_golem_cracked" is a golem with low health, with the
# high cracks of IronGolemCrackinessLayer over the marks.
IRON_GOLEM_PATH = "assets/minecraft/textures/entity/iron_golem/iron_golem.png"
IRON_GOLEM_CRACKS_PATH = "assets/minecraft/textures/entity/iron_golem/iron_golem_crackiness_high.png"
BEE_TEXTURES = {"bee": "bee", "bee_angry": "bee_angry", "bee_nectar": "bee_nectar",
                "bee_angry_nectar": "bee_angry_nectar"}
BOGGED_OUTER_PATH = "assets/minecraft/textures/entity/skeleton/bogged_overlay.png"
DEFAULT_REGION_MAP = "originofspawns:textures/region/humanoid.png"

REGIONS = {"face": 1, "scalp": 2, "torso": 3, "arms": 4, "hands": 5, "legs": 6, "ribs": 9, "spine": 10,
           "pelvis": 11, "joints": 12, "eye_sockets": 13,
           "lower_legs": 7, "feet": 8}
MATERIALS = {"skin": 1, "cloth": 2, "eyes": 3, "bone": 4}

# The families of the zombie, from design/species/zombie.md.
FAMILIES = {
    "predators": ["bonerunner", "lunger", "frenzy", "bloodscent", "rabid", "death_throes"],
    "stalkers": ["cinder", "hush", "shade", "burrower", "lurker", "nightborn", "fuse_hiss"],
    "tanks": ["ironhide", "thickskull", "bloat", "stoneblood", "blastproof", "mender", "frostbitten"],
    "hordes": ["packcaller", "brood", "rally", "runt", "grave_call", "siege"],
    "blights": ["rotgut", "contagion", "sporebearer", "leech", "miasma", "plague_carrier"],
}

# More zombies for a family sheet: a label, the genes, True to add all the
# genes of the family, and the light (1 is day). A night column has a dark
# background. "opacity" draws the zombie translucent, as Shade at night.
EXTRA = {
    "predators": [("Cinder + all 6", ["cinder"], True, {}),
                  ("Ironhide + D. Throes", ["ironhide", "death_throes"], False, {}),
                  ("Ironhide + all 6", ["ironhide"], True, {})],
    "stalkers": [("All 6 at night", [], True, {"light": 0.18}),
                 ("Shade at 10%", ["shade"], False, {"opacity": 0.1}),
                 ("Burrower + Bonerunner", ["burrower", "bonerunner"], False, {}),
                 ("Lurker + Nightborn", ["lurker", "nightborn"], False, {}),
                 ("Ironhide + all 6", ["ironhide"], True, {})],
    "tanks": [("Stoneblood + Bonerunner", ["stoneblood", "bonerunner"], False, {}),
              ("Thickskull + Lurker", ["thickskull", "lurker"], False, {}),
              ("Tanks + Burrower", ["burrower"], True, {}),
              ("Bloat + others", ["bloat", "ironhide", "frenzy", "bloodscent", "death_throes",
                                  "thickskull"], False, {}),
              ("Thickskull + face", ["thickskull", "rabid", "nightborn"], False, {})],
    "blights": [("Blights + Lurker", ["lurker", "thickskull"], True, {}),
                ("Blights + Nightborn", ["nightborn", "cinder", "siege"], True, {}),
                ("Blights + Ironhide", ["ironhide", "rabid", "hush"], True, {}),
                ("Blights baby", [], True, {"baby": True})],
    "hordes": [("Runt baby", ["runt"], False, {"baby": True}),
               ("Plain baby", [], False, {"baby": True}),
               ("Hordes + Lurker", ["lurker", "thickskull"], True, {}),
               ("Hordes + Cinder", ["cinder", "bloat"], True, {}),
               ("Hordes + Hush", ["hush", "rabid"], True, {})],
}
# The families of the husk, from design/species/husk.md.
HUSK_FAMILIES = {
    "scorchers": ["sunbaked", "heatshimmer", "kilnskin", "sunstroke", "mirage", "solar_flare"],
    "dunecrawlers": ["sandswimmer", "dune_runner", "sinkhole", "scuttler", "sandblast", "duststorm"],
    "mummies": ["wrapped", "cursetouch", "undying", "embalmed", "tomb_guard", "grave_dust"],
    "caravans": ["packmule", "linked", "signal_fire", "sandling", "nomad", "waterskin"],
    "parchers": ["dehydrator", "thirstbite", "desiccate", "salt_crust", "mirage_water", "dust_lung"],
}

HUSK_EXTRA = {
    "scorchers": [("Sunbaked + Kilnskin", ["sunbaked", "kilnskin"], False, {}),
                  ("Sunstroke + Mirage", ["sunstroke", "mirage"], False, {}),
                  ("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 baby", [], True, {"baby": True})],
    "dunecrawlers": [("All 6 + Heatshimmer", ["heatshimmer"], True, {}),
                     ("All 6 + Sunbaked, Sunstroke", ["sunbaked", "sunstroke"], True, {}),
                     ("All 6 + Kilnskin", ["kilnskin"], True, {}),
                     ("All 6 baby", [], True, {"baby": True})],
    "mummies": [("Wrapped + Embalmed", ["wrapped", "embalmed"], False, {}),
                ("Kilnskin + Embalmed", ["kilnskin", "embalmed"], False, {}),
                ("All 6 + Sunbaked", ["sunbaked"], True, {}),
                ("All 6 + Solar Flare", ["solar_flare", "kilnskin"], True, {}),
                ("All 6 + Duststorm", ["duststorm", "scuttler"], True, {}),
                ("All 6 baby", [], True, {"baby": True})],
    "caravans": [("Sandling baby", ["sandling"], False, {"baby": True}),
                 ("All 6 baby", [], True, {"baby": True}),
                 ("All 6 + Tomb Guard", ["tomb_guard", "wrapped"], True, {}),
                 ("All 6 + Solar Flare", ["solar_flare", "sinkhole"], True, {}),
                 ("All 6 at night", [], True, {"light": 0.18})],
    "parchers": [("Dehydrator + Sandblast", ["dehydrator", "sandblast", "thirstbite"], False, {}),
                 ("Mirage Water + Dune Runner", ["mirage_water", "dune_runner"], False, {}),
                 ("All 6 + Wrapped", ["wrapped", "embalmed"], True, {}),
                 ("All 6 + Solar Flare", ["solar_flare", "packmule", "nomad"], True, {}),
                 ("All 6 baby", [], True, {"baby": True})],
}
# The families of the drowned, from design/species/drowned.md.
DROWNED_FAMILIES = {
    "riptides": ["undertow", "torrent", "surge", "capsizer", "breacher", "gills", "wet_skin"],
    "harpooners": ["tridentborn", "barbed", "volley", "scavenger", "spearfisher", "stormcaller"],
    "abyssals": ["lure", "pressure_hide", "blind_hunter", "ink", "deepcold", "glowspot"],
    "barnacled": ["barnacle_crust", "coral_growth", "shellback", "anchor", "pearlheart", "kelpwrapped"],
    "sirens": ["siren_song", "drag_under", "fry", "shoal", "chorus", "wreckcaller"],
}

DROWNED_EXTRA = {
    "riptides": [("All 6 + Cinder", ["cinder"], True, {}),
                 ("All 6 + Ironhide", ["ironhide"], True, {}),
                 ("All 6 baby", [], True, {"baby": True})],
    "harpooners": [("All 6 + Surge", ["surge", "capsizer"], True, {}),
                   ("All 6 + Breacher", ["breacher", "undertow"], True, {}),
                   ("All 6 baby", [], True, {"baby": True})],
    "abyssals": [("All 6 at night", [], True, {"light": 0.18}),
                 ("Deepcold + Stormcaller", ["deepcold", "stormcaller"], False, {}),
                 ("All 6 + Spearfisher", ["spearfisher", "gills"], True, {}),
                 ("All 6 baby", [], True, {"baby": True})],
    "barnacled": [("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 + Breacher", ["breacher", "scavenger"], True, {}),
                  ("All 6 + Spearfisher", ["spearfisher", "barbed"], True, {}),
                  ("All 6 baby", [], True, {"baby": True})],
    "sirens": [("Fry baby", ["fry"], False, {"baby": True}),
               ("All 6 baby", [], True, {"baby": True}),
               ("Siren Song + Ink", ["siren_song", "ink", "blind_hunter"], False, {}),
               ("All 6 + Barnacled", ["anchor", "scavenger", "undertow"], True, {})],
}
# The families of the skeleton, from design/species/skeleton.md.
SKELETON_FAMILIES = {
    "marksmen": ["eagle_eye", "deadeye", "longdraw", "quickdraw", "shieldbreaker", "high_ground", "houndshot"],
    "rattlers": ["skitter", "backpedal", "bonedash", "hollow_bones", "lightfoot", "fleetbone", "rime_bones"],
    "ossified": ["thickbone", "calcified", "marrowmend", "reassemble", "bonewall", "holy_ward", "bleached_bone"],
    "legions": ["barrage", "bugler", "phalanx", "muster", "warcry", "spider_rider"],
    "hexers": ["venomtip", "frostnock", "witherhex", "blindshot", "soulfire", "hexmark"],
}

SKELETON_EXTRA = {
    "marksmen": [("All 6 at night", [], True, {"light": 0.18})],
    "rattlers": [("All 6 + Marksmen", ["eagle_eye", "longdraw", "high_ground", "quickdraw"], True, {})],
    "ossified": [("Thickbone + marks", ["thickbone", "skitter", "hollow_bones", "quickdraw"], False, {}),
                 ("All 6 + Rattlers", ["backpedal", "fleetbone", "lightfoot"], True, {})],
    "legions": [("All 6 + Ossified", ["thickbone", "bonewall", "reassemble"], True, {}),
                ("All 6 + Marksmen", ["longdraw", "quickdraw", "high_ground"], True, {})],
    "hexers": [("All 6 at night", [], True, {"light": 0.18}),
               ("All 6 + others", ["calcified", "eagle_eye", "lightfoot"], True, {})],
}
# The families of the stray, from design/species/stray.md.
STRAY_FAMILIES = {
    "glaciers": ["iceplate", "permafrost", "shatterhide", "rimeshell", "glacial_wall", "icebound", "rime_veil"],
    "blizzards": ["squall", "snowdrift", "hailshot", "gale", "frostwind", "stormborn"],
    "drifters": ["snowshoe", "iceskate", "pathfinder", "avalanche", "snowburrow", "driftline"],
    "frostbiters": ["frostbite", "icicle", "numbing_shot", "coldsnap", "rimefall", "brittle_shot", "cold_rattle"],
    "wailers": ["pale", "wail", "frozen_gaze", "hollow_cry", "mourner", "ghostshot"],
}

STRAY_EXTRA = {
    "glaciers": [("All 6 + Frostbiters", ["frostbite", "icicle", "coldsnap"], True, {})],
    "blizzards": [("All 6 but Gale", ["squall", "snowdrift", "hailshot", "frostwind", "stormborn"], False, {}),
                  ("All 6 + Glaciers", ["iceplate", "shatterhide"], True, {})],
    "drifters": [("All 6 + Blizzards", ["hailshot", "frostwind"], True, {})],
    "frostbiters": [("All 6 + Glaciers", ["rimeshell", "permafrost"], True, {})],
    "wailers": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 translucent", [], True, {"opacity": 0.55})],
}
# The families of the bogged, from design/species/bogged.md.
BOGGED_FAMILIES = {
    "sporecaps": ["puffball", "shelfback", "mushroom_shot", "regrowth", "rot_mend", "spore_lung"],
    "mirefolk": ["wader", "mudcake", "mudburrow", "mire_grip", "swamp_gas", "leechbone", "mud_mantle"],
    "venomers": ["venom_gland", "toxic_tip", "bile_shot", "rotting_touch", "antivenom", "blightburst"],
    "vinebound": ["rootshot", "creeper_vines", "thornwrap", "snare", "mossbed", "vine_swing"],
    "mosshides": ["lily_pad", "ambush_shot", "silent_rot", "swamp_shroud", "bog_mist", "barkskin"],
}

BOGGED_EXTRA = {
    "sporecaps": [("All 6 + Mosshides", ["lily_pad", "swamp_shroud"], True, {})],
    "mirefolk": [("All 6 + Mosshides", ["silent_rot", "bog_mist"], True, {})],
    "venomers": [("All 6 at night", [], True, {"light": 0.18}),
                 ("All 6 + Sporecaps", ["puffball", "regrowth"], True, {})],
    "vinebound": [("All 6 + Mirefolk", ["wader", "leechbone"], True, {})],
    "mosshides": [("All 6 translucent", [], True, {"opacity": 0.55})],
}
# The families of the wither skeleton, from design/species/wither_skeleton.md.
WITHER_SKELETON_FAMILIES = {
    "blademasters": ["duelist", "parry", "cleave", "lunge", "bladestorm", "executioner"],
    "ashborn": ["cinderblade", "pyre", "lavawalker", "cauterize", "smoke_screen", "ember_eyes"],
    "witherlords": ["deep_wither", "wither_aura", "decay_touch", "skull_shot", "black_rot", "grave_chill", "charred_marrow"],
    "ramparts": ["brickplate", "holdfast", "sentinel", "brickshield", "garrison", "smite_ward"],
    "soul_reapers": ["soulstride", "soul_link", "vengeful_spirit", "soul_hunger", "ghost_step", "soul_drain"],
}

WITHER_SKELETON_EXTRA = {
    "blademasters": [("All 6 + Ramparts", ["brickshield", "garrison"], True, {})],
    "ashborn": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 + Soul Reapers", ["soul_link", "soul_drain"], True, {})],
    "witherlords": [("All 6 + Blademasters", ["duelist", "executioner"], True, {})],
    "ramparts": [("All 6 + Blademasters", ["duelist", "cleave"], True, {})],
    "soul_reapers": [("All 6 at night", [], True, {"light": 0.18}),
                     ("All 6 + Ashborn", ["ember_eyes", "pyre"], True, {})],
}
# The families of the parched, from design/species/parched.md.
PARCHED_FAMILIES = {
    "enfeeblers": ["sap", "fumble", "exploit", "curse_cloud", "unnerving_rattle", "withering_glare"],
    "windcarvers": ["long_wind", "gust_shot", "tailwind", "wind_dodge", "whirlwind_volley", "quickwind"],
    "vultures": ["carrion_eye", "circler", "gorge", "flock", "glide", "watcher"],
    "scorpions": ["stinger", "pincers", "carapace", "sand_hide", "venom_sac", "tail_whip"],
    "fossils": ["petrified", "amber_heart", "bedrock_bones", "stoneskin", "sediment", "last_stand", "dry_bones"],
}

PARCHED_EXTRA = {
    "enfeeblers": [("All 6 + Vultures", ["carrion_eye", "circler"], True, {})],
    "windcarvers": [("All 6 + Scorpions", ["stinger", "carapace"], True, {})],
    "vultures": [("All 6 + Windcarvers", ["long_wind", "wind_dodge"], True, {})],
    "scorpions": [("All 6 + Fossils", ["amber_heart", "petrified"], True, {})],
    "fossils": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 + Enfeeblers", ["exploit", "fumble"], True, {})],
}
# The families of the creeper, from design/species/creeper.md.
CREEPER_FAMILIES = {
    "blasters": ["big_bang", "shrapnel", "golem_breaker", "chain_reaction", "aftershock", "concussion"],
    "rushers": ["sprinter", "short_fuse", "leaper", "dodger", "tracker", "wallcrawler", "sun_basker"],
    "skulkers": ["silent_fuse", "leafskin", "gloom", "veiled", "patient", "surprise", "snow_crust"],
    "fumers": ["toxic_blast", "smoke_bomb", "stink", "wither_gas", "gas_leak", "spore_blast"],
    "thunderheads": ["lightning_rod", "static", "overcharge", "conductor", "grounded", "thunderstruck"],
}

# The families of the spider, from design/species/spider.md.
SPIDER_FAMILIES = {
    "weavers": ["web_shot", "tripwire", "silk_armor", "cocoon", "snare_line", "web_walker"],
    "jumpers": ["pounce", "springlegs", "big_eyes", "dart", "quickbite", "bound", "frost_hair"],
    "fangs": ["venom_bite", "necrotic", "paralyze", "hunger_venom", "venom_blood", "spit"],
    "swarms": ["clutch", "nest_call", "hive_mind", "mother", "pack_hunter", "silk_signal"],
    "trapdoors": ["digger", "lurking_fangs", "day_hunter", "shadow_skin", "ceiling_drop", "silent_steps",
                  "eye_shine"],
}

SPIDER_EXTRA = {
    "weavers": [("All 6 + Jumpers", ["pounce", "quickbite"], True, {})],
    "jumpers": [("All 6 + Fangs", ["venom_bite", "hunger_venom"], True, {})],
    "fangs": [("All 6 + Swarms", ["clutch", "pack_hunter"], True, {})],
    "swarms": [("All 6 + Trapdoors", ["lurking_fangs", "silent_steps"], True, {})],
    "trapdoors": [("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 + Weavers", ["web_shot", "cocoon"], True, {})],
}

# The families of the cave spider, from design/species/cave_spider.md.
CAVE_SPIDER_FAMILIES = {
    "toxins": ["neurotoxin", "hemotoxin", "toxic_cloud", "venom_spray", "lingering_venom", "corrosive"],
    "gloomers": ["lightsnuffer", "shade_skin", "echo_sense", "night_eyes", "dread", "cave_ghost"],
    "scurriers": ["dash", "juke", "gap_runner", "nimble", "frenzy_bite", "ceiling_crawler"],
    "broodkeepers": ["brood_call", "nest_weaver", "egg_layer", "nest_mend", "swarm_mind", "spawner_bond"],
    "geodes": ["amethyst_shell", "shatter", "chime", "ore_skin", "stone_jaws", "deepslate_plates"],
}

CAVE_SPIDER_EXTRA = {
    "toxins": [("All 6 + Gloomers", ["night_eyes", "dread"], True, {})],
    "gloomers": [("All 6 at night", [], True, {"light": 0.18}),
                 ("All 6 + Scurriers", ["dash", "ceiling_crawler"], True, {})],
    "scurriers": [("All 6 + Broodkeepers", ["egg_layer", "spawner_bond"], True, {})],
    "broodkeepers": [("All 6 + Geodes", ["amethyst_shell", "ore_skin"], True, {})],
    "geodes": [("All 6 at night", [], True, {"light": 0.18}),
               ("All 6 + Toxins", ["toxic_cloud", "neurotoxin"], True, {})],
}

# The families of the pillager, from design/species/pillager.md.
PILLAGER_FAMILIES = {
    "crossbowmen": ["piercer", "long_bolt", "heavy_bolt", "overdraw", "quick_charge", "splinter", "sun_squint"],
    "bombardiers": ["rocketeer", "flak", "incendiary", "smoke_shell", "powder_keg", "blast_proof"],
    "captains": ["banner_bearer", "war_horn", "rally_cry", "patrol_leader", "grudge", "formation"],
    "scouts": ["fleet_foot", "spyglass", "pathseeker", "evasion", "camouflage", "signal_smoke"],
    "looters": ["pickpocket", "plunder", "hunger_raid", "saboteur", "greed", "escape_artist"],
}

PILLAGER_EXTRA = {
    "crossbowmen": [("All 6 + Bombardiers", ["rocketeer", "flak"], True, {})],
    "bombardiers": [("All 6 + Captains", ["banner_bearer", "patrol_leader"], True, {})],
    "captains": [("All 6 + Scouts", ["spyglass", "fleet_foot"], True, {})],
    "scouts": [("All 6 at night", [], True, {"light": 0.18}),
               ("All 6 + Looters", ["plunder", "greed"], True, {})],
    "looters": [("All 6 + Crossbowmen", ["long_bolt", "piercer"], True, {})],
}

# The families of the vindicator, from design/species/vindicator.md.
VINDICATOR_FAMILIES = {
    "butchers": ["heavy_swing", "sunder", "gash", "hatchet", "chop", "decapitator"],
    "berserkers": ["bloodlust", "rage", "death_wish", "howl", "fury", "thick_blood"],
    "sappers": ["door_splitter", "shatterer", "torchbearer", "climber", "battering", "netter"],
    "ransackers": ["village_bane", "golem_smasher", "looting", "ruthless", "hunting_call", "pillage_run"],
    "guardsmen": ["deflect", "bodyguard", "watchman", "stand_ground", "bracer", "alarm_bell"],
}

VINDICATOR_EXTRA = {
    "butchers": [("All 6 + Berserkers", ["bloodlust", "thick_blood"], True, {})],
    "berserkers": [("All 6 + Sappers", ["torchbearer", "battering"], True, {})],
    "sappers": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 + Ransackers", ["village_bane", "looting"], True, {})],
    "ransackers": [("All 6 + Guardsmen", ["watchman", "bodyguard"], True, {})],
    "guardsmen": [("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 + Butchers", ["gash", "decapitator"], True, {})],
}

# The families of the evoker, from design/species/evoker.md.
EVOKER_FAMILIES = {
    "fangcallers": ["fang_line", "fang_ring", "barbed_fangs", "swift_cast", "golem_jaws", "upheaval"],
    "conjurers": ["vex_swarm", "iron_vexes", "long_bond", "sharp_vexes", "vengeful_vexes", "venom_vexes", "raid_captain"],
    "cursers": ["wither_hex", "blind_hex", "weak_hex", "hunger_hex", "drain_hex", "float_hex"],
    "lifebinders": ["totem_bearer", "soul_mend", "life_siphon", "arrow_ward", "fire_ward", "blast_ward"],
    "tricksters": ["blink", "smoke_veil", "fleet", "shimmer", "decoy", "mind_trick"],
}

EVOKER_EXTRA = {
    "fangcallers": [("All 6 at night", [], True, {"light": 0.18}),
                    ("All 6 + Conjurers", ["vex_swarm", "sharp_vexes"], True, {})],
    "conjurers": [("All 6 + Cursers", ["blind_hex", "drain_hex"], True, {})],
    "cursers": [("All 6 + Lifebinders", ["totem_bearer", "fire_ward"], True, {})],
    "lifebinders": [("All 6 at night", [], True, {"light": 0.18}),
                    ("All 6 + Tricksters", ["mind_trick", "shimmer"], True, {})],
    "tricksters": [("All 6 + Fangcallers", ["fang_line", "swift_cast"], True, {})],
}

# The families of the witch, from design/species/witch.md.
WITCH_FAMILIES = {
    "brewers": ["strong_brew", "long_brew", "lingering_brew", "blinding_brew", "wither_brew", "rust_brew"],
    "slingers": ["long_arm", "quick_hand", "double_throw", "sure_aim", "wide_splash", "glass_shards"],
    "alchemists": ["healing_draught", "fire_draught", "swift_draught", "shade_draught", "shared_draught",
                   "feather_draught", "daybrew"],
    "covens": ["mending_hand", "coven_call", "coven_ward", "blood_pact", "bog_circle", "last_rites", "raid_brewer"],
    "bog_hags": ["swamp_stride", "rain_dance", "mudskin", "toad_leap", "bog_breath", "leech_jar"],
}

WITCH_EXTRA = {
    "brewers": [("All 6 + Slingers", ["double_throw", "sure_aim"], True, {})],
    "slingers": [("All 6 + Alchemists", ["feather_draught", "fire_draught"], True, {})],
    "alchemists": [("All 6 + Covens", ["last_rites", "coven_ward"], True, {})],
    "covens": [("All 6 at night", [], True, {"light": 0.18}),
               ("All 6 + Bog Hags", ["leech_jar", "mudskin"], True, {})],
    "bog_hags": [("All 6 + Brewers", ["long_brew", "wither_brew"], True, {})],
}

# The families of the enderman, from design/species/enderman.md.
ENDERMAN_FAMILIES = {
    "phasers": ["far_step", "shadow_step", "pearl_heart", "blast_step", "sudden_step", "rain_step"],
    "gazers": ["dread_gaze", "chill_gaze", "mind_gaze", "far_gaze", "weak_gaze", "hollow_eyes"],
    "haulers": ["block_throw", "heavy_block", "stone_grip", "shield_breaker", "burden", "dust_throw"],
    "bruisers": ["heavy_fist", "void_punch", "ender_rage", "stone_skin", "wide_swing", "long_reach"],
    "rainwalkers": ["dry_skin", "storm_stride", "splash_proof", "wet_fury", "ice_veins", "mud_hands", "dust_skin"],
}

ENDERMAN_EXTRA = {
    "phasers": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 + Gazers", ["dread_gaze", "far_gaze"], True, {})],
    "gazers": [("All 6 at night", [], True, {"light": 0.18}),
               ("All 6 + Haulers", ["burden", "stone_grip"], True, {})],
    "haulers": [("All 6 + Bruisers", ["heavy_fist", "ender_rage"], True, {})],
    "bruisers": [("All 6 + Rainwalkers", ["storm_stride", "ice_veins"], True, {})],
    "rainwalkers": [("All 6 + Phasers", ["pearl_heart", "far_step"], True, {})],
}

# The families of the endermite, from design/species/endermite.md.
ENDERMITE_FAMILIES = {
    "swarmers": ["brood_split", "mite_call", "pack_bite", "swarm_shell", "pearl_brood", "hive_bite"],
    "tunnelers": ["stone_hide", "pebble_skin", "ambush_bite", "tunnel_sense", "rubble_burst", "warp_burrow"],
    "leeches": ["blood_bite", "hunger_bite", "xp_leech", "weak_bite", "life_drain", "toxic_bite"],
    "elders": ["long_life", "ageless", "hard_shell", "old_kin", "calm_mind", "thick_shell"],
    "warpers": ["mite_blink", "warp_bite", "kin_mask", "pearl_leap", "void_skin", "ender_scent"],
}

ENDERMITE_EXTRA = {
    "swarmers": [("All 6 + Tunnelers", ["ambush_bite", "stone_hide"], True, {})],
    "tunnelers": [("All 6 + Leeches", ["toxic_bite", "hunger_bite"], True, {})],
    "leeches": [("All 6 + Elders", ["hard_shell", "old_kin"], True, {})],
    "elders": [("All 6 + Warpers", ["pearl_leap", "mite_blink"], True, {})],
    "warpers": [("All 6 at night", [], True, {"light": 0.18}),
                ("All 6 + Swarmers", ["mite_call", "pearl_brood"], True, {})],
}

# The families of the slime, from design/species/slime.md.
SLIME_FAMILIES = {
    "giants": ["great_blob", "heavy_body", "thick_gel", "swell", "mother_gel", "wide_reach", "sun_gel"],
    "splitters": ["many_pieces", "tiny_teeth", "quick_split", "scatter", "gel_trap", "bud"],
    "gluers": ["sticky_hit", "gel_trail", "gum_skin", "glue_grip", "sticky_pounce", "cling"],
    "bouncers": ["high_hop", "long_hop", "quick_hop", "slam", "water_hop", "acid_landing"],
    "acids": ["acid_touch", "shield_melt", "acid_blood", "burning_gel", "acid_pool", "dissolve"],
}

SLIME_EXTRA = {
    "giants": [("All 6 + Splitters", ["many_pieces", "bud"], True, {})],
    "splitters": [("All 6 + Gluers", ["gum_skin", "glue_grip"], True, {})],
    "gluers": [("All 6 + Bouncers", ["high_hop", "slam"], True, {})],
    "bouncers": [("All 6 + Acids", ["acid_touch", "acid_pool"], True, {})],
    "acids": [("All 6 at night", [], True, {"light": 0.18}),
              ("All 6 + Giants", ["great_blob", "mother_gel"], True, {})],
}

# The families of the magma cube, from design/species/magma_cube.md.
MAGMA_CUBE_FAMILIES = {
    "infernos": ["flame_touch", "ember_trail", "heat_wave", "spit_fire", "soul_burn", "magma_blood"],
    "ironclads": ["basalt_skin", "obsidian_core", "iron_crust", "heavy_cube", "crust", "shield_slam"],
    "erupters": ["blast_core", "lava_pool", "ash_cloud", "split_burst", "scatter_shot", "molten_core"],
    "lavaborn": ["lava_swim", "lava_heal", "steam_body", "lava_leap", "fire_drink", "blaze_heart"],
    "springers": ["sky_jump", "far_jump", "ground_pound", "quick_jump", "rebound", "iron_pounce"],
}

MAGMA_CUBE_EXTRA = {
    "infernos": [("All 6 + Ironclads", ["basalt_skin", "shield_slam"], True, {})],
    "ironclads": [("All 6 + Erupters", ["blast_core", "ash_cloud"], True, {})],
    "erupters": [("All 6 + Lavaborn", ["steam_body", "lava_leap"], True, {})],
    "lavaborn": [("All 6 + Springers", ["sky_jump", "rebound"], True, {})],
    "springers": [("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 + Infernos", ["flame_touch", "spit_fire"], True, {})],
}

# The families of the Nether mobs, from design/species/zombified_piglin.md,
# piglin.md, piglin_brute.md, hoglin.md, and zoglin.md.
ZOMBIFIED_PIGLIN_FAMILIES = {
    "vengeful": ["blood_feud", "horde_call", "long_memory", "war_squeal", "wrath", "avenge"],
    "gilded": ["gold_flesh", "gold_plating", "gilded_skull", "glint", "gold_rush", "tarnish"],
    "fester": ["rot_bite", "nether_rot", "stench", "corpse_gas", "golem_rot", "rot_sprint"],
    "bladesman": ["keen_edge", "sweep", "riposte", "gold_hilt", "sword_slap", "gilded_blade"],
    "chaser": ["sprint", "scent_tracker", "vault", "shrunken", "duck", "pack_run"],
}
PIGLIN_FAMILIES = {
    "sharpshot": ["quick_load", "long_shot", "shield_piercer", "fire_bolt", "bolt_storm", "greedy_bolt"],
    "hoarder": ["gold_wise", "snatch", "glitter_eye", "gilded_hide", "gold_lust", "treasure_hunter"],
    "huntsman": ["keen_nose", "wound_hunter", "spear_dash", "hobble", "shade_cloak", "tribe_hunter"],
    "packmate": ["battle_cry", "shoulder_wall", "piglet", "blood_kin", "kin_rally", "ember_kin"],
    "firewalker": ["fire_skin", "overworld_lungs", "ash_lung", "hot_blade", "soul_brave", "blaze_bolt"],
}
PIGLIN_BRUTE_FAMILIES = {
    "axeman": ["great_swing", "head_splitter", "wide_arc", "hurl_axe", "bone_breaker", "golden_edge"],
    "colossus": ["iron_hide", "blast_wall", "arrow_wall", "steady_feet", "thick_neck", "rage_plate"],
    "mauler": ["blood_rage", "charge", "battle_scars", "roar", "frenzy_axe", "hot_head"],
    "gatekeeper": ["home_guard", "alarm_horn", "gold_guard", "watch_post", "lava_moat", "golem_wrecker"],
    "guardbreaker": ["guard_crusher", "armor_splitter", "sunder_strike", "rust_axe", "shatter_blow", "brute_force"],
}
HOGLIN_FAMILIES = {
    "tusker": ["long_tusks", "sky_toss", "gore", "shield_hook", "golem_toss", "ram"],
    "charger": ["stampede", "long_run", "hoof_leap", "sidestep_hoof", "wild_run", "dust_kick"],
    "thickhide": ["rock_hide", "bristle_mat", "blast_hide", "root_feet", "scar_hide", "barbed_hide"],
    "herdkin": ["herd_call", "close_ranks", "big_litter", "mourning_herd", "herd_rally", "fungus_guard"],
    "fearless": ["warp_eater", "portal_walker", "anchor_brave", "steady_nerves", "overworld_hide", "bold_charge"],
}
ZOGLIN_FAMILIES = {
    "gorer": ["deep_gore", "high_toss", "bleed_out", "hook_tusk", "golem_gore", "grim_charge"],
    "stampeder": ["dead_run", "hunt_sense", "grave_leap", "dodge_rot", "rot_rush", "mire_trample"],
    "rotter": ["wither_tusk", "plague_breath", "rot_cloud", "grave_stench", "corpse_feeder", "bone_rot"],
    "boneback": ["bone_plates", "rib_cage", "bone_brace", "skull_crest", "holy_bane", "spine_spikes"],
    "maddened": ["player_hate", "blind_fury", "mad_squeal", "berserk_rot", "creeper_hunter", "rabid_bite"],
}


def next_family_extra(families, picks, night_family):
    """Return the extra columns of the sheets: each family with two genes of the next family.

    The last family also has a column at night.
    """
    names = list(families)
    extra = {}
    for n, family in enumerate(names):
        nxt = names[(n + 1) % len(names)]
        extra[family] = [(f"All 6 + {nxt.capitalize()}", picks[nxt], True, {})]
    extra[night_family].insert(0, ("All 6 at night", [], True, {"light": 0.18}))
    return extra


# The families of the phantom, from design/species/phantom.md.
PHANTOM_FAMILIES = {
    "swooper": ["talon_dive", "rending_bite", "wing_slam", "golem_diver", "steep_dive", "first_dive"],
    "glider": ["swift_wing", "wide_circle", "feint", "silent_wing", "wind_rider", "night_glide"],
    "nightwing": ["sun_shade", "ember_hide", "pale_bone", "dusk_mend", "moon_eye", "night_terror"],
    "shrieker": ["shriek", "blinding_cry", "gnaw", "sleepless_bite", "echo_cry", "flock_cry"],
    "swarmwing": ["big_flock", "pack_wing", "flock_shield", "last_flight", "flock_rally", "swarm_dive"],
}


# The families of the ghast, from design/species/ghast.md.
GHAST_FAMILIES = {
    "bomber": ["great_blast", "fire_rain", "blast_shell", "shield_burst", "golem_bomb", "twin_shot"],
    "barrager": ["quick_fire", "far_sight", "spread_fire", "hard_fireball", "steady_aim", "ember_spit"],
    "weeper": ["healing_tears", "soul_tears", "tear_rain", "sad_shell", "kin_grief", "grief_cry"],
    "driftwing": ["swift_drift", "dodge_drift", "high_float", "haze_skin", "return_ward", "ghost_glide"],
    "moaner": ["dread_moan", "weak_wail", "echo_call", "dark_cry", "shrill_cry", "blast_cry"],
}


# The families of the blaze, from design/species/blaze.md.
BLAZE_FAMILIES = {
    "searer": ["white_heat", "blast_ember", "shield_scorch", "golem_melt", "sear_touch", "swift_shot"],
    "volleyer": ["long_burst", "quick_burst", "fan_shot", "seeker_spark", "spark_ring", "soot_cloud"],
    "smolderer": ["deep_burn", "fire_trail", "burn_pain", "fire_feed", "rod_wall", "heat_haze"],
    "hoverer": ["rising_heat", "air_dodge", "quick_wings", "smoke_dash", "sky_guard", "diving_flame"],
    "steamhide": ["steam_shell", "snow_shrug", "boil_off", "hot_core", "cinder_heart", "steam_burst"],
}


# The families of the breeze, from design/species/breeze.md.
BREEZE_FAMILIES = {
    "guster": ["hard_gust", "lift_gust", "shield_gust", "golem_gust", "disarm_gust", "wide_gust"],
    "deflector": ["wind_mirror", "gale_guard", "blast_calm", "fire_shear", "steel_core", "last_draft"],
    "bounder": ["sky_hop", "fast_spring", "crash_down", "side_hop", "swim_hop", "wind_ride"],
    "whirler": ["rapid_wind", "twin_charge", "spin_up", "true_aim", "fast_charge", "eye_of_storm"],
    "tempest": ["cut_wind", "chill_wind", "dizzy_wind", "choke_wind", "thunder_call", "storm_gale"],
}


# The families of the guardian, from design/species/guardian.md.
GUARDIAN_FAMILIES = {
    "beamer": ["deep_beam", "tiring_gaze", "hull_cutter", "split_beam", "dying_glare", "prism_flash"],
    "focuser": ["quick_focus", "steady_lock", "close_snap", "wide_eye", "kill_focus", "pulse_beam"],
    "spikeback": ["long_spikes", "trident_plate", "coral_shell", "blast_plate", "venom_spikes", "spike_burst"],
    "darter": ["fast_fin", "dodge_fin", "shore_hop", "slick_hide", "deep_flight", "ram_fin"],
    "shoaler": ["school_call", "shoal_ward", "pack_gaze", "alarm_pulse", "kin_grieving", "guide_beam"],
}


# The families of the camel husk, from design/species/camel_husk.md.
CAMEL_HUSK_FAMILIES = {
    "dasher": ["long_dash", "ram_dash", "quick_dash", "spear_charge", "dust_dash", "sand_leap"],
    "humpback": ["water_hump", "thick_hide", "dried_flesh", "deep_reserve", "bone_hump", "stubborn_hooves"],
    "dunewalker": ["swift_stride", "sand_veil", "sure_feet", "night_trek", "shy_step", "escape_run"],
    "bearer": ["saddle_wall", "high_seat", "rider_bond", "fire_cloth", "last_carry", "iron_studs"],
    "sandkicker": ["hard_kick", "sand_spray", "golem_kick", "shield_kick", "sand_spit", "sand_shove"],
}

# The families of the zombie nautilus, from design/species/zombie_nautilus.md.
ZOMBIE_NAUTILUS_FAMILIES = {
    "rammer": ["deep_ram", "quick_ram", "hull_ram", "shield_ram", "breath_ram", "tide_charge"],
    "whorlback": ["layered_shell", "trident_shell", "coral_crust", "barnacle_hide", "sealed_shell", "spiral_rest"],
    "jetter": ["jet_fin", "dodge_jet", "shore_crawl", "deep_escape", "sun_shell", "wake_jet"],
    "tidebearer": ["shell_wall", "tide_shield", "trident_guard", "kin_current", "last_current", "ink_veil"],
    "inker": ["thick_ink", "wide_ink", "sour_ink", "ink_screen", "quick_ink", "ink_rush"],
}

# The families of the zombie horse, from design/species/zombie_horse.md.
ZOMBIE_HORSE_FAMILIES = {
    "galloper": ["long_stride", "sun_hide", "shy_canter", "lance_run", "ghost_gallop", "panic_bolt"],
    "destrier": ["rotten_barding", "battle_saddle", "grave_bond", "ash_barding", "last_charge", "grave_barding"],
    "revenant": ["undying_flesh", "rotten_hide", "charred_flesh", "bone_frame", "holy_scorn", "rooted_rot"],
    "vaulter": ["high_vault", "soft_landing", "leap_strike", "dodge_leap", "shield_vault", "spur_leap"],
    "stomper": ["hard_hooves", "mud_kick", "golem_stomp", "bone_shatter", "rear_up", "trample_run"],
}

# The families of the skeleton horse, from design/species/skeleton_horse.md.
SKELETON_HORSE_FAMILIES = {
    "thunderhoof": ["storm_herald", "grounded_bones", "long_wait", "wide_trap", "charged_riders", "storm_kin"],
    "tidestrider": ["deep_stride", "kelp_mane", "coral_bones", "cold_current", "shore_bound", "trident_ribs"],
    "ossifier": ["heavy_bones", "blast_ribs", "rib_gaps", "blessed_skull", "bone_mend", "golem_brace"],
    "squire": ["bone_barding", "squire_saddle", "faithful_bones", "storm_cloak", "last_ride", "helm_bond"],
    "wraithrunner": ["ghost_stride", "wraith_veil", "night_run", "bone_dodge", "weightless", "rattle_flight"],
}

# The families of the silverfish, from design/species/silverfish.md.
SILVERFISH_FAMILIES = {
    "wakers": ["nest_alarm", "stone_alarm", "swarm_rally", "blood_call", "death_cry", "wake_bite"],
    "gnawers": ["flint_jaw", "rust_bite", "gnaw_frenzy", "tunnel_gnaw", "feeding_bite", "leap_bite"],
    "skitterers": ["fast_scuttle", "dodge_scuttle", "flat_body", "shell_slip", "wall_climb", "alarm_dash"],
    "lodgers": ["cobble_skin", "deep_lodge", "ember_shell", "stone_ambush", "bane_plate", "egg_lodge"],
    "infesters": ["egg_bite", "brood_burst", "stone_seed", "egg_sac", "egg_spit", "gut_bite"],
}

# The families of the shulker, from design/species/shulker.md.
SHULKER_FAMILIES = {
    "gunners": ["hot_shot", "double_shot", "seeker_shot"],
    "lifters": ["high_lift", "heavy_air", "steep_lift"],
    "bunkers": ["thick_lid", "blast_lid", "snap_lid"],
    "shifters": ["quick_blink", "sight_blink", "blink_shut"],
    "budders": ["split_reach", "heir_shell", "scatter_bud"],
}

# The families of the ravager, from design/species/ravager.md.
RAVAGER_FAMILIES = {
    "impalers": ["horn_gore", "shield_crush", "golem_crusher", "gore_rage", "sweep_horns", "ram_rush"],
    "tramplers": ["wide_stride", "fence_breaker", "sure_foot", "blood_run", "lone_charge", "rider_rush"],
    "roarers": ["loud_roar", "fear_roar", "rage_roar", "victory_roar", "lone_roar", "war_roar"],
    "ironbacks": ["plate_hide", "arrow_hide", "blast_pelt", "ember_pelt", "steady_stance", "spiked_hide"],
    "warbeasts": ["saddle_guard", "escort_rider", "rider_heal", "horde_hide", "raid_scent", "twin_strike"],
}

# The families of the creaking, from design/species/creaking.md.
CREAKING_FAMILIES = {
    "twitchers": ["jitter_step", "blink_strike", "shadow_creep", "fear_twitch", "trail_twitch", "slip_step"],
    "thornwoods": ["thorn_fist", "shield_splinter", "splinter_burst", "sap_bite", "long_limbs", "thorn_heart"],
    "heartkeepers": ["hard_heart", "hidden_heart", "close_guard", "root_grip", "dark_heart", "heart_sense"],
    "slinkers": ["quick_bark", "silent_roots", "flank_walk", "hunt_lust", "dusk_bark", "blast_sense"],
    "starers": ["long_stare", "stare_back", "lone_watch", "shield_stare", "kill_watch", "heart_twitch"],
}

# The families of the wolf, from design/species/wolf.md.
WOLF_FAMILIES = {
    "denmates": ["pack_bond", "shared_wounds", "huddle", "grooming", "alpha_mark", "pack_sprint"],
    "coursers": ["lope", "wet_nose", "spring_leap", "night_prowl", "weave", "snow_paws"],
    "bayers": ["moon_howl", "alarm_yelp", "old_grudge", "hot_temper", "fear_howl", "last_howl"],
    "thickcoats": ["shaggy_fur", "frost_coat", "bristle", "singed_pelt", "mud_coat", "bitten_hide"],
    "biters": ["strong_jaw", "hamstring", "rend", "throat_bite", "bone_crush", "snarl"],
}

# The families of the polar bear, from design/species/polar_bear.md.
POLAR_BEAR_FAMILIES = {
    "brawlers": ["heavy_paw", "armor_gnaw", "shield_swat", "pounce_charge", "red_fury", "frost_bite"],
    "icehides": ["blubber", "ice_crust", "wet_fur", "shock_fat", "snow_pads", "den_wall"],
    "cubkeepers": ["cub_call", "long_watch", "hot_blood", "warning_growl", "keen_watch", "shore_guard"],
    "seafarers": ["strong_stroke", "boat_breaker", "slick_coat", "pull_down", "seal_hunter", "breach"],
    "towerers": ["tall_stance", "hammer_blow", "wide_swipe", "front_guard", "looming", "bulk"],
}

# The families of the bee, from design/species/bee.md.
BEE_FAMILIES = {
    "lancers": ["barbed_sting", "second_sting", "needle_point", "fury_sting", "ambush_sting", "bitter_sting"],
    "venomtails": ["deep_venom", "sap_venom", "fog_venom", "rot_venom", "venom_cloud", "alarm_scent"],
    "hivemates": ["hive_call", "long_buzz", "hive_memory", "swarm_might", "smother", "escort_flight"],
    "skimmers": ["fast_wings", "zigzag", "dive_sting", "night_flight", "flit", "wet_wings"],
    "hardshells": ["chitin", "soot_shell", "burst_shell", "round_shell", "bane_ward", "spiked_shell"],
}

# The families of the goat, from design/species/goat.md.
GOAT_FAMILIES = {
    "headbutters": ["thick_skull", "long_charge", "shield_buster", "hard_shove", "ram_fury", "iron_horns"],
    "crags": ["peak_jump", "soft_hooves", "cliff_toss", "ledge_leap", "crag_dodge", "snow_step"],
    "screamers": ["alarm_bleat", "mad_ram", "peak_grudge", "herd_bleat", "dread_bleat", "mad_charge"],
    "hornplates": ["horn_shell", "thick_fleece", "rock_coat", "singed_fleece", "stone_brow", "stiff_legs"],
    "snowfoots": ["ice_beard", "snow_blend", "frost_ram", "peak_born", "snow_slide", "echo_peak"],
}

# The families of the dolphin, from design/species/dolphin.md.
DOLPHIN_FAMILIES = {
    "podkin": ["pod_call", "sea_grudge", "sore_temper", "pod_strength", "sonar", "escort_swim"],
    "divers": ["swift_fin", "deep_lung", "breach_strike", "weave_swim", "slip_away", "ram_dive"],
    "snouts": ["hard_snout", "bruise", "ambush_snout", "deep_pull", "breath_steal", "shell_crack"],
    "thickskins": ["fat_layer", "tough_skin", "barnacles", "trident_scar", "blast_fat", "heavy_tail"],
    "wavemakers": ["tail_slap", "wake", "whirl", "backwash", "spray", "play_fight"],
}

# The families of the panda, from design/species/panda.md.
PANDA_FAMILIES = {
    "grapplers": ["bear_hug", "pin_down", "shield_pry", "crush_grip", "sore_loser", "tumble_tackle"],
    "rollers": ["roly_poly", "quick_paws", "somersault", "bounce", "play_rough", "rolling_fur"],
    "fluffcoats": ["thick_fluff", "arrow_fluff", "damp_fur", "lazy_bones", "thorny_fur", "bamboo_armor"],
    "grazers": ["bamboo_feast", "second_helping", "snack_bite", "sneeze_fit", "full_belly", "grumpy_snack"],
    "grumps": ["grumble_call", "hold_grudge", "sour_mood", "bully", "glare", "sucker_punch"],
}

# The families of the llama, from design/species/llama.md.
LLAMA_FAMILIES = {
    "spitters": ["acid_spit", "rapid_spit", "far_spit", "spit_spray", "blinding_spit", "rally_spit"],
    "caravaners": ["caravan_call", "old_feud", "bad_mood", "herd_pride", "lead_llama", "close_caravan"],
    "woolcoats": ["thick_wool", "felted_wool", "damp_wool", "frost_wool", "burr_wool", "packed_wool"],
    "packbeasts": ["big_frame", "steady_legs", "heavy_load", "trail_rest", "stubborn", "snow_trek"],
    "highlanders": ["fleet_hooves", "cliff_spring", "dodge_step", "kick_back", "peak_runner", "retreat_spit"],
}

# The families of the iron golem, from design/species/iron_golem.md.
IRON_GOLEM_FAMILIES = {
    "smashers": ["sledge_fist", "plate_breaker", "shield_smash", "rage_core", "iron_sweep", "uppercut"],
    "tossers": ["launch_swing", "iron_reach", "fling", "hurl", "quake_step", "iron_grip"],
    "plateborn": ["thick_plating", "riveted", "belly_plate", "crack_seal", "heat_shield", "living_vines"],
    "forgeborn": ["iron_mend", "second_forge", "scrap_feed", "cold_iron", "raid_mend", "hearth_bond"],
    "villagewards": ["village_watch", "village_wrath", "bell_call", "sworn_foe", "iron_grudge", "raid_breaker"],
}


ZOMBIFIED_PIGLIN_EXTRA = next_family_extra(ZOMBIFIED_PIGLIN_FAMILIES, {
    "vengeful": ["blood_feud", "avenge"], "gilded": ["gold_plating", "gilded_skull"],
    "fester": ["nether_rot", "stench"], "bladesman": ["riposte", "keen_edge"], "chaser": ["scent_tracker", "vault"],
}, "chaser")
PIGLIN_EXTRA = next_family_extra(PIGLIN_FAMILIES, {
    "sharpshot": ["shield_piercer", "bolt_storm"], "hoarder": ["gold_lust", "glitter_eye"],
    "huntsman": ["shade_cloak", "tribe_hunter"], "packmate": ["shoulder_wall", "blood_kin"],
    "firewalker": ["fire_skin", "soul_brave"],
}, "firewalker")
PIGLIN_BRUTE_EXTRA = next_family_extra(PIGLIN_BRUTE_FAMILIES, {
    "axeman": ["head_splitter", "hurl_axe"], "colossus": ["iron_hide", "arrow_wall"],
    "mauler": ["blood_rage", "battle_scars"], "gatekeeper": ["home_guard", "alarm_horn"],
    "guardbreaker": ["guard_crusher", "rust_axe"],
}, "guardbreaker")
HOGLIN_EXTRA = next_family_extra(HOGLIN_FAMILIES, {
    "tusker": ["long_tusks", "gore"], "charger": ["wild_run", "stampede"], "thickhide": ["bristle_mat", "rock_hide"],
    "herdkin": ["close_ranks", "herd_rally"], "fearless": ["portal_walker", "anchor_brave"],
}, "fearless")
ZOGLIN_EXTRA = next_family_extra(ZOGLIN_FAMILIES, {
    "gorer": ["deep_gore", "bleed_out"], "stampeder": ["dead_run", "rot_rush"],
    "rotter": ["plague_breath", "grave_stench"], "boneback": ["bone_plates", "spine_spikes"],
    "maddened": ["blind_fury", "berserk_rot"],
}, "maddened")
PHANTOM_EXTRA = next_family_extra(PHANTOM_FAMILIES, {
    "swooper": ["talon_dive", "wing_slam"], "glider": ["swift_wing", "night_glide"],
    "nightwing": ["sun_shade", "pale_bone"], "shrieker": ["flock_cry", "echo_cry"],
    "swarmwing": ["pack_wing", "swarm_dive"],
}, "swarmwing")
GHAST_EXTRA = next_family_extra(GHAST_FAMILIES, {
    "bomber": ["great_blast", "twin_shot"], "barrager": ["far_sight", "spread_fire"],
    "weeper": ["healing_tears", "tear_rain"], "driftwing": ["swift_drift", "return_ward"],
    "moaner": ["dread_moan", "blast_cry"],
}, "moaner")
BLAZE_EXTRA = next_family_extra(BLAZE_FAMILIES, {
    "searer": ["white_heat", "blast_ember"], "volleyer": ["fan_shot", "spark_ring"],
    "smolderer": ["rod_wall", "fire_trail"], "hoverer": ["quick_wings", "sky_guard"],
    "steamhide": ["steam_shell", "hot_core"],
}, "steamhide")
BREEZE_EXTRA = next_family_extra(BREEZE_FAMILIES, {
    "guster": ["golem_gust", "wide_gust"], "deflector": ["gale_guard", "wind_mirror"],
    "bounder": ["sky_hop", "swim_hop"], "whirler": ["twin_charge", "spin_up"],
    "tempest": ["storm_gale", "dizzy_wind"],
}, "tempest")
GUARDIAN_EXTRA = next_family_extra(GUARDIAN_FAMILIES, {
    "beamer": ["deep_beam", "hull_cutter"], "focuser": ["wide_eye", "steady_lock"],
    "spikeback": ["long_spikes", "coral_shell"], "darter": ["fast_fin", "deep_flight"],
    "shoaler": ["shoal_ward", "guide_beam"],
}, "shoaler")
CAMEL_HUSK_EXTRA = next_family_extra(CAMEL_HUSK_FAMILIES, {
    "dasher": ["long_dash", "spear_charge"], "humpback": ["water_hump", "bone_hump"],
    "dunewalker": ["swift_stride", "shy_step"], "bearer": ["high_seat", "saddle_wall"],
    "sandkicker": ["hard_kick", "golem_kick"],
}, "dunewalker")
ZOMBIE_NAUTILUS_EXTRA = next_family_extra(ZOMBIE_NAUTILUS_FAMILIES, {
    "rammer": ["deep_ram", "hull_ram"], "whorlback": ["trident_shell", "coral_crust"],
    "jetter": ["jet_fin", "sun_shell"], "tidebearer": ["shell_wall", "trident_guard"],
    "inker": ["wide_ink", "sour_ink"],
}, "inker")
ZOMBIE_HORSE_EXTRA = next_family_extra(ZOMBIE_HORSE_FAMILIES, {
    "galloper": ["long_stride", "lance_run"], "destrier": ["battle_saddle", "rotten_barding"],
    "revenant": ["bone_frame", "rooted_rot"], "vaulter": ["soft_landing", "dodge_leap"],
    "stomper": ["rear_up", "trample_run"],
}, "galloper")
SKELETON_HORSE_EXTRA = next_family_extra(SKELETON_HORSE_FAMILIES, {
    "thunderhoof": ["storm_herald", "wide_trap"], "tidestrider": ["kelp_mane", "cold_current"],
    "ossifier": ["heavy_bones", "rib_gaps"], "squire": ["squire_saddle", "storm_cloak"],
    "wraithrunner": ["ghost_stride", "night_run"],
}, "wraithrunner")
SILVERFISH_EXTRA = next_family_extra(SILVERFISH_FAMILIES, {
    "wakers": ["stone_alarm", "death_cry"], "gnawers": ["tunnel_gnaw", "rust_bite"],
    "skitterers": ["fast_scuttle", "flat_body"], "lodgers": ["cobble_skin", "ember_shell"],
    "infesters": ["brood_burst", "egg_spit"],
}, "lodgers")
SHULKER_EXTRA = next_family_extra(SHULKER_FAMILIES, {
    "gunners": ["hot_shot", "double_shot"], "lifters": ["high_lift", "steep_lift"],
    "bunkers": ["thick_lid", "snap_lid"], "shifters": ["sight_blink", "blink_shut"],
    "budders": ["split_reach", "heir_shell"],
}, "shifters")
RAVAGER_EXTRA = next_family_extra(RAVAGER_FAMILIES, {
    "impalers": ["sweep_horns", "golem_crusher"], "tramplers": ["lone_charge", "sure_foot"],
    "roarers": ["fear_roar", "victory_roar"], "ironbacks": ["plate_hide", "spiked_hide"],
    "warbeasts": ["saddle_guard", "escort_rider"],
}, "roarers")
CREAKING_EXTRA = next_family_extra(CREAKING_FAMILIES, {
    "twitchers": ["jitter_step", "trail_twitch"], "thornwoods": ["long_limbs", "thorn_fist"],
    "heartkeepers": ["hard_heart", "close_guard"], "slinkers": ["dusk_bark", "silent_roots"],
    "starers": ["stare_back", "long_stare"],
}, "slinkers")
WOLF_EXTRA = next_family_extra(WOLF_FAMILIES, {
    "denmates": ["alpha_mark", "pack_sprint"], "coursers": ["lope", "night_prowl"],
    "bayers": ["fear_howl", "hot_temper"], "thickcoats": ["shaggy_fur", "frost_coat"],
    "biters": ["strong_jaw", "throat_bite"],
}, "coursers")
POLAR_BEAR_EXTRA = next_family_extra(POLAR_BEAR_FAMILIES, {
    "brawlers": ["heavy_paw", "red_fury"], "icehides": ["ice_crust", "blubber"],
    "cubkeepers": ["hot_blood", "warning_growl"], "seafarers": ["seal_hunter", "breach"],
    "towerers": ["front_guard", "looming"],
}, "seafarers")
BEE_EXTRA = next_family_extra(BEE_FAMILIES, {
    "lancers": ["barbed_sting", "fury_sting"], "venomtails": ["deep_venom", "rot_venom"],
    "hivemates": ["long_buzz", "swarm_might"], "skimmers": ["fast_wings", "night_flight"],
    "hardshells": ["chitin", "round_shell"],
}, "skimmers")
GOAT_EXTRA = next_family_extra(GOAT_FAMILIES, {
    "headbutters": ["iron_horns", "ram_fury"], "crags": ["peak_jump", "crag_dodge"],
    "screamers": ["mad_ram", "herd_bleat"], "hornplates": ["horn_shell", "thick_fleece"],
    "snowfoots": ["frost_ram", "snow_slide"],
}, "screamers")
DOLPHIN_EXTRA = next_family_extra(DOLPHIN_FAMILIES, {
    "podkin": ["sore_temper", "pod_strength"], "divers": ["swift_fin", "weave_swim"],
    "snouts": ["hard_snout", "bruise"], "thickskins": ["barnacles", "heavy_tail"],
    "wavemakers": ["wake", "backwash"],
}, "divers")
PANDA_EXTRA = next_family_extra(PANDA_FAMILIES, {
    "grapplers": ["bear_hug", "shield_pry"], "rollers": ["roly_poly", "somersault"],
    "fluffcoats": ["thick_fluff", "damp_fur"], "grazers": ["bamboo_feast", "full_belly"],
    "grumps": ["sour_mood", "glare"],
}, "grumps")
LLAMA_EXTRA = next_family_extra(LLAMA_FAMILIES, {
    "spitters": ["acid_spit", "far_spit"], "caravaners": ["herd_pride", "lead_llama"],
    "woolcoats": ["thick_wool", "packed_wool"], "packbeasts": ["big_frame", "heavy_load"],
    "highlanders": ["fleet_hooves", "dodge_step"],
}, "highlanders")
IRON_GOLEM_EXTRA = next_family_extra(IRON_GOLEM_FAMILIES, {
    "smashers": ["sledge_fist", "rage_core"], "tossers": ["launch_swing", "hurl"],
    "plateborn": ["thick_plating", "riveted"], "forgeborn": ["second_forge", "cold_iron"],
    "villagewards": ["village_wrath", "iron_grudge"],
}, "villagewards")

CREEPER_EXTRA = {
    "blasters": [("All 6 + Rushers", ["sprinter", "short_fuse"], True, {})],
    "rushers": [("All 6 + Skulkers", ["leafskin", "patient"], True, {})],
    "skulkers": [("All 6 at night", [], True, {"light": 0.18}),
                  ("All 6 + Fumers", ["stink", "spore_blast"], True, {})],
    "fumers": [("All 6 + Thunderheads", ["lightning_rod", "grounded"], True, {})],
    "thunderheads": [("All 6 at night", [], True, {"light": 0.18}),
                     ("All 6 + Blasters", ["big_bang", "shrapnel"], True, {})],
}
NIGHT = (18, 22, 38, 255)

# The babies of BabyGenesClientTest, for a sheet to compare with the game.
BABIES = [
    ("Plain baby", [], True),
    ("Runt, Cinder, Ironhide", ["runt", "cinder", "ironhide"], True),
    ("Lurker, Thickskull", ["lurker", "thickskull"], True),
    ("Bloat, Frenzy", ["bloat", "frenzy"], True),
    ("D. Throes, Bonerunner, Burrower", ["death_throes", "bonerunner", "burrower"], True),
    ("Adult: Runt, Cinder, Ironhide", ["runt", "cinder", "ironhide"], False),
]

SCALE = 8
WHITE = (255, 255, 255, 255)
GRAY = (128, 128, 128, 255)

# The bones of the standing zombie: the pivot of each bone, in model pixels.
# The y axis goes down, as in the vanilla models.
PIVOTS = {
    "head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0),
    "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0),
}

# The cubes of the vanilla zombie: bone, uv, from, size, mirror.
ZOMBIE_CUBES = [
    ("head", (0, 0), (-4, -8, -4), (8, 8, 8), False),
    ("body", (16, 16), (-4, 0, -2), (8, 12, 4), False),
    ("right_arm", (40, 16), (-3, -2, -2), (4, 12, 4), False),
    ("left_arm", (40, 16), (-1, -2, -2), (4, 12, 4), True),
    ("right_leg", (0, 16), (-2, 0, -2), (4, 12, 4), False),
    ("left_leg", (0, 16), (-2, 0, -2), (4, 12, 4), True),
]

# The cubes of the drowned: the left limbs have their own UV.
DROWNED_CUBES = ZOMBIE_CUBES[:2] + [
    ("right_arm", (40, 16), (-3, -2, -2), (4, 12, 4), False),
    ("left_arm", (32, 48), (-1, -2, -2), (4, 12, 4), False),
    ("right_leg", (0, 16), (-2, 0, -2), (4, 12, 4), False),
    ("left_leg", (16, 48), (-2, 0, -2), (4, 12, 4), False),
]

# The skeleton: thin arms and legs of 2x12x2, from SkeletonModel. The left
# limbs mirror the right limbs.
SKELETON_PIVOTS = {
    "head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0),
    "right_leg": (-2, 12, 0), "left_leg": (2, 12, 0),
}
# The parched, from SkeletonModel.createSingleModelDualBodyLayer: the bones
# of the skeleton on a 64x64 texture, with the left arm on its own uv, and
# wraps of cloth over the bones (PARCHED_WRAPS).
PARCHED_PIVOTS = {
    "head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5.5, 2, 0), "left_arm": (5.5, 2, 0),
    "right_leg": (-2, 12, 0), "left_leg": (2, 12, 0),
}
PARCHED_CUBES = ZOMBIE_CUBES[:2] + [
    ("body", (28, 0), (-4, 10, -2), (8, 1, 4), False),
    ("right_arm", (40, 16), (-1, -2, -1), (2, 12, 2), False),
    ("left_arm", (56, 16), (-1, -2, -1), (2, 12, 2), False),
    ("right_leg", (0, 16), (-1, 0, -1), (2, 12, 2), False),
    ("left_leg", (0, 16), (-1, 0, -1), (2, 12, 2), True),
]
# Each wrap: bone, uv, from, size, mirror, inflate.
PARCHED_WRAPS = [
    ("head", (0, 32), (-4, -8, -4), (8, 8, 8), False, 0.2),
    ("body", (16, 48), (-4, 0, -2), (8, 12, 4), False, 0.025),
    ("right_arm", (42, 33), (-1.55, -2.025, -1.5), (3, 12, 3), False, 0.0),
    ("left_arm", (40, 48), (-1.45, -2.025, -1.5), (3, 12, 3), False, 0.0),
    ("right_leg", (0, 49), (-1.5, 0, -1.5), (3, 12, 3), False, 0.0),
    ("left_leg", (4, 49), (-1.5, 0, -1.5), (3, 12, 3), False, 0.0),
]
# The creeper, from CreeperModel: a head and a body on one pivot, and four
# legs that all use uv (0, 16).
CREEPER_PIVOTS = {
    "head": (0, 6, 0), "body": (0, 6, 0), "right_hind_leg": (-2, 18, 4), "left_hind_leg": (2, 18, 4),
    "right_front_leg": (-2, 18, -4), "left_front_leg": (2, 18, -4),
}
CREEPER_CUBES = [
    ("head", (0, 0), (-4, -8, -4), (8, 8, 8), False),
    ("body", (16, 16), (-4, 0, -2), (8, 12, 4), False),
] + [(leg, (0, 16), (-2, 0, -2), (4, 6, 4), False)
     for leg in ("right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg")]
# The spider, from SpiderModel: a head, a body (body0), an abdomen (body1),
# and eight legs of 16x2x2 that all use uv (18, 0). The legs turn on their
# bones. The left legs mirror the right legs. The gene models use the bone
# "body" for body0 and "abdomen" for body1.
SPIDER_PIVOTS = {
    "head": (0, 15, -3), "body": (0, 15, 0), "abdomen": (0, 15, 9),
    "right_hind_leg": (-4, 15, 2, 0, 45, -45), "left_hind_leg": (4, 15, 2, 0, -45, 45),
    "right_middle_hind_leg": (-4, 15, 1, 0, 22.5, -33.3), "left_middle_hind_leg": (4, 15, 1, 0, -22.5, 33.3),
    "right_middle_front_leg": (-4, 15, 0, 0, -22.5, -33.3), "left_middle_front_leg": (4, 15, 0, 0, 22.5, 33.3),
    "right_front_leg": (-4, 15, -1, 0, -45, -45), "left_front_leg": (4, 15, -1, 0, 45, 45),
}
SPIDER_CUBES = [
    ("head", (32, 4), (-4, -4, -8), (8, 8, 8), False),
    ("body", (0, 0), (-3, -3, -3), (6, 6, 6), False),
    ("abdomen", (0, 12), (-5, -4, -6), (10, 8, 12), False),
] + [(side + "_" + leg, (18, 0), (-15 if side == "right" else -1, -1, -1), (16, 2, 2), side == "left")
     for leg in ("hind_leg", "middle_hind_leg", "middle_front_leg", "front_leg") for side in ("right", "left")]

# The pillager, from IllagerModel: a head of 8x10x8 with a nose, a body with
# a coat over it, arms, and legs. The pillager holds a crossbow, so its arms
# have the pose of AnimationUtils.animateCrossbowHold with the head straight:
# both arms point forward, and turn in toward the crossbow.
PILLAGER_PIVOTS = {
    "head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0, -84.3, -17.2, 0),
    "left_arm": (5, 2, 0, -85.9, 34.4, 0), "right_leg": (-2, 12, 0), "left_leg": (2, 12, 0),
}
PILLAGER_CUBES = [
    ("head", (0, 0), (-4, -10, -4), (8, 10, 8), False),
    ("head", (24, 0), (-1, -3, -6), (2, 4, 2), False),
    ("body", (16, 20), (-4, 0, -3), (8, 12, 6), False),
    ("right_arm", (40, 46), (-3, -2, -2), (4, 12, 4), False),
    ("left_arm", (40, 46), (-1, -2, -2), (4, 12, 4), True),
    ("right_leg", (0, 22), (-2, 0, -2), (4, 12, 4), False),
    ("left_leg", (0, 22), (-2, 0, -2), (4, 12, 4), True),
]
# The vindicator, from IllagerModel. When it does not attack, it crosses its
# arms: the part "arms" (on the bone "arms") shows, and the arms right_arm and
# left_arm do not. When it attacks, its arms are apart, with the pose of
# AnimationUtils.swingWeaponDown at the start of a swing: the right arm holds
# the axe up, and the left arm hangs down.
VINDICATOR_PIVOTS = dict(PILLAGER_PIVOTS, arms=(0, 3, -1, -43, 0, 0))
VINDICATOR_CUBES = PILLAGER_CUBES[:3] + [
    ("arms", (44, 22), (-8, -2, -2), (4, 8, 4), False),
    ("arms", (40, 38), (-4, 2, -2), (8, 4, 4), False),
    ("arms", (44, 22), (4, -2, -2), (4, 8, 4), True),
] + PILLAGER_CUBES[5:]
VINDICATOR_ATTACK_PIVOTS = dict(PILLAGER_PIVOTS, right_arm=(-5, 2, 0, -108, 9, 0), left_arm=(5, 2, 0, 0, -9, 0))
VINDICATOR_ATTACK_CUBES = PILLAGER_CUBES
# The evoker crosses its arms as the vindicator does. When it casts, it
# raises its arms out to the sides, with the pose of IllagerModel for the
# arm pose SPELLCASTING.
EVOKER_CAST_PIVOTS = dict(PILLAGER_PIVOTS, right_arm=(-5, 2, 0, 0, 0, 135), left_arm=(5, 2, 0, 0, 0, -135))

# The witch, from WitchModel: the villager body, which is the illager body
# with its arms always crossed, a nose with a mole, and a hat in four parts.
# Each part of the hat is a child of the part under it, and turns a little
# more. The previews add their offsets and their angles, which is near enough
# for small angles. The texture is 64x128.
WITCH_PIVOTS = dict(VINDICATOR_PIVOTS, hat=(-5, -10.03, -5), hat2=(-3.25, -14.03, -3, -3, 0, 1.5),
                    hat3=(-1.5, -18.03, -1, -9, 0, 4.5), hat4=(0.25, -20.03, 1, -21, 0, 10.5))
WITCH_CUBES = [
    ("head", (0, 0), (-4, -10, -4), (8, 10, 8), False),
    ("head", (24, 0), (-1, -3, -6), (2, 4, 2), False),
    ("hat", (0, 64), (0, 0, 0), (10, 2, 10), False),
    ("hat2", (0, 76), (0, 0, 0), (7, 4, 7), False),
    ("hat3", (0, 87), (0, 0, 0), (4, 4, 4), False),
] + VINDICATOR_CUBES[3:]
# The mole on the nose, and the tip of the hat, are 0.25 pixel smaller and
# larger than their boxes.
WITCH_WRAPS = [("head", (0, 0), (0, 1, -6.75), (1, 1, 1), False, -0.25),
               ("hat4", (0, 95), (0, 0, 0), (1, 2, 1), False, 0.25)]

# The enderman, from EndermanModel: a HumanoidModel with a head and a jaw
# (the part "hat" of the head, 0.5 pixel smaller), a thin body, and four
# limbs of 2x30x2 that all use uv (56, 0). When it carries a block, its arms
# point forward by 0.5 radians, and the block is in its hands.
ENDERMAN_PIVOTS = {
    "head": (0, -13, 0), "body": (0, -14, 0), "right_arm": (-5, -12, 0), "left_arm": (5, -12, 0),
    "right_leg": (-2, -5, 0), "left_leg": (2, -5, 0),
}
ENDERMAN_CARRY_PIVOTS = dict(ENDERMAN_PIVOTS, right_arm=(-5, -12, 0, -28.6, 0, 2.9),
                             left_arm=(5, -12, 0, -28.6, 0, -2.9))
ENDERMAN_CUBES = [
    ("head", (0, 0), (-4, -8, -4), (8, 8, 8), False),
    ("body", (32, 16), (-4, 0, -2), (8, 12, 4), False),
    ("right_arm", (56, 0), (-1, -2, -1), (2, 30, 2), False),
    ("left_arm", (56, 0), (-1, -2, -1), (2, 30, 2), True),
    ("right_leg", (56, 0), (-1, 0, -1), (2, 30, 2), False),
    ("left_leg", (56, 0), (-1, 0, -1), (2, 30, 2), True),
]
ENDERMAN_JAW = [("head", (0, 16), (-4, -8, -4), (8, 8, 8), False, -0.5)]


# The endermite, from EndermiteModel: four segments in a row, from the head
# (segment0) at the front to the tip of the tail (segment3). Each stands on
# the ground at y 24.
ENDERMITE_PIVOTS = {"segment0": (0, 21, -3.5), "segment1": (0, 20, 0), "segment2": (0, 21, 3),
                    "segment3": (0, 22, 4)}
ENDERMITE_CUBES = [
    ("segment0", (0, 0), (-2, 0, -1), (4, 3, 2), False),
    ("segment1", (0, 5), (-3, 0, -2.5), (6, 4, 5), False),
    ("segment2", (0, 14), (-1.5, 0, -0.5), (3, 3, 1), False),
    ("segment3", (0, 18), (-0.5, 0, -0.5), (1, 2, 1), False),
]


# The slime, from SlimeModel: an inner cube (the part "cube"), two eyes, and a
# mouth. The outer gel is a second model, in SlimeOuterLayer: a clear cube of
# 8x8x8 round it, which the previews draw as a translucent cube. The game
# draws the slime at its size, 1, 2, or 4 times; the keys "slime" (size 4),
# "slime_2", and "slime_1" draw it at each size.
SLIME_PIVOTS = {"cube": (0, 0, 0), "right_eye": (0, 0, 0), "left_eye": (0, 0, 0), "mouth": (0, 0, 0)}
SLIME_CUBES = [
    ("cube", (0, 16), (-3, 17, -3), (6, 6, 6), False),
    ("right_eye", (32, 0), (-3.25, 18, -3.5), (2, 2, 2), False),
    ("left_eye", (32, 4), (1.25, 18, -3.5), (2, 2, 2), False),
    ("mouth", (32, 8), (0, 21, -3.5), (1, 1, 1), False),
]
SLIME_GEL = [("cube", (0, 0), (-4, 16, -4), (8, 8, 8), False)]
SLIME_SIZES = {"slime": 4, "slime_2": 2, "slime_1": 1}
# The game draws the outer gel with the vanilla texture. A mark on the gel
# shows in the game only when the engine draws the gel with the baked texture.
SLIME_NOTE = "The marks on the gel show in the game only after the engine draws the gel with the baked texture."

# The magma cube, from MagmaCubeModel: eight thin layers of 8x1x8, cube0 (the
# top) to cube7 (the bottom), and a core of 4x4x4, inside_cube. Layers 0 to 3
# are at uv (0, 9i), and layers 4 to 7 at uv (32, 9i - 36). When the cube
# hops, the game moves layer i by -(4 - i) * squish * 1.7 pixels. The key
# "magma_cube_apart" draws it at size 4 with a squish of 0.6, so that the
# layers are apart.
MAGMA_CUBE_CUBES = [(f"cube{i}", (0, 9 * i) if i < 4 else (32, 9 * i - 36), (-4, 16 + i, -4), (8, 1, 8), False)
                    for i in range(8)] + [("inside_cube", (24, 40), (-2, 18, -2), (4, 4, 4), False)]
MAGMA_CUBE_SIZES = {"magma_cube": 4, "magma_cube_2": 2, "magma_cube_1": 1, "magma_cube_apart": 4}
MAGMA_CUBE_SQUISH = 0.6


def magma_cube_pivots(squish):
    """Return the pivots of the magma cube, with its layers moved apart by the squish."""
    pivots = {f"cube{i}": (0, -(4 - i) * squish * 1.7, 0) for i in range(8)}
    pivots["inside_cube"] = (0, 0, 0)
    return pivots



def child_pivot(parent, offset, angles=(0, 0, 0)):
    """Return the pivot of a child bone in the space of the model, as (x, y, z, rx, ry, rz).

    The child sits at the offset in the space of its parent, and turns by its
    own angles after the parent turns. The angles are in degrees.
    """
    parent_turn = render3d.part_rotation(parent[3:] if len(parent) > 3 else (0, 0, 0))
    child_turn = render3d.part_rotation(angles)
    where = tuple(parent[n] + parent_turn(offset)[n] for n in range(3))
    # The columns of the matrix of the two turns, one after the other.
    cols = [parent_turn(child_turn(e)) for e in ((1, 0, 0), (0, 1, 0), (0, 0, 1))]
    m = [[cols[c][r] for c in range(3)] for r in range(3)]
    # part_rotation turns around X, then Y, then Z, so the matrix is Rz Ry Rx.
    ry = math.asin(max(-1.0, min(1.0, -m[2][0])))
    rx = math.atan2(m[2][1], m[2][2])
    rz = math.atan2(m[1][0], m[0][0])
    return where + tuple(math.degrees(a) for a in (rx, ry, rz))


# The piglin, from AbstractPiglinModel on PlayerModel: a head of 10x8x8 with
# a snout and two tusks, ears on the head, and the player body. The ears,
# right_ear and left_ear, are children of the head, and turn out by 30
# degrees. The zombified piglin and the piglin brute have the same model.
# The outer layer (PIGLIN_OUTER) is 0.25 pixel larger than the body.
PIGLIN_PIVOTS = dict(PIVOTS, right_ear=(-4.5, -6, 0, 0, 0, 30), left_ear=(4.5, -6, 0, 0, 0, -30))
PIGLIN_CUBES = [
    ("head", (0, 0), (-5, -8, -4), (10, 8, 8), False),
    ("head", (31, 1), (-2, -4, -5), (4, 4, 1), False),
    ("head", (2, 4), (2, -2, -5), (1, 2, 1), False),
    ("head", (2, 0), (-3, -2, -5), (1, 2, 1), False),
    ("right_ear", (39, 6), (-1, 0, -2), (1, 5, 4), False),
    ("left_ear", (51, 6), (0, 0, -2), (1, 5, 4), False),
    ("body", (16, 16), (-4, 0, -2), (8, 12, 4), False),
    ("right_arm", (40, 16), (-3, -2, -2), (4, 12, 4), False),
    ("left_arm", (32, 48), (-1, -2, -2), (4, 12, 4), False),
    ("right_leg", (0, 16), (-2, 0, -2), (4, 12, 4), False),
    ("left_leg", (16, 48), (-2, 0, -2), (4, 12, 4), False),
]
PIGLIN_OUTER = [
    ("body", (16, 32), (-4, 0, -2), (8, 12, 4), False, 0.25),
    ("right_arm", (40, 32), (-3, -2, -2), (4, 12, 4), False, 0.25),
    ("left_arm", (48, 48), (-1, -2, -2), (4, 12, 4), False, 0.25),
    ("right_leg", (0, 32), (-2, 0, -2), (4, 12, 4), False, 0.25),
    ("left_leg", (0, 48), (-2, 0, -2), (4, 12, 4), False, 0.25),
]
# With a crossbow, the piglin holds its arms forward, as the pillager does.
PIGLIN_CROSSBOW_PIVOTS = dict(PIGLIN_PIVOTS, right_arm=PILLAGER_PIVOTS["right_arm"],
                              left_arm=PILLAGER_PIVOTS["left_arm"])

# The hoglin, from HoglinModel: a large body with a flat mane on its back, a
# head that tips down by 50 degrees, and four legs. The mane is a child of
# the body. The ears and the tusks (right_horn and left_horn) are children of
# the head. The zoglin has the same model. The texture is 128x64.
HOGLIN_HEAD = (0, 2, -12, 50, 0, 0)
HOGLIN_PIVOTS = {
    "body": (0, 7, 0), "mane": (0, -7, -7), "head": HOGLIN_HEAD,
    "right_ear": child_pivot(HOGLIN_HEAD, (-6, -2, -3), (0, 0, -40)),
    "left_ear": child_pivot(HOGLIN_HEAD, (6, -2, -3), (0, 0, 40)),
    "right_horn": child_pivot(HOGLIN_HEAD, (-7, 2, -12)),
    "left_horn": child_pivot(HOGLIN_HEAD, (7, 2, -12)),
    "right_front_leg": (-4, 10, -8.5), "left_front_leg": (4, 10, -8.5),
    "right_hind_leg": (-5, 13, 10), "left_hind_leg": (5, 13, 10),
}
HOGLIN_CUBES = [
    ("body", (1, 1), (-8, -7, -13), (16, 14, 26), False),
    ("mane", (90, 33), (0, 0, -9), (0, 10, 19), False),
    ("head", (61, 1), (-7, -3, -19), (14, 6, 19), False),
    ("right_ear", (1, 1), (-6, -1, -2), (6, 1, 4), False),
    ("left_ear", (1, 6), (0, -1, -2), (6, 1, 4), False),
    ("right_horn", (10, 13), (-1, -11, -1), (2, 11, 2), False),
    ("left_horn", (1, 13), (-1, -11, -1), (2, 11, 2), False),
    ("right_front_leg", (66, 42), (-3, 0, -3), (6, 14, 6), False),
    ("left_front_leg", (41, 42), (-3, 0, -3), (6, 14, 6), False),
    ("right_hind_leg", (21, 45), (-2.5, 0, -2.5), (5, 11, 5), False),
    ("left_hind_leg", (0, 45), (-2.5, 0, -2.5), (5, 11, 5), False),
]


def held_item(kind):
    """Return the cubes of a stand-in weapon in the right hand: a gold sword, a gold axe, or a crossbow.

    The previews do not draw held items. A stand-in shows where the weapon
    is. The sword and the axe point forward from the hand, as the arm hangs
    down. The crossbow lies along the arm, which points forward.
    """
    colors = {"gold": (246, 208, 61, 255), "dark_gold": (196, 150, 30, 255), "wood": (104, 78, 46, 255),
              "string": (220, 220, 220, 255), "iron": (150, 150, 155, 255)}
    # Each color is a texture of its own, of one color.
    images = {name: Image.new("RGBA", (32, 32), c) for name, c in colors.items()}

    def part(color, frm, size):
        return {"bone": "right_arm", "uv": (0, 0), "from": frm, "size": size, "inflate": 0.0, "mirror": False,
                "texture": images[color], "scale": 1.0}
    if kind == "sword":
        return [part("gold", (-0.5, 9, -11), (1, 1, 8)), part("dark_gold", (-1.5, 9, -4), (3, 1, 1)),
                part("wood", (-0.5, 9, -3), (1, 1, 3))]
    if kind == "axe":
        return [part("wood", (-0.5, 9, -10), (1, 1, 10)), part("gold", (-0.5, 6.5, -11), (1, 4, 3))]
    return [part("wood", (-0.5, 8, -1.5), (1, 6, 1)), part("wood", (-3.5, 12, -1.5), (7, 1, 1)),
            part("string", (-3, 11, -1), (6, 1, 0)), part("iron", (-0.5, 14, -1.5), (1, 1, 1))]



# The phantom, from PhantomModel: a body that tips up by 0.1 radians, and,
# as its children, a head, a tail in two parts, and two wings in two parts.
# The right wing mirrors the left wing. The texture is 64x64, and the eyes
# glow (phantom_eyes.png).
PHANTOM_BODY = (0, 0, 0, math.degrees(-0.1), 0, 0)
PHANTOM_TAIL_BASE = child_pivot(PHANTOM_BODY, (0, -2, 1))
PHANTOM_LEFT_WING = child_pivot(PHANTOM_BODY, (2, -2, -8), (0, 0, math.degrees(0.1)))
PHANTOM_RIGHT_WING = child_pivot(PHANTOM_BODY, (-3, -2, -8), (0, 0, math.degrees(-0.1)))
PHANTOM_PIVOTS = {
    "body": PHANTOM_BODY,
    "head": child_pivot(PHANTOM_BODY, (0, 1, -7), (math.degrees(0.2), 0, 0)),
    "tail_base": PHANTOM_TAIL_BASE,
    "tail_tip": child_pivot(PHANTOM_TAIL_BASE, (0, 0.5, 6)),
    "left_wing_base": PHANTOM_LEFT_WING,
    "left_wing_tip": child_pivot(PHANTOM_LEFT_WING, (6, 0, 0), (0, 0, math.degrees(0.1))),
    "right_wing_base": PHANTOM_RIGHT_WING,
    "right_wing_tip": child_pivot(PHANTOM_RIGHT_WING, (-6, 0, 0), (0, 0, math.degrees(-0.1))),
}
PHANTOM_CUBES = [
    ("head", (0, 0), (-4, -2, -5), (7, 3, 5), False),
    ("body", (0, 8), (-3, -2, -8), (5, 3, 9), False),
    ("tail_base", (3, 20), (-2, 0, 0), (3, 2, 6), False),
    ("tail_tip", (4, 29), (-1, 0, 0), (1, 1, 6), False),
    ("left_wing_base", (23, 12), (0, 0, 0), (6, 2, 9), False),
    ("left_wing_tip", (16, 24), (0, 0, 0), (13, 1, 9), False),
    ("right_wing_base", (23, 12), (-6, 0, 0), (6, 2, 9), True),
    ("right_wing_tip", (16, 24), (-13, 0, 0), (13, 1, 9), True),
]


# The ghast, from GhastModel: a body cube of 16, and nine tentacles, which
# are root bones. The lengths of the tentacles come from a random source with
# the seed 1660: 8, 13, 9, 11, 11, 10, 12, 9, and 12. The game draws the
# ghast 4.5 times larger. The texture is 128x64, with 2x2 pixels for each uv
# unit. The shooting face is a second texture.
GHAST_LENGTHS = (8, 13, 9, 11, 11, 10, 12, 9, 12)
GHAST_PIVOTS = {"body": (0, 17.6, 0)}
GHAST_PIVOTS.update({f"tentacle{i}": ((i % 3 - (i // 3 % 2) * 0.5 + 0.25 - 1) * 5, 24.6, (i // 3 - 1) * 5)
                     for i in range(9)})
GHAST_CUBES = [("body", (0, 0), (-8, -8, -8), (16, 16, 16), False)] + [
    (f"tentacle{i}", (0, 0), (-1, 0, -1), (2, GHAST_LENGTHS[i], 2), False) for i in range(9)]


# The blaze, from BlazeModel: a head, and twelve rods, part0 to part11, which
# are root bones. The rods turn round the body. Four rods turn at a radius of
# 9 at y -2, four at a radius of 7 at y 2, and four at a radius of 5 at y 11.
# The previews draw them at one moment of that turn.
def blaze_rod(i):
    ring = i // 4
    radius, y = ((9, -2), (7, 2), (5, 11))[ring]
    angle = math.radians(i % 4 * 90 + (45, 0, 22.5)[ring])
    return (math.cos(angle) * radius - 1, y, math.sin(angle) * radius - 1)


BLAZE_PIVOTS = {"head": (0, 0, 0)}
BLAZE_PIVOTS.update({f"part{i}": blaze_rod(i) for i in range(12)})
BLAZE_CUBES = [("head", (0, 0), (-4, -4, -4), (8, 8, 8), False)] + [
    (f"part{i}", (0, 16), (0, 0, 0), (2, 8, 2), False) for i in range(12)]


# The breeze, from BreezeModel. The body model (32x32) has the body, the rods
# with three rods in it, and the head, with a band of wind under the eyes.
# The wind model (128x128) has wind_body, wind_bottom, wind_mid, and
# wind_top, each a child of the one before it, with see-through shells of
# wind.
BREEZE_RODS = (0, 8, 0)
BREEZE_PIVOTS = {
    "body": (0, 0, 0), "rods": BREEZE_RODS, "head": (0, 4, 0),
    "rod_1": child_pivot(BREEZE_RODS, (2.5981, -3, 1.5), (math.degrees(-2.7489), math.degrees(-1.0472),
                                                          math.degrees(3.1416))),
    "rod_2": child_pivot(BREEZE_RODS, (-2.5981, -3, 1.5), (math.degrees(-2.7489), math.degrees(1.0472),
                                                           math.degrees(3.1416))),
    "rod_3": child_pivot(BREEZE_RODS, (0, -3, -3), (math.degrees(0.3927), 0, 0)),
    "wind_body": (0, 0, 0), "wind_bottom": (0, 24, 0), "wind_mid": (0, 17, 0), "wind_top": (0, 11, 0),
}
BREEZE_CUBES = [
    ("head", (0, 0), (-4, -8, -4), (8, 8, 8), False),
    ("head", (4, 24), (-5, -5, -4.2), (10, 3, 4), False),
] + [(f"rod_{i}", (0, 17), (-1, 0, -3), (2, 8, 2), False) for i in (1, 2, 3)]
BREEZE_WIND = [
    ("wind_bottom", (1, 83), (-2.5, -7, -2.5), (5, 7, 5), False),
    ("wind_mid", (74, 28), (-6, -6, -6), (12, 6, 12), False),
    ("wind_mid", (78, 32), (-4, -6, -4), (8, 6, 8), False),
    ("wind_mid", (49, 71), (-2.5, -6, -2.5), (5, 6, 5), False),
    ("wind_top", (0, 0), (-9, -8, -9), (18, 8, 18), False),
    ("wind_top", (6, 6), (-6, -8, -6), (12, 8, 12), False),
    ("wind_top", (105, 57), (-2.5, -8, -2.5), (5, 8, 5), False),
]


# The guardian, from GuardianModel. The head is the root bone: a core with
# plates round it. The twelve spikes, the eye, and the tail are children of
# the head, and each part of the tail is a child of the one before it. The
# spikes come out of the edges of the body, as at rest.
GUARDIAN_SPIKES = (
    (0, -8, 8, 1.75, 0, 0), (0, -8, -8, 0.25, 0, 0), (8, -8, 0, 0, 0, 0.25), (-8, -8, 0, 0, 0, 1.75),
    (-8, 0, -8, 0.5, 0.25, 0), (8, 0, -8, 0.5, 1.75, 0), (8, 0, 8, 0.5, 1.25, 0), (-8, 0, 8, 0.5, 0.75, 0),
    (0, 8, 8, 1.25, 0, 0), (0, 8, -8, 0.75, 0, 0), (8, 8, 0, 0, 0, 0.75), (-8, 8, 0, 0, 0, 1.25),
)
GUARDIAN_PIVOTS = {"head": (0, 0, 0), "eye": (0, 0, -8.25), "tail0": (0, 0, 0), "tail1": (-1.5, 0.5, 14),
                   "tail2": (-1, 1, 20)}
GUARDIAN_PIVOTS.update({f"spike{i}": (x, 16 + y, z, rx * 180, ry * 180, rz * 180)
                        for i, (x, y, z, rx, ry, rz) in enumerate(GUARDIAN_SPIKES)})
GUARDIAN_CUBES = [
    ("head", (0, 0), (-6, 10, -8), (12, 12, 16), False),
    ("head", (0, 28), (-8, 10, -6), (2, 12, 12), False),
    ("head", (0, 28), (6, 10, -6), (2, 12, 12), True),
    ("head", (16, 40), (-6, 8, -6), (12, 2, 12), False),
    ("head", (16, 40), (-6, 22, -6), (12, 2, 12), False),
    ("eye", (8, 0), (-1, 15, 0), (2, 2, 1), False),
    ("tail0", (40, 0), (-2, 14, 7), (4, 4, 8), False),
    ("tail1", (0, 54), (0, 14, 0), (3, 3, 7), False),
    ("tail2", (41, 32), (0, 14, 0), (2, 2, 6), False),
    ("tail2", (25, 19), (1, 10.5, 3), (1, 9, 9), False),
] + [(f"spike{i}", (0, 0), (-1, -4.5, -1), (2, 9, 2), False) for i in range(12)]

# The camel husk, from AdultCamelModel, the model of the adult camel. The
# hump, the tail, and the head are children of the body. The head has three
# cubes: the low neck, the high neck, and the snout. The ears are children
# of the head. The legs are children of the root. The model stands at rest.
CAMEL_BODY = (0, 4, 9.5)
CAMEL_HEAD = child_pivot(CAMEL_BODY, (0, -3, -19.5))
CAMEL_HUSK_PIVOTS = {
    "body": CAMEL_BODY, "hump": child_pivot(CAMEL_BODY, (0, -12, -10)),
    "tail": child_pivot(CAMEL_BODY, (0, -9, 3.5)), "head": CAMEL_HEAD,
    "left_ear": child_pivot(CAMEL_HEAD, (2.5, -21, -9.5)), "right_ear": child_pivot(CAMEL_HEAD, (-2.5, -21, -9.5)),
    "left_hind_leg": (4.9, 1, 9.5), "right_hind_leg": (-4.9, 1, 9.5),
    "left_front_leg": (4.9, 1, -10.5), "right_front_leg": (-4.9, 1, -10.5),
}
CAMEL_HUSK_CUBES = [
    ("body", (0, 25), (-7.5, -12, -23.5), (15, 12, 27), False),
    ("hump", (74, 0), (-4.5, -5, -5.5), (9, 5, 11), False),
    ("tail", (122, 0), (-1.5, 0, 0), (3, 14, 0), False),
    ("head", (60, 24), (-3.5, -7, -15), (7, 8, 19), False),
    ("head", (21, 0), (-3.5, -21, -15), (7, 14, 7), False),
    ("head", (50, 0), (-2.5, -21, -21), (5, 5, 6), False),
    ("left_ear", (45, 0), (-0.5, 0.5, -1), (3, 1, 2), False),
    ("right_ear", (67, 0), (-2.5, 0.5, -1), (3, 1, 2), False),
] + [(leg, uv, (-2.5, 2, -2.5), (5, 21, 5), False)
     for leg, uv in (("left_hind_leg", (58, 16)), ("right_hind_leg", (94, 16)),
                     ("left_front_leg", (0, 0)), ("right_front_leg", (0, 26)))]
# The zombie horse and the skeleton horse, from AbstractEquineModel, at rest.
# The texture is 64x64. head_parts holds the neck, and turns down by 30
# degrees. The head, the mane, and the upper mouth are children of head_parts
# with no offset, and the ears are children of the head. The tail is a child
# of the body, and turns by 30 degrees. The four legs use the same pixels;
# the left legs are mirrored. The undead horses are not scaled up, as the
# horse is.
EQUINE_BODY = (0, 11, 5)
EQUINE_HEAD = (0, 4, -12, 30, 0, 0)
EQUINE_PIVOTS = {
    "body": EQUINE_BODY, "tail": child_pivot(EQUINE_BODY, (0, -5, 2), (30, 0, 0)),
    "head_parts": EQUINE_HEAD, "head": EQUINE_HEAD, "mane": EQUINE_HEAD, "upper_mouth": EQUINE_HEAD,
    "left_ear": EQUINE_HEAD, "right_ear": EQUINE_HEAD,
    "left_hind_leg": (4, 14, 7), "right_hind_leg": (-4, 14, 7),
    "left_front_leg": (4, 14, -10), "right_front_leg": (-4, 14, -10),
}
EQUINE_CUBES = [
    ("body", (0, 32), (-5, -8, -17), (10, 10, 22), False),
    ("tail", (42, 36), (-1.5, 0, 0), (3, 14, 4), False),
    ("head_parts", (0, 35), (-2.05, -6, -2), (4, 12, 7), False),
    ("head", (0, 13), (-3, -11, -2), (6, 5, 7), False),
    ("mane", (56, 36), (-1, -11, 5.01), (2, 16, 2), False),
    ("upper_mouth", (0, 25), (-2, -11, -7), (4, 5, 5), False),
    ("left_ear", (19, 16), (0.55, -13, 4), (2, 3, 1), False),
    ("right_ear", (19, 16), (-2.55, -13, 4), (2, 3, 1), False),
    ("left_hind_leg", (48, 21), (-3, -1.01, -1), (4, 11, 4), True),
    ("right_hind_leg", (48, 21), (-1, -1.01, -1), (4, 11, 4), False),
    ("left_front_leg", (48, 21), (-3, -1.01, -1.9), (4, 11, 4), True),
    ("right_front_leg", (48, 21), (-1, -1.01, -1.9), (4, 11, 4), False),
]
EQUINE_FRAME, EQUINE_CLOSEUP = (24, 22, 48, 46), ((48, 46), (0, 1))

# The zombie nautilus, from NautilusModel. The shell and the body are children
# of the bone root. The three parts of the mouth, upper_mouth, inner_mouth,
# and lower_mouth, are children of the body. Their texture is a ring of
# tentacles. The mouth is at the +z end, and the coil of the shell is at the
# -z end. The warm variant (ZombieNautilusCoralModel) adds flat corals on the
# shell, children of the bone corals. The corals are not a region.
NAUTILUS_ROOT = (0, 29, -6)
NAUTILUS_SHELL = child_pivot(NAUTILUS_ROOT, (0, -13, 5))
NAUTILUS_BODY = child_pivot(NAUTILUS_ROOT, (0, -8.5, 12.3))
ZOMBIE_NAUTILUS_PIVOTS = {
    "shell": NAUTILUS_SHELL, "body": NAUTILUS_BODY,
    "upper_mouth": child_pivot(NAUTILUS_BODY, (0, -2.51, 7)),
    "inner_mouth": child_pivot(NAUTILUS_BODY, (0, -0.51, 7.5)),
    "lower_mouth": child_pivot(NAUTILUS_BODY, (0, 1.49, 7)),
}
ZOMBIE_NAUTILUS_CUBES = [
    ("shell", (0, 0), (-7, -10, -7), (14, 10, 16), False),
    ("shell", (0, 26), (-7, 0, -7), (14, 8, 20), False),
    ("shell", (48, 26), (-7, 0, 6), (14, 8, 0), False),
    ("body", (0, 54), (-5, -4.51, -3), (10, 8, 14), False),
    ("body", (0, 76), (-5, -4.51, 7), (10, 8, 0), False),
    ("upper_mouth", (54, 54), (-5, -2, 0), (10, 4, 4), False),
    ("inner_mouth", (54, 70), (-3, -2, -0.5), (6, 4, 4), False),
    ("lower_mouth", (54, 62), (-5, -1.98, 0), (10, 4, 4), False),
]
NAUTILUS_CORALS = child_pivot(NAUTILUS_SHELL, (8, 4.5, -8))
NAUTILUS_YELLOW = child_pivot(NAUTILUS_CORALS, (0, -11, 11))
NAUTILUS_PINK = child_pivot(NAUTILUS_CORALS, (-12.5, -18, 11))
NAUTILUS_BLUE = child_pivot(NAUTILUS_CORALS, (-14, 0, 5.5))
ZOMBIE_NAUTILUS_WARM_PIVOTS = dict(
    ZOMBIE_NAUTILUS_PIVOTS, pink_coral=NAUTILUS_PINK,
    yellow_coral_second=child_pivot(NAUTILUS_YELLOW, (0, 0, 2), (0, -45, 0)),
    yellow_coral_first=child_pivot(NAUTILUS_YELLOW, (0, 0, 0), (0, 45, 0)),
    pink_coral_second=child_pivot(NAUTILUS_PINK, (-1.5, 4.5, 4), (0, 0, 90)),
    blue_second=child_pivot(NAUTILUS_BLUE, (0, 0, -2), (0, 45, 0)),
    blue_first=child_pivot(NAUTILUS_BLUE, (0, 0, 0), (0, -45, 0)),
    red_coral_second=child_pivot(NAUTILUS_CORALS, (-0.5, -1, 1.5), (0, -47.5, 0)),
    red_coral_first=child_pivot(NAUTILUS_CORALS, (0, 0, 0), (0, 45, 0)),
)
ZOMBIE_NAUTILUS_WARM_CUBES = ZOMBIE_NAUTILUS_CUBES + [
    ("yellow_coral_second", (0, 85), (-4.5, -3.5, 0), (6, 8, 0), False),
    ("yellow_coral_first", (0, 85), (-4.5, -3.5, 0), (6, 8, 0), False),
    ("pink_coral", (-8, 94), (-4.5, 4.5, 0), (6, 0, 8), False),
    ("pink_coral_second", (-8, 94), (-3, 0, -4), (6, 0, 8), False),
    ("blue_second", (0, 102), (-3.5, -5.5, 0), (5, 10, 0), False),
    ("blue_first", (0, 102), (-3.5, -5.5, 0), (5, 10, 0), False),
    ("red_coral_second", (0, 112), (-2.5, -5.5, 0), (4, 10, 0), False),
    ("red_coral_first", (0, 112), (-4.5, -5.5, 0), (6, 10, 0), False),
]
ZOMBIE_NAUTILUS_FRAME, ZOMBIE_NAUTILUS_CLOSEUP = (22, 0, 44, 32), ((44, 32), (0, 15))

# The silverfish, from SilverfishModel: seven segments in a row, from the head
# (segment0) at the front (-z) to the tip of the tail (segment6). Each segment
# stands on the ground at y 24. The three layers are larger than the
# segments in them, and most of their pixels are clear: the opaque pixels are
# bristles. layer0 is round segment2, layer1 round segment4, and layer2 round
# segment1. The previews move the model 4 pixels to the front, so that its
# middle is at z 0 and the views show all of it.
SILVERFISH_SIZES = [(3, 2, 2), (4, 3, 2), (6, 4, 3), (3, 3, 3), (2, 2, 3), (2, 1, 2), (1, 1, 2)]
SILVERFISH_UVS = [(0, 0), (0, 4), (0, 9), (0, 16), (0, 22), (11, 0), (13, 4)]
SILVERFISH_Z = [z - 4 for z in (-3.5, -1.5, 1, 4, 7, 9.5, 11.5)]
SILVERFISH_PIVOTS = dict(
    {f"segment{i}": (0, 24 - SILVERFISH_SIZES[i][1], SILVERFISH_Z[i]) for i in range(7)},
    layer0=(0, 16, SILVERFISH_Z[2]), layer1=(0, 20, SILVERFISH_Z[4]), layer2=(0, 19, SILVERFISH_Z[1]))
SILVERFISH_CUBES = [(f"segment{i}", SILVERFISH_UVS[i], (-w / 2, 0, -d / 2), (w, h, d), False)
                    for i, (w, h, d) in enumerate(SILVERFISH_SIZES)] + [
    ("layer0", (20, 0), (-5, 0, -1.5), (10, 8, 3), False),
    ("layer1", (20, 11), (-3, 0, -1.5), (6, 4, 3), False),
    ("layer2", (20, 18), (-3, 0, -1), (6, 5, 2), False),
]
SILVERFISH_FRAME, SILVERFISH_CLOSEUP = (30, -38, 60, 44), ((60, 84), (0, 48))

# The shulker, from ShulkerModel: the lid, the base, and the head. The
# previews draw the lid open, as when the shulker shoots: the lid moves up by
# 16 pixels, so that the head shows over the base.
SHULKER_PIVOTS = {"lid": (0, 8, 0), "base": (0, 24, 0), "head": (0, 12, 0)}
SHULKER_CUBES = [
    ("lid", (0, 0), (-8, -16, -8), (16, 12, 16), False),
    ("base", (0, 28), (-8, -8, -8), (16, 8, 16), False),
    ("head", (0, 52), (-3, 0, -3), (6, 6, 6), False),
]
SHULKER_FRAME, SHULKER_CLOSEUP = (18, 14, 36, 44), ((38, 48), (0, 8))

# The ravager, from RavagerModel. The head is a child of the neck, and the
# horns and the mouth are children of the head. The body has two cubes and
# turns by 90 degrees round x, so the back face of each cube is the back of
# the animal, and its front face is the belly. The legs are on the root.
RAVAGER_NECK = (0, -7, 5.5)
RAVAGER_HEAD = child_pivot(RAVAGER_NECK, (0, 16, -17))
RAVAGER_PIVOTS = {
    "neck": RAVAGER_NECK, "head": RAVAGER_HEAD,
    "right_horn": child_pivot(RAVAGER_HEAD, (-10, -14, -8), (63, 0, 0)),
    "left_horn": child_pivot(RAVAGER_HEAD, (8, -14, -8), (63, 0, 0)),
    "mouth": child_pivot(RAVAGER_HEAD, (0, -2, 2)),
    "body": (0, 1, 2, 90, 0, 0),
    "right_hind_leg": (-8, -13, 18), "left_hind_leg": (8, -13, 18),
    "right_front_leg": (-8, -13, -5), "left_front_leg": (8, -13, -5),
}
RAVAGER_CUBES = [
    ("neck", (68, 73), (-5, -1, -18), (10, 10, 18), False),
    ("head", (0, 0), (-8, -20, -14), (16, 20, 16), False),
    ("head", (0, 0), (-2, -6, -18), (4, 8, 4), False),
    ("right_horn", (74, 55), (0, -14, -2), (2, 14, 4), False),
    ("left_horn", (74, 55), (0, -14, -2), (2, 14, 4), True),
    ("mouth", (0, 36), (-8, 0, -16), (16, 3, 16), False),
    ("body", (0, 55), (-7, -10, -7), (14, 16, 20), False),
    ("body", (0, 91), (-6, 6, -7), (12, 13, 18), False),
    ("right_hind_leg", (96, 0), (-4, 0, -4), (8, 37, 8), False),
    ("left_hind_leg", (96, 0), (-4, 0, -4), (8, 37, 8), True),
    ("right_front_leg", (64, 0), (-4, 0, -4), (8, 37, 8), False),
    ("left_front_leg", (64, 0), (-4, 0, -4), (8, 37, 8), True),
]
RAVAGER_FRAME, RAVAGER_CLOSEUP = (32, 23, 64, 56), ((66, 80), (0, -2))

# The creaking, from CreakingModel. The bone root holds upper_body and the two
# legs. upper_body holds the head, the body, and the two arms. The head has
# a block, a crown, and two flat branches, one on each side. The body has two
# cubes, side by side. Each arm and each leg has more than one cube. The feet
# are flat planes. The model is not the same on the two sides.
CREAKING_ROOT = (0, 24, 0)
CREAKING_UPPER = child_pivot(CREAKING_ROOT, (-1, -19, 0))
CREAKING_PIVOTS = {
    "root": CREAKING_ROOT, "upper_body": CREAKING_UPPER,
    "head": child_pivot(CREAKING_UPPER, (-3, -11, 0)), "body": child_pivot(CREAKING_UPPER, (0, -7, 1)),
    "right_arm": child_pivot(CREAKING_UPPER, (-7, -9.5, 1.5)), "left_arm": child_pivot(CREAKING_UPPER, (6, -9, 0.5)),
    "left_leg": child_pivot(CREAKING_ROOT, (1.5, -16, 0.5)), "right_leg": child_pivot(CREAKING_ROOT, (-1, -17.5, 0.5)),
}
CREAKING_CUBES = [
    ("head", (0, 0), (-3, -10, -3), (6, 10, 6), False),
    ("head", (28, 31), (-3, -13, -3), (6, 3, 6), False),
    ("head", (12, 40), (3, -13, 0), (9, 14, 0), False),
    ("head", (34, 12), (-12, -14, 0), (9, 14, 0), False),
    ("body", (0, 16), (0, -3, -3), (6, 13, 5), False),
    ("body", (24, 0), (-6, -4, -3), (6, 7, 5), False),
    ("right_arm", (22, 13), (-2, -1.5, -1.5), (3, 21, 3), False),
    ("right_arm", (46, 0), (-2, 19.5, -1.5), (3, 4, 3), False),
    ("left_arm", (30, 40), (0, -1, -1.5), (3, 16, 3), False),
    ("left_arm", (52, 12), (0, -5, -1.5), (3, 4, 3), False),
    ("left_arm", (52, 19), (0, 15, -1.5), (3, 4, 3), False),
    ("left_leg", (42, 40), (-1.5, 0, -1.5), (3, 16, 3), False),
    ("left_leg", (45, 55), (-1.5, 15.7, -4.5), (5, 0, 9), False),
    ("right_leg", (0, 34), (-3, -1.5, -1.5), (3, 19, 3), False),
    ("right_leg", (45, 46), (-5, 17.2, -4.5), (5, 0, 9), False),
    ("right_leg", (12, 34), (-3, -4.5, -1.5), (3, 3, 3), False),
]
CREAKING_FRAME, CREAKING_CLOSEUP = (18, 23, 36, 50), ((40, 54), (0, 2))

# The wolf, from AdultWolfModel. The bones head and tail are empty, and their
# children real_head and real_tail have no offset, so the previews put the
# cubes on head and tail. The body (the back half) and upper_body (the mane)
# turn by 90 degrees round x, so the back face of each cube is the back of
# the wolf, and its front face is the belly. The right legs are mirrored.
# WolfModel sets the angle of the tail: 36 degrees for a wild wolf, 88
# degrees for an angry wolf, and 99 degrees for a tame wolf with full health.
# The previews draw the wolf 2 times larger, so the frames are 2 times larger.
def wolf_pivots(tail_angle):
    return {
        "head": (-1, 13.5, -7), "body": (0, 14, 2, 90, 0, 0), "upper_body": (-1, 14, -3, 90, 0, 0),
        "right_hind_leg": (-2.5, 16, 7), "left_hind_leg": (0.5, 16, 7),
        "right_front_leg": (-2.5, 16, -4), "left_front_leg": (0.5, 16, -4),
        "tail": (-1, 12, 8, tail_angle, 0, 0),
    }


WOLF_CUBES = [
    ("head", (0, 0), (-2, -3, -2), (6, 6, 4), False),
    ("head", (16, 14), (-2, -5, 0), (2, 2, 1), False),
    ("head", (16, 14), (2, -5, 0), (2, 2, 1), False),
    ("head", (0, 10), (-0.5, -0.001, -5), (3, 3, 4), False),
    ("body", (18, 14), (-3, -2, -3), (6, 9, 6), False),
    ("upper_body", (21, 0), (-3, -3, -3), (8, 6, 7), False),
    ("right_hind_leg", (0, 18), (0, 0, -1), (2, 8, 2), True),
    ("left_hind_leg", (0, 18), (0, 0, -1), (2, 8, 2), False),
    ("right_front_leg", (0, 18), (0, 0, -1), (2, 8, 2), True),
    ("left_front_leg", (0, 18), (0, 0, -1), (2, 8, 2), False),
    ("tail", (9, 18), (0, 0, -1), (2, 8, 2), False),
]
WOLF_FRAME, WOLF_CLOSEUP = (34, -15, 68, 34), ((68, 40), (0, 32))
WOLF_LOOKS = {"wolf": 36, "wolf_tame": 99, "wolf_angry": 88, **{"wolf_" + v: 36 for v in WOLF_VARIANTS}}

# The polar bear, from PolarBearModel. The head holds the head, the mouth
# (the snout), and the two ears. The body has two cubes and turns by 90
# degrees round x, so the back face of each cube is the back of the bear,
# and its front face is the belly. The game scales the whole mesh by 1.2.
# The previews draw it at 1 times its size: the scale does not change the
# texture or the shares of the render.
POLAR_BEAR_PIVOTS = {
    "head": (0, 10, -16), "body": (-2, 9, 12, 90, 0, 0),
    "right_hind_leg": (-4.5, 14, 6), "left_hind_leg": (4.5, 14, 6),
    "right_front_leg": (-3.5, 14, -8), "left_front_leg": (3.5, 14, -8),
}
POLAR_BEAR_CUBES = [
    ("head", (0, 0), (-3.5, -3, -3), (7, 7, 7), False),
    ("head", (0, 44), (-2.5, 1, -6), (5, 3, 3), False),
    ("head", (26, 0), (-4.5, -4, -1), (2, 2, 1), False),
    ("head", (26, 0), (2.5, -4, -1), (2, 2, 1), True),
    ("body", (0, 19), (-5, -13, -7), (14, 14, 11), False),
    ("body", (39, 0), (-4, -25, -7), (12, 12, 10), False),
    ("right_hind_leg", (50, 22), (-2, 0, -2), (4, 10, 8), False),
    ("left_hind_leg", (50, 22), (-2, 0, -2), (4, 10, 8), False),
    ("right_front_leg", (50, 40), (-2, 0, -2), (4, 10, 6), False),
    ("left_front_leg", (50, 40), (-2, 0, -2), (4, 10, 6), False),
]
POLAR_BEAR_FRAME, POLAR_BEAR_CLOSEUP = (24, -1, 48, 26), ((50, 28), (0, 14))

# The bee, from AdultBeeModel, in its pose in flight: the legs turn by 45
# degrees round x, and the wings are flat. The bone "bone" holds the body,
# the wings, and the legs. The body holds the stinger and the two antennae.
# The wings and the legs are flat planes. The left wing is mirrored. The
# previews draw the bee 3 times larger, so the frames are 3 times larger.
BEE_BONE = (0, 19, 0)
BEE_PIVOTS = {
    "bone": BEE_BONE, "body": BEE_BONE, "stinger": BEE_BONE,
    "left_antenna": child_pivot(BEE_BONE, (0, -2, -5)), "right_antenna": child_pivot(BEE_BONE, (0, -2, -5)),
    "right_wing": child_pivot(BEE_BONE, (-1.5, -4, -3), (0, -15, 0)),
    "left_wing": child_pivot(BEE_BONE, (1.5, -4, -3), (0, 15, 0)),
    "front_legs": child_pivot(BEE_BONE, (1.5, 3, -2), (45, 0, 0)),
    "middle_legs": child_pivot(BEE_BONE, (1.5, 3, 0), (45, 0, 0)),
    "back_legs": child_pivot(BEE_BONE, (1.5, 3, 2), (45, 0, 0)),
}
BEE_CUBES = [
    ("body", (0, 0), (-3.5, -4, -5), (7, 7, 10), False),
    ("stinger", (26, 7), (0, -1, 5), (0, 1, 2), False),
    ("left_antenna", (2, 0), (1.5, -2, -3), (1, 2, 3), False),
    ("right_antenna", (2, 3), (-2.5, -2, -3), (1, 2, 3), False),
    ("right_wing", (0, 18), (-9, 0, 0), (9, 0, 6), False),
    ("left_wing", (0, 18), (0, 0, 0), (9, 0, 6), True),
    ("front_legs", (26, 1), (-5, 0, 0), (7, 2, 0), False),
    ("middle_legs", (26, 3), (-5, 0, 0), (7, 2, 0), False),
    ("back_legs", (26, 5), (-5, 0, 0), (7, 2, 0), False),
]
BEE_FRAME, BEE_CLOSEUP = (36, -30, 72, 50), ((80, 72), (0, 44))

# The goat, from GoatModel. The head holds the ears and the beard, and its
# children: the two horns and "nose", the long head box, which turns by 55
# degrees round x. The body has two cubes: the long back half and the big,
# shaggy front half. Each leg has its own pixels. The hind legs are short.
GOAT_HEAD = (1, 14, 0)
GOAT_PIVOTS = {
    "head": GOAT_HEAD, "left_horn": GOAT_HEAD, "right_horn": GOAT_HEAD,
    "nose": child_pivot(GOAT_HEAD, (0, -8, -8), (55, 0, 0)),
    "body": (0, 24, 0),
    "left_hind_leg": (1, 14, 4), "right_hind_leg": (-3, 14, 4),
    "left_front_leg": (1, 14, -6), "right_front_leg": (-3, 14, -6),
}
GOAT_CUBES = [
    ("head", (2, 61), (-6, -11, -10), (3, 2, 1), False),
    ("head", (2, 61), (2, -11, -10), (3, 2, 1), True),
    ("head", (23, 52), (-0.5, -3, -14), (0, 7, 5), False),
    ("left_horn", (12, 55), (-0.01, -16, -10), (2, 7, 2), False),
    ("right_horn", (12, 55), (-2.99, -16, -10), (2, 7, 2), False),
    ("nose", (34, 46), (-3, -4, -8), (5, 7, 10), False),
    ("body", (1, 1), (-4, -17, -7), (9, 11, 16), False),
    ("body", (0, 28), (-5, -18, -8), (11, 14, 11), False),
    ("left_hind_leg", (36, 29), (0, 4, 0), (3, 6, 3), False),
    ("right_hind_leg", (49, 29), (0, 4, 0), (3, 6, 3), False),
    ("left_front_leg", (49, 2), (0, 0, 0), (3, 10, 3), False),
    ("right_front_leg", (35, 2), (0, 0, 0), (3, 10, 3), False),
]
GOAT_FRAME, GOAT_CLOSEUP = (24, 4, 48, 30), ((50, 34), (0, 11))

# The dolphin, from DolphinModel. The body holds the back fin, the two side
# fins, the tail, and the head. The tail holds the tail fin, and the head
# holds the nose (the snout). The back fin and the side fins turn, and the
# tail turns down a little.
DOLPHIN_BODY = (0, 22, -5)
DOLPHIN_TAIL = child_pivot(DOLPHIN_BODY, (0, -2.5, 11), (-6, 0, 0))
DOLPHIN_HEAD = child_pivot(DOLPHIN_BODY, (0, -4, -3))
DOLPHIN_PIVOTS = {
    "body": DOLPHIN_BODY, "back_fin": child_pivot(DOLPHIN_BODY, (0, 0, 0), (60, 0, 0)),
    "left_fin": child_pivot(DOLPHIN_BODY, (2, -2, 4), (60, 0, 120)),
    "right_fin": child_pivot(DOLPHIN_BODY, (-2, -2, 4), (60, 0, -120)),
    "tail": DOLPHIN_TAIL, "tail_fin": child_pivot(DOLPHIN_TAIL, (0, 0, 9)),
    "head": DOLPHIN_HEAD, "nose": DOLPHIN_HEAD,
}
DOLPHIN_CUBES = [
    ("body", (22, 0), (-4, -7, 0), (8, 7, 13), False),
    ("back_fin", (51, 0), (-0.5, 0, 8), (1, 4, 5), False),
    ("left_fin", (48, 20), (-0.5, -4, 0), (1, 4, 7), True),
    ("right_fin", (48, 20), (-0.5, -4, 0), (1, 4, 7), False),
    ("tail", (0, 19), (-2, -2.5, 0), (4, 5, 11), False),
    ("tail_fin", (19, 20), (-5, -0.5, 0), (10, 1, 6), False),
    ("head", (0, 0), (-4, -3, -3), (8, 7, 6), False),
    ("nose", (0, 13), (-1, 2, -7), (2, 2, 4), False),
]
DOLPHIN_FRAME, DOLPHIN_CLOSEUP = (26, -8, 52, 22), ((54, 30), (0, 19))

# The panda, from PandaModel: the head (with the nose and the ears as boxes
# of the head), the body, which turns by 90 degrees round x, and four legs
# with the same pixels.
PANDA_PIVOTS = {
    "head": (0, 11.5, -17), "body": (0, 10, 0, 90, 0, 0),
    "right_hind_leg": (-5.5, 15, 9), "left_hind_leg": (5.5, 15, 9),
    "right_front_leg": (-5.5, 15, -9), "left_front_leg": (5.5, 15, -9),
}
PANDA_CUBES = [
    ("head", (0, 6), (-6.5, -5, -4), (13, 10, 9), False),
    ("head", (45, 16), (-3.5, 0, -6), (7, 5, 2), False),
    ("head", (52, 25), (3.5, -8, -1), (5, 4, 1), False),
    ("head", (52, 25), (-8.5, -8, -1), (5, 4, 1), False),
    ("body", (0, 25), (-9.5, -13, -6.5), (19, 26, 13), False),
    ("right_hind_leg", (40, 0), (-3, 0, -3), (6, 9, 6), False),
    ("left_hind_leg", (40, 0), (-3, 0, -3), (6, 9, 6), False),
    ("right_front_leg", (40, 0), (-3, 0, -3), (6, 9, 6), False),
    ("left_front_leg", (40, 0), (-3, 0, -3), (6, 9, 6), False),
]
PANDA_FRAME, PANDA_CLOSEUP = (26, 2, 52, 28), ((54, 32), (0, 12))
CAMEL_HUSK_FRAME, CAMEL_HUSK_CLOSEUP = (28, 27, 56, 56), ((56, 56), (0, 1))

# The llama, from LlamaModel: the head bone holds the snout, the neck, and
# the two ears. The body turns by 90 degrees round x. The four legs have the
# same pixels. The chests show only on a llama with a chest, so the previews
# do not draw them.
LLAMA_PIVOTS = {
    "head": (0, 7, -6), "body": (0, 5, 2, 90, 0, 0),
    "right_hind_leg": (-3.5, 10, 6), "left_hind_leg": (3.5, 10, 6),
    "right_front_leg": (-3.5, 10, -5), "left_front_leg": (3.5, 10, -5),
}
LLAMA_CUBES = [
    ("head", (0, 0), (-2, -14, -10), (4, 4, 9), False),
    ("head", (0, 14), (-4, -16, -6), (8, 18, 6), False),
    ("head", (17, 0), (-4, -19, -4), (3, 3, 2), False),
    ("head", (17, 0), (1, -19, -4), (3, 3, 2), False),
    ("body", (29, 0), (-6, -10, -7), (12, 18, 10), False),
    ("right_hind_leg", (29, 29), (-2, 0, -2), (4, 14, 4), False),
    ("left_hind_leg", (29, 29), (-2, 0, -2), (4, 14, 4), False),
    ("right_front_leg", (29, 29), (-2, 0, -2), (4, 14, 4), False),
    ("left_front_leg", (29, 29), (-2, 0, -2), (4, 14, 4), False),
]
LLAMA_FRAME, LLAMA_CLOSEUP = (26, 17, 52, 46), ((50, 48), (0, 3))

# The iron golem, from IronGolemModel: the head with the nose, the body, two
# long arms, and two legs. Each limb has its own pixels. The waist is 0.5
# pixel larger, so it is a wrap.
IRON_GOLEM_PIVOTS = {
    "head": (0, -7, -2), "body": (0, -7, 0), "right_arm": (0, -7, 0), "left_arm": (0, -7, 0),
    "right_leg": (-4, 11, 0), "left_leg": (5, 11, 0),
}
IRON_GOLEM_CUBES = [
    ("head", (0, 0), (-4, -12, -5.5), (8, 10, 8), False),
    ("head", (24, 0), (-1, -5, -7.5), (2, 4, 2), False),
    ("body", (0, 40), (-9, -2, -6), (18, 12, 11), False),
    ("right_arm", (60, 21), (-13, -2.5, -3), (4, 30, 6), False),
    ("left_arm", (60, 58), (9, -2.5, -3), (4, 30, 6), False),
    ("right_leg", (37, 0), (-3.5, -3, -3), (6, 16, 5), False),
    ("left_leg", (60, 0), (-3.5, -3, -3), (6, 16, 5), True),
]
IRON_GOLEM_WRAPS = [("body", (0, 70), (-4.5, 10, -3), (9, 5, 6), False, 0.5)]
IRON_GOLEM_FRAME, IRON_GOLEM_CLOSEUP = (30, 22, 60, 50), ((60, 54), (0, 2))

# Each Nether mob: the cubes, the pivots, the weapon, the wraps, the frame of
# the sheets (VIEW_X, VIEW_Y, VIEW_W, VIEW_H), the frame of the close-ups,
# and whether the sheets look down on it.
PIGLIN_FRAME, PIGLIN_CLOSEUP = (13, 11, 26, 37), ((30, 44), (0, 7))
HOGLIN_FRAME, HOGLIN_CLOSEUP = (36, 22, 72, 56), ((72, 56), (0, 6))
NETHER_LOOKS = {
    "zombified_piglin": (PIGLIN_CUBES, PIGLIN_PIVOTS, "sword", PIGLIN_OUTER, PIGLIN_FRAME, PIGLIN_CLOSEUP, False),
    "piglin": (PIGLIN_CUBES, PIGLIN_PIVOTS, "sword", PIGLIN_OUTER, PIGLIN_FRAME, PIGLIN_CLOSEUP, False),
    "piglin_crossbow": (PIGLIN_CUBES, PIGLIN_CROSSBOW_PIVOTS, "crossbow", PIGLIN_OUTER, PIGLIN_FRAME,
                        PIGLIN_CLOSEUP, False),
    "piglin_brute": (PIGLIN_CUBES, PIGLIN_PIVOTS, "axe", PIGLIN_OUTER, PIGLIN_FRAME, PIGLIN_CLOSEUP, False),
    "hoglin": (HOGLIN_CUBES, HOGLIN_PIVOTS, None, [], HOGLIN_FRAME, HOGLIN_CLOSEUP, True),
    "zoglin": (HOGLIN_CUBES, HOGLIN_PIVOTS, None, [], HOGLIN_FRAME, HOGLIN_CLOSEUP, True),
    "phantom": (PHANTOM_CUBES, PHANTOM_PIVOTS, None, [], (24, 12, 48, 24), ((48, 26), (0, -1)), True),
    "ghast": (GHAST_CUBES, GHAST_PIVOTS, None, [], (14, -6, 28, 34), ((30, 36), (0, 23)), False),
    "ghast_shooting": (GHAST_CUBES, GHAST_PIVOTS, None, [], (14, -6, 28, 34), ((30, 36), (0, 23)), False),
    "blaze": (BLAZE_CUBES, BLAZE_PIVOTS, None, [], (13, 8, 26, 32), ((28, 34), (0, 8)), False),
    "breeze": (BREEZE_CUBES, BREEZE_PIVOTS, None, [], (12, 7, 24, 33), ((26, 34), (0, 9)), False),
    "guardian": (GUARDIAN_CUBES, GUARDIAN_PIVOTS, None, [], (24, 6, 48, 44), ((50, 46), (0, 16)), False),
    "camel_husk": (CAMEL_HUSK_CUBES, CAMEL_HUSK_PIVOTS, None, [], CAMEL_HUSK_FRAME, CAMEL_HUSK_CLOSEUP, False),
    "zombie_horse": (EQUINE_CUBES, EQUINE_PIVOTS, None, [], EQUINE_FRAME, EQUINE_CLOSEUP, False),
    "skeleton_horse": (EQUINE_CUBES, EQUINE_PIVOTS, None, [], EQUINE_FRAME, EQUINE_CLOSEUP, False),
    "zombie_nautilus": (ZOMBIE_NAUTILUS_CUBES, ZOMBIE_NAUTILUS_PIVOTS, None, [], ZOMBIE_NAUTILUS_FRAME,
                        ZOMBIE_NAUTILUS_CLOSEUP, False),
    "zombie_nautilus_warm": (ZOMBIE_NAUTILUS_WARM_CUBES, ZOMBIE_NAUTILUS_WARM_PIVOTS, None, [], ZOMBIE_NAUTILUS_FRAME,
                             ZOMBIE_NAUTILUS_CLOSEUP, False),
    "silverfish": (SILVERFISH_CUBES, SILVERFISH_PIVOTS, None, [], SILVERFISH_FRAME, SILVERFISH_CLOSEUP, True),
    **{key: (SHULKER_CUBES, SHULKER_PIVOTS, None, [], SHULKER_FRAME, SHULKER_CLOSEUP, True)
       for key in ("shulker",) + tuple("shulker_" + c for c in SHULKER_COLORS)},
    "ravager": (RAVAGER_CUBES, RAVAGER_PIVOTS, None, [], RAVAGER_FRAME, RAVAGER_CLOSEUP, False),
    "creaking": (CREAKING_CUBES, CREAKING_PIVOTS, None, [], CREAKING_FRAME, CREAKING_CLOSEUP, False),
}
NETHER_LOOKS.update({key: (WOLF_CUBES, wolf_pivots(angle), None, [], WOLF_FRAME, WOLF_CLOSEUP, False)
                     for key, angle in WOLF_LOOKS.items()})
NETHER_LOOKS["polar_bear"] = (POLAR_BEAR_CUBES, POLAR_BEAR_PIVOTS, None, [], POLAR_BEAR_FRAME, POLAR_BEAR_CLOSEUP,
                              False)
NETHER_LOOKS.update({key: (BEE_CUBES, BEE_PIVOTS, None, [], BEE_FRAME, BEE_CLOSEUP, False) for key in BEE_TEXTURES})
NETHER_LOOKS["goat"] = (GOAT_CUBES, GOAT_PIVOTS, None, [], GOAT_FRAME, GOAT_CLOSEUP, False)
NETHER_LOOKS["dolphin"] = (DOLPHIN_CUBES, DOLPHIN_PIVOTS, None, [], DOLPHIN_FRAME, DOLPHIN_CLOSEUP, False)
NETHER_LOOKS.update({key: (PANDA_CUBES, PANDA_PIVOTS, None, [], PANDA_FRAME, PANDA_CLOSEUP, False)
                     for key in PANDA_TEXTURES})
NETHER_LOOKS.update({key: (LLAMA_CUBES, LLAMA_PIVOTS, None, [], LLAMA_FRAME, LLAMA_CLOSEUP, False)
                     for key in LLAMA_TEXTURES})
NETHER_LOOKS.update({key: (IRON_GOLEM_CUBES, IRON_GOLEM_PIVOTS, None, IRON_GOLEM_WRAPS, IRON_GOLEM_FRAME,
                            IRON_GOLEM_CLOSEUP, False) for key in ("iron_golem", "iron_golem_cracked")})
# The flyers are seen from below in the game, so their sheets look at them
# from above, from below, and from the side.
FLYER_VIEWS = [(-30, 35), (-30, -35), (-90, 5)]
EYES_PATHS = {"phantom": PHANTOM_EYES_PATH, "breeze": BREEZE_EYES_PATH, "creaking": CREAKING_EYES_PATH}

def grow(cube, k):
    """Return the cube k times larger, with the same texels. The previews draw the small endermite this way."""
    cube = dict(cube)
    cube["from"] = tuple(v * k for v in cube["from"])
    cube["size"] = tuple(v * k for v in cube["size"])
    cube["inflate"] = cube.get("inflate", 0.0) * k
    cube["uv"] = tuple(v * k for v in cube["uv"])
    cube["scale"] = cube.get("scale", 1.0) / k
    if "pivot" in cube:
        cube["pivot"] = tuple(v * k for v in cube["pivot"])
    return cube


def carried_block():
    """Return the cube of a grass block in the hands of the enderman.

    The previews draw it as a cube of 8 pixels, as the block layer does, in
    front of the body, where the ends of the arms hold it, turned by 45
    degrees.
    """
    top = find_zombie_texture("assets/minecraft/textures/block/grass_block_top.png").resize((8, 8))
    side = find_zombie_texture("assets/minecraft/textures/block/grass_block_side.png").resize((8, 8))
    dirt = find_zombie_texture("assets/minecraft/textures/block/dirt.png").resize((8, 8))
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    grass = (110, 160, 70, 255)
    for (u, v), face in (((8, 0), "top"), ((16, 0), "bottom"), ((0, 8), "side"), ((8, 8), "side"),
                         ((16, 8), "side"), ((24, 8), "side")):
        for y in range(8):
            for x in range(8):
                if face == "top":
                    g = top.getpixel((x, y))
                    c = tuple(int(g[i] * grass[i] / 255) for i in range(3)) + (255,)
                else:
                    c = (dirt if face == "bottom" else side).getpixel((x, y))
                    if face == "side" and y < 2:
                        c = grass
                im.putpixel((u + x, v + y), c)
    return [{"bone": "body", "uv": (0, 0), "from": (-4, 16, -18), "size": (8, 8, 8), "inflate": 0.0,
             "mirror": False, "texture": im, "scale": 1.0, "pivot": (0, 20, -14), "rotation": (20, 45, 0)}]


# The coat of the pillager: 0.5 pixel larger than the body, and 20 pixels
# long, so that it hangs over the legs.
PILLAGER_COAT = [("body", (0, 38), (-4, 0, -3), (8, 20, 6), False, 0.5)]

SKELETON_CUBES = ZOMBIE_CUBES[:2] + [
    ("right_arm", (40, 16), (-1, -2, -1), (2, 12, 2), False),
    ("left_arm", (40, 16), (-1, -2, -1), (2, 12, 2), True),
    ("right_leg", (0, 16), (-1, 0, -1), (2, 12, 2), False),
    ("left_leg", (0, 16), (-1, 0, -1), (2, 12, 2), True),
]

# The baby zombie has its own model (BabyZombieModel) and its own texture
# layout. The feet are at y 24, as for the adult.
BABY_PIVOTS = {
    "head": (0, 15.25, 0), "body": (0, 17.5, 0), "right_arm": (-3, 15.5, 0), "left_arm": (3, 15.5, 0),
    "right_leg": (-1, 20, 0), "left_leg": (1, 20, 0),
}
BABY_CUBES = [
    ("head", (3, 3), (-3, -6.25, -3), (6, 6, 6), False),
    ("body", (16, 16), (-2, -2.5, -1), (4, 5, 2), False),
    ("right_arm", (36, 16), (-1, -0.5, -1), (2, 5, 2), False),
    ("left_arm", (28, 16), (-1, -0.5, -1), (2, 5, 2), False),
    ("right_leg", (8, 16), (-1, 0, -1), (2, 4, 2), False),
    ("left_leg", (0, 16), (-1, 0, -1), (2, 4, 2), False),
]

# The area that a view shows, in model pixels: x from -VIEW_X, y from -VIEW_Y.
VIEW_X, VIEW_Y, VIEW_W, VIEW_H = 11, 11, 22, 37


def find_zombie_texture(path=ZOMBIE_PATH):
    """Return a vanilla zombie texture from a Minecraft jar of Loom.

    A path "tropical:<shape>:<pattern>:<base color>:<pattern color>" is a
    tropical fish: the base texture of the shape in the base color, with the
    pattern texture over it in the pattern color, as the game draws it.
    """
    if path.startswith("tropical:"):
        return tropical_texture(*path.split(":")[1:])
    # A texture of the mod, as the finch textures: the file in the resources.
    if path.startswith("assets/originofspawns/"):
        return Image.open(os.path.join(ROOT, "src/main/resources", path)).convert("RGBA")
    # Loom keeps the jars in the user cache, or in the cache of the project.
    caches = [os.path.expanduser("~/.gradle/caches/fabric-loom"), os.path.join(ROOT, ".gradle/loom-cache")]
    jars = sorted(j for c in caches for j in glob.glob(os.path.join(c, "**", "*.jar"), recursive=True))
    # The client jar is the most likely place. Look at it first.
    jars.sort(key=lambda p: "client" not in os.path.basename(p))
    for jar in jars:
        try:
            with zipfile.ZipFile(jar) as z:
                if path in z.namelist():
                    print("vanilla texture from", jar)
                    return Image.open(io.BytesIO(z.read(path))).convert("RGBA")
        except zipfile.BadZipFile:
            continue
    raise SystemExit("No Minecraft jar with the texture. Run ./gradlew build first.")


# The texture colors of the dyes, from DyeColor.
DYE_COLORS = {
    "white": "#F9FFFE", "orange": "#F9801D", "magenta": "#C74EBD", "light_blue": "#3AB3DA",
    "yellow": "#FED83D", "lime": "#80C71F", "pink": "#F38BAA", "gray": "#474F52", "light_gray": "#9D9D97",
    "cyan": "#169C9C", "purple": "#8932B8", "blue": "#3C44AA", "brown": "#835432", "green": "#5E7C16",
    "red": "#B02E26", "black": "#1D1D21",
}


def tropical_texture(shape, pattern, base, color):
    """Return the texture of a tropical fish of the shape (a or b), the pattern (1 to 6), and two dye colors."""
    root = "assets/minecraft/textures/entity/fish/tropical_" + shape

    def tinted(im, dye):
        r, g, b = (int(DYE_COLORS[dye][i:i + 2], 16) for i in (1, 3, 5))
        out = im.copy()
        out.putdata([(p[0] * r // 255, p[1] * g // 255, p[2] * b // 255, p[3]) for p in im.getdata()])
        return out

    im = tinted(find_zombie_texture(root + ".png"), base)
    im.alpha_composite(tinted(find_zombie_texture(root + "_pattern_" + pattern + ".png"), color))
    return im


def int32(n):
    n &= 0xFFFFFFFF
    return n - (1 << 32) if n & 0x80000000 else n


def java_string_hash(s):
    h = 0
    for c in s:
        h = int32(31 * h + ord(c))
    return h


def identifier_hash(identifier):
    """Return the Java hashCode of an Identifier, which the game uses as the seed."""
    namespace, path = identifier.split(":")
    return int32(31 * java_string_hash(namespace) + java_string_hash(path))


def spot_hash(x, y, seed):
    """Copy TextureBaker.hash, with Java int overflow."""
    h = seed
    h = int32(h * 31 + x)
    h = int32(h * 31 + y)
    h = int32(h ^ ((h & 0xFFFFFFFF) >> 16))
    h = int32(h * int32(0x85EBCA6B))
    h = int32(h ^ ((h & 0xFFFFFFFF) >> 13))
    h = int32(h * int32(0xC2B2AE35))
    h = int32(h ^ ((h & 0xFFFFFFFF) >> 16))
    return h


def rgb(hex_color):
    return tuple(int(hex_color[i:i + 2], 16) for i in (1, 3, 5))


def asset_file(identifier):
    namespace, path = identifier.split(":")
    return os.path.join(ASSETS, namespace, path)


IMAGES = {}


def image(identifier):
    if identifier not in IMAGES:
        IMAGES[identifier] = Image.open(asset_file(identifier)).convert("RGBA")
    return IMAGES[identifier]


# BabyLayout in the mod: each cube of the adult model, and the same cube of
# the baby model. Each is (u, v, width, height, depth, x, y, z): the box UV
# corner, the size, and the corner of the cube in its bone. The last value is
# True where the adult cube mirrors its texture and the baby cube does not.
BABY_PAIRS = [
    ("head", (0, 0, 8, 8, 8, -4, -8, -4), (3, 3, 6, 6, 6, -3, -6.25, -3), False),
    (None, (32, 0, 8, 8, 8, -4, -8, -4), (35, 3, 6, 6, 6, -3, -6.15, -3), False),
    ("body", (16, 16, 8, 12, 4, -4, 0, -2), (16, 16, 4, 5, 2, -2, -2.5, -1), False),
    ("right_arm", (40, 16, 4, 12, 4, -3, -2, -2), (36, 16, 2, 5, 2, -1, -0.5, -1), False),
    ("left_arm", (40, 16, 4, 12, 4, -1, -2, -2), (28, 16, 2, 5, 2, -1, -0.5, -1), True),
    ("right_leg", (0, 16, 4, 12, 4, -2, 0, -2), (8, 16, 2, 4, 2, -1, 0, -1), False),
    ("left_leg", (0, 16, 4, 12, 4, -2, 0, -2), (0, 16, 2, 4, 2, -1, 0, -1), True),
]
# The faces that change places in a mirrored cube: side 1 and side 2.
MIRRORED_FACE = (0, 1, 4, 3, 2, 5)


def cube_faces(c):
    """Return the box UV faces of a cube: top, bottom, side 1, front, side 2, back."""
    u, v, w, h, d = c[:5]
    return [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h),
            (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]


def copy_face(source, src, target, dst, scale, flip):
    """Copy one face to a face of another size, with the nearest pixel, like BabyLayout.copyFace."""
    to_w, to_h = dst[2] * scale, dst[3] * scale
    from_w, from_h = src[2] * scale, src[3] * scale
    for y in range(to_h):
        for x in range(to_w):
            fx = to_w - 1 - x if flip else x
            sx = src[0] * scale + int((fx + 0.5) * from_w / to_w)
            sy = src[1] * scale + int((y + 0.5) * from_h / to_h)
            tx, ty = dst[0] * scale + x, dst[1] * scale + y
            if sx < source.width and sy < source.height and tx < target.width and ty < target.height:
                target.putpixel((tx, ty), source.getpixel((sx, sy)))


def to_baby(adult):
    """Move an image in the adult layout to the baby layout, like BabyLayout.toBaby."""
    scale = max(adult.width // 64, 1)
    out = Image.new("RGBA", adult.size, (0, 0, 0, 0))
    for _, a, b, mirror in BABY_PAIRS:
        adult_faces, baby_faces = cube_faces(a), cube_faces(b)
        for face in range(6):
            src = adult_faces[MIRRORED_FACE[face] if mirror else face]
            copy_face(adult, src, out, baby_faces[face], scale, mirror)
    return out


def to_adult(baby):
    """Move an image in the baby layout to the adult layout, like BabyLayout.toAdult."""
    scale = max(baby.width // 64, 1)
    out = Image.new("RGBA", baby.size, (0, 0, 0, 0))
    for _, a, b, mirror in BABY_PAIRS:
        if mirror:
            continue
        for src, dst in zip(cube_faces(b), cube_faces(a)):
            copy_face(baby, src, out, dst, scale, False)
    return out


# BabyLayout.SPLIT_LIMBS in the mod: the right limb of the zombie layout, and
# the left limb of a model with split limbs, such as the drowned.
SPLIT_PAIRS = [
    ((40, 16, 4, 12, 4), (32, 48, 4, 12, 4)),
    ((0, 16, 4, 12, 4), (16, 48, 4, 12, 4)),
]


def to_split_limbs(image_in):
    """Copy the right limbs, mirrored, to the left limbs, like BabyLayout.toSplitLimbs."""
    scale = max(image_in.width // 64, 1)
    out = image_in.copy()
    for a, b in SPLIT_PAIRS:
        from_faces, to_faces = cube_faces(a), cube_faces(b)
        for face in range(6):
            copy_face(image_in, from_faces[MIRRORED_FACE[face]], out, to_faces[face], scale, True)
    return out


SPLIT_IMAGES = {}


def split_image(identifier):
    if identifier not in SPLIT_IMAGES:
        SPLIT_IMAGES[identifier] = to_split_limbs(image(identifier))
    return SPLIT_IMAGES[identifier]


# The look of the current species: True for split limbs, the outer layer
# textures (adult, baby) of the drowned or the stray or None, the cubes and
# the pivots of the adult model, and True when only the layers with the
# target "outer" go on the outer layer (the stray). set_mob() sets it.
MOB = {"split": False, "outer": None, "cubes": ZOMBIE_CUBES, "pivots": PIVOTS, "outer_target": False,
       "outer_inflate": 0.25, "extra": [], "held": [], "wraps": [], "eyes": None,
       "sheet_views": [(0, 0), (180, 0), (-35, 15)], "closeup_view": ((26, 40), (0, 5)),
       "hidden": (), "grow": 1, "gel": [], "note": ""}

# The mushrooms on the head of the bogged, from BoggedModel: crossed planes
# of 6x4 pixels, with the texture of the mob. Each is (uv, from, size,
# pivot, rotation in degrees).
BOGGED_MUSHROOMS = [
    ((50, 16), (0, -11, 3), (6, 4, 0), (3, -8, 3), (0, 45, 0)),
    ((50, 16), (0, -11, 3), (6, 4, 0), (3, -8, 3), (0, 135, 0)),
    ((50, 22), (-6, -11, -3), (6, 4, 0), (-3, -8, -3), (0, 45, 0)),
    ((50, 22), (-6, -11, -3), (6, 4, 0), (-3, -8, -3), (0, 135, 0)),
    ((50, 28), (-5, -5, 4), (6, 4, 0), (-2, -1, 4), (-90, 0, 45)),
    ((50, 28), (-5, -5, 4), (6, 4, 0), (-2, -1, 4), (-90, 0, 135)),
]


def stone_sword():
    """Return the cubes of a plain stone sword in the right hand.

    The previews do not draw held items. This sword is a stand-in, so that
    a sheet shows where the sword of the wither skeleton is: the blade
    points forward from the hand, as the arm hangs down.
    """
    im = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
    for x in range(32):
        for y in range(16):
            im.putpixel((x, y), (122, 122, 122, 255) if y < 10 else (104, 78, 46, 255))
    blade = {"bone": "right_arm", "uv": (0, 0), "from": (-0.5, 9, -11), "size": (1, 1, 8), "inflate": 0.0,
             "mirror": False, "texture": im, "scale": 1.0}
    hilt = {"bone": "right_arm", "uv": (0, 10), "from": (-0.5, 9, -3), "size": (1, 1, 3), "inflate": 0.0,
            "mirror": False, "texture": im, "scale": 1.0}
    guard = {"bone": "right_arm", "uv": (0, 10), "from": (-1.5, 9, -4), "size": (3, 1, 1), "inflate": 0.0,
             "mirror": False, "texture": im, "scale": 1.0}
    return [blade, guard, hilt]

BABY_IMAGES = {}


def baby_image(identifier):
    if identifier not in BABY_IMAGES:
        BABY_IMAGES[identifier] = to_baby(image(identifier))
    return BABY_IMAGES[identifier]


def bone_change(bone):
    """Return (move, scale, adult) for a bone, like BabyLayout.boneChange."""
    for name, a, b, _ in BABY_PAIRS:
        if name == bone:
            return b[5:8], (b[2] / a[2], b[3] / a[3], b[4] / a[4]), a[5:8]
    raise ValueError(bone)


def desaturate(color, amount, darken):
    r, g, b, a = color
    gray = (r * 299 + g * 587 + b * 114) // 1000
    keep = 1.0 - darken
    return tuple(int((c + (gray - c) * amount) * keep) for c in (r, g, b)) + (a,)


def apply(effect, color, x, y, seed, baby=False):
    kind = effect["type"]
    if kind == "desaturate":
        return desaturate(color, effect["amount"], effect.get("darken", 0.0))
    if kind == "spots":
        h = spot_hash(x, y, seed)
        if (h & 0xFFFF) >= effect["density"] * 0x10000:
            return color
        spot = rgb(effect["colors"][((h & 0xFFFFFFFF) >> 16 & 0x7FFF) % len(effect["colors"])])
        return (*spot, color[3])
    if kind == "pattern":
        pattern = image(effect["texture"])
        if baby and pattern.width >= 64 and pattern.height >= 64:
            # A whole-texture mark moves to the baby layout. A tile stays.
            pattern = baby_image(effect["texture"])
        elif MOB["split"] and pattern.width >= 64 and pattern.height >= 64:
            pattern = split_image(effect["texture"])
        tint = rgb(effect.get("tint", "#FFFFFF"))
        stamp = pattern.getpixel((x % pattern.width, y % pattern.height))
        strength = stamp[3] / 255
        shade = stamp[0] / 255
        return tuple(int(color[i] + (tint[i] * shade - color[i]) * strength) for i in range(3)) + (color[3],)
    if kind == "erase":
        # With a mask texture, erase only where the mask has alpha, like
        # TextureBaker.masked.
        if "texture" in effect:
            mask = image(effect["texture"])
            if baby and mask.width >= 64 and mask.height >= 64:
                mask = baby_image(effect["texture"])
            elif MOB["split"] and mask.width >= 64 and mask.height >= 64:
                mask = split_image(effect["texture"])
            if not mask.getpixel((x % mask.width, y % mask.height))[3]:
                return color
        return (0, 0, 0, 0)
    raise ValueError("unknown effect " + kind)


def visual(gene):
    path = os.path.join(VISUAL_DIR, gene + ".json")
    if not os.path.exists(path):
        return None
    with open(path) as fh:
        return json.load(fh)


def bake_layer(out, gene, layer, baby=False):
    """Apply one visual layer of a gene to the texture, in place, like TextureBaker.bake.

    For a baby, the region map and the whole-texture marks move to the baby layout.
    A layer with the target "outer" goes on the stray cloth, which has the
    zombie layout. It does not use the region map.
    """
    if layer.get("target") in ("outer", "wind"):
        seed = identifier_hash("originofspawns:" + gene)
        for y in range(out.height):
            for x in range(out.width):
                out.putpixel((x, y), apply(layer["effect"], out.getpixel((x, y)), x, y, seed, baby))
        return
    vis = visual(gene)
    region_map = vis.get("region_map", DEFAULT_REGION_MAP)
    regions = (baby_image(region_map) if baby else split_image(region_map) if MOB["split"]
               else image(region_map))
    seed = identifier_hash("originofspawns:" + gene)
    wanted_regions = {REGIONS[r] for r in layer.get("regions", [])}
    wanted_materials = {MATERIALS[m] for m in layer.get("materials", [])}
    for y in range(out.height):
        for x in range(out.width):
            region, material, _, alpha = regions.getpixel((x * regions.width // out.width,
                                                           y * regions.height // out.height))
            if not alpha:
                continue
            if wanted_regions and region not in wanted_regions:
                continue
            if wanted_materials and material not in wanted_materials:
                continue
            out.putpixel((x, y), apply(layer["effect"], out.getpixel((x, y)), x, y, seed, baby))


def gene_cubes(gene, mob_tex=None, baby=False):
    """Return the cubes of the gene model of a gene, or an empty list.

    A model with "mob_texture" uses mob_tex, the baked texture of the mob. On a
    baby, it gets that texture moved back to the adult layout, and each part
    moves from the adult bone to the baby bone, like GeneModelLayer.
    """
    vis = visual(gene)
    if vis is None or "model" not in vis:
        return []
    namespace, name = vis["model"].split(":")
    with open(os.path.join(ASSETS, namespace, "gene_models", name + ".json")) as fh:
        model = json.load(fh)
    if model.get("mob_texture"):
        tex = to_adult(mob_tex) if baby else mob_tex
        scale = 1.0
    else:
        tex = image(model["texture"])
        scale = tex.width / model.get("texture_width", 64)
    cubes = []
    for part in model["parts"]:
        cubes.append({
            "bone": part["bone"], "uv": part["uv"], "from": part["from"], "size": part["size"],
            "inflate": part.get("inflate", 0.0), "mirror": part.get("mirror", False),
            "texture": tex, "scale": scale, "pivot": part.get("pivot", (0, 0, 0)),
            "rotation": part.get("rotation", (0, 0, 0)), "glow": part.get("glow", False),
            "bone_change": bone_change(part["bone"]) if baby else None,
        })
    return cubes


def dyed(tex, color):
    """Return the texture multiplied by a dye color, as the tint of a layer."""
    out = tex.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r * color[0] // 255, g * color[1] // 255, b * color[2] // 255, a)
    return out


def cubes_of(tex, genes, baby=False):
    """Return the cubes of the zombie and of the gene models of the genes.

    The drowned has split limbs, and an outer layer: the same cubes, 0.25
    pixel larger, with the outer layer texture. The genes put their marks on
    the outer layer too, as DrownedOuterLayerMixin does. The stray has an
    outer layer of cloth on the cubes of the zombie (4x12x4 limbs), and only
    the layers with the target "outer" go on it.
    """
    body = BABY_CUBES if baby else MOB["cubes"]
    # The ghast texture has 2x2 pixels for each uv unit.
    # A cube of the body can have a sixth item, its inflate, as the thin
    # beaks of the finch.
    cubes = [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": rest[0] if rest else 0.0, "mirror": m,
              "texture": tex, "scale": MOB.get("tex_scale", 1.0)} for b, uv, f, s, m, *rest in body]
    if MOB.get("choice"):
        # The finch: a bone of a beak, and its child bones, show only for the
        # gene of that beak.
        def of(bone, gene):
            return bone == gene or bone.startswith(gene + "_")
        cubes = [c for c in cubes if not any(of(c["bone"], k) for k in MOB["choice"])
                 or any(of(c["bone"], g) for g in genes)]
    if MOB.get("inner"):
        # The inner cube of the sulfur cube: SulfurCubeInnerLayer draws it
        # with its own texture, with the layers that have the target
        # "inner". The outer cube is see-through.
        for cube in cubes:
            cube["translucent"] = True
        inner = zombie(MOB["inner"][0], genes, target="inner")
        cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": 0.0, "mirror": m,
                   "texture": inner, "scale": 1.0} for b, uv, f, s, m in MOB["inner"][1]]
    if MOB.get("wool"):
        # The wool of a sheep: SheepWoolLayer draws the fur model with the
        # wool texture, and the dye color multiplies it. The layers with the
        # target "outer" go on the wool before the dye.
        wool = dyed(zombie(MOB["wool"][0], genes, outer=True), MOB["wool"][1])
        cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": inflate, "mirror": m,
                   "texture": wool, "scale": 1.0} for b, uv, f, s, m, inflate in MOB["wool"][2]]
    elif MOB["outer"]:
        outer = zombie(MOB["outer"][1 if baby else 0], genes, baby, outer=True)
        outer_body = ZOMBIE_CUBES if MOB["outer_target"] else body
        cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": MOB["outer_inflate"], "mirror": m,
                   "texture": outer, "scale": 1.0} for b, uv, f, s, m in outer_body]
    cubes += [{"bone": "head", "uv": uv, "from": f, "size": s, "inflate": 0.0, "mirror": False, "texture": tex,
               "scale": 1.0, "pivot": p, "rotation": rot} for uv, f, s, p, rot in MOB["extra"]]
    cubes += MOB["held"]
    if MOB.get("wind"):
        # The wind of the breeze: a second texture, with only the layers with
        # the target "wind", on see-through cubes.
        wind_tex = zombie(find_zombie_texture(MOB["wind"][0]), genes, target="wind")
        cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": 0.0, "mirror": m, "texture": wind_tex,
                   "scale": 1.0, "translucent": True} for b, uv, f, s, m in MOB["wind"][1]]
    cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": 0.0, "mirror": m, "texture": tex,
               "scale": 1.0, "translucent": True} for b, uv, f, s, m in MOB["gel"]]
    # The glowing eyes of the spider draw over the marks, with full light.
    # The glow mask of a gene clears the glow, and the glow layer of a gene
    # draws on top of it, as GeneTextures.maskedGlowFor and the glow layers
    # do in the game.
    if MOB["eyes"]:
        eyes = MOB["eyes"].copy()
        for gene in genes:
            vis = visual(gene) or {}
            if "glow_mask" in vis:
                mask = image(vis["glow_mask"])
                for y in range(eyes.height):
                    for x in range(eyes.width):
                        if mask.getpixel((x * mask.width // eyes.width, y * mask.height // eyes.height))[3]:
                            eyes.putpixel((x, y), (0, 0, 0, 0))
            if "glow_layer" in vis:
                layer = image(vis["glow_layer"]).resize(eyes.size, Image.NEAREST)
                eyes.alpha_composite(layer)
        head = next(c for c in MOB["cubes"] if c[0] == "head")
        cubes += [{"bone": "head", "uv": head[1], "from": head[2], "size": head[3], "inflate": 0.01,
                   "mirror": False, "texture": eyes, "scale": 1.0, "glow": True}]
    cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": inflate, "mirror": m, "texture": tex,
               "scale": 1.0} for b, uv, f, s, m, inflate in MOB["wraps"]]
    for gene in genes:
        cubes += [c for c in gene_cubes(gene, tex, baby) if c["bone"] not in MOB["hidden"]]
    # The collar of a tame wolf draws over the marks, as WolfCollarLayer does.
    # The carpet of a tame llama does the same.
    if MOB.get("collar"):
        cubes += [{"bone": b, "uv": uv, "from": f, "size": s, "inflate": MOB["collar_inflate"], "mirror": m,
                   "texture": MOB["collar"], "scale": 1.0} for b, uv, f, s, m in body]
    if MOB["grow"] != 1:
        cubes = [grow(c, MOB["grow"]) for c in cubes]
    if MOB.get("nocull"):
        for c in cubes:
            c["nocull"] = True
    return cubes


def pivots(baby=False):
    """Return the pivots of the bones of the current species."""
    if baby:
        return BABY_PIVOTS
    k = MOB["grow"]
    return {bone: tuple(v * k for v in p[:3]) + tuple(p[3:]) for bone, p in MOB["pivots"].items()}


def view(tex, genes, back, turn=None, tilt=0, light=1.0, opacity=1.0, baby=False):
    """Draw the zombie with the gene models: the front, the back, or any turn.

    With baby, it draws the baby model. The gene models then sit on the bones
    of the baby, as in the game.
    """
    if turn is None:
        turn = 180 if back else 0
    return render3d.render(cubes_of(tex, genes, baby), pivots(baby), turn, tilt,
                           SCALE, (VIEW_W, VIEW_H), center=(0, VIEW_H / 2 - VIEW_Y), light=light,
                           opacity=opacity)


def text(draw, xy, label, size, max_width=None):
    """Draw a label centered on xy. With max_width, a long label gets a smaller font."""
    font = ImageFont.load_default(size=size)
    while max_width and size > 8 and draw.textlength(label, font=font) > max_width:
        size -= 1
        font = ImageFont.load_default(size=size)
    w = draw.textlength(label, font=font)
    draw.text((xy[0] - w / 2, xy[1]), label, fill=(0, 0, 0, 255), font=font)


def label(gene):
    return gene.replace("_", " ").title()


def zombie(tex, genes, baby=False, outer=False, target=None):
    """Return the baked texture of a zombie with the genes, like TextureBaker.bakeAll.

    The layers of all the genes go on in the order of their "order" field. The
    sort is stable: layers with the same order keep the order of the genes, by
    id, and the order in their recipe.

    A layer with the target "outer" goes only on the outer layer of the
    stray. With outer, the bake is for the outer layer: on the stray, only
    the layers with the target "outer" go on it, and on the drowned, all the
    layers go on it.

    With a target, as "wind" for the wind of the breeze, only the layers with
    that target go on, on the whole texture.
    """
    steps = []
    for gene in sorted(genes):
        vis = visual(gene)
        if vis is not None:
            for layer in vis.get("layers", []):
                if target is not None:
                    if layer.get("target") != target:
                        continue
                elif layer.get("target") not in (None, "outer"):
                    # A layer of another texture: the wind of the breeze,
                    # or the inner cube of the sulfur cube.
                    continue
                else:
                    on_outer = layer.get("target") == "outer"
                    if on_outer != (outer and MOB["outer_target"]):
                        continue
                steps.append((layer.get("order", 0), gene, layer))
    steps.sort(key=lambda step: step[0])
    out = tex.copy()
    for _, gene, layer in steps:
        bake_layer(out, gene, layer, baby)
    return out


def gene_image(name, tex, genes):
    """Return one image with the front and the back view, and a label."""
    gap, top, foot = 2 * SCALE, 6 * SCALE, 4 * SCALE
    w, h = VIEW_W * SCALE, VIEW_H * SCALE
    im = Image.new("RGBA", (2 * w + 3 * gap, h + top + foot), MOB["background"])
    draw = ImageDraw.Draw(im)
    text(draw, (im.width / 2, SCALE), name, 3 * SCALE)
    for i, back in enumerate((False, True)):
        x = gap + i * (w + gap)
        im.alpha_composite(view(tex, genes, back), (x, top))
        text(draw, (x + w / 2, top + h + SCALE), "back" if back else "front", 2 * SCALE)
    return im


def sheet(title, columns):
    """Return a row of zombies: the front views on top, the back views under
    them, and a 3/4 view from the front right at the bottom."""
    gap, top = 2 * SCALE, 11 * SCALE
    w, h = VIEW_W * SCALE, VIEW_H * SCALE
    note_h = 4 * SCALE if MOB["note"] else 0
    im = Image.new("RGBA", (len(columns) * (w + gap) + gap, top + 3 * h + 4 * gap + note_h), MOB["background"])
    draw = ImageDraw.Draw(im)
    text(draw, (im.width / 2, SCALE), title, 4 * SCALE)
    if MOB["note"]:
        text(draw, (im.width / 2, top + 3 * h + 4 * gap), MOB["note"], 2 * SCALE + 4)
    for i, (name, tex, genes, options) in enumerate(columns):
        x = gap + i * (w + gap)
        text(draw, (x + w / 2, 6 * SCALE), name, 2 * SCALE + 4, max_width=w)
        if options.get("light", 1.0) < 1:
            for y in (top, top + h + gap, top + 2 * (h + gap)):
                draw.rectangle((x, y, x + w - 1, y + h - 1), fill=NIGHT)
        for row, (turn, tilt) in enumerate(MOB["sheet_views"]):
            im.alpha_composite(view(tex, genes, False, turn=turn, tilt=tilt, **options),
                               (x, top + row * (h + gap)))
    return im


# Each species: the texture, the baby texture, the families, the extra
# columns, and the babies sheet.
SPECIES = {
    "zombie": (ZOMBIE_PATH, BABY_PATH, FAMILIES, EXTRA, BABIES),
    "husk": (HUSK_PATH, HUSK_BABY_PATH, HUSK_FAMILIES, HUSK_EXTRA, []),
    "drowned": (DROWNED_PATH, DROWNED_BABY_PATH, DROWNED_FAMILIES, DROWNED_EXTRA, []),
    "skeleton": (SKELETON_PATH, None, SKELETON_FAMILIES, SKELETON_EXTRA, []),
    "stray": (STRAY_PATH, None, STRAY_FAMILIES, STRAY_EXTRA, []),
    "bogged": (BOGGED_PATH, None, BOGGED_FAMILIES, BOGGED_EXTRA, []),
    "wither_skeleton": (WITHER_SKELETON_PATH, None, WITHER_SKELETON_FAMILIES, WITHER_SKELETON_EXTRA, []),
    "parched": (PARCHED_PATH, None, PARCHED_FAMILIES, PARCHED_EXTRA, []),
    "creeper": (CREEPER_PATH, None, CREEPER_FAMILIES, CREEPER_EXTRA, []),
    "spider": (SPIDER_PATH, None, SPIDER_FAMILIES, SPIDER_EXTRA, []),
    "cave_spider": (CAVE_SPIDER_PATH, None, CAVE_SPIDER_FAMILIES, CAVE_SPIDER_EXTRA, []),
    "pillager": (PILLAGER_PATH, None, PILLAGER_FAMILIES, PILLAGER_EXTRA, []),
    "vindicator": (VINDICATOR_PATH, None, VINDICATOR_FAMILIES, VINDICATOR_EXTRA, []),
    "evoker": (EVOKER_PATH, None, EVOKER_FAMILIES, EVOKER_EXTRA, []),
    "witch": (WITCH_PATH, None, WITCH_FAMILIES, WITCH_EXTRA, []),
    "enderman": (ENDERMAN_PATH, None, ENDERMAN_FAMILIES, ENDERMAN_EXTRA, []),
    "endermite": (ENDERMITE_PATH, None, ENDERMITE_FAMILIES, ENDERMITE_EXTRA, []),
    "slime": (SLIME_PATH, None, SLIME_FAMILIES, SLIME_EXTRA, []),
    "magma_cube": (MAGMA_CUBE_PATH, None, MAGMA_CUBE_FAMILIES, MAGMA_CUBE_EXTRA, []),
    "zombified_piglin": (ZOMBIFIED_PIGLIN_PATH, None, ZOMBIFIED_PIGLIN_FAMILIES, ZOMBIFIED_PIGLIN_EXTRA, []),
    "piglin": (PIGLIN_PATH, None, PIGLIN_FAMILIES, PIGLIN_EXTRA, []),
    "piglin_brute": (PIGLIN_BRUTE_PATH, None, PIGLIN_BRUTE_FAMILIES, PIGLIN_BRUTE_EXTRA, []),
    "hoglin": (HOGLIN_PATH, None, HOGLIN_FAMILIES, HOGLIN_EXTRA, []),
    "zoglin": (ZOGLIN_PATH, None, ZOGLIN_FAMILIES, ZOGLIN_EXTRA, []),
    "phantom": (PHANTOM_PATH, None, PHANTOM_FAMILIES, PHANTOM_EXTRA, []),
    "ghast": (GHAST_PATH, None, GHAST_FAMILIES, GHAST_EXTRA, []),
    "ghast_shooting": (GHAST_SHOOTING_PATH, None, GHAST_FAMILIES, GHAST_EXTRA, []),
    "blaze": (BLAZE_PATH, None, BLAZE_FAMILIES, BLAZE_EXTRA, []),
    "breeze": (BREEZE_PATH, None, BREEZE_FAMILIES, BREEZE_EXTRA, []),
    "guardian": (GUARDIAN_PATH, None, GUARDIAN_FAMILIES, GUARDIAN_EXTRA, []),
    "camel_husk": (CAMEL_HUSK_PATH, None, CAMEL_HUSK_FAMILIES, CAMEL_HUSK_EXTRA, []),
    "zombie_horse": (ZOMBIE_HORSE_PATH, None, ZOMBIE_HORSE_FAMILIES, ZOMBIE_HORSE_EXTRA, []),
    "skeleton_horse": (SKELETON_HORSE_PATH, None, SKELETON_HORSE_FAMILIES, SKELETON_HORSE_EXTRA, []),
    "zombie_nautilus": (ZOMBIE_NAUTILUS_PATH, None, ZOMBIE_NAUTILUS_FAMILIES, ZOMBIE_NAUTILUS_EXTRA, []),
    "zombie_nautilus_warm": (ZOMBIE_NAUTILUS_WARM_PATH, None, ZOMBIE_NAUTILUS_FAMILIES, ZOMBIE_NAUTILUS_EXTRA, []),
    "silverfish": (SILVERFISH_PATH, None, SILVERFISH_FAMILIES, SILVERFISH_EXTRA, []),
    "shulker": (SHULKER_PATH, None, SHULKER_FAMILIES, SHULKER_EXTRA, []),
    **{"shulker_" + c: (SHULKER_COLOR_PATH.format(c), None, SHULKER_FAMILIES, SHULKER_EXTRA, [])
       for c in SHULKER_COLORS},
    "ravager": (RAVAGER_PATH, None, RAVAGER_FAMILIES, RAVAGER_EXTRA, []),
    "creaking": (CREAKING_PATH, None, CREAKING_FAMILIES, CREAKING_EXTRA, []),
    "wolf": (WOLF_PATH, None, WOLF_FAMILIES, WOLF_EXTRA, []),
    "wolf_tame": (WOLF_VARIANT_PATH.format("tame"), None, WOLF_FAMILIES, WOLF_EXTRA, []),
    "wolf_angry": (WOLF_VARIANT_PATH.format("angry"), None, WOLF_FAMILIES, WOLF_EXTRA, []),
    **{"wolf_" + v: (WOLF_VARIANT_PATH.format(v), None, WOLF_FAMILIES, WOLF_EXTRA, []) for v in WOLF_VARIANTS},
    "polar_bear": (POLAR_BEAR_PATH, None, POLAR_BEAR_FAMILIES, POLAR_BEAR_EXTRA, []),
    **{key: ("assets/minecraft/textures/entity/bee/" + name + ".png", None, BEE_FAMILIES, BEE_EXTRA, [])
       for key, name in BEE_TEXTURES.items()},
    "goat": (GOAT_PATH, None, GOAT_FAMILIES, GOAT_EXTRA, []),
    "dolphin": (DOLPHIN_PATH, None, DOLPHIN_FAMILIES, DOLPHIN_EXTRA, []),
    **{key: ("assets/minecraft/textures/entity/panda/" + name + ".png", None, PANDA_FAMILIES, PANDA_EXTRA, [])
       for key, name in PANDA_TEXTURES.items()},
    **{key: ("assets/minecraft/textures/entity/llama/" + name + ".png", None, LLAMA_FAMILIES, LLAMA_EXTRA, [])
       for key, name in LLAMA_TEXTURES.items()},
    **{key: (IRON_GOLEM_PATH, None, IRON_GOLEM_FAMILIES, IRON_GOLEM_EXTRA, [])
       for key in ("iron_golem", "iron_golem_cracked")},
}


# The bred species of milestone 6. Each has 5 families of 3 genes. Each
# entry of BRED gives a look: the cubes, the bones, the wraps (cubes with an
# inflate, as a coat of fur), the frame, the close-up, the texture, the
# families, the extra columns, and the views of the sheets.
BRED_VIEWS = {}
# The wool of a sheep: the texture, the dye color, and the cubes of the fur
# model, with an inflate. A sheared sheep has no entry.
BRED_WOOL = {}
# The inner cube of a look: its texture and its cubes.
BRED_INNER = {}


def bred_extra(families, picks, night_family):
    """Return the extra columns of the sheets of a bred species, as next_family_extra does."""
    names = list(families)
    extra = {}
    for n, family in enumerate(names):
        nxt = names[(n + 1) % len(names)]
        extra[family] = [(f"All 3 + {nxt.capitalize()}", picks[nxt], True, {})]
    extra[night_family].insert(0, ("All 3 at night", [], True, {"light": 0.18}))
    return extra


def add_bred(key, path, cubes, bone_pivots, frame, closeup, families, extra, views, wraps=()):
    NETHER_LOOKS[key] = (cubes, bone_pivots, None, list(wraps), frame, closeup, False)
    SPECIES[key] = (path, None, families, extra, [])
    BRED_VIEWS[key] = views


# The cow, from CowModel, ColdCowModel, and WarmCowModel. The body turns by
# 90 degrees round x. The cold cow has a coat of fur over the body, 0.5
# pixel larger, and long horns that turn by 90 degrees. The warm cow has
# wide horns. The mooshroom has the model of the temperate cow.
COW_FAMILIES = {
    "dairies": ["full_udder", "cream_milk", "wet_nurse"],
    "beefers": ["deep_brisket", "marbled_flank", "quick_fattening"],
    "hiders": ["oxhide", "sunbleached_hide", "winter_shag"],
    "hornbearers": ["long_horns", "bull_neck", "herd_guard"],
    "drovers": ["drove_stride", "sure_hoof", "herd_panic"],
}
COW_EXTRA = bred_extra(COW_FAMILIES, {
    "dairies": ["full_udder", "cream_milk"], "beefers": ["deep_brisket", "marbled_flank"],
    "hiders": ["oxhide", "sunbleached_hide"], "hornbearers": ["long_horns", "bull_neck"],
    "drovers": ["drove_stride", "sure_hoof"],
}, "drovers")
COW_HEAD = (0, 4, -8)
COW_PIVOTS = {
    "head": COW_HEAD, "body": (0, 5, 2, 90, 0, 0),
    "right_hind_leg": (-4, 12, 7), "left_hind_leg": (4, 12, 7),
    "right_front_leg": (-4, 12, -5), "left_front_leg": (4, 12, -5),
    "right_horn": child_pivot(COW_HEAD, (-4.5, -2.5, -3.5), (90, 0, 0)),
    "left_horn": child_pivot(COW_HEAD, (5.5, -2.5, -5), (90, 0, 0)),
}
COW_BASE = [
    ("head", (0, 0), (-4, -4, -6), (8, 8, 6), False),
    ("body", (18, 4), (-6, -10, -7), (12, 18, 10), False),
    ("body", (52, 0), (-2, 2, -8), (4, 6, 1), False),
] + [(leg, (0, 16), (-2, 0, -2), (4, 12, 4), leg.startswith("left"))
     for leg in ("right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg")]
COW_CUBES = COW_BASE + [
    ("head", (1, 33), (-3, 1, -7), (6, 3, 1), False),
    ("head", (22, 0), (-5, -5, -5), (1, 3, 1), False),
    ("head", (22, 0), (4, -5, -5), (1, 3, 1), False),
]
COW_WARM_CUBES = COW_BASE + [
    ("head", (1, 33), (-3, 1, -7), (6, 3, 1), False),
    ("head", (27, 0), (-8, -3, -5), (4, 2, 2), False),
    ("head", (39, 0), (-8, -5, -5), (2, 2, 2), False),
    ("head", (27, 0), (4, -3, -5), (4, 2, 2), True),
    ("head", (39, 0), (6, -5, -5), (2, 2, 2), True),
]
COW_COLD_CUBES = COW_BASE + [
    ("head", (9, 33), (-3, 1, -7), (6, 3, 1), False),
    ("right_horn", (0, 40), (-1.5, -4.5, -0.5), (2, 6, 2), False),
    ("left_horn", (0, 32), (-1.5, -3, -0.5), (2, 6, 2), False),
]
COW_COAT = [("body", (20, 32), (-6, -10, -7), (12, 18, 10), False, 0.5)]
COW_FRAME, COW_CLOSEUP = (26, 4, 52, 32), ((54, 36), (0, 11))
COW_VIEWS = [(-35, 15), (145, 15), (-90, 5)]
for key, name, cubes, wraps in (("cow", "cow_temperate", COW_CUBES, ()), ("cow_warm", "cow_warm", COW_WARM_CUBES, ()),
                                ("cow_cold", "cow_cold", COW_COLD_CUBES, COW_COAT),
                                ("mooshroom", "mooshroom_red", COW_CUBES, ()),
                                ("mooshroom_brown", "mooshroom_brown", COW_CUBES, ())):
    add_bred(key, "assets/minecraft/textures/entity/cow/" + name + ".png", cubes, COW_PIVOTS, COW_FRAME,
             COW_CLOSEUP, COW_FAMILIES, COW_EXTRA, COW_VIEWS, wraps)


# The sheep, from SheepModel and SheepFurModel. The legs are the 12 pixel
# legs of QuadrupedModel. The wool is a second model, with the wool texture
# and the dye color: the head 0.6 pixel larger, the body 1.75, and the legs
# 0.5. "sheep_sheared" has no wool.
SHEEP_FAMILIES = {
    "fleecers": ["dense_fleece", "long_staple", "winter_fleece"],
    "tinters": ["dusk_fleece", "sand_fleece", "piebald"],
    "croppers": ["quick_graze", "hay_belly", "shepherd_bond"],
    "muttoners": ["fat_rump", "roman_nose", "early_lamb"],
    "flockers": ["close_flock", "crag_foot", "bellwether"],
}
SHEEP_EXTRA = bred_extra(SHEEP_FAMILIES, {
    "fleecers": ["dense_fleece", "winter_fleece"], "tinters": ["dusk_fleece", "piebald"],
    "croppers": ["quick_graze", "shepherd_bond"], "muttoners": ["roman_nose", "early_lamb"],
    "flockers": ["close_flock", "bellwether"],
}, "flockers")
SHEEP_LEGS = ("right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg")
SHEEP_PIVOTS = {
    "head": (0, 6, -8), "body": (0, 5, 2, 90, 0, 0),
    "right_hind_leg": (-3, 12, 7), "left_hind_leg": (3, 12, 7),
    "right_front_leg": (-3, 12, -5), "left_front_leg": (3, 12, -5),
}
SHEEP_CUBES = [
    ("head", (0, 0), (-3, -4, -6), (6, 6, 8), False),
    ("body", (28, 8), (-4, -10, -7), (8, 16, 6), False),
] + [(leg, (0, 16), (-2, 0, -2), (4, 12, 4), False) for leg in SHEEP_LEGS]
SHEEP_WOOL_CUBES = [
    ("head", (0, 0), (-3, -4, -4), (6, 6, 6), False, 0.6),
    ("body", (28, 8), (-4, -10, -7), (8, 16, 6), False, 1.75),
] + [(leg, (0, 16), (-2, 0, -2), (4, 6, 4), False, 0.5) for leg in SHEEP_LEGS]
SHEEP_FRAME, SHEEP_CLOSEUP = (24, 2, 48, 30), ((50, 34), (0, 11))
SHEEP_PATH = "assets/minecraft/textures/entity/sheep/sheep.png"
SHEEP_WOOL_PATH = "assets/minecraft/textures/entity/sheep/sheep_wool.png"
# The dye colors of the fleece: white, black, brown, and pink.
SHEEP_DYES = {"sheep": (0xF9, 0xFF, 0xFE), "sheep_black": (0x1D, 0x1D, 0x21),
              "sheep_brown": (0x83, 0x54, 0x32), "sheep_pink": (0xF3, 0x8B, 0xAA)}
for key in list(SHEEP_DYES) + ["sheep_sheared"]:
    add_bred(key, SHEEP_PATH, SHEEP_CUBES, SHEEP_PIVOTS, SHEEP_FRAME, SHEEP_CLOSEUP, SHEEP_FAMILIES,
             SHEEP_EXTRA, COW_VIEWS)
for key, color in SHEEP_DYES.items():
    BRED_WOOL[key] = (SHEEP_WOOL_PATH, color, SHEEP_WOOL_CUBES)


# The pig, from PigModel and the 6 pixel legs of QuadrupedModel. The body
# turns by 90 degrees round x. The cold pig has a coat over the body.
PIG_FAMILIES = {
    "porkers": ["lard_back", "twin_litter", "mast_fattening"],
    "rooters": ["truffle_snout", "gleaner", "carrot_scent"],
    "saddlebacks": ["long_boost", "quick_trot", "heavy_trot"],
    "wallowers": ["dried_mud", "curly_coat", "deep_wallow"],
    "bristlebacks": ["boar_bristle", "boar_shield", "wild_stripes"],
}
PIG_EXTRA = bred_extra(PIG_FAMILIES, {
    "porkers": ["lard_back", "mast_fattening"], "rooters": ["truffle_snout", "gleaner"],
    "saddlebacks": ["long_boost", "quick_trot"], "wallowers": ["dried_mud", "curly_coat"],
    "bristlebacks": ["boar_bristle", "wild_stripes"],
}, "bristlebacks")
PIG_PIVOTS = {
    "head": (0, 12, -6), "body": (0, 11, 2, 90, 0, 0),
    "right_hind_leg": (-3, 18, 7), "left_hind_leg": (3, 18, 7),
    "right_front_leg": (-3, 18, -5), "left_front_leg": (3, 18, -5),
}
PIG_CUBES = [
    ("head", (0, 0), (-4, -4, -8), (8, 8, 8), False),
    ("head", (16, 16), (-2, 0, -9), (4, 3, 1), False),
    ("body", (28, 8), (-5, -10, -7), (10, 16, 8), False),
] + [(leg, (0, 16), (-2, 0, -2), (4, 6, 4), False) for leg in SHEEP_LEGS]
PIG_COAT = [("body", (28, 32), (-5, -10, -7), (10, 16, 8), False, 0.5)]
PIG_FRAME, PIG_CLOSEUP = (24, 4, 48, 30), ((50, 32), (0, 14))
for key, name, wraps in (("pig", "pig_temperate", ()), ("pig_warm", "pig_warm", ()), ("pig_cold", "pig_cold", PIG_COAT)):
    add_bred(key, "assets/minecraft/textures/entity/pig/" + name + ".png", PIG_CUBES, PIG_PIVOTS, PIG_FRAME,
             PIG_CLOSEUP, PIG_FAMILIES, PIG_EXTRA, COW_VIEWS, wraps)


# The chicken, from AdultChickenModel and ColdChickenModel. The body turns
# by 90 degrees round x. The cold chicken has a hood of feathers on the head
# and a tail plane on the body.
CHICKEN_FAMILIES = {
    "layers": ["daily_clutch", "double_yolk", "broody_hen"],
    "broilers": ["plump_breast", "quick_feathering", "heavy_shank"],
    "flutterers": ["long_wing", "high_roost", "flap_escape"],
    "gamecocks": ["game_peck", "hard_feather", "dawn_crow", "cat_spots"],
    "plumers": ["topknot", "silkie_down", "frizzle"],
}
CHICKEN_EXTRA = bred_extra(CHICKEN_FAMILIES, {
    "layers": ["double_yolk", "broody_hen"], "broilers": ["plump_breast", "heavy_shank"],
    "flutterers": ["long_wing", "high_roost"], "gamecocks": ["hard_feather", "dawn_crow"],
    "plumers": ["topknot", "frizzle"],
}, "flutterers")
CHICKEN_PIVOTS = {
    "head": (0, 15, -4), "body": (0, 16, 0, 90, 0, 0),
    "right_leg": (-2, 19, 1), "left_leg": (1, 19, 1),
    "right_wing": (-4, 13, 0), "left_wing": (4, 13, 0),
}
CHICKEN_CUBES = [
    ("head", (0, 0), (-2, -6, -2), (4, 6, 3), False),
    ("head", (14, 0), (-2, -4, -4), (4, 2, 2), False),
    ("head", (14, 4), (-1, -2, -3), (2, 2, 2), False),
    ("body", (0, 9), (-3, -4, -3), (6, 8, 6), False),
    ("right_leg", (26, 0), (-1, 0, -3), (3, 5, 3), False),
    ("left_leg", (26, 0), (-1, 0, -3), (3, 5, 3), False),
    ("right_wing", (24, 13), (0, 0, -3), (1, 4, 6), False),
    ("left_wing", (24, 13), (-1, 0, -3), (1, 4, 6), False),
]
CHICKEN_COLD_CUBES = CHICKEN_CUBES + [
    ("body", (38, 9), (0, 3, -1), (0, 3, 5), False),
    ("head", (44, 0), (-3, -7, -2.015), (6, 3, 4), False),
]
CHICKEN_FRAME, CHICKEN_CLOSEUP = (14, -5, 28, 22), ((30, 24), (0, 16))
CHICKEN_VIEWS = [(-35, 15), (145, 15), (-90, 5)]
for key, name, cubes in (("chicken", "chicken_temperate", CHICKEN_CUBES),
                         ("chicken_warm", "chicken_warm", CHICKEN_CUBES),
                         ("chicken_cold", "chicken_cold", CHICKEN_COLD_CUBES)):
    add_bred(key, "assets/minecraft/textures/entity/chicken/" + name + ".png", cubes, CHICKEN_PIVOTS,
             CHICKEN_FRAME, CHICKEN_CLOSEUP, CHICKEN_FAMILIES, CHICKEN_EXTRA, CHICKEN_VIEWS)


# The horse, the donkey, and the mule, from AbstractEquineModel and
# DonkeyModel, with the bones of the undead horses. The donkey and the mule
# have long ears. "horse_creamy_white" has the white markings over the
# marks, as HorseMarkingLayer draws them.
HORSE_FAMILIES = {
    "racers": ["swift_blood", "path_gait", "bolt"],
    "steeplers": ["spring_hock", "light_landing", "clean_jump"],
    "drafters": ["broad_chest", "feathered_fetlocks", "steady_load"],
    "warhorses": ["cool_head", "ram_charge", "barding_frame"],
    "stayers": ["trail_hardy", "desert_blood", "homing_sense"],
}
HORSE_EXTRA = bred_extra(HORSE_FAMILIES, {
    "racers": ["path_gait", "bolt"], "steeplers": ["spring_hock", "clean_jump"],
    "drafters": ["broad_chest", "steady_load"], "warhorses": ["cool_head", "ram_charge"],
    "stayers": ["trail_hardy", "homing_sense"],
}, "stayers")
DONKEY_PIVOTS = dict(EQUINE_PIVOTS, left_ear=child_pivot(EQUINE_HEAD, (1.25, -10, 4), (15, 0, 15)),
                     right_ear=child_pivot(EQUINE_HEAD, (-1.25, -10, 4), (15, 0, -15)))
DONKEY_CUBES = [c for c in EQUINE_CUBES if not c[0].endswith("_ear")] + [
    ("left_ear", (0, 12), (-1, -7, 0), (2, 7, 1), False),
    ("right_ear", (0, 12), (-1, -7, 0), (2, 7, 1), False),
]
HORSE_VIEWS = [(-35, 15), (145, 15), (-90, 5)]
# The overlay of a look: a texture over the marks, on the same cubes.
BRED_OVER = {}
for key, name, cubes, piv in (("horse", "horse_chestnut", EQUINE_CUBES, EQUINE_PIVOTS),
                              ("horse_white", "horse_white", EQUINE_CUBES, EQUINE_PIVOTS),
                              ("horse_black", "horse_black", EQUINE_CUBES, EQUINE_PIVOTS),
                              ("horse_creamy_white", "horse_creamy", EQUINE_CUBES, EQUINE_PIVOTS),
                              ("donkey", "donkey", DONKEY_CUBES, DONKEY_PIVOTS),
                              ("mule", "mule", DONKEY_CUBES, DONKEY_PIVOTS)):
    add_bred(key, "assets/minecraft/textures/entity/horse/" + name + ".png", cubes, piv, EQUINE_FRAME,
             EQUINE_CLOSEUP, HORSE_FAMILIES, HORSE_EXTRA, HORSE_VIEWS)
BRED_OVER["horse_creamy_white"] = "assets/minecraft/textures/entity/horse/horse_markings_white.png"


# The camel, from AdultCamelModel, with the bones of the camel husk.
CAMEL_FAMILIES = {
    "lopers": ["far_dash", "quick_recovery", "dash_kick"],
    "trekkers": ["tall_hump", "sun_coat", "bactrian_coat"],
    "burdeners": ["broad_saddle", "strong_back", "high_perch"],
    "sandtreaders": ["sand_pads", "sand_coat", "dune_stride"],
    "kickers": ["hind_kick", "knee_calluses", "sour_temper"],
}
CAMEL_EXTRA = bred_extra(CAMEL_FAMILIES, {
    "lopers": ["far_dash", "dash_kick"], "trekkers": ["tall_hump", "sun_coat"],
    "burdeners": ["broad_saddle", "strong_back"], "sandtreaders": ["sand_coat", "dune_stride"],
    "kickers": ["hind_kick", "sour_temper"],
}, "sandtreaders")
add_bred("camel", "assets/minecraft/textures/entity/camel/camel.png", CAMEL_HUSK_CUBES, CAMEL_HUSK_PIVOTS,
         CAMEL_HUSK_FRAME, CAMEL_HUSK_CLOSEUP, CAMEL_FAMILIES, CAMEL_EXTRA, HORSE_VIEWS)


# The cat and the ocelot, from AdultFelineModel. The body turns by 90
# degrees round x. The tail has two parts.
CAT_FAMILIES = {
    "mousers": ["mouse_pounce", "slit_eyes", "pest_patrol"],
    "gifters": ["rich_gift", "daily_gift", "moonlit_gift"],
    "hissers": ["arched_back", "phantom_ward", "spit_hiss"],
    "hearthcats": ["purr", "faithful", "bed_warmer"],
    "perchers": ["nine_lives", "tree_leap", "ambush_perch"],
}
CAT_EXTRA = bred_extra(CAT_FAMILIES, {
    "mousers": ["slit_eyes", "pest_patrol"], "gifters": ["rich_gift", "moonlit_gift"],
    "hissers": ["arched_back", "phantom_ward"], "hearthcats": ["faithful", "bed_warmer"],
    "perchers": ["tree_leap", "ambush_perch"],
}, "mousers")
CAT_PIVOTS = {
    "head": (0, 15, -9), "body": (0, 12, -10, 90, 0, 0),
    "tail1": (0, 15, 8, 51.6, 0, 0), "tail2": (0, 20, 14, 51.6, 0, 0),
    "left_hind_leg": (1.1, 18, 5), "right_hind_leg": (-1.1, 18, 5),
    "left_front_leg": (1.2, 14.1, -5), "right_front_leg": (-1.2, 14.1, -5),
}
CAT_CUBES = [
    ("head", (0, 0), (-2.5, -2, -3), (5, 4, 5), False),
    ("head", (0, 24), (-1.5, -0.001, -4), (3, 2, 2), False),
    ("head", (0, 10), (-2, -3, 0), (1, 1, 2), False),
    ("head", (6, 10), (1, -3, 0), (1, 1, 2), False),
    ("body", (20, 0), (-2, 3, -8), (4, 16, 6), False),
    ("tail1", (0, 15), (-0.5, 0, 0), (1, 8, 1), False),
    ("tail2", (4, 15), (-0.5, 0, 0), (1, 8, 1), False),
    ("left_hind_leg", (8, 13), (-1, 0, 1), (2, 6, 2), False),
    ("right_hind_leg", (8, 13), (-1, 0, 1), (2, 6, 2), False),
    ("left_front_leg", (40, 0), (-1, 0, 0), (2, 10, 2), False),
    ("right_front_leg", (40, 0), (-1, 0, 0), (2, 10, 2), False),
]
CAT_FRAME, CAT_CLOSEUP = (26, -7, 52, 24), ((34, 22), (0, 17))
for key, name in (("cat", "cat_tabby"), ("cat_black", "cat_black"), ("cat_white", "cat_white"),
                  ("cat_siamese", "cat_siamese"), ("cat_calico", "cat_calico"), ("ocelot", "ocelot")):
    add_bred(key, "assets/minecraft/textures/entity/cat/" + name + ".png", CAT_CUBES, CAT_PIVOTS, CAT_FRAME,
             CAT_CLOSEUP, CAT_FAMILIES, CAT_EXTRA, HORSE_VIEWS)


# The rabbit, from AdultRabbitModel. The body turns 22.5 degrees down at the
# front. The head, the ears, the tail, and the front legs hang from it. The
# hind feet turn out by 22.5 degrees.
RABBIT_FAMILIES = {
    "kindlers": ["big_kindle", "quick_kits", "warren_digger"],
    "bolters": ["long_bound", "jink", "hare_boxer"],
    "shadecoats": ["snow_coat", "dust_coat", "still_freeze", "fox_ears"],
    "peltbearers": ["plush_pelt", "plump_haunch", "lop_ears"],
    "charmers": ["lucky_foot", "clover_charm", "moon_hare"],
}
RABBIT_EXTRA = bred_extra(RABBIT_FAMILIES, {
    "kindlers": ["big_kindle", "quick_kits"], "bolters": ["long_bound", "jink"],
    "shadecoats": ["snow_coat", "still_freeze"], "peltbearers": ["plush_pelt", "lop_ears"],
    "charmers": ["clover_charm", "moon_hare"],
}, "shadecoats")
RABBIT_BODY = (0, 23, 4, -22.5, 0, 0)
RABBIT_HEAD = child_pivot(RABBIT_BODY, (0, -5.2929, -8.1213), (22.5, 0, 0))
RABBIT_FRONT = child_pivot(RABBIT_BODY, (0, -1.5349, -6.3108))
RABBIT_PIVOTS = {
    "body": RABBIT_BODY, "head": RABBIT_HEAD,
    "tail": child_pivot(RABBIT_BODY, (0, -4.9916, 0.0125)),
    "left_ear": child_pivot(RABBIT_HEAD, (1.5, -3.7071, -0.8787)),
    "right_ear": child_pivot(RABBIT_HEAD, (-1.5, -3.7071, -0.8787)),
    "right_front_leg": child_pivot(RABBIT_FRONT, (-2, 1.9239, 0.3827), (22.5, 0, 0)),
    "left_front_leg": child_pivot(RABBIT_FRONT, (2, 1.9239, 0.4827), (22.5, 0, 0)),
    "right_foot": child_pivot((-3, 23.5, 4), (0, -0.5, 0), (0, 22.5, 0)),
    "left_foot": child_pivot((3, 23.5, 4), (0, -0.5, 0), (0, -22.5, 0)),
}
# The vanilla names of the bones of the hind feet, for the gene models.
RABBIT_PIVOTS["right_haunch"] = RABBIT_PIVOTS["right_foot"]
RABBIT_PIVOTS["left_haunch"] = RABBIT_PIVOTS["left_foot"]
RABBIT_CUBES = [
    ("body", (0, 0), (-4, -6, -9), (8, 6, 10), False),
    ("tail", (20, 16), (-2, -3.0084, -1.0125), (4, 4, 4), False),
    ("head", (0, 16), (-2.5, -3, -4), (5, 5, 5), False),
    ("left_ear", (32, 0), (-1, -4.2929, -0.1213), (2, 5, 1), False),
    ("right_ear", (26, 0), (-1, -4.2929, -0.1213), (2, 5, 1), False),
    ("right_front_leg", (36, 18), (-0.9, -1, -0.9), (2, 4, 2), False),
    ("left_front_leg", (44, 18), (-1, -1, -1), (2, 4, 2), False),
    ("right_foot", (20, 24), (-1, 0, -5), (2, 1, 6), False),
    ("left_foot", (36, 24), (-1, 0, -5), (2, 1, 6), False),
]
RABBIT_FRAME, RABBIT_CLOSEUP = (14, -6, 28, 22), ((30, 24), (0, 17))
for key in ("brown", "white", "black", "gold", "salt", "white_splotched", "toast"):
    add_bred("rabbit" if key == "brown" else "rabbit_" + key,
             "assets/minecraft/textures/entity/rabbit/rabbit_" + key + ".png", RABBIT_CUBES, RABBIT_PIVOTS,
             RABBIT_FRAME, RABBIT_CLOSEUP, RABBIT_FAMILIES, RABBIT_EXTRA, HORSE_VIEWS)


# The fox, from AdultFoxModel. The body turns by 90 degrees round x. The tail
# hangs from the rump; the previews put it at the rump, turned back by 50
# degrees.
FOX_FAMILIES = {
    "snowdivers": ["high_pounce", "snow_ear", "coop_raider"],
    "fetchers": ["soft_mouth", "magpie_eye", "den_cache"],
    "berrypickers": ["berry_gatherer", "seed_spreader", "bramble_hide"],
    "duskers": ["night_sight", "light_sleeper", "moon_trot"],
    "brushtails": ["thick_brush", "silver_coat", "tail_wrap"],
}
FOX_EXTRA = bred_extra(FOX_FAMILIES, {
    "snowdivers": ["snow_ear", "coop_raider"], "fetchers": ["magpie_eye", "den_cache"],
    "berrypickers": ["berry_gatherer", "bramble_hide"], "duskers": ["night_sight", "moon_trot"],
    "brushtails": ["thick_brush", "tail_wrap"],
}, "duskers")
FOX_PIVOTS = {
    "head": (-1, 16.5, -3), "body": (0, 16, -6, 90, 0, 0), "tail": (-4, 15, 8, 50, 0, 0),
    "right_hind_leg": (-5, 17.5, 7), "left_hind_leg": (-1, 17.5, 7),
    "right_front_leg": (-5, 17.5, 0), "left_front_leg": (-1, 17.5, 0),
}
FOX_CUBES = [
    ("head", (1, 5), (-3, -2, -5), (8, 6, 6), False),
    ("head", (8, 1), (-3, -4, -4), (2, 2, 1), False),
    ("head", (15, 1), (3, -4, -4), (2, 2, 1), False),
    ("head", (6, 18), (-1, 2.01, -8), (4, 2, 3), False),
    ("body", (24, 15), (-3, 3.999, -3.5), (6, 11, 6), False),
    ("tail", (30, 0), (2, 0, -1), (4, 9, 5), False),
    ("right_hind_leg", (4, 24), (2, 0.5, -1), (2, 6, 2), False),
    ("left_hind_leg", (13, 24), (2, 0.5, -1), (2, 6, 2), False),
    ("right_front_leg", (4, 24), (2, 0.5, -1), (2, 6, 2), False),
    ("left_front_leg", (13, 24), (2, 0.5, -1), (2, 6, 2), False),
]
FOX_FRAME, FOX_CLOSEUP = (16, -5, 32, 22), ((34, 24), (0, 16))
for key, name in (("fox", "fox"), ("fox_snow", "fox_snow"), ("fox_sleep", "fox_sleep")):
    add_bred(key, "assets/minecraft/textures/entity/fox/" + name + ".png", FOX_CUBES, FOX_PIVOTS, FOX_FRAME,
             FOX_CLOSEUP, FOX_FAMILIES, FOX_EXTRA, HORSE_VIEWS)


# The turtle, from AdultTurtleModel. The body turns by 90 degrees round x,
# so the back face of the shell is its top.
TURTLE_FAMILIES = {
    "nesters": ["large_clutch", "deep_nest", "sun_clutch"],
    "scuters": ["thick_scute", "shed_scute", "hard_hatchling"],
    "voyagers": ["long_flipper", "kelp_grazer", "wave_dive"],
    "domebacks": ["domed_shell", "serrated_rim", "sun_bask"],
    "homers": ["true_home", "hatchling_dash", "beach_choice"],
}
TURTLE_EXTRA = bred_extra(TURTLE_FAMILIES, {
    "nesters": ["sun_clutch", "deep_nest"], "scuters": ["thick_scute", "hard_hatchling"],
    "voyagers": ["long_flipper", "wave_dive"], "domebacks": ["domed_shell", "serrated_rim"],
    "homers": ["true_home", "hatchling_dash"],
}, "voyagers")
TURTLE_PIVOTS = {
    "head": (0, 19, -10), "body": (0, 11, -10, 90, 0, 0),
    "right_hind_leg": (-3.5, 22, 11), "left_hind_leg": (3.5, 22, 11),
    "right_front_leg": (-5, 21, -4), "left_front_leg": (5, 21, -4),
}
TURTLE_CUBES = [
    ("head", (3, 0), (-3, -1, -3), (6, 5, 6), False),
    ("body", (7, 37), (-9.5, 3, -10), (19, 20, 6), False),
    ("body", (31, 1), (-5.5, 3, -13), (11, 18, 3), False),
    ("right_hind_leg", (1, 23), (-2, 0, 0), (4, 1, 10), False),
    ("left_hind_leg", (1, 12), (-2, 0, 0), (4, 1, 10), False),
    ("right_front_leg", (27, 30), (-13, 0, -2), (13, 1, 5), False),
    ("left_front_leg", (27, 24), (0, 0, -2), (13, 1, 5), False),
]
TURTLE_FRAME, TURTLE_CLOSEUP = (22, -6, 44, 26), ((46, 28), (0, 18))
add_bred("turtle", "assets/minecraft/textures/entity/turtle/turtle.png", TURTLE_CUBES, TURTLE_PIVOTS,
         TURTLE_FRAME, TURTLE_CLOSEUP, TURTLE_FAMILIES, TURTLE_EXTRA, [(-35, 25), (145, 25), (-90, 5)])


# The axolotl, from AdultAxolotlModel. The head, the legs, and the tail hang
# from the body. The gills hang from the head. The legs and the tail are
# planes.
AXOLOTL_FAMILIES = {
    "regrowers": ["limb_regrowth", "neoteny", "deep_heal"],
    "gillhunters": ["hard_bite", "drowned_hunter", "pack_hunt"],
    "swimmates": ["warm_bond", "swim_partner", "guard_swim"],
    "mudwalkers": ["moist_skin", "rain_wanderer", "cold_pool"],
    "feigners": ["long_feint", "mottled_skin", "sudden_wake"],
}
AXOLOTL_EXTRA = bred_extra(AXOLOTL_FAMILIES, {
    "regrowers": ["neoteny", "deep_heal"], "gillhunters": ["hard_bite", "drowned_hunter"],
    "swimmates": ["warm_bond", "swim_partner"], "mudwalkers": ["rain_wanderer", "cold_pool"],
    "feigners": ["mottled_skin", "sudden_wake"],
}, "mudwalkers")
AXOLOTL_BODY = (0, 19.5, 5)
AXOLOTL_HEAD = child_pivot(AXOLOTL_BODY, (0, 0, -9))
AXOLOTL_PIVOTS = {
    "body": AXOLOTL_BODY, "head": AXOLOTL_HEAD,
    "top_gills": child_pivot(AXOLOTL_HEAD, (0, -3, -1)), "left_gills": child_pivot(AXOLOTL_HEAD, (-4, 0, -1)),
    "right_gills": child_pivot(AXOLOTL_HEAD, (4, 0, -1)),
    "right_hind_leg": child_pivot(AXOLOTL_BODY, (-3.5, 1, -1)),
    "left_hind_leg": child_pivot(AXOLOTL_BODY, (3.5, 1, -1)),
    "right_front_leg": child_pivot(AXOLOTL_BODY, (-3.5, 1, -8)),
    "left_front_leg": child_pivot(AXOLOTL_BODY, (3.5, 1, -8)),
    "tail": child_pivot(AXOLOTL_BODY, (0, 0, 1)),
}
AXOLOTL_CUBES = [
    ("body", (0, 11), (-4, -2, -9), (8, 4, 10), False),
    ("body", (2, 17), (0, -3, -8), (0, 5, 9), False),
    ("head", (0, 1), (-4, -3, -5), (8, 5, 5), False),
    ("top_gills", (3, 37), (-4, -3, 0), (8, 3, 0), False),
    ("left_gills", (0, 40), (-3, -5, 0), (3, 7, 0), False),
    ("right_gills", (11, 40), (0, -5, 0), (3, 7, 0), False),
    ("right_hind_leg", (2, 13), (-1, 0, 0), (3, 5, 0), False),
    ("left_hind_leg", (2, 13), (-2, 0, 0), (3, 5, 0), False),
    ("right_front_leg", (2, 13), (-1, 0, 0), (3, 5, 0), False),
    ("left_front_leg", (2, 13), (-2, 0, 0), (3, 5, 0), False),
    ("tail", (2, 19), (0, -3, 0), (0, 5, 12), False),
]
AXOLOTL_FRAME, AXOLOTL_CLOSEUP = (18, -8, 36, 20), ((38, 22), (0, 19))
for key in ("lucy", "wild", "gold", "cyan", "blue"):
    add_bred("axolotl" if key == "lucy" else "axolotl_" + key,
             "assets/minecraft/textures/entity/axolotl/axolotl_" + key + ".png", AXOLOTL_CUBES, AXOLOTL_PIVOTS,
             AXOLOTL_FRAME, AXOLOTL_CLOSEUP, AXOLOTL_FAMILIES, AXOLOTL_EXTRA, [(-35, 25), (145, 25), (-90, 5)])


# The frog, from FrogModel, at rest. The vocal sac shows only while the frog
# croaks, and the tongue only while it eats, so the previews leave them out.
FROG_FAMILIES = {
    "tonguers": ["long_tongue", "bug_snap", "slime_gulp"],
    "hoppers": ["spring_legs", "soft_fall", "lily_hop"],
    "spawnkeepers": ["big_spawn", "quick_tadpoles", "guarding_croak"],
    "croakers": ["lure_croak", "frog_chorus", "warning_colors"],
    "lightcatchers": ["bright_catch", "heat_skin", "ember_gulp"],
}
FROG_EXTRA = bred_extra(FROG_FAMILIES, {
    "tonguers": ["bug_snap", "slime_gulp"], "hoppers": ["spring_legs", "lily_hop"],
    "spawnkeepers": ["big_spawn", "quick_tadpoles"], "croakers": ["frog_chorus", "warning_colors"],
    "lightcatchers": ["bright_catch", "heat_skin"],
}, "croakers")
FROG_PIVOTS = {
    "body": (0, 22, 4), "head": (0, 20, 3), "right_eye": (-2, 17, -1.5), "left_eye": (2, 17, -1.5),
    "left_arm": (4, 21, -2.5), "left_hand": (4, 24, -3.5), "right_arm": (-4, 21, -2.5),
    "right_hand": (-4, 24, -2.5), "left_leg": (3.5, 21, 4), "left_foot": (5.5, 24, 4),
    "right_leg": (-3.5, 21, 4), "right_foot": (-5.5, 24, 4),
}
FROG_CUBES = [
    ("body", (3, 1), (-3.5, -2, -8), (7, 3, 9), False),
    ("head", (0, 13), (-3.5, -2, -7), (7, 3, 9), False),
    ("right_eye", (0, 0), (-1.5, -1, -1.5), (3, 2, 3), False),
    ("left_eye", (0, 5), (-1.5, -1, -1.5), (3, 2, 3), False),
    ("left_arm", (0, 32), (-1, 0, -1), (2, 3, 3), False),
    ("left_hand", (18, 40), (-4, 0.01, -4), (8, 0, 8), False),
    ("right_arm", (0, 38), (-1, 0, -1), (2, 3, 3), False),
    ("right_hand", (2, 40), (-4, 0.01, -5), (8, 0, 8), False),
    ("left_leg", (14, 25), (-1, 0, -2), (3, 3, 4), False),
    ("left_foot", (2, 32), (-4, 0.01, -4), (8, 0, 8), False),
    ("right_leg", (0, 25), (-2, 0, -2), (3, 3, 4), False),
    ("right_foot", (18, 32), (-4, 0.01, -4), (8, 0, 8), False),
]
FROG_FRAME, FROG_CLOSEUP = (14, -10, 28, 18), ((30, 20), (0, 20))
for key in ("temperate", "warm", "cold"):
    add_bred("frog" if key == "temperate" else "frog_" + key,
             "assets/minecraft/textures/entity/frog/frog_" + key + ".png", FROG_CUBES, FROG_PIVOTS, FROG_FRAME,
             FROG_CLOSEUP, FROG_FAMILIES, FROG_EXTRA, [(-35, 25), (145, 25), (-90, 5)])


# The sniffer, from SnifferModel, at rest. All parts hang from the bone
# "bone" at y 5. The body has the moss coat and the red fur at the same
# place; the red fur hangs 5 pixels lower.
SNIFFER_FAMILIES = {
    "seedfinders": ["keen_snout", "deep_dig", "double_find"],
    "relicseekers": ["sherd_sniff", "old_bloom", "ancient_scent"],
    "mossbacks": ["moss_coat", "moss_spread", "living_fossil"],
    "broodsitters": ["warm_clutch", "twin_egg", "snifflet_guide"],
    "lumberers": ["great_frame", "heavy_step", "shove"],
}
SNIFFER_EXTRA = bred_extra(SNIFFER_FAMILIES, {
    "seedfinders": ["keen_snout", "double_find"], "relicseekers": ["sherd_sniff", "ancient_scent"],
    "mossbacks": ["moss_coat", "living_fossil"], "broodsitters": ["twin_egg", "snifflet_guide"],
    "lumberers": ["great_frame", "shove"],
}, "mossbacks")
SNIFFER_HEAD = (0, 11.5, -19.48)
SNIFFER_PIVOTS = {
    "body": (0, 5, 0), "head": SNIFFER_HEAD,
    "left_ear": child_pivot(SNIFFER_HEAD, (6.51, -7.5, -4.51)),
    "right_ear": child_pivot(SNIFFER_HEAD, (-6.51, -7.5, -4.51)),
    "nose": child_pivot(SNIFFER_HEAD, (0, -4.5, -11.5)), "lower_beak": child_pivot(SNIFFER_HEAD, (0, 2.5, -12.5)),
    "right_front_leg": (-7.5, 15, -15), "right_mid_leg": (-7.5, 15, 0), "right_hind_leg": (-7.5, 15, 15),
    "left_front_leg": (7.5, 15, -15), "left_mid_leg": (7.5, 15, 0), "left_hind_leg": (7.5, 15, 15),
}
SNIFFER_CUBES = [
    ("body", (62, 68), (-12.5, -14, -20), (25, 29, 40), False),
    ("body", (87, 68), (-12.5, 12, -20), (25, 0, 40), False),
    ("head", (8, 15), (-6.5, -7.5, -11.5), (13, 18, 11), False),
    ("left_ear", (2, 0), (0, 0, -3), (1, 19, 7), False),
    ("right_ear", (48, 0), (-1, 0, -3), (1, 19, 7), False),
    ("nose", (10, 45), (-6.5, -2, -9), (13, 2, 9), False),
    ("lower_beak", (10, 57), (-6.5, -7, -8), (13, 12, 9), False),
] + [(leg, uv, (-3.5, -1, -4), (7, 10, 8), False) for leg, uv in (
    ("right_front_leg", (32, 87)), ("right_mid_leg", (32, 105)), ("right_hind_leg", (32, 123)),
    ("left_front_leg", (0, 87)), ("left_mid_leg", (0, 105)), ("left_hind_leg", (0, 123)))]
SNIFFER_MOSS = [("body", (62, 0), (-12.5, -14, -20), (25, 24, 40), False, 0.5)]
SNIFFER_FRAME, SNIFFER_CLOSEUP = (40, 26, 80, 56), ((84, 60), (0, 0))
add_bred("sniffer", "assets/minecraft/textures/entity/sniffer/sniffer.png", SNIFFER_CUBES, SNIFFER_PIVOTS,
         SNIFFER_FRAME, SNIFFER_CLOSEUP, SNIFFER_FAMILIES, SNIFFER_EXTRA, HORSE_VIEWS, SNIFFER_MOSS)


# The armadillo, from AdultArmadilloModel, walking. The shell and the body
# are boxes at the same place; the previews draw the shell 0.3 pixel larger,
# over the body. The ball shows only while it is rolled up.
ARMADILLO_FAMILIES = {
    "shedders": ["thick_bands", "quick_shed", "young_plates"],
    "curlers": ["tight_curl", "bristle_bands", "quick_unroll"],
    "denners": ["burrow_dig", "cool_den", "night_forage"],
    "grubbers": ["bug_lick", "spider_scent", "fat_reserve"],
    "scrubrunners": ["brush_dash", "thorn_skin", "den_run"],
}
ARMADILLO_EXTRA = bred_extra(ARMADILLO_FAMILIES, {
    "shedders": ["thick_bands", "quick_shed"], "curlers": ["tight_curl", "bristle_bands"],
    "denners": ["burrow_dig", "night_forage"], "grubbers": ["bug_lick", "fat_reserve"],
    "scrubrunners": ["thorn_skin", "den_run"],
}, "denners")
ARMADILLO_BODY = (0, 21, 4)
ARMADILLO_HEAD = child_pivot(ARMADILLO_BODY, (0, -2, -11))
ARMADILLO_PIVOTS = {
    "body": ARMADILLO_BODY, "tail": child_pivot(ARMADILLO_BODY, (0, -3, 1), (29, 0, 0)),
    "head_cube": child_pivot(ARMADILLO_HEAD, (0, 0, 0), (-22.5, 0, 0)),
    "right_ear": child_pivot(child_pivot(ARMADILLO_HEAD, (-1, -1, 0)), (-0.5, 0, -0.6), (10.8, -22.1, -4.1)),
    "left_ear": child_pivot(child_pivot(ARMADILLO_HEAD, (1, -2, 0)), (0.5, 1, -0.6), (10.8, 22.1, 4.1)),
    "right_hind_leg": (-2, 21, 4), "left_hind_leg": (2, 21, 4),
    "right_front_leg": (-2, 21, -4), "left_front_leg": (2, 21, -4),
}
ARMADILLO_CUBES = [
    ("body", (0, 40), (-4, -7, -10), (8, 8, 12), False),
    ("tail", (44, 53), (-0.5, -0.0865, 0.0933), (1, 6, 1), False),
    ("head_cube", (43, 15), (-1.5, -1, -1), (3, 5, 2), False),
    ("right_ear", (43, 10), (-2, -3, 0), (2, 5, 0), False),
    ("left_ear", (47, 10), (0, -3, 0), (2, 5, 0), False),
    ("right_hind_leg", (51, 31), (-1, 0, -1), (2, 3, 2), False),
    ("left_hind_leg", (42, 31), (-1, 0, -1), (2, 3, 2), False),
    ("right_front_leg", (51, 43), (-1, 0, -1), (2, 3, 2), False),
    ("left_front_leg", (42, 43), (-1, 0, -1), (2, 3, 2), False),
]
ARMADILLO_SHELL = [("body", (0, 20), (-4, -7, -10), (8, 8, 12), False, 0.3)]
ARMADILLO_FRAME, ARMADILLO_CLOSEUP = (14, -8, 28, 18), ((30, 20), (0, 18))
add_bred("armadillo", "assets/minecraft/textures/entity/armadillo/armadillo.png", ARMADILLO_CUBES,
         ARMADILLO_PIVOTS, ARMADILLO_FRAME, ARMADILLO_CLOSEUP, ARMADILLO_FAMILIES, ARMADILLO_EXTRA, HORSE_VIEWS,
         ARMADILLO_SHELL)


# The strider, from AdultStriderModel, at rest. The six bristle planes hang
# from the body and turn out to the sides.
STRIDER_FAMILIES = {
    "lavaskaters": ["lava_glide", "bank_step", "trail_blazer"],
    "emberbloods": ["warm_core", "soul_warmth", "lava_bath"],
    "stringers": ["long_bristles", "shed_hair", "thick_mane"],
    "ferriers": ["steady_saddle", "fungus_rush", "rider_shelter"],
    "raincloaks": ["oily_skin", "ash_hide", "fever_blood"],
}
STRIDER_EXTRA = bred_extra(STRIDER_FAMILIES, {
    "lavaskaters": ["lava_glide", "trail_blazer"], "emberbloods": ["soul_warmth", "lava_bath"],
    "stringers": ["long_bristles", "thick_mane"], "ferriers": ["steady_saddle", "rider_shelter"],
    "raincloaks": ["ash_hide", "fever_blood"],
}, "emberbloods")
STRIDER_BODY = (0, 1, 0)
STRIDER_PIVOTS = {
    "body": STRIDER_BODY, "right_leg": (-4, 8, 0), "left_leg": (4, 8, 0),
    "right_bottom_bristle": child_pivot(STRIDER_BODY, (-8, 4, -8), (0, 0, -70)),
    "right_middle_bristle": child_pivot(STRIDER_BODY, (-8, -1, -8), (0, 0, -65)),
    "right_top_bristle": child_pivot(STRIDER_BODY, (-8, -5, -8), (0, 0, -50)),
    "left_top_bristle": child_pivot(STRIDER_BODY, (8, -6, -8), (0, 0, 50)),
    "left_middle_bristle": child_pivot(STRIDER_BODY, (8, -2, -8), (0, 0, 65)),
    "left_bottom_bristle": child_pivot(STRIDER_BODY, (8, 3, -8), (0, 0, 70)),
}
STRIDER_CUBES = [
    ("body", (0, 0), (-8, -6, -8), (16, 14, 16), False),
    ("right_leg", (0, 32), (-2, 0, -2), (4, 16, 4), False),
    ("left_leg", (0, 55), (-2, 0, -2), (4, 16, 4), False),
    ("right_bottom_bristle", (16, 65), (-12, 0, 0), (12, 0, 16), True),
    ("right_middle_bristle", (16, 49), (-12, 0, 0), (12, 0, 16), True),
    ("right_top_bristle", (16, 33), (-12, 0, 0), (12, 0, 16), True),
    ("left_top_bristle", (16, 33), (0, 0, 0), (12, 0, 16), False),
    ("left_middle_bristle", (16, 49), (0, 0, 0), (12, 0, 16), False),
    ("left_bottom_bristle", (16, 65), (0, 0, 0), (12, 0, 16), False),
]
STRIDER_FRAME, STRIDER_CLOSEUP = (24, 20, 48, 46), ((50, 48), (0, 2))
for key, name in (("strider", "strider"), ("strider_cold", "strider_cold")):
    add_bred(key, "assets/minecraft/textures/entity/strider/" + name + ".png", STRIDER_CUBES, STRIDER_PIVOTS,
             STRIDER_FRAME, STRIDER_CLOSEUP, STRIDER_FAMILIES, STRIDER_EXTRA, [(-30, 15), (150, 15), (-90, 5)])


# The nautilus, from NautilusModel, with the bones of the zombie nautilus.
NAUTILUS_FAMILIES = {
    "siphoners": ["jet_siphon", "quick_jet", "ram_jet"],
    "chamberers": ["deep_chambers", "float_shell", "abyss_shell"],
    "breathgivers": ["lingering_breath", "bubble_ring", "lantern_eye"],
    "pufferhunters": ["puffer_bane", "grudge_charge", "guard_charge"],
    "nacreshells": ["pearl_shell", "thick_whorl", "armor_fit"],
}
NAUTILUS_EXTRA = bred_extra(NAUTILUS_FAMILIES, {
    "siphoners": ["jet_siphon", "ram_jet"], "chamberers": ["deep_chambers", "abyss_shell"],
    "breathgivers": ["bubble_ring", "lantern_eye"], "pufferhunters": ["grudge_charge", "guard_charge"],
    "nacreshells": ["pearl_shell", "thick_whorl"],
}, "chamberers")
add_bred("nautilus", "assets/minecraft/textures/entity/nautilus/nautilus.png", ZOMBIE_NAUTILUS_CUBES,
         ZOMBIE_NAUTILUS_PIVOTS, ZOMBIE_NAUTILUS_FRAME, ZOMBIE_NAUTILUS_CLOSEUP, NAUTILUS_FAMILIES,
         NAUTILUS_EXTRA, [(145, 15), (-35, -30), (-90, 5)])


# The sulfur cube, from SulfurCubeModel: a see-through outer cube, and an
# inner cube with its own texture.
SULFUR_CUBE_FAMILIES = {
    "gulpers": ["deep_gulp", "strong_digest", "tight_seal"],
    "rebounders": ["rubber_skin", "slick_skin", "air_pocket"],
    "fissioners": ["triple_split", "heir_split", "slime_fed"],
    "brimstoners": ["ember_core", "steady_fuse", "stink_cloud"],
    "crusters": ["hard_rind", "fire_crust", "heavy_core"],
}
SULFUR_CUBE_EXTRA = bred_extra(SULFUR_CUBE_FAMILIES, {
    "gulpers": ["deep_gulp", "tight_seal"], "rebounders": ["rubber_skin", "air_pocket"],
    "fissioners": ["triple_split", "slime_fed"], "brimstoners": ["ember_core", "stink_cloud"],
    "crusters": ["hard_rind", "heavy_core"],
}, "brimstoners")
SULFUR_CUBE_CUBES = [("body", (0, 0), (-9, -9, -9), (18, 18, 18), False)]
SULFUR_CUBE_FRAME, SULFUR_CUBE_CLOSEUP = (16, 0, 32, 30), ((34, 32), (0, 15))
add_bred("sulfur_cube", "assets/minecraft/textures/entity/sulfur_cube/sulfur_cube_outer.png", SULFUR_CUBE_CUBES,
         {"body": (0, 15, 0)}, SULFUR_CUBE_FRAME, SULFUR_CUBE_CLOSEUP, SULFUR_CUBE_FAMILIES, SULFUR_CUBE_EXTRA,
         [(-30, 20), (150, 20), (-30, -35)])
BRED_INNER["sulfur_cube"] = ("assets/minecraft/textures/entity/sulfur_cube/sulfur_cube_inner.png",
                             [("body", (0, 36), (-8, -8, -8), (16, 16, 16), False)])


# The villager, from VillagerModel: the illager head with a nose, a body
# with a jacket over it, the crossed arms, and legs. The hat and its rim are
# for the professions that wear a hat. The texture is a stack of 3 layers: the
# skin, the type of the biome, and the profession. The previews of the
# villager put the layers together before they draw it.
VILLAGER_FAMILIES = {
    "tillers": ["green_thumb", "full_harvest", "bulk_buyer", "herd_keeper", "seed_saver", "smokehouse"],
    "smiths": ["forge_arm", "golem_caller", "tempered_steel", "door_bar", "mail_shirt", "bell_ringer"],
    "scholars": ["bookworm", "map_reader", "herb_healer", "cure_lore", "archivist", "star_chart"],
    "crafters": ["fine_fletching", "supple_leather", "haggler", "market_day", "peddler", "trap_maker"],
    "wanderers": ["quick_feet", "hide_away", "lucky_find", "strange_tales", "hard_knocks", "second_chance"],
}
VILLAGER_EXTRA = bred_extra(VILLAGER_FAMILIES, {
    "tillers": ["green_thumb", "bulk_buyer"], "smiths": ["forge_arm", "mail_shirt"],
    "scholars": ["bookworm", "herb_healer"], "crafters": ["haggler", "market_day"],
    "wanderers": ["quick_feet", "hard_knocks"],
}, "wanderers")
VILLAGER_PIVOTS = dict(VINDICATOR_PIVOTS, hat_rim=(0, 0, 0, -90, 0, 0))
VILLAGER_HAT = [("head", (32, 0), (-4, -10, -4), (8, 10, 8), False, 0.51)]
VILLAGER_RIM = [("hat_rim", (30, 47), (-8, -8, -6), (16, 16, 1), False)]
add_bred("villager", "assets/minecraft/textures/entity/villager/villager.png", VINDICATOR_CUBES + VILLAGER_RIM,
         VILLAGER_PIVOTS, (11, 13, 22, 39), ((26, 40), (0, 5)), VILLAGER_FAMILIES, VILLAGER_EXTRA,
         [(-35, 15), (145, 20), (-90, 5)], PILLAGER_COAT + VILLAGER_HAT)


# The zombie villager, from ZombieVillagerModel: the villager head, body,
# and jacket, and the arms of a zombie, 4x12x4 at uv (44, 22), held forward
# as AnimationUtils.animateZombieArms does. It uses the villager genes.
ZOMBIE_VILLAGER_PIVOTS = dict(VILLAGER_PIVOTS, right_arm=(-5, 2, 0, -85, 6, 0), left_arm=(5, 2, 0, -85, -6, 0))
ZOMBIE_VILLAGER_CUBES = VINDICATOR_CUBES[:3] + [
    ("right_arm", (44, 22), (-3, -2, -2), (4, 12, 4), False),
    ("left_arm", (44, 22), (-1, -2, -2), (4, 12, 4), True),
] + VINDICATOR_CUBES[6:] + VILLAGER_RIM
add_bred("zombie_villager", "assets/minecraft/textures/entity/zombie_villager/zombie_villager.png",
         ZOMBIE_VILLAGER_CUBES, ZOMBIE_VILLAGER_PIVOTS, (11, 13, 22, 39), ((26, 40), (0, 5)), VILLAGER_FAMILIES,
         VILLAGER_EXTRA, [(-35, 15), (145, 20), (-90, 5)],
         [("body", (0, 38), (-4, 0, -3), (8, 20, 6), False, 0.05)] + VILLAGER_HAT)


# The wandering trader, from VillagerModel with the hat: the hat is its
# hood. It has one texture.
WANDERING_TRADER_FAMILIES = {
    "packmasters": ["third_llama", "llama_guard"], "bargainers": ["fair_price", "buyers_market"],
    "veilwalkers": ["deep_veil", "shared_veil"], "curators": ["rare_stock", "map_trade"],
    "wayrunners": ["fast_escape", "smoke_step"],
}
WANDERING_TRADER_EXTRA = bred_extra(WANDERING_TRADER_FAMILIES, {
    "packmasters": ["third_llama"], "bargainers": ["fair_price"], "veilwalkers": ["deep_veil"],
    "curators": ["rare_stock"], "wayrunners": ["fast_escape"],
}, "veilwalkers")
add_bred("wandering_trader", "assets/minecraft/textures/entity/wandering_trader/wandering_trader.png",
         VINDICATOR_CUBES, VILLAGER_PIVOTS, (11, 13, 22, 39), ((26, 40), (0, 5)), WANDERING_TRADER_FAMILIES,
         WANDERING_TRADER_EXTRA, [(-35, 15), (145, 20), (-90, 5)], PILLAGER_COAT + VILLAGER_HAT)


# The fish. Their textures are 32x32. The fins are flat: a box with a
# size of 0 on one axis. The views of the fish look at them from the side
# and from above.
COD_FAMILIES = {
    "schoolers": ["tight_school", "bait_ball"], "swiftfins": ["quick_fin", "flash_turn"],
    "deepdwellers": ["cold_blood", "deep_diver"], "shadowbacks": ["countershade", "kelp_hide"],
    "shorehuggers": ["gulp_air", "flop_back"],
}
COD_PIVOTS = {
    "body": (0, 22, 0), "head": (0, 22, 0), "nose": (0, 22, -3),
    "right_fin": (-1, 23, 0, 0, 0, -45), "left_fin": (1, 23, 0, 0, 0, 45),
    "tail_fin": (0, 22, 7), "top_fin": (0, 20, 0),
}
COD_CUBES = [
    ("body", (0, 0), (-1, -2, 0), (2, 4, 7), False),
    ("head", (11, 0), (-1, -2, -3), (2, 4, 3), False),
    ("nose", (0, 0), (-1, -2, -1), (2, 3, 1), False),
    ("right_fin", (22, 1), (-2, 0, -1), (2, 0, 2), False),
    ("left_fin", (22, 4), (0, 0, -1), (2, 0, 2), False),
    ("tail_fin", (22, 3), (0, -2, 0), (0, 4, 4), False),
    ("top_fin", (20, -6), (0, -1, -1), (0, 1, 6), False),
]
FISH_FRAME, FISH_CLOSEUP = (14, -10, 28, 22), ((30, 24), (0, 20))
FISH_VIEWS = [(-35, 15), (145, 20), (-90, 5)]
NOCULL = set()


def wild_extra(families):
    """The extra columns of the sheets of a wild species: its first gene of each family."""
    return bred_extra(families, {k: v[:1] for k, v in families.items()}, next(iter(families)))


NOCULL.update(("cod", "salmon", "tropical_fish", "tropical_fish_b"))
add_bred("cod", "assets/minecraft/textures/entity/fish/cod.png", COD_CUBES, COD_PIVOTS, FISH_FRAME, FISH_CLOSEUP,
         COD_FAMILIES, wild_extra(COD_FAMILIES), FISH_VIEWS)

# The salmon, from SalmonModel: a body in two parts, a head, a tail fin on
# the back part, two top fins, and two side fins.
SALMON_FAMILIES = {
    "upstreamers": ["current_rider", "river_homing"], "bulkfins": ["big_run", "thick_flesh"],
    "skyleapers": ["high_breach", "rapids_leap"], "searunners": ["salt_tolerance", "deep_run"],
    "silverskins": ["mirror_scales", "run_red"],
}
SALMON_PIVOTS = {
    "body_front": (0, 20, -7.2), "body_back": (0, 20, 0.8), "head": (0, 20, -7.2), "back_fin": (0, 20, 8.8),
    "top_front_fin": (0, 15.5, -2.2), "top_back_fin": (0, 15.5, -0.2),
    "right_fin": (-1.5, 21.5, -7.2, 0, 0, -45), "left_fin": (1.5, 21.5, -7.2, 0, 0, 45),
}
SALMON_CUBES = [
    ("body_front", (0, 0), (-1.5, -2.5, 0), (3, 5, 8), False),
    ("body_back", (0, 13), (-1.5, -2.5, 0), (3, 5, 8), False),
    ("head", (22, 0), (-1, -2, -3), (2, 4, 3), False),
    ("back_fin", (20, 10), (0, -2.5, 0), (0, 5, 6), False),
    ("top_front_fin", (2, 1), (0, 0, 0), (0, 2, 3), False),
    ("top_back_fin", (0, 2), (0, 0, 0), (0, 2, 4), False),
    ("right_fin", (-4, 0), (-2, 0, 0), (2, 0, 2), False),
    ("left_fin", (0, 0), (0, 0, 0), (2, 0, 2), False),
]
add_bred("salmon", "assets/minecraft/textures/entity/fish/salmon.png", SALMON_CUBES, SALMON_PIVOTS,
         (20, -3, 40, 34), ((42, 36), (0, 20)), SALMON_FAMILIES, wild_extra(SALMON_FAMILIES), FISH_VIEWS)

# The tropical fish, from TropicalFishSmallModel (shape a) and
# TropicalFishLargeModel (shape b). The texture is the base texture of the
# shape, in the base color, with a pattern texture over it in the pattern
# color. The previews of the tropical fish put these together.
TROPICAL_FISH_FAMILIES = {
    "reefblenders": ["coral_blend", "sand_blend"], "falseyes": ["tail_eye", "eye_bar"],
    "bluffers": ["puffer_bluff", "fin_flare"], "cleaners": ["cleaner_dance", "parasite_pick"],
    "reefschoolers": ["mixed_shoal", "coral_home"],
}
TROPICAL_A_PIVOTS = {
    "body": (0, 22, 0), "tail": (0, 22, 3), "right_fin": (-1, 22.5, 0, 0, 45, 0),
    "left_fin": (1, 22.5, 0, 0, -45, 0), "top_fin": (0, 20.5, -3),
}
TROPICAL_A_CUBES = [
    ("body", (0, 0), (-1, -1.5, -3), (2, 3, 6), False),
    ("tail", (22, -6), (0, -1.5, 0), (0, 3, 6), False),
    ("right_fin", (2, 16), (-2, -1, 0), (2, 2, 0), False),
    ("left_fin", (2, 12), (0, -1, 0), (2, 2, 0), False),
    ("top_fin", (10, -5), (0, -3, 0), (0, 3, 6), False),
]
TROPICAL_B_PIVOTS = {
    "body": (0, 19, 0), "tail": (0, 19, 3), "right_fin": (-1, 20, 0, 0, 45, 0),
    "left_fin": (1, 20, 0, 0, -45, 0), "top_fin": (0, 16, -3), "bottom_fin": (0, 22, -3),
}
TROPICAL_B_CUBES = [
    ("body", (0, 20), (-1, -3, -3), (2, 6, 6), False),
    ("tail", (21, 16), (0, -3, 0), (0, 6, 5), False),
    ("right_fin", (2, 16), (-2, 0, 0), (2, 2, 0), False),
    ("left_fin", (2, 12), (0, 0, 0), (2, 2, 0), False),
    ("top_fin", (20, 11), (0, -4, 0), (0, 4, 6), False),
    ("bottom_fin", (20, 21), (0, 0, 0), (0, 4, 6), False),
]
# The pufferfish, from PufferfishBigModel, PufferfishMidModel, and
# PufferfishSmallModel. The 3 puff states share one texture. The spines
# and the fins are flat boxes, each on its own bone.
PUFFERFISH_FAMILIES = {
    "swellers": ["quick_puff", "long_puff"], "venomspines": ["deep_sting", "nerve_toxin"],
    "glarers": ["warning_yellow", "bright_spines"], "rockhiders": ["sand_rest", "coral_nook"],
    "tidedrifters": ["air_gulp", "warm_drift"],
}
PUFFERFISH_BIG = [
    ("body", (0, 0), (-4, -8, -4), (8, 8, 8), False, (0, 22, 0)),
    ("right_blue_fin", (24, 0), (-2, 0, -1), (2, 1, 2), False, (-4, 15, -2)),
    ("left_blue_fin", (24, 3), (0, 0, -1), (2, 1, 2), False, (4, 15, -2)),
    ("top_front_fin", (15, 17), (-4, -1, 0), (8, 1, 0), False, (0, 14, -4, 45, 0, 0)),
    ("top_middle_fin", (14, 16), (-4, -1, 0), (8, 1, 1), False, (0, 14, 0)),
    ("top_back_fin", (23, 18), (-4, -1, 0), (8, 1, 0), False, (0, 14, 4, -45, 0, 0)),
    ("right_front_fin", (5, 17), (-1, -8, 0), (1, 8, 0), False, (-4, 22, -4, 0, -45, 0)),
    ("left_front_fin", (1, 17), (0, -8, 0), (1, 8, 0), False, (4, 22, -4, 0, 45, 0)),
    ("bottom_front_fin", (15, 20), (-4, 0, 0), (8, 1, 0), False, (0, 22, -4, -45, 0, 0)),
    ("bottom_middle_fin", (15, 20), (-4, 0, 0), (8, 1, 0), False, (0, 22, 0)),
    ("bottom_back_fin", (15, 20), (-4, 0, 0), (8, 1, 0), False, (0, 22, 4, 45, 0, 0)),
    ("right_back_fin", (9, 17), (-1, -8, 0), (1, 8, 0), False, (-4, 22, 4, 0, 45, 0)),
    ("left_back_fin", (9, 17), (0, -8, 0), (1, 8, 0), False, (4, 22, 4, 0, -45, 0)),
]
PUFFERFISH_MID = [
    ("body", (12, 22), (-2.5, -5, -2.5), (5, 5, 5), False, (0, 22, 0)),
    ("right_blue_fin", (24, 0), (-2, 0, 0), (2, 0, 2), False, (-2.5, 18, -1.5)),
    ("left_blue_fin", (24, 3), (0, 0, 0), (2, 0, 2), False, (2.5, 18, -1.5)),
    ("top_front_fin", (19, 17), (-2.5, -1, 0), (5, 1, 0), False, (0, 17, -2.5, 45, 0, 0)),
    ("top_back_fin", (11, 17), (-2.5, -1, 0), (5, 1, 0), False, (0, 17, 2.5, -45, 0, 0)),
    ("right_front_fin", (5, 17), (-1, -5, 0), (1, 5, 0), False, (-2.5, 22, -2.5, 0, -45, 0)),
    ("right_back_fin", (9, 17), (-1, -5, 0), (1, 5, 0), False, (-2.5, 22, 2.5, 0, 45, 0)),
    ("left_back_fin", (1, 17), (0, -5, 0), (1, 5, 0), False, (2.5, 22, 2.5, 0, -45, 0)),
    ("left_front_fin", (1, 17), (0, -5, 0), (1, 5, 0), False, (2.5, 22, -2.5, 0, 45, 0)),
    ("bottom_back_fin", (18, 20), (0, 0, 0), (5, 1, 0), False, (-2.5, 22, 2.5, 45, 0, 0)),
    ("bottom_front_fin", (17, 19), (-2.5, 0, 0), (5, 1, 1), False, (0, 22, -2.5, -45, 0, 0)),
]
PUFFERFISH_SMALL = [
    ("body", (0, 27), (-1.5, -2, -1.5), (3, 2, 3), False, (0, 23, 0)),
    ("right_eye", (24, 6), (-1.5, 0, -1.5), (1, 1, 1), False, (0, 20, 0)),
    ("left_eye", (28, 6), (0.5, 0, -1.5), (1, 1, 1), False, (0, 20, 0)),
    ("back_fin", (-3, 0), (-1.5, 0, 0), (3, 0, 3), False, (0, 22, 1.5)),
    ("right_fin", (25, 0), (-1, 0, 0), (1, 0, 2), False, (-1.5, 22, -1.5)),
    ("left_fin", (25, 0), (0, 0, 0), (1, 0, 2), False, (1.5, 22, -1.5)),
]
for key, parts in (("pufferfish", PUFFERFISH_BIG), ("pufferfish_mid", PUFFERFISH_MID),
                   ("pufferfish_small", PUFFERFISH_SMALL)):
    add_bred(key, "assets/minecraft/textures/entity/fish/pufferfish.png", [p[:5] for p in parts],
             {p[0]: p[5] for p in parts}, (14, -8, 28, 26), FISH_CLOSEUP, PUFFERFISH_FAMILIES,
             wild_extra(PUFFERFISH_FAMILIES), FISH_VIEWS)
    NOCULL.add(key)

# The previews show 4 tropical fish: 2 of each shape, with other patterns
# and colors.
for key, look in (("tropical_fish", "a:1:orange:white"), ("tropical_fish_a4", "a:4:cyan:yellow"),
                  ("tropical_fish_b", "b:2:red:white"), ("tropical_fish_b6", "b:6:blue:yellow")):
    shape = look[0]
    add_bred(key, "tropical:" + look, TROPICAL_A_CUBES if shape == "a" else TROPICAL_B_CUBES,
             TROPICAL_A_PIVOTS if shape == "a" else TROPICAL_B_PIVOTS, FISH_FRAME, FISH_CLOSEUP,
             TROPICAL_FISH_FAMILIES, wild_extra(TROPICAL_FISH_FAMILIES), FISH_VIEWS)
    NOCULL.add(key)


# The squid, from SquidModel: a body and eight arms round its base. The
# glow squid has the same model, and it uses the squid genes.
SQUID_FAMILIES = {
    "murkers": ["dense_ink", "decoy_ink"], "pulsers": ["jet_pulse", "shore_jet"],
    "gloomdwellers": ["deep_eyes", "pressure_skin"], "clingers": ["sucker_grip", "ink_lash"],
    "chromatics": ["skin_flash", "dazzle_bands"],
}
SQUID_PIVOTS = {"body": (0, 8, 0)}
SQUID_CUBES = [("body", (0, 0), (-6, -8, -6), (12, 16, 12), False)]
for i in range(8):
    angle = -i * math.pi / 4 + math.pi / 2
    SQUID_PIVOTS["tentacle" + str(i)] = (math.cos(angle) * 5, 15, math.sin(angle) * 5, 0,
                                         math.degrees(angle), 0)
    SQUID_CUBES.append(("tentacle" + str(i), (48, 0), (-1, 0, -1), (2, 18, 2), False))
for key in ("squid", "glow_squid"):
    add_bred(key, "assets/minecraft/textures/entity/squid/" + key + ".png", SQUID_CUBES, SQUID_PIVOTS,
             (16, 2, 32, 38), ((34, 40), (0, 17)), SQUID_FAMILIES, wild_extra(SQUID_FAMILIES),
             [(-35, 15), (145, 20), (-90, 5)])


# The bat, from BatModel, in flight: the wings and their tips are flat, and
# the previews give them a part of a beat (a turn round y), so that they show
# from the side and from above as well as from the front.
BAT_FAMILIES = {
    "echoers": ["sonar_ping", "wall_sense"], "hangers": ["tight_grip", "deep_roost"],
    "flitters": ["membrane_dart", "zig_flight", "phantom_wing"], "guanobats": ["guano_drop", "mushroom_bed"],
    "colonials": ["huddle_roost", "colony_alarm"],
}
BAT_PIVOTS = {
    "body": (0, 17, 0), "head": (0, 17, 0), "right_ear": (-1.5, 15, 0), "left_ear": (1.1, 14, 0),
    "right_wing": (-1.5, 17, 0, 0, 30, 0), "right_wing_tip": (-3.2, 17, 1, 0, 55, 0),
    "left_wing": (1.5, 17, 0, 0, -30, 0), "left_wing_tip": (3.2, 17, 1, 0, -55, 0), "feet": (0, 22, 0),
}
BAT_CUBES = [
    ("body", (0, 0), (-1.5, 0, -1), (3, 5, 2), False),
    ("head", (0, 7), (-2, -3, -1), (4, 3, 2), False),
    ("right_ear", (1, 15), (-2.5, -4, 0), (3, 5, 0), False),
    ("left_ear", (8, 15), (-0.1, -3, 0), (3, 5, 0), False),
    ("right_wing", (12, 0), (-2, -2, 0), (2, 7, 0), False),
    ("right_wing_tip", (16, 0), (-6, -2, 0), (6, 8, 0), False),
    ("left_wing", (12, 7), (0, -2, 0), (2, 7, 0), False),
    ("left_wing_tip", (16, 8), (0, -2, 0), (6, 8, 0), False),
    ("feet", (16, 16), (-1.5, 0, 0), (3, 2, 0), False),
]
add_bred("bat", "assets/minecraft/textures/entity/bat/bat.png", BAT_CUBES, BAT_PIVOTS, (12, -4, 24, 16),
         ((26, 18), (0, 18)), BAT_FAMILIES, wild_extra(BAT_FAMILIES), [(-20, 10), (160, 20), (-90, 5)])
NOCULL.add("bat")


# The parrot, from ParrotModel, standing. It has 5 color variants with one
# layout. The child parts of the head turn with the head; the previews add
# their offsets.
PARROT_FAMILIES = {
    "mimers": ["creeper_hiss", "far_mimic"], "shouldermates": ["lookout", "feather_fall"],
    "dancers": ["party_wing", "dance_call"], "brightplumes": ["jungle_jewel", "molt_gift"],
    "canopyfliers": ["canopy_speed", "cookie_wise"],
}
PARROT_PIVOTS = {
    "body": (0, 16.5, -3, 28.3, 0, 0), "tail": (0, 21.07, 1.16, 58.2, 0, 0),
    "left_wing": (1.5, 16.94, -2.76, -40, -180, 0), "right_wing": (-1.5, 16.94, -2.76, -40, -180, 0),
    "head": (0, 15.69, -2.76), "head2": (0, 13.69, -3.76), "beak1": (0, 15.19, -4.26), "beak2": (0, 13.94, -5.21),
    "feather": (0, 13.54, -2.61, -12.7, 0, 0), "left_leg": (1, 22, -1.05), "right_leg": (-1, 22, -1.05),
}
PARROT_CUBES = [
    ("body", (2, 8), (-1.5, 0, -1.5), (3, 6, 3), False),
    ("tail", (22, 1), (-1.5, -1, -1), (3, 4, 1), False),
    ("left_wing", (19, 8), (-0.5, 0, -1.5), (1, 5, 3), False),
    ("right_wing", (19, 8), (-0.5, 0, -1.5), (1, 5, 3), False),
    ("head", (2, 2), (-1, -1.5, -1), (2, 3, 2), False),
    ("head2", (10, 0), (-1, -0.5, -2), (2, 1, 4), False),
    ("beak1", (11, 7), (-0.5, -1, -0.5), (1, 2, 1), False),
    ("beak2", (16, 7), (-0.5, 0, -0.5), (1, 2, 1), False),
    ("feather", (2, 18), (0, -4, -2), (0, 5, 4), False),
    ("left_leg", (14, 18), (-0.5, 0, -0.5), (1, 2, 1), False),
    ("right_leg", (14, 18), (-0.5, 0, -0.5), (1, 2, 1), False),
]
for name in ("red_blue", "blue", "green", "yellow_blue", "grey"):
    add_bred("parrot" if name == "red_blue" else "parrot_" + name,
             "assets/minecraft/textures/entity/parrot/parrot_" + name + ".png", PARROT_CUBES, PARROT_PIVOTS,
             (8, -10, 16, 16), ((18, 18), (0, 17)), PARROT_FAMILIES, wild_extra(PARROT_FAMILIES),
             [(-35, 15), (145, 20), (-90, 5)])
    NOCULL.add("parrot" if name == "red_blue" else "parrot_" + name)


# The allay, from AllayModel, in flight: a head, a body with a cloak under
# it, two arms, and two flat wings, which open back from the body.
ALLAY_FAMILIES = {
    "collectors": ["wide_search", "kin_sorter"], "chimers": ["twin_chime", "shard_saver"],
    "songkeepers": ["note_follower", "lullaby"], "wisps": ["ghost_flight", "phase_dodge"],
    "freebirds": ["raider_ward", "sky_escape"],
}
ALLAY_PIVOTS = {
    "head": (0, 19.51, 0), "body": (0, 19.5, 0), "right_arm": (-1.75, 20, 0), "left_arm": (1.75, 20, 0),
    "right_wing": (-0.5, 19.5, 0.6, 25, -45, 0), "left_wing": (0.5, 19.5, 0.6, 25, 45, 0),
}
ALLAY_CUBES = [
    ("head", (0, 0), (-2.5, -5, -2.5), (5, 5, 5), False),
    ("body", (0, 10), (-1.5, 0, -1), (3, 4, 2), False),
    ("right_arm", (23, 0), (-0.75, -0.5, -1), (1, 4, 2), False),
    ("left_arm", (23, 6), (-0.25, -0.5, -1), (1, 4, 2), False),
    ("right_wing", (16, 14), (0, 1, 0), (0, 5, 8), False),
    ("left_wing", (16, 14), (0, 1, 0), (0, 5, 8), False),
]
ALLAY_CLOAK = [("body", (0, 16), (-1.5, 0, -1), (3, 5, 2), False, -0.2)]
add_bred("allay", "assets/minecraft/textures/entity/allay/allay.png", ALLAY_CUBES, ALLAY_PIVOTS, (10, -6, 20, 16),
         ((22, 18), (0, 19)), ALLAY_FAMILIES, wild_extra(ALLAY_FAMILIES), [(-35, 15), (145, 20), (-90, 5)],
         ALLAY_CLOAK)
NOCULL.add("allay")


# The elder guardian, from GuardianModel with the elder texture. The game
# draws it 2.35 times larger than the guardian. The previews draw it at the
# size of the guardian, and the metric scales the views.
ELDER_GUARDIAN_FAMILIES = {
    "cursekeepers": ["deep_curse", "wide_curse"], "beamlords": ["twin_gaze", "quick_lock"],
    "spinewardens": ["long_spines", "spine_volley"], "tidecallers": ["monument_drag", "bubble_snare"],
    "monumentkeepers": ["monument_call", "tide_heal"],
}
add_bred("elder_guardian", "assets/minecraft/textures/entity/guardian/guardian_elder.png", GUARDIAN_CUBES,
         GUARDIAN_PIVOTS, (24, 6, 48, 44), ((50, 46), (0, 16)), ELDER_GUARDIAN_FAMILIES,
         wild_extra(ELDER_GUARDIAN_FAMILIES), [(-30, 15), (150, 20), (-90, 5)])


# The wither, from WitherBossModel: three heads, the shoulders, the rib
# cage (the spine with three ribs), and the tail. The game draws it 2 times
# larger. It has a normal and a blue (invulnerable) texture.
WITHER_FAMILIES = {
    "skullcasters": ["triple_volley", "seeker_skulls"], "ashshields": ["early_armor", "soul_plating"],
    "soulburners": ["withering_curse", "soul_fire_aura"], "ruiners": ["rending_charge", "quake_birth"],
    "legionlords": ["skeleton_host", "bone_command"],
}
WITHER_PIVOTS = {
    "shoulders": (0, 0, 0), "ribcage": (-2, 6.9, -0.5, 11.7, 0, 0), "tail": (-2, 16.69, 1.53, 47.7, 0, 0),
    "center_head": (0, 0, 0), "right_head": (-8, 4, 0), "left_head": (10, 4, 0),
}
WITHER_CUBES = [
    ("shoulders", (0, 16), (-10, 3.9, -0.5), (20, 3, 3), False),
    ("ribcage", (0, 22), (0, 0, 0), (3, 10, 3), False),
    ("ribcage", (24, 22), (-4, 1.5, 0.5), (11, 2, 2), False),
    ("ribcage", (24, 22), (-4, 4, 0.5), (11, 2, 2), False),
    ("ribcage", (24, 22), (-4, 6.5, 0.5), (11, 2, 2), False),
    ("tail", (12, 22), (0, 0, 0), (3, 6, 3), False),
    ("center_head", (0, 0), (-4, -4, -4), (8, 8, 8), False),
    ("right_head", (32, 0), (-4, -4, -4), (6, 6, 6), False),
    ("left_head", (32, 0), (-4, -4, -4), (6, 6, 6), False),
]
for key, name in (("wither", "wither"), ("wither_blue", "wither_invulnerable")):
    add_bred(key, "assets/minecraft/textures/entity/wither/" + name + ".png", WITHER_CUBES, WITHER_PIVOTS,
             (20, 12, 40, 36), ((42, 38), (0, 6)), WITHER_FAMILIES, wild_extra(WITHER_FAMILIES),
             [(-30, 10), (150, 15), (-90, 5)])


# The warden, from WardenModel: a body with two flat rib cages on its front,
# a head with two flat tendrils, two arms, and two legs. The texture is
# 128x128. The glow layers (the tendrils, the heart, and the spots) are not
# in the previews.
WARDEN_FAMILIES = {
    "listeners": ["long_ear", "deep_hearing"], "scenters": ["keen_scent", "trail_scent"],
    "resonators": ["double_boom", "wide_boom"], "darkbringers": ["deep_pulse", "sculk_bloom"],
    "crushers": ["bulwark_breaker", "burrow_ambush"],
}
WARDEN_PIVOTS = {
    "body": (0, 3, 0), "right_ribcage": (-7, 1, -4), "left_ribcage": (7, 1, -4), "head": (0, -10, 0),
    "right_tendril": (-8, -22, 0), "left_tendril": (8, -22, 0), "right_arm": (-13, -10, 1),
    "left_arm": (13, -10, 1), "right_leg": (-5.9, 11, 0), "left_leg": (5.9, 11, 0),
}
WARDEN_CUBES = [
    ("body", (0, 0), (-9, -13, -4), (18, 21, 11), False),
    ("right_ribcage", (90, 11), (-2, -11, -0.1), (9, 21, 0), False),
    ("left_ribcage", (90, 11), (-7, -11, -0.1), (9, 21, 0), True),
    ("head", (0, 32), (-8, -16, -5), (16, 16, 10), False),
    ("right_tendril", (52, 32), (-16, -13, 0), (16, 16, 0), False),
    ("left_tendril", (58, 0), (0, -13, 0), (16, 16, 0), False),
    ("right_arm", (44, 50), (-4, 0, -4), (8, 28, 8), False),
    ("left_arm", (0, 58), (-4, 0, -4), (8, 28, 8), False),
    ("right_leg", (76, 48), (-3.1, 0, -3), (6, 13, 6), False),
    ("left_leg", (76, 76), (-2.9, 0, -3), (6, 13, 6), False),
]
add_bred("warden", "assets/minecraft/textures/entity/warden/warden.png", WARDEN_CUBES, WARDEN_PIVOTS,
         (24, 30, 48, 56), ((50, 58), (0, -4)), WARDEN_FAMILIES, wild_extra(WARDEN_FAMILIES),
         [(-30, 10), (150, 15), (-90, 5)])
NOCULL.add("warden")


# The ender dragon, from EnderDragonModel, at rest: the wings are flat and
# open, the neck and the tail are straight. The texture is 256x256. The game
# draws the dragon at the size of its model. The glow layer of the eyes is
# not in the previews.
ENDER_DRAGON_FAMILIES = {
    "crystalwardens": ["caged_crystals", "crystal_regrowth"], "breathbearers": ["wide_breath", "breath_volley"],
    "wingstorms": ["gale_wings", "dive_strike"], "voidcallers": ["ender_escort", "mite_brood"],
    "scaleguards": ["arrow_scales", "lift_roar"],
}
DRAGON_BODY = (0, 20, 8)
DRAGON_HEAD = (0, 20, -62)
ENDER_DRAGON_PIVOTS = {"body": DRAGON_BODY, "head": DRAGON_HEAD, "jaw": child_pivot(DRAGON_HEAD, (0, 4, -8))}
ENDER_DRAGON_CUBES = [
    ("head", (176, 44), (-6, -1, -24), (12, 5, 16), False),
    ("head", (112, 30), (-8, -8, -10), (16, 16, 16), False),
    ("head", (0, 0), (-5, -12, -4), (2, 4, 6), True),
    ("head", (112, 0), (-5, -3, -22), (2, 2, 4), True),
    ("head", (0, 0), (3, -12, -4), (2, 4, 6), False),
    ("head", (112, 0), (3, -3, -22), (2, 2, 4), False),
    ("jaw", (176, 65), (-6, 0, -16), (12, 4, 16), False),
    ("body", (0, 0), (-12, -16, -16), (24, 24, 64), False),
] + [("body", (220, 53), (-1, -22, z), (2, 6, 12), False) for z in (-10, 10, 30)]
for i in range(5):
    ENDER_DRAGON_PIVOTS["neck" + str(i)] = (0, 20, -12 - i * 10)
for i in range(12):
    ENDER_DRAGON_PIVOTS["tail" + str(i)] = (0, 10, 60 + i * 10)
for bone in ["neck" + str(i) for i in range(5)] + ["tail" + str(i) for i in range(12)]:
    ENDER_DRAGON_CUBES += [(bone, (192, 104), (-5, -5, -5), (10, 10, 10), False),
                           (bone, (48, 0), (-1, -9, -3), (2, 4, 6), False)]
for side, k in (("left", 1), ("right", -1)):
    wing = child_pivot(DRAGON_BODY, (12 * k, -15, -6))
    ENDER_DRAGON_PIVOTS[side + "_wing"] = wing
    ENDER_DRAGON_PIVOTS[side + "_wing_tip"] = child_pivot(wing, (56 * k, 0, 0))
    x0 = 0 if k > 0 else -56
    ENDER_DRAGON_CUBES += [
        (side + "_wing", (112, 88), (x0, -4, -4), (56, 8, 8), k > 0),
        (side + "_wing", (-56, 88), (x0, 0, 2), (56, 0, 56), k > 0),
        (side + "_wing_tip", (112, 136), (x0, -2, -2), (56, 4, 4), k > 0),
        (side + "_wing_tip", (-56, 144), (x0, 0, 2), (56, 0, 56), k > 0),
    ]
    front = child_pivot(DRAGON_BODY, (12 * k, 0, -6), (74.5, 0, 0))
    front_tip = child_pivot(front, (0, 20, -1), (-28.6, 0, 0))
    rear = child_pivot(DRAGON_BODY, (16 * k, -4, 34), (57.3, 0, 0))
    rear_tip = child_pivot(rear, (0, 32, -4), (28.6, 0, 0))
    ENDER_DRAGON_PIVOTS.update({
        side + "_front_leg": front, side + "_front_leg_tip": front_tip,
        side + "_front_foot": child_pivot(front_tip, (0, 23, 0), (43, 0, 0)),
        side + "_hind_leg": rear, side + "_hind_leg_tip": rear_tip,
        side + "_hind_foot": child_pivot(rear_tip, (0, 31, 4), (43, 0, 0)),
    })
    ENDER_DRAGON_CUBES += [
        (side + "_front_leg", (112, 104), (-4, -4, -4), (8, 24, 8), False),
        (side + "_front_leg_tip", (226, 138), (-3, -1, -3), (6, 24, 6), False),
        (side + "_front_foot", (144, 104), (-4, 0, -12), (8, 4, 16), False),
        (side + "_hind_leg", (0, 0), (-8, -4, -8), (16, 32, 16), False),
        (side + "_hind_leg_tip", (196, 0), (-6, -2, 0), (12, 32, 12), False),
        (side + "_hind_foot", (112, 0), (-9, 0, -20), (18, 6, 24), False),
    ]
add_bred("ender_dragon", "assets/minecraft/textures/entity/enderdragon/dragon.png", ENDER_DRAGON_CUBES,
         ENDER_DRAGON_PIVOTS, (130, 50, 260, 120), ((262, 122), (0, 20)), ENDER_DRAGON_FAMILIES,
         wild_extra(ENDER_DRAGON_FAMILIES), [(-30, 15), (150, 20), (-90, 5)])
NOCULL.add("ender_dragon")


# The finch, a new mob. Its model comes from the files of
# make_finch_model.py, and its textures from make_finch_textures.py. Its
# gene is the beak: the model has a bone for each of the 6 beaks, and it
# shows only the bone of the beak of the finch. The beaks are thus not gene
# visuals: CHOICE_BONES holds the beak bones of the species, and cubes_of
# shows a beak bone only for its gene.
CHOICE_BONES = {}
FINCH_BEAKS = ["ground_beak", "large_ground_beak", "cactus_beak", "warbler_beak", "tree_beak", "vampire_beak"]
FINCH_FAMILIES = {"beaks": FINCH_BEAKS}
FINCH_VARIANTS = ("sooty", "brown", "streaked", "olive", "pale")


def finch_look(baby=False):
    """Return the cubes and the pivots of the finch model, from its JSON file."""
    path = os.path.join(ROOT, "src/main/resources/assets/originofspawns/entity_models",
                        ("finch_baby" if baby else "finch") + ".json")
    with open(path) as f:
        bones = {b["name"]: b for b in json.load(f)["bones"]}
    found = {}

    def pivot(name):
        if name not in found:
            b = bones[name]
            if b["parent"]:
                found[name] = child_pivot(pivot(b["parent"]), tuple(b["pivot"]), tuple(b["rotation"]))
            else:
                found[name] = tuple(b["pivot"]) + tuple(b["rotation"])
        return found[name]

    cubes = [(b["name"], tuple(c["uv"]), tuple(c["from"]), tuple(c["size"]), c["mirror"], tuple(c["inflate"]))
             for b in bones.values() for c in b["cubes"]]
    return cubes, {name: pivot(name) for name in bones}


for _baby in (False, True):
    _cubes, _pivots = finch_look(_baby)
    for _name in FINCH_VARIANTS:
        _key = "finch_" + ("baby_" if _baby else "") + _name
        add_bred(_key, "assets/originofspawns/textures/entity/finch/" + _name + ".png", _cubes, _pivots,
                 (8, -10, 16, 16), ((18, 18), (0, 19)), FINCH_FAMILIES, {}, [(-35, 15), (145, 20), (-90, 5)])
        NOCULL.add(_key)
        CHOICE_BONES[_key] = FINCH_BEAKS


def set_mob(species):
    """Set the look of the species for the bake and the cubes."""
    skeleton = species in ("skeleton", "stray", "bogged", "wither_skeleton", "parched")
    MOB["split"] = species == "drowned"
    global VIEW_X, VIEW_Y, VIEW_W, VIEW_H
    enderman = species in ("enderman", "enderman_carrying")
    # The cave spider has the model of the spider. The game draws it at 0.7
    # times the size. The previews draw it at full size, so that the marks
    # show.
    spider = species in ("spider", "cave_spider")
    MOB["cubes"] = (DROWNED_CUBES if species == "drowned" else PARCHED_CUBES if species == "parched"
                    else CREEPER_CUBES if species == "creeper" else SPIDER_CUBES if spider
                    else PILLAGER_CUBES if species in ("pillager", "evoker_casting")
                    else VINDICATOR_CUBES if species in ("vindicator", "evoker")
                    else WITCH_CUBES if species == "witch"
                    else ENDERMAN_CUBES if species in ("enderman", "enderman_carrying")
                    else ENDERMITE_CUBES if species == "endermite"
                    else SLIME_CUBES if species in SLIME_SIZES
                    else MAGMA_CUBE_CUBES if species in MAGMA_CUBE_SIZES
                    else VINDICATOR_ATTACK_CUBES if species == "vindicator_attacking"
                    else SKELETON_CUBES if skeleton else ZOMBIE_CUBES)
    MOB["pivots"] = (PARCHED_PIVOTS if species == "parched" else CREEPER_PIVOTS if species == "creeper"
                     else SPIDER_PIVOTS if spider else PILLAGER_PIVOTS if species == "pillager"
                     else VINDICATOR_PIVOTS if species in ("vindicator", "evoker")
                     else VINDICATOR_ATTACK_PIVOTS if species == "vindicator_attacking"
                     else EVOKER_CAST_PIVOTS if species == "evoker_casting"
                     else WITCH_PIVOTS if species == "witch"
                     else ENDERMAN_PIVOTS if species == "enderman"
                     else ENDERMAN_CARRY_PIVOTS if species == "enderman_carrying"
                     else ENDERMITE_PIVOTS if species == "endermite"
                     else SLIME_PIVOTS if species in SLIME_SIZES
                     else magma_cube_pivots(MAGMA_CUBE_SQUISH if species == "magma_cube_apart" else 0)
                     if species in MAGMA_CUBE_SIZES
                     else SKELETON_PIVOTS if skeleton else PIVOTS)
    # With its arms crossed, the vindicator or the evoker hides the arms
    # right_arm and left_arm, and their gene models.
    MOB["hidden"] = ("right_arm", "left_arm") if species in ("vindicator", "evoker") else ()
    # The spider is wide and low. The sheets look down on it, so that its
    # back shows.
    # The banner of the pillager, the hood of the vindicator, and the skull of
    # the evoker rise 2 pixels above the head.
    # The hat of the witch rises 12 pixels above the head.
    VIEW_X, VIEW_Y, VIEW_W, VIEW_H = ((20, -2, 40, 26) if spider else (11, 13, 22, 39)
                                      if species in ("pillager", "vindicator", "evoker")
                                      else (12, 24, 24, 49) if species == "witch"
                                      else (12, 23, 24, 50) if enderman
                                      else (17, -40, 34, 36) if species == "endermite" else (11, 11, 22, 37))
    # The endermite is small, so the previews draw it 3 times larger. The slime
    # is drawn at its size.
    cube = species in SLIME_SIZES or species in MAGMA_CUBE_SIZES
    MOB["grow"] = 3 if species == "endermite" else {**SLIME_SIZES, **MAGMA_CUBE_SIZES}.get(species, 1)
    MOB["gel"] = SLIME_GEL if species in SLIME_SIZES else []
    MOB["note"] = SLIME_NOTE if species in SLIME_SIZES else ""
    low = spider or species == "endermite" or cube
    if cube:
        # A frame round the cube, which is 8 pixels at size 1 and stands from
        # y 16 to 24. In the views of the sheets, it fills x -5.6 to 5.6 and
        # y 8 to 24.4, times the size.
        k = MOB["grow"]
        VIEW_X, VIEW_Y, VIEW_W, VIEW_H = 6 * k + 2, 2 - 8 * k, 12 * k + 4, 17 * k + 4
    MOB["sheet_views"] = [(-20, 30), (160, 30), (-90, 10)] if low else [(0, 0), (180, 0), (-35, 15)]
    MOB["closeup_view"] = (((40, 34), (0, 13)) if spider else ((26, 50), (0, 0)) if species == "witch"
                           else ((28, 52), (0, 2)) if enderman else ((34, 60), (0, 47)) if species == "endermite"
                           # In the views of the close-ups, the slime fills x -5.6 to 5.6 and
                           # y 3.3 to 24.4, times the size.
                           else ((12 * MOB["grow"] + 4, 22 * MOB["grow"] + 8), (0, 13.8 * MOB["grow"] + 1))
                           if cube and species != "magma_cube_apart"
                           # Apart, the layers of the magma cube fill y -0.1 to 27.1, times the size.
                           else ((12 * MOB["grow"] + 4, 28 * MOB["grow"] + 8), (0, 13.5 * MOB["grow"] + 1))
                           if cube
                           else ((26, 40), (0, 5)))
    MOB["eyes"] = (find_zombie_texture(SPIDER_EYES_PATH) if spider
                   else find_zombie_texture(ENDERMAN_EYES_PATH) if enderman else None)
    illager = species in ("pillager", "vindicator", "vindicator_attacking", "evoker", "evoker_casting")
    MOB["wraps"] = (PARCHED_WRAPS if species == "parched" else PILLAGER_COAT if illager
                    else PILLAGER_COAT + WITCH_WRAPS if species == "witch"
                    else ENDERMAN_JAW if species in ("enderman", "enderman_carrying") else [])
    MOB["outer"] = ((find_zombie_texture(DROWNED_OUTER_PATH), find_zombie_texture(DROWNED_OUTER_BABY_PATH))
                    if species == "drowned" else (find_zombie_texture(STRAY_OUTER_PATH), None)
                    if species == "stray" else (find_zombie_texture(BOGGED_OUTER_PATH), None)
                    if species == "bogged" else None)
    MOB["outer_target"] = species in ("stray", "bogged")
    # The bogged cloth is 0.2 pixel larger than the body, the others 0.25.
    MOB["outer_inflate"] = 0.2 if species == "bogged" else 0.25
    MOB["extra"] = BOGGED_MUSHROOMS if species == "bogged" else []
    # The wither skeleton holds a stone sword. The previews draw the body
    # at 1 times its size, so the sword is at that size too.
    MOB["tex_scale"] = 1.0
    MOB["wind"] = None
    MOB["held"] = (stone_sword() if species == "wither_skeleton"
                   else carried_block() if species == "enderman_carrying" else [])
    # The bones of the skeleton horse, the fur of the polar bear, the goat,
    # and the llama, and the iron of the iron golem are near white, so their
    # previews have a mid gray background. The other species have a white
    # background.
    MOB["background"] = (GRAY if species in ("skeleton_horse", "polar_bear", "goat", "iron_golem",
                                             "iron_golem_cracked") or species in LLAMA_TEXTURES
                         or species in BRED_VIEWS else WHITE)
    # The fish draw with no cull, so that their flat fins show from both
    # sides.
    MOB["nocull"] = species in NOCULL
    MOB["choice"] = CHOICE_BONES.get(species, ())
    look = NETHER_LOOKS.get(species)
    if look:
        # The Nether mobs: the cubes, the bones, the weapon, and the frames.
        MOB["cubes"], MOB["pivots"], held, MOB["wraps"], frame, MOB["closeup_view"], low = look
        MOB["held"] = held_item(held) if held else []
        VIEW_X, VIEW_Y, VIEW_W, VIEW_H = frame
        MOB["sheet_views"] = [(-20, 30), (160, 30), (-90, 10)] if low else [(0, 0), (180, 0), (-35, 15)]
        MOB["tex_scale"] = 2.0 if species.startswith("ghast") else 1.0
        MOB["wind"] = (BREEZE_WIND_PATH, BREEZE_WIND) if species == "breeze" else None
        if species == "guardian":
            # The guardian swims at the height of the player, so its sheets
            # look at it from the front at a turn, from behind, and from the
            # side.
            MOB["sheet_views"] = [(-30, 15), (150, 20), (-90, 5)]
        if species == "camel_husk":
            # The camel husk is long. Its sheets look at it from the front at
            # a turn, from behind at a turn, and from the side.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
        if species in ("zombie_horse", "skeleton_horse"):
            # The horse is long. Its sheets look at it from the front at a
            # turn, from behind at a turn, and from the side.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
        if species == "ravager":
            # The ravager is long and tall, and the player sees its back. Its
            # sheets look down on it from the front at a turn, from behind at
            # a turn, and from the side.
            MOB["sheet_views"] = [(-35, 25), (145, 25), (-90, 5)]
        if species.startswith("zombie_nautilus"):
            # The mouth of the zombie nautilus is at the back of the model.
            # It swims, and the player sees it from below too. Its sheets look
            # at the mouth at a turn, at the coil of the shell from below,
            # and at the side.
            MOB["sheet_views"] = [(145, 15), (-35, -30), (-90, 5)]
        if species == "silverfish":
            # The silverfish is small, so the previews draw it 3 times
            # larger, as the endermite.
            MOB["grow"] = 3
        if species.startswith("ghast"):
            # The ghast floats over the player, so its sheets look at it from
            # the front, from below at the side, and from behind.
            MOB["sheet_views"] = [(-20, 10), (-60, -30), (160, 15)]
        if species in EYES_PATHS:
            MOB["sheet_views"] = FLYER_VIEWS if species == "phantom" else [(-20, 10), (160, 15), (-90, 5)]
            MOB["eyes"] = find_zombie_texture(EYES_PATHS[species])
        if species in WOLF_LOOKS:
            # The wolf is long and low. Its sheets look down on it a little from
            # the front at a turn, from behind at a turn, and from the side. The
            # previews draw it 2 times larger.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
            MOB["grow"] = 2
        if species == "polar_bear":
            # The polar bear is long, and the player sees its back. Its sheets
            # look down on it a little from the front at a turn, from behind
            # at a turn, and from the side.
            MOB["sheet_views"] = [(-35, 20), (145, 20), (-90, 5)]
        if species in BEE_TEXTURES:
            # The bee is small, so the previews draw it 3 times larger. It
            # flies at the height of the player, so its sheets look at it
            # from the front at a turn, from behind at a turn, and from the
            # side, a little from above.
            MOB["sheet_views"] = [(-35, 20), (145, 20), (-90, 10)]
            MOB["grow"] = 3
        if species == "goat":
            # The goat is long. Its sheets look at it from the front at a turn,
            # from behind at a turn, and from the side, a little from above.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
        if species == "dolphin":
            # The dolphin swims round the player, so the player sees its back,
            # its sides, and its belly. Its sheets look at it from the front at
            # a turn from above, from behind at a turn from below, and from the
            # side.
            MOB["sheet_views"] = [(-35, 20), (145, -25), (-90, 5)]
        if species in PANDA_TEXTURES:
            # The panda sits and rolls, so the player sees its belly too. Its
            # sheets look at it from the front at a turn, from behind at a turn
            # from below, and from the side.
            MOB["sheet_views"] = [(-35, 15), (145, -20), (-90, 5)]
        if species in ("iron_golem", "iron_golem_cracked"):
            # The golem is tall, with long arms. Its sheets look at it from
            # the front at a turn, from behind at a turn, and from the side,
            # a little from above.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
        if species in BRED_VIEWS:
            MOB["sheet_views"] = BRED_VIEWS[species]
        if species in LLAMA_TEXTURES:
            # The llama is tall. Its sheets look at it from the front at a
            # turn, from behind at a turn, and from the side, a little from
            # above.
            MOB["sheet_views"] = [(-35, 15), (145, 15), (-90, 5)]
    MOB["inner"] = None
    if species in BRED_INNER:
        MOB["inner"] = (find_zombie_texture(BRED_INNER[species][0]), BRED_INNER[species][1])
    MOB["wool"] = None
    if species in BRED_WOOL:
        path, color, wool_cubes = BRED_WOOL[species]
        MOB["wool"] = (find_zombie_texture(path), color, wool_cubes)
        MOB["outer_target"] = True
    MOB["collar"] = wolf_collar() if species == "wolf_tame" else None
    MOB["collar_inflate"] = 0.01
    if species in BRED_OVER:
        MOB["collar"] = find_zombie_texture(BRED_OVER[species])
        MOB["collar_inflate"] = 0.01
    if species == "llama_carpet":
        # The carpet of a tame llama: LlamaDecorLayer draws the cubes of the
        # llama 0.5 pixel larger with the carpet texture, over the marks.
        MOB["collar"] = find_zombie_texture(LLAMA_CARPET_PATH)
        MOB["collar_inflate"] = 0.5
    if species == "iron_golem_cracked":
        # The cracks of a hurt golem: IronGolemCrackinessLayer draws the
        # cubes of the golem with the crack texture, over the marks.
        MOB["collar"] = find_zombie_texture(IRON_GOLEM_CRACKS_PATH)


def wolf_collar():
    """Return the collar texture of the wolf, dyed red."""
    collar = find_zombie_texture(WOLF_COLLAR_PATH)
    out = collar.copy()
    for y in range(collar.height):
        for x in range(collar.width):
            r, g, b, a = collar.getpixel((x, y))
            if a:
                out.putpixel((x, y), (r * WOLF_COLLAR_RED[0] // 255, g * WOLF_COLLAR_RED[1] // 255,
                                      b * WOLF_COLLAR_RED[2] // 255, a))
    return out


def main(species="zombie"):
    os.makedirs(GENE_OUT, exist_ok=True)
    os.makedirs(FAMILY_OUT, exist_ok=True)
    adult_path, baby_path, families, extras, babies = SPECIES[species]
    set_mob(species)
    tex = find_zombie_texture(adult_path)
    # The skeleton has no babies.
    baby_tex = find_zombie_texture(baby_path) if baby_path else None
    for family, genes in families.items():
        ready = [g for g in genes if visual(g) is not None or g in MOB["choice"]]
        missing = [g for g in genes if g not in ready]
        if missing:
            print(family + ": no visual yet for " + ", ".join(missing))
        if not ready:
            continue
        columns = [("Plain", tex, [], {})]
        for gene in ready:
            baked = zombie(tex, [gene])
            columns.append((label(gene), baked, [gene], {}))
            path = os.path.join(GENE_OUT, species + "_" + gene + ".png")
            gene_image(label(gene), baked, [gene]).save(path)
        if len(ready) > 1:
            columns.append(("All " + str(len(ready)), zombie(tex, ready), ready, {}))
        for name, extra, with_family, options in extras.get(family, []):
            genes_here = extra + (ready if with_family else [])
            baby = options.get("baby", False)
            columns.append((name, zombie(baby_tex if baby else tex, genes_here, baby), genes_here, options))
        path = os.path.join(FAMILY_OUT, family + ".png")
        sheet(family.title(), columns).save(path)
        print(path)
    if not babies:
        return
    columns = [(name, zombie(baby_tex if baby else tex, genes, baby), genes, {"baby": baby})
               for name, genes, baby in babies]
    path = os.path.join(FAMILY_OUT, "babies.png")
    sheet("Babies", columns).save(path)
    print(path)


if __name__ == "__main__":
    main(*sys.argv[1:2])
