package com.simibubi.create;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.client.ModernClient;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.block.ModernBlock;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;

@Mod(
    modid = Create.ID,
    name = Create.NAME,
    useMetadata = true,
    dependencies = "required-after:gtnhlib;required-after:endlessids;after:etfuturum;after:neostates")
public class Create {

    public static final String ID = "create";
    public static final String NAME = "Create";

    public static final Logger LOGGER = LogManager.getLogger(NAME);

    /** Prefira o {@link Random} do mundo ou da entidade, quando houver um. */
    @Deprecated
    public static final Random RANDOM = new Random();

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        boolean client = event.getSide() == Side.CLIENT;
        if (client) ModernClient.preInit();

        AllBlocks.register();
        REGISTRATE.registerAll();
        for (RegistryEntry<Block, Block> entry : REGISTRATE.getAll(Registries.BLOCK))
            if (entry.get() instanceof ModernBlock block) block.finishRegistration();

        if (client) ModernClient.registerItemRenderers();
    }

    public static ResourceLocation asResource(String path) {
        return new ResourceLocation(ID, path);
    }

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }
}
