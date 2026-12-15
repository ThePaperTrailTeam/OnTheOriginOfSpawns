// The text of the design files, in the voice of a player. This file imports
// nothing, so build.mjs and a test can both use it.
//
// The design files speak to the developers. They name other files, they
// count the genes, and they say what comes in a later milestone. A player
// does not need these parts. Each rule here removes one of them or changes
// one of them.

// The parts of a sentence that name a design file.
const FILE_PARTS = [
  // "..., as milestone-6.md says." and "..., as DESIGN.md says for the husk."
  /,?\s+as\s+\S+\.md\s+says\b[^.]*/g,
  // "..., by the parent rules of milestone-6.md."
  /,?\s+by\s+the\s+[^.]*?\bof\s+\S+\.md\b/g,
  // "..., and the cow region map." A region map is a tool of the developers.
  /,?\s+and\s+(a|an|the)\s+[\w ]*?region map\b/g,
];

// The sentences that a player does not need.
const DROP = [
  /^See "/,
  /\bgenes, not \d+\./,
  /^Thus,? it has \d+ genes/,
  /\bis a bred mob\.$/,
  /\bcategory\.$/,
];

// Split a text into sentences. A sentence ends with a stop and a space.
const sentences = (text) => text.split(/(?<=[.!?])\s+/).filter(Boolean);

// Returns the text for a player. `done` holds the numbers of the milestones
// that are done: a sentence about a milestone that is done is old, and a
// sentence about a later milestone is not for a player.
export function playerText(text, { done = [] } = {}) {
  const isDone = (n) => done.includes(Number(n));
  const out = [];
  for (let s of sentences(text || "")) {
    for (const re of FILE_PARTS) s = s.replace(re, "");
    s = s.replace(/\bthe events of \S+\.md:/, "these events:");
    // "It uses the cow genes, the cow families." after the region map goes.
    s = s.replace(/\b(genes), (the [\w ]+ families)\./, "$1 and $2.");
    if (DROP.some((re) => re.test(s))) continue;
    // "In milestone 6, a bred baby ..." is true now.
    const lead = s.match(/^In milestone (\d+), (.)/);
    if (lead) {
      if (!isDone(lead[1])) continue;
      s = lead[2].toUpperCase() + s.slice(lead[0].length);
    }
    // "... comes in milestone 6." and "... gets its genes in milestone 6."
    if (/\bin milestone \d+\b/.test(s)) continue;
    // Before milestone 6, a bred baby took its genes from the pool.
    if (isDone(6) && /\b(bred baby|baby from breeding)\b.*\bfrom the pool\b/.test(s)) continue;
    if (/\.md\b/.test(s)) continue;
    out.push(s);
  }
  return out.join(" ");
}

// The kin of a species: the names in the sentences 'See "Mooshroom".' of
// its design file.
export const kinNames = (text) => [...(text || "").matchAll(/See "([^"]+)"/g)].map((m) => m[1]);
