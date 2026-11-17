package com.RealmEndSurvivor.entities;

import java.util.ArrayList;
import java.util.List;

// import com.RealmEndSurvivor.entities.characters.enemies.BossEnemy;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.entities.characters.enemies.TankEnemy;
import com.RealmEndSurvivor.entities.characters.enemies.TrashMob;
import com.badlogic.gdx.physics.box2d.World;

public final class FactoryEnemy {

    private World world;
    private static Integer wave = 1;

    public FactoryEnemy(World world) {
        this.world = world;
    }

    public void newWave() {
        wave++;
        setWaveMonsters();
    }

    public static Integer getWave() {
        return wave;
    }

    public List<Enemy> setWaveMonsters() {
        List<Enemy> monsters = new ArrayList<>();
        if ((wave % 5) == 0) {
            // monsters.add(new BossEnemy(world));
        }
        for (int i = 0; i < (wave * (Math.random() * 10)); i++) {
            monsters.add(new TrashMob(world));
        }

        for (int i = 0; i < (wave * (Math.random() * 10) / 2); i++) {
            monsters.add(new TankEnemy(world));
        }
        return monsters;
    }

}


/**
 * Wave logic
 * 
 *  if player !isAlive() -> return;
 *  if allMonster in map !isAlive() -> newWave();
 * 
 * 
 */