package com.game.maxxing.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.game.maxxing.KeyBindings;
import com.game.maxxing.MaxxingGame;
import com.game.maxxing.entities.background.Background;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.player.Player;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class GameScreen extends ScreenAdapter {

    public enum GameState {
        PLAYING,
        PAUSED,
        VICTORY,
        GAME_OVER
    }

    private final BitmapFont font;
    private final Viewport hudViewport = new ScreenViewport();
    private GameState state = GameState.PLAYING;

    private final ShapeRenderer shapeRenderer;
    private final Rectangle resumeBtn = new Rectangle();
    private final Rectangle settingsBtn = new Rectangle();
    private final Rectangle menuBtn = new Rectangle();
    private final Vector2 touchPoint = new Vector2();

    private int score = 0;
    private int hp = 3;
    private float elapsedTime = 0f;

    private final MaxxingGame game;

    private static final float WORLD_WIDTH = 16f;
    private static final float WORLD_HEIGHT = 9f;
    private final Batch batch;
    private final Texture backgroundTexture = new Texture(Gdx.files.internal("levels/background.png"));
    private final Viewport gameViewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT);
    private final OrthographicCamera camera =
        (OrthographicCamera) gameViewport.getCamera();

    private final CollisionManager collisions = createTestFloor();
    private final Player player = new Player(WORLD_WIDTH / 2f, CollisionManager.TILE_SIZE, collisions);





    public GameScreen(MaxxingGame game){
        this.game = game;
        this.batch = game.getBatch();
        this.font = game.getFont();
        this.shapeRenderer = game.getShapeRenderer();

        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

    }

    @Override
    public void resize(int width, int height) {
        gameViewport.update(width, height, true);
        hudViewport.update(width, height, true);

    }

    @Override //клавиши тип resetkeys
    public void show() {
        //resetGame();
        state = GameState.PLAYING;
        player.getMovement().setKeys(
            KeyBindings.getKey(KeyBindings.MOVE_LEFT),
            KeyBindings.getKey(KeyBindings.MOVE_RIGHT),
            KeyBindings.getKey(KeyBindings.JUMP),
            com.badlogic.gdx.Input.Keys.DOWN,
            com.badlogic.gdx.Input.Keys.SHIFT_LEFT
        );
    }

    private void resetGame(){
        player.reset(WORLD_WIDTH/2, WORLD_HEIGHT/2);
    }



    /**
     * Temporary invisible floor along the bottom row until levels are loaded from files.
     *
     * @return collision tiles with one floor row
     */
    private static CollisionManager createTestFloor() {
        CollisionManager floor = new CollisionManager();
        for (int x = 0; x < WORLD_WIDTH; x++) {
            floor.addSolidTile(x, 0);
        }
        return floor;
    }

    @Override
    public void render(float delta){
        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            state = GameState.PAUSED;
            game.setScreen(new MenuScreen(game, this));
            return;
        }
        //player.update(delta);
        if (Gdx.input.isKeyJustPressed(KeyBindings.getKey(KeyBindings.PAUSE))) {
            state = (state == GameState.PLAYING) ? GameState.PAUSED : GameState.PLAYING;
        }
        if (state == GameState.PLAYING) {
            elapsedTime += delta;
            player.update(delta);
        }

        if (player.isDead()) {
            state = GameState.GAME_OVER;
        }

        if (state == GameState.PAUSED) {
            handlePauseClick();
        }
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) {
            handleEndScreenClick();
        }
        ScreenUtils.clear(Color.BLACK);

        ScreenUtils.clear(Color.BLACK);
        handleCameraZoom(delta);
        gameViewport.apply();
        batch.setProjectionMatrix(gameViewport.getCamera().combined);

        batch.begin();

        drawBackground();
        player.draw(batch);

        batch.end();
        drawHud();

    }
    private void drawBackground() {
        // Calculate how many times the texture fits into the world dimensions
        float u2 = gameViewport.getWorldWidth() / WORLD_WIDTH;
        float v2 = gameViewport.getWorldHeight() / WORLD_HEIGHT;

        // Draw with custom UV coordinates to correctly repeat the texture
        batch.draw(backgroundTexture, 0, 0, gameViewport.getWorldWidth(), gameViewport.getWorldHeight(), 0, 0, u2, v2);
    }

    private void drawHud() {
        hudViewport.apply();
        batch.setProjectionMatrix(hudViewport.getCamera().combined);

        float width = hudViewport.getWorldWidth();
        float height = hudViewport.getWorldHeight();

        batch.begin();
        font.draw(batch, "HP: " + hp, 20, height - 20);
        font.draw(batch, "Score: " + score, 20, height - 55);
        font.draw(batch, String.format("Time: %.1f", elapsedTime), width - 160, height - 20);

        batch.end();
        if (state == GameState.PAUSED) {
            drawPauseMenu();
        }
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) {
            drawEndScreen();
        }
    }

    private void handlePauseClick() {
        if (!Gdx.input.justTouched()) {
            return;
        }
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        hudViewport.unproject(touchPoint);

        if (resumeBtn.contains(touchPoint)) {
            state = GameState.PLAYING;
        } else if (settingsBtn.contains(touchPoint)) {
            game.setScreen(new SettingsScreen(game, this));
        } else if (menuBtn.contains(touchPoint)) {
            game.setScreen(new MenuScreen(game, null));
        }
    }

    private void drawPauseMenu() {
        hudViewport.apply();
        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();

        float btnW = 240f;
        float btnH = 50f;
        float gap = 20f;
        float centerX = (w - btnW) / 2f;
        float centerY = h / 2f;

        resumeBtn.set(centerX, centerY + gap, btnW, btnH);
        settingsBtn.set(centerX, centerY - btnH, btnW, btnH);
        menuBtn.set(centerX, centerY - btnH * 2 - gap, btnW, btnH);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudViewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0f, 0f, 0f, 0.55f);
        shapeRenderer.rect(0, 0, w, h);

        shapeRenderer.setColor(0.2f, 0.2f, 0.25f, 0.95f);
        shapeRenderer.rect(resumeBtn.x, resumeBtn.y, resumeBtn.width, resumeBtn.height);
        shapeRenderer.rect(settingsBtn.x, settingsBtn.y, settingsBtn.width, settingsBtn.height);
        shapeRenderer.rect(menuBtn.x, menuBtn.y, menuBtn.width, menuBtn.height);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        font.draw(batch, "PAUSED", centerX + 60, centerY + btnH + gap + 50);
        font.draw(batch, "Resume", resumeBtn.x + 65, resumeBtn.y + 33);
        font.draw(batch, "Settings", settingsBtn.x + 60, settingsBtn.y + 33);
        font.draw(batch, "Main Menu", menuBtn.x + 48, menuBtn.y + 33);
        batch.end();
    }

    //game over and wins

    public void triggerVictory() {
        state = GameState.VICTORY;
    }

    public void triggerGameOver() {
        state = GameState.GAME_OVER;
    }

    private void handleEndScreenClick() {
        if (!Gdx.input.justTouched()) {
            return;
        }
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        hudViewport.unproject(touchPoint);

        if (menuBtn.contains(touchPoint)) {
            game.setScreen(new MenuScreen(game, null));
        }
    }

    private void drawEndScreen() {
        hudViewport.apply();
        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();

        float btnW = 240f;
        float btnH = 50f;
        float centerX = (w - btnW) / 2f;
        float centerY = h / 2f;

        menuBtn.set(centerX, centerY - btnH, btnW, btnH);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudViewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0f, 0f, 0f, 0.65f);
        shapeRenderer.rect(0, 0, w, h);

        shapeRenderer.setColor(0.2f, 0.2f, 0.25f, 0.95f);
        shapeRenderer.rect(menuBtn.x, menuBtn.y, menuBtn.width, menuBtn.height);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        String title = (state == GameState.VICTORY) ? "VICTORY!" : "GAME OVER";

        batch.begin();
        font.draw(batch, title, centerX + 35, centerY + 60);
        font.draw(batch, "Main Menu", menuBtn.x + 48, menuBtn.y + 33);
        batch.end();
    }

    private void handleCameraZoom(float delta) {
        if (!(gameViewport.getCamera() instanceof OrthographicCamera)) {
            return;
        }
        OrthographicCamera cam = (OrthographicCamera) gameViewport.getCamera();
        float zoomSpeed = 1.0f;

        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.EQUALS)
            || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.PLUS)) {
            cam.zoom -= zoomSpeed * delta; // приблизить
        }
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.MINUS)) {
            cam.zoom += zoomSpeed * delta; // отдалить
        }

        // лимит зума
        cam.zoom = MathUtils.clamp(cam.zoom, 0.5f, 2.0f);
        cam.update();
    }

    @Override
    public void dispose(){
        backgroundTexture.dispose();
        player.dispose();
    }
//    private void followPlayer() {
//
//        camera.position.set(
//            player.getX(),
//            player.getY(),
//            0
//        );
//
//        camera.update();
//    }
}


//public class GameScreen implements Screen {
//    private final SpriteBatch batch;
//    private final Background background;
//    private final Viewport viewport;
//
//    public GameScreen(SpriteBatch batch) {
//        this.batch = batch;
//        // Виртуальный размер мира (например, 800x480)
//        this.viewport = new FitViewport(800, 480);
//
//
//        // Картинка bg_green.png из папки assets + зелёный цвет под ней
//        this.background = new Background("levels/exampleLVL.png", new Color(0.35f, 0.72f, 0.96f, 1f));
//    }
//
//    @Override
//    public void render(float delta) {
//        viewport.apply();
//        batch.setProjectionMatrix(viewport.getCamera().combined);
//
//        // Рисуем цвет и картинку фона
//        background.render(batch, viewport.getWorldWidth(), viewport.getWorldHeight());
//
//        // Здесь дальше можно рисовать остальные объекты (игрока и т.д.)
//    }
//
//    @Override
//    public void resize(int width, int height) {
//        viewport.update(width, height, true);
//    }
//
//    @Override public void show() {}
//    @Override public void pause() {}
//    @Override public void resume() {}
//    @Override public void hide() {}
//
//    @Override
//    public void dispose() {
//        background.dispose();
//    }
//}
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
