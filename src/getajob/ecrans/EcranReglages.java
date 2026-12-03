package getajob.ecrans;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Reglages;
import getajob.moteur.Ressources;

/**
 * L'écran des réglages : le son, la difficulté et la taille de la fenêtre.
 * Flèches haut et bas : choisir une ligne. Entrée (ou gauche, droite) : changer sa valeur. Échap : revenir au titre.
 */
public class EcranReglages extends Ecran {
    private static final int SON = 0;
    private static final int DIFFICULTE = 1;
    private static final int TAILLE = 2;
    private static final int RETOUR = 3;

    private int choix;

    public EcranReglages(Jeu jeu) {
        super(jeu);
    }

    @Override
    public void mettreAJour(double dt, Clavier clavier) {
        choix = choisir(choix, 4, clavier);
        boolean changer = clavier.vientDAppuyer(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT);
        if (clavier.vientDAppuyer(KeyEvent.VK_ESCAPE) || (changer && choix == RETOUR)) {
            Ressources.jouerSon("ui_valide");
            jeu.changerEcran(new EcranTitre(jeu));
            return;
        }
        if (changer) {
            switch (choix) {
                case SON -> Reglages.basculerSon();
                case DIFFICULTE -> Reglages.choisirDifficulte(Reglages.difficulte().suivante());
                case TAILLE -> {
                    Reglages.changerTaille();
                    jeu.ajusterFenetre();
                }
                default -> { }
            }
            Ressources.jouerSon("ui_valide");        // on l'entend seulement si le son est activé
        }
    }

    @Override
    public void dessiner(Graphics2D g) {
        dessinerFond(g, 0);
        ecrireAuCentre(g, "RÉGLAGES", 80, 40, ORANGE);
        Reglages.Difficulte difficulte = Reglages.difficulte();
        dessinerChoix(g, new String[] {
                "SON : " + (Reglages.son() ? "ACTIVÉ" : "COUPÉ"),
                "DIFFICULTÉ : " + difficulte + " (" + difficulte.vies() + " VIES)",
                "FENÊTRE : " + (Reglages.zoom() == 3 ? "GRANDE" : "PETITE"),
                "RETOUR"}, choix, 130);
        ecrireAuCentre(g, "FLÈCHES : CHOISIR     ENTRÉE : CHANGER     ÉCHAP : RETOUR", 250, 11, GRIS);
    }
}
