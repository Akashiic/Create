package createdev;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.block.BlockModelShaper;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Confere a troca de modelos do {@link ModelProbe}. Uso: {@code dev/cena.sh -Dcreatedev.models=true}. */
public class ModelCheck extends EventScript {

    private static final int FLOOR = 100;

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean started, planned;
    private int x, z;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            started = true;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.gameSettings.viewBobbing = false;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            settings.enableCommands();
            mc.launchIntegratedServer("modelos" + System.currentTimeMillis(), "modelos", settings);
            return;
        }
        if (!planned) {
            if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) return;
            planned = true;
            plan();
        }
        tick();
    }

    private static ModernBlock block(String name) {
        return (ModernBlock) net.minecraft.block.Block.getBlockFromName("create:" + name);
    }

    private void plan() {
        step(0, this::events);
        step(100, this::build);
        step(2, () -> mc.displayGuiScreen(null));
        shots("antes");
        step(5, () -> {
            ModelProbe.Client.swapping = true;
            ModelProbe.Client.ORDER.clear();
            mc.refreshResources();
        });
        step(100, () -> {
            same("ordem na recarga", List.of("pedidos", "troca", "atlas", "fim"), ModelProbe.Client.ORDER);
            swapped();
        });
        shots("depois");
        step(5, () -> {
            check("o bloco que imita foi desenhado com o material", ModelProbe.Client.COPIED.get() > 0);
            System.out.println("CREATEDEV desenhado em " + ModelProbe.Client.THREADS);
            Set<ItemDisplayContext> missing = new HashSet<>(
                List.of(
                    ItemDisplayContext.GUI,
                    ItemDisplayContext.GROUND,
                    ItemDisplayContext.FIXED,
                    ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND));
            missing.removeAll(ModelProbe.Client.DRAWN);
            same("usos do item desenhado por código que faltaram", Set.of(), missing);
            compare("cena");
            compare("terceira");
            compare("inventario");
            mc.refreshResources();
        });
        step(5, this::swapped);
    }

    private void events() {
        same(
            "ordem na primeira carga",
            List.of("desenhistas", "pedidos", "atlas", "pedidos", "troca", "atlas", "fim"),
            ModelProbe.Client.ORDER);
        Map<ModelResourceLocation, BakedModel> models = ModelProbe.Client.models;
        long start = System.nanoTime();
        int empty = 0;
        for (var e : models.entrySet()) if (e.getValue() == null || models.get(e.getKey()) != e.getValue()) empty++;
        System.out.println(
            "CREATEDEV " + models.size() + " modelos no mapa, montados em " + (System.nanoTime() - start) / 1_000_000 + " ms");
        same("modelos ausentes ou instáveis no mapa", 0, empty);
        int states = 0, wrong = 0;
        for (String name : List.of("shaft", "cogwheel", "cut_andesite_stairs", "cut_andesite_wall")) for (BlockState state : block(
            name).getStateDefinition()
                .getPossibleStates()) {
            states++;
            BakedModel model = models.get(BlockModelShaper.stateToModelLocation(state));
            if (model == null || model != BlockRenderDispatcher.INSTANCE.getBlockModel(state)) wrong++;
        }
        same("estados com outro modelo no mapa, de " + states, 0, wrong);
        same("nome do estado", "create:shaft#axis=y", shaftName());
        same("bloco que não existe", null, models.get(new ModelResourceLocation(new ResourceLocation("create", "nada"), "")));
        same("ar", null, models.get(new ModelResourceLocation(new ResourceLocation("minecraft", "air"), "")));
        check(
            "modelo pedido à parte",
            models.get(ModelProbe.Client.EXTRA) == ModelManager.INSTANCE.getModel(ModelProbe.Client.EXTRA)
                && !models.get(ModelProbe.Client.EXTRA)
                    .getQuads(null, null, new java.util.Random(), com.akashic.modern.neoforge.client.model.data.ModelData.EMPTY, null)
                    .isEmpty());
    }

    private static String shaftName() {
        return block("shaft").getStateDefinition()
            .getPossibleStates()
            .stream()
            .map(s -> BlockModelShaper.stateToModelLocation(s).toString())
            .filter(s -> s.contains("axis=y"))
            .map(s -> s.replace(",waterlogged=false", "").replace(",waterlogged=true", ""))
            .findFirst()
            .orElse(null);
    }

    private void swapped() {
        int wrong = 0;
        for (BlockState state : block("shaft").getStateDefinition()
            .getPossibleStates()) if (!(BlockRenderDispatcher.INSTANCE.getBlockModel(state) instanceof ModelProbe.Plain p)
                || p.original() instanceof ModelProbe.Plain) wrong++;
        same("estados do eixo sem a troca, ou trocados duas vezes", 0, wrong);
        check("modelo do item trocado", itemModel() instanceof ModelProbe.CodeModel);
    }

    private static BakedModel itemModel() {
        return ItemRenderer.INSTANCE.getModel(new ItemStack(ModelProbe.Client.item()), null, null, 0);
    }

    private void build() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
        x = (int) Math.floor(player.posX);
        z = (int) Math.floor(player.posZ);
        world.setWorldTime(6000);
        world.getGameRules()
            .setOrCreateGameRule("doDaylightCycle", "false");
        world.getGameRules()
            .setOrCreateGameRule("doMobSpawning", "false");
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) world.setBlock(x + dx, FLOOR, z + dz, Blocks.stone);
        for (int meta = 0; meta < 3; meta++) world.setBlock(x - 3 + meta, FLOOR + 1, z - 4, block("shaft"), meta, 3);
        BlockPos copy = new BlockPos(x + 1, FLOOR + 1, z - 4);
        world.setBlock(copy, ModelProbe.block.get().defaultBlockState(), 3);
        world.setBlock(x + 3, FLOOR + 2, z - 4, Blocks.stone);
        EntityItemFrame frame = new EntityItemFrame(world, x + 3, FLOOR + 2, z - 4, 0);
        frame.setDisplayedItem(new ItemStack(ModelProbe.Client.item()));
        world.spawnEntityInWorld(frame);
        EntityItem dropped = new EntityItem(world, x, FLOOR + 1.2, z - 2.5, new ItemStack(ModelProbe.Client.item()));
        dropped.motionX = dropped.motionY = dropped.motionZ = 0;
        dropped.delayBeforeCanPickup = 32767;
        world.spawnEntityInWorld(dropped);
        player.inventory.setInventorySlotContents(0, new ItemStack(ModelProbe.Client.item()));
        player.inventory.setInventorySlotContents(9, new ItemStack(ModelProbe.Client.item()));
        player.inventory.currentItem = 0;
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x + 0.5, FLOOR + 1, z + 0.5, 180, 10);
        mc.thePlayer.inventory.currentItem = 0;
    }

    private void shots(String when) {
        step(20, () -> {
            mc.gameSettings.thirdPersonView = 0;
            if (mc.theWorld.getTileEntity(x + 1, FLOOR + 1, z - 4) instanceof ModelProbe.Copy copy) {
                copy.material = block("brass_casing").defaultBlockState();
                copy.requestModelDataUpdate();
            } else check("entidade do bloco que imita no cliente", false);
        });
        step(2, () -> shot("cena-" + when));
        step(15, () -> mc.gameSettings.thirdPersonView = 1);
        step(2, () -> shot("terceira-" + when));
        step(10, () -> {
            mc.gameSettings.thirdPersonView = 0;
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        });
        step(2, () -> shot("inventario-" + when));
        step(5, () -> mc.displayGuiScreen(null));
    }

    private void shot(String name) {
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }

    /** Quanto as fotos de antes e depois diferem. A conclusão fica para quem olhar: o item no chão gira. */
    private void compare(String name) {
        try {
            BufferedImage a = ImageIO.read(new File("screenshots/" + name + "-antes.png"));
            BufferedImage b = ImageIO.read(new File("screenshots/" + name + "-depois.png"));
            int different = 0;
            BufferedImage diff = new BufferedImage(a.getWidth(), a.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int py = 0; py < a.getHeight(); py++) for (int px = 0; px < a.getWidth(); px++) {
                int p = a.getRGB(px, py), q = b.getRGB(px, py), worst = 0;
                for (int s = 0; s < 24; s += 8) worst = Math.max(worst, Math.abs((p >> s & 255) - (q >> s & 255)));
                if (worst > 8) different++;
                diff.setRGB(px, py, Math.min(255, worst * 4) * 0x010101);
            }
            ImageIO.write(diff, "png", new File("screenshots/" + name + "-diferenca.png"));
            System.out.println("CREATEDEV " + name + ": " + different + " pontos diferentes");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    void finished() {
        FMLCommonHandler.instance()
            .exitJava(0, false);
    }
}
