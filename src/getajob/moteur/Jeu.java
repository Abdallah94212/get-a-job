package getajob.moteur;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.Timer;

import getajob.ecrans.Ecran;
import getajob.ecrans.EcranTitre;

/**
 * 2. LA BOUCLE DE JEU. 60 fois par seconde, le jeu fait deux choses :
 *    - il met à jour l'écran courant (les personnages bougent, les règles s'appliquent) ;
 *    - il le redessine.
 *
 * L'écran courant peut être le titre, un récit ou la partie. Pour changer d'écran, on appelle changerEcran :
 * c'est le design pattern State.
 *
 * Le jeu dessine dans une petite image de 480 x 270 pixels, puis l'agrandit 3 fois : c'est le pixel art.
 */
public class Jeu extends JPanel {
    public static final int LARGEUR = 480;
    public static final int HAUTEUR = 270;
    public static final int ZOOM = 3;

    private final BufferedImage dessin = new BufferedImage(LARGEUR, HAUTEUR, BufferedImage.TYPE_INT_RGB);
    private final Clavier clavier = new Clavier();
    private Ecran ecran;
    private long dernierTour;

    public Jeu() {
        setPreferredSize(new Dimension(LARGEUR * ZOOM, HAUTEUR * ZOOM));
        setFocusable(true);
        addKeyListener(clavier);
        ecran = new EcranTitre(this);
    }

    /** Lance la boucle : un tour toutes les 16 millisecondes, soit environ 60 tours par seconde. */
    public void demarrer() {
        dernierTour = System.nanoTime();
        new Timer(16, evenement -> tour()).start();
        requestFocusInWindow();
    }

    /** Un tour de boucle. dt = le temps passé depuis le tour d'avant, en secondes (environ 0,016). */
    private void tour() {
        long maintenant = System.nanoTime();
        double dt = Math.min((maintenant - dernierTour) / 1_000_000_000.0, 0.05);
        dernierTour = maintenant;
        ecran.mettreAJour(dt, clavier);
        clavier.finDuTour();
        repaint();
    }

    public void changerEcran(Ecran nouveau) {
        ecran = nouveau;
    }

    public Clavier clavier() {
        return clavier;
    }

    /** Swing appelle cette méthode pour dessiner : on dessine l'écran en petit, puis on l'agrandit. */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D pinceau = dessin.createGraphics();
        pinceau.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        ecran.dessiner(pinceau);
        pinceau.dispose();
        g.drawImage(dessin, 0, 0, LARGEUR * ZOOM, HAUTEUR * ZOOM, null);
    }
}
