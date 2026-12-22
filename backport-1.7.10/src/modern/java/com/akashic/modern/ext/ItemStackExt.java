package com.akashic.modern.ext;

import com.akashic.modern.core.HolderLookup;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.item.ItemStacks;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.core.Flattening.FlatItem;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.core.component.TypedDataComponent;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.neoforge.capabilities.ItemCapability;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Métodos do jogo moderno acrescentados a {@link ItemStack}. */
public interface ItemStackExt {

    /** Formato salvo em disco: o item pelo nome, para valer em qualquer mundo. */
    Codec<ItemStack> CODEC = NbtCodec.of(tag -> ItemStackExt.read((NBTTagCompound) tag), s -> s.save());
    Codec<ItemStack> SINGLE_ITEM_CODEC = CODEC.validate(
        s -> s.getCount() == 1 ? DataResult.success(s) : DataResult.error(() -> "Deve ter um item só, tem " + s.getCount()));
    Codec<ItemStack> OPTIONAL_CODEC = NbtCodec
        .of(tag -> parseOptional((NBTTagCompound) tag), s -> (NBTTagCompound) s.saveOptional());
    StreamCodec<RegistryFriendlyByteBuf, ItemStack> OPTIONAL_STREAM_CODEC = StreamCodec
        .of(ItemStackExt::write, ItemStackExt::read);
    StreamCodec<RegistryFriendlyByteBuf, ItemStack> STREAM_CODEC = StreamCodec.of((buffer, s) -> {
        if (s.isEmpty()) throw new IllegalArgumentException("Item vazio não pode ser enviado aqui");
        write(buffer, s);
    }, ItemStackExt::read);
    StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC = OPTIONAL_STREAM_CODEC
        .apply(ByteBufCodecs.list());
    StreamCodec<RegistryFriendlyByteBuf, List<ItemStack>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    private static void write(RegistryFriendlyByteBuf buffer, ItemStack s) {
        buffer.writeVarInt(s.getCount());
        if (s.isEmpty()) return;
        buffer.writeVarInt(Item.getIdFromItem(s.getItem()));
        buffer.writeVarInt(s.getItemDamage());
        buffer.writeNbt(s.getTagCompound());
    }

    private static ItemStack read(RegistryFriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count <= 0) return ItemStacks.EMPTY;
        ItemStack s = new ItemStack(Item.getItemById(buffer.readVarInt()), count, buffer.readVarInt());
        s.setTagCompound(buffer.readNbt());
        return s;
    }

    private static ItemStack read(NBTTagCompound tag) {
        // Itens salvos pelo próprio 1.7.10 têm o número no lugar do nome.
        if (tag.hasKey("id", 99)) return ItemStacks.wrap(ItemStack.loadItemStackFromNBT(tag));
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(tag.getString("id")));
        if (item == null) return ItemStacks.EMPTY;
        ItemStack s = new ItemStack(item, tag.hasKey("count") ? tag.getInteger("count") : 1, tag.getInteger("damage"));
        if (tag.hasKey("tag", 10)) s.setTagCompound((NBTTagCompound) tag.getCompoundTag("tag").copy());
        return s;
    }

    static ItemStack parseOptional(NBTTagCompound tag) {
        return tag.hasNoTags() ? ItemStacks.EMPTY : read(tag);
    }

    static Optional<ItemStack> parse(NBTBase tag) {
        ItemStack s = tag instanceof NBTTagCompound c ? parseOptional(c) : ItemStacks.EMPTY;
        return s.isEmpty() ? Optional.empty() : Optional.of(s);
    }

    default NBTTagCompound save() {
        if (isEmpty()) throw new IllegalStateException("Item vazio não pode ser salvo");
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("id", Item.itemRegistry.getNameForObject(stack().getItem()));
        tag.setInteger("count", getCount());
        if (stack().getItemDamage() != 0) tag.setInteger("damage", stack().getItemDamage());
        if (stack().hasTagCompound()) tag.setTag("tag", stack().getTagCompound().copy());
        return tag;
    }

    /** Igual a {@link #saveOptional()}; no 1.7.10 gravar um item não depende dos registros do mundo. */
    default NBTBase saveOptional(HolderLookup.Provider registries) {
        return saveOptional();
    }

    default NBTBase save(HolderLookup.Provider registries) {
        return save();
    }

    default NBTBase saveOptional() {
        return isEmpty() ? new NBTTagCompound() : save();
    }

    default <T> T get(DataComponentType<? extends T> type) {
        return ItemComponents.get(stack(), type);
    }

    default <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        T value = get(type);
        return value == null ? fallback : value;
    }

    default boolean has(DataComponentType<?> type) {
        return get(type) != null;
    }

    default <T> T set(DataComponentType<? super T> type, T value) {
        return ItemComponents.set(stack(), type, value);
    }

    default <T> T remove(DataComponentType<? extends T> type) {
        T old = get(type);
        ItemComponents.set(stack(), type, null);
        return old;
    }

    default <T> T update(DataComponentType<T> type, T fallback, UnaryOperator<T> change) {
        return set(type, change.apply(getOrDefault(type, fallback)));
    }

    default DataComponentMap getComponents() {
        return ItemComponents.all(stack());
    }

    default DataComponentPatch getComponentsPatch() {
        return ItemComponents.patch(stack());
    }

    default void applyComponents(DataComponentPatch patch) {
        ItemComponents.apply(stack(), patch);
    }

    default void applyComponents(DataComponentMap values) {
        for (TypedDataComponent<?> c : values) applyOne(c);
    }

    private <T> void applyOne(TypedDataComponent<T> c) {
        set(c.type(), c.value());
    }

    default Component getHoverName() {
        return isEmpty() ? Component.empty() : Component.literal(stack().getDisplayName());
    }

    default int getDamageValue() {
        return stack().getItemDamage();
    }

    default void setDamageValue(int damage) {
        stack().setItemDamage(damage);
    }

    default boolean isDamageableItem() {
        return stack().isItemStackDamageable();
    }

    default boolean isDamaged() {
        return stack().isItemDamaged();
    }

    default boolean isEnchanted() {
        return stack().isItemEnchanted();
    }

    default boolean hasFoil() {
        return stack().hasEffect(0);
    }

    default String getDescriptionId() {
        return stack().getUnlocalizedName();
    }

    default ItemStack getCraftingRemainingItem() {
        Item item = stack().getItem();
        return item == null ? ItemStacks.EMPTY : ItemStacks.wrap(item.getContainerItem(stack()));
    }

    default boolean hasCraftingRemainingItem() {
        return stack().getItem() != null && stack().getItem().hasContainerItem(stack());
    }

    default Holder<Item> getItemHolder() {
        return BuiltInRegistries.ITEM.wrapAsHolder(stack().getItem());
    }

    default Stream<TagKey<Item>> getTags() {
        return isEmpty() ? Stream.empty() : TagManager.tagsOf(stack().getItem(), stack().getItemDamage());
    }

    default void limitSize(int max) {
        if (getCount() > max) setCount(max);
    }

    private ItemStack stack() {
        return (ItemStack) (Object) this;
    }

    default boolean isEmpty() {
        return stack().getItem() == null || stack().stackSize <= 0;
    }

    default int getCount() {
        return isEmpty() ? 0 : stack().stackSize;
    }

    default void setCount(int count) {
        stack().stackSize = count;
    }

    default void grow(int amount) {
        stack().stackSize += amount;
    }

    default void shrink(int amount) {
        stack().stackSize -= amount;
    }

    default ItemStack split(int amount) {
        int taken = Math.min(amount, getCount());
        ItemStack result = copyWithCount(taken);
        shrink(taken);
        return result;
    }

    default ItemStack copyWithCount(int count) {
        if (isEmpty() || count <= 0) return ItemStacks.EMPTY;
        ItemStack copy = stack().copy();
        copy.stackSize = count;
        return copy;
    }

    default boolean is(Item item) {
        return item instanceof FlatItem flat ? flat.matches(stack()) : stack().getItem() == item;
    }

    default boolean is(TagKey<Item> tag) {
        return !isEmpty() && TagManager.contains(tag, stack().getItem(), stack().getItemDamage());
    }

    default boolean is(Block block) {
        if (block instanceof FlatBlock) return is(block.asItem());
        return !isEmpty() && Block.getBlockFromItem(stack().getItem()) == block && stack().getItem() != null;
    }

    /** @return {@code null} se o item não oferece a capacidade */
    default <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
        return capability.getCapability(stack(), context);
    }

    default <T> T getCapability(ItemCapability<T, Void> capability) {
        return getCapability(capability, null);
    }
}
