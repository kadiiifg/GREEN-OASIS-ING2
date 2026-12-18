---
name: ecrire-migration
description: Ajoute une migration Flyway versionnée au backend de Green Oasis. À utiliser dès qu'on crée ou modifie une entité JPA, une table, une colonne, une contrainte ou un index.
---

# Écrire une migration Flyway

Le schéma n'est modifié que par Flyway (ADR-005). JPA ne fait que le valider.

1. **Lire le dernier numéro.** Liste `apps/api/src/main/resources/db/migration/`
   et repère le plus grand `V<n>__…sql`. Ta migration sera `V<n+1>`. Vérifie
   avec `git fetch` et `git log origin/main -- apps/api/src/main/resources/db/migration`
   qu'un coéquipier n'a pas déjà pris ce numéro.
2. **Nommer le fichier.** `V<n+1>__<sujet_en_snake_case>.sql`, sujet en
   français : `V3__creer_table_parcelle.sql`.
3. **Écrire le SQL, DDL seulement.** `CREATE`, `ALTER`, `DROP`, contraintes,
   index. Pas de `GRANT` (c'est le rôle de l'admin), pas de données de test.
   - Noms de tables et colonnes en `snake_case` français, selon le lexique :
     `parcelle`, `tache_arrosage`, `prix_de_vente`.
   - Une règle de gestion exprimable en contrainte la porte aussi en base, avec
     son code en commentaire :
     `-- RG4 — surface strictement positive` puis
     `CHECK (surface > 0)`. La règle reste vérifiée dans la couche `rules`.
4. **Ne jamais modifier une migration déjà fusionnée dans `main`.** Pour
   corriger, écrire une nouvelle migration.
5. **Aligner l'entité JPA** sur le nouveau schéma.
6. **Lancer les tests** : `cd apps/api && ./mvnw verify`. Flyway rejoue toutes
   les migrations sur la base de test ; `ddl-auto=validate` signale tout écart
   entre entité et schéma.
7. **ADR si le choix est structurant** (nouvelle table pivot, changement de
   type, suppression de données) : skill `rediger-adr`.
8. **Signaler** dans le compte rendu que la pipeline appliquera cette migration
   avec `migration_user` au prochain déploiement.
