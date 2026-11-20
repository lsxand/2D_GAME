package com.RealmEndSurvivor.entities.characters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.entities.characters.enemies.TrashMob;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;

public class TrashMobTest {
    private World world;
    private Player player;
    private TrashMob enemy;

    @BeforeAll
    static void initGdx() {
        // Lance libGDX sans fenêtre, une seule fois pour toute la classe
        new HeadlessApplication(new ApplicationAdapter() {
        });
        // Faux OpenGL : les Textures se créent sans rien afficher
        Gdx.gl = Mockito.mock(GL20.class);
        Gdx.gl20 = Gdx.gl;
        Box2D.init(); // charge la partie native (C++) de Box2D
    }

    @BeforeEach
    void setUp() {
        // Gravité nulle : jeu vu de dessus
        world = new World(new Vector2(0, 0), true);
        player = new Player(world, 0, 0);
        enemy = new TrashMob(world, 1000, 0); // loin du joueur
        enemy.setTarget(player); // takeDamage a besoin d'une cible
    }

    @AfterEach
    void tearDown() {
        // Les listes statiques survivent entre les tests : on les vide
        GameObject.allObjectsInstanced.clear();
        Enemy.allEnemyInstancied.clear();
        world.dispose(); // libère la mémoire native de Box2D
    }

    @Test
    void newEnemyHasCorrectStats() {
        assertEquals(40, enemy.getMaxHp());
        assertEquals(enemy.getMaxHp(), enemy.getHp());
        assertEquals(5, enemy.getWeapon().getDamage());
        assertTrue(enemy.isAlive());
    }

    @Test
    void takeDamageReducesHp() {
        enemy.takeDamage(10);
        assertEquals(enemy.getMaxHp() - 10, enemy.getHp());
        assertTrue(enemy.isAlive());
    }

    @Test
    void lethalDamagePlaysThenFinishesDeathAnimation() {
        enemy.takeDamage(enemy.getMaxHp());
        assertFalse(enemy.isAlive());
        
        // 1 s de jeu : plus long que l'animation de mort
        for (int i = 0; i < 10; i++) {
            enemy.update(player, 0.1f);
        }
        assertTrue(enemy.isDeathAnimationFinished());
    }
}
