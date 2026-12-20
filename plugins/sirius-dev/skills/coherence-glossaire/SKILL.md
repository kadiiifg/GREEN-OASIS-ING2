---
name: coherence-glossaire
description: Contrôle que les noms employés dans le code respectent le lexique métier de Green Oasis. À utiliser avant un commit, avant un rendu, pendant une relecture, ou quand l'utilisateur demande de vérifier le nommage ou la cohérence avec le modèle.
---

# Cohérence avec le lexique

## Modifications non validées

!`git diff HEAD --stat`

## Instructions

Contrôle le nommage dans le code concerné par les modifications ci-dessus. Si
le diff est vide, contrôle l'ensemble du code de `backend/` et `frontend/`.

**La référence est `docs/lexique.md`.** Lis-le avant de commencer : tout terme
métier du code doit y figurer, avec la même orthographe.

**Ce que tu cherches, par ordre de gravité :**

1. La confusion entre `Plante` (l'espèce du catalogue) et `Plant` (l'exemplaire
   planté). C'est l'erreur la plus fréquente et la plus coûteuse : elle casse la
   correspondance avec le diagramme des entités.
2. Un synonyme introduit en route pour un terme du lexique (« zone » pour
   « parcelle », « plantation » pour « plant », « arrosage » seul pour
   « tâche d'arrosage »).
3. Un concept métier absent du lexique : il faut l'y ajouter ou utiliser le
   terme existant.
4. Un concept nommé en anglais alors que le projet est en français, ou un
   mélange des deux dans un même fichier.
5. Une abréviation non documentée.
6. Un nom qui ne dit rien (`data`, `tmp`, `res`, `obj`, `x`) sur du code qui
   manipule un concept métier.

**Ce que tu ne signales pas :** les suffixes et noms imposés par un cadriciel ou
une bibliothèque (`Controller`, `Repository`, `Dto`, `useQuery`), et les
variables de boucle courtes dans un corps de trois lignes.

Rends la liste des écarts, fichier et ligne, chacun avec le nom à employer à la
place. Ne modifie rien sans accord : propose, puis applique si l'utilisateur
valide.
