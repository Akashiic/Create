package com.akashic.modern.neoforge.common;

import net.minecraft.block.BlockDoor;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.item.HoneycombItem;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.WeatheringCopper;
import com.akashic.modern.world.level.block.state.BlockState;

/** No que uma ferramenta transforma um bloco. */
public final class ToolStates {

    private static final String WAXED = "waxed_";

    private ToolStates() {}

    /** @return {@code null} se a ferramenta não muda o bloco */
    public static BlockState modified(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {
        if (state.getBlock() instanceof ModernBlock block) {
            BlockState own = block.getToolModifiedState(state, context, ability, simulate);
            if (own != null) return own;
        }
        BlockState next = null;
        if (ability == ItemAbilities.AXE_SCRAPE) next = scraped(state);
        else if (ability == ItemAbilities.AXE_WAX_OFF) next = waxOff(state);
        if (next != null && !simulate && state.getBlock() instanceof BlockDoor)
            changeOtherHalf(context.getLevel(), context.getClickedPos(), state, next);
        return next;
    }

    private static BlockState scraped(BlockState state) {
        if (state.getBlock() instanceof ModernBlock) return WeatheringCopper.getPrevious(state)
            .orElse(null);
        String name = copperName(state);
        if (name == null) return null;
        if (name.startsWith("oxidized_")) return like(state, "weathered_" + name.substring("oxidized_".length()));
        if (name.startsWith("weathered_")) return like(state, "exposed_" + name.substring("weathered_".length()));
        return name.startsWith("exposed_") ? like(state, name.substring("exposed_".length())) : null;
    }

    private static BlockState waxOff(BlockState state) {
        if (state.getBlock() instanceof ModernBlock) return HoneycombItem.getUnwaxed(state)
            .orElse(null);
        String name = copperName(state);
        return name != null && name.startsWith(WAXED) ? like(state, name.substring(WAXED.length())) : null;
    }

    private static String copperName(BlockState state) {
        String name = Flattening.blockName(state);
        return name != null && name.contains("copper") ? name : null;
    }

    private static BlockState like(BlockState state, String name) {
        // Só o bloco liso perde o "_block" quando oxida.
        return Flattening.blockLike(name.equals("copper") ? "copper_block" : name, state);
    }

    /** Uma porta com metades de blocos diferentes cai, então a outra metade muda antes, sem avisar os vizinhos. */
    private static void changeOtherHalf(World level, BlockPos pos, BlockState state, BlockState next) {
        BlockPos other = (state.getMeta() & 8) != 0 ? pos.below() : pos.above();
        BlockState half = level.getBlockState(other);
        if (half.is(state.getBlock())) level.setBlock(other, BlockState.of(next.getBlock(), half.getMeta()), 2);
    }
}
