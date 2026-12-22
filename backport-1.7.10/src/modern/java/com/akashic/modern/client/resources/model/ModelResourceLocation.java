package com.akashic.modern.client.resources.model;

import java.util.Locale;

import net.minecraft.util.ResourceLocation;

/**
 * Nome de um modelo pronto.
 *
 * @param id      o bloco, o item ou, nos modelos soltos, o arquivo
 * @param variant o estado do bloco, {@link #INVENTORY_VARIANT} para itens ou {@link #STANDALONE_VARIANT} para modelos
 *                que nenhum bloco ou item usa
 */
public record ModelResourceLocation(ResourceLocation id, String variant) {

    public static final String INVENTORY_VARIANT = "inventory";
    public static final String STANDALONE_VARIANT = "standalone";

    public ModelResourceLocation {
        variant = variant.toLowerCase(Locale.ROOT);
    }

    public static ModelResourceLocation inventory(ResourceLocation id) {
        return new ModelResourceLocation(id, INVENTORY_VARIANT);
    }

    public static ModelResourceLocation standalone(ResourceLocation id) {
        return new ModelResourceLocation(id, STANDALONE_VARIANT);
    }

    public String getVariant() {
        return variant;
    }

    @Override
    public String toString() {
        return id + "#" + variant;
    }
}
