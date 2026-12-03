# GET A JOB — les diagrammes UML

Les diagrammes sont écrits en [Mermaid](https://mermaid.js.org/) : GitHub les affiche directement.
Ils décrivent le code de `src/getajob/`.

1. [Les personnages](#1-les-personnages)
2. [Le jeu et les écrans](#2-le-jeu-et-les-écrans)
3. [Les états](#3-les-états)
4. [Un tour de boucle](#4-un-tour-de-boucle)

---

## 1. Les personnages

`Personnage` contient ce qui est commun à tous. Chaque sous-classe redéfinit `mettreAJour` : sa façon de décider quoi faire.

```mermaid
classDiagram
    direction TB

    class Personnage {
        <<abstract>>
        #double x
        #double y
        #boolean versDroite
        +mettreAJour(double dt, Niveau niveau)*
        #deplacer(double dx, double dy, Niveau niveau)
        #image() BufferedImage
        +dessiner(Graphics2D g, Camera camera)
        +contact() Rectangle
        +touche(Personnage autre) boolean
    }

    class Joueur {
        -int vies
        -int argent
        -boolean commande
        +mettreAJour(double dt, Niveau niveau)
        -frapper(Niveau niveau)
        +etreTouche()
        +livrer(int prix)
    }

    class Ennemi {
        -Etat etat
        -double debutRonde
        -double finRonde
        +mettreAJour(double dt, Niveau niveau)
        +etourdir(double secondes)
        +peutAttraper() boolean
    }

    class Client {
        -String nom
        -String phrase
        -boolean servi
        +mettreAJour(double dt, Niveau niveau)
        +servir()
    }

    class Etat {
        <<enumeration>>
        PATROUILLE
        POURSUITE
        ETOURDI
    }

    Personnage <|-- Joueur
    Personnage <|-- Ennemi
    Personnage <|-- Client
    Ennemi --> Etat
```

---

## 2. Le jeu et les écrans

`Jeu` fait tourner la boucle et montre un seul `Ecran` à la fois. `EcranPartie` réunit le monde (`Niveau`), les règles (`Tournee`) et la `Camera`.

```mermaid
classDiagram
    direction TB

    class Jeu {
        -Ecran ecran
        +demarrer()
        -tour()
        +changerEcran(Ecran nouveau)
    }

    class Ecran {
        <<abstract>>
        +mettreAJour(double dt, Clavier clavier)*
        +dessiner(Graphics2D g)*
    }

    class EcranTitre
    class EcranRecit {
        -Ecran suivant
    }
    class EcranPartie {
        -boolean enPause
    }

    class Niveau {
        +bloque(double x, double y) boolean
        +mettreAJour(double dt)
        +personnages() List~Personnage~
    }

    class Tournee {
        +mettreAJour(double dt)
        +etape() Etape
        +issue() Issue
    }

    Main ..> Jeu : crée
    Jeu *-- Clavier
    Jeu o-- Ecran : écran courant
    Ecran <|-- EcranTitre
    Ecran <|-- EcranRecit
    Ecran <|-- EcranPartie
    EcranPartie *-- Niveau
    EcranPartie *-- Tournee
    EcranPartie *-- Camera
    Tournee --> Niveau : applique les règles
    Niveau *-- Joueur
    Niveau *-- "*" Ennemi
    Niveau *-- "3" Client
```

---

## 3. Les états

### Les écrans

```mermaid
stateDiagram-v2
    [*] --> Titre
    Titre --> Intro : JOUER
    Titre --> [*] : QUITTER
    Intro --> Partie : Entrée
    Partie --> Pause : Échap
    Pause --> Partie : Échap
    Pause --> Titre : Q (abandonner)
    Partie --> Fin : victoire ou défaite
    Fin --> Titre : Entrée

    Titre : EcranTitre
    Intro : EcranRecit (introduction)
    Partie : EcranPartie
    Fin : EcranRecit (une des 3 fins)
```

### Un racketteur (`Ennemi.Etat`)

```mermaid
stateDiagram-v2
    [*] --> PATROUILLE
    PATROUILLE --> POURSUITE : voit le héros
    POURSUITE --> PATROUILLE : ne le voit plus
    PATROUILLE --> ETOURDI : coup de poing, ou il a attrapé le héros
    POURSUITE --> ETOURDI : coup de poing, ou il a attrapé le héros
    ETOURDI --> PATROUILLE : après 2 s (coup) ou 1 s (attrapé)
```

### La nuit (`Tournee.Etape`)

```mermaid
stateDiagram-v2
    [*] --> CHERCHER_LA_COMMANDE
    CHERCHER_LA_COMMANDE --> LIVRER : touche le comptoir
    LIVRER --> CHERCHER_LA_COMMANDE : client livré (+40 €)
    LIVRER --> CHERCHER_LA_COMMANDE : attrapé (sac perdu, -1 vie)
    LIVRER --> RENTRER : 3e client livré
    RENTRER --> [*] : arrivé chez soi (VICTOIRE)
```

À tout moment, la partie est perdue s'il n'y a plus de vies (`PLUS_DE_VIES`) ou s'il est 6 h (`TROP_TARD`).

---

## 4. Un tour de boucle

Environ 60 fois par seconde, pendant une partie.

```mermaid
sequenceDiagram
    participant J as Jeu
    participant E as EcranPartie
    participant N as Niveau
    participant P as chaque Personnage
    participant T as Tournee

    J->>E: mettreAJour(dt, clavier)
    E->>N: mettreAJour(dt)
    loop pour chaque personnage (polymorphisme)
        N->>P: mettreAJour(dt, niveau)
    end
    E->>T: mettreAJour(dt)
    Note over T: racketteurs, comptoir, livraison, heure
    E->>T: issue()
    alt la nuit est finie
        E->>J: changerEcran(fin)
    end
    J->>E: dessiner(g)
    loop du fond vers l'avant
        E->>P: dessiner(g, camera)
    end
```

Les design patterns et les notions de POO sont résumés dans le [README](../README.md).
