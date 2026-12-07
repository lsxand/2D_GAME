# Realm's End Survivor

Jeu 2D de survie en vue de dessus, dans un univers dark fantasy. Le joueur affronte des vagues d'ennemis de plus en plus nombreuses et doit tenir le plus longtemps possible.

Développé en Java avec [libGDX](https://libgdx.com/) et le moteur physique Box2D, dans le cadre du module T-JAV-501 d'Epitech.

## Installation et lancement (Ubuntu / Debian)

Ces étapes partent d'une machine sur laquelle rien n'est installé : ni Java, ni Gradle, ni Git. Le projet est développé sous Ubuntu 26.04 avec OpenJDK 25.0.5.

### 1. Installer Git et le JDK 25

```bash
sudo apt update
sudo apt install -y git openjdk-25-jdk
```

Installez bien le paquet `-jdk` et non `-jre` : la compilation a besoin du compilateur `javac`.

### 2. Vérifier l'installation de Java

```bash
java -version
javac -version
```

Les deux commandes doivent afficher une version **25**. Si une autre version apparaît (plusieurs JDK installés), choisissez la 25 comme version par défaut, puis vérifiez à nouveau :

```bash
sudo update-alternatives --config java
sudo update-alternatives --config javac
```

### 3. Récupérer le projet

```bash
git clone https://github.com/EpitechMscProPromo2029/T-JAV-501-REN-5-1-2d_game-1.git
cd T-JAV-501-REN-5-1-2d_game-1
```

Le dépôt est privé : il faut un compte GitHub ayant accès au dépôt. Git demande alors l'identifiant GitHub et, en guise de mot de passe, un [jeton d'accès personnel](https://github.com/settings/tokens).

### 4. Lancer le jeu

```bash
./gradlew lwjgl3:run
```

Gradle n'a pas besoin d'être installé : le script `./gradlew` télécharge lui-même la bonne version de Gradle, puis toutes les dépendances du jeu (libGDX, LWJGL, Box2D). Le premier lancement nécessite donc une connexion internet et prend plusieurs minutes (environ 750 Mo téléchargés). Les lancements suivants sont rapides et fonctionnent hors ligne.

### Produire un `.jar` exécutable (optionnel)

```bash
./gradlew lwjgl3:jar
java -jar "lwjgl3/build/libs/Realms End Survivor-1.0.0.jar"
```

Ce `.jar` contient tout le jeu. Pour y jouer sur une autre machine, il suffit d'y installer un runtime Java (`sudo apt install -y openjdk-25-jre`) puis de lancer la commande `java -jar` ci-dessus : ni Git, ni Gradle, ni internet ne sont nécessaires.

> Note technique : le bytecode produit cible Java 8 (`sourceCompatibility = 8`), mais Gradle 9 a besoin d'un JDK récent pour fonctionner.

## Commandes

| Action | Touche |
|---|---|
| Se déplacer | `W` `A` `S` `D` (= `Z` `Q` `S` `D` en AZERTY) ou flèches |
| Courir | `Shift gauche` (maintenu) |
| Attaquer | `Espace` |
| Lever le bouclier | `V` (maintenu) |
| Boire une potion | `E` |
| Pause | `Échap` |

## Gameplay

- **Vagues** : la première vague arrive 10 secondes après le lancement. Ensuite, quand tous les ennemis sont morts, une nouvelle vague arrive après 10 secondes de répit. Le nombre d'ennemis est tiré au hasard et augmente en moyenne à chaque vague.
- **Ennemis** :
  - *Trash mobs* : faibles et nombreux.
  - *Tanks* : résistants et qui frappent fort.
  - *Boss* : un boss apparaît toutes les 5 vagues.
- **Défense** : le bouclier absorbe les dégâts jusqu'à ce que ses PV tombent à zéro. Le joueur dispose de 2 potions de soin (+50 PV chacune).
- **IA** : les ennemis suivent le joueur grâce à un *flow field*, une carte des distances recalculée quand le joueur change de case. Ils contournent ainsi les obstacles de la carte.
- **Fin de partie** : à la mort du joueur, l'animation de mort se joue, puis l'écran **Game Over** s'affiche. Depuis cet écran, le joueur peut retourner au menu pour relancer une partie.

Le game design complet (objectifs, mécaniques prévues, bestiaire) est décrit dans [Docs projets/game_design_document.md](Docs%20projets/game_design_document.md).

## Structure du projet

```
├── assets/            Ressources du jeu : sprites, carte Tiled (map/map.tmx), images du HUD
├── core/              Logique du jeu, commune à toutes les plateformes
│   └── src/main/java/com/RealmEndSurvivor/
│       ├── MainGame.java      Point d'entrée : lance et relance les parties
│       ├── screens/           Écrans : menu, jeu, pause, game over, HUD
│       ├── world/             Monde Box2D, chargement de la carte et de ses collisions
│       ├── entities/          Joueur, ennemis, vagues, fabrique d'ennemis
│       ├── weapons/           Armes (poings, épée, massue)
│       └── ai/                Flow field pour le déplacement des ennemis
├── lwjgl3/            Lanceur desktop (fenêtre 1920×1080)
└── Docs projets/      Game design document, diagrammes UML, planning
```

La carte se modifie avec [Tiled](https://www.mapeditor.org/) : ouvrir directement `assets/map/map.tmx`.

## Documentation

- [Game design document](Docs%20projets/game_design_document.md)
- [Diagramme de classes UML](Docs%20projets/UML.md)
- [Planning et Gantt](Docs%20projets/GANTT.md)
- [Diagramme d'état des Trash mobs](Docs%20projets/diagramme_d_etat_TrashMob.png)
- [Guide des tests](Docs%20projets/test.md)
