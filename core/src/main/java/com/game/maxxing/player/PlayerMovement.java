package com.game.maxxing.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.physics.PhysicsComponent;

/**
 * Turns keyboard input into movement: running left and right (also in the air),
 * jumping, dashing and dropping down through platforms. The keys can be changed
 * with {@link #setKeys} so the settings menu can apply custom key bindings.
 */
public class PlayerMovement {

    private static final float RUN_SPEED = 5.6f * CollisionManager.TILE_SIZE;
    private static final float JUMP_HEIGHT = 3.5f * CollisionManager.TILE_SIZE;
    private static final float DASH_SPEED = 16f * CollisionManager.TILE_SIZE;
    private static final float DASH_SECONDS = 0.15f;
    private static final float DASH_COOLDOWN_SECONDS = 0.8f;
    private static final float DROP_THROUGH_SECONDS = 0.25f;

    private int leftKey = Input.Keys.LEFT;
    private int rightKey = Input.Keys.RIGHT;
    private int jumpKey = Input.Keys.UP;
    private int downKey = Input.Keys.DOWN;
    private int dashKey = Input.Keys.SHIFT_LEFT;

    private boolean facingRight = true;
    private float dashTimeLeft;
    private float dashCooldownLeft;
    private float dropThroughTimeLeft;
    private float speedMultiplier = 1f;
    private float speedBoostTimeLeft;

    /**
     * Reads the keyboard and sets the player's speed for this frame.
     *
     * @param delta   seconds since the last frame
     * @param physics physics of the player
     * @return true if the player started a jump in this frame
     */
    public boolean update(float delta, PhysicsComponent physics) {
        countDownTimers(delta);
        physics.setGravityEnabled(!isDashing());
        if (isDashing()) {
            physics.setVelocityX(facingDirection() * DASH_SPEED);
            physics.setVelocityY(0);
            return false;
        }
        physics.setVelocityX(readHorizontalInput() * RUN_SPEED * speedMultiplier);
        if (Gdx.input.isKeyJustPressed(dashKey) && dashCooldownLeft <= 0) {
            dashTimeLeft = DASH_SECONDS;
            dashCooldownLeft = DASH_COOLDOWN_SECONDS;
        }
        if ((Gdx.input.isKeyJustPressed(jumpKey) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) && physics.isOnGround())  {
            dropThroughTimeLeft = DROP_THROUGH_SECONDS;
        }
        if (Gdx.input.isKeyJustPressed(jumpKey) && physics.isOnGround()) {
            physics.jump(JUMP_HEIGHT);
            return true;
        }
        return false;
    }

    /**
     * Reads the left and right keys and remembers which way the player faces.
     *
     * @return -1 for left, 1 for right, 0 for no movement
     */
    private int readHorizontalInput() {
        int direction = 0;
        if (Gdx.input.isKeyPressed(leftKey) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            direction--;
        }
        if (Gdx.input.isKeyPressed(rightKey) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            direction++;
        }
        if (direction != 0) {
            facingRight = direction > 0;
        }
        return direction;
    }

    /**
     * Counts down the dash, drop-through and speed boost timers.
     *
     * @param delta seconds since the last frame
     */
    private void countDownTimers(float delta) {
        dashTimeLeft = Math.max(0, dashTimeLeft - delta);
        dashCooldownLeft = Math.max(0, dashCooldownLeft - delta);
        dropThroughTimeLeft = Math.max(0, dropThroughTimeLeft - delta);
        speedBoostTimeLeft = Math.max(0, speedBoostTimeLeft - delta);
        if (speedBoostTimeLeft == 0) {
            speedMultiplier = 1f;
        }
    }

    /**
     * Returns the direction the player faces as a number.
     *
     * @return 1 for right, -1 for left
     */
    private int facingDirection() {
        return facingRight ? 1 : -1;
    }

    /**
     * Makes the player run faster for a while, for example from a speed power-up.
     *
     * @param multiplier how much faster, e.g. 1.5 for 50 % faster
     * @param seconds    how long the boost lasts
     */
    public void boostSpeed(float multiplier, float seconds) {
        speedMultiplier = multiplier;
        speedBoostTimeLeft = seconds;
    }

    /**
     * Changes the keys, for example after loading custom key bindings.
     *
     * @param left  key for running left
     * @param right key for running right
     * @param jump  key for jumping
     * @param down  key for dropping through platforms
     * @param dash  key for dashing
     */
    public void setKeys(int left, int right, int jump, int down, int dash) {
        this.leftKey = left;
        this.rightKey = right;
        this.jumpKey = jump;
        this.downKey = down;
        this.dashKey = dash;
    }

    /**
     * Tells whether the player is dashing right now.
     *
     * @return true during a dash
     */
    public boolean isDashing() {
        return dashTimeLeft > 0;
    }

    /**
     * Tells whether platforms should currently be ignored.
     *
     * @return true shortly after the down key was pressed on the ground
     */
    public boolean isDroppingThrough() {
        return dropThroughTimeLeft > 0;
    }

    /**
     * Tells which way the player looks.
     *
     * @return true if facing right
     */
    public boolean isFacingRight() {
        return facingRight;
    }
}
