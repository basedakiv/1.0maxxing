package com.basedakiv.maxxing.entities.background;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;

public class Background {
    private final Color color;

    public Background(Color color) {
        this.color = color;
    }

    public Background(String hexColor) {
        this.color = Color.valueOf(hexColor);
    }

    public void render() {
        ScreenUtils.clear(color);
    }
}
