package com.RealmEndSurvivor.world;

import com.RealmEndSurvivor.entities.characters.Player;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class GameMap {

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final TiledMapTileLayer coughingFrontLayer;
    private final TiledMapTileLayer coughingBackLayer;
    private final int width;
    private final int height;

    public GameMap() {
        map = new TmxMapLoader().load("map/map.tmx");
        renderer = new OrthogonalTiledMapRenderer(map);
        coughingFrontLayer = requireTileLayer("coughing_devant");
        coughingBackLayer = requireTileLayer("coughing_derriere");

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

    public void render(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    public void updateCoughingLayerVisibility(Player player) {
        float playerCenterX = player.getPosition().x + player.getHitboxWidth() / 2f;
        float playerCenterY = player.getPosition().y + player.getHitboxHeight() / 2f;
        int tileX = (int) Math.floor(playerCenterX / coughingBackLayer.getTileWidth());
        int tileY = (int) Math.floor(playerCenterY / coughingBackLayer.getTileHeight());
        TiledMapTileLayer.Cell cell = coughingBackLayer.getCell(tileX, tileY);

        coughingFrontLayer.setVisible(cell == null || cell.getTile() == null);
    }

    private TiledMapTileLayer requireTileLayer(String name) {
        Object layer = map.getLayers().get(name);
        if (!(layer instanceof TiledMapTileLayer)) {
            throw new IllegalStateException("Missing tile layer: " + name);
        }
        return (TiledMapTileLayer) layer;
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