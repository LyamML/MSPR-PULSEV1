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

La dernière commande active le hook de `.githooks/`, qui efface les lignes `Co-authored-by` des messages de
commit.

### Agents de code

L'équipe code avec Claude Code et Codex, selon les consignes de `AGENTS.md`.

- Lancer l'agent à la racine du dépôt : c'est là qu'il lit ses réglages (`.claude/`, `.codex/`).
- Codex : déclarer le projet « de confiance » à la première ouverture, ou avec `/permissions`. Sans cela, les
  commandes bloquées de `.codex/rules/` ne s'appliquent pas.

## Lancer le projet

À venir avec l'itération 0 : `docker compose up --build -d`.

## Organisation du dépôt

- `AGENTS.md`, `CLAUDE.md`, `.agents/` : consignes des agents (règles et documentation)
- `docs/conception/` : dossier de conception
- `docs/journal.md` : décisions et travaux, les plus récents en haut
- `docs/notions-hors-cours.md` : éléments utilisés hors des cours de l'équipe, expliqués
