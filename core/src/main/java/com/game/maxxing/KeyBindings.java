package com.game.maxxing;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;

public class KeyBindings {
    private static final String PREFS_NAME = "maxxing_keybindings";

    public static final String MOVE_LEFT = "move_left";
    public static final String MOVE_RIGHT = "move_right";
    public static final String JUMP = "jump";
    public static final String PAUSE = "pause";

    private static Preferences prefs;

    public static void load() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        if (!prefs.contains(MOVE_LEFT)) prefs.putInteger(MOVE_LEFT, Input.Keys.A);
        if (!prefs.contains(MOVE_RIGHT)) prefs.putInteger(MOVE_RIGHT, Input.Keys.D);
        if (!prefs.contains(JUMP)) prefs.putInteger(JUMP, Input.Keys.SPACE);
        if (!prefs.contains(PAUSE)) prefs.putInteger(PAUSE, Input.Keys.P);
        prefs.flush();
    }

    public static int getKey(String action) {
        if (prefs == null) load();
        return prefs.getInteger(action, Input.Keys.UNKNOWN);
    }

    public static void setKey(String action, int keyCode) {
        if (prefs == null) load();
        prefs.putInteger(action, keyCode);
        prefs.flush(); // сразу сохраняет в конфиг-файл
    }

    public static String getKeyName(String action) {
        return Input.Keys.toString(getKey(action));
    }

    public static void resetDefaults() {
        if (prefs == null) load();
        prefs.putInteger(MOVE_LEFT, Input.Keys.A);
        prefs.putInteger(MOVE_RIGHT, Input.Keys.D);
        prefs.putInteger(JUMP, Input.Keys.SPACE);
        prefs.putInteger(PAUSE, Input.Keys.P);
        prefs.flush();
    }
}
