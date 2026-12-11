package com.basedakiv.maxxing;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.basedakiv.maxxing.screens.GameScreen;

public class Main extends Game {
    private SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();
        // Переключаемся на наш экран с зелёным фоном
        setScreen(new GameScreen(batch));
    }

    @Override
    public void dispose() {
        super.dispose(); // Важно: вызовет dispose() у текущего экрана
        if (batch != null) {
            batch.dispose();
        }
    }
}
//
//package com.basedakiv.maxxing;
//
//import com.badlogic.gdx.Game;
//import com.badlogic.gdx.graphics.g2d.SpriteBatch;
//import com.basedakiv.maxxing.screens.GameScreen;
//
//public class Main extends Game {
//    private SpriteBatch batch;
//
//    @Override
//    public void create() {
//        batch = new SpriteBatch();
//        // Переключаемся на наш экран с зелёным фоном
//        setScreen(new GameScreen(batch));
//    }
//
//    @Override
//    public void dispose() {
//        super.dispose(); // Важно: вызовет dispose() у текущего экрана
//        if (batch != null) {
//            batch.dispose();
//        }
//    }
//}
