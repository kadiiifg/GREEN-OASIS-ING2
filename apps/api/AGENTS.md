# apps/api — consignes du backend

Complète l'[`AGENTS.md`](../../AGENTS.md) racine, qui s'applique aussi ici.

## Contexte

API REST de Green Oasis. Elle n'expose que du JSON : tout l'affichage est fait
par `apps/web`.

| Élément | Choix |
|---|---|
| Langage | Java 25 |
| Cadriciel | Spring Boot 4, Spring Web, Spring Security (JWT) |
| Build | Maven, via le wrapper `mvnw` |
| Données | Spring Data JPA, PostgreSQL 17 |
| Schéma | Flyway, et uniquement Flyway |
| Tests | JUnit 5 |
| Contrat | OpenAPI généré par springdoc, `openapi.json` versionné |

### Ce qui est en place

Le socle Spring Boot, le contrat OpenAPI et les routes reprises du prototype Node
(`/api/health`, `/api/spaces`), sur des données en mémoire. Pas encore en place :
JPA, Flyway, PostgreSQL et Spring Security, décrits plus bas comme la cible. Ils
arrivent avec la première entité métier. Le package `espacevert` est provisoire :
il disparaît avec le prototype du frontend.

## Commandes

| Action | Commande |
|---|---|
| Build, tests, génération d'`openapi.json` | `./mvnw verify` |
| Tests seuls | `./mvnw test` |
| Un test | `./mvnw test -Dtest=ParcelleRulesTest` |
| Lancer | `./mvnw spring-boot:run` |
| Base locale | `docker run --name go-db-local -e POSTGRES_PASSWORD=local -p 5432:5432 -d postgres:17` |

Sous Windows, remplacer `./mvnw` par `mvnw.cmd`.

## Conventions

### Rangement : par fonctionnalité, puis par couche (ADR-002)

```
src/main/java/…/greenoasis/
  parcelle/
    controller/  ParcelleController     reçoit, valide l'entrée, renvoie des DTO
    service/     ParcelleService        transaction, orchestration
    rules/       ParcelleRules          règles de gestion, fonctions pures
    repository/  ParcelleRepository     Spring Data JPA
    model/       Parcelle, ParcelleDto, CreationParcelleDemande
  jardin/ plante/ capteur/ arrosage/ meteo/ rentabilite/ securite/
src/main/resources/
  application.yml                      configuration, seuils compris
  db/migration/V<n>__<sujet>.sql       migrations Flyway
src/test/java/…                        même arborescence que main
```

### Les couches

- **controller** : ne manipule que des DTO, jamais une entité JPA. Valide la
  forme de l'entrée (`@Valid`). N'applique aucune règle de gestion.
- **service** : ouvre la transaction, charge les données, appelle les règles,
  enregistre. Un service peut en appeler un autre.
- **rules** : les règles RG1 à RG8, en fonctions pures sans dépendance à Spring
  ni à la base. Chaque méthode cite son code RG en commentaire. C'est là que se
  concentrent les tests.
- **repository** : accès aux données uniquement.
- On ne saute jamais de couche et on ne remonte jamais.

### Erreurs

- Une règle violée lève une exception métier qui porte le code RG et un message
  en français. Un gestionnaire global (`@RestControllerAdvice`) la traduit en
  réponse HTTP (422 pour une règle métier, 404 pour une ressource absente).
- Aucune exception n'est avalée. Un échec d'Open-Meteo est journalisé puis
  traité en mode dégradé (ADR-006).

### Configuration

- Les seuils et l'URL d'Open-Meteo sont dans `application.yml`, sous le préfixe
  `greenoasis.`, lus par une classe `@ConfigurationProperties`.
- Les secrets (clés RSA, mot de passe de base) viennent de variables
  d'environnement, jamais du fichier.

### Base de données (ADR-005)

- `spring.jpa.hibernate.ddl-auto=validate` : JPA ne crée jamais le schéma.
- Toute modification du schéma passe par un nouveau script
  `V<n>__<sujet>.sql`. On ne modifie jamais un script déjà fusionné.
- Tables et colonnes en `snake_case` français : `parcelle`, `tache_arrosage`,
  `prix_de_vente`.
- L'application se connecte avec `app_user` (DQL et DML). Les migrations
  tournent avec `migration_user` (DDL), lancées par la pipeline.

### Sécurité (ADR-004)

- `POST /api/login` renvoie un JWT signé avec la clé privée RSA. Toutes les
  autres routes `/api/**` exigent un JWT valide, sauf `/api/health`.
- Le `JwtDecoder` n'a que la clé publique.
- Les mots de passe sont stockés hachés (BCrypt), jamais en clair.
- Les requêtes passent par JPA ou des requêtes paramétrées, jamais par
  concaténation de chaînes.

### Contrat d'API

- Les routes suivent le lexique, au pluriel : `/api/jardins/{id}/parcelles`.
- Chaque controller et chaque DTO est annoté pour springdoc, avec ses codes de
  réponse.
- `openapi.json` est régénéré et commité à chaque changement de route ou de DTO
  (skill `maj-openapi`).

### Tests

- Toute méthode de `rules` a au moins un test du cas nominal et un test du cas
  limite, nommés en français :
  `refuseUneParcelleDeSurfaceNulle_RG4()`.
- Les services sont testés avec un client Open-Meteo bouchonné, y compris en
  cas d'échec.

## Limites

- Pas d'entité JPA dans une réponse HTTP.
- Pas de logique métier dans un controller ou un repository.
- Pas de `@Transactional` dans un controller.
- Pas de `ddl-auto=update` ni `create`, même en local.
