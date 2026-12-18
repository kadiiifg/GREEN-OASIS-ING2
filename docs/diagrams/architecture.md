# Architecture applicative

## Une requête traverse trois couches

```mermaid
flowchart TB
    WEB["apps/web<br/>React 19 · TypeScript"]

    subgraph API["apps/api — Spring Boot 4"]
        direction TB
        C["controller<br/>reçoit, valide, renvoie des DTO"]
        S["service<br/>transaction, orchestration"]
        R["rules<br/>règles de gestion RG1–RG8<br/>fonctions pures, testées"]
        REPO["repository<br/>Spring Data JPA"]
        HTTP["client HTTP<br/>RestClient"]
        C --> S
        S --> R
        S --> REPO
        S --> HTTP
    end

    DB[("PostgreSQL 17<br/>go-db<br/>schéma géré par Flyway")]
    OM["Open-Meteo<br/>API externe"]

    WEB -- "HTTP · JSON · JWT<br/>/api/*" --> C
    REPO --> DB
    HTTP --> OM
```

On ne saute jamais de couche et on ne remonte jamais : un controller n'appelle
pas un repository, un repository n'appelle pas un service.

## Rangement du code backend

```
apps/api/src/main/java/…/greenoasis/
  jardin/        controller/ service/ rules/ repository/ model/
  parcelle/      …                                   Scope 1
  plante/        …                                   Scope 1
  capteur/       …                                   Scope 2
  arrosage/      …                                   Scope 2
  meteo/         client Open-Meteo                    Scope 2
  rentabilite/   …                                   Scope 3
  securite/      login, JWT, configuration Spring Security
apps/api/src/main/resources/db/migration/   V<n>__<sujet>.sql
```

## Rangement du code frontend

```
apps/web/src/
  pages/        les écrans
  components/   les briques d'interface
  hooks/        données et cache (TanStack Query)
  api/          appels typés vers /api, générés depuis openapi.json
  rules/        logique métier côté client, fonctions pures testées
```

## Déploiement

L'infrastructure (VM, VLAN, reverse proxy) est décrite dans
[`../infrastructure.md`](../infrastructure.md). En résumé : le reverse proxy sert
le front et relaie `/api/*` vers le back ; seul le proxy est exposé ; Jenkins
déploie par le réseau d'administration `pg-GO-ING2`.
