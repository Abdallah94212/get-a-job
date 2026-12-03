package getajob.moteur;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

/**
 * 4. LES FICHIERS DU JEU. Tout ce qu'on lit dans le dossier ressources/ : images, police, obstacles, sons.
 * Une image n'est lue qu'une seule fois, puis gardée en mémoire (un cache) : c'est plus rapide.
 */
public final class Ressources {
    private static final Map<String, BufferedImage> IMAGES = new HashMap<>();
    private static Font police;

    private Ressources() {
    }

    /** L'image ressources/images/nom.png. */
    public static BufferedImage image(String nom) {
        if (!IMAGES.containsKey(nom)) {
            try {
                IMAGES.put(nom, ImageIO.read(new File("ressources/images/" + nom + ".png")));
            } catch (IOException e) {
                throw new RuntimeException("Image introuvable : " + nom, e);
            }
        }
        return IMAGES.get(nom);
    }

    /** La police du jeu, à la taille voulue. */
    public static Font police(float taille) {
        if (police == null) {
            try {
                police = Font.createFont(Font.TRUETYPE_FONT, new File("ressources/polices/BarlowCondensed-SemiBold.ttf"));
            } catch (Exception e) {
                police = new Font(Font.SANS_SERIF, Font.BOLD, 12);     // si le fichier manque : une police de l'ordinateur
            }
        }
        return police.deriveFont(taille);
    }

    /** Les obstacles du décor. Chaque ligne du fichier : « x1 y1 x2 y2 ». Les lignes qui commencent par # sont ignorées. */
    public static List<Rectangle> obstacles() {
        List<Rectangle> obstacles = new ArrayList<>();
        try {
            for (String ligne : Files.readAllLines(Path.of("ressources/obstacles.txt"))) {
                if (ligne.isBlank() || ligne.startsWith("#")) {
                    continue;
                }
                String[] n = ligne.trim().split("\\s+");
                int x1 = Integer.parseInt(n[0]);
                int y1 = Integer.parseInt(n[1]);
                int x2 = Integer.parseInt(n[2]);
                int y2 = Integer.parseInt(n[3]);
                obstacles.add(new Rectangle(x1, y1, x2 - x1, y2 - y1));
            }
        } catch (IOException e) {
            throw new RuntimeException("obstacles.txt introuvable", e);
        }
        return obstacles;
    }

    /** Joue le son ressources/sons/nom.wav. Si le son ne marche pas (ou pendant les tests), le jeu continue sans. */
    public static void jouerSon(String nom) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(new File("ressources/sons/" + nom + ".wav")));
            clip.addLineListener(evenement -> {
                if (evenement.getType() == LineEvent.Type.STOP) {
                    clip.close();                                // le son est fini : on le range
                }
            });
            clip.start();
        } catch (Exception e) {
            // pas de son : tant pis, on continue
        }
    }
}
