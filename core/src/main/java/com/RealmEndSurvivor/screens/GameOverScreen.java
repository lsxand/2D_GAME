package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.MainGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameOverScreen implements Screen {
    private static final float VIEW_WIDTH = 800f;
    private static final float VIEW_HEIGHT = 450f;
    private static final float BUTTON_SIZE = 100f;
    private static final float GAME_OVER_WIDTH = 600f;
    private static final float GAME_OVER_HEIGHT = 337.5f;

    private final MainGame game;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Texture backgroundTexture;
    private final Texture returnMenuTexture;
    private final Texture returnMenuTextureL;
    private final Rectangle returnMenuButton;
    private final Vector2 touchPoint = new Vector2();

    public GameOverScreen(MainGame game) {
        this.game = game;
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        backgroundTexture = new Texture("ui/gameOver.png");
        returnMenuTexture = new Texture("ui/returnMenu.png");
        returnMenuTextureL = new Texture("ui/returnMenuL.png");
        returnMenuButton = new Rectangle(35f,35f,BUTTON_SIZE, BUTTON_SIZE);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPoint);
            if (returnMenuButton.contains(touchPoint)) {
                game.setScreen(new MenuScreen(game));
                dispose();
                return;
            }
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(backgroundTexture,
                (VIEW_WIDTH - GAME_OVER_WIDTH) / 2f,
                (VIEW_HEIGHT - GAME_OVER_HEIGHT) / 2f,
                GAME_OVER_WIDTH, GAME_OVER_HEIGHT);

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPoint);
        Texture buttonTexture = returnMenuButton.contains(touchPoint)
                ? returnMenuTextureL
                : returnMenuTexture;
        batch.draw(buttonTexture, returnMenuButton.x, returnMenuButton.y,
                returnMenuButton.width, returnMenuButton.height);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        backgroundTexture.dispose();
        returnMenuTexture.dispose();
        returnMenuTextureL.dispose();
        batch.dispose();
    }
}
