package spatiale.domain.personnel;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import spatiale.domain.engin.Engin;
import spatiale.domain.exploration.ExplorationCartographie;
import spatiale.domain.exploration.ExplorationPrelevement;

public class Operateur extends Personne {

    public enum Competence {
        PILOTAGE_ROVER,
        PILOTAGE_DRONE,
        GEOLOGIE,
        TELECOMMUNICATIONS,
        ENERGIE,
        MAINTENANCE // une compétence qui permet de réparer un engin
    }

    private EnumSet<Competence> competences;
    private boolean missionEnCours;
    private List<Cadet> cadetsSousTutelle;
    private boolean cooldownEnCours; // pour éviter que l'opérateur utilise sa compétence deux fois en un cyble.
    private Engin enginEnCours; // L'engin que l'opérateur est en train de piloter

    public Operateur(String nom, String prenom, Genre genre, String telephone, Set<Competence> competences) {
        super(nom, prenom, genre, telephone);
        if (competences == null
                || competences.isEmpty()
                || competences.size() > 3
                || (competences.contains(Competence.PILOTAGE_ROVER)
                        && competences.contains(Competence.PILOTAGE_DRONE))) {
            throw new IllegalArgumentException(
                    "Un opérateur doit avoir entre 1 et 3 compétences et un opérateur "
                            + "ne peut pas avoir deux compétences de pilotage différentes.");
        }
        this.competences = EnumSet.copyOf(competences);
    }

    public Set<Competence> getCompetences() {
        return Set.copyOf(competences);
    }

    public boolean getCooldownEnCours() {
        return cooldownEnCours;
    }

    public void setCompetences(Set<Competence> competences) {
        if (competences == null
                || competences.isEmpty()
                || competences.size() > 3
                || (competences.contains(Competence.PILOTAGE_ROVER)
                        && competences.contains(Competence.PILOTAGE_DRONE))) {
            throw new IllegalArgumentException(
                    "Un opérateur doit avoir entre 1 et 3 compétences et un opérateur "
                            + "ne peut pas avoir deux compétences de pilotage différentes.");
        }
        if (enginEnCours != null && !peutPiloter(competences, enginEnCours)) {
            throw new IllegalArgumentException(
                    "Les compétences de l'opérateur ne permettent pas de piloter son engin.");
        }
        this.competences = EnumSet.copyOf(competences);
    }

    public Engin getEnginEnCours() {
        return enginEnCours;
    }

    public void assignerEngin(Engin engin) {
        java.util.Objects.requireNonNull(engin);
        if (enginEnCours != null && enginEnCours != engin) {
            throw new IllegalStateException("L'opérateur pilote déjà un autre engin.");
        }
        if (!peutPiloter(competences, engin)) {
            throw new IllegalArgumentException(
                    "Les compétences de l'opérateur ne permettent pas de piloter cet engin.");
        }
        engin.lierOperateur(this);
        enginEnCours = engin;
    }

    public void libererEngin() {
        if (enginEnCours != null) {
            Engin engin = enginEnCours;
            enginEnCours = null;
            engin.delierOperateur(this);
        }
    }

    private boolean peutPiloter(Set<Competence> competences, Engin engin) {
        if (engin.getStrategieExploration() instanceof ExplorationPrelevement) {
            return competences.contains(Competence.PILOTAGE_ROVER);
        }
        if (engin.getStrategieExploration() instanceof ExplorationCartographie) {
            return competences.contains(Competence.PILOTAGE_DRONE);
        }
        return false;
    }

    public boolean isMissionEnCours() {
        return missionEnCours;
    }

    public void setMissionEnCours(boolean missionEnCours) {
        this.missionEnCours = missionEnCours;
    }

    public void setCooldownEnCours(boolean cooldownEnCours) {
        this.cooldownEnCours = cooldownEnCours;
    }

    public List<Cadet> getCadetsSousTutelle() {
        if (cadetsSousTutelle == null) {
            cadetsSousTutelle = new ArrayList<>();
        }
        return cadetsSousTutelle;
    }

    public void ajouterCompetence(Competence comp) {
        if (competences.size() >= 3) {
            throw new IllegalArgumentException(
                    "L'operateur concerne a deja le nombre maximal de competences (3)");
        }
        if ((comp == Competence.PILOTAGE_ROVER && competences.contains(Competence.PILOTAGE_DRONE))
                || (comp == Competence.PILOTAGE_DRONE && competences.contains(Competence.PILOTAGE_ROVER))) {
            throw new IllegalArgumentException(
                    "L'operateur ne peut pas avoir deux competences de pilotage differentes");
        }
        this.competences.add(comp);
    }
}