package com.akashic.modern.client.renderer.blockentity;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.client.registry.ClientRegistry;

/**
 * Renderizadores por tipo de entidade de bloco. O 1.7.10 os procura pela classe, então registra-se um só para todas
 * as entidades do port, que repassa para o do tipo.
 */
public final class BlockEntityRenderers extends TileEntitySpecialRenderer {

    private static final Map<BlockEntityType<?>, BlockEntityRendererProvider<?>> PROVIDERS = new IdentityHashMap<>();
    private static final Map<BlockEntityType<?>, BlockEntityRenderer<?>> RENDERERS = new IdentityHashMap<>();

    private static final Map<TileEntitySpecialRenderer, LegacyBlockEntityRenderer> LEGACY = new IdentityHashMap<>();

    private final MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();

    private BlockEntityRenderers() {}

    public static void init() {
        register(BlockEntityType.CAMPFIRE, context -> new CampfireRenderer());
        register(BlockEntityType.BELL, context -> new BellRenderer());
        register(BlockEntityType.LECTERN, context -> new LecternRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(ModernBlockEntity.class, new BlockEntityRenderers());
        ModernBlockEntity.renderDistance = be -> {
            BlockEntityRenderer<TileEntity> renderer = get(be);
            return renderer == null ? 0 : renderer.getViewDistance();
        };
        ModernBlockEntity.renderBounds = be -> {
            BlockEntityRenderer<TileEntity> renderer = get(be);
            return renderer == null ? be.getRenderBounds() : renderer.getRenderBoundingBox(be);
        };
    }

    public static <T extends TileEntity> void register(BlockEntityType<? extends T> type,
        BlockEntityRendererProvider<T> provider) {
        PROVIDERS.put(type, provider);
        RENDERERS.remove(type);
    }

    /** O renderizador de {@code be}, ou {@code null} se ela não tiver. */
    @SuppressWarnings("unchecked")
    public static <T extends TileEntity> BlockEntityRenderer<T> get(T be) {
        BlockEntityType<?> type = be.getType();
        BlockEntityRenderer<?> renderer = RENDERERS.get(type);
        if (renderer == null) {
            BlockEntityRendererProvider<?> provider = PROVIDERS.get(type);
            if (provider == null) return (BlockEntityRenderer<T>) legacy(be);
            RENDERERS.put(type, renderer = provider.create(new BlockEntityRendererProvider.Context()));
        }
        return (BlockEntityRenderer<T>) renderer;
    }

    private static BlockEntityRenderer<TileEntity> legacy(TileEntity be) {
        TileEntitySpecialRenderer legacy = TileEntityRendererDispatcher.instance.getSpecialRenderer(be);
        if (legacy == null || legacy instanceof BlockEntityRenderers) return null;
        return LEGACY.computeIfAbsent(legacy, LegacyBlockEntityRenderer::new);
    }

    @Override
    public void renderTileEntityAt(TileEntity be, double x, double y, double z, float partialTicks) {
        BlockEntityRenderer<TileEntity> renderer = get(be);
        if (renderer == null) return;
        TileEntityRendererDispatcher view = TileEntityRendererDispatcher.instance;
        if (be.hasLevel() && !renderer.shouldRender(be, new Vec3(view.field_147560_j, view.field_147561_k, view.field_147558_l)))
            return;
        int light = be.hasLevel() ? LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos())
            : LightTexture.FULL_BRIGHT;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        try {
            renderer.render(be, partialTicks, new PoseStack(), buffer, light, OverlayTexture.NO_OVERLAY);
        } finally {
            buffer.endBatch();
            GL11.glPopMatrix();
        }
    }
}
