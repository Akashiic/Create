package com.akashic.modern.world.level.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;

/**
 * A composteira vista como inventário: recebe um item por vez por cima e dá o adubo por baixo. O inventário do Et Futurum
 * não serve, porque nele só perguntar se o item cabe já o gasta, e o Create sempre pergunta antes.
 */
final class ComposterInventory implements ISidedInventory {

    private static final int FULL = 7, READY = 8;
    private static final int[] ONE = { 0 }, NONE = {};

    private final ComposterBlock composter;
    private final World level;
    private final BlockPos pos;
    /** Uma composteira aceita ou entrega uma coisa só por inventário pedido. */
    private boolean used;

    ComposterInventory(ComposterBlock composter, World level, BlockPos pos) {
        this.composter = composter;
        this.level = level;
        this.pos = pos;
    }

    private int fill() {
        return level.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        Direction face = Direction.from3DDataValue(side);
        boolean open = face == Direction.UP && fill() < FULL || face == Direction.DOWN && fill() == READY;
        return open ? ONE : NONE;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return !used && side == Direction.UP.get3DDataValue() && isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return !used && side == Direction.DOWN.get3DDataValue() && fill() == READY;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return fill() < FULL && ComposterBlock.getValue(stack) > 0;
    }

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (used || fill() != READY) return null;
        return ((IInventory) composter.getFakeTileEntity(level, pos.getX(), pos.getY(), pos.getZ())).getStackInSlot(0);
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack ready = amount > 0 ? getStackInSlot(slot) : null;
        if (ready == null) return null;
        used = true;
        level.setBlockMetadataWithNotify(pos.getX(), pos.getY(), pos.getZ(), 0, 3);
        level.playSoundEffect(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            "minecraft_1.21.10:block.composter.empty",
            1,
            1);
        return ready;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (used || stack == null || !isItemValidForSlot(slot, stack)) return;
        used = true;
        ComposterBlock.EtFuturum.add(level, pos, stack);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public String getInventoryName() {
        return "composter";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    /** O que muda já foi para o bloco. */
    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return false;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}
}
