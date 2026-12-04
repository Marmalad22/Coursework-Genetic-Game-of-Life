package io.marmalad.gen_game_of_life;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.kotcrab.vis.ui.VisUI;
import com.kotcrab.vis.ui.VisUI.SkinScale;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.screens.SimulationScreen;
import io.marmalad.gen_game_of_life.view.GridView;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameOfLife extends Game {
    public ShapeRenderer shapeRenderer;
    public SpriteBatch spriteBatch;

    @Override
    public void create() {
        VisUI.load(SkinScale.X1);
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();

        setScreen(new SimulationScreen(this));
    }

    @Override
    public void dispose () {
        super.dispose();
        VisUI.dispose();
        shapeRenderer.dispose();
    }
}
