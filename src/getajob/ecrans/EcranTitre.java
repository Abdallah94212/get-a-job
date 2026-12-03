package getajob.ecrans;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import getajob.monde.Niveau;
import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Ressources;

/**
 * L'écran titre : l'avenue défile lentement derrière le nom du jeu, et un menu propose JOUER, RÉGLAGES ou QUITTER.
 * Flèches haut et bas : choisir. Entrée : valider. Échap : quitter.
 */
public class EcranTitre extends Ecran {
    private static final String[] MENU = {"JOUER", "RÉGLAGES", "QUITTER"};

    private double defilement;
    private int choix;

    public EcranTitre(Jeu jeu) {
        super(jeu);
    }

    @Override
    public void mettreAJour(double dt, Clavier clavier) {
        defilement = (defilement + dt * 12) % (Niveau.LARGEUR - Jeu.LARGEUR);
        choix = choisir(choix, MENU.length, clavier);
        if (clavier.vientDAppuyer(KeyEvent.VK_ESCAPE)) {
            System.exit(0);
        } else if (clavier.vientDAppuyer(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) {
            Ressources.jouerSon("ui_valide");
            switch (choix) {
                case 0 -> commencer();
                case 1 -> jeu.changerEcran(new EcranReglages(jeu));
                default -> System.exit(0);
            }
        }
    }

    /** JOUER : le récit d'introduction, puis la partie. */
    private void commencer() {
        jeu.changerEcran(new EcranRecit(jeu, "VENDREDI, 23 H. LE KREMLIN-BICÊTRE.", List.of(
                    "Trois mois de loyer en retard : 120 euros.",
                    "À 6 heures, la régie coupe le courant.",
                    "Youngssef, le livreur du Maître Poulet, s'est tordu la cheville.",
                    "Ce soir, ses livraisons sont pour toi : 40 euros la course.",
                    "Mais des racketteurs traînent dans l'avenue. Ils visent les livreurs.",
                    "Trois livraisons. Rentrer avant l'aube. Payer."),
                    "FLÈCHES OU ZQSD : MARCHER     ESPACE : REPOUSSER     ÉCHAP : PAUSE",
                new EcranPartie(jeu)));
    }

    @Override
    public void dessiner(Graphics2D g) {
        dessinerFond(g, defilement);
        ecrireAuCentre(g, "GET A JOB", 110, 64, ORANGE);
        ecrireAuCentre(g, "UNE NUIT POUR PAYER LE LOYER", 136, 16, BLANC);
        dessinerChoix(g, MENU, choix, 180);
        ecrireAuCentre(g, "FLÈCHES : CHOISIR     ENTRÉE : VALIDER", 250, 11, GRIS);
    }
}
