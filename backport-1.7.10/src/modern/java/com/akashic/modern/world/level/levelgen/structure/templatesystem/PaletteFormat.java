package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.VanillaStates;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.SlabType;

/**
 * Bloco como aparece na paleta de um arquivo de estrutura. O port lê e grava os nomes e as propriedades do jogo
 * moderno, para abrir as cenas do Ponder e trocar schematics com o Create de verdade. Junto vai o nome e o metadata do
 * 1.7.10, que o jogo moderno ignora e que aqui recuperam o bloco sem perda.
 */
public final class PaletteFormat {

    private static final String LEGACY_NAME = "LegacyName";
    private static final String LEGACY_META = "LegacyMeta";

    /** Blocos que no 1.7.10 são separados e no jogo moderno são um estado do outro, ou que a tabela traz repetidos. */
    private static final Map<String, String> MERGED = Map.of(
        "minecraft:flowing_water", "minecraft:water",
        "minecraft:flowing_lava", "minecraft:lava",
        "minecraft:powered_repeater", "minecraft:repeater",
        "minecraft:powered_comparator", "minecraft:comparator",
        "minecraft:unlit_redstone_torch", "minecraft:redstone_torch",
        "minecraft:lit_redstone_lamp", "minecraft:redstone_lamp",
        "minecraft:lit_redstone_ore", "minecraft:redstone_ore",
        "minecraft:lit_furnace", "minecraft:furnace",
        "minecraft:torch", "minecraft:torch");

    private static final Map<BlockState, String> NAMES = new ConcurrentHashMap<>();
    private static Map<String, Block> flattened;

    private PaletteFormat() {}

    public static NBTTagCompound write(BlockState state) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("Name", NAMES.computeIfAbsent(state, PaletteFormat::modernName));
        NBTTagCompound properties = new NBTTagCompound();
        for (Property<?> p : state.getProperties()) properties.setString(p.getName(), state.valueName(p));
        if (!properties.isEmpty()) tag.setTag("Properties", properties);
        tag.setString(LEGACY_NAME, String.valueOf(Block.blockRegistry.getNameForObject(state.getBlock())));
        if (state.getMeta() != 0) tag.setInteger(LEGACY_META, state.getMeta());
        return tag;
    }

    public static BlockState read(NBTTagCompound tag) {
        String legacy = tag.getString(LEGACY_NAME);
        BlockState state;
        boolean exact = !legacy.isEmpty() && Block.blockRegistry.containsKey(legacy);
        if (exact)
            state = BlockState.of((Block) Block.blockRegistry.getObject(legacy), tag.getInteger(LEGACY_META));
        else {
            state = Flattening.blockState(new ResourceLocation(tag.getString("Name")));
            // Como no original, o que não está instalado vira ar.
            if (state == null) return Blocks.AIR.defaultBlockState();
        }
        NBTTagCompound properties = tag.getCompoundTag("Properties");
        // Nos blocos do 1.7.10 o metadata já diz tudo, e com mais certeza que as propriedades.
        if (!(state.getBlock() instanceof ModernBlock)) return exact ? state
            : VanillaStates.withNamed(
                state,
                p -> properties.hasKey(p.getName()) ? p.getValue(properties.getString(p.getName()))
                    .orElse(null) : null);
        for (Property<?> p : List.copyOf(state.getProperties()))
            if (properties.hasKey(p.getName())) state = with(state, p, properties.getString(p.getName()));
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        Optional<T> parsed = property.getValue(value);
        return parsed.isPresent() ? state.setValue(property, parsed.get()) : state;
    }

    private static String modernName(BlockState state) {
        if (state.getBlock() instanceof ModernBlock) return plainName(state);
        // A laje dupla é outro bloco no 1.7.10, mas no jogo moderno tem o nome da simples.
        if (state.getOptionalValue(BlockStateProperties.SLAB_TYPE)
            .orElse(SlabType.BOTTOM) == SlabType.DOUBLE)
            state = state.setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM);
        String name = plainName(state);
        boolean wallTorch = state.getBlock() instanceof BlockTorch && name.endsWith("torch")
            && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING);
        return wallTorch ? name.substring(0, name.length() - "torch".length()) + "wall_torch" : name;
    }

    private static String plainName(BlockState state) {
        String id = String.valueOf(Block.blockRegistry.getNameForObject(state.getBlock()));
        String merged = MERGED.get(id);
        if (merged != null) return merged;
        for (Map.Entry<String, Block> e : flattened().entrySet()) if (state.is(e.getValue())) return "minecraft:" + e.getKey();
        return id.startsWith("etfuturum:") ? "minecraft:" + id.substring("etfuturum:".length()) : id;
    }

    /** Nomes modernos que mudam no 1.7.10. Só pode ser montado depois que todos os mods registraram blocos. */
    private static synchronized Map<String, Block> flattened() {
        if (flattened != null) return flattened;
        Map<String, Block> found = new LinkedHashMap<>();
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(PaletteFormat.class.getResourceAsStream("/flattening/blocks.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String name = line.substring(0, line.indexOf(' '));
                Block block = Flattening.block(name);
                if (!(block instanceof FlatBlock flat) || !flat.real().isAir()) found.put(name, block);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return flattened = found;
    }
}
