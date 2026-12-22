package createdev;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelBakery;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Blocos do próprio 1.7.10 desenhados pelos modelos do port, à direita, ao lado dos de verdade, à esquerda. Os dois
 * lados devem sair iguais, fora a luz suave e o verde da grama e das folhas: para o mundo do jogo, e só para ele, a
 * Angelica responde a cor de outro bioma a quem não é um chunk.
 */
public class LegacyBlockScene {

    private static final int WIDTH = 8;
    private static final int GAP = 10;

    private static List<BlockPos> blocks = List.of();
    private static BlockPos origin = BlockPos.ZERO;
    private int ticks = -1;

    public LegacyBlockScene() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.hideGUI = true;
            mc.gameSettings.renderDistanceChunks = 4;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            mc.launchIntegratedServer("antigos" + System.currentTimeMillis(), "antigos", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) build();
        if (ticks == 120) ScreenScene.shot("blocos-antigos");
        if (ticks == 121) look(mc.thePlayer, 9.5, 9, 13, 50);
        if (ticks == 135) ScreenScene.shot("blocos-antigos-de-cima");
        if (ticks == 136) look(mc.thePlayer, 14.5, 1.5, 9, 10);
        if (ticks == 150) ScreenScene.shot("blocos-antigos-de-perto");
        if (ticks == 155) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private static void look(EntityClientPlayerMP player, double x, double y, double z, float pitch) {
        player.setLocationAndAngles(origin.getX() + x, origin.getY() + y + 1.62, origin.getZ() + z, 180, pitch);
    }

    private static void build() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
        world.setWorldTime(6000);
        origin = new BlockPos((int) player.posX - 10, 4, (int) player.posZ - 12);
        Object[][] rows = {
            { Blocks.stone, 0, Blocks.grass, 0, Blocks.log, 0, Blocks.log, 4, Blocks.leaves, 0, Blocks.glass, 0,
                Blocks.stained_glass, 14, Blocks.furnace, 3 },
            { Blocks.fence, 0, Blocks.fence, 0, Blocks.cobblestone_wall, 0, Blocks.iron_bars, 0, Blocks.iron_bars, 0,
                Blocks.oak_stairs, 0, Blocks.oak_stairs, 5, Blocks.stone_slab, 0 },
            { Blocks.tallgrass, 1, Blocks.red_flower, 0, Blocks.torch, 5, Blocks.rail, 1, Blocks.lever, 5,
                Blocks.anvil, 0, Blocks.hopper, 0, Blocks.cauldron, 2 },
            { Blocks.water, 0, Blocks.water, 0, Blocks.lava, 0, Blocks.cactus, 0, Blocks.redstone_wire, 9,
                Blocks.redstone_wire, 9, Blocks.unpowered_repeater, 0, Blocks.piston, 2 } };
        List<BlockPos> placed = new ArrayList<>();
        for (int row = 0; row < rows.length; row++) for (int i = 0; i < WIDTH; i++) {
            BlockPos pos = origin.offset(i, 0, row * 2);
            Block block = (Block) rows[row][i * 2];
            // Sem avisar os vizinhos, para a água não correr nem o cacto cair.
            world.setBlock(pos.getX(), pos.getY(), pos.getZ(), block, (Integer) rows[row][i * 2 + 1], 2);
            placed.add(pos);
        }
        blocks = placed;
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler
            .setPlayerLocation(origin.getX() + 9.5, origin.getY() + 3.5, origin.getZ() + 15, 180, 22);
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        if (blocks.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        World level = mc.theWorld;
        EntityClientPlayerMP player = mc.thePlayer;
        float t = event.partialTicks;
        mc.entityRenderer.enableLightmap(t);
        PoseStack pose = new PoseStack();
        pose.translate(
            GAP - (player.lastTickPosX + (player.posX - player.lastTickPosX) * t),
            -(player.lastTickPosY + (player.posY - player.lastTickPosY) * t),
            -(player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * t));
        MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();
        BlockRenderDispatcher dispatcher = BlockRenderDispatcher.INSTANCE;
        Random random = new Random();
        for (BlockPos pos : blocks) {
            BlockState state = level.getBlockState(pos);
            pose.pushPose();
            if (!state.getFluidState()
                .isEmpty()) {
                pose.translate(pos.getX() & ~15, pos.getY() & ~15, pos.getZ() & ~15);
                RenderType type = ItemBlockRenderTypes.getRenderLayer(state.getFluidState());
                dispatcher.renderLiquid(
                    pos,
                    level,
                    new Posed(buffer.getBuffer(type), pose.last()),
                    state,
                    state.getFluidState());
            } else {
                pose.translate(pos.getX(), pos.getY(), pos.getZ());
                BakedModel model = dispatcher.getBlockModel(state);
                ModelData data = model.getModelData(level, pos, state, ModelData.EMPTY);
                for (RenderType type : model.getRenderTypes(state, random, data)) dispatcher.getModelRenderer()
                    .tesselateBlock(
                        level,
                        model,
                        state,
                        pos,
                        pose,
                        buffer.getBuffer(type),
                        true,
                        random,
                        0,
                        0,
                        data,
                        type);
                if (state.is(Blocks.furnace)) dispatcher.renderBreakingTexture(
                    state,
                    pos,
                    level,
                    pose,
                    new SheetedDecalTextureGenerator(
                        buffer.getBuffer(ModelBakery.DESTROY_TYPES.get(6)),
                        pose.last(),
                        1));
            }
            pose.popPose();
        }
        buffer.endBatch();
        mc.entityRenderer.disableLightmap(t);
    }

    /** O líquido chega já fora da pose, como para quem monta um chunk. */
    private record Posed(VertexConsumer out, PoseStack.Pose pose) implements VertexConsumer {

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(pose, x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            out.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            out.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            out.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            out.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            out.setNormal(pose, x, y, z);
            return this;
        }
    }
}
