package spatiale.logging;

import spatiale.config.Config;

public final class Journal {
    private Journal() {
    }

    public static void afficher(String message) {
        if (Config.AFFICHER_MESSAGES) {
            System.out.println(message);
        }
    }
}
