package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;

public final class CellCodec {
    public static final long ALIVE_BIT = 1L;
    public static final long METABOLISM_BIT = 1L << 1;

    public static final int SURVIVAL_GENOME_SHIFT = 2;
    public static final int BORN_GENOME_SHIFT = 11;
    public static final long GENOME_MASK = 0xFFFFEL;
    public static final long DEFAULT_GENOME =
        (((1L << 2) | (1L << 3)) << SURVIVAL_GENOME_SHIFT) |
            ((1L << 3) << BORN_GENOME_SHIFT);

    public static final int ENERGY_SHIFT = 20;
    public static final int MAX_ENERGY = 0x3FF;
    public static final long ENERGY_MASK = (long) MAX_ENERGY << ENERGY_SHIFT;

    public static final int FOOD_SHIFT = 30;
    public static final int MAX_FOOD = 0x3FF;
    public static final long FOOD_MASK = (long) MAX_FOOD << FOOD_SHIFT;

    private static int lowMetabolicFoodIntake = 2;
    private static int highMetabolicFoodIntake = 4;

    private static int lowMetabolicEnergyCost = 1;
    private static int highMetabolicEnergyCost = 2;

    private static int lowMetabolicBirthFoodCost = 15;
    private static int highMetabolicBirthFoodCost = 30;

    private CellCodec() {}

    public static long createEmptyCell(int food) {
        return setFood(0L, food);
    }

    public static long createCell(long genome, boolean alive, int initialEnergy, int initialFood) {
        long cell = genome;
        cell = setAlive(cell, alive);
        cell = setEnergy(cell, alive ? initialEnergy : 0);
        return setFood(cell, initialFood);
    }

    public static long createRandomCell(boolean alive, int initialEnergy, int initialFood) {
        long metabolism = MathUtils.randomBoolean() ? METABOLISM_BIT : 0L;
        long survivalGenomeMask = (long) MathUtils.random(0, 0x1FF) << SURVIVAL_GENOME_SHIFT;
        long bornGenomeMask = (long) MathUtils.random(0, 0x1FF) << BORN_GENOME_SHIFT;

        long cell = metabolism | survivalGenomeMask | bornGenomeMask;
        cell = setAlive(cell, alive);
        cell = setEnergy(cell, alive ? initialEnergy : 0);
        return setFood(cell, initialFood);
    }

    public static long crossoverAndMutate(long parentA, long parentB, float mutationChance) {
        long mix = (long) MathUtils.random(0, 0x7FFFF) << 1;
        long childGenome = ((parentA & mix) | (parentB & ~mix)) & GENOME_MASK;

        if (MathUtils.randomBoolean(mutationChance)) {
            int randomBit = MathUtils.random(1, 19);
            childGenome ^= (1L << randomBit);
        }

        return childGenome;
    }

    public static boolean isAlive(long cell) {
        return (cell & ALIVE_BIT) != 0L;
    }

    public static long setAlive(long cell, boolean alive) {
        return alive ? (cell | ALIVE_BIT) : (cell & ~ALIVE_BIT);
    }

    public static boolean isFastMetabolism(long cell) {
        return (cell & METABOLISM_BIT) != 0L;
    }

    public static long setFastMetabolism(long cell, boolean fast) {
        return fast ? (cell | METABOLISM_BIT) : (cell & ~METABOLISM_BIT);
    }

    public static int getFoodIntake(long cell) {
        return isFastMetabolism(cell) ? highMetabolicFoodIntake : lowMetabolicFoodIntake;
    }

    public static int getEnergyCost(long cell) {
        return isFastMetabolism(cell) ? highMetabolicEnergyCost : lowMetabolicEnergyCost;
    }

    public static int getBirthFoodCost(long cell) {
        return isFastMetabolism(cell) ? highMetabolicBirthFoodCost : lowMetabolicBirthFoodCost;
    }

    public static long getGenome(long cell) {
        return cell & GENOME_MASK;
    }

    public static boolean canSurvive(long cell, int aliveNeighbours) {
        return (cell & (1L << (aliveNeighbours + SURVIVAL_GENOME_SHIFT))) != 0L;
    }

    public static long setSurvivalRule(long cell, int neighbors, boolean enabled) {
        long bit = 1L << (SURVIVAL_GENOME_SHIFT + neighbors);
        return enabled ? (cell | bit) : (cell & ~bit);
    }

    public static boolean canBeBorn(long cell, int aliveNeighbours) {
        return (cell & (1L << (aliveNeighbours + BORN_GENOME_SHIFT))) != 0L;
    }

    public static long setBornRule(long cell, int neighbors, boolean enabled) {
        long bit = 1L << (BORN_GENOME_SHIFT + neighbors);
        return enabled ? (cell | bit) : (cell & ~bit);
    }

    public static int getEnergy(long cell) {
        return (int) ((cell >>> ENERGY_SHIFT) & MAX_ENERGY);
    }

    public static long setEnergy(long cell, int energy) {
        long clampedEnergy = MathUtils.clamp(energy, 0, MAX_ENERGY);
        return (cell & ~ENERGY_MASK) | (clampedEnergy << ENERGY_SHIFT);
    }

    public static long addEnergy(long cell, int delta) {
        return setEnergy(cell, getEnergy(cell) + delta);
    }

    public static int getFood(long cell) {
        return (int) ((cell >>> FOOD_SHIFT) & MAX_FOOD);
    }

    public static long setFood(long cell, int food) {
        long clampedFood = MathUtils.clamp(food, 0, MAX_FOOD);
        return (cell & ~FOOD_MASK) | (clampedFood << FOOD_SHIFT);
    }

    public static int getLowMetabolicFoodIntake() {
        return lowMetabolicFoodIntake;
    }

    public static void setLowMetabolicFoodIntake(int value) {
        lowMetabolicFoodIntake = MathUtils.clamp(value, 0, MAX_FOOD);
    }

    public static int getHighMetabolicFoodIntake() {
        return highMetabolicFoodIntake;
    }

    public static void setHighMetabolicFoodIntake(int value) {
        highMetabolicFoodIntake = MathUtils.clamp(value, 0, MAX_FOOD);
    }

    public static int getLowMetabolicEnergyCost() {
        return lowMetabolicEnergyCost;
    }

    public static void setLowMetabolicEnergyCost(int value) {
        lowMetabolicEnergyCost = MathUtils.clamp(value, 0, MAX_ENERGY);
    }

    public static int getHighMetabolicEnergyCost() {
        return highMetabolicEnergyCost;
    }

    public static void setHighMetabolicEnergyCost(int value) {
        highMetabolicEnergyCost = MathUtils.clamp(value, 0, MAX_ENERGY);
    }

    public static int getLowMetabolicBirthFoodCost() {
        return lowMetabolicBirthFoodCost;
    }

    public static void setLowMetabolicBirthFoodCost(int value) {
        lowMetabolicBirthFoodCost = MathUtils.clamp(value, 0, MAX_FOOD);
    }

    public static int getHighMetabolicBirthFoodCost() {
        return highMetabolicBirthFoodCost;
    }

    public static void setHighMetabolicBirthFoodCost(int value) {
        highMetabolicBirthFoodCost = MathUtils.clamp(value, 0, MAX_FOOD);
    }
}
