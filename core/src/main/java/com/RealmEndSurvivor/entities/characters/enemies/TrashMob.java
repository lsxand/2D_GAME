package com.RealmEndSurvivor.entities.characters.enemies;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TrashMob extends Enemy {

    enum State {
        IDLE, RUN, ATTACK, DAMAGE, DEATH
    }

    static final int FRAME_SIZE = 96;
    static final float SCALE = 2f;
    static final float DRAW_SIZE = 128f * SCALE; // 192
    static final float FEET_OFFSET_Y = 30f;

    State currenState = State.IDLE;
    boolean facingLeft = false;

    public TrashMob() {
        super(50, 50, 50f, 40, 5, 30, 80);
        // Découpe des sprites
        Texture sheet = new Texture("sprites/zombie/zombie_latest.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        animations.put(State.IDLE, createAnimation(grid[0], 6, 0.25f, Animation.PlayMode.LOOP));
        animations.put(State.RUN, createAnimation(grid[2], 8, 0.07f, Animation.PlayMode.LOOP));
        animations.put(State.ATTACK, createAnimation(grid[3], 7, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.DAMAGE, createAnimation(grid[5], 4, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.DEATH, createAnimation(grid[7], 8, 0.12f, Animation.PlayMode.NORMAL));

    }

    public TrashMob(State state) {
        super(50, 50, 50f, 40, 5, 30, 80);
        currenState = state;

        // Découpe des sprites
        Texture sheet = new Texture("sprites/zombie/zombie_latest.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        super.animations.put(State.IDLE, createAnimation(grid[0], 6, 0.25f, Animation.PlayMode.LOOP));
        super.animations.put(State.RUN, createAnimation(grid[2], 8, 0.07f, Animation.PlayMode.LOOP));
        super.animations.put(State.ATTACK, createAnimation(grid[3], 7, 0.05f, Animation.PlayMode.NORMAL));
        super.animations.put(State.DAMAGE, createAnimation(grid[5], 4, 0.10f, Animation.PlayMode.NORMAL));
        super.animations.put(State.DEATH, createAnimation(grid[7], 8, 0.12f, Animation.PlayMode.NORMAL));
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
        return currenState;
    }

    public void setState(State state) {
        this.currenState = state;
    }

    @Override
    void update(float delta) {

    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = idleAnimation.getKeyFrame(stateTime);

        if (facingLeft && !currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        } else if (!facingLeft && currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame, position.x, position.y, 96 * 2, 96 * 2);

    }

    @Override
    public void move(Vector2 direction, float delta) {
        // TODO Auto-generated method stub

    }

}
