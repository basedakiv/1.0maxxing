package com.game.maxxing.levels;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.game.maxxing.entities.GameItem;
import com.game.maxxing.physics.CollisionManager;

public class Level {
    public LevelConfig config;
    public TiledMap map;
    public CollisionManager collisions = new CollisionManager();
    public Vector2 playerSpawn = new Vector2(2f, 2f);
    public Array<GameItem> items = new Array<>();

    public int widthInTiles;
    public int heightInTiles;

    public void dispose() {
        if (map != null) {
            map.dispose();
        }
        for (GameItem item : items) {
            item.dispose();
        }
    }
}

