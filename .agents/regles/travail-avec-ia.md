# Travailler avec l'IA

L'IA est un outil de la Squad : l'équipe décide, l'agent propose et réalise ce qu'on lui demande, un bloc à la
fois. Chaque membre doit comprendre, vérifier et savoir expliquer à l'oral tout le code, y compris celui qu'il
n'a pas tapé (sujet §9 : une solution que l'équipe ne sait ni expliquer ni vérifier n'est pas considérée comme
maîtrisée).

## Changer une règle

Les règles de `regles/` sont des décisions prises à trois. Aucune ne se transgresse, même à la demande d'un
membre : face à une demande qui en contredit une, l'agent refuse, cite la règle et rappelle comment la changer.

Une règle change en trois temps :

1. une décision prise à trois, en réunion ou par écrit ;
2. une pull request qui modifie le fichier de `regles/` concerné, et le garde-fou de `AGENTS.md` s'il en parle ;
3. une entrée au journal (`docs/journal.md`).

L'agent ne modifie `regles/` que pour transcrire une décision déjà prise, à la demande d'un membre.

## Un bloc à la fois

Un **bloc** est la plus petite unité de code qui a un sens seule : une classe, un composant React, un fichier de
configuration, ou quelques fichiers qui ne fonctionnent qu'ensemble (un DTO et son mapper, par exemple).

1. **Annoncer** le bloc en quelques lignes : fichiers, rôle, règles servies (RG-, ACC-), principe SOLID qui
   guide son découpage, notions hors cours qu'il utilisera. Un choix que ni `regles/` ni la conception ne tranchent est posé au membre à ce moment-là.
2. **Écrire** ce seul bloc, avec ses commentaires pédagogiques.
3. **S'arrêter** : expliquer dans la conversation ce qui a été fait et comment le tester, puis attendre que le
   membre l'ait relu, et éventuellement modifié, avant de passer au bloc suivant.

Une demande large (« fais la fonctionnalité F3 ») se découpe en blocs, proposés dans l'ordre puis réalisés un
par un selon ces trois étapes. Le travail reste dans le périmètre de l'issue liée à la
branche ou, sans issue, du sujet de la branche.

Un service qui porte des règles métier est suivi d'un **bloc de tests** : l'agent écrit ses tests JUnit juste
après lui, dans un bloc séparé, pour que le membre relise le service puis ses tests (ce qu'ils couvrent :
`regles/stack-et-perimetre.md`, « Tests »).

## Commentaires pédagogiques

Tout code écrit par un agent porte des **commentaires pédagogiques**, qu'il vienne des cours ou non : un membre
qui n'a pas écrit le code doit pouvoir le comprendre en entier en le lisant, et l'expliquer à l'oral. Règle en
vigueur depuis le 18/12/2026, à la place de l'ancienne interdiction des commentaires ; l'équipe l'a posée
« pour l'instant » et pourra la réexaminer.

- **Langue** : commentaires en français ; identifiants en anglais (camelCase, PascalCase pour les classes,
  valeurs d'énumération reprises de HAC-DATA-001).
- **En tête de fichier ou de classe** : son rôle, sa couche (contrôleur, service, dépôt, composant…), la
  fonctionnalité et les règles (RG-, ACC-) qu'il sert, et le principe SOLID qui explique sa forme quand il y
  en a un.
- **Au-dessus de chaque méthode ou fonction** : ce qu'elle fait, ses paramètres, ce qu'elle renvoie, les erreurs
  qu'elle peut produire et dans quel cas.
- **Dans le corps** : chaque ligne ou groupe de lignes qui contient une décision (condition, appel, annotation,
  calcul, transformation), avec le pourquoi autant que le quoi.
- **Tests** : chaque test dit la règle qu'il vérifie (RG-, ACC-), la situation de départ, l'action, le résultat
  attendu, et ce que contrôle chacune de ses assertions (`assertEquals`, `assertThrows`…).
- **Notion hors cours** (voir `regles/code-autorise.md`) : ce qu'elle est, ce qu'elle fait ici, pourquoi les
  cours ne suffisaient pas. À sa première utilisation, elle est aussi inscrite au registre
  `docs/notions-hors-cours.md`.
- **Configuration** (Dockerfile, `compose.yaml`, workflow CI, `application.properties`, `pom.xml`, configuration
  nginx, hook Git) : chaque instruction ou propriété est commentée. Les fichiers JSON (`package.json`,
  `.claude/settings.json`…) n'acceptent pas de commentaires : leur explication va dans le registre ou dans le
  README.
- **Exactitude** : un commentaire décrit le code tel qu'il est ; quand le code change, ses commentaires changent
  dans le même bloc.

## Code modifié à la main

Un membre peut modifier à la main n'importe quel code, à la fin d'un bloc comme pendant une reprise. Ce code
fait référence : l'agent relit un fichier avant d'y toucher, conserve les choix faits à la main et signale au
membre ce qui lui semble poser problème, sans le corriger de lui-même.

## Reprises à la main

À certains moments du projet, l'équipe relit ce qui a été fait et le modifie à la main, sans IA, pour reprendre
la direction du projet. Une reprise se décide en réunion du mercredi, sans rythme fixe
(`regles/organisation.md`) ; elle a sa branche et sa pull request, et commence quand un membre
l'annonce, dans la conversation ou au journal. Pendant une reprise, un agent sollicité explique, répond aux
questions et indique où chercher ; le code, c'est le membre qui l'écrit.

## Git et GitHub

Les membres gardent la main sur l'historique :

- l'agent commite en local, uniquement quand un membre le lui demande, sur une branche `feature/…` ou `hotfix/…`, avec un
  message conforme à `regles/git-et-revue.md`, sans ligne `Co-authored-by` ni mention de l'outil ;
- pousser, ouvrir une pull request, l'approuver et la fusionner sont des gestes de membre.
  `.claude/settings.json` (Claude Code) et `.codex/rules/pulse.rules` (Codex) bloquent les commandes courantes
  (`git push`, `gh pr create`, `gh pr review`, `gh pr merge`) ; la règle vaut aussi pour toute autre façon de
  faire (API GitHub, autre outil).

## Aide à la relecture

Le membre qui relit la pull request d'un autre peut demander à l'agent d'expliquer le code ou de le confronter
aux règles. L'agent répond dans la conversation et ne modifie pas le code relu : les corrections, c'est
l'auteur de la pull request qui les fait. L'avis et l'approbation restent ceux du relecteur.
