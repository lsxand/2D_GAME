package com.RealmEndSurvivor.world;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;

public class B2DWorldCreator {

    // Échelle de conversion entre les coordonnées Tiled (pixels) et Box2D (mètres).
    public static final float PIXELS_PER_METER = 100f;
    private static final List<Rectangle> obstacleRects = new ArrayList<>();
    private static final List<Polygon> obstaclePolys = new ArrayList<>();

    private B2DWorldCreator() {
    }

    /**
     * Crée les corps statiques Box2D à partir des objets de la couche Tiled
     * "collision".
     * Les rectangles et polygones de cette couche ne bougent pas dans le monde.
     */
    public static void createCollisions(World world, TiledMap map) {
        MapLayer collisionLayer = map.getLayers().get("collision");
        if (collisionLayer == null) {
            throw new IllegalArgumentException("La carte Tiled ne contient pas de couche 'collision'.");
        }

        obstacleRects.clear();
        obstaclePolys.clear();

        for (MapObject object : collisionLayer.getObjects()) {
            Shape shape;
            BodyDef bodyDef = new BodyDef();
            bodyDef.type = BodyDef.BodyType.StaticBody;

            if (object instanceof RectangleMapObject) {
                com.badlogic.gdx.math.Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                // Box2D place la box, et Tiled défini par son coin inférieur gauche.
                bodyDef.position.set(
                        (rectangle.x + rectangle.width / 2f) / PIXELS_PER_METER,
                        (rectangle.y + rectangle.height / 2f) / PIXELS_PER_METER);

                PolygonShape polygonShape = new PolygonShape();
                // setAsBox attend les demi-dimensions, exprimées ici en mètres.
                polygonShape.setAsBox(
                        rectangle.width / 2f / PIXELS_PER_METER,
                        rectangle.height / 2f / PIXELS_PER_METER);
                shape = polygonShape;
                obstacleRects.add(new Rectangle(rectangle));
            } else if (object instanceof PolygonMapObject) {
                Polygon polygon = ((PolygonMapObject) object).getPolygon();
                float[] tiledVertices = polygon.getVertices();
                float[] vertices = new float[tiledVertices.length];

                // Les sommets du polygone sont locaux au corps ; on convertit pixels en mètres.
                for (int i = 0; i < tiledVertices.length; i++) {
                    vertices[i] = tiledVertices[i] / PIXELS_PER_METER;
                }

                // La position Tiled sert d'origine au polygone dans le monde Box2D.
                bodyDef.position.set(
                        polygon.getX() / PIXELS_PER_METER,
                        polygon.getY() / PIXELS_PER_METER);

                ChainShape chainShape = new ChainShape();
                chainShape.createLoop(vertices);
                shape = chainShape;
                obstaclePolys.add(polygon);
            } else {
                throw new IllegalArgumentException(
                        "Type d'objet Tiled non pris en charge dans 'collision' : "
                                + object.getClass().getSimpleName());
            }

            Body body = world.createBody(bodyDef);
            body.createFixture(shape, 0f);
            body.setUserData(object.getName());
            // Le corps garde sa fixture ; la forme temporaire peut être libérée après sa
            // création.
            shape.dispose();
        }
    }

    /**
     * Prend la position d'apparition dans la couche Tiled "spawn".
     * Accepte un point ou un rectangle, dont le centre est utilisé pour ce dernier.
     * La position retournée est en pixels Tiled.
     */
    public static Vector2 loadSpawnPosition(TiledMap map) {
        MapLayer layer = map.getLayers().get("spawn");
        if (layer == null) {
            throw new IllegalArgumentException("La carte Tiled ne contient pas de couche 'spawn'.");
        }

        for (MapObject object : layer.getObjects()) {
            if (object instanceof RectangleMapObject) {
                Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                return new Vector2(
                        rectangle.x + rectangle.width / 2f,
                        rectangle.y + rectangle.height / 2f);
            }
        }

        throw new IllegalArgumentException("La couche Tiled 'spawn' ne contient aucun point ou rectangle.");
    }

    public static boolean isAreaFree(float x, float y, float w, float h) {
        Rectangle area = new Rectangle(x, y, w, h);
        for (Rectangle obstacle : obstacleRects) {
            if (obstacle.overlaps(area)) {
                return false;
            }
        }

        Vector2 intersection = new Vector2();
        for (Polygon polygon : obstaclePolys) {
            if (!polygon.getBoundingRectangle().overlaps(area)) {
                continue;
            }

            if (polygon.contains(x, y)
                    || polygon.contains(x + w, y)
                    || polygon.contains(x, y + h)
                    || polygon.contains(x + w, y + h)
                    || polygon.contains(x + w / 2f, y + h / 2f)) {
                return false;
            }

            float[] vertices = polygon.getTransformedVertices();
            int vertexCount = vertices.length / 2;
            for (int i = 0; i < vertexCount; i++) {
                float ax = vertices[2 * i];
                float ay = vertices[2 * i + 1];
                float bx = vertices[2 * ((i + 1) % vertexCount)];
                float by = vertices[2 * ((i + 1) % vertexCount) + 1];

                if (area.contains(ax, ay)
                        || Intersector.intersectSegments(ax, ay, bx, by, x, y, x + w, y, intersection)
                        || Intersector.intersectSegments(ax, ay, bx, by, x + w, y, x + w, y + h, intersection)
                        || Intersector.intersectSegments(ax, ay, bx, by, x + w, y + h, x, y + h, intersection)
                        || Intersector.intersectSegments(ax, ay, bx, by, x, y + h, x, y, intersection)) {
                    return false;
                }
            }
        }

        return true;
    }
}
