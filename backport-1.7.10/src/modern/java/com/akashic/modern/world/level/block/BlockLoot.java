package com.akashic.modern.world.level.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.Vec3;

/** Quem decide o que um bloco solta. O port instala o leitor das tabelas de saque do Create. */
public interface BlockLoot {

    List<ItemStack> roll(ModernBlock block, BlockState state, LootParams.Builder params);

    static BlockLoot get() {
        return Holder.instance;
    }

    static void install(BlockLoot loot) {
        Holder.instance = loot;
    }

    /** Parâmetros básicos de uma quebra em {@code pos}, sem ferramenta. */
    static LootParams.Builder params(WorldServer level, BlockPos pos, BlockState state) {
        return new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.BLOCK_STATE, state)
            .withParameter(LootContextParams.TOOL, ItemStacks.EMPTY)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos));
    }

    final class Holder {

        /** Sem tabelas instaladas cada bloco solta a si mesmo. */
        private static volatile BlockLoot instance = (block, state, params) -> {
            List<ItemStack> drops = new ArrayList<>();
            Item item = block.asItem();
            if (item != null) drops.add(new ItemStack(item));
            return drops;
        };

        private Holder() {}
    }
}
