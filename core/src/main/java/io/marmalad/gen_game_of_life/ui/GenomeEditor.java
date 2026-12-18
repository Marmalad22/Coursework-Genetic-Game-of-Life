package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisSelectBox;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GenomePreset;

import java.util.function.LongConsumer;

public class GenomeEditor extends VisTable {

    private static final int MIN_NEIGHBORS = 0;
    private static final int MAX_NEIGHBORS = 8;

    private long genome;
    private final LongConsumer onGenomeChanged;
    private boolean suppressPresetChange = false;

    private final VisSelectBox<GenomePreset> presetBox = new VisSelectBox<>();
    private final VisTextButton[] bornButtons = new VisTextButton[MAX_NEIGHBORS + 1];
    private final VisTextButton[] surviveButtons = new VisTextButton[MAX_NEIGHBORS + 1];
    private final VisLabel summaryLabel = new VisLabel();
    private VisCheckBox fastMetabolismCheck;

    public GenomeEditor(long initialGenome, boolean showMetabolism, LongConsumer onGenomeChanged) {
        this.genome = initialGenome;
        this.onGenomeChanged = onGenomeChanged;

        defaults().pad(2);

        int fullSpan = MAX_NEIGHBORS - MIN_NEIGHBORS + 2;

        presetBox.setItems(GenomePreset.values());
        presetBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (suppressPresetChange) {
                    return;
                }

                GenomePreset selected = presetBox.getSelected();
                if (selected == GenomePreset.CUSTOM) {
                    return;
                }

                boolean fastMetabolism = CellCodec.isFastMetabolism(genome);
                long updated = CellCodec.setFastMetabolism(selected.getMask(), fastMetabolism);

                setGenome(updated);
                onGenomeChanged.accept(genome);
            }
        });

        add(presetBox).colspan(fullSpan).growX().padBottom(4).row();
        add(summaryLabel).colspan(fullSpan).left().padBottom(4).row();
        buildRow("B:", bornButtons, true);
        buildRow("S:", surviveButtons, false);

        if (showMetabolism) {
            fastMetabolismCheck = new VisCheckBox("Быстрый метаболизм");
            fastMetabolismCheck.setProgrammaticChangeEvents(false);
            fastMetabolismCheck.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    genome = CellCodec.setFastMetabolism(genome, fastMetabolismCheck.isChecked());
                    onGenomeChanged.accept(genome);
                }
            });
            add(fastMetabolismCheck).colspan(fullSpan).left().padTop(4).row();
        }

        setGenome(initialGenome);
    }

    private void buildRow(String prefix, VisTextButton[] buttons, boolean isBorn) {
        add(new VisLabel(prefix)).padRight(4);

        for (int n = MIN_NEIGHBORS; n <= MAX_NEIGHBORS; n++) {
            final int neighbors = n;
            VisTextButton btn = new VisTextButton(String.valueOf(n), "toggle");
            btn.setProgrammaticChangeEvents(false);

            btn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    genome = isBorn
                        ? CellCodec.setBornRule(genome, neighbors, btn.isChecked())
                        : CellCodec.setSurvivalRule(genome, neighbors, btn.isChecked());
                    updateSummary();
                    syncPresetBox();
                    onGenomeChanged.accept(genome);
                }
            });

            buttons[n] = btn;
            add(btn).size(26, 26);
        }
        row();
    }

    public void setGenome(long genome) {
        this.genome = genome;
        for (int n = MIN_NEIGHBORS; n <= MAX_NEIGHBORS; n++) {
            bornButtons[n].setChecked(CellCodec.canBeBorn(genome, n));
            surviveButtons[n].setChecked(CellCodec.canSurvive(genome, n));
        }
        if (fastMetabolismCheck != null) {
            fastMetabolismCheck.setChecked(CellCodec.isFastMetabolism(genome));
        }
        updateSummary();
        syncPresetBox();
    }

    private void updateSummary() {
        StringBuilder sb = new StringBuilder("Правило: B");
        for (int n = MIN_NEIGHBORS; n <= MAX_NEIGHBORS; n++) {
            if (bornButtons[n].isChecked()) sb.append(n);
        }
        sb.append("/S");
        for (int n = MIN_NEIGHBORS; n <= MAX_NEIGHBORS; n++) {
            if (surviveButtons[n].isChecked()) sb.append(n);
        }
        summaryLabel.setText(sb.toString());
    }

    private void syncPresetBox() {
        suppressPresetChange = true;
        presetBox.setSelected(GenomePreset.match(genome));
        suppressPresetChange = false;
    }
}
