package io.marmalad.gen_game_of_life.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.marmalad.gen_game_of_life.GameOfLife;
import io.marmalad.gen_game_of_life.control.BrushController;
import io.marmalad.gen_game_of_life.model.FillingMode;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationMode;
import io.marmalad.gen_game_of_life.storage.SimulationStorage;
import io.marmalad.gen_game_of_life.ui.ControlPanel;
import io.marmalad.gen_game_of_life.ui.SimulationHud;
import io.marmalad.gen_game_of_life.view.GridView;

import java.io.IOException;

public class SimulationScreen extends ScreenAdapter implements ControlPanel.Listener {
    private static final int MAX_STEPS_PER_FRAME = 20;
    private static final int INITIAL_WIDTH = 125;
    private static final int INITIAL_HEIGHT = 125;
    private static final int INITIAL_TPS = 15;
    private static final int CELL_SIZE = 25;

    private final GameOfLife game;
    private final GridModel gridModel;
    private final GridView gridView;
    private final OrthographicCamera camera;
    private final BrushController brushController;
    private final Viewport viewport;

    private SimulationHud hud;
    private InputMultiplexer inputMultiplexer;

    private SimulationMode currentMode = SimulationMode.GENERAL;
    private boolean paused = true;
    private float stepInterval = 1f / INITIAL_TPS;
    private float stepAccumulator = 0f;

    public SimulationScreen(final GameOfLife game) {
        this.game = game;

        this.gridModel = new GridModel(INITIAL_WIDTH, INITIAL_HEIGHT);
        this.gridModel.fillWithRandomAliveness(0.2f);
        this.gridView = new GridView(game.shapeRenderer, CELL_SIZE);

        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        centerCamera();

        this.brushController = new BrushController(camera, gridModel, gridView);
        this.viewport = new ScreenViewport(camera);
    }

    @Override
    public void show() {
        if (hud == null) {
            hud = new SimulationHud(
                game.spriteBatch,
                gridModel,
                this,
                brushController::setBrush,
                INITIAL_TPS
            );
            inputMultiplexer = new InputMultiplexer(hud.getInputProcessor(), brushController);
        }

        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    @Override
    public void render(float delta) {
        brushController.update(delta);
        update(delta);
        camera.update();

        ScreenUtils.clear(Color.DARK_GRAY);
        gridView.render(gridModel, camera);
        hud.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, false);
        if (hud != null) {
            hud.resize(width, height);
        }
    }

    @Override
    public void dispose() {
        if (hud != null) {
            hud.dispose();
        }
    }

    @Override
    public void onTogglePause(boolean paused) {
        this.paused = paused;
        this.stepAccumulator = 0f;
    }

    @Override
    public void onStep() {
        gridModel.update();
    }

    @Override
    public void onSpeedChanged(int tickPerSecond) {
        this.stepInterval = 1f / tickPerSecond;
    }

    @Override
    public void onModeChanged(SimulationMode selected) {
        applyMode(selected);
    }

    @Override
    public void onToggleModeSettings() {
        hud.toggleModeSettings();
    }

    @Override
    public void onFill(FillingMode fillingMode, float chance) {
        switch (fillingMode) {
            case RANDOM_ALIVENESS -> gridModel.fillWithRandomAliveness(chance);
            case RANDOM_GENOME -> gridModel.fillWithRandomGenome(chance);
        }
    }

    @Override
    public void onClear() {
        gridModel.fillWithEmptyCells();
    }

    @Override
    public void onResize(int width, int height) {
        gridModel.resize(width, height);
        stepAccumulator = 0f;
        centerCamera();
    }

    @Override
    public void onSave() {
        hud.openSaveDialog(file -> {
            try {
                SimulationStorage.save(file, gridModel, currentMode);
            } catch (IOException e) {
                hud.showError("Не удалось сохранить файл", e);
            }
        });
    }

    @Override
    public void onLoad() {
        hud.openLoadDialog(file -> {
            try {
                SimulationMode loadedMode = SimulationStorage.load(file, gridModel);
                paused = true;
                stepAccumulator = 0f;
                applyMode(loadedMode);
                hud.syncState(loadedMode, gridModel.getWidth(), gridModel.getHeight(), true);
                centerCamera();
            } catch (IOException e) {
                hud.showError("Не удалось загрузить файл", e);
            }
        });
    }

    private void update(float delta) {
        if (paused) {
            return;
        }

        stepAccumulator += Math.min(delta, 0.25f);

        int stepsThisFrame = 0;
        while (stepAccumulator >= stepInterval && stepsThisFrame < MAX_STEPS_PER_FRAME) {
            gridModel.update();
            stepAccumulator -= stepInterval;
            stepsThisFrame++;
        }

        if (stepsThisFrame == MAX_STEPS_PER_FRAME) {
            stepAccumulator = 0f;
        }
    }

    private void centerCamera() {
        camera.position.set(
            gridModel.getWidth() / 2f * gridView.getCellSize(),
            gridModel.getHeight() / 2f * gridView.getCellSize(),
            0
        );
        camera.update();
    }

    private void applyMode(SimulationMode selected) {
        currentMode = selected;
        gridModel.setUpdateRule(selected.createUpdateRule());
        hud.setMode(selected);
    }
}
