package spatiale;

public class Rover extends Engin {

    public Rover(int id, String nom, Operateur operateur) {
        super(id, nom, Etat.Disponible, new ExplorationPrelevement(), operateur);
        setTypeDeplacement(TypeDeplacement.TERRESTRE);
    }
}