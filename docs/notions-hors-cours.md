# Notions hors cours

Registre des éléments utilisés dans le dépôt qui ne figurent pas dans les cours (catégories 2 à 4 de
`.agents/regles/code-autorise.md`) : de quoi réviser avant l'oral. Une ligne par élément, ajoutée à sa première
utilisation par celui qui l'introduit, membre ou agent. Les fichiers JSON, qui n'acceptent pas de commentaires,
sont expliqués ici.

| Notion | Catégorie | Ce qu'elle fait | Où dans le code | Pourquoi les cours ne suffisaient pas | Documentation officielle |
| --- | --- | --- | --- | --- | --- |
| Import `@chemin` dans `CLAUDE.md` | 3 | Claude Code remplace la ligne `@AGENTS.md` par le contenu du fichier, puis fait de même pour les `@.agents/…` de `AGENTS.md` (4 niveaux au plus). Codex ne connaît pas cette syntaxe : pour lui, ces lignes sont de simples renvois | `CLAUDE.md`, `AGENTS.md` | les cours ne traitent pas des agents de code | https://code.claude.com/docs/en/memory |
| `permissions.deny` de Claude Code | 3 | refuse à Claude Code toute commande qui commence comme l'un des motifs : `Bash(git push *)` bloque `git push` sous Bash, `PowerShell(git push *)` sous PowerShell ; le fichier n'est lu que si Claude Code est lancé à la racine du dépôt | `.claude/settings.json` | idem | https://code.claude.com/docs/en/permissions |
| `permissions.additionalDirectories` de Claude Code | 3 | donne à Claude Code l'accès à un dossier situé hors du dépôt, ici les cours clonés dans `../cours-epsi` (chemin relatif à la racine du dépôt) | `.claude/settings.json` | idem | https://code.claude.com/docs/en/permissions |
| `attribution` de Claude Code | 3 | vide le texte que Claude Code ajoute d'office aux messages de commit (`commit`) et aux descriptions de pull request (`pr`), et retire le lien vers la session (`sessionUrl`) | `.claude/settings.json` | idem | https://code.claude.com/docs/en/settings |
| `prefix_rule` des règles Codex | 3 | interdit à Codex (`decision = "forbidden"`) une commande dont les premiers mots correspondent au motif ; le fichier n'est lu que si le membre a déclaré le projet de confiance dans Codex. Fonction expérimentale, contournable par une commande enrobée dans un script | `.codex/rules/pulse.rules` | idem | https://learn.chatgpt.com/docs/agent-configuration/rules |
| `git config core.hooksPath` | 3 | indique à Git le dossier de ses hooks : `.githooks/`, versionné, au lieu de `.git/hooks/`, qui ne l'est pas. À lancer une fois par clone | README (installation), `.githooks/` | le cours Git montre les hooks dans `.git/hooks`, que le dépôt ne partage pas entre membres | https://git-scm.com/docs/githooks |
| Script `sh` du hook : `$1`, `grep -v -i`, `> fichier`, `\|\| true` | 3 | `$1` est le chemin du message passé par Git ; `grep -v -i` garde les lignes qui ne correspondent pas au motif, sans tenir compte des majuscules ; `>` écrit le résultat dans un fichier ; `\|\| true` lance `true` si la commande précédente échoue, pour ne pas annuler le commit | `.githooks/commit-msg` | le cours Outillage montre `grep` et `mv`, pas l'écriture d'un script | https://git-scm.com/docs/githooks#_commit_msg |
| `.gitattributes`, `text=auto` et `eol=lf` | 3 | normalise les fins de ligne dans le dépôt, et impose la fin de ligne Unix au hook : avec une fin Windows, `sh` ne le lirait pas | `.gitattributes` | absent des cours | https://git-scm.com/docs/gitattributes |
