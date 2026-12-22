package com.akashic.modern.world.level.block;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.WorldlyContainerHolder;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** A composteira do Et Futurum. */
public interface ComposterBlock extends WorldlyContainerHolder {

    IntegerProperty LEVEL = BlockStateProperties.LEVEL_COMPOSTER;

    /** Já existe na composteira do Et Futurum, que assim diz o que ela dá quando está pronta. */
    TileEntity getFakeTileEntity(World level, int x, int y, int z);

    @Override
    default ISidedInventory getContainer(BlockState state, World level, BlockPos pos) {
        return new ComposterInventory(this, level, pos);
    }

    /** @return a chance, de 0 a 1, de este item subir o nível da composteira */
    static float getValue(ItemStack stack) {
        return stack == null || stack.isEmpty() ? 0 : EtFuturum.chance(stack) / 100f;
    }

    /** As contas de compostagem do Et Futurum, que não é obrigatório para o Create carregar. */
    final class EtFuturum {

        private static final MethodHandle CHANCE = find(
            "ganymedes01.etfuturum.api.CompostingRegistry",
            "getCompostChance",
            MethodType.methodType(int.class, ItemStack.class));
        private static final MethodHandle ADD = find(
            "ganymedes01.etfuturum.blocks.BlockComposter",
            "addToComposter",
            MethodType.methodType(boolean.class, World.class, int.class, int.class, int.class, ItemStack.class));

        private EtFuturum() {}

        private static MethodHandle find(String owner, String name, MethodType type) {
            try {
                return MethodHandles.publicLookup()
                    .findStatic(Class.forName(owner), name, type);
            } catch (ReflectiveOperationException withoutEtFuturum) {
                return null;
            }
        }

        static int chance(ItemStack stack) {
            if (CHANCE == null) return 0;
            try {
                return (int) CHANCE.invokeExact(stack);
            } catch (Throwable e) {
                throw new IllegalStateException("O Et Futurum não disse a chance de compostagem de " + stack, e);
            }
        }

        /** Gasta o item na composteira, com o som e a sorte que ele teria na mão do jogador. */
        static void add(World level, BlockPos pos, ItemStack stack) {
            try {
                boolean accepted = (boolean) ADD.invokeExact(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            } catch (Throwable e) {
                throw new IllegalStateException("O Et Futurum não compostou " + stack, e);
            }
        }
    }
}
