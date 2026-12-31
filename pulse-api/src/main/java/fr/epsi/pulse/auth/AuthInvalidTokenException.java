package fr.epsi.pulse.auth;

/**
 * Le jeton est absent, inconnu ou expiré : PULSE ne sait pas qui fait la demande (conception 06, règle C-01).
 *
 * À distinguer de InsufficientRightsException, où l'utilisateur est connu mais n'a pas le droit.
 */
public class AuthInvalidTokenException extends RuntimeException {

    /** Crée l'erreur avec le message destiné à l'utilisateur. */
    public AuthInvalidTokenException() {
        super("Votre session a expiré. Reconnectez-vous.");
    }

}
