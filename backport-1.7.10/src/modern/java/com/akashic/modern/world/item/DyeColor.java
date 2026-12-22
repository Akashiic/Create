package com.akashic.modern.world.item;

import java.util.function.IntFunction;

import net.minecraft.block.material.MapColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.util.ByIdMap;
import com.akashic.modern.util.StringRepresentable;

import io.netty.buffer.ByteBuf;

/** As 16 cores, na ordem do metadata da lã. O do corante é {@code 15 - getId()}. */
public enum DyeColor implements StringRepresentable {

    WHITE("white", 0xF9FFFE, 0xF0F0F0, 0xFFFFFF),
    ORANGE("orange", 0xF9801D, 0xEB8844, 0xFF681F),
    MAGENTA("magenta", 0xC74EBD, 0xC354CD, 0xFF00FF),
    LIGHT_BLUE("light_blue", 0x3AB3DA, 0x6689D3, 0x9AC0CD),
    YELLOW("yellow", 0xFED83D, 0xDECF2A, 0xFFFF00),
    LIME("lime", 0x80C71F, 0x41CD34, 0xBFFF00),
    PINK("pink", 0xF38BAA, 0xD88198, 0xFF69B4),
    GRAY("gray", 0x474F52, 0x434343, 0x808080),
    LIGHT_GRAY("light_gray", 0x9D9D97, 0xABABAB, 0xD3D3D3),
    CYAN("cyan", 0x169C9C, 0x287697, 0xFFFF),
    PURPLE("purple", 0x8932B8, 0x7B2FBE, 0xA020F0),
    BLUE("blue", 0x3C44AA, 0x253192, 0xFF),
    BROWN("brown", 0x835432, 0x51301A, 0x8B4513),
    GREEN("green", 0x5E7C16, 0x3B511A, 0xFF00),
    RED("red", 0xB02E26, 0xB3312C, 0xFF0000),
    BLACK("black", 0x1D1D21, 0x1E1B1B, 0x0);

    private static final IntFunction<DyeColor> BY_ID = ByIdMap
        .continuous(DyeColor::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final EnumCodec<DyeColor> CODEC = StringRepresentable.fromEnum(DyeColor::values);
    public static final StreamCodec<ByteBuf, DyeColor> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, DyeColor::getId);

    private final String name;
    private final int textureDiffuseColor;
    private final int fireworkColor;
    private final int textColor;

    DyeColor(String name, int textureDiffuseColor, int fireworkColor, int textColor) {
        this.name = name;
        this.textureDiffuseColor = 0xFF000000 | textureDiffuseColor;
        this.fireworkColor = fireworkColor;
        this.textColor = textColor;
    }

    public int getId() {
        return ordinal();
    }

    public String getName() {
        return name;
    }

    public int getTextureDiffuseColor() {
        return textureDiffuseColor;
    }

    public int getFireworkColor() {
        return fireworkColor;
    }

    public int getTextColor() {
        return textColor;
    }

    public MapColor getMapColor() {
        return switch (this) {
            case WHITE -> MapColor.snowColor;
            case ORANGE -> MapColor.adobeColor;
            case MAGENTA -> MapColor.magentaColor;
            case LIGHT_BLUE -> MapColor.lightBlueColor;
            case YELLOW -> MapColor.yellowColor;
            case LIME -> MapColor.limeColor;
            case PINK -> MapColor.pinkColor;
            case GRAY -> MapColor.grayColor;
            case LIGHT_GRAY -> MapColor.silverColor;
            case CYAN -> MapColor.cyanColor;
            case PURPLE -> MapColor.purpleColor;
            case BLUE -> MapColor.blueColor;
            case BROWN -> MapColor.brownColor;
            case GREEN -> MapColor.greenColor;
            case RED -> MapColor.redColor;
            case BLACK -> MapColor.blackColor;
        };
    }

    public TagKey<Item> getTag() {
        return TagKey.create(Registries.ITEM, new ResourceLocation("c", "dyes/" + name));
    }

    public static DyeColor byId(int id) {
        return BY_ID.apply(id);
    }

    public static DyeColor byName(String name, DyeColor fallback) {
        DyeColor found = CODEC.byName(name);
        return found != null ? found : fallback;
    }

    /** Cor do corante, do jogo ou de outros mods, ou {@code null} se o item não é corante. */
    public static DyeColor getColor(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (int id : OreDictionary.getOreIDs(stack)) {
            String ore = OreDictionary.getOreName(id);
            for (DyeColor c : values()) if (ore.equals(c.oreName())) return c;
        }
        return null;
    }

    /** Nome no dicionário de minérios, como {@code dyeLightBlue}. */
    public String oreName() {
        StringBuilder out = new StringBuilder("dye");
        for (String word : name.split("_")) out.append(Character.toUpperCase(word.charAt(0)))
            .append(word, 1, word.length());
        return out.toString();
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    /** Corante que dá esta cor aos fogos de artifício, ou {@code null}. */
    public static DyeColor byFireworkColor(int color) {
        for (DyeColor c : values()) if (c.getFireworkColor() == color) return c;
        return null;
    }
}
