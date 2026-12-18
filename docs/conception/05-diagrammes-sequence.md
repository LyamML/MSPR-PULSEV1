# 05 – Diagrammes de séquence

Sources : HAC-API-001 §4 à §8, HAC-TECH-001 §4.5, HAC-ACC-001, documents 03 et 04 de ce dossier.

Notation : flèche pleine = appel synchrone ; flèche pointillée = retour ; flèche terminée par une croix =
exception levée. Les exceptions métier sont converties en réponse HTTP par le gestionnaire d'erreurs
centralisé de `pulse-api` ; les codes et messages correspondants sont listés dans le document 07.

## S1 – Connexion (UC01)

Références : REC-01 à REC-04, REC-11, ACC-AUTH-03 à 08, ACC-AUTH-12, ACC-AUTH-16, RG-AUTH-06.

```mermaid
sequenceDiagram
    autonumber
    actor user as Utilisateur
    participant front as : pulse-front
    participant controller as : AuthController
    participant service as : AuthService
    participant client as : HttpAuthServiceClient
    participant sim as : auth-simulator

    user->>front: saisit e-mail et mot de passe
    alt un champ est vide
        front-->>user: champ signalé obligatoire
    else champs renseignés
        front->>controller: POST /api/v1/auth/login {email, password}
        controller->>service: login(email, password)
        service->>client: login(email, password)
        client->>sim: POST /api/v1/auth/login
        alt 200
            sim-->>client: identité, rôle, jeton
            client->>client: contrôle de la réponse
            client-->>service: AuthLoginResult
            service-->>controller: AuthLoginResult
            controller-->>front: 200 identité et jeton
            front->>front: conserve le jeton
            front-->>user: espace du rôle
        else 400, 401 ou 403
            sim-->>client: {code, message}
            client--xservice: exception selon le code
            service--xcontroller: exception propagée
            controller-->>front: même statut et code
            front-->>user: message adapté
        else 503, absence de réponse ou réponse non conforme
            client--xservice: AuthUnavailableException
            service--xcontroller: exception propagée
            controller-->>front: 503 AUTH_SERVICE_UNAVAILABLE
            front-->>user: « Service momentanément indisponible »
        end
    end
```

- Le mot de passe ne transite que dans le corps de la requête : il n'est ni conservé, ni journalisé, ni
  renvoyé (ACC-SEC-02, condition bloquante).
- La réponse de `pulse-api` ne contient que ce dont le front a besoin : `displayName`, `role`,
  `accessToken`, `tokenType`, `expiresIn`.
- Une réponse `200` dont le compte est `DISABLED` est traitée comme un refus (`403
  AUTH_ACCOUNT_DISABLED`) ; une réponse `200` incomplète ou dont le rôle est inconnu est non conforme
  (`503`).

## S2 – Contrôle d'accès à une route protégée

Cas représenté : un salarié appelle directement une route d'administration, sans passer par l'interface
(REC-12). Le même contrôle précède toutes les routes protégées. Références : ACC-AUTH-13 à 15,
ACC-ADM-01, ACC-ADM-02, ACC-SEC-04.

```mermaid
sequenceDiagram
    autonumber
    actor user as Salarié (USER)
    participant access as : AccessControl
    participant service as : AuthService
    participant client as : HttpAuthServiceClient
    participant sim as : auth-simulator
    participant controller as : AdminChallengeController

    user->>access: GET /api/v1/admin/challenges<br/>Authorization: Bearer jeton
    alt jeton absent
        access-->>user: 401 AUTH_INVALID_TOKEN
    else jeton présent
        access->>service: identify(accessToken)
        service->>client: me(accessToken)
        client->>sim: GET /api/v1/auth/me
        alt 200
            sim-->>client: identité et rôle
            client-->>service: AuthIdentity
            alt accountStatus = DISABLED
                service--xaccess: AuthAccountDisabledException
                access-->>user: 403 AUTH_ACCOUNT_DISABLED
            else compte ACTIVE
                service-->>access: CurrentUser
                alt rôle exigé par la route = rôle de l'utilisateur
                    access->>controller: requête et CurrentUser
                    controller-->>user: 200 liste des défis
                else rôle insuffisant
                    access-->>user: 403 ACCESS_DENIED
                end
            end
        else 401
            sim-->>client: AUTH_INVALID_TOKEN
            client--xservice: AuthInvalidTokenException
            service--xaccess: exception propagée
            access-->>user: 401 AUTH_INVALID_TOKEN
        else 403
            sim-->>client: AUTH_ACCOUNT_DISABLED
            client--xservice: AuthAccountDisabledException
            service--xaccess: exception propagée
            access-->>user: 403 AUTH_ACCOUNT_DISABLED
        else 503, absence de réponse ou réponse non conforme
            client--xservice: AuthUnavailableException
            service--xaccess: exception propagée
            access-->>user: 503 AUTH_SERVICE_UNAVAILABLE
        end
    end
```

- Le rôle exigé dépend du préfixe de la route : `/api/v1/me/…` → `USER`, `/api/v1/admin/…` →
  `FUNCTIONAL_ADMIN`, `/api/v1/challenges` → l'un ou l'autre (voir 06).
- Le contrôleur reçoit l'identité vérifiée (`CurrentUser`) ; il n'utilise jamais un identifiant
  d'utilisateur fourni par le client (ACC-PREF-06, ACC-GOAL-09, ACC-PROG-03).

## S3 – Rejoindre un défi (UC15)

Références : REC-08, REC-09, ACC-CHAL-03 à 06, RG-CHAL-02 à 05.

```mermaid
sequenceDiagram
    autonumber
    actor user as Salarié
    participant front as : pulse-front
    participant controller as : ParticipationController
    participant service as : ParticipationService
    participant challenges as : ChallengeRepository
    participant participations as : ParticipationRepository

    user->>front: « Rejoindre le défi »
    front->>controller: POST /api/v1/me/participations<br/>{challengeId}
    Note over front,controller: contrôle d'accès (S2)
    controller->>service: join(userId, challengeId)
    service->>challenges: findById(challengeId)
    alt défi inexistant
        challenges-->>service: Optional vide
        service--xcontroller: ChallengeNotFoundException
        controller-->>front: 404 CHALLENGE_NOT_FOUND
    else défi trouvé
        challenges-->>service: challenge
        alt challenge.isJoinable() = false
            service--xcontroller: ChallengeNotJoinableException
            controller-->>front: 422 CHALLENGE_NOT_JOINABLE
            front-->>user: « Défi non ouvert »
        else défi OPEN
            service->>participations: findActive(userId, challengeId)
            alt participation ACTIVE existante
                participations-->>service: participation
                service--xcontroller: DuplicateParticipationException
                controller-->>front: 409 PARTICIPATION_ALREADY_ACTIVE
                front-->>user: « Déjà inscrit »
            else aucune participation ACTIVE
                participations-->>service: Optional vide
                service->>service: nouvelle participation ACTIVE
                service->>participations: save(participation)
                participations-->>service: participation
                service-->>controller: participation
                controller-->>front: 201 Created + Location
                front-->>user: « Défi rejoint »
            end
        end
    end
```

Le bouton n'est affiché que pour un défi `OPEN` sans participation active, mais l'API refait tous les
contrôles : un appel direct ou un double clic ne crée jamais de doublon (ACC-AUTH-15, ACC-CHAL-05).

## S4 – Changer l'état d'un objectif (UC10, UC11, UC12)

Cas représenté : suspension. La réactivation et la clôture suivent la même séquence avec
`reactivate()` et `close()`. Références : REC-07, ACC-GOAL-06, ACC-GOAL-07, ACC-GOAL-09, RG-GOAL-05 à 07.

```mermaid
sequenceDiagram
    autonumber
    actor user as Salarié
    participant front as : pulse-front
    participant controller as : GoalController
    participant service as : GoalService
    participant repository as : GoalRepository
    participant goal as goal : Goal

    user->>front: « Suspendre », confirme
    front->>controller: PUT /api/v1/me/goals/{goalId}/status<br/>{status: SUSPENDED}
    Note over front,controller: contrôle d'accès (S2)
    controller->>service: changeStatus(userId, goalId, SUSPENDED)
    service->>repository: findById(goalId)
    repository-->>service: Optional
    alt objectif absent ou goal.userId ≠ userId
        service--xcontroller: GoalNotFoundException
        controller-->>front: 404 GOAL_NOT_FOUND
    else objectif de l'utilisateur
        service->>goal: suspend()
        alt état ACTIVE
            goal->>goal: status = SUSPENDED
            service->>repository: save(goal)
            service-->>controller: goal
            controller-->>front: 200 GoalResponse
            front-->>user: objectif « Suspendu »
        else état SUSPENDED ou CLOSED
            goal--xservice: InvalidGoalTransitionException
            service--xcontroller: exception propagée
            controller-->>front: 422 GOAL_INVALID_TRANSITION
            front-->>user: « Action impossible dans cet état »
        end
    end
```

Un objectif appartenant à un autre utilisateur donne la même réponse qu'un objectif inexistant : la
réponse ne permet pas de deviner les identifiants des autres salariés.

## S5 – Consulter sa progression (UC18)

Références : REC-10, ACC-PROG-01 à 05, RG-PROG-01 à 04, décision D-14.

```mermaid
sequenceDiagram
    autonumber
    actor user as Salarié
    participant front as : pulse-front
    participant controller as : ProgressController
    participant service as : ProgressService
    participant metrics as : ProgressMetricRepository
    participant goals as : GoalRepository
    participant participations as : ParticipationRepository
    participant challenges as : ChallengeRepository

    user->>front: ouvre « Ma progression »
    front->>controller: GET /api/v1/me/progress
    Note over front,controller: contrôle d'accès (S2)
    controller->>service: getSummary(userId)
    service->>metrics: findByUserId(userId)
    metrics-->>service: métriques
    service->>service: dernière période,<br/>six indicateurs
    service->>goals: findByUserId(userId)
    goals-->>service: objectifs
    service->>service: objectifs ACTIVE,<br/>taux d'avancement
    service->>participations: findByUserId(userId)
    participations-->>service: participations
    loop pour chaque participation ACTIVE
        service->>challenges: findById(challengeId)
        challenges-->>service: défi
    end
    service-->>controller: ProgressSummary
    controller-->>front: 200 ProgressSummaryResponse
    front-->>user: synthèse, états vides
```

Aucune requête de cette séquence ne lit les données d'un autre utilisateur : chaque recherche est filtrée
par le `userId` du jeton.
