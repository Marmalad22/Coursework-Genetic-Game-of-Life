package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;

public class GridModel {
    public static final int MIN_SIZE = 10;
    public static final int MAX_SIZE = 1000;

    private final SimulationConfig config = new SimulationConfig();
    private final long[] cellNeighbours = new long[8];

    private int width;
    private int height;
    private long[] currentGrid;
    private long[] nextGrid;

    private long globalRule = CellCodec.DEFAULT_GENOME;
    private long specificRule = globalRule;
    private long geneticRule = globalRule;
    private UpdateRule updateRule;

    public GridModel(int width, int height) {
        this.width = width;
        this.height = height;
        this.currentGrid = new long[width * height];
        this.nextGrid = new long[width * height];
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
        int basicFood = config.getBasicFood();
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
        int basicEnergy = config.getBasicEnergy();
        int basicFood = config.getBasicFood();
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
        int basicEnergy = config.getBasicEnergy();
        int basicFood = config.getBasicFood();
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

    public void setNextGridElementAt(long cell, int x, int y) {
        nextGrid[y * width + x] = cell;
    }

    public int countAliveNeighbours(int x, int y) {
        int count = 0;
        for (int dy = y - 1; dy <= y + 1; dy++) {
            int ny = (dy + height) % height;
            for (int dx = x - 1; dx <= x + 1; dx++) {
                if (dx == x && dy == y) {
                    continue;
                }
                int nx = (dx + width) % width;
                if (CellCodec.isAlive(getCurrentGridElementAt(nx, ny))) {
                    count++;
                }
            }
        }
        return count;
    }

    public int collectAliveNeighbours(int x, int y) {
        int count = 0;
        for (int dy = y - 1; dy <= y + 1; dy++) {
            int ny = (dy + height) % height;
            for (int dx = x - 1; dx <= x + 1; dx++) {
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

    public long getNeighbour(int index) {
        return cellNeighbours[index];
    }

    public SimulationConfig getConfig() {
        return config;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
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
