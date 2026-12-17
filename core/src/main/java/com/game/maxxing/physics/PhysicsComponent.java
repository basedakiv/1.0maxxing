package com.game.maxxing.physics;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Gravity, jumping and falling for any object that moves through the level.
 * Movement follows {@code position = position + velocity * deltaTime}. Collisions
 * with tiles are solved one axis at a time (first x, then y), so objects slide along
 * walls and land cleanly on floors. The player uses it, and enemies can reuse it.
 */
public class PhysicsComponent {

    /** Downward acceleration in world units per second squared (56 tiles per second squared). */
    public static final float GRAVITY = 56f * CollisionManager.TILE_SIZE;

    private static final float MAX_FALL_SPEED = 25f * CollisionManager.TILE_SIZE;
    private static final float MAX_STEP_SECONDS = 1f / 30f;
    private static final float EDGE = CollisionManager.TILE_SIZE / 1000f;

    private final Vector2 velocity = new Vector2();
    private boolean onGround;
    private boolean gravityEnabled = true;

    /**
     * Applies gravity and moves the body for one frame, stopping it at solid tiles
     * and at platforms it lands on from above.
     *
     * @param body        hitbox of the object; its position is changed by this method
     * @param delta       seconds since the last frame ({@code Gdx.graphics.getDeltaTime()})
     * @param collisions  solid and platform tiles of the current level
     * @param dropThrough true to fall through platform tiles instead of landing on them
     */
    public void move(Rectangle body, float delta, CollisionManager collisions, boolean dropThrough) {
        float step = Math.min(delta, MAX_STEP_SECONDS);
        if (gravityEnabled) {
            velocity.y = Math.max(velocity.y - GRAVITY * step, -MAX_FALL_SPEED);
        }
        moveHorizontally(body, velocity.x * step, collisions);
        moveVertically(body, velocity.y * step, collisions, dropThrough);
    }

    /**
     * Moves the body along x and pushes it out of a wall it ran into.
     *
     * @param body       hitbox to move
     * @param distance   world units to move, negative means left
     * @param collisions tiles of the level
     */
    private void moveHorizontally(Rectangle body, float distance, CollisionManager collisions) {
        if (distance == 0) {
            return;
        }
        body.x += distance;
        boolean movingRight = distance > 0;
        int column = movingRight
                ? CollisionManager.toTile(body.x + body.width - EDGE)
                : CollisionManager.toTile(body.x);
        if (isColumnBlocked(column, body, collisions)) {
            body.x = movingRight
                    ? column * CollisionManager.TILE_SIZE - body.width
                    : (column + 1) * CollisionManager.TILE_SIZE;
            velocity.x = 0;
        }
    }

    /**
     * Moves the body along y, lands it on floors and platforms, and stops it at ceilings.
     *
     * @param body        hitbox to move
     * @param distance    world units to move, negative means down
     * @param collisions  tiles of the level
     * @param dropThrough true to ignore platform tiles
     */
    private void moveVertically(Rectangle body, float distance, CollisionManager collisions,
                                boolean dropThrough) {
        float oldBottom = body.y;
        body.y += distance;
        onGround = false;
        if (distance < 0) {
            int row = CollisionManager.toTile(body.y);
            float rowTop = (row + 1) * CollisionManager.TILE_SIZE;
            boolean wasAbovePlatform = oldBottom >= rowTop - EDGE;
            boolean canLandOnPlatform = !dropThrough && wasAbovePlatform;
            if (isRowBlocked(row, body, collisions, canLandOnPlatform)) {
                body.y = rowTop;
                velocity.y = 0;
                onGround = true;
            }
        } else if (distance > 0) {
            int row = CollisionManager.toTile(body.y + body.height - EDGE);
            if (isRowBlocked(row, body, collisions, false)) {
                body.y = row * CollisionManager.TILE_SIZE - body.height;
                velocity.y = 0;
            }
        }
    }

    /**
     * Checks whether any solid tile in one column overlaps the body's height.
     *
     * @param column     column to check
     * @param body       hitbox of the object
     * @param collisions tiles of the level
     * @return true if the column blocks the body
     */
    private boolean isColumnBlocked(int column, Rectangle body, CollisionManager collisions) {
        int bottomRow = CollisionManager.toTile(body.y);
        int topRow = CollisionManager.toTile(body.y + body.height - EDGE);
        for (int row = bottomRow; row <= topRow; row++) {
            if (collisions.isSolid(column, row)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether any tile in one row under or above the body blocks it.
     *
     * @param row              row to check
     * @param body             hitbox of the object
     * @param collisions       tiles of the level
     * @param includePlatforms true if platform tiles should count as blocking
     * @return true if the row blocks the body
     */
    private boolean isRowBlocked(int row, Rectangle body, CollisionManager collisions,
                                 boolean includePlatforms) {
        int leftColumn = CollisionManager.toTile(body.x);
        int rightColumn = CollisionManager.toTile(body.x + body.width - EDGE);
        for (int column = leftColumn; column <= rightColumn; column++) {
            boolean platformHit = includePlatforms && collisions.isPlatform(column, row);
            if (collisions.isSolid(column, row) || platformHit) {
                return true;
            }
        }
        return false;
    }

    /**
     * Starts a jump that reaches the given height. The start speed comes from
     * the physics formula {@code v = sqrt(2 * g * h)}.
     *
     * @param height jump height in world units
     */
    public void jump(float height) {
        velocity.y = (float) Math.sqrt(2 * GRAVITY * height);
        onGround = false;
    }

    /**
     * Stops all movement, for example after respawning.
     */
    public void stop() {
        velocity.set(0, 0);
    }

    /**
     * Sets the horizontal speed.
     *
     * @param speed world units per second, negative means left
     */
    public void setVelocityX(float speed) {
        velocity.x = speed;
    }

    /**
     * Sets the vertical speed.
     *
     * @param speed world units per second, positive means up
     */
    public void setVelocityY(float speed) {
        velocity.y = speed;
    }

    /**
     * Returns the horizontal speed.
     *
     * @return world units per second, negative means left
     */
    public float getVelocityX() {
        return velocity.x;
    }

    /**
     * Returns the vertical speed.
     *
     * @return world units per second, positive means up
     */
    public float getVelocityY() {
        return velocity.y;
    }

    /**
     * Turns gravity on or off, for example during a dash.
     *
     * @param enabled true to apply gravity
     */
    public void setGravityEnabled(boolean enabled) {
        this.gravityEnabled = enabled;
    }

    /**
     * Tells whether the object stood on a floor or platform after the last move.
     *
     * @return true if standing on something
     */
    public boolean isOnGround() {
        return onGround;
    }
}
