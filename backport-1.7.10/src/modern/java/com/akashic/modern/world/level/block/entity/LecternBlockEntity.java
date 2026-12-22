package com.akashic.modern.world.level.block.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.MenuProvider;
import com.akashic.modern.world.inventory.LecternMenu;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.component.WritableBookContent;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** O livro do atril e a página em que ele está, que é a mesma para todos os leitores. */
public class LecternBlockEntity extends ModernBlockEntity implements MenuProvider {

    private ItemStack book = ItemStacks.EMPTY;
    private int page;
    private int pageCount;

    /** O livro como inventário de um espaço, só para o menu: funis não o alcançam. */
    private final IInventory bookAccess = new BookAccess();
    private final LecternMenu.PageAccess pageAccess = new LecternMenu.PageAccess() {

        @Override
        public int get() {
            return page;
        }

        @Override
        public void set(int value) {
            setPage(value);
        }
    };

    public LecternBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.LECTERN, pos, state);
    }

    public ItemStack getBook() {
        return book;
    }

    public boolean hasBook() {
        return isBook(book);
    }

    private static boolean isBook(ItemStack stack) {
        return stack.is(Items.writable_book) || stack.is(Items.written_book);
    }

    public void setBook(ItemStack stack) {
        setBook(stack, null);
    }

    /** @param player quem pôs o livro, ou {@code null} */
    public void setBook(ItemStack stack, EntityPlayer player) {
        book = stack;
        page = 0;
        pageCount = countPages(book);
        setChanged();
    }

    private static int countPages(ItemStack stack) {
        WrittenBookContent written = stack.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) return written.pages()
            .size();
        WritableBookContent draft = stack.get(DataComponents.WRITABLE_BOOK_CONTENT);
        return draft == null ? 0
            : draft.pages()
                .size();
    }

    private void onBookRemoved() {
        page = 0;
        pageCount = 0;
        LecternBlock.resetBookState(null, level, getBlockPos(), getBlockState(), false);
    }

    private int clampPage(int value) {
        return Math.max(0, Math.min(value, pageCount - 1));
    }

    public int getPage() {
        return page;
    }

    void setPage(int value) {
        int turned = clampPage(value);
        if (turned == page) return;
        page = turned;
        setChanged();
        LecternBlock.signalPageChange(level, getBlockPos(), getBlockState());
    }

    /** De 1, na primeira página, a 15, na última. */
    public int getRedstoneSignal() {
        float read = pageCount > 1 ? page / (pageCount - 1F) : 1;
        return (int) Math.floor(read * 14) + (hasBook() ? 1 : 0);
    }

    public void clearContent() {
        setBook(ItemStacks.EMPTY);
    }

    @Override
    protected void loadAdditional(NBTTagCompound tag) {
        super.loadAdditional(tag);
        book = tag.hasKey("Book", 10) ? ItemStacks.parseOptional(tag.getCompoundTag("Book")) : ItemStacks.EMPTY;
        pageCount = countPages(book);
        page = clampPage(tag.getInteger("Page"));
    }

    @Override
    protected void saveAdditional(NBTTagCompound tag) {
        super.saveAdditional(tag);
        if (book.isEmpty()) return;
        tag.setTag("Book", book.saveOptional());
        tag.setInteger("Page", page);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.lectern");
    }

    @Override
    public Container createMenu(int id, InventoryPlayer inventory, EntityPlayer player) {
        return new LecternMenu(id, bookAccess, pageAccess);
    }

    private final class BookAccess implements IInventory {

        @Override
        public int getSizeInventory() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? ItemStacks.unwrap(book) : null;
        }

        @Override
        public ItemStack decrStackSize(int slot, int amount) {
            if (slot != 0 || book.isEmpty()) return null;
            ItemStack taken = book.split(amount);
            if (book.isEmpty()) {
                book = ItemStacks.EMPTY;
                onBookRemoved();
            }
            return taken;
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int slot) {
            if (slot != 0 || book.isEmpty()) return null;
            ItemStack taken = book;
            book = ItemStacks.EMPTY;
            onBookRemoved();
            return taken;
        }

        /** O livro entra pelo bloco, e nunca pelo menu. */
        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {}

        @Override
        public String getInventoryName() {
            return "container.lectern";
        }

        @Override
        public boolean hasCustomInventoryName() {
            return false;
        }

        @Override
        public int getInventoryStackLimit() {
            return 1;
        }

        @Override
        public void markDirty() {
            setChanged();
        }

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            BlockPos pos = getBlockPos();
            return level.getBlockEntity(pos) == LecternBlockEntity.this
                && player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64
                && hasBook();
        }

        @Override
        public void openInventory() {}

        @Override
        public void closeInventory() {}

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            return false;
        }
    }
}
