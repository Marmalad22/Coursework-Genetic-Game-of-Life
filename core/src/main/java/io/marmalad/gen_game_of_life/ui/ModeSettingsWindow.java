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
        VisTable table = new VisTable();
        table.defaults().left().pad(2, 4, 2, 4);

        table.add(createFloatSpinner("Мутация:", gridModel.getMutationChance(), 0f, 1f, 0.01f, 2, gridModel::setMutationChance));
        table.add(createFloatSpinner("Реген еды:", gridModel.getFoodRegen(), 0f, CellCodec.MAX_FOOD, 0.1f, 2, gridModel::setFoodRegen)).row();

        table.add(createIntSpinner("Баз. еда:", gridModel.getBasicFood(), 0, CellCodec.MAX_FOOD, gridModel::setBasicFood));
        table.add(createIntSpinner("Макс. еда:", gridModel.getMaxFood(), 0, CellCodec.MAX_FOOD, gridModel::setMaxFood)).row();

        table.add(createIntSpinner("Баз. эн.:", gridModel.getBasicEnergy(), 0, CellCodec.MAX_ENERGY, gridModel::setBasicEnergy));
        table.add(createIntSpinner("Макс. эн.:", gridModel.getMaxEnergy(), 1, CellCodec.MAX_ENERGY, gridModel::setMaxEnergy)).row();

        return table;
    }

    private VisTable buildMetabolismTable() {
        VisTable table = new VisTable();
        table.defaults().pad(2, 4, 2, 4);

        table.add();
        table.add(new VisLabel("Медл."));
        table.add(new VisLabel("Быстр.")).row();

        table.add(new VisLabel("Потребление еды:")).left();
        table.add(createIntSpinner("", CellCodec.getLowMetabolicFoodIntake(), 0, CellCodec.MAX_FOOD, CellCodec::setLowMetabolicFoodIntake));
        table.add(createIntSpinner("", CellCodec.getHighMetabolicFoodIntake(), 0, CellCodec.MAX_FOOD, CellCodec::setHighMetabolicFoodIntake)).row();

        table.add(new VisLabel("Расход энергии:")).left();
        table.add(createIntSpinner("", CellCodec.getLowMetabolicEnergyCost(), 0, CellCodec.MAX_ENERGY, CellCodec::setLowMetabolicEnergyCost));
        table.add(createIntSpinner("", CellCodec.getHighMetabolicEnergyCost(), 0, CellCodec.MAX_ENERGY, CellCodec::setHighMetabolicEnergyCost)).row();

        table.add(new VisLabel("Цена рождения:")).left();
        table.add(createIntSpinner("", CellCodec.getLowMetabolicBirthFoodCost(), 0, CellCodec.MAX_FOOD, CellCodec::setLowMetabolicBirthFoodCost));
        table.add(createIntSpinner("", CellCodec.getHighMetabolicBirthFoodCost(), 0, CellCodec.MAX_FOOD, CellCodec::setHighMetabolicBirthFoodCost)).row();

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
