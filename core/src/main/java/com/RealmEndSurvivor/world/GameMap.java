package com.RealmEndSurvivor.world;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

// Charge la carte Tiled (map.tmx) et la dessine
public class GameMap {

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    // Taille de la carte en pixels
    private final int width;
    private final int height;

    public GameMap() {
        map = new TmxMapLoader().load("map/map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map);

        // reprend les infos de propriete et calcul la taille de la map
        int mapWidth = map.getProperties().get("width", Integer.class);
        int mapHeight = map.getProperties().get("height", Integer.class);
        int tileWidth = map.getProperties().get("tilewidth", Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);
        width = mapWidth * tileWidth;
        height = mapHeight * tileHeight;
    }

    public TiledMap getMap() {
        return map;
    }

    // Dessine seulement la partie de la carte vue par la caméra
    public void render(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void dispose() {
        renderer.dispose();
        map.dispose();
    }
}