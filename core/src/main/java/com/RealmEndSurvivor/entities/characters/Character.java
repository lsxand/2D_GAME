package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.weapons.Weapon;
import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.math.Vector2;
import java.util.Objects;

public abstract class Character extends GameObject implements Movable {

    private float speed;
    private int hp;
    private int maxHp;
    private Weapon weapon;
    private float InvincibilityCooldown = 0.56f;
    private float InvincibilityTimer = 0f;

    public Character(float x, float y, float speed, int maxHp, Integer width, Integer height, Weapon weapon) {
        super(x, y, width, height);
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.weapon = Objects.requireNonNull(weapon, "weapon can't be null");
    }

    protected boolean attack(Vector2 direction){
        if (!isAlive()) {
            return false;
        }
        return weapon.attack(this, direction);
    }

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

        if (!isAlive() || isInvicible()) {
            return;
        }
        InvincibilityTimer = InvincibilityCooldown;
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

    public Weapon getWeapon() {
        return weapon;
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
        this.weapon.updateCooldown(delta);
        if (this.InvincibilityTimer > 0f) {
            this.InvincibilityTimer -= delta;
        }
    }

    public boolean isInvicible() {
        return InvincibilityTimer > 0;
    }
}