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
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                currentGrid[i * width + j] = new CellModel(MathUtils.randomBoolean(0.2F));
                nextGrid[i * width + j] = new CellModel(false);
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

    public CellModel getCurrentAt(int x, int y) {
        return currentGrid[y * width + x];
    }

    public void setCurrentAt(CellModel cellModel, int x, int y) {
        getCurrentAt(x, y).copyFrom(cellModel);
    }

    public CellModel getNextAt(int x, int y) {
        return nextGrid[y * width + x];
    }

    private void setNextAt(CellModel cellModel, int x, int y) {
        getNextAt(x, y).copyFrom(cellModel);
    }

    public boolean isCurrentAlive(int x, int y) {
        return getCurrentAt(x, y).isAlive();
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
                neighbours[i1] = getCurrentAt(nx, ny);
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
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int aliveNeighboursCount = getAliveNeighboursCountAt(j, i);
                CellModel currentCell = getCurrentAt(j, i);
                setNextAt(currentCell, j, i);
                if (!currentCell.isAlive() && currentCell.bornGenome[aliveNeighboursCount]) {
                    nextGrid[i * width + j].setAlive(true);
                }

                if (currentCell.isAlive() && !currentCell.survivalGenome[aliveNeighboursCount]) {
                    nextGrid[i * width + j].setAlive(false);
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
