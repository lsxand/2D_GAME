package com.RealmEndSurvivor.entities.characters.enemies;

import java.util.Random;

import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.world.B2DWorldCreator;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

public class TankEnemy extends Enemy {

    // ------------------------- FRAME À VOIR
    static final int FRAME_SIZE = 128;
    static final float SCALE = 2f;
    static final float DRAW_SIZE = 128f * SCALE; // 192
    static final float FEET_OFFSET_Y = 30f;
    private static final int HITBOX_WIDTH = 30;
    private static final int FEET_OFFSET = 0;
    // ------------------------- FRAME À VOIR

    private static Random r = new Random();
    private static Integer START_X = 3840;
    private static Integer START_Y = 2160;
    private boolean facingLeft = false;

    
    public TankEnemy(World world) {
        super(world, r.nextInt(START_X), r.nextInt(START_Y), 50f, 100, 15, 45, 70);
        // Découpe des sprites
        Texture sheet = new Texture("sprites/enemy/tank_sprite_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Linear);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        animations.put(State.IDLE, createAnimation(grid[0], 4, 0.25f, Animation.PlayMode.LOOP));
        animations.put(State.RUN, createAnimation(grid[1], 4, 0.07f, Animation.PlayMode.LOOP));
        animations.put(State.ATTACK, createAnimation(grid[2], 4, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.DAMAGE, createAnimation(grid[3], 4, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.DEATH, createAnimation(grid[4], 4, 0.12f, Animation.PlayMode.NORMAL));
        createBodyForm(world);
    }

    public TankEnemy(World world, State state) {
        super(world, r.nextInt(START_X), r.nextInt(START_Y), 50f, 100, 15, 120, 170);
        super.currentState = state;

        // Découpe des sprites
        Texture sheet = new Texture("sprites/enemy/tank_sprite_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        animations.put(State.IDLE, createAnimation(grid[0], 4, 0.25f, Animation.PlayMode.LOOP));
        animations.put(State.RUN, createAnimation(grid[1], 4, 0.07f, Animation.PlayMode.LOOP));
        animations.put(State.ATTACK, createAnimation(grid[2], 4, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.DAMAGE, createAnimation(grid[3], 4, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.DEATH, createAnimation(grid[4], 4, 0.12f, Animation.PlayMode.NORMAL));
        createBodyForm(world);
    }

    private void createBodyForm(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(
                (position.x + getHitboxWidth() / 2f) / B2DWorldCreator.PIXELS_PER_METER,
                (position.y + getHitboxHeight() / 2f) / B2DWorldCreator.PIXELS_PER_METER);
        bodyDef.fixedRotation = true;
        body = world.createBody(bodyDef);

        PolygonShape bodyShape = new PolygonShape();
        bodyShape.setAsBox(
                getHitboxWidth() / 2f / B2DWorldCreator.PIXELS_PER_METER,
                getHitboxHeight() / 2f / B2DWorldCreator.PIXELS_PER_METER);
        body.createFixture(bodyShape, 1f);

        bodyShape.dispose();
        body.setUserData(this);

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

        float spriteX = position.x + HITBOX_WIDTH / 2f - DRAW_SIZE / 4f;
        float spriteY = position.y - FEET_OFFSET * SCALE;
        // // Une largeur négative dessine le sprite en miroir, de droite à gauche :
        // // il faut donc décaler le point de départ de la largeur du sprite.
        float drawX = facingLeft ? spriteX + DRAW_SIZE : spriteX;

        batch.draw(currentFrame, drawX, spriteY);
    }

    @Override
    protected void attack(Character player) {
        if (!canAttack() || isInvicible()) {
            return;
        }
        super.attack(player);
        super.startAttackCooldown();
    }
}
