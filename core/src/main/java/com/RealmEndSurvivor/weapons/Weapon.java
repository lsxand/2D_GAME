package com.RealmEndSurvivor.weapons;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.RealmEndSurvivor.entities.characters.Character;

public abstract class Weapon {

    // *** ATTRIBUTES ***
    private final String name;
    private final int damage;
    private final float attackCooldown;
    private final float range;
    private float attackTimer;
    private final Rectangle damageArea = new Rectangle();
    private final Vector2 offset = new Vector2();

    // *** Constructor ***
    protected Weapon(String name, int damage, float cooldown, float range) {
        this.name = name;
        this.damage = damage;
        this.attackCooldown = cooldown;
        this.range = range;
    }

    private void placeDamageArea(Character character, Vector2 direction){
        offset.set(direction).nor().scl(range);
        float centerX = character.getPosition().x + character.getHitboxWidth()/2f + offset.x;
        float centerY = character.getPosition().y + character.getHitboxHeight()/2f + offset.y;
        float size = range;
        damageArea.set(centerX - size/2f, centerY - size/2f, size, size);
    }

    public void updateCooldown(float delta) {
        if (this.attackTimer > 0f) {
            this.attackTimer -= delta;
        }
    }

    public boolean canAttack() {
        return attackTimer <= 0;
    }

    public void startAttackCooldown() {
        attackTimer = attackCooldown;
    }

    // *** GETTERS ***
    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public float getCooldown() {
        return attackCooldown;
    }

    public float getRange() {
        return range;
    }
}
