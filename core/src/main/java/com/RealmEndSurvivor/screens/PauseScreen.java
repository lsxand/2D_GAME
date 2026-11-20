package com.RealmEndSurvivor.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

public class PauseScreen implements Screen{

    private final Game game;
    private final Screen gameScreen;

    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private static final Rectangle RESUME_BUTTON = new Rectangle(300, 260, 200, 50);
    private static final Rectangle QUIT_BUTTON = new Rectangle(300, 180, 200, 50);

    private Vector3 touchPoint;
    private ShapeRenderer shapeRenderer;
    private FrameBuffer blurBuffer;
    private TextureRegion blurRegion;

    public PauseScreen(Game game, Screen gamScreen){
        this.game = game;
        this.gameScreen = gamScreen;

        batch = new SpriteBatch();
        font = new BitmapFont();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);

        touchPoint = new Vector3();

    }

    static boolean isResumeButtonAt(float x, float y) {
        return RESUME_BUTTON.contains(x, y);
    }

    static boolean isQuitButtonAt(float x, float y) {
        return QUIT_BUTTON.contains(x, y);
    }

    public void captureBlur() {
        if (blurBuffer != null) {
            blurBuffer.dispose();
        }

        TextureRegion screenshot = ScreenUtils.getFrameBufferTexture();
        screenshot.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        int width = Math.max(1, Gdx.graphics.getWidth() / 6);
        int height = Math.max(1, Gdx.graphics.getHeight() / 6);
        blurBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);

        SpriteBatch captureBatch = new SpriteBatch();
        captureBatch.getProjectionMatrix().setToOrtho2D(0, 0, width, height);

        blurBuffer.begin();
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        captureBatch.begin();
        captureBatch.draw(screenshot, 0, 0, width, height);
        captureBatch.end();
        blurBuffer.end();

        captureBatch.dispose();
        screenshot.getTexture().dispose();

        Texture blurTexture = blurBuffer.getColorBufferTexture();
        blurTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        blurRegion = new TextureRegion(blurTexture);
        blurRegion.flip(false, true);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(gameScreen);
            return;
        }

        // 1. Gestion des clics / touches
        if (Gdx.input.justTouched()) {
            // Convertir les coordonnées du clic en coordonnées du monde/caméra
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPoint);

            // Vérifier si on clique sur "Reprendre"
            if (isResumeButtonAt(touchPoint.x, touchPoint.y)) {
                game.setScreen(gameScreen); // Retour au jeu
                return;
            }

            // Vérifier si on clique sur "Quitter"
            if (isQuitButtonAt(touchPoint.x, touchPoint.y)) {
                Gdx.app.exit(); // Quitter l'application
                return;
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(blurRegion, 0, 0, 800, 480);
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.4f);
        shapeRenderer.rect(0, 0, 800, 480);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        
        // Titre du menu pause
        font.draw(batch, "PAUSE", 370, 360);

        // Texte des boutons (vous pouvez dessiner des rectangles graphiques derrière si besoin)
        font.draw(batch, "Reprendre", RESUME_BUTTON.x + 60, RESUME_BUTTON.y + 30);
        font.draw(batch, "Quitter", QUIT_BUTTON.x + 75, QUIT_BUTTON.y + 30);

        batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) { camera.update(); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        if (blurBuffer != null) {
            blurBuffer.dispose();
        }
    }
}