package fr.epsi.pulse.auth;

/**
 * Ce que PULSE renvoie au front après une connexion réussie (POST /api/v1/auth/login, conception 07).
 *
 * DTO de sortie : Spring le transforme en JSON, avec un champ par paramètre et le même nom.
 *
 * Il ne contient que ce dont le front a besoin. L'identifiant et l'état du compte, présents dans AuthLoginResult,
 * restent dans l'API : c'est la raison d'avoir deux types (SOLID, S). Le contrat du service peut ainsi changer sans
 * changer la réponse faite au front.
 *
 * @param displayName nom à afficher dans l'interface
 * @param role rôle : le front choisit l'espace à ouvrir, salarié ou administration. L'API vérifie quand même les
 *             droits à chaque requête (ACC-SEC-04).
 * @param accessToken jeton que le front joindra à chaque requête, dans l'en-tête Authorization
 * @param tokenType type du jeton, « Bearer » : le mot à écrire devant le jeton dans cet en-tête
 * @param expiresIn durée de validité du jeton, en secondes
 */
public record LoginResponse(String displayName, Role role, String accessToken, String tokenType, int expiresIn) {

    /**
     * Construit la réponse à partir du résultat de la connexion (forme « from » du cours Java J4).
     *
     * static : la méthode s'appelle sur le type, LoginResponse.from(result), sans objet déjà créé.
     *
     * @param result résultat de la connexion, compte actif déjà vérifié
     * @return la réponse à envoyer au front
     */
    public static LoginResponse from(AuthLoginResult result) {
        return new LoginResponse(
                result.displayName(),
                result.role(),
                result.accessToken(),
                result.tokenType(),
                result.expiresIn());
    }

    /**
     * Texte affiché dans un journal, sans le jeton ni le nom (même raison que AuthLoginResult).
     * Le JSON envoyé au front n'est pas concerné : il contient bien tous les champs.
     *
     * @return le rôle seulement
     */
    @Override
    public String toString() {
        return "LoginResponse[role=" + role + "]";
    }

}
