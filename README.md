# Green Oasis — SIRIUS 2

Application de suivi des espaces verts urbains : recensement des parcs et squares d'un territoire, avec leur surface et leur couvert arboré.

> **Scope.** Cette release livre un prototype fullstack minimal, la chaîne d'intégration et de déploiement vers l'environnement de staging, et la documentation de l'infrastructure. Le périmètre fonctionnel sera détaillé dans les prochaines releases.

## Stack

| Couche | Technologie |
|---|---|
| Frontend | React 18, build Vite |
| Backend | Node.js 20, Express |
| Tests | `node:test` (runner natif) |
| CI/CD | Jenkins, pipeline déclarative (`Jenkinsfile`) |
| Hébergement | VMware vSphere — voir [`docs/infrastructure.md`](docs/infrastructure.md) |

Le prototype sert des données en mémoire. La base sur `go-db` sera branchée dans une release ultérieure.

> **Stack cible.** Ce prototype est remplacé progressivement par `apps/api` (Spring Boot 4, Java 25, PostgreSQL 17, Flyway) et `apps/web` (React 19, TypeScript, Vite). Voir l'ADR-001 dans [`docs/adr.md`](docs/adr.md).

## Structure du dépôt

```
.
├── Jenkinsfile              pipeline build + deploy staging
├── backend/                 API Express
│   ├── src/server.js        routes et service des fichiers statiques
│   ├── src/spaces.js        données et agrégats
│   └── test/                tests unitaires
├── frontend/                application React
│   └── src/App.jsx          vue unique : liste des espaces verts
├── deploy/
│   ├── remote-deploy.sh     script exécuté sur la VM de staging
│   ├── green-oasis.service  unité systemd du backend
│   └── nginx-staging.conf   reverse proxy sur go-stag-proxy
└── docs/
    ├── infrastructure.md    hyperviseur, VM, VLAN, diagramme réseau
    └── adressage.md         plan d'adressage et configuration netplan
```

## Lancer en local

Deux terminaux :

```bash
cd backend && npm ci && npm start     # http://localhost:3000
cd frontend && npm ci && npm run dev  # http://localhost:5173
```

Vite redirige `/api` vers le backend en développement. En production, le backend sert directement le build du frontend.

Tests :

```bash
cd backend && npm test
```

## Chaîne de déploiement

La pipeline enchaîne : *checkout*, installation et tests du backend, build du frontend, packaging d'une archive versionnée, déploiement sur `go-stag-back` par SSH, puis *smoke test* sur l'API déployée.

Le déploiement passe par le réseau d'administration `pg-GO-ING2` (172.31.252.152). Le *smoke test* interroge `127.0.0.1:3000` **depuis la VM de staging** et non depuis Jenkins : Jenkins n'a volontairement aucune route vers le VLAN 10, qui est réservé au lien entre le proxy et le back.

Chaque release est déposée dans `/opt/green-oasis/releases/<build>`, le lien `current` est basculé puis le service systemd redémarré. Les cinq dernières releases sont conservées, ce qui permet un retour arrière en rebasculant le lien.

### Prérequis côté Jenkins

- Identifiant SSH enregistré sous l'ID `go-stag-back-ssh` (clé privée de l'utilisateur `deploy`).
- Node.js 20 disponible sur l'agent.
- Plugins `ssh-agent` et `workspace-cleanup`.

### Prérequis côté go-stag-back

- Utilisateur `deploy` avec la clé publique correspondante dans `~/.ssh/authorized_keys`.
- Droit sudo sans mot de passe sur le script de déploiement :
  ```
  deploy ALL=(root) NOPASSWD: /usr/bin/bash /tmp/remote-deploy.sh *
  ```
- Node.js 20 installé.

### Prérequis côté go-stag-proxy

- nginx avec `deploy/nginx-staging.conf`, qui relaie vers `10.10.10.2:3000` par le VLAN 10.

## Documentation

- [`docs/infrastructure.md`](docs/infrastructure.md) — hyperviseur, machines virtuelles, segmentation VLAN, diagramme réseau
- [`docs/adressage.md`](docs/adressage.md) — plan d'adressage et configurations netplan
- [`docs/lexique.md`](docs/lexique.md) — vocabulaire métier et règles de gestion RG1 à RG8
- [`docs/adr.md`](docs/adr.md) — décisions d'architecture
- [`docs/diagrams/`](docs/diagrams/) — entités, architecture, séquences (Mermaid)

## Développement avec des agents IA

Les consignes communes aux développeurs et aux agents sont dans
[`AGENTS.md`](AGENTS.md), complétées par [`apps/api/AGENTS.md`](apps/api/AGENTS.md)
et [`apps/web/AGENTS.md`](apps/web/AGENTS.md). Pour Claude Code, chaque
`CLAUDE.md` importe l'`AGENTS.md` voisin.

L'outillage est le plugin `sirius-dev`, dans la marketplace interne
[`plugins/`](plugins/), déclarée dans [`.claude/settings.json`](.claude/settings.json) :

| Type | Nom | Rôle |
|---|---|---|
| Sous-agent | `planificateur` | Lit la story et `docs/`, rend le scope et les vérifications. Lecture seule. |
| Sous-agent | `developpeur` | Écrit le code et les tests du plan, sur la feature branch. |
| Sous-agent | `relecteur` | Relit le diff : règles métier testées, lexique, sécurité. Lecture seule. |
| Sous-agent | `pipeline-jenkins` | Tient le `Jenkinsfile` à jour. |
| Skill | `nouvelle-fonctionnalite` | Enchaîne planificateur → developpeur ⇄ relecteur, jusqu'à une relecture propre. |
| Skill | `ecrire-migration` | Écrit une migration Flyway versionnée. |
| Skill | `rediger-adr` | Consigne une décision dans `docs/adr.md`. |
| Skill | `maj-openapi` | Régénère `openapi.json` et le client du frontend. |
| Skill | `coherence-glossaire` | Contrôle le nommage par rapport au lexique. |

### Installation, une fois par clone

1. Ouvrir Claude Code à la racine du dépôt et accepter la confiance du dossier :
   sans elle, la marketplace déclarée dans `.claude/settings.json` est ignorée.
2. Installer le plugin :
   ```bash
   claude plugin install sirius-dev@sirius --scope project
   ```
3. Vérifier : `claude plugin list` doit montrer `sirius-dev@sirius` activé.

Si la marketplace `sirius` est introuvable à l'étape 2, la déclarer pour son
seul poste, sans toucher au fichier commité, puis reprendre l'étape 2 :

```bash
claude plugin marketplace add ./plugins --scope local
```

Ne pas utiliser `--scope project` pour cette commande : elle réécrit
`.claude/settings.json` avec un chemin absolu propre à sa machine.

Pour vérifier le plugin après une modification : `claude plugin validate ./plugins`.
