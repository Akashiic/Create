package com.akashic.modern.world.level.block.state.properties;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/** Tipos de madeira do jogo moderno. O 1.7.10 não tem todos, mas os blocos do port levam o nome deles. */
public record WoodType(String name) {

    private static final Map<String, WoodType> TYPES = new LinkedHashMap<>();

    public static final WoodType OAK = register(new WoodType("oak"));
    public static final WoodType SPRUCE = register(new WoodType("spruce"));
    public static final WoodType BIRCH = register(new WoodType("birch"));
    public static final WoodType ACACIA = register(new WoodType("acacia"));
    public static final WoodType CHERRY = register(new WoodType("cherry"));
    public static final WoodType JUNGLE = register(new WoodType("jungle"));
    public static final WoodType DARK_OAK = register(new WoodType("dark_oak"));
    public static final WoodType CRIMSON = register(new WoodType("crimson"));
    public static final WoodType WARPED = register(new WoodType("warped"));
    public static final WoodType MANGROVE = register(new WoodType("mangrove"));
    public static final WoodType BAMBOO = register(new WoodType("bamboo"));

    public static WoodType register(WoodType type) {
        TYPES.put(type.name(), type);
        return type;
    }

    public static Stream<WoodType> values() {
        return TYPES.values()
            .stream();
    }
}
