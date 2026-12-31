package fr.epsi.pulse.auth;

/**
 * Ce dont PULSE a besoin du service d'authentification : connecter un utilisateur et vérifier un jeton.
 *
 * Une interface dit quoi faire, sans dire comment. AuthService dépendra d'elle et ne saura pas que les réponses
 * viennent d'un appel HTTP (SOLID, D : inversion des dépendances). Remplacer le simulateur par le vrai service ne
 * touchera donc pas aux règles de PULSE.
 *
 * Deux méthodes seulement, celles que PULSE utilise (SOLID, I : ségrégation des interfaces).
 *
 * Tous les appels au service passent par ici (ACC-QUAL-02). La classe qui les fera, HttpAuthServiceClient, est écrite
 * par l'équipe. Quelle que soit la classe derrière l'interface, elle respecte ce qui suit (SOLID, L) : elle renvoie
 * un résultat complet et contrôlé, ou lève l'une des exceptions indiquées, jamais null ni une autre erreur.
 */
public interface AuthServiceClient {

    /**
     * Connecte un utilisateur.
     *
     * Le mot de passe sert à cet appel seulement : il ne doit être ni gardé, ni écrit dans un journal.
     *
     * @param email adresse e-mail saisie
     * @param password mot de passe saisi
     * @return l'identité de l'utilisateur et son jeton
     * @throws AuthBadRequestException si le service juge la demande mal formée
     * @throws AuthInvalidCredentialsException si l'adresse ou le mot de passe est incorrect
     * @throws AuthAccountDisabledException si le compte est désactivé
     * @throws AuthUnavailableException si le service ne répond pas, ou donne une réponse inutilisable
     */
    AuthLoginResult login(String email, String password);

    /**
     * Demande au service à qui appartient un jeton. PULSE le fait à chaque requête protégée (décision D-10).
     *
     * @param accessToken jeton reçu à la connexion, transmis tel quel
     * @return l'identité de l'utilisateur
     * @throws AuthInvalidTokenException si le jeton est inconnu ou expiré
     * @throws AuthAccountDisabledException si le compte est désactivé
     * @throws AuthUnavailableException si le service ne répond pas, ou donne une réponse inutilisable
     */
    AuthIdentity me(String accessToken);

}
