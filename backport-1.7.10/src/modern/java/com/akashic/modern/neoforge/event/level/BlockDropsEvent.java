package com.akashic.modern.neoforge.event.level;

import java.util.List;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.state.BlockState;

/** Um bloco quebrado vai soltar itens e experiência. Cancelar impede os dois. */
public class BlockDropsEvent extends BlockEvent implements ICancellableEvent {

    @Nullable
    private final TileEntity blockEntity;
    private final List<EntityItem> drops;
    @Nullable
    private final Entity breaker;
    private final ItemStack tool;
    private int experience;

    public BlockDropsEvent(WorldServer level, BlockPos pos, BlockState state, @Nullable TileEntity blockEntity,
        List<EntityItem> drops, @Nullable Entity breaker, ItemStack tool) {
        super(level, pos, state);
        this.blockEntity = blockEntity;
        this.drops = drops;
        this.breaker = breaker;
        this.tool = tool;
        ItemStack used = ItemStacks.unwrap(tool);
        // Toque de seda não dá experiência; no 1.7.10 quem confere isso é quem quebra o bloco.
        if (EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, used) == 0) {
            int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, used);
            experience = state.getBlock()
                .getExpDrop(level, state.getMeta(), fortune);
        }
    }

    /** As entidades que vão aparecer. A lista pode ser mudada. */
    public List<EntityItem> getDrops() {
        return drops;
    }

    @Nullable
    public TileEntity getBlockEntity() {
        return blockEntity;
    }

    @Nullable
    public Entity getBreaker() {
        return breaker;
    }

    public ItemStack getTool() {
        return tool;
    }

    @Override
    public WorldServer getLevel() {
        return (WorldServer) super.getLevel();
    }

    public int getDroppedExperience() {
        return experience;
    }

    public void setDroppedExperience(int experience) {
        if (experience < 0) throw new IllegalArgumentException("A experiência não pode ser negativa: " + experience);
        this.experience = experience;
    }
}
