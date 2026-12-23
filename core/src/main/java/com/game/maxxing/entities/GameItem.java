package com.game.maxxing.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;

public class GameItem {
    public enum ItemType { KEY, EXIT, HAZARD, POWERUP }
    public enum PowerUpEffect { NONE, SPEED, SHIELD, LIFE }

    public Rectangle bounds;
    public ItemType type;
    public PowerUpEffect effect;
    public Texture texture;
    public boolean active = true;

    public GameItem(float x, float y, float w, float h, ItemType type, PowerUpEffect effect, Texture texture) {
        this.bounds = new Rectangle(x, y, w, h);
        this.type = type;
        this.effect = effect;
        this.texture = texture;
    }

    public void draw(Batch batch) {
        if (active && texture != null) {
            batch.draw(texture, bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public void dispose() {
        if (texture != null) {
            texture.dispose();
            //bjbj
        }
    }
}
