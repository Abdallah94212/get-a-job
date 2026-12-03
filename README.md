# GET A JOB

Jeu 2D en Java (Swing), réalisé dans le cadre du projet *2D Game*.
Un beat'em up de rue vu de trois quarts, mêlé à un jeu de livraison contre la montre.

> Vendredi, 23 h, Le Kremlin-Bicêtre. Trois mois de loyer en retard : **120 €**.
> À 6 h, la régie coupe le courant. Youngssef, le livreur du Maître Poulet, s'est tordu la cheville :
> ce soir, ses livraisons sont pour toi. Quarante euros la course.
> Mais des racketteurs traînent dans l'avenue, et ils visent les livreurs.

---

## Lancer le jeu

Il suffit d'un **JDK 17 ou plus récent**. Le jeu n'utilise aucune bibliothèque externe ; JUnit sert uniquement aux tests.
Depuis la racine du projet :

```bash
bash lancer.sh      # compile le jeu puis l'ouvre
bash tester.sh      # compile le jeu et les tests, puis lance les 15 tests JUnit
```

Dans VS Code, avec l'extension *Extension Pack for Java*, F5 lance le jeu.

---

## Où trouver quoi

```
get-a-job-lite/
│
├── README.md          ← vous êtes ici
├── lancer.sh          compile et lance le jeu
├── tester.sh          compile et lance les tests
│
├── src/getajob/       LE CODE DU JEU, en 4 parties
│   ├── Main.java      le départ : ouvre la fenêtre
│   ├── moteur/        partie 1 : la boucle de jeu, le clavier, les fichiers, la caméra
│   ├── ecrans/        partie 2 : le titre, les récits, la partie
│   ├── monde/         partie 3 : l'avenue et les règles de la nuit
│   └── entites/       partie 4 : les personnages (héros, racketteurs, clients)
│
├── tests/getajob/     LES TESTS
│
├── ressources/        CE QUE LE JEU CHARGE
│   ├── images/        décor et personnages
│   ├── sons/          effets sonores
│   ├── polices/       police Barlow Condensed et sa licence
│   └── obstacles.txt  les obstacles de l'avenue (bancs, poteaux, voitures)
│
├── docs/              DOCUMENTATION
│   ├── UML.md                les diagrammes
│   └── get-a-job-reveal.pdf  le diaporama de la présentation
│
├── lib/               JUnit 5, utilisé seulement par tester.sh
└── .vscode/           configuration de VS Code (F5 et tâches)
```

---

## Lire le code dans l'ordre

Le code se lit dans l'ordre où le jeu s'exécute. Chaque fichier commence par son numéro.

| N° | Fichier | Ce qu'il fait |
|---|---|---|
| 1 | `Main` | Ouvre la fenêtre et lance le jeu |
| 2 | `moteur/Jeu` | La boucle de jeu : 60 fois par seconde, mettre à jour puis dessiner l'écran courant |
| 3 | `moteur/Clavier` | Retient les touches tenues et les touches qu'on vient d'enfoncer |
| 4 | `moteur/Ressources` | Lit les images, la police, les obstacles et les sons |
| 5 | `moteur/Camera` | Garde le héros au milieu de l'écran |
| 6 | `ecrans/Ecran` | La classe mère de tous les écrans |
| 7 | `ecrans/EcranTitre` | Le menu : JOUER ou QUITTER |
| 8 | `ecrans/EcranRecit` | Un texte sur fond noir : l'introduction et les fins |
| 9 | `ecrans/EcranPartie` | La partie : réunit le niveau, les règles et la caméra |
| 10 | `monde/Niveau` | L'avenue : le décor, les obstacles, les personnages |
| 11 | `monde/Tournee` | Les règles : commandes, argent, heure, victoire, défaite |
| 12 | `entites/Personnage` | La classe mère de tous les personnages |
| 13 | `entites/Joueur` | Le héros, piloté au clavier |
| 14 | `entites/Ennemi` | Un racketteur, qui décide seul (machine à états) |
| 15 | `entites/Client` | Un client qui attend sa commande |

---

## Le jeu

**Objectif** : prendre une commande au Maître Poulet, la livrer au client, être payé. Trois fois.
Puis rentrer chez soi avec les 120 € avant 6 h.

**Ce qui complique la nuit :**
- l'heure tourne : 2 minutes de jeu par seconde réelle, la nuit dure 3 min 30 ;
- un racketteur qui attrape le héros lui prend une vie **et** le sac : il faut retourner au comptoir ;
- après chaque livraison, un racketteur de plus se poste dans l'avenue.

Face à un racketteur, deux possibilités :
- le frapper : il reste étourdi deux secondes ;
- le contourner en changeant de trottoir : il ne voit le héros que s'il est à moins de 110 pixels et à peu près à la même hauteur.

**Fins de partie :**

| Issue | Condition |
|---|---|
| Victoire | Rentré chez soi avec les 120 € |
| Défaite | Plus de vies |
| Défaite | 6 h sonne |

**Commandes :**

| Touche | Action |
|---|---|
| Flèches, ZQSD ou WASD | Marcher (le long de l'avenue, et en profondeur vers les façades ou la chaussée) |
| Espace | Coup de poing |
| Flèches haut et bas | Choisir JOUER ou QUITTER sur l'écran titre |
| Entrée | Valider (titre, récits) |
| Échap | Pause ; pendant la pause, Q pour abandonner |

---

## Architecture

Deux familles de classes, chacune avec une classe mère :

```
Personnage (abstraite)      position, marche, collisions, dessin
 ├─ Joueur                  piloté au clavier : marcher, frapper
 ├─ Ennemi                  décide seul : PATROUILLE, POURSUITE, ETOURDI
 └─ Client                  attend sa commande et regarde le héros

Ecran (abstraite)           un écran du jeu : mettreAJour + dessiner
 ├─ EcranTitre              le menu
 ├─ EcranRecit              l'introduction et les fins
 └─ EcranPartie             la partie
```

Chaque classe a un seul rôle :
- **`Niveau`** sait où sont les choses ;
- **`Tournee`** applique les règles ;
- **`EcranPartie`** relie les deux et dessine la partie.

Les diagrammes UML sont dans **[docs/UML.md](docs/UML.md)**.

---

## La programmation orientée objet dans le code

| Notion | Où | En une phrase |
|---|---|---|
| **Classe et objet** | `new Client(...)` dans `Niveau` | Une classe est un modèle ; `new` en fabrique un exemplaire. Trois clients = trois objets de la même classe. |
| **Encapsulation** | les champs `private` de `Joueur` | Les vies et l'argent ne se changent que par des méthodes (`etreTouche`, `livrer`). |
| **Héritage** | `Joueur extends Personnage` | Ce qui est commun (marcher, se dessiner) est écrit une fois, dans la classe mère. |
| **Classe abstraite** | `Personnage`, `Ecran` | On ne crée jamais un « Personnage » tout court, seulement un Joueur, un Ennemi ou un Client. |
| **Polymorphisme** | `Niveau.mettreAJour` | Le niveau appelle `mettreAJour` sur chaque personnage, et chacun réagit à sa façon. |

## Les design patterns

| Pattern | Où | En une phrase |
|---|---|---|
| **Game Loop** | `Jeu.tour()` | 60 fois par seconde : mettre à jour, puis dessiner. |
| **State** | `Ecran`, `Jeu.changerEcran` | Le jeu affiche l'écran courant ; changer d'écran, c'est changer d'état. |
| **Machine à états** | `Ennemi.Etat` | Un racketteur est toujours dans un seul état, qui décide de ce qu'il fait. |
| **Cache** | `Ressources.image` | Une image n'est lue qu'une fois, puis gardée en mémoire. |

---

## Les fondamentaux du jeu 2D

| Fondamental | Où | Principe |
|---|---|---|
| **Boucle et temps** | `Jeu.tour()` | `dt` = temps écoulé depuis le tour d'avant. Déplacement = vitesse × `dt` : même vitesse sur tous les ordinateurs. |
| **Rendu** | `Jeu.paintComponent`, `EcranPartie.dessiner` | Image de 480×270 agrandie 3 fois. On dessine le décor, puis les personnages du fond vers l'avant, puis le bandeau. |
| **Caméra** | `Camera` | Position à l'écran = position dans l'avenue − `camera.x()`. |
| **Clavier** | `Clavier` | `tenue()` pour marcher, `vientDAppuyer()` pour frapper une seule fois. |
| **Collisions** | `Niveau.bloque`, `Personnage.deplacer`, `Personnage.touche` | Des rectangles autour des pieds. On teste x puis y : contre un obstacle, on glisse le long. |
| **Animation** | `Personnage.image` | Deux images de marche qui alternent tous les 10 pixels parcourus. |
| **Victoire et défaite** | `Tournee.issue()` | `EN_COURS`, `VICTOIRE`, `PLUS_DE_VIES` ou `TROP_TARD`. |

---

## Tests

| Classe de test | Tests | Ce qui est vérifié |
|---|---|---|
| `DeplacementTest` | 5 | Vitesse, immobilité, obstacle, glissement le long d'un obstacle, bords de la rue |
| `CombatTest` | 4 | Ronde, poursuite, coup de poing qui étourdit, héros attrapé |
| `TourneeTest` | 6 | Début de la nuit, paiement d'une livraison, client non payé sans commande, victoire, défaite à 6 h, défaite sans vies |

Les tests utilisent les vraies classes du jeu, sans ouvrir de fenêtre : ils simulent le clavier et font avancer le temps.

---

## Présentation

Le diaporama du reveal, réalisé sur Canva, est dans [docs/get-a-job-reveal.pdf](docs/get-a-job-reveal.pdf).
Les diapositives 1 à 12 présentent le jeu développé : son univers, son ton et ses mécaniques. La diapositive 13 introduit cette version, jouée pendant la démonstration. Les diapositives 14 et 15 présentent sa conception et ses tests.
