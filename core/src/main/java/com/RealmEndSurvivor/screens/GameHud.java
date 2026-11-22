package com.RealmEndSurvivor.screens;

import com.RealmEndSurvivor.entities.characters.Player;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.graphics.Texture;

/**
 * Interface affichée par-dessus le jeu : barres de vie et de bouclier,
 * nombre de potions et numéro de la vague.
 * Utilise une résolution fixe (1920x1080) adaptée à la taille de la fenêtre.
 */
public class GameHud implements Disposable {
    private static final float HUD_WIDTH = 1920f;
    private static final float HUD_HEIGHT = 1080f;

    private final Stage stage;
    private final Viewport viewport;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;

    // Textures du cadre et de l'indicateur de vague
    private final Texture frameTexture;
    private final Texture waveTexture;
    private final SpriteBatch batch;

    private final Label healthLabel;
    private final Label shieldLabel;
    private final Label potionLabel;
    private final Label waveLabel;

    // Position et dimensions de la barre de vie
    private final float barX = 69f;   // Ajusté pour correspondre à l'intérieur du cadre
    private final float barY = 985f;
    private final float barWidtH = 340f;
    private final float barWidtB = 240f;
    private final float barHeight = 32f;

    public GameHud(SpriteBatch batch, Player player) {
        this.batch = batch;
        viewport = new FitViewport(HUD_WIDTH, HUD_HEIGHT, new OrthographicCamera());
        stage = new Stage(viewport, batch);
        shapeRenderer = new ShapeRenderer();
        
        // Chargement de l'image du contour (avec filtre Nearest pour garder le pixel-art net)
        frameTexture = new Texture("ui/hud_frames.png");
        frameTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        waveTexture = new Texture("ui/wave.png");
        waveTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        font = new BitmapFont();
        font.getData().setScale(1.5f);

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        healthLabel = new Label("", labelStyle);
        shieldLabel = new Label("", labelStyle);
        potionLabel = new Label("", labelStyle);
        waveLabel = new Label("", labelStyle);
        waveLabel.setFontScale(2f);
        waveLabel.setAlignment(Align.center);
        waveLabel.setSize(100f, 50f);
        waveLabel.setPosition((HUD_WIDTH - waveLabel.getWidth()) / 2f, 940f);

        Table table = new Table();
        table.setFillParent(true);
        table.top().left().padTop(65f).padLeft(190f);

        table.add(healthLabel).left().row();
        table.add().size(barWidtH, barHeight).left().padBottom(12f).row(); 
        
        Table statusRow = new Table();
        statusRow.add(shieldLabel).left();
        table.add(statusRow).left().padLeft(-35f).row();
        table.add().size(barWidtB, barHeight).left().padRight(50f).row();

        potionLabel.setAlignment(Align.center);
        potionLabel.setFontScale(2f);
        potionLabel.setSize(72f, 40f);
        potionLabel.setPosition(360f, 915f);
        stage.addActor(potionLabel);
        stage.addActor(waveLabel);

        stage.addActor(table);
        update(player, 0);
    }

    // Met à jour les textes du HUD avec l'état actuel du joueur et de la vague
    public void update(Player player, int waveNumber) {
        healthLabel.setText((int)player.getHp() + " / " + (int)player.getMaxHp());
        shieldLabel.setText((int)player.getShieldHp() + " / " + (int)player.getMaxShieldHp());
        potionLabel.setText((int)player.getNbPotions());
        waveLabel.setText(String.valueOf(waveNumber));
    }

    public void render(Player player) {
        // 1. Dessin des barres géométriques (en arrière-plan par rapport au cadre)
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // --- BARRE DE VIE ---
        // Barre noir pour le fond
        shapeRenderer.setColor(new Color(0.12f, 0.12f, 0.12f, 0.9f));
        shapeRenderer.rect(barX, barY, barWidtH, barHeight);

        // calcul de l'affichage barre de vie
        float hpPercentage = Math.max(0, (float) player.getHp() / player.getMaxHp());
        shapeRenderer.setColor(Color.valueOf("#B22222")); // couleur barre de vie
        shapeRenderer.rect(barX, barY, barWidtH * hpPercentage, barHeight);

        // --- BARRE DE BOUCLIER ---
        // Barre noir pour le fond
        float shieldY = barY - 75f; // gère l'espacement entre la barre de vie
        shapeRenderer.setColor(new Color(0.12f, 0.12f, 0.12f, 0.9f));
        shapeRenderer.rect(barX, shieldY, barWidtB, barHeight);

        // calcul de l'affichage barre de bouclier
        float shieldMax = Math.max(1f, player.getMaxShieldHp());
        float shieldPercentage = Math.max(0, player.getShieldHp() / shieldMax);
        shapeRenderer.setColor(Color.valueOf("#5A189A")); // couleur barre shield
        shapeRenderer.rect(barX, shieldY, barWidtB * shieldPercentage, barHeight);

        shapeRenderer.end();

        // 2. Dessin du cadre avant les textes pour garder les compteurs visibles
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(frameTexture, 40f, 880f, 400f, 180f);
        batch.draw(waveTexture, 860f, 925f, 200f, 125f);
        batch.end();

        // 3. Dessin de l'UI classique (Textes du Stage)
        stage.act();
        stage.draw();
    }

    // Adapte le HUD à la nouvelle taille de la fenêtre
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
        shapeRenderer.dispose();
        frameTexture.dispose();
        waveTexture.dispose();
    }
}