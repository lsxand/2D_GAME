
package com.RealmEndSurvivor.entities;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class GameObject {

    public static final List<GameObject> allObjectsInstanced = new ArrayList<>();

    public enum CollisionType {
        PLAYER,
        ENEMY,
        MAP_OBJECT,
        MAP_LIMIT
    }

    protected Vector2 position;
    protected Rectangle hitbox = null;
    private CollisionType collisionType;
    private boolean onCollision = true;

    public GameObject(float x, float y, Integer width, Integer height) {
        this.position = new Vector2(x, y);
        this.hitbox = new Rectangle(position.x, position.y, width, height);
        allObjectsInstanced.add(this);
        updateHitbox();

    }

    public GameObject(float x, float y, Integer width, Integer height, boolean onCollision) {
        this.position = new Vector2(x, y);
        this.onCollision = false;
        allObjectsInstanced.add(this);
        updateHitbox();
    }

    public Vector2 getPosition() {
        return position;
    }

    public abstract void render(SpriteBatch batch);

    public void updateHitbox() {
        hitbox.setPosition(position.x, position.y);
    }

    public float getHitboxWidth() {
        return hitbox.getWidth();
    }

    public float getHitboxHeight() {
        return hitbox.getHeight();
    }

    public boolean collidesWith(GameObject other) {
        return this.onCollision
                && other.onCollision
                && this.hitbox.overlaps(other.hitbox);
    }

    public boolean collidesAt(float x, float y) {
        Rectangle futureHitbox = new Rectangle(
                x,
                y,
                hitbox.width,
                hitbox.height);
        for (GameObject object : allObjectsInstanced) {
            if (object == this || !object.onCollision) {
                continue;
            }

            if (futureHitbox.overlaps(object.hitbox)) {
                return true;
            }
        }
        return false;
    }

    public CollisionType getCollisionType() {
        return collisionType;
    }

    public void setCollisionType(CollisionType collisionType) {
        this.collisionType = collisionType;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    protected void setCollision(boolean onCollision) {
        this.onCollision = onCollision;
    }
}