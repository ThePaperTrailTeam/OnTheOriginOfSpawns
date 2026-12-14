// The words of the field guide: how a page tells a player what happens.
// The data comes from src/data/site.json. This file only gives it a voice.

import site from "../data/site.json";

// The plural of the name of a mob, as "zombies" or "wolves".
export function plural(name) {
  const n = name.toLowerCase();
  if (/(fish|sheep)$/.test(n)) return n;
  if (/man$/.test(n)) return n.replace(/man$/, "men");
  if (/wolf$/.test(n)) return n.replace(/wolf$/, "wolves");
  if (/(ch|sh|s|x)$/.test(n)) return n + "es";
  return n + "s";
}
export const lower = (name) => name.toLowerCase();

// What the player does, for each pressure, in the words of a player. A new
// pressure with no line here uses the text of its data file.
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
};
export const deed = (p) => DEEDS[p.id] ?? p.when;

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
};
export const cause = (p) => CAUSES[p.id] ?? p.id.replace(/_/g, " ");

// The pressures that the genes of a species answer, each with its genes, in
// the order of the most genes first.
export function answersOf(sp) {
  const genes = site.genes.filter((g) => g.species === sp);
  return site.pressures
    .map((p) => ({ pressure: p, genes: genes.filter((g) => g.counters === p.id) }))
    .filter((x) => x.genes.length)
    .sort((a, b) => b.genes.length - a.genes.length);
}

// The first sentence of a text.
export const firstSentence = (s) => (s.match(/^.*?\.(\s|$)/) || [s])[0].trim();

// The text of a species for a player. The zombie has no intro in its design
// file, because it was the first species.
export const introOf = (sp) => sp.intro || (sp.id !== "zombie" ? "" : "The common zombie of the overworld. It is the first mob that evolves in the mod, and the one that you meet on your first night.");

// The group of a species, and the species before and after it in the guide.
export const groupOf = (id) => site.groups.find((g) => g.species.includes(id));
const ORDER = site.groups.flatMap((g) => g.species);
export const guideOrder = ORDER;
export const neighbours = (id) => {
  const i = ORDER.indexOf(id);
  return { prev: ORDER[i - 1] ?? null, next: ORDER[i + 1] ?? null };
};

// Roman numbers for the plates.
export function roman(n) {
  const map = [[1000, "M"], [900, "CM"], [500, "D"], [400, "CD"], [100, "C"], [90, "XC"], [50, "L"], [40, "XL"], [10, "X"], [9, "IX"], [5, "V"], [4, "IV"], [1, "I"]];
  let out = "";
  for (const [v, s] of map) while (n >= v) { out += s; n -= v; }
  return out;
}
