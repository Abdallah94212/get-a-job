package getajob.entites;

import getajob.monde.Niveau;

/**
 * 15. UN CLIENT. C'est un Personnage qui ne marche pas : il attend sa commande devant chez lui,
 * et regarde le héros. Une fois servi, il rentre chez lui (il disparaît de l'avenue).
 */
public class Client extends Personnage {
    private final String nom;
    private final String phrase;
    private boolean servi;

    public Client(String nom, String sprite, double x, double y, String phrase) {
        super(x, y, sprite);
        this.nom = nom;
        this.phrase = phrase;
    }

    /** Il se tourne vers le héros. */
    @Override
    public void mettreAJour(double dt, Niveau niveau) {
        versDroite = niveau.joueur().x() > x;
    }

    public void servir() {
        servi = true;
    }

    public boolean servi() {
        return servi;
    }

    public String nom() {
        return nom;
    }

    public String phrase() {
        return phrase;
    }
}
