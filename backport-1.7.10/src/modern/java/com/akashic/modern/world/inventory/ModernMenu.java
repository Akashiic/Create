package com.akashic.modern.world.inventory;

import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/**
 * Menu com os métodos do jogo moderno. Como em {@link Slot}, os do 1.7.10 repassam aos modernos, que quem herda
 * sobrescreve.
 */
public abstract class ModernMenu extends Container {

    /** Fora de qualquer espaço, como no jogo. */
    public static final int SLOT_CLICKED_OUTSIDE = -999;

    public final int containerId;
    @SuppressWarnings("unchecked")
    public final List<Slot> slots = inventorySlots;

    private final MenuType<?> menuType;
    private EntityPlayer viewer;
    private ItemStack clickResult;

    protected ModernMenu(MenuType<?> menuType, int containerId) {
        this.menuType = menuType;
        this.containerId = containerId;
        windowId = containerId;
    }

    public MenuType<?> getType() {
        if (menuType == null) throw new UnsupportedOperationException("Este menu não abre pela rede");
        return menuType;
    }

    /** Quem está com o menu aberto. O jogo moderno guarda no menu o item que está no cursor; o 1.7.10, no jogador. */
    void setViewer(EntityPlayer player) {
        viewer = player;
    }

    protected Slot addSlot(Slot slot) {
        slot.index = slots.size();
        addSlotToContainer(slot);
        return slot;
    }

    @Override
    public Slot getSlot(int index) {
        return slots.get(index);
    }

    public boolean isValidSlotIndex(int index) {
        return index == -1 || index == SLOT_CLICKED_OUTSIDE || index < slots.size();
    }

    // O item no cursor

    public ItemStack getCarried() {
        return viewer == null ? ItemStacks.EMPTY : ItemStacks.wrap(viewer.inventory.getItemStack());
    }

    public void setCarried(ItemStack stack) {
        if (viewer != null) viewer.inventory.setItemStack(ItemStacks.unwrap(stack));
    }

    // O que quem herda define

    /** Tira a pilha do espaço com Shift. Devolve o que havia, ou {@link ItemStacks#EMPTY} se nada se moveu. */
    public abstract ItemStack quickMoveStack(EntityPlayer player, int index);

    public abstract boolean stillValid(EntityPlayer player);

    public void clicked(int slotId, int button, ClickType type, EntityPlayer player) {
        clickResult = super.slotClick(slotId, button, type.ordinal(), player);
    }

    public void removed(EntityPlayer player) {
        super.onContainerClosed(player);
    }

    public void broadcastChanges() {
        super.detectAndSendChanges();
    }

    public void broadcastFullState() {
        broadcastChanges();
    }

    public void slotsChanged(IInventory container) {
        super.onCraftMatrixChanged(container);
    }

    public boolean clickMenuButton(EntityPlayer player, int id) {
        return false;
    }

    /** Se o clique duplo pode juntar ao cursor o que há em {@code slot}. */
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return true;
    }

    public boolean canDragTo(Slot slot) {
        return true;
    }

    /** No cliente, quando chega do servidor o conteúdo de todos os espaços. O item do cursor o 1.7.10 manda à parte. */
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        for (int i = 0; i < items.size(); i++) getSlot(i).set(items.get(i));
    }

    @Override
    public void putStacksInSlots(ItemStack[] stacks) {
        initializeContents(
            0,
            Arrays.stream(stacks)
                .map(ItemStacks::wrap)
                .toList(),
            getCarried());
    }

    /** No cliente, quando chega do servidor o conteúdo de um espaço. */
    public void setItem(int slotId, int stateId, ItemStack stack) {
        getSlot(slotId).set(stack);
    }

    /**
     * Distribui a pilha pelos espaços de {@code start} até antes de {@code end}: primeiro completa as iguais, depois
     * usa o primeiro vazio que aceite. {@code stack} fica com o que sobrar.
     *
     * @return verdadeiro se algo se moveu
     */
    protected boolean moveItemStackTo(ItemStack stack, int start, int end, boolean reverse) {
        boolean moved = false;
        int step = reverse ? -1 : 1, first = reverse ? end - 1 : start;
        if (stack.isStackable())
            for (int i = first; i >= start && i < end && !stack.isEmpty(); i += step) moved |= merge(stack, getSlot(i));
        for (int i = first; i >= start && i < end && !stack.isEmpty(); i += step) {
            Slot slot = getSlot(i);
            if (slot.hasItem() || !slot.mayPlace(stack)) continue;
            slot.setByPlayer(stack.split(Math.min(stack.getCount(), slot.getMaxStackSize(stack))));
            slot.setChanged();
            return true;
        }
        return moved;
    }

    private static boolean merge(ItemStack stack, Slot slot) {
        ItemStack here = slot.getItem();
        if (here.isEmpty() || !ItemStacks.isSameItemSameComponents(stack, here)) return false;
        int amount = Math.min(stack.getCount(), slot.getMaxStackSize(here) - here.getCount());
        if (amount <= 0) return false;
        stack.shrink(amount);
        here.grow(amount);
        slot.setChanged();
        return true;
    }

    // Daqui para baixo, os nomes que o 1.7.10 chama.

    @Override
    public final ItemStack slotClick(int slotId, int button, int mode, EntityPlayer player) {
        viewer = player;
        clickResult = null;
        ClickType type = ClickType.byMode(mode);
        if (type != null) clicked(slotId, button, type, player);
        return clickResult;
    }

    @Override
    public final ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return ItemStacks.unwrap(quickMoveStack(player, index));
    }

    @Override
    public final boolean canInteractWith(EntityPlayer player) {
        return stillValid(player);
    }

    @Override
    public final void onContainerClosed(EntityPlayer player) {
        viewer = player;
        removed(player);
    }

    @Override
    public final void detectAndSendChanges() {
        broadcastChanges();
    }

    @Override
    public final void onCraftMatrixChanged(IInventory container) {
        slotsChanged(container);
    }

    @Override
    public final boolean enchantItem(EntityPlayer player, int id) {
        return clickMenuButton(player, id);
    }

    @Override
    public final boolean func_94530_a(ItemStack stack, net.minecraft.inventory.Slot slot) {
        return canTakeItemForPickAll(ItemStacks.wrap(stack), (Slot) slot);
    }

    @Override
    public final boolean canDragIntoSlot(net.minecraft.inventory.Slot slot) {
        return canDragTo((Slot) slot);
    }

    @Override
    public final void putStackInSlot(int index, ItemStack stack) {
        setItem(index, 0, ItemStacks.wrap(stack));
    }
}
