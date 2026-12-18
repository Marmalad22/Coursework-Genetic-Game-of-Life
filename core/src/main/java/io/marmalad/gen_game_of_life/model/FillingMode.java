package io.marmalad.gen_game_of_life.model;

public enum FillingMode {
    RANDOM_ALIVENESS("Случайные клетки со стандартным геномом"),
    RANDOM_GENOME("Случайные клетки со случайным геномом");

    private final String title;

    FillingMode(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
