# 🗺️ Roadmap & Diagramme de Gantt (Projet Java — 3 Semaines)

Ce document détaille la planification des tâches, l'architecture Java retenue et le diagramme de Gantt pour le développement de **Realm's End Survivor**.

---

## 🛠️ Stack Technique Java

* **Langage :** Java 17+ (ou Java 11)
* **Moteur / Rendu :** Java 2D (`JFrame`, `JPanel`, `Graphics2D`) ou **libGDX** *(recommandé pour une gestion optimale du 60 FPS et des entrées multi-manettes)*
* **Architecture :** Pattern Game Loop standard (`Update` / `Render`), Modèle-Vue-Contrôleur (MVC), et boucle événementielle.
* **Gestionnaire de dépendances & Build :** Maven ou Gradle.

---

## 📊 Diagramme de Gantt (Compatible GitHub)

```mermaid
gantt
    title Planification de Développement — Realm's End Survivor (Java)
    dateFormat  YYYY-MM-DD
    axisFormat  Sem. %W

    section Semaine 1 : Moteur & Gameplay Base
    Architecture Java & GameLoop       :a1, 2026-11-02, 3d
    Contrôleur Joueur & Visée (Dev A)  :a2, 2026-11-03, 4d
    Système CaC & Knockback (Dev A)    :a3, 2026-11-06, 3d
    IA Ennemis & Spawner (Dev B)       :b1, 2026-11-03, 4d
    Gestion Collisions & Rochers (Dev B):b2, 2026-11-06, 3d
    HUD Base & Inventaire (Dev C)      :c1, 2026-11-04, 5d

    section Semaine 2 : Mécaniques & Coop
    Hautes Herbes & Allergie (Dev A)   :a4, 2026-11-09, 4d
    Bouclier Temporaire (Dev A)        :a5, 2026-11-12, 3d
    Gestion 2 Joueurs & Caméra (Dev B) :b3, 2026-11-09, 5d
    Système de Réanimation (Dev B)     :b4, 2026-11-13, 3d
    Loot & Système de Munitions (Dev C):c2, 2026-11-09, 4d
    Scaling & Bestiaire Élites (Dev C) :c3, 2026-11-12, 3d

    section Semaine 3 : Méta-Progression & Polissage
    Boutique Méta & Sauvegarde (Dev C) :c4, 2026-11-16, 4d
    Menu Principal & UI (Dev C)        :c5, 2026-11-19, 3d
    Polissage Visuel & Audio (Dev A)   :a6, 2026-11-16, 5d
    Équilibrage & Playtests (Dev B)    :b5, 2026-11-16, 5d
    Recette Finale & Bugfix (Tous)     :all1, 2026-11-20, 3d
```

---

## 📅 Découpage Détaillé des Tâches par Développeur

### 👤 Développeur A (Core Gameplay & Mathématiques 2D)

#### Semaine 1
* **[DevA-01] Architecture Loop & Render :** Créer la classe `GamePanel` étendant `JPanel` avec thread principal à 60 FPS fixe (`run()`, `update()`, `repaint()`).
* **[DevA-02] Input Handler & Déplacement :** Implémenter `KeyListener` / `MouseMotionListener` pour déplacer le personnage et orienter l'angle de visée en vecteur $2D$.
* **[DevA-03] Système de Corps-à-Corps :** Implémenter la hitbox de l'épée, l'attaque chargée et la physique de recul (*Knockback* vectoriel sur la position des ennemis).

#### Semaine 2
* **[DevA-04] Mécanique des Hautes Herbes :** Créer la classe `TallGrass` (détection d'intersection AABB). Gérer le timer d'invisibilité et l'événement de toux au bout de 4 secondes.
* **[DevA-05] Bouclier à Durabilité :** Implémenter le composant `Shield` (compteur d'impacts, état actif/brisé et timer de cooldown).

#### Semaine 3
* **[DevA-06] Intégration Audio & Effets Visuels :** Utiliser `javax.sound.sampled` (ou Sound libGDX) pour jouer les SFX (tirs, toux, épée) et générer les effets de particules lors des impacts.

---

### 👤 Développeur B (IA Ennemis, Physique & Multijoueur)

#### Semaine 1
* **[DevB-01] Gestionnaire de Spawning :** Développer `EnemyManager` générant des instances de `Enemy` hors du champ de vision du joueur à intervalles réguliers.
* **[DevB-02] IA de Poursuite :** Écrire l'IA du "Fretin" (déplacement rectiligne vers les coordonnées du joueur le plus proche).
* **[DevB-03] Moteur de Collision d'Obstacles :** Développer la détection et résolution de collision rectangle-rectangle (AABB) et cercle-rectangle pour les rochers et arbres.

#### Semaine 2
* **[DevB-04] Gestion de la Caméra & 2 Joueurs :** Implémenter `Camera2D` qui adapte son centre pour garder `Player1` et `Player2` dans la vue (avec contrainte de bordure d'écran).
* **[DevB-05] Système de Réanimation :** Gérer l'état "K.O." d'un joueur, la jauge de canalisation de 3 secondes du coéquipier et la réactivation du joueur.
* **[DevB-06] Bestiaire & Boss :** Créer les classes filles `TankEnemy` et `BossEnemy` avec comportement de charge et attaques de zone.

#### Semaine 3
* **[DevB-07] Équilibrage & Performance :** Optimiser le rendu et la mise à jour des entités (spatial partitioning / quadtree si nécessaire pour maintenir 60 FPS avec +100 ennemis).

---

### 👤 Développeur C (Interface, Economie Méta & Data)

#### Semaine 1
* **[DevC-01] HUD de Jeu :** Dessiner via `Graphics2D` la barre de vie, les charges de bouclier, les munitions et le timer de session.
* **[DevC-02] Gestion de l'Inventaire :** Créer la structure de données des armes (`Weapon`, `Gun`, `Sword`) et gérer la commutation via le clavier/manette.

#### Semaine 2
* **[DevC-03] Système de Loot & Drops :** Créer les entités ramassables au sol (`DropItem` : munitions, armes, coins) avec détection de ramassage à proximité.
* **[DevC-04] Scaling des Vagues :** Écrire la logique d'augmentation progressive des PV et des dégâts des ennemis toutes les 30 secondes.

#### Semaine 3
* **[DevC-05] Magasin & Méta-Progression :** Développer l'interface du Magasin en fin de partie (`ShopState`) pour dépenser les *Coins*.
* **[DevC-06] Persistence des Données :** Implémenter la sauvegarde locale des *Coins* et des améliorations achetées (format JSON via Jackson/Gson ou fichier binaire/propriétés).