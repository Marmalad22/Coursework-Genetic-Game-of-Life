package io.marmalad.gen_game_of_life.control.brushes;

import com.badlogic.gdx.graphics.OrthographicCamera;
import io.marmalad.gen_game_of_life.model.GridModel;

public class MovingBrush implements Brush {
    private int lastX, lastY;

    @Override
    public void onDown(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        this.lastX = screenX;
        this.lastY = screenY;
    }

    @Override
    public void onDrag(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {
        float dx = (lastX - screenX) * camera.zoom;
        float dy = (screenY - lastY) * camera.zoom;
        camera.translate(dx, dy);
        lastX = screenX;
        lastY = screenY;
    }
}
