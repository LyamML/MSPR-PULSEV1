# PULSE V1 – Dossier de conception

Version 1.0 · 18/12/2026 · Squad PULSE

## Objet

Ce dossier formalise, avant le développement, ce que PULSE V1 doit faire et comment ses composants
collaborent. Il ne remplace pas les documents de référence : il en extrait ce dont l'équipe a besoin pour
coder, tester et expliquer l'application. En cas d'écart, les documents de référence font foi.

| Référence | Document |
| --- | --- |
| HAC-PULSE-V1 | Ordre de mission – PULSE V1 (sujet) |
| HAC-PROD-001 | Dossier de cadrage fonctionnel : objectifs, personas, parcours, règles de gestion (RG-\*) |
| HAC-TECH-001 | Dossier technique du SI existant : contraintes d'intégration |
| HAC-API-001 | Documentation de l'API d'authentification |
| HAC-BACKLOG-001 | Backlog fonctionnel initial (US-\*) |
| HAC-DATA-001 | Jeux de données fictives |
| HAC-UX-001 | Parcours et écrans de référence |
| HAC-ACC-001 | Critères d'acceptation (ACC-\*) et scénarios de recette (REC-\*) |

## Vue d'ensemble du projet

PULSE V1 se compose de trois programmes, tous développés par la Squad. Chacun a un rôle précis et ne
communique avec les autres que par des requêtes HTTP.

```mermaid
flowchart TB
    user(["Salarié ou administrateur<br/>dans son navigateur"])

    subgraph squad["Développé par la Squad"]
        front["① pulse-front<br/><b>Interface web</b><br/>React + Vite"]
        api["② pulse-api<br/><b>Back de PULSE</b><br/>Java / Spring Boot"]
        sim["③ auth-simulator<br/><b>Simulateur d'authentification</b><br/>Java / Spring Boot"]
    end

    real["Service d'authentification réel<br/>de HealthAI Coach<br/>existant, inaccessible en V1"]

    user -- "clics, saisies" --> front
    front -- "requêtes HTTP<br/>/api/v1/…" --> api
    api -- "« qui est cet utilisateur ? »<br/>contrat HAC-API-001" --> sim
    sim -. "le remplace pendant V1,<br/>même contrat" .- real

    classDef squadStyle fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    classDef external fill:#f6f8fa,stroke:#8c959f,color:#57606a,stroke-dasharray: 4 4
    classDef person fill:#ffffff,stroke:#1f2328,color:#1f2328
    class front,api,sim squadStyle
    class real external
    class user person
    style squad fill:#fafbfc,stroke:#57606a,color:#1f2328
```

| Programme | Rôle | Exemples | Ne fait jamais |
| --- | --- | --- | --- |
| ① `pulse-front` | Ce que l'utilisateur voit et utilise. | écran de connexion, liste des objectifs, bouton « Rejoindre le défi », messages d'erreur | décider seul qu'une action est autorisée : il masque des boutons, mais c'est le back qui accepte ou refuse |
| ② `pulse-api` | Le cœur de PULSE : règles métier, contrôle des droits, données. | refuser une valeur cible négative, empêcher de rejoindre deux fois un défi, interdire l'administration à un salarié, conserver préférences, objectifs, défis, participations, métriques | connaître un mot de passe ; lire directement les données du simulateur |
| ③ `auth-simulator` | Le service d'identité : il dit qui est l'utilisateur et quel est son rôle. | vérifier l'e-mail et le mot de passe d'Alex, lui remettre un jeton, dire à qui appartient un jeton, simuler une panne (503) | connaître les objectifs, défis ou préférences : il ne sait rien de PULSE |

### Pourquoi un simulateur

HealthAI Coach possède déjà un service central d'authentification, utilisé par toutes ses applications.
La Squad n'y a pas accès : elle développe donc un simulateur qui respecte exactement le même contrat
(HAC-API-001), avec les comptes de démonstration de HAC-DATA-001. Le jour où PULSE utilisera le service
réel, seule l'adresse configurée dans `pulse-api` changera ; le reste du code ne bouge pas.

### Le jeton

À la connexion, le simulateur remet un jeton (par exemple `demo-token-usr-10027`). Le front le joint à
chacune de ses requêtes, comme un badge présenté à l'entrée. Avant de répondre, le back demande au
simulateur à qui appartient ce badge : c'est ainsi qu'il sait de quel utilisateur il s'agit et ce qu'il a
le droit de faire, sans jamais faire confiance à un identifiant envoyé par le front.

### Exemple : Alex se connecte, puis consulte ses objectifs

```mermaid
sequenceDiagram
    autonumber
    actor alex as Alex
    participant front as : pulse-front
    participant api as : pulse-api
    participant sim as : auth-simulator

    alex->>front: saisit son e-mail et son mot de passe
    front->>api: POST /api/v1/auth/login
    api->>sim: POST /api/v1/auth/login
    sim-->>api: Alex Martin, USER, jeton
    api-->>front: Alex Martin, USER, jeton
    front-->>alex: tableau de bord « Bonjour Alex »
    alex->>front: ouvre « Mes objectifs »
    front->>api: GET /api/v1/me/goals avec le jeton
    api->>sim: GET /api/v1/auth/me avec le jeton
    sim-->>api: c'est Alex, rôle USER
    api->>api: recherche les objectifs d'Alex
    api-->>front: goal-001, goal-002, goal-009
    front-->>alex: liste de ses objectifs
```

Si le simulateur répond qu'il est indisponible (503), le back le signale au front, qui affiche « Service
momentanément indisponible » au lieu d'un message d'erreur technique.

### Lancement

Chaque programme est placé dans son propre conteneur Docker. Une seule commande,
`docker compose up --build -d`, démarre les trois ; l'application est alors accessible sur
`http://localhost:8080`. Le détail figure dans le document 04.

## Contenu du dossier

| Document | Contenu | Utilité avant le développement |
| --- | --- | --- |
| [01 – Cas d'utilisation](01-cas-utilisation.md) | acteurs, diagrammes de cas d'utilisation, descriptions textuelles des cas principaux | fixer le périmètre et la répartition des fonctions entre les rôles ; base de la note de prise en charge (L1) |
| [02 – Modèle du domaine](02-modele-domaine.md) | classes métier, énumérations, synthèse de progression, invariants, modèle du simulateur | partager un vocabulaire et des types communs entre le front et l'API |
| [03 – Diagrammes d'états](03-diagrammes-etats.md) | cycles de vie d'un objectif, d'une participation, d'un défi, d'un contenu ; session dans l'interface | rendre explicites les transitions autorisées : elles portent l'essentiel des règles RG-GOAL, RG-CHAL et RG-ADM |
| [04 – Architecture](04-architecture.md) | composants, découpage de l'API, zone d'authentification, organisation du dépôt, déploiement Docker, intégration continue | séparer PULSE et le simulateur, regrouper les appels d'authentification, externaliser la configuration |
| [05 – Diagrammes de séquence](05-diagrammes-sequence.md) | connexion, contrôle d'accès, adhésion à un défi, changement d'état d'un objectif, synthèse de progression | décrire l'intégration du contrat HAC-API-001 et le traitement de chaque erreur |
| [06 – Droits d'accès](06-droits-acces.md) | matrice des rôles, règles de contrôle, données sensibles | traiter en amont les conditions bloquantes de HAC-ACC-001 |
| [07 – Contrat d'API](07-contrat-api.md) | routes, corps JSON, codes d'erreur | permettre au front et à l'API d'avancer en parallèle |
| [08 – Navigation](08-navigation.md) | écrans, chemins, gardes, états à gérer | traduire HAC-UX-001 en écrans à développer |
| [09 – Traçabilité](09-tracabilite.md) | scénarios REC ↔ user stories ↔ cas d'utilisation ↔ écrans ↔ routes | préparer la recette (L6) et la démonstration |

## Éléments volontairement absents

| Élément | Raison |
| --- | --- |
| Personas, parcours, maquettes | Fournis et validés par la Direction Produit (HAC-PROD-001 §4 et §5, HAC-UX-001). Le sujet demande de ne pas les refaire (sujet §2 et §6, HAC-PROD-001 §10). Ils sont repris dans le document 01. |
| Modèle de données relationnel, spécification OpenAPI, architecture cible | Relèvent de PULSE V2. Le stockage de V1 reste simple (HAC-PROD-001 §9). |
| Diagrammes d'activités | Les parcours P1 à P6 sont linéaires ; leurs branchements sont couverts par les diagrammes d'états et de séquence. |
| Diagramme de temps | Aucune contrainte temps réel dans PULSE V1. |

## Conventions

- Texte en français ; identifiants en anglais : classes en PascalCase, attributs, méthodes et propriétés
  JSON en camelCase, comme l'impose HAC-API-001 pour les propriétés JSON.
- Les valeurs d'énumération (`ACTIVITE`, `QUOTIDIEN`, `OPEN`…) sont reprises telles quelles de
  HAC-DATA-001 : elles font partie des données de référence.
- Types du modèle : types conceptuels (`String`, `Decimal`, `Boolean`, `Date`, `Integer`) ; leur
  traduction en Java est donnée dans le document 02.
- Diagrammes en Mermaid, affichés directement par GitHub et Obsidian.

## Décisions de la Squad

Le cadrage laisse certains points à la Squad (HAC-PROD-001 §9). Les décisions ci-dessous ont été validées par
l'équipe le 18/12/2026 (journal) et les documents de ce dossier les appliquent ; une décision modifiée doit
être reportée dans les documents concernés et dans le journal des décisions.

| N° | Sujet | Décision | Référence |
| --- | --- | --- | --- |
| D-01 | Retour sur un défi quitté | Une nouvelle participation `ACTIVE` est créée ; l'ancienne reste `LEFT`. | RG-CHAL-05, note de RG-CHAL-08 |
| D-02 | Objectif suspendu | La réactivation (`SUSPENDED` → `ACTIVE`) est autorisée. | RG-GOAL-06 |
| D-03 | Sortie d'un défi | Possible seulement pour une participation `ACTIVE` sur un défi `OPEN`. | RG-CHAL-07 |
| D-04 | Participation `COMPLETED` | État présent dans les données de référence ; aucune transition automatique en V1. | RG-CHAL-06 |
| D-05 | Progression d'une participation | Consultable, non modifiable en V1 ; une nouvelle participation démarre à 0. | ACC-CHAL-08 |
| D-06 | Statut d'un défi | Fixé par l'administrateur, jamais calculé à partir de la date du jour. Création en `UPCOMING` ou `OPEN` ; transitions `UPCOMING` → `OPEN` → `CLOSED` ; un défi `CLOSED` n'est plus modifiable. | RG-ADM-03, HAC-UX-001 |
| D-07 | Unité d'un objectif | Saisie libre, avec les unités de HAC-DATA-001 proposées dans le formulaire. | RG-GOAL-02 |
| D-08 | Identifiants | Format de HAC-DATA-001 : préfixe et numéro (`goal-011`, `part-011`, `chl-007`). | HAC-DATA-001 |
| D-09 | Espace de l'administrateur | `FUNCTIONAL_ADMIN` n'a pas d'espace personnel : son parcours va de P1 à P6. | RG-AUTH-05, HAC-PROD-001 §5 |
| D-10 | Vérification du jeton | L'API PULSE appelle `GET /api/v1/auth/me` à chaque requête protégée, sans conserver de session. | HAC-API-001 |
| D-11 | Accès du front à l'API | Le front appelle `/api` sur sa propre origine ; nginx (conteneur) et le serveur de développement Vite relaient vers l'API. | HAC-TECH-001 §4.4 |
| D-12 | Conservation du jeton dans le navigateur | `sessionStorage`, effacé à la déconnexion et à la fermeture de l'onglet. | HAC-API-001 |
| D-13 | Indisponibilité du service d'authentification | Variable d'environnement du simulateur `AUTH_SIMULATOR_UNAVAILABLE=true` : toutes ses réponses passent en 503. L'arrêt du conteneur du simulateur produit le même message dans PULSE. | ACC-AUTH-07, HAC-TECH-001 §4.5 |
| D-14 | Synthèse de progression | Dernière période disponible pour l'utilisateur ; un indicateur sans donnée est renvoyé avec une valeur nulle et affiché comme état vide. | RG-PROG-03 |
| D-15 | Stockage | En mémoire. Les données de HAC-DATA-001 sont reprises dans une classe de chargement exécutée au démarrage ; les modifications sont conservées tant que l'API tourne. | HAC-PROD-001 §9, ACC-PREF-04 |

## Points techniques

Ces éléments ne figurent pas dans les cours de l'équipe. Leur statut suit les catégories de
`.agents/regles/code-autorise.md` ; les choix ont été validés par l'équipe le 18/12/2026. Un élément hors cours
retenu est expliqué dans le code et inscrit au registre des notions hors cours (`docs/notions-hors-cours.md`).

| N° | Besoin | Élément | Statut | Documents |
| --- | --- | --- | --- | --- |
| T-01 | Dates des objectifs, défis et participations | `LocalDate` | notion nécessaire ; `LocalDate` retenu plutôt que des chaînes ISO 8601 | 02 |
| T-02 | Appel de `pulse-api` vers le service d'authentification | client HTTP et délai d'attente maximal | bloqué : écrit par l'équipe | 04, 05 |
| T-03 | Lecture du jeton dans chaque requête | lecture de l'en-tête `Authorization` dans un filtre (`OncePerRequestFilter`, cours J4), qui écrit lui-même ses réponses d'erreur | notion nécessaire ; filtre retenu plutôt qu'un contrôle dans chaque contrôleur | 04, 05, 06 |
| T-04 | Indisponibilité du service | statut `503` (`HttpStatus.SERVICE_UNAVAILABLE`), imposé par HAC-API-001 | notion nécessaire | 07 |
| T-05 | Accès du front à l'API sans CORS | relais `/api` dans nginx et dans le serveur de développement Vite | notion nécessaire | 04 |
| T-06 | Images Docker et intégration continue des projets Java | phase Maven `package`, `java -jar`, image de base Java | stack connue (accord du 18/12/2026) | 04 |
| T-07 | Navigation entre les écrans | React Router | bibliothèque accordée le 18/12/2026, plutôt qu'un affichage selon un état | 08 |

## Points à signaler dans la note de prise en charge

- Le backlog cite RG-CHAL-09 et ACC-CHAL-09, absents de HAC-PROD-001 et de HAC-ACC-001. Ils sont
  interprétés comme le retour sur un défi quitté (D-01).
- La métrique `met-004` indique 2 défis actifs pour Samira Benali, alors que HAC-DATA-001 lui attribue
  trois participations `ACTIVE` (`part-002`, `part-004`, `part-010`). PULSE affiche la métrique telle
  qu'elle est fournie et calcule séparément le nombre de participations actives.
- RG-ADM-03 exige un « statut cohérent » sans définir la règle. PULSE contrôle l'ordre des dates et les
  transitions de statut, mais pas la cohérence du statut avec la date du jour (voir le point suivant).
- Le statut des défis est cohérent avec la date de référence du jeu de données (15/02/2026). Le dériver
  de la date du jour rendrait tous les défis `CLOSED` : il est donc géré par l'administrateur (D-06).
