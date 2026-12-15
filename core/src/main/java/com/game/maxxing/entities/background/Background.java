package com.game.maxxing.entities.background;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class Background {
    private final Color fallbackColor;
    private final Texture texture;

    // color of background
    public Background(Color color) {
        this.fallbackColor = color;
        this.texture = null;
    }

    // color with image
    public Background(String imagePathInAssets, Color fallbackColor) {
        this.fallbackColor = fallbackColor != null ? fallbackColor : Color.GREEN;
        this.texture = new Texture(imagePathInAssets);
    }

    public void render(SpriteBatch batch, float width, float height) {
        // заливка цветом
        ScreenUtils.clear(fallbackColor);

        // картинка поверх фона
        if (texture != null) {
            batch.begin();
            batch.draw(texture, 0, 0, width, height);
            batch.end();
        }
    }

    public void dispose() {
        if (texture != null) {
            texture.dispose();
        }
    }
}



    //package com.basedakiv.maxxing.entities.background;
//import com.badlogic.gdx.graphics.Color;
//import com.badlogic.gdx.utils.ScreenUtils;
//
//public class Background {
//    private final Color color;
//
//    public Background(Color color) {
//        this.color = color;
//    }
//
//    public Background(String hexColor) {
//        this.color = Color.valueOf(hexColor);
//    }
//
//    public void render() {
//        ScreenUtils.clear(color);
//    }
//}
