# Sujet MSPR TPRE501 — PULSE V1 « Coach & Challenges » (référence détaillée)

Fichiers sources : documents fournis par l'école, dans le dossier du sujet de chaque membre (chez Lyam :
`C:\Users\Lyam ML\Documents\epsi\MSPR2\`), hors du dépôt. Ils font foi en cas de doute sur ce résumé.

| Réf. | Fichier | Rôle « en cas de doute » |
| --- | --- | --- |
| HAC-PULSE-V1 (= « Ordre de mission », HAC-PULSE-V1-001) | `2026-2027 CDA Sujet MSPR TPRE501 - PULSE V1.pdf` | ce qui doit être réalisé, livrables |
| Grille | `TPRE501_GRILLE_MSPR_B3_CDA.pdf` | notation |
| HAC-PROD-001 | `Annexes/02_…Dossier de cadrage fonctionnel….pdf` | cadrage fonctionnel, règles de gestion RG-* |
| HAC-TECH-001 | `Annexes/03_…Dossier technique du SI existant….pdf` | contexte technique, contraintes d'intégration |
| HAC-API-001 | `Annexes/04_…Documentation de l_API d_authentification….pdf` | contrat du service d'authentification |
| HAC-BACKLOG-001 | `Annexes/05_…Backlog fonctionnel initial….xlsx` | backlog Produit (US-*) |
| HAC-DATA-001 | `Annexes/06_…Jeux de données fictives….xlsm` | données de dev/recette |
| HAC-UX-001 | `Annexes/07_…Parcours et écrans de référence….pdf` | écrans (PDF **images seules**, pas de texte extractible) |
| HAC-ACC-001 | `Annexes/08_…Critères d_acceptation….pdf` | critères ACC-* et scénarios REC-* |

## 1. Contexte

- **HealthAI Coach** (Lille, 2021) : plateforme B2B de prévention / bien-être pour salariés.
  L'employeur paie mais **n'accède jamais** aux données individuelles ; seulement des indicateurs
  d'adoption **agrégés et anonymisés** (règle fondatrice).
- SI existant : web + mobile en exploitation, backend historique **Java / Spring**, **PostgreSQL**
  historique (à ne **pas** toucher ni lire directement), services mutualisés par API, **service central
  d'authentification** (conservé, contrat imposé, aucun accès au réel).
- Programme **PULSE** lancé le **15/02/2026** : modernisation progressive par incréments.
  V1 = premier incrément métier complet ; V2 = architecture, données (SQL/NoSQL), services ;
  V3 = qualification, Docker, CI/CD vers préprod.
- **Côté école : une MSPR par version.** Ce sujet = **MSPR 1 de l'année (PULSE V1)** ; PULSE V2 et V3 seront
  les MSPR 2 et 3. Le dossier `MSPR2` porte ce nom à cause d'une micro-MSPR antérieure sans rapport.
- **PULSE V1 = application web responsive** (pas d'app mobile native).

## 2. Modalités MSPR

- Préparation **21 h**, équipes de **4** (5 si impair).
- Soutenance **50 min** : 20 min de présentation + démo du logiciel réellement produit, 30 min d'entretien.
  Jury de 2 évaluateurs extérieurs.
- Démo obligatoire : bout en bout, connexion via le simulateur et **au moins un cas d'erreur (401 ou 503)**.
- **Chaque membre** doit savoir expliquer : fonctionnement général, une partie du code, règles métier,
  intégration de l'auth, contrôles de sécurité, ses propres contributions.

### Grille (note /20 par compétence)

| Compétence | Coef |
| --- | --- |
| Installer et configurer son environnement de travail | 2 |
| **Développer des interfaces utilisateur** | **4** |
| Développer des composants métier | 3 |
| Contribuer à la gestion d'un projet informatique | 2 |
| Intégrer un service applicatif externe en respectant son contrat d'interface | 2 |
| Appliquer les règles de sécurité et de confidentialité aux parcours utilisateurs | 3 |
| Vérifier le fonctionnement d'un incrément et traiter les anomalies | 2 |
| Présenter une version logicielle et en faciliter la reprise | 1 |

Validation : moyenne **≥ 12/20** ; **une** note **≤ 7** ⇒ échec ; **deux** notes entre **7,1 et 11** ⇒ échec.

### Usage de l'IA (§9 du sujet)

Autorisée comme assistant (dev, diagnostic, test, doc). Tout ce qui est généré est sous la responsabilité
de la Squad : utilisable seulement s'il est **compris, vérifié, conforme aux contrats et aux règles de
sécurité**. « Une solution qui fonctionne mais que l'équipe ne sait ni expliquer ni vérifier ne sera pas
considérée comme maîtrisée. »

## 3. Périmètre fonctionnel (F1 à F6, tous MUST sauf contenus)

- **F1 Authentification** : développer le **simulateur** (HAC-API-001 + HAC-DATA-001) puis l'intégrer.
  Rôles USER et FUNCTIONAL_ADMIN, contrôle d'accès par rôle, échec d'auth et indisponibilité gérés
  proprement, ne pas exposer/stocker inutilement d'info d'auth. Pas d'IAM complet.
- **F2 Profil & préférences** : consulter / modifier ses préférences.
- **F3 Objectifs** : créer, modifier, suspendre, clôturer, mettre à jour la progression, afficher l'avancement.
- **F4 Défis** : consulter, rejoindre volontairement, suivre sa participation, quitter si autorisé.
- **F5 Progression** : synthèse simple et personnelle.
- **F6 Administration** (FUNCTIONAL_ADMIN, espace distinct) : consulter, créer, modifier un défi
  (**obligatoire**, démontre le contrôle par rôle). Contenus (ARTICLE/FICHE/CONSEIL) = **SHOULD**.
- Stockage V1 : **simple**, au choix de la Squad (la persistance cible est pour V2).

Priorisation : MUST = F1–F6 (hors contenus) + confidentialité ; SHOULD = contenus, enrichissement des
états vides / confirmations, confort responsive ; COULD = améliorations sans augmenter le périmètre.
Expérimentation possible **seulement après** démonstration de F1–F6.

## 4. Contrat HAC-API-001 (service d'authentification)

- HTTP/JSON, UTF-8, `application/json`, préfixe `/api/v1/auth`, propriétés **camelCase**, dates ISO 8601 UTC.
- Identité : `userId`, `email`, `displayName`, `role` (USER | FUNCTIONAL_ADMIN), `accountStatus` (ACTIVE | DISABLED).

### `POST /api/v1/auth/login`

Requête : `{ "email": "...", "password": "..." }` — les deux obligatoires, chaîne vide = invalide,
propriétés en plus ignorables.

| Code | Corps |
| --- | --- |
| 200 | `{ "userId", "email", "displayName", "role", "accountStatus", "accessToken": "demo-token-usr-10027", "tokenType": "Bearer", "expiresIn": 3600 }` |
| 400 | `{ "code": "AUTH_BAD_REQUEST", "message": "Invalid authentication request" }` |
| 401 | `{ "code": "AUTH_INVALID_CREDENTIALS", "message": "Invalid credentials" }` — ne révèle pas si l'email existe |
| 403 | `{ "code": "AUTH_ACCOUNT_DISABLED", "message": "Account is disabled" }` — **uniquement si email ET mot de passe corrects** ; sinon 401 |
| 503 | `{ "code": "AUTH_SERVICE_UNAVAILABLE", "message": "Authentication service temporarily unavailable" }` |

`accessToken` est **opaque** pour le client (ne pas dépendre de sa structure).

### `GET /api/v1/auth/me` — en-tête `Authorization: Bearer <accessToken>`

| Code | Corps |
| --- | --- |
| 200 | `{ "userId", "email", "displayName", "role", "accountStatus" }` |
| 401 | `{ "code": "AUTH_INVALID_TOKEN", "message": "Invalid or missing access token" }` |
| 403 | `AUTH_ACCOUNT_DISABLED` (facultatif sur /me) |
| 503 | `AUTH_SERVICE_UNAVAILABLE` |

Erreurs : toujours `{ "code", "message" }` ; `code` stable pour le programme ; jamais de stack trace /
info d'infrastructure affichée à l'utilisateur.

### Exigences simulateur

Exposer `/login` et `/me` ; utiliser les utilisateurs HAC-DATA-001 ; rôles USER / FUNCTIONAL_ADMIN ;
JSON documentés ; reproduire **200, 400, 401, 403, 503** ; jeton de démo utilisable sur `/me` ;
**mécanisme 503 libre mais reproductible, documenté et démontrable** ; rester simple.
Pas d'OAuth2/OIDC, SSO, MFA, refresh, mot de passe oublié, création de comptes, fédération, gestion de clés.

### Contraintes côté PULSE (client)

URL du service **configurable** ; code métier indépendant de l'implémentation du simulateur ; appels
**regroupés dans une zone identifiable** ; réponses **contrôlées avant usage** ; 400/401/403/503 gérés
**explicitement** ; messages compréhensibles sans détail technique ; aucun secret réel dans le dépôt ;
**jamais d'accès direct aux données internes du simulateur**. Remplacer le simulateur par le vrai service
ne doit pas demander de réécrire la logique métier. Le rôle se vérifie **côté serveur**, pas seulement
par l'affichage des boutons.

Flux nominal : saisie → `POST /login` → identité + rôle + token → contexte utilisateur → `GET /me`
avec Bearer quand une vérification de session est nécessaire → contrôle d'accès par rôle.

## 5. Règles de gestion (HAC-PROD-001 §6)

**Auth** — RG-AUTH-01 accès via le contrat ; 02 compte DISABLED refusé ; 03 fonctions selon le rôle ;
04 USER : fonctions perso, jamais l'admin ; 05 FUNCTIONAL_ADMIN : admin, **pas** de consultation globale
des données perso ; 06 indisponibilité ≠ refus d'identifiants (message distinct).

**Préférences** — RG-PREF-01 seulement les siennes ; 02 thème ∈ {ACTIVITE, SOMMEIL, HYDRATATION, STRESS,
NUTRITION} ; 03 fréquence ∈ {QUOTIDIEN, HEBDOMADAIRE, AUCUN} ; 04 moment ∈ {MATIN, MIDI, SOIR} ;
05 notifications on/off + participation aux défis on/off.

**Objectifs** — RG-GOAL-01 un seul propriétaire ; 02 minimum libellé, catégorie, **cible > 0**, unité ;
03 créé en **ACTIVE** ; 04 états ACTIVE / SUSPENDED / CLOSED ; 05 ACTIVE → modifiable, suspendable,
clôturable ; 06 SUSPENDED consultable et clôturable (réactivation possible si cohérente) ; 07 CLOSED
non modifiable ; 08 progression **jamais négative**.

**Défis** — RG-CHAL-01 statuts OPEN / UPCOMING / CLOSED ; 02 OPEN rejoignable ; 03 UPCOMING consultable,
pas rejoignable ; 04 CLOSED consultable, pas rejoignable ; 05 **une seule participation active** par défi ;
06 participation ACTIVE / LEFT / COMPLETED ; 07 quitter ⇒ LEFT ; 08 progression affichée = celle de
l'utilisateur connecté. *nb* : un LEFT peut rejoindre à nouveau tant que le défi est OPEN — la Squad
choisit nouvelle participation **ou** réactivation et **documente** ce choix.

**Progression** — RG-PROG-01 strictement personnelle ; 02 combine métriques, objectifs, participations ;
03 donnée absente ⇒ état vide explicite ; 04 **aucun classement nominatif**.

**Admin** — RG-ADM-01 réservé FUNCTIONAL_ADMIN ; 02 priorité création/modification des défis ;
03 champs minimaux d'un défi : titre, catégorie, description, période, cible, unité, statut cohérent ;
04 contenus (SHOULD) : types ARTICLE / FICHE / CONSEIL, statuts DRAFT / PUBLISHED ; 05 DRAFT ≠ publié ;
06 **aucun accès générique** aux données personnelles.

**Confidentialité** — RG-CONF-01 objectifs, préférences, participations, progression = individuels ;
02 jamais exposés à l'entreprise cliente ; 03 uniquement les données HAC-DATA-001 ; 04 aucun diagnostic
ni avis médical.

## 6. Critères d'acceptation (HAC-ACC-001)

- **GEN** 01 installable/lançable depuis le dépôt ; 02 écrans réellement développés (pas de maquette) ;
  03 logique effective + données HAC-DATA-001 ; 04 fonctionne sans le SI réel ; 05 existant ni modifié ni
  reproduit ; 06 erreurs compréhensibles sans stack trace ; 07 aucune donnée individuelle visible par l'employeur.
- **AUTH simulateur** 01–09 : conforme au contrat, `/login` + `/me`, 200 complet (8 champs), 400, 401 sans
  révéler l'email, 403 DISABLED, 503 reproductible et documenté, token valide sur `/me` sinon 401
  AUTH_INVALID_TOKEN, utilisateurs de HAC-DATA-001, **jamais de mot de passe dans une réponse**.
- **AUTH intégration** 10 uniquement via HTTP ; 11 URL configurable ; 12 contexte depuis identité + rôle ;
  13 USER exclu de l'admin ; 14 ADMIN accède ; 15 contrôles pas seulement visuels ; 16 échec /
  indisponibilité maîtrisés.
- **PREF** 01 consulter ; 02 valeurs initiales = HAC-DATA-001 ; 03 modifier ; 04 persisté (survit au
  rafraîchissement) ; 05 valeur hors règle refusée ; 06 impossible de modifier celles d'un autre via un id.
- **GOAL** 01 consulter ; 02 créer ; 03 rattaché à l'utilisateur authentifié ; 04 cible vide / ≤ 0 refusée ;
  05 modifier si l'état le permet ; 06 suspendre ; 07 clôturer ; 08 progression consultable/modifiable ;
  09 pas d'accès à l'objectif d'un autre via un id.
- **CHAL** 01 liste (titre, catégorie, période, objectif, statut) ; 02 statuts distingués ; 03 rejoindre un
  OPEN ; 04 participation correcte ; 05 **pas de doublon actif** en répétant l'action ; 06 CLOSED refusé ;
  07 quitter ⇒ plus active ; 08 voir sa progression.
- **PROG** 01 synthèse ; 02 utilise les métriques HAC-DATA-001 ; 03 seulement les siennes (pas via id) ;
  04 intègre objectifs / participations / métriques ; 05 donnée absente ⇒ état vide, pas d'erreur.
- **ADM** 01 réservé au rôle ; 02 USER refusé **même en accès direct** ; 03 consulter ; 04 créer **et**
  modifier un défi ; 05 champs obligatoires et incohérences contrôlés ; 06 modification visible ensuite ;
  07 contenus si SHOULD.
- **SEC** 01 aucun secret versionné ; 02 mots de passe démo jamais renvoyés ; 03 entrées validées ;
  04 autorisation côté serveur ; 05 réponses du service contrôlées ; 06 400/401/403/503 distingués ;
  07 messages sans stack trace / chemin / config.
- **QUAL** 01 code PULSE et code simulateur clairement séparés ; 02 appels auth regroupés ; 03 démo
  cohérente avec les données.

### Scénarios minimaux de recette

| REC | Scénario |
| --- | --- |
| 01 | Connexion alex.martin → contexte USER |
| 02 | Mauvais mot de passe (email connu ou inconnu) → échec sans révéler l'existence du compte |
| 03 | thomas.roy (DISABLED) → 403, message maîtrisé |
| 04 | Déclencher le mécanisme 503 → comportement PULSE démontré |
| 05 | Après connexion, `/me` avec le jeton → identité |
| 06 | Alex consulte pref-001, modifie une préférence, vérifie la prise en compte |
| 07 | Créer un objectif, le retrouver, changer un état ou la progression |
| 08 | Rejoindre un défi OPEN (chl-001 ou chl-002) → participation visible |
| 09 | Rejoindre chl-004 (CLOSED) → refusé |
| 10 | Synthèse de progression cohérente (Alex ou autre utilisateur avec métriques) |
| 11 | lea.bernard → accès admin |
| 12 | USER en accès direct à une fonction admin → refusé |
| 13 | Léa crée ou modifie un défi, puis le consulte |

### Conditions bloquantes (V1 refusée si l'une subsiste)

Pas lançable depuis le dépôt ; écrans statiques ; simulateur absent ou non consommé via HAC-API-001 ;
un USER accède à l'admin ; l'application lit directement les données du simulateur ; mot de passe ou
info individuelle sensible exposé (réponse, écran **ou journal**) ; fonctionnalités non démontrables avec
les données fictives ; admin ne permet pas de créer/modifier un défi ; erreur d'auth ⇒ rupture
incontrôlée ; démo avec données réelles.

## 7. Données HAC-DATA-001 (dates converties depuis les numéros de série Excel)

> Données synthétiques, **pas** un modèle de données à reproduire. Date de référence du jeu : 15/02/2026.

**Utilisateurs** (mots de passe de démo uniquement)

| userId | email (@demo.healthaicoach.fr) | mot de passe démo | displayName | role | status |
| --- | --- | --- | --- | --- | --- |
| usr-10027 | alex.martin | DemoPassword! | Alex Martin | USER | ACTIVE |
| usr-10028 | samira.benali | DemoPassword! | Samira Benali | USER | ACTIVE |
| usr-10029 | thomas.roy | DemoPassword! | Thomas Roy | USER | **DISABLED** |
| usr-10030 | chloe.nguyen | DemoPassword! | Chloé Nguyen | USER | ACTIVE |
| usr-10031 | mehdi.laurent | DemoPassword! | Mehdi Laurent | USER | ACTIVE |
| adm-10001 | lea.bernard | AdminDemo! | Léa Bernard | FUNCTIONAL_ADMIN | ACTIVE |

**Préférences** (notifications / participationDefis : 1 = oui)

| id | userId | thème | notif | fréquence | moment | défis |
| --- | --- | --- | --- | --- | --- | --- |
| pref-001 | usr-10027 | ACTIVITE | 1 | QUOTIDIEN | MATIN | 1 |
| pref-002 | usr-10028 | STRESS | 1 | HEBDOMADAIRE | SOIR | 1 |
| pref-003 | usr-10029 | SOMMEIL | 0 | AUCUN | SOIR | 0 |
| pref-004 | usr-10030 | NUTRITION | 1 | HEBDOMADAIRE | MIDI | 1 |
| pref-005 | usr-10031 | HYDRATATION | 1 | QUOTIDIEN | MATIN | 1 |

(Léa, adm-10001, n'a pas de préférences.)

**Objectifs**

| id | userId | catégorie | libellé | cible | actuel | unité | statut | début → fin |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| goal-001 | usr-10027 | ACTIVITE | Atteindre 8000 pas par jour | 8000 | 6250 | pas/jour | ACTIVE | 2026-01-05 → 2026-03-31 |
| goal-002 | usr-10027 | SOMMEIL | Dormir au moins 7 h 30 par nuit | 7.5 | 7.1 | h/nuit | ACTIVE | 2026-01-10 → 2026-03-15 |
| goal-003 | usr-10028 | HYDRATATION | Boire 1,8 L par jour | 1.8 | 1.6 | L/jour | ACTIVE | 2026-01-20 → 2026-03-20 |
| goal-004 | usr-10028 | STRESS | Réaliser 3 séances de respiration par semaine | 3 | 2 | séances/semaine | SUSPENDED | 2026-01-12 → 2026-02-28 |
| goal-005 | usr-10030 | NUTRITION | Prendre 5 petits-déjeuners équilibrés par semaine | 5 | 4 | jours/semaine | ACTIVE | 2026-02-01 → 2026-04-01 |
| goal-006 | usr-10030 | ACTIVITE | Faire 150 minutes d'activité par semaine | 150 | 165 | min/semaine | CLOSED | 2026-01-06 → 2026-02-06 |
| goal-007 | usr-10031 | SOMMEIL | Se coucher avant 23 h 30 | 5 | 3 | jours/semaine | ACTIVE | 2026-02-03 → 2026-04-03 |
| goal-008 | usr-10031 | HYDRATATION | Boire 2 L par jour | 2 | 1.7 | L/jour | ACTIVE | 2026-02-05 → 2026-04-05 |
| goal-009 | usr-10027 | STRESS | Faire 10 minutes de respiration par jour | 10 | 10 | min/jour | CLOSED | 2026-01-01 → 2026-01-31 |
| goal-010 | usr-10028 | ACTIVITE | Marcher 7000 pas par jour | 7000 | 5400 | pas/jour | ACTIVE | 2026-02-10 → 2026-04-10 |

Valeurs décimales (7.5, 1.8…) ⇒ cible/progression ne sont pas des entiers.

**Défis** (tous créés par adm-10001)

| id | titre | catégorie | description | période | cible | unité | statut |
| --- | --- | --- | --- | --- | --- | --- | --- |
| chl-001 | 10 000 pas ensemble | ACTIVITE | Atteindre 10 000 pas par jour pendant la période du défi | 2026-02-01 → 2026-02-28 | 10000 | pas/jour | OPEN |
| chl-002 | Défi hydratation 7 jours | HYDRATATION | Boire au moins 1,8 L d'eau par jour pendant 7 jours | 2026-02-10 → 2026-02-16 | 1.8 | L/jour | OPEN |
| chl-003 | Semaine sommeil régulier | SOMMEIL | Atteindre au moins 7 heures de sommeil par nuit | 2026-03-02 → 2026-03-08 | 7 | h/nuit | UPCOMING |
| chl-004 | Pause respiration | STRESS | Réaliser deux séances de respiration guidée par jour | 2026-01-12 → 2026-01-18 | 2 | séances/jour | CLOSED |
| chl-005 | 5 fruits et légumes | NUTRITION | Atteindre cinq portions de fruits et légumes par jour | 2026-02-15 → 2026-02-28 | 5 | portions/jour | OPEN |
| chl-006 | Bouger 30 minutes | ACTIVITE | Cumuler au moins 30 minutes d'activité physique par jour | 2026-03-15 → 2026-03-21 | 30 | min/jour | UPCOMING |

**Participations**

| id | défi | userId | rejoint le | progression | statut |
| --- | --- | --- | --- | --- | --- |
| part-001 | chl-001 | usr-10027 | 2026-02-01 | 7800 | ACTIVE |
| part-002 | chl-001 | usr-10028 | 2026-02-01 | 6200 | ACTIVE |
| part-003 | chl-001 | usr-10030 | 2026-02-02 | 9100 | ACTIVE |
| part-004 | chl-002 | usr-10028 | 2026-02-10 | 1.6 | ACTIVE |
| part-005 | chl-002 | usr-10031 | 2026-02-10 | 1.9 | ACTIVE |
| part-006 | chl-002 | usr-10027 | 2026-02-11 | 1.7 | **LEFT** |
| part-007 | chl-004 | usr-10027 | 2026-01-12 | 2 | COMPLETED |
| part-008 | chl-004 | usr-10031 | 2026-01-12 | 2 | COMPLETED |
| part-009 | chl-005 | usr-10030 | 2026-02-15 | 4 | ACTIVE |
| part-010 | chl-005 | usr-10028 | 2026-02-15 | 5 | ACTIVE |

**Métriques de progression** (toutes sur la semaine 2026-02-09 → 2026-02-15)

| id | userId | type | libellé | valeur | unité |
| --- | --- | --- | --- | --- | --- |
| met-001 | usr-10027 | WEEKLY_ACTIVE_DAYS | Jours avec activité enregistrée | 5 | jours |
| met-002 | usr-10027 | STREAK_DAYS | Série de suivi en cours | 4 | jours |
| met-003 | usr-10028 | WELLBEING_CHECKINS | Check-ins bien-être complétés | 3 | check-ins |
| met-004 | usr-10028 | CHALLENGES_ACTIVE | Défis collectifs actifs | 2 | défis |
| met-005 | usr-10030 | WEEKLY_ACTIVE_DAYS | Jours avec activité enregistrée | 6 | jours |
| met-006 | usr-10030 | GOALS_CLOSED | Objectifs clôturés | 1 | objectif |
| met-007 | usr-10031 | HYDRATION_DAYS | Jours ayant atteint l'objectif hydratation | 4 | jours |
| met-008 | usr-10031 | STREAK_DAYS | Série de suivi en cours | 6 | jours |

État vide à démontrer : Alex n'a ni WELLBEING_CHECKINS ni HYDRATION_DAYS.

**Contenus** (SHOULD, auteur adm-10001)

| id | titre | type | catégorie | statut | publié le | modifié le |
| --- | --- | --- | --- | --- | --- | --- |
| cnt-001 | Bien démarrer sa journée | ARTICLE | SOMMEIL | PUBLISHED | 2026-01-05 | 2026-01-05 |
| cnt-002 | 3 exercices de respiration | FICHE | STRESS | PUBLISHED | 2026-01-12 | 2026-01-20 |
| cnt-003 | Hydratation au quotidien | ARTICLE | HYDRATATION | PUBLISHED | 2026-01-18 | 2026-01-18 |
| cnt-004 | Idées de petit-déjeuner équilibré | ARTICLE | NUTRITION | DRAFT | — | 2026-02-02 |
| cnt-005 | Préparer une marche active | CONSEIL | ACTIVITE | PUBLISHED | 2026-02-08 | 2026-02-08 |
| cnt-006 | Routine de déconnexion du soir | FICHE | SOMMEIL | DRAFT | — | 2026-02-14 |

## 8. Backlog Produit (HAC-BACKLOG-001, tout MUST sauf US-ADM-04)

| US | Besoin | Cas de référence |
| --- | --- | --- |
| AUTH-01 | se connecter, contexte depuis identité + rôle | Alex (ACTIVE/USER), Thomas (DISABLED) |
| AUTH-02 | message compréhensible si échec / indispo | mauvais identifiants, 503, requête incomplète |
| AUTH-03 | admin accède à son espace, USER ne contourne pas | Léa, Alex |
| PREF-01 | consulter ses préférences | pref-001 à 005 |
| PREF-02 | modifier ses préférences | pref-001 (Alex) |
| GOAL-01 | consulter ses objectifs | goal-001, 002, 009 (Alex) |
| GOAL-02 | créer un objectif | catégories / unités de 03_Objectifs |
| GOAL-03 | modifier un objectif actif + progression | goal-001 (Alex) |
| GOAL-04 | suspendre / clôturer | goal-004 (SUSPENDED), 006 et 009 (CLOSED) |
| CHAL-01 | consulter les défis, statuts distingués | chl-001 à 006 |
| CHAL-02 | détail d'un défi, action cohérente avec le statut | chl-001 (OPEN), 003 (UPCOMING), 004 (CLOSED) |
| CHAL-03 | rejoindre un OPEN, pas de doublon actif | chl-005 pour Alex ; chl-001 doublon ; chl-002 retour après sortie ; chl-003/004 refus |
| CHAL-04 | voir sa participation et sa progression | part-001, 004, 005, 009, 010 |
| CHAL-05 | quitter un défi ⇒ LEFT | part-006 |
| PROG-01 | synthèse perso sans classement | met-001 à 008 + objectifs/participations |
| PROG-02 | état vide si donnée absente | Alex sans WELLBEING_CHECKINS / HYDRATION_DAYS |
| ADM-01 | admin consulte les défis | Léa ; chl-001 à 006 |
| ADM-02 | admin crée un défi | structure de 04_Defis |
| ADM-03 | admin modifie un défi | chl-001 à 006 |
| ADM-04 *(SHOULD)* | admin gère un contenu | cnt-001 à 006 |

## 9. Écrans de référence (HAC-UX-001, 11 pages)

Cible fonctionnelle et visuelle, **pas** pixel-perfect. Fixé par Produit : parcours, rôles, infos à afficher,
hiérarchie des actions, états essentiels, identité HealthAI Coach, confidentialité, accessibilité,
responsive. Laissé à la Squad : framework, composants UI, interactions non précisées, chargements,
découpage, stockage.

Identité visuelle : logo HealthAI Coach (cœur/hexagone), **bleu marine foncé** (barre de navigation,
titres), **vert-bleu / teal** (boutons principaux), bleu (liens, objectifs), fond très clair, cartes
arrondies. Badges de statut : OPEN vert, UPCOMING orange, CLOSED gris ; ACTIVE bleu.

Parcours : USER P1 → P2 → P3 → P4 → P5 ; FUNCTIONAL_ADMIN P1 → P6. L'entreprise cliente n'accède à rien.

1. **Connexion** : « Bienvenue dans PULSE », encadré « Confidentialité — Votre employeur n'accède pas à vos
   données individuelles », champs *Adresse e-mail* / *Mot de passe*, bouton « Se connecter », échec =
   message clair, non technique, sans révéler l'existence du compte.
2. **Tableau de bord USER** : barre PULSE (Mon espace, Objectifs, Défis, Progression, nom de l'utilisateur),
   « Bonjour Alex », 4 cartes : Objectifs « 2 actifs » → Voir mes objectifs ; Défis « 1 participation
   active » → Découvrir les défis ; Progression « 4 jours de suivi » → Voir ma progression ; Préférences
   « Activité • rappels matin » → Modifier mes préférences. Ni info médicale, ni comparaison.
3. **Profil & préférences** : « Mes préférences », carte *Profil de référence* (nom, thème, notifications,
   rappel + moment, participation aux défis), listes Thème / Fréquence / Moment, interrupteurs
   Notifications / Participer aux défis, bouton « Enregistrer les modifications ».
4. **Objectifs** : « Mes objectifs », bouton « + Nouvel objectif », cartes (libellé, badge de statut,
   `actuel / cible`, barre de progression), formulaire « Créer / modifier un objectif » (Libellé, Catégorie,
   Valeur cible, Unité, Enregistrer).
5. **Défis** : « Défis disponibles », liste (titre, catégorie, badge statut) + panneau de détail (titre,
   statut, Objectif « 10 000 pas / jour », Période « 1 → 28 février 2026 », description, bouton
   « Rejoindre le défi » disponible **uniquement si statut et participation l'autorisent**).
6. **Progression** : « Ma progression — Semaine du 9 au 15 février », 4 tuiles (Jours actifs 5 jours,
   Série en cours 4 jours, Objectifs actifs 2, Défis actifs 1), bloc Objectifs (8 000 pas / jour, 78 %),
   bloc Défis (10 000 pas ensemble, 7 800 pas…), mention « Aucun classement entre salariés ».
7. **Administration** : « Administration PULSE — Léa Bernard • FUNCTIONAL_ADMIN », onglets Défis /
   Contenus (secondaire), bouton « + Créer un défi », tableau Titre / Catégorie / Statut / Période /
   Actions (Modifier ; **Consulter seulement pour un CLOSED**), bandeau « L'administration fonctionnelle
   ne donne aucun accès générique aux objectifs, préférences ou progressions individuelles ».
8. **États transverses** : état vide (« Aucun objectif actif » + action « Créer un objectif »), succès
   (« Défi rejoint », confirmation sans interrompre), erreur (« Service indisponible », sans stack trace),
   accès refusé (« Droits insuffisants » : l'action doit être réellement interdite). Responsive
   ordinateur → tablette → smartphone (hiérarchie stable, mise en page adaptable).

## 10. Exigences transverses (sujet §4)

- **Sécurité** : seulement les identifiants de démo ; aucun secret réel dans le dépôt ; validation des
  entrées côté application ; droits vérifiés au bon niveau (pas seulement l'UI) ; messages d'erreur sans
  info technique ; erreurs du contrat gérées ; réponses du service contrôlées ; jamais de mot de passe
  dans une réponse d'API.
- **UI / accessibilité** : fidèle aux maquettes, utilisable, cohérente, responsive, accessible (contrastes,
  navigation, libellés, formulaires, hiérarchie, états vides, erreurs). Ton non médicalisant, non
  culpabilisant ; actions engageantes explicites (rejoindre, quitter, suspendre, clôturer).
- **Qualité** : code lisible, versionné, documenté, conventions communes ; code PULSE et simulateur
  **identifiables séparément** ; appels auth **regroupés**.
- **Gestion de projet** : backlog réellement utilisé, itérations courtes, Git partagé, journal des décisions.
- **Données** : 100 % synthétiques ; séparation données individuelles / indicateurs agrégeables /
  informations d'entreprise.

## 11. Travaux et livrables

Travaux (§5) : prise en charge du dossier ; environnement reproductible + Git + stratégie de branches /
commits / revues + tableau de suivi + itérations ; simulateur ; interfaces ; composants métier ;
sécurisation / intégration / qualité (revues de code, vérifications automatisées simples, anomalies
critiques corrigées avant la revue) ; recette + préparation V2.

Anomalie **critique** = empêche un scénario REC-* **ou** enfreint §4.1 (sécurité) / §4.5 (données).

| Livrable | Contenu | Remarque |
| --- | --- | --- |
| L1 Note de prise en charge | éléments reçus, objectifs, ambiguïtés, hypothèses, risques, périmètre | L1 + L2 ≤ 5 pages, fusionnables |
| L2 Dossier de pilotage | backlog opérationnel, rôles, itérations, règles d'équipe, journal des arbitrages | |
| L3 Dépôt + environnement | historique Git, README, prérequis, installation, config, conventions, lancement PULSE + simulateur | |
| L4 PULSE V1 exécutable | appli + simulateur + intégration via HAC-API-001 | |
| L5 Note technique | organisation du code, composants, dépendances, intégration auth, sécurité, contrôles, limites | peut aller dans le README |
| L6 Dossier de recette | scénarios, résultats, critères vérifiés, anomalies, corrections, écarts | ≤ 5 pages |
| L7 Bilan + recommandations V2 | retour d'expérience, dette, limites, archi / données / services V2 | peut aller dans L8 |
| L8 Support de revue | démarche, choix, démo, recette, recommandations | |

## 12. Hors périmètre V1

Nouvelle étude de besoins, personas, parcours ou maquettes ; architecture interne du service d'auth ;
IAM / SSO / OAuth2 / OIDC / MFA ; architecture cible multicouche complète ; base relationnelle cible
détaillée ; stratégie NoSQL ; microservices ; conteneurisation industrielle ; CI/CD de production ;
Kubernetes / HA / supervision ; modèle d'IA ; portail employeur ; indicateurs RH individualisés ;
diagnostic médical ; app mobile native ; moteur de recommandations ; console d'admin complète.

**Nuance du prof (2026-12-18)** : il invite à conteneuriser dès le début avec une CI/CD **simple**. Ce n'est pas
contraire au sujet, qui n'exclut que la conteneurisation « industrielle » et le pipeline CI/CD « complet de mise
en production » (sujet, HAC-TECH-001 §5). L'industrialisation et la livraison en préproduction restent pour V3.
Détails et limites dans `regles/stack-et-perimetre.md`, section « Docker et CI ».

## 13. Ambiguïtés et risques repérés (matière pour L1)

1. Le backlog cite **RG-CHAL-09** et **ACC-CHAL-09**, absents de HAC-PROD-001 et HAC-ACC-001
   (probablement la *nb* sur le retour après LEFT). À signaler.
2. Retour après LEFT (chl-002 pour Alex, part-006) : **nouvelle participation ou réactivation** — choix à
   documenter.
3. Le statut d'un défi est **stocké** dans les données, cohérent avec la date du 15/02/2026. Le calculer à
   partir de la date du jour rendrait tous les défis CLOSED (on est fin 2026) ⇒ garder le statut fourni et
   géré par l'admin, ne pas le dériver de `today`.
4. RG-ADM-03 « statut cohérent » : cohérence statut ↔ période non définie précisément.
5. Mise à jour de la progression d'une **participation** : qui, comment ? Non précisé (ACC-CHAL-08 ne
   demande que la consultation). Sémantique de `progressValue` (cumul ? valeur du jour ? la maquette dit
   « 7 800 pas aujourd'hui »).
6. Réactivation d'un objectif SUSPENDED : optionnelle (RG-GOAL-06).
7. Quitter un défi CLOSED / UPCOMING, défi COMPLETED : règles non détaillées.
8. Comment l'utilisateur met à jour la progression d'un objectif : « selon le mécanisme retenu par la Squad ».
9. Le sujet cite un « HAC-PULSE-V1-001 – Ordre de mission » : c'est le cahier des charges lui-même (HAC-PULSE-V1).
10. Les mots de passe de démo sont en clair dans HAC-DATA-001 : autorisés en dev/recette, mais jamais
    renvoyés ni journalisés (le cours propose BCrypt pour ne pas les garder en clair).
11. Les catégories d'objectif sont celles des préférences ; la liste des **unités** n'est pas fermée
    (déduite des données).
12. 403 sur `/me` facultatif.
13. **Langage du back** (question de l'utilisateur, 2026-12-18) : aucune phrase n'impose Java / Spring à PULSE,
    présenté seulement comme le « backend historique » (sujet §1.2, HAC-TECH-001 §2, §3.2, §6). HAC-ACC-001 §2
    laisse « libre de ses choix d'implémentation », HAC-PROD-001 §1 n'impose pas « les composants techniques ».
    Mais HAC-PROD-001 §9 ne laisse libres que « les bibliothèques et composants utilisés dans le cadre de la
    pile technique validée par la Direction Technique », pile jamais définie ailleurs que par Java / Spring ;
    le sujet §1.1 dit aussi que la Squad n'a pas mandat pour « rouvrir tous les arbitrages techniques ».
    Ambiguïté technique ⇒ à trancher avec la « Direction Technique » (HAC-PROD-001 §11 ; en pratique le
    référent de la MSPR) et à noter en L1 / L2. Le simulateur, lui, est vu comme une boîte noire derrière
    HAC-API-001 (§2 : pas d'hypothèse sur son implémentation interne). **Tranché par l'équipe le
    2026-12-18 : Java / Spring Boot** pour PULSE et le simulateur, donc dans la pile existante (front : React
    + Vite).
