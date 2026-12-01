package spatiale.config;

import java.util.Random;

public class Config {
    public static final double SEUIL_REUSSITE = 0.7;
    public static volatile boolean AFFICHER_MESSAGES = false;
    public static final int TEMPS_PAR_ZONE = 20; // en millisecondes
    public static final Random random = new Random(123456789);
    public static final int MISSIONS_SIMULTANEES_MAX = 3;
    public static final double CHANCE_PANNE = 0.025; // 2.5%
}
