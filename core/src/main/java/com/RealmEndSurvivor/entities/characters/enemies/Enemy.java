package com.RealmEndSurvivor.entities.characters.enemies;

import java.lang.Thread.State;
import java.util.EnumMap;

import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.entities.characters.Player;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

public abstract class Enemy extends Character {

    enum State {
        IDLE, RUN, ATTACK, DAMAGE, DEATH
    }

    Player target = null;
    float rangeAttack = 50f;
    float cooldown;
    Integer damage;
    Integer facing = 1;
    float detectionRange = 150f;
    float stateTime = 0f;
    // private Rectangle hitbox;

    protected final EnumMap<State, Animation<TextureRegion>> animations = new EnumMap<>(State.class);

    // Constructeur par défaut
    public Enemy(float x, float y, float speed, int maxHp, Integer damage, Integer width,
            Integer height) {
        super(x, y, speed, maxHp, width, height);
        this.damage = damage;
        super.setCollisionType(CollisionType.ENEMY);

        // this.cooldown = cooldown;
        // this.hitbox = new Rectangle(x, y, width, height);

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
            attack(); // Call attack method to inflict damage to the target
        }
    }

    @Override
    protected void attack() {
        Rectangle attackBox = new Rectangle(getPosition().x + facing * 20, getPosition().y, getHitboxWidth(),
                getHitboxHeight());
        // if (attackBox.overlaps(target.hitbox)) {
        // target.takeDamage(damage);
        // }
    }

    // GET et SET target attribut
    public Player getTarget() {
        return target;
    }

    public void setTarget(Player target) {
        this.target = target;
    }

    abstract void update(float delta);

    // public Rectangle getHitbox() {
    // return hitbox;
    // }

}
