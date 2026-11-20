package com.RealmEndSurvivor.weapons;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import com.RealmEndSurvivor.entities.characters.Character;
import com.RealmEndSurvivor.entities.GameObject;

/**
 * Arme générique. Une attaque place une zone de dégâts carrée devant le porteur
 * et blesse tous les personnages vivants d'une autre catégorie qui s'y trouvent.
 * Un cooldown empêche d'attaquer en boucle.
 */
public abstract class Weapon {

    // *** ATTRIBUTES ***
    private final String name;
    private final int damage;
    private final float attackCooldown;
    private final float range;
    // Temps restant avant la prochaine attaque possible
    private float attackTimer;
    // Zone touchée par la dernière attaque (réutilisée pour éviter les allocations)
    private final Rectangle damageArea = new Rectangle();
    private final Vector2 offset = new Vector2();
    
    // *** Constructor ***
    protected Weapon(String name, int damage, float cooldown, float range) {
        this.name = name;
        this.damage = damage;
        this.attackCooldown = cooldown;
        this.range = range;
    }

    // Centre la zone de dégâts à `range` pixels du centre du porteur, dans la direction visée
    private void placeDamageArea(Character owner, Vector2 direction){
        offset.set(direction).nor().scl(range);
        float centerX = owner.getPosition().x + owner.getHitboxWidth()/2f + offset.x;
        float centerY = owner.getPosition().y + owner.getHitboxHeight()/2f + offset.y;
        float size = range;
        damageArea.set(centerX - size/2f, centerY - size/2f, size, size);
    }

    /**
     * Inflige les dégâts à tous les personnages dans la zone, sauf le porteur,
     * les morts et ceux de la même catégorie (pas de tir ami).
     *
     * @return nombre de cibles touchées
     */
    private int applyDamage(Character owner){
        int targetsHit = 0;
        for (GameObject object : GameObject.allObjectsInstanced) {
            if (!(object instanceof Character)) {
                continue;
            }

            Character target = (Character) object;
            if (target == owner) {
                continue;
            }

            if (!target.isAlive()){
                continue;
            }

            if (target.getCollisionType() == owner.getCollisionType()) {
                continue;
            }

            if (damageArea.overlaps(target.getHitbox())) {
                target.takeDamage(damage);
                targetsHit++;
            }
        }
        return targetsHit;
    }

    /**
     * Lance une attaque si l'arme est prête et qu'une direction est donnée.
     *
     * @return true si l'attaque a eu lieu
     */
    public boolean attack(Character owner, Vector2 direction){
        if (!canAttack() || direction.isZero()){
            return false;
        }
        placeDamageArea(owner, direction);
        applyDamage(owner);
        startAttackCooldown();
        return true;
    }

    // Fait avancer le cooldown, à appeler à chaque frame
    public void updateCooldown(float delta) {
        if (this.attackTimer > 0f) {
            this.attackTimer -= delta;
        }
    }

    private boolean canAttack() {
        return attackTimer <= 0;
    }

    private void startAttackCooldown() {
        attackTimer = attackCooldown;
    }

    // *** GETTERS ***
    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public Rectangle getDamageArea() {
        return damageArea;
    }

    public float getCooldown() {
        return attackCooldown;
    }

    public float getRange() {
        return range;
    }
}
