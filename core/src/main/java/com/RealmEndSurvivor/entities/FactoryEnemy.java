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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Fabrique les ennemis d'une vague et choisit où les faire apparaître :
 * sur une zone libre de la carte, loin du joueur et sans chevaucher un autre ennemi.
 */
public final class FactoryEnemy {

    // Distance minimale entre le joueur et un ennemi qui apparaît, en pixels
    private static final float MIN_DIST_PLAYER = 100f;
    // Nombre d'essais de position avant d'abandonner l'apparition d'un ennemi
    private static final int MAX_SPAWN_ATTEMPTS = 50;

    private final World world;
    private final Player player;

    public FactoryEnemy(World world, Player player) {
        this.world = world;
        this.player = player;
    }

    /**
     * Crée les ennemis de la vague donnée :
     * un boss toutes les 5 vagues, puis des TrashMob et des Tank
     * dont le nombre augmente avec le numéro de vague (avec une part d'aléatoire).
     */
    public List<Enemy> setWaveMonsters(Integer wave) {
        List<Enemy> monsters = new ArrayList<>();

        if ((wave % 5) == 0) {
            Vector2 spawn = findSpawn(15, 45, monsters);
            if (spawn != null) {
                monsters.add(new BossEnemy(world, MathUtils.floor(spawn.x), MathUtils.floor(spawn.y)));
            }
        }


        for (int i = 0; i < (wave * (Math.random() * 10)); i++) {
            Vector2 spawn = findSpawn(30, 50, monsters);
            if (spawn != null) {
                monsters.add(new TrashMob(world, MathUtils.floor(spawn.x), MathUtils.floor(spawn.y)));
            }
        }

        for (int i = 0; i < (wave * (Math.random() * 10) / 2); i++) {
            Vector2 spawn = findSpawn(15, 45, monsters);
            if (spawn != null) {
                monsters.add(new TankEnemy(world, MathUtils.floor(spawn.x), MathUtils.floor(spawn.y)));
            }
        }

        return monsters;
    }

    /**
     * Tire des positions au hasard jusqu'à en trouver une valide.
     *
     * @return la position trouvée, ou null si aucune après MAX_SPAWN_ATTEMPTS essais
     */
    private Vector2 findSpawn(int width, int height, List<Enemy> alreadySpawned) {
        for (int tries = 0; tries < MAX_SPAWN_ATTEMPTS; tries++) {
            float x = MathUtils.random(0f, GameScreen.WORLD_WIDTH - width);
            float y = MathUtils.random(0f, GameScreen.WORLD_HEIGHT - height);
            Rectangle candidate = new Rectangle(x, y, width, height);

            if (!B2DWorldCreator.isAreaFree(x, y, width, height)
                    || !isFarEnoughFromPlayer(candidate)
                    || overlapsSpawnedEnemy(candidate, alreadySpawned)) {
                continue;
            }

            return new Vector2(x, y);
        }

        return null;
    }

    // Compare la distance entre le centre de la zone et le centre du joueur
    private boolean isFarEnoughFromPlayer(Rectangle candidate) {
        float candidateCenterX = candidate.x + candidate.width / 2f;
        float candidateCenterY = candidate.y + candidate.height / 2f;
        float playerCenterX = player.getPosition().x + player.getHitboxWidth() / 2f;
        float playerCenterY = player.getPosition().y + player.getHitboxHeight() / 2f;

        return Vector2.dst(candidateCenterX, candidateCenterY, playerCenterX, playerCenterY) > MIN_DIST_PLAYER;
    }

    // Évite que deux ennemis de la même vague apparaissent l'un sur l'autre
    private boolean overlapsSpawnedEnemy(Rectangle candidate, List<Enemy> alreadySpawned) {
        for (Enemy enemy : alreadySpawned) {
            if (enemy.getHitbox().overlaps(candidate)) {
                return true;
            }
        }
        return false;
    }
}
