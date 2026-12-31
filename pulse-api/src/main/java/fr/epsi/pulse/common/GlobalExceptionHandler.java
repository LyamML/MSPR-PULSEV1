package fr.epsi.pulse.common;

import fr.epsi.pulse.auth.AuthAccountDisabledException;
import fr.epsi.pulse.auth.AuthBadRequestException;
import fr.epsi.pulse.auth.AuthInvalidCredentialsException;
import fr.epsi.pulse.auth.AuthInvalidTokenException;
import fr.epsi.pulse.auth.AuthUnavailableException;
import fr.epsi.pulse.auth.InsufficientRightsException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les erreurs connues de PULSE en réponses HTTP (cours Java J4, « Regrouper les erreurs »).
 *
 * Quand un contrôleur, ou un service qu'il appelle, lève une exception, Spring cherche ici la méthode prévue pour
 * elle et envoie son résultat au front. Statuts, codes et messages suivent la conception 07, « Catalogue des
 * erreurs ».
 *
 * Responsabilité unique (SOLID, S) : c'est ici que se choisit le statut HTTP d'une erreur. Les exceptions disent ce
 * qui s'est passé, sans parler de HTTP. Chaque fonctionnalité (goal, challenge…) ajoutera ici les siennes.
 *
 * Aucune méthode n'écrit dans le journal : une erreur de validation contient les valeurs saisies, donc parfois un mot
 * de passe (conception 06, « Journalisation »).
 */
// Appliqué à tous les contrôleurs ; ce que renvoient les méthodes devient le JSON de la réponse
@RestControllerAdvice
// Passe avant le gestionnaire fourni par Spring Boot, qui répondrait sinon à notre place aux erreurs de validation,
// sans le détail par champ (cours Java J4, encadré sur @Order)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /**
     * Un champ reçu ne respecte pas les règles de son DTO, comme @NotBlank (ACC-SEC-03).
     *
     * @param e erreur levée par Spring quand @Valid échoue, avec la liste des champs refusés
     * @return 400, avec un message par champ dans « errors »
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException e) {
        // Associe à chaque champ refusé le message écrit dans son annotation :
        // "email" → "L'adresse e-mail est obligatoire."
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problem = createProblem(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Certains champs sont invalides.", "VALIDATION_ERROR");
        // Le front affichera chaque message sous le champ concerné
        problem.setProperty("errors", errors);
        return problem;
    }

    /**
     * Le corps de la requête est absent ou illisible : JSON mal écrit, ou valeur impossible à convertir, comme un
     * texte à la place d'un nombre.
     *
     * HttpMessageNotReadableException (hors cours) est levée par Spring quand il n'arrive pas à créer le DTO : le
     * contrôle de @Valid n'a donc pas encore eu lieu, et il n'y a pas de liste de champs. Son message décrit les
     * classes Java : il n'est pas renvoyé (ACC-SEC-07).
     *
     * @return 400, avec le même code qu'une erreur de validation
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody() {
        return createProblem(HttpStatus.BAD_REQUEST, "Requête invalide",
                "Certains champs sont invalides.", "VALIDATION_ERROR");
    }

    /**
     * Le service d'authentification a jugé la demande de connexion mal formée.
     *
     * @param e erreur, dont le message est déjà rédigé pour l'utilisateur, comme pour les cinq suivantes
     * @return 400
     */
    @ExceptionHandler(AuthBadRequestException.class)
    public ProblemDetail handleAuthBadRequest(AuthBadRequestException e) {
        return createProblem(HttpStatus.BAD_REQUEST, "Requête invalide", e.getMessage(), "AUTH_BAD_REQUEST");
    }

    /**
     * Adresse e-mail ou mot de passe incorrect.
     *
     * @param e erreur, au message identique dans les deux cas (REC-02)
     * @return 401 : PULSE ne sait pas qui fait la demande
     */
    @ExceptionHandler(AuthInvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(AuthInvalidCredentialsException e) {
        return createProblem(HttpStatus.UNAUTHORIZED, "Connexion refusée", e.getMessage(),
                "AUTH_INVALID_CREDENTIALS");
    }

    /**
     * Jeton absent, inconnu ou expiré.
     *
     * Même statut que des identifiants incorrects, mais un autre code : le front saura qu'il doit renvoyer vers
     * l'écran de connexion.
     *
     * @param e erreur à traduire
     * @return 401
     */
    @ExceptionHandler(AuthInvalidTokenException.class)
    public ProblemDetail handleInvalidToken(AuthInvalidTokenException e) {
        return createProblem(HttpStatus.UNAUTHORIZED, "Session invalide", e.getMessage(), "AUTH_INVALID_TOKEN");
    }

    /**
     * Compte désactivé (RG-AUTH-02, REC-03).
     *
     * @param e erreur à traduire
     * @return 403 : l'utilisateur est connu, mais refusé
     */
    @ExceptionHandler(AuthAccountDisabledException.class)
    public ProblemDetail handleAccountDisabled(AuthAccountDisabledException e) {
        return createProblem(HttpStatus.FORBIDDEN, "Compte désactivé", e.getMessage(), "AUTH_ACCOUNT_DISABLED");
    }

    /**
     * Rôle insuffisant pour la fonction demandée (RG-AUTH-04, REC-12).
     *
     * @param e erreur à traduire
     * @return 403
     */
    @ExceptionHandler(InsufficientRightsException.class)
    public ProblemDetail handleInsufficientRights(InsufficientRightsException e) {
        return createProblem(HttpStatus.FORBIDDEN, "Accès refusé", e.getMessage(), "ACCESS_DENIED");
    }

    /**
     * Service d'authentification en panne, ou réponse inutilisable (RG-AUTH-06, REC-04).
     *
     * 503 est imposé par le contrat HAC-API-001 (point T-04). Il distingue une panne, où l'utilisateur peut réessayer,
     * d'un refus de ses identifiants (401).
     *
     * @param e erreur à traduire
     * @return 503
     */
    @ExceptionHandler(AuthUnavailableException.class)
    public ProblemDetail handleAuthUnavailable(AuthUnavailableException e) {
        return createProblem(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible", e.getMessage(),
                "AUTH_SERVICE_UNAVAILABLE");
    }

    /**
     * Construit une réponse d'erreur au format commun de PULSE (conception 07, « Format des erreurs »).
     *
     * @param status statut HTTP de la réponse
     * @param title nature de l'erreur, en quelques mots
     * @param detail message destiné à l'utilisateur
     * @param code code stable : le front s'appuie sur lui, jamais sur les textes, qui peuvent changer
     * @return la réponse, que Spring transforme en JSON avec ce statut
     */
    private ProblemDetail createProblem(HttpStatus status, String title, String detail, String code) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        // « code » n'existe pas dans le format standard : setProperty ajoute un champ au JSON
        problem.setProperty("code", code);
        return problem;
    }

}
