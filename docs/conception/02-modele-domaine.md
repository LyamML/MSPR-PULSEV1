# 02 – Modèle du domaine

Sources : HAC-PROD-001 §6, HAC-DATA-001, HAC-API-001.

Ce modèle décrit les objets métier de PULSE V1 et leurs règles. Ce n'est pas un schéma de base de
données : le stockage de V1 reste en mémoire (décision D-15), et le modèle de persistance relève de V2.

## Principes

- **PULSE ne stocke aucun compte.** L'identité (`userId`, `email`, `displayName`, `role`,
  `accountStatus`) est fournie par le service d'authentification à chaque requête et n'est jamais
  recopiée. Les mots de passe n'existent que dans le simulateur.
- **Les données personnelles référencent l'utilisateur par son `userId`.** Cet identifiant est toujours
  celui du jeton ; il n'est jamais accepté dans un corps de requête ni dans un chemin d'URL.
- **Les identifiants gardent le format de HAC-DATA-001** (`goal-001`, `chl-004`…) ; les nouveaux
  éléments prolongent la numérotation (décision D-08).
- **Les changements d'état sont portés par les objets** (`suspend()`, `leave()`…). Les services
  réalisent les modifications simples (accesseurs) et les contrôles qui demandent plusieurs objets
  (défi ouvert et absence de participation active, par exemple). Accesseurs et constructeurs ne sont
  pas représentés.

## Diagramme de classes – PULSE

```mermaid
classDiagram
    direction TB

    class UserIdentity {
        <<fourni par le service d'authentification>>
        -userId : String
        -email : String
        -displayName : String
        -role : Role
        -accountStatus : AccountStatus
    }

    class Preference {
        -preferenceId : String
        -userId : String
        -priorityTheme : Category
        -notificationsEnabled : Boolean
        -reminderFrequency : ReminderFrequency
        -preferredMoment : PreferredMoment
        -challengeParticipation : Boolean
    }

    class Goal {
        -goalId : String
        -userId : String
        -category : Category
        -label : String
        -targetValue : Decimal
        -currentValue : Decimal
        -unit : String
        -status : GoalStatus
        -startDate : Date
        -endDate : Date
        +updateProgress(currentValue) void
        +suspend() void
        +reactivate() void
        +close() void
        +isEditable() Boolean
        +getCompletionRate() Integer
    }

    class Challenge {
        -challengeId : String
        -title : String
        -category : Category
        -description : String
        -startDate : Date
        -endDate : Date
        -targetValue : Decimal
        -unit : String
        -status : ChallengeStatus
        -createdBy : String
        +isJoinable() Boolean
        +isEditable() Boolean
    }

    class Participation {
        -participationId : String
        -challengeId : String
        -userId : String
        -joinedAt : Date
        -progressValue : Decimal
        -status : ParticipationStatus
        +leave() void
        +isActive() Boolean
    }

    class ProgressMetric {
        -metricId : String
        -userId : String
        -periodStart : Date
        -periodEnd : Date
        -metricType : MetricType
        -label : String
        -value : Integer
        -unit : String
    }

    class Content {
        <<SHOULD>>
        -contentId : String
        -title : String
        -type : ContentType
        -category : Category
        -status : ContentStatus
        -publishedAt : Date
        -updatedAt : Date
        -authorId : String
        +publish() void
    }

    UserIdentity "1" -- "0..1" Preference : configure
    UserIdentity "1" -- "0..*" Goal : possède
    UserIdentity "1" -- "0..*" Participation : détient
    UserIdentity "1" -- "0..*" ProgressMetric : concerne
    Challenge "1" -- "0..*" Participation : reçoit
    UserIdentity "1" -- "0..*" Challenge : crée
    UserIdentity "1" -- "0..*" Content : rédige
```

Les associations avec `UserIdentity` sont réalisées par la seule valeur de `userId` (ou `createdBy`,
`authorId`) : PULSE ne conserve aucun objet utilisateur.

## Énumérations

Les valeurs sont celles de HAC-DATA-001 et de HAC-API-001, reprises telles quelles.

| Énumération | Valeurs | Référence |
| --- | --- | --- |
| `Role` | `USER`, `FUNCTIONAL_ADMIN` | HAC-API-001 |
| `AccountStatus` | `ACTIVE`, `DISABLED` | HAC-API-001 |
| `Category` | `ACTIVITE`, `SOMMEIL`, `HYDRATATION`, `STRESS`, `NUTRITION` | RG-PREF-02 |
| `ReminderFrequency` | `QUOTIDIEN`, `HEBDOMADAIRE`, `AUCUN` | RG-PREF-03 |
| `PreferredMoment` | `MATIN`, `MIDI`, `SOIR` | RG-PREF-04 |
| `GoalStatus` | `ACTIVE`, `SUSPENDED`, `CLOSED` | RG-GOAL-04 |
| `ChallengeStatus` | `OPEN`, `UPCOMING`, `CLOSED` | RG-CHAL-01 |
| `ParticipationStatus` | `ACTIVE`, `LEFT`, `COMPLETED` | RG-CHAL-06 |
| `MetricType` | `WEEKLY_ACTIVE_DAYS`, `STREAK_DAYS`, `WELLBEING_CHECKINS`, `CHALLENGES_ACTIVE`, `GOALS_CLOSED`, `HYDRATION_DAYS` | HAC-DATA-001 |
| `ContentType` | `ARTICLE`, `FICHE`, `CONSEIL` | RG-ADM-04 |
| `ContentStatus` | `DRAFT`, `PUBLISHED` | RG-ADM-04 |

`Category` sert à la fois au thème prioritaire des préférences, aux objectifs, aux défis et aux contenus :
les cinq valeurs sont les mêmes dans tout HAC-DATA-001.

## Synthèse de progression

La synthèse n'est pas stockée : elle est calculée à chaque consultation à partir des trois sources de
RG-PROG-02.

```mermaid
classDiagram
    direction TB

    class ProgressSummary {
        <<calculé>>
        -periodStart : Date
        -periodEnd : Date
        -activeGoalCount : Integer
        -activeParticipationCount : Integer
    }
    class MetricIndicator {
        -metricType : MetricType
        -label : String
        -value : Integer
        -unit : String
    }
    class GoalProgress {
        -goalId : String
        -label : String
        -currentValue : Decimal
        -targetValue : Decimal
        -unit : String
        -completionRate : Integer
    }
    class ChallengeProgress {
        -challengeId : String
        -title : String
        -progressValue : Decimal
        -targetValue : Decimal
        -unit : String
    }

    ProgressSummary "1" *-- "6" MetricIndicator : indicators
    ProgressSummary "1" *-- "0..*" GoalProgress : activeGoals
    ProgressSummary "1" *-- "0..*" ChallengeProgress : activeChallenges
```

- La période retenue est la plus récente pour laquelle l'utilisateur a au moins une métrique (D-14).
- `indicators` contient toujours les six types de `MetricType`, dans un ordre fixe ; `value` est nul
  quand l'utilisateur n'a pas de donnée pour ce type (RG-PROG-03, ACC-PROG-05).
- `completionRate` = `currentValue` / `targetValue` × 100, arrondi à l'entier et plafonné à 100 pour
  l'affichage de la barre.
- Aucune donnée d'un autre utilisateur n'entre dans le calcul (RG-PROG-01, RG-PROG-04).

## Invariants

| Objet | Règle | Référence |
| --- | --- | --- |
| Preference | une seule par utilisateur ; modifiable seulement par son propriétaire | RG-PREF-01 |
| Preference | `priorityTheme`, `reminderFrequency`, `preferredMoment` appartiennent à leur énumération | RG-PREF-02 à 04 |
| Goal | `label`, `category`, `targetValue`, `unit` obligatoires ; `targetValue` > 0 | RG-GOAL-02 |
| Goal | créé à l'état `ACTIVE`, avec `currentValue` = 0 et `startDate` = date du jour | RG-GOAL-03 |
| Goal | `currentValue` ≥ 0 | RG-GOAL-08 |
| Goal | modifiable et progression modifiable seulement à l'état `ACTIVE` | RG-GOAL-05, RG-GOAL-07 |
| Challenge | `title`, `category`, `description`, `startDate`, `endDate`, `targetValue`, `unit`, `status` obligatoires ; `targetValue` > 0 ; `startDate` ≤ `endDate` | RG-ADM-03 |
| Challenge | rejoignable seulement à l'état `OPEN` | RG-CHAL-02 à 04 |
| Participation | au plus une participation `ACTIVE` par couple (`userId`, `challengeId`) | RG-CHAL-05 |
| Participation | créée à l'état `ACTIVE`, avec `progressValue` = 0 | RG-CHAL-06, D-05 |
| ProgressMetric | lecture seule en V1 | RG-PROG-02 |
| Content | `publishedAt` renseigné seulement à l'état `PUBLISHED` ; un `DRAFT` n'est jamais montré aux salariés | RG-ADM-04, RG-ADM-05 |

## Correspondance des types

| Type du modèle | Java | JSON | Exemple |
| --- | --- | --- | --- |
| `String` | `String` | chaîne | `"goal-001"` |
| `Decimal` | `BigDecimal` | nombre | `7.5` |
| `Integer` | `Integer` | nombre entier | `5` |
| `Boolean` | `Boolean` | booléen | `true` |
| `Date` | `LocalDate` | chaîne ISO 8601 | `"2026-02-01"` |
| énumération | `enum` | chaîne | `"ACTIVE"` |

Les types objets (`Integer`, `Boolean`) sont préférés aux types primitifs dans les DTO : un champ absent
reste nul et peut être refusé par `@NotNull`, au lieu de valoir `0` ou `false`.

Les dates sont des `LocalDate` (point T-01, retenu le 18/12/2026) : elles se comparent directement, pour
vérifier qu'une période commence avant de finir, et Spring les écrit en ISO 8601 (`"2026-02-01"`) dans le
JSON.

## Correspondance avec HAC-DATA-001

Les colonnes de HAC-DATA-001 sont reprises sous leur nom, sauf celles des préférences, nommées en
français dans le fichier :

| Colonne HAC-DATA-001 | Attribut | Transformation au chargement |
| --- | --- | --- |
| `themePrioritaire` | `priorityTheme` | aucune |
| `notifications` | `notificationsEnabled` | `1` → `true`, `0` → `false` |
| `frequenceRappel` | `reminderFrequency` | aucune |
| `momentPrefere` | `preferredMoment` | aucune |
| `participationDefis` | `challengeParticipation` | `1` → `true`, `0` → `false` |
| toutes les dates | attributs `Date` | numéro de série Excel → date ISO 8601 |

## Modèle du simulateur d'authentification

Le simulateur est un composant distinct ; PULSE n'accède jamais à ces objets (ACC-AUTH-10).

```mermaid
classDiagram
    direction TB

    class DemoAccount {
        -userId : String
        -email : String
        -password : String
        -displayName : String
        -role : Role
        -accountStatus : AccountStatus
        +isDisabled() Boolean
    }
    class AccessToken {
        -accessToken : String
        -userId : String
        -expiresAt : Instant
        +isExpired() Boolean
    }

    DemoAccount "1" -- "0..*" AccessToken : obtient
```

- Les six comptes viennent de HAC-DATA-001. Le mot de passe de démonstration ne sort jamais du
  simulateur : il n'apparaît ni dans une réponse ni dans un journal (ACC-AUTH-09).
- Un jeton est émis à chaque connexion réussie, valable `expiresIn` = 3600 secondes ; un jeton inconnu
  ou expiré donne `401 AUTH_INVALID_TOKEN` sur `/me`.
- Le format du jeton est libre (exemple du contrat : `demo-token-usr-10027`) ; PULSE le traite comme une
  valeur opaque.
- Le simulateur a ses propres énumérations `Role` et `AccountStatus`, aux mêmes valeurs que celles de PULSE :
  les deux projets ne partagent aucun code (04, « Le simulateur, un service externe »).
