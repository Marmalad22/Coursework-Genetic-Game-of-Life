package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;

public class GridModel {
    private int basicFood = 12, maxFood = 50;
    private float foodRegen = 1f;
    private int basicEnergy = 10, maxEnergy = 34;
    private float mutationChance;

    private int width, height;
    private int[] currentGrid, nextGrid;
    public final int[] cellNeighbours = new int[8];

    private int globalRule = CellCodec.DEFAULT_GENOME;
    private int specificRule = globalRule;
    private int geneticRule = globalRule;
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
                    CellCodec.createEmptyCell(basicFood),
                    x, y);
            }
        }
    }

    public void fillWithRandomAliveness(float chance) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(
                    CellCodec.createCell(
                        globalRule,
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

    public void spawnCell(int x, int y) {
        if (!isInBounds(x, y)) {
            return;
        }

        int food = CellCodec.getFood(getCurrentGridElementAt(x, y));
        int cell = updateRule.createCell(this, food);
        setCurrentGridElementAt(cell, x, y);
    }

    public void eraseCell(int x, int y) {
        if (!isInBounds(x, y)) {
            return;
        }

        int food = CellCodec.getFood(getCurrentGridElementAt(x, y));
        setCurrentGridElementAt(
            CellCodec.createEmptyCell(food),
            x, y);
    }

    public void resize(int newWidth, int newHeight) {
        newWidth = MathUtils.clamp(newWidth, 10, 1000);
        newHeight = MathUtils.clamp(newHeight, 10, 1000);

        if (newWidth == width && newHeight == height) {
            return;
        }

        int oldWidth = this.width;
        int oldHeight = this.height;
        int[] oldGrid = this.currentGrid;

        this.width = newWidth;
        this.height = newHeight;
        this.currentGrid = new int[width * height];
        this.nextGrid = new int[width * height];
        fillWithEmptyCells();

        int copyWidth = Math.min(oldWidth, newWidth);
        int copyHeight = Math.min(oldHeight, newHeight);
        for (int y = 0; y < copyHeight; y++) {
            System.arraycopy(oldGrid, y * oldWidth, currentGrid, y * newWidth, copyWidth);
        }
    }

    private boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public float getFoodRegen() {
        return foodRegen;
    }

    public int getMaxFood() {
        return maxFood;
    }

    public int getBasicFood() {
        return basicFood;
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

    public int getSpecificRule() {
        return specificRule;
    }

    public int getGeneticRule() {
        return geneticRule;
    }

    public int getBasicEnergy() { return basicEnergy; }

    public void setBasicFood(int basicFood) {
        this.basicFood = MathUtils.clamp(basicFood, 0, CellCodec.MAX_FOOD);
    }

    public void setFoodRegen(float foodRegen) {
        this.foodRegen = MathUtils.clamp(foodRegen, 0, CellCodec.MAX_FOOD);
    }

    public void setMaxFood(int maxFood) {
        this.maxFood = MathUtils.clamp(maxFood, 0, CellCodec.MAX_FOOD);
    }

    public void setBasicEnergy(int basicEnergy) {
        this.basicEnergy = MathUtils.clamp(basicEnergy, 0, CellCodec.MAX_ENERGY);
    }

    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = MathUtils.clamp(maxEnergy, 1, CellCodec.MAX_ENERGY);
    }

    public void setMutationChance(float mutationChance) {
        this.mutationChance = MathUtils.clamp(mutationChance, 0f, 1f);
    }

    public void setGlobalRule(int globalRule) {
        this.globalRule = globalRule;
    }

    public void setSpecificRule(int specificRule) {
        this.specificRule = specificRule;
    }

    public void setGeneticRule(int geneticRule) {
        this.geneticRule = geneticRule;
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
