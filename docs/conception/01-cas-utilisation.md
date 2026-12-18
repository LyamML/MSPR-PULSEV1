# 01 – Cas d'utilisation

Sources : HAC-PROD-001 §4 et §5, HAC-BACKLOG-001, HAC-ACC-001.

## Acteurs

| Acteur | Nature | Description | Persona de référence |
| --- | --- | --- | --- |
| Salarié utilisateur | principal, humain | Salarié d'une entreprise cliente utilisant PULSE sur la base du volontariat. Rôle `USER`. | Alex Martin (`usr-10027`) |
| Administrateur fonctionnel | principal, humain | Collaborateur interne HealthAI Coach. Administre les défis et les contenus, sans accès aux données individuelles. Rôle `FUNCTIONAL_ADMIN`. | Léa Bernard (`adm-10001`) |
| Service d'authentification | secondaire, système | Service central existant, remplacé en V1 par le simulateur local qui respecte HAC-API-001. Fournit l'identité, le rôle et le jeton. | — |

L'entreprise cliente est une partie prenante mais pas un acteur : PULSE V1 ne lui offre aucun écran ni
aucune donnée (HAC-PROD-001 §4.3).

### Attentes des personas à respecter

| Persona | Attentes (HAC-PROD-001 §4) | Conséquence pour la conception |
| --- | --- | --- |
| Alex Martin | comprendre immédiatement son espace ; garder la maîtrise de ses préférences et de ses participations ; être informé clairement d'une erreur ; être assuré que son employeur ne voit rien | tableau de bord comme point d'entrée ; actions engageantes explicites et confirmées ; messages d'erreur sans détail technique ; rappel de confidentialité dès l'écran de connexion |
| Léa Bernard | consulter les éléments administrables ; créer ou modifier un défi ; contrôles simples sur les champs et les statuts ; aucun accès transversal aux données individuelles | espace d'administration distinct ; validation des champs avant enregistrement ; aucune route d'administration ne renvoie de donnée personnelle |

## Diagrammes

Un diagramme par domaine fonctionnel. UC01 et UC02 sont communs au salarié et à l'administrateur.

### Accès, préférences et progression

```mermaid
flowchart LR
    salarie["Salarié utilisateur<br/>USER"]:::actor
    auth["Service d'authentification<br/>simulateur en V1"]:::actor
    subgraph pulse["PULSE V1"]
        uc01(["UC01 Se connecter"]):::usecase
        uc02(["UC02 Se déconnecter"]):::usecase
        uc03(["UC03 Consulter son tableau de bord"]):::usecase
        uc04(["UC04 Consulter ses préférences"]):::usecase
        uc05(["UC05 Modifier ses préférences"]):::usecase
        uc18(["UC18 Consulter sa progression"]):::usecase
    end
    salarie --- uc01
    salarie --- uc02
    salarie --- uc03
    salarie --- uc04
    salarie --- uc18
    uc01 --- auth
    uc05 -. "«extend»" .-> uc04
    classDef actor fill:#ffffff,stroke:#1f2328,color:#1f2328
    classDef usecase fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    style pulse fill:#fafbfc,stroke:#57606a,color:#1f2328
```

### Objectifs personnels

```mermaid
flowchart LR
    salarie["Salarié utilisateur<br/>USER"]:::actor
    subgraph pulse["PULSE V1"]
        uc06(["UC06 Consulter ses objectifs"]):::usecase
        uc07(["UC07 Créer un objectif"]):::usecase
        uc08(["UC08 Modifier un objectif"]):::usecase
        uc09(["UC09 Mettre à jour la progression d'un objectif"]):::usecase
        uc10(["UC10 Suspendre un objectif"]):::usecase
        uc11(["UC11 Clôturer un objectif"]):::usecase
        uc12(["UC12 Réactiver un objectif"]):::usecase
    end
    salarie --- uc06
    salarie --- uc07
    salarie --- uc08
    salarie --- uc09
    salarie --- uc10
    salarie --- uc11
    salarie --- uc12
    classDef actor fill:#ffffff,stroke:#1f2328,color:#1f2328
    classDef usecase fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    style pulse fill:#fafbfc,stroke:#57606a,color:#1f2328
```

### Défis collectifs

```mermaid
flowchart LR
    salarie["Salarié utilisateur<br/>USER"]:::actor
    subgraph pulse["PULSE V1"]
        uc13(["UC13 Consulter les défis"]):::usecase
        uc14(["UC14 Consulter le détail d'un défi"]):::usecase
        uc15(["UC15 Rejoindre un défi"]):::usecase
        uc16(["UC16 Suivre sa participation"]):::usecase
        uc17(["UC17 Quitter un défi"]):::usecase
    end
    salarie --- uc13
    salarie --- uc16
    uc14 -. "«extend»" .-> uc13
    uc15 -. "«extend»<br/>[défi OPEN et aucune participation active]" .-> uc14
    uc17 -. "«extend»<br/>[participation ACTIVE et défi OPEN]" .-> uc16
    classDef actor fill:#ffffff,stroke:#1f2328,color:#1f2328
    classDef usecase fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    style pulse fill:#fafbfc,stroke:#57606a,color:#1f2328
```

### Administration fonctionnelle

```mermaid
flowchart LR
    admin["Administrateur fonctionnel<br/>FUNCTIONAL_ADMIN"]:::actor
    auth["Service d'authentification<br/>simulateur en V1"]:::actor
    subgraph pulse["PULSE V1"]
        uc01(["UC01 Se connecter"]):::usecase
        uc02(["UC02 Se déconnecter"]):::usecase
        uc19(["UC19 Consulter les défis administrables"]):::usecase
        uc20(["UC20 Créer un défi"]):::usecase
        uc21(["UC21 Modifier un défi"]):::usecase
        uc22(["UC22 Gérer les contenus – SHOULD"]):::usecase
    end
    admin --- uc01
    admin --- uc02
    admin --- uc19
    admin --- uc20
    admin --- uc22
    uc01 --- auth
    uc21 -. "«extend»<br/>[défi non clôturé]" .-> uc19
    classDef actor fill:#ffffff,stroke:#1f2328,color:#1f2328
    classDef usecase fill:#eef4fb,stroke:#0b3c5d,color:#0b3c5d
    style pulse fill:#fafbfc,stroke:#57606a,color:#1f2328
```

Toutes les fonctions, hors UC01, supposent un utilisateur authentifié dont le rôle est vérifié par l'API
à chaque requête (voir 05 et 06). Ce prérequis n'est pas répété par des relations `«include»`.

## Liste des cas d'utilisation

| Cas | Acteur | User stories | Parcours | Écran HAC-UX-001 |
| --- | --- | --- | --- | --- |
| UC01 Se connecter | salarié, administrateur | US-AUTH-01, US-AUTH-02, US-AUTH-03 | P1 | Connexion |
| UC02 Se déconnecter | salarié, administrateur | — (changement de compte pendant la recette) | — | barre de navigation |
| UC03 Consulter son tableau de bord | salarié | US-AUTH-01 | P1 | Tableau de bord |
| UC04 Consulter ses préférences | salarié | US-PREF-01 | P2 | Profil et préférences |
| UC05 Modifier ses préférences | salarié | US-PREF-02 | P2 | Profil et préférences |
| UC06 Consulter ses objectifs | salarié | US-GOAL-01 | P3 | Objectifs |
| UC07 Créer un objectif | salarié | US-GOAL-02 | P3 | Objectifs |
| UC08 Modifier un objectif | salarié | US-GOAL-03 | P3 | Objectifs |
| UC09 Mettre à jour la progression d'un objectif | salarié | US-GOAL-03 | P3 | Objectifs |
| UC10 Suspendre un objectif | salarié | US-GOAL-04 | P3 | Objectifs |
| UC11 Clôturer un objectif | salarié | US-GOAL-04 | P3 | Objectifs |
| UC12 Réactiver un objectif | salarié | RG-GOAL-06 (décision D-02) | P3 | Objectifs |
| UC13 Consulter les défis | salarié | US-CHAL-01 | P4 | Défis |
| UC14 Consulter le détail d'un défi | salarié | US-CHAL-02 | P4 | Défis |
| UC15 Rejoindre un défi | salarié | US-CHAL-03 | P4 | Défis |
| UC16 Suivre sa participation | salarié | US-CHAL-04 | P4 | Défis, Progression |
| UC17 Quitter un défi | salarié | US-CHAL-05 | P4 | Défis |
| UC18 Consulter sa progression | salarié | US-PROG-01, US-PROG-02 | P5 | Progression |
| UC19 Consulter les défis administrables | administrateur | US-ADM-01, US-AUTH-03 | P6 | Administration |
| UC20 Créer un défi | administrateur | US-ADM-02 | P6 | Administration |
| UC21 Modifier un défi | administrateur | US-ADM-03 | P6 | Administration |
| UC22 Gérer les contenus | administrateur | US-ADM-04 (SHOULD) | P6 | Administration, onglet Contenus |

## Descriptions textuelles

Les cas décrits ci-dessous sont ceux qui comportent des scénarios d'exception. Les autres cas sont des
consultations ou des modifications simples, couvertes par les diagrammes d'états (03) et le contrat
d'API (07).

### UC01 – Se connecter

| Rubrique | Contenu |
| --- | --- |
| Objectif | Ouvrir l'espace correspondant au rôle retourné par le service d'authentification. |
| Acteurs principaux | Salarié utilisateur, administrateur fonctionnel |
| Acteur secondaire | Service d'authentification |
| Références | US-AUTH-01 à 03 · RG-AUTH-01, 02, 03, 06 · ACC-AUTH-03 à 08, 12 à 16 · REC-01 à 05, REC-11 |
| Précondition | L'utilisateur n'a pas de session ouverte. |
| Postcondition | Le contexte utilisateur (identité, rôle) est établi ; le mot de passe n'est conservé nulle part. |

**Scénario nominal**

1. L'utilisateur ouvre PULSE ; le système affiche l'écran de connexion et le rappel de confidentialité.
2. L'utilisateur saisit son adresse e-mail et son mot de passe, puis valide.
3. Le système transmet les identifiants au service d'authentification.
4. Le service retourne l'identité, le rôle et un jeton d'accès.
5. Le système contrôle la réponse (champs présents, rôle connu, compte `ACTIVE`) et conserve le jeton pour la session.
6. Le système ouvre l'espace du rôle : tableau de bord pour `USER`, administration pour `FUNCTIONAL_ADMIN`.

**Scénarios d'exception**

| Point | Situation | Comportement |
| --- | --- | --- |
| 2a | Un champ est vide. | Le champ est signalé comme obligatoire ; le service n'est pas appelé. Retour au point 2. |
| 4a | Requête refusée comme invalide (400). | « Vérifiez votre adresse e-mail et votre mot de passe. » Retour au point 2. |
| 4b | Identifiants incorrects (401), que l'adresse existe ou non. | « Adresse e-mail ou mot de passe incorrect. » Retour au point 2. |
| 4c | Compte désactivé (403). | « Votre compte est désactivé : la connexion à PULSE n'est pas possible. » Fin du cas. |
| 4d | Service indisponible : réponse 503, absence de réponse ou réponse inattendue. | « Le service de connexion est momentanément indisponible. Réessayez dans quelques instants. » Fin du cas. Ce message reste distinct d'un refus d'identifiants (RG-AUTH-06). |

**Exigences non fonctionnelles** : saisie du mot de passe masquée ; aucun détail technique affiché ;
ni mot de passe ni jeton dans les journaux.

### UC07 – Créer un objectif

| Rubrique | Contenu |
| --- | --- |
| Objectif | Formaliser un résultat simple et mesurable que le salarié souhaite atteindre. |
| Acteur principal | Salarié utilisateur |
| Références | US-GOAL-02 · RG-GOAL-01, 02, 03, 08 · ACC-GOAL-02, 03, 04 · REC-07 |
| Précondition | Le salarié est connecté. |
| Postcondition | Un objectif `ACTIVE`, dont le propriétaire est l'utilisateur connecté, existe avec une progression à 0. |

**Scénario nominal**

1. Le salarié ouvre « Mes objectifs » et choisit « Nouvel objectif ».
2. Le système affiche le formulaire : libellé, catégorie, valeur cible, unité (unités de référence proposées).
3. Le salarié renseigne les champs et enregistre.
4. Le système contrôle les champs : tous obligatoires, valeur cible strictement positive.
5. Le système crée l'objectif à l'état `ACTIVE`, rattaché à l'utilisateur identifié par son jeton.
6. Le système affiche l'objectif dans la liste et confirme la création.

**Scénario d'exception**

| Point | Situation | Comportement |
| --- | --- | --- |
| 4a | Champ manquant, ou valeur cible vide, nulle, négative ou non numérique. | Erreur affichée près du champ concerné ; aucun objectif n'est créé. Retour au point 3. |

**Exigence non fonctionnelle** : le propriétaire n'est jamais transmis par le client ; il est déduit du jeton.

### UC15 – Rejoindre un défi

| Rubrique | Contenu |
| --- | --- |
| Objectif | Participer volontairement à un défi collectif ouvert. |
| Acteur principal | Salarié utilisateur |
| Références | US-CHAL-03 · RG-CHAL-02 à 05, note de RG-CHAL-08 · ACC-CHAL-03 à 06 · REC-08, REC-09 |
| Précondition | Le salarié est connecté et consulte le détail d'un défi. |
| Postcondition | Il existe exactement une participation `ACTIVE` pour ce salarié et ce défi. |

**Scénario nominal**

1. Le système affiche le détail du défi. Le bouton « Rejoindre le défi » n'est proposé que si le défi est `OPEN` et que le salarié n'y participe pas déjà.
2. Le salarié demande à rejoindre le défi.
3. Le système vérifie que le défi est `OPEN` et qu'aucune participation `ACTIVE` n'existe pour ce salarié et ce défi.
4. Le système crée une participation `ACTIVE`, avec une progression à 0 et la date du jour.
5. Le système confirme « Défi rejoint » et affiche la participation.

**Scénario alternatif**

| Point | Situation | Comportement |
| --- | --- | --- |
| 3a | Le salarié a quitté ce défi auparavant (participation `LEFT`). | Une nouvelle participation est créée (décision D-01). Suite au point 4. |

**Scénarios d'exception**

| Point | Situation | Comportement |
| --- | --- | --- |
| 3b | Défi `UPCOMING` ou `CLOSED`. | « Ce défi n'est pas ouvert aux inscriptions. » Aucune participation n'est créée. |
| 3c | Participation déjà active (action répétée ou appel direct à l'API). | « Vous participez déjà à ce défi. » Aucune participation n'est créée. |
| 3d | Défi inexistant. | « Ce défi est introuvable. » |

### UC18 – Consulter sa progression

| Rubrique | Contenu |
| --- | --- |
| Objectif | Donner au salarié une vision synthétique et strictement personnelle de sa progression. |
| Acteur principal | Salarié utilisateur |
| Références | US-PROG-01, US-PROG-02 · RG-PROG-01 à 04 · ACC-PROG-01 à 05 · REC-10 |
| Précondition | Le salarié est connecté. |
| Postcondition | Aucune donnée n'est modifiée. |

**Scénario nominal**

1. Le salarié ouvre « Ma progression ».
2. Le système récupère, pour l'utilisateur identifié par le jeton, les indicateurs de la dernière période disponible, ses objectifs et ses participations.
3. Le système affiche la période, les indicateurs, l'avancement des objectifs actifs (valeur actuelle, cible, pourcentage) et la progression dans les défis rejoints, avec la mention « Aucun classement entre salariés ».

**Scénarios alternatifs**

| Point | Situation | Comportement |
| --- | --- | --- |
| 2a | Un indicateur n'a pas de donnée pour la période. | L'indicateur est affiché en état vide (« Pas encore de donnée cette semaine »), sans erreur. |
| 2b | Aucun objectif actif. | État vide « Aucun objectif actif » avec l'action « Créer un objectif ». |
| 2c | Aucune participation active. | État vide avec l'action « Découvrir les défis ». |

**Exigences non fonctionnelles** : aucune comparaison avec d'autres salariés ; formulations ni
médicalisantes ni culpabilisantes (HAC-PROD-001 §8).

### UC20 – Créer un défi

| Rubrique | Contenu |
| --- | --- |
| Objectif | Enrichir l'offre de défis proposée aux salariés. |
| Acteur principal | Administrateur fonctionnel |
| Références | US-ADM-02 · RG-ADM-01, 02, 03, 06 · ACC-ADM-01, 02, 04, 05 · REC-11, REC-13 |
| Précondition | L'administrateur est connecté avec le rôle `FUNCTIONAL_ADMIN`. |
| Postcondition | Le défi apparaît dans la liste d'administration et dans la liste des défis des salariés. |

**Scénario nominal**

1. Dans « Administration », l'administrateur choisit « Créer un défi ».
2. Le système affiche le formulaire : titre, catégorie, description, date de début, date de fin, valeur cible, unité, statut (`UPCOMING` ou `OPEN`).
3. L'administrateur renseigne les champs et enregistre.
4. Le système contrôle les champs : tous obligatoires, valeur cible strictement positive, date de début antérieure ou égale à la date de fin, statut autorisé à la création.
5. Le système crée le défi ; son créateur est l'administrateur identifié par le jeton.
6. Le système affiche le défi dans la liste et confirme la création.

**Scénarios d'exception**

| Point | Situation | Comportement |
| --- | --- | --- |
| 4a | Champ manquant ou valeur incohérente. | Erreurs affichées près des champs concernés ; aucun défi n'est créé. Retour au point 3. |
| 1a | Un salarié appelle directement la fonction, sans passer par l'interface. | Refus « Droits insuffisants » (403) ; aucune donnée n'est modifiée (ACC-ADM-02). |
