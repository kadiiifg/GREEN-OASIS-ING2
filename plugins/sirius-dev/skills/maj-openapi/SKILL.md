---
name: maj-openapi
description: Régénère et commite le contrat openapi.json du backend de Green Oasis, puis le client typé du frontend. À utiliser après tout ajout, suppression ou modification d'une route, d'un DTO, d'un code de réponse ou d'une règle de sécurité sur une route.
---

# Mettre à jour le contrat OpenAPI

Le contrat est généré depuis le code par springdoc, puis versionné dans
`backend/openapi.json`. Le frontend en tire ses types : un contrat périmé casse
le front sans que les tests du back le voient.

1. **Vérifier les annotations** des controllers et DTO touchés : résumé de
   l'opération en français, codes de réponse (201, 404, 422…), schéma d'erreur,
   exigence du JWT (`bearer`) sur toute route hors `/api/login` et
   `/api/health`.
2. **Régénérer** : `cd backend && ./mvnw verify`. Le build écrit
   `backend/openapi.json`. S'il n'est pas modifié alors que des routes ont
   changé, la génération n'est pas branchée : signale-le au lieu de modifier le
   fichier à la main.
3. **Relire le diff** de `openapi.json` : seules les routes et schémas de la
   story doivent changer. Un changement inattendu est le signe d'une
   modification involontaire.
4. **Changement cassant** (route supprimée ou renommée, champ obligatoire
   ajouté, type modifié) : le dire explicitement dans le compte rendu, car le
   frontend devra suivre.
5. **Régénérer le client du frontend** : si `frontend/package.json` a un script
   `generate:api`, lance-le ; sinon signale que les types de `frontend/src/api/`
   sont à mettre à jour.
6. **Vérifier le frontend** : `cd frontend && npx tsc --noEmit && npm test`.
7. **Commiter `openapi.json`** avec le code qui l'a fait changer, dans le même
   commit.
