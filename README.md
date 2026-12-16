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
