package com.akashic.modern.world.level.block;

import java.util.List;
import java.util.stream.StreamSupport;

import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import com.akashic.modern.core.BlockPos;

/** Mesa de encantamento e as estantes que contam para ela. */
public interface EnchantingTableBlock {

    /** O anel de duas alturas a dois blocos da mesa. */
    List<BlockPos> BOOKSHELF_OFFSETS = StreamSupport.stream(
        BlockPos.betweenClosed(-2, 0, -2, 2, 1, 2)
            .spliterator(),
        false)
        .filter(pos -> Math.abs(pos.getX()) == 2 || Math.abs(pos.getZ()) == 2)
        .map(BlockPos::immutable)
        .toList();

    /**
     * Segue a conta da mesa do 1.7.10, que é a que vale no jogo: entre a estante e a mesa os dois blocos, o de baixo e o
     * de cima, precisam ser ar, e o vão de uma estante ao lado do canto é o do canto.
     */
    static boolean isValidBookShelf(World level, BlockPos table, BlockPos offset) {
        BlockPos shelf = table.offset(offset);
        if (ForgeHooks.getEnchantPower(level, shelf.getX(), shelf.getY(), shelf.getZ()) == 0) return false;
        int x = table.getX() + Integer.signum(offset.getX()), z = table.getZ() + Integer.signum(offset.getZ());
        return level.isAirBlock(x, table.getY(), z) && level.isAirBlock(x, table.getY() + 1, z);
    }
}
