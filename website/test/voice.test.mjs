// The rules that give the text of a design file the voice of a player. The
// test writes its own sentences, so it does not read the design files.
import { test } from "node:test";
import assert from "node:assert/strict";
import { playerText, kinNames } from "../src/lib/voice.js";

test("a sentence keeps its facts and loses the name of a design file", () => {
  assert.equal(playerText("A bred calf takes its genes from its parents, as milestone-6.md says."), "A bred calf takes its genes from its parents.");
  assert.equal(playerText("It keeps its spear, as DESIGN.md says for the husk."), "It keeps its spear.");
  assert.equal(playerText("A baby takes its genes from its parents, by the parent rules of milestone-6.md."), "A baby takes its genes from its parents.");
  assert.equal(playerText("Its pools count the events of milestone-6.md: raids and trades."), "Its pools count these events: raids and trades.");
});

test("the counts of genes, the links, and the bred mob line go", () => {
  const text = 'It swims. The cod is a bred mob. Thus it has 10 genes, not 30. A boss has 10 genes, not 30. See "Glow squid".';
  assert.equal(playerText(text), "It swims.");
});

test("a region map goes, and the list stays a list", () => {
  assert.equal(playerText("The ocelot uses the cat genes, the cat families, and an ocelot region map."), "The ocelot uses the cat genes and the cat families.");
});

test("a sentence about a later milestone goes, and one about a done milestone loses its date", () => {
  assert.equal(playerText("It swims. The trader comes in milestone 6."), "It swims.");
  assert.equal(playerText("In milestone 6, a bred baby takes its genes from its parents.", { done: [6] }), "A bred baby takes its genes from its parents.");
  assert.equal(playerText("In milestone 6, a bred baby takes its genes from its parents.", { done: [] }), "");
});

test("after milestone 6, a bred baby no longer takes its genes from the pool", () => {
  const text = "A natural baby and a bred baby take their genes from the pool.";
  assert.equal(playerText(text, { done: [6] }), "");
  assert.equal(playerText(text, { done: [5] }), text);
});

test("the kin of a species come from its See lines", () => {
  assert.deepEqual(kinNames('The mooshroom uses the cow genes. See "Mooshroom". See "Donkeys and mules".'), ["Mooshroom", "Donkeys and mules"]);
});
