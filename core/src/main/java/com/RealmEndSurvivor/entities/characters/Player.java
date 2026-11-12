package com.RealmEndSurvivor.entities.characters;

import java.util.EnumMap;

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
import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.world.B2DWorldCreator;

public class Player extends Character implements Disposable {

    // -- statistiques --
    // private static final float BASE_SPEED = 100f;
    private static final float BASE_SPEED = 500f;
    private static final float RUN_SPEED_MULTIPLIER = 2.0f;
    private static final int MAX_HP = 100;
    private static final int HITBOX_WIDTH = 30;
    private static final int HITBOX_HEIGHT = 50;

    // -- potions et bouclier --
    private static final int MAX_POTIONS = 2;
    private static final int POTION_HEAL_AMOUNT = 50;
    private static final int MAX_SHIELD_HP = 100;

    // -- sprite --
    private static final int FRAME_SIZE = 96;
    private static final int RENDER_SCALE = 2;
    private static final int DRAW_SIZE = FRAME_SIZE * RENDER_SCALE;
    private static final int FEET_OFFSET = 15;

    /**
     * États possibles du joueur. Chaque état correspond à une ligne de la
     * spritesheet.
     */
    public enum State {
        IDLE, WALK, RUN, ATTACK, SHIELD, DAMAGE, HEAL, DEATH
    }

    private State currentState = State.IDLE;
    private float stateTime = 0f;
    private boolean facingLeft = false;

    // Réutilisé à chaque frame pour éviter de créer un nouveau Vector2 60 fois par
    // seconde
    private final Vector2 direction = new Vector2();

    private int shieldHp;
    private boolean shieldRaised;
    private int nbPotions;
    private float inGrassTimer;
    private boolean isCoughing;
    private int activeWeaponIndex;
    private int coinsCollected;
    private final Body body;

    // --- Animations ---
    private Texture sheet;
    private final EnumMap<State, Animation<TextureRegion>> animations = new EnumMap<>(State.class);

    public Player(World world, float startX, float startY) {
        super(startX, startY, BASE_SPEED, MAX_HP, HITBOX_WIDTH, HITBOX_HEIGHT);
        this.shieldHp = MAX_SHIELD_HP;
        this.shieldRaised = false;
        this.nbPotions = MAX_POTIONS;
        this.inGrassTimer = 3f;
        this.isCoughing = false;
        this.activeWeaponIndex = 0;
        this.coinsCollected = 0;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(
                (startX + getHitboxWidth() / 2f) / B2DWorldCreator.PIXELS_PER_METER,
                (startY + getHitboxHeight() / 2f) / B2DWorldCreator.PIXELS_PER_METER);
        bodyDef.fixedRotation = true;
        body = world.createBody(bodyDef);

        PolygonShape bodyShape = new PolygonShape();
        bodyShape.setAsBox(
                getHitboxWidth() / 2f / B2DWorldCreator.PIXELS_PER_METER,
                getHitboxHeight() / 2f / B2DWorldCreator.PIXELS_PER_METER);
        body.createFixture(bodyShape, 1f);

        bodyShape.dispose();
        body.setUserData(this);

        sheet = new Texture("sprites/player/player_sheet.png");
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        animations.put(State.IDLE, createAnimation(grid[0], 6, 0.25f, Animation.PlayMode.LOOP));
        animations.put(State.WALK, createAnimation(grid[1], 8, 0.10f, Animation.PlayMode.LOOP));
        animations.put(State.RUN, createAnimation(grid[2], 8, 0.07f, Animation.PlayMode.LOOP));
        animations.put(State.ATTACK, createAnimation(grid[3], 7, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.SHIELD, createAnimation(grid[4], 4, 0.05f, Animation.PlayMode.NORMAL));
        animations.put(State.DAMAGE, createAnimation(grid[5], 4, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.HEAL, createAnimation(grid[6], 5, 0.10f, Animation.PlayMode.NORMAL));
        animations.put(State.DEATH, createAnimation(grid[7], 8, 0.12f, Animation.PlayMode.NORMAL));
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

    // --- Debug ---
    private void handleDebugInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
            takeDamage(10);
            Gdx.app.log("Player", "HP: " + getHp() + " | Shield: " + getShieldHp() + " | Potions: " + getNbPotions());
        }
    }

    /**
     * Met à jour le joueur selon son état actuel.
     * Un seul bloc s'exécute par frame : un joueur mort ou en pleine action
     * ne lit pas les touches de déplacement.
     *
     * @param delta temps écoulé depuis la dernière frame, en secondes
     */
    public void update(float delta) {
        handleDebugInput();

        switch (currentState) {
            case DEATH:
                updateDeath(delta);
                break;
            case SHIELD:
                updateShield(delta);
                break;
            case ATTACK:
            case DAMAGE:
            case HEAL:
                updateLockedAction(delta);
                break;
            default:
                updateFreeState(delta); // IDLE, WALK, RUN
                break;
        }
    }

    private void updateDeath(float delta) {
        body.setLinearVelocity(0f, 0f);
        stateTime += delta;
    }

    // Le bouclier reste levé tant que V est maintenu.
    // On le baisse au relâchement, ou quand takeDamage() l'a cassé.
    private void updateShield(float delta) {
        body.setLinearVelocity(0f, 0f);
        stateTime += delta;
        if (!Gdx.input.isKeyPressed(Input.Keys.V) || !shieldRaised) {
            lowerShield();
            changeState(State.IDLE);
        }
    }

    // Attaque, dégât et soin bloquent le joueur jusqu'à la fin de leur animation
    private void updateLockedAction(float delta) {
        body.setLinearVelocity(0f, 0f);
        stateTime += delta;
        if (isAnimationFinished()) {
            changeState(State.IDLE);
        }
    }

    private void updateFreeState(float delta) {
        State state = handleMovement(delta);
        state = handleActionInput(state);
        if (state == State.ATTACK || state == State.SHIELD || state == State.DAMAGE
                || state == State.HEAL || state == State.DEATH) {
            body.setLinearVelocity(0f, 0f);
        }
        applyStateTransition(state, delta);
    }

    /**
     * Lit les touches de direction et déplace le joueur.
     * La vitesse est appliquée au corps Box2D pour que ses collisions avec les murs
     * soient résolues par le moteur physique.
     *
     * @return RUN ou WALK si le joueur bouge, IDLE sinon
     */
    private State handleMovement(float delta) {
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

        boolean isMoving = !direction.isZero();
        float currentSpeed = getSpeed();
        if (isMoving) {
            boolean isRunning = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
            if (isRunning) {
                currentSpeed *= RUN_SPEED_MULTIPLIER;
            }
            move(direction, currentSpeed, delta);
            return isRunning ? State.RUN : State.WALK;
        }
        move(direction, currentSpeed, delta);
        return State.IDLE;
    }

    /**
     * Lit les touches d'action. Une seule action est retenue par frame,
     * par ordre de priorité : attaque, bouclier, soin.
     * Grâce au &&, raiseShield() et usePotion() ne sont appelées que si leur touche
     * vient d'être pressée : elles modifient l'état du joueur.
     *
     * @param state état calculé par le déplacement
     * @return l'état de l'action déclenchée, ou {@code state} si aucune
     */
    private State handleActionInput(State state) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            return State.ATTACK;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.V) && raiseShield()) {
            return State.SHIELD;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.E) && usePotion()) {
            return State.HEAL;
        }
        return state;
    }

    // Nouvel état : l'animation repart du début. Même état : elle continue.
    private void applyStateTransition(State newState, float delta) {
        if (currentState != newState) {
            changeState(newState);
        } else {
            stateTime += delta;
        }
    }

    // Pas de vérification "même état" : un coup reçu pendant DAMAGE doit relancer
    // l'animation
    private void changeState(State newState) {
        currentState = newState;
        stateTime = 0f;
    }

    private Animation<TextureRegion> getCurrentAnimation() {
        return animations.get(currentState);
    }

    // N'a de sens que pour les animations en mode NORMAL.
    // Une animation en LOOP est considérée comme finie après son premier tour.
    private boolean isAnimationFinished() {
        return getCurrentAnimation().isAnimationFinished(stateTime);
    }

    // Requis par l'interface Movable. Le joueur utilise la version avec delta.

    @Override
    public void move(Vector2 direction, float customSpeed, float delta) {
        setMovementVelocity(direction, customSpeed);
    }

    private void setMovementVelocity(Vector2 movement, float movementSpeed) {
        if (movement.isZero()) {
            body.setLinearVelocity(0f, 0f);
            return;
        }

        Vector2 velocity = movement.cpy().nor().scl(
                movementSpeed / B2DWorldCreator.PIXELS_PER_METER);
        body.setLinearVelocity(velocity);
    }

    public void syncPositionFromPhysics() {
        position.set(
                body.getPosition().x * B2DWorldCreator.PIXELS_PER_METER - getHitboxWidth() / 2f,
                body.getPosition().y * B2DWorldCreator.PIXELS_PER_METER - getHitboxHeight() / 2f
        );
        updateHitbox();
    }

    public void move(Vector2 direction, float speed) {
        float delta = Gdx.graphics.getDeltaTime();
        if (direction.len() > 0) {
            direction.nor();

            float newX = position.x + (direction.x * speed * delta);
            if (!collidesAt(newX, position.y)) {
                position.x = newX;
            }
            if (checkCollision()) {
                position.x -= newX;
            }
            super.updateHitbox();

            float newY = position.y + (direction.y * speed * delta);
            if (!collidesAt(newY, position.x)) {
                position.y = newY;
            }
            if (checkCollision()) {
                position.y -= newY;
            }
            super.updateHitbox();
        }
    }

    @Override
    public void attack() {
        // Logique d'attaque
    }

    /**
     * Boit une potion si c'est possible : il en reste une, le joueur est vivant et
     * blessé.
     * Les conditions sont vérifiées avant de consommer la potion.
     *
     * @return true si la potion a été bue
     */
    private boolean usePotion() {
        if (nbPotions <= 0 || !isAlive() || getHp() >= getMaxHp()) {
            return false;
        }
        nbPotions--;
        heal(POTION_HEAL_AMOUNT);
        Gdx.app.log("Player", "HP: " + getHp() + " | Potions: " + getNbPotions());
        return true;
    }

    /**
     * Lève le bouclier s'il n'est pas cassé et pas déjà levé.
     *
     * @return true si le bouclier a été levé
     */
    private boolean raiseShield() {
        if (!isAlive() || shieldHp <= 0 || shieldRaised) {
            return false;
        }
        shieldRaised = true;
        return true;
    }

    private void lowerShield() {
        shieldRaised = false;
    }

    /**
     * Applique des dégâts au joueur.
     * Si le bouclier est levé, il absorbe tout le coup, même celui qui le casse.
     * Sinon, la vie baisse et le joueur passe en DAMAGE, ou en DEATH s'il n'a plus
     * de PV.
     *
     * @param amount dégâts reçus
     */
    @Override
    public void takeDamage(int amount) {
        if (!isAlive()) {
            return;
        } else if (shieldRaised) {
            shieldHp -= amount;
            shieldHp = Math.max(0, shieldHp);
            if (shieldHp <= 0) {
                lowerShield();
                // Test
                Gdx.app.log("Player", "Bouclier cassé");
            }
        } else {
            super.takeDamage(amount);
            if (!isAlive()) {
                changeState(State.DEATH);
            } else {
                changeState(State.DAMAGE);
            }
        }
    }

    /**
     * Dessine la frame actuelle de l'animation, retournée si le joueur regarde à
     * gauche.
     */
    @Override
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = getCurrentAnimation().getKeyFrame(stateTime);

        float spriteX = position.x + HITBOX_WIDTH / 2f - DRAW_SIZE / 2f;
        float spriteY = position.y - FEET_OFFSET * RENDER_SCALE;
        // Une largeur négative dessine le sprite en miroir, de droite à gauche :
        // il faut donc décaler le point de départ de la largeur du sprite.
        float drawWidth = facingLeft ? -DRAW_SIZE : DRAW_SIZE;
        float drawX = facingLeft ? spriteX + DRAW_SIZE : spriteX;

        batch.draw(currentFrame, drawX, spriteY, drawWidth, DRAW_SIZE);
    }

    public void dispose() {
        if (sheet != null) {
            sheet.dispose();
        }
        body.getWorld().destroyBody(body);
    }

    // --- Getters --
    public int getShieldHp() {
        return shieldHp;
    }

    public int getMaxShieldHp() {
        return MAX_SHIELD_HP;
    }

    public int getNbPotions() {
        return nbPotions;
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

    public boolean checkCollision() {
        for (GameObject object : allObjectsInstanced) {

            if (object == this)
                continue;

            if (this.collidesWith(object)) {
                return true;
            }
        }

        return false;
    }

}
