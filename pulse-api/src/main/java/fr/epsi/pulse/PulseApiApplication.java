package fr.epsi.pulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de pulse-api, l'API REST de PULSE (cours Java J3).
 *
 * Responsabilité unique (SOLID, S) : démarrer l'application. Les règles métier iront dans des packages
 * par fonctionnalité (goal, challenge…).
 */
// Active la configuration automatique de Spring Boot et cherche les contrôleurs, services et dépôts dans
// fr.epsi.pulse et ses sous-packages : une classe rangée ailleurs ne serait pas trouvée.
@SpringBootApplication
public class PulseApiApplication {

    /**
     * Première méthode exécutée par Java au lancement.
     *
     * @param args arguments de la ligne de commande, transmis tels quels à Spring
     */
    public static void main(String[] args) {
        // Démarre Spring, puis le serveur Tomcat intégré, qui attend les requêtes HTTP
        SpringApplication.run(PulseApiApplication.class, args);
    }

}
