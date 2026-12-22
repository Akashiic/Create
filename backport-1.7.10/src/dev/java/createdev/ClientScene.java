package createdev;

import java.io.File;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Abre um mundo plano, monta uma cena, tira fotos dela e fecha o jogo.  */
public class ClientScene {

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
        // Diferenças entre o que o servidor tem e o que chegou ao cliente.
        WorldServer server = MinecraftServer.getServer().worldServers[0];
        for (int y = 4; y < 12; y++) for (int bx = x - 24; bx < x + 24; bx++) for (int bz = z - 4; bz < z + 9; bz++) {
            Block a = server.getBlock(bx, y, bz), b = mc.theWorld.getBlock(bx, y, bz);
            int am = server.getBlockMetadata(bx, y, bz), bm = mc.theWorld.getBlockMetadata(bx, y, bz);
            if (a != b || am != bm) System.out.println(
                "CREATEDEV diferença em " + bx + " " + y + " " + bz + ": servidor " + a.getUnlocalizedName() + ":" + am
                    + ", cliente " + b.getUnlocalizedName() + ":" + bm);
        }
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
        // Vizinhos de verdade: os muros, grades e escadas têm de se ligar sozinhos.
        for (String name : System.getProperty("createdev.linked", "cut_andesite_wall,andesite_bars,cut_andesite_stairs")
            .split(",")) {
            if (!(Block.getBlockFromName("create:" + name) instanceof ModernBlock block)) continue;
            z0 += 2;
            for (int[] p : new int[][] { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 2, 1 }, { 4, 0 } }) {
                BlockPos pos = new BlockPos(x0 + 2 + p[0], 4, z0 + p[1]);
                world.setBlock(pos, block.defaultBlockState(), 3);
                BlockState state = world.getBlockState(pos);
                for (Direction side : Direction.values()) state = state
                    .updateShape(side, world.getBlockState(pos.relative(side)), world, pos, pos.relative(side));
                world.setBlock(pos, state, 3);
            }
        }
        z0 = (int) player.posZ - 9;
        creatures(world, x0 - 3, z0 + 3);
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x0 + names.length - 0.5, 6.5, z0 + 9, 180, 0);
    }

    /** Criaturas paradas de frente para a câmera: conferem se os desenhos do jogo seguem inteiros. */
    private static void creatures(WorldServer world, int x, int z) {
        for (String name : System
            .getProperty("createdev.creatures", "Zombie,Creeper,Pig,Sheep,Villager,EntityHorse,Blaze,Skeleton")
            .split(",")) {
            if (!(EntityList.createEntityByName(name, world) instanceof EntityLiving mob)) continue;
            mob.setLocationAndAngles(x += 2, 4, z + 0.5, 0, 0);
            mob.onSpawnWithEgg(null);
            mob.rotationYawHead = mob.renderYawOffset = 0;
            // Sem isto as criaturas andariam e o sol queimaria os mortos-vivos antes da foto.
            mob.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                .setBaseValue(0);
            if (mob instanceof EntityMob) mob.setCurrentItemOrArmor(4, new ItemStack(Items.iron_helmet));
            world.spawnEntityInWorld(mob);
        }
    }
}
