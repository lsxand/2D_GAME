package com.RealmEndSurvivor.screens;

import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.entities.characters.enemies.TrashMob;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Shape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * First screen of the application. Displayed after the application is created.
 */
public class GameScreen implements Screen {

    private SpriteBatch batchPlayer;
    private SpriteBatch batchZombie;
    private Player player;
    private Enemy zombie;
    private List<GameObject> gameObjects = new ArrayList<>();
    ShapeRenderer shape = new ShapeRenderer();

    @Override
    public void show() {
        batchPlayer = new SpriteBatch();
        batchZombie = new SpriteBatch();
        World world = new World(new Vector2(0,0), false);
        player = new Player(world, 0f,0f);
        zombie = new TrashMob();
    }

    @Override
    public void render(float delta) {
        // Draw your screen here. "delta" is the time since last render in seconds.
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1);
        player.update(delta);
        batchPlayer.begin();
        player.render(batchPlayer);
        batchPlayer.end();

        batchZombie.begin();
        zombie.render(batchZombie);
        batchZombie.end();

        // add to gameObjects: TEMPORARY!!!
        gameObjects.add(player);
        gameObjects.add(zombie);
        // ******

        for (GameObject object : gameObjects) {

            if (player.collidesWith(object)) {

                switch (object.getCollisionType()) {

                    case ENEMY:
                        player.takeDamage(10);
                        System.out.println("Player life: " + player.getHp());

                        break;

                    case MAP_OBJECT:
                        // Bloquer le déplacement
                        break;
                    case MAP_LIMIT:
                        // Interaction avec l'objet
                        break;
                    case PLAYER:
                        break;
                }
            }
        }

        for (GameObject box : gameObjects) {
            shape.begin(ShapeType.Line);
            shape.setColor(Color.RED);
            shape.rect(box.getPosition().x, box.getPosition().y, box.getHitboxWidth(), box.getHitboxHeight());
            shape.end();
        }

    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height
        // are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a
        // normal size before updating.
        if (width <= 0 || height <= 0)
            return;

        // Resize your screen here. The parameters represent the new window size.
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void hide() {
        // This method is called when another screen replaces this one.
    }

    @Override
    public void dispose() {
        // Destroy screen's assets here.
        batchPlayer.dispose();
        batchPlayer.dispose();
        player.dispose();
    }

}