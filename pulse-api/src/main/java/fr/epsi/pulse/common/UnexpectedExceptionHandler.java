package fr.epsi.pulse.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Dernier filet : répond aux erreurs que personne n'a prévues, donc à un bug (conception 06, règle C-08).
 *
 * L'utilisateur reçoit un message général, sans aucun détail technique (ACC-GEN-06, ACC-SEC-07). La cause est écrite
 * dans le journal du serveur, pour que l'équipe puisse la corriger.
 *
 * Pourquoi une classe séparée de GlobalExceptionHandler : celle-ci passe en premier, et une méthode qui attrape toutes
 * les exceptions y prendrait aussi celles que Spring traite très bien lui-même. Une adresse inconnue répondrait alors
 * 500 au lieu de 404. L'ordre est donc :
 * 1. GlobalExceptionHandler, pour les erreurs connues de PULSE ;
 * 2. le gestionnaire de Spring Boot, pour les siennes (404 adresse inconnue, 405 mauvais verbe HTTP…) ;
 * 3. cette classe, pour tout le reste.
 */
@RestControllerAdvice
// Passe après tous les autres gestionnaires
@Order(Ordered.LOWEST_PRECEDENCE)
public class UnexpectedExceptionHandler {

    // Journal de l'application, au nom de cette classe (cours Java J4)
    private static final Logger log = LoggerFactory.getLogger(UnexpectedExceptionHandler.class);

    /**
     * Toute exception sans méthode prévue ailleurs.
     *
     * @param e erreur imprévue
     * @return 500, avec un message qui ne dit rien de la cause
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception e) {
        // Placée en dernier, sans {} dans le texte, l'exception est écrite avec le détail des appels qui y ont mené.
        // La requête n'est pas écrite : elle peut contenir un mot de passe ou un jeton.
        log.error("Erreur imprévue", e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur inattendue est survenue. Réessayez plus tard.");
        problem.setTitle("Erreur interne");
        problem.setProperty("code", "INTERNAL_ERROR");
        return problem;
    }

}
