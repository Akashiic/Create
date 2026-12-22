package com.akashic.modern.world.level;

import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** O que um raio lançado no mundo acerta. */
public class ClipContext {

    private final Vec3 from;
    private final Vec3 to;
    private final Block block;
    private final Fluid fluid;
    private final CollisionContext collisionContext;

    public ClipContext(Vec3 from, Vec3 to, Block block, Fluid fluid, Entity entity) {
        this(from, to, block, fluid, entity == null ? CollisionContext.empty() : CollisionContext.of(entity));
    }

    public ClipContext(Vec3 from, Vec3 to, Block block, Fluid fluid, CollisionContext context) {
        this.from = from;
        this.to = to;
        this.block = block;
        this.fluid = fluid;
        collisionContext = context;
    }

    public Vec3 getFrom() {
        return from;
    }

    public Vec3 getTo() {
        return to;
    }

    public VoxelShape getBlockShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return block == Block.COLLIDER ? state.getCollisionShape(level, pos, collisionContext)
            : state.getShape(level, pos, collisionContext);
    }

    public VoxelShape getFluidShape(FluidState state, IBlockAccess level, BlockPos pos) {
        return fluid.canPick(state) ? state.getShape(level, pos) : Shapes.empty();
    }

    public enum Block {
        COLLIDER,
        OUTLINE,
        VISUAL,
        FALLDAMAGE_RESETTING
    }

    public enum Fluid {

        NONE(state -> false),
        SOURCE_ONLY(FluidState::isSource),
        ANY(state -> !state.isEmpty()),
        WATER(state -> !state.isEmpty());

        private final Predicate<FluidState> test;

        Fluid(Predicate<FluidState> test) {
            this.test = test;
        }

        public boolean canPick(FluidState state) {
            return test.test(state);
        }
    }
}
