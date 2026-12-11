package com.basedakiv.maxxing.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Base abstract class for all objects in the game world (player, enemies, tiles, traps, items).
 * Stores position, dimensions, hitbox, and visual representation.
 */
public abstract class GameObject {

    protected Vector2 position;
    protected float width;
    protected float height;
    protected Rectangle bounds;
    protected TextureRegion texture;

    /**
     * Constructs a new GameObject at the specified coordinates with given dimensions.
     *
     * @param x       the initial X coordinate in world units
     * @param y       the initial Y coordinate in world units
     * @param width   the width of the object
     * @param height  the height of the object
     * @param texture the texture region used to render the object (can be null if animated)
     */
    public GameObject(float x, float y, float width, float height, TextureRegion texture) {
        this.position = new Vector2(x, y);
        this.width = width;
        this.height = height;
        this.texture = texture;
        this.bounds = new Rectangle(x, y, width, height);
    }

    /**
     * Updates the object's state and logic.
     *
     * @param delta time in seconds since the last frame
     */
    public abstract void update(float delta);

    /**
     * Renders the object using the provided SpriteBatch.
     *
     * @param batch the active SpriteBatch
     */
    public void render(SpriteBatch batch) {
        if (texture != null) {
            batch.draw(texture, position.x, position.y, width, height);
        }
    }

    /**
     * Synchronizes the collision hitbox position with the current object position.
     */
    protected void updateBounds() {
        bounds.setPosition(position.x, position.y);
    }

    /**
     * Checks if this object's hitbox overlaps with another GameObject's hitbox.
     *
     * @param other the other GameObject to check collision against
     * @return true if hitboxes intersect, false otherwise
     */
    public boolean overlaps(GameObject other) {
        return this.bounds.overlaps(other.bounds);
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(float x, float y) {
        this.position.set(x, y);
        updateBounds();
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public Rectangle getBounds() {
        return bounds;
    }
}
