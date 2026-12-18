# 08 – Navigation et écrans

Sources : HAC-UX-001, HAC-PROD-001 §5 et §8, documents 06 et 07 de ce dossier.

Les écrans de référence fixent le contenu et la hiérarchie de chaque page ; ce document en déduit les
chemins du front, les règles d'accès côté interface et les états que chaque écran doit gérer.

## Carte de navigation

```mermaid
flowchart TB
    login["/login<br/>Connexion"]
    dashboard["/<br/>Mon espace"]
    preferences["/preferences<br/>Mes préférences"]
    goals["/goals<br/>Mes objectifs"]
    challenges["/challenges<br/>Défis disponibles"]
    challenge["/challenges/:challengeId<br/>Détail d'un défi"]
    progress["/progress<br/>Ma progression"]
    admin["/admin<br/>Administration – Défis"]
    adminForm["/admin/challenges/new<br/>/admin/challenges/:challengeId<br/>Créer, modifier ou consulter un défi"]
    adminContents["/admin/contents<br/>Contenus – SHOULD"]
    denied["Droits insuffisants"]

    login -- "USER" --> dashboard
    login -- "FUNCTIONAL_ADMIN" --> admin
    dashboard --> preferences
    dashboard --> goals
    dashboard --> challenges
    dashboard --> progress
    challenges --> challenge
    admin --> adminForm
    admin --> adminContents
    dashboard -. "USER sur une page /admin" .-> denied

    classDef user fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    classDef adminStyle fill:#e8f5f3,stroke:#0f766e,color:#0f5132
    classDef neutral fill:#ffffff,stroke:#57606a,color:#1f2328
    class dashboard,preferences,goals,challenges,challenge,progress user
    class admin,adminForm,adminContents adminStyle
    class login,denied neutral
```

La barre de navigation du salarié propose Mon espace, Objectifs, Défis, Progression et son nom ; celle
de l'administrateur affiche « Administration PULSE » et son rôle. Les deux comportent la déconnexion.

## Règles d'accès dans l'interface

| Situation | Comportement |
| --- | --- |
| Aucun jeton conservé | toute page renvoie vers `/login` |
| Jeton conservé au chargement | appel de `GET /api/v1/auth/me` : succès → espace du rôle ; `401` ou `403` → jeton effacé, retour à `/login` ; `503` → message « Service indisponible » et action « Réessayer », jeton conservé |
| `USER` sur une page `/admin…` | page « Droits insuffisants », sans appel aux routes d'administration |
| `FUNCTIONAL_ADMIN` sur une page du salarié | redirection vers `/admin` |
| Réponse `401` d'une route protégée | jeton effacé, retour à `/login` avec « Votre session a expiré. Reconnectez-vous. » |
| Réponse `403 AUTH_ACCOUNT_DISABLED` | jeton effacé, retour à `/login` avec le message du compte désactivé |
| Réponse `403 ACCESS_DENIED` | message « Droits insuffisants » ; la page reste affichée |
| Réponse `503` | message « Service indisponible », action « Réessayer » ; le jeton est conservé |

Ces règles améliorent l'expérience ; elles ne remplacent pas les contrôles de l'API (C-06).

La navigation par chemins utilise React Router, bibliothèque de routage pour React accordée par l'équipe
le 18/12/2026 (point T-07) : chaque écran a son adresse, le bouton retour et le rafraîchissement
fonctionnent.

## Écrans

| Écran | Chemin | Rôle | Appels à l'API | Actions | États à gérer |
| --- | --- | --- | --- | --- | --- |
| Connexion | `/login` | non connecté | `POST /auth/login` | Se connecter | champ obligatoire ; erreurs 400, 401, 403, 503 ; envoi en cours (bouton désactivé) |
| Mon espace | `/` | `USER` | `GET /me/progress`, `GET /me/preferences` | Voir mes objectifs, Découvrir les défis, Voir ma progression, Modifier mes préférences | chargement ; carte vide (« Aucun objectif actif ») |
| Mes préférences | `/preferences` | `USER` | `GET`, `PUT /me/preferences` | Enregistrer les modifications | chargement ; erreurs par champ ; confirmation d'enregistrement |
| Mes objectifs | `/goals` | `USER` | `GET`, `POST`, `PUT /me/goals…` | Nouvel objectif, Modifier, Mettre à jour la progression, Suspendre, Réactiver, Clôturer | liste vide avec « Créer un objectif » ; erreurs par champ ; confirmation des actions d'état |
| Défis disponibles | `/challenges` | `USER` | `GET /challenges` | Ouvrir un défi | liste vide ; badges `OPEN`, `UPCOMING`, `CLOSED` |
| Détail d'un défi | `/challenges/:challengeId` | `USER` | `GET /challenges/{id}`, `POST /me/participations`, `PUT /me/participations/{id}/status` | Rejoindre le défi, Quitter le défi | bouton selon `joinable` et `myParticipation` ; confirmation « Défi rejoint » ; refus 409, 422 |
| Ma progression | `/progress` | `USER` | `GET /me/progress` | — | état vide par indicateur ; aucun objectif ou défi actif ; mention « Aucun classement entre salariés » |
| Administration – Défis | `/admin` | `FUNCTIONAL_ADMIN` | `GET /admin/challenges` | Créer un défi ; Modifier ; Consulter (défi `CLOSED`) | liste vide ; bandeau sur l'absence d'accès aux données individuelles |
| Défi (administration) | `/admin/challenges/new`, `/admin/challenges/:challengeId` | `FUNCTIONAL_ADMIN` | `POST`, `GET`, `PUT /admin/challenges…` | Enregistrer | erreurs par champ ; lecture seule pour un défi `CLOSED` ; confirmation |
| Contenus (SHOULD) | `/admin/contents` | `FUNCTIONAL_ADMIN` | `GET`, `POST`, `PUT /admin/contents…` | Créer, Modifier, Publier | badges `DRAFT`, `PUBLISHED` |

Les chemins d'API sont abrégés : `/me/…` désigne `/api/v1/me/…`.

## Données affichées sur le tableau de bord

| Carte | Contenu | Source |
| --- | --- | --- |
| Objectifs | nombre d'objectifs actifs (« 2 actifs ») | `activeGoalCount` |
| Défis | nombre de participations actives (« 1 participation active ») | `activeParticipationCount` |
| Progression | série de suivi en cours (« 4 jours de suivi ») | indicateur `STREAK_DAYS` |
| Préférences | thème prioritaire et moment de rappel (« Activité • rappels matin ») | `priorityTheme`, `preferredMoment` |

## Exigences transverses

**Ton et contenu** (HAC-PROD-001 §8) : formulations ni médicales, ni culpabilisantes, ni anxiogènes ;
aucune comparaison entre salariés ; rappel de confidentialité sur l'écran de connexion ; toute action
engageante (rejoindre, quitter, suspendre, clôturer, publier) est nommée explicitement et suivie d'un
retour visible.

**Accessibilité** :

- chaque champ a un libellé associé ; les champs obligatoires sont signalés autrement que par la couleur ;
- les erreurs sont affichées à côté du champ concerné et annoncées aux lecteurs d'écran ;
- les statuts sont écrits en toutes lettres dans les badges, la couleur n'étant qu'un complément ;
- toutes les actions sont accessibles au clavier, avec un focus visible ;
- les contrastes respectent le niveau AA des WCAG ;
- une seule hiérarchie de titres par page (`h1` pour le titre de l'écran).

**Responsive** : une seule base d'écrans adaptée à trois largeurs (smartphone, tablette, ordinateur) ;
les cartes passent d'une colonne à une grille ; la navigation se replie sur smartphone ; la hiérarchie
des informations reste la même.

**Identité visuelle** (HAC-UX-001) : bleu marine pour la navigation et les titres, vert-bleu pour les
actions principales, bleu pour les liens et les objectifs, fond très clair, cartes arrondies ; badges
`OPEN` vert, `UPCOMING` orange, `CLOSED` gris, `ACTIVE` bleu.
