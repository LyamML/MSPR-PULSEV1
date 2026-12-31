<!--
Modèle de description des pull requests de PULSE V1. GitHub le recopie dans chaque nouvelle pull request.
Il reprend ce que demande .agents/regles/git-et-revue.md, « Pull requests ».
Les textes entre ces balises aident à remplir : ils ne s'affichent pas une fois la pull request créée.
Avant de créer : vérifier que la base, en haut de la page, est bien develop
(release pour un hotfix ou une fin d'itération, main pour une version fonctionnelle).
Titre : type(portée): description (#issue), par exemple feat(goal): ajoute la création d'un objectif (#7)
Colonne de droite de la page :
- Reviewers : le relecteur désigné pour l'itération (tableau de git-et-revue.md)
- Assignees : l'auteur de la pull request
- Labels et Milestone : les mêmes que ceux de l'issue
-->

## Ce qui change

<!-- Deux ou trois phrases : ce que la pull request apporte et, sans issue, pourquoi. -->

## Comment tester

<!-- Les commandes à lancer ou les écrans à ouvrir, puis le résultat attendu. -->

## Notions hors cours

<!-- Celles ajoutées à docs/notions-hors-cours.md, ou « Aucune ». -->

## Avant de demander la relecture

- [ ] Je comprends chaque bloc et je sais l'expliquer à l'oral
- [ ] Le code écrit par un agent porte ses commentaires pédagogiques
- [ ] `docs/journal.md` a son entrée si la pull request termine une fonctionnalité ou porte une décision
- [ ] Aucun secret, jeton ou mot de passe réel

<!-- Garder la ligne suivante si la pull request termine une issue, avec son numéro. Sinon, l'effacer. -->
Closes #
