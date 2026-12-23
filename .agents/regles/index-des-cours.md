# Index des cours

Ce qui figure dans le vault des cours (`../cours-epsi/`, voir `regles/code-autorise.md`), cours par cours :
c'est la catégorie 1 de `regles/code-autorise.md`. Index établi le 2026-12-18 à partir de toutes les notes et
des trois PDF Java. La note du vault fait foi : en cas de doute, ou quand le vault change (nouveau cours,
nouvelle note), la relire et mettre cet index à jour.

Les dossiers cités dans les titres sont rangés dans le vault sous des dossiers numérotés : `Docker/` se trouve
dans `2 - Outils/`, `Python/` dans `1 - Développement/`, etc.

Certaines notes sont des compléments ajoutés après coup, pas le support du prof : la note Java J2 (presque
entière), « Intégration continue » et « DevOps ». Elles comptent comme cours ; quand le support du prof existe,
c'est lui qui prime.

## Outils et commandes

| Besoin | Commande / élément du cours |
| --- | --- |
| JDK | Java **21** (LTS), `java -version`, `javac -version`, `javac Application.java`, `java Application` |
| Build | **Maven**, `pom.xml`, wrapper `mvnw` / `.\mvnw.cmd spring-boot:run`, `mvn -v` |
| Projet | généré sur start.spring.io : Maven, Java 21, Spring Boot **4.2.0** (dernière 4.x stable), group `fr.epsi` |
| Base (J4) | Docker Desktop, `compose.yaml`, `docker compose up -d / ps / logs db / stop / down / down -v`, `docker compose exec db psql -U ...` (`\dt`, `\d`, `\q`) |
| Tests d'API | **Postman** : collections, variables `{{baseUrl}}`, `{{token}}`, *Collection Runner*, scripts *Post-response* (`pm.test`, `pm.response.to.have.status(201)`, `pm.response.json()`, `pm.collectionVariables.set`), *Authorization: Bearer Token*, *Inherit auth from parent*, *No Auth* |

## Java J1 — Le langage

- Classe + point d'entrée : `public class X { public static void main(String[] args) { ... } }`, `System.out.println(...)`.
- `package fr.epsi.xxx;` — le chemin `src/main/java/fr/epsi/...` reproduit le package.
- Types : `int`, `double`, `boolean`, `char`, `String`, `var`. Division entière (`5 / 2`), `5.0 / 2`,
  conversion implicite (`double d = i;`), cast `(int) 3.9`.
- Ternaire `cond ? a : b` ; `switch` qui renvoie une valeur (`case "C" -> ...; default -> ...;`).
- Boucles : `for (int i = 0; i < n; i++)`, `while`, `do { } while`, for-each `for (X x : liste)`.
- Tableaux : `new double[3]`, `int[] x = {1, 2}`, `length`, `Arrays.binarySearch(tableauTrié, valeur)`.
- Surcharge, `static`, `static final` (constante), portée des variables.
- Collections : `List`/`ArrayList`, `Set`/`HashSet`, `Map`/`HashMap` ; `add`, `contains`, `put`, `get`.
- Classe : attributs `private`, constructeur avec `this.x = x`, getters, méthode qui protège une règle
  (`if (amount <= 0) return;`), `+=`, `@Override public String toString()`.
- Visibilité : `private`, *(package)*, `protected`, `public`.
- Héritage : `extends`, `super(...)`, `@Override`, polymorphisme, `instanceof`, `equals` + `hashCode`.
- Classe abstraite, `interface` (méthodes `default`), `enum` avec méthode et `switch (this)`.

## Java J2 — Robustesse et conception

- Exceptions : vérifiée `class XException extends Exception { XException(String m) { super(m); } }`,
  `throws`, `throw new IllegalArgumentException("...")`, `try { } catch (X e) { } finally { }`,
  `e.getMessage()`. Non vérifiées : `RuntimeException`, `NullPointerException`, `IllegalArgumentException`.
  **Interdit par le cours** : `catch (Exception e) { }` vide.
- Fichiers : `Path.of("x.csv")`, `Files.writeString(path, texte)`, `Files.readAllLines(path)`,
  try-with-resources `try (BufferedReader reader = Files.newBufferedReader(path))`, `reader.readLine()`,
  `IOException`, `System.err.println`.
- Annotations citées : `@Override`, `@Test` (JUnit, **cité seulement**), `@RestController`, `@Service`, `@Entity`, `@Id`.
- SOLID (S, O, L, I, D) ; **D** : `interface Notifier`, implémentations, injection par constructeur
  dans un attribut `private final`.
- Design patterns : familles Création / Structure / Comportement ; **Strategy + Factory**
  (`static FeePolicy create(String type) { return switch (type) { ... default -> throw new IllegalArgumentException(...); }; }`).
- ORM / JPA : `@Entity`, `@Table(name = "...")`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`,
  `@Column(nullable = false)`, `@ManyToOne`.

## Java J3 — API REST et Spring Boot

- HTTP : requête (ligne, en-têtes, corps), réponse, URL, verbes GET/POST/PUT/PATCH/DELETE, codes
  200/201/204/400/401/403/404/409/415/422/500, JSON, REST sans état, en-tête `Location`.
- `pom.xml` : parent `spring-boot-starter-parent` 4.2.0, `spring-boot-starter-webmvc`.
- `@SpringBootApplication` + `SpringApplication.run(XApplication.class, args)` ; contrôleurs **sous** le package principal.
- `application.properties` : `spring.application.name`, `server.port`, `spring.mvc.problemdetails.enabled=true`.
- Contrôleur : `@RestController`, `@RequestMapping("/api/...")`, `@GetMapping`, `@PostMapping`,
  `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestBody`, `@RequestParam` (hors support, cité).
- `record` (DTO, `request.title()`), `public record MessageResponse(String message) {}`.
- `ResponseEntity.created(location).body(x)`, `ResponseEntity.noContent().build()`, `URI.create("/api/x/" + id)`.
- Erreur : `throw new ResponseStatusException(HttpStatus.NOT_FOUND, "...")` ; format ProblemDetail.
- Trois couches : `@RestController` → `@Service` → `@Repository` ; injection **par constructeur**, attribut `final`.
- Repository en mémoire : `Map<Long, X> = new LinkedHashMap<>()`, `private long nextId = 1;`,
  `findAll()` → `new ArrayList<>(map.values())`, `findById` → `Optional.ofNullable(map.get(id))`,
  `save` (attribue l'id si `null`, `nextId++`, `put`).
- `Optional` : `isPresent()`, `orElseThrow(() -> new ...)`, `filter(x -> ...)` (vu au J4).
- DAO : `interface ArticleDAO` + implémentations `ArticleSqlDAO` / `ArticleCsvDAO`.
- Service : `findById` + `orElseThrow`, `create(request)` → `repository.save(new X(null, ...))`, `update` → setters + `save`.
- Entité / DTO / Mapper : DTO d'entrée (sans id), de sortie (liste, détail), mapper statique
  `public static XListeDTO versListeDTO(XEntity e)`.
- Validation à l'API (le front ne suffit pas), `@Valid`, `@NotBlank`, `@Size`.
- `BigDecimal` : `new BigDecimal("8.90")`, `add`, `subtract`, `compareTo`, `BigDecimal.ZERO`.
- SQL : `INSERT`, `UPDATE ... WHERE`, `DELETE ... WHERE`, `ON CONFLICT ... DO UPDATE SET ... EXCLUDED ... RETURNING`, `MERGE`.

## Java J4 — Base de données et sécurité

- Docker : `compose.yaml` avec `postgres:17`, `POSTGRES_DB/USER/PASSWORD`, `ports: "5432:5432"`, volume nommé.
- Dépendances : `spring-boot-starter-data-jpa`, `org.postgresql:postgresql` (`runtime`),
  `spring-boot-starter-validation`, `spring-boot-starter-security`,
  `spring-boot-starter-security-oauth2-resource-server`.
- Propriétés : `spring.datasource.url/username/password`, `spring.jpa.hibernate.ddl-auto=update|create-drop`,
  `spring.jpa.show-sql=true`, `spring.jpa.open-in-view`, `app.jwt.secret=${JWT_SECRET}`.
- Entité : `@Entity`, `@Id`, `@GeneratedValue(...)`, `@Column(nullable = false, unique = true)`,
  constructeur `protected X() { }`.
- Repository : `interface XRepository extends JpaRepository<X, Long>` ; fournis : `findAll`, `findById`,
  `count`, `save`, `deleteById`, `existsById` ; méthodes dérivées `existsByX`, `findByX`,
  `findByXContainingIgnoreCase`, `findByAuthorIdOrderByTitleAsc`.
- Données de démarrage : `@Component class DemoDataLoader implements CommandLineRunner`,
  `public void run(String... args)`, `if (repository.count() == 0)`.
- Relations : `@ManyToOne(fetch = FetchType.LAZY, optional = false)`, `@JoinColumn(name = "...")`,
  `@OneToMany(mappedBy = "...", cascade = CascadeType.REMOVE)`, `@ManyToMany`, `@JoinTable(...)`,
  `@JsonIgnore`, `Set<X> = new HashSet<>()`, méthode d'ajout qui garde les deux côtés cohérents.
- DTO de sortie : `record XResponse(...) { public static XResponse from(X x) { ... } }`.
- `@Transactional`, `@Transactional(rollbackFor = Exception.class)`.
- Mots de passe : `PasswordEncoder encoder = new BCryptPasswordEncoder();`, `encode`, `matches`.
- Configuration : `@Configuration`, `@Bean`, `@Value("${cle}")`, `SecretKey`, `SecretKeySpec`,
  `secret.getBytes(StandardCharsets.UTF_8)`, `JwtEncoder`/`NimbusJwtEncoder`/`ImmutableSecret`,
  `JwtDecoder`/`NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build()`.
- Jeton : `Instant.now()`, `now.plus(60, ChronoUnit.MINUTES)`, `JwtClaimsSet.builder().issuer().issuedAt().expiresAt().subject().claim().build()`,
  `JwsHeader.with(MacAlgorithm.HS256).build()`, `encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue()`.
- Route de login : `@Valid @RequestBody LoginRequest`, `findByUsername(...).filter(u -> passwordEncoder.matches(...)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects"))`
  — même message que le compte existe ou non.
- `SecurityFilterChain filterChain(HttpSecurity http) throws Exception` : `csrf(csrf -> csrf.disable())`,
  `sessionManagement(... SessionCreationPolicy.STATELESS)`, `authorizeHttpRequests(auth -> auth.requestMatchers("...").permitAll().requestMatchers(HttpMethod.DELETE, "...").hasAuthority("SCOPE_ADMIN").anyRequest().authenticated())`,
  `oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))`, `http.build()`. Règles lues de haut en bas.
- 401 (qui êtes-vous ?) vs 403 (avez-vous le droit ?).
- Validation : `@NotNull`, `@NotBlank(message = "...")`, `@Size(max = ..., message = ...)`, `@Positive`,
  `@PositiveOrZero`, `@Min`, `@Max`, `@Email` ; `Integer` plutôt que `int` pour `@NotNull` ;
  `@Valid` → `MethodArgumentNotValidException`.
- Exceptions métier : `class XNotFoundException extends RuntimeException { ... super("..."); }` (sans parler de HTTP).
- Gestion centralisée : `@RestControllerAdvice`, `@Order(Ordered.HIGHEST_PRECEDENCE)`, `@ExceptionHandler(X.class)`,
  `ProblemDetail.forStatusAndDetail(HttpStatus.X, msg)`, `problem.setTitle(...)`, `problem.setProperty("errors", map)`,
  `e.getBindingResult().getFieldErrors()`, `FieldError`, `error.getField()`, `error.getDefaultMessage()`.
- Codes : 400 (invalide), 404 (inexistant), 409 (doublon), 422 `HttpStatus.UNPROCESSABLE_CONTENT` (règle métier refusée), 500.
- Filtre : `@Component`, `@Order(Ordered.HIGHEST_PRECEDENCE)`, `extends OncePerRequestFilter`,
  `doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException`,
  `chain.doFilter(request, response)`, `System.currentTimeMillis()`, `request.getRequestURI()`.
- Journal : `private static final Logger log = LoggerFactory.getLogger(X.class);`, `log.info/warn/error("... {}", valeur)`.
  **Jamais** de mot de passe, de jeton ni d'en-tête `Authorization` dans les journaux.

## Java — ajouts des PDF de support (absents des notes)

- J1 : `import java.util.List;` ; `Scanner` lu dans `while (sc.hasNextInt())` ; `set.size()` ; égalité métier
  `public boolean equals(Object o) { if (!(o instanceof Account autre)) return false; return iban.equals(autre.iban); }`
  avec `public int hashCode() { return iban.hashCode(); }` ; `@Enumerated` cité (enum stocké en base avec JPA).
- J3 : `liste.stream().filter(b -> b.getId().equals(id)).findFirst().orElse(null)`, puis la forme
  `.findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "..."))`.

## Docker (`Docker/`)

- Commandes : `docker build .` (`docker image build`, `-f chemin/Dockerfile`, `-q`) ; `docker images`,
  `docker image rm` / `docker rmi` ; `docker run` avec `-p 8080:80`, `-d`, `--name`, `--network`,
  `-v volume:/chemin`, `-e CLE=valeur` / `--env` ; `docker ps -a`, `docker container ls / start / stop / rm / prune` ;
  `docker volume ls / create / inspect / rm / prune` ; `docker network ls / create` ; `docker logs`,
  `docker inspect`, `docker exec -it <nom> sh` ; `docker system prune`.
- Dockerfile : `FROM image:tag` (image officielle, version précise plutôt que `latest`, Alpine si compatible),
  `ARG`, `LABEL`, `ENV`, `RUN` (formes shell et exec, `--no-cache`, `RUN --mount=type=bind,...`), `COPY src dest`,
  `COPY --from=etape`, `WORKDIR`, `EXPOSE`, `ENTRYPOINT`, `CMD ["executable", "param"]`, `STOPSIGNAL`,
  `HEALTHCHECK [OPTIONS] CMD ...`, `USER` (utilisateur non root :
  `groupadd --system app && useradd --system --gid app --no-create-home app && chown -R app:app /app`),
  multi-stage (`FROM ... AS builder` puis `COPY --from=builder`), instructions ordonnées pour le cache.
  Rappel du cours : JDK et Maven sont inutiles dans l'image finale, `pom.xml` n'a pas à y rester.
- `.dockerignore` (`.git`, `*.md`, clés, fichiers de configuration locaux).
- `compose.yaml` : `services`, `image`, `build: .` ou `build:` avec `context` et `dockerfile`,
  `ports: ["8000:5000"]`, `environment`, `env_file: .env`, `depends_on`, `volumes` (et volumes nommés),
  `restart`, `container_name`, `working_dir`, `command`, `entrypoint`, `networks` (réseau externe),
  `include`, `develop.watch`. Commandes : `docker compose up -d`, `up --build -d`, `up --watch -d`,
  `-f fichier.yml`, `logs -f <service>`, `stop`, `down`, `down -v`.
- Compléments : `depends_on` n'attend pas qu'un service soit prêt (prévoir un healthcheck) ; un `.env` ne
  contient aucun secret commité ; secrets de build via BuildKit ; `docker scout cves <image:tag>`.
- Swarm (`Docker - Swarm.md`) : `docker swarm`, `node`, `service`, `stack deploy`, `secret`, `config`.
  Autorisé, mais l'orchestration est hors périmètre de V1.

## Git et GitHub (`Git et GitHub/`)

- Base : `git init`, `clone`, `remote add / -v / remove / set-url`, `add`, `status`, `commit -m`, `--amend`,
  `log --oneline`, `push -u`, `pull` (`--rebase`), `fetch`, `branch`, `checkout -b`, `switch -c`.
- Avancé : `git config` (alias, `core.editor`), `diff`, `cherry-pick`, `revert`, `rebase -i`,
  `merge --squash`, `tag` (SemVer `MAJEUR.MINEUR.CORRECTIF`, `git push origin --tags`), hooks
  (`.git/hooks`, `commit-msg`), branches `main` / `develop` / `feature/…` / `release/…` / `hotfix/…`.
- GitHub : `README.md` (nom, phrase d'usage, capture, Stack, Installation, Lancer le projet), `LICENSE`.
- Intégration continue (note complément) : GitHub Actions dans `.github/workflows/ci.yml` avec `name`,
  `on:` (`push: branches: [main]` et `pull_request:`), `jobs`, `runs-on: ubuntu-latest`, `steps`,
  `uses: actions/checkout@v7`, `uses: actions/setup-node@v7` avec `with`, `run: ...`. Secrets dans
  *Settings → Secrets and variables → Actions*, jamais dans le fichier. Protection de branche : pas de
  fusion dans `main` si le pipeline échoue. Pipeline rapide. Scan des dépendances. Husky
  (`npm install --save-dev husky`, `npx husky init`, `.husky/pre-commit`).

## Outillage (`Outillage/`)

- Ligne de commande : `ls -lrta`, `cd`, `pwd`, `mkdir`, `touch`, `cp -r`, `mv`, `rm -rf`, `cat`, `less`,
  `grep`, `commande1 | commande2`, `nano`, `vi`.
- Variables d'environnement : `$env:NOM` et `Get-ChildItem Env:` (PowerShell), `export` et `echo $PATH`
  (bash). Fichier `.env` ignoré par `.gitignore`, `.env.example` versionné avec des valeurs vides
  (`DB_PASSWORD=`). Fichiers de verrouillage des dépendances versionnés.

## Sécurité (`Sécurité/`)

- OWASP Top 10 2025, de A01 (contrôle d'accès défaillant : vérifier les droits côté serveur) à A10 (cas
  exceptionnels mal gérés : échouer de façon sûre). A02 configuration, A03 chaîne logicielle (versions
  verrouillées, scans dans la CI), A04 cryptographie, A05 injection, A07 authentification, A09 journaux.
  OWASP API Security Top 10:2023, ASVS 5.0.
- Contrôle d'accès inclus dans la requête elle-même (exemple JavaScript) : chercher par identifiant **et**
  par propriétaire, sinon 404. Pour PULSE : l'identité vient du jeton.
- Requêtes paramétrées (exemple C#) plutôt que concaténation ; mots de passe hachés avec Argon2id ou
  bcrypt, jamais SHA-256 seul.
- Cookies `HttpOnly` / `Secure` ; une session se termine côté serveur ; JWT : en-tête et contenu lisibles
  par tous, signature à vérifier avant chaque usage.

## Web et données (`Web et données/`)

- HTTP : ports 80 / 443, verbes GET / POST / PUT / PATCH / DELETE, ressource `/cats/13`, codes 200 / 201 /
  400 / 401 / 403 / 404 / 500. SQL : `INSERT`, `UPDATE`, `DELETE`, `MERGE`. Ports 3306 / 5432.

## Conception (`Conception/`)

- MVC : routeur, modèle, vue, contrôleur.
- POO, avec un exemple **JavaScript** : `class`, champ privé `#couleur`, `constructor`, `this`, méthode,
  `console.log` avec un gabarit `${...}`, `const x = new Classe("...")`. C'est **le seul code front** du vault.

## UML (`UML/`)

- Diagrammes Mermaid : `classDiagram`, `stateDiagram-v2`, `sequenceDiagram`, `flowchart`. Notations :
  visibilité `+ - #`, multiplicités `0..*`, `<<include>>` / `<<extend>>`, `événement [garde] / action`,
  fragments `alt` / `opt` / `loop`. Utile pour la documentation (README, L5), pas pour le code.

## Python (`Python/`)

- Autorisé, mais hors de la pile de PULSE : bases, objets, `property`, exceptions, fichiers et module `os`,
  expressions régulières, itérateurs et générateurs, closures et décorateurs, bonnes pratiques.

## Cours sans code

- Agile et DevOps (Scrum, Kanban, WBS, DevOps, indicateurs DORA) : utile pour L2 (backlog, itérations, rôles).
- UX-UI (maquettage, boutons, accessibilité) : utile pour les écrans.
- Anglais, Communication, Suriia : rien pour PULSE.

