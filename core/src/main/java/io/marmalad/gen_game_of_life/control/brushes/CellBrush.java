package io.marmalad.gen_game_of_life.control.brushes;

import com.badlogic.gdx.graphics.OrthographicCamera;
import io.marmalad.gen_game_of_life.model.GridModel;

public class CellBrush implements Brush {
    @FunctionalInterface
    public interface CellAction {
        void apply(GridModel gridModel, int x, int y);
    }

    private final CellAction action;
    private int currentGridX = -1;
    private int currentGridY = -1;

    public CellBrush(CellAction action) {
        this.action = action;
    }

    @Override
    public void onDown(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        currentGridX = gridX;
        currentGridY = gridY;
        action.apply(gridModel, currentGridX, currentGridY);
    }

    @Override
    public void onDrag(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        if (currentGridX == gridX && currentGridY == gridY) {
            return;
        }

        currentGridX = gridX;
        currentGridY = gridY;
        action.apply(gridModel, currentGridX, currentGridY);
    }

    @Override
    public void onUp(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        currentGridX = -1;
        currentGridY = -1;
    }
}
