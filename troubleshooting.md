# Troubleshooting


## Hitbox
If you want see the hitbox of all Charaters, add this code in GameScreen.java, between step 4 and 5 of render method.



**Imports:**
```java
import com.RealmEndSurvivor.entities.GameObject;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;

```
**Code:**
```java
gameWorld.shape.setProjectionMatrix(camera.combined);
gameWorld.shape.begin(ShapeType.Line);
gameWorld.shape.setColor(Color.MAGENTA);
for (GameObject gameObject : gameWorld.gameObjects) {
    Rectangle h = gameObject.getHitbox();
    gameWorld.shape.rect(h.x, h.y, h.width, h.height);
}
gameWorld.shape.end();

```

