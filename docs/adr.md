# Décisions d'architecture (ADR) — Green Oasis

Chaque décision structurante est consignée ici : contexte, choix, alternatives,
conséquences. Une décision n'est jamais effacée. Si elle est remise en cause, on
ajoute une nouvelle ADR qui la remplace et on passe l'ancienne au statut
« Remplacée par ADR-n ».

Modèle à recopier pour une nouvelle décision (le skill `rediger-adr` le fait) :

```markdown
## ADR-<n> — <titre court>

- **Date :** AAAA-MM-JJ
- **Statut :** Proposée | Acceptée | Remplacée par ADR-<m>

**Contexte.** Le problème, les contraintes.
**Décision.** Ce qu'on fait.
**Alternatives écartées.** Ce qu'on aurait pu faire, et pourquoi non.
**Conséquences.** Ce que ça change, en bien et en mal.
```

---

## ADR-001 — Stack cible : Spring Boot et React TypeScript, en monorepo

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** Le socle livré à la première étape est un prototype Node.js/Express
(`backend/`) et React 18 en JavaScript (`frontend/`), sur des données en mémoire.
Le cadre SIRIUS 2 impose un backend Java 25, Spring Boot 4, Maven, JPA, Flyway,
PostgreSQL 17, JUnit, et un frontend React 19, TypeScript, Vite, React Router,
TanStack Query, Tailwind CSS, Vitest, dans un monorepo `apps/api` et `apps/web`.

**Décision.** La stack imposée est la cible. Le nouveau code s'écrit dans
`apps/api` et `apps/web`. Le prototype de `backend/` et `frontend/` reste en
place, et déployé, jusqu'à ce que `apps/` le remplace. Il est ensuite supprimé
par une pull request dédiée qui adapte aussi le `Jenkinsfile`.

**Alternatives écartées.** Garder Node/Express : écart direct avec les attendus
notés. Tout réécrire d'un coup : la chaîne de déploiement, qui fonctionne,
resterait cassée pendant la migration.

**Conséquences.** Pendant la transition, deux arborescences cohabitent. Les
consignes des agents (`apps/api/AGENTS.md`, `apps/web/AGENTS.md`) décrivent la
cible, et aucun agent n'ajoute de fonctionnalité au prototype.

**Avancement.** 2026-12-20 : `backend/` est remplacé par `apps/api`, à routes et
format JSON identiques, et supprimé. `frontend/` reste à remplacer.

## ADR-002 — Backend rangé par fonctionnalité, puis par couche

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** Les règles de gestion RG1 à RG8 doivent vivre à un seul endroit,
et trois personnes travaillent en parallèle sur trois scopes.

**Décision.** Un package par fonctionnalité du domaine (`jardin`, `parcelle`,
`plante`, `capteur`, `arrosage`, `meteo`, `rentabilite`, `securite`), puis,
dans chacun, `controller`, `service`, `rules`, `repository`, `model`. La logique
métier est dans `rules`, en fonctions pures testées sans Spring. Une requête
traverse controller → service → repository, sans sauter de couche ni remonter.

**Alternatives écartées.** Ranger d'abord par couche (`controllers/`,
`services/`…) : chaque fonctionnalité serait dispersée, et les branches des trois
scopes se toucheraient sans cesse.

**Conséquences.** Une fonctionnalité correspond à peu près à un scope, donc les
conflits de fusion sont rares. Un service peut en appeler un autre, par exemple
`ArrosageService` → `MeteoService`.

## ADR-003 — Outillage des agents IA : un plugin versionné dans le dépôt

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** L'équipe utilise Claude Code. Le cadre demande que chaque
développeur et chaque agent suive les mêmes règles, et que l'outillage
(sous-agents et skills) soit commité.

**Décision.** Les consignes vivent dans trois `AGENTS.md` (racine, `apps/api`,
`apps/web`). Claude Code lit `CLAUDE.md` : chaque `CLAUDE.md` se contente
d'importer l'`AGENTS.md` voisin, pour que les consignes restent lisibles par
d'autres agents. L'outillage est un plugin, `sirius-dev`, dans une marketplace
interne au dépôt (`plugins/`), déclarée dans `.claude/settings.json`. Il contient
trois sous-agents (planificateur, developpeur, relecteur), un sous-agent
pipeline-jenkins, et les skills du projet.

**Alternatives écartées.** Des agents directement dans `.claude/agents/` :
c'était le cas au départ, mais le cadre demande un plugin livrable d'un bloc. Un
seul `CLAUDE.md` sans `AGENTS.md` : les consignes seraient liées à un seul outil.

**Conséquences.** Le plugin évolue par pull request, comme le code. La boucle
planificateur → developpeur ⇄ relecteur est pilotée par l'agent principal, selon
le skill `nouvelle-fonctionnalite` : c'est lui qui transmet le plan au
developpeur et les remarques du relecteur, avec un nombre de tours borné. Les
sous-agents n'ont pas l'outil `Agent` : ils ne se délèguent pas de travail entre
eux, ce qui garde la boucle visible et contrôlable. Chaque développeur doit
installer le plugin une fois par clone
(`claude plugin install sirius-dev@sirius --scope project`) et accepter la
confiance du dossier ; le `CLAUDE.md` racine n'est qu'un import de `AGENTS.md`.

## ADR-004 — Authentification par JWT signé RSA

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** L'API est consommée par le frontend React. Le cadre impose Spring
Security avec JWT.

**Décision.** `POST /api/login` vérifie le mot de passe haché et renvoie un JWT
signé avec la clé privée RSA du backend. Chaque appel est vérifié par le
`JwtDecoder` de Spring Security, qui n'a besoin que de la clé publique. Les clés
viennent de l'environnement, jamais du dépôt.

**Alternatives écartées.** Sessions serveur : l'API resterait liée à un état
côté serveur. Secret HMAC partagé : quiconque peut vérifier un jeton peut aussi
en signer.

**Conséquences.** Le frontend garde le jeton et l'envoie dans
`Authorization: Bearer`. Les clés sont des credentials Jenkins, injectés au
déploiement.

## ADR-005 — Comptes de base séparés et migrations Flyway par la CI/CD

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** `go-db` est mutualisé entre staging et production, avec une base
et un utilisateur par environnement.

**Décision.** Moindre privilège : `app_user` ne fait que du DQL/DML, et
`migration_user` du DDL. Le schéma n'est modifié que par des scripts Flyway
`V<n>__<sujet>.sql`, appliqués par la pipeline avant le déploiement. JPA ne génère
jamais le schéma (`ddl-auto` à `validate`).

**Conséquences.** Une modification du modèle passe toujours par un script
versionné. L'application en fonctionnement ne peut ni créer ni supprimer de table.

## ADR-006 — Open-Meteo appelé par le backend, en mode dégradé

- **Date :** 2026-12-18
- **Statut :** Acceptée

**Contexte.** RG7 dépend des précipitations prévues. Une API externe peut être
indisponible.

**Décision.** Le frontend n'appelle jamais Open-Meteo directement : le backend
sert de proxy (`meteo/`, via `RestClient`), et l'URL est en configuration. Si
l'appel échoue, la tâche d'arrosage est maintenue et le jardinier est averti par
un message en français. L'erreur est journalisée, jamais avalée.

**Conséquences.** Une seule intégration à tester et à simuler (bouchon) dans les
tests. Si une clé d'API devient nécessaire, elle reste côté serveur.

## ADR-007 — `backend/` et `frontend/` à la racine

- **Date :** 2026-12-20
- **Statut :** Acceptée

**Contexte.** Le projet est évalué : le backend et le frontend doivent se
repérer dès la racine du dépôt.

**Décision.** `apps/api` devient `backend/`, `apps/web` devient `frontend/`, et
`apps/` disparaît. Cette décision remplace l'arborescence prévue par l'ADR-001,
dont la stack reste inchangée.

**Alternatives écartées.** Garder `apps/` : les deux parties sont moins visibles.
Renommer `apps/` en `backend/` : le frontend se retrouverait dans le backend.

**Conséquences.** Le frontend TypeScript remplacera le prototype JavaScript dans
`frontend/` même, sans cohabitation entre les deux.
