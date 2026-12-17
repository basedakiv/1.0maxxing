package com.game.maxxing.player;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Loads the player's sprite strips and draws the right frame. For every skin there
 * is a folder {@code images/player/<skin>/} with {@code idle.png} (2 frames),
 * {@code run.png} (4 frames), {@code jump.png} and {@code fall.png} (1 frame each).
 * Every frame in the image files is 16x16 pixels.
 */
public class PlayerAnimation implements Disposable {

    private static final int FRAME_PIXELS = 16;

    /** What the player is doing; each action has its own animation. */
    public enum Action {

        /** Standing still. */
        IDLE("idle.png", 0.5f),

        /** Running on the ground. */
        RUN("run.png", 0.1f),

        /** Moving up in the air. */
        JUMP("jump.png", 1f),

        /** Moving down in the air. */
        FALL("fall.png", 1f);

        private final String fileName;
        private final float frameDuration;

        /**
         * Creates an action with its sprite strip and speed.
         *
         * @param fileName      file of the sprite strip
         * @param frameDuration seconds each frame is shown
         */
        Action(String fileName, float frameDuration) {
            this.fileName = fileName;
            this.frameDuration = frameDuration;
        }
    }

    private final Map<PlayerSkin, Map<Action, Animation<TextureRegion>>> animations =
        new EnumMap<>(PlayerSkin.class);
    private final List<Texture> textures = new ArrayList<>();
    private PlayerSkin skin;
    private Action action = Action.IDLE;
    private float stateTime;

    /**
     * Loads the animations of the first skin. Other skins are loaded later,
     * only when the player switches to them.
     *
     * @param startSkin skin that is shown first
     */
    public PlayerAnimation(PlayerSkin startSkin) {
        this.skin = startSkin;
        loadIfMissing(startSkin);
    }

    /**
     * Loads the sprites of a skin unless they were loaded before.
     *
     * @param skinToLoad the skin that is needed
     */
    private void loadIfMissing(PlayerSkin skinToLoad) {
        if (!animations.containsKey(skinToLoad)) {
            animations.put(skinToLoad, loadSkin(skinToLoad));
        }
    }

    /**
     * Loads the four sprite strips of one skin and cuts them into frames.
     *
     * @param skinToLoad the skin to load
     * @return one animation per action
     */
    private Map<Action, Animation<TextureRegion>> loadSkin(PlayerSkin skinToLoad) {
        Map<Action, Animation<TextureRegion>> result = new EnumMap<>(Action.class);
        for (Action each : Action.values()) {
            Texture strip = new Texture("images/player/" + skinToLoad.getFolderName() + "/" + each.fileName);
            strip.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            textures.add(strip);
            TextureRegion[] frames = TextureRegion.split(strip, FRAME_PIXELS, FRAME_PIXELS)[0];
            result.put(each, new Animation<TextureRegion>(each.frameDuration, frames));
        }
        return result;
    }

    /**
     * Advances the animation and switches it when the action changes.
     *
     * @param delta     seconds since the last frame
     * @param newAction what the player is doing now
     */
    public void update(float delta, Action newAction) {
        if (newAction != action) {
            action = newAction;
            stateTime = 0;
        }
        stateTime += delta;
    }

    /**
     * Draws the current frame, mirrored when the player faces left.
     *
     * @param batch       sprite batch, between {@code begin()} and {@code end()}
     * @param x           left edge of the sprite in world units
     * @param y           bottom edge of the sprite in world units
     * @param size        width and height of the sprite in world units
     * @param facingRight true to draw facing right
     * @param tint        color to tint the sprite with, white for none
     */
    public void draw(SpriteBatch batch, float x, float y, float size, boolean facingRight, Color tint) {
        TextureRegion frame = animations.get(skin).get(action).getKeyFrame(stateTime, true);
        Color previousColor = batch.getColor().cpy();
        batch.setColor(tint);
        if (facingRight) {
            batch.draw(frame, x, y, size, size);
        } else {
            batch.draw(frame, x + size, y, -size, size);
        }
        batch.setColor(previousColor);
    }

    /**
     * Changes the look of the player and loads its sprites if needed.
     *
     * @param newSkin skin to show from now on
     */
    public void setSkin(PlayerSkin newSkin) {
        loadIfMissing(newSkin);
        this.skin = newSkin;
    }

    /**
     * Returns the skin that is shown.
     *
     * @return current skin
     */
    public PlayerSkin getSkin() {
        return skin;
    }

    /**
     * Frees all loaded textures.
     */
    @Override
    public void dispose() {
        for (Texture texture : textures) {
            texture.dispose();
        }
    }
}
