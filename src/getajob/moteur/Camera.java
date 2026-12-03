package getajob.moteur;

import getajob.entites.Personnage;

/**
 * 5. LA CAMÉRA. L'avenue fait 4 260 pixels de large, mais l'écran seulement 480.
 * La caméra garde le héros au milieu de l'écran, sans sortir du décor.
 * Pour dessiner quelque chose, on retire x() à sa position : on passe du monde à l'écran.
 */
public class Camera {
    private int x;

    public void suivre(Personnage cible, int largeurDuMonde) {
        x = (int) cible.x() - Jeu.LARGEUR / 2;
        x = Math.max(0, x);                                  // pas avant le début de l'avenue
        x = Math.min(x, largeurDuMonde - Jeu.LARGEUR);       // pas après la fin
    }

    public int x() {
        return x;
    }
}
