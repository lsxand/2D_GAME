package com.RealmEndSurvivor.entities.characters.enemies;

import java.util.EnumMap;

import com.RealmEndSurvivor.ai.FlowField;
import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.weapons.Weapon;
import com.RealmEndSurvivor.world.B2DWorldCreator;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.graphics.Texture;

/**
 * Base de tous les ennemis : poursuit le joueur en contournant les murs,
 * l'attaque quand il est à portée et gère ses états (course, attaque, dégât, mort).
 * Les sous-classes ne définissent que leurs stats et leurs animations.
 */
public abstract class Enemy extends Character {

    protected enum State {
        IDLE, RUN, ATTACK, DAMAGE, DEATH
    }

    protected Texture sheet;
    private Player target;
    private FlowField flowField; // carte des distances partagée, donnée par GameWorld
    private final Vector2 direction = new Vector2();
    private final Vector2 toTarget = new Vector2();
    private final float damageCooldown = 0.5f;
    private float damageCooldownBuffer;
    protected float stateTime = 0f;
    protected State currentState = State.RUN;
    protected Body body;
    private boolean facingLeft = false;
    protected final EnumMap<State, Animation<TextureRegion>> animations = new EnumMap<>(State.class);

    // Constructeur par défaut
    public Enemy(World world, Integer x, Integer y, float speed, Integer maxHp, Integer width,
            Integer height, Weapon weapon) {
        super(x, y, speed, maxHp, width, height, weapon);
        super.setCollisionType(CollisionType.ENEMY);
    }

    // Calcule le vecteur entre le centre de l'ennemi et le centre du joueur
    private void updateToTarget() {
        float targetCenterX = target.getPosition().x + target.getHitboxWidth() / 2f;
        float targetCenterY = target.getPosition().y + target.getHitboxHeight() / 2f;
        float myCenterX = getPosition().x + getHitboxWidth() / 2f;
        float myCenterY = getPosition().y + getHitboxHeight() / 2f;
        toTarget.set(targetCenterX - myCenterX, targetCenterY - myCenterY);
    }

    // Si le monstre est proche de la cible
    public void onContact() {
        if (target == null || !target.isAlive() || !isAlive()) {
            return;
        }
        updateToTarget();
        if (isTargetInReach()) {
            if (attack(toTarget)) {
                stateTime = 0f;
            }
        } else {
            setState(State.RUN);
        }
    }

    /**
     * Distance entre les BORDS des deux hitbox (0 si elles se touchent).
     * On ne mesure pas de centre à centre : un ennemi haut de 60 px collé
     * au-dessus du joueur aurait déjà ses centres à 55 px, au-delà de la portée
     * des poings (50 px), et n'attaquerait jamais.
     */
    private float distanceToTarget() {
        Rectangle me = getHitbox();
        Rectangle other = target.getHitbox();
        float dx = Math.max(0f, Math.max(other.x - (me.x + me.width), me.x - (other.x + other.width)));
        float dy = Math.max(0f, Math.max(other.y - (me.y + me.height), me.y - (other.y + other.height)));
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * La zone de dégâts de l'arme est un carré de côté "range" centré à "range"
     * du centre de l'ennemi : elle couvre au moins range / 2 au-delà de son bord,
     * quel que soit le côté d'où vient le joueur.
     */
    private boolean isTargetInReach() {
        return distanceToTarget() <= getWeapon().getRange() / 2f;
    }

    // SET target attribut
    public Player getTarget() {
        return target;
    }

    // SET target attribut
    public void setTarget(Player target) {
        this.target = target;
    }

    public void setFlowField(FlowField flowField) {
        this.flowField = flowField;
    }

    /**
     * Met à jour le joueur selon son état actuel.
     * Un seul bloc s'exécute par frame : un joueur mort ou en pleine action
     * ne lit pas les touches de déplacement.
     *
     * @param delta temps écoulé depuis la dernière frame, en secondes
     */
    public void update(Player player, float delta) {
        updateFacing();
        updateFightTimer(delta);
        stateTime += delta;
        switch (currentState) {
            case DEATH:
                updateDeath(delta);
                break;
            case ATTACK:
                onContact();
                break;
            case DAMAGE:
                if (damageCooldownBuffer > 0f) {
                    body.setLinearVelocity(0, 0);
                    damageCooldownBuffer -= delta;
                } else {
                    changeState(State.RUN);
                }
                break;
            case RUN:
                moveToTarget();
                break;
            default:
                updateFreeState(delta);
                break;
        }
    }

    /**
     * Avance vers le joueur tant qu'il est hors de portée.
     * Une fois à portée (ou au contact), s'arrête et passe en ATTACK.
     */
    private void moveToTarget() {
        updateToTarget();
        float speed = getSpeed() / B2DWorldCreator.PIXELS_PER_METER;

        if (!isTargetInReach() && !collidesWith(target)) {
            float myCenterX = getPosition().x + getHitboxWidth() / 2f;
            float myCenterY = getPosition().y + getHitboxHeight() / 2f;
            // Suit la carte des distances pour contourner les murs.
            // Pas de chemin connu (même case que le joueur) : tout droit vers lui.
            if (flowField == null || !flowField.getDirection(myCenterX, myCenterY, direction)) {
                direction.set(toTarget).nor();
            }
            body.setLinearVelocity(direction.x * speed, direction.y * speed);
        } else {
            body.setLinearVelocity(0f, 0f);
            setState(State.ATTACK);
        }
    }

    private void updateFreeState(float delta) {
        if (currentState == State.ATTACK || currentState == State.DAMAGE
                || currentState == State.DEATH) {
            body.setLinearVelocity(0f, 0f);
            applyStateTransition(currentState, delta);
        }
        applyStateTransition(State.RUN, delta);
    }

    // Nouvel état : l'animation repart du début. Même état : elle continue.
    private void applyStateTransition(State newState, float delta) {
        if (currentState != newState) {
            changeState(newState);
        } else {
            stateTime += delta;
        }
    }

    private void changeState(State newState) {
        currentState = newState;
        stateTime = 0f;
    }

    private void updateDeath(float delta) {
        die();
    }

    // Recopie la position du corps Box2D (en mètres, au centre) vers la position du jeu (en pixels, coin bas-gauche)
    public void syncPositionFromPhysics() {
        position.set(body.getPosition().x * B2DWorldCreator.PIXELS_PER_METER - getHitboxWidth() / 2f,
                body.getPosition().y * B2DWorldCreator.PIXELS_PER_METER - getHitboxHeight() / 2f);
        updateHitbox();
    }

    // Choisit le côté vers lequel l'ennemi regarde, pour retourner le sprite
    private void updateFacing() {
        float vx = body.getLinearVelocity().x;
        if (currentState == State.ATTACK && target != null) {
            updateToTarget();
            if (Math.abs(toTarget.x) > 0.5f) {
                facingLeft = toTarget.x < 0f;   // regarde le joueur
            }
        } else if (Math.abs(vx) > 0.01f) {
            facingLeft = vx < 0f;               // regarde où il marche
        }
        // sinon : on garde la direction précédente
    }

    public boolean isFacingLeft() {
        return facingLeft;
    }

    public void setState(State state) {
        if (currentState != state) {
            changeState(state);
        }
    }

    /**
     * Applique des dégâts à l'ennemi.
     * 
     * @param amount dégâts reçus
     */
    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || !target.isAlive()) {
            return;
        } else {
            super.takeDamage(amount);
            if (!isAlive()) {
                changeState(State.DEATH);
            } else {
                changeState(State.DAMAGE);
                damageCooldownBuffer = damageCooldown;
            }
        }
    }

    // Vrai quand l'ennemi est mort et que son animation de mort est finie : il peut être retiré
    public boolean isDeathAnimationFinished() {
        return currentState == State.DEATH
                && animations.get(State.DEATH).isAnimationFinished(stateTime);
    }

    // private Animation<TextureRegion> getCurrentAnimation() {
    // return animations.get(currentState);
    // }
    // // Animation terminée générique
    // private boolean isAnimationFinished() {
    // return getCurrentAnimation().isAnimationFinished(stateTime);
    // }

    public Body getBody() {
        return body;
    }

    // Arrête l'ennemi et le sort du monde : plus de collision ni de physique
    public void die() {
        body.setLinearVelocity(0f, 0f);
        allObjectsInstanced.remove(this);
        setCollision(false);
        body.setActive(false);
    }

    /**
     * Crée le corps physique Box2D de l'ennemi, de la taille de sa hitbox.
     * À appeler à la fin du constructeur des sous-classes.
     */
    protected void createBodyForm(World world) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(
                (position.x + getHitboxWidth() / 2f) / B2DWorldCreator.PIXELS_PER_METER,
                (position.y + getHitboxHeight() / 2f) / B2DWorldCreator.PIXELS_PER_METER);
        bodyDef.fixedRotation = true;
        bodyDef.linearDamping = 10f;
        body = world.createBody(bodyDef);

        PolygonShape bodyShape = new PolygonShape();
        bodyShape.setAsBox(
                getHitboxWidth() / 2f / B2DWorldCreator.PIXELS_PER_METER,
                getHitboxHeight() / 2f / B2DWorldCreator.PIXELS_PER_METER);
        body.createFixture(bodyShape, 1f);

        bodyShape.dispose();
        body.setUserData(this);
    }

    public void dispose(){
        if (sheet != null) {
            sheet.dispose();
            sheet = null;
        }
    }
}
