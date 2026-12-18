# Green Oasis — conventions du projet

Application de gestion de jardin potager. Projet SIRIUS 2, équipe de 3.

## À lire avant d'écrire du code

Le vocabulaire du projet est figé dans le glossaire métier. Les noms de classes,
de variables, de tables et de routes le suivent, en français, sans abréviation.

Distinction à ne jamais confondre :

- `Plante` = l'espèce du catalogue (tomate, courgette), avec son espacement,
  son rendement moyen et sa fréquence d'arrosage.
- `Plant` = un exemplaire planté, positionné sur le plan 2D par ses coordonnées.

Autres termes du domaine : `Jardin`, `Parcelle`, `PlanDeuxD`, `Legende`,
`Capteur`, `Mesure`, `Alerte`, `Seuil`, `TacheArrosage`, `NoteManuelle`,
`FactureEau`, `FraisDivers`, `CoutDeProduction`, `BeneficeNet`, `Surplus`.

## Règles de gestion

Toute règle ci-dessous est vérifiée côté serveur, jamais uniquement côté client.
Le code qui l'implémente cite son code RG en commentaire, pour qu'on puisse
remonter du code au modèle.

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

## Découpage en scopes

- Scope 1 — création de parcelles et plan 2D (Ilyas)
- Scope 2 — suivi de maintenance, calendrier d'arrosage, météo (Yahya)
- Scope 3 — rentabilité et statistiques (Amine)

Une modification qui touche le scope d'un autre est signalée dans la réponse
plutôt que faite en silence : l'équipe travaille sur des branches séparées.

## Règles de code

- Aucune valeur en dur. Les seuils (30 % d'humidité, seuil de pluie), l'URL
  d'Open-Meteo et les durées de culture vont dans la configuration.
- Les erreurs sont remontées explicitement, jamais avalées. Un appel à
  Open-Meteo qui échoue produit une dégradation visible, pas un plantage :
  la tâche d'arrosage est maintenue et l'utilisateur est averti.
- Toute fonction qui porte une règle de gestion a son test, avec au moins le
  cas nominal et le cas limite.
- Les messages affichés à l'utilisateur sont en français.

## Ce qui reste à compléter

> À REMPLIR : stack exacte (front, back, base de données), structure des
> dossiers, commande de lancement, commande de test, convention de commit.
> Tant que cette section est vide, demande-moi la stack avant de créer un
> fichier dans une arborescence que tu n'as pas vue.

## Intégration continue

Le dépôt est sur GitHub, l'intégration continue tourne sur Jenkins.
Toute modification du `Jenkinsfile` est expliquée étape par étape dans la
réponse : la pipeline est un livrable noté, pas seulement un outil.
