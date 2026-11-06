
package com.RealmEndSurvivor.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
    
public abstract class GameObject {
    protected float position_x;
    protected float position_y;
    private Integer width;
    private Integer height;
    private boolean onCollision = true;

    public GameObject(float x, float y, Integer width, Integer height) {
        this.width = width;
        this.height = height;
        this.position_x = x;
        this.position_y = y;
    }

    public GameObject(float x, float y, Integer width, Integer height, boolean onCollision) {
        this.width = width;
        this.height = height;
        this.position_x = x;
        this.position_y = y;
        this.onCollision = false;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public float getPosition_x() {
        return position_x;
    }

    public float getPosition_y() {
        return position_y;
    }

    public void render(SpriteBatch batch) {

    }

    public Rectangle getBounds() {
        return new Rectangle(position_x, position_y, width, height);
    }

}
