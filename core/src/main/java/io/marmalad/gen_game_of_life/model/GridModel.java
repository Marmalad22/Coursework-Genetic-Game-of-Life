package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;

public class GridModel {
    public static final int MIN_SIZE = 10;
    public static final int MAX_SIZE = 1000;

    private int basicFood = 12;
    private int maxFood = 50;
    private float foodRegen = 1f;

    private int basicEnergy = 10;
    private int maxEnergy = 34;
    private float mutationChance;

    private int width;
    private int height;
    private long[] currentGrid;
    private long[] nextGrid;
    public final long[] cellNeighbours = new long[8];

    private long globalRule = CellCodec.DEFAULT_GENOME;
    private long specificRule = globalRule;
    private long geneticRule = globalRule;
    private UpdateRule updateRule;

    public GridModel(int width, int height, float mutationChance) {
        this.width = width;
        this.height = height;
        this.currentGrid = new long[width * height];
        this.nextGrid = new long[width * height];
        this.mutationChance = mutationChance;
        this.updateRule = new UpdateWithGeneralRule();
    }

    public void update() {
        updateRule.update(this);
        swapBuffers();
    }

    public void swapBuffers() {
        long[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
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
        long rule = updateRule.getRule(this);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(
                    CellCodec.createCell(
                        rule,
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
        long cell = updateRule.createCell(this, food);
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
        newWidth = MathUtils.clamp(newWidth, MIN_SIZE, MAX_SIZE);
        newHeight = MathUtils.clamp(newHeight, MIN_SIZE, MAX_SIZE);

        if (newWidth == width && newHeight == height) {
            return;
        }

        int oldWidth = this.width;
        int oldHeight = this.height;
        long[] oldGrid = this.currentGrid;

        this.width = newWidth;
        this.height = newHeight;
        this.currentGrid = new long[width * height];
        this.nextGrid = new long[width * height];
        fillWithEmptyCells();

        int copyWidth = Math.min(oldWidth, newWidth);
        int copyHeight = Math.min(oldHeight, newHeight);
        for (int y = 0; y < copyHeight; y++) {
            System.arraycopy(oldGrid, y * oldWidth, currentGrid, y * newWidth, copyWidth);
        }
    }

    public void replaceGrid(int width, int height, long[] cells) {
        this.width = width;
        this.height = height;
        this.currentGrid = cells;
        this.nextGrid = new long[width * height];
    }

    private boolean isInBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public long getCurrentGridElementAt(int x, int y) {
        return currentGrid[y * width + x];
    }

    public void setCurrentGridElementAt(long cell, int x, int y) {
        currentGrid[y * width + x] = cell;
    }

    public long getNextGridElementAt(int x, int y) {
        return nextGrid[y * width + x];
    }

    public void setNextGridElementAt(long cell, int x, int y) {
        nextGrid[y * width + x] = cell;
    }

    public void copyToNextGridElementAt(long cell, int x, int y) {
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
                long neighbour = getCurrentGridElementAt(nx, ny);

                if (CellCodec.isAlive(neighbour)) {
                    cellNeighbours[count++] = neighbour;
                }
            }
        }

        return count;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getBasicFood() {
        return basicFood;
    }

    public void setBasicFood(int basicFood) {
        this.basicFood = MathUtils.clamp(basicFood, 0, CellCodec.MAX_FOOD);
    }

    public float getFoodRegen() {
        return foodRegen;
    }

    public void setFoodRegen(float foodRegen) {
        this.foodRegen = MathUtils.clamp(foodRegen, 0f, CellCodec.MAX_FOOD);
    }

    public int getMaxFood() {
        return maxFood;
    }

    public void setMaxFood(int maxFood) {
        this.maxFood = MathUtils.clamp(maxFood, 0, CellCodec.MAX_FOOD);
    }

    public int getBasicEnergy() {
        return basicEnergy;
    }

    public void setBasicEnergy(int basicEnergy) {
        this.basicEnergy = MathUtils.clamp(basicEnergy, 0, CellCodec.MAX_ENERGY);
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = MathUtils.clamp(maxEnergy, 1, CellCodec.MAX_ENERGY);
    }

    public float getMutationChance() {
        return mutationChance;
    }

    public void setMutationChance(float mutationChance) {
        this.mutationChance = MathUtils.clamp(mutationChance, 0f, 1f);
    }

    public long getGlobalRule() {
        return globalRule;
    }

    public void setGlobalRule(long globalRule) {
        this.globalRule = globalRule;
    }

    public long getSpecificRule() {
        return specificRule;
    }

    public void setSpecificRule(long specificRule) {
        this.specificRule = specificRule;
    }

    public long getGeneticRule() {
        return geneticRule;
    }

    public void setGeneticRule(long geneticRule) {
        this.geneticRule = geneticRule;
    }

    public void setUpdateRule(UpdateRule updateRule) {
        this.updateRule = updateRule;
        this.updateRule.onActivate(this);
    }
}
