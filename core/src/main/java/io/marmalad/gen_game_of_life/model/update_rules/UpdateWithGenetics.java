package io.marmalad.gen_game_of_life.model.update_rules;

import com.badlogic.gdx.math.MathUtils;
import io.marmalad.gen_game_of_life.model.CellCodec;
import io.marmalad.gen_game_of_life.model.GridModel;

public class UpdateWithGenetics implements UpdateRule {
    @Override
    public void update(GridModel gridModel) {
        for (int x = 0; x < gridModel.getWidth(); x++) {
            for (int y = 0; y < gridModel.getHeight(); y++) {
                int cell = gridModel.getCurrentGridElementAt(x, y);
                int food = CellCodec.getFood(cell);
                int aliveCount = gridModel.getAliveNeighboursCountAt(x, y);

                if (CellCodec.isAlive(cell)) {
                    if (!CellCodec.canSurvive(cell, aliveCount)) {
                        gridModel.setNextGridElementAt(
                            CellCodec.createEmptyCell(food),
                            x, y
                        );
                        continue;
                    }

                    int eaten = Math.min(food, CellCodec.getFoodIntake(cell));
                    food -= eaten;

                    int newEnergy = CellCodec.getEnergy(cell) + eaten - CellCodec.getEnergyCost(cell);
                    if (newEnergy <= 0) {
                        gridModel.setNextGridElementAt(
                            CellCodec.createEmptyCell(food),
                            x, y
                        );
                    }
                    else {
                        int updated_cell = CellCodec.setEnergy(cell, newEnergy);
                        gridModel.setNextGridElementAt(
                            CellCodec.setFood(updated_cell, food),
                            x, y
                        );
                    }
                }
                else {
                    boolean born = false;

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

                        if (CellCodec.canBeBorn(childGenome, aliveCount)) {
                            int birthCost = CellCodec.getBirthFoodCost(childGenome);
                            if (food >= birthCost) {
                                food -= birthCost;
                                int child = CellCodec.setAlive(childGenome, true);
                                child = CellCodec.setEnergy(child, birthCost);
                                gridModel.setNextGridElementAt(
                                    CellCodec.setFood(child, food),
                                    x, y
                                );
                                born = true;
                            }
                        }
                    }

                    if (!born) {
                        int regeneratedFood = Math.min(gridModel.getMaxFood(), food + gridModel.getFoodRegen());
                        gridModel.setNextGridElementAt(
                            CellCodec.createEmptyCell(regeneratedFood),
                            x, y
                        );
                    }
                }
            }
        }
    }
}
