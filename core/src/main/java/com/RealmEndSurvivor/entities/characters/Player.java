    package com.RealmEndSurvivor.entities.characters;

    import com.badlogic.gdx.Gdx;
    import com.badlogic.gdx.Input;
    import com.badlogic.gdx.graphics.Texture;
    import com.badlogic.gdx.graphics.g2d.Animation;
    import com.badlogic.gdx.graphics.g2d.SpriteBatch;
    import com.badlogic.gdx.graphics.g2d.TextureRegion;
    import com.badlogic.gdx.math.Vector2;
    import com.badlogic.gdx.utils.Array;
    import com.badlogic.gdx.utils.Disposable;

    public class Player extends Character implements Disposable {   
        
        private static final int POTION_HEAL_AMOUNT = 50;
        private static final int MAX_SHIELD_HP = 100;
        
        public enum State {
            IDLE, WALK, RUN, ATTACK, SHIELD, DAMAGE, HEAL, DEATH
        }

        private State currentState = State.IDLE;
        private float stateTime = 0f;
        private boolean facingLeft = false;

        private final Vector2 direction = new Vector2();

        private int shieldHp;
        private boolean shieldRaised;
        private int nbPotions;
        private int maxPotions;
        private float inGrassTimer;
        private boolean isCoughing;
        private int activeWeaponIndex;
        private int coinsCollected;

        // --- Animations ---
        private Texture sheet;
        private Animation<TextureRegion> idleAnim, walkAnim, runAnim, attackAnim;
        private Animation<TextureRegion> shieldAnim, damageAnim, healAnim, deathAnim;
            

        public Player() {
            super(0,0, 100f, 100, 30, 50);
            this.shieldHp = MAX_SHIELD_HP;
            this.shieldRaised = false;
            this.maxPotions = 2;
            this.nbPotions = this.maxPotions;
            this.inGrassTimer = 3f;
            this.isCoughing = false;
            this.activeWeaponIndex = 0;
            this.coinsCollected = 0;
            super.setCollisionType(CollisionType.PLAYER);

            sheet = new Texture("sprites/player/player_sheet.png");
            sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            TextureRegion[][] grid = TextureRegion.split(sheet, 96, 96);
            
            idleAnim   = createAnimation(grid[0], 6, 0.25f, Animation.PlayMode.LOOP);
            walkAnim   = createAnimation(grid[1], 8, 0.10f, Animation.PlayMode.LOOP);
            runAnim    = createAnimation(grid[2], 8, 0.07f, Animation.PlayMode.LOOP);
            attackAnim = createAnimation(grid[3], 7, 0.05f, Animation.PlayMode.NORMAL);
            shieldAnim = createAnimation(grid[4], 4, 0.05f, Animation.PlayMode.NORMAL);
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

            // --- TEST ---
            if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
                takeDamage(10);
                Gdx.app.log("Player", "HP: " + getHp() + "Shield: " + getShieldHp() + "| Potions: " + getNbPotions());
            }



            if (currentState == State.DEATH) {
                stateTime += delta;
                return;
            }

            if (currentState == State.SHIELD){
                stateTime += delta;
                if (!Gdx.input.isKeyPressed(Input.Keys.V) || !shieldRaised) {
                    lowerShield();
                    currentState = State.IDLE;
                    stateTime = 0f;
                }
                return;
            }

            // Interdiction de tout mouvement ou nouvelle action jusqu'à la fin de l'animation (attaque, dégât, soin).
            if (currentState == State.ATTACK || currentState == State.DAMAGE || currentState == State.HEAL) {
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
            if (isMoving) {
                boolean isRunning = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
                newState = isRunning ? State.RUN : State.WALK;
                float currentSpeed = isRunning ? getSpeed() * 2.0f : getSpeed();

                move(direction, currentSpeed, delta);
            } else if (currentState == State.WALK || currentState == State.RUN) {
                newState = State.IDLE;
            }
            
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                // Déclencher une attaque (prioritaire sur le mouvement)
                newState = State.ATTACK;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.V) && raiseShield()) {
                // Déclencher un bouclier (prioritaire sur le mouvement)
                newState = State.SHIELD;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E) && usePotion()) {
                // Déclencher un soin (prioritaire sur le mouvement)
                newState = State.HEAL;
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
                default:     return false;
            }
        }

        @Override
        public void move(Vector2 direction, float speed) {
            move(direction, speed, Gdx.graphics.getDeltaTime());
        }
        
        @Override 
        public void attack() {
            // Logique d'attaque
        }

        // -- Heal --
        private boolean usePotion() {
            if (nbPotions <= 0 || !isAlive() || getHp() >= getMaxHp()) {
                return false;
            }
            nbPotions--;
            heal(POTION_HEAL_AMOUNT);
            Gdx.app.log("Player", "HP: " + getHp() + " | Potions: " + getNbPotions());
            return true;
        }

        // -- Shield --
        private boolean raiseShield() {
            if (!isAlive() || shieldHp <= 0 || shieldRaised){
                return false;
            }
            shieldRaised = true;
            return true;
        }

        private void lowerShield() {
            shieldRaised = false;
        }

        // -- Damage --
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
                if (!isAlive()){
                    currentState = State.DEATH;
                } else {
                    currentState = State.DAMAGE;
                }
                stateTime = 0f;
            }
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
        }
        // --- Getters et Setters
        public int getShieldHp() {
            return shieldHp;
        }

        public int getMaxShieldHp() {
            return MAX_SHIELD_HP;
        }

        public int getNbPotions(){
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

    }
