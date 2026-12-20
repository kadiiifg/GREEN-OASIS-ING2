# frontend — consignes du frontend

> Le code présent est encore le prototype en JavaScript. Ce qui suit décrit la
> cible React TypeScript (ADR-001, ADR-007).

Complète l'[`AGENTS.md`](../AGENTS.md) racine, qui s'applique aussi ici.

## Contexte

Application monopage de Green Oasis. Elle ne parle qu'à l'API de `backend`,
par `/api`. Elle n'appelle jamais directement un service externe comme
Open-Meteo : c'est le backend qui le fait (ADR-006).

| Élément | Choix |
|---|---|
| Bibliothèque | React 19 |
| Langage | TypeScript, mode strict |
| Build | Vite |
| Navigation | React Router |
| Données et cache | TanStack Query |
| Styles | Tailwind CSS |
| Tests | Vitest |

## Commandes

| Action | Commande |
|---|---|
| Installer | `npm ci` |
| Développement | `npm run dev` (Vite relaie `/api` vers `localhost:8080`) |
| Tests | `npm test` |
| Lint et types | `npm run lint` puis `npx tsc --noEmit` |
| Build | `npm run build` |

## Conventions

### Rangement

```
src/
  pages/        un écran par fichier : PageParcelles.tsx, PagePlanDeuxD.tsx
  components/   briques d'interface réutilisables : CarteParcelle.tsx
  hooks/        accès aux données via TanStack Query : useParcelles.ts
  api/          client typé, généré ou écrit depuis openapi.json
  rules/        logique métier côté client, fonctions pures testées
```

- Un composant n'appelle jamais `fetch` directement : il passe par un hook, qui
  passe par `api/`.
- Les types des requêtes et des réponses viennent du contrat `openapi.json` du
  backend, pas d'une copie écrite à la main.

### Règles de gestion

- Le frontend peut vérifier une règle pour guider l'utilisateur (par exemple
  refuser une surface nulle avant l'envoi), mais le backend reste seul juge :
  la même règle est toujours vérifiée côté serveur.
- Une règle vérifiée côté client vit dans `rules/`, cite son code RG en
  commentaire et a son test Vitest.

### Nommage

- Composants et types en français, selon le lexique : `ListeParcelles`,
  `FormulaireParcelle`, `Plant`, `Plante`.
- Hooks : `use` + terme du lexique : `useTachesArrosage`.

### Messages et erreurs

- Tous les textes affichés sont en français.
- Une erreur de l'API est montrée à l'utilisateur avec le message renvoyé par le
  backend, jamais ignorée.
- Météo indisponible : afficher l'avertissement renvoyé par le backend, sans
  bloquer l'écran.

### Sécurité

- Le JWT obtenu par `/api/login` est envoyé dans `Authorization: Bearer` par le
  client de `api/`.
- Aucune clé d'API ni aucun secret dans le code du frontend : tout ce qui est
  ici est public.

## Limites

- Pas de `any` en TypeScript sans commentaire qui le justifie.
- Pas de logique métier dans un composant de `pages/` ou `components/`.
- Pas de nouvelle bibliothèque d'interface sans ADR.
