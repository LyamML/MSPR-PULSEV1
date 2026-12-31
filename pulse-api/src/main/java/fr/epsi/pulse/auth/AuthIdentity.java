package fr.epsi.pulse.auth;

/**
 * Ce que PULSE garde de la réponse du service d'authentification à GET /me : à qui appartient un jeton.
 *
 * Type interne à la zone d'authentification. AuthService en fera un CurrentUser après avoir contrôlé l'état du
 * compte ; le reste de l'application ne voit que CurrentUser (conception 04, « Zone d'authentification »).
 *
 * Le service renvoie aussi l'e-mail. PULSE ne s'en sert pas après la connexion : elle ne le garde donc pas, pour ne
 * pas transporter une donnée personnelle inutile.
 *
 * Un record (cours Java J3) est une classe qui ne fait que porter des données : Java écrit le constructeur et les
 * méthodes de lecture, comme identity.role(). Ses valeurs ne changent plus après sa création.
 *
 * @param userId identifiant de l'utilisateur, par exemple usr-10027
 * @param displayName nom à afficher, par exemple Alex Martin
 * @param role rôle, qui décide des fonctions accessibles
 * @param accountStatus état du compte, à contrôler avant de laisser passer l'utilisateur (RG-AUTH-02)
 */
public record AuthIdentity(String userId, String displayName, Role role, AccountStatus accountStatus) {
}
