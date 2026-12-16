package io.marmalad.gen_game_of_life.control.brushes;

import com.badlogic.gdx.graphics.OrthographicCamera;
import io.marmalad.gen_game_of_life.model.GridModel;

public interface Brush {
    default void onDown(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {}
    default void onDrag(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {}
    default void onUp(GridModel gridModel, OrthographicCamera camera, int screenX, int screenY, int gridX, int gridY) {}
}
