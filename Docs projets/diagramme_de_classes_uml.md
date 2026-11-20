# Diagramme de Classes UML - Realm's End Survivor

Ce document présente l'architecture orientée objet du jeu **Realm's End Survivor** développée en Java avec libGDX et Box2D.
Il reflète l'état actuel du code (`core/src/main/java/com/RealmEndSurvivor`).




[./Scre]
## Diagramme de Classes

### Entités, armes et vagues

```mermaid
classDiagram
    direction TB

    %% ===== Interface & classes abstraites de base =====
    class Movable {
        <<interface>>
        +move(direction: Vector2, speed: float, delta: float) void
    }

    class GameObject {
        <<abstract>>
        +allObjectsInstanced: List~GameObject~$
        #position: Vector2
        #hitbox: Rectangle
        -collisionType: CollisionType
        -onCollision: boolean
        +render(batch: SpriteBatch) void*
        +updateHitbox() void
        +collidesWith(other: GameObject) boolean
        +collidesAt(x: float, y: float) boolean
        +getPosition() Vector2
        +setPosition(position: Vector2) void
        +getHitbox() Rectangle
        +getCollisionType() CollisionType
        +setCollisionType(type: CollisionType) void
        #setCollision(onCollision: boolean) void
    }

    class CollisionType {
        <<enumeration>>
        PLAYER
        ENEMY
        MAP_OBJECT
        MAP_LIMIT
    }

    class Character {
        <<abstract>>
        -speed: float
        -hp: int
        -maxHp: int
        -weapon: Weapon
        -invincibilityCooldown: float = 0.56
        -invincibilityTimer: float
        #attack(direction: Vector2) boolean
        +move(direction: Vector2, speed: float, delta: float) void
        +takeDamage(amount: int) void
        +heal(amount: int) void
        +isAlive() boolean
        +isInvicible() boolean
        +updateFightTimer(delta: float) void
        +getHp() int
        +getMaxHp() int
        +getSpeed() float
        +getWeapon() Weapon
    }

    GameObject <|-- Character
    Movable <|.. Character
    GameObject --> CollisionType

    %% ===== Joueur =====
    class Player {
        -currentState: Player.State
        -facing: Facing
        -shieldHp: int
        -shieldRaised: boolean
        -nbPotions: int
        -inGrassTimer: float
        -isCoughing: boolean
        -activeWeaponIndex: int
        -coinsCollected: int
        -body: Body
        +update(delta: float) void
        +takeDamage(amount: int) void
        ~raiseShield() boolean
        +syncPositionFromPhysics() void
        +render(batch: SpriteBatch) void
        +dispose() void
        +getShieldHp() int
        +getNbPotions() int
        -usePotion() boolean
        -tryAttack() boolean
        -lowerShield() void
    }

    class PlayerState {
        <<enumeration>>
        IDLE
        WALK
        RUN
        ATTACK
        SHIELD
        DAMAGE
        HEAL
        DEATH
    }

    class Facing {
        <<enumeration>>
        LEFT
        RIGHT
        UP
        DOWN
    }

    Character <|-- Player
    Player --> PlayerState
    Player --> Facing

    %% ===== Ennemis =====
    class Enemy {
        <<abstract>>
        +allEnemyInstancied: List~Enemy~$
        -target: Player
        -flowField: FlowField
        -damageCooldown: float = 0.5
        #currentState: Enemy.State
        #stateTime: float
        #body: Body
        #animations: EnumMap~State, Animation~
        +update(player: Player, delta: float) void
        +onContact() void
        +takeDamage(amount: int) void
        +die() void
        +syncPositionFromPhysics() void
        +isDeathAnimationFinished() boolean
        +isFacingLeft() boolean
        +setTarget(target: Player) void
        +setFlowField(flowField: FlowField) void
        +getBody() Body
        #createBodyForm(world: World) void
    }

    class EnemyState {
        <<enumeration>>
        IDLE
        RUN
        ATTACK
        DAMAGE
        DEATH
    }

    class TrashMob {
        maxHp = 40, dégâts = 5
        +render(batch: SpriteBatch) void
    }
    class TankEnemy {
        maxHp = 100, dégâts = 15
        +render(batch: SpriteBatch) void
    }
    class BossEnemy {
        maxHp = 100, dégâts = 25
        +render(batch: SpriteBatch) void
    }

    Character <|-- Enemy
    Enemy --> EnemyState
    Enemy <|-- TrashMob
    Enemy <|-- TankEnemy
    Enemy <|-- BossEnemy
    Enemy --> "1" Player : cible
    Enemy --> "0..1" FlowField : suit

    %% ===== Armes =====
    class Weapon {
        <<abstract>>
        -name: String
        -damage: int
        -attackCooldown: float
        -range: float
        -attackTimer: float
        -damageArea: Rectangle
        +attack(owner: Character, direction: Vector2) boolean
        +updateCooldown(delta: float) void
        +getDamage() int
        +getRange() float
        +getCooldown() float
        -applyDamage(owner: Character) int
    }

    class Sword {
        dégâts = 20, cooldown = 0.5 s
    }
    class Fists {
        dégâts au constructeur, cooldown = 1 s
    }

    Weapon <|-- Sword
    Weapon <|-- Fists
    Character "1" *-- "1" Weapon : équipe

    %% ===== Vagues =====
    class Wave {
        -waveNumber: int
        -timer: float
        -state: COOLDOWN ou FIGHTING
        +update(delta: float, noEnemyLeft: boolean) List~Enemy~
        +getWaveNumber() int
    }

    class FactoryEnemy {
        <<final>>
        -world: World
        -player: Player
        +setWaveMonsters(wave: int) List~Enemy~
        -findSpawn(width: int, height: int, spawned: List~Enemy~) Vector2
    }

    class FlowField {
        +update(playerX: float, playerY: float) void
        +getDirection(x: float, y: float, out: Vector2) boolean
        +toCell(pixels: float) int$
    }

    Wave "1" *-- "1" FactoryEnemy
    FactoryEnemy ..> TrashMob : crée
    FactoryEnemy ..> TankEnemy : crée
    FactoryEnemy ..> BossEnemy : crée
```

### Écrans et monde

```mermaid
classDiagram
    direction LR

    class Game {
        <<libGDX>>
    }
    class Screen {
        <<interface libGDX>>
    }

    class MainGame {
        +create() void
        +dispose() void
    }

    class GameScreen {
        -batch: SpriteBatch
        -camera: OrthographicCamera
        -gameMap: GameMap
        -gameWorld: GameWorld
        -gameHud: GameHud
        -pauseScreen: PauseScreen
        +show() void
        +render(delta: float) void
        +resize(width: int, height: int) void
        +dispose() void
    }

    class PauseScreen {
        -resumeButton: Rectangle
        -quitButton: Rectangle
        +captureBlur() void
        +render(delta: float) void
        +dispose() void
    }

    class GameHud {
        -stage: Stage
        -healthLabel: Label
        -shieldLabel: Label
        -potionLabel: Label
        -waveLabel: Label
        +update(player: Player, waveNumber: int) void
        +render(player: Player) void
        +resize(width: int, height: int) void
        +dispose() void
    }

    class GameWorld {
        -world: World
        -player: Player
        -monsters: List~Enemy~
        -wave: Wave
        -flowField: FlowField
        +update(delta: float) void
        +getPlayer() Player
        +getMonsters() List~Enemy~
        +getWaveNumber() int
        +dispose() void
    }

    class GameMap {
        -map: TiledMap
        -renderer: OrthogonalTiledMapRenderer
        +render(camera: OrthographicCamera) void
        +getWidth() int
        +getHeight() int
        +dispose() void
    }

    class B2DWorldCreator {
        <<utility>>
        +PIXELS_PER_METER: float = 100$
        +createCollisions(world: World, map: TiledMap) void$
        +loadSpawnPosition(map: TiledMap) Vector2$
        +isAreaFree(x: float, y: float, w: float, h: float) boolean$
    }

    Game <|-- MainGame
    Screen <|.. GameScreen
    Screen <|.. PauseScreen
    MainGame ..> GameScreen : lance
    GameScreen *-- GameMap
    GameScreen *-- GameWorld
    GameScreen *-- GameHud
    GameScreen *-- PauseScreen
    PauseScreen --> GameScreen : reprend
    GameWorld *-- "1" Player
    GameWorld *-- "0..*" Enemy
    GameWorld *-- "1" Wave
    GameWorld *-- "1" FlowField
    GameWorld ..> B2DWorldCreator : utilise
    GameHud ..> Player : affiche
```

## Détails des Composants Principaux

### 1. Bases
* **`Movable` (Interface) :** toute entité capable de se déplacer (`move(direction, speed, delta)`).
* **`GameObject` (Abstract Class) :** classe mère de tout objet du monde 2D. Gère la position, la hitbox (`Rectangle`), le type de collision (`CollisionType`) et garde la liste statique de tous les objets créés (`allObjectsInstanced`).
* **`Character` (Abstract Class) :** hérite de `GameObject` et implémente `Movable`. Gère les PV, la vitesse, l'arme équipée et une courte invincibilité (0.56 s) après chaque coup reçu.

### 2. Joueur & ennemis
* **`Player` :** machine à états (`IDLE`, `WALK`, `RUN`, `ATTACK`, `SHIELD`, `DAMAGE`, `HEAL`, `DEATH`) pilotée par le clavier. Il a un corps Box2D, un **bouclier à durabilité** (100 points, ne se relève plus une fois cassé), **2 potions** (+50 PV) et une épée. Les champs `inGrassTimer`, `isCoughing`, `activeWeaponIndex` et `coinsCollected` sont prévus mais pas encore utilisés.
* **`Enemy` (Abstract Class) :** machine à états (`IDLE`, `RUN`, `ATTACK`, `DAMAGE`, `DEATH`). Il poursuit sa cible (`Player`) en suivant le `FlowField` pour contourner les murs, puis attaque au corps à corps quand il est à portée.
* **`TrashMob`, `TankEnemy`, `BossEnemy` :** ne définissent que leurs stats, leur spritesheet et leur rendu. Toute la logique est dans `Enemy`.

### 3. Armement
* **`Weapon` (Abstract Class) :** dégâts, portée, cooldown. `attack()` place une zone de dégâts devant le porteur et touche tous les `Character` d'un autre `CollisionType`.
* **`Sword` :** l'arme du joueur (20 dégâts, cooldown 0.5 s).
* **`Fists` :** l'arme des ennemis, les dégâts sont passés au constructeur.

### 4. Vagues & IA
* **`Wave` :** alterne entre `COOLDOWN` et `FIGHTING`. La première vague arrive après 3 s, la suivante 10 s après la mort du dernier ennemi.
* **`FactoryEnemy` :** crée les ennemis d'une vague à des positions libres et loin du joueur (un boss toutes les 5 vagues, des `TrashMob` et des `TankEnemy` de plus en plus nombreux).
* **`FlowField` :** carte des distances jusqu'au joueur, partagée par tous les ennemis pour trouver leur chemin.

### 5. Écrans & monde
* **`MainGame` :** point d'entrée libGDX, lance le `GameScreen`.
* **`GameScreen` :** boucle de jeu, caméra, et lien entre la carte, le monde, le HUD et la pause.
* **`GameWorld` :** contient le monde Box2D, le joueur, les ennemis, les vagues et le `FlowField`.
* **`GameMap` / `B2DWorldCreator` :** chargent la carte Tiled et créent les collisions Box2D des murs et obstacles.
* **`GameHud` :** affiche les PV, le bouclier, les potions et le numéro de vague.
* **`PauseScreen` :** menu pause (`Échap`) avec un fond flouté.

### 6. Classes prévues (encore vides)
Ces classes existent dans le code mais n'ont pas encore de contenu, elles ne sont donc pas dans le diagramme :
`MeleeWeapon`, `RangeWeapon`, `Bow`, `Projectile`, `Bullet`, `DropItem`, `PlayerInput`, `KeybordInput`, `ControllerInput`, `ContactHandler`, `PhysicsManager`, `MenuScreen`, `GameOverScreen`.
