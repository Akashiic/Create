package createdev;

import java.io.File;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Abre um mundo plano, monta uma cena, tira fotos dela e fecha o jogo. Não vai no jar do mod. */
@Mod(modid = "createdev", name = "Create Dev", version = "1", dependencies = "required-after:create")
public class CreateDev {

    private int ticks = -1;

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (Boolean.getBoolean("createdev.scene") && event.getSide()
            .isClient()) FMLCommonHandler.instance()
                .bus()
                .register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            settings.enableCommands();
            mc.launchIntegratedServer("dev" + System.currentTimeMillis(), "dev", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) build();
        if (ticks == 160) shot("cena");
        if (ticks == 165) mc.gameSettings.thirdPersonView = 1;
        if (ticks == 185) shot("terceira-pessoa");
        if (ticks == 190) {
            mc.gameSettings.thirdPersonView = 0;
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        }
        if (ticks == 200) shot("inventario");
        if (ticks == 210) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        int x = (int) Math.floor(mc.thePlayer.posX), z = (int) Math.floor(mc.thePlayer.posZ) - 9;
        System.out.println(
            "CREATEDEV em " + mc.thePlayer.posX
                + " "
                + mc.thePlayer.posY
                + " "
                + mc.thePlayer.posZ
                + "; bloco à frente: "
                + mc.theWorld.getBlock(x - 5, 5, z)
                + ":"
                + mc.theWorld.getBlockMetadata(x - 5, 5, z)
                + ", tipo de desenho "
                + mc.theWorld.getBlock(x - 5, 5, z)
                    .getRenderType());
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("CREATEDEV foto " + name);
    }

    private static void build() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
        world.setWorldTime(6000);
        String[] names = System.getProperty(
            "createdev.blocks",
            "shaft,cogwheel,large_cogwheel,gearbox,andesite_casing,brass_casing")
            .split(",");
        int slot = 0;
        int x0 = (int) player.posX, z0 = (int) player.posZ - 9;
        for (int i = 0; i < names.length; i++) {
            Block block = Block.getBlockFromName("create:" + names[i]);
            for (int meta = 0; meta < 3; meta++) world.setBlock(x0 + i * 2, 5 + meta * 2, z0, block, meta, 3);
            if (slot < 9)
                player.inventory.setInventorySlotContents(slot++, new ItemStack(Item.getItemFromBlock(block)));
        }
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x0 + names.length - 0.5, 6.5, z0 + 9, 180, 0);
    }
}
