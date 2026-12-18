package io.marmalad.gen_game_of_life.control;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import io.marmalad.gen_game_of_life.control.brushes.Brush;
import io.marmalad.gen_game_of_life.control.brushes.MovingBrush;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.view.GridView;

public class BrushController extends InputAdapter {
    private static final float MIN_ZOOM = 0.2f;
    private static final float MAX_ZOOM = 8f;
    private static final float ZOOM_STEP = 1.12f;

    private final OrthographicCamera camera;
    private final GridModel gridModel;
    private final GridView gridView;

    private final Brush defaultBrush = new MovingBrush();
    private final Vector3 tempCoordinates = new Vector3();
    private final Vector3 worldBefore = new Vector3();
    private final Vector3 worldAfter = new Vector3();

    private Brush activeBrush = defaultBrush;
    private Brush draggingBrush = null;
    private int activeButton = -1;

    public BrushController(OrthographicCamera camera, GridModel gridModel, GridView gridView) {
        this.camera = camera;
        this.gridModel = gridModel;
        this.gridView = gridView;
    }

    public void setBrush(Brush brush) {
        activeBrush = brush;
    }

    public void update(float delta) {
        clampCamera();
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        float oldZoom = camera.zoom;
        float factor = amountY > 0 ? ZOOM_STEP : 1f / ZOOM_STEP;
        float newZoom = MathUtils.clamp(oldZoom * factor, MIN_ZOOM, MAX_ZOOM);

        if (newZoom == oldZoom) {
            return true;
        }

        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.input.getY();

        worldBefore.set(mouseX, mouseY, 0);
        camera.unproject(worldBefore);

        camera.zoom = newZoom;
        camera.update();

        worldAfter.set(mouseX, mouseY, 0);
        camera.unproject(worldAfter);

        camera.position.add(worldBefore.x - worldAfter.x, worldBefore.y - worldAfter.y, 0);
        camera.update();
        return true;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (draggingBrush != null) {
            return false;
        }

        switch (button) {
            case Input.Buttons.LEFT -> draggingBrush = activeBrush;
            case Input.Buttons.RIGHT -> draggingBrush = defaultBrush;
            default -> {
                return false;
            }
        }

        activeButton = button;
        GridCoordinates gridCoordinates = translateToGridCoordinates(screenX, screenY);
        draggingBrush.onDown(
            gridModel, camera,
            screenX, screenY,
            gridCoordinates.gridX(), gridCoordinates.gridY()
        );
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (draggingBrush == null) {
            return false;
        }

        GridCoordinates gridCoordinates = translateToGridCoordinates(screenX, screenY);
        draggingBrush.onDrag(
            gridModel, camera,
            screenX, screenY,
            gridCoordinates.gridX(), gridCoordinates.gridY()
        );
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (draggingBrush == null || activeButton != button) {
            return false;
        }

        GridCoordinates gridCoordinates = translateToGridCoordinates(screenX, screenY);
        draggingBrush.onUp(
            gridModel, camera,
            screenX, screenY,
            gridCoordinates.gridX(), gridCoordinates.gridY()
        );
        draggingBrush = null;
        activeButton = -1;
        return true;
    }

    private void clampCamera() {
        float fieldWidth = gridModel.getWidth() * gridView.getCellSize();
        float fieldHeight = gridModel.getHeight() * gridView.getCellSize();
        camera.position.x = MathUtils.clamp(camera.position.x, 0, fieldWidth);
        camera.position.y = MathUtils.clamp(camera.position.y, 0, fieldHeight);
    }

    private GridCoordinates translateToGridCoordinates(int screenX, int screenY) {
        tempCoordinates.set(screenX, screenY, 0);
        camera.unproject(tempCoordinates);
        return new GridCoordinates(
            MathUtils.floor(tempCoordinates.x / gridView.getCellSize()),
            MathUtils.floor(tempCoordinates.y / gridView.getCellSize())
        );
    }

    private record GridCoordinates(int gridX, int gridY) {}
}
