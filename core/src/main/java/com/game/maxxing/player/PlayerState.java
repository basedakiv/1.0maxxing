
package com.game.maxxing.player;

public class PlayerState {

    private int lives = 3;

    private float damageTimer = 0f;

    private static final float DAMAGE_DURATION = 1f;

    private boolean shieldActive = false;

    public void update(float deltaTime) {

        if (damageTimer > 0f) {
            damageTimer -= deltaTime;
        }
    }

    public boolean takeDamage() {

        if (isDead() || damageTimer > 0f) {
            return false;
        }

        if (shieldActive) {
            shieldActive = false;
            damageTimer = DAMAGE_DURATION;
            return false;
        }

        lives--;

        damageTimer = DAMAGE_DURATION;

        return true;
    }

    public int getLives() {
        return lives;
    }

    public void addLife() {
        lives++;
    }

    public boolean isDamaged() {
        return damageTimer > 0f;
    }

    public boolean isDead() {
        return lives <= 0;
    }

    public void activateShield() {
        shieldActive = true;
    }

    public boolean hasShield() {
        return shieldActive;
    }

    public void reset() {
        lives = 3;
        damageTimer = 0f;
        shieldActive = false;
    }
}
