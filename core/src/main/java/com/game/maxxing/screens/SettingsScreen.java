package com.game.maxxing.screens;

import com.badlogic.gdx.InputAdapter;
import com.game.maxxing.KeyBindings;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.maxxing.AudioManager;
import com.game.maxxing.MaxxingGame;

public class SettingsScreen extends ScreenAdapter {

    private static final float UI_WIDTH = 1280f;
    private static final float UI_HEIGHT = 720f;

    private final MaxxingGame game;
    private final Batch batch;
    private final ShapeRenderer shapeRenderer;
    private final BitmapFont titleFont;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();

    private final Viewport viewport;
    private final Vector3 touchPos = new Vector3();

    private final ScreenAdapter previousScreen;

    // Какое действие сейчас ждёт нажатия клавиши (null — ничего не ждём)
    private String waitingForAction = null;

    // Левая колонка: звук
    private final Rectangle btnMusicMinus = new Rectangle(250, 440, 60, 50);
    private final Rectangle btnMusicPlus  = new Rectangle(490, 440, 60, 50);
    private final Rectangle btnSfxMinus   = new Rectangle(250, 360, 60, 50);
    private final Rectangle btnSfxPlus    = new Rectangle(490, 360, 60, 50);
    private final Rectangle btnMute       = new Rectangle(250, 270, 300, 55);

    // Правая колонка: переназначение клавиш
    private final Rectangle btnKeyLeft   = new Rectangle(870, 440, 200, 50);
    private final Rectangle btnKeyRight  = new Rectangle(870, 375, 200, 50);
    private final Rectangle btnKeyJump   = new Rectangle(870, 310, 200, 50);
    private final Rectangle btnKeyPause  = new Rectangle(870, 245, 200, 50);
    private final Rectangle btnResetKeys = new Rectangle(840, 170, 260, 50);

    // Кнопка назад по центру внизу
    private final Rectangle btnBack      = new Rectangle(490, 70, 300, 55);

    public SettingsScreen(MaxxingGame game, ScreenAdapter previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        this.batch = game.getBatch();
        this.shapeRenderer = game.getShapeRenderer();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/pixel1.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();

        param.size = 52;
        param.color = Color.WHITE;
        param.borderWidth = 4f;
        param.borderColor = Color.BLACK;
        this.titleFont = generator.generateFont(param);

        param.size = 24;
        param.color = Color.WHITE;
        param.borderWidth = 2f;
        this.font = generator.generateFont(param);

        generator.dispose();

        this.viewport = new FitViewport(UI_WIDTH, UI_HEIGHT);
        this.viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render(float delta) {
        handleInput();

        Gdx.gl.glClearColor(0.08f, 0.09f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        AudioManager audio = game.getAudioManager();

        // Отрисовка кнопок
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        drawButtonRect(btnMusicMinus, Color.valueOf("3E5C63CC"));
        drawButtonRect(btnMusicPlus,  Color.valueOf("3E5C63CC"));
        drawButtonRect(btnSfxMinus,   Color.valueOf("3E5C63CC"));
        drawButtonRect(btnSfxPlus,    Color.valueOf("3E5C63CC"));

        drawKeyButtonRect(btnKeyLeft, KeyBindings.MOVE_LEFT);
        drawKeyButtonRect(btnKeyRight, KeyBindings.MOVE_RIGHT);
        drawKeyButtonRect(btnKeyJump, KeyBindings.JUMP);
        drawKeyButtonRect(btnKeyPause, KeyBindings.PAUSE);
        drawButtonRect(btnResetKeys, Color.valueOf("705C54CC"));

        Color muteColor = audio.isMuted() ? Color.valueOf("8E4A49CC") : Color.valueOf("4A6B5DCC");
        drawButtonRect(btnMute, muteColor);
        drawButtonRect(btnBack, Color.valueOf("5C5470CC"));

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Отрисовка текста
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();


        layout.setText(titleFont, "SETTINGS");
        titleFont.draw(batch, layout, (UI_WIDTH - layout.width) / 2f, 610f);

        int musicPercent = Math.round(audio.getMusicVolume() * 100f);
        int sfxPercent = Math.round(audio.getSfxVolume() * 100f);
        drawLabel("Music:", 110f, 475f);
        drawCenteredText(musicPercent + "%", 310f, 180f, 440f, 50f);

        drawLabel("SFX:", 110f, 395f);
        drawCenteredText(sfxPercent + "%", 310f, 180f, 360f, 50f);

        drawLabel("Left:", 720f, 475f);
        drawLabel("Right:", 720f, 410f);
        drawLabel("Jump:", 720f, 345f);
        drawLabel("Pause:", 720f, 280f);

        drawButtonText(getKeyButtonLabel(KeyBindings.MOVE_LEFT), btnKeyLeft);
        drawButtonText(getKeyButtonLabel(KeyBindings.MOVE_RIGHT), btnKeyRight);
        drawButtonText(getKeyButtonLabel(KeyBindings.JUMP), btnKeyJump);
        drawButtonText(getKeyButtonLabel(KeyBindings.PAUSE), btnKeyPause);
        drawButtonText("Reset Keys", btnResetKeys);

        drawButtonText("-", btnMusicMinus);
        drawButtonText("+", btnMusicPlus);
        drawButtonText("-", btnSfxMinus);
        drawButtonText("+", btnSfxPlus);
        drawButtonText(audio.isMuted() ? "Sound: OFF" : "Sound: ON", btnMute);
        drawButtonText("Back", btnBack);

        batch.end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            goBack();
            return;
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);
            AudioManager audio = game.getAudioManager();

            if (btnMusicMinus.contains(touchPos.x, touchPos.y)) {
                audio.setMusicVolume(audio.getMusicVolume() - 0.1f);
            } else if (btnMusicPlus.contains(touchPos.x, touchPos.y)) {
                audio.setMusicVolume(audio.getMusicVolume() + 0.1f);
            } else if (btnSfxMinus.contains(touchPos.x, touchPos.y)) {
                audio.setSfxVolume(audio.getSfxVolume() - 0.1f);
            } else if (btnSfxPlus.contains(touchPos.x, touchPos.y)) {
                audio.setSfxVolume(audio.getSfxVolume() + 0.1f);
            } else if (btnMute.contains(touchPos.x, touchPos.y)) {
                audio.setMuted(!audio.isMuted());
            } else if (btnBack.contains(touchPos.x, touchPos.y)) {
                goBack();
            }
        }
    }

    private void startRebinding(String action) {
        waitingForAction = action;
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode != Input.Keys.ESCAPE) {
                    KeyBindings.setKey(action, keycode);
                }
                waitingForAction = null;
                Gdx.input.setInputProcessor(null);
                return true;
            }
        });
    }

    private void drawKeyButtonRect(Rectangle rect, String action) {
        boolean isWaiting = action.equals(waitingForAction);
        Color color = isWaiting ? Color.valueOf("B58900CC") : Color.valueOf("3E5C63CC");
        drawButtonRect(rect, color);
    }

    private String getKeyButtonLabel(String action) {
        return action.equals(waitingForAction) ? "Press key..." : KeyBindings.getKeyName(action);
    }

    private void goBack() {
        System.out.println("BACK CLICKED");
        game.setScreen(new MenuScreen(game, null));
        dispose();
    }

    private void drawButtonRect(Rectangle rect, Color color) {
        shapeRenderer.setColor(color);
        shapeRenderer.rect(rect.x, rect.y, rect.width, rect.height);
    }

    private void drawButtonText(String text, Rectangle rect) {
        drawCenteredText(text, rect.x, rect.width, rect.y, rect.height);
    }

    private void drawCenteredText(String text, float x, float width, float y, float height) {
        layout.setText(font, text);
        float textX = x + (width - layout.width) / 2f;
        float textY = y + (height + layout.height) / 2f;
        font.draw(batch, layout, textX, textY);
    }

    private void drawLabel(String text, float x, float y) {
        font.draw(batch, text, x, y);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        titleFont.dispose();
        font.dispose();
    }
}
