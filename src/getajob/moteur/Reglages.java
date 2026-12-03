package getajob.moteur;

/**
 * Les réglages du jeu, choisis dans l'écran Réglages : le son, la difficulté et la taille de la fenêtre.
 * Ils valent pour tout le jeu (d'où le static) et restent en mémoire tant que le jeu est ouvert.
 */
public final class Reglages {
    /** La difficulté décide d'une seule chose : le nombre de vies du héros au début de la nuit. */
    public enum Difficulte {
        FACILE(5), NORMAL(3), DIFFICILE(2);

        private final int vies;

        Difficulte(int vies) {
            this.vies = vies;
        }

        public int vies() {
            return vies;
        }

        /** La difficulté suivante ; après DIFFICILE, on revient à FACILE. */
        public Difficulte suivante() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    private static boolean son = true;
    private static Difficulte difficulte = Difficulte.NORMAL;
    private static int zoom = 3;                    // la fenêtre fait 480 x 270 pixels, multipliés par le zoom

    private Reglages() {
    }

    public static boolean son() {
        return son;
    }

    public static void basculerSon() {
        son = !son;
    }

    public static Difficulte difficulte() {
        return difficulte;
    }

    public static void choisirDifficulte(Difficulte nouvelle) {
        difficulte = nouvelle;
    }

    public static int zoom() {
        return zoom;
    }

    /** Deux tailles de fenêtre : petite (x2) ou grande (x3). */
    public static void changerTaille() {
        zoom = zoom == 3 ? 2 : 3;
    }
}
