package fr.epsi.pulse.auth;

/**
 * Le service d'authentification est indisponible, ou sa réponse est inutilisable (REC-04).
 *
 * Elle couvre la panne annoncée par le service, l'absence de réponse, et une réponse incomplète ou imprévue : dans
 * tous ces cas, PULSE ne peut pas savoir qui est l'utilisateur, et refuse par prudence.
 *
 * Son message ne met jamais en cause les identifiants : une panne n'est pas une erreur de l'utilisateur (RG-AUTH-06).
 */
public class AuthUnavailableException extends RuntimeException {

    /** Crée l'erreur avec le message destiné à l'utilisateur. */
    public AuthUnavailableException() {
        super("Le service de connexion est momentanément indisponible. Réessayez dans quelques instants.");
    }

}
