// Make the data of the wiki from the files of the mod.
//
// Usage: node website/build.mjs
//
// The script reads the gene, family, and pressure JSON files, the language
// file, the design files, and the data pack
// guide. It writes website/src/data/site.json for the Astro pages, and copies
// the notebook item into website/public/img/. The pictures of the mobs are in
// website/public/shots/, and the script lists the ones that are there.
// "npm run build" and "npm run dev" run it first. Git ignores its output.
// The script needs Node 22 or later, and no packages.

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import sharp from "sharp";
import { NEXT } from "./src/lib/roadmap-text.js";
import { makeGroups } from "./src/lib/groups.js";
import { playerText, kinNames } from "./src/lib/voice.js";

const SITE = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.dirname(SITE);
const RES = path.join(ROOT, "src/main/resources");
const DATA = path.join(RES, "data/originofspawns/originofspawns");
const ASSETS = path.join(RES, "assets/originofspawns");
const NS = "originofspawns";

const read = (p) => fs.readFileSync(path.join(ROOT, p), "utf8");
const readJson = (file) => JSON.parse(fs.readFileSync(file, "utf8"));
const jsonDir = (dir) =>
  fs.existsSync(dir)
    ? fs.readdirSync(dir).filter((f) => f.endsWith(".json")).sort()
        .map((f) => ({ id: f.slice(0, -5), json: readJson(path.join(dir, f)) }))
    : [];

// ---------------------------------------------------------------------------
// Markdown helpers

// Split a Markdown file into sections. Each section has the heading level,
// the title, and its lines up to the next heading.
function sections(md) {
  const out = [{ level: 0, title: "", lines: [] }];
  let fence = false;
  for (const line of md.split("\n")) {
    if (/^\s*```/.test(line)) fence = !fence;
    const m = !fence && /^(#{1,6})\s+(.*)$/.exec(line);
    if (m) out.push({ level: m[1].length, title: m[2].trim(), lines: [] });
    else out[out.length - 1].lines.push(line);
  }
  return out;
}

function splitRow(line) {
  return line.trim().replace(/^\|/, "").replace(/\|$/, "").split("|").map((c) => c.trim());
}

// Return the tables in a list of lines. Each table is a list of objects with
// the header cells as keys.
function tables(lines) {
  const out = [];
  for (let i = 0; i < lines.length - 1; i++) {
    if (/^\s*\|/.test(lines[i]) && /^\s*\|[\s:|-]+\|\s*$/.test(lines[i + 1])) {
      const head = splitRow(lines[i]);
      const rows = [];
      let j = i + 2;
      for (; j < lines.length && /^\s*\|/.test(lines[j]); j++) {
        const cells = splitRow(lines[j]);
        rows.push(Object.fromEntries(head.map((h, k) => [h, cells[k] ?? ""])));
      }
      rows.head = head;
      out.push(rows);
      i = j;
    }
  }
  return out;
}

function paragraphs(lines) {
  return lines.join("\n").split(/\n\s*\n/).map((p) => p.trim())
    .filter((p) => p && !p.startsWith("|") && !p.startsWith("-") && !p.startsWith("```"))
    .map((p) => p.replace(/\s*\n\s*/g, " "));
}

function bullets(lines) {
  const out = [];
  for (const line of lines) {
    const m = /^(\s*)- (.*)$/.exec(line);
    if (m) out.push({ depth: m[1].length >= 2 ? 1 : 0, text: m[2].trim() });
    else if (out.length && /^\s+\S/.test(line)) out[out.length - 1].text += " " + line.trim();
  }
  return out;
}

// Plain text from inline Markdown: no bold, no code marks, and link text only.
const plain = (s) => s.replace(/\*\*([^*]+)\*\*/g, "$1").replace(/`([^`]*)`/g, "$1")
  .replace(/\[([^\]]+)\]\([^)]+\)/g, "$1").replace(/(^|\W)_([^_]+)_(?=\W|$)/g, "$1$2");
const plainDeep = (v) => typeof v === "string" ? plain(v)
  : Array.isArray(v) ? v.map(plainDeep)
  : v && typeof v === "object" ? Object.fromEntries(Object.entries(v).map(([k, x]) => [k, plainDeep(x)])) : v;

const esc = (s) => s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");

// Inline Markdown: code, bold, italic, and links. Links to other files of
// the repository go to GitHub.
function inline(s) {
  const parts = s.split(/(`[^`]*`)/);
  return parts.map((p) => {
    if (p.startsWith("`") && p.endsWith("`") && p.length > 1) return `<code>${esc(p.slice(1, -1))}</code>`;
    return esc(p)
      .replace(/\[([^\]]+)\]\(([^)]+)\)/g, (_, t, href) => {
        const url = /^https?:/.test(href) ? href : `${REPO}/blob/main/${href.replace(/^\.\.\//, "design/")}`;
        return `<a href="${url}" target="_blank" rel="noopener">${t}</a>`;
      })
      .replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>")
      .replace(/(^|\W)_([^_]+)_(?=\W|$)/g, "$1<em>$2</em>");
  }).join("");
}

// A small Markdown to HTML converter for the data pack guide. It knows
// headings, paragraphs, lists, tables, and indented code blocks.
function mdToHtml(md, { skipFirstHeading = true } = {}) {
  const lines = md.split("\n");
  const html = [];
  const toc = [];
  let i = 0;
  let firstHeading = true;
  const slug = (t) => t.toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "");
  while (i < lines.length) {
    const line = lines[i];
    if (!line.trim()) { i++; continue; }
    const h = /^(#{1,6})\s+(.*)$/.exec(line);
    if (h) {
      if (firstHeading && skipFirstHeading) { firstHeading = false; i++; continue; }
      const level = Math.min(h[1].length + 1, 6);
      const id = "dp-" + slug(h[2]);
      if (level <= 5) toc.push({ level, id, title: h[2] });
      html.push(`<h${level} id="${id}">${inline(h[2])}</h${level}>`);
      i++;
      continue;
    }
    if (/^ {4}\S/.test(line)) {
      const code = [];
      while (i < lines.length && (/^ {4}/.test(lines[i]) || !lines[i].trim())) {
        code.push(lines[i].slice(4));
        i++;
      }
      while (code.length && !code[code.length - 1].trim()) code.pop();
      html.push(`<pre class="code"><code>${esc(code.join("\n"))}</code></pre>`);
      continue;
    }
    if (/^\s*\|/.test(line)) {
      const block = [];
      while (i < lines.length && /^\s*\|/.test(lines[i])) block.push(lines[i++]);
      const [t] = tables(block);
      if (t) {
        const head = t.head.map((c) => `<th>${inline(c)}</th>`).join("");
        const body = t.map((r) => `<tr>${t.head.map((c) => `<td>${inline(r[c])}</td>`).join("")}</tr>`).join("");
        html.push(`<div class="table-wrap"><table><thead><tr>${head}</tr></thead><tbody>${body}</tbody></table></div>`);
      }
      continue;
    }
    if (/^\s*- /.test(line)) {
      const items = [];
      while (i < lines.length && (/^\s*- /.test(lines[i]) || /^\s{2,}\S/.test(lines[i]))) {
        if (/^\s*- /.test(lines[i])) items.push(lines[i].replace(/^\s*- /, ""));
        else items[items.length - 1] += " " + lines[i].trim();
        i++;
      }
      html.push(`<ul>${items.map((t) => `<li>${inline(t)}</li>`).join("")}</ul>`);
      continue;
    }
    const para = [];
    while (i < lines.length && lines[i].trim() && !/^(#|\s*\||\s*- | {4}\S)/.test(lines[i])) para.push(lines[i++].trim());
    html.push(`<p>${inline(para.join(" "))}</p>`);
  }
  return { html: html.join("\n"), toc };
}

// ---------------------------------------------------------------------------
// Sources

const REPO = "https://github.com/ThePaperTrailTeam/OnTheOriginOfSpawns";
const lang = readJson(path.join(ASSETS, "lang/en_us.json"));
const t = (key, fallback) => lang[key] ?? fallback ?? key;
const short = (id) => id.split(/[:/]/).pop();

const designMd = sections(read("design/DESIGN.md"));
const roadmapMd = sections(read("design/ROADMAP.md"));
const readme = read("README.md");
const section = (secs, title) => secs.find((s) => s.title === title);

// Links: the download badges of the README.
function badgeLink(name) {
  const m = new RegExp(`\\]\\((https://[^)]*${name}[^)]*)\\)`, "i").exec(readme);
  return m ? m[1] : null;
}
const links = {
  modrinth: badgeLink("modrinth.com"),
  curseforge: badgeLink("curseforge.com"),
  kofi: badgeLink("ko-fi.com/"),
  github: REPO,
  releases: badgeLink("releases"),
};
const tagline = (/^### (.*)$/m.exec(readme) || [])[1] || "";
const subtitle = (/^_(.*)_$/m.exec(readme) || [])[1] || "";
const overview = paragraphs(section(sections(readme), "Overview").lines);
const features = bullets(section(sections(readme), "Features").lines).map((b) => b.text);
const minecraft = (/badge\/minecraft-([\d.]+)-/.exec(readme) || [])[1];
const fabric = (/badge\/fabric-([\d.]+)-/.exec(readme) || [])[1];
const modVersion = (/^mod_version\s*=\s*(.*)$/m.exec(read("gradle.properties")) || [])[1]?.trim();

// Roadmap: each milestone, its state, and its items.
const roadmap = [];
for (const s of roadmapMd) {
  // A part is a milestone, the beta stage, or a pass, as "Balance and art pass".
  const m = /^(Milestone [\w]+|Beta stage):\s*(.*)$/.exec(s.title) || /^(.+ pass)(.*)$/.exec(s.title);
  if (!m) continue;
  const done = /\(done\)/.test(m[2]);
  // ROADMAP.md can mark a part "(in progress)". Else the first part that is
  // not done is in progress.
  const inProgress = /\(in progress\)/.test(m[2]);
  const afterAt = roadmapMd.findIndex((x) => x.title === "After version 1.0.0");
  const after = afterAt >= 0 && roadmapMd.indexOf(s) > afterAt;
  roadmap.push({
    key: m[1],
    title: m[2].replace(/\s*\((done|in progress)\)\s*/, ""),
    done,
    inProgress,
    after1: after,
    items: bullets(s.lines).filter((b) => b.depth === 0).map((b) => b.text),
    text: s.lines.join(" "),
  });
}
const milestoneOf = (key) => roadmap.find((r) => r.key === key);
// The numbers of the milestones that are done, as [1, 2, 3].
const doneMilestones = roadmap.filter((r) => r.done).map((r) => Number(/^Milestone (\d+)$/.exec(r.key)?.[1])).filter(Boolean);
if (!roadmap.some((r) => r.inProgress)) {
  const first = roadmap.find((r) => r.items.length && !r.done);
  if (first) first.inProgress = true;
}
// The "What comes next" page: each part must be in ROADMAP.md, and each fact
// of its text must be in its design file.
const flat = (x) => x.replace(/\s+/g, " ");
for (const n of NEXT) {
  if (!milestoneOf(n.key)) throw new Error(`roadmap-text.js names ${n.key}, but ROADMAP.md has no such part.`);
  const design = flat(read(n.source));
  for (const f of n.facts) if (!design.includes(flat(f))) throw new Error(`roadmap-text.js: ${n.source} does not say "${f}".`);
}

// Species: each folder in family/ is a species. Its design file in
// design/species/ gives the text, and the language file gives the names.
const SPECIES_ORDER = ["zombie", "husk", "drowned", "skeleton", "stray", "bogged", "wither_skeleton", "parched", "creeper", "spider", "cave_spider", "pillager", "vindicator", "evoker", "witch", "enderman", "endermite", "slime", "magma_cube", "zombified_piglin", "piglin", "piglin_brute", "hoglin", "zoglin", "phantom", "ghast", "blaze", "breeze", "guardian", "camel_husk", "skeleton_horse", "zombie_horse", "zombie_nautilus", "silverfish", "shulker", "ravager", "creaking", "wolf", "polar_bear", "bee", "goat", "dolphin", "panda", "llama", "iron_golem"];
const speciesIds = fs.readdirSync(path.join(DATA, "family"))
  .filter((d) => fs.statSync(path.join(DATA, "family", d)).isDirectory())
  .sort((a, b) => (SPECIES_ORDER.indexOf(a) + 1 || 99) - (SPECIES_ORDER.indexOf(b) + 1 || 99) || a.localeCompare(b));
const doneText = roadmap.filter((r) => r.done).map((r) => r.text).join(" ");
// The pictures of the mobs, taken in the game, are in public/shots/:
// <species>/<kind>/<name>-front.png and -back.png. The kinds are "plain",
// "gene", and "family". A picture is null when its files are not there.
const SHOTS = path.join(SITE, "public/shots");
function shotOf(sp, kind, name) {
  const base = `shots/${sp}/${kind}/${name}`;
  const front = fs.existsSync(path.join(SITE, "public", base + "-front.png"));
  const back = fs.existsSync(path.join(SITE, "public", base + "-back.png"));
  if (!front) return null;
  // The size of a PNG is in its header. A wide mob, such as the spider, gets
  // a wide frame on the pages.
  const head = fs.readFileSync(path.join(SITE, "public", base + "-front.png")).subarray(16, 24);
  const wide = head.readUInt32BE(0) > 1.2 * head.readUInt32BE(4);
  return { front: base + "-front.png", back: back ? base + "-back.png" : null, wide };
}

// The default rates of a gene file come from the code of the game.
const geneJava = read("src/main/java/io/github/stivengjekaj/originofspawns/definition/Gene.java");
const codecDefault = (field) => {
  const m = new RegExp(`optionalFieldOf\\("${field}", ([\\d.]+)F\\)`).exec(geneJava);
  if (!m) throw new Error(`Gene.java has no default for ${field}`);
  return Number(m[1]);
};
const geneDefaults = {
  selection: Number(/DEFAULT_SELECTION_RATE = ([\d.]+)F;/.exec(geneJava)?.[1]),
  mutation: codecDefault("mutation_rate"),
  decay: codecDefault("decay_rate"),
};
if (!geneDefaults.selection) throw new Error("Gene.java has no DEFAULT_SELECTION_RATE");
const geneJson = jsonDir(path.join(DATA, "gene"));
const pressureJson = jsonDir(path.join(DATA, "pressure"));
const species = [];
const families = [];
const minors = [];
const hybrids = [];
const genes = [];
const pressureText = {};
const pressureSpecies = {};

for (const sp of speciesIds) {
  const mdFile = `design/species/${sp}.md`;
  if (!fs.existsSync(path.join(ROOT, mdFile))) throw new Error(`the species ${sp} has no design file ${mdFile}`);
  const md = sections(read(mdFile));
  const familyJson = Object.fromEntries(jsonDir(path.join(DATA, "family", sp)).map((f) => [f.id, f.json]));
  const entity = [].concat(Object.values(familyJson)[0]?.species ?? `minecraft:${sp}`)[0];

  // The order of the families is the order of their sections in the design file.
  const majorIndex = md.findIndex((x) => x.title === "Major families");
  const order = [];
  for (let i = majorIndex + 1; i < md.length && md[i].level === 3; i++) {
    const id = Object.keys(familyJson).find((f) => t(`family.${NS}.${sp}.${f}`) === md[i].title);
    if (id) order.push(id);
  }
  for (const id of Object.keys(familyJson)) if (!order.includes(id)) order.push(id);

  order.forEach((id, slot) => {
    if (families.some((f) => f.id === id)) throw new Error(`the family id ${id} is in more than one species`);
    const name = t(`family.${NS}.${sp}.${id}`);
    const sec = section(md, name);
    const tierRows = sec ? tables(sec.lines)[0] || [] : [];
    families.push({
      id, species: sp, slot, name,
      shot: shotOf(sp, "family", id),
      summary: sec ? paragraphs(sec.lines)[0] || "" : "",
      tiers: [1, 2, 3].map((n) => {
        const row = tierRows.find((r) => r.Tier === `Tier ${n}`) || {};
        const data = familyJson[id].tiers[n - 1];
        return { buff: row.Buff || "", debuff: row.Debuff || "", buffs: data.buffs, debuffs: data.debuffs };
      }),
    });
  });

  const styleTable = (title) => (section(md, title) ? tables(section(md, title).lines)[0] : null) || [];
  const minorStyles = styleTable("Minor families");
  for (const major of order) {
    for (const sub of order) {
      if (major === sub) continue;
      const name = t(`family.${NS}.${sp}.${major}.${sub}`);
      const row = minorStyles.find((r) => r["Minor family"] === name) || {};
      minors.push({ species: sp, major, sub, name, style: row["Play style"] || "" });
    }
  }
  const hybridStyles = styleTable("Hybrids");
  for (let i = 0; i < order.length; i++) {
    for (let j = i + 1; j < order.length; j++) {
      // The language key puts the first family by id first.
      const [a, b] = [order[i], order[j]].sort();
      const name = t(`family.${NS}.${sp}.${a}.and.${b}`);
      const row = hybridStyles.find((r) => r.Hybrid === name) || {};
      hybrids.push({ species: sp, a: order[i], b: order[j], name, style: row["Play style"] || "" });
    }
  }

  // The pressures table of the species: the text of each pressure.
  const pTable = section(md, "Pressures") ? tables(section(md, "Pressures").lines)[0] || [] : [];
  for (const r of pTable) {
    const id = (r.Pressure || "").replace(/`/g, "");
    const when = Object.entries(r).find(([k]) => /death counts when/.test(k))?.[1];
    if (id && when && !pressureText[id]) pressureText[id] = when;
    // The pressure table of a design file names the pressures of the species.
    if (id) (pressureSpecies[id] ||= new Set()).add(sp);
  }

  // The genes of the species, in the order of the design file.
  const geneRows = {};
  for (const s of md) {
    if (!/ genes$/.test(s.title)) continue;
    for (const tb of tables(s.lines)) for (const r of tb) geneRows[r.Gene] = { ...r, index: Object.keys(geneRows).length };
  }
  const detailTable = section(md, "Gene details") ? tables(section(md, "Gene details").lines)[0] || [] : [];
  const details = Object.fromEntries(detailTable.map((r) => [r.Gene, r.Rules]));
  const limitTable = tables(md.flatMap((x) => (x.title === "Limits of the first version" ? x.lines : [])))[0] || [];
  const limits = Object.fromEntries(limitTable.map((r) => [r.Gene, r["In the mod now"]]));

  // The state of the species comes from the first milestone that names it.
  // A species id like wither_skeleton is "wither skeleton" in the text. A
  // line break can come between the two words.
  const plural = new RegExp(`\\b${sp.replace(/_/g, "\\s+")}s?\\b`, "i");
  // A milestone that names the species in its title comes first. Else the
  // first milestone that names it in its text, for example in a list of mobs.
  const milestone = roadmap.find((r) => r.items.length && plural.test(r.title))
    || roadmap.find((r) => r.items.length && plural.test(r.text));
  const released = milestone ? milestone.done : false;

  const own = geneJson.filter(({ json }) => [].concat(json.species).includes(entity));
  const list = own.map(({ id, json }) => {
    const name = t(`gene.${NS}.${id}`);
    const row = geneRows[name] || {};
    if (!geneRows[name]) console.warn(`warning: ${mdFile} has no row for the gene ${name}`);
    const named = new RegExp(`\\b${name}\\b`).test(doneText);
    return {
      id, name, species: sp,
      family: short(json.family),
      sub: json.sub_family ? short(json.sub_family) : null,
      counters: short(json.counters),
      gains: row.Gains || "",
      downsides: row.Downsides || "",
      look: row.Visual || "",
      details: details[name] || "",
      limit: limits[name] || "",
      effects: { gains: json.gains || [], downsides: json.downsides || [] },
      rates: {
        selection: json.selection_rate ?? geneDefaults.selection,
        mutation: json.mutation_rate ?? geneDefaults.mutation,
        decay: json.decay_rate ?? geneDefaults.decay,
      },
      status: named || released ? "released" : "development",
      shot: shotOf(sp, "gene", id),
    };
  });
  list.sort((a, b) => (geneRows[a.name]?.index ?? 99) - (geneRows[b.name]?.index ?? 99));
  genes.push(...list);

  // The intro is the text under the title, without the lines about the file.
  const intro = paragraphs(md.find((x) => x.level === 1)?.lines || [])
    .filter((x) => !/^This document|DESIGN\.md|first drafts/.test(x));
  const babies = md.find((x) => /^Bab(y|ies)\b/.test(x.title));
  const jockeys = md.find((x) => /jockeys$/i.test(x.title));
  // The iron golem has the section "Built golems": a golem that a player builds gets no genes.
  const built = md.find((x) => /^Built\b/.test(x.title));
  const equipment = md.find((x) => x.title === "Equipment");
  const conversion = md.find((x) => x.title === "Conversion");
  // The text of the design file speaks to the developers. src/lib/voice.js
  // gives it the voice of a player.
  const voice = (x) => playerText(plain(x), { done: doneMilestones });
  const notes = (sec) => (sec ? bullets(sec.lines).map((x) => voice(x.text)).filter(Boolean) : []);
  // A kin species uses the genes of this species. The design file names its
  // section with 'See "Mooshroom".'.
  const kin = kinNames(intro.join(" ")).map((title) => ({ name: title, notes: notes(section(md, title)) }))
    .filter((k) => k.notes.length);
  // A kin species can also have its own design file, as the zombie villager.
  for (const f of fs.readdirSync(path.join(ROOT, "design/species"))) {
    const kinId = f.replace(/\.md$/, "");
    if (speciesIds.includes(kinId)) continue;
    const kinMd = sections(read(`design/species/${f}`));
    const head = kinMd.find((x) => x.level === 1);
    if (!head || !head.lines.some((l) => l.includes(`[${sp}.md](${sp}.md) defines`))) continue;
    const text = paragraphs(head.lines).filter((x) => !/^This document|\.md\b|first drafts/.test(x)).map(voice).filter(Boolean);
    kin.push({ name: head.title, notes: [...text, ...notes(section(kinMd, "Genes"))] });
  }
  species.push({
    id: sp,
    entity,
    name: md.find((x) => x.level === 1)?.title || sp,
    intro: voice(intro.join(" ")),
    kin,
    families: order,
    status: released ? "released" : "development",
    milestone: milestone ? milestone.key : null,
    shot: shotOf(sp, "plain", "plain"),
    art: list.filter((g) => g.shot).length,
    babies: notes(babies),
    hasBabies: babies ? bullets(babies.lines).some((x) => /^Only the .* gene makes/.test(x.text)) : false,
    jockeys: notes(jockeys),
    built: notes(built),
    equipment: notes(equipment),
    conversion: notes(conversion),
    // The rows for "All" in the gene details are rules for each gene of the species.
    geneRules: detailTable.filter((r) => r.Gene === "All").map((r) => r.Rules),
  });
}
for (const { id } of geneJson) {
  if (!genes.some((g) => g.id === id)) console.warn(`warning: the gene ${id} has no species with a family folder`);
}

const resultRules = tables(section(designMd, "Families").lines)
  .find((tb) => tb.head[0] === "Points of the genes")
  .map((r) => ({ points: r["Points of the genes"], result: r.Result }));
const powerOrder = (bullets(section(designMd, "Families").lines)
  .map((b) => b.text).find((x) => /order of power/.test(x)) || "")
  .split(/\s*\d+\.\s+/).slice(1).map((x) => x.replace(/\.$/, ""));

// Pressures: the JSON files and the tables of the design files. A pressure
// that a released gene counters is in the release.
// The conditions table of docs/data-packs.md gives the text of a pressure
// with one condition, when no design file gives a text for it.
const conditionText = Object.fromEntries(
  (tables(section(sections(read("docs/data-packs.md")), "Pressure").lines).find((x) => x.head[0] === "Condition") || [])
    .map((r) => [r.Condition.replace(/`/g, ""), r["True when"]]),
);
const pressures = pressureJson.map(({ id, json }) => {
  const users = genes.filter((g) => g.counters === id);
  return {
    id,
    damageTypes: json.damage_types || null,
    conditions: json.conditions || [],
    when: pressureText[id] || (json.conditions?.length === 1 && !json.damage_types && conditionText[json.conditions[0]]) || "",
    species: speciesIds.filter((sp) => users.some((g) => g.species === sp) || pressureSpecies[id]?.has(sp)),
    status: users.some((g) => g.status === "released") ? "released" : "development",
  };
});

// The text of DESIGN.md for the evolution page.
const designBullets = (title) => bullets(section(designMd, title).lines).map((b) => b.text);
const evolution = {
  pools: designBullets("Gene pools"),
  selection: designBullets("Selection"),
  balance: designBullets("Balance"),
  visuals: designBullets("Gene visuals"),
  extinction: designBullets("Extinction"),
  multiplayer: designBullets("Multiplayer"),
  categories: ["hot", "cold", "wet", "temperate", "nether", "end"].map((id) => ({
    id, name: t(`biome_category.${NS}.${id}`),
  })),
};
// The world rules of milestone 2d: the speed of evolution, gene flow,
// extinction, convergent evolution, and the gamerules. They come from the
// section "World rules" of docs/data-packs.md and from DESIGN.md.
const packMd = sections(read("docs/data-packs.md"));
const worldStart = packMd.findIndex((x) => x.title === "World rules");
const worldSection = (title) => {
  const found = packMd.slice(worldStart + 1).find((x) => x.title === title);
  if (!found) throw new Error(`docs/data-packs.md has no section "${title}" under "World rules"`);
  return found.lines;
};
const speedText = paragraphs(worldSection("Speed of evolution")).join(" ");
const flowLines = worldSection("Gene flow");
const worldRules = {
  milestone: milestoneOf("Milestone 2d"),
  speed: {
    text: speedText,
    // "It is 0 on Peaceful, 0.5 on Easy, 1 on Normal, and 1.5 on Hard."
    levels: [...speedText.matchAll(/(\d+(?:\.\d+)?) on (Peaceful|Easy|Normal|Hard)\b/g)]
      .map((m) => ({ difficulty: m[2], value: Number(m[1]) })),
  },
  flow: {
    text: paragraphs(flowLines).join(" "),
    neighbors: tables(flowLines)[0].map((r) => ({
      id: plain(r.Category),
      neighbors: /^none$/i.test(r.Neighbors) ? [] : r.Neighbors.split(",").map((x) => plain(x).trim()),
    })),
  },
  extinction: bullets(worldSection("Extinction")).map((b) => b.text),
  convergence: paragraphs(worldSection("Convergent evolution")),
  gamerules: tables(worldSection("Gamerules"))[0]
    .map((r) => ({ name: plain(r.Gamerule), value: plain(r.Default), result: r.Result })),
  design: {
    pools: designBullets("Gene pools"),
    balance: designBullets("Balance"),
    extinction: designBullets("Extinction"),
    species: designBullets("Species against species"),
  },
  messages: Object.fromEntries(["rare", "extinct", "back", "convergence"].map((k) => [k, t(`message.${NS}.${k}`)])),
  places: Object.fromEntries(["hot", "cold", "wet", "temperate", "nether", "end"].map((id) => [id, t(`biome_category.${NS}.${id}.biomes`)])),
  fireText: t(`pressure.${NS}.fire.text`),
};
if (worldRules.speed.levels.length !== 4) throw new Error("docs/data-packs.md: the speed of evolution does not give 4 difficulties");
if (worldRules.flow.neighbors.length !== 6) throw new Error("docs/data-packs.md: the gene flow table does not have 6 categories");
// Player evolution, milestone 3: design/player.md gives the text. The data
// files and the language file give the values that the game uses. The
// script compares the numbers of the design file with the data files and the
// code, and it fails when they do not agree.
const JAVA = "src/main/java/io/github/stivengjekaj/originofspawns";
function javaNumber(file, name) {
  // A value is a number or a product of numbers, for example 2L * 60L * 20L.
  const m = new RegExp(`\\b${name}\\s*=\\s*(-?[\\d_.]+[LFD]?(?:\\s*\\*\\s*[\\d_.]+[LFD]?)*);`).exec(read(`${JAVA}/${file}`));
  if (!m) throw new Error(`${file} has no constant ${name}`);
  return m[1].split("*").map((x) => Number(x.trim().replace(/[_LFD]/g, ""))).reduce((a, b) => a * b, 1);
}
const playerMd = sections(read("design/player.md"));
const playerLines = (title) => {
  const found = section(playerMd, title);
  if (!found) throw new Error(`design/player.md has no section "${title}"`);
  return found.lines;
};
const mustSay = (where, text, part) => {
  if (!text.replace(/\s+/g, " ").includes(part)) throw new Error(`${where} does not say "${part}", but the code does`);
};
const TICKS_PER_HOUR = 72_000;
const hours = (ticks) => (ticks === TICKS_PER_HOUR ? "1 hour" : `${ticks / TICKS_PER_HOUR} hours`);
const count = (s) => Number(String(s).replace(/,/g, ""));

const perkTable = tables(playerLines("Perks"));
const perkRows = perkTable.find((tb) => tb.head[1] === "XP");
const perkPressureRows = perkTable.find((tb) => tb.head[1] === "Pressure");
const perkJson = Object.fromEntries(jsonDir(path.join(DATA, "perk")).map((p) => [p.id, p.json]));
const perkList = perkRows.map((r) => {
  const id = Object.keys(perkJson).find((k) => t(`perk.${NS}.${k}`) === r.Perk);
  if (!id) throw new Error(`design/player.md: the perk ${r.Perk} has no data file`);
  const json = perkJson[id];
  if (json.xp_cost !== Number(r.XP)) throw new Error(`the perk ${id} costs ${json.xp_cost} XP in its data file, but ${r.XP} in design/player.md`);
  const pressure = json.pressure ? short(json.pressure) : "";
  const designPressure = plain(perkPressureRows.find((p) => p.Perk === r.Perk)?.Pressure || "");
  if (designPressure !== pressure) throw new Error(`the perk ${id} counts as ${pressure} in its data file, but ${designPressure} in design/player.md`);
  return {
    id,
    name: t(`perk.${NS}.${id}`),
    xp: json.xp_cost,
    gain: t(`perk.${NS}.${id}.gain`),
    cost: t(`perk.${NS}.${id}.cost`),
    not: (json.incompatible_with || []).map(short),
    lastTier: json.last_tier === true,
    pressure,
    reason: perkPressureRows.find((p) => p.Perk === r.Perk)?.Reason || "",
  };
});
if (perkList.length !== Object.keys(perkJson).length) throw new Error("design/player.md does not list each perk of the data files");
for (const p of perkList) for (const o of p.not) {
  if (!perkList.find((x) => x.id === o)?.not.includes(p.id)) throw new Error(`the pair ${p.id} and ${o} is in one data file only`);
}

const inheritedRows = tables(playerLines("Inherited genes"))[0];
const familyRows = tables(playerLines("Evolution classes"))[0];
const familyPressureRows = tables(playerLines("Mobs against the classes"))[0];
const inheritedJson = jsonDir(path.join(DATA, "inherited_gene"));
const playerFamilies = jsonDir(path.join(DATA, "player_family")).map(({ id, json }) => {
  const name = t(`player_family.${NS}.${id}`);
  const gene = inheritedJson.find((g) => short(g.json.family) === id);
  if (!gene) throw new Error(`the player family ${id} has no inherited gene`);
  const row = inheritedRows.find((r) => r.Family === name);
  const cls = familyRows.find((r) => r.Family === name);
  const pr = familyPressureRows.find((r) => r.Family === name);
  if (!row || !cls || !pr) throw new Error(`design/player.md has no row for the family ${name}`);
  const [to2, to3] = gene.json.uses;
  if (count(row["To tier 2"]) !== to2 || count(row["To tier 3"]) !== to3) {
    throw new Error(`the inherited gene ${gene.id} needs ${to2} and ${to3} uses in its data file, but design/player.md gives ${row["To tier 2"]} and ${row["To tier 3"]}`);
  }
  if (plain(pr.Pressure) !== short(json.pressure)) throw new Error(`the family ${id} counts as ${short(json.pressure)} in its data file, but ${plain(pr.Pressure)} in design/player.md`);
  return {
    id, name,
    activity: json.activity,
    pressure: short(json.pressure),
    reason: pr.Reason,
    tiers: [
      { gain: cls["Tier 1 gain"], cost: cls["Tier 1 cost"] },
      { gain: cls["Tier 2 gain"], cost: cls["Tier 2 cost"] },
    ],
    gene: {
      id: gene.id,
      name: t(`inherited_gene.${NS}.${gene.id}`),
      desc: t(`inherited_gene.${NS}.${gene.id}.desc`),
      tiers: [row["Tier 1"], row["Tier 2"], row["Tier 3"]],
      use: row.Use,
      uses: gene.json.uses,
    },
  };
});
const FAMILY_ORDER = ["fabers", "warriors", "wayfarers", "fossors", "cultors"];
playerFamilies.sort((a, b) => FAMILY_ORDER.indexOf(a.id) - FAMILY_ORDER.indexOf(b.id));

// The numbers of the code.
// The perk slots: slot 2 is open from the first start, slot 3 opens at the
// first known family, and slots 4 to 8 open at SLOT_PER_MILLE of the
// knowledge. design/player.md gives the same table with the hours of play.
const perkSlots = javaNumber("player/PlayerEvolution.java", "PERK_SLOTS");
const slotPerMille = (/SLOT_PER_MILLE = \{([^}]+)\}/.exec(read(`${JAVA}/player/PlayerKnowledge.java`)) || [])[1]
  ?.split(",").map((x) => Number(x.trim()));
if (!slotPerMille) throw new Error("PlayerKnowledge.java has no SLOT_PER_MILLE");
const slotRows = tables(playerLines("Perk slots"))[0];
if (slotRows.length !== slotPerMille.length || 2 + slotPerMille.length !== perkSlots) {
  throw new Error("design/player.md: the table of the perk slots does not have a row for each value of SLOT_PER_MILLE");
}
slotRows.forEach((r, i) => {
  if (Number(r.Slot) !== i + 4 || parseFloat(r.Knowledge) * 10 !== slotPerMille[i]) {
    throw new Error(`design/player.md: the slot ${r.Slot} opens at ${r.Knowledge}, but SLOT_PER_MILLE says ${slotPerMille[i] / 10}%`);
  }
});
const perkSlotList = [
  { slot: 2, when: "From the first start", hours: "" },
  { slot: 3, when: "At the first known family", hours: "" },
  ...slotRows.map((r) => ({ slot: Number(r.Slot), when: `At ${r.Knowledge} knowledge`, knowledge: r.Knowledge, hours: r["Hour of normal play"] })),
];
const schoolLines = playerLines("Schools");
const schoolText = schoolLines.join(" ");
mustSay("design/player.md, Schools", schoolText, `${javaNumber("player/PlayerPerks.java", "START_STRENGTH") * 100}%`);
mustSay("design/player.md, Schools", schoolText, hours(javaNumber("player/PlayerPerks.java", "GROW_TICKS")));
mustSay("design/player.md, Schools", schoolText, `keeps its growth for ${hours(javaNumber("player/PlayerPerks.java", "PARK_TICKS"))}`);
mustSay("design/player.md, Schools", schoolText, `offers ${javaNumber("player/PlayerPerks.java", "OFFER_SIZE")} random perks`);
mustSay("design/player.md, Schools", schoolText, `costs ${javaNumber("player/PlayerPerks.java", "REROLL_COST")} levels`);
const activityLines = playerLines("Activity");
const activityText = activityLines.join(" ");
mustSay("design/player.md, Activity", activityText, `after ${hours(javaNumber("player/PlayerClasses.java", "HALF_LIFE_TICKS"))} of play`);
mustSay("design/player.md, Activity", activityText, `less than ${javaNumber("player/PlayerClasses.java", "MIN_TOTAL")} points`);
mustSay("design/player.md, Activity", activityText, `by ${javaNumber("player/PlayerClasses.java", "SWITCH_LEAD") * 100}% or more`);
const epiLines = playerLines("Epigenetics");
const epiText = epiLines.join(" ");
const bucket = javaNumber("player/Epigenetics.java", "BUCKET_TICKS");
mustSay("design/player.md, Epigenetics", epiText, `After ${hours(bucket * javaNumber("player/Epigenetics.java", "BUFF_BUCKETS"))} of play`);
mustSay("design/player.md, Epigenetics", epiText, `last ${hours(bucket * javaNumber("player/Epigenetics.java", "HISTORY_BUCKETS"))} of play`);
mustSay("design/player.md, Epigenetics", epiText, `after ${hours(javaNumber("player/Epigenetics.java", "FADE_TICKS"))} of play`);
const epiJava = read(`${JAVA}/player/Epigenetics.java`);
const buffs = tables(epiLines)[0].map((r) => {
  const id = r.Category.toLowerCase();
  const pct = Number((/(\d+)%/.exec(r.Buff) || [])[1]);
  const line = new RegExp(`^\\s*${id.toUpperCase()}\\(.*$`, "m").exec(epiJava)?.[0] || "";
  const values = [...line.matchAll(/\b(\d+\.\d+)F?\b/g)].map((m) => Math.round(Number(m[1]) * 1000));
  if (![1000 - pct * 10, 1000 + pct * 10, pct * 10].some((v) => values.includes(v))) {
    throw new Error(`design/player.md: the ${r.Category} buff "${r.Buff}" does not agree with Epigenetics.java`);
  }
  return { id, name: t(`biome_category.${NS}.${id}`), buff: r.Buff };
});
const activityEnum = read(`${JAVA}/definition/PlayerActivity.java`);
const perPoint = Object.fromEntries([...activityEnum.matchAll(/^\s*([A-Z]+)\(([\d.]+)\)/gm)].map((m) => [m[1].toLowerCase(), Number(m[2])]));
mustSay("design/player.md, Activity", activityText, `${perPoint.fight} damage dealt`);
mustSay("design/player.md, Activity", activityText, `${perPoint.travel} blocks traveled`);
const pressureWeights = [
  javaNumber("player/PlayerPressure.java", "MAIN_FAMILY_WEIGHT"),
  javaNumber("player/PlayerPressure.java", "SECOND_FAMILY_WEIGHT"),
];
const familyPressureText = playerLines("Mobs against the classes").join(" ");
mustSay("design/player.md, Mobs against the classes", familyPressureText, `times ${pressureWeights[0]} for the main family`);
mustSay("design/player.md, Mobs against the classes", familyPressureText, `times ${pressureWeights[1]} for the second family`);

const player = {
  milestone: milestoneOf("Milestone 3"),
  knowledge: bullets(playerLines("Knowledge")).map((b) => b.text),
  slots: perkSlotList,
  firstStart: bullets(playerLines("First start")).map((b) => b.text),
  quote: t(`screen.${NS}.first_start.quote`).replace(/^"|"$/g, ""),
  quoteSource: t(`screen.${NS}.first_start.source`),
  inheritance: t(`screen.${NS}.first_start.inheritance`),
  inheritedRules: bullets(playerLines("Inherited genes")).map((b) => b.text),
  families: playerFamilies,
  classRules: bullets(playerLines("Evolution classes")).map((b) => b.text),
  activity: bullets(activityLines).map((b) => b.text),
  classPressure: bullets(playerLines("Mobs against the classes")).map((b) => b.text),
  perkRules: bullets(playerLines("Perks")).filter((b) => b.depth === 0).map((b) => b.text),
  perks: perkList,
  schools: {
    rules: bullets(schoolLines).map((b) => b.text),
    lamarck: t(`screen.${NS}.first_start.lamarck`),
    darwin: t(`screen.${NS}.first_start.darwin`),
  },
  epigenetics: { rules: bullets(epiLines).map((b) => b.text), buffs },
  notebook: bullets(playerLines("Notebook")).map((b) => b.text),
};

// Multiplayer and the Royal Society, milestone 5: design/royal-society.md
// gives the text. The recipe, the trades, the chest of the study, and the
// numbers of the desk come from the data files and the code.
const societyMd = sections(read("design/royal-society.md"));
const societyLines = (title) => {
  const found = section(societyMd, title);
  if (!found) throw new Error(`design/royal-society.md has no section "${title}"`);
  return found.lines;
};
const MOD_DATA = path.join(RES, "data", NS);
// The name of an item: the language file for an item of the mod, else the id.
const itemName = (id) => {
  const [ns, name] = id.replace(/^#/, "").split(":");
  if (ns === NS) return t(`item.${NS}.${name}`, t(`block.${NS}.${name}`));
  return name.replace(/_/g, " ");
};
const deskText = societyLines("The Royal Society desk").join(" ");
const deskSlots = javaNumber("society/RoyalSocietyDeskBlockEntity.java", "SLOTS");
const pagesForLevel = javaNumber("society/RoyalSocietyDeskBlockEntity.java", "PAGES_FOR_LEVEL");
const maxCost = javaNumber("society/RoyalSocietyDeskBlockEntity.java", "MAX_COST");
mustSay("design/royal-society.md, desk", deskText, `${deskSlots} notebook slots`);
mustSay("design/royal-society.md, desk", deskText, `each ${pagesForLevel} new pages`);
mustSay("design/royal-society.md, desk", deskText, `to ${maxCost} levels at most`);
const recipeJson = readJson(path.join(MOD_DATA, "recipe/royal_society_desk.json"));
const LEVELS = ["Novice", "Apprentice", "Journeyman", "Expert", "Master"];
const tradeRows = tables(societyLines("The Naturalist"))[0];
const trades = LEVELS.map((level, i) => {
  const dir = path.join(MOD_DATA, "villager_trade/naturalist", String(i + 1));
  const list = jsonDir(dir).map(({ json }) => ({
    wants: { item: itemName(json.wants.id), count: json.wants.count ?? 1 },
    gives: { item: itemName(json.gives.id), id: json.gives.id, count: json.gives.count ?? 1 },
  }));
  if (!list.length) throw new Error(`the Naturalist has no trades at level ${i + 1}`);
  const row = tradeRows.find((r) => r.Level === level);
  if (!row) throw new Error(`design/royal-society.md has no trade row for ${level}`);
  // Each count of the data files must be in the row of the design file.
  for (const x of list) {
    const word = x.wants.item === "emerald" ? "emeralds?" : x.wants.item.split(" ")[0];
    if (!new RegExp(`\\b${x.wants.count} ${word}`).test(`${row["The Naturalist buys"]} ${row["The Naturalist sells"]}`)) {
      throw new Error(`the Naturalist trade ${x.wants.count} ${x.wants.item} for ${x.gives.item} is not in design/royal-society.md`);
    }
  }
  return {
    level,
    buys: list.filter((x) => x.gives.id === "minecraft:emerald").map((x) => x.wants),
    sells: list.filter((x) => x.gives.id !== "minecraft:emerald").map((x) => ({ item: x.gives.item, id: x.gives.id, emeralds: x.wants.count })),
  };
});
const studyLoot = readJson(path.join(MOD_DATA, "loot_table/chests/village/study.json"))
  .pools.flatMap((p) => p.entries.map((e) => itemName(e.name)));
const studyTypes = (/TYPES\s*=\s*List\.of\(([^)]*)\)/.exec(read(`${JAVA}/society/Studies.java`)) || [])[1]
  ?.match(/"([a-z]+)"/g).map((x) => x.replace(/"/g, ""));
if (!studyTypes?.length) throw new Error("Studies.java has no list of village types");
for (const type of studyTypes) {
  if (!fs.existsSync(path.join(MOD_DATA, `structure/village/${type}/houses/${type}_study.nbt`))) throw new Error(`the study of ${type} has no structure file`);
}
const society = {
  milestone: milestoneOf("Milestone 5"),
  notebook: bullets(societyLines("The pages of a notebook")).map((b) => b.text),
  desk: {
    rules: bullets(societyLines("The Royal Society desk")).map((b) => b.text),
    name: t(`block.${NS}.royal_society_desk`),
    slots: deskSlots,
    pagesForLevel,
    maxCost,
    recipe: recipeJson.pattern.map((row) => [...row.padEnd(3)].map((c) => (c === " " ? null : itemName(recipeJson.key[c])))),
  },
  naturalist: {
    name: t(`entity.${NS}.villager.naturalist`),
    rules: bullets(societyLines("The Naturalist")).map((b) => b.text),
    trades,
  },
  fieldNotes: {
    name: t(`item.${NS}.field_notes`),
    rare: t(`item.${NS}.rare_field_notes`),
    messages: Object.fromEntries(["family", "gene", "species", "nothing"].map((k) => [k, t(`message.${NS}.field_notes.${k}`)])),
  },
  study: { rules: bullets(societyLines("The study")).map((b) => b.text), types: studyTypes, loot: studyLoot },
  checks: bullets(societyLines("Multiplayer checks")).map((b) => b.text),
  ownerTooltip: t(`item.${NS}.beagle_notebook.owner`),
};

const notebook = {
  design: designBullets("Beagle Notebook"),
  mobInfo: designBullets("Mob info on hover"),
  m4: milestoneOf("Milestone 4"),
  lang: Object.fromEntries(Object.entries(lang).filter(([k]) => /^(screen|mob_info)\./.test(k))),
  itemName: t(`item.${NS}.beagle_notebook`),
};
const perks = tables(section(designMd, "Player adaptations").lines)[1]
  .map((r) => ({ name: r.Perk, gain: r.Gain, cost: r.Cost }));
const dataPacks = mdToHtml(read("docs/data-packs.md"));

// ---------------------------------------------------------------------------
// Output

// The facts of the Getting started guide: what the mod needs, and the
// recipe of the Beagle Notebook.
const modJson = readJson(path.join(RES, "fabric.mod.json"));
const notebookRecipe = readJson(path.join(MOD_DATA, "recipe/beagle_notebook.json"));
if (notebookRecipe.type !== "minecraft:crafting_shapeless") throw new Error("The guide says that the notebook recipe is shapeless. The recipe file changed.");
const start = {
  java: String(modJson.depends.java || "").replace(/^>=\s*/, ""),
  fabricApi: "fabric-api" in modJson.depends,
  notebookRecipe: notebookRecipe.ingredients.map((i) => itemName(typeof i === "string" ? i : i.item)),
  notebookName: t(`item.${NS}.beagle_notebook`),
};

// The records of the notebook: the advancements of the mod, in the order of
// Records.ALL. Each one has the name of a chapter of "On the Origin of Species".
const recordsJava = read(`${JAVA}/notebook/Records.java`);
const recordIds = Object.fromEntries([...recordsJava.matchAll(/static final String ([A-Z_]+) = "([a-z_]+)";/g)].map((m) => [m[1], m[2]]));
const recordAll = /List<String> ALL = List\.of\(([^)]*)\)/.exec(recordsJava);
if (!recordAll) throw new Error("Records.java has no list ALL. Check the regex of build.mjs.");
const records = recordAll[1].split(",").map((x) => recordIds[x.trim()]).map((id) => {
  if (!id || !lang[`advancements.${NS}.${id}.title`]) throw new Error(`The record ${id} has no title in the language file.`);
  return { id, title: t(`advancements.${NS}.${id}.title`), text: t(`advancements.${NS}.${id}.description`) };
});

// The rules of breeding for the Breeding guide, from design/milestone-6.md.
// Each number comes from the design. A missing rule fails the build.
const m6 = sections(read("design/milestone-6.md"));
const m6Text = (title) => flat(section(m6, title)?.lines.join(" ") || "");
const m6Number = (title, re, what) => {
  const m = re.exec(m6Text(title));
  if (!m) throw new Error(`design/milestone-6.md: the section "${title}" does not give ${what}.`);
  return m[1];
};
const speciesIdOf = (name) => name.toLowerCase().replace(/\s+/g, "_");
const m6Table = (title) => (tables(section(m6, title)?.lines || [])[0] || []).map((r) => ({ id: speciesIdOf(r.Species), name: r.Species, note: r.Notes || "" }));
const breeding = {
  milestone: "Milestone 6",
  oneParent: Number(m6Number("Artificial selection", /one parent carries goes to the baby with a chance of (\d+)%/, "the chance of a gene of one parent")),
  maxGenes: Number(m6Number("Artificial selection", /A baby has at most (\d+) genes/, "the most genes of a baby")),
  mutation: Number(m6Number("Artificial selection", /with a chance of (\d+)%, the baby swaps one gene/, "the chance of a mutation")),
  pureIn: m6Number("Artificial selection", /make a pure family in ([a-z ]+?) generations/, "the generations to a pure family"),
  example: m6Number("Selected traits", /For example, (a sheep with .*?slower)\./, "the sheep example"),
  lineFrom: Number(m6Number("Pedigree", /bred mob of generation (\d+) or more/, "the generation of a line")),
  treeGenerations: Number(m6Number("Pedigree", /a tree of (\d+) generations/, "the generations of the tree")),
  bred: m6Table("Mobs that a player breeds"),
  wild: m6Table("Wild mobs"),
  already: (/^The (.+?) already\s+have genes/m.exec(section(m6, "Mobs that a player breeds")?.lines.join("\n") || "")?.[1] || "")
    .replace(/, and /, ", ").split(/,\s*/).map((x) => speciesIdOf(x.replace(/^the /, ""))).filter(Boolean),
};
if (breeding.bred.length < 10 || breeding.wild.length < 5) throw new Error("design/milestone-6.md: the species tables of the breeding guide are missing.");

// Small WebP copies of the mob pictures, for the lists of mobs. A list with
// 45 full pictures is too heavy for a phone. The copies go in public/thumbs/,
// and the build makes a copy again only when its picture changes.
async function thumb(src, height) {
  if (!src) return null;
  const from = path.join(SITE, "public", src);
  const rel = `thumbs/${src.replace(/^shots\//, "").replace(/\.png$/, "")}-${height}.webp`;
  const to = path.join(SITE, "public", rel);
  if (!fs.existsSync(to) || fs.statSync(to).mtimeMs < fs.statSync(from).mtimeMs) {
    fs.mkdirSync(path.dirname(to), { recursive: true });
    await sharp(from).resize({ height, withoutEnlargement: true }).webp({ quality: 82, alphaQuality: 90 }).toFile(to);
  }
  return rel;
}
for (const sp of species) sp.thumb = await thumb(sp.shot?.front, 240);
for (const f of families) f.thumb = await thumb(f.shot?.front, 440);

// The groups of the mobs, in the order of the Contents chapter of the
// notebook. The client code keeps them in ContentsPages.GROUPS. The farm and
// the wild animals of milestone 6 get their own groups. src/lib/groups.js
// gives the rules.
const contentsJava = read("src/client/java/io/github/stivengjekaj/originofspawns/client/screen/book/ContentsPages.java");
const notebookGroups = [...contentsJava.matchAll(/groups\.put\("([a-z_]+)",\s*List\.of\(([^)]*)\)\)/g)]
  .map(([, id, list]) => ({ id, name: t(`screen.originofspawns.notebook.group.${id}`), species: [...list.matchAll(/"([a-z_]+)"/g)].map((m) => m[1]) }));
if (!notebookGroups.length) throw new Error("ContentsPages.java has no groups. Check the regex of build.mjs.");
const groups = makeGroups({
  notebook: notebookGroups,
  speciesIds,
  farm: [...breeding.bred.map((x) => x.id), ...breeding.already],
  wild: breeding.wild.map((x) => x.id),
  // The village is the species that evolve by trade, and the bosses are the
  // species with a boss file.
  village: pressures.find((p) => p.id === "trade")?.species || [],
  bosses: fs.readdirSync(path.join(DATA, "boss")).map((f) => f.replace(/\.json$/, "")),
  names: {
    farm: t("screen.originofspawns.notebook.group.farm", "Farm animals"),
    wild: t("screen.originofspawns.notebook.group.wild", "Wild animals"),
    village: t("screen.originofspawns.notebook.group.village", "The village"),
    bosses: t("screen.originofspawns.notebook.group.bosses", "Bosses"),
    other: t("screen.originofspawns.notebook.group.other", "Other"),
  },
});

// Milestone 8, mobs against mobs. The mimic genes, the display genes, and the
// parasites come from the data, the language file, and Parasites.java.
const geneData = Object.fromEntries(geneJson.map(({ id, json }) => [id, json]));
const geneRef = (g) => ({ id: g.id, name: g.name, species: g.species, shot: g.shot });
const parasitesJava = read("src/main/java/io/github/stivengjekaj/originofspawns/evolution/Parasites.java");
const parasiteKinds = [...parasitesJava.matchAll(/^\t\t([A-Z_]+)\(((?:\s*"[a-z_]+",?)+)\)[,;]/gm)].map(([, kind, list]) => {
  const id = kind.toLowerCase();
  const key = `screen.originofspawns.notebook.parasites`;
  return {
    id,
    name: t(`${key}.kind.${id}`),
    hosts: t(`${key}.hosts.${id}`),
    effect: t(`${key}.effect.${id}`),
    species: [...list.matchAll(/"([a-z_]+)"/g)].map((m) => m[1]),
  };
});
if (parasiteKinds.length !== 10) throw new Error(`Parasites.java gives ${parasiteKinds.length} parasite kinds, not 10. Check the regex of build.mjs.`);
const rivals = {
  milestone: milestoneOf("Milestone 8"),
  mimics: genes.filter((g) => geneData[g.id]?.mimics).map((g) => ({
    ...geneRef(g), gains: plain(g.gains), mimics: [].concat(geneData[g.id].mimics).map((m) => species.find((x) => x.id === short(m))?.name ?? short(m).replace(/_/g, " ")),
  })),
  display: speciesIds.map((sp) => ({ species: sp, genes: genes.filter((g) => g.species === sp && geneData[g.id]?.display).map(geneRef) }))
    .filter((x) => x.genes.length),
  displayCount: genes.filter((g) => geneData[g.id]?.display).length,
  houndshot: genes.find((g) => g.id === "houndshot") ? geneRef(genes.find((g) => g.id === "houndshot")) : null,
  parasites: parasiteKinds,
};

// Milestone 9, the voyage. The names come from the language file.
const BEAKS = ["ground_beak", "large_ground_beak", "cactus_beak", "warbler_beak", "tree_beak", "vampire_beak"];
const voyage = {
  milestone: milestoneOf("Milestone 9"),
  beaks: BEAKS.map((id) => ({ id, name: t(`beak.${NS}.${id}`), finch: t(`finch.${NS}.${id}`) })),
  advancements: ["variation_in_a_natural_state", "galapagos_archipelago", "on_the_voyage"].map((id) => ({
    id, title: t(`advancements.${NS}.${id}.title`), description: t(`advancements.${NS}.${id}.description`),
  })),
  darwin: [1, 2, 3].map((n) => ({
    place: t(`notebook.${NS}.voyage.page${n}.place`), text: t(`notebook.${NS}.voyage.page${n}.text`),
  })),
};

// Milestone 10, fossils and the museum. The numbers come from the Java
// constants, the recipes and the curator trades from the data files.
// A fraction as 1.0F / 8.0F gives "1 in 8". javaNumber reads the other numbers.
const javaOneIn = (file, name) => {
  const m = new RegExp(`\\b${name}\\s*=\\s*1(?:\\.0F?)?\\s*/\\s*([\\d.]+)F?;`).exec(read(`${JAVA}/${file}`));
  if (!m) throw new Error(`${file} has no constant ${name} of the form 1 / n`);
  return Number(m[1]);
};
const recipeItem = (id) => {
  if (id.startsWith("#")) return "any " + id.replace(/^#[a-z_]+:/, "").replace(/s$/, "").replace(/_/g, " ");
  const name = itemName(id);
  return name.charAt(0).toUpperCase() + name.slice(1);
};
const recipeOf = (id) => {
  const r = readJson(path.join(DATA, "../recipe", id + ".json"));
  return { id, name: t(`block.${NS}.${id}`), pattern: r.pattern, key: Object.fromEntries(Object.entries(r.key).map(([k, v]) => [k, recipeItem(v)])) };
};
const curatorTrades = [1, 2, 3].map((level) => ({
  level,
  trades: fs.readdirSync(path.join(DATA, "../villager_trade/curator", String(level))).sort().map((f) => {
    const j = readJson(path.join(DATA, "../villager_trade/curator", String(level), f));
    const grade = j.wants.components?.[`${NS}:fossil_grade`];
    const count = (stack, extra = "") => {
      const n = stack.count ?? 1;
      return `${n} ${extra}${itemName(stack.id).toLowerCase()}${n > 1 ? "s" : ""}`;
    };
    return { wants: count(j.wants, grade ? grade + " " : ""), gives: count(j.gives) };
  }),
}));
const museum = {
  milestone: milestoneOf("Milestone 10"),
  vanillaOneIn: javaOneIn("fossil/FossilLoot.java", "VANILLA_CHANCE"),
  commonDays: javaNumber("fossil/FossilRecords.java", "COMMON_DAYS"),
  lostFrequency: javaNumber("fossil/FossilItem.java", "LOST_FREQUENCY"),
  dropChance: javaNumber("museum/DropGenes.java", "CHANCE"),
  jarSize: javaNumber("museum/SpecimenJars.java", "MAX_SIZE"),
  curatorRange: javaNumber("museum/Curators.java", "SEARCH_RANGE"),
  galleryRange: javaNumber("museum/Galleries.java", "GALLERY_RANGE"),
  setFamilies: javaNumber("museum/Galleries.java", "SET_FAMILIES"),
  masterSpecies: javaNumber("museum/Galleries.java", "MASTER_SPECIES"),
  readSeconds: javaNumber("museum/SequencerBlockEntity.java", "READ_TICKS") / 20,
  labMinutes: javaNumber("museum/Labs.java", "RUN_TICKS") / 20 / 60,
  labEmeralds: javaNumber("museum/Labs.java", "EMERALDS"),
  restoreLevel: javaNumber("museum/Labs.java", "RESTORE_LEVEL"),
  recipes: ["display_case", "specimen_jar", "sequencer", "lab"].map(recipeOf),
  curatorTrades,
  advancement: { title: t(`advancements.${NS}.imperfection_of_the_geological_record.title`), description: t(`advancements.${NS}.imperfection_of_the_geological_record.description`) },
  fossilNames: ["common", "last", "boundary", "lost"].map((kind) => ({ kind, name: t(`item.${NS}.fossil.${kind}`).replace("%s", "Zombie") })),
};
if (museum.curatorTrades.some((l) => l.trades.length !== 2)) throw new Error("The curator trades of levels 1 to 3 changed. Check the museum page.");

// The end game, milestone 11: the numbers come from the code, the data files,
// and the language file.
const bossGenes = (species) => geneJson
  .filter((g) => g.json.species === `minecraft:${species}`)
  .map((g) => ({ gene: t(`gene.${NS}.${g.id}`), pressure: short(g.json.counters) }));
const bossCauses = (species) => {
  const seen = new Map();
  for (const g of bossGenes(species)) {
    if (!seen.has(g.pressure)) seen.set(g.pressure, { pressure: g.pressure, cause: t(`pressure.${NS}.${g.pressure}.cause`), genes: [] });
    seen.get(g.pressure).genes.push(g.gene);
  }
  return [...seen.values()];
};
const endGame = {
  milestone: milestoneOf("Milestone 11"),
  worldGeneDays: javaNumber("evolution/WorldGenes.java", "DAYS"),
  worldGeneMinDeaths: javaNumber("evolution/WorldGenes.java", "MIN_DEATHS"),
  messageRange: javaNumber("evolution/WorldGenes.java", "MESSAGE_RANGE"),
  fightRange: javaNumber("evolution/BossFights.java", "RANGE"),
  fightAwaySeconds: javaNumber("evolution/BossFights.java", "AWAY_TICKS") / 20,
  witnessRange: javaNumber("evolution/Lineage.java", "WITNESS_RANGE"),
  bosses: fs.readdirSync(path.join(DATA, "boss")).map((f) => {
    const json = readJson(path.join(DATA, "boss", f));
    return { id: f.replace(/\.json$/, ""), name: species.find((sp) => sp.id === f.replace(/\.json$/, ""))?.name || f, maxLevel: json.max_level ?? 5, feeders: json.feeders.map(short) };
  }),
  causes: { wither: bossCauses("wither"), ender_dragon: bossCauses("ender_dragon") },
  messages: { wither: t(`message.${NS}.world_gene.wither`), dragon: t(`message.${NS}.world_gene.dragon`) },
  queen: {
    days: javaNumber("evolution/RedQueen.java", "DAYS"),
    historyDays: javaNumber("evolution/RedQueen.java", "HISTORY_DAYS"),
    activeHours: javaNumber("evolution/RedQueen.java", "ACTIVE_TICKS") / TICKS_PER_HOUR,
    step: javaNumber("evolution/RedQueen.java", "STEP") * 100,
    start: javaNumber("evolution/RedQueen.java", "START"),
    end: javaNumber("evolution/RedQueen.java", "END"),
    streak: javaNumber("evolution/RedQueen.java", "STREAK"),
    weaker: Math.round((1 - javaNumber("evolution/RedQueen.java", "MOBS_LEAD_SELECTION")) * 100),
    stronger: Math.round((javaNumber("evolution/RedQueen.java", "PLAYERS_LEAD_SELECTION") - 1) * 100),
    perkDivisor: javaNumber("evolution/RedQueen.java", "PERK_DIVISOR"),
    quote: t(`screen.${NS}.notebook.red_queen.quote`),
    quoteSource: t(`screen.${NS}.notebook.red_queen.quote_source`),
    messages: ["mobs_lead", "players_lead", "even"].map((k) => t(`message.${NS}.red_queen.${k}`)),
  },
  mutationChance: Math.round(javaNumber("player/Offspring.java", "MUTATION_CHANCE") * 100),
  lineageText: t(`screen.${NS}.first_start.lineage`),
  lastTier: Object.keys(perkJson).filter((id) => perkJson[id].last_tier),
  advancement: { title: t(`advancements.${NS}.morphology.title`), description: t(`advancements.${NS}.morphology.description`) },
};
if (endGame.lastTier.length !== 3) throw new Error("The last perk tier does not have 3 perks. Check the end game page.");
if (endGame.causes.wither.length === 0 || endGame.causes.ender_dragon.length === 0) throw new Error("The wither or the dragon has no genes. Check the end game page.");

// Sharing and compatibility, milestone 12: the numbers come from the code,
// the language file, and gradle.properties.
const gradleProp = (key) => {
  const m = new RegExp(`^${key}\\s*=\\s*(.*)$`, "m").exec(read("gradle.properties"));
  if (!m) throw new Error(`gradle.properties has no ${key}`);
  return m[1].trim();
};
const sharing = {
  milestone: milestoneOf("Milestone 12"),
  exportFolder: read(`${JAVA}/export/WorldExport.java`).match(/FOLDER = "([^"]+)"/)[1],
  cooldownSeconds: javaNumber("export/WorldExport.java", "COOLDOWN_MILLIS") / 1000,
  posterWidth: javaNumber("export/Poster.java", "WIDTH"),
  posterHeight: javaNumber("export/Poster.java", "HEIGHT"),
  posterSpecies: javaNumber("export/Poster.java", "MAX_SPECIES"),
  historyDays: javaNumber("export/ExportHistory.java", "DAILY_DAYS"),
  historyStep: javaNumber("export/ExportHistory.java", "STEP"),
  exportButton: t(`screen.${NS}.notebook.export`),
  exportMessages: ["started", "ready", "busy", "operator"].map((k) => t(`message.${NS}.export.${k}`)),
  seasonWeight: javaNumber("evolution/Seasons.java", "WEIGHT"),
  seasonSeconds: javaNumber("evolution/Seasons.java", "KEEP_TICKS") / 20,
  optionsFile: read(`${JAVA}/config/ServerOptions.java`).match(/FILE = "([^"]+)"/)[1],
  scopeKey: read(`${JAVA}/config/ServerOptions.java`).match(/POOL_SCOPE = "([^"]+)"/)[1],
  options: {
    mobInfo: t(`screen.${NS}.options.mob_info`),
    mobInfoValues: ["off", "notebook", "always"].map((k) => t(`screen.${NS}.options.mob_info.${k}`)),
    scope: t(`screen.${NS}.options.pool_scope`),
    scopeValues: ["per_category", "global"].map((k) => t(`screen.${NS}.options.pool_scope.${k}`)),
    scopeNote: t(`screen.${NS}.options.pool_scope.note`),
  },
  mobInfoKey: t(`key.${NS}.mob_info`),
  minecraft: gradleProp("minecraft_version"),
  mods: [
    { id: "jade", name: "Jade", version: gradleProp("jade_version") },
    { id: "rei", name: "Roughly Enough Items (REI)", version: gradleProp("rei_version") },
    { id: "modmenu", name: "Mod Menu", version: gradleProp("modmenu_version") },
    { id: "appleskin", name: "AppleSkin", version: "" },
    { id: "iris", name: "Iris", version: gradleProp("iris_version") },
    { id: "sodium", name: "Sodium", version: gradleProp("sodium_version") },
    { id: "lithium", name: "Lithium", version: gradleProp("lithium_version") },
    { id: "serene-seasons", name: "Serene Seasons", version: "" },
  ],
};
if (!read(`${JAVA}/evolution/Seasons.java`).includes("sereneseasons")) throw new Error("Seasons.java no longer reads Serene Seasons. Check the seasons page.");

const out = {
  generated: new Date().toISOString().slice(0, 10),
  repo: REPO,
  version: modVersion,
  minecraft,
  fabric,
  links,
  tagline,
  subtitle,
  overview: plainDeep(overview),
  features: plainDeep(features),
  roadmap: plainDeep(roadmap.map(({ text, ...r }) => r)),
  species: plainDeep(species),
  families,
  minors,
  hybrids,
  resultRules,
  powerOrder,
  pressures: plainDeep(pressures),
  genes: genes.map((g) => ({ ...g, gains: plain(g.gains), downsides: plain(g.downsides), look: plain(g.look), details: plain(g.details), limit: plain(g.limit) })),
  evolution: plainDeep(evolution),
  notebook: { ...plainDeep(notebook), lang: notebook.lang },
  perks: plainDeep(perks),
  dataPacks,
  worldRules: plainDeep(worldRules),
  player: plainDeep(player),
  society: plainDeep(society),
  groups,
  start,
  records,
  breeding,
  rivals,
  voyage,
  museum,
  endGame,
  geneDefaults,
  sharing,
};

fs.mkdirSync(path.join(SITE, "src/data"), { recursive: true });
fs.writeFileSync(path.join(SITE, "src/data/site.json"), JSON.stringify(out, null, 1) + "\n");

const PUBLIC = path.join(SITE, "public");
const img = path.join(PUBLIC, "img");
fs.mkdirSync(img, { recursive: true });
fs.copyFileSync(path.join(ASSETS, "textures/item/beagle_notebook.png"), path.join(img, "beagle_notebook.png"));
// The pictures of the items and the desk of the Royal Society.
for (const [from, to] of [["item/field_notes.png", "field_notes.png"], ["item/rare_field_notes.png", "rare_field_notes.png"], ["block/royal_society_desk_front.png", "royal_society_desk.png"]]) {
  fs.copyFileSync(path.join(ASSETS, "textures", from), path.join(img, to));
}
// The icons of the perks, the player families, and the inherited genes.
for (const kind of ["perk", "family", "inherited"]) {
  const from = path.join(ASSETS, "textures/gui/player", kind);
  const to = path.join(img, "player", kind);
  fs.mkdirSync(to, { recursive: true });
  for (const f of fs.readdirSync(from).filter((x) => x.endsWith(".png"))) fs.copyFileSync(path.join(from, f), path.join(to, f));
}

const withShot = genes.filter((g) => g.shot).length;
if (!fs.existsSync(SHOTS)) console.warn("warning: website/public/shots/ is not there, so the pages show no pictures");
console.log(`species: ${species.map((x) => x.id).join(", ")}, genes: ${genes.length} (${withShot} with a picture), families: ${families.length}, ` +
  `minor families: ${minors.length}, hybrids: ${hybrids.length}, pressures: ${pressures.length}, ` +
  `family pictures: ${families.filter((f) => f.shot).length}, milestones: ${roadmap.length}`);
