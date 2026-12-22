package net.createmod.catnip.render;

import java.util.Random;

import com.akashic.modern.blaze3d.vertex.MeshData;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.state.BlockState;

import dev.engine_room.flywheel.lib.model.baked.EmptyVirtualBlockGetter;
import net.createmod.ponder.render.VirtualRenderHelper;

/** Transforma modelos em malhas prontas para girar e colorir, direto dos quads. */
public class SuperBufferFactory {

    private static final Direction[] SIDES = Direction.values();

    private static SuperBufferFactory instance = new SuperBufferFactory();

    public static SuperBufferFactory getInstance() {
        return instance;
    }

    static void setInstance(SuperBufferFactory factory) {
        instance = factory;
    }

    public SuperByteBuffer create(MeshData data) {
        return new ShadeSeparatingSuperByteBuffer(new MutableTemplateMesh(data).toImmutable());
    }

    public SuperByteBuffer createForBlock(BlockState state) {
        return createForBlock(BlockRenderDispatcher.INSTANCE.getBlockModel(state), state);
    }

    public SuperByteBuffer createForBlock(BakedModel model, BlockState state) {
        return createForBlock(model, state, new PoseStack());
    }

    public SuperByteBuffer createForBlock(BakedModel model, BlockState state, PoseStack poseStack) {
        SuperByteBufferBuilder builder = new SuperByteBufferBuilder();
        builder.prepare();
        PoseStack.Pose pose = (poseStack == null ? new PoseStack() : poseStack).last();
        ModelData data = model
            .getModelData(EmptyVirtualBlockGetter.FULL_DARK, BlockPos.ZERO, state, VirtualRenderHelper.VIRTUAL_DATA);
        Random random = new Random();
        long seed = state.getSeed(BlockPos.ZERO);
        for (int i = 0; i <= SIDES.length; i++) {
            random.setSeed(seed);
            for (BakedQuad quad : model
                .getQuads(state, i == SIDES.length ? null : SIDES[i], random, data, null)) builder.add(pose, quad);
        }
        return builder.build();
    }
}
