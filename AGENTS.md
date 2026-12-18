# Green Oasis — consignes communes

Ces consignes valent pour tout le monorepo, pour les développeurs comme pour les
agents IA. Les consignes propres au backend et au frontend sont dans
[`apps/api/AGENTS.md`](apps/api/AGENTS.md) et [`apps/web/AGENTS.md`](apps/web/AGENTS.md).

## Contexte

Application de gestion de jardin potager. Projet SIRIUS 2, équipe de trois.

| Scope | Périmètre | Responsable |
|---|---|---|
| Scope 1 | Création de parcelles et plan 2D | Ilyas |
| Scope 2 | Suivi de maintenance, calendrier d'arrosage, météo | Yahya |
| Scope 3 | Rentabilité et statistiques | Amine |

Une modification qui touche le scope d'un autre est signalée dans la réponse ou
dans la pull request, jamais faite en silence : chacun travaille sur sa branche.

### Documents à lire avant d'écrire du code

| Fichier | Contenu |
|---|---|
| [`docs/lexique.md`](docs/lexique.md) | Le vocabulaire métier et les règles RG1 à RG8, rattachées à leur entité. **Fait foi pour le nommage.** |
| [`docs/diagrams/`](docs/diagrams/) | Entités, architecture, séquences, en Mermaid. |
| [`docs/adr.md`](docs/adr.md) | Les décisions d'architecture. On ne revient pas sur une décision sans nouvelle ADR. |
| [`docs/infrastructure.md`](docs/infrastructure.md) | VM, VLAN, déploiement. |

### Plante ou Plant : ne jamais confondre

- `Plante` : l'espèce du catalogue (tomate, courgette), avec son espacement, son
  rendement moyen et sa fréquence d'arrosage.
- `Plant` : un exemplaire planté, positionné sur le plan 2D par ses coordonnées.

### Règles de gestion

Chaque règle est vérifiée côté serveur, jamais uniquement côté client. Le code
qui l'implémente cite son code en commentaire (`// RG3 — …`), pour remonter du
code au modèle. Le détail et les cas limites sont dans le lexique.

- RG1 — un jardin contient au plus dix parcelles.
- RG2 — deux parcelles d'un même jardin ne portent pas le même nom.
- RG3 — la somme des surfaces des parcelles ne dépasse pas celle du jardin.
- RG4 — la surface d'une parcelle est strictement positive.
- RG5 — un capteur est associé à une parcelle et une seule.
- RG6 — une alerte « sol sec » n'est pas réémise tant que l'humidité n'est pas
  remontée au-dessus du seuil.
- RG7 — une tâche d'arrosage est annulée si les précipitations prévues pour sa
  date dépassent le seuil de pluie.
- RG8 — le prix de vente est strictement positif.

## Structure du dépôt

```
AGENTS.md            ces consignes
CLAUDE.md            importe AGENTS.md pour Claude Code
.claude/settings.json  déclare la marketplace interne et active le plugin
plugins/             marketplace interne
  sirius-dev/        sous-agents et skills du projet
apps/api/            backend Spring Boot (cible)
apps/web/            frontend React TypeScript (cible)
backend/, frontend/  prototype Node/React JS, en cours de remplacement (ADR-001)
deploy/              scripts et configuration de déploiement
docs/                lexique, ADR, infrastructure, diagrammes
Jenkinsfile          la pipeline CI/CD
```

Le prototype `backend/` et `frontend/` ne reçoit plus de fonctionnalités : tout
nouveau code va dans `apps/`.

## Commandes

| Action | Commande |
|---|---|
| Tests et build du backend | `cd apps/api && ./mvnw verify` (sous Windows : `mvnw.cmd verify`) |
| Lancer le backend | `cd apps/api && ./mvnw spring-boot:run` |
| Tests du frontend | `cd apps/web && npm test` |
| Lint du frontend | `cd apps/web && npm run lint` |
| Lancer le frontend | `cd apps/web && npm run dev` |
| Base locale | PostgreSQL 17 dans Docker, voir `apps/api/AGENTS.md` |

Une tâche n'est pas terminée tant que les tests et le lint de la partie touchée
ne sont pas au vert.

## Conventions

### Nommage

Le vocabulaire est figé dans le lexique. Classes, variables, tables, routes :
en français, sans abréviation, avec le terme exact du lexique. Les suffixes
techniques imposés par le cadriciel restent en anglais (`ParcelleController`,
`ParcelleRepository`, `ParcelleDto`). Un nouveau terme métier s'ajoute d'abord
au lexique.

### Code

- Aucune valeur en dur : seuils (30 % d'humidité, seuil de pluie), URL
  d'Open-Meteo, durées de culture vont dans la configuration.
- Les erreurs sont remontées explicitement, jamais avalées. Un appel à
  Open-Meteo qui échoue produit une dégradation visible, pas un plantage : la
  tâche d'arrosage est maintenue et l'utilisateur est averti.
- Toute fonction qui porte une règle de gestion a son test, avec au moins le cas
  nominal et le cas limite.
- Les messages affichés à l'utilisateur sont en français.

### Git

- Une branche par user story : `feature/<id-us>-<sujet>`, par exemple
  `feature/S1-04-creer-parcelle`. On ne pousse jamais directement sur `main`.
- Des commits petits et atomiques, au format `type(scope): résumé` en français,
  avec `type` parmi `feat`, `fix`, `test`, `refactor`, `docs`, `ci`, `chore`, et
  `scope` parmi `api`, `web`, `ci`, `docs`, `plugin`. Exemple :
  `feat(api): refuser une parcelle de surface nulle (RG4)`.
- La pull request décrit l'US, les règles couvertes et les tests ajoutés. Elle
  n'est fusionnée qu'avec une relecture et une CI au vert.

### Intégration continue

Le dépôt est sur GitHub, la CI/CD tourne sur Jenkins (`Jenkinsfile`). Toute
modification du `Jenkinsfile` est expliquée étape par étape dans la pull
request : la pipeline est un livrable noté.

## Limites

- Aucun secret dans le dépôt ni dans un prompt : clés RSA, mots de passe, jetons
  et chaînes de connexion passent par l'environnement ou les credentials Jenkins.
- Pas de nouvelle bibliothèque ni de nouveau motif d'architecture sans le dire et
  sans ADR.
- Pas de code « au cas où », ni de modification sans rapport avec la tâche.
- Le schéma de la base n'est modifié que par une migration Flyway.
- Si un seuil ou une valeur de configuration manque, on la demande, on ne
  l'invente pas.
- En cas de doute sur un point qui change la structure du code : demander avant
  d'écrire.
