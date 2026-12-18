# 03 – Diagrammes d'états

Sources : HAC-PROD-001 §6 (RG-GOAL, RG-CHAL, RG-ADM), HAC-ACC-001, décisions D-01 à D-06.

Notation : `événement [garde] / action`. Les transitions internes, qui ne changent pas l'état, sont
inscrites dans la case de l'état. Une action refusée par l'état courant ne modifie rien et
renvoie `422` (règle métier refusée), sauf mention contraire.

## Objectif (`Goal`)

```mermaid
stateDiagram-v2
    ACTIVE : ACTIVE
    [*] --> ACTIVE : create [champs valides et targetValue > 0] / currentValue = 0
    ACTIVE : update [champs valides]
    ACTIVE : updateProgress(value) [value ≥ 0]
    ACTIVE --> SUSPENDED : suspend
    SUSPENDED --> ACTIVE : reactivate
    ACTIVE --> CLOSED : close
    SUSPENDED --> CLOSED : close
```

| Action | `ACTIVE` | `SUSPENDED` | `CLOSED` | Référence |
| --- | --- | --- | --- | --- |
| Consulter | oui | oui | oui | RG-GOAL-06, RG-GOAL-07 |
| Modifier libellé, catégorie, cible, unité | oui | non | non | RG-GOAL-05, RG-GOAL-07 |
| Mettre à jour la progression | oui | non | non | RG-GOAL-05, RG-GOAL-08 |
| Suspendre | oui | non | non | RG-GOAL-05 |
| Réactiver | non | oui | non | RG-GOAL-06, D-02 |
| Clôturer | oui | oui | non | RG-GOAL-05, RG-GOAL-06 |

Une valeur de progression négative est une saisie invalide (`400`), quel que soit l'état. L'état
`CLOSED` est définitif.

## Participation à un défi (`Participation`)

```mermaid
stateDiagram-v2
    direction LR
    [*] --> ACTIVE : join [défi OPEN et aucune participation ACTIVE] / progressValue = 0, joinedAt = date du jour
    ACTIVE --> LEFT : leave [défi OPEN]
    ACTIVE --> COMPLETED : fin du défi [objectif atteint], non déclenchée en V1
```

| Action | `ACTIVE` | `LEFT` | `COMPLETED` | Référence |
| --- | --- | --- | --- | --- |
| Consulter sa participation et sa progression | oui | oui | oui | RG-CHAL-08, ACC-CHAL-08 |
| Quitter le défi | oui, si le défi est `OPEN` | non | non | RG-CHAL-07, D-03 |

- Rejoindre un défi dont on a une participation `ACTIVE` est refusé avec `409` (doublon,
  ACC-CHAL-05) ; rejoindre un défi qui n'est pas `OPEN` est refusé avec `422` (RG-CHAL-03, ACC-CHAL-06).
- `LEFT` est définitif pour une participation : revenir sur le défi crée une **nouvelle** participation
  `ACTIVE` (D-01). L'historique reste ainsi lisible et la règle « une seule participation active »
  s'applique sans exception.
- La transition vers `COMPLETED` n'est pas déclenchée par PULSE V1 : cet état n'existe que dans les
  données de référence (`part-007`, `part-008`) (D-04).
- Le passage d'un défi à `CLOSED` ne modifie pas ses participations.

## Défi (`Challenge`)

Le statut est choisi par l'administrateur ; il n'est jamais calculé à partir de la date du jour (D-06).

```mermaid
stateDiagram-v2
    direction LR
    UPCOMING : UPCOMING
    OPEN : OPEN
    [*] --> UPCOMING : create [champs valides]
    [*] --> OPEN : create [champs valides]
    UPCOMING : update [champs valides]
    OPEN : update [champs valides]
    UPCOMING --> OPEN : update [status = OPEN]
    OPEN --> CLOSED : update [status = CLOSED]
```

| Action | `UPCOMING` | `OPEN` | `CLOSED` | Référence |
| --- | --- | --- | --- | --- |
| Consulter (salarié et administrateur) | oui | oui | oui | RG-CHAL-03, RG-CHAL-04 |
| Rejoindre (salarié) | non | oui | non | RG-CHAL-02 à 04 |
| Modifier les champs (administrateur) | oui | oui | non | RG-ADM-03, HAC-UX-001 |
| Passer à `OPEN` (administrateur) | oui | — | non | D-06 |
| Passer à `CLOSED` (administrateur) | non | oui | — | D-06 |

Dans l'écran d'administration, un défi `CLOSED` ne propose que l'action « Consulter » (HAC-UX-001).

## Contenu (`Content`) – SHOULD

```mermaid
stateDiagram-v2
    direction LR
    DRAFT : DRAFT
    PUBLISHED : PUBLISHED
    [*] --> DRAFT : create [champs valides]
    DRAFT : update / updatedAt = date du jour
    DRAFT --> PUBLISHED : publish / publishedAt = date du jour
    PUBLISHED : update / updatedAt = date du jour
```

Un contenu `DRAFT` n'est visible que dans l'administration (RG-ADM-05). Un contenu publié reste
modifiable, comme `cnt-002` dans les données de référence.

## Session dans l'interface web

Ce diagramme décrit le comportement attendu du front pour la connexion et la fin de session
(UC01, UC02, ACC-AUTH-16).

```mermaid
stateDiagram-v2
    direction LR
    state "Non connecté" as NonConnecte
    state "Connexion en cours" as ConnexionEnCours
    state "Connecté" as Connecte
    [*] --> NonConnecte
    NonConnecte --> ConnexionEnCours : submit [champs renseignés]
    ConnexionEnCours --> Connecte : réponse 200 / conserver le jeton, ouvrir l'espace du rôle
    ConnexionEnCours --> NonConnecte : réponse 400, 401, 403 ou 503 / afficher le message correspondant
    Connecte --> NonConnecte : logout / effacer le jeton
    Connecte --> NonConnecte : réponse 401 ou 403 AUTH_ACCOUNT_DISABLED de l'API / effacer le jeton, afficher le message correspondant
    Connecte : réponse 403 ACCESS_DENIED de l'API / afficher « Droits insuffisants »
    Connecte : réponse 503 de l'API / afficher « Service indisponible »
```

Une indisponibilité du service d'authentification pendant la session (`503`) n'efface pas le jeton :
l'utilisateur peut réessayer sans se reconnecter.
