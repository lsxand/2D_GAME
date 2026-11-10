// package com.RealmEndSurvivor.screens;

// import com.RealmEndSurvivor.entities.characters.Player;
// import com.badlogic.gdx.graphics.Color;
// import com.badlogic.gdx.graphics.OrthographicCamera;
// import com.badlogic.gdx.graphics.Pixmap;
// import com.badlogic.gdx.graphics.Texture;
// import com.badlogic.gdx.graphics.g2d.BitmapFont;
// import com.badlogic.gdx.graphics.g2d.SpriteBatch;
// import com.badlogic.gdx.graphics.g2d.TextureRegion;
// import com.badlogic.gdx.scenes.scene2d.Stage;
// import com.badlogic.gdx.scenes.scene2d.ui.Label;
// import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
// import com.badlogic.gdx.scenes.scene2d.ui.Table;
// import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
// import com.badlogic.gdx.utils.Array;
// import com.badlogic.gdx.utils.Disposable;
// import com.badlogic.gdx.utils.viewport.FitViewport;
// import com.badlogic.gdx.utils.viewport.Viewport;

// public class GameHud implements Disposable {
//     private static final float HUD_WIDTH = 1920f;
//     private static final float HUD_HEIGHT = 1080f;

//     private final Stage stage;
//     private final Viewport viewport;
//     private final BitmapFont font;
//     private final Array<Texture> textures = new Array<>();
    
//     private final ProgressBar healthBar;
//     private final ProgressBar shieldBar;
//     private final Label healthLabel;
//     private final Label shieldLabel;
//     private final Label potionLabel;

//     public GameHud(SpriteBatch batch, Player player) {
//         viewport = new FitViewport(HUD_WIDTH, HUD_HEIGHT, new OrthographicCamera());
//         stage = new Stage(viewport, batch);
//         font = new BitmapFont();
//         font.getData().setScale(1.5f);

//         Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
//         healthLabel = new Label("", labelStyle);
//         shieldLabel = new Label("", labelStyle);
//         potionLabel = new Label("", labelStyle);

//         healthBar = createBar(player.getMaxHp(), Color.RED);
//         shieldBar = createBar(player.getMaxShieldCharges(), Color.SKY);

//         // Table principale ancrée en HAUT À GAUCHE avec un espacement (padding)
//         Table table = new Table();
//         table.setFillParent(true);
//         table.top().left().pad(32f);

//         // Section Vie
//         table.add(healthLabel).left().row();
//         table.add(healthBar).width(300f).height(20f).left().padBottom(16f).row();

//         // Section Bouclier
//         table.add(shieldLabel).left().row();
//         table.add(shieldBar).width(300f).height(20f).left().padBottom(20f).row();

//         // Section Potions
//         table.add(potionLabel).left();

//         stage.addActor(table);

//         update(player);
//     }

//     private ProgressBar createBar(float maximum, Color fillColor) {
//         TextureRegionDrawable background = createDrawable(new Color(0.12f, 0.12f, 0.12f, 0.9f));
//         TextureRegionDrawable fill = createDrawable(fillColor);

//         ProgressBar.ProgressBarStyle style = new ProgressBar.ProgressBarStyle(background, null);
//         style.knobBefore = fill;
//         ProgressBar bar = new ProgressBar(0f, maximum, 1f, false, style);
//         bar.setAnimateDuration(0f);
//         return bar;
//     }

//     private TextureRegionDrawable createDrawable(Color color) {
//         Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
//         pixmap.setColor(color);
//         pixmap.fill();
//         Texture texture = new Texture(pixmap);
//         pixmap.dispose();
//         textures.add(texture);
//         return new TextureRegionDrawable(new TextureRegion(texture));
//     }

//     public void update(Player player) {
//         healthBar.setValue(player.getHp());
//         shieldBar.setValue(player.getShieldCharges());
        
//         healthLabel.setText("HP : " + (int)player.getHp() + " / " + (int)player.getMaxHp());
//         shieldLabel.setText("Bouclier (Charges) : " + (int)player.getShieldCharges() + " / " + (int)player.getMaxShieldCharges());
        
//         // Si tu ajoutes un jour getPotions() dans ton Player, remplace par player.getPotions()
//         int potionsCount = 3; 
//         potionLabel.setText("Potions : x" + potionsCount);
//     }

//     public void render() {
//         stage.act();
//         stage.draw();
//     }

//     public void resize(int width, int height) {
//         viewport.update(width, height, true);
//     }

//     @Override
//     public void dispose() {
//         stage.dispose();
//         font.dispose();
//         for (Texture texture : textures) {
//             texture.dispose();
//         }
//         textures.clear();
//     }
// }