package io.marmalad.gen_game_of_life.model;

public class CellModel {
    boolean isAlive, canReproduce;
    boolean[] survivalGenome;
    boolean[] bornGenome;

    public CellModel(boolean isAlive, boolean canReproduce, boolean[] survivalGenome, boolean[] bornGenome) {
        this.isAlive = isAlive;
        this.canReproduce = canReproduce;
        this.survivalGenome = survivalGenome;
        this.bornGenome = bornGenome;
    }

    public void copyFrom(CellModel other) {
        this.isAlive = other.isAlive();
        this.canReproduce = other.canReproduce;
        System.arraycopy(other.survivalGenome, 0, this.survivalGenome, 0, this.survivalGenome.length);
        System.arraycopy(other.bornGenome, 0, this.bornGenome, 0, this.bornGenome.length);
    }

    public CellModel(boolean isAlive) {
        this(isAlive, true, defaultSurvivalGenome.clone(), defaultBornGenome.clone());
    }

    public boolean isAlive() {
        return this.isAlive;
    }
    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public static boolean[] defaultSurvivalGenome = {false, false, true, true, false, false, false, false, false};
    public static boolean[] defaultBornGenome = {false, false, false, true, false, false, false, false, false};
}
