# Diagramme de Classes UML - Realm's End Survivor

Ce document présente l'architecture orientée objet du jeu **Realm's End Survivor** développée en Java.



Diagramme usecase




## Diagramme de Classes 

```mermaid
classDiagram
    %% Interface & Classes Abstraites de Base
    class Movable {
        <<interface>>
        +move(dx: double, dy: double) void
        +getPositionX() double
        +getPositionY() double
        +setSpeed(speed: double) void
    }

    class GameObject {
        <<abstract>>
        #x: double
        #y: double
        #width: int
        #height: int
        +render(g: Graphics2D) void*
        +getBounds() Rectangle
    }

    class ImmortalObject {
        <<abstract>>
        #isDestructible: boolean = false
        +onCollision(other: GameObject) void*
    }

    class Character {
        <<abstract>>
        #hp: int
        #maxHp: int
        #speed: double
        #isAlive: boolean
        +takeDamage(amount: int) void
        +heal(amount: int) void
        +attack() void*
        +isAlive() boolean
    }

    class Weapon {
        <<abstract>>
        #name: String
        #damage: int
        #cooldown: double
        #lastShotTime: long
        +use(originX: double, originY: double, targetX: double, targetY: double) void*
        +isReady() boolean
    }

    %% Héritages et Implémentations de Base
    GameObject <|-- ImmortalObject
    GameObject <|-- Character
    Movable <|.. Character

    %% Héritage d'ImmortalObject (Éléments du décor)
    class Rock {
        +onCollision(other: GameObject) void
    }
    class Tree {
        +onCollision(other: GameObject) void
    }
    ImmortalObject <|-- Rock
    ImmortalObject <|-- Tree

    %% Héritage de Character (Joueur et Ennemis)
    class Player {
        -shieldCharges: int
        -maxShieldCharges: int
        -inGrassTimer: double
        -isCoughing: boolean
        -activeWeaponIndex: int
        -coinsCollected: int
        +move(dx: double, dy: double) void
        +switchWeapon() void
        +activateShield() void
        +triggerCough() void
        +reviveAlly(ally: Player) void
    }

    class Enemy {
        <<abstract>>
        #damageOnContact: int
        #targetPlayer: Player
        +updateAI() void*
    }

    Character <|-- Player
    Character <|-- Enemy

    %% Subclasses d'Enemy
    class TrashMob {
        +updateAI() void
    }
    class TankEnemy {
        #armorRating: int
        +updateAI() void
    }
    class BossEnemy {
        #specialAbilityCooldown: double
        +updateAI() void
        +castAoEAttack() void
    }

    Enemy <|-- TrashMob
    Enemy <|-- TankEnemy
    Enemy <|-- BossEnemy

    %% Subclasses de Weapon
    class MeleeWeapon {
        #knockbackForce: double
        #chargeTime: double
        +use(originX: double, originY: double, targetX: double, targetY: double) void
        +executeChargedAttack() void
    }

    class RangedWeapon {
        #ammoCount: int
        #maxAmmo: int
        #projectileSpeed: double
        +use(originX: double, originY: double, targetX: double, targetY: double) void
        +reload(ammoAmount: int) void
    }

    Weapon <|-- MeleeWeapon
    Weapon <|-- RangedWeapon

    %% Modèles d'Armes Spécifiques
    class Sword {
        +executeChargedAttack() void
    }
    class Pistol {
        +use(...) void
    }

    MeleeWeapon <|-- Sword
    RangedWeapon <|-- Pistol

    %% Associations & Compositions
    Player "1" *-- "2" Weapon : équipe
    Player "1" o-- "0..*" DropItem : ramasse
```

## Détails des Composants Principaux

### 1. Interface & Classes Abstraites de Base
* **`Movable` (Interface) :** Définit les méthodes nécessaires à toute entité capable de se déplacer (`move()`, gestion de la vitesse).
* **`GameObject` (Abstract Class) :** Classe mère de tout objet affichable dans le monde 2D (coordonnées, dimensions, collision AABB).
* **`ImmortalObject` (Abstract Class) :** Hérite de `GameObject`. Représente les éléments de décor indestructibles (rochers, arbres) qui bloquent les déplacements et les projectiles.
* **`Character` (Abstract Class) :** Hérite de `GameObject` et implémente `Movable`. Gère la santé (`hp`), l'état vivant/mort et l'action d'attaque de base.
* **`Weapon` (Abstract Class) :** Gère la logique des armes (dégâts, temps de recharge/cooldown).

### 2. Spécifications du Joueur & Ennemis
* **`Player` :**
  * Gère la mécanique du **bouclier à durabilité**.
  * Intègre le timer d'**allergie dans les hautes herbes** (`inGrassTimer` et déclenchement de `triggerCough()`).
  * Contient un inventaire de 2 armes (`Weapon`).
  * Gère la réanimation en Coop (`reviveAlly()`).
* **`Enemy` (Abstract Class) :** Classe de base pour le bestiaire, implémentant une intelligence artificielle de poursuite (`updateAI()`).

### 3. Système d'Armement
* **`MeleeWeapon` :** Gère l'effet de recul (*Knockback*) et la mécanique d'attaque chargée (*Stun*). Exemple : `Sword`.
* **`RangedWeapon` :** Gère le stock de munitions et les projectiles à distance. Exemple : `Pistol`.