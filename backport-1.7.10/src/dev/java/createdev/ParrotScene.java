package createdev;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipFile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.FileResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.ParrotRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.animal.Parrot;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Desenha os papagaios das cenas do Ponder como elas fazem, sem os pôr no mundo: em cima, um de cada cor, parado; embaixo,
 * voando com as asas em três posições, dançando e olhando para baixo.
 */
public class ParrotScene {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final List<Parrot> parrots = new ArrayList<>();
    private int ticks = -1;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            MinecraftForge.EVENT_BUS.register(this);
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.gameSettings.hideGUI = true;
            useLocalJar();
            mc.launchIntegratedServer(
                "pp" + System.currentTimeMillis(),
                "pp",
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
            player.playerNetServerHandler.setPlayerLocation(0.5, 10, 0.5, 180, 0);
            spawn();
        }
        if (ticks == 80) {
            ScreenShotHelper
                .saveScreenshot(new File("."), "papagaios.png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
            FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    /** As texturas de um jar moderno já baixado, para não depender da internet: -Dcreatedev.modernJar=arquivo. */
    private void useLocalJar() {
        ResourceLocation any = ParrotRenderer.getVariantTexture(Parrot.Variant.BLUE);
        try {
            mc.getResourceManager()
                .getResource(any);
            System.out.println("CREATEDEV a textura do papagaio já vem do pacote do mod");
            return;
        } catch (IOException missing) {
            System.out.println("CREATEDEV sem o pacote do jogo moderno; usando o jar local");
        }
        String path = System.getProperty("createdev.modernJar");
        if (path == null) return;
        ((SimpleReloadableResourceManager) mc.getResourceManager()).reloadResourcePack(new LocalJar(new File(path)));
    }

    private static final class LocalJar extends FileResourcePack {

        private final File jar;

        LocalJar(File jar) {
            super(jar);
            this.jar = jar;
        }

        @Override
        public Set<String> getResourceDomains() {
            return Set.of("modern");
        }

        @Override
        public boolean resourceExists(ResourceLocation name) {
            try (InputStream in = getInputStream(name)) {
                return in != null;
            } catch (IOException e) {
                return false;
            }
        }

        @Override
        public InputStream getInputStream(ResourceLocation name) throws IOException {
            try (ZipFile zip = new ZipFile(jar)) {
                var entry = zip.getEntry("assets/minecraft/" + name.getResourcePath());
                if (entry == null) throw new IOException("Falta " + name);
                return new java.io.ByteArrayInputStream(
                    zip.getInputStream(entry)
                        .readAllBytes());
            }
        }
    }

    private void spawn() {
        for (int i = 0; i < 10; i++) {
            Parrot parrot = new Parrot(EntityType.PARROT, mc.theWorld);
            parrot.setVariant(Parrot.Variant.byId(i % 5));
            parrot.rotationYaw = parrot.prevRotationYaw = 0;
            parrot.setOnGround(i < 5 || i == 8 || i == 9);
            if (i >= 5 && i < 8) {
                parrot.flapSpeed = parrot.oFlapSpeed = 1;
                parrot.flap = parrot.oFlap = (i - 6) * 1.5F;
            }
            if (i == 8) parrot.setRecordPlayingNearby(BlockPos.ZERO, true);
            if (i == 9) parrot.rotationPitch = parrot.prevRotationPitch = 40;
            parrots.add(parrot);
        }
        System.out.println(
            "CREATEDEV papagaio: " + parrots.get(0)
                .getMaxHealth() + " de vida, " + parrots.get(0).width + "x" + parrots.get(0).height + ", olhos em "
                + parrots.get(0)
                    .getEyeHeight());
    }

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        if (parrots.isEmpty()) return;
        MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();
        GL11.glPushMatrix();
        GL11.glTranslated(-RenderManager.renderPosX, -RenderManager.renderPosY, -RenderManager.renderPosZ);
        for (int i = 0; i < parrots.size(); i++) {
            PoseStack poseStack = new PoseStack();
            poseStack.translate(0.5 + (i % 5 - 2) * 0.9, i < 5 ? 11.8 : 10.6, -1.9);
            // De três quartos, para dar para ver o bico, as asas e a cauda.
            poseStack.mulPose(com.akashic.modern.math.Axis.YP.rotationDegrees(-35));
            EntityRenderDispatcher.INSTANCE
                .render(parrots.get(i), 0, 0, 0, 0, event.partialTicks, poseStack, buffer, LightTexture.FULL_BRIGHT);
        }
        buffer.endBatch();
        GL11.glPopMatrix();
    }
}
