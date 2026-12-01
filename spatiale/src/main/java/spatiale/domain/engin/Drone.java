package spatiale.domain.engin;

import spatiale.domain.exploration.ExplorationCartographie;
import spatiale.domain.personnel.Operateur;

public class Drone extends Engin {

    public Drone(int id, String nom, Operateur operateur) {
        super(id, nom, Etat.Disponible, new ExplorationCartographie(), operateur);
        setTypeDeplacement(TypeDeplacement.AERIEN);
    }
}