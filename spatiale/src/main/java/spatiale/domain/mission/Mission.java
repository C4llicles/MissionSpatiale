package spatiale.domain.mission;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import spatiale.config.Config;
import spatiale.domain.engin.Engin;
import spatiale.domain.engin.Engin.Etat;
import spatiale.domain.exploration.CorpsCeleste;
import spatiale.domain.exploration.ExplorationCartographie;
import spatiale.domain.exploration.ExplorationPrelevement;
import spatiale.domain.exploration.Zone;
import spatiale.domain.personnel.Cadet;
import spatiale.domain.personnel.Directeur;
import spatiale.domain.personnel.Operateur;
import spatiale.logging.Journal;

// s'il nous faudra un getEtat(), il faut le faire en synchronized (comme getRapport())
// pour éviter les bugs si jamais ya un thread qui veut le récupérer quand un autre thread
// est en train de le changer
// dans ce cas on pourra supprimer volatile quand on crée l'attribut etat mais on peut
// le laisser aussi, better safe than sorry

public class Mission {
    private final int id;
    private String nom;
    private CorpsCeleste corpsCeleste;
    private LocalTime heureLancement;
    private int budget;
    private Directeur directeur;
    private List<Operateur> operateurs;
    private List<Engin> engins;
    private final List<Operateur> operateursPromus = new ArrayList<>();
    private List<Zone.TypeEchantillon> echantillonsPreleves = new ArrayList<>();
    private volatile EtatMission etat = EtatMission.PLANIFIEE; // volatile pour que le programme puisse
    // consulter l'état pendant la simulation
    private RapportMission rapport;
    private int zonesObjectifsExplorees = 0; // sera affiché dans le rapport

    public enum EtatMission {
        PLANIFIEE,
        EN_COURS,
        TERMINEE
    }

    public Mission(
            int newId,
            String newNom,
            CorpsCeleste newCorpsCeleste,
            LocalTime newHeure,
            int newBudget,
            Directeur newDirecteur,
            List<Operateur> newOperateurs,
            List<Engin> newEngins) {
        id = newId;
        nom = newNom;
        corpsCeleste = newCorpsCeleste;
        heureLancement = newHeure;
        budget = newBudget;
        directeur = newDirecteur;
        operateurs = newOperateurs;
        engins = newEngins;
        if (operateurs.size() != engins.size()) {
            throw new IllegalArgumentException(
                    "Chaque opérateur et chaque engin de la mission doivent être associés un à un.");
        }
        for (Operateur operateur : operateurs) {
            if (operateur == null || operateur.getEnginEnCours() == null
                    || !engins.contains(operateur.getEnginEnCours())
                    || operateur.getEnginEnCours().getOperateur() != operateur) {
                throw new IllegalArgumentException(
                        "Chaque opérateur de la mission doit piloter un engin associé.");
            }
        }
        for (Engin engin : engins) {
            if (engin == null || engin.getOperateur() == null
                    || !operateurs.contains(engin.getOperateur())
                    || engin.getOperateur().getEnginEnCours() != engin) {
                throw new IllegalArgumentException(
                        "Chaque engin de la mission doit être associé à un opérateur.");
            }
        }
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getBudget() {
        return budget;
    }

    public List<Operateur> getOperateursPromus() {
        return List.copyOf(operateursPromus);
    }

    public EtatMission getEtat() {
        return etat;
    }

    public LocalTime getHeureLancement() {
        return heureLancement;
    }

    public void listNombreEchantillonsPreleves() {
        System.out.println("Échantillons prélevés :");
        for (Zone.TypeEchantillon typeEchantillon : Zone.TypeEchantillon.values()) {
            int compteurEchantillon = 0;
            for (int i = 0; i < echantillonsPreleves.size(); i++) {
                if (echantillonsPreleves.get(i) == typeEchantillon) {
                    compteurEchantillon++;
                }
            }
            System.out.println("  - " + typeEchantillon + " : " + compteurEchantillon);
        }

    }

    public void genererZonesObjectifs(Random random, CorpsCeleste corpsCeleste) {
        int minZonesObjectifs =
                (int) (0.25 * (corpsCeleste.getLongueur() * corpsCeleste.getLargeur())); // 25% des zones
        int maxZonesObjectifs =
                (int) (0.75 * (corpsCeleste.getLongueur() * corpsCeleste.getLargeur())); // 75% des zones
        corpsCeleste.setNombreZonesObjectifs(
                random.nextInt(maxZonesObjectifs - minZonesObjectifs + 1) + minZonesObjectifs);
        for (int i = 0; i < corpsCeleste.getNombreZonesObjectifs(); i++) {
            int x, y;
            do {
                x = random.nextInt(corpsCeleste.getLongueur());
                y = random.nextInt(corpsCeleste.getLargeur());
            } while (corpsCeleste.getCarte()[x][y].isObjectif());
            // on s'assure que la zone n'est pas déjà un objectif
            corpsCeleste.getCarte()[x][y].setObjectif(true);

        }
    }

    public boolean verifierMissionReussie() {
        for (int x = 0; x < corpsCeleste.getLongueur(); x++) {
            for (int y = 0; y < corpsCeleste.getLargeur(); y++) {
                if (corpsCeleste.getCarte()[x][y].isObjectif()) {
                    // nous ne comptons que les zones objectives prélevées comme étant explorées,
                    // car le fait de cartographier une zone sert à rendere le déplacement sûr
                    // pour un rover, à s'assurer qu'il ne tombe pas en panne lors du déplacement
                    if (corpsCeleste.getCarte()[x][y].isPreleve()) {
                        zonesObjectifsExplorees++;
                    }
                }
            }
        }
        if (zonesObjectifsExplorees
                >= Config.SEUIL_REUSSITE * corpsCeleste.getNombreZonesObjectifs()) {
            Journal.afficher(
                    "Mission réussie : " + zonesObjectifsExplorees
                            + " zones objectifs explorées sur "
                            + corpsCeleste.getNombreZonesObjectifs() + " zones objectifs.");
            return true;
        } else {
            for (Engin engin : engins) {
                if (engin.getEtat() != Etat.Detruit
                        && engin.getEtat() != Etat.Panne
                        && engin.getStrategieExploration() instanceof ExplorationPrelevement) {
                    return false;
                }
            }
            Journal.afficher(
                    "Mission échouée : plus aucun engin capable de prélever n'est disponible.");
            return false;
        }
    }

    // synchronized permet d'éviter les bugs lors de la consultation de l'état/récupération
    // du rapport par plusieurs thread en même temps
    public synchronized void terminerMission(
            int nbreZonesExplorees,
            int nbreEchantillons,
            int interetTotal) {
        if (!(etat == EtatMission.EN_COURS)) {
            Journal.afficher("Mission pas en cours, donc impossible à terminer");
            return;
        }

        Journal.afficher("Clôture de la mission \"" + nom + "\".");
        boolean reussite = verifierMissionReussie();

        if (reussite) {
            for (Operateur op : operateurs) {
                for (Cadet cadet : new ArrayList<>(op.getCadetsSousTutelle())) {
                    if (cadet.isMissionEnCours()) {
                        cadet.incrementerCompteurMissionsReussies();
                        cadet.setMissionEnCours(false);
                    }
                    if (cadet.getCompteurMissionsReussies() >= 3) {
                        operateursPromus.add(cadet.promotion());
                    }
                }
            }
            directeur.incrementerMissionsReussies(budget);
        } else {
            directeur.incrementerMissionsEchouees(budget);
        }
        for (Operateur op : operateurs) {
            op.setMissionEnCours(false);
            for (Cadet cadet : op.getCadetsSousTutelle()) {
                cadet.setMissionEnCours(false);
            }
        }
        directeur.decrementerMissionsEnCours();

        for (Engin engin : engins) {
            if (engin.getEtat() != Etat.Detruit) {
                Journal.afficher(
                        "L'engin " + engin.getNom()
                                + " est de retour à la base et est maintenant disponible.");
                engin.setEtat(Etat.Disponible);
            }
            engin.libererMission();
            engin.libererOperateur();
        }

        etat = EtatMission.TERMINEE;
        this.rapport = new RapportMission(
                this.nom,
                this.heureLancement,
                this.corpsCeleste.getNom(),
                corpsCeleste.getLongueur() * corpsCeleste.getLargeur(),
                corpsCeleste.getNombreZonesObjectifs(),
                nbreZonesExplorees,
                zonesObjectifsExplorees,
                nbreEchantillons,
                interetTotal,
                reussite,
                budget);
        Journal.afficher(
                "Mission \"" + nom + "\" terminée : "
                        + (reussite ? "réussite." : "échec."));
        Journal.afficher("Bilan : " + nbreZonesExplorees + " zones explorées sur "
                + corpsCeleste.getNombreZonesObjectifs() + " zones objectifs, "
                + nbreEchantillons + " échantillons, intérêt scientifique total de "
                + interetTotal + ", budget de " + budget + ".");
    }

    // synchronized permet d'éviter les bugs lors de la consultation de l'état/récupération
    // du rapport par plusieurs thread en même temps
    public synchronized RapportMission getRapport() {
        if (etat != EtatMission.TERMINEE) {
            throw new IllegalStateException("Mission n'est pas encore terminée, impossible de récupérer le rapport");
        }
        return rapport;
    }

    public void executerMission() {
        genererZonesObjectifs(Config.random, corpsCeleste);
        Journal.afficher("Démarrage de la mission \"" + nom + "\".");
        demarrerMission();
    }

    public void demarrerMission() {
        // Conditions de démarrage de la mission
        for (Operateur op : operateurs) {
            if (op.isMissionEnCours()) {
                Journal.afficher(
                        "Impossible de démarrer la mission : l'opérateur "
                                + op.getNom() + " est déjà en mission.");
                return;
            }
            for (Cadet cadet : op.getCadetsSousTutelle()) {
                if (cadet.isMissionEnCours()) {
                    Journal.afficher(
                            "Impossible de démarrer la mission : le cadet "
                                    + cadet.getNom() + " est déjà en mission.");
                    return;
                }
            }
        }
        for (Engin engin : engins) {
            if (engin.getEtat() != Etat.Disponible) {
                Journal.afficher(
                        "Impossible de démarrer la mission : l'engin "
                                + engin.getNom() + " n'est pas disponible.");
                return;
            }
            if (engin.getOperateur() == null) {
                Journal.afficher(
                        "Impossible de démarrer la mission : l'engin "
                                + engin.getNom() + " n'a pas d'opérateur assigné.");
                return;
            }
        }
        if (directeur == null) {
            Journal.afficher("Impossible de démarrer la mission : aucun directeur assigné.");
            return;
        }

        // Démarrage de la mission
        etat = EtatMission.EN_COURS;

        for (Operateur op : operateurs) {
            op.setMissionEnCours(true);
            for (Cadet cadet : op.getCadetsSousTutelle()) {
                cadet.setMissionEnCours(true);
            }
        }
        directeur.incrementerMissionsEnCours();
        for (Engin engin : engins) {
            engin.setEtat(Etat.EnMission);
            engin.assignerMission(id);
        }

        java.time.Instant startTime = java.time.Instant.now();
        java.time.Instant tempsFin = startTime.plusMillis(
                (corpsCeleste.getNombreZonesObjectifs() * Config.TEMPS_PAR_ZONE) / engins.size());
        while (java.time.Instant.now().isBefore(tempsFin)) {
            for (Operateur op : operateurs) {
                if (op.getCompetences().contains(Operateur.Competence.MAINTENANCE)
                        && !op.getCooldownEnCours()) {
                    for (Engin engin : engins) {
                        if (engin.getEtat() == Etat.Panne) {
                            engin.reparer(op);
                            op.setCooldownEnCours(true);
                            // on sort de la boucle des engins pour ne pas essayer de réparer
                            // plusieurs engins en même temps avec le même opérateur
                            break;
                        }
                    }
                }
            }
            for (Operateur op : operateurs) {
                Engin engin = op.getEnginEnCours();
                if (op.getCompetences().contains(Operateur.Competence.PILOTAGE_ROVER)
                        && !op.getCooldownEnCours()) {
                    if (engin.getEtat() == Etat.EnMission
                            && engin.getStrategieExploration() instanceof ExplorationPrelevement) {
                        List<List<Integer>> positionsDisponibles = new ArrayList<>();
                        for (int x = 0; x < corpsCeleste.getLongueur(); x++) {
                            for (int y = 0; y < corpsCeleste.getLargeur(); y++) {
                                Zone zone = corpsCeleste.getCarte()[x][y];
                                if (!zone.isPreleve()
                                        && !(zone.isCartographie() && zone.isARisque())) {
                                    positionsDisponibles.add(List.of(x, y));
                                }
                            }
                        }
                        if (!positionsDisponibles.isEmpty()) {
                            List<Integer> newPosition = positionsDisponibles.get(
                                    Config.random.nextInt(positionsDisponibles.size()));
                            if (engin.deplacer(newPosition, id, corpsCeleste)
                                    && engin.getEtat() != Etat.Detruit
                                    && engin.getEtat() != Etat.Panne) {
                                engin.explorer(corpsCeleste);
                                echantillonsPreleves.add(
                                        corpsCeleste.getCarte()[newPosition.get(0)][newPosition.get(1)]
                                                .getTypeEchantillon());
                            }
                        }
                        op.setCooldownEnCours(true);
                    }
                } else if (op.getCompetences().contains(Operateur.Competence.PILOTAGE_DRONE)
                        && !op.getCooldownEnCours()) {
                    if (engin.getEtat() == Etat.EnMission
                            && engin.getStrategieExploration() instanceof ExplorationCartographie) {
                        List<List<Integer>> positionsDisponibles = new ArrayList<>();
                        for (int x = 0; x < corpsCeleste.getLongueur(); x++) {
                            for (int y = 0; y < corpsCeleste.getLargeur(); y++) {
                                if (!corpsCeleste.getCarte()[x][y].isCartographie()) {
                                    positionsDisponibles.add(List.of(x, y));
                                }
                            }
                        }
                        if (!positionsDisponibles.isEmpty()) {
                            List<Integer> newPosition = positionsDisponibles.get(
                                    Config.random.nextInt(positionsDisponibles.size()));
                            if (engin.deplacer(newPosition, id, corpsCeleste)
                                    && engin.getEtat() != Etat.Detruit
                                    && engin.getEtat() != Etat.Panne) {
                                engin.explorer(corpsCeleste);
                            }
                        }
                        op.setCooldownEnCours(true);
                    }
                }
            }
            for (Operateur op : operateurs) {
                if (op.getCooldownEnCours()) {
                    op.setCooldownEnCours(false);
                }
            }
        }
        terminerMission(
                corpsCeleste.getNombreZonesExplorees(),
                corpsCeleste.getNombreEchantillonsPreleves(),
                corpsCeleste.getInteretTotal());
    }
}