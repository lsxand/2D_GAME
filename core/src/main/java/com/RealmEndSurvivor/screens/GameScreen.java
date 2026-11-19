package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.characters.enemies.Enemy;
import com.RealmEndSurvivor.world.GameMap;
import com.RealmEndSurvivor.world.GameWorld;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.physics.box2d.Box2DDebugRenderer;
import com.RealmEndSurvivor.entities.characters.Character;


/**
 * First screen of the application. Displayed after the application is created.
 */
public class GameScreen implements Screen {

    private final Game game;
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private GameMap gameMap;
    private GameWorld gameWorld;
    private GameHud gameHud;
    private PauseScreen pauseScreen;

    private Box2DDebugRenderer debugRenderer;

    // Définition des dimensions du monde (4x 1080p en configuration 2x2)
    private static final float WORLD_WIDTH = 3840f;
    private static final float WORLD_HEIGHT = 2160f;

    // Dimensions de la "fenêtre cible" visible par le joueur à l'écran (ex: 1080p
    // standard)
    private static final float VIEW_WIDTH = 1920f;
    private static final float VIEW_HEIGHT = 1080f;

    public GameScreen(Game game) {
        this.game = game;
    }

    @Override
    public void show() {
        if (batch != null) {
            return;
        }

        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        camera.zoom = 1f; // Exemple : Légèrement dézoomé pour voir plus grand
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);

        gameMap = new GameMap();
        gameWorld = new GameWorld(gameMap.getMap());
        gameHud = new GameHud(batch, gameWorld.getPlayer());

        debugRenderer = new Box2DDebugRenderer();
        pauseScreen = new PauseScreen(game, this);
    }

    private void handleCameraMovement() {
        // Exemple pour empêcher la caméra de sortir des limites de la carte de 4x1080p
        float minX = VIEW_WIDTH / 2f;
        float maxX = WORLD_WIDTH - (VIEW_WIDTH / 2f);
        float minY = VIEW_HEIGHT / 2f;
        float maxY = WORLD_HEIGHT - (VIEW_HEIGHT / 2f);

        // Ajustez la position X et Y de votre caméra ici, puis contaignez-la :
        camera.position.x = Math.max(minX, Math.min(camera.position.x, maxX));
        camera.position.y = Math.max(minY, Math.min(camera.position.y, maxY));
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(pauseScreen);
            return;
        }

        // Nettoyer l'écran
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. Mettre à jour la logique du monde (physique + joueur)
        gameWorld.update(delta);
        // gameMap.updateCoughingLayerVisibility(gameWorld.getPlayer());

        // 2. Faire suivre la caméra par le joueur (en utilisant ton code de clamp avec
        // gameMap.getWidth/Height)
        updateCamera(gameWorld.getPlayer().getPosition().x, gameWorld.getPlayer().getPosition().y);
        handleCameraMovement();
        camera.update();

        // --- ÉTAPE 3 : Rendu de la carte ---
        gameMap.render(camera);

        // --- ÉTAPE 4 : Rendu des éléments du jeu (joueur, armes, etc.) ---
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        gameWorld.getPlayer().render(batch);
        for (Enemy enemy : gameWorld.getMonsters()) {
            enemy.render(batch);
        }
        batch.end();



        // --------------------------------------------------------------------------
        // DEBUG HITBOX <
        gameWorld.shape.setProjectionMatrix(camera.combined); // même caméra que le batch
        gameWorld.shape.begin(ShapeType.Line);
        gameWorld.shape.setColor(Color.MAGENTA);
        for (GameObject gameObject : gameWorld.gameObjects) {
            Rectangle h = gameObject.getHitbox();
            gameWorld.shape.rect(h.x, h.y, h.width, h.height);
        }
        gameWorld.shape.setColor(Color.YELLOW);
        drawDamageArea(gameWorld.getPlayer());
        for (Enemy enemy : gameWorld.getMonsters()) {
            drawDamageArea(enemy);
        }
        gameWorld.shape.end();
        // --------------------------------------------------------------------------
        // DEBUG HITBOX >

        // --- ÉTAPE 5 : Affichage des lignes de collision Box2D (pour tester) ---
        // debugRenderer.render(gameWorld.getWorld(), camera.combined);

        // // --- ÉTAPE 6 : Affichage du HUD par-dessus le jeu ---
        gameHud.update(gameWorld.getPlayer());
        gameHud.render(gameWorld.getPlayer());

    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        if (gameHud != null) {
            gameHud.resize(width, height);
        }
    }

    @Override
    public void pause() {
        // Mets le jeux en pause.
    }

    @Override
    public void resume() {
        // Reprend après fin pause.
    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        gameMap.dispose();
        gameWorld.dispose();
        gameHud.dispose();
        batch.dispose();
        debugRenderer.dispose();
    }

    private void updateCamera(float x, float y) {
        camera.position.set(
                x + gameWorld.getPlayer().getHitboxWidth() / 2f,
                y + gameWorld.getPlayer().getHitboxHeight() / 2f,
                camera.position.z);
    }

    // Dessine la dernière zone d'attaque de l'arme d'un personnage (debug).
    private void drawDamageArea(Character character) {
        Rectangle area = character.getWeapon().getDamageArea();
        gameWorld.shape.rect(area.x, area.y, area.width, area.height);
    }


}