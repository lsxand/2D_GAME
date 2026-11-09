package com.RealmEndSurvivor.entities.characters;

import java.util.List;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {

    float speed;
    int hp;
    int maxHp;

    public Character(float x, float y, float speed, int maxHp, Integer width, Integer height) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public void move(Vector2 direction, float customSpeed, float delta) {
        // len : calcule la longueur du vecteur (distance)
        // nor : normalise le vecteur direction mais longeur = 1. (évite que le joueur
        // se déplace plus vite en diagonale)



        // METTRE DES LOGS POUR VOIR QUELLE CONDITION DÉCONNE!
        if (direction.len() > 0) {
            direction.nor();

            float newX = position.x + (direction.x * customSpeed * delta);
            if (!collidesAt(newX, position.y)) {
                position.x = newX;
            }
            
            super.updateHitbox();
            
            float newY = position.y + (direction.y * customSpeed * delta);
            if (!collidesAt(newY, position.x)) {
                position.y = newY;
            }
            super.updateHitbox();
            
            // super.position.x += direction.x * customSpeed * delta;
            // super.position.y += direction.y * customSpeed * delta;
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
    public Vector2 getPosition() {
        return super.getPosition();
    }

    @Override
    public float getHitboxHeight() {
        return super.getHitboxHeight();
    }

    @Override
    public float getHitboxWidth() {
        return super.getHitboxWidth();
    }

    @Override
    public CollisionType getCollisionType() {
        return super.getCollisionType();
    }

    @Override
    public void setCollisionType(CollisionType collisionType) {
        super.setCollisionType(collisionType);
    }

}
