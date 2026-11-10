package com.RealmEndSurvivor.entities.characters.enemies;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TrashMob extends Enemy {

    enum State {
        IDLE, RUN, ATTACK, DIE, TAKE_DAMAGE
    }

    State currenState = State.IDLE;
    boolean facingLeft = false;

    public TrashMob() {
        super(50, 50, 50f, 40, 5, 30, 80);
        // Découpe des sprites
        Texture sheet = new Texture("sprites/zombie/zombie_latest.png");
        TextureRegion[][] grid = TextureRegion.split(sheet, 128, 128);
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        Array<TextureRegion> idleFrames = new Array<>();
        for (int i = 0; i < 8; i++) {
            idleFrames.add(grid[0][i]);
        }

        // super.hitbox.set(position.x / 2f - this.hitbox.width/2f ,position.y /2f - this.hitbox.height);


        super.setIdleAnimation(new Animation<>(0.25f, idleFrames, Animation.PlayMode.LOOP));

    }

    public TrashMob(State state) {
        super(50, 50, 50f, 40, 5, 30, 80);
        currenState = state;

        // Découpe des sprites
        Texture sheet = new Texture("sprites/zombie/zombie_latest.png");
        TextureRegion[][] grid = TextureRegion.split(sheet, 128, 128);
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        Array<TextureRegion> idleFrames = new Array<>();
        for (int i = 0; i < 8; i++) {
            idleFrames.add(grid[0][i]);
        }
        super.setIdleAnimation(new Animation<>(0.25f, idleFrames, Animation.PlayMode.LOOP));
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
