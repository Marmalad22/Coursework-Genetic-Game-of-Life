package io.marmalad.gen_game_of_life.model;

import io.marmalad.gen_game_of_life.model.update_rules.UpdateRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGeneralRule;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithGenetics;
import io.marmalad.gen_game_of_life.model.update_rules.UpdateWithSpecificRules;

import java.util.function.Supplier;

public enum SimulationMode {
    GENERAL("Общий", UpdateWithGeneralRule::new),
    SPECIFIC("Специфический", UpdateWithSpecificRules::new),
    GENETICS("Генетический", UpdateWithGenetics::new);

    private final String title;
    private final Supplier<UpdateRule> ruleFactory;

    SimulationMode(String title, Supplier<UpdateRule> ruleFactory) {
        this.title = title;
        this.ruleFactory = ruleFactory;
    }

    public UpdateRule createUpdateRule() {
        return ruleFactory.get();
    }

    @Override
    public String toString() {
        return title;
    }
}
