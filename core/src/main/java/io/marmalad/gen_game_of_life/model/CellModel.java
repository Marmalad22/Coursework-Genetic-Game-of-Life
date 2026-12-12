package io.marmalad.gen_game_of_life.model;

public class CellModel implements Cloneable {
    public static final int DEFAULT_SURVIVAL_GENOME_MASK = (1 << 2) | (1 << 3);
    public static final int DEFAULT_BORN_GENOME_MASK = (1 << 3);

    private boolean isAlive, canReproduce;
    private int survivalGenomeMask;
    private int bornGenomeMask;

    public CellModel(boolean isAlive, boolean canReproduce, int survivalGenomeMask, int bornGenomeMask) {
        this.isAlive = isAlive;
        this.canReproduce = canReproduce;
        this.survivalGenomeMask = survivalGenomeMask;
        this.bornGenomeMask = bornGenomeMask;
    }

    public CellModel(CellModel other) {
        this.isAlive = other.isAlive;
        this.canReproduce = other.canReproduce;
        this.survivalGenomeMask = other.survivalGenomeMask;
        this.bornGenomeMask = other.bornGenomeMask;
    }

    public CellModel(boolean isAlive) {
        this(isAlive, true, DEFAULT_SURVIVAL_GENOME_MASK, DEFAULT_BORN_GENOME_MASK);
    }

    public boolean canSurvive(int aliveNeighboursCount) {
        return (survivalGenomeMask & (1 << aliveNeighboursCount)) != 0;
    }

    public boolean canBeBorn(int aliveNeighboursCount) {
        return (bornGenomeMask & (1 << aliveNeighboursCount)) != 0;
    }

    public boolean isAlive() {
        return this.isAlive;
    }
    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }
}
