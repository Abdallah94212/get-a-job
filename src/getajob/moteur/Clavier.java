package getajob.moteur;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/**
 * 3. LE CLAVIER. Java le prévient quand une touche est enfoncée ou relâchée. Il retient deux choses :
 *    - les touches tenues (pour marcher tant qu'on appuie) ;
 *    - les touches qu'on vient d'enfoncer, pendant un seul tour (pour frapper une seule fois).
 * Les flèches, ZQSD et WASD marchent toutes.
 */
public class Clavier extends KeyAdapter {
    private final Set<Integer> tenues = new HashSet<>();
    private final Set<Integer> justeAppuyees = new HashSet<>();

    @Override
    public void keyPressed(KeyEvent e) {
        appuyer(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        tenues.remove(e.getKeyCode());
    }

    /** Enfonce une touche. Les tests l'appellent aussi, pour jouer sans vrai clavier. */
    public void appuyer(int touche) {
        if (!tenues.contains(touche)) {
            justeAppuyees.add(touche);
        }
        tenues.add(touche);
    }

    /** À la fin de chaque tour, on oublie les touches « juste appuyées ». */
    public void finDuTour() {
        justeAppuyees.clear();
    }

    /** Vrai si l'une de ces touches vient d'être enfoncée, pendant ce tour. */
    public boolean vientDAppuyer(int... touches) {
        for (int touche : touches) {
            if (justeAppuyees.contains(touche)) {
                return true;
            }
        }
        return false;
    }

    /** Vrai si l'une de ces touches est tenue en ce moment. */
    public boolean tenue(int... touches) {
        for (int touche : touches) {
            if (tenues.contains(touche)) {
                return true;
            }
        }
        return false;
    }

    /** -1 pour aller à gauche, +1 pour aller à droite, 0 pour ne pas bouger. */
    public int directionX() {
        int direction = 0;
        if (tenue(KeyEvent.VK_RIGHT, KeyEvent.VK_D)) {
            direction += 1;
        }
        if (tenue(KeyEvent.VK_LEFT, KeyEvent.VK_Q, KeyEvent.VK_A)) {
            direction -= 1;
        }
        return direction;
    }

    /** -1 pour monter (vers les façades), +1 pour descendre (vers la chaussée), 0 pour ne pas bouger. */
    public int directionY() {
        int direction = 0;
        if (tenue(KeyEvent.VK_DOWN, KeyEvent.VK_S)) {
            direction += 1;
        }
        if (tenue(KeyEvent.VK_UP, KeyEvent.VK_Z, KeyEvent.VK_W)) {
            direction -= 1;
        }
        return direction;
    }
}
