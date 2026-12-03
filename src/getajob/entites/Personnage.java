package getajob.entites;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import getajob.monde.Niveau;
import getajob.moteur.Camera;
import getajob.moteur.Ressources;

/**
 * 12. UN PERSONNAGE. La classe mère du héros (Joueur), des racketteurs (Ennemi) et des clients (Client).
 *
 * Ce qui est PAREIL pour tous est écrit ici une seule fois : la position, la marche, le dessin, le contact.
 * Ce qui est DIFFÉRENT est écrit dans chaque sous-classe : la méthode mettreAJour, c'est-à-dire
 * « qu'est-ce que je fais maintenant ? ». C'est l'héritage et le polymorphisme.
 *
 * (x, y) est la position des PIEDS : x le long de l'avenue, y du mur (en haut) vers la route (en bas).
 */
public abstract class Personnage {
    protected double x;
    protected double y;
    protected boolean versDroite = true;
    private final BufferedImage pas1;          // deux images de marche, qui alternent
    private final BufferedImage pas2;
    private double distanceMarchee;

    protected Personnage(double x, double y, String sprite) {
        this.x = x;
        this.y = y;
        pas1 = Ressources.image(sprite);
        pas2 = Ressources.image(sprite + "_2");
    }

    /** Ce que fait le personnage pendant dt secondes. Chaque sous-classe le fait à sa façon. */
    public abstract void mettreAJour(double dt, Niveau niveau);

    /** Avance de dx et dy, sauf si c'est bloqué. On essaie x puis y : contre un obstacle, on glisse le long. */
    protected void deplacer(double dx, double dy, Niveau niveau) {
        if (!niveau.bloque(x + dx, y)) {
            x += dx;
        }
        if (!niveau.bloque(x, y + dy)) {
            y += dy;
        }
        if (dx > 0) {
            versDroite = true;
        }
        if (dx < 0) {
            versDroite = false;
        }
        distanceMarchee += Math.abs(dx) + Math.abs(dy);
    }

    /** L'image à montrer : on change d'image de marche tous les 10 pixels parcourus. */
    protected BufferedImage image() {
        if ((int) (distanceMarchee / 10) % 2 == 0) {
            return pas1;
        }
        return pas2;
    }

    /** Dessine le personnage debout sur ses pieds. S'il va vers la gauche, l'image est retournée. */
    public void dessiner(Graphics2D g, Camera camera) {
        BufferedImage img = image();
        int gauche = (int) x - img.getWidth() / 2 - camera.x();
        int haut = (int) y - img.getHeight();
        if (versDroite) {
            g.drawImage(img, gauche, haut, null);
        } else {
            g.drawImage(img, gauche + img.getWidth(), haut, -img.getWidth(), img.getHeight(), null);
        }
    }

    /** Le petit rectangle autour des pieds : deux personnages se touchent quand leurs rectangles se croisent. */
    public Rectangle contact() {
        return new Rectangle((int) x - 9, (int) y - 6, 18, 8);
    }

    public boolean touche(Personnage autre) {
        return contact().intersects(autre.contact());
    }

    /** Pose le personnage à un autre endroit (utile pour les tests). */
    public void placer(double nouveauX, double nouveauY) {
        x = nouveauX;
        y = nouveauY;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }
}
