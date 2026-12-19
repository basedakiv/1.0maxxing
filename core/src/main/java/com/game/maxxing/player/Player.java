package com.game.maxxing.player;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.game.maxxing.effects.DamageEffect;
import com.game.maxxing.entities.GameObject;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.physics.PhysicsComponent;

/**
 * The character controlled by the player (the sub3). It puts together the movement
 * (keyboard), the physics (gravity and collisions with the level), the state (lives
 * and deaths) and the damage effect. Other systems talk to the player through
 * {@link #takeDamage()}, {@link #getBounds()} and {@link #getState()}.
 */
public class Player extends GameObject {

    private static final String IMAGE_PATH = "images/player/player1.png";
    private static final float SPRITE_SIZE = CollisionManager.TILE_SIZE;
    private static final float HITBOX_WIDTH = 0.625f * CollisionManager.TILE_SIZE;
    private static final float HITBOX_HEIGHT = 0.875f * CollisionManager.TILE_SIZE;
    private static final float SPRITE_OFFSET_X = (SPRITE_SIZE - HITBOX_WIDTH) / 2f;
    private static final float JUMP_VOLUME = 0.4f;
    private static final float HURT_VOLUME = 0.6f;

    private final CollisionManager collisions;
    private final PlayerMovement movement = new PlayerMovement();
    private final PhysicsComponent physics = new PhysicsComponent();
    private final PlayerState state = new PlayerState();
    private final DamageEffect damageEffect = new DamageEffect();
    private final Sound jumpSound;
    private final Sound hurtSound;
    private final Vector2 spawnPoint;

    /**
     * Creates the player at the entrance of a level.
     *
     * @param spawnX     left edge of the entrance in world units
     * @param spawnY     bottom edge of the entrance in world units
     * @param collisions solid and platform tiles of the level
     */
    public Player(float spawnX, float spawnY, CollisionManager collisions) {
        super(spawnX, spawnY, HITBOX_WIDTH, HITBOX_HEIGHT, loadTexture());
        this.collisions = collisions;
        this.spawnPoint = new Vector2(spawnX, spawnY);
        this.jumpSound = Gdx.audio.newSound(Gdx.files.internal("sounds/jump.wav"));
        this.hurtSound = Gdx.audio.newSound(Gdx.files.internal("sounds/hurt.wav"));
    }

    /**
     * Loads the 16x16 player image and keeps its pixels sharp when it is scaled.
     *
     * @return the player texture
     */
    private static Texture loadTexture() {
        Texture image = new Texture(IMAGE_PATH);
        image.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return image;
    }

    /**
     * Reads input, applies physics and checks for gaps.
     * Does nothing once the player has lost all lives.
     *
     * @param delta seconds since the last frame
     */
    @Override
    public void update(float delta) {
        if (isDead()) {
            return;
        }
        state.update(delta);
        damageEffect.update(delta);
        if (movement.update(delta, physics)) {
            jumpSound.play(JUMP_VOLUME);
        }
        physics.move(rect, delta, collisions, movement.isDroppingThrough());
        if (rect.y + rect.height < 0) {
            fallIntoGap();
        }
    }

    /**
     * Draws the player image centred on the hitbox, mirrored when facing left
     * and tinted red while the damage effect is active.
     *
     * @param batch batch, between {@code begin()} and {@code end()}
     */
    @Override
    public void draw(Batch batch) {
        Color previousColor = batch.getColor().cpy();
        batch.setColor(damageEffect.getTint());
        float x = rect.x - SPRITE_OFFSET_X;
        if (movement.isFacingRight()) {
            batch.draw(texture, x, rect.y, SPRITE_SIZE, SPRITE_SIZE);
        } else {
            batch.draw(texture, x + SPRITE_SIZE, rect.y, -SPRITE_SIZE, SPRITE_SIZE);
        }
        batch.setColor(previousColor);
    }

    /**
     * Hurts the player, for example when touching an enemy or a trap. Nothing happens
     * while the player is still invulnerable from the last hit; a shield absorbs the hit.
     *
     * @return true if a life was lost
     */
    public boolean takeDamage() {
        boolean lostLife = state.tryTakeHit();
        if (lostLife) {
            playHurtFeedback();
        }
        return lostLife;
    }

    /**
     * Handles falling out of the level: one life is lost and the player goes
     * back to the entrance.
     */
    private void fallIntoGap() {
        state.loseLife();
        playHurtFeedback();
        respawn();
    }

    /**
     * Shows the red damage effect and plays the hurt sound.
     */
    private void playHurtFeedback() {
        damageEffect.start();
        hurtSound.play(HURT_VOLUME);
    }

    /**
     * Puts the player back at the entrance and stops all movement.
     */
    public void respawn() {
        setPosition(spawnPoint.x, spawnPoint.y);
        physics.stop();
    }

    /**
     * Starts the level again: new entrance, full lives, no key, standing still.
     *
     * @param x left edge of the entrance in world units
     * @param y bottom edge of the entrance in world units
     */
    public void reset(float x, float y) {
        setSpawnPoint(x, y);
        state.startNewLevel();
        respawn();
    }

    /**
     * Changes where the player respawns, for example when a new level is loaded.
     *
     * @param x left edge of the entrance in world units
     * @param y bottom edge of the entrance in world units
     */
    public void setSpawnPoint(float x, float y) {
        spawnPoint.set(x, y);
    }

    /**
     * Gives one extra life, for example from a heart pickup.
     */
    public void addLife() {
        state.addLife();
    }

    /**
     * Gives a shield that absorbs the next hit.
     */
    public void activateShield() {
        state.activateShield();
    }

    /**
     * Makes the player run faster for a while.
     *
     * @param multiplier how much faster, e.g. 1.5 for 50 % faster
     * @param seconds    how long the boost lasts
     */
    public void boostSpeed(float multiplier, float seconds) {
        movement.boostSpeed(multiplier, seconds);
    }

    /**
     * Returns the remaining lives.
     *
     * @return lives left
     */
    public int getLives() {
        return state.getLives();
    }

    /**
     * Tells whether the player has lost all lives.
     *
     * @return true if the game is over
     */
    public boolean isDead() {
        return state.isDead();
    }

    /**
     * Tells whether the player stands on a floor or platform.
     *
     * @return true if on the ground
     */
    public boolean isGrounded() {
        return physics.isOnGround();
    }

    /**
     * Returns lives, deaths and key status, for example for the HUD.
     *
     * @return the player's state
     */
    public PlayerState getState() {
        return state;
    }

    /**
     * Returns the movement, for example to apply custom key bindings.
     *
     * @return the player's movement
     */
    public PlayerMovement getMovement() {
        return movement;
    }

    /**
     * Frees the texture and the sounds.
     */
    @Override
    public void dispose() {
        texture.dispose();
        jumpSound.dispose();
        hurtSound.dispose();
    }
}
