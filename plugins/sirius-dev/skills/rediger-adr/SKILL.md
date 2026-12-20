---
name: rediger-adr
description: Consigne une décision d'architecture dans docs/adr.md. À utiliser quand l'équipe choisit une bibliothèque, un motif d'architecture, une organisation du code, une règle d'infrastructure ou de sécurité, ou revient sur une décision existante.
---

# Rédiger une ADR

## ADR existantes

!`grep -n "^## ADR-" docs/adr.md`

## Étapes

1. **Vérifier qu'une ADR est justifiée.** Une décision structurante, qu'on
   voudra comprendre dans six mois. Pas un détail d'implémentation.
2. **Chercher une ADR existante** sur le même sujet dans la liste ci-dessus. Si
   la nouvelle décision la contredit, l'ancienne ne s'efface pas : son statut
   passe à « Remplacée par ADR-<n> ».
3. **Prendre le numéro suivant** de la liste.
4. **Rédiger** à la fin de `docs/adr.md`, avec le modèle du fichier :
   - **Date** : celle du jour, `AAAA-MM-JJ`.
   - **Statut** : « Proposée » tant que l'équipe n'a pas validé, « Acceptée »
     ensuite.
   - **Contexte** : le problème et les contraintes, faits vérifiables.
   - **Décision** : ce qu'on fait, à l'indicatif.
   - **Alternatives écartées** : au moins une, avec la raison.
   - **Conséquences** : ce que ça change, y compris les inconvénients.
5. **Rester court** : une ADR tient en un écran.
6. **Ne rien inventer** : si une alternative ou une raison n'est pas connue,
   demande-la à l'utilisateur plutôt que de la supposer.
7. Si la décision change une consigne, mettre à jour l'`AGENTS.md` concerné
   dans la même pull request.
