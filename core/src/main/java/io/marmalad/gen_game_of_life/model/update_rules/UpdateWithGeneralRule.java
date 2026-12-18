package io.marmalad.gen_game_of_life.model.update_rules;

import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithGeneralRule implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        long aliveTemplate = CellCodec.setFood(
            CellCodec.setAlive(gridModel.getGlobalRule(), true),
            gridModel.getBasicFood()
        );
        long deadTemplate = CellCodec.setFood(0, gridModel.getBasicFood());

        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                int aliveNeighboursCount = gridModel.getAliveNeighboursCountAt(x, y);
                long cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell)) {
                    gridModel.setNextGridElementAt(
                        CellCodec.canSurvive(gridModel.getGlobalRule(), aliveNeighboursCount)
                            ? aliveTemplate
                            : deadTemplate,
                        x, y);
                } else {
                    gridModel.setNextGridElementAt(
                        CellCodec.canBeBorn(gridModel.getGlobalRule(), aliveNeighboursCount)
                            ? aliveTemplate
                            : deadTemplate,
                        x, y);
                }
            }
        }
    }

    @Override
    public long createCell(GridModel gridModel, int food) {
        return CellCodec.createCell(
            gridModel.getGlobalRule(),
            true,
            0,
            food
        );
    }

    @Override
    public long getRule(GridModel gridModel) {
        return gridModel.getGlobalRule();
    }
}
