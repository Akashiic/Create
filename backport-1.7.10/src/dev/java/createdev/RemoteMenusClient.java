package createdev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.ServerData;

import com.akashic.modern.client.gui.screens.inventory.AbstractContainerScreen;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Entra no servidor dedicado e mexe no baú que o {@link RemoteMenus} abre. */
public class RemoteMenusClient {

    private int waited;
    private int open;
    private int closed;

    static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new RemoteMenusClient());
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        mc.gameSettings.pauseOnLostFocus = false;
        if (mc.currentScreen instanceof GuiMainMenu menu && ++waited == 20) {
            FMLClientHandler.instance()
                .setupServerList();
            FMLClientHandler.instance()
                .connectToServer(menu, new ServerData("teste", "localhost:25565"));
        }
        if (mc.currentScreen instanceof AbstractContainerScreen) {
            open++;
            if (open == 20) ScreenScene.shot("remoto-antes");
            if (open == 21) ScreenScene.click(mc, 0, 0, 0);
            if (open == 25) ScreenScene.click(mc, 4, 1, 0);
            if (open == 29) ScreenScene.click(mc, 13, 0, 1);
            if (open == 60) ScreenScene.shot("remoto-depois");
            if (open == 85) mc.thePlayer.closeScreen();
        } else if (open > 0 && ++closed == 15) ScreenScene.shot("remoto-titulo");
        else if (closed == 60) FMLCommonHandler.instance()
            .exitJava(0, false);
    }
}
