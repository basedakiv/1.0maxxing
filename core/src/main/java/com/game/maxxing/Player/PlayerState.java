package com.game.maxxing.Player;

/**
 * Everything the game needs to know about how the player is doing: lives,
 * deaths in this level, deaths in total, the key, a short invulnerability
 * after each hit and an optional shield. The HUD reads its values from here.
 */
public class PlayerState {

    /** Lives at the start of every level. */
    public static final int START_LIVES = 3;

    private static final int MAX_LIVES = 5;
    private static final float INVULNERABLE_SECONDS = 1f;

    private int lives = START_LIVES;
    private int deathsThisLevel;
    private int totalDeaths;
    private boolean hasKey;
    private boolean shieldActive;
    private float invulnerableTimeLeft;

    /**
     * Counts down the invulnerability after a hit.
     *
     * @param delta seconds since the last frame
     */
    public void update(float delta) {
        invulnerableTimeLeft = Math.max(0, invulnerableTimeLeft - delta);
    }

    /**
     * Handles a hit from an enemy or a trap. Nothing happens while the player is
     * invulnerable. An active shield absorbs the hit and breaks.
     *
     * @return true if a life was actually lost
     */
    public boolean tryTakeHit() {
        if (isDead() || isInvulnerable()) {
            return false;
        }
        if (shieldActive) {
            shieldActive = false;
            invulnerableTimeLeft = INVULNERABLE_SECONDS;
            return false;
        }
        loseLife();
        return true;
    }

    /**
     * Takes a life no matter what, for example after falling into a gap.
     */
    public void loseLife() {
        lives = Math.max(0, lives - 1);
        deathsThisLevel++;
        totalDeaths++;
        invulnerableTimeLeft = INVULNERABLE_SECONDS;
    }

    /**
     * Gives one extra life, for example from a heart pickup.
     */
    public void addLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    /**
     * Gives the player a shield that absorbs the next hit.
     */
    public void activateShield() {
        shieldActive = true;
    }

    /**
     * Remembers that the key of this level was collected.
     */
    public void collectKey() {
        hasKey = true;
    }

    /**
     * Resets lives, level deaths, key and shield when a new level starts.
     * The total death counter keeps counting.
     */
    public void startNewLevel() {
        lives = START_LIVES;
        deathsThisLevel = 0;
        hasKey = false;
        shieldActive = false;
        invulnerableTimeLeft = 0;
    }

    /**
     * Tells whether the player has no lives left.
     *
     * @return true if the game is over
     */
    public boolean isDead() {
        return lives <= 0;
    }

    /**
     * Tells whether the player is still protected after the last hit.
     *
     * @return true while invulnerable
     */
    public boolean isInvulnerable() {
        return invulnerableTimeLeft > 0;
    }

    /**
     * Tells whether a shield is active.
     *
     * @return true if the next hit will be absorbed
     */
    public boolean hasShield() {
        return shieldActive;
    }

    /**
     * Returns the remaining lives.
     *
     * @return lives left
     */
    public int getLives() {
        return lives;
    }

    /**
     * Returns how often the player died in the current level.
     *
     * @return deaths in this level
     */
    public int getDeathsThisLevel() {
        return deathsThisLevel;
    }

    /**
     * Returns how often the player died in the whole game.
     *
     * @return total deaths
     */
    public int getTotalDeaths() {
        return totalDeaths;
    }

    /**
     * Tells whether the key of this level was collected.
     *
     * @return true if the player has the key
     */
    public boolean hasKey() {
        return hasKey;
    }
}
