package spatiale.domain.personnel;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import spatiale.domain.personnel.Operateur.Competence;
import spatiale.domain.personnel.Personne.Genre;

public class CadetTest {
    Cadet cadet;
    Operateur op;

    @BeforeEach
    void initialiser() {
        op = new Operateur(
                "Encieux", "Cécile", Genre.Femme, "000000000",
                Set.of(Competence.PILOTAGE_DRONE, Competence.GEOLOGIE));
        cadet = new Cadet("Times", "Vincent", Genre.Homme, "000000000", op);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void promotionEchoueeSiNombreMissionsReussiesInfA3(int nbreMissionsReussies) {
        cadet.setNbreMissionsReussies(nbreMissionsReussies);
        assertThrows(IllegalStateException.class, () -> cadet.promotion());
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4})
    void promotionEchoueeSiNombreMissionsReussiesMinimum3(int nbreMissionsReussies) {
        cadet.setNbreMissionsReussies(nbreMissionsReussies);
        assertDoesNotThrow(() -> cadet.promotion());
    }
}