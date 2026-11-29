package spatiale;

public class Rover extends Engin {

    public Rover(int id, String nom) {
        super(id, nom, Etat.Disponible, new ExplorationPrelevement());
        setTypeDeplacement(TypeDeplacement.TERRESTRE);
    }
}