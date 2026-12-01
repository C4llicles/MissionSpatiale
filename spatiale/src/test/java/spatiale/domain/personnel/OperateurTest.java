package spatiale.domain.personnel;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

public class OperateurTest {
    @Test
    void operateurAvecPlusDeTroisCompetencesEstRefuse() {
        assertThrows(IllegalArgumentException.class, () -> {
            Operateur operateur = new Operateur(
                    "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                    Set.of(
                            Operateur.Competence.PILOTAGE_ROVER,
                            Operateur.Competence.GEOLOGIE,
                            Operateur.Competence.MAINTENANCE,
                            Operateur.Competence.TELECOMMUNICATIONS));
        });
    }

    @Test
    void operateurNePeutPasAvoirDeuxCompetencesDePilotageDifferentes() {
        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_ROVER));
        assertThrows(IllegalArgumentException.class, () -> {
            operateur.ajouterCompetence(Operateur.Competence.PILOTAGE_DRONE);
        });
    }
}
