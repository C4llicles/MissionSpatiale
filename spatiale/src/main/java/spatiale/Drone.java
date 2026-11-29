package spatiale;

public class Drone extends Engin {

    public Drone(int id, String nom) {
        super(id, nom, Etat.Disponible, new ExplorationCartographie());
        setTypeDeplacement(TypeDeplacement.AERIEN);
    }
}