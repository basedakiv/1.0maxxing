
package com.game.maxxing.player;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Player {

    private float x;
    private float y;

    private static final float SCALE = 1f / 32f;

    private static final float WIDTH = 16f * SCALE;
    private static final float HEIGHT = 16f * SCALE;

    private float velocityX;

    private final PlayerMovement movement;
    private final PlayerPhysics physics;
    private final PlayerAnimation animation;
    private final PlayerState state;

    private final Rectangle bounds;

    public Player(float x, float y) {

        this.x = x;
        this.y = y;

        movement = new PlayerMovement();
        physics = new PlayerPhysics();
        animation = new PlayerAnimation();
        state = new PlayerState();

        bounds = new Rectangle(
            x, y, WIDTH, HEIGHT
        );
    }

    public void update(float deltaTime) {

        if (state.isDead()) {
            return;
        }

        state.update(deltaTime);

        velocityX = movement.getHorizontalVelocity();

        x += velocityX * deltaTime;

        if (movement.wantsToJump()) {
            physics.jump();
        }

        physics.update(deltaTime);

        y += physics.getVelocityY() * deltaTime;

        // Temporary ground for testing.
        // Replace with level collision later.

        if (y <= 0f) {
            y = 0f;
            physics.land();
        } else {
            physics.leaveGround();
        }

        bounds.setPosition(x, y);
    }

    public void render(SpriteBatch batch) {

        animation.render(
            batch,
            x,
            y,
            WIDTH,
            HEIGHT,
            movement.isFacingRight(),
            state.isDamaged()
        );
    }

    public boolean takeDamage() {
        return state.takeDamage();
    }

    public int getLives() {
        return state.getLives();
    }

    public boolean isDead() {
        return state.isDead();
    }

    public void addLife() {
        state.addLife();
    }

    public void activateShield() {
        state.activateShield();
    }

    public void setSpeed(float speed) {
        movement.setSpeed(speed);
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getWidth() {
        return WIDTH;
    }

    public float getHeight() {
        return HEIGHT;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isGrounded() {
        return physics.isGrounded();
    }

    public boolean isMoving() {
        return velocityX != 0f;
    }

    public boolean wantsToDrop() {
        return movement.wantsToDrop();
    }

    public void setPosition(float x, float y) {

        this.x = x;
        this.y = y;

        bounds.setPosition(x, y);
    }

    public void dispose() {
        animation.dispose();
    }
}

