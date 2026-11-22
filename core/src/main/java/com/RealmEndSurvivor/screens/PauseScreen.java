package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.MainGame;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Écran de pause : affiche le jeu figé et flouté en fond,
 * avec un bouton Reprendre et un bouton Quitter.
 */
public class PauseScreen implements Screen{

    private final MainGame game;
    private final Screen gameScreen;

    private SpriteBatch batch;
    private OrthographicCamera camera;

    private Rectangle resumeButton;
    private Rectangle restartButton;
    private Rectangle quitButton;

    private Vector3 touchPoint;
    private ShapeRenderer shapeRenderer;
    // Image réduite du jeu, utilisée comme fond flouté
    private FrameBuffer blurBuffer;
    private TextureRegion blurRegion;

    private Texture resumeTexture;
    private Texture resumeTextureL;
    private Texture restartTexture;
    private Texture restartTextureL;
    private Texture quitTexture;
    private Texture quitTextureL;
    private Texture pauseTexture;

    public PauseScreen(MainGame game, Screen gamScreen){
        this.game = game;
        this.gameScreen = gamScreen;

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);

        pauseTexture = new Texture("ui/pause.png");
        resumeTexture = new Texture("ui/bouton_reprendre.png");
        resumeTextureL = new Texture("ui/bouton_reprendreL.png");
        restartTexture = new Texture("ui/bouton_recommencer.png");
        restartTextureL = new Texture("ui/bouton_recommencerL.png");
        quitTextureL = new Texture("ui/bouton_quitterL.png");
        quitTexture = new Texture("ui/bouton_quitter.png");

        touchPoint = new Vector3();

        resumeButton = new Rectangle(300, 220, 200, 70);
        restartButton = new Rectangle(300, 150, 200, 70);
        quitButton = new Rectangle(300, 80, 200, 80);
    }

    /**
     * Fait une capture de l'écran de jeu et la réduit 6 fois.
     * Une fois réagrandie avec un filtre linéaire, l'image paraît floue.
     * À appeler juste avant d'afficher la pause.
     */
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
        // Le FrameBuffer est stocké à l'envers : on le retourne verticalement
        blurRegion.flip(false, true);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(gameScreen);
            return;
        }

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(touchPoint);

        boolean resumeHovered = resumeButton.contains(touchPoint.x, touchPoint.y);
        boolean restartHovered = restartButton.contains(touchPoint.x, touchPoint.y);
        boolean quitHovered = quitButton.contains(touchPoint.x, touchPoint.y);

        // 1. Gestion des clics / touches
        if (Gdx.input.justTouched()) {
            // Convertir les coordonnées du clic en coordonnées du monde/caméra
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPoint);

            // Vérifier si on clique sur "Reprendre"
            if (resumeButton.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(gameScreen); // Retour au jeu
                return;
            }

            if (restartButton.contains(touchPoint.x, touchPoint.y)) {
                game.startNewGame();
                dispose();
                return;
            }

            // Vérifier si on clique sur "Quitter"
            if (quitButton.contains(touchPoint.x, touchPoint.y)) {
                Gdx.app.exit(); // Quitter l'application
                return;
            }
        }

        // 2. Fond : capture floutée du jeu
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(blurRegion, 0, 0, 800, 480);
        batch.end();

        // 3. Voile noir semi-transparent pour faire ressortir l'interface
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.4f);
        shapeRenderer.rect(0, 0, 800, 480);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        batch.draw(pauseTexture, 250, 270, 300, 200);

        if (resumeHovered) {
            batch.draw(resumeTextureL,
                resumeButton.x, resumeButton.y,
                resumeButton.width, resumeButton.height);
        } else {
            batch.draw(resumeTexture,
                resumeButton.x, resumeButton.y,
                resumeButton.width, resumeButton.height);
        }

        if (restartHovered) {
            batch.draw(restartTextureL,
                restartButton.x, restartButton.y,
                restartButton.width, restartButton.height);
        } else {
            batch.draw(restartTexture,
                restartButton.x, restartButton.y,
                restartButton.width, restartButton.height);
        }

        if (quitHovered) {
            batch.draw(quitTextureL,
                quitButton.x, quitButton.y,
                quitButton.width, quitButton.height);
        } else {
            batch.draw(quitTexture,
                quitButton.x, quitButton.y,
                quitButton.width, quitButton.height);
        }

        batch.setColor(1f, 1f, 1f, 1f);
        batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) { camera.update(); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        pauseTexture.dispose();
        resumeTexture.dispose();
        resumeTextureL.dispose();
        restartTexture.dispose();
        restartTextureL.dispose();
        quitTexture.dispose();
        quitTextureL.dispose();
    }
}