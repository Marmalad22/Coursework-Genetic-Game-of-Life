package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithGenetics implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        float regen = gridModel.getFoodRegen();
        int baseRegen = (int) regen;
        float extraChance = regen - baseRegen;
        int maxFood = gridModel.getMaxFood();
        int maxEnergy = gridModel.getMaxEnergy();

        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                long cell = gridModel.getCurrentGridElementAt(x, y);
                int food = CellCodec.getFood(cell);
                int aliveCount = gridModel.getAliveNeighboursCountAt(x, y);

                long updatedCell = CellCodec.isAlive(cell)
                    ? updateAliveCell(cell, aliveCount, food, maxEnergy)
                    : updateDeadCell(gridModel, aliveCount, food, baseRegen, extraChance, maxFood, maxEnergy);

                gridModel.setNextGridElementAt(updatedCell, x, y);
            }
        }
    }

    private static long updateAliveCell(long cell, int aliveCount, int food, int maxEnergy) {
        if (!CellCodec.canSurvive(cell, aliveCount)) {
            return CellCodec.createEmptyCell(food);
        }

        int eaten = Math.min(food, CellCodec.getFoodIntake(cell));
        int newEnergy = CellCodec.getEnergy(cell) + eaten - CellCodec.getEnergyCost(cell);

        if (newEnergy <= 0) {
            return CellCodec.createEmptyCell(food - eaten);
        }

        long updatedCell = CellCodec.setEnergy(cell, Math.min(maxEnergy, newEnergy));
        return CellCodec.setFood(updatedCell, food - eaten);
    }

    private static long updateDeadCell(GridModel gridModel, int aliveCount, int food, int baseRegen, float extraChance, int maxFood, int maxEnergy) {
        if (aliveCount >= 2) {
            int indexA = MathUtils.random(0, aliveCount - 1);
            int indexB = MathUtils.random(0, aliveCount - 2);
            if (indexB >= indexA) {
                indexB++;
            }

            long childGenome = CellCodec.crossoverAndMutate(
                gridModel.cellNeighbours[indexA],
                gridModel.cellNeighbours[indexB],
                gridModel.getMutationChance()
            );

            int birthCost = CellCodec.getBirthFoodCost(childGenome);
            if (food >= birthCost && CellCodec.canBeBorn(childGenome, aliveCount)) {
                return CellCodec.createCell(
                    childGenome,
                    true,
                    Math.min(maxEnergy, birthCost),
                    food - birthCost
                );
            }
        }

        if (food < maxFood) {
            int gain = baseRegen;
            if (extraChance > 0f && MathUtils.randomBoolean(extraChance)) {
                gain++;
            }
            food = Math.min(maxFood, food + gain);
        }

        return CellCodec.createEmptyCell(food);
    }

    @Override
    public long createCell(GridModel gridModel, int food) {
        int foodTaken = CellCodec.getBirthFoodCost(gridModel.getGeneticRule());
        return CellCodec.createCell(
            gridModel.getGeneticRule(),
            true,
            Math.min(gridModel.getMaxEnergy(), foodTaken),
            Math.max(0, food - foodTaken)
        );
    }

    @Override
    public long getRule(GridModel gridModel) {
        return gridModel.getGeneticRule();
    }

    @Override
    public void onActivate(GridModel gridModel) {
        int startEnergy = MathUtils.clamp(gridModel.getBasicEnergy(), 1, gridModel.getMaxEnergy());
        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                long cell = gridModel.getCurrentGridElementAt(x, y);
                if (CellCodec.isAlive(cell) && CellCodec.getEnergy(cell) == 0) {
                    gridModel.setCurrentGridElementAt(CellCodec.setEnergy(cell, startEnergy), x, y);
                }
            }
        }
    }
}
