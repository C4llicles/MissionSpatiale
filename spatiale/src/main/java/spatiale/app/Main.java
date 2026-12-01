package spatiale.app;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import spatiale.config.Config;
import spatiale.domain.engin.Drone;
import spatiale.domain.engin.Engin;
import spatiale.domain.engin.Engin.Etat;
import spatiale.domain.engin.Rover;
import spatiale.domain.exploration.CorpsCeleste;
import spatiale.domain.exploration.CorpsCeleste.TypeMonde;
import spatiale.domain.mission.Mission;
import spatiale.domain.mission.Mission.EtatMission;
import spatiale.domain.mission.RapportMission;
import spatiale.domain.personnel.Cadet;
import spatiale.domain.personnel.Directeur;
import spatiale.domain.personnel.Operateur;
import spatiale.domain.personnel.Operateur.Competence;
import spatiale.domain.personnel.Personne;
import spatiale.persistence.DepotRapports;

public class Main {
    private static final DateTimeFormatter FORMAT_HEURE_LANCEMENT =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy 'à' HH:mm:ss", Locale.FRENCH);

    public static void main(String[] args) throws InterruptedException, ExecutionException {

        ExecutorService executor = Executors.newFixedThreadPool(Config.MISSIONS_SIMULTANEES_MAX);
        DepotRapports depot = new DepotRapports();
        Queue<Mission> fileMissions = new PriorityQueue<>(
                Comparator.comparing(Mission::getHeureLancement)
                        .thenComparingInt(Mission::getId));

        CorpsCeleste mars = new CorpsCeleste(1, "Mars", 5, 5, TypeMonde.ROCHEUSE);
        CorpsCeleste lune = new CorpsCeleste(2, "Lune", 3, 3, TypeMonde.LUNE);
        CorpsCeleste titan = new CorpsCeleste(3, "Titan", 10, 10, TypeMonde.GAZEUSE);

        Directeur directeur = new Directeur("Martin", "Alex", Personne.Genre.Autre, "0000000000");

        Operateur operateur = new Operateur(
                "Durand", "Camille", Personne.Genre.Autre, "0000000000",
                Set.of(Competence.PILOTAGE_ROVER, Competence.GEOLOGIE));
        Operateur operateur2 = new Operateur(
                "Dupont", "Julien", Personne.Genre.Autre, "0000000000",
                Set.of(Competence.PILOTAGE_ROVER, Competence.ENERGIE));
        Operateur operateur3 = new Operateur(
                "Lefevre", "Sophie", Personne.Genre.Autre, "0000000000",
                Set.of(Competence.PILOTAGE_ROVER, Competence.TELECOMMUNICATIONS));
        Operateur operateurMaintenance = new Operateur(
                "Moreau", "Lucas", Personne.Genre.Autre, "0000000000",
                Set.of(Competence.MAINTENANCE, Competence.PILOTAGE_ROVER));
        Operateur piloteDrone = new Operateur(
                "Bernard", "Ines", Personne.Genre.Femme, "0000000000",
                Set.of(Competence.PILOTAGE_DRONE, Competence.TELECOMMUNICATIONS));
        Operateur piloteDrone2 = new Operateur(
                "Garcia", "Noah", Personne.Genre.Homme, "0000000000",
                Set.of(Competence.PILOTAGE_DRONE, Competence.GEOLOGIE));
        Operateur piloteRoverLune = new Operateur(
                "Robert", "Alice", Personne.Genre.Femme, "0000000000",
                Set.of(Competence.PILOTAGE_ROVER, Competence.GEOLOGIE));
        Operateur piloteDroneLune = new Operateur(
                "Fournier", "Theo", Personne.Genre.Homme, "0000000000",
                Set.of(Competence.PILOTAGE_DRONE, Competence.TELECOMMUNICATIONS));
        Operateur maintenanceLune = new Operateur(
                "Girard", "Lea", Personne.Genre.Femme, "0000000000",
                Set.of(Competence.MAINTENANCE, Competence.ENERGIE, Competence.PILOTAGE_ROVER));
        Operateur piloteRoverTitan = new Operateur(
                "Mercier", "Paul", Personne.Genre.Homme, "0000000000",
                Set.of(Competence.PILOTAGE_ROVER, Competence.ENERGIE));
        Operateur piloteDroneTitan = new Operateur(
                "Blanc", "Jade", Personne.Genre.Femme, "0000000000",
                Set.of(Competence.PILOTAGE_DRONE, Competence.GEOLOGIE));
        Operateur maintenanceTitan = new Operateur(
                "Guerin", "Louis", Personne.Genre.Homme, "0000000000",
                Set.of(Competence.MAINTENANCE, Competence.TELECOMMUNICATIONS, Competence.PILOTAGE_ROVER));

        List<Operateur> operateurs = new ArrayList<>(List.of(
                operateur, operateur2, operateur3, operateurMaintenance,
                piloteDrone, piloteDrone2, piloteRoverLune, piloteDroneLune,
                maintenanceLune, piloteRoverTitan, piloteDroneTitan, maintenanceTitan));

        Cadet cadetAttentePromotion = new Cadet("Muller", "Chloe", Personne.Genre.Femme, "0000000000", operateur);
        cadetAttentePromotion.setNbreMissionsReussies(2);
        new Cadet("Henry", "Adam", Personne.Genre.Homme, "0000000000", maintenanceTitan);
        new Cadet("Bonnet", "Hugo", Personne.Genre.Homme, "0000000000", piloteRoverLune);
        new Cadet("Lambert", "Nina", Personne.Genre.Femme, "0000000000", maintenanceLune);
        new Cadet("Petit", "Emma", Personne.Genre.Femme, "0000000000", operateur);
        new Cadet("Rousseau", "Maxime", Personne.Genre.Homme, "0000000000", operateurMaintenance);

        List<Engin> enginsMission1 = List.of(
                new Rover(1, "Rover_s100", operateur),
                new Rover(2, "Rover_a550", operateur2),
                new Rover(3, "Rover_7200", operateur3),
                new Rover(14, "Rover_mars_4", operateurMaintenance),
                new Drone(4, "Drone_a10", piloteDrone),
                new Drone(5, "Drone_s50", piloteDrone2));

        List<Engin> enginsMission2 = List.of(
                new Rover(6, "Rover_lunaire_1", piloteRoverLune),
                new Rover(7, "Rover_lunaire_2", maintenanceLune),
                new Drone(8, "Drone_lunaire_1", piloteDroneLune));

        List<Engin> enginsMission3 = List.of(
                new Rover(10, "Rover_titan_1", piloteRoverTitan),
                new Rover(11, "Rover_titan_2", maintenanceTitan),
                new Drone(12, "Drone_titan_1", piloteDroneTitan));

        List<Engin> tousLesEngins = new ArrayList<>(enginsMission1);
        tousLesEngins.addAll(enginsMission2);
        tousLesEngins.addAll(enginsMission3);

        System.out.println("\n========== DÉBUT DE LA SIMULATION ==========\n");
        String nomMission = "Exploration de Mars";
        LocalDateTime lancementMars = LocalDateTime.now().plusSeconds(20);
        Mission mission1 = new Mission(
                1,
                nomMission,
                mars,
                lancementMars.toLocalTime(),
                100_000,
                directeur,
                List.of(
                        operateur,
                        operateur2,
                        operateur3,
                        operateurMaintenance,
                        piloteDrone,
                        piloteDrone2),
                enginsMission1);
        afficherCreationMission(mission1, lancementMars);

        fileMissions.add(mission1);

        LocalDateTime lancementLune = LocalDateTime.now();
        Mission mission2 = new Mission(
                2,
                "Exploration de la Lune",
                lune,
                lancementLune.toLocalTime(),
                80_000,
                directeur,
                List.of(
                        piloteRoverLune,
                        piloteDroneLune,
                        maintenanceLune),
                enginsMission2);
        afficherCreationMission(mission2, lancementLune);

        fileMissions.add(mission2);

        LocalDateTime lancementTitan = LocalDateTime.now();
        Mission mission3 = new Mission(
                3,
                "Exploration de Titan",
                titan,
                lancementTitan.toLocalTime(),
                120_000,
                directeur,
                List.of(piloteRoverTitan,
                        piloteDroneTitan,
                        maintenanceTitan),
                enginsMission3);
        afficherCreationMission(mission3, lancementTitan);

        fileMissions.add(mission3);

        List<Mission> toutesLesMissions = List.of(mission1, mission2, mission3);
        List<Future<?>> missionsSoumises = new ArrayList<>();
        try {
            while (!fileMissions.isEmpty()) {
                Mission prochaineMission = fileMissions.peek();

                if (prochaineMission.getHeureLancement().isAfter(LocalTime.now())) {
                    Thread.sleep(1000);
                    continue;
                }

                Mission mission = fileMissions.poll();
                missionsSoumises.add(executor.submit(() -> {
                    mission.executerMission();

                    List<Operateur> operateursPromus = mission.getOperateursPromus();
                    synchronized (operateurs) {
                        operateurs.addAll(operateursPromus);
                    }

                    if (operateursPromus.isEmpty()) {
                        System.out.println("\nFin de la mission \"" + mission.getNom()
                                + "\" : aucune promotion.");
                    } else {
                        for (Operateur operateurPromu : operateursPromus) {
                            System.out.println("\nNouvel opérateur créé après la mission \""
                                    + mission.getNom() + "\" : "
                                    + operateurPromu.getPrenom() + " "
                                    + operateurPromu.getNom());
                        }
                    }

                    RapportMission rapport = mission.getRapport();
                    depot.enregistrer(rapport);
                    System.out.println("\n" + rapport);
                }));
            }

            for (Future<?> future : missionsSoumises) {
                future.get();
            }
        } finally {
            executor.shutdown();
        }
        depot.close();

        Main affichage = new Main();
        System.out.println("\n========== BILAN FINAL ==========\n");
        affichage.listEnginsParEtat(tousLesEngins);
        System.out.println();
        affichage.listOperateursOccupesEtDisponibles(operateurs);
        System.out.println();
        affichage.listMissionsParBudget(toutesLesMissions);
        System.out.println();
        affichage.listEchantillonsParMissions(toutesLesMissions);
        System.out.println("\nTous les rapports de mission ont été enregistrés dans le dépôt.\n");
    }

    public static void afficher(String message) {
        if (Config.AFFICHER_MESSAGES) {
            System.out.println(message);
        }
    }

    private static void afficherCreationMission(Mission mission, LocalDateTime lancement) {
        System.out.println("Mission créée : \"" + mission.getNom()
                + "\" - démarrage prévu le " + lancement.format(FORMAT_HEURE_LANCEMENT));
    }

    public void listEnginsParEtat(List<Engin> engins) {
        System.out.println("Engins par état :");
        for (Etat etat : Etat.values()) {
            System.out.println("- " + etat + " :");
            boolean enginTrouve = false;
            for (Engin engin : engins) {
                if (engin.getEtat() == etat) {
                    System.out.println("  - " + engin.getNom() + " (ID : " + engin.getId() + ")");
                    enginTrouve = true;
                }
            }
            if (!enginTrouve) {
                System.out.println("  Aucun engin");
            }
        }
    }

    public void listOperateursOccupesEtDisponibles(List<Operateur> operateurs) {
        System.out.println("Opérateurs :");
        for (Operateur operateur : operateurs) {
            String statut = (operateur.isMissionEnCours()) ? "Occupé" : "Disponible";
            System.out.println("  - " + operateur.getPrenom() + " " + operateur.getNom()
                    + " (ID : " + operateur.getId() + ") - " + statut);
        }
    }

    public void listMissionsParBudget(List<Mission> missions) {
        System.out.println("Missions en cours :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.EN_COURS) {
                System.out.println("  - " + mission.getNom() + " (ID : " + mission.getId()
                        + ") - Budget : " + mission.getBudget());
            }
        }
        System.out.println("Missions terminées :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.TERMINEE) {
                System.out.println("  - " + mission.getNom() + " (ID : " + mission.getId()
                        + ") - Budget : " + mission.getBudget());
            }
        }
        System.out.println("Missions planifiées :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.PLANIFIEE) {
                System.out.println("  - " + mission.getNom() + " (ID : " + mission.getId()
                        + ") - Budget : " + mission.getBudget());
            }
        }
    }

    public void listEchantillonsParMissions(List<Mission> missions) {
        System.out.println("Échantillons prélevés :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.TERMINEE) {
                RapportMission rapport = mission.getRapport();
                System.out.println("  - " + mission.getNom() + " : "
                        + rapport.getNbreEchantillons() + " échantillon(s)");
            } else {
                System.out.println("  - " + mission.getNom() + " : rapport non disponible");
            }
        }
    }
}