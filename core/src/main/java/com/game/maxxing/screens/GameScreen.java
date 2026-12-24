package com.game.maxxing.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.game.maxxing.MaxxingGame;
import com.game.maxxing.entities.GameItem;
import com.game.maxxing.levels.Level;
import com.game.maxxing.levels.LevelLoader;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.player.Player;

public class GameScreen extends ScreenAdapter {
    private static final float VIEW_WIDTH = 25f;  // 25 тайлов в ширину
    private static final float VIEW_HEIGHT = 15f; // 15 тайлов в высоту (ровно под карту!)
    private static final float TILE = CollisionManager.TILE_SIZE; // 1.0f

    private final MaxxingGame game;
    private final Batch batch;
    private final BitmapFont font;

    private final OrthographicCamera camera;
    private final Matrix4 hudMatrix = new Matrix4().setToOrtho2D(0, 0, 1920, 1080);

    private final Level level;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final Player player;

    private boolean hasKey = false;
    private float speedTimer = 0f;
    private float shieldTimer = 0f;
    private String statusMessage = "";
    private boolean levelTransitioning = false;

    private final Rectangle playerRect = new Rectangle();

    public GameScreen(MaxxingGame game) {
        this(game, "levels/level1.properties");
    }

    public GameScreen(MaxxingGame game, String levelPath) {
        this.game = game;
        this.batch = game.getBatch();
        this.font = game.getFont();

        this.level = LevelLoader.load(levelPath);
        // Масштаб 1f / 16f делает 16 пикселей карты равными 1.0f единице игрока!
        this.mapRenderer = new OrthogonalTiledMapRenderer(level.map, 1f / 16f);

        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, VIEW_WIDTH, VIEW_HEIGHT);

        this.player = new Player(level.playerSpawn.x, level.playerSpawn.y, level.collisions);
    }

    @Override
    public void show() {
        player.getState().startNewLevel();
        player.reset(level.playerSpawn.x, level.playerSpawn.y);
    }

    @Override
    public void render(float delta) {
        update(delta);
        if (levelTransitioning) return;

        ScreenUtils.clear(Color.BLACK);

        // Камера следует за игроком в тайловых единицах
        float halfW = VIEW_WIDTH / 2f;
        float halfH = VIEW_HEIGHT / 2f;

        float targetX = Math.max(halfW, Math.min(player.getX() + 0.5f, level.widthInTiles - halfW));
        float targetY = Math.max(halfH, Math.min(player.getY() + 0.5f, level.heightInTiles - halfH));

        camera.position.x += (targetX - camera.position.x) * 6f * delta;
        camera.position.y += (targetY - camera.position.y) * 6f * delta;
        camera.update();

        // Отрисовка карты (фон, земля, платформы)
        mapRenderer.setView(camera);
        mapRenderer.render();

        // Отрисовка предметов и игрока
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (GameItem item : level.items) {
            item.draw(batch);
        }
        player.draw(batch);
        batch.end();

        // Отрисовка интерфейса (HUD)
        batch.setProjectionMatrix(hudMatrix);
        batch.begin();
        font.draw(batch, "Lives: " + player.getLives(), 40, 1040);
        font.draw(batch, "Key: " + (hasKey ? "YES" : "NO"), 40, 1000);
        if (speedTimer > 0) font.draw(batch, String.format("Speed: %.1fs", speedTimer), 40, 960);
        if (shieldTimer > 0) font.draw(batch, String.format("Shield: %.1fs", shieldTimer), 40, 920);
        if (!statusMessage.isEmpty()) font.draw(batch, statusMessage, 800, 540);
        batch.end();
    }

    private void update(float delta) {
        if (player.getLives() <= 0) {
            statusMessage = "GAME OVER (Press R)";
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                game.setScreen(new GameScreen(game));
                dispose();
            }
            return;
        }

        if (speedTimer > 0) speedTimer -= delta;
        if (shieldTimer > 0) shieldTimer -= delta;

        float effectiveDelta = (speedTimer > 0) ? delta * 1.5f : delta;
        player.update(effectiveDelta);

        playerRect.set(player.getX(), player.getY(), TILE, TILE);

        // Падение в пропасть
        if (player.getY() < -2f) {
            if (shieldTimer <= 0) {
                player.takeDamage();
            }
            if (player.getLives() > 0) {
                player.reset(level.playerSpawn.x, level.playerSpawn.y);
            }
        }

        for (GameItem item : level.items) {
            if (!item.active || !playerRect.overlaps(item.bounds)) continue;

            switch (item.type) {
                case KEY:
                    hasKey = true;
                    item.active = false;
                    break;
                case POWERUP:
                    if (item.effect == GameItem.PowerUpEffect.SPEED) speedTimer = level.config.boostDuration;
                    if (item.effect == GameItem.PowerUpEffect.SHIELD) shieldTimer = level.config.shieldDuration;
                    if (item.effect == GameItem.PowerUpEffect.LIFE) {
                        // Вызов добавления жизни
                    }
                    item.active = false;
                    break;
                case HAZARD:
                    if (shieldTimer <= 0) {
                        player.takeDamage();
                        if (player.getLives() > 0) {
                            player.reset(level.playerSpawn.x, level.playerSpawn.y);
                        }
                    }
                    break;
                case EXIT:
                    if (hasKey && !levelTransitioning) {
                        if (level.config.nextLevel != null && !level.config.nextLevel.isEmpty()) {
                            levelTransitioning = true;
                            String nextPath = level.config.nextLevel;
                            Gdx.app.postRunnable(() -> {
                                game.setScreen(new GameScreen(game, nextPath));
                                dispose();
                            });
                        } else {
                            statusMessage = "GAME COMPLETE! YOU WIN!";
                        }
                    } else if (!hasKey) {
                        statusMessage = "Find the key first!";
                    }
                    break;

            }
        }
    }

    @Override
    public void dispose() {
        level.dispose();
        mapRenderer.dispose();
        player.dispose();
    }
}

//package com.game.maxxing.screens;
//
//import com.badlogic.gdx.Gdx;
//import com.badlogic.gdx.Screen;
//import com.badlogic.gdx.ScreenAdapter;
//import com.badlogic.gdx.graphics.Color;
//import com.badlogic.gdx.graphics.OrthographicCamera;
//import com.badlogic.gdx.graphics.Texture;
//import com.badlogic.gdx.graphics.g2d.Batch;
//import com.badlogic.gdx.graphics.g2d.SpriteBatch;
//import com.badlogic.gdx.utils.ScreenUtils;
//import com.badlogic.gdx.utils.viewport.ExtendViewport;
//import com.badlogic.gdx.utils.viewport.FitViewport;
//import com.badlogic.gdx.utils.viewport.Viewport;
//import com.game.maxxing.MaxxingGame;
//import com.game.maxxing.entities.background.Background;
//import com.game.maxxing.physics.CollisionManager;
//import com.game.maxxing.player.Player;
//
//public class GameScreen extends ScreenAdapter {
//
//    private static final float WORLD_WIDTH = 16f;
//    private static final float WORLD_HEIGHT = 9f;
//    private final Batch batch;
//    private final Texture backgroundTexture = new Texture(Gdx.files.internal("levels/background.png"));
//    private final Viewport gameViewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT);
//    private final OrthographicCamera camera =
//        (OrthographicCamera) gameViewport.getCamera();
//
//    private final CollisionManager collisions = createTestFloor();
//    private final Player player = new Player(WORLD_WIDTH / 2f, CollisionManager.TILE_SIZE, collisions);
//
//
//
//
//
//    public GameScreen(MaxxingGame game){
////        this.game = game;
//        this.batch = game.getBatch();
//
//        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
//
//    }
//
//    @Override
//    public void resize(int width, int height) {
//        gameViewport.update(width, height, true);
//
//    }
//
//    @Override
//    public void show() {
//        resetGame();
//    }
//
//    private void resetGame(){
//        player.reset(WORLD_WIDTH/2, WORLD_HEIGHT/2);
//    }
//
//
//
//    /**
//     * Temporary invisible floor along the bottom row until levels are loaded from files.
//     *
//     * @return collision tiles with one floor row
//     */
//    private static CollisionManager createTestFloor() {
//        CollisionManager floor = new CollisionManager();
//        for (int x = 0; x < WORLD_WIDTH; x++) {
//            floor.addSolidTile(x, 0);
//        }
//        return floor;
//    }
//
//    @Override
//    public void render(float delta){
//        player.update(delta);
//        ScreenUtils.clear(Color.BLACK);
//        gameViewport.apply();
//        batch.setProjectionMatrix(gameViewport.getCamera().combined);
//
//        batch.begin();
//
//        drawBackground();
//        player.draw(batch);
//
//        batch.end();
//
//    }
//    private void drawBackground() {
//        // Calculate how many times the texture fits into the world dimensions
//        float u2 = gameViewport.getWorldWidth() / WORLD_WIDTH;
//        float v2 = gameViewport.getWorldHeight() / WORLD_HEIGHT;
//
//        // Draw with custom UV coordinates to correctly repeat the texture
//        batch.draw(backgroundTexture, 0, 0, gameViewport.getWorldWidth(), gameViewport.getWorldHeight(), 0, 0, u2, v2);
//    }
//
//    @Override
//    public void dispose(){
//        backgroundTexture.dispose();
//        player.dispose();
//    }
//
