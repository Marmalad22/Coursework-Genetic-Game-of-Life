package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;
import io.marmalad.gen_game_of_life.model.SimulationConfig;

public class UpdateWithGenetics implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        SimulationConfig config = gridModel.getConfig();
        float regen = config.getFoodRegen();
        int baseRegen = (int) regen;
        float extraChance = regen - baseRegen;

        for (int y = 0; y < gridModel.getHeight(); y++) {
            for (int x = 0; x < gridModel.getWidth(); x++) {
                long cell = gridModel.getCurrentGridElementAt(x, y);
                int food = CellCodec.getFood(cell);
                int aliveCount = gridModel.collectAliveNeighbours(x, y);

                long updatedCell = CellCodec.isAlive(cell)
                    ? updateAliveCell(cell, config, aliveCount, food)
                    : updateDeadCell(gridModel, config, aliveCount, food, baseRegen, extraChance);

                gridModel.setNextGridElementAt(updatedCell, x, y);
            }
        }
    }

    private static long updateAliveCell(long cell, SimulationConfig config, int aliveCount, int food) {
        if (!CellCodec.canSurvive(cell, aliveCount)) {
            return CellCodec.createEmptyCell(food);
        }

        int eaten = Math.min(food, config.getFoodIntake(cell));
        int newEnergy = CellCodec.getEnergy(cell) + eaten - config.getEnergyCost(cell);

        if (newEnergy <= 0) {
            return CellCodec.createEmptyCell(food - eaten);
        }

        long updatedCell = CellCodec.setEnergy(cell, Math.min(config.getMaxEnergy(), newEnergy));
        return CellCodec.setFood(updatedCell, food - eaten);
    }

    private static long updateDeadCell(
        GridModel gridModel,
        SimulationConfig config,
        int aliveCount,
        int food,
        int baseRegen,
        float extraChance
    ) {
        if (aliveCount >= 2) {
            int indexA = MathUtils.random(0, aliveCount - 1);
            int indexB = MathUtils.random(0, aliveCount - 2);
            if (indexB >= indexA) {
                indexB++;
            }

            long childGenome = CellCodec.crossoverAndMutate(
                gridModel.getNeighbour(indexA),
                gridModel.getNeighbour(indexB),
                config.getMutationChance()
            );

            int birthCost = config.getBirthFoodCost(childGenome);
            if (food >= birthCost && CellCodec.canBeBorn(childGenome, aliveCount)) {
                return CellCodec.createCell(
                    childGenome,
                    true,
                    Math.min(config.getMaxEnergy(), birthCost),
                    food - birthCost
                );
            }
        }

        int maxFood = config.getMaxFood();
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
        SimulationConfig config = gridModel.getConfig();
        long rule = gridModel.getGeneticRule();
        int foodTaken = config.getBirthFoodCost(rule);
        return CellCodec.createCell(
            rule,
            true,
            Math.min(config.getMaxEnergy(), foodTaken),
            Math.max(0, food - foodTaken)
        );
    }

    @Override
    public long getRule(GridModel gridModel) {
        return gridModel.getGeneticRule();
    }

    @Override
    public void onActivate(GridModel gridModel) {
        SimulationConfig config = gridModel.getConfig();
        int startEnergy = MathUtils.clamp(config.getBasicEnergy(), 1, config.getMaxEnergy());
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
