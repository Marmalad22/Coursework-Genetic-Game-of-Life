package io.marmalad.gen_game_of_life.model.update_rules;

import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithGeneralRule implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        int aliveTemplate = CellCodec.setAlive(gridModel.getGlobalRule(), true);

        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                int aliveNeighboursCount = gridModel.getAliveNeighboursCountAt(x, y);
                int cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell)) {
                    gridModel.setNextGridElementAt(
                        CellCodec.canSurvive(gridModel.getGlobalRule(), aliveNeighboursCount)
                            ? aliveTemplate
                            : 0,
                        x, y);
                } else {
                    gridModel.setNextGridElementAt(
                        CellCodec.canBeBorn(gridModel.getGlobalRule(), aliveNeighboursCount)
                            ? aliveTemplate
                            : 0,
                        x, y);
                }
            }
        }
    }
}
