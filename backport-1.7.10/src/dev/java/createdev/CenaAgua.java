package createdev;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Fotos dos blocos alagados num tanque de vidro e do fluido de teste, parado, correndo e por dentro. */
public class CenaAgua {

    private static final int Y = 4;

    private int ticks = -1;
    private BlockPos start;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.launchIntegratedServer(
                "agua" + System.currentTimeMillis(),
                "agua",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) build();
        if (ticks == 150) shot("agua-tanque");
        if (ticks == 151) go(start.getX() + 11.5, Y + 3, start.getZ() + 5, 180, 30);
        if (ticks == 175) shot("fluido");
        if (ticks == 176) go(start.getX() + 11.5, Y + 0.1, start.getZ() + 0.5, 180, 10);
        if (ticks == 200) shot("fluido-dentro");
        if (ticks == 210) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static WorldServer world() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private static EntityPlayerMP player() {
        return (EntityPlayerMP) world().playerEntities.get(0);
    }

    private static void go(double x, double y, double z, float yaw, float pitch) {
        player().playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
    }

    private static void box(WorldServer world, int x, int z, int width, int depth, int height) {
        for (int i = -1; i <= width; i++) for (int k = -1; k <= depth; k++) for (int j = 0; j < height; j++)
            if (i < 0 || k < 0 || i == width || k == depth) world.setBlock(x + i, Y + j, z + k, Blocks.glass);
    }

    private void build() {
        WorldServer world = world();
        EntityPlayerMP player = player();
        world.setWorldTime(6000);
        int x = (int) player.posX - 5, z = (int) player.posZ - 7;
        start = new BlockPos(x, Y, z);

        // Metade do tanque com água em volta, metade com água só dentro dos blocos.
        box(world, x, z, 9, 1, 2);
        for (int i = 0; i < 5; i++) for (int j = 0; j < 2; j++) world.setBlock(x + i, Y + j, z, Blocks.water, 0, 2);
        String[] names = { "campfire", "lightning_rod", "tube_coral", "scaffolding", null, "campfire", "lightning_rod",
            "fire_coral", "scaffolding" };
        for (int i = 0; i < names.length; i++) {
            if (names[i] == null) {
                world.setBlock(x + i, Y, z, Blocks.glass);
                world.setBlock(x + i, Y + 1, z, Blocks.glass);
                continue;
            }
            BlockState state = Flattening.block(names[i])
                .defaultBlockState()
                .setValue(BlockStateProperties.WATERLOGGED, true);
            if (state.hasProperty(CampfireBlock.LIT)) state = state.setValue(CampfireBlock.LIT, false);
            world.setBlock(new BlockPos(x + i, Y, z), state, 2);
        }

        // Uma poça funda e uma fonte solta que escorre.
        BlockState fluid = ProvaFluidos.fonte();
        box(world, x + 11, z, 2, 2, 2);
        for (int i = 0; i < 2; i++) for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++)
            world.setBlock(new BlockPos(x + 11 + i, Y + j, z + k), fluid, 2);
        world.setBlock(x + 16, Y, z, Blocks.stone);
        world.setBlock(new BlockPos(x + 16, Y + 1, z), fluid, 3);

        player.inventory.setInventorySlotContents(0, new ItemStack(ProvaFluidos.balde()));
        player.inventory.setInventorySlotContents(1, new ItemStack(Items.water_bucket));
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        go(x + 4.5, Y + 0.5, z + 6, 180, 5);
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getMinecraft();
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("CREATEDEV foto " + name);
    }
}
