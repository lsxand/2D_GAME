package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {

    protected float speed;
    protected int hp;
    protected int maxHp;

    public Character(float x, float y, float speed, int maxHp, Integer width, Integer height) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }
²
    public void move(Vector2 targetDirection, float delta) {
        if (targetDirection.len() > 0) {
            targetDirection.nor();
            super.getPostion().x += targetDirection.x * speed * delta;
            super.getPostion().y += targetDirection.y * speed * delta;
        }
    }

    public float getSpeed() {
        return speed;
    }

    public void takeDamage(int amount) {

        this.hp -= amount;
        if (this.hp < 0) {
            this.hp = 0;
        }
    }

    public void heal(int amount) {
        this.hp += amount;
        if (this.hp > this.maxHp) {
            this.hp = this.maxHp;
        }
    }

    protected abstract void attack();

    public boolean isAlive() {
        if (hp <= 0) {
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
    public Vector2 getPostion() {
        return super.getPostion();
    }
}

