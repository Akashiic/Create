package com.akashic.modern.world.item;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.item.Item;

import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.util.Unit;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;

/** Propriedades fixas do item, com os nomes do jogo moderno. */
public class ItemProperties {

    int maxStackSize = 64;
    int maxDamage;
    Rarity rarity = Rarity.COMMON;
    boolean fireResistant;
    boolean noRepair;
    Item craftRemainder;
    private final Map<DataComponentType<?>, Object> components = new LinkedHashMap<>();
    private DataComponentMap defaults;

    public ItemProperties stacksTo(int v) {
        maxStackSize = v;
        return this;
    }

    public ItemProperties durability(int v) {
        maxDamage = v;
        maxStackSize = 1;
        return this;
    }

    public ItemProperties rarity(Rarity v) {
        rarity = v;
        return this;
    }

    public ItemProperties fireResistant() {
        fireResistant = true;
        return this;
    }

    public ItemProperties setNoRepair() {
        noRepair = true;
        return this;
    }

    public ItemProperties craftRemainder(Item v) {
        craftRemainder = v;
        return this;
    }

    /** Dado que todo item destes tem de fábrica. */
    public <T> ItemProperties component(DataComponentType<T> type, T value) {
        components.put(type, value);
        return this;
    }

    public <T> ItemProperties component(Supplier<? extends DataComponentType<T>> type, T value) {
        return component(type.get(), value);
    }

    public ItemProperties food(FoodProperties food) {
        return component(DataComponents.FOOD, food);
    }

    public ItemProperties attributes(ItemAttributeModifiers modifiers) {
        return component(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);
    }

    /** Os dados de fábrica. Os que o 1.7.10 guarda no próprio item, como a durabilidade, ele mesmo responde. */
    DataComponentMap defaults() {
        if (defaults == null) {
            DataComponentMap.Builder builder = DataComponentMap.builder();
            components.forEach((type, value) -> put(builder, type, value));
            if (fireResistant) builder.set(DataComponents.FIRE_RESISTANT, Unit.INSTANCE);
            defaults = builder.build();
        }
        return defaults;
    }

    @SuppressWarnings("unchecked")
    private static <T> void put(DataComponentMap.Builder builder, DataComponentType<T> type, Object value) {
        builder.set(type, (T) value);
    }

    public boolean isFireResistant() {
        return fireResistant;
    }

    /** Aplica ao item o que o 1.7.10 guarda nele mesmo. */
    void apply(Item item) {
        item.setMaxStackSize(maxStackSize);
        if (maxDamage > 0) item.setMaxDamage(maxDamage);
        if (noRepair) item.setNoRepair();
        if (craftRemainder != null) item.setContainerItem(craftRemainder);
    }
}
