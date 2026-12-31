# 04 – Architecture

Sources : HAC-TECH-001 §4 et §5, HAC-API-001 (contraintes côté client), HAC-ACC-001 (ACC-AUTH-10, 11,
ACC-QUAL-01, 02), consigne de conteneurisation et d'intégration continue simple.

## Vue des composants

```mermaid
flowchart TB
    navigateur["Navigateur<br/>ordinateur, tablette, smartphone"]

    subgraph pulse["PULSE V1"]
        front["pulse-front<br/>React + Vite, servi par nginx"]
        subgraph api["pulse-api – Spring Boot"]
            controllers["Contrôleurs REST"]
            services["Services métier"]
            repositories["Repositories en mémoire"]
            authzone["Zone d'authentification<br/>appels au service, contrôle du jeton et du rôle"]
        end
    end

    subgraph simulateur["auth-simulator – Spring Boot"]
        authapi["/api/v1/auth/login<br/>/api/v1/auth/me"]
        accounts["Comptes de démonstration<br/>et jetons émis"]
    end

    navigateur -- "HTTPS en cible, HTTP en local" --> front
    front -- "/api/v1/… JSON" --> controllers
    controllers --> authzone
    controllers --> services
    services --> repositories
    authzone -- "HTTP JSON, contrat HAC-API-001" --> authapi
    authapi --> accounts
```

| Composant | Responsabilité | Ne fait pas |
| --- | --- | --- |
| `pulse-front` | écrans, navigation, saisie et premiers contrôles de formulaire, affichage des erreurs | aucune règle de sécurité ni règle métier décisive ; aucun appel direct au service d'authentification |
| `pulse-api` | API REST de PULSE, règles de gestion, contrôle d'accès, données personnelles en mémoire | ne stocke aucun compte ni mot de passe ; ne lit jamais les données du simulateur autrement que par HTTP |
| zone d'authentification de `pulse-api` | seul endroit qui appelle le service d'authentification ; contrôle des réponses ; traduction des erreurs du contrat | aucune logique métier |
| `auth-simulator` | implémentation de démonstration du contrat HAC-API-001 : comptes HAC-DATA-001, jetons, cas 200, 400, 401, 403, 503 | ne connaît rien de PULSE |

### Choix structurants

- **Le front passe toujours par `pulse-api`**, y compris pour la connexion. L'URL du service
  d'authentification reste ainsi côté serveur et configurable (ACC-AUTH-11), tous les appels sont
  regroupés dans une seule zone (ACC-QUAL-02) et leurs réponses sont contrôlées avant usage (ACC-SEC-05).
- **Le jeton émis par le service d'authentification est relayé tel quel.** Le front le joint à chaque
  requête (`Authorization: Bearer`) ; `pulse-api` le fait vérifier par `GET /api/v1/auth/me` à chaque
  requête protégée (D-10). Aucune session n'est conservée côté serveur, conformément au caractère sans
  état d'une API REST.
- **La zone d'authentification dépend d'une interface** (`AuthServiceClient`), selon le principe
  d'inversion des dépendances : remplacer le simulateur par le service réel ne change que
  l'implémentation et la configuration, pas la logique métier (HAC-API-001).
- **Le simulateur est une application distincte, traitée comme un service externe.** Le sujet ne l'impose
  pas (vérification du 18/12/2026, journal) : il exige un appel HTTP par le contrat sans accès aux données
  internes du simulateur (ACC-AUTH-10, condition bloquante), une URL configurable, un code identifiable et un
  503 reproductible. Deux applications rendent ces exigences démontrables : les comptes et les mots de passe
  de démonstration vivent dans un autre processus, que `pulse-api` ne peut joindre que par HTTP ; le
  simulateur passe en mode indisponible pendant que PULSE tourne (REC-04) ; le remplacer par le service réel
  ne demande que de changer `AUTH_SERVICE_URL`. C'est aussi la lecture de HAC-TECH-001, dont le schéma place
  le simulateur hors de PULSE, relié en REST. Les règles qui en découlent sont détaillées dans « Le
  simulateur, un service externe ».
- **Chaque fonctionnalité suit les trois couches** contrôleur → service → repository, avec des DTO en
  `record`, une injection par constructeur et une gestion centralisée des erreurs.

## Découpage de `pulse-api`

```mermaid
classDiagram
    direction TB

    class GoalController {
        <<RestController>>
        -goalService : GoalService
        +findMyGoals(currentUser) List~GoalResponse~
        +findMyGoal(currentUser, goalId) GoalResponse
        +createGoal(currentUser, request) GoalResponse
        +updateGoal(currentUser, goalId, request) GoalResponse
        +updateProgress(currentUser, goalId, request) GoalResponse
        +changeStatus(currentUser, goalId, request) GoalResponse
    }
    class GoalService {
        <<Service>>
        -goalRepository : GoalRepository
        +findByOwner(userId) List~Goal~
        +findOwnedGoal(userId, goalId) Goal
        +create(userId, request) Goal
        +update(userId, goalId, request) Goal
        +updateProgress(userId, goalId, request) Goal
        +changeStatus(userId, goalId, request) Goal
    }
    class GoalRepository {
        <<Repository>>
        -goals : Map~String, Goal~
        +findAll() List~Goal~
        +findById(goalId) Optional~Goal~
        +findByUserId(userId) List~Goal~
        +save(goal) Goal
    }
    class GoalRequest {
        <<record>>
        label : String
        category : Category
        targetValue : BigDecimal
        unit : String
    }
    class GoalResponse {
        <<record>>
        goalId : String
        label : String
        category : Category
        targetValue : BigDecimal
        currentValue : BigDecimal
        unit : String
        status : GoalStatus
        startDate : LocalDate
        endDate : LocalDate
        completionRate : Integer
        +from(goal) GoalResponse
    }
    class CurrentUser {
        <<record>>
        userId : String
        displayName : String
        role : Role
    }

    GoalController --> GoalService
    GoalService --> GoalRepository
    GoalController ..> GoalRequest
    GoalController ..> GoalResponse
    GoalController ..> CurrentUser
```

Ce découpage, montré pour les objectifs, est le même pour les préférences, les défis, les participations,
la progression et l'administration. `findOwnedGoal` cherche l'objectif par identifiant **et** par
propriétaire : un objectif d'un autre utilisateur est traité comme inexistant (`404`), sans révéler qu'il
existe (ACC-GOAL-09).

## Zone d'authentification

```mermaid
classDiagram
    direction TB

    class AuthController {
        <<RestController>>
        +login(request) LoginResponse
        +me(currentUser) CurrentUserResponse
    }
    class AuthService {
        <<Service>>
        -authServiceClient : AuthServiceClient
        +login(email, password) AuthLoginResult
        +identify(accessToken) CurrentUser
        +requireRole(currentUser, role) void
    }
    class AuthServiceClient {
        <<interface>>
        +login(email, password) AuthLoginResult
        +me(accessToken) AuthIdentity
    }
    class HttpAuthServiceClient {
        -baseUrl : String
        +login(email, password) AuthLoginResult
        +me(accessToken) AuthIdentity
    }
    class AccessControl {
        +checkAccess(accessToken, requiredRole) CurrentUser
    }
    class AuthBadRequestException
    class AuthInvalidCredentialsException
    class AuthAccountDisabledException
    class AuthInvalidTokenException
    class AuthUnavailableException
    class InsufficientRightsException

    AuthController --> AuthService
    AccessControl --> AuthService
    AuthService --> AuthServiceClient
    HttpAuthServiceClient ..|> AuthServiceClient
    AuthService ..> AuthBadRequestException
    AuthService ..> AuthInvalidCredentialsException
    AuthService ..> AuthAccountDisabledException
    AuthService ..> AuthInvalidTokenException
    AuthService ..> AuthUnavailableException
    AuthService ..> InsufficientRightsException
```

| Élément | Rôle |
| --- | --- |
| `AuthLoginResult`, `AuthIdentity` | `record` portant la réponse du service : identité et rôle, plus le jeton et sa durée pour la connexion |
| `AuthServiceClient` | contrat d'accès au service d'authentification, indépendant de la technique d'appel |
| `HttpAuthServiceClient` | appels HTTP vers l'URL configurée ; contrôle du code HTTP et de la présence des champs attendus ; toute réponse imprévue ou absence de réponse devient `AuthUnavailableException` |
| `AuthService` | traduction des résultats en identité (`CurrentUser`) ou en exception métier ; vérification du rôle |
| `AccessControl` | contrôle exécuté avant chaque contrôleur protégé : lit le jeton, obtient l'identité par `AuthService.identify`, vérifie le rôle exigé par la route ; jeton absent ou refusé → `401`, rôle insuffisant → `403` |
| exceptions | exceptions métier sans référence à HTTP, converties en réponses par le gestionnaire d'erreurs centralisé (voir 07) |

`AccessControl` est réalisé par un filtre (`OncePerRequestFilter`, cours J4 ; point T-03, retenu le
18/12/2026), qui couvre toutes les routes protégées sauf la connexion. Ses exceptions n'atteignent pas le
gestionnaire `@RestControllerAdvice`, qui ne couvre que les contrôleurs : le filtre écrit donc lui-même la
réponse d'erreur, au même format. Il répond `401` si le jeton est absent ou refusé, `503` si le service est
indisponible, `403` sur toute route `/api/v1/admin/**` quand le rôle n'est pas `FUNCTIONAL_ADMIN` ; sinon, il
range l'identité dans la requête, où les contrôleurs la lisent. Tout le contrôle des droits tient ainsi en un
seul endroit.

La technique d'appel HTTP vers le simulateur est écrite par l'équipe (point T-02) ; ce dossier n'en fixe que
les responsabilités.

## Le simulateur, un service externe

`auth-simulator` se comporte comme le service d'une autre équipe : `pulse-api` n'en connaît que la
documentation du contrat (HAC-API-001, reprise en 07), jamais le code.

| Règle | Concrètement |
| --- | --- |
| Aucun code partagé | deux projets Maven sans dépendance l'un vers l'autre ni module commun (ACC-QUAL-01). Les éléments du contrat existent dans chacun : `Role`, `AccountStatus` et les corps des réponses ont une version dans le simulateur et une dans `pulse-api`, écrite d'après le contrat et non d'après les classes du simulateur. |
| Un seul point de contact | seuls `HttpAuthServiceClient` et la propriété qui lit `AUTH_SERVICE_URL` savent où se trouve le service (ACC-AUTH-11, ACC-QUAL-02). Le reste de la zone d'authentification dépend de `AuthServiceClient` ; les autres packages ne reçoivent qu'un `CurrentUser`. |
| Aucune hypothèse sur l'intérieur du service | le jeton est une valeur opaque ; chaque réponse est contrôlée avant usage, et une réponse imprévue devient `AuthUnavailableException` ; un compte `DISABLED` est refusé même dans une réponse `200` (ACC-SEC-05, 07). |
| Un simulateur qui ignore PULSE | il ne contient que les comptes, les jetons et le mode indisponible ; ses erreurs suivent le format du contrat, pas celui de `pulse-api` (07). |
| Deux vies séparées | un conteneur, un port et un démarrage chacun. `pulse-api` n'appelle pas le service à son démarrage : elle démarre même si le simulateur est arrêté, et le simulateur peut passer en mode indisponible pendant que PULSE tourne (D-13, REC-04). |
| Remplacement sans code | brancher le service réel revient à changer la valeur de `AUTH_SERVICE_URL` ; le dossier `auth-simulator/` ne sert plus (HAC-API-001 §11). |
| Tests | les services métier reçoivent un `userId` et se testent sans le service. `AuthService` dépend de `AuthServiceClient` : le tester avec JUnit demande une fausse implémentation de l'interface dans `src/test`, que la règle « sans simulation » (`.agents/regles/stack-et-perimetre.md`, « Tests ») ne prévoit pas. Question ouverte, à trancher à trois (journal du 18/12/2026) ; d'ici là, la connexion et ses erreurs sont couvertes par Postman. |

Externe ne veut pas dire dans un autre dépôt : ACC-QUAL-01 parle « du dépôt », et le livrable L3 décrit le
lancement de PULSE et du simulateur depuis ce dépôt. Un seul dépôt, donc, avec deux dossiers qui ne se
connaissent pas.

## Organisation du dépôt

```text
MSPR-PULSEV1/
├── pulse-front/                React + Vite
│   ├── src/
│   │   ├── api/                appels à pulse-api, ajout du jeton, traitement des erreurs
│   │   ├── components/         éléments réutilisables : barre de navigation, badge de statut, barre de progression, état vide, message d'erreur
│   │   ├── pages/              un écran par route (voir 08)
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── Dockerfile
│   └── package.json
├── pulse-api/                  Spring Boot – PULSE, client du service d'authentification
│   ├── src/main/java/fr/epsi/pulse/
│   │   ├── auth/               zone d'authentification : seul package qui sait qu'un service externe existe
│   │   │   ├── AuthServiceClient.java       interface : login et me, ce dont PULSE a besoin du service
│   │   │   ├── HttpAuthServiceClient.java   seule classe qui connaît l'URL et le JSON du contrat (écrite par l'équipe, T-02)
│   │   │   ├── AuthLoginResult.java         ce que PULSE garde d'une connexion
│   │   │   ├── AuthIdentity.java            ce que PULSE garde de /me
│   │   │   ├── Role.java, AccountStatus.java   énumérations de PULSE, écrites d'après le contrat
│   │   │   ├── AuthService.java             traduit les résultats en CurrentUser ou en exception
│   │   │   ├── CurrentUser.java             identité de l'utilisateur connecté, lue par les contrôleurs
│   │   │   ├── AccessControl.java           filtre : jeton → AuthService.identify à chaque requête protégée
│   │   │   ├── AuthController.java          routes de connexion de PULSE, avec leurs DTO
│   │   │   └── Auth…Exception.java          erreurs du contrat et droits insuffisants, sans référence à HTTP
│   │   ├── preference/         ce package et les suivants ne voient de l'authentification que CurrentUser
│   │   ├── goal/
│   │   ├── challenge/
│   │   ├── participation/
│   │   ├── progress/
│   │   ├── admin/
│   │   ├── content/            SHOULD
│   │   └── common/             gestion des erreurs, chargement des données de démonstration
│   ├── src/main/resources/application.properties   adresse du service lue dans AUTH_SERVICE_URL
│   ├── src/test/java/fr/epsi/pulse/                 tests JUnit des services ; aucun ne lance le simulateur
│   ├── Dockerfile
│   └── pom.xml                 aucune dépendance vers auth-simulator
├── auth-simulator/             Spring Boot – simulateur HAC-API-001, traité comme un service externe
│   ├── src/main/java/fr/epsi/authsimulator/
│   │   ├── (contrôleur)        POST /api/v1/auth/login et GET /api/v1/auth/me, rien d'autre
│   │   ├── (service)           vérifie les identifiants, émet et vérifie les jetons, applique le mode indisponible
│   │   ├── (dépôts)            en mémoire : les six comptes de HAC-DATA-001 et les jetons émis
│   │   ├── DemoAccount.java, AccessToken.java   modèle du simulateur (02), invisible pour PULSE
│   │   ├── Role.java, AccountStatus.java        ses propres énumérations
│   │   └── (erreurs)           corps { code, message } du contrat
│   ├── src/main/resources/application.properties   port 8082, AUTH_SIMULATOR_UNAVAILABLE
│   ├── src/test/java/fr/epsi/authsimulator/         tests JUnit de son service
│   ├── Dockerfile
│   └── pom.xml                 aucune dépendance vers pulse-api
├── docs/
│   ├── conception/             ce dossier ; 07 reprend le contrat, seul lien entre les deux projets
│   ├── postman/                collection de tests de l'API lancée : PULSE et simulateur
│   ├── journal.md              décisions et travaux, les plus récents en haut
│   └── notions-hors-cours.md   registre des éléments hors cours utilisés
├── .agents/                    consignes des agents : regles/ et documentation/
├── .claude/settings.json       réglages de Claude Code (commandes bloquées, pas de mention dans les commits)
├── .codex/rules/pulse.rules    commandes bloquées pour Codex
├── .githooks/commit-msg        efface les lignes Co-authored-by des messages de commit
├── .github/workflows/ci.yml
├── AGENTS.md                   entrée des agents (Codex, et Claude Code par CLAUDE.md)
├── CLAUDE.md                   une ligne : @AGENTS.md
├── compose.yaml
├── .env.example
└── README.md
```

Les deux codes Java sont des projets Maven indépendants : aucun ne dépend de l'autre (ACC-QUAL-01 ; règles
dans « Le simulateur, un service externe »). Dans le simulateur, les noms entre parenthèses se fixent à
l'écriture du code.

## Déploiement local

```mermaid
flowchart LR
    poste["Poste de développement<br/>navigateur, Postman"]

    subgraph compose["Docker Compose – compose.yaml"]
        front["pulse-front<br/>nginx:1.26<br/>port 8080 → 80"]
        api["pulse-api<br/>port 8081<br/>AUTH_SERVICE_URL"]
        sim["auth-simulator<br/>port 8082<br/>AUTH_SIMULATOR_UNAVAILABLE"]
    end

    poste -- "http://localhost:8080" --> front
    poste -. "Postman : http://localhost:8081" .-> api
    poste -. "Postman : http://localhost:8082" .-> sim
    front -- "/api → http://pulse-api:8081" --> api
    api -- "http://auth-simulator:8082" --> sim
```

| Paramètre | Composant | Source | Valeur locale |
| --- | --- | --- | --- |
| URL du service d'authentification | `pulse-api` | variable `AUTH_SERVICE_URL` | `http://auth-simulator:8082` dans Compose, `http://localhost:8082` hors Docker |
| Port HTTP | `pulse-api` | `application.properties` | `8081` |
| Port HTTP | `auth-simulator` | `application.properties` | `8082` |
| Mode indisponible | `auth-simulator` | variable `AUTH_SIMULATOR_UNAVAILABLE` | `false` ; `true` pour la recette REC-04 |
| Relais `/api` | `pulse-front` | configuration nginx (conteneur), configuration Vite (développement) | `http://pulse-api:8081`, `http://localhost:8081` |

- Lancement complet : `docker compose up --build -d`, puis l'application sur `http://localhost:8080`.
- Aucune valeur secrète n'est nécessaire en V1. Le fichier `.env.example` liste les variables sans
  valeur réelle ; un `.env` local n'est jamais versionné.
- Le relais `/api` de nginx et le serveur de développement Vite évitent une configuration CORS dans
  `pulse-api` (décision D-11 ; leur configuration est une notion hors cours, point T-05).

## Intégration continue

```mermaid
flowchart LR
    push["push ou pull request<br/>sur main, release ou develop"] --> checkout["Récupération du dépôt"]
    checkout --> java["pulse-api et auth-simulator<br/>compilation et tests (mvnw package)"]
    checkout --> front["pulse-front<br/>compilation (npm run build)"]
    java --> ok{"Succès ?"}
    front --> ok
    ok -- "oui" --> merge["Fusion autorisée<br/>après revue"]
    ok -- "non" --> blocked["Fusion bloquée<br/>par la protection de branche"]
```

- Le workflow GitHub Actions compile les trois composants et exécute les tests JUnit des deux projets Java :
  une erreur de compilation ou un test en échec fait échouer la vérification.
- Il ne construit aucune image Docker (décision du 23/12/2026, journal) : les images se construisent sur le
  poste avec `docker compose up --build -d`, à lancer avant chaque démo et avant de fusionner une modification
  d'un Dockerfile ou du `compose.yaml`.
- Les règles de protection de `main`, `release` et `develop` imposent une pull request, une revue et une
  vérification réussie avant toute fusion.
- Les images Java sont construites avec la phase Maven `package` et lancées par `java -jar` sur une image
  de base officielle (point T-06, accordé le 18/12/2026).
