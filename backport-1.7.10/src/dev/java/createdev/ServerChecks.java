package createdev;

import java.util.Arrays;
import java.util.List;

import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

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

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        List<String> wanted = Arrays.asList(
            System.getProperty("createdev.check", "")
                .split(","));
        WorldServer world = DimensionManager.getWorld(0);
        if (wanted.contains("blocks")) VanillaBlockCheck.run(world);
        if (wanted.contains("structures")) StructureCheck.run(world);
        if (wanted.contains("world")) WorldGenCheck.run();
        say("fim");
    }
}
