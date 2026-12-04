package io.marmalad.gen_game_of_life.control;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.GridModel;

public class CameraInputController extends InputAdapter {
    private final OrthographicCamera camera;
    private final GridModel gridModel;

    private int lastX, lastY;

    public CameraInputController(OrthographicCamera camera, GridModel gridModel) {
        this.camera = camera;
        this.gridModel = gridModel;
    }

    public void update(float delta) {
        clampCamera();
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        lastX = screenX;
        lastY = screenY;

        if (button == Input.Buttons.RIGHT) {
            return true;
        }

        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (Gdx.input.isButtonPressed(Input.Buttons.RIGHT)) {
            float dx = (lastX - screenX) * camera.zoom;
            float dy = (screenY - lastY) * camera.zoom;
            camera.translate(dx, dy);
            lastX = screenX;
            lastY = screenY;
            return true;
        }

        return false;
    }

    public void clampCamera() {
        float fieldWidth = gridModel.getWidth() * gridModel.getCellSize();
        float fieldHeight = gridModel.getHeight() * gridModel.getCellSize();
        camera.position.x = MathUtils.clamp(camera.position.x, 0, fieldWidth);
        camera.position.y = MathUtils.clamp(camera.position.y, 0, fieldHeight);
    }
}
