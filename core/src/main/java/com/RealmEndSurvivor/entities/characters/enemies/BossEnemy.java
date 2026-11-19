package com.RealmEndSurvivor.entities.characters.enemies;

import java.util.Random;

import com.RealmEndSurvivor.weapons.Fists;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

public class BossEnemy extends Enemy {
    // ------------------------- FRAME À VOIR
    static final int FRAME_SIZE = 160; // taille d'une case de boss_sprite_sheet.png
    static final float RENDER_SCALE = 2f;
    static final float DRAW_SIZE = FRAME_SIZE * RENDER_SCALE; // 320
    private static final int HITBOX_WIDTH = 30;
    private static final int FEET_OFFSET = 6; // les pieds sont à 6 px du bas de chaque case
    // ------------------------- FRAME À VOIR

    private static Random r = new Random();
    private static Integer START_X = 3840;
    private static Integer START_Y = 2160;

    public BossEnemy(World world) {
        this(world, r.nextInt(START_X), r.nextInt(START_Y));
    }

    public BossEnemy(World world, int x, int y) {
        super(world, x, y, 50f, 100, 15, 45, new Fists(25));
        // Découpe des sprites
        Texture sheet = new Texture("sprites/enemy/boss_sprite_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        animations.put(State.IDLE, createAnimation(grid[0], 8, 0.25f, Animation.PlayMode.LOOP));
        animations.put(State.RUN, createAnimation(grid[1], 8, 0.15f, Animation.PlayMode.LOOP));
        animations.put(State.ATTACK, createAnimation(grid[2], 8, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.DAMAGE, createAnimation(grid[3], 8, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.DEATH, createAnimation(grid[4], 8, 0.12f, Animation.PlayMode.NORMAL));
        createBodyForm(world);
    }

    /**
     * Construit une animation à partir d'une ligne de la spritesheet.
     *
     * @param row           ligne de la spritesheet
     * @param frameCount    nombre de frames utilisées dans la ligne
     * @param frameDuration durée d'une frame, en secondes
     * @param mode          LOOP pour les animations continues, NORMAL pour les
     *                      actions ponctuelles
     */
    private Animation<TextureRegion> createAnimation(TextureRegion[] row, int frameCount, float frameDuration,
            Animation.PlayMode mode) {
        Array<TextureRegion> frames = new Array<>();
        for (int i = 0; i < frameCount; i++) {
            frames.add(row[i]);
        }
        return new Animation<>(frameDuration, frames, mode);
    }

    // GET et SET state attribut
    public State getState() {
        return currentState;
    }

    /**
     * Dessine la frame actuelle de l'animation, retournée si le joueur regarde à
     * gauche.
     */
    @Override
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = animations.get(currentState).getKeyFrame(stateTime);

        float spriteX = position.x + HITBOX_WIDTH / 2f - DRAW_SIZE / 2f;
        float spriteY = position.y - FEET_OFFSET * RENDER_SCALE;
        // Une largeur négative dessine le sprite en miroir, de droite à gauche :
        // il faut donc décaler le point de départ de la largeur du sprite.
        boolean flip = isFacingLeft();
        float drawWidth = flip ? -DRAW_SIZE : DRAW_SIZE;
        float drawX = flip ? spriteX + DRAW_SIZE : spriteX;

        batch.draw(currentFrame, drawX, spriteY, drawWidth, DRAW_SIZE);
    }
}
