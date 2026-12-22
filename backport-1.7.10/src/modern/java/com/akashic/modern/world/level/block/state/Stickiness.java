package com.akashic.modern.world.level.block.state;

import net.minecraft.block.Block;

/** Blocos grudentos de outros mods. O Et Futurum traz o de slime e o de mel; os dois não grudam um no outro. */
final class Stickiness {

    private Stickiness() {}

    private static boolean named(BlockState state, String name) {
        String id = Block.blockRegistry.getNameForObject(state.getBlock());
        return id != null && id.endsWith(name);
    }

    private static boolean slime(BlockState state) {
        return named(state, ":slime") || named(state, ":slime_block");
    }

    private static boolean honey(BlockState state) {
        return named(state, ":honey_block");
    }

    static boolean isSticky(BlockState state) {
        return slime(state) || honey(state);
    }

    static boolean canStick(BlockState state, BlockState other) {
        if (slime(state) && honey(other) || honey(state) && slime(other)) return false;
        return state.isStickyBlock() || other.isStickyBlock();
    }
}
