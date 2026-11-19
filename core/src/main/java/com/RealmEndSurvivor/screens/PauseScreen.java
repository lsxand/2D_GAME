package com.RealmEndSurvivor.screens;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class PauseScreen implements Screen{

    private final Game game;
    private final Screen gameScreen;

    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private Rectangle resumeButton;
    private Rectangle quitButton;

    private Vector3 touchPoint;
    ShapeRenderer shapeRenderer = new ShapeRenderer();

    public PauseScreen(Game game, Screen gamScreen){
        this.game = game;
        this.gameScreen = gamScreen;

        batch = new SpriteBatch();
        font = new BitmapFont();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);

        touchPoint = new Vector3();

        // Initialisation de la position et taille des boutons (X, Y, Largeur, Hauteur)
        // Coordonnées centrées par exemple (pour un écran de 800x480)
        resumeButton = new Rectangle(300, 260, 200, 50);
        quitButton = new Rectangle(300, 180, 200, 50);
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
            if (resumeButton.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(gameScreen); // Retour au jeu
                return;
            }

            // Vérifier si on clique sur "Quitter"
            if (quitButton.contains(touchPoint.x, touchPoint.y)) {
                Gdx.app.exit(); // Quitter l'application
                return;
            }
        }

        // 2. Nettoyage de l'écran
        Gdx.gl.glClearColor(0, 0, 0, 0.5f); // Fond noir semi-transparent
        Gdx.gl.glClear(GL20.GL_TEXTURE0); //changer la valeur pour le fond !!

        // 3. Rendu du texte et des boutons
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        
        // Titre du menu pause
        font.draw(batch, "PAUSE", 370, 360);

        // Texte des boutons (vous pouvez dessiner des rectangles graphiques derrière si besoin)
        font.draw(batch, "Reprendre", resumeButton.x + 60, resumeButton.y + 30);
        font.draw(batch, "Quitter", quitButton.x + 75, quitButton.y + 30);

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
    }
}