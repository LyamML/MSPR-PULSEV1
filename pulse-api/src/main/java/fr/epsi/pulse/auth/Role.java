package fr.epsi.pulse.auth;

/**
 * Rôle d'un utilisateur, transmis par le service d'authentification (contrat HAC-API-001).
 *
 * Il décide des fonctions accessibles (RG-AUTH-03) : un salarié n'atteint jamais l'administration (RG-AUTH-04), et
 * un administrateur ne consulte pas les données personnelles des salariés (RG-AUTH-05).
 *
 * Le simulateur a sa propre énumération : les deux projets ne partagent aucun code (ACC-QUAL-01).
 */
public enum Role {

    // Les noms sont ceux du contrat, à la lettre près : le texte « USER » du JSON devient ainsi la valeur USER

    /** Salarié : préférences, objectifs, défis et progression, les siens seulement. */
    USER,

    /** Administrateur fonctionnel : gestion des défis et des contenus. */
    FUNCTIONAL_ADMIN

}
