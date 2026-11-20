# Realms End Survivor

## Le jeu

**Realms End Survivor** est un jeu de survie en 2D vu de dessus. Vous incarnez un guerrier armé d'une épée et d'un bouclier, piégé dans un monde envahi par des monstres. Les ennemis arrivent par vagues de plus en plus nombreuses : tenez le plus longtemps possible !

## Règles

- Les monstres arrivent par **vagues**. La première commence 3 secondes après le lancement, puis une nouvelle vague arrive 10 secondes après que tous les ennemis ont été éliminés.
- Chaque vague compte plus d'ennemis que la précédente :
  - **TrashMob** : rapide et fragile (40 PV), il frappe faiblement.
  - **Tank** : robuste (100 PV), il frappe plus fort.
  - **Boss** : il apparaît toutes les 5 vagues et frappe très fort.
- Les ennemis contournent les murs pour vous rejoindre et vous frappent au corps à corps.
- Vous avez **100 PV**. Après avoir reçu un coup, vous êtes invincible un court instant.
- Le **bouclier** (100 points) absorbe les dégâts tant qu'il est levé. Une fois cassé, il ne peut plus être relevé.
- Vous avez **2 potions**, qui rendent chacune 50 PV.
- La partie est perdue quand vos PV tombent à 0. Le but est de survivre au plus grand nombre de vagues.

## Touches

| Action | Touche |
|---|---|
| Se déplacer | `Z` `Q` `S` `D` (AZERTY) / `W` `A` `S` `D` (QWERTY) ou les flèches |
| Courir | `Shift gauche` (maintenu) |
| Attaquer à l'épée | `Espace` |
| Lever le bouclier | `V` (maintenu) |
| Boire une potion | `E` |
| Pause | `Échap` |

## Lancer le jeu

```bash
./gradlew lwjgl3:run
```

## Technique

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This project was generated with a template including simple application launchers and a main class extending `Game` that sets the first screen.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.
