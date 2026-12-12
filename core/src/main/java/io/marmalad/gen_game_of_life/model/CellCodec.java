package io.marmalad.gen_game_of_life.model;

/*
Класс для оперирования битмасками клеток.
Клетка представляет собой число, в котором каждый бит отвечает за определенную характеристику:
0 бит - жива ли клетка
1 бит - скорость метаболизма, 0 - экономная клетка, 1 - прожорливая клетка
2-9 бит - маска генома выживания
10-17 бит - маска генома рождения
18-31 бит - энергия
 */

import com.badlogic.gdx.math.MathUtils;

public final class CellCodec {
    public static final int ALIVE_BIT = 1;
    public static final int METABOLISM_BIT = 1 << 1;

    public static final int SURVIVAL_GENOME_SHIFT = 2;
    public static final int BORN_GENOME_SHIFT = 10;
    public static final int GENOME_MASK = 0x3FFFE;

    public static final int ENERGY_SHIFT = 18;
    public static final int MAX_ENERGY = 0x7F;
    public static final int ENERGY_MASK = MAX_ENERGY << ENERGY_SHIFT;

    public static final int FOOD_SHIFT = 25;
    public static final int MAX_FOOD = 0x7F;
    public static final int FOOD_MASK = MAX_FOOD << FOOD_SHIFT;

    public static final int DEFAULT_GENOME =
        (((1 << 1) | (1 << 2)) << SURVIVAL_GENOME_SHIFT) |
            ((1 << 2) << BORN_GENOME_SHIFT);

    private CellCodec() {}

    public static int getGenomeMask(int cell) {
        return cell & GENOME_MASK;
    }

    public static boolean isAlive(int cell) {
        return (cell & ALIVE_BIT) != 0;
    }

    public static int setAlive(int cell, boolean alive) {
        return alive ? (cell | ALIVE_BIT) : (cell & ~ALIVE_BIT);
    }

    public static boolean canSurvive(int cell, int aliveNeighbours) {
        if (aliveNeighbours == 0) {
            return false;
        }

        return (cell & (1 << (aliveNeighbours - 1 + SURVIVAL_GENOME_SHIFT))) != 0;
    }

    public static boolean canBeBorn(int cell, int aliveNeighbours) {
        if (aliveNeighbours == 0) {
            return false;
        }

        return (cell & (1 << (aliveNeighbours - 1 + BORN_GENOME_SHIFT))) != 0;
    }


    public static boolean isFastMetabolism(int cell) {
        return (cell & METABOLISM_BIT) != 0;
    }

    public static int getFoodIntake(int cell) {
        return isFastMetabolism(cell) ? 4 : 2;
    }

    public static int getEnergyCost(int cell) {
        return isFastMetabolism(cell) ? 2 : 1;
    }

    public static int getBirthFoodCost(int cell) {
        return isFastMetabolism(cell) ? 30 : 15;
    }


    public static int getEnergy(int cell) {
        return (cell >>> ENERGY_SHIFT) & MAX_ENERGY;
    }

    public static int setEnergy(int cell, int energy) {
        int clampedEnergy = MathUtils.clamp(energy, 0, MAX_ENERGY);
        return (cell & ~ENERGY_MASK) | (clampedEnergy << ENERGY_SHIFT);
    }

    public static int addEnergy(int cell, int delta) {
        return setEnergy(cell, getEnergy(cell) + delta);
    }


    public static int getFood(int cell) {
        return (cell >>> FOOD_SHIFT) & MAX_FOOD;
    }

    public static int setFood(int cell, int food) {
        int clampedFood = MathUtils.clamp(food, 0, MAX_FOOD);
        return (cell & ~FOOD_MASK) | (clampedFood << ENERGY_SHIFT);
    }


    public static int createEmptyCell(int food) {
        return setFood(0, food);
    }

    public static int createDefaultCell(boolean alive, int initialEnergy, int initialFood) {
        int cell = DEFAULT_GENOME;
        cell = setAlive(cell, alive);
        cell = setEnergy(cell, alive ? initialEnergy : 0);
        return setFood(cell, initialFood);
    }

    public static int createRandomCell(boolean alive, int initialEnergy, int initialFood) {
        int metabolism = MathUtils.randomBoolean() ? METABOLISM_BIT : 0;
        int survivalGenomeMask = MathUtils.random(0, 255) << SURVIVAL_GENOME_SHIFT;
        int bornGenomeMask = MathUtils.random(0, 255) << BORN_GENOME_SHIFT;

        int cell = metabolism | survivalGenomeMask | bornGenomeMask;
        cell = setAlive(cell, alive);
        cell = setEnergy(cell, alive ? initialEnergy : 0);
        return setFood(cell, initialFood);
    }

    public static int crossoverAndMutate(int parentA, int parentB, float mutationChance) {
        int mix = MathUtils.random(0, 0x1FFFF) << 1;
        int childGenome = ((parentA & mix) | (parentB & ~mix)) & GENOME_MASK;

        if (MathUtils.randomBoolean(mutationChance)) {
            int randomBit = MathUtils.random(1, 17);
            childGenome ^= (1 << randomBit);
        }

        return childGenome;
    }
}
