package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.entities.GameObject;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {
    
    protected float speed;
    protected int health;
    protected int maxHealth;

    public Character(float x, float y, float speed, int maxHealth) {
        super(x, y);
        this.speed = speed;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    @Override 
    public void move(Vector2 direction, float delta) {
        if direction.len() > 0) {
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
        
    }
}
