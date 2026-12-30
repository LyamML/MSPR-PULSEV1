package fr.epsi.pulse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test de démarrage généré par start.spring.io. Il ne vérifie aucune règle métier : seulement que
 * l'application est bien configurée.
 */
// Démarre l'application Spring avant le test. Les futurs tests des services s'en passeront : ils créeront
// le service avec new.
@SpringBootTest
class PulseApiApplicationTests {

    /**
     * Situation de départ : aucune. Action : @SpringBootTest démarre l'application.
     * Résultat attendu : le démarrage réussit.
     *
     * La méthode est vide et sans assertion : si le démarrage échoue (réglage faux, classe manquante…),
     * JUnit marque le test en échec avant même d'y entrer.
     */
    @Test
    void contextLoads() {
    }

}
