package io.marmalad.gen_game_of_life.model;

import com.badlogic.gdx.math.MathUtils;

public class SimulationConfig {
    private int basicFood = 12;
    private int maxFood = 50;
    private float foodRegen = 1f;

    private int basicEnergy = 10;
    private int maxEnergy = 34;
    private float mutationChance = 0.05f;

    private int lowMetabolicFoodIntake = 2;
    private int highMetabolicFoodIntake = 4;

    private int lowMetabolicEnergyCost = 1;
    private int highMetabolicEnergyCost = 2;

    private int lowMetabolicBirthFoodCost = 15;
    private int highMetabolicBirthFoodCost = 30;

    public int getFoodIntake(long cell) {
        return CellCodec.isFastMetabolism(cell) ? highMetabolicFoodIntake : lowMetabolicFoodIntake;
    }

    public int getEnergyCost(long cell) {
        return CellCodec.isFastMetabolism(cell) ? highMetabolicEnergyCost : lowMetabolicEnergyCost;
    }

    public int getBirthFoodCost(long cell) {
        return CellCodec.isFastMetabolism(cell) ? highMetabolicBirthFoodCost : lowMetabolicBirthFoodCost;
    }

    public int getBasicFood() {
        return basicFood;
    }

    public void setBasicFood(int basicFood) {
        this.basicFood = MathUtils.clamp(basicFood, 0, CellCodec.MAX_FOOD);
    }

    public int getMaxFood() {
        return maxFood;
    }

    public void setMaxFood(int maxFood) {
        this.maxFood = MathUtils.clamp(maxFood, 0, CellCodec.MAX_FOOD);
    }

    public float getFoodRegen() {
        return foodRegen;
    }

    public void setFoodRegen(float foodRegen) {
        this.foodRegen = MathUtils.clamp(foodRegen, 0f, CellCodec.MAX_FOOD);
    }

    public int getBasicEnergy() {
        return basicEnergy;
    }

    public void setBasicEnergy(int basicEnergy) {
        this.basicEnergy = MathUtils.clamp(basicEnergy, 0, CellCodec.MAX_ENERGY);
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = MathUtils.clamp(maxEnergy, 1, CellCodec.MAX_ENERGY);
    }

    public float getMutationChance() {
        return mutationChance;
    }

    public void setMutationChance(float mutationChance) {
        this.mutationChance = MathUtils.clamp(mutationChance, 0f, 1f);
    }

    public int getLowMetabolicFoodIntake() {
        return lowMetabolicFoodIntake;
    }

    public void setLowMetabolicFoodIntake(int value) {
        this.lowMetabolicFoodIntake = MathUtils.clamp(value, 0, CellCodec.MAX_FOOD);
    }

    public int getHighMetabolicFoodIntake() {
        return highMetabolicFoodIntake;
    }

    public void setHighMetabolicFoodIntake(int value) {
        this.highMetabolicFoodIntake = MathUtils.clamp(value, 0, CellCodec.MAX_FOOD);
    }

    public int getLowMetabolicEnergyCost() {
        return lowMetabolicEnergyCost;
    }

    public void setLowMetabolicEnergyCost(int value) {
        this.lowMetabolicEnergyCost = MathUtils.clamp(value, 0, CellCodec.MAX_ENERGY);
    }

    public int getHighMetabolicEnergyCost() {
        return highMetabolicEnergyCost;
    }

    public void setHighMetabolicEnergyCost(int value) {
        this.highMetabolicEnergyCost = MathUtils.clamp(value, 0, CellCodec.MAX_ENERGY);
    }

    public int getLowMetabolicBirthFoodCost() {
        return lowMetabolicBirthFoodCost;
    }

    public void setLowMetabolicBirthFoodCost(int value) {
        this.lowMetabolicBirthFoodCost = MathUtils.clamp(value, 0, CellCodec.MAX_FOOD);
    }

    public int getHighMetabolicBirthFoodCost() {
        return highMetabolicBirthFoodCost;
    }

    public void setHighMetabolicBirthFoodCost(int value) {
        this.highMetabolicBirthFoodCost = MathUtils.clamp(value, 0, CellCodec.MAX_FOOD);
    }
}
