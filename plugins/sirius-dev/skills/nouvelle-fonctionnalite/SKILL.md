---
name: nouvelle-fonctionnalite
description: Implémente une user story de Green Oasis de la story au code testé, en enchaînant les sous-agents planificateur, developpeur et relecteur. À utiliser quand l'utilisateur demande d'implémenter une US, d'ajouter une fonctionnalité, de créer un écran, une route ou un endpoint.
---

# Nouvelle fonctionnalité : de la story au code testé

## État du dépôt

Branche courante :

!`git branch --show-current`

Modifications en cours :

!`git status --short`

## Étapes

Tu pilotes la chaîne. Les sous-agents ne se parlent pas entre eux : c'est toi
qui transmets à chacun ce dont il a besoin. Ne saute aucune étape.

**1. Rattacher la demande.** Identifie la story (S1-04, S2-05, S3-04…), son
texte et ses critères d'acceptance. S'il en manque, demande-les à l'utilisateur
avant d'aller plus loin.

**2. Préparer la branche.** Si la branche courante est `main`, propose de créer
`feature/<id-us>-<sujet>` et attends l'accord. On ne développe jamais sur `main`.

**3. Planifier.** Lance le sous-agent `planificateur` avec la story complète.
Montre son plan à l'utilisateur. Attends son accord si le plan :
- touche plus de cinq fichiers,
- touche le scope d'un coéquipier,
- ou liste des points ouverts.

**4. Développer.** Lance le sous-agent `developpeur` avec le plan validé, en
entier, et les réponses aux points ouverts.

**5. Relire.** Lance le sous-agent `relecteur` avec le plan et le compte rendu
du developpeur.

**6. Boucler.** Si le relecteur ne répond pas `RELECTURE PROPRE`, relance le
`developpeur` avec la liste complète des remarques, puis le `relecteur`. Au plus
trois tours : au-delà, arrête-toi et présente à l'utilisateur les remarques qui
restent, avec la position du developpeur sur chacune.

**7. Rendre compte.** Termine par :
- la liste des fichiers touchés ;
- les règles de gestion couvertes et leurs tests ;
- le résultat des tests et du lint ;
- un message de commit proposé au format `type(scope): résumé` ;
- un brouillon de description de pull request (story, règles couvertes, tests
  ajoutés, impact sur un autre scope) ;
- ce qui reste à faire.

Ne commite pas et ne pousse pas sans que l'utilisateur le demande : il relit le
diff et le signe.
