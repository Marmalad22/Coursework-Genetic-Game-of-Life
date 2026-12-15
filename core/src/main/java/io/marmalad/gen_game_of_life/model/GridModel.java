package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;

public class GridModel {
    private int basicFood = 12, foodRegen = 1, maxFood = 50;
    private int basicEnergy = 10, maxEnergy = 34;
    private float mutationChance;

    private int width, height;
    private int[] currentGrid, nextGrid;
    public final int[] cellNeighbours = new int[8];

    private int globalRule = CellCodec.DEFAULT_GENOME;
    private UpdateRule updateRule;

    public GridModel(int width, int height, float mutationChance) {
        this.width = width;
        this.height = height;
        currentGrid = new int[width * height];
        nextGrid = new int[width * height];
        this.mutationChance = mutationChance;
        updateRule = new UpdateWithGeneralRule();
    }

    public void fillWithEmptyCells() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(
                    CellCodec.createEmptyCell(0),
                    x, y);
            }
        }
    }

    public void fillWithRandomAliveness(float chance) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(
                    CellCodec.createCell(
                        CellCodec.DEFAULT_GENOME,
                        MathUtils.randomBoolean(chance),
                        basicEnergy,
                        basicFood),
                    x, y);
            }
        }
    }

    public void fillWithRandomGenome(float chance) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(
                    CellCodec.createRandomCell(
                        MathUtils.randomBoolean(chance),
                        basicEnergy,
                        basicFood),
                    x, y);
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getFoodRegen() {
        return foodRegen;
    }

    public int getMaxFood() {
        return maxFood;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public float getMutationChance() {
        return mutationChance;
    }

    public int getGlobalRule() {
        return globalRule;
    }

    public void setUpdateRule(UpdateRule updateRule) {
        this.updateRule = updateRule;
    }

    public int getCurrentGridElementAt(int x, int y) {
        return currentGrid[y * width + x];
    }

    public void setCurrentGridElementAt(int cell, int x, int y) {
        currentGrid[y * width + x] = cell;
    }


    public int getNextGridElementAt(int x, int y) {
        return nextGrid[y * width + x];
    }

    public void setNextGridElementAt(int cell, int x, int y) {
        nextGrid[y * width + x] = cell;
    }

    public void copyToNextGridElementAt(int cell, int x, int y) {
        setNextGridElementAt(cell, x, y);
    }


    public boolean isCellAliveAt(int x, int y) {
        return CellCodec.isAlive(getCurrentGridElementAt(x, y));
    }

    public int getAliveNeighboursCountAt(int x, int y) {
        int count = 0;
        for (int dy = y - 1; dy < y + 2; dy++) {
            int ny = (dy + height) % height;

            for (int dx = x - 1; dx < x + 2; dx++) {
                if (dx == x && dy == y) {
                    continue;
                }
                int nx = (dx + width) % width;
                int neighbour = getCurrentGridElementAt(nx, ny);

                if (CellCodec.isAlive(neighbour)) {
                    cellNeighbours[count++] = neighbour;
                }
            }
        }

        return count;
    }

    public void swapBuffers() {
        System.arraycopy(nextGrid, 0, currentGrid, 0, currentGrid.length);
    }

    public void update() {
        updateRule.update(this);
        swapBuffers();
    }
}
