package createdev;

import java.io.File;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.model.ArmPoseItem;
import com.akashic.modern.client.model.HumanoidModel.ArmPose;
import com.akashic.modern.ext.LivingEntityExt;
import com.akashic.modern.world.InteractionHand;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Fotografa quem segura um item de mira com as duas mãos: de mãos vazias, segurando, olhando para cima, agachado e com
 * a cabeça virada. À direita, um zumbi acaba de se teleportar e deixa o rastro.
 */
public class PoseScene {

    private static Item aimed;

    private final Minecraft mc = Minecraft.getMinecraft();
    private EntityZombie zombie;
    private int ticks = -1;

    static void register() {
        aimed = new Aimed().setTextureName("bow_standby");
        GameRegistry.registerItem(aimed, "aimed");
    }

    private static final class Aimed extends Item implements ArmPoseItem {

        @Override
        public ArmPose getArmPose(ItemStack stack, AbstractClientPlayer player, InteractionHand hand) {
            return player.isSwingInProgress ? null : ArmPose.CROSSBOW_HOLD;
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.gameSettings.hideGUI = true;
            mc.launchIntegratedServer(
                "po" + System.currentTimeMillis(),
                "po",
                new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT));
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) {
            WorldServer world = MinecraftServer.getServer().worldServers[0];
            world.setWorldTime(6000);
            EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
            player.capabilities.isFlying = true;
            player.sendPlayerAbilities();
            player.playerNetServerHandler.setPlayerLocation(0.5, 4.3, 4.5, 180, 5);
        }
        if (ticks == 60) for (int i = 0; i < 5; i++) stand(i);
        if (ticks == 60) {
            zombie = new EntityZombie(mc.theWorld);
            zombie.setPos(6, 4, -3);
            mc.theWorld.addEntityToWorld(-60, zombie);
        }
        if (ticks == 78) {
            zombie.prevPosX = zombie.posX - 3;
            zombie.handleHealthUpdate(LivingEntityExt.TELEPORT_EVENT);
        }
        if (ticks == 84) {
            ScreenShotHelper
                .saveScreenshot(new File("."), "poses.png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    private void stand(int i) {
        EntityOtherPlayerMP player = new EntityOtherPlayerMP(mc.theWorld, new GameProfile(UUID.randomUUID(), "p" + i));
        player.setPos(-3.5 + i * 1.7, 4, -1);
        float yaw = 40;
        player.rotationYaw = player.prevRotationYaw = player.rotationYawHead = player.prevRotationYawHead = yaw;
        player.renderYawOffset = player.prevRenderYawOffset = yaw;
        if (i > 0) player.inventory.setInventorySlotContents(0, new ItemStack(aimed));
        if (i == 2) player.rotationPitch = player.prevRotationPitch = -40;
        if (i == 3) player.setSneaking(true);
        if (i == 4) player.rotationYawHead = player.prevRotationYawHead = yaw + 45;
        mc.theWorld.addEntityToWorld(-50 - i, player);
    }
}
