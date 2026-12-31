package fr.epsi.pulse.auth;

/**
 * L'adresse e-mail ou le mot de passe est incorrect.
 *
 * Une seule exception et un seul message pour les deux cas : dire « adresse inconnue » révélerait à n'importe qui
 * quelles adresses ont un compte (ACC-AUTH-05, REC-02).
 */
public class AuthInvalidCredentialsException extends RuntimeException {

    /** Crée l'erreur avec le message destiné à l'utilisateur. */
    public AuthInvalidCredentialsException() {
        super("Adresse e-mail ou mot de passe incorrect.");
    }

}
