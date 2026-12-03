package getajob.ecrans;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import getajob.moteur.Clavier;
import getajob.moteur.Jeu;

/**
 * 8. UN ÉCRAN DE RÉCIT. Un titre et quelques phrases sur fond noir.
 * Il sert pour l'introduction et pour les trois fins. Entrée : on passe à l'écran suivant.
 */
public class EcranRecit extends Ecran {
    private final String titre;
    private final List<String> lignes;
    private final Ecran suivant;

    public EcranRecit(Jeu jeu, String titre, List<String> lignes, Ecran suivant) {
        super(jeu);
        this.titre = titre;
        this.lignes = lignes;
        this.suivant = suivant;
    }

    @Override
    public void mettreAJour(double dt, Clavier clavier) {
        if (clavier.vientDAppuyer(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) {
            jeu.changerEcran(suivant);
        }
    }

    @Override
    public void dessiner(Graphics2D g) {
        g.setColor(NUIT);
        g.fillRect(0, 0, Jeu.LARGEUR, Jeu.HAUTEUR);
        ecrireAuCentre(g, titre, 54, 20, ORANGE);
        for (int i = 0; i < lignes.size(); i++) {
            ecrireAuCentre(g, lignes.get(i), 90 + i * 20, 14, BLANC);
        }
        ecrireAuCentre(g, "ENTRÉE : CONTINUER", 254, 11, GRIS);
    }
}
