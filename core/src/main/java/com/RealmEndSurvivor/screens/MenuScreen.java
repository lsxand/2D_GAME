package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.MainGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MenuScreen implements Screen {
    private static final float VIEW_WIDTH = 800f;
    private static final float VIEW_HEIGHT = 450f;
    private static final float BUTTON_WIDTH = 220f;
    private static final float BUTTON_HEIGHT = 100f;

    private final MainGame game;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Texture menuTexture;
    private final Texture startTexture;
    private final Texture startTextureL;
    private final Texture quitTexture;
    private final Texture quitTextureL;
    private final Rectangle startButton;
    private final Rectangle quitButton;
    private final Vector2 touchPoint = new Vector2();

    public MenuScreen(MainGame game) {
        this.game = game;
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        menuTexture = new Texture("ui/menu.png");
        startTexture = new Texture("ui/bouton_commencer.png");
        startTextureL = new Texture("ui/bouton_commencerL.png");
        quitTexture = new Texture("ui/bouton_quitter.png");
        quitTextureL = new Texture("ui/bouton_quitterL.png");
        float buttonX = (VIEW_WIDTH - BUTTON_WIDTH) / 2f;
        startButton = new Rectangle(buttonX, 128f, BUTTON_WIDTH, BUTTON_HEIGHT);
        quitButton = new Rectangle(buttonX, 20f, BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPoint);
            if (startButton.contains(touchPoint)) {
                game.startNewGame();
                dispose();
                return;
            }
            if (quitButton.contains(touchPoint)) {
                Gdx.app.exit();
                return;
            }
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.draw(menuTexture, 220f, 228f, 360f, 202f);
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPoint);

        Texture startButtonTexture = startButton.contains(touchPoint) ? startTextureL : startTexture;
        batch.draw(startButtonTexture, startButton.x, startButton.y,
                startButton.width, startButton.height);

        Texture buttonTexture = quitButton.contains(touchPoint) ? quitTextureL : quitTexture;
        batch.draw(buttonTexture, quitButton.x, quitButton.y,
                quitButton.width, quitButton.height);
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
        batch.dispose();
        menuTexture.dispose();
        startTexture.dispose();
        startTextureL.dispose();
        quitTexture.dispose();
        quitTextureL.dispose();
    }
}
