package com.RealmEndSurvivor.world;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PointMapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;

public class B2DWorldCreator {

    public static final float PIXELS_PER_METER = 100f;

    private B2DWorldCreator() {
    }

    public static void createCollisions(World world, TiledMap map) {
        MapLayer collisionLayer = map.getLayers().get("collision");
        if (collisionLayer == null) {
            throw new IllegalArgumentException("La carte Tiled ne contient pas de couche 'collision'.");
        }

        for (MapObject object : collisionLayer.getObjects()) {
            Shape shape;
            BodyDef bodyDef = new BodyDef();
            bodyDef.type = BodyDef.BodyType.StaticBody;

            if (object instanceof RectangleMapObject) {
                com.badlogic.gdx.math.Rectangle rectangle =
                        ((RectangleMapObject) object).getRectangle();
                bodyDef.position.set(
                        (rectangle.x + rectangle.width / 2f) / PIXELS_PER_METER,
                        (rectangle.y + rectangle.height / 2f) / PIXELS_PER_METER
                );

                PolygonShape polygonShape = new PolygonShape();
                polygonShape.setAsBox(
                        rectangle.width / 2f / PIXELS_PER_METER,
                        rectangle.height / 2f / PIXELS_PER_METER
                );
                shape = polygonShape;
            } else if (object instanceof PolygonMapObject) {
                Polygon polygon = ((PolygonMapObject) object).getPolygon();
                float[] tiledVertices = polygon.getVertices();
                float[] vertices = new float[tiledVertices.length];

                for (int i = 0; i < tiledVertices.length; i++) {
                    vertices[i] = tiledVertices[i] / PIXELS_PER_METER;
                }

                bodyDef.position.set(
                        polygon.getX() / PIXELS_PER_METER,
                        polygon.getY() / PIXELS_PER_METER
                );

                ChainShape chainShape = new ChainShape();
                chainShape.createLoop(vertices);
                shape = chainShape;
            } else {
                throw new IllegalArgumentException(
                        "Type d'objet Tiled non pris en charge dans 'collision' : "
                                + object.getClass().getSimpleName()
                );
            }

            Body body = world.createBody(bodyDef);
            body.createFixture(shape, 0f);
            body.setUserData(object.getName());
            shape.dispose();
        }
    }
    
    public static Vector2 loadSpawnPosition(TiledMap map) {
        MapLayer layer = map.getLayers().get("spawn");
        if (layer == null) {
            throw new IllegalArgumentException("La carte Tiled ne contient pas de couche 'spawn'.");
        }

        for (MapObject object : layer.getObjects()) {
            if (object instanceof PointMapObject) {
                Vector2 point = ((PointMapObject) object).getPoint();
                return point.cpy();
            }
            if (object instanceof RectangleMapObject) {
                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                return new Vector2(
                        rectangle.x + rectangle.width / 2f,
                        rectangle.y + rectangle.height / 2f
                );
            }
        }

        throw new IllegalArgumentException("La couche Tiled 'spawn' ne contient aucun point ou rectangle.");
    }
}
