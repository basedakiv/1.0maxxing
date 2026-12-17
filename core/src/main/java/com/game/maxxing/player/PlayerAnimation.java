
package com.game.maxxing.player;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class PlayerAnimation {

    private final Texture texture;

    public PlayerAnimation() {

        texture = new Texture("player1.png");

        texture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );
    }

    public void render(
        SpriteBatch batch,
        float x,
        float y,
        float width,
        float height,
        boolean facingRight,
        boolean damaged
    ) {

        Color previousColor = new Color(batch.getColor());

        if (damaged) {
            batch.setColor(1f, 0.3f, 0.3f, 1f);
        }

        if (facingRight) {

            batch.draw(
                texture,
                x,
                y,
                width,
                height
            );

        } else {

            batch.draw(
                texture,
                x + width,
                y,
                -width,
                height
            );
        }

        batch.setColor(previousColor);
    }

    public void dispose() {
        texture.dispose();
    }
}
