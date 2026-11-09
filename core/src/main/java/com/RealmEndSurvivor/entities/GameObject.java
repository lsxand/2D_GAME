
package com.RealmEndSurvivor.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class GameObject {

    protected Vector2 position;
    Rectangle hitbox;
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
}
