package getajob.ecrans;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.util.List;

import getajob.entites.Joueur;
import getajob.entites.Personnage;
import getajob.monde.Niveau;
import getajob.monde.Tournee;
import getajob.moteur.Camera;
import getajob.moteur.Clavier;
import getajob.moteur.Jeu;
import getajob.moteur.Ressources;

/**
 * 9. L'ÉCRAN DE LA PARTIE. Il réunit trois choses :
 *    - le Niveau : l'avenue et les personnages ;
 *    - la Tournee : les règles (argent, heure, victoire, défaite) ;
 *    - la Camera : elle suit le héros.
 * Échap met le jeu en pause.
 */
public class EcranPartie extends Ecran {
    private final Niveau niveau;
    private final Tournee tournee;
    private final Camera camera = new Camera();
    private boolean enPause;

    public EcranPartie(Jeu jeu) {
        super(jeu);
        niveau = new Niveau(jeu.clavier());
        tournee = new Tournee(niveau);
        camera.suivre(niveau.joueur(), Niveau.LARGEUR);
    }

    @Override
    public void mettreAJour(double dt, Clavier clavier) {
        if (clavier.vientDAppuyer(KeyEvent.VK_ESCAPE)) {
            enPause = !enPause;
        }
        if (enPause) {
            if (clavier.vientDAppuyer(KeyEvent.VK_Q, KeyEvent.VK_A)) {
                jeu.changerEcran(new EcranTitre(jeu));              // abandonner : retour au titre
            }
            return;                                                 // en pause, rien ne bouge
        }
        niveau.mettreAJour(dt);
        tournee.mettreAJour(dt);
        camera.suivre(niveau.joueur(), Niveau.LARGEUR);
        if (tournee.issue() != Tournee.Issue.EN_COURS) {
            jeu.changerEcran(ecranDeFin(tournee.issue()));
        }
    }

    /** La nuit est finie : on raconte la fin qui correspond, puis on revient au titre. */
    private Ecran ecranDeFin(Tournee.Issue issue) {
        Ecran titre = new EcranTitre(jeu);
        if (issue == Tournee.Issue.VICTOIRE) {
            Ressources.jouerSon("mission");
            return new EcranRecit(jeu, "LE LOYER EST PAYÉ.", List.of(
                    "La régie a reçu ses 120 euros. Le courant reste allumé.",
                    "Demain soir, il faudra recommencer."), titre);
        }
        if (issue == Tournee.Issue.PLUS_DE_VIES) {
            return new EcranRecit(jeu, "SUR LE TROTTOIR.", List.of(
                    "Ils t'ont pris les sacs, puis le reste.",
                    "À 6 heures, chez toi, la lumière s'éteint."), titre);
        }
        return new EcranRecit(jeu, "6:00. LE COMPTEUR SAUTE.", List.of(
                "Il te manquait " + (Tournee.LOYER - niveau.joueur().argent()) + " euros.",
                "La régie n'attend pas. Chez toi, il fait noir."), titre);
    }

    @Override
    public void dessiner(Graphics2D g) {
        g.drawImage(niveau.decor(), -camera.x(), 0, null);
        for (Personnage personnage : niveau.personnages()) {
            personnage.dessiner(g, camera);
        }
        dessinerLeBandeau(g);
        if (enPause) {
            g.setColor(new Color(18, 20, 28, 190));
            g.fillRect(0, 0, Jeu.LARGEUR, Jeu.HAUTEUR);
            ecrireAuCentre(g, "PAUSE", 120, 32, ORANGE);
            ecrireAuCentre(g, "ÉCHAP : REPRENDRE      Q : ABANDONNER", 150, 12, BLANC);
        }
    }

    /** En haut : l'heure, l'objectif, l'argent et les vies. En bas : le dernier message. */
    private void dessinerLeBandeau(Graphics2D g) {
        Joueur joueur = niveau.joueur();
        g.setColor(NUIT);
        g.fillRect(0, 0, Jeu.LARGEUR, 22);

        g.setFont(Ressources.police(16));
        g.setColor(BLANC);
        g.drawString(tournee.heure(), 8, 16);

        String fleche = tournee.destination() > joueur.x() ? "  >>>" : "  <<<";   // de quel côté aller
        g.setFont(Ressources.police(12));
        g.setColor(ORANGE);
        g.drawString(tournee.objectif() + fleche, 56, 15);

        g.setColor(BLANC);
        g.drawString(joueur.argent() + " / " + Tournee.LOYER + " €", 360, 15);

        for (int i = 0; i < Joueur.VIES_AU_DEPART; i++) {               // les vies : des carrés rouges ou gris
            g.setColor(i < joueur.vies() ? new Color(224, 74, 58) : new Color(70, 74, 88));
            g.fillRect(428 + i * 14, 7, 9, 9);
        }

        if (!tournee.message().isEmpty()) {
            g.setColor(NUIT);
            g.fillRect(0, Jeu.HAUTEUR - 24, Jeu.LARGEUR, 24);
            ecrireAuCentre(g, tournee.message(), Jeu.HAUTEUR - 8, 12, BLANC);
        }
    }
}
