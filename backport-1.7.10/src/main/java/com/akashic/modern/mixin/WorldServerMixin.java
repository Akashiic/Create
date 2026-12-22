package com.akashic.modern.mixin;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.RandomTicks;
import com.akashic.modern.world.ticks.LevelTicks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Marca os tiques aleatórios, que no 1.7.10 chegam ao bloco pelo mesmo método dos agendados. */
@Mixin(WorldServer.class)
public abstract class WorldServerMixin implements LevelTicks.ScheduledTicks {

    @Shadow
    private Set pendingTickListEntriesHashSet;

    @Shadow
    private TreeSet pendingTickListEntriesTreeSet;

    @Override
    public boolean modern$isScheduled(int x, int y, int z, Block block) {
        return pendingTickListEntriesHashSet.contains(new NextTickListEntry(x, y, z, block));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void modern$cancel(Predicate<NextTickListEntry> which) {
        // As duas coleções têm de continuar com o mesmo conteúdo: o jogo quebra se uma perder algo que a outra tem.
        pendingTickListEntriesTreeSet.removeIf(which);
        pendingTickListEntriesHashSet.removeIf(which);
    }

    @WrapOperation(
        method = "func_147456_g",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;updateTick(Lnet/minecraft/world/World;IIILjava/util/Random;)V"))
    private void create$randomTick(Block block, World level, int x, int y, int z, Random random,
        Operation<Void> original) {
        if (!(block instanceof ModernBlock)) {
            original.call(block, level, x, y, z, random);
            return;
        }
        RandomTicks.set(true);
        try {
            original.call(block, level, x, y, z, random);
        } finally {
            RandomTicks.set(false);
        }
    }
}
