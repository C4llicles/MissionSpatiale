package spatiale;

import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

import spatiale.Operateur.Competence;
import spatiale.CorpsCeleste.TypeMonde;
import spatiale.Engin.Etat;
import spatiale.Mission.EtatMission;

public class MainOld {
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        ExecutorService executor = Executors.newFixedThreadPool(Config.MISSIONS_SIMULTANEES_MAX);
        DepotRapports depot = new DepotRapports();
        Queue<Mission> fileMissions = new ArrayDeque<>();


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

        new Cadet("Muller", "Chloe", Personne.Genre.Femme, "0000000000", piloteRoverTitan);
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

        String nomMission = "Exploration de Mars";
        Mission mission1 = new Mission(
                1,
                nomMission,
                mars,
                LocalTime.now().plusSeconds(20),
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

        fileMissions.add(mission1);

        Mission mission2 = new Mission(
                2,
                "Exploration de la Lune",
                lune,
                LocalTime.now(),
                80_000,
                directeur,
                List.of(
                        piloteRoverLune,
                        piloteDroneLune,
                        maintenanceLune),
                enginsMission2);


        fileMissions.add(mission2);

        Mission mission3 = new Mission(
                3,
                "Exploration de Titan",
                titan,
                LocalTime.now(),
                120_000,
                directeur,
                List.of(piloteRoverTitan,
                        piloteDroneTitan,
                        maintenanceTitan),
                enginsMission3);


        fileMissions.add(mission3);

        List<Mission> toutesLesMissions = List.of(mission1, mission2, mission3);
        List<Future<?>> missionsSoumises = new ArrayList<>();
        try {
            while (!fileMissions.isEmpty()) {
                int missionsAExaminer = fileMissions.size();
                LocalTime heureActuelle = LocalTime.now();

                for (int i = 0; i < missionsAExaminer; i++) {
                    Mission mission = fileMissions.remove();
                    if (!mission.getHeureLancement().isAfter(heureActuelle)) {
                        missionsSoumises.add(executor.submit(() -> {
                            mission.executerMission();
                            List<Operateur> operateursPromus = mission.getOperateursPromus();
                            synchronized (operateurs) {
                                operateurs.addAll(operateursPromus);
                            }
                            if (operateursPromus.isEmpty()) {
                                System.out.println("Fin de la mission \"" + mission.getNom()
                                        + "\" : aucune promotion.");
                            } else {
                                for (Operateur operateurPromu : operateursPromus) {
                                    System.out.println("Nouvel opérateur créé après la mission \""
                                            + mission.getNom() + "\" : "
                                            + operateurPromu.getPrenom() + " "
                                            + operateurPromu.getNom());
                                }
                            }
                            RapportMission rapport = mission.getRapport();
                            depot.enregistrer(rapport);
                            System.out.println("\n" + rapport);
                        }));
                    } else {
                        fileMissions.add(mission);
                    }
                }

                if (!fileMissions.isEmpty()) {
                    Thread.sleep(1000);
                }
            }

            for (Future<?> future : missionsSoumises) {
                future.get();
            }
        } finally {
            executor.shutdown();
        }
        System.out.println("\nTous les rapports de mission ont été enregistrés dans le dépôt.\n");
        depot.close();
    }

    public static void afficher(String message) {
        if (Config.AFFICHER_MESSAGES) {
            System.out.println(message);
        }
    }

    public void listEnginsParEtat(List<Engin> engins) {
        System.out.println("Liste des engins par état :");
        for (Etat etat : Etat.values()) {
            System.out.println("État : " + etat);
            for (Engin engin : engins) {
                if (engin.getEtat() == etat) {
                    System.out.println("  - " + engin.getNom() + " (ID: " + engin.getId() + ")");
                }
            }
        }
    }

    public void listOperateursOccupesEtDisponibles(List<Operateur> operateurs) {
        System.out.println("Liste des opérateurs occupés et disponibles :");
        for (Operateur operateur : operateurs) {
            String statut = (operateur.isMissionEnCours()) ? "Occupé" : "Disponible";
            System.out.println("  - " + operateur.getNom() + " " + operateur.getPrenom() + " (ID: " + operateur.getId() + ") - Statut : " + statut);
        }
    }

    public void listMissionsParBudget(List<Mission> missions) {
        System.out.println("Liste des missions en cours :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.EN_COURS) {
                System.out.println("  - " + mission.getNom() + " (ID: " + mission.getId() + ") - Budget : " + mission.getBudget());
            }
        }
        System.out.println("Liste des missions terminées :");
        for (Mission mission : missions) {
            if (mission.getEtat() == EtatMission.TERMINEE) {
                System.out.println("  - " + mission.getNom() + " (ID: " + mission.getId() + ") - Budget : " + mission.getBudget());
            }
        }
		System.out.println("Liste des missions planifiées :");
		for (Mission mission : missions) {
			if (mission.getEtat() == EtatMission.PLANIFIEE) {
				System.out.println("  - " + mission.getNom() + " (ID: " + mission.getId() + ") - Budget : " + mission.getBudget());
			}
		}
    }

	public void listEchantillonsParMissions(List<Mission> missions) {
		for (Mission mission : missions) {
			if (mission.getEtat() == EtatMission.TERMINEE) {
				RapportMission rapport = mission.getRapport();
				System.out.println("Mission : " + mission.getNom() + " - Nombre d'échantillons prélevés : " + rapport.getNbreEchantillons());
			} else {
				System.out.println("Mission : " + mission.getNom() + " - Rapport non disponible.");
			}
		}
	}
}