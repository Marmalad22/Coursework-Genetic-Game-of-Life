package io.marmalad.gen_game_of_life.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.kotcrab.vis.ui.FocusManager;
import com.kotcrab.vis.ui.util.dialog.Dialogs;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.kotcrab.vis.ui.widget.file.FileChooser;
import com.kotcrab.vis.ui.widget.file.FileTypeFilter;
import com.kotcrab.vis.ui.widget.file.SingleFileChooserListener;
import io.marmalad.gen_game_of_life.GameOfLife;
import io.marmalad.gen_game_of_life.control.BrushController;
import io.marmalad.gen_game_of_life.control.brushes.DrawingBrush;
import io.marmalad.gen_game_of_life.control.brushes.ErasingBrush;
import io.marmalad.gen_game_of_life.control.brushes.MovingBrush;
import io.marmalad.gen_game_of_life.model.FillingMode;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationMode;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGenetics;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithSpecificRules;
import io.marmalad.gen_game_of_life.storage.SimulationStorage;
import io.marmalad.gen_game_of_life.ui.*;
import io.marmalad.gen_game_of_life.view.GridView;

import java.io.IOException;

public class SimulationScreen extends ScreenAdapter implements ControlPanel.Listener {
    private final GameOfLife game;

    private final GridModel gridModel;
    private final GridView gridView;

    private final OrthographicCamera camera;
    private final BrushController brushController;
    private final Viewport viewport;

    private Stage uiStage;
    private ControlPanel controlPanel;
    private ModeSettingsWindow modeSettingsWindow;
    private FileChooser fileChooser;
    private InputMultiplexer inputMultiplexer;

    private static final int MAX_STEPS_PER_FRAME = 20;
    private static final int INITIAL_WIDTH = 125;
    private static final int INITIAL_HEIGHT = 125;

    private SimulationMode currentMode = SimulationMode.GENERAL;
    private boolean paused = true;
    private float stepInterval = 1f / 15f;
    private float stepAccumulator = 0f;

    public SimulationScreen(final GameOfLife game) {
        this.game = game;

        this.gridModel = new GridModel(INITIAL_WIDTH, INITIAL_HEIGHT, 0.05f);
        this.gridModel.fillWithRandomAliveness(0.2f);
        this.gridModel.setUpdateRule(new UpdateWithGeneralRule());
        this.gridView = new GridView(game.shapeRenderer, 25);

        this.camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        centerCamera();

        this.brushController = new BrushController(camera, gridModel, gridView);
        this.viewport = new ScreenViewport(camera);
    }

    @Override
    public void show() {
        if (uiStage == null) {
            FileChooser.setDefaultPrefsName("io.marmalad.gen_game_of_life.filechooser");

            uiStage = new Stage(new ScreenViewport(), game.spriteBatch);
            final Vector2 stageCoords = new Vector2();
            uiStage.addCaptureListener(new InputListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    if (!(event.getTarget() instanceof VisTextField)) {
                        FocusManager.resetFocus(uiStage);
                        uiStage.setKeyboardFocus(null);
                        uiStage.setScrollFocus(null);
                    }
                    return false;
                }

                @Override
                public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    uiStage.screenToStageCoordinates(stageCoords.set(Gdx.input.getX(), Gdx.input.getY()));
                    if (uiStage.hit(stageCoords.x, stageCoords.y, true) == null) {
                        FocusManager.resetFocus(uiStage);
                        uiStage.setKeyboardFocus(null);
                        uiStage.setScrollFocus(null);
                        event.stop();
                    }
                    return false;
                }
            });

            uiStage.addListener(new InputListener() {
                @Override
                public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                    uiStage.screenToStageCoordinates(stageCoords.set(Gdx.input.getX(), Gdx.input.getY()));
                    return uiStage.hit(stageCoords.x, stageCoords.y, true) != null;
                }
            });

            controlPanel = new ControlPanel(this, 15, INITIAL_WIDTH, INITIAL_HEIGHT);
            VisTable root = new VisTable();
            root.setFillParent(true);
            root.setTouchable(Touchable.childrenOnly);
            root.add(controlPanel).left().top();

            root.add().expand();

            ToolbarPanel toolbarPanel = new ToolbarPanel();
            toolbarPanel.addTool(
                "Движение",
                () -> brushController.setBrush(new MovingBrush())
            );
            toolbarPanel.addTool(
                "Клетка",
                () -> brushController.setBrush(new DrawingBrush())
            );
            toolbarPanel.addTool(
                "Ластик",
                () -> brushController.setBrush(new ErasingBrush())
            );
            toolbarPanel.selectTool(0);
            root.add(toolbarPanel).right().top();

            uiStage.addActor(root);

            modeSettingsWindow = new ModeSettingsWindow(gridModel);
            modeSettingsWindow.setVisible(false);
            uiStage.addActor(modeSettingsWindow);
            modeSettingsWindow.centerWindow();

            fileChooser = new FileChooser(FileChooser.Mode.OPEN);
            fileChooser.setSelectionMode(FileChooser.SelectionMode.FILES);
            FileTypeFilter filter = new FileTypeFilter(false);
            filter.addRule("Game of Life (*.gol)", "gol");
            fileChooser.setFileTypeFilter(filter);

            inputMultiplexer = new InputMultiplexer(uiStage, brushController);
        }

        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    private void update(float delta) {
        if (paused) return;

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
        switch (selected) {
            case SimulationMode.GENERAL -> {
                gridModel.setUpdateRule(new UpdateWithGeneralRule());
                modeSettingsWindow.setMode(SimulationMode.GENERAL);
            }
            case SimulationMode.SPECIFIC -> {
                gridModel.setUpdateRule(new UpdateWithSpecificRules());
                modeSettingsWindow.setMode(SimulationMode.SPECIFIC);
            }
            case SimulationMode.GENETICS -> {
                gridModel.setUpdateRule(new UpdateWithGenetics());
                modeSettingsWindow.setMode(SimulationMode.GENETICS);
            }
        }
    }

    @Override
    public void render(float delta) {
        brushController.update(delta);
        update(delta);
        camera.update();

        ScreenUtils.clear(Color.DARK_GRAY);
        gridView.render(gridModel, camera);
        uiStage.act(delta);
        uiStage.draw();
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, false);
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        uiStage.dispose();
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
        boolean show = !modeSettingsWindow.isVisible();
        modeSettingsWindow.setVisible(show);
        if (show) {
            modeSettingsWindow.toFront();
        }
    }

    @Override
    public void onFill(FillingMode fillingMode, float chance) {
        switch (fillingMode) {
            case FillingMode.RANDOM_ALIVENESS -> gridModel.fillWithRandomAliveness(chance);
            case FillingMode.RANDOM_GENOME -> gridModel.fillWithRandomGenome(chance);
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
        fileChooser.setMode(FileChooser.Mode.SAVE);
        fileChooser.setListener(new SingleFileChooserListener() {
            @Override
            protected void selected(FileHandle file) {
                FileHandle target = file.extension().equalsIgnoreCase("gol")
                    ? file
                    : file.sibling(file.name() + ".gol");
                try {
                    SimulationStorage.save(target, gridModel, currentMode);
                } catch (IOException e) {
                    Dialogs.showErrorDialog(uiStage, "Не удалось сохранить файл", e);
                }
            }
        });
        uiStage.addActor(fileChooser.fadeIn());
    }

    @Override
    public void onLoad() {
        fileChooser.setMode(FileChooser.Mode.OPEN);
        fileChooser.setListener(new SingleFileChooserListener() {
            @Override
            protected void selected(FileHandle file) {
                try {
                    SimulationMode loadedMode = SimulationStorage.load(file, gridModel);
                    paused = true;
                    stepAccumulator = 0f;
                    applyMode(loadedMode);
                    controlPanel.syncState(loadedMode, gridModel.getWidth(), gridModel.getHeight(), true);
                    centerCamera();
                } catch (IOException e) {
                    Dialogs.showErrorDialog(uiStage, "Не удалось загрузить файл", e);
                }
            }
        });
        uiStage.addActor(fileChooser.fadeIn());
    }
}
