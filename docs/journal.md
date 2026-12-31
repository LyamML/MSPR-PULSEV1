# Journal du projet

Décisions, règles modifiées, fonctionnalités terminées, reprises à la main et réunions du mercredi, les plus
récentes en haut. Ce journal alimente le dossier de pilotage (L2, journal des arbitrages) et le bilan (L7).
Chaque entrée porte une mention : Sans IA, Aide de l'IA ou Avec IA (`.agents/documentation/README.md`). Les
entrées antérieures au 18/12/2026 après-midi portent l'ancienne forme « avec IA ».

## 2026-12-31 · CI des deux projets Java

- **Fait** (Alan, Avec IA) : à chaque push et pull request vers `develop`, `release` et `main`, GitHub compile
  `pulse-api` et `auth-simulator` et lance leurs tests, dans deux jobs séparés (issue #29).
- **Comment** : workflow écrit par l'agent à la demande d'Alan, qui le relit avant le commit. Il ne construit pas
  les images Docker, comme le demande l'issue. `./mvnw package` réussit en local dans les deux projets ; le premier
  passage sur GitHub se fera à l'ouverture de la pull request.
- **Reste à faire** : ajouter le job `pulse-front` quand le projet sera dans `develop` (#27), vérifier qu'une erreur
  de compilation volontaire rend la CI rouge, puis rendre les jobs obligatoires pour fusionner (avec Lyam).
- **Où** : `.github/workflows/ci.yml`, `docs/notions-hors-cours.md`.
## 2026-12-31 · Les trois projets lancés avec Docker Compose

- **Fait** (Lyam, Avec IA) : `docker compose up --build -d` construit et lance `pulse-front` (8080), `pulse-api`
  (8081) et `auth-simulator` (8082), sans autre réglage (issue #28).
- **Décidé** par Lyam : le Docker du front est livré dans la même pull request que celui des services Java, avant
  l'arrivée du projet de Kevin (#27), pour ne pas en ouvrir une seconde ensuite. En attendant #27, la commande
  complète échoue, faute de code à compiler ; `docker compose up --build -d pulse-api auth-simulator` fonctionne.
- **Reste à faire** : relancer le tout avec le vrai `pulse-front` ; l'essai sur les trois postes.
- **Choix** : un Dockerfile par projet, ceux des services Java presque identiques, plutôt qu'un seul partagé, car le
  simulateur est traité comme un service externe ; pas de `depends_on` de `pulse-api` vers lui, pour qu'elle démarre
  même s'il est arrêté ; des valeurs par défaut dans `compose.yaml`, pour qu'un clone neuf démarre sans fichier
  `.env`.
- **Comment** (Avec IA) : fichiers écrits et testés par l'agent, puis relus par Lyam. Le front a été testé avec un
  projet Vite vide créé hors du dépôt : la page s'affiche, `/goals` renvoie `index.html`, et `/api/…` renvoie le
  `404` de Spring. Les variables `AUTH_SERVICE_URL` et `AUTH_SIMULATOR_UNAVAILABLE` arrivent dans les conteneurs ;
  le code Java les lira avec l'authentification.
- **Où** : `compose.yaml`, `.env.example`, le `Dockerfile` de chaque projet, `pulse-front/nginx.conf`, `README.md`
  (« Tout lancer avec Docker »).
## 2026-12-31 · Types et erreurs de l'authentification dans pulse-api

- **Fait** (Lyam, Avec IA) : `pulse-api` a les types de l'authentification, l'interface `AuthServiceClient`, ses six
  exceptions, les DTO de connexion et un gestionnaire d'erreurs centralisé (issue #31). On ne peut pas encore se
  connecter : il manque `HttpAuthServiceClient`, écrit par l'équipe sans IA, puis `AuthService`, le filtre
  `AccessControl` et `AuthController`.
- **Choix** :
  - l'e-mail renvoyé par le service n'est pas gardé, car PULSE ne s'en sert pas après la connexion ;
  - les objets qui portent un mot de passe ou un jeton ne l'affichent pas s'ils sont écrits dans un journal ;
  - deux gestionnaires d'erreurs : celui des erreurs imprévues passe en dernier, sinon une adresse inconnue
    répondrait `500` au lieu de `404` ;
  - toutes les classes restent directement dans `auth/`, comme le prévoit la conception, sans sous-dossier `dto` ni
    `exception` (décision de Lyam).
- **Conception corrigée** : dans le document 07, les exemples d'erreur n'ont plus `type` ni `instance`, que Spring
  n'envoie pas ; le `code` est annoncé pour les erreurs du catalogue seulement.
- **Comment** (Avec IA) : écrit par l'agent en cinq blocs, relus un par un par Lyam. Les erreurs ont été vérifiées
  avec un contrôleur d'essai, hors du dépôt ; Postman les couvrira quand les routes existeront.
- **Où** : `pulse-api/src/main/java/fr/epsi/pulse/auth/` et `common/`, `docs/conception/07-contrat-api.md` (« Format
  des erreurs »).

## 2026-12-29 · Format commun des commits et des pull requests

- **Décidé** (équipe, sur proposition de Lyam avec l'agent ; accord d'Alan et Kevin transmis par Lyam) : les
  commits et les titres de pull request suivent `type(portée): description (#issue)`, en français ; l'agent donne
  tous les champs à remplir sur la page d'une pull request ; `develop` devient la branche par défaut sur GitHub.
  Remplace la phrase libre suivie du numéro d'issue.
- **Pourquoi** : les trois premières pull requests avaient chacune une forme différente, et celle
  d'`auth-simulator` n'avait ni assigné, ni label, ni milestone.
- **Comment** (Avec IA) : règles, modèle de description et contrôle du hook écrits par l'agent ; branche par défaut
  changée par Lyam sur GitHub. Les anciens messages ne sont pas réécrits. Le hook ne joue que chez les membres
  qui l'ont activé : `git config core.hooksPath .githooks`.
- **Où** : `.agents/regles/git-et-revue.md` (« Pull requests », « Format des messages »), `AGENTS.md`,
  `.github/pull_request_template.md`, `.githooks/commit-msg`.

## 2026-12-29 · Projet pulse-api créé

- **Fait** (Lyam, Avec IA) : `pulse-api` existe, vide mais fonctionnel. Il compile, passe son test de démarrage
  `contextLoads` et répond `404` au format ProblemDetail sur le port 8081 (issue #25).
- **Comment** : projet généré par l'agent avec start.spring.io (Maven, Java 21, Web et Validation), commenté, puis
  relu et lancé par Lyam. Le site ne propose plus Spring Boot 4.2.0 : généré en 4.2.1, puis version remise à
  4.2.0 dans le `pom.xml`, comme pour `auth-simulator`. `mvnw` est marqué exécutable dans Git, sans quoi la CI,
  sous Linux, ne pourrait pas le lancer.
- **Où** : `pulse-api/`, `README.md` (« API de PULSE seule »).

## 2026-12-23 · CI sans construction des images

- **Décidé** (équipe, Aide de l'IA), à valider par la relecture de la pull request : la CI compile les projets et
  exécute leurs tests ; elle ne construit plus les images Docker. Docker reste utilisé dès le début, sur le poste
  de chaque membre. La conteneurisation industrielle et le déploiement en préproduction ne figurent plus dans la
  section « Docker et CI » des règles : ils ne font pas partie de V1.
- **Pourquoi** : le sujet demande un environnement reproductible et des vérifications automatisées simples, pas la
  construction des images à chaque pull request ; le prof invite à utiliser Docker pour que les trois membres
  aient le même environnement. La CI et Docker deviennent plus simples et ne dépendent plus l'un de l'autre.
- **Contrepartie** : un Dockerfile cassé ne se voit plus dans la CI. `docker compose up --build -d` se lance donc
  avant la démo du mercredi et avant de fusionner une modification de Docker.
- **Répartition** : Docker pour Lyam, CI pour Alan.
- **Comment** (Avec IA) : règle et conception modifiées par l'agent, qui a consulté le résumé du sujet, pas les PDF
  de l'école.
- **Où** : `.agents/regles/stack-et-perimetre.md` (« Stack retenue », « Docker et CI »),
  `docs/conception/04-architecture.md` (« Intégration continue »).

## 2026-12-23 · Issues créées en réunion

- **Décidé** (équipe, Sans IA) : les issues se créent pendant les réunions, plus à chaque changement. Une pull
  request peut être liée à une issue ou non. Remplace la règle « toute tâche a son issue ».
- **Pourquoi** : créer une issue pour chaque petit changement ralentissait le travail.
- **Comment** (Avec IA) : règles transcrites par l'agent, qui a ajouté la forme des branches et des commits sans
  issue (`feature/<sujet>`, message sans numéro). Première application : la branche `feature/cours-partages`.
- **Où** : `.agents/regles/git-et-revue.md` (« Issues »), `organisation.md`, `travail-avec-ia.md`, `AGENTS.md`.

## 2026-12-23 · Cours partagés entre les trois membres

- **Décidé** par Lyam sur proposition de l'agent (Avec IA), à valider à trois par la relecture de la pull
  request : le vault des cours, dépôt privé `LyamML/Cours-EPSI`, est cloné par chaque membre à côté de ce dépôt,
  dans `../cours-epsi/`. L'agent le lit sans le modifier ni en recopier le contenu ici.
- **Pourquoi** : les règles citaient un chemin propre au PC de Lyam ; ailleurs, les agents n'avaient que
  l'index. Un chemin relatif est le même sur tous les postes, pour Claude Code comme pour Codex.
- **Comment** (Avec IA) : règles, README et registre modifiés par l'agent ; `.claude/settings.json` autorise
  Claude Code à accéder à ce dossier.
- **Où** : `.agents/regles/code-autorise.md` (« Vu en cours »), `.agents/regles/index-des-cours.md`,
  `README.md` (« Cours de l'équipe »).

## 2026-12-18 · Simulateur traité comme un service externe

- **Décidé** par Lyam sur proposition de l'agent (Avec IA), à valider à trois par la relecture de la pull
  request de mise en place : `auth-simulator` reste une application distincte de `pulse-api`, traitée comme le
  service d'une autre équipe :
  - aucun code partagé : ni dépendance ni module commun, chacun a ses propres classes pour le contrat ;
  - un seul point de contact, `HttpAuthServiceClient` et `AUTH_SERVICE_URL` ;
  - aucune hypothèse sur l'intérieur du service ;
  - un simulateur qui ignore PULSE ;
  - deux vies séparées : `pulse-api` démarre même simulateur arrêté ;
  - un seul dépôt, avec deux dossiers qui ne se connaissent pas.
- **Pourquoi** : deux applications rendent démontrables l'appel par HTTP seul (ACC-AUTH-10, condition
  bloquante), la panne pendant que PULSE tourne (REC-04) et le remplacement par simple changement d'URL ;
  c'est aussi la lecture de HAC-TECH-001. Fusionner n'économiserait qu'un projet généré : le client HTTP et la
  gestion des erreurs du contrat resteraient à écrire.
- **Examiné** (Avec IA) : passer à une base (SQLite, ou PostgreSQL vu au cours J4) avec les données de
  démonstration. Aucune décision : le stockage en mémoire (D-15) reste en vigueur.
- **Question ouverte** : tester `AuthService` avec JUnit demande une fausse implémentation de
  `AuthServiceClient`, que la règle « sans simulation » ne prévoit pas. À trancher à trois ; d'ici là, la
  connexion et ses erreurs sont couvertes par Postman.
- **Comment** (Avec IA) : conception et règles complétées par l'agent, sans commit.
- **Où** : `docs/conception/04-architecture.md` (« Choix structurants », « Le simulateur, un service
  externe », « Organisation du dépôt »), `docs/conception/02-modele-domaine.md`,
  `.agents/regles/stack-et-perimetre.md` (« Architecture », « Tests »).

## 2026-12-18 · Principes SOLID et branche `release`

- **Demandé** par Lyam (Aide de l'IA), à valider à trois par la relecture de la pull request de mise en place :
  - les principes SOLID du cours Java J2 guident en priorité le découpage du code ; chaque bloc annonce le
    principe qui le guide, la relecture le vérifie, et SOLID n'ajoute aucune couche absente du cours ;
  - une branche `release` s'intercale entre `develop` et `main`. Fin d'itération : `develop` → `release`,
    tag `v0.N.0` (l'itération 0 donne `v0.0.1`). Correctif : branche `hotfix/…` depuis `release`, tag au
    dernier chiffre suivant, puis report dans `develop`. `main` ne reçoit que les versions fonctionnelles :
    `v1.0.0` à la remise.
- **Vérifié** (Avec IA, sous-agent) : le sujet n'impose pas deux applications séparées pour PULSE et le
  simulateur ; il impose l'appel en HTTP par le contrat, sans accès aux données internes du simulateur, une URL
  configurable, un code identifiable et un 503 reproductible. Le choix de deux applications reste conforme et
  suit l'esprit des textes.
- **Comment** (Avec IA) : règles transcrites dans le clone, sans commit.
- **Où** : `.agents/regles/stack-et-perimetre.md` (« Principes SOLID »), `.agents/regles/git-et-revue.md`
  (« Versions »), `AGENTS.md`.

## 2026-12-18 · Sauvegarde du vault débloquée

- **Constat** : la jonction `EPSI Cours\MSPR-PULSEV1` pointait sur tout le dossier `MSPR2`, qui contient le clone
  `PULSE V1`, un dépôt Git sans commit. obsidian-git ne pouvait plus rien ajouter (`unable to index file`) :
  aucune sauvegarde du vault depuis 11 h 38.
- **Fait** (Avec IA) : la jonction pointe désormais sur `PULSE V1\docs`. Obsidian affiche la conception, le
  journal et le registre ; les PDF du sujet et `.agents/` n'y apparaissent plus.

## 2026-12-18 · Consignes des agents dans le dépôt

- **Décidé** (équipe, Aide de l'IA) :
  - les consignes vont dans le dépôt, lisibles par Claude Code et Codex. `AGENTS.md` est l'entrée commune,
    avec les garde-fous en une ligne chacun et la liste des fichiers à lire ; `CLAUDE.md` l'importe ;
  - `.claude/` devient `.agents/` (`regles/`, `documentation/`). Le journal et le registre passent dans
    `docs/`, car Codex protège `.agents/` en lecture seule ;
  - blocage du push et des pull requests : `.claude/settings.json` pour Claude Code, `.codex/rules/pulse.rules`
    pour Codex (chaque membre doit déclarer le projet de confiance dans Codex) ;
  - aucune ligne `Co-authored-by` : réglage `attribution` de Claude Code, et hook `.githooks/commit-msg`
    pour tous les outils, activé par `git config core.hooksPath .githooks` ;
  - une seule copie : celles de `MSPR2\.claude` et `MSPR2\conception` sont supprimées ; les agents se lancent
    à la racine du clone ; les PDF de l'école restent hors du dépôt ;
  - premier commit sur `main` limité à `README.md`, `.gitignore` et `.gitattributes` ; le reste passe par une
    pull request vers `develop`, dont l'approbation par Alan ou Kevin vaut validation à trois des règles.
- **Comment** (Avec IA) : fichiers préparés dans le clone `PULSE V1`, sans commit.
- **Où** : `AGENTS.md`, `.agents/regles/git-et-revue.md`.

## 2026-12-18 · Méthode de travail et organisation

- **Décidé** (équipe, Aide de l'IA ; l'agent a posé les questions et proposé, l'équipe a tranché) :
  - les décisions se prennent à trois ; une règle ne se transgresse pas et ne change que par décision à
    trois, pull request sur `.agents/regles/` et entrée au journal ;
  - itérations d'un mercredi au suivant ; réunion : revue, rétro, planning, compte rendu au journal ;
  - relecture en cercle, sens inversé à chaque itération, relais du troisième membre après 24 heures ;
  - après la revue, `develop` passe dans `main` si la démo marche, avec un tag `v0.N` ;
  - reprises à la main décidées en réunion, sans rythme fixe ; pendant une reprise, l'agent explique sans
    écrire de code ;
  - tests : JUnit 5 sur les services, sans démarrer Spring, écrits par l'agent dans un bloc séparé et
    expliqués en détail ; un test par règle qui refuse ; collection Postman dans `docs/postman/` ; pas de test
    du front en V1 ;
  - trace de l'IA : la mention de chaque entrée du journal (Sans IA, Aide de l'IA, Avec IA), à la place de
    la ligne `Co-authored-by` ;
  - pas de confirmation supplémentaire dans les réglages des agents : la protection des branches suffit ;
  - jalons : remise le lundi 8/02/2027, soutenance le lundi 22/02/2027, gel des fonctionnalités le
    27/01/2027.
- **Où** : `.agents/regles/organisation.md`, `travail-avec-ia.md`, `git-et-revue.md`, `stack-et-perimetre.md`.

## 2026-12-18 · Décisions de conception validées

- **Décidé** (équipe, Aide de l'IA) : décisions D-01 à D-15 validées telles que proposées. Points techniques :
  `LocalDate` pour les dates (T-01) ; un filtre unique pour le jeton et les droits (T-03) ; React Router pour
  la navigation (T-07).
- **Accords** : JUnit 5 et React Router (`.agents/regles/code-autorise.md`).
- **Où** : `docs/conception/README.md`, documents 02, 04 et 08.

## 2026-12-18 · Relecture du dossier `.claude`

- **Fait** (Lyam, avec IA) : une relecture indépendante a confronté `.claude/` à la demande de l'équipe.
- **Précisé dans `regles/`** :
  - la CI exécute les tests des projets ; les tests à écrire et leur outil se choisissent avant la première
    pull request de code ;
  - le blocage du client HTTP couvre toute la classe qui appelle le service ; le reste du package `auth`
    suit les règles ordinaires ;
  - le code modifié à la main fait toujours référence, pas seulement après une reprise ;
  - en relecture, l'agent explique sans corriger : les corrections sont faites par l'auteur de la pull request ;
  - le stockage en mémoire (D-15) et le relais `/api` (D-11) restent des décisions à valider ;
  - les fichiers des modèles de départ (start.spring.io, Vite) sont listés dans le bloc d'initialisation ;
  - une règle contredite par une demande continue de s'appliquer tant qu'elle n'est pas réécrite.
- **Constat** : le dépôt GitHub est encore vide (ni commit ni branche) ; `.claude/` et `conception/` ne sont
  pas encore dans le dépôt.

## 2026-12-18 · Organisation du dossier `.claude` et façon de travailler avec l'IA

- **Décidé** (Lyam, pour l'équipe) : l'IA sert à coder, bloc par bloc et fonctionnalité par fonctionnalité,
  l'équipe gardant la main.
- **Commentaires** : tout code écrit par un agent porte des commentaires pédagogiques, en français. Cette règle
  remplace l'interdiction des commentaires décidée plus tôt le même jour.
- **Code autorisé** :
  - le mode strict (accord au cas par cas pour tout élément hors cours) est remplacé par quatre catégories :
    vu en cours, stack connue, notion hors cours nécessaire, à demander ;
  - le Docker d'une application Java rejoint la stack connue ;
  - toute notion hors cours est expliquée dans le code et inscrite au registre ;
  - le client HTTP reste bloqué.
- **Git** : l'agent commite en local sur demande, jamais plus loin. Chaque pull request vers `develop` doit
  passer la CI et être approuvée par un autre membre que son auteur (relecture croisée). L'agent peut
  expliquer le code au relecteur.
- **Reprises à la main** : régulièrement, sans IA. Leur rythme reste à fixer par l'équipe.
- **Comment** : `.claude/` est réorganisé en deux parties, `regles/` et `documentation/`. Un
  `.claude/settings.json` bloque pour les agents les commandes courantes de push, de pull request et de fusion.

## 2026-12-18 · Lien avec Obsidian

- **Fait** : `EPSI Cours\MSPR-PULSEV1` est une jonction vers le dossier du projet, pour lire la documentation
  dans Obsidian.
- **Règles** : ce dossier est exclu des cours autorisés, mais il reste sauvegardé avec le vault.

## 2026-12-18 · Dossier de conception

- **Fait** (Lyam, avec IA) : 10 documents et 23 diagrammes dans `conception/` (cas d'utilisation, modèle du
  domaine, états, architecture, séquences, droits, contrat d'API, navigation, traçabilité).
- **Contrôles** : une relecture indépendante a confronté le dossier au sujet ; 11 incohérences ont été
  corrigées.
- **À valider par l'équipe** : décisions D-01 à D-15 et points techniques T-01 à T-07.
- **Ajout** : une vue d'ensemble (front, back, simulateur, jeton) dans son `README.md`.

## 2026-12-18 · Backlog et branches

- **Fait** (Lyam, avec IA) : les 20 user stories de HAC-BACKLOG-001 sont des issues #1 à #20 de
  `LyamML/MSPR-PULSEV1`, avec 9 labels. Elles sont suivies dans le tableau GitHub Projects « PULSE V1 –
  Backlog ».
- **Branches** : `main` est protégée ; `develop` sert à l'intégration ; une branche `feature/…` par
  fonctionnalité part de `develop`.
- **Répartition des rôles** : l'équipe la fait elle-même ; la proposition de l'IA n'a pas été retenue.

## 2026-12-18 · Stack

- **Décidé** (équipe) : front React + Vite ; back Java / Spring Boot pour PULSE et pour le simulateur.
- **Conventions** (Lyam) : identifiants du code en anglais.
- **Comment** : les analyses de stack sont dans les PDF « proposition de stack front / back ».
- **Constat** : le sujet n'impose pas Java ; ce choix reste dans la pile existante de HealthAI Coach.

## 2026-12-18 · Docker, CI et dépôt

- **Décidé** :
  - conteneuriser dès V1, avec une CI simple (consigne du prof) ;
  - dépôt sur GitHub, donc CI avec GitHub Actions ;
  - autoriser HTML, CSS, JavaScript et les frameworks front.

## 2026-12-18 · Prise en main du sujet

- **Fait** (Lyam, avec IA) : sujet et annexes résumés dans `documentation/sujet-pulse-v1.md`.
- **Périmètre** : V1 seulement, car l'année compte trois MSPR, une par version de PULSE.
- **Décidé** :
  - code limité aux cours de l'équipe, d'abord Java, puis tout le vault ;
  - client HTTP vers le simulateur bloqué : l'équipe lit la documentation elle-même.
