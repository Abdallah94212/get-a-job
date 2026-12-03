package getajob.ecrans;

import java.awt.Color;
import java.awt.Graphics2D;

import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Ressources;

/**
 * 6. UN ÉCRAN. Le jeu montre un seul écran à la fois : le titre, un récit ou la partie.
 * Chaque écran sait faire deux choses, chacun à sa façon : se mettre à jour et se dessiner.
 * C'est une classe abstraite : on ne crée jamais un « Ecran » tout court, seulement ses sous-classes.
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

    /** Écrit un texte au milieu de l'écran, à la hauteur y. */
    protected static void ecrireAuCentre(Graphics2D g, String texte, int y, float taille, Color couleur) {
        g.setFont(Ressources.police(taille));
        g.setColor(couleur);
        int largeur = g.getFontMetrics().stringWidth(texte);
        g.drawString(texte, (Jeu.LARGEUR - largeur) / 2, y);
    }
}
