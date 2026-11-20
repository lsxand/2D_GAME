package com.RealmEndSurvivor.entities;

import java.util.Collections;
import java.util.List;

import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Gère l'enchaînement des vagues d'ennemis.
 * COOLDOWN : on attend avant la prochaine vague.
 * FIGHTING : une vague est en cours, on attend que tous les ennemis soient morts.
 */
public class Wave {
    private enum State { COOLDOWN, FIGHTING }

    private static final float TIME_BETWEEN_WAVES = 10f;

    private final FactoryEnemy factory;
    private int waveNumber = 0;
    private float timer = 3f;            // délai avant la 1re vague
    private State state = State.COOLDOWN;

    public Wave(World world, Player player) {
        this.factory = new FactoryEnemy(world, player);
    }

    /** Renvoie les ennemis à faire apparaître (souvent une liste vide). */
    public List<Enemy> update(float delta, boolean noEnemyLeft) {
        switch (state) {
            case FIGHTING:
                if (noEnemyLeft) {
                    state = State.COOLDOWN;
                    timer = TIME_BETWEEN_WAVES;
                }
                break;
            case COOLDOWN:
                timer -= delta;
                if (timer <= 0f) {
                    state = State.FIGHTING;
                    waveNumber++;
                    return factory.setWaveMonsters(waveNumber);
                }
                break;
        }
        return Collections.emptyList();
    }

    public int getWaveNumber() {
        return waveNumber;
    }

    public float getTimer() {
        return timer;
    }
}