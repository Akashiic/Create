package createdev;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforged.fml.config.IConfigSpec;
import com.akashic.modern.neoforged.fml.config.ModConfig;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Passa pelas cenas de um item no Ponder e tira duas fotos de cada, no começo e mais adiante. São as oito de teste que
 * ele traz, se nenhuma outra for pedida. Fala com ele por reflexão, porque o mod de teste é compilado sem o Create.
 */
public class PonderScreens {

    private static final String PONDER = "net.createmod.ponder.";
    /** Quem traz as cenas, e o item delas. */
    private static final String PLUGIN = System
        .getProperty("createdev.ponder.plugin", PONDER + "foundation.content.DebugPonderPlugin");
    private static final String ITEM = System.getProperty("createdev.ponder.item", "spyglass");
    /** Tiques entre uma cena e a próxima. */
    private static final int STEP = 100;

    private boolean started;
    private int ticks;

    /** Registra a configuração do Ponder em nome do Create. Só faz falta enquanto ele não se registra sozinho. */
    static void registerConfigs() {
        try {
            Set<?> configs = (Set<?>) Class.forName(PONDER + "enums.PonderConfig")
                .getMethod("registerConfigs")
                .invoke(null);
            Field specification = Class.forName("net.createmod.catnip.config.ConfigBase")
                .getField("specification");
            for (Object entry : configs) {
                Map.Entry<?, ?> config = (Map.Entry<?, ?>) entry;
                ModList.get()
                    .getModContainerById("create")
                    .orElseThrow()
                    .registerConfig(
                        (ModConfig.Type) config.getKey(),
                        (IConfigSpec) specification.get(config.getValue()),
                        "ponder-client.toml");
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        try {
            if (!started) {
                if (!(mc.currentScreen instanceof GuiMainMenu)) return;
                started = true;
                mc.gameSettings.pauseOnLostFocus = false;
                Class.forName(PONDER + "PonderClient")
                    .getMethod("init")
                    .invoke(null);
                Object plugin = Class.forName(PLUGIN)
                    .getConstructor()
                    .newInstance();
                Class.forName(PONDER + "foundation.PonderIndex")
                    .getMethod("addPlugin", Class.forName(PONDER + "api.registration.PonderPlugin"))
                    .invoke(null, plugin);
                Class.forName(PONDER + "PonderClient")
                    .getMethod("modLoadCompleted")
                    .invoke(null);
                WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
                mc.launchIntegratedServer("ponder" + System.currentTimeMillis(), "ponder", settings);
                return;
            }
            if (mc.theWorld == null || mc.thePlayer == null) return;
            Class.forName(PONDER + "PonderClient")
                .getMethod("onTick")
                .invoke(null);
            step(mc, ++ticks - 20);
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            FMLCommonHandler.instance()
                .exitJava(1, false);
        }
    }

    private static void step(Minecraft mc, int tick) throws ReflectiveOperationException {
        Class<?> ui = Class.forName(PONDER + "foundation.ui.PonderUI");
        if (tick == 0) mc.displayGuiScreen(
            (GuiScreen) ui.getMethod("of", ResourceLocation.class)
                .invoke(null, new ResourceLocation(ITEM)));
        if (tick < 0) return;
        int scene = tick / STEP + 1;
        ModernScreen screen = (ModernScreen) mc.currentScreen;
        switch (tick % STEP) {
            case 60 -> ScreenScene.shot("ponder-" + scene + "-a");
            case 61 -> ui.getMethod("seekToTime", int.class)
                .invoke(screen, 150);
            case STEP - 5 -> ScreenScene.shot("ponder-" + scene + "-b");
            case STEP - 1 -> {
                if (!screen.mouseScrolled(10, 10, 0, 1)) FMLCommonHandler.instance()
                    .exitJava(0, false);
            }
            default -> {}
        }
    }
}
