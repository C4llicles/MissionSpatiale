package spatiale;

public class Drone extends Engin {

    public Drone(int id, String nom, Operateur operateur) {
        super(id, nom, Etat.Disponible, new ExplorationCartographie(), operateur);
        setTypeDeplacement(TypeDeplacement.AERIEN);
    }
}