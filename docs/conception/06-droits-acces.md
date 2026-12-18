# 06 – Droits d'accès et confidentialité

Sources : HAC-PROD-001 §6 (RG-AUTH, RG-CONF, RG-ADM-06), HAC-ACC-001 (ACC-AUTH, ACC-SEC, conditions
bloquantes §12), HAC-API-001 §8.

## Matrice des droits

| Fonction | Route de `pulse-api` | Non connecté | `USER` | `FUNCTIONAL_ADMIN` |
| --- | --- | --- | --- | --- |
| Se connecter | `POST /api/v1/auth/login` | autorisé | autorisé | autorisé |
| Lire son identité | `GET /api/v1/auth/me` | 401 | autorisé | autorisé |
| Préférences | `/api/v1/me/preferences` | 401 | les siennes | 403 |
| Objectifs | `/api/v1/me/goals/…` | 401 | les siens | 403 |
| Consulter les défis | `/api/v1/challenges/…` | 401 | autorisé | autorisé |
| Participations | `/api/v1/me/participations/…` | 401 | les siennes | 403 |
| Progression | `/api/v1/me/progress` | 401 | la sienne | 403 |
| Administrer les défis | `/api/v1/admin/challenges/…` | 401 | 403 | autorisé |
| Administrer les contenus (SHOULD) | `/api/v1/admin/contents/…` | 401 | 403 | autorisé |

L'entreprise cliente n'a aucun accès à PULSE V1 : ni compte, ni écran, ni indicateur, même agrégé
(RG-CONF-02, ACC-GEN-07).

L'administrateur fonctionnel n'a pas d'espace personnel (D-09) : les routes `/api/v1/me/…` lui sont
refusées, et aucune route d'administration ne donne accès aux objectifs, préférences, participations ou
métriques des salariés (RG-AUTH-05, RG-ADM-06).

## Règles de contrôle

| N° | Règle | Mise en œuvre | Référence |
| --- | --- | --- | --- |
| C-01 | Toute route autre que la connexion exige un jeton valide. | `AccessControl` appelle `/me` ; jeton absent, inconnu ou expiré → `401`. | ACC-AUTH-08, ACC-SEC-04 |
| C-02 | Le rôle est vérifié par l'API, à chaque requête. | Préfixe `/me` → `USER` ; préfixe `/admin` → `FUNCTIONAL_ADMIN` ; sinon `403`. | ACC-AUTH-13 à 15, ACC-ADM-02 |
| C-03 | L'identité vient du jeton, jamais du client. | Aucun `userId` dans les chemins ni dans les corps de requête ; les services reçoivent `currentUser.userId`. | ACC-PREF-06, ACC-GOAL-09, ACC-PROG-03 |
| C-04 | Un élément d'un autre utilisateur est traité comme inexistant. | Recherche par identifiant **et** par propriétaire → `404`. | ACC-GOAL-09, OWASP A01 |
| C-05 | Un compte désactivé n'accède à rien. | `403` à la connexion ; `accountStatus = DISABLED` retourné par `/me` → `403`. | RG-AUTH-02, ACC-AUTH-06 |
| C-06 | L'interface masque les actions non autorisées, sans s'y substituer. | Menus et boutons selon le rôle et l'état ; l'API refait tous les contrôles. | ACC-AUTH-15, ACC-ADM-02 |
| C-07 | Une indisponibilité n'est jamais présentée comme un refus d'identifiants. | Code et message distincts : `503 AUTH_SERVICE_UNAVAILABLE`. | RG-AUTH-06, ACC-SEC-06 |
| C-08 | Aucune réponse d'erreur ne contient de détail technique. | Gestionnaire d'erreurs centralisé ; erreur imprévue → `500 INTERNAL_ERROR` avec un message générique. | ACC-GEN-06, ACC-SEC-07 |
| C-09 | Les entrées sont validées par l'API. | Validation des DTO, valeurs d'énumération, bornes numériques et dates ; `400` avec le détail par champ. | ACC-SEC-03 |

## Données sensibles

| Donnée | Où elle peut se trouver | Où elle ne doit jamais se trouver |
| --- | --- | --- |
| Mot de passe de démonstration | simulateur (comptes chargés au démarrage) ; corps de la requête de connexion | réponse d'API, écran, journal, `sessionStorage`, dépôt hors données de démonstration |
| Jeton d'accès | réponse de connexion ; `sessionStorage` du navigateur ; en-tête `Authorization` | journal, URL, message d'erreur |
| Identité (`email`, `displayName`) | réponse de `/me` ; en-tête de l'interface | journal, réponse d'une route d'administration |
| Données personnelles (préférences, objectifs, participations, métriques) | réponses adressées à leur propriétaire : routes `/api/v1/me/…` et champ `myParticipation` du détail d'un défi | toute autre réponse, journal, écran d'un autre utilisateur |

## Journalisation

- Contenu autorisé : méthode HTTP, chemin, code de réponse, durée, code d'erreur.
- Contenu interdit : mot de passe, jeton, en-tête `Authorization`, corps des requêtes, identité de
  l'utilisateur, données personnelles.
- Une erreur imprévue est journalisée côté serveur avec sa cause technique ; la réponse au client reste
  générique.

## Conditions bloquantes couvertes

| Condition bloquante (HAC-ACC-001 §12) | Règles de ce dossier |
| --- | --- |
| Un `USER` accède à l'administration | C-01, C-02, C-06 ; séquence S2 |
| L'application lit directement les données du simulateur | architecture (04) : appels HTTP seulement, codes séparés |
| Mot de passe ou information individuelle exposé (réponse, écran, journal) | C-08 ; tableaux « Données sensibles » et « Journalisation » |
| Une erreur d'authentification provoque une rupture incontrôlée | C-07, C-08 ; séquences S1 et S2 ; catalogue d'erreurs (07) |
| Démonstration avec des données réelles | données exclusivement issues de HAC-DATA-001 |
