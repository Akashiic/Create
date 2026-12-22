package createdev;

import net.minecraft.server.MinecraftServer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

/** Mod de desenvolvimento: monta cenas para conferir o port sem ninguém na frente. Não vai no jar do mod. */
@Mod(modid = "createdev", name = "Create Dev", version = "1", dependencies = "required-after:create")
public class CreateDev {

    private static final boolean PROVAS = Boolean.getBoolean("createdev.provas");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ProvaFluidos.registrar();
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        if (PROVAS) FMLCommonHandler.instance()
            .bus()
            .register(new ProvaFluidos());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (PROVAS) {
            ProvaBlocos.rodar();
            ProvaPocoes.rodar();
        }
        // As cenas só podem ser carregadas no cliente.
        if (Boolean.getBoolean("createdev.scene") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ClientScene());
        if (Boolean.getBoolean("createdev.screens") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ScreenScene());
        if (Boolean.getBoolean("createdev.sounds") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new SoundScene());
        if (Boolean.getBoolean("createdev.ausentes") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new CenaAusentes());
        if (Boolean.getBoolean("createdev.agua")) FMLCommonHandler.instance()
            .bus()
            .register(new PalcoAgua());
        if (Boolean.getBoolean("createdev.agua") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new CenaAgua());
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        if (Boolean.getBoolean("createdev.data")) DataCheck.run();
        if (Boolean.getBoolean("createdev.events")) EventCheck.run(MinecraftServer.getServer());
    }
}
