package getajob;

import javax.swing.JFrame;

import getajob.moteur.Jeu;

/**
 * 1. LE DÉPART. On ouvre une fenêtre, on met le jeu dedans, et on lance la boucle de jeu.
 *
 * Pour lire le code dans l'ordre : Main, puis moteur, ecrans, monde et enfin entites.
 */
public class Main {
    public static void main(String[] args) {
        Jeu jeu = new Jeu();
        JFrame fenetre = new JFrame("GET A JOB");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setResizable(false);
        fenetre.add(jeu);
        fenetre.pack();
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
        jeu.demarrer();
    }
}
