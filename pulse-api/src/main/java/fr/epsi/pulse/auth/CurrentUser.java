package fr.epsi.pulse.auth;

/**
 * Utilisateur connecté, une fois son jeton vérifié et son compte contrôlé (ACC-AUTH-12).
 *
 * C'est le seul type de l'authentification que voient les autres packages (goal, challenge…). Ils y lisent userId
 * pour ne chercher que les données de cet utilisateur : l'identité vient toujours du jeton, jamais d'un identifiant
 * envoyé par le navigateur (conception 06, règle C-03).
 *
 * Pas d'état du compte ici : un CurrentUser n'est créé que pour un compte actif.
 *
 * @param userId identifiant de l'utilisateur, propriétaire des données consultées
 * @param displayName nom affiché dans l'interface
 * @param role rôle, comparé à celui qu'exige la route demandée
 */
public record CurrentUser(String userId, String displayName, Role role) {
}
