package com.game.maxxing.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

/**
 * Base class for everything that exists inside a level: the player, enemies,
 * obstacles and items. It stores position and size as one rectangle, which is
 * also used to check whether two objects touch.
 */
public abstract class GameObject implements Disposable {

    /** Reusable vector so that {@link #getPosition()} does not create garbage every frame. */
    protected static final Vector2 TMP_VEC2 = new Vector2();

    /** Position (bottom-left corner) and size of the object in world units. */
    protected final Rectangle rect;

    /** Image drawn by {@link #draw(Batch)}; may be null for objects that draw themselves. */
    protected Texture texture;

    /**
     * Creates an object with a texture.
     *
     * @param x       left edge in world units
     * @param y       bottom edge in world units
     * @param w       width in world units
     * @param h       height in world units
     * @param texture image to draw, or null
     */
    public GameObject(float x, float y, float w, float h, Texture texture) {
        this.rect = new Rectangle(x, y, w, h);
        this.texture = texture;
    }

    /**
     * Creates an object without a texture.
     *
     * @param x left edge in world units
     * @param y bottom edge in world units
     * @param w width in world units
     * @param h height in world units
     */
    public GameObject(float x, float y, float w, float h) {
        this(x, y, w, h, null);
    }

    /**
     * Updates the object once per frame.
     *
     * @param deltaTime seconds since the last frame
     */
    public abstract void update(float deltaTime);

    /**
     * Draws the texture over the whole rectangle. Subclasses with animations override this.
     * Must be called between {@code batch.begin()} and {@code batch.end()}.
     *
     * @param batch batch used for drawing
     */
    public void draw(Batch batch) {
        if (texture == null) {
            return;
        }
        batch.draw(texture, rect.x, rect.y, rect.width, rect.height);
    }

    /**
     * Draws the outline of the rectangle, useful to see hitboxes while testing.
     *
     * @param shapeRenderer shape renderer, between {@code begin()} and {@code end()}
     * @param color         color of the outline
     */
    public void drawDebug(ShapeRenderer shapeRenderer, Color color) {
        shapeRenderer.setColor(color);
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    /**
     * Checks whether this object touches another object.
     *
     * @param other the other object
     * @return true if the two rectangles overlap
     */
    public boolean overlaps(GameObject other) {
        return rect.overlaps(other.rect);
    }

    /**
     * Writes the centre of the object into the given vector.
     *
     * @param out vector that receives the centre
     * @return the same vector, for chaining
     */
    public Vector2 getCenter(Vector2 out) {
        out.set(rect.x + rect.width * 0.5f, rect.y + rect.height * 0.5f);
        return out;
    }

    /**
     * Returns the bottom-left corner. The vector is shared, so copy it if you keep it.
     *
     * @return the position in world units
     */
    public Vector2 getPosition() {
        return TMP_VEC2.set(rect.x, rect.y);
    }

    /**
     * Moves the object to a new position.
     *
     * @param x new left edge in world units
     * @param y new bottom edge in world units
     */
    public void setPosition(float x, float y) {
        rect.setPosition(x, y);
    }

    /**
     * Returns the rectangle used for position and collisions.
     *
     * @return the bounds of this object
     */
    public Rectangle getBounds() {
        return rect;
    }

    /**
     * Returns the left edge of the object.
     *
     * @return x coordinate in world units
     */
    public float getX() {
        return rect.x;
    }

    /**
     * Returns the bottom edge of the object.
     *
     * @return y coordinate in world units
     */
    public float getY() {
        return rect.y;
    }

    /**
     * Returns the width of the object.
     *
     * @return width in world units
     */
    public float getWidth() {
        return rect.width;
    }

    /**
     * Returns the height of the object.
     *
     * @return height in world units
     */
    public float getHeight() {
        return rect.height;
    }

    /**
     * Frees resources such as textures and sounds. Objects without resources
     * do not need to override this method.
     */
    @Override
    public void dispose() {
    }
}
