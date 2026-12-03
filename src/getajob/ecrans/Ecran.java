package getajob.ecrans;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Ressources;

/**
 * Un écran du jeu : le titre, un récit, ou la partie. Le jeu n'en affiche qu'un à la fois ; passer de l'un à l'autre,
 * c'est changer d'état (Jeu.changerEcran). Chaque écran sait se mettre à jour et se dessiner à sa façon.
 */
public abstract class Ecran {
    protected static final Color ORANGE = new Color(240, 122, 26);
    protected static final Color BLANC = new Color(236, 232, 223);
    protected static final Color GRIS = new Color(150, 156, 172);
    protected static final Color NUIT = new Color(18, 20, 28);

    protected final Jeu jeu;

    protected Ecran(Jeu jeu) {
        this.jeu = jeu;
    }

    public abstract void mettreAJour(double dt, Clavier clavier);

    public abstract void dessiner(Graphics2D g);

    /** Écrit un texte centré horizontalement (y est la ligne de base du texte). */
    protected static void ecrireAuCentre(Graphics2D g, String texte, int y, float taille, Color couleur) {
        g.setFont(Ressources.police(taille));
        int largeur = g.getFontMetrics().stringWidth(texte);
        g.setColor(couleur);
        g.drawString(texte, (Jeu.LARGEUR - largeur) / 2, y);
    }

    /** Le fond des menus : l'avenue, décalée de defilement pixels, sous un voile sombre. */
    protected static void dessinerFond(Graphics2D g, double defilement) {
        g.drawImage(Ressources.image("avenue"), -(int) defilement, 0, null);
        g.setColor(new Color(18, 20, 28, 150));
        g.fillRect(0, 0, Jeu.LARGEUR, Jeu.HAUTEUR);
    }

    /** Monte ou descend d'une ligne dans un menu de nombre lignes ; après la dernière, on revient à la première. */
    protected static int choisir(int choix, int nombre, Clavier clavier) {
        if (clavier.vientDAppuyer(KeyEvent.VK_UP, KeyEvent.VK_Z, KeyEvent.VK_W)) {
            return (choix + nombre - 1) % nombre;
        }
        if (clavier.vientDAppuyer(KeyEvent.VK_DOWN, KeyEvent.VK_S)) {
            return (choix + 1) % nombre;
        }
        return choix;
    }

    /** Les lignes d'un menu, centrées, à partir de la hauteur y : la ligne choisie en orange, entre deux chevrons. */
    protected static void dessinerChoix(Graphics2D g, String[] lignes, int choix, int y) {
        for (int i = 0; i < lignes.length; i++) {
            if (i == choix) {
                ecrireAuCentre(g, "> " + lignes[i] + " <", y + i * 20, 15, ORANGE);
            } else {
                ecrireAuCentre(g, lignes[i], y + i * 20, 15, BLANC);
            }
        }
    }
}
