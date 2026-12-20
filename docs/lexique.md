# Lexique métier — Green Oasis

Le vocabulaire du domaine, défini une fois et partagé par toute l'équipe, humains
comme agents. Les noms de classes, de tables, de routes et de variables suivent ce
lexique, en français, sans abréviation. Un mot absent d'ici ne s'introduit pas
dans le code : on l'ajoute d'abord à ce fichier, par pull request.

Chaque règle du PO est rattachée à l'entité qu'elle contraint. Son code (RG1 à
RG8) est cité en commentaire dans le code qui l'implémente.

## La distinction à ne jamais confondre

| Terme | Sens | Exemple |
|---|---|---|
| **Plante** | L'espèce du catalogue. Porte l'espacement, le rendement moyen et la fréquence d'arrosage. Une seule fiche par espèce. | « Tomate cerise » |
| **Plant** | Un exemplaire réellement planté, positionné sur le plan 2D par ses coordonnées. Une Plante peut avoir de nombreux Plants. | « Le pied de tomate en (3 ; 4) de la parcelle Nord » |

## Entités

### Scope 1 — Parcelles et plan 2D

| Terme | Définition | Règles |
|---|---|---|
| **Jardinier** | L'utilisateur de l'application, propriétaire d'un ou plusieurs jardins. | — |
| **Jardin** | Le terrain géré par un jardinier. A une surface totale. | RG1, RG3 |
| **Parcelle** | Une portion nommée d'un jardin, avec sa surface et son type de sol. | RG1, RG2, RG3, RG4 |
| **TypeDeSol** | La nature du sol d'une parcelle (argileux, sableux…). | — |
| **Plante** | Voir plus haut : l'espèce du catalogue. | — |
| **Espacement** | La distance minimale entre deux plants d'une même plante. | — |
| **RendementMoyen** | La production moyenne attendue d'une plante, par plant. | — |
| **Plant** | Voir plus haut : l'exemplaire planté. | — |
| **PlanDeuxD** | La représentation en deux dimensions d'un jardin, où sont placés parcelles et plants. | — |
| **Legende** | La légende du plan 2D, qui associe un symbole ou une couleur à chaque plante. | — |

### Scope 2 — Maintenance, arrosage, météo

| Terme | Définition | Règles |
|---|---|---|
| **Capteur** | Un appareil installé dans une parcelle, qui produit des mesures. | RG5 |
| **Mesure** | Une valeur relevée par un capteur à un instant donné (humidité du sol…). | — |
| **Humidite** | Le taux d'humidité du sol, en pourcentage, porté par une mesure. | RG6 |
| **Seuil** | Une valeur de configuration qui déclenche un comportement : seuil d'humidité, seuil de pluie. | RG6, RG7 |
| **Alerte** | Un avertissement émis au jardinier, par exemple « sol sec ». | RG6 |
| **TacheArrosage** | Un arrosage planifié pour une parcelle à une date. | RG7 |
| **Precipitation** | La quantité de pluie prévue pour une date, obtenue d'Open-Meteo. | RG7 |
| **NoteManuelle** | Une observation saisie à la main par le jardinier sur une parcelle. | — |

### Scope 3 — Rentabilité et statistiques

| Terme | Définition | Règles |
|---|---|---|
| **RendementEstime** | La production attendue d'une parcelle, calculée à partir des plants et du rendement moyen de leur plante. | — |
| **PrixDeVente** | Le prix auquel une récolte est vendue. | RG8 |
| **FactureEau** | Une dépense d'eau rattachée au jardin. | — |
| **FraisDivers** | Toute autre dépense (semences, outillage…). | — |
| **CoutDeProduction** | La somme des factures d'eau et des frais divers sur une période. | — |
| **BeneficeNet** | Les ventes moins le coût de production. | — |
| **Surplus** | La part de la récolte qui dépasse la consommation prévue et peut être vendue. | — |

## Règles de gestion

Toutes sont vérifiées côté serveur (couche `rules` du backend), jamais uniquement
côté client. Chacune a au moins un test du cas nominal et un test du cas limite.

| Code | Entité | Règle | Cas limite à tester |
|---|---|---|---|
| RG1 | Jardin | Un jardin contient au plus dix parcelles. | 10 acceptée, 11ᵉ refusée |
| RG2 | Parcelle | Deux parcelles d'un même jardin ne portent pas le même nom. | même nom dans deux jardins différents : accepté |
| RG3 | Jardin | La somme des surfaces des parcelles ne dépasse pas celle du jardin. | somme égale : acceptée ; somme supérieure : refusée |
| RG4 | Parcelle | La surface d'une parcelle est strictement positive. | 0 refusé, valeur négative refusée |
| RG5 | Capteur | Un capteur est associé à une parcelle et une seule. | capteur sans parcelle refusé, rattachement à une seconde parcelle refusé |
| RG6 | Alerte | Une alerte « sol sec » n'est pas réémise tant que l'humidité n'est pas remontée au-dessus du seuil. | humidité égale au seuil : pas de réarmement |
| RG7 | TacheArrosage | Une tâche d'arrosage est annulée si les précipitations prévues pour sa date dépassent le seuil de pluie. | précipitation égale au seuil : tâche maintenue ; Open-Meteo indisponible : tâche maintenue et jardinier averti |
| RG8 | PrixDeVente | Le prix de vente est strictement positif. | 0 refusé |

Les valeurs des seuils (humidité, pluie), l'URL d'Open-Meteo et les durées de
culture vivent dans la configuration, jamais dans le code.
