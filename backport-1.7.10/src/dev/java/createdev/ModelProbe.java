package createdev;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.BlockEntityWithoutLevelRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.BlockModelShaper;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.client.resources.model.ModelResourceLocation;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.client.event.ModelEvent;
import com.akashic.modern.neoforge.client.event.TextureAtlasStitchedEvent;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.akashic.modern.neoforge.client.model.BakedModelWrapper;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.client.model.data.ModelProperty;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.DeferredRegister;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.loading.FMLLoader;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Troca modelos como o Create faz: um bloco que imita outro, com o material guardado na entidade de bloco, um eixo
 * embrulhado em todos os estados e um item desenhado por código. Só existe com {@code -Dcreatedev.models=true}.
 */
@Mod("createdevmodels")
public final class ModelProbe {

    static final boolean ON = Boolean.getBoolean("createdev.models");

    static DeferredHolder<Block, CopyBlock> block;
    static DeferredHolder<BlockEntityType<?>, BlockEntityType<Copy>> type;

    public ModelProbe(IEventBus bus) {
        if (!ON) return;
        DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, "createdevmodels");
        DeferredRegister<BlockEntityType<?>> types = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, "createdevmodels");
        block = blocks.register("copy", () -> new CopyBlock(ModernBlock.Properties.of()));
        type = types.register(
            "copy",
            () -> BlockEntityType.Builder.<Copy>of(Copy::new, block.get())
                .build(null));
        blocks.register(bus);
        types.register(bus);
        if (FMLLoader.getDist()
            .isClient()) Client.listen(bus);
    }

    static final class CopyBlock extends ModernBlock implements EntityBlock {

        CopyBlock(Properties properties) {
            super(properties);
        }

        @Override
        public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Copy(pos, state);
        }
    }

    static final ModelProperty<BlockState> MATERIAL = new ModelProperty<>();

    static final class Copy extends ModernBlockEntity {

        BlockState material;

        Copy(BlockPos pos, BlockState state) {
            super(type.get(), pos, state);
        }

        @Override
        public ModelData getModelData() {
            return ModelData.builder()
                .with(MATERIAL, material)
                .build();
        }
    }

    /** Fica separada para o servidor nunca carregar classes do cliente. */
    static final class Client {

        /** Se os modelos são trocados na próxima carga. */
        static volatile boolean swapping;
        static final List<String> ORDER = new ArrayList<>();
        static final Set<ItemDisplayContext> DRAWN = EnumSet.noneOf(ItemDisplayContext.class);
        static final Set<String> THREADS = ConcurrentHashMap.newKeySet();
        static final AtomicInteger COPIED = new AtomicInteger();
        static Map<ModelResourceLocation, BakedModel> models;
        static final ModelResourceLocation EXTRA = ModelResourceLocation
            .standalone(new ResourceLocation("create", "block/mechanical_press/head"));

        private Client() {}

        static void listen(IEventBus bus) {
            bus.addListener((RegisterClientExtensionsEvent event) -> {
                ORDER.add("desenhistas");
                event.registerItem(new ByCode(), item());
            });
            bus.addListener((ModelEvent.RegisterAdditional event) -> {
                ORDER.add("pedidos");
                event.register(EXTRA);
            });
            bus.addListener((ModelEvent.ModifyBakingResult event) -> {
                ORDER.add("troca");
                models = event.getModels();
                if (swapping) swap(event.getModels());
            });
            bus.addListener((TextureAtlasStitchedEvent event) -> {
                if (event.getAtlas()
                    .getTextureType() == 0) ORDER.add("atlas");
            });
            bus.addListener((ModelEvent.BakingCompleted event) -> ORDER.add("fim"));
        }

        static Item item() {
            return Item.getItemFromBlock(Block.getBlockFromName("create:cogwheel"));
        }

        private static void swap(Map<ModelResourceLocation, BakedModel> models) {
            for (ModernBlock b : List.of(block.get(), (ModernBlock) Block.getBlockFromName("create:shaft")))
                for (BlockState state : b.getStateDefinition()
                    .getPossibleStates()) models.computeIfPresent(
                        BlockModelShaper.stateToModelLocation(state),
                        (name, model) -> b == block.get() ? new CopyModel(model) : new Plain(model));
            models.computeIfPresent(
                ModelResourceLocation.inventory(new ResourceLocation("create", "cogwheel")),
                (name, model) -> new CodeModel(model));
        }
    }

    static final class Plain extends BakedModelWrapper<BakedModel> {

        Plain(BakedModel original) {
            super(original);
        }

        BakedModel original() {
            return originalModel;
        }
    }

    static final class CopyModel extends BakedModelWrapper<BakedModel> {

        CopyModel(BakedModel original) {
            super(original);
        }

        @Override
        public ModelData getModelData(IBlockAccess level, BlockPos pos, BlockState state, ModelData data) {
            return data;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data,
            RenderType type) {
            BlockState material = data.get(MATERIAL);
            if (material == null) return super.getQuads(state, side, random, data, type);
            Client.THREADS.add(
                Thread.currentThread()
                    .getName());
            Client.COPIED.incrementAndGet();
            return BlockRenderDispatcher.INSTANCE.getBlockModel(material)
                .getQuads(material, side, random, data, null);
        }
    }

    /** O mesmo que o {@code CustomRenderedItemModel} do Create. */
    static final class CodeModel extends BakedModelWrapper<BakedModel> {

        CodeModel(BakedModel original) {
            super(original);
        }

        BakedModel original() {
            return originalModel;
        }

        @Override
        public boolean isCustomRenderer() {
            return true;
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
            super.applyTransform(context, poseStack, leftHand);
            return this;
        }
    }

    /** Desenha por código exatamente o modelo original, para as fotos com e sem a troca terem de sair iguais. */
    private static final class ByCode implements IClientItemExtensions {

        private final BlockEntityWithoutLevelRenderer renderer = new BlockEntityWithoutLevelRenderer(null, null) {

            @Override
            public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                MultiBufferSource buffer, int light, int overlay) {
                Client.DRAWN.add(context);
                poseStack.pushPose();
                poseStack.translate(0.5F, 0.5F, 0.5F);
                BakedModel original = ((CodeModel) ItemRenderer.INSTANCE.getModel(stack, null, null, 0)).original();
                ItemRenderer.INSTANCE
                    .render(stack, ItemDisplayContext.NONE, false, poseStack, buffer, light, overlay, original);
                poseStack.popPose();
            }
        };

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return renderer;
        }
    }
}
