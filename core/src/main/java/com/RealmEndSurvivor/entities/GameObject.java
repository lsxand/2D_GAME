
package com.RealmEndSurvivor.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class GameObject {
    protected Vector2 postion;
    private Integer width;
    private Integer height;
    private boolean onCollision = true;

    public GameObject(float x, float y, Integer width, Integer height) {
        this.width = width;
        this.height = height;
        this.postion = new Vector2(x, y);
    }

    public GameObject(float x, float y, Integer width, Integer height, boolean onCollision) {
        this.width = width;
        this.height = height;
        this.postion = new Vector2(x, y);
        this.onCollision = false;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public Vector2 getPostion() {
        return postion;
    }

    public void render(SpriteBatch batch) {

    }

    public Rectangle getBounds() {
        return new Rectangle(postion.x, postion.y, width, height);
    }

}
