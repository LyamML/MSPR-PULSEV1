package fr.epsi.pulse.auth;

/**
 * Ce que PULSE garde d'une connexion réussie auprès du service d'authentification (POST /login).
 *
 * Mêmes informations que AuthIdentity, avec le jeton en plus. Deux types plutôt qu'un seul (SOLID, S) : /me ne
 * renvoie pas de jeton, un type commun aurait donc des champs vides une fois sur deux. Comme pour AuthIdentity,
 * l'e-mail renvoyé par le service n'est pas gardé.
 *
 * @param userId identifiant de l'utilisateur, par exemple usr-10027
 * @param displayName nom à afficher
 * @param role rôle, qui décide des fonctions accessibles
 * @param accountStatus état du compte : un compte désactivé est refusé, même dans une réponse 200 (RG-AUTH-02)
 * @param accessToken jeton à présenter à chaque requête. PULSE le transmet sans jamais chercher à lire son contenu.
 * @param tokenType type du jeton, « Bearer » dans le contrat
 * @param expiresIn durée de validité du jeton, en secondes (3600 dans le contrat)
 */
public record AuthLoginResult(
        String userId,
        String displayName,
        Role role,
        AccountStatus accountStatus,
        String accessToken,
        String tokenType,
        int expiresIn) {

    /**
     * Texte affiché quand cet objet est écrit dans un journal ou un message d'erreur.
     *
     * Par défaut, un record y met tous ses champs : une simple ligne log.info("{}", result) écrirait le jeton et le
     * nom de l'utilisateur dans le journal, ce qu'interdisent les règles de sécurité (conception 06,
     * « Journalisation »). Cette version ne montre que des informations qui n'identifient personne.
     *
     * @return le rôle et l'état du compte, sans jeton ni identité
     */
    @Override
    public String toString() {
        return "AuthLoginResult[role=" + role + ", accountStatus=" + accountStatus + "]";
    }

}
