package com.akashic.modern.core.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.NonNullList;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.server.network.Filterable;
import com.akashic.modern.util.Unit;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.JukeboxPlayable;
import com.akashic.modern.world.item.alchemy.PotionItems;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.item.component.DyedItemColor;
import com.akashic.modern.world.item.component.FireworkExplosion;
import com.akashic.modern.world.item.component.Fireworks;
import com.akashic.modern.world.item.component.ItemContainerContents;
import com.akashic.modern.world.item.component.ItemLore;
import com.akashic.modern.world.item.component.Unbreakable;
import com.akashic.modern.world.item.component.WritableBookContent;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

/** Onde o 1.7.10 guarda cada dado de item que ele já tinha. */
final class LegacyItemData {

    /** O que tem tipo próprio e por isso não aparece em {@link DataComponents#CUSTOM_DATA}. */
    private static final Set<String> TYPED = Set
        .of(ItemComponents.KEY, "Unbreakable", "ench", "StoredEnchantments", "Fireworks", "Explosion");
    private static final Set<String> BOOK = Set.of("pages", "title", "author", "generation", "resolved");
    private static final Set<String> POTION = Set.of("CustomPotionEffects", "CustomPotionColor");
    private static final Set<String> DISPLAY = Set.of("Name", "Lore", "color");

    private LegacyItemData() {}

    static void install() {
        ItemComponents.bridge(DataComponents.DAMAGE, new Bridge<>(ItemStack::getItemDamage, (stack, value) ->
            stack.setItemDamage(value == null ? 0 : value)));
        ItemComponents.bridge(DataComponents.CUSTOM_DATA, new Bridge<>(LegacyItemData::readRest, LegacyItemData::writeRest));
        ItemComponents.bridge(DataComponents.CUSTOM_NAME, new Bridge<>(
            stack -> display(stack).hasKey("Name", 8) ? Component.literal(display(stack).getString("Name")) : null,
            (stack, value) -> writeDisplay(stack, "Name", value == null ? null : new NBTTagString(value.getLegacy()))));
        ItemComponents.bridge(DataComponents.LORE, new Bridge<>(LegacyItemData::readLore, LegacyItemData::writeLore));
        ItemComponents.bridge(DataComponents.DYED_COLOR, new Bridge<>(
            stack -> display(stack).hasKey("color", 99) ? new DyedItemColor(display(stack).getInteger("color"), true) : null,
            (stack, value) -> writeDisplay(
                stack,
                "color",
                value == null ? null : new NBTTagInt(value.rgb()))));
        ItemComponents.bridge(DataComponents.UNBREAKABLE, new Bridge<>(
            stack -> root(stack).getBoolean("Unbreakable") ? new Unbreakable(true) : null,
            (stack, value) -> write(stack, "Unbreakable", value == null ? null : new NBTTagByte((byte) 1))));
        ItemComponents.bridge(DataComponents.ENCHANTMENTS, enchantments("ench"));
        ItemComponents.bridge(DataComponents.STORED_ENCHANTMENTS, enchantments("StoredEnchantments"));
        ItemComponents.bridge(DataComponents.WRITABLE_BOOK_CONTENT, new Bridge<>(LegacyItemData::readDraft, LegacyItemData::writeDraft));
        ItemComponents.bridge(DataComponents.WRITTEN_BOOK_CONTENT, new Bridge<>(LegacyItemData::readBook, LegacyItemData::writeBook));
        ItemComponents.bridge(DataComponents.FIREWORK_EXPLOSION, new Bridge<>(
            stack -> root(stack).hasKey("Explosion", 10) ? readExplosion(root(stack).getCompoundTag("Explosion")) : null,
            (stack, value) -> write(stack, "Explosion", value == null ? null : writeExplosion(value))));
        ItemComponents.bridge(DataComponents.FIREWORKS, new Bridge<>(LegacyItemData::readFireworks, LegacyItemData::writeFireworks));
        ItemComponents.bridge(DataComponents.CONTAINER, new Bridge<>(LegacyItemData::readShulker, LegacyItemData::writeShulker));
        ItemComponents.bridge(DataComponents.POTION_CONTENTS, PotionItems.BRIDGE);

        ItemComponents.factory(DataComponents.DAMAGE, stack -> 0);
        ItemComponents.factory(DataComponents.ENCHANTMENTS, stack -> ItemEnchantments.EMPTY);
        ItemComponents.factory(DataComponents.LORE, stack -> ItemLore.EMPTY);
        ItemComponents.factory(DataComponents.MAX_STACK_SIZE, ItemStack::getMaxStackSize);
        ItemComponents.factory(DataComponents.MAX_DAMAGE, stack -> stack.isItemStackDamageable() ? stack.getMaxDamage() : null);
        ItemComponents.factory(DataComponents.FOOD, LegacyItemData::food);
        ItemComponents.factory(DataComponents.STORED_ENCHANTMENTS, stack -> stack.getItem() == Items.enchanted_book ? ItemEnchantments.EMPTY : null);
        ItemComponents.factory(DataComponents.WRITABLE_BOOK_CONTENT, stack -> stack.getItem() == Items.writable_book ? WritableBookContent.EMPTY : null);
        ItemComponents.factory(DataComponents.FIREWORKS, stack -> stack.getItem() == Items.fireworks ? new Fireworks(1, List.of()) : null);
        ItemComponents.factory(DataComponents.CONTAINER, stack -> isShulker(stack) ? ItemContainerContents.EMPTY : null);
        ItemComponents.factory(DataComponents.FIRE_RESISTANT, stack -> isNetherite(stack) ? Unit.INSTANCE : null);
        ItemComponents.factory(DataComponents.JUKEBOX_PLAYABLE, stack -> stack.getItem() instanceof ItemRecord
            ? new JukeboxPlayable(BuiltInRegistries.ITEM.getKey(stack.getItem()), true) : null);
    }

    private interface Reader<T> {

        T read(ItemStack stack);
    }

    private interface Writer<T> {

        void write(ItemStack stack, T value);
    }

    private record Bridge<T>(Reader<T> reader, Writer<T> writer) implements ItemComponents.Bridge<T> {

        @Override
        public T read(ItemStack stack) {
            return reader.read(stack);
        }

        @Override
        public void write(ItemStack stack, T value) {
            writer.write(stack, value);
        }
    }

    // NBT solto

    private static final NBTTagCompound NOTHING = new NBTTagCompound();

    /** NBT do item, só para ler. */
    private static NBTTagCompound root(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag == null ? NOTHING : tag;
    }

    private static NBTTagCompound display(ItemStack stack) {
        NBTTagCompound tag = root(stack);
        return tag.hasKey("display", 10) ? tag.getCompoundTag("display") : NOTHING;
    }

    /** Grava ou apaga uma chave, sem deixar um NBT vazio para trás. */
    private static void write(ItemStack stack, String key, NBTBase value) {
        NBTTagCompound tag = stack.getTagCompound();
        if (value != null) {
            if (tag == null) stack.setTagCompound(tag = new NBTTagCompound());
            tag.setTag(key, value);
        } else if (tag != null) {
            tag.removeTag(key);
            if (tag.hasNoTags()) stack.setTagCompound(null);
        }
    }

    private static void writeDisplay(ItemStack stack, String key, NBTBase value) {
        NBTTagCompound display = (NBTTagCompound) display(stack).copy();
        if (value == null) display.removeTag(key);
        else display.setTag(key, value);
        write(stack, "display", display.hasNoTags() ? null : display);
    }

    // CUSTOM_DATA

    private static boolean isTyped(ItemStack stack, String key) {
        return TYPED.contains(key) || isBook(stack) && BOOK.contains(key)
            || stack.getItem() instanceof ItemPotion && POTION.contains(key)
            || isShulker(stack) && key.equals("Items");
    }

    private static CustomData readRest(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) return null;
        NBTTagCompound rest = new NBTTagCompound();
        for (String key : tag.getAllKeys()) {
            if (isTyped(stack, key)) continue;
            if (key.equals("display")) {
                NBTTagCompound display = (NBTTagCompound) display(stack).copy();
                for (String own : DISPLAY) display.removeTag(own);
                if (!display.hasNoTags()) rest.setTag(key, display);
            } else rest.setTag(key, tag.getTag(key));
        }
        return rest.hasNoTags() ? null : CustomData.of(rest);
    }

    private static void writeRest(ItemStack stack, CustomData value) {
        NBTTagCompound fresh = value == null ? new NBTTagCompound() : value.copyTag();
        NBTTagCompound old = root(stack);
        for (String key : old.getAllKeys()) if (isTyped(stack, key)) fresh.setTag(key, old.getTag(key));
        NBTTagCompound display = fresh.getCompoundTag("display");
        for (String own : DISPLAY) if (display(stack).hasKey(own)) display.setTag(own, display(stack).getTag(own));
        if (display.hasNoTags()) fresh.removeTag("display");
        else fresh.setTag("display", display);
        stack.setTagCompound(fresh.hasNoTags() ? null : fresh);
    }

    // Texto

    private static ItemLore readLore(ItemStack stack) {
        if (!display(stack).hasKey("Lore", 9)) return null;
        NBTTagList lines = display(stack).getTagList("Lore", 8);
        List<Component> found = new ArrayList<>();
        for (int i = 0; i < lines.tagCount(); i++) found.add(Component.literal(lines.getStringTagAt(i)));
        return found.isEmpty() ? null : new ItemLore(found);
    }

    private static void writeLore(ItemStack stack, ItemLore value) {
        NBTTagList lines = new NBTTagList();
        if (value != null) for (Component c : value.lines()) lines.appendTag(new NBTTagString(c.getLegacy()));
        writeDisplay(stack, "Lore", lines.tagCount() == 0 ? null : lines);
    }

    // Encantamentos

    private static Bridge<ItemEnchantments> enchantments(String key) {
        return new Bridge<>(stack -> {
            if (!root(stack).hasKey(key, 9)) return null;
            NBTTagList list = root(stack).getTagList(key, 10);
            ItemEnchantments.Mutable found = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                Enchantment e = BuiltInRegistries.ENCHANTMENT.byId(entry.getShort("id"));
                if (e != null) found.set(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(e), entry.getShort("lvl"));
            }
            return found.keySet()
                .isEmpty() ? null : found.toImmutable();
        }, (stack, value) -> {
            NBTTagList list = new NBTTagList();
            if (value != null) for (Object2IntMap.Entry<Holder<Enchantment>> e : value.entrySet()) {
                NBTTagCompound entry = new NBTTagCompound();
                entry.setShort(
                    "id",
                    (short) e.getKey()
                        .value()
                        .legacy().effectId);
                entry.setShort("lvl", (short) e.getIntValue());
                list.appendTag(entry);
            }
            write(stack, key, list.tagCount() == 0 ? null : list);
        });
    }

    // Livros

    private static boolean isBook(ItemStack stack) {
        return stack.getItem() == Items.written_book || stack.getItem() == Items.writable_book;
    }

    private static WritableBookContent readDraft(ItemStack stack) {
        if (stack.getItem() != Items.writable_book || !root(stack).hasKey("pages", 9)) return null;
        NBTTagList pages = root(stack).getTagList("pages", 8);
        List<Filterable<String>> found = new ArrayList<>();
        for (int i = 0; i < pages.tagCount(); i++) found.add(Filterable.passThrough(pages.getStringTagAt(i)));
        return new WritableBookContent(found);
    }

    private static void writeDraft(ItemStack stack, WritableBookContent value) {
        if (stack.getItem() != Items.writable_book) return;
        NBTTagList pages = new NBTTagList();
        if (value != null) value.getPages(false)
            .forEach(p -> pages.appendTag(new NBTTagString(p)));
        write(stack, "pages", pages.tagCount() == 0 ? null : pages);
    }

    private static WrittenBookContent readBook(ItemStack stack) {
        NBTTagCompound tag = root(stack);
        if (stack.getItem() != Items.written_book || !tag.hasKey("title", 8)) return null;
        NBTTagList pages = tag.getTagList("pages", 8);
        List<Filterable<Component>> found = new ArrayList<>();
        for (int i = 0; i < pages.tagCount(); i++)
            found.add(Filterable.passThrough(Component.literal(pages.getStringTagAt(i))));
        return new WrittenBookContent(
            Filterable.passThrough(tag.getString("title")),
            tag.getString("author"),
            tag.getInteger("generation"),
            found,
            tag.getBoolean("resolved"));
    }

    private static void writeBook(ItemStack stack, WrittenBookContent value) {
        if (stack.getItem() != Items.written_book) return;
        for (String key : BOOK) write(stack, key, null);
        if (value == null) return;
        NBTTagList pages = new NBTTagList();
        for (Component page : value.getPages(false)) pages.appendTag(new NBTTagString(page.getLegacy()));
        write(stack, "title", new NBTTagString(value.title()
            .raw()));
        write(stack, "author", new NBTTagString(value.author()));
        write(stack, "pages", pages);
        if (value.generation() != 0) write(stack, "generation", new NBTTagInt(value.generation()));
        if (value.resolved()) write(stack, "resolved", new NBTTagByte((byte) 1));
    }

    // Fogos de artifício

    private static FireworkExplosion readExplosion(NBTTagCompound tag) {
        return new FireworkExplosion(
            FireworkExplosion.Shape.byId(tag.getByte("Type")),
            IntList.of(tag.getIntArray("Colors")),
            IntList.of(tag.getIntArray("FadeColors")),
            tag.getBoolean("Trail"),
            tag.getBoolean("Flicker"));
    }

    private static NBTTagCompound writeExplosion(FireworkExplosion value) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setByte(
            "Type",
            (byte) value.shape()
                .getId());
        tag.setIntArray("Colors", new IntArrayList(value.colors()).toIntArray());
        if (!value.fadeColors()
            .isEmpty()) tag.setIntArray("FadeColors", new IntArrayList(value.fadeColors()).toIntArray());
        if (value.hasTrail()) tag.setBoolean("Trail", true);
        if (value.hasTwinkle()) tag.setBoolean("Flicker", true);
        return tag;
    }

    private static Fireworks readFireworks(ItemStack stack) {
        if (!root(stack).hasKey("Fireworks", 10)) return null;
        NBTTagCompound tag = root(stack).getCompoundTag("Fireworks");
        NBTTagList list = tag.getTagList("Explosions", 10);
        List<FireworkExplosion> found = new ArrayList<>();
        for (int i = 0; i < list.tagCount(); i++) found.add(readExplosion(list.getCompoundTagAt(i)));
        return new Fireworks(tag.getByte("Flight"), found);
    }

    private static void writeFireworks(ItemStack stack, Fireworks value) {
        if (value == null) {
            write(stack, "Fireworks", null);
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        for (FireworkExplosion e : value.explosions()) list.appendTag(writeExplosion(e));
        tag.setTag("Explosions", list);
        tag.setByte("Flight", (byte) value.flightDuration());
        write(stack, "Fireworks", tag);
    }

    // Caixa de shulker do Et Futurum

    private static boolean isShulker(ItemStack stack) {
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        return name != null && name.endsWith("shulker_box");
    }

    private static ItemContainerContents readShulker(ItemStack stack) {
        if (!root(stack).hasKey("Items", 9) || !isShulker(stack)) return null;
        NBTTagList list = root(stack).getTagList("Items", 10);
        NonNullList<ItemStack> found = NonNullList.withSize(256, ItemStacks.EMPTY);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            found.set(entry.getByte("Slot") & 255, ItemStacks.wrap(ItemStack.loadItemStackFromNBT(entry)));
        }
        ItemContainerContents contents = ItemContainerContents.fromItems(found);
        return contents.getSlots() == 0 ? null : contents;
    }

    private static void writeShulker(ItemStack stack, ItemContainerContents value) {
        if (!isShulker(stack)) return;
        NBTTagList list = new NBTTagList();
        for (int i = 0; value != null && i < value.getSlots(); i++) {
            ItemStack inside = value.getStackInSlot(i);
            if (inside.isEmpty()) continue;
            NBTTagCompound entry = inside.writeToNBT(new NBTTagCompound());
            entry.setByte("Slot", (byte) i);
            list.appendTag(entry);
        }
        write(stack, "Items", list.tagCount() == 0 ? null : list);
    }

    // Dados fixos dos itens antigos

    private static FoodProperties food(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemFood food)) return null;
        int nutrition = food.func_150905_g(stack);
        return new FoodProperties(
            nutrition,
            nutrition * food.func_150906_h(stack) * 2,
            stack.getItem() == Items.golden_apple,
            stack.getMaxItemUseDuration() / 20F,
            Optional.empty(),
            List.of());
    }

    private static boolean isNetherite(ItemStack stack) {
        String name = Item.itemRegistry.getNameForObject(stack.getItem());
        return name != null && (name.startsWith("etfuturum:netherite_") || name.equals("etfuturum:ancient_debris"));
    }
}
