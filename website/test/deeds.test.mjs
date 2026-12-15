// The words of the pressures. The test builds its own pressures, so it does
// not read the files of the mod.
import { test } from "node:test";
import assert from "node:assert/strict";
import { deed, cause, hasWords } from "../src/lib/deeds.js";

const p = (id) => ({ id, when: `data text of ${id}` });
const NEW = ["predator", "drown", "heat", "hunger", "player", "trade", "protected", "cure", "raid", "zombie"];

test("each pressure of milestone 6 has words of its own", () => {
  for (const id of NEW) {
    assert.ok(hasWords(id), id);
    assert.notEqual(deed(p(id), "cow"), p(id).when, id);
  }
});

test("a raid means a different thing for a villager and for a pillager", () => {
  assert.match(deed(p("raid"), "villager"), /raider kills it/);
  assert.match(deed(p("raid"), "wandering_trader"), /raider kills it/);
  assert.equal(deed(p("raid"), "pillager"), "You kill it in a raid");
});

test("a pressure with no words uses the text of its data file", () => {
  assert.equal(deed(p("a_new_pressure"), "zombie"), "data text of a_new_pressure");
  assert.equal(cause(p("a_new_pressure")), "a new pressure");
  assert.equal(hasWords("a_new_pressure"), false);
});

test("the words use no em-dash and no last stop", () => {
  for (const id of NEW) for (const sp of ["cow", "villager"]) {
    const text = deed(p(id), sp);
    assert.doesNotMatch(text, /—/, id);
    assert.doesNotMatch(text, /\.$/, id);
  }
});

test("a fish or a squid has a predator of the water", () => {
  const p = { id: "predator", when: "data text" };
  for (const sp of ["cod", "squid"]) assert.match(deed(p, sp), /axolotl/);
  assert.match(deed(p, "rabbit"), /wolf/);
});
