---
name: coherence-glossaire
description: Contrôle que les noms employés dans le code respectent le glossaire
  métier de Green Oasis. À utiliser avant un commit, avant un rendu, ou quand
  l'utilisateur demande de vérifier le nommage ou la cohérence avec le modèle.
---

## Modifications non validées

!`git diff HEAD --stat`

## Instructions

Contrôle le nommage dans le code concerné par les modifications ci-dessus. Si
le diff est vide, contrôle l'ensemble du code source applicatif.

**Termes du glossaire.** Jardin, Parcelle, Plante, Plant, Espacement, PlanDeuxD,
Legende, Capteur, Mesure, Alerte, Seuil, TacheArrosage, NoteManuelle,
FactureEau, FraisDivers, CoutDeProduction, BeneficeNet, Surplus, Jardinier,
RendementMoyen, RendementEstime, PrixDeVente, TypeDeSol, Precipitation,
Humidite.

**Ce que tu cherches, par ordre de gravité :**

1. La confusion entre `Plante` (l'espèce du catalogue) et `Plant` (l'exemplaire
   planté). C'est l'erreur la plus fréquente et la plus coûteuse : elle casse la
   correspondance avec le diagramme de classes métier.
2. Un synonyme introduit en route pour un terme qui existe déjà au glossaire.
3. Un concept nommé en anglais alors que le projet est en français, ou un
   mélange des deux dans le même fichier.
4. Une abréviation non documentée.
5. Un nom de variable qui ne dit rien (`data`, `tmp`, `res`, `obj`, `x`) sur du
   code qui manipule un concept métier.

**Ce que tu ne signales pas :** les noms imposés par un cadriciel ou une
bibliothèque, et les variables de boucle courtes dans un corps de trois lignes.

Rends la liste des écarts, fichier et ligne, chacun avec le nom à employer à la
place. Ne modifie rien sans accord : propose, puis applique si l'utilisateur
valide.
