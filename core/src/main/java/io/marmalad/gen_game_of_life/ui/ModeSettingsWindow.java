package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.FocusManager;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisWindow;
import com.kotcrab.vis.ui.widget.spinner.IntSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.SimpleFloatSpinnerModel;
import com.kotcrab.vis.ui.widget.spinner.Spinner;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationConfig;
import io.marmalad.gen_game_of_life.model.SimulationMode;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ModeSettingsWindow extends VisWindow {
    private final GridModel gridModel;
    private final VisTable content = new VisTable();

    private final GenomeEditor globalEditor;
    private final GenomeEditor specificEditor;
    private final GenomeEditor geneticEditor;

    public ModeSettingsWindow(GridModel gridModel) {
        super("Настройки режима");
        this.gridModel = gridModel;

        addCloseButton();
        setMovable(true);

        globalEditor = new GenomeEditor(gridModel.getGlobalRule(), false, gridModel::setGlobalRule);
        specificEditor = new GenomeEditor(gridModel.getSpecificRule(), false, gridModel::setSpecificRule);
        geneticEditor = new GenomeEditor(gridModel.getGeneticRule(), true, gridModel::setGeneticRule);

        add(content).pad(8).grow();
        setMode(SimulationMode.GENERAL);
    }

    @Override
    protected void close() {
        setVisible(false);
    }

    @Override
    public void setVisible(boolean visible) {
        if (!visible && getStage() != null) {
            FocusManager.resetFocus(getStage());
            getStage().setKeyboardFocus(null);
            getStage().setScrollFocus(null);
        }
        super.setVisible(visible);
    }

    public void setMode(SimulationMode mode) {
        content.clearChildren();
        content.defaults().left().padBottom(6);

        switch (mode) {
            case GENERAL -> {
                getTitleLabel().setText("Настройки: Общее правило");
                globalEditor.setGenome(gridModel.getGlobalRule());
                content.add(new VisLabel("Правило для всего поля:")).row();
                content.add(globalEditor).row();
            }
            case SPECIFIC -> {
                getTitleLabel().setText("Настройки: Индивидуальные");
                specificEditor.setGenome(gridModel.getSpecificRule());
                content.add(new VisLabel("Геном кисти:")).row();
                content.add(specificEditor).row();
            }
            case GENETICS -> {
                getTitleLabel().setText("Настройки: Генетика");
                geneticEditor.setGenome(gridModel.getGeneticRule());
                content.add(new VisLabel("Стартовый геном кисти:")).row();
                content.add(geneticEditor).row();

                content.addSeparator().growX().padTop(4).padBottom(6);
                content.add(new VisLabel("Среда и энергия:")).row();
                content.add(buildEnvironmentTable()).growX().row();

                content.addSeparator().growX().padTop(4).padBottom(6);
                content.add(new VisLabel("Метаболизм:")).row();
                content.add(buildMetabolismTable()).growX().row();
            }
        }

        pack();
    }

    private VisTable buildEnvironmentTable() {
        SimulationConfig config = gridModel.getConfig();
        VisTable table = new VisTable();
        table.defaults().left().pad(2, 4, 2, 4);

        table.add(createFloatSpinner("Мутация:", config.getMutationChance(), 0f, 1f, 0.01f, 2, config::setMutationChance));
        table.add(createFloatSpinner("Реген еды:", config.getFoodRegen(), 0f, CellCodec.MAX_FOOD, 0.1f, 2, config::setFoodRegen)).row();

        table.add(createIntSpinner("Баз. еда:", config.getBasicFood(), 0, CellCodec.MAX_FOOD, config::setBasicFood));
        table.add(createIntSpinner("Макс. еда:", config.getMaxFood(), 0, CellCodec.MAX_FOOD, config::setMaxFood)).row();

        table.add(createIntSpinner("Баз. эн.:", config.getBasicEnergy(), 0, CellCodec.MAX_ENERGY, config::setBasicEnergy));
        table.add(createIntSpinner("Макс. эн.:", config.getMaxEnergy(), 1, CellCodec.MAX_ENERGY, config::setMaxEnergy)).row();

        return table;
    }

    private VisTable buildMetabolismTable() {
        SimulationConfig config = gridModel.getConfig();
        VisTable table = new VisTable();
        table.defaults().pad(2, 4, 2, 4);

        table.add();
        table.add(new VisLabel("Медл."));
        table.add(new VisLabel("Быстр.")).row();

        table.add(new VisLabel("Потребление еды:")).left();
        table.add(createIntSpinner("", config.getLowMetabolicFoodIntake(), 0, CellCodec.MAX_FOOD, config::setLowMetabolicFoodIntake));
        table.add(createIntSpinner("", config.getHighMetabolicFoodIntake(), 0, CellCodec.MAX_FOOD, config::setHighMetabolicFoodIntake)).row();

        table.add(new VisLabel("Расход энергии:")).left();
        table.add(createIntSpinner("", config.getLowMetabolicEnergyCost(), 0, CellCodec.MAX_ENERGY, config::setLowMetabolicEnergyCost));
        table.add(createIntSpinner("", config.getHighMetabolicEnergyCost(), 0, CellCodec.MAX_ENERGY, config::setHighMetabolicEnergyCost)).row();

        table.add(new VisLabel("Цена рождения:")).left();
        table.add(createIntSpinner("", config.getLowMetabolicBirthFoodCost(), 0, CellCodec.MAX_FOOD, config::setLowMetabolicBirthFoodCost));
        table.add(createIntSpinner("", config.getHighMetabolicBirthFoodCost(), 0, CellCodec.MAX_FOOD, config::setHighMetabolicBirthFoodCost)).row();

        return table;
    }

    private Spinner createIntSpinner(String label, int initial, int min, int max, IntConsumer onChange) {
        IntSpinnerModel model = new IntSpinnerModel(initial, min, max, 1);
        Spinner spinner = new Spinner(label, model);
        spinner.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onChange.accept(model.getValue());
            }
        });
        return spinner;
    }

    private Spinner createFloatSpinner(String label, float initial, float min, float max, float step, int scale, Consumer<Float> onChange) {
        SimpleFloatSpinnerModel model = new SimpleFloatSpinnerModel(initial, min, max, step, scale);
        Spinner spinner = new Spinner(label, model);
        spinner.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onChange.accept(model.getValue());
            }
        });
        return spinner;
    }
}
