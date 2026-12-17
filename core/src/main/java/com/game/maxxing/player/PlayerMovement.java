
package com.game.maxxing.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class PlayerMovement {

    private float speed = 3f;

    private boolean facingRight = true;

    public float getHorizontalVelocity() {

        float velocityX = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            velocityX -= speed;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            velocityX += speed;
        }

        if (velocityX < 0) {
            facingRight = false;
        } else if (velocityX > 0) {
            facingRight = true;
        }

        return velocityX;
    }

    public boolean wantsToJump() {
        return Gdx.input.isKeyJustPressed(Input.Keys.UP)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    public boolean wantsToDrop() {
        return Gdx.input.isKeyJustPressed(Input.Keys.DOWN);
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }
}
