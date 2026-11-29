package spatiale;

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
                Set.of(Operateur.Competence.PILOTAGE_ROVER, Operateur.Competence.GEOLOGIE, Operateur.Competence.MAINTENANCE, Operateur.Competence.TELECOMMUNICATIONS));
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

    @Test
    void associationEstBidirectionnelleEtUnOperateurNePeutPiloterQuUnEngin() {
        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_ROVER));
        Engin rover = new Rover(1, "Rover1", operateur);

        assertSame(rover, operateur.getEnginEnCours());
        assertSame(operateur, rover.getOperateur());
        assertThrows(IllegalStateException.class, () -> new Rover(2, "Rover2", operateur));
    }

    @Test
    void unEnginNePeutEtreAffecteQuAUnOperateurEtLesAssociationsPeuventEtreLiberees() {
        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_ROVER));
        Operateur autreOperateur = new Operateur(
                "Martin", "Alex", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_ROVER));
        Engin rover = new Rover(1, "Rover1", operateur);

        assertThrows(IllegalStateException.class, () -> rover.assignerOperateur(autreOperateur));

        rover.libererOperateur();
        assertNull(operateur.getEnginEnCours());
        assertNull(rover.getOperateur());
        rover.assignerOperateur(autreOperateur);
        assertSame(rover, autreOperateur.getEnginEnCours());

        autreOperateur.libererEngin();
        assertNull(rover.getOperateur());
        assertNull(autreOperateur.getEnginEnCours());
    }

    @Test
    void unOperateurNePeutPasPiloterUnTypeDEnginNonCompatible() {
        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Operateur.Competence.PILOTAGE_ROVER));

        assertThrows(IllegalArgumentException.class, () -> new Drone(1, "Drone1", operateur));
        assertNull(operateur.getEnginEnCours());
    }
}
