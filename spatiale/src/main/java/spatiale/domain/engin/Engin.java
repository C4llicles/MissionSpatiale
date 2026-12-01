package spatiale.domain.engin;

import java.util.List;

import spatiale.config.Config;
import spatiale.domain.exploration.CorpsCeleste;
import spatiale.domain.exploration.ExplorationCartographie;
import spatiale.domain.exploration.ExplorationPrelevement;
import spatiale.domain.exploration.StrategieExploration;
import spatiale.domain.personnel.Operateur;
import spatiale.domain.personnel.Operateur.Competence;
import spatiale.domain.personnel.Personne;
import spatiale.logging.Journal;

public abstract class Engin {
    public enum Etat {
        Disponible,
        EnMission,
        Detruit,
        Panne
    }

    public enum TypeDeplacement {
        AERIEN,
        TERRESTRE
    }

    private final int id;
    private String nom;
    private Etat etat;
    private List<Integer> position;
    public int idMission;
    private final StrategieExploration strategieExploration;
    private TypeDeplacement typeDeplacement;
    private Operateur operateur;

    public Engin(
            int id,
            String nom,
            Etat etat,
            List<Integer> position,
            StrategieExploration strategieExploration,
            Operateur operateur) {
        this.id = id;
        this.nom = nom;
        this.etat = etat;
        this.position = position;
        this.strategieExploration = java.util.Objects.requireNonNull(strategieExploration);
        assignerOperateur(operateur);
    }

    public Engin(int id, String nom, Etat etat, StrategieExploration strategieExploration, Operateur operateur) {
        this(id, nom, etat, List.of(0, 0), strategieExploration, operateur);
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPosition(List<Integer> position) {
        this.position = position;
    }

    public void setEtat(Etat etat) {
        this.etat = etat;
    }

    public void setTypeDeplacement(TypeDeplacement typeDeplacement) {
        this.typeDeplacement = java.util.Objects.requireNonNull(typeDeplacement);
    }

    public void assignerMission(int idMission) {
        this.idMission = idMission;
    }

    public void libererMission() {
        idMission = 0;
    }

    public Operateur getOperateur() {
        return operateur;
    }

    public void assignerOperateur(Operateur operateur) {
        java.util.Objects.requireNonNull(operateur).assignerEngin(this);
    }

    public void libererOperateur() {
        if (operateur != null) {
            operateur.libererEngin();
        }
    }

    public void lierOperateur(Operateur operateur) {
        if (this.operateur != null && this.operateur != operateur) {
            throw new IllegalStateException("Cet engin est déjà affecté à un autre opérateur.");
        }
        this.operateur = operateur;
    }

    public void delierOperateur(Operateur operateur) {
        if (this.operateur == operateur) {
            this.operateur = null;
        }
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public List<Integer> getPosition() {
        return position;
    }

    public Etat getEtat() {
        return etat;
    }

    public TypeDeplacement getTypeDeplacement() {
        return typeDeplacement;
    }

    public int getIdMission() {
        return idMission;
    }

    public StrategieExploration getStrategieExploration() {
        return strategieExploration;
    }

    public boolean deplacer(List<Integer> newPosition, int idMission, CorpsCeleste corpsCeleste) {
        if (this.etat == Etat.EnMission
                && this.idMission != idMission) {
            Journal.afficher(
                    "Cet engin n'est pas disponible pour cette mission. "
                            + "Il est actuellement occupé par une autre mission.");
            return false;
        } else if (this.etat == Etat.Panne) {
            Journal.afficher(
                    "L'engin est en panne, il ne peut pas être déplacé. "
                            + "Veuillez le réparer avant de tenter de le déplacer.");
            return false;
        } else if (this.etat == Etat.Detruit) {
            Journal.afficher("L'engin est détruit et ne peut plus être déplacé.");
            return false;
        } else if (this.etat == Etat.EnMission && this.idMission == idMission) {
            if (this.typeDeplacement == TypeDeplacement.AERIEN) {
                Journal.afficher(
                        "L'engin est de type aérien et peut se déplacer vers n'importe quelle "
                                + "zone du corps céleste.");
                position = newPosition;
                Journal.afficher("L'engin a été déplacé vers la nouvelle position : " + newPosition);
                panneAleatoire();
                return true;
            } else if (this.typeDeplacement == TypeDeplacement.TERRESTRE) {
                if (corpsCeleste.getCarte()[newPosition.get(0)][newPosition.get(1)].isCartographie()) {
                    if (corpsCeleste.getCarte()[newPosition.get(0)][newPosition.get(1)].isARisque()) {
                        Journal.afficher(
                                "Attention : la zone vers laquelle vous tentez de déplacer l'engin "
                                        + "est à risque. Déplacement annulé.");
                        return false;
                    } else {
                        Journal.afficher(
                                "La zone vers laquelle vous tentez de déplacer l'engin est sûre. "
                                        + "Déplacement autorisé.");
                        position = newPosition;
                        Journal.afficher("L'engin a été déplacé vers la nouvelle position : " + newPosition);
                        panneAleatoire();
                        return true;
                    }
                } else {
                    Journal.afficher(
                            "La zone vers laquelle vous tentez de déplacer l'engin n'a pas été "
                                    + "cartographiée. Attention : le déplacement vous expose à des risques "
                                    + "inconnus. Déplacement autorisé mais soyez prudent...");
                    corpsCeleste.getCarte()[newPosition.get(0)][newPosition.get(1)].setCartographie(true);
                    if (corpsCeleste.getCarte()[newPosition.get(0)][newPosition.get(1)].isARisque()) {
                        Journal.afficher(
                                "La zone vers laquelle vous vous êtes déplacé était une zone à risque. "
                                        + "L'engin a été détruit.");
                        this.etat = Etat.Detruit;
                        return false;
                    } else {
                        Journal.afficher("La zone vers laquelle vous vous êtes déplacé était une zone sûre.");
                        position = newPosition;
                        Journal.afficher("L'engin a été déplacé vers la nouvelle position : " + newPosition);
                        panneAleatoire();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void explorer(CorpsCeleste corpsCeleste) {
        java.util.Objects.requireNonNull(corpsCeleste);
        if (etat != Etat.EnMission) {
            throw new IllegalStateException("Seul un engin en mission peut explorer.");
        }
        if (position.get(0) < 0
                || position.get(1) < 0
                || position.get(0) >= corpsCeleste.getLongueur()
                || position.get(1) >= corpsCeleste.getLargeur()) {
            throw new IllegalArgumentException(
                    "La position de l'engin est en dehors des limites du corps céleste.");
        }
        strategieExploration.explorer(corpsCeleste, position.get(0), position.get(1));
    }

    public void reparer(Personne personne) {
        // si personne n'est pas un operateur alors return
        // si personne un operateur alors operateur = personne, comme ça on a accès aux méthodes de Operateur
        if (!(personne instanceof Operateur operateur)) {
            Journal.afficher("Erreur : la personne passée en argument n'est pas un opérateur.");
            return;
        }

        if (!operateur.getCompetences().contains(Competence.MAINTENANCE)) {
            Journal.afficher("Erreur : l'opérateur n'a pas les compétences nécessaires pour réparer l'engin.");
            return;
        }

        if (this.etat == Etat.Panne) {
            this.etat = Etat.Disponible;
            Journal.afficher("L'engin a été réparé et est maintenant disponible.");
        } else if (this.etat == Etat.Detruit) {
            Journal.afficher("L'engin est détruit et ne peut pas être réparé.");
        } else {
            Journal.afficher("L'engin n'est pas en panne et n'a pas besoin de réparation.");
        }
    }

    public void panneAleatoire() {
        if (Config.random.nextDouble() < Config.CHANCE_PANNE) {
            this.etat = Etat.Panne;
            Journal.afficher("L'engin est tombé en panne.");
        }
    }
}