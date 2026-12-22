package com.akashic.modern.core.dispenser;

import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

import com.akashic.modern.core.Direction;

/** Comportamento de ejetor com os métodos do jogo moderno. Sem nada sobrescrito, solta o item no chão. */
public class DefaultDispenseItemBehavior extends BehaviorDefaultDispenseItem {

    /** Se é o comportamento de um item sem nenhum especial. */
    public static boolean isPlain(IBehaviorDispenseItem behavior) {
        return behavior.getClass() == BehaviorDefaultDispenseItem.class
            || behavior.getClass() == DefaultDispenseItemBehavior.class;
    }

    /** @return o que fica no lugar da pilha */
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        return super.dispenseStack(source, stack);
    }

    protected void playSound(BlockSource source) {
        super.playDispenseSound(source);
    }

    protected void playAnimation(BlockSource source, Direction direction) {
        super.spawnDispenseParticles(source, EnumFacing.getFront(direction.get3DDataValue()));
    }

    @Override
    protected final ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
        return execute(BlockSource.of(source), stack);
    }

    @Override
    protected final void playDispenseSound(IBlockSource source) {
        playSound(BlockSource.of(source));
    }

    @Override
    protected final void spawnDispenseParticles(IBlockSource source, EnumFacing facing) {
        playAnimation(BlockSource.of(source), Direction.from3DDataValue(facing.ordinal()));
    }
}
