package io.marmalad.gen_game_of_life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.marmalad.gen_game_of_life.model.GridModel;

public class GridView {
    private final ShapeRenderer shapeRenderer;

    public GridView(ShapeRenderer shapeRenderer) {
        this.shapeRenderer = shapeRenderer;
    }

    public void render(GridModel gridModel, OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        VisibleBounds bounds = calculateVisibleBounds(gridModel, camera);
        renderGrid(gridModel, bounds);
        renderAliveCell(gridModel, bounds);
    }

    private void renderGrid(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        for (int y = bounds.startY(); y < bounds.endY() + 1; y++) {
                shapeRenderer.line(
                    bounds.startX() * gridModel.getCellSize(),
                    y * gridModel.getCellSize(),
                    bounds.endX() * gridModel.getCellSize(),
                    y * gridModel.getCellSize()
                );
        }

        for (int x = bounds.startX(); x < bounds.endX() + 1; x++) {
            shapeRenderer.line(
                x * gridModel.getCellSize(),
                bounds.startY * gridModel.getCellSize(),
                x * gridModel.getCellSize(),
                bounds.endY * gridModel.getCellSize()
            );
        }

        shapeRenderer.end();
    }

    private void renderAliveCell(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLUE);
        for (int x = bounds.startX(); x < bounds.endX(); x++) {
            for (int y = bounds.startY(); y < bounds.endY(); y++) {
                if (gridModel.isCellAliveAt(x, y)) {
                    shapeRenderer.rect(
                        x * gridModel.getCellSize(),
                        y * gridModel.getCellSize() + 1,
                        gridModel.getCellSize() - 1,
                        gridModel.getCellSize() - 1
                    );
                }
            }
        }
        shapeRenderer.end();
    }

    private record VisibleBounds(int startX, int startY, int endX, int endY) {}
    private VisibleBounds calculateVisibleBounds(GridModel gridModel, OrthographicCamera camera) {
        float halfWidth = (camera.viewportWidth * camera.zoom) / 2;
        float halfHeight = (camera.viewportHeight * camera.zoom) / 2;

        int startX = Math.clamp((int) Math.floor((camera.position.x - halfWidth) / gridModel.getCellSize()), 0, gridModel.getWidth());
        int startY = Math.clamp((int) Math.floor((camera.position.y - halfHeight) / gridModel.getCellSize()), 0, gridModel.getHeight());
        int endX = Math.clamp((int) Math.ceil((camera.position.x + halfWidth) / gridModel.getCellSize()), 0, gridModel.getWidth());
        int endY = Math.clamp((int) Math.ceil((camera.position.y + halfHeight) / gridModel.getCellSize()), 0, gridModel.getHeight());

        return new VisibleBounds(startX, startY, endX, endY);
    }


}
