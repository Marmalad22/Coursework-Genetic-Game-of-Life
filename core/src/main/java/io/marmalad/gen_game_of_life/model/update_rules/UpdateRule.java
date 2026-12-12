package io.marmalad.gen_game_of_life.model.update_rules;

import io.marmalad.gen_game_of_life.model.GridModel;

@FunctionalInterface
public interface UpdateRule {
    void update(GridModel grid);
}
