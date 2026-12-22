package com.akashic.modern.world.item.alchemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.ItemStacks;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** O que há numa garrafa de poção, ou no fluido que saiu dela. */
public record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor,
    List<PotionEffect> customEffects) {

    public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());

    private static final ResourceKey<Registry<net.minecraft.potion.Potion>> MOB_EFFECT = ResourceKey
        .createRegistryKey(new ResourceLocation("mob_effect"));

    /** Efeito pelo nome moderno; os de outros mods, que podem não ter um, vão pelo número deles. */
    private static final Codec<Integer> EFFECT_ID = Codec.either(Codec.INT, ResourceLocation.CODEC)
        .comapFlatMap(PotionContents::effectId, PotionContents::effectName);

    private static final Codec<PotionEffect> EFFECT_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            EFFECT_ID.fieldOf("id")
                .forGetter(PotionEffect::getPotionID),
            Codec.INT.optionalFieldOf("duration", 0)
                .forGetter(PotionEffect::getDuration),
            Codec.INT.optionalFieldOf("amplifier", 0)
                .forGetter(PotionEffect::getAmplifier),
            Codec.BOOL.optionalFieldOf("ambient", false)
                .forGetter(PotionEffect::getIsAmbient))
            .apply(i, PotionEffect::new));

    private static final Codec<PotionContents> FULL_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            BuiltInRegistries.POTION.holderByNameCodec()
                .optionalFieldOf("potion")
                .forGetter(PotionContents::potion),
            Codec.INT.optionalFieldOf("custom_color")
                .forGetter(PotionContents::customColor),
            EFFECT_CODEC.listOf()
                .optionalFieldOf("custom_effects", List.of())
                .forGetter(PotionContents::customEffects))
            .apply(i, PotionContents::new));

    /** Aceita também só o nome da poção no lugar do objeto. */
    public static final Codec<PotionContents> CODEC = Codec
        .withAlternative(FULL_CODEC, BuiltInRegistries.POTION.holderByNameCodec(), PotionContents::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, PotionContents> STREAM_CODEC = StreamCodec
        .of(PotionContents::write, PotionContents::read);

    static {
        Potions.bootstrap();
    }

    public PotionContents {
        customEffects = List.copyOf(customEffects);
    }

    public PotionContents(Holder<Potion> potion) {
        this(Optional.of(potion), Optional.empty(), List.of());
    }

    private static DataResult<Integer> effectId(Either<Integer, ResourceLocation> value) {
        int id = value.map(
            number -> number,
            name -> Optional.ofNullable(
                BuiltInRegistries.get(MOB_EFFECT)
                    .get(name))
                .map(p -> p.id)
                .orElse(-1));
        net.minecraft.potion.Potion[] all = net.minecraft.potion.Potion.potionTypes;
        return id >= 0 && id < all.length && all[id] != null ? DataResult.success(id)
            : DataResult.error(() -> "Efeito desconhecido: " + value.map(Object::toString, Object::toString));
    }

    private static Either<Integer, ResourceLocation> effectName(int id) {
        ResourceLocation name = BuiltInRegistries.get(MOB_EFFECT)
            .getKey(net.minecraft.potion.Potion.potionTypes[id]);
        return name == null ? Either.left(id) : Either.right(name);
    }

    private static void write(RegistryFriendlyByteBuf buffer, PotionContents value) {
        buffer.writeBoolean(value.potion.isPresent());
        value.potion.ifPresent(
            p -> ResourceLocation.STREAM_CODEC.encode(buffer, BuiltInRegistries.POTION.getKey(p.value())));
        buffer.writeBoolean(value.customColor.isPresent());
        value.customColor.ifPresent(buffer::writeInt);
        NBTTagList effects = new NBTTagList();
        for (PotionEffect e : value.customEffects)
            effects.appendTag(e.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("effects", effects);
        FriendlyByteBuf.writeNbt(buffer, tag);
    }

    private static PotionContents read(RegistryFriendlyByteBuf buffer) {
        Optional<Holder<Potion>> potion = Optional.empty();
        if (buffer.readBoolean()) {
            ResourceLocation name = ResourceLocation.STREAM_CODEC.decode(buffer);
            Potion found = BuiltInRegistries.POTION.get(name);
            if (found == null) throw new IllegalArgumentException("Poção desconhecida: " + name);
            potion = Optional.of(BuiltInRegistries.POTION.wrapAsHolder(found));
        }
        Optional<Integer> color = buffer.readBoolean() ? Optional.of(buffer.readInt()) : Optional.empty();
        List<PotionEffect> effects = new ArrayList<>();
        NBTTagCompound tag = FriendlyByteBuf.readNbt(buffer);
        NBTTagList list = tag == null ? new NBTTagList() : tag.getTagList("effects", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            PotionEffect e = PotionEffect.readCustomPotionEffectFromNBT(list.getCompoundTagAt(i));
            if (e != null) effects.add(e);
        }
        return new PotionContents(potion, color, effects);
    }

    /** Garrafa cheia desta poção. Vale para a de beber, a de arremessar e a persistente do Et Futurum. */
    public static ItemStack createItemStack(Item item, Holder<Potion> potion) {
        ItemStack stack = ItemStacks.of(item);
        if (!stack.isEmpty()) PotionItems.write(stack, new PotionContents(potion));
        return stack;
    }

    public boolean is(Holder<Potion> other) {
        return customEffects.isEmpty() && potion.isPresent()
            && potion.get()
                .value() == other.value();
    }

    /** Os efeitos da poção e depois os avulsos. Não altere nenhum: use {@link #forEachEffect} para aplicar. */
    public Iterable<PotionEffect> getAllEffects() {
        List<PotionEffect> own = potion.map(
            p -> p.value()
                .getEffects())
            .orElse(List.of());
        if (customEffects.isEmpty()) return own;
        List<PotionEffect> all = new ArrayList<>(own);
        all.addAll(customEffects);
        return all;
    }

    /** Passa uma cópia de cada efeito, que quem recebe pode aplicar a alguém. */
    public void forEachEffect(Consumer<PotionEffect> action) {
        for (PotionEffect e : getAllEffects()) action.accept(new PotionEffect(e));
    }

    public PotionContents withPotion(Holder<Potion> potion) {
        return new PotionContents(Optional.of(potion), customColor, customEffects);
    }

    public PotionContents withEffectAdded(PotionEffect effect) {
        List<PotionEffect> all = new ArrayList<>(customEffects);
        all.add(effect);
        return new PotionContents(potion, customColor, all);
    }

    public boolean hasEffects() {
        return getAllEffects().iterator()
            .hasNext();
    }

    public int getColor() {
        return customColor.orElseGet(() -> getColor(getAllEffects()));
    }

    public static int getColor(Holder<Potion> potion) {
        return getColor(
            potion.value()
                .getEffects());
    }

    /** Mistura das cores dos efeitos, ou a cor da água se não houver nenhum. */
    public static int getColor(Iterable<PotionEffect> effects) {
        List<PotionEffect> all = new ArrayList<>();
        effects.forEach(all::add);
        return 0xFF000000 | PotionHelper.calcPotionLiquidColor(all);
    }

    public static OptionalInt getColorOptional(Iterable<PotionEffect> effects) {
        return effects.iterator()
            .hasNext() ? OptionalInt.of(getColor(effects)) : OptionalInt.empty();
    }
}
