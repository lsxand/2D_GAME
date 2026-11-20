package com.RealmEndSurvivor.weapons;

// Arme du joueur : dégâts élevés et cooldown court
public class Sword extends Weapon {

    private static final String NAME = "Épée";
    private static final int DAMAGE = 20;
    private static final float COOLDOWN = 0.5f;
    private static final float RANGE = 50f;

    public Sword() {
        super(NAME, DAMAGE, COOLDOWN, RANGE);
    }
}