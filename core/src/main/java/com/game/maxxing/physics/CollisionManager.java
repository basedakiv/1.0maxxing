package com.game.maxxing.physics;

import java.util.HashSet;
import java.util.Set;

/**
 * Knows which tiles of the level block movement.
 * <ul>
 *     <li>Solid tiles (walls, floors, world border) block from every side.</li>
 *     <li>Platform tiles are semi-solid: you can jump up through them and drop down
 *     through them with the down key, but you land on them when falling from above.</li>
 * </ul>
 * Tile coordinates are the same as in the level {@code .properties} files: (0, 0) is the
 * bottom-left tile, x grows to the right and y grows upwards.
 */
public class CollisionManager {

    /**
     * Size of one tile in world units. Use 1 if the camera counts in tiles
     * (the player sprite is then 1 x 1), use 16 if the camera counts in pixels.
     * All speeds of the player scale with this value.
     */
    public static final float TILE_SIZE = 1f;

    private final Set<String> solidTiles = new HashSet<>();
    private final Set<String> platformTiles = new HashSet<>();

    /**
     * Marks a tile as solid, for example a wall, floor or world border tile.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     */
    public void addSolidTile(int tileX, int tileY) {
        solidTiles.add(key(tileX, tileY));
    }

    /**
     * Marks a tile as a semi-solid platform.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     */
    public void addPlatformTile(int tileX, int tileY) {
        platformTiles.add(key(tileX, tileY));
    }

    /**
     * Removes a tile, for example when destructible terrain is destroyed.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     */
    public void removeTile(int tileX, int tileY) {
        String key = key(tileX, tileY);
        solidTiles.remove(key);
        platformTiles.remove(key);
    }

    /**
     * Checks whether a tile blocks movement from every side.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     * @return true if the tile is solid
     */
    public boolean isSolid(int tileX, int tileY) {
        return solidTiles.contains(key(tileX, tileY));
    }

    /**
     * Checks whether a tile is a semi-solid platform.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     * @return true if the tile is a platform
     */
    public boolean isPlatform(int tileX, int tileY) {
        return platformTiles.contains(key(tileX, tileY));
    }

    /**
     * Converts a world coordinate into the index of the tile that contains it.
     *
     * @param worldCoordinate x or y position in world units
     * @return column or row of the tile
     */
    public static int toTile(float worldCoordinate) {
        return (int) Math.floor(worldCoordinate / TILE_SIZE);
    }

    /**
     * Builds the lookup key for a tile in the same "x,y" format the level files use.
     *
     * @param tileX column of the tile
     * @param tileY row of the tile
     * @return the key, for example {@code "5,6"}
     */
    private static String key(int tileX, int tileY) {
        return tileX + "," + tileY;
    }
}
