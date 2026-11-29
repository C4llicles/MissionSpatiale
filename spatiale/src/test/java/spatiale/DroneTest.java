package spatiale;

import java.util.Set;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;

public class DroneTest {
    @Test
    void droneEstAffecteAUnOperateurCapableDeLePiloter() {
        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_DRONE));
        Engin drone = new Drone(1, "Drone1", operateur);

        assertSame(drone, operateur.getEnginEnCours());
        assertSame(operateur, drone.getOperateur());
    }
}
