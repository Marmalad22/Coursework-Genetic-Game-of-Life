package io.marmalad.gen_game_of_life.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.kotcrab.vis.ui.widget.VisTable;
import com.kotcrab.vis.ui.widget.VisTextButton;

public class ToolbarPanel extends VisTable {
    private final ButtonGroup<VisTextButton> group = new ButtonGroup<VisTextButton>();

    public ToolbarPanel() {
        setBackground("window-bg");
        setTouchable(Touchable.enabled);
        pad(4);
        defaults().pad(2).minWidth(70);

        group.setMinCheckCount(1);
        group.setMaxCheckCount(1);
    }

    public void addTool(String title, Runnable onSelect) {
        VisTextButton button = new VisTextButton(title, "toggle");

        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (button.isChecked()) {
                    onSelect.run();
                }
            }
        });

        group.add(button);
        add(button);
    }

    public void selectTool(int index) {
        Array<VisTextButton> buttons = group.getButtons();
        if (index >= 0 && index < buttons.size) {
            buttons.get(index).setChecked(true);
        }
    }
}
