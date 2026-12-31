# Stack, architecture et périmètre

## Stack retenue (18/12/2026)

| Composant | Technologie | Rôle |
| --- | --- | --- |
| `pulse-front` | React + Vite en JavaScript (TypeScript, absent de la stack connue, se demanderait), React Router, servi par nginx dans son conteneur | écrans |
| `pulse-api` | Java 21, Spring Boot 4.2.0, Maven (wrapper `mvnw`) | règles métier, contrôle des droits, données |
| `auth-simulator` | Java 21, Spring Boot 4.2.0, Maven (wrapper `mvnw`) | contrat HAC-API-001 avec les comptes de démonstration |
| Lancement | Docker, `compose.yaml` : `docker compose up --build -d` | une image par composant |
| CI | GitHub Actions, à chaque push et pull request vers `develop`, `release` et `main` | compile les projets et exécute leurs tests, sans Docker |
| Tests | JUnit 5 (services) ; Postman (API lancée) | voir « Tests » |
| Agents | Claude Code et Codex, lancés à la racine du dépôt, où leurs réglages sont lus | voir `AGENTS.md` |

## Architecture

Le détail est dans la conception (`docs/conception/04-architecture.md`). Ce qui doit toujours tenir :

- `pulse-api` et `auth-simulator` sont deux codes séparés (ACC-QUAL-01). `pulse-api` ne parle au simulateur
  que par HTTP, jamais par ses données (ACC-AUTH-10).
- Le simulateur est traité comme un service externe : deux projets Maven sans dépendance l'un vers l'autre ni
  module commun ; chacun a ses propres classes pour le contrat (conception 04, « Le simulateur, un service
  externe »).
- Tous les appels au service d'authentification sont regroupés dans le package `auth` de `pulse-api`,
  derrière l'interface `AuthServiceClient` (ACC-QUAL-02).
- L'adresse du service est configurable par la variable d'environnement `AUTH_SERVICE_URL` (ACC-AUTH-11).
- Les règles métier et le contrôle des droits vivent dans `pulse-api` ; le front affiche ce que l'API
  autorise.
- Un seul filtre de `pulse-api` vérifie le jeton par `GET /me` à chaque requête protégée et refuse les routes
  `/api/v1/admin/**` à tout rôle autre que `FUNCTIONAL_ADMIN` (D-10, T-03).
- Stockage en mémoire : dépôts du cours J3, données HAC-DATA-001 chargées au démarrage (D-15).
- Le front appelle `/api` sur sa propre adresse ; nginx et Vite relaient vers l'API (D-11).

## Principes SOLID

Décision du 18/12/2026 : le code suit en priorité les principes SOLID du cours Java J2. Ils guident le
découpage du code Java ; pour les composants React, seule la responsabilité unique s'applique.

| Principe | Dans PULSE |
| --- | --- |
| **S** — responsabilité unique | une classe, un rôle : le contrôleur traite la requête HTTP, le service les règles métier, le dépôt les données, le mapper la conversion entre entité et DTO ; un composant React affiche un écran ou une partie d'écran |
| **O** — ouvert / fermé | quand un même choix revient à plusieurs endroits, un nouveau cas s'ajoute par une nouvelle classe plutôt que par une condition de plus dans le code existant (Strategy + Factory, cours J2) |
| **L** — substitution de Liskov | toute implémentation d'une interface respecte le contrat de cette interface : une autre implémentation de `AuthServiceClient` se branche sans changer les services qui l'utilisent |
| **I** — ségrégation des interfaces | une interface courte, taillée pour un besoin : `AuthServiceClient` ne déclare que `login` et `me` |
| **D** — inversion des dépendances | une classe reçoit ses dépendances par son constructeur, dans un attribut `private final` (forme du cours) ; le code métier dépend de `AuthServiceClient`, jamais de la classe qui fait l'appel HTTP |

SOLID n'ajoute pas de couche que le cours ne montre pas : une interface se crée quand plusieurs
implémentations existent ou qu'une frontière est à protéger, comme le service d'authentification. Le principe
qui guide un bloc est annoncé avec lui (`regles/travail-avec-ia.md`) et vérifié à la relecture
(`regles/git-et-revue.md`).

## Conception de référence

Le dossier `docs/conception/` décrit cas d'utilisation, modèle, états, architecture, séquences, droits, contrat
d'API, navigation et traçabilité. Ses décisions D-01 à D-15 et ses points techniques ont été validés par
l'équipe le 18/12/2026 (`docs/conception/README.md`). Un écart entre le code et la conception se corrige dans la
conception, dans la même pull request.

## Tests

- **JUnit 5** (accord du 18/12/2026) sur les services de `pulse-api` et du simulateur, sans démarrer Spring :
  le service est créé avec `new`, avec le vrai dépôt en mémoire, sans simulation.
- **Minimum** : chaque règle RG- qui refuse quelque chose a au moins un test de ce refus (cible ≤ 0, objectif
  `CLOSED` modifié, défi `UPCOMING` ou `CLOSED` rejoint, seconde participation active, progression
  négative…), plus l'accès à l'objet d'un autre utilisateur par son id (ACC-GOAL-09). Les cas nominaux
  suivent, sans objectif de taux de couverture.
- Les tests sont écrits par l'agent, dans un bloc séparé juste après le service (`regles/travail-avec-ia.md`).
- **Question ouverte** (18/12/2026) : `AuthService` dépend de `AuthServiceClient`, et le tester avec JUnit
  demanderait une fausse implémentation de l'interface dans `src/test`. Tant que l'équipe n'a pas tranché,
  l'agent pose la question au membre avant d'écrire ces tests (conception 04, « Le simulateur, un service
  externe »).
- Le test de démarrage généré par start.spring.io (`contextLoads`) reste en place ; `mvnw package` exécute le
  tout dans la CI.
- **Postman** : une collection versionnée dans `docs/postman/` couvre ce que JUnit ne voit pas (400, 401, 403,
  503, accès direct d'un USER à l'administration), l'application lancée par `docker compose`. Elle est lancée
  avec le *Collection Runner* avant chaque pull request `develop` → `release` ou `release` → `main`, et pendant la recette.
- Pas de test automatisé du front en V1.

## Docker et CI

Consigne du prof (18/12/2026) : conteneuriser dès le début, avec une CI simple.

- **Docker** donne le même environnement aux trois membres : une image par composant, construite sur le poste,
  et un `compose.yaml` qui lance tout.
- **CI** : elle compile les projets et exécute leurs tests, sans construire d'image (décision du 23/12/2026) ;
  un échec bloque la fusion.
- La CI ne voit pas un Dockerfile cassé : un membre lance `docker compose up --build -d` avant la démo du
  mercredi, et avant de fusionner une pull request qui touche un Dockerfile ou le `compose.yaml`.
- Secrets : aucun dans un Dockerfile, le `compose.yaml` ou un workflow ; un `.env.example` sans valeur réelle
  est versionné à la place du `.env` ; les secrets de CI vont dans *Settings → Secrets and variables →
  Actions*.

## Périmètre

- **V1 seulement** : F1 à F6 (MUST) d'abord, puis les contenus (SHOULD). Le détail est dans
  `documentation/sujet-pulse-v1.md` §3 et §12.
- Plus de nouvelle fonctionnalité après le gel du 27/01/2027 (`regles/organisation.md`) : une demande qui
  arrive ensuite se signale au membre.
- V2 (modèle de données détaillé, SQL ou NoSQL, OpenAPI, architecture cible) et V3 (qualification, CI/CD vers
  la préproduction) seront les MSPR 2 et 3. Seule anticipation admise : Docker et la CI simple.
- Le code de V1 et le simulateur seront repris en V2 et V3 par la même équipe : il doit rester lisible.
- La Squad compte trois membres au lieu des quatre prévus : les MUST passent avant tout le reste.

## Conventions

- Identifiants en anglais : camelCase pour méthodes, attributs et propriétés JSON (imposé par HAC-API-001),
  PascalCase pour les classes ; valeurs d'énumération reprises de HAC-DATA-001 (`ACTIVITE`, `QUOTIDIEN`…).
- Textes, documentation et commentaires en français.
