package getajob.monde;

import getajob.entites.Client;
import getajob.entites.Ennemi;
import getajob.entites.Joueur;
import getajob.moteur.Ressources;

/**
 * 11. LES RÈGLES DE LA NUIT. Le Niveau dit OÙ sont les choses ; la Tournee dit CE QUI COMPTE.
 *    - L'heure tourne, de 23 h à 6 h.
 *    - On prend une commande au Maître Poulet, on la livre au client : 40 euros.
 *    - Un racketteur qui attrape le héros lui prend une vie et la commande.
 *    - Après trois livraisons, on rentre chez soi payer le loyer (120 euros).
 * On gagne si on rentre avec 120 euros avant 6 h. On perd s'il n'y a plus de vies, ou s'il est 6 h.
 */
public class Tournee {
    /** Ce qu'il faut faire maintenant. */
    public enum Etape { CHERCHER_LA_COMMANDE, LIVRER, RENTRER }

    /** Comment ça se termine (ou pas encore). */
    public enum Issue { EN_COURS, VICTOIRE, PLUS_DE_VIES, TROP_TARD }

    public static final int LOYER = 120;
    public static final int PRIX_D_UNE_LIVRAISON = 40;
    private static final double DEBUT = 23 * 60;             // 23 h, en minutes
    private static final double FIN = 30 * 60;               // 6 h du matin (24 h + 6 h), en minutes
    private static final double MINUTES_PAR_SECONDE = 2;     // une seconde de jeu = 2 minutes de nuit

    private final Niveau niveau;
    private double minutes = DEBUT;
    private int livraisons;
    private String message = "";
    private double tempsDuMessage;

    public Tournee(Niveau niveau) {
        this.niveau = niveau;
        annoncer("Youngssef : « Le Maître Poulet, c'est juste là, à droite. Dis que tu viens pour moi. »");
    }

    public void mettreAJour(double dt) {
        minutes += dt * MINUTES_PAR_SECONDE;
        tempsDuMessage -= dt;
        Joueur joueur = niveau.joueur();

        // 1. un racketteur attrape le héros ?
        for (Ennemi ennemi : niveau.ennemis()) {
            if (ennemi.peutAttraper() && joueur.peutEtreTouche() && ennemi.touche(joueur)) {
                joueur.etreTouche();
                ennemi.etourdir(1.0);                        // il attend une seconde : le héros peut fuir
                annoncer("Ils t'ont attrapé ! Tu perds une vie, et le sac.");
            }
        }

        // 2. le héros prend une commande au comptoir ?
        if (etape() == Etape.CHERCHER_LA_COMMANDE && joueur.contact().intersects(Niveau.COMPTOIR)) {
            joueur.prendreCommande();
            Ressources.jouerSon("objectif");
            annoncer("Old Geto : « C'est pour " + clientActuel().nom() + ". Et tu traînes pas. »");
        }

        // 3. le héros livre le client ?
        if (etape() == Etape.LIVRER && joueur.touche(clientActuel())) {
            livrer(joueur, clientActuel());
        }
    }

    private void livrer(Joueur joueur, Client client) {
        joueur.livrer(PRIX_D_UNE_LIVRAISON);
        client.servir();
        livraisons++;
        Ressources.jouerSon("tel_argent");
        annoncer(client.nom() + " : « " + client.phrase() + " »");
        // après chaque livraison, un racketteur de plus arrive dans l'avenue
        if (livraisons == 1) {
            niveau.ajouterEnnemi(2850, 3300, 230);
        }
        if (livraisons == 2) {
            niveau.ajouterEnnemi(1500, 2100, 220);
        }
    }

    /** Ce qu'il faut faire maintenant : chercher une commande, la livrer, ou rentrer. */
    public Etape etape() {
        if (livraisons == niveau.clients().size()) {
            return Etape.RENTRER;
        }
        if (niveau.joueur().porteUneCommande()) {
            return Etape.LIVRER;
        }
        return Etape.CHERCHER_LA_COMMANDE;
    }

    /** La partie continue, ou elle est finie : gagnée ou perdue. */
    public Issue issue() {
        Joueur joueur = niveau.joueur();
        if (joueur.vies() == 0) {
            return Issue.PLUS_DE_VIES;
        }
        if (etape() == Etape.RENTRER && joueur.contact().intersects(Niveau.CHEZ_TOI)) {
            return Issue.VICTOIRE;
        }
        if (minutes >= FIN) {
            return Issue.TROP_TARD;
        }
        return Issue.EN_COURS;
    }

    /** Le client qui attend sa commande. */
    public Client clientActuel() {
        int numero = Math.min(livraisons, niveau.clients().size() - 1);
        return niveau.clients().get(numero);
    }

    /** Où aller maintenant (une position x dans l'avenue). */
    public double destination() {
        if (etape() == Etape.CHERCHER_LA_COMMANDE) {
            return Niveau.COMPTOIR.getCenterX();
        }
        if (etape() == Etape.LIVRER) {
            return clientActuel().x();
        }
        return Niveau.CHEZ_TOI.getCenterX();
    }

    /** La phrase en haut de l'écran. */
    public String objectif() {
        if (etape() == Etape.CHERCHER_LA_COMMANDE) {
            return "PRENDS UNE COMMANDE AU MAÎTRE POULET";
        }
        if (etape() == Etape.LIVRER) {
            return "LIVRE " + clientActuel().nom().toUpperCase();
        }
        return "RENTRE CHEZ TOI PAYER LE LOYER";
    }

    /** L'heure, par exemple « 23:40 ». */
    public String heure() {
        int total = (int) minutes % (24 * 60);
        return String.format("%02d:%02d", total / 60, total % 60);
    }

    /** Affiche un message en bas de l'écran pendant 4 secondes. */
    private void annoncer(String texte) {
        message = texte;
        tempsDuMessage = 4;
    }

    /** Le message en cours, ou rien s'il est fini. */
    public String message() {
        if (tempsDuMessage > 0) {
            return message;
        }
        return "";
    }

    public int livraisons() {
        return livraisons;
    }

    /** Pour les tests : avancer l'heure sans attendre. */
    void avancerLHorloge(double minutesDePlus) {
        minutes += minutesDePlus;
    }
}
