package getajob.moteur;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import getajob.entites.Joueur;
import getajob.monde.Niveau;

/** La difficulté choisie dans les réglages décide du nombre de vies du héros. */
class ReglagesTest {

    @AfterEach
    void remettreLaDifficulteNormale() {
        Reglages.choisirDifficulte(Reglages.Difficulte.NORMAL);    // les réglages sont communs : on ne gêne pas les autres tests
    }

    private Joueur nouveauHeros() {
        return new Niveau(new Clavier()).joueur();
    }

    @Test
    void laDifficulteDecideDesVies() {
        Reglages.choisirDifficulte(Reglages.Difficulte.FACILE);
        assertEquals(5, nouveauHeros().vies());
        Reglages.choisirDifficulte(Reglages.Difficulte.NORMAL);
        assertEquals(3, nouveauHeros().vies());
        Reglages.choisirDifficulte(Reglages.Difficulte.DIFFICILE);
        assertEquals(2, nouveauHeros().vies());
    }

    @Test
    void laDifficulteTourneEnBoucle() {
        assertEquals(Reglages.Difficulte.DIFFICILE, Reglages.Difficulte.NORMAL.suivante());
        assertEquals(Reglages.Difficulte.FACILE, Reglages.Difficulte.DIFFICILE.suivante());
    }
}
