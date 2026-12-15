// What the player does, for each pressure, in the words of a player. This
// file imports nothing, so a test can read it. A pressure with no line here
// uses the text of its data file.
const DEEDS = {
  alone: "You kill it when no other of its kind is near",
  bane: "You kill it with a Bane of Arthropods weapon",
  boat: "You kill it from a boat",
  cold: "It dies in a cold biome, or it freezes",
  contact: "A cactus or a sweet berry bush kills it",
  critical: "You kill it with a critical hit",
  crowd: "Many of them die together",
  day: "You kill it in the day",
  dry: "It dies outside a wet biome",
  explosion: "An explosion kills it",
  fall: "It falls to its death",
  fire: "You burn it, or it dies in lava",
  fuse: "You kill it while its fuse burns",
  golem: "An iron golem kills it",
  heart_far: "You break the heart of a creaking far from the creaking",
  heart_trail: "You follow the trail of a creaking to its heart",
  in_water: "It dies in water",
  melee: "You kill it in melee",
  night: "You kill it at night",
  on_land: "It dies out of water",
  player_death: "It kills a player",
  projectile: "You shoot it",
  raid: "You kill it in a raid",
  shears: "You shear it before you kill it",
  shield: "You hold up a shield before the kill",
  smite: "You kill it with a Smite weapon",
  snow: "You kill it while it snows",
  spotted: "You see it from far away before the kill",
  sunlight: "The sun burns it",
  trident: "You kill it with a trident",
  unreached: "It dies before it can hit you",
  warm: "It dies in a warm biome",
  wolf: "A wolf kills it",
  // The habitat pressures of milestone 6: the world kills the mob.
  predator: "Another mob catches it, as a wolf or a fox does",
  drown: "It drowns, or it dries out on land",
  heat: "Fire, lava, or a hot biome kills it",
  hunger: "It starves, as a fish in a dry pond does",
  player: "You kill it. Your kill counts half",
  // The social pressures of milestone 6: the life of a village.
  trade: "You trade with it. Ten trades count as one death",
  protected: "It lives a full day in a village with an iron golem and a bed for each villager",
  cure: "You cure a zombie villager",
  zombie: "A zombie kills it, or turns it",
};
// The pressures of the village mean other things for the mobs of a village.
// A raid there is a raider that kills a villager, not a raid that kills the mob.
const VILLAGE = new Set(["villager", "wandering_trader", "zombie_villager"]);
const VILLAGE_DEEDS = {
  raid: "A raider kills it, or a raid starts in its village",
};
// A wolf or a fox does not catch a fish. In the water, other mobs hunt.
const SWIMMERS = new Set(["cod", "salmon", "pufferfish", "tropical_fish", "squid", "glow_squid"]);
const SWIMMER_DEEDS = {
  predator: "Another mob catches it, as an axolotl or a guardian does",
};
export const deed = (p, sp) => (VILLAGE.has(sp) && VILLAGE_DEEDS[p.id])
  || (SWIMMERS.has(sp) && SWIMMER_DEEDS[p.id]) || DEEDS[p.id] || p.when;

// Each pressure as a short noun, for a list such as "arrows, falls, and fire".
const CAUSES = {
  alone: "lone deaths", bane: "Bane of Arthropods", boat: "kills from boats", cold: "the cold",
  contact: "cactus and berry bushes", critical: "critical hits", crowd: "deaths in a crowd", day: "deaths in the day",
  dry: "dry biomes", explosion: "explosions", fall: "falls", fire: "fire", fuse: "kills while the fuse burns",
  golem: "iron golems", heart_far: "hearts broken from far away", heart_trail: "the trail to the heart",
  in_water: "water", melee: "melee", night: "kills at night", on_land: "deaths on land", player_death: "kills of players",
  projectile: "arrows", raid: "raids", shears: "shears", shield: "shields", smite: "Smite", snow: "snow",
  spotted: "kills from far away", sunlight: "the sun", trident: "tridents", unreached: "kills before it can hit you",
  warm: "warm biomes", wolf: "wolves",
  predator: "predators", drown: "drowning", heat: "heat", hunger: "hunger", player: "players",
  trade: "trades", protected: "safe days", cure: "cures", zombie: "zombies",
};
export const cause = (p) => CAUSES[p.id] ?? p.id.replace(/_/g, " ");


// True when a pressure has its own words, both as a deed and as a cause.
export const hasWords = (id) => id in DEEDS && id in CAUSES;
