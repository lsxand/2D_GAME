
package com.RealmEndSurvivor.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class GameObject {

    public enum CollisionType {
        PLAYER,
        ENEMY,
        MAP_OBJECT,
        MAP_LIMIT
    }

    protected Vector2 position;
    Rectangle hitbox;
    CollisionType collisionType;
    boolean onCollision = true;

    public GameObject(float x, float y, Integer width, Integer height) {
        this.position = new Vector2(x, y);
        this.hitbox = new Rectangle(position.x, position.y, width, height);
    }

    public GameObject(float x, float y, Integer width, Integer height, boolean onCollision) {
        this.position = new Vector2(x, y);
        this.onCollision = false;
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

    public CollisionType getCollisionType() {
        return collisionType;
    }

    public void setCollisionType(CollisionType collisionType) {
        this.collisionType = collisionType;
    }
    
}
