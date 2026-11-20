# Realm's End Survivor

Jeu 2D de survie en vue de dessus, dans un univers dark fantasy. Le joueur affronte des vagues d'ennemis de plus en plus nombreuses et doit tenir le plus longtemps possible.

Développé en Java avec [libGDX](https://libgdx.com/) et le moteur physique Box2D, dans le cadre du module T-JAV-501 d'Epitech.

## Prérequis

- **JDK 25** : le projet est développé et testé avec OpenJDK 25.0.5. Pour vérifier la version installée :
  ```bash
  java -version
  ```
  Le bytecode produit cible Java 8 (`sourceCompatibility = 8`), mais Gradle 9 a besoin d'un JDK récent pour fonctionner.
- Aucune installation de Gradle n'est nécessaire : le wrapper `./gradlew` (ou `gradlew.bat` sous Windows) télécharge la bonne version.

## Lancer le jeu

```bash
./gradlew lwjgl3:run
```

Le premier lancement télécharge les dépendances et prend un peu de temps.

Pour produire un `.jar` exécutable :

```bash
./gradlew lwjgl3:jar
java -jar "lwjgl3/build/libs/Realms End Survivor-1.0.0.jar"
```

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

## Tests et couverture

```bash
./gradlew core:test core:jacocoTestReport && xdg-open core/build/reports/jacoco/test/html/index.html
```

Cette commande lance les tests, génère le rapport de couverture JaCoCo, puis l'ouvre dans le navigateur. Si un test échoue, le rapport ne s'ouvre pas.

Les tests JUnit 5 se trouvent dans `core/src/test/java`. Ils utilisent le backend *headless* de libGDX, donc aucune fenêtre ne s'ouvre pendant leur exécution.

> `xdg-open` n'existe que sous Linux. Sous macOS, remplacez-le par `open`. Sous Windows, ouvrez le fichier `core/build/reports/jacoco/test/html/index.html` à la main.

Le guide pour écrire de nouveaux tests est dans [Docs projets/test.md](Docs%20projets/test.md).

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
└── Docs projets/      Game design document, diagramme de classes UML, planning
```

La carte se modifie avec [Tiled](https://www.mapeditor.org/) : ouvrir `Realm.tiled-project`, puis `assets/map/map.tmx`.

## Documentation

- [Game design document](Docs%20projets/game_design_document.md)
- [Diagramme de classes UML](Docs%20projets/diagramme_de_classes_uml.md)
- [Planning et Gantt](Docs%20projets/planning_et_gantt_java.md)
- [Guide des tests](Docs%20projets/test.md)
