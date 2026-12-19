package com.game.maxxing.effects;

import com.badlogic.gdx.graphics.Color;

/**
 * Visual feedback when the player gets hurt: the sprite turns red and blinks
 * for one second.
 */
public class DamageEffect {

    private static final float DURATION_SECONDS = 1f;
    private static final float BLINK_SECONDS = 0.1f;
    private static final Color HURT_COLOR = new Color(1f, 0.25f, 0.25f, 1f);
    private static final Color HURT_COLOR_FADED = new Color(1f, 0.25f, 0.25f, 0.4f);

    private float timeLeft;

    /**
     * Starts the effect from the beginning.
     */
    public void start() {
        timeLeft = DURATION_SECONDS;
    }

    /**
     * Counts down the effect.
     *
     * @param delta seconds since the last frame
     */
    public void update(float delta) {
        timeLeft = Math.max(0, timeLeft - delta);
    }

    /**
     * Tells whether the effect is still running.
     *
     * @return true while the player should look hurt
     */
    public boolean isActive() {
        return timeLeft > 0;
    }

    /**
     * Returns the color to tint the sprite with. White means no tint.
     *
     * @return red (blinking) while active, otherwise white
     */
    public Color getTint() {
        if (!isActive()) {
            return Color.WHITE;
        }
        boolean fadedPhase = ((int) (timeLeft / BLINK_SECONDS)) % 2 == 1;
        return fadedPhase ? HURT_COLOR_FADED : HURT_COLOR;
    }
}
