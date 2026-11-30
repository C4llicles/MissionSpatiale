package spatiale;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import spatiale.Operateur.Competence;
import spatiale.Personne.Genre;

public class DroneTest {
    CorpsCeleste cc;
    Operateur operateur;
    Engin drone;

    @BeforeEach
    void initialiser() {
        cc = new CorpsCeleste(1, "AB-1125-HDB");
        operateur = new Operateur("Dupont", "Jean", Genre.Autre, "0000000000",
            Set.of(Competence.PILOTAGE_DRONE, Competence.GEOLOGIE)); 
        drone = new Drone(1, "Drone_220", operateur);
    }

    @Test
    void droneNePeutPasExplorerSilNestPasEnMission() {
        assertThrows(IllegalStateException.class, () -> {
            drone.explorer(cc);
        });
    }
}