package com.game.maxxing;
import com.game.maxxing.screens.PlayerTestScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.game.maxxing.screens.ControlsScreen;

public class MaxxingGame extends Game {
    private ShapeRenderer shapeRenderer;
    private Batch batch;
    private BitmapFont font;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        // Generate font from TrueType file
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/CherryCreamSoda-Regular.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        parameter.color = Color.WHITE;
        font = generator.generateFont(parameter);
        generator.dispose();

        setScreen(new PlayerTestScreen());
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
    }
    public Batch getBatch() {
        return batch;
    }

    public ShapeRenderer getShapeRenderer() {
        return shapeRenderer;
    }

    public BitmapFont getFont() {
        return font;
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
//    @Overrides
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
