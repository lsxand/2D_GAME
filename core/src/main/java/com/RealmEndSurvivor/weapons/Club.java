package com.RealmEndSurvivor.weapons;

public class Club extends Weapon {
    private static final String NAME = "Massue";
    private static final float COOLDOWN = 1f;
    private static final float RANGE = 80f;

    public Club(Integer DAMAGE) {
        super(NAME, DAMAGE, COOLDOWN, RANGE);
    }

}
