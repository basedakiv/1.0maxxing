package com.game.maxxing.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.maxxing.MaxxingGame;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class MenuScreen extends ScreenAdapter {

    private static final float UI_WIDTH = 1280f;
    private static final float UI_HEIGHT = 720f;

    private final MaxxingGame game;
    private final Batch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont font;
    private final BitmapFont titleFont;
    private final GlyphLayout titleLayout = new GlyphLayout();

    private final BitmapFont subtitleFont;
    private float pulseTime = 0f;

    private final Viewport viewport;
    private final Vector3 touchPos = new Vector3();

    private final Texture bg = new Texture(Gdx.files.internal("menu_bg1.png"));

    // Если меню открыто из игры по Esc, здесь хранится поставленный на паузу GameScreen

    private final GameScreen pausedGame;

    // Кнопки
    private final Rectangle btnContinue = new Rectangle(490, 400, 300, 60);
    private final Rectangle btnLevel1   = new Rectangle(320, 300, 200, 60);
    private final Rectangle btnLevel2   = new Rectangle(540, 300, 200, 60);
    private final Rectangle btnLevel3   = new Rectangle(760, 300, 200, 60);
    private final Rectangle btnSettings = new Rectangle(490, 200, 300, 60);
    private final Rectangle btnExit     = new Rectangle(490, 100, 300, 60);

    // Конструктор для запуска при старте (нет активной игры)
    public MenuScreen(MaxxingGame game) {
        this(game, null);
    }

    // Конструктор для паузы (передаём текущий GameScreen)
    public MenuScreen(MaxxingGame game, GameScreen pausedGame) {
        this.game = game;
        this.batch = game.getBatch();
        this.shapeRenderer = game.getShapeRenderer();
        this.font = game.getFont();
        this.pausedGame = pausedGame;
        this.viewport = new FitViewport(UI_WIDTH, UI_HEIGHT);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel1.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 64;
        param.color = Color.WHITE;
        param.borderWidth = 4f;
        param.borderColor = Color.BLACK;
        this.titleFont = generator.generateFont(param);
        param.size = 28;
        param.color = Color.GOLD;
        param.borderWidth = 3f;
        this.subtitleFont = generator.generateFont(param);
        generator.dispose();

        game.getAudioManager().playMusic("sounds/menu1.mp3", true, 20f);

    }

    @Override
    public void render(float delta) {
        handleInput();

        // 1. Сначала очищаем экран (ДО фона!)
        ScreenUtils.clear(0, 0, 0, 1);

// 2. Рисуем фон на весь экран
        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        batch.getProjectionMatrix().setToOrtho2D(0, 0, 1, 1);
        batch.begin();
        batch.draw(bg, 0, 0, 1, 1);
        batch.end();

// 3. Возвращаем viewport для кнопок и текста
        viewport.apply();

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawButtonRect(btnContinue, pausedGame != null ? Color.FOREST : Color.ROYAL);
        drawButtonRect(btnLevel1, Color.SLATE);
        drawButtonRect(btnLevel2, Color.SLATE);
        drawButtonRect(btnLevel3, Color.SLATE);
        drawButtonRect(btnSettings, Color.DARK_GRAY);
        if (btnSettings.contains(touchPos.x, touchPos.y)) {
            game.setScreen(new SettingsScreen(game, this));
        }
        drawButtonRect(btnExit, Color.FIREBRICK);
        shapeRenderer.end();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.draw(bg, 0, 0, UI_WIDTH, UI_HEIGHT);
        batch.end();

        // Рисуем прямоугольники кнопок
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawButtonRect(btnContinue, Color.valueOf("4A6B5D"));
        drawButtonRect(btnLevel1,   Color.valueOf("3E5C63"));
        drawButtonRect(btnLevel2,   Color.valueOf("3E5C63"));
        drawButtonRect(btnLevel3,   Color.valueOf("3E5C63"));
        drawButtonRect(btnSettings, Color.valueOf("5C5470"));
        drawButtonRect(btnExit,     Color.valueOf("8E4A49"));
        drawButtonRect(btnExit, Color.FIREBRICK);
        shapeRenderer.end();

        // Рисуем текст на кнопках
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.setColor(Color.WHITE);
        String titleText = pausedGame != null ? "PAUSED" : "Looksmaxxing";
        titleLayout.setText(titleFont, titleText);
        float titleX = (UI_WIDTH - titleLayout.width) / 2f;
        titleFont.draw(batch, titleLayout, titleX, 620f);

        if (pausedGame == null) {
            pulseTime += delta;
            float scale = 1f + 0.08f * (float) Math.sin(pulseTime * 4f);

            subtitleFont.getData().setScale(scale);
            titleLayout.setText(subtitleFont, "pixel game for chads");
            float subX = (UI_WIDTH - titleLayout.width) / 2f;
            float subY = 550f + titleLayout.height / 2f;
            subtitleFont.draw(batch, titleLayout, subX, subY);
        }

        drawButtonText(pausedGame != null ? "Continue" : "Play", btnContinue);
        drawButtonText("Sub 3", btnLevel1);
        drawButtonText("MTN", btnLevel2);
        drawButtonText("Chad", btnLevel3);
        drawButtonText("Settings", btnSettings);
        drawButtonText("Exit", btnExit);
        batch.end();
    }

    private void drawButtonRect(Rectangle rect, Color color) {
        shapeRenderer.setColor(color);
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
        }


    private void drawButtonText(String text, Rectangle rect) {
        titleLayout.setText(font, text);
        float textX = rect.x + (rect.width - titleLayout.width) / 2f;
        float textY = rect.y + (rect.height + titleLayout.height) / 2f;
        font.draw(batch, titleLayout, textX, textY);
    }

    private void handleInput() {
        // Возврат в игру по Esc, если мы пришли из паузы
        if (pausedGame != null && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(pausedGame);
            return;
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            if (btnContinue.contains(touchPos.x, touchPos.y)) {
                if (pausedGame != null) {
                    game.setScreen(pausedGame);
                } else {
                    game.setScreen(new GameScreen(game));
                }
            } else if (btnLevel1.contains(touchPos.x, touchPos.y)) {
                // Позже сюда передадим номер уровня 1
                game.setScreen(new GameScreen(game));
            } else if (btnLevel2.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new GameScreen(game));
            } else if (btnLevel3.contains(touchPos.x, touchPos.y)) {
                game.setScreen(new GameScreen(game));
            } else if (btnSettings.contains(touchPos.x, touchPos.y)) {
                // На следующем шаге здесь откроется SettingsScreen
                // game.setScreen(new SettingsScreen(game, this));
            } else if (btnExit.contains(touchPos.x, touchPos.y)) {
                Gdx.app.exit();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        bg.dispose();
        titleFont.dispose();
        subtitleFont.dispose();

    }
}
