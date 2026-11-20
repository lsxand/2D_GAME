package com.RealmEndSurvivor.entities.characters;

import java.util.EnumMap;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.weapons.Sword;
import com.RealmEndSurvivor.world.B2DWorldCreator;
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
    private static final int FRAME_SIZE = 128;
    private static final float RENDER_SCALE = 1f;
    private static final float DRAW_SIZE = FRAME_SIZE * RENDER_SCALE;
    private static final int FEET_OFFSET = 15;

    // State et facing initialisation
    private State currentState = State.IDLE;
    private float stateTime = 0f;
    private Facing facing = Facing.DOWN;

    // Réutilisé à chaque frame pour éviter de créer un nouveau Vector2 60 fois par
    // seconde
    private final Vector2 direction = new Vector2();
    // Direction de l'attaque, déduite du Facing (réutilisée à chaque coup)
    private final Vector2 attackDirection = new Vector2();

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
    // Une table d'animations par vue : animations.get(View.FRONT).get(State.WALK)
    private final EnumMap<View, EnumMap<State, Animation<TextureRegion>>> animations = new EnumMap<>(View.class);
    
    /**
     * États possibles du joueur. Chaque état correspond à une ligne de la
     * spritesheet, dans chacun des trois blocs de vues.
     */
    private enum State {
        IDLE, WALK, RUN, ATTACK, SHIELD, DAMAGE, HEAL, DEATH
    }

    /**
     * Vues de la spritesheet. Chaque vue est un bloc de 8 lignes (une par State) :
     * profil en lignes 0-7, face en 8-15, dos en 16-23.
     */
    private enum View {
        SIDE(0), FRONT(8), BACK(16);

        private final int firstRow;

        View(int firstRow) {
            this.firstRow = firstRow;
        }
    }

    /**
     * Direction vers laquelle le joueur regarde. LEFT et RIGHT utilisent la même
     * vue de profil : LEFT est simplement dessinée en miroir.
     * dx / dy donnent la direction unitaire correspondante (Y vers le haut),
     * utilisée pour orienter l'attaque.
     */
    public enum Facing {
        LEFT(View.SIDE, -1f, 0f),
        RIGHT(View.SIDE, 1f, 0f),
        UP(View.BACK, 0f, 1f),
        DOWN(View.FRONT, 0f, -1f);

        private final View view;
        private final float dx;
        private final float dy;

        Facing(View view, float dx, float dy) {
            this.view = view;
            this.dx = dx;
            this.dy = dy;
        }
    }


    public Player(World world, float startX, float startY) {
        super(startX, startY, BASE_SPEED, MAX_HP, HITBOX_WIDTH, HITBOX_HEIGHT, new Sword());
        super.setCollisionType(CollisionType.PLAYER);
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

        sheet = new Texture("sprites/player/player_sheet_full.png");
        // Linear lisse l'image quand elle est agrandie (Nearest donnait un rendu
        // pixelisé)
        sheet.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        TextureRegion[][] grid = TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE);

        for (View view : View.values()) {
            animations.put(view, loadViewAnimations(grid, view.firstRow));
        }
    }

    /**
     * Charge les 8 animations d'une vue. Les trois vues ont la même organisation,
     * seule la première ligne du bloc change.
     *
     * @param grid     spritesheet découpée en cases de FRAME_SIZE
     * @param firstRow première ligne du bloc de la vue (0, 8 ou 16)
     */
    private EnumMap<State, Animation<TextureRegion>> loadViewAnimations(TextureRegion[][] grid, int firstRow) {
        EnumMap<State, Animation<TextureRegion>> viewAnimations = new EnumMap<>(State.class);
        viewAnimations.put(State.IDLE, createAnimation(grid[firstRow], 8, 0.19f, Animation.PlayMode.LOOP));
        viewAnimations.put(State.WALK, createAnimation(grid[firstRow + 1], 8, 0.10f, Animation.PlayMode.LOOP));
        viewAnimations.put(State.RUN, createAnimation(grid[firstRow + 2], 8, 0.07f, Animation.PlayMode.LOOP));
        viewAnimations.put(State.ATTACK, createAnimation(grid[firstRow + 3], 7, 0.05f, Animation.PlayMode.NORMAL));
        viewAnimations.put(State.SHIELD, createAnimation(grid[firstRow + 4], 7, 0.03f, Animation.PlayMode.NORMAL));
        viewAnimations.put(State.DAMAGE, createAnimation(grid[firstRow + 5], 6, 0.07f, Animation.PlayMode.NORMAL));
        viewAnimations.put(State.HEAL, createAnimation(grid[firstRow + 6], 8, 0.065f, Animation.PlayMode.NORMAL));
        viewAnimations.put(State.DEATH, createAnimation(grid[firstRow + 7], 8, 0.12f, Animation.PlayMode.NORMAL));
        return viewAnimations;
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
        updateFightTimer(delta);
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
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direction.x += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            direction.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            direction.y -= 1;
        }
        updateFacing();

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
     * Oriente le joueur selon la direction lue.
     * En diagonale, l'axe horizontal est prioritaire : le joueur garde la vue de
     * profil, qui est la plus lisible quand il se déplace en biais.
     * Sans touche pressée, la dernière direction est conservée pour que l'idle
     * reste tourné du même côté.
     */
    private void updateFacing() {
        if (direction.x < 0) {
            facing = Facing.LEFT;
        } else if (direction.x > 0) {
            facing = Facing.RIGHT;
        } else if (direction.y > 0) {
            facing = Facing.UP;
        } else if (direction.y < 0) {
            facing = Facing.DOWN;
        }
    }

    /**
     * Lit les touches d'action. Une seule action est retenue par frame,
     * par ordre de priorité : attaque, bouclier, soin.
     * Grâce au &&, tryAttack(), raiseShield() et usePotion() ne sont appelées que si
     * leur touche vient d'être pressée : elles modifient l'état du joueur.
     *
     * @param state état calculé par le déplacement
     * @return l'état de l'action déclenchée, ou {@code state} si aucune
     */
    private State handleActionInput(State state) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && tryAttack()) {
            return State.ATTACK;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.V) && raiseShield()) {
            return State.SHIELD;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.E) && usePotion()) {
            return State.HEAL;
        }
        return state;
    }

    /**
     * Attaque dans la direction où regarde le joueur (son Facing), pour que la
     * zone de dégâts corresponde à l'animation, qui n'a que 4 orientations.
     *
     * @return true si l'attaque a eu lieu (arme prête), même si rien n'est touché
     */
    private boolean tryAttack() {
        attackDirection.set(facing.dx, facing.dy);
        return attack(attackDirection);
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
        return animations.get(facing.view).get(currentState);
    }

    // N'a de sens que pour les animations en mode NORMAL.
    // Une animation en LOOP est considérée comme finie après son premier tour.
    private boolean isAnimationFinished() {
        return getCurrentAnimation().isAnimationFinished(stateTime);
    }

    // Vrai quand le joueur est mort et que son animation de mort est terminée.
    public boolean isDeathAnimationFinished() {
        return currentState == State.DEATH && isAnimationFinished();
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
                body.getPosition().y * B2DWorldCreator.PIXELS_PER_METER - getHitboxHeight() / 2f);
        updateHitbox();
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
    // Visibilité package : appelée par update(), et accessible aux tests
    boolean raiseShield() {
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

    /* Dessine la frame actuelle de l'animation, retournée si le joueur regarde à gauche.*/
    @Override
    public void render(SpriteBatch batch) {
        TextureRegion currentFrame = getCurrentAnimation().getKeyFrame(stateTime);

        float spriteX = position.x + HITBOX_WIDTH / 2f - DRAW_SIZE / 2f;
        float spriteY = position.y - FEET_OFFSET * RENDER_SCALE;
        // Une largeur négative dessine le sprite en miroir, de droite à gauche :
        // il faut donc décaler le point de départ de la largeur du sprite.
        boolean flip = facing == Facing.LEFT;
        float drawWidth = flip ? -DRAW_SIZE : DRAW_SIZE;
        float drawX = flip ? spriteX + DRAW_SIZE : spriteX;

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
