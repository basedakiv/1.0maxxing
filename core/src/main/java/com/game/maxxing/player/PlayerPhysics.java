
package com.game.maxxing.player;

public class PlayerPhysics {

    private static final float GRAVITY = 18.75f;
    private static final float JUMP_FORCE = 7.5f;
    private static final float MAX_FALL_SPEED = 15f;

    private float velocityY = 0f;

    private boolean grounded = false;

    public void update(float deltaTime) {

        velocityY -= GRAVITY * deltaTime;

        if (velocityY < -MAX_FALL_SPEED) {
            velocityY = -MAX_FALL_SPEED;
        }
    }

    public void jump() {

        if (grounded) {
            velocityY = JUMP_FORCE;
            grounded = false;
        }
    }

    public void land() {
        velocityY = 0f;
        grounded = true;
    }

    public void leaveGround() {
        grounded = false;
    }

    public void hitCeiling() {
        velocityY = 0f;
    }

    public void drop() {
        grounded = false;
        velocityY = -2f;
    }

    public float getVelocityY() {
        return velocityY;
    }

    public boolean isGrounded() {
        return grounded;
    }

    public boolean isFalling() {
        return velocityY < 0f;
    }

    public boolean isJumping() {
        return velocityY > 0f;
    }
}
