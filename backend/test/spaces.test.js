import test from "node:test";
import assert from "node:assert/strict";
import { listSpaces, findSpace, totals } from "../src/spaces.js";

test("listSpaces renvoie tous les espaces", () => {
  assert.equal(listSpaces().length, 3);
});

test("findSpace trouve par identifiant", () => {
  assert.equal(findSpace(2).name, "Parc des Coteaux");
});

test("findSpace renvoie undefined si absent", () => {
  assert.equal(findSpace(99), undefined);
});

test("totals agrège surface et arbres", () => {
  const t = totals();
  assert.equal(t.count, 3);
  assert.equal(t.area, 43500);
  assert.equal(t.trees, 731);
});
