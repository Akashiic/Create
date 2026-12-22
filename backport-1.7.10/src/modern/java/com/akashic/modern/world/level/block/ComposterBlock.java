package com.akashic.modern.world.level.block;

import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.EtFuturum;
import com.akashic.modern.world.WorldlyContainerHolder;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Composteira do Et Futurum. O inventário que ele tem para os funis muda o bloco só de alguém perguntar se um item cabe,
 * o que estragaria as simulações do Create, por isso o daqui é outro.
 */
public interface ComposterBlock extends WorldlyContainerHolder {

    int FULL = 7;
    int READY = 8;

    /** Chance, de 0 a 1, de o item subir o nível. */
    static float getValue(ItemStack stack) {
        return EtFuturum.compostChance(stack) / 100F;
    }

    @Override
    default ISidedInventory getContainer(BlockState state, World level, BlockPos pos) {
        int filled = state.getMeta();
        if (filled == READY) return new Output(level, pos);
        return filled < FULL ? new Input(level, pos) : new Closed(0);
    }

    /** Composteira cheia que ainda não terminou: não recebe nem entrega nada. */
    class Closed extends InventoryBasic implements ISidedInventory {

        private static final int[] NONE = {};
        private static final int[] ONE = { 0 };

        Closed(int size) {
            super("composter", false, size);
        }

        /** Lado por onde os itens passam, ou -1. */
        int side() {
            return -1;
        }

        @Override
        public int[] getAccessibleSlotsFromSide(int side) {
            return side == side() ? ONE : NONE;
        }

        @Override
        public boolean canInsertItem(int slot, ItemStack stack, int side) {
            return false;
        }

        @Override
        public boolean canExtractItem(int slot, ItemStack stack, int side) {
            return false;
        }

        @Override
        public int getInventoryStackLimit() {
            return 1;
        }
    }

    class Input extends Closed {

        private final World level;
        private final BlockPos pos;
        private boolean used;

        Input(World level, BlockPos pos) {
            super(1);
            this.level = level;
            this.pos = pos;
        }

        @Override
        int side() {
            return 1;
        }

        @Override
        public boolean canInsertItem(int slot, ItemStack stack, int side) {
            return !used && side == side() && getValue(stack) > 0;
        }

        @Override
        public void markDirty() {
            ItemStack stack = getStackInSlot(0);
            if (stack == null || used) return;
            used = true;
            EtFuturum.addToComposter(level, pos, stack);
            setInventorySlotContents(0, null);
        }
    }

    class Output extends Closed {

        private final World level;
        private final BlockPos pos;
        private boolean used;

        Output(World level, BlockPos pos) {
            super(1);
            setInventorySlotContents(0, new ItemStack(Items.dye, 1, 15));
            this.level = level;
            this.pos = pos;
        }

        @Override
        int side() {
            return 0;
        }

        @Override
        public boolean canExtractItem(int slot, ItemStack stack, int side) {
            return !used && side == side();
        }

        @Override
        public void markDirty() {
            // Também é chamado quando o construtor põe o item.
            if (level == null || used) return;
            used = true;
            level.setBlockMetadataWithNotify(pos.getX(), pos.getY(), pos.getZ(), 0, 3);
        }
    }
}
