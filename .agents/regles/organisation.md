# Organisation de l'équipe

Décidée à trois le 18/12/2026. La répartition des rôles et des issues se fait en réunion, par l'équipe
elle-même.

## Itérations

- Une itération va d'un mercredi au suivant.
- La réunion du mercredi enchaîne trois temps :
  1. **revue** : démo de ce qui a été fusionné dans `develop` ;
  2. **rétro** : ce qui a marché, ce qu'on change ;
  3. **planning** : l'équipe crée les issues qui manquent (`regles/git-et-revue.md`, « Issues ») ; celles de l'itération suivante passent en « Prêt », chacune avec son membre.
- Un compte rendu court va au journal (`docs/journal.md`) : il alimente le dossier de pilotage (L2).
- Après la revue, si la démo marche, `develop` passe dans `release` avec un tag `v0.N.0`
  (`regles/git-et-revue.md`, « Versions »).
- Les reprises à la main se décident en réunion quand l'équipe les juge utiles, sans rythme fixe
  (`regles/travail-avec-ia.md`).

## Jalons

| Date | Jalon |
| --- | --- |
| jusqu'au mercredi 23/12/2026 | itération 0 : mise en place du dépôt, de `.agents/`, des projets générés, de Docker, de la CI et des protections de branches |
| 23/12/2026 → 27/01/2027 | itérations 1 à 5 : les MUST, F1 d'abord (tout dépend de la connexion), puis les SHOULD s'il reste du temps ; le contenu de chaque itération se choisit en réunion |
| mercredi 27/01/2027 | gel des fonctionnalités : plus aucune nouvelle fonctionnalité |
| 27/01 → 03/02/2027 | recette (L6), corrections, livrables |
| lundi 08/02/2027 | remise des livrables ; `release` passe dans `main`, taguée `v1.0.0` |
| 08/02 → 22/02/2027 | support de revue (L8) et répétitions |
| lundi 22/02/2027 | soutenance |

Les réunions des 23/12 et 30/12, pendant les vacances, comptent comme les autres, sauf pause décidée par
l'équipe.
