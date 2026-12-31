package fr.epsi.pulse.auth;

/**
 * L'utilisateur est bien connecté, mais son rôle ne permet pas cette fonction (RG-AUTH-04, REC-12) : par exemple un
 * salarié qui appelle directement une adresse de l'administration.
 *
 * Son nom ne commence pas par Auth : cette erreur vient d'une règle de PULSE, pas du service d'authentification.
 */
public class InsufficientRightsException extends RuntimeException {

    /** Crée l'erreur avec le message destiné à l'utilisateur. */
    public InsufficientRightsException() {
        super("Droits insuffisants : cette fonction n'est pas accessible avec votre profil.");
    }

}
