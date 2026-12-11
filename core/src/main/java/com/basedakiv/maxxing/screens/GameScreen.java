package com.basedakiv.maxxing.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.basedakiv.maxxing.entities.background.Background;

public class GameScreen implements Screen {
    private final SpriteBatch batch;
    private final Background background;
    private final Viewport viewport;

    public GameScreen(SpriteBatch batch) {
        this.batch = batch;
        // Виртуальный размер мира (например, 800x480)
        this.viewport = new FitViewport(800, 480);


        // Картинка bg_green.png из папки assets + зелёный цвет под ней
        this.background = new Background("levels/exampleLVL.png", new Color(0.35f, 0.72f, 0.96f, 1f));
    }

    @Override
    public void render(float delta) {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        // Рисуем цвет и картинку фона
        background.render(batch, viewport.getWorldWidth(), viewport.getWorldHeight());

        // Здесь дальше можно рисовать остальные объекты (игрока и т.д.)
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
    }
}
//
//package com.basedakiv.maxxing.screens;
//
//import com.badlogic.gdx.Screen;
//import com.badlogic.gdx.graphics.Color;
//import com.badlogic.gdx.graphics.g2d.SpriteBatch;
//import com.basedakiv.maxxing.entities.background.Background;
//
//public class GameScreen implements Screen {
//    private final SpriteBatch batch;
//    private final Background background;
//
//    public GameScreen(SpriteBatch batch) {
//        this.batch = batch;
//        // Приятный травянисто-зелёный цвет (можно заменить на Color.GREEN или HEX вроде "#22C55E")
//        this.background = new Background(new Color(0.20f, 0.72f, 0.35f, 1f));
//    }
//
//    @Override
//    public void render(float delta) {
//        // Сначала заливаем экран зелёным цветом
//        background.render();
//
//        // Затем рисуем объекты игры поверх фона
//        batch.begin();
//        // ... здесь позже появятся игрок, враги и т.д. ...
//        batch.end();
//    }
//
//    @Override public void show() {}
//    @Override public void resize(int width, int height) {}
//    @Override public void pause() {}
//    @Override public void resume() {}
//    @Override public void hide() {}
//    @Override public void dispose() {}
//}
