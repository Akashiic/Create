package createdev;

import java.util.Arrays;
import java.util.List;

import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

/**
 * Conferências que rodam dentro do jogo, sem ninguém na frente: {@code dev/servidor.sh -Dcreatedev.check=blocks}.
 * Cada uma escreve linhas que começam com {@code CREATEDEV}. {@code structures} pede também
 * {@code -Dcreate.officialJar=<jar oficial do Create>} e um mundo plano.
 */
@Mod(modid = "createdevchecks", name = "Create Dev Checks", version = "1", dependencies = "required-after:create")
public class ServerChecks {

    static void say(String text, Object... args) {
        System.out.println("CREATEDEV " + String.format(text, args));
    }

    private static final List<String> WANTED = Arrays.asList(
        System.getProperty("createdev.check", "")
            .split(","));

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // ClientChecks só pode ser carregada no cliente.
        if (System.getProperty("createdev.client") != null && event.getSide()
            .isClient()) ClientChecks.register();
    }

    @Mod.EventHandler
    public void starting(FMLServerStartingEvent event) {
        if (WANTED.contains("commands") || System.getProperty("createdev.client", "")
            .equals("commands")) CommandCheck.register(event.getServer());
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        WorldServer world = DimensionManager.getWorld(0);
        if (WANTED.contains("blocks")) VanillaBlockCheck.run(world);
        if (WANTED.contains("structures")) StructureCheck.run(world);
        if (WANTED.contains("commands")) CommandCheck.run(world);
        if (WANTED.contains("world")) WorldGenCheck.run();
        // No cliente, quem diz que acabou é o ClientChecks.
        if (event.getSide()
            .isServer()) say("fim");
    }
}
