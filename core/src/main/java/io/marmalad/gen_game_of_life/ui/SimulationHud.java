package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.kotcrab.vis.ui.FocusManager;
import com.kotcrab.vis.ui.util.dialog.Dialogs;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextField;
import com.kotcrab.vis.ui.widget.file.FileChooser;
import com.kotcrab.vis.ui.widget.file.FileTypeFilter;
import com.kotcrab.vis.ui.widget.file.SingleFileChooserListener;
import io.marmalad.gen_game_of_life.control.brushes.Brush;
import io.marmalad.gen_game_of_life.control.brushes.CellBrush;
import io.marmalad.gen_game_of_life.control.brushes.MovingBrush;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationMode;

import java.util.function.Consumer;

public class SimulationHud {
    private static final String FILE_CHOOSER_PREFS = "io.marmalad.gen_game_of_life.filechooser";

    private final Stage stage;
    private final ControlPanel controlPanel;
    private final ModeSettingsWindow modeSettingsWindow;
    private final FileChooser fileChooser;
    private final Vector2 stageCoords = new Vector2();

    public SimulationHud(
        SpriteBatch batch,
        GridModel gridModel,
        ControlPanel.Listener controlListener,
        Consumer<Brush> onBrushSelected,
        int initialTps
    ) {
        FileChooser.setDefaultPrefsName(FILE_CHOOSER_PREFS);

        this.stage = new Stage(new ScreenViewport(), batch);
        installInputListeners();

        this.controlPanel = new ControlPanel(
            controlListener,
            initialTps,
            gridModel.getWidth(),
            gridModel.getHeight()
        );

        ToolbarPanel toolbarPanel = new ToolbarPanel();
        toolbarPanel.addTool("Движение", () -> onBrushSelected.accept(new MovingBrush()));
        toolbarPanel.addTool("Клетка", () -> onBrushSelected.accept(new CellBrush(GridModel::spawnCell)));
        toolbarPanel.addTool("Ластик", () -> onBrushSelected.accept(new CellBrush(GridModel::eraseCell)));
        toolbarPanel.selectTool(0);

        VisTable root = new VisTable();
        root.setFillParent(true);
        root.setTouchable(Touchable.childrenOnly);
        root.add(controlPanel).left().top();
        root.add().expand();
        root.add(toolbarPanel).right().top();
        stage.addActor(root);

        this.modeSettingsWindow = new ModeSettingsWindow(gridModel);
        this.modeSettingsWindow.setVisible(false);
        stage.addActor(modeSettingsWindow);
        this.modeSettingsWindow.centerWindow();

        this.fileChooser = createFileChooser();
    }

    private void installInputListeners() {
        stage.addCaptureListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (!(event.getTarget() instanceof VisTextField)) {
                    clearFocus();
                }
                return false;
            }

            @Override
            public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                if (!isCursorOverUi()) {
                    clearFocus();
                    event.stop();
                }
                return false;
            }
        });

        stage.addListener(new InputListener() {
            @Override
            public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                return isCursorOverUi();
            }
        });
    }

    private FileChooser createFileChooser() {
        FileChooser chooser = new FileChooser(FileChooser.Mode.OPEN);
        chooser.setSelectionMode(FileChooser.SelectionMode.FILES);
        FileTypeFilter filter = new FileTypeFilter(false);
        filter.addRule("Game of Life (*.gol)", "gol");
        chooser.setFileTypeFilter(filter);
        return chooser;
    }

    private boolean isCursorOverUi() {
        stage.screenToStageCoordinates(stageCoords.set(Gdx.input.getX(), Gdx.input.getY()));
        return stage.hit(stageCoords.x, stageCoords.y, true) != null;
    }

    private void clearFocus() {
        FocusManager.resetFocus(stage);
        stage.setKeyboardFocus(null);
        stage.setScrollFocus(null);
    }

    public InputProcessor getInputProcessor() {
        return stage;
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }

    public void setMode(SimulationMode mode) {
        modeSettingsWindow.setMode(mode);
    }

    public void toggleModeSettings() {
        boolean show = !modeSettingsWindow.isVisible();
        modeSettingsWindow.setVisible(show);
        if (show) {
            modeSettingsWindow.toFront();
        }
    }

    public void syncState(SimulationMode mode, int width, int height, boolean paused) {
        controlPanel.syncState(mode, width, height, paused);
    }

    public void openSaveDialog(Consumer<FileHandle> onFileSelected) {
        fileChooser.setMode(FileChooser.Mode.SAVE);
        fileChooser.setListener(new SingleFileChooserListener() {
            @Override
            protected void selected(FileHandle file) {
                FileHandle target = file.extension().equalsIgnoreCase("gol")
                    ? file
                    : file.sibling(file.name() + ".gol");
                onFileSelected.accept(target);
            }
        });
        stage.addActor(fileChooser.fadeIn());
    }

    public void openLoadDialog(Consumer<FileHandle> onFileSelected) {
        fileChooser.setMode(FileChooser.Mode.OPEN);
        fileChooser.setListener(new SingleFileChooserListener() {
            @Override
            protected void selected(FileHandle file) {
                onFileSelected.accept(file);
            }
        });
        stage.addActor(fileChooser.fadeIn());
    }

    public void showError(String message, Exception exception) {
        Dialogs.showErrorDialog(stage, message, exception);
    }
}
