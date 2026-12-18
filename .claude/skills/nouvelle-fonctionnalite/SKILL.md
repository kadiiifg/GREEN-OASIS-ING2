---
name: nouvelle-fonctionnalite
description: Implémente une nouvelle user story de Green Oasis de bout en bout,
  en suivant les conventions du projet. À utiliser quand l'utilisateur demande
  d'implémenter une US, d'ajouter une fonctionnalité ou de créer un écran, une
  route ou un endpoint.
---

## État du dépôt

!`git status --short`

## Branche courante

!`git branch --show-current`

## Instructions

L'utilisateur veut implémenter une user story. Procède dans cet ordre, sans
sauter d'étape.

**1. Rattacher la demande au modèle.** Identifie l'identifiant de l'US
concernée (S1-04, S2-05, S3-04...) et les règles de gestion qu'elle met en jeu.
Si tu n'arrives pas à la rattacher, demande avant de coder.

**2. Repérer l'existant.** Trouve les fichiers d'une fonctionnalité comparable
déjà implémentée et lis-les. C'est ton modèle de structure et de style, pas ce
que tu ferais spontanément.

**3. Annoncer le plan.** Liste en trois à cinq lignes les fichiers que tu vas
créer ou modifier, et ce que chacun fera. Attends l'accord si le plan touche
plus de cinq fichiers ou le scope d'un coéquipier.

**4. Implémenter.** Le back d'abord, l'interface ensuite. Chaque règle de
gestion est validée côté serveur et porte son code RG en commentaire.

**5. Tester.** Écris le test du cas nominal et celui du cas limite décrits dans
le fichier de scénarios du projet. Lance la suite de tests et corrige jusqu'au
vert.

**6. Rendre compte.** Termine par la liste des fichiers touchés, la règle de
gestion couverte, et ce qui reste à faire s'il reste quelque chose.

Si la branche courante est la branche principale, propose d'en créer une
dédiée avant de commencer.
