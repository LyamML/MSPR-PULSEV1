# Git, pull requests et relecture croisée

Dépôt GitHub `LyamML/MSPR-PULSEV1` (public). Backlog : une issue par user story (#1 à #20), suivie dans le
tableau « PULSE V1 – Backlog » (Backlog → Prêt → En cours → En revue → Terminé). Modèle de branches du cours Git.
`develop` est la branche par défaut sur GitHub depuis le 29/12/2026 : les nouvelles pull requests la visent
d'office, le modèle de description y est lu, et `Closes #<issue>` ferme l'issue à la fusion.

## Branches

| Branche | Rôle | Reçoit |
| --- | --- | --- |
| `main` | versions fonctionnelles seulement : `v1.0.0` à la remise | pull requests depuis `release` |
| `release` | versions d'itération et correctifs, démontrés en revue | pull requests depuis `develop` et depuis les branches `hotfix/…` |
| `develop` | intégration du travail de l'équipe | pull requests depuis les branches `feature/…`, et depuis `release` après un correctif |
| `feature/<issue>-<sujet>`, ou `feature/<sujet>` sans issue | un sujet, créée depuis `develop` (ex. `feature/7-creer-objectif`, `feature/cours-partages`) | commits de son membre |
| `hotfix/<issue>-<sujet>`, ou `hotfix/<sujet>` sans issue | un correctif, créé depuis `release` (ex. `hotfix/cible-negative`) | commits de son membre |

**Mise en place** (dépôt encore vide le 18/12/2026) :

1. Lyam crée l'issue « Mise en place du dépôt ».
2. Il fait le premier commit sur `main` avec `README.md`, `.gitignore` et `.gitattributes`, le pousse, crée
   `develop` et `release` depuis `main`, puis pose les protections ci-dessous sur les trois branches.
3. Le reste (`AGENTS.md`, `CLAUDE.md`, `.agents/`, `docs/`, `.claude/`, `.codex/`, `.githooks/`) arrive par une
   branche `feature/<issue>-mise-en-place` et une pull request vers `develop`, relue par Alan ou Kevin : son
   approbation vaut validation à trois des règles écrites.

## Issues

Décision du 23/12/2026 : les issues se créent **en réunion d'équipe**, pas à la volée. Entre deux réunions, un
changement sans issue (règle, technique, correctif, reprise à la main) se fait quand même : sa branche et ses
commits ne portent pas de numéro, et la description de sa pull request dit ce qu'il apporte et pourquoi. Une
pull request est donc liée à une issue ou non. L'agent ne demande pas de créer une issue pour commencer.

## Pull requests

Une pull request n'est fusionnée qu'à deux conditions :

1. la **CI est verte** ;
2. un membre **autre que son auteur** l'a relue et approuvée : c'est la **relecture croisée**.

**Relecteur désigné**, pour que chacun connaisse au moins les deux tiers du projet :

| Itérations | Relectures |
| --- | --- |
| paires (0, 2, 4) | Alan relit Lyam, Kevin relit Alan, Lyam relit Kevin |
| impaires (1, 3, 5) | Lyam relit Alan, Alan relit Kevin, Kevin relit Lyam |

Sans réponse du relecteur désigné sous 24 heures, le troisième membre relit à sa place.

Le **titre** d'une pull request suit le même format qu'un message de commit (« Format des messages »).

La **description** indique ce qui change, comment le tester, les notions hors cours ajoutées, et
`Closes #<issue>` quand elle termine une issue. GitHub la préremplit avec `.github/pull_request_template.md`.

**Fiche de pull request** (décision du 29/12/2026) : quand une branche est prête à être poussée, l'agent donne au
membre tout ce qu'il doit remplir sur la page GitHub. Il relève les valeurs sur l'issue, sans les deviner. Ouvrir
la pull request reste un geste de membre.

| Champ | Valeur |
| --- | --- |
| Base | `develop` pour une branche `feature/…` ; sinon, voir « Branches » |
| Titre | au format des messages de commit |
| Description | le modèle rempli, prêt à coller |
| Reviewers | le relecteur désigné pour l'itération |
| Assignees | l'auteur de la pull request |
| Labels, Milestone | ceux de l'issue ; sans issue, l'itération en cours et le label qui convient |

Comptes GitHub : `LyamML` (Lyam), `BibiFinance` (Alan), `HerissonK` (Kevin).

Le relecteur vérifie que :

- le code fait ce que demande l'issue ou, sans issue, ce qu'annonce la description, et respecte les règles RG- et ACC- concernées ;
- il comprend chaque bloc et saurait l'expliquer à l'oral ;
- le découpage respecte les principes SOLID (`regles/stack-et-perimetre.md`, « Principes SOLID ») ;
- les commentaires pédagogiques sont présents et exacts, et les notions hors cours inscrites au registre ;
- les règles qui refusent quelque chose ont leurs tests (`regles/stack-et-perimetre.md`, « Tests ») ;
- les règles de `regles/securite.md` sont tenues.

## Versions : de `develop` à `release`, puis à `main`

Décision du 18/12/2026 : une branche `release` s'intercale entre `develop` et `main`. Les numéros suivent
SemVer, `MAJEUR.MINEUR.CORRECTIF` (cours Git) ; chaque tag se pousse avec `git push origin --tags`.

| Branche | Versions | Exemples |
| --- | --- | --- |
| `release` | versions d'itération et correctifs | `v0.0.1`, `v0.1.0`, `v0.1.1`, `v1.0.1` |
| `main` | versions fonctionnelles seulement | `v1.0.0` |

- **Fin d'itération** : après la revue du mercredi (`regles/organisation.md`), si la démo marche, un membre
  lance la collection Postman puis ouvre une pull request `develop` → `release`, relue comme les autres. Une
  fois fusionnée, il pose sur `release` le tag `v0.N.0`, où N est le numéro de l'itération (`v0.1.0` après
  l'itération 1). L'itération 0, qui n'apporte aucune fonctionnalité, donne `v0.0.1`.
- **Correctif** : un défaut d'une version de `release` se corrige sur une branche `hotfix/…`
  créée depuis `release`, puis par une pull request vers `release`. Une fois fusionnée, le tag augmente le
  dernier chiffre (`v0.1.1`), puis une pull request `release` → `develop` reporte la correction dans
  `develop`.
- **Version fonctionnelle** : pour la remise du 8/02/2027, Postman puis pull request `release` → `main`, et tag
  `v1.0.0` sur `main`. Les correctifs suivants restent sur `release` (`v1.0.1`).

## Protection des branches sur GitHub

Pour `develop`, `release` et `main`, réunies dans un même ruleset : *Require a pull request before merging* avec 1 approbation (GitHub refuse
l'approbation de sa propre pull request), *Dismiss stale pull request approvals when new commits are pushed*,
*Require approval of the most recent reviewable push* (le dernier push est approuvé par quelqu'un d'autre que
celui qui l'a fait), *Require status checks to pass* avec le job de CI, et *Do not allow bypassing the above
settings*, pour que le propriétaire du dépôt soit soumis aux mêmes règles.

## Commits

- Petits, un sujet par commit, sur une branche `feature/…` ou `hotfix/…`.
- Message au format ci-dessous, le même pour les titres de pull request. Le hook `.githooks/commit-msg` refuse un
  commit dont le titre ne commence pas par `type(portée): ` ; il ne contrôle pas les titres de pull request.
- Aucune ligne `Co-authored-by` ni mention d'outil dans les messages (décision du 18/12/2026) : la trace de
  l'IA est la mention de chaque entrée du journal. Claude Code est réglé pour ne pas l'écrire (`attribution`
  dans `.claude/settings.json`) ; pour Codex et tout autre outil, le hook `.githooks/commit-msg` efface ces
  lignes. Chaque membre l'active une fois dans son clone : `git config core.hooksPath .githooks`.

### Format des messages

Décision du 29/12/2026, pour les commits et les titres de pull request. Les anciens messages ne sont pas réécrits.

```text
type(portée): description (#issue)
```

- **type** : un mot du tableau, en minuscules.
- **portée** : le dossier ou le sujet touché, en minuscules, avec des tirets à la place des espaces (`pulse-api`,
  `goal`, `docker`, `journal`…).
- **description** : en français, un verbe au présent qui dit ce que fait le commit, sans majuscule au début ni
  point à la fin.
- **(#issue)** : seulement si le travail est lié à une issue.

| Type | Pour | Exemple |
| --- | --- | --- |
| `feat` | une nouveauté | `feat(goal): ajoute la création d'un objectif (#7)` |
| `fix` | une correction | `fix(goal): refuse une cible négative (#7)` |
| `docs` | la documentation et les règles | `docs(journal): ajoute la réunion du 30/12` |
| `test` | les tests | `test(goal): couvre les refus (#7)` |
| `refactor` | une réécriture qui ne change pas le comportement | `refactor(auth): extrait la lecture du jeton` |
| `chore` | Docker, CI, configuration | `chore(docker): ajoute le compose.yaml (#28)` |
