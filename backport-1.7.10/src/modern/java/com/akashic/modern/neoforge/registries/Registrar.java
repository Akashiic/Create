package com.akashic.modern.neoforge.registries;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.BlockItems;
import com.akashic.modern.world.level.material.FluidState;

import cpw.mods.fml.common.registry.GameRegistry;

/** Põe objetos nos registros, inclusive nos que pertencem ao FML. */
public final class Registrar {

    private Registrar() {}

    /** Torna um registro do port acessível pela chave dele. */
    public static void add(Registry<?> registry) {
        BuiltInRegistries.register(registry);
    }

    /** Blocos e itens só podem ser registrados pelo mod cujo id é o domínio do nome, durante o preInit dele. */
    public static <R> void register(ResourceKey<? extends Registry<R>> type, ResourceLocation name, R value) {
        String path = name.getResourcePath();
        ResourceKey<?> key = type;
        if (key == Registries.BLOCK) {
            Block block = (Block) value;
            block.setBlockName(descriptionId("block", name));
            GameRegistry.registerBlock(block, null, path);
        } else if (key == Registries.ITEM) {
            Item item = (Item) value;
            item.setUnlocalizedName(descriptionId("item", name));
            BlockItems.claim(item, path);
            GameRegistry.registerItem(item, path);
        } else if (key == Registries.FLUID) {
            // O 1.7.10 só conhece a fonte. O fluido correndo é achado através dela.
            Fluid fluid = (Fluid) value;
            if (new FluidState(fluid, 8, false).isSource() && !FluidRegistry.registerFluid(fluid))
                throw new IllegalStateException("Outro mod já registrou o fluido " + name);
        } else BuiltInRegistries.get(type)
            .add(name, value);
    }

    private static String descriptionId(String kind, ResourceLocation name) {
        return kind + "." + name.getResourceDomain()
            + "."
            + name.getResourcePath()
                .replace('/', '.');
    }
}
