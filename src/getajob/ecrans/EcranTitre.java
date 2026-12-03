package getajob.ecrans;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Ressources;

/**
 * 7. L'ÉCRAN TITRE. Un petit menu avec deux choix : JOUER ou QUITTER.
 * Flèches haut et bas : changer de choix. Entrée : valider.
 */
public class EcranTitre extends Ecran {
    private boolean jouerEstChoisi = true;     // vrai : JOUER est choisi ; faux : QUITTER est choisi

    public EcranTitre(Jeu jeu) {
        super(jeu);
    }

    @Override
    public void mettreAJour(double dt, Clavier clavier) {
        if (clavier.vientDAppuyer(KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_Z, KeyEvent.VK_S, KeyEvent.VK_W)) {
            jouerEstChoisi = !jouerEstChoisi;
        }
        if (clavier.vientDAppuyer(KeyEvent.VK_ESCAPE)) {
            System.exit(0);
        }
        if (clavier.vientDAppuyer(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) {
            if (jouerEstChoisi) {
                Ressources.jouerSon("ui_valide");
                jeu.changerEcran(new EcranRecit(jeu, "VENDREDI, 23 H. LE KREMLIN-BICÊTRE.", List.of(
                        "Trois mois de loyer en retard : 120 euros.",
                        "À 6 heures, la régie coupe le courant.",
                        "Youngssef, le livreur du Maître Poulet, s'est tordu la cheville.",
                        "Ce soir, ses livraisons sont pour toi : 40 euros la course.",
                        "Mais des racketteurs traînent dans l'avenue.",
                        "FLÈCHES : MARCHER     ESPACE : FRAPPER     ÉCHAP : PAUSE"),
                        new EcranPartie(jeu)));
            } else {
                System.exit(0);
            }
        }
    }

    @Override
    public void dessiner(Graphics2D g) {
        g.drawImage(Ressources.image("avenue"), 0, 0, null);
        g.setColor(new Color(18, 20, 28, 150));                  // un voile sombre sur le décor
        g.fillRect(0, 0, Jeu.LARGEUR, Jeu.HAUTEUR);
        ecrireAuCentre(g, "GET A JOB", 110, 64, ORANGE);
        ecrireAuCentre(g, "UNE NUIT POUR PAYER LE LOYER", 136, 16, BLANC);
        ecrireAuCentre(g, jouerEstChoisi ? "> JOUER <" : "JOUER", 185, 15, jouerEstChoisi ? ORANGE : BLANC);
        ecrireAuCentre(g, jouerEstChoisi ? "QUITTER" : "> QUITTER <", 205, 15, jouerEstChoisi ? BLANC : ORANGE);
        ecrireAuCentre(g, "FLÈCHES : CHOISIR     ENTRÉE : VALIDER", 250, 11, GRIS);
    }
}
