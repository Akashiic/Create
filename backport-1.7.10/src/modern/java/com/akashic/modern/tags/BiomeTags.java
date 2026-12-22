package com.akashic.modern.tags;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.BiomeGenBase;

import com.akashic.modern.core.registries.Registries;

/**
 * Tags de bioma por dimensão. No 1.7.10 um bioma não diz a que dimensão pertence, então quem gera o mundo compara a
 * própria tag com a dimensão, em vez de olhar o conteúdo dela.
 */
public final class BiomeTags {

    public static final TagKey<BiomeGenBase> IS_OVERWORLD = tag("is_overworld");
    public static final TagKey<BiomeGenBase> IS_NETHER = tag("is_nether");
    public static final TagKey<BiomeGenBase> IS_END = tag("is_end");

    private BiomeTags() {}

    private static TagKey<BiomeGenBase> tag(String name) {
        return TagKey.create(Registries.BIOME, new ResourceLocation(name));
    }
}
