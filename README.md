# PULSE V1 — Coach & Challenges

Application web responsive de HealthAI Coach : chaque salarié consulte et règle ses préférences, suit ses
objectifs, rejoint des défis collectifs et voit sa progression, sans que son employeur accède à ses données
individuelles. Projet de la Squad Lyam, Alan et Kevin (EPSI, B3 CDA, MSPR TPRE501, 2026-2027).

> En construction : itération 0, mise en place du dépôt.

## Stack

- `pulse-front` : React + Vite (JavaScript) et React Router, servi par nginx
- `pulse-api` : Java 21, Spring Boot 4.2.0, Maven
- `auth-simulator`, simulateur du service d'authentification (contrat HAC-API-001) : Java 21, Spring Boot 4.2.0
- Docker et `compose.yaml` ; intégration continue GitHub Actions ; tests JUnit 5 et Postman

## Installation

Prérequis : Git, Docker Desktop, Java 21 et Node.js (versions précisées avec les projets).

```powershell
git clone https://github.com/LyamML/MSPR-PULSEV1.git
cd MSPR-PULSEV1
git config core.hooksPath .githooks
```

La dernière commande active le hook de `.githooks/` : il efface les lignes `Co-authored-by` des messages de commit
et refuse un titre qui ne suit pas le format `type(portée): description (#issue)`
(`.agents/regles/git-et-revue.md`, « Format des messages »).

### Cours de l'équipe

Les agents vérifient dans les notes de cours ce qu'ils ont le droit d'utiliser. Ces notes sont dans un dépôt
privé, `LyamML/Cours-EPSI` (accès à demander à Lyam), à cloner **à côté** de celui-ci, sous le nom `cours-epsi` :

```powershell
git clone https://github.com/LyamML/Cours-EPSI.git ../cours-epsi
```

```text
dossier parent, au choix/
├── MSPR-PULSEV1/
└── cours-epsi/
```

Commande à lancer à la racine de ce dépôt. Pour récupérer les nouveaux cours : `git -C ../cours-epsi pull`.

### Agents de code

L'équipe code avec Claude Code et Codex, selon les consignes de `AGENTS.md`.

- Lancer l'agent à la racine du dépôt : c'est là qu'il lit ses réglages (`.claude/`, `.codex/`).
- Codex : déclarer le projet « de confiance » à la première ouverture, ou avec `/permissions`. Sans cela, les
  commandes bloquées de `.codex/rules/` ne s'appliquent pas.

## Lancer le projet

À venir avec l'itération 0 : `docker compose up --build -d`.


### Simulateur d'authentification seul

À lancer depuis la racine du dépôt ; il répond ensuite sur http://localhost:8082 :

```powershell
cd auth-simulator
.\mvnw.cmd spring-boot:run
```

### API de PULSE seule

Prérequis : Java 21. Maven n'est pas à installer, `mvnw.cmd` le télécharge au premier lancement. À lancer depuis
la racine du dépôt ; l'API répond ensuite sur http://localhost:8081 :

```powershell
cd pulse-api
.\mvnw.cmd spring-boot:run
```

Tant qu'aucune route n'existe, elle répond `404` : c'est normal. `Ctrl + C` l'arrête, et `.\mvnw.cmd package`
compile le projet et exécute ses tests.

Erreur « JAVA_HOME environment variable is not defined correctly » juste après l'installation de Java : fermer
puis rouvrir l'application qui contient le terminal.

## Organisation du dépôt

- `pulse-api/` : API REST de PULSE
- `AGENTS.md`, `CLAUDE.md`, `.agents/` : consignes des agents (règles et documentation)
- `docs/conception/` : dossier de conception
- `docs/journal.md` : décisions et travaux, les plus récents en haut
- `docs/notions-hors-cours.md` : éléments utilisés hors des cours de l'équipe, expliqués
