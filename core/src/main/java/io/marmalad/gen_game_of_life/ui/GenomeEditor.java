package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.kotcrab.vis.ui.widget.VisCheckBox;
import com.kotcrab.vis.ui.widget.VisLabel;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;
import io.marmalad.gen_game_of_life.model.CellCodec;

import java.util.function.IntConsumer;

public class GenomeEditor extends VisTable {

    private static final int MIN_NEIGHBORS = 1;
    private static final int MAX_NEIGHBORS = 8;

    private int genome;
    private final IntConsumer onGenomeChanged;

    private final VisTextButton[] bornButtons = new VisTextButton[MAX_NEIGHBORS + 1];
    private final VisTextButton[] surviveButtons = new VisTextButton[MAX_NEIGHBORS + 1];
    private final VisLabel summaryLabel = new VisLabel();
    private VisCheckBox fastMetabolismCheck;

    public GenomeEditor(int initialGenome, boolean showMetabolism, IntConsumer onGenomeChanged) {
        this.genome = initialGenome;
        this.onGenomeChanged = onGenomeChanged;

        defaults().pad(2);

        add(summaryLabel).colspan(MAX_NEIGHBORS - MIN_NEIGHBORS + 2).left().padBottom(4).row();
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
            add(fastMetabolismCheck).colspan(MAX_NEIGHBORS - MIN_NEIGHBORS + 2).left().padTop(4).row();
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
                    onGenomeChanged.accept(genome);
                }
            });

            buttons[n] = btn;
            add(btn).size(26, 26);
        }
        row();
    }

    public void setGenome(int genome) {
        this.genome = genome;
        for (int n = MIN_NEIGHBORS; n <= MAX_NEIGHBORS; n++) {
            bornButtons[n].setChecked(CellCodec.canBeBorn(genome, n));
            surviveButtons[n].setChecked(CellCodec.canSurvive(genome, n));
        }
        if (fastMetabolismCheck != null) {
            fastMetabolismCheck.setChecked(CellCodec.isFastMetabolism(genome));
        }
        updateSummary();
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
}
