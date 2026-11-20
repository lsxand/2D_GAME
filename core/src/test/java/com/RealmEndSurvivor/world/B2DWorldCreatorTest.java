package com.RealmEndSurvivor.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.GdxNativesLoader;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;

class B2DWorldCreatorTest {

    private World world;
    private TiledMap map;

    @BeforeAll
    static void initializeBox2D() {
        GdxNativesLoader.load();
        Box2D.init();
    }

    @BeforeEach
    void setUp() {
        world = new World(new Vector2(0, 0), true);
        map = new TiledMap();
        MapLayer collisionLayer = new MapLayer();
        collisionLayer.setName("collision");
        collisionLayer.getObjects().add(new RectangleMapObject(10, 20, 30, 40));
        map.getLayers().add(collisionLayer);
        B2DWorldCreator.createCollisions(world, map);
    }

    @AfterEach
    void tearDown() {
        world.dispose();
        map.dispose();
    }

    @Test
    void loadSpawnPosition() {
        MapLayer spawnLayer = new MapLayer();
        spawnLayer.setName("spawn");
        spawnLayer.getObjects().add(new RectangleMapObject(100, 200, 40, 60));
        map.getLayers().add(spawnLayer);

        Vector2 spawn = B2DWorldCreator.loadSpawnPosition(map);

        assertEquals(120f, spawn.x);
        assertEquals(230f, spawn.y);
    }

    @Test
    void SpawnLayerIsMissing() {
        assertThrows(IllegalArgumentException.class, () -> B2DWorldCreator.loadSpawnPosition(map));
    }

    @Test
    void loadSpawnPositionThrowsWhenSpawnLayerHasNoRectangle() {
        MapLayer spawnLayer = new MapLayer();
        spawnLayer.setName("spawn");
        map.getLayers().add(spawnLayer);

        assertThrows(IllegalArgumentException.class, () -> B2DWorldCreator.loadSpawnPosition(map));
    }

    @Test
    void createCollisionsAddsStaticBodyAndMarksObstacleAsBlocked() {
        assertEquals(1, world.getBodyCount());
        assertFalse(B2DWorldCreator.isAreaFree(15, 25, 5, 5));
        assertTrue(B2DWorldCreator.isAreaFree(100, 100, 5, 5));
    }

    @Test
    void IfCollisionIsMissing() {
        TiledMap mapWithoutCollisionLayer = new TiledMap();

        assertThrows(
                IllegalArgumentException.class,
                () -> B2DWorldCreator.createCollisions(world, mapWithoutCollisionLayer));

        mapWithoutCollisionLayer.dispose();
    }
}
