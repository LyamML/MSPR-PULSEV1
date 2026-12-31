package fr.epsi.pulse.auth;

/**
 * Ce que PULSE renvoie au front quand il demande qui est connecté (GET /api/v1/auth/me, conception 07).
 *
 * Le front l'appelle au chargement de la page s'il a encore un jeton, pour retrouver le nom et le rôle de
 * l'utilisateur sans lui redemander son mot de passe.
 *
 * L'identifiant de CurrentUser n'est pas renvoyé : le front n'en a pas besoin, l'API le retrouve avec le jeton.
 *
 * @param displayName nom à afficher dans l'interface
 * @param role rôle, qui décide de l'espace à ouvrir
 */
public record CurrentUserResponse(String displayName, Role role) {

    /**
     * Construit la réponse à partir de l'utilisateur connecté.
     *
     * @param currentUser utilisateur dont le jeton vient d'être vérifié
     * @return la réponse à envoyer au front
     */
    public static CurrentUserResponse from(CurrentUser currentUser) {
        return new CurrentUserResponse(currentUser.displayName(), currentUser.role());
    }

}
