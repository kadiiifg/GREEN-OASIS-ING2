# Green Oasis — point d'entrée pour Claude Code

Les consignes du projet sont dans `AGENTS.md`, partagées par tous les agents et
tous les développeurs. Claude Code ne lit pas `AGENTS.md` quand un `CLAUDE.md`
existe : ce fichier l'importe donc, sans rien y ajouter.

@AGENTS.md

## Spécifique à Claude Code

L'outillage du projet est le plugin `sirius-dev`, livré par la marketplace
interne `plugins/` et activé dans `.claude/settings.json`. Pour une nouvelle
fonctionnalité, utiliser le skill `sirius-dev:nouvelle-fonctionnalite`, qui
enchaîne les sous-agents planificateur, developpeur et relecteur.
