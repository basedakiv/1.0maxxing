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
import com.game.maxxing.MaxxingGame;
import com.game.maxxing.entities.background.Background;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.player.Player;

public class GameScreen extends ScreenAdapter {
//    private final MaxxingGame game;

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
//        this.game = game;
        this.batch = game.getBatch();

        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

    }

    @Override
    public void resize(int width, int height) {
        gameViewport.update(width, height, true);

    }

    @Override
    public void show() {
        resetGame();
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
        player.update(delta);
        ScreenUtils.clear(Color.BLACK);
        gameViewport.apply();
        batch.setProjectionMatrix(gameViewport.getCamera().combined);

        batch.begin();

        drawBackground();
        player.draw(batch);

        batch.end();

    }
    private void drawBackground() {
        // Calculate how many times the texture fits into the world dimensions
        float u2 = gameViewport.getWorldWidth() / WORLD_WIDTH;
        float v2 = gameViewport.getWorldHeight() / WORLD_HEIGHT;

        // Draw with custom UV coordinates to correctly repeat the texture
        batch.draw(backgroundTexture, 0, 0, gameViewport.getWorldWidth(), gameViewport.getWorldHeight(), 0, 0, u2, v2);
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
