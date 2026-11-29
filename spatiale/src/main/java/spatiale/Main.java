package spatiale;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

import spatiale.Operateur.Competence;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        ExecutorService executor = Executors.newFixedThreadPool(Config.MISSIONS_SIMULTANEES_MAX);
        DepotRapports depot = new DepotRapports();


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
                LocalDate.now(),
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

        Future<?> mission1Future = executor.submit(() -> {
                mission1.genererZonesObjectifs(Config.random, mars);

                afficher("Démarrage de la mission \"" + nomMission + "\".");
                mission1.demarrerMission();

                depot.enregistrer(mission1.getRapport());});

        Mission mission2 = new Mission(
                2,
                "Exploration de la Lune",
                lune,
                LocalDate.now(),
                80_000,
                directeur,
                List.of(
                        piloteRoverLune,
                        piloteDroneLune,
                        maintenanceLune),
                enginsMission2);


        Future<?> mission2Future = executor.submit(() -> {
                mission2.genererZonesObjectifs(Config.random, lune);

                afficher("Démarrage de la mission \"Exploration de la Lune\".");
                mission2.demarrerMission();

                depot.enregistrer(mission2.getRapport());});

        Mission mission3 = new Mission(
                3,
                "Exploration de Titan",
                titan,
                LocalDate.now(),
                120_000,
                directeur,
                List.of(piloteRoverTitan,
                        piloteDroneTitan,
                        maintenanceTitan),
                enginsMission3);


        Future<?> mission3Future = executor.submit(() -> {
                mission3.genererZonesObjectifs(Config.random, titan);

                afficher("Démarrage de la mission \"Exploration de Titan\".");
                mission3.demarrerMission();

                depot.enregistrer(mission3.getRapport());});

        
        try {
            List<Future<?>> futures = List.of(mission1Future, mission2Future, mission3Future);
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            executor.shutdown();
        }

        for (RapportMission rap : depot.trouverTousLesRapports()) {
            System.out.println();
            System.out.println(rap);
        }
        depot.close();
    }

    public static void afficher(String message) {
        if (Config.AFFICHER_MESSAGES) {
            System.out.println(message);
        }
    }
}