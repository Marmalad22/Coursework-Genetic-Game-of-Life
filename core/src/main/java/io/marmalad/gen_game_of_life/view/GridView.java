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

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        for (int y = bounds.startY(); y < bounds.endY(); y++) {
            for (int x = bounds.startX(); x < bounds.endX(); x++) {
                shapeRenderer.rect(
                    x * gridModel.getCellSize(),
                    y * gridModel.getCellSize(),
                    gridModel.getCellSize(),
                    gridModel.getCellSize()
                );
            }
        }

        shapeRenderer.setColor(Color.GREEN);
        shapeRenderer.rect(
            0,
            0,
            gridModel.getCellSize() * gridModel.getWidth(),
            gridModel.getCellSize() * gridModel.getHeight()
        );
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLUE);
        for (int y = bounds.startY(); y < bounds.endY(); y++) {
            for (int x = bounds.startX(); x < bounds.endX(); x++) {
                if (gridModel.isCellAliveAt(x, y)) {
                    shapeRenderer.rect(
                        x * gridModel.getCellSize() + 1,
                        y * gridModel.getCellSize() + 1,
                        gridModel.getCellSize() - 2,
                        gridModel.getCellSize() - 2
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
