package createdev;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;

/** Mod de desenvolvimento: monta cenas para conferir o port sem ninguém na frente. Não vai no jar do mod. */
@Mod(modid = "createdev", name = "Create Dev", version = "1", dependencies = "required-after:create")
public class CreateDev {

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (Boolean.getBoolean("createdev.provas")) ProvaBlocos.rodar();
        // ClientScene só pode ser carregada no cliente.
        if (Boolean.getBoolean("createdev.scene") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(new ClientScene());
    }
}
