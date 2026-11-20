package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.MainGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MenuScreen implements Screen {
    private static final float VIEW_WIDTH = 800f;
    private static final float VIEW_HEIGHT = 450f;

    private final MainGame game;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Texture quitTexture;
    private final Texture quitTextureL;
    private final Rectangle quitButton;
    private final Vector2 touchPoint = new Vector2();

    public MenuScreen(MainGame game) {
        this.game = game;
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        quitTexture = new Texture("ui/bouton_quitter.png");
        quitTextureL = new Texture("ui/bouton_quitterL.png");
        quitButton = new Rectangle(VIEW_WIDTH - 135f, 35f, 100f, 100f);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.justTouched()) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPoint);
            if (quitButton.contains(touchPoint)) {
                Gdx.app.exit();
                return;
            }
            game.startNewGame();
            dispose();
            return;
        }

        Gdx.gl.glClearColor(0.08f, 0.06f, 0.05f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.draw(batch, "MENU PRINCIPAL", 330f, 270f);
        font.draw(batch, "Commencer", 305f, 205f);
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(touchPoint);

        // Button Quit
        // Texture buttonTexture = quitButton.contains(touchPoint) ? quitTextureL : quitTexture;
        // batch.draw(buttonTexture, quitButton.x, quitButton.y,
        //         quitButton.width, quitButton.height);
        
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
        font.dispose();
        quitTexture.dispose();
        quitTextureL.dispose();
    }
}
