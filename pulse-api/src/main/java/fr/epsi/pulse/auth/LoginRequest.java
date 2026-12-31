package fr.epsi.pulse.auth;

import jakarta.validation.constraints.NotBlank;

/**
 * Ce que le front envoie à PULSE pour se connecter (POST /api/v1/auth/login, conception 07).
 *
 * DTO d'entrée (cours Java J3) : Spring crée cet objet à partir du JSON reçu. Les annotations décrivent les règles à
 * respecter ; elles ne sont vérifiées que si le contrôleur écrit @Valid devant ce paramètre (cours Java J4).
 *
 * L'API fait ce contrôle même si le front le fait aussi, car on peut appeler l'API sans passer par le front
 * (ACC-SEC-03). Si un champ manque, PULSE répond 400 sans appeler le service d'authentification.
 *
 * Seule la présence des champs est vérifiée. Une adresse mal écrite n'a pas de message à part : le service ne la
 * trouvera pas et la réponse sera « Adresse e-mail ou mot de passe incorrect ».
 *
 * @param email adresse e-mail saisie ; @NotBlank refuse l'absence de valeur, un texte vide ou fait d'espaces
 * @param password mot de passe saisi, transmis au service puis oublié : ni gardé, ni renvoyé (ACC-SEC-02)
 */
public record LoginRequest(
        @NotBlank(message = "L'adresse e-mail est obligatoire.") String email,
        @NotBlank(message = "Le mot de passe est obligatoire.") String password) {

    /**
     * Texte affiché quand cet objet est écrit dans un journal ou un message d'erreur.
     *
     * Par défaut, un record y mettrait l'e-mail et le mot de passe en clair (même raison que AuthLoginResult).
     *
     * @return un texte fixe, sans aucune valeur saisie
     */
    @Override
    public String toString() {
        return "LoginRequest[valeurs masquées]";
    }

}
