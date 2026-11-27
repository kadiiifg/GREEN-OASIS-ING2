# Green Oasis — SIRIUS 2

Monorepo de l'application Green Oasis : API Spring Boot, front React, pipeline Jenkins.

| Dossier | Contenu |
|---|---|
| `backend/` | API Java 25 / Spring Boot 4 / Maven / JPA / Flyway / PostgreSQL |
| `frontend/` | React 19 / TypeScript / Vite / React Router / TanStack Query / Tailwind / Vitest |
| `deploy/` | Configurations Nginx (staging, prod) et service systemd du backend |
| `docs/` | Guide de déploiement pas à pas |
| `Jenkinsfile` | Pipeline CI/CD (staging automatique, production manuelle sur tag) |

## Architecture du code

**Backend** (`backend/src/main/java/fr/greenoasis/`)

| Couche | Rôle |
|---|---|
| `controller/` | Reçoit et valide les requêtes, ne manipule que des DTO (`controller/dto/`) |
| `service/` | Orchestre : transactions, règles, repository |
| `rules/` | Logique métier en fonctions pures, testées (`MessageRulesTest`) |
| `repository/` | Accès aux données avec JPA |
| `domain/` | Entités JPA |
| `resources/db/migration/` | Schéma géré uniquement par Flyway |

**Frontend** (`frontend/src/`) : `pages/`, `components/`, `hooks/` (React Query), `api/` (appels typés vers `/api`), `rules/` (fonctions pures testées).

## API

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/health` | État de l'API et de la base, environnement |
| GET | `/api/messages` | 20 derniers messages |
| POST | `/api/messages` | Crée un message `{ "content": "..." }` |

## Lancer en local

```bash
# Backend (PostgreSQL local avec une base db_staging)
cd backend
DB_PASSWORD=motdepasse mvn spring-boot:run

# Frontend (dans un autre terminal) : http://localhost:5173
cd frontend
npm install
npm run dev
```

## Déploiement

Voir [`docs/GUIDE-DEPLOIEMENT.md`](docs/GUIDE-DEPLOIEMENT.md).
