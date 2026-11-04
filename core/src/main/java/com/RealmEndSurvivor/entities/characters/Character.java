package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {
    
    protected float speed;
    protected int health;
    protected int maxHealth;

    public Character(float x, float y, float speed, int maxHealth, Integer width, Integer height) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public void move(Vector2 direction, float delta) {
        if (direction.len() > 0) {
            direction.nor();
            x += direction.x * speed * delta;
            y += direction.y * speed * delta;
        }
    }

    @Override
    public float getSpeed() {
        return speed;
    }

    public void takeDamage(int amount){

    }

    public void heal(int amount){

    }

    public void attack(){

    }

    public boolean isAlive(){

        return true;
    }
}
