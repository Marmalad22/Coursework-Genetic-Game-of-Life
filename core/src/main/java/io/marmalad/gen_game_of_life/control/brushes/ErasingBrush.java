package io.marmalad.gen_game_of_life.control.brushes;

import com.badlogic.gdx.graphics.OrthographicCamera;
import io.marmalad.gen_game_of_life.model.GridModel;

public class ErasingBrush implements Brush {
    private int currentGridX = -1, currentGridY = -1;

    @Override
    public void onDown(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        currentGridX = gridX;
        currentGridY = gridY;
        gridModel.eraseCell(currentGridX, currentGridY);
    }

    @Override
    public void onDrag(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        if (currentGridX == gridX && currentGridY == gridY) {
            return;
        }

        currentGridX = gridX;
        currentGridY = gridY;
        gridModel.eraseCell(currentGridX, currentGridY);
    }

    @Override
    public void onUp(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        currentGridX = -1;
        currentGridY = -1;
    }
}
