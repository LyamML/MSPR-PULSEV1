# Image Docker de auth-simulator, le simulateur du service d'authentification (issue #28, cours Docker : multi-stage).
#
# Même forme que le Dockerfile de pulse-api, sans rien partager avec lui : le simulateur est traité comme un
# service externe, avec sa propre image et son propre conteneur (ACC-QUAL-01, conception 04).
#
# Deux étapes : la première compile le projet avec le JDK et Maven, la seconde ne garde que le .jar et de quoi
# l'exécuter. Le code source, Maven et pom.xml restent dans la première, qui n'est pas dans l'image finale.
#
# Construire et lancer cette image seule, depuis la racine du dépôt :
#   docker build -t auth-simulator ./auth-simulator
#   docker run --rm -p 8082:8082 auth-simulator

# ---------- Étape 1 : compiler ----------

# eclipse-temurin est l'image officielle de Java (hors cours, stack connue de l'équipe).
# 21-jdk : Java 21 avec le compilateur. AS builder nomme l'étape, pour y prendre le .jar plus bas.
FROM eclipse-temurin:21-jdk AS builder

# Dossier de travail dans l'image, créé s'il n'existe pas ; les commandes suivantes s'y exécutent
WORKDIR /app

# Copie le dossier auth-simulator/ du poste dans /app, sauf ce que liste .dockerignore
COPY . .

# Compile, exécute les tests et crée target/auth-simulator-0.0.1-SNAPSHOT.jar (mvnw package, registre des notions).
# Un test en échec arrête la construction : l'image n'est pas créée.
RUN ./mvnw package

# ---------- Étape 2 : exécuter ----------

# 21-jre : Java 21 sans le compilateur, inutile pour exécuter. L'image finale est plus légère.
FROM eclipse-temurin:21-jre

WORKDIR /app

# Prend le .jar dans l'étape builder et le renomme app.jar, pour ne pas dépendre du numéro de version.
# L'étoile ne trouve qu'un fichier : l'autre que crée Spring Boot se termine par .jar.original.
COPY --from=builder /app/target/*.jar app.jar

# Crée un utilisateur « app » sans droits d'administration, sans dossier personnel (cours Docker, bonnes pratiques).
# Par défaut, un conteneur s'exécute en root : une faille de l'application donnerait alors tous les droits dessus.
RUN groupadd --system app && useradd --system --gid app --no-create-home app

# Tout ce qui suit, dont l'application, s'exécute avec cet utilisateur
USER app

# Indique le port écouté par l'application (server.port dans application.properties) : 8082, car pulse-api
# utilise 8081. C'est une information : le port s'ouvre sur le poste avec -p, ou avec ports dans compose.yaml.
EXPOSE 8082

# Commande lancée au démarrage du conteneur : exécute le .jar, qui contient l'application et son serveur Tomcat
CMD ["java", "-jar", "app.jar"]
