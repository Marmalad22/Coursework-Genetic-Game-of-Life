package io.marmalad.gen_game_of_life.model;

public enum SimulationMode {
    GENERAL("Общий"),
    SPECIFIC("Специфический"),
    GENETICS("Генетический");

    private final String title;

    SimulationMode(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
