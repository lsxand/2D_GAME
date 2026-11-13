package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;

public abstract class Character extends GameObject implements Movable {

    private float speed;
    private int hp;
    private int maxHp;
    private float attackCooldown = 1f;
    private float attackTimer = 1f;
    private float InvincibilityCooldown = 1f;
    private float InvincibilityTimer = 1f;

    public Character(float x, float y, float speed, int maxHp, Integer width, Integer height) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    protected abstract void attack(Character character);

    @Override
    public void move(Vector2 direction, float customSpeed, float delta) {
        // len : calcule la longueur du vecteur (distance)
        // nor : normalise le vecteur direction mais longeur = 1. (évite que le joueur
        // se déplace plus vite en diagonale)
        if (direction.len() > 0) {
            direction.nor();

            float newX = position.x + (direction.x * customSpeed * delta);
            float newY = position.y + (direction.y * customSpeed * delta);

            if (!collidesAt(newX, newY)) {
                position.x = newX;
                position.y = newY;
            }

            super.updateHitbox();
        }
    }

    public float getSpeed() {
        return speed;
    }

    public void takeDamage(int amount) {

        if (!isAlive() | isInvicible()) {
            return;
        }
        InvincibilityCooldown = InvincibilityTimer;
        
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

    public boolean isAlive() {
        return hp > 0;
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

    public void updateFightTimer(float delta) {
        if (this.attackTimer > 0f) {
            this.attackTimer -= delta;
        } else if (this.attackTimer <= 0f) {
            this.attackTimer = 1f;
        }

        if (this.InvincibilityTimer > 0f) {
            this.InvincibilityTimer -= delta;
        } else if (this.InvincibilityTimer <= 0f) {
            this.InvincibilityTimer = 1f;
        }
    }

    public boolean canAttack() {
        return attackTimer <= 0;
    }

    public void startAttackCooldown() {
        attackTimer = attackCooldown;
    }

    public boolean isInvicible() {
        return InvincibilityTimer > 0;
    }
}