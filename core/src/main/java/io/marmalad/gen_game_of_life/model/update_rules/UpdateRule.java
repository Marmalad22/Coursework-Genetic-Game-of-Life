package io.marmalad.gen_game_of_life.model.update_rules;

import io.marmalad.gen_game_of_life.model.GridModel;

public interface UpdateRule {
    void update(GridModel gridModel);
    long createCell(GridModel gridModel, int food);
    long getRule(GridModel gridModel);
    default void onActivate(GridModel gridModel) {}
}
