package getajob.monde;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import getajob.entites.Client;
import getajob.entites.Ennemi;
import getajob.entites.Joueur;
import getajob.entites.Personnage;
import getajob.moteur.Clavier;
import getajob.moteur.Ressources;

/**
 * 10. LE NIVEAU. C'est l'avenue : le décor, les obstacles, et tous les personnages qui y vivent.
 * Il répond à une question : « est-ce que je peux marcher ici ? » (la méthode bloque).
 */
public class Niveau {
    public static final int LARGEUR = 4260;          // l'avenue fait 4 260 pixels de long

    // les limites de la rue
    private static final int BORD_GAUCHE = 18;       // le début de l'avenue
    private static final int BORD_DROIT = 4244;      // la fin de l'avenue
    private static final int FACADES = 191;          // on ne monte pas plus haut : il y a les murs
    private static final int CHAUSSEE = 263;         // on ne descend pas plus bas : il y a la route

    /** Devant le Maître Poulet : on y prend les commandes. */
    public static final Rectangle COMPTOIR = new Rectangle(556, 186, 40, 20);
    /** Devant chez le héros : on y rentre à la fin. */
    public static final Rectangle CHEZ_TOI = new Rectangle(1178, 186, 40, 20);

    private final BufferedImage decor = Ressources.image("avenue");
    private final List<Rectangle> obstacles = Ressources.obstacles();
    private final Joueur joueur;
    private final List<Client> clients = new ArrayList<>();
    private final List<Ennemi> ennemis = new ArrayList<>();

    public Niveau(Clavier clavier) {
        joueur = new Joueur(315, 216, clavier);
        // les trois clients, du plus proche au plus loin
        clients.add(new Client("Tata Lili", "p_cliente", 1640, 198, "Enfin ! Il est encore chaud, au moins ?"));
        clients.add(new Client("Monsieur Diallo", "p_vieux", 2700, 198, "Tu remercieras Youngssef. Et fais attention en redescendant."));
        clients.add(new Client("le garagiste", "p_client", 3900, 198, "Quarante, c'est ça ? Tiens. Et file, ils tournent dans le coin."));
        // deux racketteurs au départ (d'autres arrivent pendant la nuit)
        ajouterEnnemi(900, 1350, 226);
        ajouterEnnemi(2050, 2550, 236);
    }

    public void ajouterEnnemi(double debutRonde, double finRonde, double y) {
        ennemis.add(new Ennemi(debutRonde, finRonde, y));
    }

    /** Vrai si un personnage ne peut pas poser ses pieds en (x, y). */
    public boolean bloque(double x, double y) {
        if (x < BORD_GAUCHE || x > BORD_DROIT) {
            return true;                                     // au bout de l'avenue
        }
        if (y < FACADES || y > CHAUSSEE) {
            return true;                                     // contre un mur ou au bord de la route
        }
        Rectangle pieds = new Rectangle((int) x - 6, (int) y - 3, 12, 4);
        for (Rectangle obstacle : obstacles) {
            if (obstacle.intersects(pieds)) {
                return true;                                 // un banc, un poteau, une voiture garée...
            }
        }
        return false;
    }

    /** Chaque personnage fait ce qu'il a à faire. Le niveau ne sait pas qui est qui : c'est le polymorphisme. */
    public void mettreAJour(double dt) {
        for (Personnage personnage : personnages()) {
            personnage.mettreAJour(dt, this);
        }
    }

    /**
     * Tous les personnages présents (sauf les clients déjà servis, rentrés chez eux).
     * Ils sont rangés du plus haut au plus bas : on dessine d'abord ceux du fond, puis ceux de devant.
     */
    public List<Personnage> personnages() {
        List<Personnage> tous = new ArrayList<>();
        tous.add(joueur);
        tous.addAll(ennemis);
        for (Client client : clients) {
            if (!client.servi()) {
                tous.add(client);
            }
        }
        tous.sort(Comparator.comparingDouble(Personnage::y));
        return tous;
    }

    public Joueur joueur() {
        return joueur;
    }

    public List<Ennemi> ennemis() {
        return ennemis;
    }

    public List<Client> clients() {
        return clients;
    }

    public BufferedImage decor() {
        return decor;
    }
}
