package com.game.maxxing.Player;

/**
 * The three looksmaxing tiers of the player. Each tier has its own folder of
 * sprites in {@code assets/images/player/}: the player starts as {@link #SUB3},
 * glows up to {@link #NORMIE} and finally becomes {@link #CHAD}.
 */
public enum PlayerSkin {

    /** Starting look: balding, green t-shirt. */
    SUB3("sub3"),

    /** Middle tier: neat hair, navy jacket. */
    NORMIE("normie"),

    /** Final tier: golden hair and a red cape. */
    CHAD("chad");

    private final String folderName;

    /**
     * Creates a skin whose sprites are in the given folder.
     *
     * @param folderName folder name inside {@code images/player/}
     */
    PlayerSkin(String folderName) {
        this.folderName = folderName;
    }

    /**
     * Returns the folder that holds this skin's sprites.
     *
     * @return folder name inside {@code images/player/}
     */
    public String getFolderName() {
        return folderName;
    }

    /**
     * Returns the next tier of the glow-up. {@link #CHAD} stays {@link #CHAD}.
     *
     * @return the skin after this one
     */
    public PlayerSkin next() {
        if (this == SUB3) {
            return NORMIE;
        }
        return CHAD;
    }

    /**
     * Picks the skin for a level: level 1 is {@link #SUB3}, level 2 is
     * {@link #NORMIE}, level 3 and above is {@link #CHAD}.
     *
     * @param levelNumber number of the level, starting at 1
     * @return the skin for that level
     */
    public static PlayerSkin forLevel(int levelNumber) {
        if (levelNumber <= 1) {
            return SUB3;
        }
        if (levelNumber == 2) {
            return NORMIE;
        }
        return CHAD;
    }
}
