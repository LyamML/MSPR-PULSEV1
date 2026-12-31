package fr.epsi.pulse.auth;

/**
 * Le service d'authentification a jugé la demande de connexion mal formée.
 *
 * Cas rare : PULSE vérifie déjà que l'e-mail et le mot de passe sont remplis avant d'appeler le service.
 *
 * Les six exceptions de ce package ont la même forme (cours Java J4, exceptions métier) :
 * - elles étendent RuntimeException : les méthodes traversées n'ont pas à les déclarer avec throws ;
 * - elles ne parlent pas de HTTP : le gestionnaire d'erreurs, dans common, choisira le statut (SOLID, S) ;
 * - leur message s'adresse à l'utilisateur (conception 07, « Catalogue des erreurs ») : aucun détail technique, et
 *   jamais l'e-mail, le mot de passe ou le jeton. Il est fixe, on ne peut donc pas y glisser l'un d'eux par erreur.
 */
public class AuthBadRequestException extends RuntimeException {

    /** Crée l'erreur avec son message ; super(...) le confie à RuntimeException, et getMessage() le rendra. */
    public AuthBadRequestException() {
        super("Vérifiez votre adresse e-mail et votre mot de passe.");
    }

}
