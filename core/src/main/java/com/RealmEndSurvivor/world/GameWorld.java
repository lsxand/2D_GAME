package com.RealmEndSurvivor.world;

import java.util.ArrayList;
import java.util.List;

import com.RealmEndSurvivor.ai.FlowField;
import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.Wave;
import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

public class GameWorld {

    private World world;
    // Références vers le joueur ou listes d'entités créées par tes collègues
    private Player player;
    private List<Enemy> monsters = new ArrayList<>();
    private Wave wave;
    private FlowField flowField;

    // --------------------------------------------------------------------------
    // DEBUG HITBOX <
    public List<GameObject> gameObjects = new ArrayList<>();
    public ShapeRenderer shape = new ShapeRenderer();
    // --------------------------------------------------------------------------
    // DEBUG HITBOX >

    public GameWorld(TiledMap map) {
        // 1. Initialisation du monde Box2D (pas de gravité donc vector null)
        world = new World(new Vector2(0, 0), true);
        Vector2 spawnPosition = B2DWorldCreator.loadSpawnPosition(map);

        // 2. Création des murs de la map Tiled dans le monde physique
        B2DWorldCreator.createCollisions(world, map);
        // 2b. Carte des distances (après les collisions, pour connaître les murs)
        int mapWidth = map.getProperties().get("width", Integer.class)
                * map.getProperties().get("tilewidth", Integer.class);
        int mapHeight = map.getProperties().get("height", Integer.class)
                * map.getProperties().get("tileheight", Integer.class);
        flowField = new FlowField(mapWidth, mapHeight);
        // 3. Initialisation du joueur
        player = new Player(world, spawnPosition.x, spawnPosition.y);
        wave = new Wave(world, player);

        // --------------------------------------------------------------------------
        // DEBUG HITBOX <
        gameObjects.add(player);
        // --------------------------------------------------------------------------
        // DEBUG HITBOX >

    }

    public void update(float delta) {
        // 1. Apparition d'une nouvelle vague
        for (Enemy enemy : wave.update(delta, monsters.isEmpty())) {
            enemy.setTarget(player); // corrige le bug n°2
            enemy.setFlowField(flowField);
            monsters.add(enemy);
            gameObjects.add(enemy);
        }

        // Fait avancer la physique Box2D
        player.update(delta);
        // Recalcule les distances depuis le centre du joueur (seulement s'il a changé de case)
        flowField.update(player.getPosition().x + player.getHitboxWidth() / 2f,
                player.getPosition().y + player.getHitboxHeight() / 2f);
        for (Enemy enemy : monsters) {
            enemy.update(player, delta);
        }

        world.step(delta, 6, 2);
        player.syncPositionFromPhysics();
        for (Enemy enemy : monsters) {
            enemy.syncPositionFromPhysics();
        }
        // 4. Nettoyage, APRÈS la boucle (corrige le bug n°1)
        monsters.removeIf(enemy -> {
            if (!enemy.isAlive() && enemy.isDeathAnimationFinished()) {
                gameObjects.remove(enemy);
                world.destroyBody(enemy.getBody()); // libère le corps Box2D
                enemy.dispose();
                return true;
            }
            return false;
        });
    }

    public boolean isGameOver() {
        return player.isDeathAnimationFinished();
    }

    public World getWorld() {
        return world;
    }

    public void dispose() {
        for (Enemy enemy : monsters) {
            enemy.dispose();
        }
        monsters.clear();
        player.dispose();
        shape.dispose(); //ShapeRenderer de debug
        world.dispose();
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getMonsters() {
        return monsters;
    }

    public int getWaveNumber() {
        return wave.getWaveNumber();
    }

}
