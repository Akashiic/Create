package com.akashic.modern.neoforge.capabilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

/**
 * Mostra a capacidade de itens de uma entidade do port como um inventário do 1.7.10.
 *
 * <p>
 * As duas interfaces têm contratos diferentes. Uma capacidade aceita ou entrega itens e diz quanto sobrou; um inventário
 * deixa qualquer um escrever no espaço, trocar a quantidade da pilha que ele devolveu e pôr de volta o que tirou. Aqui
 * toda escrita vira a diferença, para mais ou para menos, pedida à capacidade. O que ela não quiser receber de volta fica
 * guardado nesta vista, na frente do espaço de onde saiu, e é gravado com a entidade. Assim nada some nem se repete.
 *
 * <p>
 * Cada lado pode ter uma capacidade própria. As diferentes entre si ficam uma depois da outra na numeração dos espaços.
 */
public final class LegacyItemView {

    private static final String RETURNED = "create_layer:returned";
    private static final int[] NONE = new int[0];

    /** Uma capacidade e o número do primeiro espaço dela. */
    private record Part(IItemHandler handler, int start, int size, int[] slots) {

        static Part of(IItemHandler handler, int start) {
            int size = handler.getSlots();
            return new Part(
                handler,
                start,
                size,
                IntStream.range(start, start + size)
                    .toArray());
        }

        ItemStack get(int slot) {
            return handler.getStackInSlot(slot - start);
        }
    }

    /** Pilha entregue a quem perguntou e a quantidade que ela tinha. Ele pode mudar a pilha e chamar {@code markDirty}. */
    private static final class Lent {

        final ItemStack stack;
        int count;

        Lent(ItemStack stack) {
            this.stack = stack;
            count = stack.stackSize;
        }
    }

    private final ModernBlockEntity owner;
    private final ICapabilityInvalidationListener listener = this::forget;

    private List<Part> parts = List.of();
    /** Parte de cada lado, na ordem de {@link Direction}, e por último a de quem não diz o lado. */
    private final Part[] bySide = new Part[7];
    private World listeningTo;
    private boolean stale = true;
    private long tick;
    /** Zero enquanto não for calculado. */
    private int limit;

    private final Map<Integer, Lent> lent = new HashMap<>();
    private Map<Integer, ItemStack> returned = Map.of();
    /** De onde {@link #returned} foi lido. A entidade troca de dados quando é lida de novo. */
    private NBTTagCompound source;
    /**
     * Espaços cujo guardado acabou de sair inteiro. Até alguém olhar de novo eles contam como vazios, porque quem o tirou
     * pode ainda pôr de volta, e isso não pode mexer no que a capacidade tem atrás dele.
     */
    private final Set<Integer> emptied = new HashSet<>();
    private boolean settling;

    public LegacyItemView(ModernBlockEntity owner) {
        this.owner = owner;
    }

    private boolean forget() {
        stale = true;
        return true;
    }

    // Partes

    private void refresh() {
        World level = owner.getLevel();
        if (level == null) {
            parts = List.of();
            Arrays.fill(bySide, null);
            stale = true;
            return;
        }
        long now = level.getTotalWorldTime();
        if (!stale && now == tick) return;
        if (now != tick) {
            settle();
            lent.clear();
            emptied.clear();
        }
        if (listeningTo != level) {
            CapabilityListeners.of(level)
                .add(owner.getBlockPos(), listener);
            listeningTo = level;
        }
        List<Part> found = new ArrayList<>();
        bySide[6] = part(level, null, found);
        for (Direction side : Direction.values()) bySide[side.ordinal()] = part(level, side, found);
        parts = found;
        limit = 0;
        tick = now;
        stale = false;
    }

    private Part part(World level, Direction side, List<Part> found) {
        IItemHandler handler = Capabilities.ItemHandler.BLOCK
            .getCapability(level, owner.getBlockPos(), owner.getBlockState(), owner, side);
        if (handler == null) return null;
        int start = 0;
        for (Part part : found) {
            if (part.handler.equals(handler)) return part;
            start = part.start + part.size;
        }
        Part part = Part.of(handler, start);
        found.add(part);
        return part;
    }

    private Part owning(int slot) {
        for (Part part : parts) if (slot >= part.start && slot < part.start + part.size) return part;
        return null;
    }

    /** @param side número do lado no 1.7.10; qualquer outro número é "sem lado" */
    private Part side(int side) {
        return bySide[side >= 0 && side < 6 ? Direction.from3DDataValue(side)
            .ordinal() : 6];
    }

    // Leitura

    public int size() {
        refresh();
        if (parts.isEmpty()) return 0;
        Part last = parts.get(parts.size() - 1);
        return last.start + last.size;
    }

    public int[] slots(int side) {
        refresh();
        Part part = side(side);
        return part == null ? NONE : part.slots.clone();
    }

    /** O menor dos limites, porque o 1.7.10 pergunta um só para todos os espaços. */
    public int limit() {
        refresh();
        if (limit > 0) return limit;
        limit = 64;
        for (Part part : parts)
            for (int i = 0; i < part.size; i++) limit = Math.min(limit, part.handler.getSlotLimit(i));
        return limit = Math.max(1, limit);
    }

    /** O que está no espaço agora, sem copiar. */
    private ItemStack content(int slot) {
        if (emptied.contains(slot)) return ItemStacks.EMPTY;
        ItemStack back = returned().get(slot);
        if (back != null) return back;
        Part part = owning(slot);
        return part == null ? ItemStacks.EMPTY : part.get(slot);
    }

    private void look(int slot) {
        refresh();
        settle();
        emptied.remove(slot);
    }

    /** @return {@code null} se o espaço está vazio */
    public ItemStack get(int slot) {
        look(slot);
        ItemStack now = content(slot);
        if (now.isEmpty()) {
            lent.remove(slot);
            return null;
        }
        Lent before = lent.get(slot);
        if (before != null && ItemStacks.matches(before.stack, now)) return before.stack;
        Lent given = new Lent(now.copy());
        lent.put(slot, given);
        return given.stack;
    }

    // Escrita

    public ItemStack take(int slot, int amount) {
        look(slot);
        lent.remove(slot);
        if (amount <= 0) return null;
        ItemStack back = returned().get(slot);
        if (back != null) {
            ItemStack taken = back.split(amount);
            keep(slot, back);
            return ItemStacks.unwrap(taken);
        }
        Part part = owning(slot);
        return part == null ? null : ItemStacks.unwrap(part.handler.extractItem(slot - part.start, amount, false));
    }

    public void set(int slot, ItemStack stack) {
        refresh();
        settle();
        lent.remove(slot);
        change(slot, ItemStacks.wrap(stack));
    }

    /** Leva o espaço do que ele tem agora para {@code wanted}. */
    private void change(int slot, ItemStack wanted) {
        if (returned().containsKey(slot) || emptied.contains(slot)) {
            keep(slot, wanted.copy());
            return;
        }
        Part part = owning(slot);
        ItemStack now = content(slot);
        boolean same = !wanted.isEmpty() && !now.isEmpty() && ItemStacks.isSameItemSameComponents(now, wanted);
        int had = now.getCount();
        if (!now.isEmpty() && (!same || wanted.getCount() < had)) {
            extract(part, slot, same ? had - wanted.getCount() : had);
            if (same) return;
        }
        int more = same ? wanted.getCount() - had : wanted.getCount();
        if (more <= 0) return;
        ItemStack left = wanted.copyWithCount(more);
        if (part != null) left = part.handler.insertItem(slot - part.start, left, false);
        // Quem devolve o que acabou de tirar põe num espaço que talvez só aceite saída.
        if (!left.isEmpty() && part != null && part.handler instanceof IItemHandlerModifiable writable) {
            ItemStack there = part.get(slot);
            int together = there.getCount() + left.getCount();
            if ((there.isEmpty() || ItemStacks.isSameItemSameComponents(there, left))
                && together <= Math.min(left.getMaxStackSize(), part.handler.getSlotLimit(slot - part.start))) {
                writable.setStackInSlot(slot - part.start, left.copyWithCount(together));
                return;
            }
        }
        if (!left.isEmpty()) keep(slot, left.copy());
    }

    private static void extract(Part part, int slot, int amount) {
        while (amount > 0) {
            ItemStack out = part.handler.extractItem(slot - part.start, amount, false);
            if (out.isEmpty()) return;
            amount -= out.getCount();
        }
    }

    /** Aplica as mudanças que fizeram nas pilhas entregues. O 1.7.10 avisa delas com {@code markDirty}. */
    public void settle() {
        if (settling || lent.isEmpty()) return;
        settling = true;
        try {
            for (Map.Entry<Integer, Lent> e : List.copyOf(lent.entrySet())) {
                Lent given = e.getValue();
                int difference = given.stack.stackSize - given.count;
                if (difference == 0) continue;
                given.count = given.stack.stackSize;
                ItemStack now = content(e.getKey());
                if (!now.isEmpty() && !ItemStacks.isSameItem(now, given.stack)) {
                    // O espaço já foi ocupado por outra coisa, e o que foi somado não tem mais lugar.
                    if (difference > 0) spill(given.stack.copyWithCount(difference));
                    continue;
                }
                int count = now.getCount() + difference;
                change(
                    e.getKey(),
                    count <= 0 ? ItemStacks.EMPTY : (now.isEmpty() ? given.stack : now).copyWithCount(count));
            }
        } finally {
            settling = false;
        }
    }

    /**
     * Se o espaço aceita a pilha. Quem pergunta faz depois a própria conta de quanto cabe, então a resposta só é sim quando
     * tudo o que essa conta der for mesmo aceito.
     */
    public boolean accepts(int slot, ItemStack stack) {
        look(slot);
        return stack != null && accepts(owning(slot), slot, stack);
    }

    public boolean accepts(int slot, ItemStack stack, int side) {
        look(slot);
        Part part = side(side);
        return stack != null && part != null && part == owning(slot) && accepts(part, slot, stack);
    }

    private boolean accepts(Part part, int slot, ItemStack stack) {
        if (part == null || stack.stackSize <= 0 || returned().containsKey(slot)) return false;
        ItemStack now = part.get(slot);
        if (!now.isEmpty() && !ItemStacks.isSameItemSameComponents(now, stack)) return false;
        int room = Math.min(limit(), stack.getMaxStackSize()) - now.getCount();
        int moved = Math.min(room, stack.stackSize);
        return moved > 0 && part.handler.insertItem(slot - part.start, stack.copyWithCount(moved), true)
            .isEmpty();
    }

    public boolean gives(int slot, ItemStack stack, int side) {
        look(slot);
        Part part = side(side);
        if (stack == null || part == null || part != owning(slot)) return false;
        ItemStack back = returned().get(slot);
        if (back != null) return ItemStacks.isSameItemSameComponents(back, stack);
        int wanted = Math.min(
            Math.max(1, stack.stackSize),
            part.get(slot)
                .getCount());
        if (wanted <= 0) return false;
        ItemStack out = part.handler.extractItem(slot - part.start, wanted, true);
        return out.getCount() == wanted && ItemStacks.isSameItemSameComponents(out, stack);
    }

    // O que a capacidade não quis de volta

    private Map<Integer, ItemStack> returned() {
        NBTTagCompound data = owner.getPersistentData();
        if (data == source) return returned;
        source = data;
        returned = new TreeMap<>();
        if (data.hasKey(RETURNED, 10)) {
            NBTTagCompound saved = data.getCompoundTag(RETURNED);
            for (Object key : saved.func_150296_c()) {
                ItemStack stack = ItemStack.loadItemStackFromNBT(saved.getCompoundTag((String) key));
                if (stack != null) returned.put(Integer.valueOf((String) key), stack);
            }
        }
        return returned;
    }

    private void keep(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            returned().remove(slot);
            emptied.add(slot);
        } else {
            returned().put(slot, stack);
            emptied.remove(slot);
        }
        NBTTagCompound data = owner.getPersistentData();
        if (returned.isEmpty()) data.removeTag(RETURNED);
        else {
            NBTTagCompound saved = new NBTTagCompound();
            returned.forEach((key, kept) -> saved.setTag(key.toString(), kept.writeToNBT(new NBTTagCompound())));
            data.setTag(RETURNED, saved);
        }
        owner.setChanged();
    }

    private void spill(ItemStack stack) {
        owner.getLevel()
            .popResource(owner.getBlockPos(), stack);
    }

    /** O bloco foi tirado do mundo. */
    public void drop() {
        World level = owner.getLevel();
        if (level == null || level.isRemote) return;
        settle();
        for (ItemStack stack : List.copyOf(returned().values())) spill(stack);
        returned.clear();
        owner.getPersistentData()
            .removeTag(RETURNED);
    }
}
