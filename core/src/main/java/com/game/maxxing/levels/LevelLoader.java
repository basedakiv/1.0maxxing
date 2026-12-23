package com.game.maxxing.levels;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Rectangle;
import com.game.maxxing.entities.GameItem;

public class LevelLoader {
    private static final float TILE_PX = 16f;

    public static Level load(String propertiesPath) {
        Level level = new Level();
        level.config = LevelConfig.load(propertiesPath);
        level.map = new TmxMapLoader().load(level.config.mapPath);

        level.widthInTiles = level.map.getProperties().get("width", Integer.class);
        level.heightInTiles = level.map.getProperties().get("height", Integer.class);

        // 1. Твёрдые стены и пол (слой "Ground")
        TiledMapTileLayer groundLayer = (TiledMapTileLayer) level.map.getLayers().get("Ground");
        if (groundLayer != null) {
            for (int x = 0; x < groundLayer.getWidth(); x++) {
                for (int y = 0; y < groundLayer.getHeight(); y++) {
                    TiledMapTileLayer.Cell cell = groundLayer.getCell(x, y);
                    if (cell != null && cell.getTile() != null) {
                        level.collisions.addSolidTile(x, y);
                    }
                }
            }
        }

        // 2. Односторонние платформы (слой "Platforms")
        TiledMapTileLayer platformLayer = (TiledMapTileLayer) level.map.getLayers().get("Platforms");
        if (platformLayer != null) {
            for (int x = 0; x < platformLayer.getWidth(); x++) {
                for (int y = 0; y < platformLayer.getHeight(); y++) {
                    TiledMapTileLayer.Cell cell = platformLayer.getCell(x, y);
                    if (cell != null && cell.getTile() != null) {
                        level.collisions.addPlatformTile(x, y);
                    }
                }
            }
        }

        // 3. Объекты из любого слоя объектов (переводим 16 px в 1.0f единицу мира!)
        for (MapLayer layer : level.map.getLayers()) {
            if (layer.getObjects().getCount() == 0) continue;

            for (MapObject obj : layer.getObjects()) {
                if (!(obj instanceof RectangleMapObject)) continue;
                Rectangle r = ((RectangleMapObject) obj).getRectangle();

                float x = r.x / TILE_PX;
                float y = r.y / TILE_PX;
                float w = r.width / TILE_PX;
                float h = r.height / TILE_PX;

                String type = obj.getProperties().get("type", String.class);
                if (type == null || type.isEmpty()) type = obj.getProperties().get("class", String.class);
                if (type == null || type.isEmpty()) type = obj.getName();
                if (type == null) continue;

                switch (type) {
                    case "PlayerSpawn":
                        level.playerSpawn.set(x, y);
                        break;
                    case "Key":
                        level.items.add(new GameItem(x, y, w, h,
                            GameItem.ItemType.KEY, GameItem.PowerUpEffect.NONE,
                            new Texture("sprites/key.png")));
                        break;
                    case "Exit":
                        level.items.add(new GameItem(x, y, w, h,
                            GameItem.ItemType.EXIT, GameItem.PowerUpEffect.NONE,
                            new Texture("sprites/exit.png")));
                        break;
                    case "Hazard":
                        level.items.add(new GameItem(x, y, w, h,
                            GameItem.ItemType.HAZARD, GameItem.PowerUpEffect.NONE, null));
                        break;
                    case "Life":
                        level.items.add(new GameItem(x, y, w, h,
                            GameItem.ItemType.POWERUP, GameItem.PowerUpEffect.LIFE,
                            new Texture("sprites/powerup_life.png")));
                        break;
                    case "PowerUp":
                        String eff = obj.getProperties().get("effect", "SPEED", String.class);
                        GameItem.PowerUpEffect effect = GameItem.PowerUpEffect.valueOf(eff.toUpperCase());
                        String texPath = (effect == GameItem.PowerUpEffect.SPEED) ? "sprites/powerup_speed.png" :
                            (effect == GameItem.PowerUpEffect.SHIELD) ? "sprites/powerup_shield.png" :
                                "sprites/powerup_life.png";
                        level.items.add(new GameItem(x, y, w, h,
                            GameItem.ItemType.POWERUP, effect, new Texture(texPath)));
                        break;
                }
            }
        }
        return level;
    }
}



