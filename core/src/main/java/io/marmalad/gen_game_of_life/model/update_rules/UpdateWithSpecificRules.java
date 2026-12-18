package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithSpecificRules implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                int aliveCount = gridModel.getAliveNeighboursCountAt(x, y);
                long cell = gridModel.getCurrentGridElementAt(x, y);
                long updatedCell = CellCodec.setFood(
                    CellCodec.isAlive(cell)
                        ? updateAliveCell(cell, aliveCount)
                        : updateDeadCell(gridModel, aliveCount),
                    gridModel.getBasicFood());
                gridModel.setNextGridElementAt(updatedCell, x, y);
            }
        }
    }

    private static long updateAliveCell(long cell, int aliveCount) {
        return CellCodec.canSurvive(cell, aliveCount)
            ? CellCodec.setAlive(CellCodec.getGenome(cell), true)
            : 0L;
    }

    private static long updateDeadCell(GridModel gridModel, int aliveCount) {
        if (aliveCount == 0) {
            return 0L;
        }

        long parent = gridModel.cellNeighbours[MathUtils.random(0, aliveCount - 1)];

        if (CellCodec.canBeBorn(parent, aliveCount)) {
            return CellCodec.setAlive(
                CellCodec.getGenome(parent),
                true
            );
        }

        return 0L;
    }

    @Override
    public long createCell(GridModel gridModel, int food) {
        return CellCodec.createCell(
            gridModel.getSpecificRule(),
            true,
            0,
            food
        );
    }

    @Override
    public long getRule(GridModel gridModel) {
        return gridModel.getSpecificRule();
    }
}
