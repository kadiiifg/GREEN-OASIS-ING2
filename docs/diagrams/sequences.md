# Diagrammes de séquence

Trait plein : appel. Pointillés : réponse.

## Connexion : le backend signe le JWT

```mermaid
sequenceDiagram
    actor J as Jardinier
    participant W as apps/web
    participant A as apps/api · /api/login
    participant DB as PostgreSQL

    J->>W: email, mot de passe
    W->>A: POST /api/login
    A->>DB: charger le jardinier par email
    DB-->>A: jardinier + hash du mot de passe
    alt mot de passe valide
        A-->>W: 200 OK + JWT signé (clé privée RSA)
        Note over W: le JWT est envoyé ensuite<br/>dans Authorization: Bearer
    else invalide
        A-->>W: 401 « Identifiants incorrects »
    end
```

## Création d'une parcelle : RG1 à RG4 vérifiées côté serveur

```mermaid
sequenceDiagram
    actor J as Jardinier
    participant W as apps/web
    participant C as ParcelleController
    participant S as ParcelleService
    participant R as ParcelleRules
    participant DB as PostgreSQL

    J->>W: nom, surface
    W->>C: POST /api/jardins/{id}/parcelles + JWT
    C->>S: creerParcelle(jardinId, demande)
    S->>DB: charger le jardin et ses parcelles
    DB-->>S: jardin, parcelles existantes
    S->>R: verifier(jardin, parcelles, demande)
    Note over R: RG4 surface > 0<br/>RG1 au plus 10 parcelles<br/>RG2 nom unique dans le jardin<br/>RG3 somme des surfaces ≤ surface du jardin
    alt règles respectées
        R-->>S: ok
        S->>DB: enregistrer la parcelle
        S-->>C: parcelle créée
        C-->>W: 201 Created + ParcelleDto
    else règle violée
        R-->>S: violation (code RG, message en français)
        S-->>C: erreur métier
        C-->>W: 422 + message en français
    end
```

## Tâche d'arrosage et météo : RG7 en mode dégradé

```mermaid
sequenceDiagram
    participant S as ArrosageService
    participant M as MeteoService
    participant OM as Open-Meteo
    participant J as Jardinier

    S->>M: precipitationPrevue(date, position)
    M->>OM: GET prévisions (URL en configuration)
    alt Open-Meteo répond
        OM-->>M: précipitations prévues
        M-->>S: précipitation
        alt précipitation > seuil de pluie
            S->>S: annuler la tâche (RG7)
            S-->>J: « Arrosage annulé : pluie prévue »
        else précipitation ≤ seuil de pluie
            S->>S: maintenir la tâche
        end
    else échec ou délai dépassé
        OM-->>M: erreur
        M-->>S: météo indisponible (erreur journalisée)
        S->>S: maintenir la tâche
        S-->>J: « Météo indisponible : arrosage maintenu par précaution »
    end
```
