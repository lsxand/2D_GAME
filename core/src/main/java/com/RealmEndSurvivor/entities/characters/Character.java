package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {
    
    protected float speed;
    protected int hp;
    protected int maxHp;

    public Character(float x, float y, float speed, int hp, int maxHp, Integer width, Integer height) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public void move(Vector2 direction, float delta) {
        // len : calcule la longueur du vecteur (distance)
        // nor : normalise le vecteur direction mais longeur = 1. (évite que le joueur se déplace plus vite en diagonale)
        if (direction.len() > 0) {
            direction.nor();
            super.position_x += direction.x * speed * delta;
            super.position_y += direction.y * speed * delta;
        }
    }

    public float getSpeed() {
        return speed;
    }

    public void takeDamage(int amount){

        this.hp -= amount;
        if (this.hp < 0){
            this.hp = 0;
        }
    }

    public void heal(int amount){
        this.hp += amount;
        if (this.hp > this.maxHp){
            this.hp = this.maxHp;
        }
    }

    public abstract void attack();

    public boolean isAlive(){
        if (hp <= 0){
            return false;
        }
        return true;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    @Override 
    public float getPosition_x() {
        return super.getPosition_x();
    }

    @Override
    public float getPosition_y() {
        return super.getPosition_y();
    }
    
}
