package com.RealmEndSurvivor.entities.characters.enemies;

import java.util.EnumMap;

import com.RealmEndSurvivor.entities.GameObject;
import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.entities.characters.Player;
import com.RealmEndSurvivor.world.B2DWorldCreator;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;

public abstract class Enemy extends Character {

    enum State {
        IDLE, RUN, ATTACK, DAMAGE, DEATH
    }

    private Player target;
    private float rangeAttack = 50f;
    private Integer damage;
    private Integer facing = 1;
    protected float stateTime = 0f;
    protected State currentState = State.RUN;
    protected Body body;

    protected final EnumMap<State, Animation<TextureRegion>> animations = new EnumMap<>(State.class);

    // Constructeur par défaut
    public Enemy(World world, float x, float y, float speed, int maxHp, Integer damage, Integer width,
            Integer height) {
        super(x, y, speed, maxHp, width, height);
        this.damage = damage;
        super.setCollisionType(CollisionType.ENEMY);

    }

    @Override
    protected void attack(Character player) {
        player.takeDamage(damage);
    }

    // Si le monstre est proche de la cible
    public void onContact() {
        float dist = getPosition().dst(target.getPosition());
        if (target == null
                || !target.isAlive()
                || !isAlive()) {
            return;
        }
        if (dist <= rangeAttack) {
            attack(target); // Call attack method to inflict damage to the target
        } else {
            setState(State.RUN);
        }
    }

    // SET target attribut
    public Player getTarget() {
        return target;
    }

    // SET target attribut
    public void setTarget(Player target) {
        this.target = target;
    }

    public void setDamage(Integer damage) {
        this.damage = damage;
    }

    /**
     * Met à jour le joueur selon son état actuel.
     * Un seul bloc s'exécute par frame : un joueur mort ou en pleine action
     * ne lit pas les touches de déplacement.
     *
     * @param delta temps écoulé depuis la dernière frame, en secondes
     */
    public void update(Player player, float delta) {
        updateFightTimer(delta);
        switch (currentState) {
            case DEATH:
                updateDeath(delta);
                break;
            case ATTACK:
                onContact();
                break;
            case DAMAGE:
                break;
            case RUN:
                moveToTarget();
                break;
            default:
                updateFreeState(delta); // IDLE, WALK, RUN
                break;
        }
    }

    private void moveToTarget() {
        Vector2 direction = target.getPosition().cpy().sub(position);
        if (direction.len() > rangeAttack && !collidesWith(target)) {
            direction.nor().scl(getSpeed() / B2DWorldCreator.PIXELS_PER_METER);
            body.setLinearVelocity(direction);
        } else {
            body.setLinearVelocity(0f, 0f);
            setState(State.ATTACK);
        }
    }

    private void updateFreeState(float delta) {
        if (currentState == State.ATTACK || currentState == State.DAMAGE
                || currentState == State.DEATH) {
            body.setLinearVelocity(0f, 0f);
        }
        applyStateTransition(currentState, delta);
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
        body.setLinearVelocity(0f, 0f);
        stateTime += delta;
    }

    public void syncPositionFromPhysics() {
        position.set(body.getPosition().x * B2DWorldCreator.PIXELS_PER_METER - getHitboxWidth() / 2f,
                body.getPosition().y * B2DWorldCreator.PIXELS_PER_METER - getHitboxHeight() / 2f);
        updateHitbox();
    }

    public void setState(State state) {
        this.currentState = state;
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
            }
        }
    }

    

}
