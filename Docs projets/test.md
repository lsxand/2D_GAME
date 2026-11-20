# Tests unitaires — Realm's End Survivor

Ce guide explique comment écrire et lancer les tests JUnit du projet.

---

## 1. Ce qui est déjà en place

Les dépendances de test sont déclarées dans `core/build.gradle` :

```gradle
dependencies {
    // ...
    testImplementation platform('org.junit:junit-bom:5.11.3')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'

    testImplementation "com.badlogicgames.gdx:gdx-backend-headless:$gdxVersion"
    testImplementation "com.badlogicgames.gdx:gdx-platform:$gdxVersion:natives-desktop"
    testImplementation "com.badlogicgames.gdx:gdx-box2d-platform:$gdxVersion:natives-desktop"
    testImplementation 'org.mockito:mockito-core:5.14.2'
}

sourceSets {
    test {
        resources {
            srcDirs += rootProject.file('assets')   // les tests trouvent les images
        }
    }
}

test {
    useJUnitPlatform()
}
```

| Dépendance | Rôle |
|---|---|
| JUnit 5 | écrire et exécuter les tests |
| `gdx-backend-headless` | faire tourner libGDX **sans fenêtre** |
| `natives-desktop` | bibliothèques C++ de libGDX et Box2D |
| Mockito | simuler OpenGL (aucune carte graphique pendant les tests) |

Tout est en `testImplementation` : rien de tout ça n'est inclus dans le jeu livré.

---

## 2. Où mettre les tests

Les tests vont dans `core/src/test/java`, **dans le même package que la classe testée** :

```
core/src/
├── main/java/com/RealmEndSurvivor/entities/characters/Player.java
└── test/java/com/RealmEndSurvivor/entities/characters/PlayerTest.java
```

Convention de nommage : `NomDeLaClasse` → `NomDeLaClasseTest`.

---

## 3. Lancer les tests

### Avec Gradle (référence)

Depuis la racine du projet :

```bash
./gradlew core:test
echo $?
```

Le projet est en mode silencieux : Gradle n'affiche pas `BUILD SUCCESSFUL`.
`echo $?` affiche le code de sortie :

- `0` → tous les tests passent ;
- autre chose → au moins un test échoue (le détail est affiché au-dessus).

Pour voir plus de détails :

```bash
./gradlew core:test --console=plain --info | tail -20
```

Rapport HTML complet après chaque exécution :
`core/build/reports/tests/test/index.html`

### Couverture de code (JaCoCo)

Le rapport JaCoCo est généré automatiquement après `core:test` (`finalizedBy jacocoTestReport`).
Commande complète : tests + rapport + ouverture dans le navigateur :

```bash
./gradlew core:test core:jacocoTestReport && xdg-open core/build/reports/jacoco/test/html/index.html
```

- `xdg-open` ouvre le fichier avec le navigateur par défaut (Linux) ;
  sous macOS remplacer par `open`, sous Windows par `start`.
- Le `&&` garantit que le rapport ne s'ouvre que si les tests passent.

Rapport HTML de couverture :
`core/build/reports/jacoco/test/html/index.html`

### Avec VS Code

1. Installer l'extension **Extension Pack for Java** (Microsoft).
2. Ouvrir le dossier racine du projet et attendre la fin de « Importing Gradle project… ».
3. Cliquer sur le **▶** à côté de la classe ou d'une méthode `@Test`,
   ou utiliser le panneau **Testing** (icône fiole à gauche).

✓ vert = le test passe, ✗ rouge = il échoue (cliquer dessus pour voir pourquoi).

> **Règle d'or :** si VS Code et Gradle ne sont pas d'accord, **Gradle a raison**.

---

## 4. Squelette d'une classe de test

Comme `Player` charge une `Texture` et a besoin d'un `World` Box2D, chaque classe de test
qui crée un `Player` doit préparer libGDX :

```java
class PlayerTest {

    private World world;
    private Player player;

    @BeforeAll
    static void initGdx() {
        new HeadlessApplication(new ApplicationAdapter() {}); // libGDX sans fenêtre
        Gdx.gl = Mockito.mock(GL20.class);                     // faux OpenGL
        Gdx.gl20 = Gdx.gl;
        Box2D.init();                                          // natives Box2D
    }

    @BeforeEach
    void setUp() {
        world = new World(new Vector2(0, 0), true);
        player = new Player(world, 0, 0);
    }

    @AfterEach
    void tearDown() {
        world.dispose(); // Box2D alloue de la mémoire C++ non gérée par Java
    }

    @Test
    void takeDamage_reduitLesPV() {
        player.takeDamage(10);
        assertEquals(player.getMaxHp() - 10, player.getHp());
    }
}
```

| Annotation | Quand elle s'exécute |
|---|---|
| `@BeforeAll` | une seule fois, avant tous les tests de la classe (méthode `static`) |
| `@BeforeEach` | avant **chaque** test → chaque test part d'un joueur neuf |
| `@AfterEach` | après **chaque** test → nettoyage |
| `@Test` | marque une méthode comme test |

---

## 5. Écrire un bon test

### Le schéma AAA

```java
@Test
void heal_remonteLesPV() {
    // Arrange : préparer l'état
    player.takeDamage(30);
    // Act : UNE seule action
    player.heal(20);
    // Assert : vérifier le résultat
    assertEquals(player.getMaxHp() - 10, player.getHp());
}
```

### Les assertions courantes

| Assertion | Vérifie que… |
|---|---|
| `assertEquals(attendu, obtenu)` | les deux valeurs sont égales |
| `assertTrue(x)` | `x` vaut `true` |
| `assertFalse(x)` | `x` vaut `false` |
| `assertNotNull(x)` | `x` n'est pas `null` |
| `assertThrows(Exception.class, () -> ...)` | le code lève l'exception |

⚠️ Dans `assertEquals`, l'ordre compte : **attendu d'abord, obtenu ensuite**.
Sinon le message d'erreur (`expected: <90> but was: <100>`) devient trompeur.

### Nommage

`methodeTestee_situation_resultatAttendu`, par exemple :

- `takeDamage_neDescendJamaisSousZero`
- `raiseShield_dejaLeve_renvoieFalse`
- `bouclierLeve_absorbeLesDegats`

Le nom doit suffire à comprendre ce qui a cassé quand le test passe au rouge.

### Bonnes pratiques

- **Un comportement par test.** Plusieurs `assert` sont acceptables s'ils vérifient la même règle.
- **Tester les limites** : 0, le maximum, au-delà du maximum, valeurs négatives.
- **Tester les refus** : que se passe-t-il quand l'action n'est pas permise ?
- **Pas de valeurs en dur** quand un getter existe : `player.getMaxHp() - 10` plutôt que `90`.
- **Tests indépendants** : un test ne doit jamais dépendre d'un autre.

---

## 6. Tester une méthode `private`

Un test ne peut pas appeler une méthode `private`. Pour `usePotion()` et `raiseShield()`,
on retire le `private` (visibilité **package**) :

```java
// Visibilité package : appelée par update(), et accessible aux tests
boolean raiseShield() { ... }
```

Le test, placé dans le même package, y a accès ; le reste du jeu (autres packages) non.

---

## 7. Ce qu'on ne teste pas (pour l'instant)

Ce qui dépend du clavier (`Gdx.input` dans `update()`, `handleMovement()`…) et de l'affichage
(`render()`) est difficile à tester unitairement. On teste la **logique** (PV, soin, bouclier,
potions) et on vérifie le reste en jouant.

---

## 8. Erreurs fréquentes

| Erreur | Cause | Solution |
|---|---|---|
| `NullPointerException` sur `Gdx.gl` | pas de faux OpenGL | vérifier le `@BeforeAll` (HeadlessApplication + Mockito) |
| `UnsatisfiedLinkError` (Box2D) | natives Box2D non chargées | ajouter `Box2D.init()` dans le `@BeforeAll` |
| `File not found: sprites/...` | le test ne trouve pas `assets` | vérifier le bloc `sourceSets` du `build.gradle`, puis *Java: Reload Projects* |
| `NoClassDefFoundError` | le code du jeu n'est pas compilé | attendre la fin du build VS Code, regarder **Problems** (`Ctrl+Shift+M`), ou lancer `./gradlew core:test` |
| `Could not find method testImplementation() ... on ...` | deux dépendances sur la même ligne du `build.gradle` | une déclaration par ligne |
| Méthode introuvable dans un test | la méthode a été renommée ou supprimée dans le code | mettre le test à jour |

Commandes VS Code utiles (`Ctrl+Shift+P`) :
- **Java: Reload Projects** — relire le `build.gradle` ;
- **Java: Clean Java Language Server Workspace** — tout recompiler ;
- **Developer: Reload Window** — redémarrer VS Code.

---

## 9. Workflow Git

Les tests se développent sur la branche `test/unit-tests` :

```bash
git checkout test/unit-tests
# ... écrire / modifier les tests ...
./gradlew core:test && echo OK
git add core/src/test/
git commit -m "Tests : <ce qui est testé>"
git push
```

N'ajouter que les fichiers concernés (`git add <fichier>`, pas `git add .`) et vérifier avec
`git diff --cached --name-only` avant de commiter.

Avant chaque push, lancer `./gradlew core:test` : un push ne doit jamais casser les tests.