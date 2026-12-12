package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithSpecificRules implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
       for (int x = 0; x < gridModel.getWidth(); x++) {
            for (int y = 0; y < gridModel.getHeight(); y++) {
                int aliveCount = gridModel.getAliveNeighboursCountAt(x, y);
                int cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell)) {
                    gridModel.setNextGridElementAt(CellCodec.canSurvive(cell, aliveCount) ? cell : 0, x, y);
                }
                else {
                    if (aliveCount == 0) {
                        gridModel.setNextGridElementAt(0, x, y);
                        continue;
                    }
                    int parent = gridModel.cellNeighbours[MathUtils.random(0, aliveCount - 1)];

                    if (CellCodec.canBeBorn(parent, aliveCount)) {
                        int childGenome = parent & CellCodec.GENOME_MASK;
                        gridModel.setNextGridElementAt(
                            CellCodec.setAlive(childGenome, true),
                            x, y
                        );
                    }
                    else {
                        gridModel.setNextGridElementAt(0, x, y);
                    }
                }
            }
        }
    }
}
