package io.marmalad.gen_game_of_life.ui;

public enum FillingMode {
    RANDOM_ALIVNESS("Случайные клетки со стандартным геномом"),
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
