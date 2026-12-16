package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import com.kotcrab.vis.ui.widget.spinner.IntSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.SimpleFloatSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.Spinner;

public class ControlPanel extends VisTable {
    public interface Listener {
        void onTogglePause(boolean paused);
        void onStep();
        void onSpeedChanged(int tickPerSecond);
        void onModeChanged(SimulationMode selected);
        void onToggleModeSettings();
        void onFill(FillingMode fillingMode, float chance);
        void onClear();
        void onResize(int width, int height);
    }

    private static final float PANEL_WIDTH = 210f;
    private final int initialWidth, initialHeight;

    private final Listener listener;
    private boolean paused = true;

    private VisTextButton playPauseButton;
    private VisTextButton stepButton;
    private IntSpinnerModel speedModel;
    private Spinner speedSpinner;

    public ControlPanel(Listener listener, int initialTps, int initialWidth, int initialHeight) {
        this.listener = listener;

        this.initialWidth = initialWidth;
        this.initialHeight = initialHeight;

        setBackground("window-bg");
        setTouchable(Touchable.enabled);
        defaults().width(PANEL_WIDTH).padBottom(6).left();

        buildTimeSection(initialTps);
        addSeparator().pad(4, 0, 8, 0);

        buildModeSection();
        addSeparator().pad(4, 0, 8, 0);

        buildFieldSection();
    }

    private void buildTimeSection(int initialTps) {
        add(new VisLabel("Время")).pad(4).row();
        VisTable buttonsRow = new VisTable();
        playPauseButton = new VisTextButton("Старт");
        stepButton = new VisTextButton("+1 шаг");
        buttonsRow.add(playPauseButton).growX().pad(4);
        buttonsRow.add(stepButton).growX().pad(4);
        add(buttonsRow).row();

        playPauseButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setPaused(!paused);
                listener.onTogglePause(paused);
            }
        });

        stepButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onStep();
            }
        });

        speedModel = new IntSpinnerModel(initialTps, 1, 1000, 2);
        speedSpinner = new Spinner("Шагов/с:", speedModel);
        add(speedSpinner).pad(4).row();

        speedSpinner.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onSpeedChanged(speedModel.getValue());
            }
        });
    }

    private void buildModeSection() {
        add(new VisLabel("Режим симуляции")).pad(4).row();

        VisSelectBox<SimulationMode> modeSelectBox = new VisSelectBox<>();
        modeSelectBox.setItems(SimulationMode.values());
        add(modeSelectBox).pad(4).row();

        VisTextButton settingsButton = new VisTextButton("Настройка режима");
        add(settingsButton).pad(4).row();

        modeSelectBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onModeChanged(modeSelectBox.getSelected());
            }
        });

        settingsButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onToggleModeSettings();
            }
        });
    }

    private void buildFieldSection() {
        add(new VisLabel("Поле")).pad(4).row();

        VisSelectBox<FillingMode> fillingModeBox = new VisSelectBox<>();
        fillingModeBox.setItems(FillingMode.values());
        add(fillingModeBox).pad(4).row();

        SimpleFloatSpinnerModel chanceModel = new SimpleFloatSpinnerModel(0.1f, 0f, 1f, 0.05f, 2);
        Spinner chanceSpinner = new Spinner("Шанс:", chanceModel);
        add(chanceSpinner).pad(4).row();

        VisTable buttonsRow = new VisTable();
        VisTextButton fillButton = new VisTextButton("Заполнить");
        VisTextButton clearButton = new VisTextButton("Очистить");

        buttonsRow.add(fillButton).growX().pad(4);
        buttonsRow.add(clearButton).growX().pad(4);
        add(buttonsRow).pad(4).row();

        fillButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onFill(fillingModeBox.getSelected(), chanceModel.getValue());
            }
        });

        clearButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onClear();
            }
        });

        IntSpinnerModel widthModel = new IntSpinnerModel(initialWidth, 10, 400, 10);
        IntSpinnerModel heightModel = new IntSpinnerModel(initialHeight, 10, 400, 10);

        Spinner widthSpinner = new Spinner("W:", widthModel);
        Spinner heightSpinner = new Spinner("H:", heightModel);

        VisTable sizeRow = new VisTable();
        sizeRow.add(widthSpinner).growX().padRight(4);
        sizeRow.add(heightSpinner).growX();
        add(sizeRow).growX().row();

        VisTextButton applySizeButton = new VisTextButton("Изменить размер");
        applySizeButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                listener.onResize(widthModel.getValue(), heightModel.getValue());
            }
        });
        add(applySizeButton).growX().row();
    }

    private void setPaused(boolean paused) {
        this.paused = paused;
        playPauseButton.setText(paused ? "Старт" : "Пауза");
        stepButton.setDisabled(!paused);
    }
}
