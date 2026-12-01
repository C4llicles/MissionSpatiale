package spatiale.domain.engin;

import spatiale.domain.exploration.ExplorationPrelevement;
import spatiale.domain.personnel.Operateur;

public class Rover extends Engin {

    public Rover(int id, String nom, Operateur operateur) {
        super(id, nom, Etat.Disponible, new ExplorationPrelevement(), operateur);
        setTypeDeplacement(TypeDeplacement.TERRESTRE);
    }
}