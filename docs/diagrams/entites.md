# Diagramme des entités

Les entités du [lexique](../lexique.md) et leurs relations. Les cardinalités qui
portent une règle de gestion citent son code.

```mermaid
classDiagram
    direction LR

    class Jardinier {
        nom
        email
    }
    class Jardin {
        nom
        surface
    }
    class Parcelle {
        nom
        surface
        typeDeSol
    }
    class PlanDeuxD
    class Legende
    class Plante {
        nom
        espacement
        rendementMoyen
        frequenceArrosage
    }
    class Plant {
        abscisse
        ordonnee
        datePlantation
    }
    class Capteur {
        identifiant
    }
    class Mesure {
        horodatage
        humidite
    }
    class Alerte {
        type
        dateEmission
    }
    class TacheArrosage {
        date
        statut
    }
    class NoteManuelle {
        date
        texte
    }
    class FactureEau {
        date
        montant
    }
    class FraisDivers {
        date
        libelle
        montant
    }
    class Surplus {
        quantite
        prixDeVente
    }

    Jardinier "1" -- "0..*" Jardin : possède
    Jardin "1" -- "0..10" Parcelle : contient (RG1, RG3)
    Jardin "1" -- "1" PlanDeuxD : est représenté par
    PlanDeuxD "1" -- "1" Legende : a
    Parcelle "1" -- "0..*" Plant : accueille
    Plante "1" -- "0..*" Plant : est l'espèce de
    Parcelle "1" -- "0..*" Capteur : équipée de (RG5)
    Capteur "1" -- "0..*" Mesure : produit
    Parcelle "1" -- "0..*" Alerte : concerne (RG6)
    Parcelle "1" -- "0..*" TacheArrosage : planifie (RG7)
    Parcelle "1" -- "0..*" NoteManuelle : annotée par
    Jardin "1" -- "0..*" FactureEau : engage
    Jardin "1" -- "0..*" FraisDivers : engage
    Parcelle "1" -- "0..*" Surplus : produit (RG8)
```

## Notes

- **Plante / Plant.** `Plante` est le catalogue, `Plant` l'exemplaire positionné
  par `abscisse` et `ordonnee` sur le plan 2D. Ne jamais les fusionner.
- **Valeurs calculées.** `RendementEstime`, `CoutDeProduction` et `BeneficeNet`
  ne sont pas stockés : ils sont calculés par les règles du scope 3.
- **Seuil.** Les seuils sont des valeurs de configuration, pas des entités
  stockées en base.
- **À aligner avec le DCM rendu.** Ce diagramme doit rester identique au diagramme
  de classes métier livré en UML. En cas d'écart, on corrige l'un ou l'autre par
  pull request, jamais en silence.
