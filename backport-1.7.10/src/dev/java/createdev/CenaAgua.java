package createdev;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Fotos dos blocos alagados num tanque de vidro e do fluido de teste, parado, correndo e por dentro. Quem monta é o
 * {@link PalcoAgua}, no servidor. Com {@code -Dcreatedev.servidor=endereço:porta} entra num servidor dedicado, que precisa
 * da mesma {@code -Dcreatedev.agua=true}, e assim confere também o que chega pela rede.
 */
public class CenaAgua {

    private static final String SERVER = System.getProperty("createdev.servidor");

    private int ticks = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            if (SERVER != null) {
                FMLClientHandler.instance()
                    .setupServerList();
                FMLClientHandler.instance()
                    .connectToServer(mc.currentScreen, new ServerData("agua", SERVER));
            } else mc.launchIntegratedServer(
                "agua" + System.currentTimeMillis(),
                "agua",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        for (int i = 0; i < PalcoAgua.PHOTOS.length; i++) if (ticks == PalcoAgua.photoAt(i)) shot(PalcoAgua.PHOTOS[i]);
        if (ticks == PalcoAgua.photoAt(PalcoAgua.PHOTOS.length)) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("CREATEDEV foto " + name + ", alagados no cliente: " + alagados(mc));
    }

    /** O que o cliente sabe da água em cada bloco do tanque, da esquerda para a direita. */
    private static String alagados(Minecraft mc) {
        StringBuilder text = new StringBuilder();
        int px = (int) mc.thePlayer.posX, pz = (int) mc.thePlayer.posZ;
        for (int z = pz - 12; z <= pz + 12; z++) for (int x = px - 16; x <= px + 16; x++) {
            BlockState state = mc.theWorld.getBlockState(new BlockPos(x, PalcoAgua.Y, z));
            if (state.hasProperty(BlockStateProperties.WATERLOGGED))
                text.append(state.getValue(BlockStateProperties.WATERLOGGED) ? 'A' : 's');
        }
        return text.toString();
    }
}
