package io.marmalad.gen_game_of_life.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationConfig;

public class GridView {
    private static final float GRID_HIDE_SCALE = 0.35f;
    private static final Color tempColor = new Color();

    private final ShapeRenderer shapeRenderer;
    private final int cellSize;

    public GridView(ShapeRenderer shapeRenderer, int cellSize) {
        this.shapeRenderer = shapeRenderer;
        this.cellSize = cellSize;
    }

    public int getCellSize() {
        return cellSize;
    }

    public void render(GridModel gridModel, OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        VisibleBounds bounds = calculateVisibleBounds(gridModel, camera);
        renderCells(gridModel, bounds);

        if (1f / camera.zoom >= GRID_HIDE_SCALE) {
            renderGrid(bounds);
        } else {
            renderBorder(gridModel);
        }
    }

    private void renderCells(GridModel gridModel, VisibleBounds bounds) {
        SimulationConfig config = gridModel.getConfig();
        int maxEnergy = config.getMaxEnergy();
        int maxFood = config.getMaxFood();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int y = bounds.startY(); y < bounds.endY(); y++) {
            for (int x = bounds.startX(); x < bounds.endX(); x++) {
                long cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell)) {
                    setAliveCellColor(cell, maxEnergy);
                    shapeRenderer.rect(x * cellSize, y * cellSize, cellSize, cellSize);
                } else {
                    int food = CellCodec.getFood(cell);
                    if (food > 0) {
                        setFoodColor(food, maxFood);
                        shapeRenderer.rect(x * cellSize, y * cellSize, cellSize, cellSize);
                    }
                }
            }
        }
        shapeRenderer.end();
    }

    private void renderGrid(VisibleBounds bounds) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);

        for (int y = bounds.startY(); y <= bounds.endY(); y++) {
            shapeRenderer.line(
                bounds.startX() * cellSize,
                y * cellSize,
                bounds.endX() * cellSize,
                y * cellSize
            );
        }

        for (int x = bounds.startX(); x <= bounds.endX(); x++) {
            shapeRenderer.line(
                x * cellSize,
                bounds.startY() * cellSize,
                x * cellSize,
                bounds.endY() * cellSize
            );
        }

        shapeRenderer.end();
    }

    private void renderBorder(GridModel gridModel) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.FOREST);
        shapeRenderer.rect(0, 0, gridModel.getWidth() * cellSize, gridModel.getHeight() * cellSize);
        shapeRenderer.end();
    }

    private void setAliveCellColor(long cell, int maxEnergy) {
        long genome = CellCodec.getGenome(cell);
        float hue = (float) ((genome * 137.508) % 360.0);

        int energy = CellCodec.getEnergy(cell);
        float saturation;
        float value;

        if (energy == 0) {
            saturation = 0.85f;
            value = 0.9f;
        } else {
            float energyRatio = MathUtils.clamp((float) energy / maxEnergy, 0f, 1f);
            saturation = energyRatio;
            value = 0.45f + 0.55f * energyRatio;
        }

        tempColor.fromHsv(hue, saturation, value);
        tempColor.a = 1f;
        shapeRenderer.setColor(tempColor);
    }

    private void setFoodColor(int food, int maxFood) {
        float clamped = MathUtils.clamp((float) food / maxFood, 0f, 1f);
        tempColor.set(0.12f, 0.16f + 0.22f * clamped, 0.12f, 1f);
        shapeRenderer.setColor(tempColor);
    }

    private VisibleBounds calculateVisibleBounds(GridModel gridModel, OrthographicCamera camera) {
        float halfWidth = (camera.viewportWidth * camera.zoom) / 2f;
        float halfHeight = (camera.viewportHeight * camera.zoom) / 2f;

        int startX = MathUtils.clamp((int) Math.floor((camera.position.x - halfWidth) / cellSize), 0, gridModel.getWidth());
        int startY = MathUtils.clamp((int) Math.floor((camera.position.y - halfHeight) / cellSize), 0, gridModel.getHeight());
        int endX = MathUtils.clamp((int) Math.ceil((camera.position.x + halfWidth) / cellSize), 0, gridModel.getWidth());
        int endY = MathUtils.clamp((int) Math.ceil((camera.position.y + halfHeight) / cellSize), 0, gridModel.getHeight());

        return new VisibleBounds(startX, startY, endX, endY);
    }

    private record VisibleBounds(int startX, int startY, int endX, int endY) {}
}
