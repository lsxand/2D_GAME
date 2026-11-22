package com.RealmEndSurvivor.weapons;

// Arme de corps à corps des ennemis : les dégâts dépendent du type d'ennemi
public class Fists extends Weapon{

    private static final String NAME = "Poings";
    private static final float COOLDOWN = 1f;
    private static final float RANGE = 50f;

    public Fists(Integer DAMAGE) {
        super(NAME, DAMAGE, COOLDOWN, RANGE);
    }
}   

