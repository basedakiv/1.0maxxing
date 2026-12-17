package com.game.maxxing.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.game.maxxing.physics.CollisionManager;
import com.game.maxxing.player.Player;

/**
 * Small test level for checking the player on its own: a visible floor with a gap,
 * a wall and a platform. Press H to take damage and R to restart. Lives and deaths
 * are shown in the window title.
 */
public class PlayerTestScreen extends ScreenAdapter {

    private static final int VIEW_WIDTH_TILES = 20;
    private static final int VIEW_HEIGHT_TILES = 12;
    private static final float TILE = CollisionManager.TILE_SIZE;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport =
            new FitViewport(VIEW_WIDTH_TILES * TILE, VIEW_HEIGHT_TILES * TILE, camera);
    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final CollisionManager collisions = new CollisionManager();
    private final Player player;

    /**
     * Builds the test level and puts the player on the floor.
     */
    public PlayerTestScreen() {
        buildLevel();
        player = new Player(2 * TILE, TILE, collisions);
    }

    /**
     * Places the floor (with a two-tile gap), a wall on the right and a platform.
     */
    private void buildLevel() {
        for (int x = 0; x < VIEW_WIDTH_TILES; x++) {
            if (x != 13 && x != 14) {
                collisions.addSolidTile(x, 0);
            }
        }
        for (int y = 1; y < 5; y++) {
            collisions.addSolidTile(VIEW_WIDTH_TILES - 1, y);
        }
        for (int x = 6; x < 10; x++) {
            collisions.addPlatformTile(x, 3);
        }
    }

    /**
     * Updates and draws the test level and the player.
     *
     * @param delta seconds since the last frame
     */
    @Override
    public void render(float delta) {
        handleTestKeys();
        player.update(delta);
        Gdx.graphics.setTitle("Lives: " + player.getLives()
                + "   Deaths: " + player.getState().getDeathsThisLevel());

        ScreenUtils.clear(0.12f, 0.12f, 0.18f, 1f);
        viewport.apply();
        drawTiles();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        player.render(batch);
        batch.end();
    }

    /**
     * H hurts the player to test the red flash and sound, R restarts after dying.
     */
    private void handleTestKeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            player.takeDamage();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            player.getState().startNewLevel();
            player.respawn();
        }
    }

    /**
     * Draws solid tiles in grey and platform tiles in brown as simple rectangles.
     */
    private void drawTiles() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int x = 0; x < VIEW_WIDTH_TILES; x++) {
            for (int y = 0; y < VIEW_HEIGHT_TILES; y++) {
                if (collisions.isSolid(x, y)) {
                    shapes.setColor(0.45f, 0.45f, 0.5f, 1f);
                    shapes.rect(x * TILE, y * TILE, TILE, TILE);
                } else if (collisions.isPlatform(x, y)) {
                    shapes.setColor(0.6f, 0.4f, 0.25f, 1f);
                    shapes.rect(x * TILE, y * TILE + TILE * 0.75f, TILE, TILE * 0.25f);
                }
            }
        }
        shapes.end();
    }

    /**
     * Keeps the whole test level visible when the window size changes.
     *
     * @param width  new window width in pixels
     * @param height new window height in pixels
     */
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /**
     * Frees the batch, the shape renderer and the player.
     */
    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        player.dispose();
    }
}
