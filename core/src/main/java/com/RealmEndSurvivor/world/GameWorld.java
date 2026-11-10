package com.RealmEndSurvivor.world;

import com.RealmEndSurvivor.entities.characters.Player;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

public class GameWorld {

    private World world;
    // Références vers le joueur ou listes d'entités créées par tes collègues
    private Player player;

    public GameWorld(TiledMap map) {
        // 1. Initialisation du monde Box2D (gravité nulle en top-down par exemple)
        world = new World(new Vector2(0, 0), true);
        Vector2 spawnPosition = B2DWorldCreator.loadSpawnPosition(map);

        // 2. Création des murs de la map Tiled dans le monde physique
        B2DWorldCreator.createCollisions(world, map);

        // 3. Initialisation du joueur (fourni par tes collègues)
        player = new Player(world, spawnPosition.x, spawnPosition.y);
    }

    public void update(float delta) {
        // Fait avancer la physique Box2D
        player.update(delta);
        world.step(delta, 6, 2);
        // player.syncPositionFromPhysics();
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
}
