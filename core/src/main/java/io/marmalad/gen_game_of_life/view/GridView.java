package io.marmalad.gen_game_of_life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class GridView {
    private static final float GRID_HIDE_SCALE = 0.35f;
    private static final Color tempColor = new Color();
    private final ShapeRenderer shapeRenderer;
    private final int CELL_SIZE;

    public GridView(ShapeRenderer shapeRenderer, int cellSize) {
        this.shapeRenderer = shapeRenderer;
        this.CELL_SIZE = cellSize;
    }

    public int getCellSize() {
        return CELL_SIZE;
    }

    public void render(GridModel gridModel, OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        VisibleBounds bounds = calculateVisibleBounds(gridModel, camera, CELL_SIZE);
        renderCells(gridModel, bounds);
        if (1f / camera.zoom >= GRID_HIDE_SCALE) {
            renderGrid(gridModel, bounds);
        }
    }

    private void renderGrid(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        for (int y = bounds.startY(); y < bounds.endY() + 1; y++) {
            shapeRenderer.line(
                bounds.startX() * CELL_SIZE,
                y * CELL_SIZE,
                bounds.endX() * CELL_SIZE,
                y * CELL_SIZE
            );
        }

        for (int x = bounds.startX(); x < bounds.endX() + 1; x++) {
            shapeRenderer.line(
                x * CELL_SIZE,
                bounds.startY * CELL_SIZE,
                x * CELL_SIZE,
                bounds.endY * CELL_SIZE
            );
        }

        shapeRenderer.end();
    }

    private void renderCells(GridModel gridModel, VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BLUE);
        for (int y = bounds.startY(); y < bounds.endY(); y++) {
            for (int x = bounds.startX(); x < bounds.endX(); x++) {
                long cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell)) {
                    setAliveCellColor(cell, gridModel.getMaxEnergy());
                    shapeRenderer.rect(
                        x * CELL_SIZE,
                        y * CELL_SIZE,
                        CELL_SIZE,
                        CELL_SIZE
                    );
                } else {
                    int food = CellCodec.getFood(cell);
                    if (food > 0) {
                        setFoodColor(food, gridModel.getMaxFood());
                        shapeRenderer.rect(
                            x * CELL_SIZE,
                            y * CELL_SIZE,
                            CELL_SIZE,
                            CELL_SIZE
                        );
                    }
                }
            }
        }
        shapeRenderer.end();
    }

    private void setAliveCellColor(long cell, int maxEnergy) {
        long genome = CellCodec.getGenome(cell);
        float hue = (float) ((genome * 137.508) % 360.0);

        int energy = CellCodec.getEnergy(cell);
        float saturation, value;

        if (energy == 0) {
            saturation = 0.85f;
            value = 0.9f;
        } else {
            float energyRatio = MathUtils.clamp((float) energy / maxEnergy, 0f, 1f);
            saturation = energyRatio;
            value = 0.45f + 0.55f * energyRatio;
        }

        tempColor.fromHsv(hue, saturation, value);
        tempColor.a = 1;
        shapeRenderer.setColor(tempColor);
    }

    private void setFoodColor(int food, int maxFood) {
        float clamped = MathUtils.clamp((float) food / maxFood, 0f, 1f);
        tempColor.set(0.12f, 0.16f + 0.22f * clamped, 0.12f, 1f);
        shapeRenderer.setColor(tempColor);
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
