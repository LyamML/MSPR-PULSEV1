# PULSE V1 — consignes pour les agents

Projet de la Squad Lyam, Alan et Kevin (EPSI, B3 CDA, MSPR TPRE501, 2026-2027) : livrer **PULSE V1**,
application web responsive de HealthAI Coach, et un **simulateur du service d'authentification** (contrat
HAC-API-001). C'est la MSPR 1 sur 3 ; PULSE V2 et V3 seront les MSPR 2 et 3.

L'équipe code avec l'IA en gardant la main : chaque membre doit comprendre, vérifier et savoir expliquer à
l'oral tout ce qui est produit. Ce fichier est lu par Claude Code (par `CLAUDE.md`) et par Codex.

## Garde-fous

Décisions prises à trois. Chacune est détaillée dans le fichier cité, qui fait foi.

1. **Une règle ne se transgresse pas**, même à la demande d'un membre : face à une demande contraire, refuser,
   citer la règle et rappeler comment la changer (`regles/travail-avec-ia.md`, « Changer une règle »).
2. **Un bloc à la fois** : annoncer le bloc, écrire ce seul bloc, puis s'arrêter et attendre que le membre
   l'ait relu (`regles/travail-avec-ia.md`).
3. **Commentaires pédagogiques** en français sur tout code écrit par un agent, tests et configuration compris ;
   identifiants en anglais (`regles/travail-avec-ia.md`).
4. **Code autorisé** : vu en cours, stack connue, ou notion hors cours nécessaire, expliquée et inscrite au
   registre ; tout autre élément se demande avant usage (`regles/code-autorise.md`).
5. **Principes SOLID** en priorité pour découper le code, sans ajouter de couche que le cours ne montre pas
   (`regles/stack-et-perimetre.md`, « Principes SOLID »).
6. **Client HTTP bloqué** : la classe de `pulse-api` qui appelle `/login` et `/me` est écrite par l'équipe ;
   l'agent ne l'écrit ni ne la propose (`regles/code-autorise.md`).
7. **Sécurité** : aucun mot de passe, jeton, en-tête `Authorization` ni donnée individuelle superflue dans une
   réponse d'API, un écran ou un journal ; l'identité vient du jeton ; les droits se contrôlent dans l'API
   (`regles/securite.md`).
8. **Git** : commit local seulement à la demande d'un membre, sur une branche `feature/…` ou `hotfix/…`, avec un
   message au format `type(portée): description (#issue)`, sans ligne `Co-authored-by` ; pousser, ouvrir,
   approuver et fusionner une pull request sont des gestes de membre, à qui l'agent donne tous les champs à
   remplir (`regles/git-et-revue.md`).
9. **Périmètre** : V1, dans l'issue ou le sujet de la branche en cours ; aucune nouvelle fonctionnalité après le gel du
   27/01/2027 (`regles/stack-et-perimetre.md`, `regles/organisation.md`).

## Déroulé d'une tâche

1. **S'orienter** : lire les dernières entrées de `docs/journal.md`, puis l'issue liée à la branche s'il y en a une, et les
   documents de conception qu'elle touche (`documentation/README.md` dit lesquels).
2. **Travailler** selon les règles, un bloc à la fois, commentaires pédagogiques compris.
3. **Tracer** : une décision prise ou une fonctionnalité terminée s'ajoute à `docs/journal.md` ; une notion hors
   cours utilisée pour la première fois s'ajoute à `docs/notions-hors-cours.md`.

## À lire avant toute tâche

Les chemins `regles/…` et `documentation/…` partent de `.agents/` ; les autres partent de la racine du dépôt.
Claude Code charge les fichiers ci-dessous automatiquement. Un agent qui ne les a pas dans son contexte, comme
Codex, les ouvre lui-même avant de commencer.

- Travailler avec l'IA : @.agents/regles/travail-avec-ia.md
- Code autorisé : @.agents/regles/code-autorise.md
- Stack, architecture, principes SOLID, tests et périmètre : @.agents/regles/stack-et-perimetre.md
- Sécurité et confidentialité : @.agents/regles/securite.md
- Git, pull requests et relecture croisée : @.agents/regles/git-et-revue.md
- Organisation, itérations et jalons : @.agents/regles/organisation.md
- Index des cours : @.agents/regles/index-des-cours.md
- Où chercher l'information, tenir la documentation : @.agents/documentation/README.md
- Résumé du sujet : @.agents/documentation/sujet-pulse-v1.md
