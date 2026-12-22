package createdev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.gui.components.AbstractWidget;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforged.fml.ModLoadingContext;
import com.akashic.modern.world.level.block.state.BlockState;

import com.simibubi.create.port.CreateEntry;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Abre as telas do próprio Create, clica nelas e tira fotos. Fala com o código dele por reflexão, porque o mod de teste
 * é compilado sem ele.
 */
public class CreateScreens {

    private static final String CONFIG = "net.createmod.catnip.config.ui.";
    private int waited;
    private int ticks;

    /** Registra as opções do Create, que as telas mostram. Só faz falta enquanto ele não se registra sozinho. */
    static void registerConfigs() {
        try {
            ModContainer create = ModList.get()
                .getModContainerById("create")
                .orElseThrow();
            Class.forName("com.simibubi.create.infrastructure.config.AllConfigs")
                .getMethod("register", ModLoadingContext.class, ModContainer.class)
                .invoke(null, ModLoadingContext.get(), create);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        try {
            if (waited == 0 && !(mc.currentScreen instanceof GuiMainMenu)) return;
            if (++waited == 1) {
                call("net.createmod.catnip.gui.UIRenderHelper", "init");
                mc.gameSettings.pauseOnLostFocus = false;
            }
            call("net.createmod.catnip.animation.AnimationTickHolder", "tick");
            if (mc.theWorld == null) step(mc, waited);
            else if (mc.thePlayer != null) inWorld(mc, ++ticks);
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            FMLCommonHandler.instance()
                .exitJava(1, false);
        }
    }

    private static void step(Minecraft mc, int tick) throws ReflectiveOperationException {
        if (tick == 20) openConfig(mc);
        if (tick == 45) ScreenScene.shot("config-inicio");
        if (tick == 46) press(mc, 0);
        if (tick == 75) ScreenScene.shot("config-cliente");
        if (tick == 76) ((ModernScreen) mc.currentScreen).mouseScrolled(200, 120, 0, -6);
        if (tick == 95) ScreenScene.shot("config-cliente-rolada");
        // Desliga a terceira opção da lista e salva.
        if (tick == 96) click(mc, 266, 140);
        if (tick == 105) ScreenScene.shot("config-mudada");
        if (tick == 106) click(mc, 43, 105);
        if (tick == 130) ScreenScene.shot("config-salvar");
        if (tick == 131) press(mc, 0);
        if (tick == 145) System.out.println("CREATEDEV depois de salvar: " + mc.currentScreen);
        if (tick == 146) mc.displayGuiScreen(
            (GuiScreen) Class.forName("com.simibubi.create.infrastructure.gui.CreateMainMenuScreen")
                .getConstructor(GuiScreen.class)
                .newInstance(new GuiMainMenu()));
        if (tick == 180) ScreenScene.shot("menu-do-create");
        if (tick == 181) {
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.SURVIVAL, false, false, WorldType.FLAT);
            settings.enableCommands();
            mc.launchIntegratedServer("create" + System.currentTimeMillis(), "create", settings);
        }
    }

    /** Dentro de um mundo também dá para mexer nas opções do servidor. */
    private static void inWorld(Minecraft mc, int tick) throws ReflectiveOperationException {
        if (tick == 20) openConfig(mc);
        if (tick == 45) ScreenScene.shot("config-no-mundo");
        if (tick == 46) press(mc, 2);
        if (tick == 75) ScreenScene.shot("config-servidor");
        if (tick == 76) {
            ModernScreen screen = (ModernScreen) mc.currentScreen;
            click(mc, 200, 215);
            for (char c : "speed".toCharArray()) screen.charTyped(c, 0);
        }
        if (tick == 95) ScreenScene.shot("config-busca");
        if (tick == 96) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static void openConfig(Minecraft mc) throws ReflectiveOperationException {
        Class.forName(CONFIG + "ConfigScreen")
            .getField("shadowState")
            .set(null, BlockState.of(CreateEntry.LARGE_COGWHEEL.get()));
        mc.displayGuiScreen(
            (GuiScreen) Class.forName(CONFIG + "BaseConfigScreen")
                .getConstructor(GuiScreen.class, String.class)
                .newInstance(mc.currentScreen, "create"));
    }

    /** Clica no meio de um dos componentes da tela, contado na ordem em que ela os criou. */
    private static void press(Minecraft mc, int index) {
        ModernScreen screen = (ModernScreen) mc.currentScreen;
        AbstractWidget w = (AbstractWidget) screen.children()
            .get(index);
        click(mc, w.getX() + w.getWidth() / 2.0, w.getY() + w.getHeight() / 2.0);
    }

    private static void click(Minecraft mc, double x, double y) {
        ModernScreen screen = (ModernScreen) mc.currentScreen;
        System.out.println("CREATEDEV clique em " + screen.getClass() + ": " + screen.mouseClicked(x, y, 0));
        screen.mouseReleased(x, y, 0);
    }

    private static void call(String type, String method) throws ReflectiveOperationException {
        Class.forName(type)
            .getMethod(method)
            .invoke(null);
    }
}
