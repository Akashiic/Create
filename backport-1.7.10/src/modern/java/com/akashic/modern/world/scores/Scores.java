package com.akashic.modern.world.scores;

import java.util.Collection;

import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

import com.akashic.modern.network.chat.Component;

/** Uso do placar do 1.7.10 do jeito que o jogo moderno oferece. */
public final class Scores {

    private Scores() {}

    @SuppressWarnings("unchecked")
    public static Collection<Score> list(Scoreboard board, ScoreObjective objective) {
        return board.func_96534_i(objective);
    }

    /** Cria um placar que só muda por comando ou por código. */
    public static ScoreObjective addDummy(Scoreboard board, String name, Component title) {
        ScoreObjective objective = board.addScoreObjective(name, IScoreObjectiveCriteria.field_96641_b);
        objective.setDisplayName(title.getString());
        return objective;
    }
}
