package com.game.maxxing.levels;

import com.badlogic.gdx.Gdx;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class LevelConfig {
    public String mapPath;
    public int lives;
    public float playerSpeed;
    public float jumpForce;
    public float gravity;
    public float boostDuration;
    public float shieldDuration;
    public String nextLevel;

    public static LevelConfig load(String propertiesPath) {
        Properties props = new Properties();
        try (InputStream in = Gdx.files.internal(propertiesPath).read()) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Error!!! : " + propertiesPath, e);
        }

        LevelConfig cfg = new LevelConfig();
        cfg.mapPath = props.getProperty("map", "maps/level1.tmx");
        cfg.lives = Integer.parseInt(props.getProperty("lives", "3"));
        cfg.playerSpeed = Float.parseFloat(props.getProperty("playerSpeed", "140.0"));
        cfg.jumpForce = Float.parseFloat(props.getProperty("jumpForce", "360.0"));
        cfg.gravity = Float.parseFloat(props.getProperty("gravity", "-1100.0"));
        cfg.boostDuration = Float.parseFloat(props.getProperty("boostDuration", "5.0"));
        cfg.shieldDuration = Float.parseFloat(props.getProperty("shieldDuration", "6.0"));
        cfg.nextLevel = props.getProperty("nextLevel", ""); // <-- добавь перед return cfg;

        return cfg;
    }
}
