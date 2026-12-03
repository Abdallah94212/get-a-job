package getajob.entites;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

import getajob.monde.Niveau;
import getajob.moteur.Camera;
import getajob.moteur.Clavier;
import getajob.moteur.Ressources;

/**
 * 13. LE HÉROS. C'est un Personnage piloté au clavier.
 * Il marche, il frappe (Espace), il porte une commande et gagne de l'argent. Il a 3 vies.
 */
public class Joueur extends Personnage {
    public static final double VITESSE = 95;           // pixels par seconde
    public static final int VIES_AU_DEPART = 3;

    private final Clavier clavier;
    private int vies = VIES_AU_DEPART;
    private int argent;
    private boolean commande;            // vrai s'il porte un sac à livrer
    private double coup;                 // plus que 0 : il est en train de frapper
    private double intouchable;          // plus que 0 : il vient d'être attrapé, on ne peut pas le reprendre

    public Joueur(double x, double y, Clavier clavier) {
        super(x, y, "heros");
        this.clavier = clavier;
    }

    @Override
    public void mettreAJour(double dt, Niveau niveau) {
        coup -= dt;
        intouchable -= dt;
        if (coup > 0) {
            return;                                    // pendant un coup de poing, il ne marche pas
        }
        double dx = clavier.directionX() * VITESSE * dt;
        double dy = clavier.directionY() * VITESSE * 0.6 * dt;     // en profondeur, il va un peu moins vite
        deplacer(dx, dy, niveau);
        if (clavier.vientDAppuyer(KeyEvent.VK_SPACE)) {
            frapper(niveau);
        }
    }

    /** Un coup de poing devant lui : chaque racketteur touché est étourdi 2 secondes. */
    private void frapper(Niveau niveau) {
        coup = 0.3;
        Ressources.jouerSon("coup_sourd");
        Rectangle zoneDuCoup;
        if (versDroite) {
            zoneDuCoup = new Rectangle((int) x, (int) y - 8, 28, 12);
        } else {
            zoneDuCoup = new Rectangle((int) x - 28, (int) y - 8, 28, 12);
        }
        for (Ennemi ennemi : niveau.ennemis()) {
            if (zoneDuCoup.intersects(ennemi.contact())) {
                ennemi.etourdir(2.0);
            }
        }
    }

    /** Un racketteur l'a attrapé : une vie de moins, et le sac est perdu. */
    public void etreTouche() {
        vies--;
        commande = false;
        intouchable = 1.5;
        Ressources.jouerSon("ui_refus");
    }

    public boolean peutEtreTouche() {
        return intouchable <= 0;
    }

    public void prendreCommande() {
        commande = true;
    }

    /** Il donne la commande au client, qui le paie. */
    public void livrer(int prix) {
        commande = false;
        argent += prix;
    }

    public boolean porteUneCommande() {
        return commande;
    }

    public int vies() {
        return vies;
    }

    public int argent() {
        return argent;
    }

    /** Le héros change d'image quand il frappe ou quand il vient d'être attrapé. */
    @Override
    protected BufferedImage image() {
        if (coup > 0) {
            return Ressources.image("heros_poing");
        }
        if (intouchable > 0) {
            return Ressources.image("heros_touche");
        }
        return super.image();
    }

    /** Il se dessine comme tout le monde, plus le sac du Maître Poulet s'il en porte un. */
    @Override
    public void dessiner(Graphics2D g, Camera camera) {
        super.dessiner(g, camera);
        if (commande) {
            g.drawImage(Ressources.image("sac_poulet"), (int) x + 6 - camera.x(), (int) y - 26, null);
        }
    }
}
