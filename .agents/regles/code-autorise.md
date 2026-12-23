# Code autorisé

Principe : l'équipe ne code rien qu'elle ne connaît pas. Chaque élément de code (classe, méthode, annotation,
construction du langage, dépendance, instruction de configuration) relève d'une des catégories ci-dessous ; un
élément qui n'entre dans aucune se demande (catégorie 4).

## 1. Vu en cours

Tout le vault Obsidian des cours, un dépôt Git privé que chaque membre clone à côté de celui-ci, dans
`../cours-epsi/` (chemin depuis la racine du dépôt ; installation dans `README.md`) : notes de tous les
dossiers, encadrés « complement », PDF de support de `_Fichiers/`. Ne sont pas des cours : `_Modèles/`,
`.obsidian/` et `7 - Projets/MSPR-PULSEV1/` (copie de la documentation de ce projet). Index détaillé :
`regles/index-des-cours.md` ; en cas de doute, la note du vault fait foi. Sur un poste où `../cours-epsi/`
n'existe pas, l'index fait foi et un doute se pose au membre.

L'agent lit `../cours-epsi/` sans jamais le modifier, et n'en recopie pas les notes ni les PDF dans ce dépôt,
qui est public.

Quand un cours montre une façon de faire, c'est celle-là qu'on prend, même si une forme plus courte existe :
couches Controller → Service → Repository, `record` pour les DTO, injection par constructeur,
`Optional` + `orElseThrow`, exceptions métier et `@RestControllerAdvice`, `@Valid` sur les DTO…

## 2. Stack connue de l'équipe

Absents des cours, mais pratiqués par l'équipe (niveau débutant à intermédiaire) : **HTML**, **CSS**,
**JavaScript**, **React**, **Vite**, la **CI GitHub Actions** (dont `actions/setup-java` et les commandes Maven)
et le **Docker d'une application Java** (image officielle JDK ou JRE, `mvnw package`, `java -jar`).
Utilisables sans demander, sous des formes simples et courantes.

## 3. Notions hors cours nécessaires

Un élément absent des catégories 1 et 2 est utilisable sans demander s'il est **nécessaire** : un développeur
qui coderait ce bloc à la main le rencontrerait forcément (méthode de la bibliothèque standard Java,
fonctionnalité d'un framework déjà installé, directive de configuration…), et rien dans les catégories 1 et 2
ne fait le travail. Exemples prévus : `LocalDate`, lecture de l'en-tête `Authorization`, écriture de la réponse
d'erreur par le filtre qui contrôle le jeton, `HttpStatus.SERVICE_UNAVAILABLE`, configuration du relais `/api`
dans nginx (l'image nginx est vue au cours Docker) et dans Vite. Les choix de conception qui les emploient
(points D- et T- de `docs/conception/README.md`) ont été validés par l'équipe le 18/12/2026.

## 4. À demander avant usage

- toute dépendance absente des cours, des modèles de départ et des accords ci-dessous (Maven, npm), et tout
  nouvel outil ou service ;
- un outil de test autre que ceux des accords (Mockito, AssertJ, tests du front…) ;
- un élément qui remplacerait une façon de faire vue en cours ;
- un élément dont la nécessité se discute, parce qu'une forme plus simple ou plus connue ferait l'affaire.

Pour demander : nommer l'élément, dire en une phrase ce qu'il fait et pourquoi il sert ici, puis attendre la
réponse. Un accord s'inscrit dans le tableau « Accords » ci-dessous.

**Modèles de départ** : un projet créé avec start.spring.io (vu en cours) ou avec le modèle React de Vite
apporte ses propres fichiers et dépendances (wrapper Maven, test de démarrage, plugin React de Vite, ESLint…).
Le bloc d'initialisation les liste et dit ce que fait chacun ; ils ne se demandent pas un par un.

## Bloqué

Le **client HTTP** de `pulse-api` vers le service d'authentification : la classe qui appelle `/login` et `/me`
(`HttpAuthServiceClient` dans la conception), c'est-à-dire l'envoi des requêtes, le délai d'attente, la lecture
et le contrôle des réponses. L'équipe l'écrit elle-même après avoir lu la documentation (décision du
18/12/2026). L'agent n'écrit ni ne propose ce code ; il explique le contrat HAC-API-001 et, une fois la classe
écrite, le code de l'équipe. Le reste du package `auth` (interface `AuthServiceClient`, DTO, exceptions, filtre
qui lit le jeton) suit les règles ordinaires.

## Obligations pour tout élément hors cours

Catégories 2, 3 et 4 : l'élément est expliqué en détail par les commentaires pédagogiques
(`regles/travail-avec-ia.md`) et, à sa première utilisation, inscrit au registre `docs/notions-hors-cours.md`,
une ligne par notion (un hook React, une annotation, une directive de configuration…).

## Accords

| Date | Élément | Portée |
| --- | --- | --- |
| 18/12/2026 | JUnit 5, apporté par `spring-boot-starter-test` (start.spring.io) | tests des services de `pulse-api` et du simulateur, sans démarrer Spring : `@Test` et les assertions de JUnit (`assertEquals`, `assertThrows`…), sans Mockito ni AssertJ |
| 18/12/2026 | React Router | navigation entre les écrans de `pulse-front`, une adresse par écran (point T-07) |
