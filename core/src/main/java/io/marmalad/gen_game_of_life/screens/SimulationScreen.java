package io.marmalad.gen_game_of_life.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import io.marmalad.gen_game_of_life.GameOfLife;
import io.marmalad.gen_game_of_life.control.CameraInputController;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGenetics;
import io.marmalad.gen_game_of_life.view.GridView;

public class SimulationScreen extends ScreenAdapter {
    private final GameOfLife game;

    private final GridModel gridModel;
    private final GridView gridView;

    private final OrthographicCamera camera;
    private final CameraInputController cameraInputController;
    private final Viewport viewport;
    private final Stage uiStage;
    private final InputMultiplexer inputMultiplexer;

    private int stepSpeed = 4, maxStep = 1;
    private float step;
    private boolean paused = true;

    public SimulationScreen(final GameOfLife game) {
        this.game = game;

        this.gridModel = new GridModel(125, 125, 0.05f);
        this.gridModel.fillWithRandomAliveness(0.2f);
        this.gridModel.setUpdateRule(new UpdateWithGenetics());
        this.gridView = new GridView(game.shapeRenderer, 20);

        this.camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(
            gridModel.getWidth() / 2f * gridView.getCellSize(),
            gridModel.getHeight() / 2f * gridView.getCellSize(),
            0
        );
        cameraInputController = new CameraInputController(camera, gridModel, gridView);

        this.viewport = new ScreenViewport(camera);
        this.uiStage =  new Stage(new ScreenViewport(), game.spriteBatch);
        buildUi();
        this.inputMultiplexer = new InputMultiplexer(uiStage, cameraInputController);
        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    private void buildUi() {
        VisTable root = new VisTable();
        root.setFillParent(true);
        root.top().left();

        VisTable sidePanel = new VisTable();
        sidePanel.setBackground("window-bg");
        sidePanel.top();

        VisTextButton startButton = new VisTextButton("Start");
        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                paused = !paused;
                startButton.setText(paused ? "Start" : "Pause");
            }
        });

        sidePanel.setTouchable(Touchable.enabled);

        sidePanel.add(startButton).fillX().pad(8).row();
        root.add(sidePanel).growY().pad(8);
        root.add().expand().fill();
        uiStage.addActor(root);
    }

    private void update(float delta) {
        step += stepSpeed * delta;
        if (step >= maxStep) {
            step -= maxStep;
            gridModel.update();
        }
    }

    @Override
    public void render(float delta) {
        if (!paused) {
            update(delta);
        }

        ScreenUtils.clear(Color.DARK_GRAY);
        cameraInputController.update(delta);
        camera.update();
        gridView.render(gridModel, camera);
        uiStage.act(delta);
        uiStage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        uiStage.dispose();
    }
}
