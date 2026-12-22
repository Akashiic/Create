package createdev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Entra num servidor dedicado e usa os itens como um jogador: bancada, vestir e beber. Quem confere é o servidor. */
public class JoinScene {

    private boolean joined;
    private int bench = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!joined) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            joined = true;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            // A lista de servidores guarda o que o Forge sabe de cada um; sem ela ele não liga.
            FMLClientHandler.instance()
                .setupServerList();
            FMLClientHandler.instance()
                .connectToServer(mc.currentScreen, new ServerData("prova", "127.0.0.1"));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        // O jogador pode ter morrido depois da prova anterior.
        if (mc.currentScreen instanceof GuiGameOver) {
            mc.thePlayer.respawnPlayer();
            mc.displayGuiScreen(null);
            return;
        }
        try {
            if (bench < 0) {
                if (!(mc.thePlayer.openContainer instanceof ContainerWorkbench)) return;
                InventoryPlayer expected = new InventoryPlayer(null);
                JoinCheck.give(expected);
                for (int i = 0; i < 5; i++) Prova.igual(
                    "item " + i + " no cliente",
                    ItemStack.areItemStacksEqual(mc.thePlayer.inventory.getStackInSlot(i), expected.getStackInSlot(i)),
                    true);
                Prova.igual("pilha mudada no cliente", mc.thePlayer.inventory.getStackInSlot(4)
                    .getMaxStackSize(), 3);
            }
            step(mc, mc.thePlayer, ++bench);
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            FMLCommonHandler.instance()
                .exitJava(1, false);
        }
    }

    private static void click(Minecraft mc, int slot, int button, int mode) {
        mc.playerController.windowClick(mc.thePlayer.openContainer.windowId, slot, button, mode, mc.thePlayer);
    }

    private static void step(Minecraft mc, EntityClientPlayerMP player, int tick) {
        // Casa 37 da bancada é a primeira da barra; a grade vai de 1 a 9, e o resultado é a 0.
        if (tick == 5) click(mc, 37, 0, 0);
        if (tick == 8) click(mc, 1, 1, 0);
        if (tick == 11) click(mc, 4, 1, 0);
        if (tick == 14) click(mc, 37, 0, 0);
        if (tick == 20) {
            ItemStack out = player.openContainer.getSlot(0)
                .getStack();
            Prova.igual("resultado na tela do cliente", out == null ? "nada"
                : out.stackSize + " " + Item.itemRegistry.getNameForObject(out.getItem()), "8 create:shaft");
            shot("bancada-no-servidor");
            click(mc, 0, 0, 1);
        }
        if (tick == 30) player.closeScreen();
        if (tick == 35) player.inventory.currentItem = 2;
        if (tick == 40) mc.playerController.sendUseItem(player, mc.theWorld, player.getHeldItem());
        if (tick == 50) player.inventory.currentItem = 3;
        if (tick == 55) KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), true);
        if (tick == 75) shot("bebendo-no-servidor");
        // Só uma: beber leva 32 tiques.
        if (tick == 92) KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), false);
        if (tick == 160) {
            System.out.println("CREATEDEV cliente vê " + JoinCheck.describe(player));
            shot("depois-no-servidor");
            Prova.resumo("itens no cliente ligado");
        }
        // Fica até o servidor conferir.
        if (tick == 300) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper
            .saveScreenshot(mc.mcDataDir, name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }
}
