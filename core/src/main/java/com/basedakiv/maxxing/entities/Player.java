package com.basedakiv.maxxing.entities;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Player {
    private float x;
    private float y;
    private float speed = 150f;
    private float velocityY = 0f;
    private int lives = 3;

    public Player(float x, float y) {
        this.x = x;
        this.y = y;

    }
    public void move(float deltaTime) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            x -= speed * deltaTime;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            x += speed * deltaTime;
        }
    }
}
