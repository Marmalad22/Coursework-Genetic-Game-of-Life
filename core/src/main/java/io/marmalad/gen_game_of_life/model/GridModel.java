package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;

public class GridModel {
    final int CELL_SIZE;
    int width, height;
    float step;
    CellModel[] currentGrid, nextGrid;

    public GridModel(int cellSize, int width, int height) {
        this.CELL_SIZE = cellSize;
        this.width = width;
        this.height = height;
        this.step = 0;
        currentGrid = new CellModel[width * height];
        nextGrid = new CellModel[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(new CellModel(MathUtils.randomBoolean(0.2F)), x, y);
                setNextGridElementAt(new CellModel(false), x, y);
            }
        }
    }

    public int getCellSize() {
        return CELL_SIZE;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }


    private CellModel getCurrentGridElementAt(int x, int y) {
        return currentGrid[y * width + x];
    }

    private void setCurrentGridElementAt(CellModel cellModel, int x, int y) {
        currentGrid[y * width + x] = cellModel;
    }

    private void copyToCurrentGridElementAt(CellModel cellModel, int x, int y) {
        getCurrentGridElementAt(x, y).copyFrom(cellModel);
    }


    private CellModel getNextGridElementAt(int x, int y) {
        return nextGrid[y * width + x];
    }

    private void setNextGridElementAt(CellModel cellModel, int x, int y) {
        nextGrid[y * width + x] = cellModel;
    }

    private void copyToNextGridElementAt(CellModel cellModel, int x, int y) {
        getNextGridElementAt(x, y).copyFrom(cellModel);
    }


    public boolean isCellAliveAt(int x, int y) {
        return getCurrentGridElementAt(x, y).isAlive();
    }

    private CellModel[] getNeighboursAt(int x, int y) {
        CellModel[] neighbours = new CellModel[8];
        int i1 = 0;
        for (int i = y - 1; i < y + 2; i++) {
            for (int j = x - 1; j < x + 2; j++) {
                if (j == x && i == y) {
                    continue;
                }
                int nx = (j + width) % width;
                int ny = (i + height) % height;
                neighbours[i1] = getCurrentGridElementAt(nx, ny);
                i1++;
            }
        }
        return neighbours;
    }

    public int getAliveNeighboursCountAt(int x, int y) {
         CellModel[] neighbours = getNeighboursAt(x, y);
         int count = 0;
         for (int i = 0; i < 8; i++) {
             if (neighbours[i].isAlive()) {
                 count++;
             }
         }

         return count;
    }

    public void conwayUpdate() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int aliveNeighboursCount = getAliveNeighboursCountAt(x, y);
                CellModel currentCell = getCurrentGridElementAt(x, y);
                copyToNextGridElementAt(currentCell, x, y);
                if (!currentCell.isAlive() && currentCell.bornGenome[aliveNeighboursCount]) {
                    getNextGridElementAt(x, y).setAlive(true);
                }

                if (currentCell.isAlive() && !currentCell.survivalGenome[aliveNeighboursCount]) {
                    getNextGridElementAt(x, y).setAlive(false);
                }
            }
        }

        CellModel[] temp = currentGrid;
        currentGrid = nextGrid;
        nextGrid = temp;
    }

    public void update() {
        conwayUpdate();
    }
}
