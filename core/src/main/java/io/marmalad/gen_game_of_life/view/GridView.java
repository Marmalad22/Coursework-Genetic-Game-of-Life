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

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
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
        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                if (gridModel.isCurrentAlive(x, y)) {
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
}
