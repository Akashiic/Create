package createdev;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import com.akashic.modern.client.renderer.entity.EntityRenderers;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.blaze3d.vertex.PoseStack;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * O jogador monta em um banco de três lugares com dois bichos, anda, desce, volta, sai do mundo montado e entra de novo.
 * Tudo é conferido dos dois lados.
 */
public class RidingScene {

    private static final double SMALL = 1E-6;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Queue<Runnable> steps = new ArrayDeque<>();
    private final String save = "mt" + System.currentTimeMillis();
    private int waiting;
    private boolean started;
    private int good;
    private int bad;

    private UUID bench;
    private UUID other;
    private Vec3 last;
    private int backwards;
    private boolean measuring;

    RidingScene() {
        EntityRenderers.register(TestEntities.BENCH, BenchRenderer::new);
        enter();
        step(20, this::build);
        step(30, this::arrived);
        step(10, () -> KeyBinding.onTick(mc.gameSettings.keyBindUseItem.getKeyCode()));
        step(10, this::mounted);
        step(10, this::full);
        step(5, () -> shot("banco-tres-lugares"));
        step(1, this::push);
        step(30, this::stopPushing);
        step(20, this::arrivedExactly);
        step(1, () -> key(mc.gameSettings.keyBindSneak, true));
        step(6, () -> key(mc.gameSettings.keyBindSneak, false));
        step(10, this::gotOff);
        step(70, () -> server().startRiding(serverBench()));
        step(10, this::remounted);
        step(1, this::leave);
        step(40, () -> {});
        enter();
        step(60, this::cameBack);
        step(5, () -> shot("banco-depois-de-voltar"));
        step(1, () -> serverBench().setDead());
        step(10, this::benchGone);
        step(5, () -> {
            System.out.println("CREATEDEV montar: " + good + " certas, " + bad + " erradas");
            FMLCommonHandler.instance()
                .exitJava(0, false);
        });
    }

    private void step(int delay, Runnable action) {
        steps.add(() -> waiting = delay);
        steps.add(action);
    }

    private void enter() {
        steps.add(() -> {
            WorldSettings settings = started ? null
                : new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            started = true;
            mc.launchIntegratedServer(save, save, settings);
        });
        steps.add(new Runnable() {

            @Override
            public void run() {
                // Repete até o mundo aparecer.
                if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) again = this;
            }
        });
    }

    private Runnable again;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
        }
        if (measuring) measure();
        if (waiting > 0 && --waiting > 0) return;
        Runnable next = again != null ? again : steps.poll();
        again = null;
        if (next == null) return;
        try {
            next.run();
        } catch (RuntimeException e) {
            check(false, "passo interrompido: " + e);
            e.printStackTrace();
        }
    }

    private void build() {
        WorldServer world = level();
        EntityPlayerMP player = server();
        world.setWorldTime(6000);
        world.getGameRules()
            .setOrCreateGameRule("doMobSpawning", "false");
        double x = Math.floor(player.posX) + 0.5, z = Math.floor(player.posZ) + 0.5;
        bench = spawnBench(world, x, 4, z - 3).getUniqueID();
        // Este já aparece com gente em cima.
        Entity second = spawnBench(world, x + 5, 4, z - 6);
        other = second.getUniqueID();
        for (int i = 0; i < 2; i++) {
            EntityPig pig = new EntityPig(world);
            pig.setPos(second.getX(), 4, second.getZ());
            pig.startRiding(second, true);
            world.spawnEntityInWorld(pig);
        }
        player.playerNetServerHandler.setPlayerLocation(x, 4, z, 180, 25);
    }

    private static Entity spawnBench(World world, double x, double y, double z) {
        TestEntities.Bench entity = new TestEntities.Bench(TestEntities.BENCH, world);
        entity.setPos(x, y, z);
        world.spawnEntityInWorld(entity);
        return entity;
    }

    private void arrived() {
        TestEntities.Bench mine = clientBench();
        check(mine != null, "o banco apareceu no cliente");
        check(mine.getSynchedData()
            .get(TestEntities.Bench.COLOR) == 7, "valor inicial");
        check(near(mine.position(), serverBench().position()), "posição exata ao aparecer");
        check(mine.calls.contains("entrou"), "onAddedToLevel no cliente");
        compare("banco que nasceu ocupado", find(mc.theWorld, other), find(level(), other), 2);
        check(mc.objectMouseOver != null && mc.objectMouseOver.entityHit == mine, "a mira acerta o banco");
    }

    private void mounted() {
        check(server().ridingEntity == serverBench(), "o clique montou no servidor");
        check(mc.thePlayer.ridingEntity == clientBench(), "e no cliente");
        check(hint().equals(expectedHint()), "aviso de como descer: " + hint());
        WorldServer world = level();
        Entity pig = new EntityPig(world), cow = new EntityCow(world);
        for (Entity e : new Entity[] { pig, cow }) {
            e.setPos(server().posX, 4, server().posZ + 1);
            world.spawnEntityInWorld(e);
            check(e.startRiding(serverBench()), "bicho montou");
        }
        serverBench().getSynchedData()
            .set(TestEntities.Bench.COLOR, 42);
        mc.gameSettings.thirdPersonView = 2;
    }

    private String hint() {
        String text = ReflectionHelper.getPrivateValue(GuiIngame.class, mc.ingameGUI, "recordPlaying", "field_73838_g");
        return text == null ? "" : text;
    }

    private String expectedHint() {
        return I18n.format("mount.onboard", GameSettings.getKeyDisplayString(mc.gameSettings.keyBindSneak.getKeyCode()));
    }

    private void full() {
        compare("banco cheio", clientBench(), serverBench(), 3);
        check(clientBench().getSynchedData()
            .get(TestEntities.Bench.COLOR) == 42, "valor mudado chegou");
        check(clientBench().getPassengers()
            .get(0) == mc.thePlayer, "o jogador é o primeiro");
    }

    private void push() {
        serverBench().setDeltaMovement(new Vec3(0.137, 0.021, -0.053));
        last = clientBench().position();
        backwards = 0;
        measuring = true;
    }

    private void measure() {
        if (clientBench() == null) return;
        Vec3 now = clientBench().position();
        // Um quadro lento junta as posições de vários ticks, então o tamanho do passo varia, mas nunca o sentido.
        if (now.x < last.x - SMALL || now.y < last.y - SMALL || now.z > last.z + SMALL) backwards++;
        last = now;
    }

    private void stopPushing() {
        measuring = false;
        serverBench().setDeltaMovement(Vec3.ZERO);
        check(backwards == 0, "anda sem voltar para trás: " + backwards);
    }

    private void arrivedExactly() {
        compare("depois de andar", clientBench(), serverBench(), 3);
    }

    private void gotOff() {
        check(server().ridingEntity == null, "agachar desceu no servidor");
        check(mc.thePlayer.ridingEntity == null, "e no cliente");
        compare("os bichos ficaram", clientBench(), serverBench(), 2);
        check(near(new Vec3(mc.thePlayer.posX, mc.thePlayer.boundingBox.minY, mc.thePlayer.posZ), new Vec3(
            server().posX,
            server().boundingBox.minY,
            server().posZ), 0.1), "o jogador está no mesmo lugar dos dois lados");
        check(!mc.thePlayer.isEntityInsideOpaqueBlock(), "fora de blocos");
    }

    private void remounted() {
        check(mc.thePlayer.ridingEntity == clientBench(), "montou de novo");
        compare("cheio de novo", clientBench(), serverBench(), 3);
    }

    /** O mesmo que o botão de salvar e sair. */
    private void leave() {
        mc.theWorld.sendQuittingDisconnectingPacket();
        mc.loadWorld(null);
        mc.displayGuiScreen(new GuiMainMenu());
    }

    private void cameBack() {
        check(count(level(), bench) == 1, "um banco só no servidor: " + count(level(), bench));
        check(count(mc.theWorld, bench) == 1, "um banco só no cliente: " + count(mc.theWorld, bench));
        check(server().ridingEntity == serverBench(), "voltou montado no servidor");
        check(mc.thePlayer.ridingEntity == clientBench(), "e no cliente");
        compare("depois de voltar", clientBench(), serverBench(), 3);
        check(clientBench().getSynchedData()
            .get(TestEntities.Bench.COLOR) == 42, "valor gravado");
        compare("o outro banco", find(mc.theWorld, other), find(level(), other), 2);
        int animals = 0;
        for (Object e : level().loadedEntityList) if (e instanceof EntityPig || e instanceof EntityCow) animals++;
        check(animals == 4, "nenhum bicho repetido: " + animals);
    }

    private void benchGone() {
        check(clientBench() == null, "o banco sumiu no cliente");
        check(mc.thePlayer.ridingEntity == null && server().ridingEntity == null, "o jogador ficou solto");
        int free = 0;
        for (Object e : mc.theWorld.loadedEntityList)
            if ((e instanceof EntityPig || e instanceof EntityCow) && ((Entity) e).ridingEntity == null) free++;
        check(free == 2, "os bichos ficaram soltos no cliente: " + free);
    }

    // Conferências

    private void compare(String what, Entity mine, Entity theirs, int riders) {
        if (mine == null || theirs == null) {
            check(false, what + ": falta o banco, cliente " + mine + ", servidor " + theirs);
            return;
        }
        check(near(mine.position(), theirs.position()), what + ": posição " + mine.position() + " e " + theirs.position());
        List<Integer> a = ids(mine), b = ids(theirs);
        check(a.equals(b) && a.size() == riders, what + ": passageiros " + a + " e " + b);
        for (Entity rider : mine.getPassengers()) {
            Entity real = theirs.level()
                .getEntityByID(rider.getEntityId());
            double x = rider.posX - real.posX, y = rider.boundingBox.minY - real.boundingBox.minY,
                z = rider.posZ - real.posZ;
            check(Math.abs(x) + Math.abs(y) + Math.abs(z) < 0.01, what + ": lugar de " + rider.getCommandSenderName()
                + " difere " + x + " " + y + " " + z);
        }
    }

    private static List<Integer> ids(Entity vehicle) {
        List<Integer> all = new ArrayList<>();
        for (Entity rider : vehicle.getPassengers()) all.add(rider.getEntityId());
        return all;
    }

    private static boolean near(Vec3 a, Vec3 b) {
        return near(a, b, SMALL);
    }

    private static boolean near(Vec3 a, Vec3 b, double distance) {
        return a.distanceTo(b) < distance;
    }

    private void check(boolean ok, String what) {
        if (ok) good++;
        else bad++;
        System.out.println("CREATEDEV " + (ok ? "certo  " : "ERRADO ") + what);
    }

    private static void key(KeyBinding key, boolean down) {
        KeyBinding.setKeyBindState(key.getKeyCode(), down);
    }

    private static WorldServer level() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private static EntityPlayerMP server() {
        return (EntityPlayerMP) level().playerEntities.get(0);
    }

    private TestEntities.Bench serverBench() {
        return (TestEntities.Bench) find(level(), bench);
    }

    private TestEntities.Bench clientBench() {
        return (TestEntities.Bench) find(mc.theWorld, bench);
    }

    private static Entity find(World world, UUID id) {
        for (Object e : world.loadedEntityList) if (((Entity) e).getUniqueID()
            .equals(id)) return (Entity) e;
        return null;
    }

    private static int count(World world, UUID id) {
        int found = 0;
        for (Object e : world.loadedEntityList) if (((Entity) e).getUniqueID()
            .equals(id)) found++;
        return found;
    }

    private void shot(String name) {
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }

    /** Uma tábua com a textura do barco do jogo. */
    private static final class BenchRenderer extends EntityRenderer<TestEntities.Bench> {

        private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/boat.png");

        private final ModelPart plank;

        BenchRenderer(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 0.8F;
            ModelRenderer box = new ModelRenderer(new ModelBase() {}, 0, 0);
            box.setTextureSize(64, 32);
            box.addBox(-24, 0, -4, 48, 8, 8);
            plank = ModelPart.of(box);
        }

        @Override
        public ResourceLocation getTextureLocation(TestEntities.Bench entity) {
            return TEXTURE;
        }

        @Override
        public void render(TestEntities.Bench entity, float yaw, float partialTicks, PoseStack poseStack,
            MultiBufferSource buffer, int light) {
            super.render(entity, yaw, partialTicks, poseStack, buffer, light);
            plank.render(
                poseStack,
                buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                light,
                com.akashic.modern.client.renderer.texture.OverlayTexture.NO_OVERLAY);
        }
    }
}
