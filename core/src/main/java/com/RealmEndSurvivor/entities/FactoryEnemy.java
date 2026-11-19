package com.RealmEndSurvivor.entities;

import java.util.ArrayList;
import java.util.List;

import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.entities.characters.enemies.BossEnemy;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.entities.characters.enemies.TankEnemy;
import com.RealmEndSurvivor.entities.characters.enemies.TrashMob;
import com.RealmEndSurvivor.screens.GameScreen;
import com.RealmEndSurvivor.world.B2DWorldCreator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

public final class FactoryEnemy {

    private World world;
    private Player player;
    private float MIN_DIST_PLAYER = 100f;

    public FactoryEnemy(World world, Player player) {
        this.world = world;
        this.player = player;
    }

    public List<Enemy> setWaveMonsters(Integer wave) {
        List<Enemy> monsters = new ArrayList<>();
        if ((wave % 5) == 0) {
            monsters.add(new BossEnemy(world));
        }
        for (int i = 0; i < (wave * (Math.random() * 10)); i++) {
            Enemy trashMob = new TrashMob(world);
            Vector2 spawn = findSpawn((int) trashMob.getHitboxWidth(), (int) trashMob.getHitboxHeight());
            if (spawn == null) {
                continue;
            }
            monsters.add(trashMob);
        }
        for (int i = 0; i < (wave * (Math.random() * 10) / 2); i++) {
            Enemy tank =new TankEnemy(world);
            Vector2 spawn = findSpawn((int) tank.getHitboxWidth(), (int) tank.getHitboxHeight());
            if (spawn == null) {
                continue;
            }
            monsters.add(tank);
        }
        return monsters;
    }

    private Vector2 findSpawn(int w, int h) {
        for (int tries = 0; tries < 50; tries++) {
            float x = MathUtils.random(0, GameScreen.WORLD_WIDTH - w);
            float y = MathUtils.random(0, GameScreen.WORLD_HEIGHT - h);
            if (B2DWorldCreator.isAreaFree(x, y, w, h)
                    && Vector2.dst(x, y, player.getPosition().x, player.getPosition().y) > MIN_DIST_PLAYER) {
                return new Vector2(x, y);
            }
        }
        return null; // aucune place trouvée : on ne fait pas spawner cet ennemi
    }

}
