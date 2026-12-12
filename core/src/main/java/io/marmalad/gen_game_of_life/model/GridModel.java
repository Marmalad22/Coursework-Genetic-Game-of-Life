package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;

public class GridModel {
    final int CELL_SIZE;
    final CellModel[] cellNeighbours = new CellModel[8];
    int width, height;
    CellModel[] currentGrid, nextGrid;

    public GridModel(int cellSize, int width, int height) {
        this.CELL_SIZE = cellSize;
        this.width = width;
        this.height = height;
        currentGrid = new CellModel[width * height];
        nextGrid = new CellModel[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                setCurrentGridElementAt(new CellModel(MathUtils.randomBoolean(0.1F), true, MathUtils.random(511) ^ 1, CellModel.DEFAULT_BORN_GENOME_MASK), x, y);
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


    private CellModel getNextGridElementAt(int x, int y) {
        return nextGrid[y * width + x];
    }

    private void setNextGridElementAt(CellModel cellModel, int x, int y) {
        nextGrid[y * width + x] = cellModel;
    }

    private void copyToNextGridElementAt(CellModel cellModel, int x, int y) {
        setNextGridElementAt(new CellModel(cellModel), x, y);
    }


    public boolean isCellAliveAt(int x, int y) {
        return getCurrentGridElementAt(x, y).isAlive();
    }

    private CellModel[] getNeighboursAt(int x, int y) {
        int i1 = 0;
        for (int x1 = x - 1; x1 < x + 2; x1++) {
            for (int y1 = y - 1; y1 < y + 2; y1++) {
                if (x1 == x && y1 == y) {
                    continue;
                }
                int nx = (x1 + width) % width;
                int ny = (y1 + height) % height;
                cellNeighbours[i1] = getCurrentGridElementAt(nx, ny);
                i1++;
            }
        }

        return cellNeighbours;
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
        for (int x = 0; x < height; x++) {
            for (int y = 0; y < width; y++) {
                int aliveNeighboursCount = getAliveNeighboursCountAt(x, y);
                CellModel currentCell = getCurrentGridElementAt(x, y);
                copyToNextGridElementAt(currentCell, x, y);
                if (!currentCell.isAlive() && currentCell.canBeBorn(aliveNeighboursCount)) {
                    getNextGridElementAt(x, y).setAlive(true);
                }

                if (currentCell.isAlive() && !currentCell.canSurvive(aliveNeighboursCount)) {
                    getNextGridElementAt(x, y).setAlive(false);
                }
            }
        }

        CellModel[] tmp = nextGrid;
        nextGrid = currentGrid;
        currentGrid = tmp;
    }

    public void update() {
        conwayUpdate();
    }
}
