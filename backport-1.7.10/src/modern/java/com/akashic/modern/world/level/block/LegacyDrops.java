package com.akashic.modern.world.level.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.ForgeEventFactory;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** O que solta um bloco que não é do port, com fortuna, toque de seda e os eventos do Forge. */
final class LegacyDrops {

    private LegacyDrops() {}

    static List<ItemStack> get(BlockState state, WorldServer level, BlockPos pos, Entity entity, ItemStack tool) {
        Block block = state.getBlock();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        int meta = state.getMeta();
        EntityPlayer player = entity instanceof EntityPlayer p ? p : null;
        boolean silk = !tool.isEmpty()
            && EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, tool) > 0
            && block.canSilkHarvest(level, player, x, y, z, meta);
        int fortune = tool.isEmpty() ? 0 : EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, tool);
        ArrayList<ItemStack> drops;
        if (silk) {
            drops = new ArrayList<>();
            Item item = Item.getItemFromBlock(block);
            if (item != null) drops.add(new ItemStack(item, 1, item.getHasSubtypes() ? meta : 0));
        } else drops = block.getDrops(level, x, y, z, meta, fortune);
        float chance = ForgeEventFactory.fireBlockHarvesting(drops, level, block, x, y, z, meta, fortune, 1, silk, player);
        drops.removeIf(s -> s == null || s.getItem() == null || chance < 1 && level.rand.nextFloat() > chance);
        return drops;
    }
}
