package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.world.GameMap;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;

/** First screen of the application. Displayed after the application is created. */
public class GameScreen implements Screen {
    private GameMap gameMap;
    private OrthographicCamera camera;

    @Override
    public void show() {
        gameMap = new GameMap();
        camera = new OrthographicCamera();
        updateCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        gameMap.render(camera);
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if (width <= 0 || height <= 0 || gameMap == null) return;
        updateCamera(width, height);

        // Resize your screen here. The parameters represent the new window size.
    }

    private void updateCamera(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.position.set(gameMap.getWidth() / 2f, gameMap.getHeight() / 2f, 0f);
        camera.zoom = Math.max(gameMap.getWidth() / (float) width, gameMap.getHeight() / (float) height);
        camera.update();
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
        if (gameMap != null) {
            gameMap.dispose();
        }
    }
}