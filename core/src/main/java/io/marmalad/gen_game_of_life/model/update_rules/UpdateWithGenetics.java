package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithGenetics implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                int cell = gridModel.getCurrentGridElementAt(x, y);
                int food = CellCodec.getFood(cell);
                int aliveCount = gridModel.getAliveNeighboursCountAt(x, y);
                int updatedCell = CellCodec.isAlive(cell)
                    ? updateAliveCell(cell, aliveCount, food)
                    : updateDeadCell(gridModel, aliveCount, food);

                gridModel.setNextGridElementAt(
                    updatedCell,
                    x, y
                );
            }
        }
    }

    private static int updateAliveCell(int cell, int aliveCount, int food) {
        if (!CellCodec.canSurvive(cell, aliveCount)) {
            return CellCodec.createEmptyCell(food);
        }

        int eaten = Math.min(food, CellCodec.getFoodIntake(cell));
        int newEnergy = CellCodec.getEnergy(cell) + eaten - CellCodec.getEnergyCost(cell);

        if (newEnergy <= 0) {
            return CellCodec.createEmptyCell(food - eaten);
        }

        int updated_cell = CellCodec.setEnergy(cell, newEnergy);
        return CellCodec.setFood(updated_cell, food - eaten);
    }

    private static int updateDeadCell(GridModel gridModel, int aliveCount, int food) {
        if (aliveCount >= 2) {
            int indexA = MathUtils.random(0, aliveCount - 1);
            int indexB = MathUtils.random(0, aliveCount - 2);
            if (indexB >= indexA) {
                indexB++;
            }

            int childGenome = CellCodec.crossoverAndMutate(
                gridModel.cellNeighbours[indexA],
                gridModel.cellNeighbours[indexB],
                gridModel.getMutationChance()
            );

            int birthCost = CellCodec.getBirthFoodCost(childGenome);
            if (food >= birthCost && CellCodec.canBeBorn(childGenome, aliveCount)) {
                return CellCodec.createCell(
                    childGenome,
                    true,
                    birthCost,
                    food - birthCost
                );
            }
        }

        int regeneratedFood = Math.min(gridModel.getMaxFood(), food + gridModel.getFoodRegen());
        return CellCodec.createEmptyCell(regeneratedFood);
    }
}
