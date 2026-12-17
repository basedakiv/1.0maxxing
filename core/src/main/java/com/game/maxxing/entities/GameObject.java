package com.game.maxxing.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;

/**
 * Base class for everything that exists inside a level: the player, enemies,
 * obstacles and items. It stores position and size as one rectangle, which is
 * also used to check whether two objects touch.
 */
public abstract class GameObject implements Disposable {

    /** Position (bottom-left corner) and size of the object in world units. */
    protected final Rectangle bounds;

    /**
     * Creates an object with the given position and size.
     *
     * @param x      left edge in world units
     * @param y      bottom edge in world units
     * @param width  width in world units
     * @param height height in world units
     */
    protected GameObject(float x, float y, float width, float height) {
        this.bounds = new Rectangle(x, y, width, height);
    }

    /**
     * Updates the object once per frame.
     *
     * @param delta seconds since the last frame
     */
    public abstract void update(float delta);

    /**
     * Draws the object. Must be called between {@code batch.begin()} and {@code batch.end()}.
     *
     * @param batch sprite batch used for drawing
     */
    public abstract void render(SpriteBatch batch);

    /**
     * Checks whether this object touches another object.
     *
     * @param other the other object
     * @return true if the two rectangles overlap
     */
    public boolean overlaps(GameObject other) {
        return bounds.overlaps(other.bounds);
    }

    /**
     * Moves the object to a new position.
     *
     * @param x new left edge in world units
     * @param y new bottom edge in world units
     */
    public void setPosition(float x, float y) {
        bounds.setPosition(x, y);
    }

    /**
     * Returns the rectangle used for position and collisions.
     *
     * @return the bounds of this object
     */
    public Rectangle getBounds() {
        return bounds;
    }

    /**
     * Returns the left edge of the object.
     *
     * @return x coordinate in world units
     */
    public float getX() {
        return bounds.x;
    }

    /**
     * Returns the bottom edge of the object.
     *
     * @return y coordinate in world units
     */
    public float getY() {
        return bounds.y;
    }

    /**
     * Returns the width of the object.
     *
     * @return width in world units
     */
    public float getWidth() {
        return bounds.width;
    }

    /**
     * Returns the height of the object.
     *
     * @return height in world units
     */
    public float getHeight() {
        return bounds.height;
    }

    /**
     * Frees resources such as textures and sounds. Objects without resources
     * do not need to override this method.
     */
    @Override
    public void dispose() {
    }
}
