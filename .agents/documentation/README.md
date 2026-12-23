# Documentation du projet

Où trouver l'information, et comment garder la trace de ce qui est fait. Dans `.agents/`, les chemins
`regles/…` et `documentation/…` partent de `.agents/` ; les autres partent de la racine du dépôt.

## Où chercher

| Besoin | Source | Quand la lire |
| --- | --- | --- |
| Sujet, annexes HAC-*, règles RG-*, critères ACC-*, recette REC-*, données de démo | `documentation/sujet-pulse-v1.md`, à lire avant toute tâche ; sa première table liste les fichiers de l'école, qui font foi | en cas de doute sur une règle ou une valeur : ouvrir le document source |
| Écrans de référence | annexe HAC-UX-001 (PDF d'images seules, hors du dépôt) | avant d'écrire un écran : regarder la page concernée |
| Conception : cas d'utilisation, modèle, états, architecture, séquences, droits, contrat d'API, navigation, traçabilité | `docs/conception/`, index dans son `README.md` | avant d'écrire un bloc : le contrat d'API (07) et les droits (06) pour l'API, les états (03) pour une transition, la navigation (08) pour un écran |
| Ce que la tâche demande, et son état | issue GitHub liée à la branche, s'il y en a une, sinon la demande du membre ; tableau « PULSE V1 – Backlog » | au début d'une tâche |
| Ce qui a été fait, décidé, et comment | `docs/journal.md`, entrées les plus récentes en haut | au début d'une tâche : les dernières entrées |
| Notions hors cours déjà utilisées et leur explication | `docs/notions-hors-cours.md` | avant d'utiliser un élément hors cours : vérifier s'il y est déjà |
| Tests de l'API lancée | `docs/postman/` | avant une pull request `develop` → `release` ou `release` → `main`, et pendant la recette |
| Itérations, réunion du mercredi, jalons | `regles/organisation.md` | pour situer une tâche dans le calendrier |
| Cours de l'équipe | vault Obsidian cloné dans `../cours-epsi/`, index dans `regles/index-des-cours.md` | pour vérifier qu'un élément est vu en cours |
| Analyses déjà remises à l'équipe | PDF à la racine du dossier du sujet, hors du dépôt (chez Lyam : `MSPR2\`) : « ce qui est attendu », propositions de stack front et back, lancement et organisation | pour l'historique ; les décisions qui en restent sont dans `regles/` |

## Tenir la documentation

- **Journal** (`docs/journal.md`) : une entrée par décision, règle modifiée, fonctionnalité terminée, reprise à
  la main ou réunion du mercredi, en haut du fichier : date, ce qui a été fait ou décidé, comment, par qui, où
  le voir, et l'une de ces trois mentions :
  - **Sans IA** : un membre a tout fait, sans agent ;
  - **Aide de l'IA** : un membre a écrit ; un agent a expliqué, relu ou répondu à ses questions ;
  - **Avec IA** : un agent a écrit ; un membre a relu, et a pu modifier.

  Quand deux branches ajoutent chacune une entrée, le conflit se résout à la fusion en gardant les deux.
- **Registre des notions hors cours** (`docs/notions-hors-cours.md`) : une ligne à la première utilisation de
  chaque élément hors cours (`regles/code-autorise.md`).
- **Conception** : quand le code s'en écarte, le document de conception concerné est corrigé dans la même pull
  request.
- **Règles** : une règle ne change que selon `regles/travail-avec-ia.md`, « Changer une règle ».
- **README du dépôt et note technique (L5)** : l'explication pour un lecteur extérieur à l'équipe (installation,
  lancement, organisation du code), mise à jour avec chaque fonctionnalité.
