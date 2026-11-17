package com.RealmEndSurvivor.weapons;

public class Fists extends Weapon{

    private static final String NAME = "Poings";
    private static final int DAMAGE = 5;
    private static final float COOLDOWN = 1f;
    private static final float RANGE = 50f;

    public Fists() {
        super(NAME, DAMAGE, COOLDOWN, RANGE);
    }
}   

