package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/** Leitura no atril. O único espaço é o do livro, e o cliente não o mostra: só lê as páginas dele. */
public class LecternMenu extends ModernMenu {

    public static final int BUTTON_PREV_PAGE = 1;
    public static final int BUTTON_NEXT_PAGE = 2;
    public static final int BUTTON_TAKE_BOOK = 3;
    /** Daqui para cima, o botão vai direto à página. */
    public static final int BUTTON_PAGE_JUMP_RANGE_START = 100;

    /** A página aberta. Do lado do cliente é uma cópia. */
    public interface PageAccess {

        int get();

        void set(int page);

        static PageAccess local() {
            return new PageAccess() {

                private int page;

                @Override
                public int get() {
                    return page;
                }

                @Override
                public void set(int value) {
                    page = value;
                }
            };
        }
    }

    private final IInventory lectern;
    private final PageAccess page;
    private int sentPage = -1;

    public LecternMenu(int id) {
        this(id, new InventoryBasic("", true, 1), PageAccess.local());
    }

    public LecternMenu(int id, IInventory lectern, PageAccess page) {
        super(MenuType.LECTERN, id);
        this.lectern = lectern;
        this.page = page;
        addSlot(new Slot(lectern, 0, 0, 0));
    }

    @Override
    public boolean clickMenuButton(EntityPlayer player, int id) {
        // O número viaja num byte, então do cliente os altos chegam negativos.
        int button = id & 255;
        if (button >= BUTTON_PAGE_JUMP_RANGE_START) {
            page.set(button - BUTTON_PAGE_JUMP_RANGE_START);
            broadcastChanges();
            return true;
        }
        switch (button) {
            case BUTTON_PREV_PAGE -> page.set(page.get() - 1);
            case BUTTON_NEXT_PAGE -> page.set(page.get() + 1);
            case BUTTON_TAKE_BOOK -> {
                if (!player.mayBuild()) return false;
                ItemStack book = ItemStacks.wrap(lectern.getStackInSlotOnClosing(0));
                lectern.markDirty();
                if (!book.isEmpty() && !player.inventory.addItemStackToInventory(book))
                    player.dropPlayerItemWithRandomChoice(book, false);
            }
            default -> {
                return false;
            }
        }
        broadcastChanges();
        return true;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        int now = page.get();
        if (now == sentPage) return;
        for (Object listener : crafters) ((ICrafting) listener).sendProgressBarUpdate(this, 0, now);
        sentPage = now;
    }

    @Override
    public void updateProgressBar(int id, int value) {
        if (id == 0) page.set(value);
    }

    @Override
    public ItemStack quickMoveStack(EntityPlayer player, int index) {
        return ItemStacks.EMPTY;
    }

    @Override
    public boolean stillValid(EntityPlayer player) {
        return lectern.isUseableByPlayer(player);
    }

    public ItemStack getBook() {
        return ItemStacks.wrap(lectern.getStackInSlot(0));
    }

    public int getPage() {
        return page.get();
    }
}
