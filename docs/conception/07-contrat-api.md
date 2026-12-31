# 07 – Contrat d'API de PULSE V1

Sources : HAC-API-001, HAC-ACC-001, documents 02, 03 et 06 de ce dossier.

Ce contrat sert de référence commune au front et à l'API pendant le développement de V1. La
formalisation OpenAPI relève de PULSE V2.

## Conventions

- Préfixe : `/api/v1`. Corps en JSON UTF-8, propriétés en camelCase, dates au format ISO 8601
  (`2026-02-01`), montants décimaux en nombres JSON (`7.5`).
- Authentification : en-tête `Authorization: Bearer <accessToken>` sur toutes les routes sauf
  `POST /api/v1/auth/login`.
- Données personnelles sous `/api/v1/me/…` : le propriétaire est toujours l'utilisateur du jeton.
- Modification : `PUT` avec la représentation complète des champs modifiables ; changement d'état par
  `PUT …/status`.
- Création : `201 Created` avec l'en-tête `Location` et l'élément créé dans le corps.
- `400` : requête invalide, quel que soit l'état des données (champ manquant, valeur hors énumération,
  nombre négatif, dates incohérentes).
- `422` : requête valide refusée par l'état courant (objectif clôturé, défi non ouvert…).

### Format des erreurs

Toutes les erreurs de `pulse-api` suivent le format ProblemDetail. Celles du catalogue plus bas ont en plus
une propriété `code` stable, que le front utilise pour choisir son message :

```json
{
  "title": "Règle métier non respectée",
  "status": 422,
  "detail": "Ce défi n'est pas ouvert aux inscriptions.",
  "code": "CHALLENGE_NOT_JOINABLE"
}
```

Erreur de validation, avec le détail par champ :

```json
{
  "title": "Requête invalide",
  "status": 400,
  "detail": "Certains champs sont invalides.",
  "code": "VALIDATION_ERROR",
  "errors": {
    "targetValue": "La valeur cible doit être strictement positive."
  }
}
```

Un corps absent ou illisible (JSON mal écrit) donne la même réponse, sans `errors` : Spring n'a pas pu lire
les champs.

Les erreurs d'appel que Spring traite lui-même (`404` adresse inconnue, `405` méthode HTTP non prévue, `415`
format du corps non accepté) gardent son texte en anglais et n'ont pas de `code`. Elles signalent une erreur
de programmation, pas une action de l'utilisateur : le front affiche alors un message général.

Dans les erreurs du catalogue, `detail` est rédigé pour l'utilisateur : il ne contient jamais de nom de
classe, de trace, de chemin de fichier ni de valeur de configuration.

## Authentification

### `POST /api/v1/auth/login`

Requête :

```json
{ "email": "alex.martin@demo.healthaicoach.fr", "password": "DemoPassword!" }
```

Réponse `200` :

```json
{
  "displayName": "Alex Martin",
  "role": "USER",
  "accessToken": "demo-token-usr-10027",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

Erreurs : `400 VALIDATION_ERROR`, `400 AUTH_BAD_REQUEST`, `401 AUTH_INVALID_CREDENTIALS`,
`403 AUTH_ACCOUNT_DISABLED`, `503 AUTH_SERVICE_UNAVAILABLE`. Un champ absent ou vide est refusé par la
validation de `pulse-api` (`400 VALIDATION_ERROR`) sans appeler le service ; `400 AUTH_BAD_REQUEST`
reprend un refus du service lui-même.

### `GET /api/v1/auth/me`

Réponse `200` : `{ "displayName": "Alex Martin", "role": "USER" }`. Le front l'appelle au chargement de
l'application lorsqu'un jeton est conservé, pour rétablir le contexte de l'utilisateur.

Erreurs : `401 AUTH_INVALID_TOKEN`, `403 AUTH_ACCOUNT_DISABLED`, `503 AUTH_SERVICE_UNAVAILABLE`.

### Traduction des réponses du service d'authentification

| Réponse du service | Exception dans `pulse-api` | Réponse de `pulse-api` | Message affiché par le front |
| --- | --- | --- | --- |
| `/login` 400 | `AuthBadRequestException` | `400 AUTH_BAD_REQUEST` | « Vérifiez votre adresse e-mail et votre mot de passe. » |
| `/login` 401 | `AuthInvalidCredentialsException` | `401 AUTH_INVALID_CREDENTIALS` | « Adresse e-mail ou mot de passe incorrect. » |
| `/login` 403, `/me` 403, ou réponse 200 avec un compte `DISABLED` | `AuthAccountDisabledException` | `403 AUTH_ACCOUNT_DISABLED` | « Votre compte est désactivé : la connexion à PULSE n'est pas possible. » |
| `/me` 401 | `AuthInvalidTokenException` | `401 AUTH_INVALID_TOKEN` | « Votre session a expiré. Reconnectez-vous. » |
| 503, absence de réponse, délai dépassé, code imprévu, corps illisible, champ manquant, rôle inconnu | `AuthUnavailableException` | `503 AUTH_SERVICE_UNAVAILABLE` | « Le service de connexion est momentanément indisponible. Réessayez dans quelques instants. » |

## Préférences

| Méthode et chemin | Corps | Succès | Erreurs |
| --- | --- | --- | --- |
| `GET /api/v1/me/preferences` | — | `200` préférences | `404 PREFERENCE_NOT_FOUND` |
| `PUT /api/v1/me/preferences` | préférences | `200` préférences | `400 VALIDATION_ERROR`, `404 PREFERENCE_NOT_FOUND` |

```json
{
  "priorityTheme": "ACTIVITE",
  "notificationsEnabled": true,
  "reminderFrequency": "QUOTIDIEN",
  "preferredMoment": "MATIN",
  "challengeParticipation": true
}
```

Les cinq champs sont obligatoires ; les valeurs d'énumération sont celles de RG-PREF-02 à 04.

## Objectifs

| Méthode et chemin | Corps | Succès | Erreurs |
| --- | --- | --- | --- |
| `GET /api/v1/me/goals` | — | `200` liste | — |
| `GET /api/v1/me/goals/{goalId}` | — | `200` objectif | `404 GOAL_NOT_FOUND` |
| `POST /api/v1/me/goals` | `label`, `category`, `targetValue`, `unit` | `201` objectif | `400 VALIDATION_ERROR` |
| `PUT /api/v1/me/goals/{goalId}` | `label`, `category`, `targetValue`, `unit` | `200` objectif | `400 VALIDATION_ERROR`, `404 GOAL_NOT_FOUND`, `422 GOAL_NOT_EDITABLE` |
| `PUT /api/v1/me/goals/{goalId}/progress` | `currentValue` | `200` objectif | `400 VALIDATION_ERROR`, `404 GOAL_NOT_FOUND`, `422 GOAL_NOT_EDITABLE` |
| `PUT /api/v1/me/goals/{goalId}/status` | `status` : `ACTIVE`, `SUSPENDED` ou `CLOSED` | `200` objectif | `400 VALIDATION_ERROR`, `404 GOAL_NOT_FOUND`, `422 GOAL_INVALID_TRANSITION` |

Représentation d'un objectif :

```json
{
  "goalId": "goal-001",
  "label": "Atteindre 8000 pas par jour",
  "category": "ACTIVITE",
  "targetValue": 8000,
  "currentValue": 6250,
  "unit": "pas/jour",
  "status": "ACTIVE",
  "startDate": "2026-01-05",
  "endDate": "2026-03-31",
  "completionRate": 78
}
```

Un objectif créé dans PULSE a `currentValue` = 0, `startDate` = date du jour et `endDate` = `null`.

## Défis – consultation

| Méthode et chemin | Succès | Erreurs |
| --- | --- | --- |
| `GET /api/v1/challenges` | `200` liste : `challengeId`, `title`, `category`, `startDate`, `endDate`, `targetValue`, `unit`, `status` | — |
| `GET /api/v1/challenges/{challengeId}` | `200` détail | `404 CHALLENGE_NOT_FOUND` |

Détail d'un défi, vu par l'utilisateur connecté :

```json
{
  "challengeId": "chl-001",
  "title": "10 000 pas ensemble",
  "category": "ACTIVITE",
  "description": "Atteindre 10 000 pas par jour pendant la période du défi",
  "startDate": "2026-02-01",
  "endDate": "2026-02-28",
  "targetValue": 10000,
  "unit": "pas/jour",
  "status": "OPEN",
  "joinable": false,
  "myParticipation": {
    "participationId": "part-001",
    "status": "ACTIVE",
    "progressValue": 7800
  }
}
```

`joinable` vaut `true` seulement si le défi est `OPEN` et que l'utilisateur n'y a pas de participation
active. `myParticipation` est la participation active, ou à défaut la plus récente ; `null` si
l'utilisateur n'a jamais participé. Pour un administrateur, `joinable` vaut `false` et
`myParticipation` vaut `null`.

## Participations

| Méthode et chemin | Corps | Succès | Erreurs |
| --- | --- | --- | --- |
| `GET /api/v1/me/participations` | — | `200` liste | — |
| `POST /api/v1/me/participations` | `challengeId` | `201` participation | `400 VALIDATION_ERROR`, `404 CHALLENGE_NOT_FOUND`, `409 PARTICIPATION_ALREADY_ACTIVE`, `422 CHALLENGE_NOT_JOINABLE` |
| `PUT /api/v1/me/participations/{participationId}/status` | `status` : `LEFT` | `200` participation | `400 VALIDATION_ERROR`, `404 PARTICIPATION_NOT_FOUND`, `422 PARTICIPATION_NOT_LEAVABLE` |

```json
{
  "participationId": "part-001",
  "challengeId": "chl-001",
  "challengeTitle": "10 000 pas ensemble",
  "joinedAt": "2026-02-01",
  "progressValue": 7800,
  "targetValue": 10000,
  "unit": "pas/jour",
  "status": "ACTIVE"
}
```

## Progression

`GET /api/v1/me/progress` → `200`, sans erreur propre. Exemple pour Alex Martin :

```json
{
  "periodStart": "2026-02-09",
  "periodEnd": "2026-02-15",
  "activeGoalCount": 2,
  "activeParticipationCount": 1,
  "indicators": [
    { "metricType": "WEEKLY_ACTIVE_DAYS", "label": "Jours avec activité enregistrée", "value": 5, "unit": "jours" },
    { "metricType": "STREAK_DAYS", "label": "Série de suivi en cours", "value": 4, "unit": "jours" },
    { "metricType": "WELLBEING_CHECKINS", "label": "Check-ins bien-être complétés", "value": null, "unit": "check-ins" },
    { "metricType": "CHALLENGES_ACTIVE", "label": "Défis collectifs actifs", "value": null, "unit": "défis" },
    { "metricType": "GOALS_CLOSED", "label": "Objectifs clôturés", "value": null, "unit": "objectif" },
    { "metricType": "HYDRATION_DAYS", "label": "Jours ayant atteint l'objectif hydratation", "value": null, "unit": "jours" }
  ],
  "activeGoals": [
    { "goalId": "goal-001", "label": "Atteindre 8000 pas par jour", "currentValue": 6250, "targetValue": 8000, "unit": "pas/jour", "completionRate": 78 },
    { "goalId": "goal-002", "label": "Dormir au moins 7 h 30 par nuit", "currentValue": 7.1, "targetValue": 7.5, "unit": "h/nuit", "completionRate": 95 }
  ],
  "activeChallenges": [
    { "challengeId": "chl-001", "title": "10 000 pas ensemble", "progressValue": 7800, "targetValue": 10000, "unit": "pas/jour" }
  ]
}
```

Les libellés et unités des indicateurs sans donnée viennent d'une table fixe, identique aux libellés de
HAC-DATA-001. Si l'utilisateur n'a aucune métrique, `periodStart` et `periodEnd` valent `null`.

## Administration

| Méthode et chemin | Corps | Succès | Erreurs |
| --- | --- | --- | --- |
| `GET /api/v1/admin/challenges` | — | `200` liste complète | — |
| `GET /api/v1/admin/challenges/{challengeId}` | — | `200` défi | `404 CHALLENGE_NOT_FOUND` |
| `POST /api/v1/admin/challenges` | défi | `201` défi | `400 VALIDATION_ERROR` |
| `PUT /api/v1/admin/challenges/{challengeId}` | défi | `200` défi | `400 VALIDATION_ERROR`, `404 CHALLENGE_NOT_FOUND`, `422 CHALLENGE_NOT_EDITABLE`, `422 CHALLENGE_INVALID_TRANSITION` |
| `GET /api/v1/admin/contents` (SHOULD) | — | `200` liste | — |
| `POST /api/v1/admin/contents` (SHOULD) | `title`, `type`, `category` | `201` contenu `DRAFT` | `400 VALIDATION_ERROR` |
| `PUT /api/v1/admin/contents/{contentId}` (SHOULD) | `title`, `type`, `category` | `200` contenu | `400 VALIDATION_ERROR`, `404 CONTENT_NOT_FOUND` |
| `PUT /api/v1/admin/contents/{contentId}/status` (SHOULD) | `status` : `PUBLISHED` | `200` contenu | `400 VALIDATION_ERROR`, `404 CONTENT_NOT_FOUND`, `422 CONTENT_INVALID_TRANSITION` |

Corps d'un défi en création ou en modification :

```json
{
  "title": "Défi hydratation 7 jours",
  "category": "HYDRATATION",
  "description": "Boire au moins 1,8 L d'eau par jour pendant 7 jours",
  "startDate": "2026-02-10",
  "endDate": "2026-02-16",
  "targetValue": 1.8,
  "unit": "L/jour",
  "status": "OPEN"
}
```

Contrôles : tous les champs obligatoires ; `targetValue` > 0 ; `startDate` ≤ `endDate` ; statut `UPCOMING`
ou `OPEN` à la création (`400` sinon) ; transitions et modification selon le document 03 (`422`).
Le créateur (`createdBy`) est l'administrateur du jeton. Aucune réponse d'administration ne contient de
participation ni de donnée personnelle.

## Catalogue des erreurs

| Code | Statut | Exception | Message affiché |
| --- | --- | --- | --- |
| `VALIDATION_ERROR` | 400 | `MethodArgumentNotValidException`, valeur illisible | « Certains champs sont invalides. » et le message de chaque champ |
| `AUTH_BAD_REQUEST` | 400 | `AuthBadRequestException` | « Vérifiez votre adresse e-mail et votre mot de passe. » |
| `AUTH_INVALID_CREDENTIALS` | 401 | `AuthInvalidCredentialsException` | « Adresse e-mail ou mot de passe incorrect. » |
| `AUTH_INVALID_TOKEN` | 401 | `AuthInvalidTokenException` | « Votre session a expiré. Reconnectez-vous. » |
| `AUTH_ACCOUNT_DISABLED` | 403 | `AuthAccountDisabledException` | « Votre compte est désactivé : la connexion à PULSE n'est pas possible. » |
| `ACCESS_DENIED` | 403 | `InsufficientRightsException` | « Droits insuffisants : cette fonction n'est pas accessible avec votre profil. » |
| `PREFERENCE_NOT_FOUND` | 404 | `PreferenceNotFoundException` | « Aucune préférence enregistrée. » |
| `GOAL_NOT_FOUND` | 404 | `GoalNotFoundException` | « Cet objectif est introuvable. » |
| `CHALLENGE_NOT_FOUND` | 404 | `ChallengeNotFoundException` | « Ce défi est introuvable. » |
| `PARTICIPATION_NOT_FOUND` | 404 | `ParticipationNotFoundException` | « Cette participation est introuvable. » |
| `CONTENT_NOT_FOUND` | 404 | `ContentNotFoundException` | « Ce contenu est introuvable. » |
| `PARTICIPATION_ALREADY_ACTIVE` | 409 | `DuplicateParticipationException` | « Vous participez déjà à ce défi. » |
| `GOAL_NOT_EDITABLE` | 422 | `GoalNotEditableException` | « Seul un objectif actif peut être modifié. » |
| `GOAL_INVALID_TRANSITION` | 422 | `InvalidGoalTransitionException` | « Cette action n'est pas possible pour un objectif dans cet état. » |
| `CHALLENGE_NOT_JOINABLE` | 422 | `ChallengeNotJoinableException` | « Ce défi n'est pas ouvert aux inscriptions. » |
| `PARTICIPATION_NOT_LEAVABLE` | 422 | `ParticipationNotLeavableException` | « Vous ne pouvez plus quitter ce défi. » |
| `CHALLENGE_NOT_EDITABLE` | 422 | `ChallengeNotEditableException` | « Un défi clôturé ne peut plus être modifié. » |
| `CHALLENGE_INVALID_TRANSITION` | 422 | `InvalidChallengeTransitionException` | « Ce changement de statut n'est pas autorisé. » |
| `CONTENT_INVALID_TRANSITION` | 422 | `InvalidContentTransitionException` | « Ce contenu est déjà publié. » |
| `AUTH_SERVICE_UNAVAILABLE` | 503 | `AuthUnavailableException` | « Le service de connexion est momentanément indisponible. Réessayez dans quelques instants. » |
| `INTERNAL_ERROR` | 500 | toute autre exception | « Une erreur inattendue est survenue. Réessayez plus tard. » |

## Simulateur d'authentification

Le simulateur respecte HAC-API-001 sans écart : mêmes chemins, mêmes corps, mêmes codes. Ses erreurs
suivent le format du contrat, `{ "code": "…", "message": "…" }`, et non le format ProblemDetail de
`pulse-api`. Précisions de comportement :

| Situation | Réponse |
| --- | --- |
| Corps absent ou illisible, champ manquant, champ vide | `400 AUTH_BAD_REQUEST`, au format du contrat |
| Adresse inconnue, ou mot de passe incorrect | `401 AUTH_INVALID_CREDENTIALS`, même message dans les deux cas |
| Identifiants corrects d'un compte `DISABLED` | `403 AUTH_ACCOUNT_DISABLED` |
| Mode indisponible activé (`AUTH_SIMULATOR_UNAVAILABLE=true`) | `503 AUTH_SERVICE_UNAVAILABLE` sur `/login` et `/me` |
| `/me` sans en-tête, avec un jeton inconnu ou expiré | `401 AUTH_INVALID_TOKEN` |
| `/me` avec un jeton valide | `200` identité, sans jeton ni mot de passe |
