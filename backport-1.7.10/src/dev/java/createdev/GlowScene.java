package createdev;

import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.world.effect.MobEffectInstances;
import com.akashic.modern.world.effect.MobEffects;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Fotografa o contorno do brilho: atrás da parede, em quem está invisível, em chamas, com nome e com cor de time. A
 * segunda foto é de depois de o efeito acabar.
 */
public class GlowScene {

    private final Minecraft mc = Minecraft.getMinecraft();
    private int ticks = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.launchIntegratedServer(
                "br" + System.currentTimeMillis(),
                "br",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        if (ticks == 20) {
            world.setWorldTime(6000);
            EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
            player.inventory.setInventorySlotContents(0, new ItemStack(Items.iron_sword));
            player.capabilities.isFlying = true;
            player.sendPlayerAbilities();
            player.playerNetServerHandler.setPlayerLocation(0.5, 4.1, 4.5, 180, 5);
        }
        if (ticks == 50) build(world);
        if (ticks == 90) photo("brilho.png");
        if (ticks == 170) {
            photo("sem-brilho.png");
            int left = 0;
            for (Object o : mc.theWorld.loadedEntityList) if (((Entity) o).isCurrentlyGlowing()) left++;
            System.out.println("CREATEDEV " + (left == 0 ? "certo  " : "ERRADO ") + "ainda brilhando: " + left);
            FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    private void build(WorldServer world) {
        for (int y = 4; y < 7; y++) for (int x = -5; x < -2; x++) world.setBlock(x, y, -2, Blocks.stone);
        glow(world, new EntityPig(world), -3.5, -4);

        EntityZombie hidden = new EntityZombie(world);
        hidden.setCurrentItemOrArmor(4, new ItemStack(Items.iron_helmet));
        hidden.addEffect(MobEffectInstances.of(MobEffects.INVISIBILITY, 60, 0, false, false));
        glow(world, hidden, -1, -2);

        EntityCreeper charged = new EntityCreeper(world);
        charged.getDataWatcher()
            .updateObject(17, (byte) 1);
        glow(world, charged, 2.8, -5);

        // No 1.7.10 só jogadores e os animais deles têm time.
        EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
        Scoreboard board = world.getScoreboard();
        board.createTeam("red")
            .setNamePrefix("\u00a7c");
        board.func_151392_a(player.getCommandSenderName(), "red");
        EntityWolf wolf = new EntityWolf(world);
        wolf.setTamed(true);
        wolf.func_152115_b(
            player.getUniqueID()
                .toString());
        glow(world, wolf, 0.8, -4);
        glow(world, new EntitySheep(world), 1.6, -2.5);

        EntityZombie burning = new EntityZombie(world);
        burning.setFire(100);
        glow(world, burning, 4, -3);

        EntityPig named = new EntityPig(world);
        named.setCustomNameTag("Com nome");
        named.setAlwaysRenderNameTag(true);
        glow(world, named, 5.6, -2.5);
    }

    private static void glow(WorldServer world, EntityLiving mob, double x, double z) {
        mob.setPos(x, 4, z);
        mob.setNoAi(true);
        mob.rotationYaw = mob.rotationYawHead = mob.renderYawOffset = 30;
        world.spawnEntityInWorld(mob);
        mob.addEffect(MobEffectInstances.of(MobEffects.GLOWING, 60));
    }

    private void photo(String name) {
        ScreenShotHelper.saveScreenshot(new File("."), name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }
}
