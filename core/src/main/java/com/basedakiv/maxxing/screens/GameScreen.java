package com.basedakiv.maxxing.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.basedakiv.maxxing.entities.background.Background;

public class GameScreen implements Screen {
    private final SpriteBatch batch;
    private final Background background;

    public GameScreen(SpriteBatch batch) {
        this.batch = batch;
        // Приятный травянисто-зелёный цвет (можно заменить на Color.GREEN или HEX вроде "#22C55E")
        this.background = new Background(new Color(0.20f, 0.72f, 0.35f, 1f));
    }

    @Override
    public void render(float delta) {
        // Сначала заливаем экран зелёным цветом
        background.render();

        // Затем рисуем объекты игры поверх фона
        batch.begin();
        // ... здесь позже появятся игрок, враги и т.д. ...
        batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {}
}
