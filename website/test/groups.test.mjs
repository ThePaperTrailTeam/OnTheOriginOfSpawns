// The rules of the groups of the mob list. The test builds its own species,
// so it does not read the files of the mod.
import { test } from "node:test";
import assert from "node:assert/strict";
import { makeGroups } from "../src/lib/groups.js";

const notebook = [
  { id: "undead", name: "The undead", species: ["zombie", "cow_zombie"] },
  { id: "neutral", name: "Neutral mobs", species: ["wolf"] },
];

test("a farm or wild group with no data does not show", () => {
  const g = makeGroups({ notebook, speciesIds: ["zombie", "wolf"], farm: ["cow", "wolf"], wild: ["cod"] });
  assert.deepEqual(g.map((x) => x.id), ["undead", "neutral"]);
});

test("a species that a notebook group names waits for its data", () => {
  const g = makeGroups({ notebook, speciesIds: ["zombie", "wolf"] });
  assert.deepEqual(g[0].species, ["zombie"]);
});

test("new farm and wild species fill their groups, and a notebook group keeps its species", () => {
  const g = makeGroups({ notebook, speciesIds: ["zombie", "wolf", "cow", "cod", "finch"], farm: ["cow", "wolf"], wild: ["cod"] });
  assert.deepEqual(g.map((x) => [x.id, x.species]), [
    ["undead", ["zombie"]], ["neutral", ["wolf"]], ["farm", ["cow"]], ["wild", ["cod"]], ["other", ["finch"]],
  ]);
});

test("the village and the bosses get their own groups after the wild animals", () => {
  const g = makeGroups({ notebook, speciesIds: ["zombie", "warden", "villager", "cod"], wild: ["cod"], village: ["villager"], bosses: ["warden"] });
  assert.deepEqual(g.map((x) => [x.id, x.species]), [
    ["undead", ["zombie"]], ["wild", ["cod"]], ["village", ["villager"]], ["bosses", ["warden"]],
  ]);
});

test("a group of milestone 6 with the id of a notebook group adds to that group", () => {
  const book = [...notebook, { id: "farm", name: "The farm", species: ["cow"] }];
  const g = makeGroups({ notebook: book, speciesIds: ["cow", "pig"], farm: ["pig"] });
  assert.deepEqual(g.map((x) => [x.id, x.name, x.species]), [["farm", "The farm", ["cow", "pig"]]]);
});
