package com.RealmEndSurvivor.entities.characters;

import com.badlogic.gdx.math.Vector2;

// méthode move écrite dans Character dont hérite Player et Enemies 
// interface utile (polymorphisme) car nécessaire pour tout éléments qui se déplace : projectiles...

// Vector2 : vecteur géométrique en 2D (x, y)
public interface Movable {
    public void move(Vector2 direction, float speed, float delta);
}