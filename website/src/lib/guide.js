// The words of the field guide: how a page tells a player what happens.
// The data comes from src/data/site.json. This file only gives it a voice.

import site from "../data/site.json";

// The plural of the name of a mob, as "zombies" or "wolves".
export function plural(name) {
  const n = name.toLowerCase();
  if (/(fish|sheep|cod|salmon|squid)$/.test(n)) return n;
  if (/man$/.test(n)) return n.replace(/man$/, "men");
  if (/wolf$/.test(n)) return n.replace(/wolf$/, "wolves");
  if (/(ch|sh|s|x)$/.test(n)) return n + "es";
  return n + "s";
}
export const lower = (name) => name.toLowerCase();

// What the player does, for each pressure, comes from deeds.js.
export { deed, cause } from "./deeds.js";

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
