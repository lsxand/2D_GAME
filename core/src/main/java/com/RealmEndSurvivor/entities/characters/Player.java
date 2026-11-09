package com.RealmEndSurvivor.entities.characters;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.RealmEndSurvivor.world.B2DWorldCreator;

public class Player extends Character implements Disposable {     
    
    public enum State {
        IDLE, WALK, RUN, ATTACK, SHIELD, DAMAGE, HEAL, DEATH
    }

    private State currentState = State.IDLE;
    private float stateTime = 0f;
    private boolean facingLeft = false;

    private final Vector2 direction = new Vector2();

    private int shieldCharges;
    private int maxShieldCharges;
    private float inGrassTimer;
    private boolean isCoughing;
    private int activeWeaponIndex;
    private int coinsCollected;

    // --- Animations ---
    private Texture sheet;
    private Animation<TextureRegion> idleAnim, walkAnim, runAnim, attackAnim;
    private Animation<TextureRegion> shieldAnim, damageAnim, healAnim, deathAnim;
    private final Body body;
        

    public Player(World world, float startX, float startY) {
        super(startX, startY, 100f, 100, 30, 50);
        this.maxShieldCharges = 3;
        this.shieldCharges = this.maxShieldCharges;
        this.inGrassTimer = 3f;
        this.isCoughing = false;
        this.activeWeaponIndex = 0;
        this.coinsCollected = 0;

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(
                (startX + getHitboxWidth() / 2f) / B2DWorldCreator.PIXELS_PER_METER,
                (startY + getHitboxHeight() / 2f) / B2DWorldCreator.PIXELS_PER_METER
        );
        bodyDef.fixedRotation = true;
        body = world.createBody(bodyDef);

        PolygonShape bodyShape = new PolygonShape();
        bodyShape.setAsBox(
                getHitboxWidth() / 2f / B2DWorldCreator.PIXELS_PER_METER,
                getHitboxHeight() / 2f / B2DWorldCreator.PIXELS_PER_METER
        );
        body.createFixture(bodyShape, 1f);
        bodyShape.dispose();
        body.setUserData(this);

        sheet = new Texture("sprites/player/player_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, 96, 96);
        
        idleAnim   = createAnimation(grid[0], 6, 0.25f, Animation.PlayMode.LOOP);
        walkAnim   = createAnimation(grid[1], 8, 0.10f, Animation.PlayMode.LOOP);
        runAnim    = createAnimation(grid[2], 8, 0.07f, Animation.PlayMode.LOOP);
        attackAnim = createAnimation(grid[3], 7, 0.05f, Animation.PlayMode.NORMAL);
        shieldAnim = createAnimation(grid[4], 4, 0.10f, Animation.PlayMode.NORMAL);
        damageAnim = createAnimation(grid[5], 4, 0.10f, Animation.PlayMode.NORMAL);
        healAnim   = createAnimation(grid[6], 5, 0.10f, Animation.PlayMode.NORMAL);
        deathAnim  = createAnimation(grid[7], 8, 0.12f, Animation.PlayMode.NORMAL);
    }

    private Animation<TextureRegion> createAnimation(TextureRegion[] row, int frameCount, float frameDuration, Animation.PlayMode mode) {
        Array<TextureRegion> frames = new Array<>();
        for (int i = 0; i < frameCount; i++) {
            frames.add(row[i]);
        }
        return new Animation<>(frameDuration, frames, mode);
    }

    public void update(float delta) {
        if (currentState == State.DEATH) {
            body.setLinearVelocity(0f, 0f);
            stateTime += delta;
            return;
        }

        // Interdiction de tout mouvement ou nouvelle action jusqu'à la fin de l'animation (attaque, dégât, soin).
        if (currentState == State.ATTACK || currentState == State.SHIELD || currentState == State.DAMAGE || currentState == State.HEAL) {
            body.setLinearVelocity(0f, 0f);
            stateTime += delta;

            // Dès que l'animation se termine, on libère le joueur en le remettant en IDLE
            if (isAnimationFinished()) {
                currentState = State.IDLE;
                stateTime = 0f;
            }
            return; // quitte méthode update pour ignorer les touches clavier
        }

        // Gestion marche et course
        State newState = currentState;
        direction.set(0, 0);

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direction.x -= 1;
            facingLeft = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direction.x += 1;
            facingLeft = false;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            direction.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            direction.y -= 1;
        }

        // Gestion du mouvement
        boolean isMoving = !direction.isZero();
        float currentSpeed = speed;
        if (isMoving) {
            boolean isRunning = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
            newState = isRunning ? State.RUN : State.WALK;
            currentSpeed = isRunning ? speed * 2.0f : speed;
        } else if (currentState == State.WALK || currentState == State.RUN) {
            newState = State.IDLE;
        }

        // Déclencher une attaque (prioritaire sur le mouvement)
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            newState = State.ATTACK;
        }

        // Déclencher un bouclier (prioritaire sur le mouvement)
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            newState = State.SHIELD;
        }

        // Déclencher un soin (prioritaire sur le mouvement)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            newState = State.HEAL;
        }

        if (newState == State.ATTACK || newState == State.SHIELD
                || newState == State.DAMAGE || newState == State.HEAL
                || newState == State.DEATH) {
            body.setLinearVelocity(0f, 0f);
        } else {
            setMovementVelocity(direction, currentSpeed);
        }

        // Gestion des transitions d'état
        if (currentState != newState) {
            currentState = newState;
            stateTime = 0f; // Remet l'animation au début
        } else {
            stateTime += delta;
        }
    }

    private boolean isAnimationFinished() {
        switch (currentState) {
            case ATTACK: return attackAnim.isAnimationFinished(stateTime);
            case DAMAGE: return damageAnim.isAnimationFinished(stateTime);
            case HEAL:   return healAnim.isAnimationFinished(stateTime);
            case DEATH:  return deathAnim.isAnimationFinished(stateTime);
            case SHIELD:  return shieldAnim.isAnimationFinished(stateTime);
            default:     return false;
        }
    }

    @Override
    public void move(Vector2 direction, float delta) {
        setMovementVelocity(direction, speed);
    }

    private void setMovementVelocity(Vector2 movement, float movementSpeed) {
        if (movement.isZero()) {
            body.setLinearVelocity(0f, 0f);
            return;
        }

        Vector2 velocity = movement.cpy().nor().scl(
                movementSpeed / B2DWorldCreator.PIXELS_PER_METER
        );
        body.setLinearVelocity(velocity);
    }

    public void syncPositionFromPhysics() {
        position.set(
                body.getPosition().x * B2DWorldCreator.PIXELS_PER_METER - getHitboxWidth() / 2f,
                body.getPosition().y * B2DWorldCreator.PIXELS_PER_METER - getHitboxHeight() / 2f
        );
        updateHitbox();
    }
    
    @Override 
    public void attack() {
        // Logique d'attaque
    }

    @Override
    public void render(SpriteBatch batch){
        TextureRegion currentFrame;

        switch (currentState) {
            case WALK:   currentFrame = walkAnim.getKeyFrame(stateTime); break;
            case RUN:    currentFrame = runAnim.getKeyFrame(stateTime); break;
            case ATTACK: currentFrame = attackAnim.getKeyFrame(stateTime); break;
            case SHIELD: currentFrame = shieldAnim.getKeyFrame(stateTime); break;
            case DAMAGE: currentFrame = damageAnim.getKeyFrame(stateTime); break;
            case HEAL:   currentFrame = healAnim.getKeyFrame(stateTime); break;
            case DEATH:  currentFrame = deathAnim.getKeyFrame(stateTime); break;
            case IDLE:
            default:     currentFrame = idleAnim.getKeyFrame(stateTime); break;
        }

        //Inverser le sprite pour aller à gauche
        float drawWidth = facingLeft ? -96 * 2 : 96 * 2;
        float drawX = facingLeft ? position.x + 96 * 2 : position.x;

        batch.draw(currentFrame, drawX, position.y, drawWidth, 96 * 2);
    }

    public void dispose(){
        if (sheet != null) {
            sheet.dispose();
        }
        body.getWorld().destroyBody(body);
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