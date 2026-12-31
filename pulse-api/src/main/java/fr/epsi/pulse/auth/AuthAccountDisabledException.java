package fr.epsi.pulse.auth;

/**
 * Le compte est désactivé : PULSE le refuse (RG-AUTH-02, REC-03 avec le compte de Thomas Roy).
 *
 * Deux origines possibles : le service refuse lui-même le compte, ou il répond normalement mais avec un compte à
 * l'état DISABLED (conception 07, « Traduction des réponses du service d'authentification »).
 */
public class AuthAccountDisabledException extends RuntimeException {

    /** Crée l'erreur avec le message destiné à l'utilisateur. */
    public AuthAccountDisabledException() {
        super("Votre compte est désactivé : la connexion à PULSE n'est pas possible.");
    }

}
