
package com.RealmEndSurvivor.entities;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Classe mère de tout objet présent dans le monde du jeu (joueur, ennemis...).
 * Gère la position, la hitbox utilisée pour les collisions et le type de
 * collision qui permet de savoir qui peut toucher qui.
 */
public abstract class GameObject {

    // Liste de tous les objets créés : sert à tester les collisions et les attaques
    public static final List<GameObject> allObjectsInstanced = new ArrayList<>();

    // Catégorie de l'objet : une arme ne blesse que les objets d'une autre catégorie
    public enum CollisionType {
        PLAYER,
        ENEMY,
        MAP_OBJECT,
        MAP_LIMIT
    }

    // Coin bas-gauche de l'objet, en pixels
    protected Vector2 position;
    // Rectangle de collision, recalé sur la position à chaque déplacement
    protected Rectangle hitbox = null;
    private CollisionType collisionType;
    // false : l'objet est ignoré par les collisions (ex. ennemi mort)
    private boolean onCollision = true;

    /**
     * Crée un objet collisionnable et l'ajoute à la liste globale.
     *
     * @param x      position x (coin bas-gauche), en pixels
     * @param y      position y (coin bas-gauche), en pixels
     * @param width  largeur de la hitbox
     * @param height hauteur de la hitbox
     */
    public GameObject(float x, float y, Integer width, Integer height) {
        this.position = new Vector2(x, y);
        this.hitbox = new Rectangle(position.x, position.y, width, height);
        allObjectsInstanced.add(this);
        updateHitbox();

    }

    // Variante pour un objet sans collision
    public GameObject(float x, float y, Integer width, Integer height, boolean onCollision) {
        this.position = new Vector2(x, y);
        this.onCollision = false;
        allObjectsInstanced.add(this);
        updateHitbox();
    }

    public Vector2 getPosition() {
        return position;
    }

    // Chaque objet sait se dessiner lui-même
    public abstract void render(SpriteBatch batch);

    // Replace la hitbox sur la position actuelle
    public void updateHitbox() {
        hitbox.setPosition(position.x, position.y);
    }

    public float getHitboxWidth() {
        return hitbox.getWidth();
    }

    public float getHitboxHeight() {
        return hitbox.getHeight();
    }

    // Vrai si les deux objets ont les collisions actives et que leurs hitbox se chevauchent
    public boolean collidesWith(GameObject other) {
        return this.onCollision
                && other.onCollision
                && this.hitbox.overlaps(other.hitbox);
    }

    /**
     * Teste si l'objet toucherait un autre objet s'il était déplacé en (x, y).
     * Permet de vérifier un déplacement avant de l'appliquer.
     */
    public boolean collidesAt(float x, float y) {
        Rectangle futureHitbox = new Rectangle(
                x,
                y,
                hitbox.width,
                hitbox.height);
        for (GameObject object : allObjectsInstanced) {
            if (object == this || !object.onCollision) {
                continue;
            }

            if (futureHitbox.overlaps(object.hitbox)) {
                return true;
            }
        }
        return false;
    }

    public CollisionType getCollisionType() {
        return collisionType;
    }

    public void setCollisionType(CollisionType collisionType) {
        this.collisionType = collisionType;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    // Active ou désactive les collisions de l'objet
    protected void setCollision(boolean onCollision) {
        this.onCollision = onCollision;
    }
}