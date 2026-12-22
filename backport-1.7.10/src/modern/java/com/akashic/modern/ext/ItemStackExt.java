package com.akashic.modern.ext;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.core.Flattening.FlatItem;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.core.component.TypedDataComponent;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.neoforge.capabilities.ItemCapability;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ItemTooltipContext;
import com.akashic.modern.world.item.TooltipFlag;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.EnchantmentHelper;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;
import com.akashic.modern.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.akashic.modern.world.inventory.tooltip.TooltipComponent;

/** Métodos do jogo moderno acrescentados a {@link ItemStack}. */
public interface ItemStackExt {

    /** Formato salvo em disco: o item pelo nome, para valer em qualquer mundo. */
    Codec<ItemStack> CODEC = NbtCodec.of(tag -> readOrNull((NBTTagCompound) tag), s -> s.save());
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

    /**
     * Lê o formato do port e o dos arquivos do jogo moderno. O port sempre grava {@code damage}, com o nome do 1.7.10; sem
     * ele o nome é o moderno.
     *
     * @return {@code null} se o item não existe
     */
    private static ItemStack readOrNull(NBTTagCompound tag) {
        // Itens salvos pelo próprio 1.7.10 têm o número no lugar do nome.
        if (tag.hasKey("id", 99)) return ItemStack.loadItemStackFromNBT(tag);
        String id = tag.getString("id");
        int count = tag.hasKey("count") ? tag.getInteger("count") : 1;
        Item item = tag.hasKey("damage") ? (Item) Item.itemRegistry.getObject(id) : null;
        ItemStack s = item != null ? new ItemStack(item, count, tag.getInteger("damage"))
            : ItemStacks.of(BuiltInRegistries.ITEM.get(new ResourceLocation(id)), count);
        if (s.getItem() == null) return null;
        if (tag.hasKey("tag", 10)) s.setTagCompound((NBTTagCompound) tag.getCompoundTag("tag").copy());
        if (tag.hasKey("components", 10)) s.applyComponents(
            DataComponentPatch.CODEC.parse(NbtOps.INSTANCE, tag.getCompoundTag("components"))
                .getOrThrow(message -> new IllegalArgumentException(id + ": " + message)));
        return s;
    }

    private static ItemStack read(NBTTagCompound tag) {
        return ItemStacks.wrap(readOrNull(tag));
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
        tag.setInteger("damage", stack().getItemDamage());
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

    default boolean is(Holder<Item> item) {
        return is(item.value());
    }

    default boolean is(Predicate<Holder<Item>> test) {
        return test.test(getItemHolder());
    }

    default boolean isComponentsPatchEmpty() {
        return isEmpty() || getComponentsPatch().isEmpty();
    }

    /** Encantamentos em vigor. Os guardados num livro não contam. */
    default ItemEnchantments getEnchantments() {
        return getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    default ItemEnchantments getTagEnchantments() {
        return getEnchantments();
    }

    default ItemEnchantments getAllEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup) {
        return isEmpty() ? ItemEnchantments.EMPTY
            : stack().getItem()
                .getAllEnchantments(stack(), lookup);
    }

    default int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        return isEmpty() ? 0
            : stack().getItem()
                .getEnchantmentLevel(stack(), enchantment);
    }

    /** Encanta o item. Num livro o encantamento fica guardado, para ser passado adiante. */
    default void enchant(Holder<Enchantment> enchantment, int level) {
        EnchantmentHelper.updateEnchantments(stack(), e -> e.upgrade(enchantment, level));
    }

    default boolean supportsEnchantment(Holder<Enchantment> enchantment) {
        return !isEmpty() && stack().getItem()
            .supportsEnchantment(stack(), enchantment);
    }

    default boolean isEnchantable() {
        return !isEmpty() && !isEnchanted()
            && stack().getItem()
                .isEnchantable(stack());
    }

    default boolean canPerformAction(ItemAbility ability) {
        return !isEmpty() && stack().getItem()
            .canPerformAction(stack(), ability);
    }

    default boolean doesSneakBypassUse(World level, BlockPos pos, EntityPlayer player) {
        return isEmpty() || stack().getItem()
            .doesSneakBypassUse(stack(), level, pos, player);
    }

    default FoodProperties getFoodProperties(EntityLivingBase eater) {
        return isEmpty() ? null
            : stack().getItem()
                .getFoodProperties(stack(), eater);
    }

    /** Gasta o item. Quem está no criativo não gasta, e um item que chega ao fim quebra. */
    default void hurtAndBreak(int amount, EntityLivingBase owner, EquipmentSlot slot) {
        stack().damageItem(amount, owner);
    }

    /** @param onBreak chamado se o item quebrar; {@code owner} pode ser {@code null} */
    default void hurtAndBreak(int amount, WorldServer level, EntityLivingBase owner, Consumer<Item> onBreak) {
        ItemStack stack = stack();
        if (!stack.isItemStackDamageable() || owner instanceof EntityPlayer p && p.capabilities.isCreativeMode) return;
        Item item = stack.getItem();
        if (!stack.attemptDamageItem(amount, level.rand)) return;
        stack.shrink(1);
        stack.setItemDamage(0);
        onBreak.accept(item);
    }

    /** Tira da pilha, menos para quem está no criativo. */
    default void consume(int amount, EntityLivingBase owner) {
        if (!(owner instanceof EntityPlayer p && p.capabilities.isCreativeMode)) stack().shrink(amount);
    }

    /** Conta a criação do item nas estatísticas de quem o fez. */
    default void onCraftedBy(World level, EntityPlayer player, int amount) {
        stack().onCrafting(level, player, amount);
    }

    /** Avisa a ferramenta de que ela quebrou um bloco. */
    default void mineBlock(World level, BlockState state, BlockPos pos, EntityPlayer player) {
        stack().func_150999_a(level, state.getBlock(), pos.getX(), pos.getY(), pos.getZ(), player);
    }

    default ItemStack finishUsingItem(World level, EntityLivingBase entity) {
        return isEmpty() ? stack()
            : stack().getItem()
                .finishUsingItem(stack(), level, entity);
    }

    default int getUseDuration(EntityLivingBase entity) {
        return isEmpty() ? 0
            : stack().getItem()
                .getUseDuration(stack(), entity);
    }

    /** Quantos ticks o item queima. No 1.7.10 o tempo é igual em todas as fornalhas. */
    default int getBurnTime(RecipeType<?> type) {
        return isEmpty() ? 0 : TileEntityFurnace.getItemBurnTime(stack());
    }

    default SoundEvent getEatingSound() {
        return isEmpty() ? SoundEvents.GENERIC_EAT
            : stack().getItem()
                .getEatingSound();
    }

    /** O desenho que o item põe na dica dele. Nenhum item do 1.7.10 tem um. */
    default Optional<TooltipComponent> getTooltipImage() {
        return Optional.empty();
    }

    /** Linhas da dica do item, com o que os outros mods acrescentam. */
    default List<Component> getTooltipLines(ItemTooltipContext context, EntityPlayer player, TooltipFlag flag) {
        List<Component> lines = new ArrayList<>();
        for (Object line : stack().getTooltip(player, flag.isAdvanced())) lines.add(
            Component.literal((String) line)
                .withStyle(lines.isEmpty() ? stack().getRarity().rarityColor : EnumChatFormatting.GRAY));
        return lines;
    }

    default SoundEvent getDrinkingSound() {
        return isEmpty() ? SoundEvents.GENERIC_DRINK
            : stack().getItem()
                .getDrinkingSound();
    }
}
