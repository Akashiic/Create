package com.akashic.modern.world.level.storage.loot.entries;

import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.ext.ResourceLocationExt;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Uma unidade de um item. */
public final class LootItem extends LootPoolSingletonContainer {

    static final MapCodec<LootItem> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            ResourceLocationExt.CODEC.flatXmap(LootItem::find, LootItem::name)
                .fieldOf("name")
                .forGetter(e -> e.item),
            Common.CODEC.forGetter(e -> e.common))
            .apply(i, LootItem::new));

    private final ItemStack item;

    private LootItem(ItemStack item, Common common) {
        super(common);
        this.item = item;
    }

    /** Um nome moderno pode ser, no 1.7.10, um item com metadata. */
    private static DataResult<ItemStack> find(ResourceLocation name) {
        ItemStack stack = Flattening.item(name);
        return stack.isEmpty() ? DataResult.error(() -> "O item " + name + " não existe") : DataResult.success(stack);
    }

    private static DataResult<ResourceLocation> name(ItemStack stack) {
        ResourceLocation name = Flattening.modernName(stack);
        return name == null ? DataResult.error(() -> stack + " não tem nome moderno") : DataResult.success(name);
    }

    public static Builder lootTableItem(ItemLike item) {
        return new Builder(ItemStacks.of(item));
    }

    @Override
    void create(Consumer<ItemStack> output, LootContext context) {
        output.accept(item.copy());
    }

    public static final class Builder extends LootPoolSingletonContainer.Builder<Builder> {

        private final ItemStack item;

        private Builder(ItemStack item) {
            this.item = item;
        }

        @Override
        Builder self() {
            return this;
        }

        @Override
        public LootItem build() {
            return new LootItem(item, common());
        }
    }
}
