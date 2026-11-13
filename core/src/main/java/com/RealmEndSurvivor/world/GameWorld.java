package com.RealmEndSurvivor.world;

import java.util.ArrayList;
import java.util.List;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.entities.characters.enemies.TrashMob;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

public class GameWorld {

    private World world;
    // Références vers le joueur ou listes d'entités créées par tes collègues
    private Player player;
    private List<Enemy> monsters = new ArrayList<>();





    
        // -------------------------------------------------------------------------- DEBUG HITBOX <
    public List<GameObject> gameObjects = new ArrayList<>();
    public ShapeRenderer shape = new ShapeRenderer();
        // -------------------------------------------------------------------------- DEBUG HITBOX >







    public GameWorld(TiledMap map) {
        // 1. Initialisation du monde Box2D (gravité nulle en top-down par exemple)
        world = new World(new Vector2(0, 0), true);
        Vector2 spawnPosition = B2DWorldCreator.loadSpawnPosition(map);

        // 2. Création des murs de la map Tiled dans le monde physique
        B2DWorldCreator.createCollisions(world, map);

        // 3. Initialisation du joueur (fourni par tes collègues)
        player = new Player(world, spawnPosition.x, spawnPosition.y);

        // 4. Initialisation d'un mob pour les tests
        TrashMob zombie = new TrashMob(world);
        monsters.add(zombie);

        // 5. Inisialisation de la target pour tout les ennemis
        for (Enemy enemy : monsters) {
            enemy.setTarget(player);
        }




        // -------------------------------------------------------------------------- DEBUG HITBOX <
        gameObjects.add(player);
        gameObjects.add(zombie);
        // -------------------------------------------------------------------------- DEBUG HITBOX >




    }

    public void update(float delta) {
        // Fait avancer la physique Box2D
        player.update(delta);
        for (Enemy enemy : monsters) {
            enemy.update(player, delta);
        }

        world.step(delta, 6, 2);
        player.syncPositionFromPhysics();
        for (Enemy enemy : monsters) {
            enemy.syncPositionFromPhysics();
        }
    }

    public World getWorld() {
        return world;
    }

    public void dispose() {
        player.dispose();
        world.dispose();
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getMonsters() {
        return monsters;
    }

}
