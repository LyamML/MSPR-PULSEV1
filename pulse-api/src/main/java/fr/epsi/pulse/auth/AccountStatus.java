package fr.epsi.pulse.auth;

/**
 * État d'un compte, transmis par le service d'authentification (contrat HAC-API-001).
 *
 * PULSE ne gère pas les comptes : elle lit cet état pour refuser un compte désactivé (RG-AUTH-02).
 */
public enum AccountStatus {

    // Mêmes noms que dans le contrat, comme pour Role

    /** Compte utilisable. */
    ACTIVE,

    /** Compte désactivé : PULSE le refuse, même si le service a répondu 200 (conception 07). */
    DISABLED

}
