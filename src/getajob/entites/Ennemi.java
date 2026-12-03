package getajob.entites;

import java.awt.Color;
import java.awt.Graphics2D;

import getajob.monde.Niveau;
import getajob.moteur.Camera;
import getajob.moteur.Ressources;

/**
 * 14. UN RACKETTEUR. C'est un Personnage qui décide tout seul, avec une petite machine à états.
 * À chaque instant, il est dans UN des trois états :
 *    - PATROUILLE : il fait des allers-retours. S'il voit le héros, il passe en POURSUITE.
 *    - POURSUITE  : il court vers le héros. S'il ne le voit plus, il repasse en PATROUILLE.
 *    - ETOURDI    : il ne bouge plus. Au bout d'un moment, il repasse en PATROUILLE.
 */
public class Ennemi extends Personnage {
    public enum Etat { PATROUILLE, POURSUITE, ETOURDI }

    private static final double VITESSE_PATROUILLE = 40;
    private static final double VITESSE_POURSUITE = 68;      // moins vite que le héros (95) : on peut le semer

    private final double debutRonde;
    private final double finRonde;
    private Etat etat = Etat.PATROUILLE;
    private double tempsEtourdi;
    private boolean versLaFin = true;

    /** Un racketteur qui fait sa ronde entre debutRonde et finRonde. */
    public Ennemi(double debutRonde, double finRonde, double y) {
        super(debutRonde, y, "p_gars_geto");
        this.debutRonde = debutRonde;
        this.finRonde = finRonde;
    }

    @Override
    public void mettreAJour(double dt, Niveau niveau) {
        Joueur joueur = niveau.joueur();
        if (etat == Etat.PATROUILLE) {
            faireSaRonde(dt, niveau);
            if (voit(joueur)) {
                etat = Etat.POURSUITE;
            }
        } else if (etat == Etat.POURSUITE) {
            courirVers(joueur, dt, niveau);
            if (!voit(joueur)) {
                etat = Etat.PATROUILLE;
            }
        } else if (etat == Etat.ETOURDI) {
            tempsEtourdi -= dt;
            if (tempsEtourdi <= 0) {
                etat = Etat.PATROUILLE;
            }
        }
    }

    /** Il voit le héros s'il est assez près, et à peu près sur le même trottoir. */
    private boolean voit(Joueur joueur) {
        boolean presEnX = Math.abs(joueur.x() - x) < 110;
        boolean presEnY = Math.abs(joueur.y() - y) < 40;
        return presEnX && presEnY;
    }

    /** Il marche vers un bout de sa ronde ; arrivé au bout, il fait demi-tour. */
    private void faireSaRonde(double dt, Niveau niveau) {
        double but = versLaFin ? finRonde : debutRonde;
        if (Math.abs(but - x) < 4) {
            versLaFin = !versLaFin;
        }
        double direction = Math.signum(but - x);        // +1 vers la droite, -1 vers la gauche
        deplacer(direction * VITESSE_PATROUILLE * dt, 0, niveau);
    }

    /** Il va droit vers le héros. */
    private void courirVers(Joueur joueur, double dt, Niveau niveau) {
        double dx = Math.signum(joueur.x() - x) * VITESSE_POURSUITE * dt;
        double dy = 0;
        if (Math.abs(joueur.y() - y) > 2) {
            dy = Math.signum(joueur.y() - y) * VITESSE_POURSUITE * 0.6 * dt;
        }
        deplacer(dx, dy, niveau);
    }

    /** Il est étourdi quelques secondes : il ne bouge plus et ne peut attraper personne. */
    public void etourdir(double secondes) {
        etat = Etat.ETOURDI;
        tempsEtourdi = secondes;
    }

    public boolean peutAttraper() {
        return etat != Etat.ETOURDI;
    }

    public Etat etat() {
        return etat;
    }

    /** Il se dessine comme tout le monde ; étourdi, on écrit « ZZZ » au-dessus de sa tête. */
    @Override
    public void dessiner(Graphics2D g, Camera camera) {
        super.dessiner(g, camera);
        if (etat == Etat.ETOURDI) {
            g.setFont(Ressources.police(10));
            g.setColor(new Color(255, 220, 90));
            g.drawString("ZZZ", (int) x - 7 - camera.x(), (int) y - 50);
        }
    }
}
