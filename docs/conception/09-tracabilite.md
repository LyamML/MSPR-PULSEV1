# 09 – Traçabilité

Sources : HAC-BACKLOG-001, HAC-ACC-001 §11 (scénarios REC), HAC-DATA-001, documents 01 à 08.

Ce document relie chaque exigence à sa conception et à sa vérification. Il sert de base au dossier de
recette (L6) et à la préparation de la démonstration.

## Scénarios de recette

Comptes de démonstration : adresses `@demo.healthaicoach.fr`, mots de passe de HAC-DATA-001.

| REC | Scénario | Compte et données | US | UC | Écran | Route de `pulse-api` | Résultat attendu | Conception |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| REC-01 | Connexion d'un salarié | `alex.martin` | US-AUTH-01 | UC01, UC03 | `/login` → `/` | `POST /auth/login` | `200` ; tableau de bord « Bonjour Alex » | S1 |
| REC-02 | Mauvais mot de passe, adresse connue ou inconnue | `alex.martin` avec un mot de passe erroné ; adresse inexistante | US-AUTH-02 | UC01 | `/login` | `POST /auth/login` | `401 AUTH_INVALID_CREDENTIALS` ; même message dans les deux cas | S1, 07 |
| REC-03 | Compte désactivé | `thomas.roy` | US-AUTH-01, US-AUTH-02 | UC01 | `/login` | `POST /auth/login` | `403 AUTH_ACCOUNT_DISABLED` ; message dédié, aucune ouverture de session | S1, 07 |
| REC-04 | Service d'authentification indisponible | simulateur relancé avec `AUTH_SIMULATOR_UNAVAILABLE=true` | US-AUTH-02 | UC01 | `/login` | `POST /auth/login` | `503 AUTH_SERVICE_UNAVAILABLE` ; message distinct d'un refus d'identifiants | S1, D-13 |
| REC-05 | Lecture de l'identité avec le jeton | jeton obtenu par REC-01 | US-AUTH-01 | UC01 | — (Postman) | `GET /auth/me` ; simulateur `GET /api/v1/auth/me` | `200` identité, sans mot de passe ; jeton modifié → `401 AUTH_INVALID_TOKEN` | S2 |
| REC-06 | Consulter et modifier ses préférences | `alex.martin`, `pref-001` | US-PREF-01, US-PREF-02 | UC04, UC05 | `/preferences` | `GET`, `PUT /me/preferences` | valeurs initiales de `pref-001` ; modification conservée après rafraîchissement ; valeur hors liste → `400` | 07 |
| REC-07 | Créer un objectif, le retrouver, changer sa progression ou son état | `alex.martin` | US-GOAL-01 à 04 | UC06 à UC11 | `/goals` | `POST /me/goals`, `PUT /me/goals/{id}/progress`, `PUT /me/goals/{id}/status` | objectif créé `ACTIVE` ; cible ≤ 0 → `400` ; progression mise à jour ; suspension puis clôture ; modification d'un objectif clôturé → `422` | 03, S4 |
| REC-08 | Rejoindre un défi ouvert | `alex.martin` : `chl-002` (retour après `part-006` quittée) ou `chl-005` ; `chl-001` déjà rejoint | US-CHAL-01 à 04 | UC13 à UC16 | `/challenges/:id` | `POST /me/participations` | `201` ; « Défi rejoint » ; participation visible ; nouvelle tentative sur `chl-001` → `409` | 03, S3 |
| REC-09 | Rejoindre un défi clôturé | `alex.martin`, `chl-004` | US-CHAL-02, US-CHAL-03 | UC14, UC15 | `/challenges/chl-004` | `POST /me/participations` | bouton absent ; appel direct → `422 CHALLENGE_NOT_JOINABLE` | 03, S3 |
| REC-10 | Synthèse de progression | `alex.martin`, `met-001`, `met-002` | US-PROG-01, US-PROG-02 | UC18 | `/progress` | `GET /me/progress` | semaine du 9 au 15 février ; 5 jours actifs, série de 4 jours, 2 objectifs actifs, 1 défi actif ; état vide pour les check-ins et l'hydratation ; aucun classement | 02, S5 |
| REC-11 | Accès de l'administrateur | `lea.bernard` | US-AUTH-03, US-ADM-01 | UC01, UC19 | `/login` → `/admin` | `POST /auth/login`, `GET /admin/challenges` | espace d'administration ; liste `chl-001` à `chl-006` | S1, 06 |
| REC-12 | Accès direct d'un salarié à l'administration | jeton d'`alex.martin` | US-AUTH-03 | — | `/admin` ; Postman | `GET /admin/challenges`, `POST /admin/challenges` | page « Droits insuffisants » ; API `403 ACCESS_DENIED` ; aucune donnée modifiée | S2, 06 |
| REC-13 | Créer ou modifier un défi, puis le consulter | `lea.bernard` | US-ADM-02, US-ADM-03 | UC20, UC21 | `/admin/challenges/…` | `POST`, `PUT`, `GET /admin/challenges…` | `201` ou `200` ; défi visible dans l'administration et dans la liste des salariés ; champ manquant → `400` ; défi `CLOSED` non modifiable → `422` | 03, UC20 |

Les chemins sont abrégés : `/auth/…`, `/me/…` et `/admin/…` désignent `/api/v1/auth/…`,
`/api/v1/me/…` et `/api/v1/admin/…`.

Les résultats attendus correspondent aux données de référence. REC-06 à REC-08 modifient les données
d'Alex en mémoire (après REC-08, il a deux participations actives) : REC-10 se joue avant eux, ou après
un redémarrage de `pulse-api`, qui rétablit les données de référence.

## Couverture du backlog

| User story | Cas d'utilisation | Critères d'acceptation | Recette |
| --- | --- | --- | --- |
| US-AUTH-01 | UC01, UC03 | ACC-AUTH-03, 06, 08, 12 | REC-01, REC-03, REC-05 |
| US-AUTH-02 | UC01 | ACC-AUTH-04, 05, 07, 16 · ACC-SEC-06, 07 | REC-02, REC-03, REC-04 |
| US-AUTH-03 | UC01, UC19 | ACC-AUTH-13, 14, 15 · ACC-ADM-01, 02 | REC-11, REC-12 |
| US-PREF-01 | UC04 | ACC-PREF-01, 02, 06 | REC-06 |
| US-PREF-02 | UC05 | ACC-PREF-03 à 06 | REC-06 |
| US-GOAL-01 | UC06 | ACC-GOAL-01, 09 | REC-07 |
| US-GOAL-02 | UC07 | ACC-GOAL-02, 03, 04 | REC-07 |
| US-GOAL-03 | UC08, UC09 | ACC-GOAL-05, 08, 09 | REC-07 |
| US-GOAL-04 | UC10, UC11, UC12 | ACC-GOAL-06, 07 | REC-07 |
| US-CHAL-01 | UC13 | ACC-CHAL-01, 02 | REC-08 |
| US-CHAL-02 | UC14 | ACC-CHAL-01, 02, 06 | REC-08, REC-09 |
| US-CHAL-03 | UC15 | ACC-CHAL-03 à 06 | REC-08, REC-09 |
| US-CHAL-04 | UC16 | ACC-CHAL-08 | REC-08 |
| US-CHAL-05 | UC17 | ACC-CHAL-07 | à ajouter : Alex quitte `chl-001` (`part-001`) |
| US-PROG-01 | UC18 | ACC-PROG-01 à 04 | REC-10 |
| US-PROG-02 | UC18 | ACC-PROG-05 | REC-10 |
| US-ADM-01 | UC19 | ACC-ADM-01, 02, 03 | REC-11 |
| US-ADM-02 | UC20 | ACC-ADM-04, 05 | REC-13 |
| US-ADM-03 | UC21 | ACC-ADM-04, 05, 06 | REC-13 |
| US-ADM-04 (SHOULD) | UC22 | ACC-ADM-07 | à ajouter si la fonction est livrée |

Les critères qui ne dépendent d'aucune user story sont couverts par l'architecture et les règles de
sécurité : ACC-GEN-01 à 07 (04, 06), ACC-AUTH-01, 02, 09 à 11 (04, 07), ACC-SEC-01 à 05 (06, 07),
ACC-QUAL-01 à 03 (04, 09).
