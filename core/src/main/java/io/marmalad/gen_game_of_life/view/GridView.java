package io.marmalad.gen_game_of_life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.marmalad.gen_game_of_life.model.GridModel;

public class GridView {
    private final ShapeRenderer shapeRenderer;
    private int cellSize;

    public GridView(ShapeRenderer shapeRenderer, int cellSize) {
        this.shapeRenderer = shapeRenderer;
        this.cellSize = cellSize;
    }

    public int getCellSize() {
        return cellSize;
    }

    public void render(GridModel gridModel, OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        VisibleBounds bounds = calculateVisibleBounds(gridModel, camera, cellSize);
        renderGrid(gridModel, bounds);
        renderAliveCells(gridModel, bounds);
    }

    private void renderGrid(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        for (int y = bounds.startY(); y < bounds.endY() + 1; y++) {
                shapeRenderer.line(
                    bounds.startX() * cellSize,
                    y * cellSize,
                    bounds.endX() * cellSize,
                    y * cellSize
                );
        }

        for (int x = bounds.startX(); x < bounds.endX() + 1; x++) {
            shapeRenderer.line(
                x * cellSize,
                bounds.startY * cellSize,
                x * cellSize,
                bounds.endY * cellSize
            );
        }

        shapeRenderer.end();
    }

    private void renderAliveCells(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLUE);
        for (int y = bounds.startY(); y < bounds.endY(); y++) {
            for (int x = bounds.startX(); x < bounds.endX(); x++) {
                if (gridModel.isCellAliveAt(x, y)) {
                    shapeRenderer.rect(
                        x * cellSize,
                        y * cellSize + 1,
                        cellSize - 1,
                        cellSize - 1
                    );
                }
            }
        }
        shapeRenderer.end();
    }

    private record VisibleBounds(int startX, int startY, int endX, int endY) {}
    private VisibleBounds calculateVisibleBounds(GridModel gridModel, OrthographicCamera camera, int cellSize) {
        float halfWidth = (camera.viewportWidth * camera.zoom) / 2;
        float halfHeight = (camera.viewportHeight * camera.zoom) / 2;

        int startX = Math.clamp((int) Math.floor((camera.position.x - halfWidth) / cellSize), 0, gridModel.getWidth());
        int startY = Math.clamp((int) Math.floor((camera.position.y - halfHeight) / cellSize), 0, gridModel.getHeight());
        int endX = Math.clamp((int) Math.ceil((camera.position.x + halfWidth) / cellSize), 0, gridModel.getWidth());
        int endY = Math.clamp((int) Math.ceil((camera.position.y + halfHeight) / cellSize), 0, gridModel.getHeight());

        return new VisibleBounds(startX, startY, endX, endY);
    }


}
