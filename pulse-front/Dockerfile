# Image Docker de pulse-front, les écrans de PULSE (issue #28, cours Docker : multi-stage).
#
# Deux étapes : la première compile le projet React avec Node.js, la seconde ne garde que les fichiers obtenus
# (HTML, CSS, JavaScript) et nginx pour les servir. Node.js et node_modules ne sont pas dans l'image finale.
#
# Cette image se lance avec les autres, par docker compose up --build -d à la racine du dépôt : seule, nginx
# s'arrêterait au démarrage, faute de trouver pulse-api (voir nginx.conf).

# ---------- Étape 1 : compiler ----------

# Node.js 26 sur Alpine, une distribution Linux légère (cours Docker, bonnes pratiques).
# AS builder nomme l'étape, pour y prendre les fichiers compilés plus bas.
FROM node:26-alpine AS builder

# Dossier de travail dans l'image, créé s'il n'existe pas ; les commandes suivantes s'y exécutent
WORKDIR /app

# Copie d'abord package.json et package-lock.json seuls. Docker garde en cache le résultat de chaque instruction :
# tant que ces deux fichiers ne changent pas, npm ci n'est pas refait, même si le code des écrans a changé.
COPY package.json package-lock.json ./

# Installe exactement les versions inscrites dans package-lock.json, les mêmes sur les trois postes
RUN npm ci

# Copie le reste du dossier pulse-front/, sauf ce que liste .dockerignore
COPY . .

# Lance le script « build » de package.json : Vite compile les écrans et écrit le résultat dans dist/
RUN npm run build

# ---------- Étape 2 : servir ----------

# nginx : le serveur web du cours Docker, dans la même version
FROM nginx:1.26

# Remplace la configuration par défaut de nginx par la nôtre : relais /api et adresses du front
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Prend les fichiers compilés dans l'étape builder et les place dans le dossier que nginx sert
COPY --from=builder /app/dist /usr/share/nginx/html

# Indique le port écouté par nginx (listen dans nginx.conf).
# C'est une information : compose.yaml l'ouvre sur le port 8080 du poste.
EXPOSE 80

# Pas de CMD : celle de l'image nginx s'applique et démarre le serveur.
# Pas de USER non plus : nginx démarre en root pour ouvrir le port 80, puis confie de lui-même les requêtes à des
# processus lancés avec l'utilisateur « nginx », sans droits d'administration.
