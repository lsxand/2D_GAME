package com.RealmEndSurvivor.entities.characters.enemies;

import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.entities.characters.Player;
import com.badlogic.gdx.math.Rectangle;

public abstract class Enemy extends Character {

    enum State {
        IDLE, CHASE, ATTACK
    }

    private Player target = null;
    private float rangeAttack = 50f;
    protected float cooldown;
    private Integer damage;
    protected State state = State.IDLE;
    private Integer facing = 1;
    private float detectionRange = 150f;
    private Rectangle hitbox;
    private float speed;

    // Default constructor
    public Enemy(float x, float y, float speed, int maxHp, Integer damage, float cooldown, Integer width,
            Integer height) {
        super(x, y, speed, maxHp, width, height);
        this.damage = damage;
        this.cooldown = cooldown;
        this.hitbox = new Rectangle(x, y, width, height);

    }

    // Second constructor
    public Enemy(float x, float y, float speed, int hp, int maxHp, Integer damage, float cooldown, Integer rangeAttack,
            Integer width,
            Integer height) {
        super(x, y, speed, maxHp, width, height);
        this.damage = damage;
        this.rangeAttack = rangeAttack;
        this.cooldown = cooldown;
        this.hitbox = new Rectangle(x, y, width, height);

    }

    // If enemy is close to the target
    public void onContact() {
        float dist = getPostion().dst(target.getPostion());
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
        Rectangle attackBox = new Rectangle(getPostion().x + facing * 20, getPostion().y, getWidth(), getHeight());
        // if (attackBox.overlaps(target.hitbox)) {
        //     target.takeDamage(damage);
        // }
    }

    
    // GET and SET target attribut
    public Player getTarget() {
        return target;
    }

    public void setTarget(Player target) {
        this.target = target;
    }

    // GET cooldown attribut
    public float getCooldown() {
        return cooldown;
    }

    // GET and SET state attribut
    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    void update(float delta) {
        float dist = super.getPostion().dst(target.getPostion());

        if (getPostion().x > 0)
            facing = 1;
        else
            facing = -1;

        // switch (state) {
        //     case IDLE:
        //         if (dist < detectionRange)
        //             state = State.CHASE;
        //         break;
        //     case CHASE:
        //         move(postion, delta);
        //         if (dist <= rangeAttack)
        //             state = State.ATTACK;
        //         else if (dist > detectionRange)
        //             state = State.IDLE;
        //         break;
        //     case ATTACK:
        //     if (cooldown <= 0) {
        //     attack();
        //     cooldown = attackDelay;
        //     }
        //     if (dist > rangeAttack)
        //     state = State.CHASE;
        //     break;
        // }
        // cooldown -= delta;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }
}
