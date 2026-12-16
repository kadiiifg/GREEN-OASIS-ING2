// Jeu de données du prototype, en mémoire.
// Sera remplacé par la base sur go-db quand elle sera opérationnelle.

const spaces = [
  { id: 1, name: "Square Dufour", city: "Créteil", area: 4200, trees: 68 },
  { id: 2, name: "Parc des Coteaux", city: "Créteil", area: 31500, trees: 540 },
  { id: 3, name: "Jardin de la Lévrière", city: "Maisons-Alfort", area: 7800, trees: 123 }
];

export function listSpaces() {
  return spaces;
}

export function findSpace(id) {
  return spaces.find((s) => s.id === Number(id));
}

export function totals() {
  return spaces.reduce(
    (acc, s) => ({ count: acc.count + 1, area: acc.area + s.area, trees: acc.trees + s.trees }),
    { count: 0, area: 0, trees: 0 }
  );
}
