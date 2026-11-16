package com.RealmEndSurvivor.weapons;

public abstract class Weapon {

    // *** ATTRIBUTES ***
    private final String name;
    private final int damage;
    private final float attackCooldown;
    private final float range;
    private float attackTimer;

    // *** Constructor ***
    protected Weapon(String name, int damage, float cooldown, float range) {
        this.name = name;
        this.damage = damage;
        this.attackCooldown = cooldown;
        this.range = range;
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
