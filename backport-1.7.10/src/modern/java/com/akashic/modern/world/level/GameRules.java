package com.akashic.modern.world.level;

import net.minecraft.world.World;

/**
 * Regras do mundo com os nomes modernos. As que o 1.7.10 não tem valem o padrão do jogo moderno até alguém as criar com
 * {@code /gamerule}, que aceita qualquer nome.
 */
public final class GameRules {

    /** Uma regra e o valor dela quando o mundo não diz nada. */
    public record Key<T>(String name, T fallback) {}

    public static final Key<Boolean> RULE_DOBLOCKDROPS = new Key<>("doTileDrops", true);
    public static final Key<Boolean> RULE_DOENTITYDROPS = new Key<>("doEntityDrops", true);
    public static final Key<Integer> RULE_COMMAND_MODIFICATION_BLOCK_LIMIT = new Key<>(
        "commandModificationBlockLimit",
        32768);

    private final net.minecraft.world.GameRules rules;

    private GameRules(net.minecraft.world.GameRules rules) {
        this.rules = rules;
    }

    public static GameRules of(World level) {
        return new GameRules(level.getGameRules());
    }

    public boolean getBoolean(Key<Boolean> key) {
        return rules.hasRule(key.name) ? rules.getGameRuleBooleanValue(key.name) : key.fallback;
    }

    public int getInt(Key<Integer> key) {
        if (!rules.hasRule(key.name)) return key.fallback;
        try {
            return Integer.parseInt(rules.getGameRuleStringValue(key.name));
        } catch (NumberFormatException e) {
            return key.fallback;
        }
    }
}
