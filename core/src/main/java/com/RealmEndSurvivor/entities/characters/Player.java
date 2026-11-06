package com.RealmEndSurvivor.entities.characters;

import com.RealmEndSurvivor.interfaces.Movable;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Player extends Character implements Movable {     
    private int shieldCharges;
    private int maxShieldCharges;
    private float inGrassTimer;
    private boolean isCoughing;
    private int activeWeaponIndex;
    private int coinsCollected;

    // --- Animation & Déplacement ---
    private Texture sheet;
    private Animation<TextureRegion> idleAnim;
    private Animation<TextureRegion> walkAnim;
    private float stateTime = 0f;
    private boolean isMoving = false;
    private boolean facingLeft = false;

    public Player() {
        super(0, 0, 200f, 100, 100, 500, 420);
        this.maxShieldCharges = 3;
        this.shieldCharges = this.maxShieldCharges;
        this.inGrassTimer = 3f;
        this.isCoughing = false;
        this.activeWeaponIndex = 0;
        this.coinsCollected = 0;

        sheet = new Texture("sprites/player/player_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        TextureRegion[][] grid = TextureRegion.split(sheet, 96, 96);
        
        // Ligne 0 : Idle (6 frames)
        Array<TextureRegion> idleFrames = new Array<>();
        for (int i = 0; i < 6; i++) {
            idleFrames.add(grid[0][i]);
        }
        idleAnim = new Animation<>(0.25f, idleFrames, Animation.PlayMode.LOOP);

        // Ligne 1 : Walk (8 frames)
        Array<TextureRegion> walkFrames = new Array<>();
        for (int i = 0; i < 8; i++) {
            walkFrames.add(grid[1][i]);
        }
        walkAnim = new Animation<>(0.10f, walkFrames, Animation.PlayMode.LOOP);
    }

    public void update(float delta) {
        stateTime += delta;

        float vx = 0;
        float vy = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            vx -= speed;
            facingLeft = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            vx += speed;
            facingLeft = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            vy += speed;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            vy -= speed;
        }

        
        move(new Vector2(vx * delta, vy * delta), delta);

        isMoving = (vx != 0 || vy != 0);
    }
    
    @Override 
    public void attack() {
        // Logique d'attaque
    }

    @Override
    public void render(SpriteBatch batch){
        TextureRegion currentFrame = isMoving ? walkAnim.getKeyFrame(stateTime) : idleAnim.getKeyFrame(stateTime);

        if (facingLeft && !currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        } else if (!facingLeft && currentFrame.isFlipX()) {
            currentFrame.flip(true, false);
        }

        batch.draw(currentFrame, position_x, position_y, 96 * 2, 96 * 2);
    }

    public void dispose(){
        if (sheet != null) {
            sheet.dispose();
        }
    }
    // --- Getters et Setters
    public int getShieldCharges() {
        return shieldCharges;
    }

    public void setShieldCharges(int shieldCharges) {
        this.shieldCharges = Math.max(0, Math.min(shieldCharges, maxShieldCharges));
    }

    public int getMaxShieldCharges() {
        return maxShieldCharges;
    }

    public float getInGrassTimer() {
        return inGrassTimer;
    }

    public boolean isCoughing() {
        return isCoughing;
    }

    public int getActiveWeaponIndex() {
        return activeWeaponIndex;
    }

    public int getCoinsCollected() {
        return coinsCollected;
    }
}
