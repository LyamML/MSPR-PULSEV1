package fr.epsi.authsimulator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du simulateur d'authentification (HAC-API-001).
 * Seul rôle : démarrer l'application (SOLID, S).
 */
// Configure Spring Boot et détecte les classes rangées dans fr.epsi.authsimulator
@SpringBootApplication
public class AuthSimulatorApplication {

    /** Lancée par Java au démarrage ; args : arguments de la ligne de commande. */
    public static void main(String[] args) {
        // Démarre Spring et son serveur web
        SpringApplication.run(AuthSimulatorApplication.class, args);
    }

}