package com.akashic.modern.world.level.material;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockIce;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockReed;
import net.minecraft.block.BlockSign;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.LiquidBlockContainer;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Escoamento de fluidos com as regras do jogo moderno: níveis de 8 a 1, queda antes de espalhar e busca da descida mais
 * próxima. Os fluidos do port correm por aqui. A água e a lava continuam com o código do 1.7.10; para elas só é usado o
 * cálculo de {@link #newLiquid}.
 */
public final class FluidFlow {

    private static final List<Direction> HORIZONTAL = List
        .of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    private static final int FAR = 1000;
    /** Diferença entre a altura do bloco cheio e a de um fluido que cai do vizinho para baixo. */
    private static final float FULL_HEIGHT = 8 / 9F;

    private FluidFlow() {}

    /** Um passo do fluido em {@code pos}: ajusta o próprio nível e depois se espalha. */
    public static void tick(World level, BlockPos pos, FluidState state) {
        Fluid fluid = state.getType();
        if (!state.isSource()) {
            FluidState now = newLiquid(level, pos, level.getBlockState(pos), fluid);
            if (now.isEmpty()) {
                level.setBlock(pos, BlockState.of(Blocks.air), 3);
                return;
            }
            if (!now.equals(state)) {
                state = now;
                BlockState block = now.createLegacyBlock();
                level.setBlock(pos, block, 2);
                level.scheduleTick(pos, now.getType(), fluid.getTickDelay(level));
                level.updateNeighborsAt(pos, block.getBlock());
            }
        }
        spread(level, pos, state);
    }

    private static void spread(World level, BlockPos pos, FluidState state) {
        Fluid fluid = state.getType();
        BlockState block = level.getBlockState(pos);
        BlockPos below = pos.below();
        BlockState blockBelow = level.getBlockState(below);
        FluidState falling = newLiquid(level, below, blockBelow, fluid);
        if (canSpreadTo(level, pos, block, Direction.DOWN, below, blockBelow, falling.getType())) {
            spreadTo(level, below, blockBelow, falling);
            if (sourcesAround(level, pos, fluid) >= 3) spreadToSides(level, pos, state, block);
        } else if (state.isSource() || !isHole(level, fluid, pos, block, below, blockBelow))
            spreadToSides(level, pos, state, block);
    }

    private static void spreadToSides(World level, BlockPos pos, FluidState state, BlockState block) {
        int amount = state.falling() ? 7 : state.getAmount() - state.getType()
            .getDropOff(level);
        if (amount <= 0) return;
        for (Map.Entry<Direction, FluidState> e : bestSides(level, pos, block, state.getType()).entrySet()) {
            BlockPos side = pos.relative(e.getKey());
            BlockState there = level.getBlockState(side);
            if (canSpreadTo(
                level,
                pos,
                block,
                e.getKey(),
                side,
                there,
                e.getValue()
                    .getType()))
                spreadTo(level, side, there, e.getValue());
        }
    }

    /** O que o fluido deixaria em {@code pos}, a julgar pelos vizinhos. */
    public static FluidState newLiquid(World level, BlockPos pos, BlockState state, Fluid fluid) {
        int highest = 0;
        int sources = 0;
        for (Direction side : HORIZONTAL) {
            BlockPos next = pos.relative(side);
            BlockState there = level.getBlockState(next);
            FluidState flow = there.getFluidState();
            if (!flow.getType()
                .isSame(fluid) || !canPass(level, side, pos, state, next, there)) continue;
            if (flow.isSource()) sources++;
            highest = Math.max(highest, flow.getAmount());
        }
        if (sources >= 2 && fluid.canConvertToSource(level)) {
            BlockState below = level.getBlockState(pos.below());
            FluidState flow = below.getFluidState();
            if (below.isSolid() || flow.isSource() && flow.getType()
                .isSame(fluid)) return fluid.getSource(false);
        }
        BlockPos above = pos.above();
        BlockState blockAbove = level.getBlockState(above);
        if (blockAbove.getFluidState()
            .getType()
            .isSame(fluid) && canPass(level, Direction.UP, pos, state, above, blockAbove)) return fluid.getFlowing(8, true);
        int amount = highest - fluid.getDropOff(level);
        return amount <= 0 ? FluidState.EMPTY : fluid.getFlowing(amount, false);
    }

    /** Lados para onde correr: os que chegam mais depressa a uma queda, ou todos se não houver queda por perto. */
    private static Map<Direction, FluidState> bestSides(World level, BlockPos pos, BlockState block, Fluid fluid) {
        int nearest = FAR;
        Map<Direction, FluidState> best = new EnumMap<>(Direction.class);
        for (Direction side : HORIZONTAL) {
            BlockPos next = pos.relative(side);
            BlockState there = level.getBlockState(next);
            FluidState flow = newLiquid(level, next, there, fluid);
            if (!canRunThrough(level, flow.getType(), fluid, pos, block, side, next, there)) continue;
            BlockPos below = next.below();
            int distance = isHole(level, fluid, next, there, below, level.getBlockState(below)) ? 0
                : slopeDistance(level, next, 1, side.getOpposite(), there, fluid);
            if (distance < nearest) best.clear();
            if (distance <= nearest) {
                best.put(side, flow);
                nearest = distance;
            }
        }
        return best;
    }

    private static int slopeDistance(World level, BlockPos pos, int depth, Direction from, BlockState block,
        Fluid fluid) {
        int nearest = FAR;
        for (Direction side : HORIZONTAL) {
            if (side == from) continue;
            BlockPos next = pos.relative(side);
            BlockState there = level.getBlockState(next);
            if (!canRunThrough(level, fluid.getFlowing(), fluid, pos, block, side, next, there)) continue;
            BlockPos below = next.below();
            if (isHole(level, fluid, next, there, below, level.getBlockState(below))) return depth;
            if (depth < fluid.getSlopeFindDistance(level))
                nearest = Math.min(nearest, slopeDistance(level, next, depth + 1, side.getOpposite(), there, fluid));
        }
        return nearest;
    }

    private static boolean isHole(World level, Fluid fluid, BlockPos pos, BlockState block, BlockPos below,
        BlockState blockBelow) {
        if (!canPass(level, Direction.DOWN, pos, block, below, blockBelow)) return false;
        return blockBelow.getFluidState()
            .getType()
            .isSame(fluid) || canHold(level, below, blockBelow, fluid.getFlowing());
    }

    /** @param carried o que chegaria lá, que é o que o bloco precisa aceitar */
    private static boolean canRunThrough(World level, Fluid carried, Fluid fluid, BlockPos pos, BlockState block,
        Direction side, BlockPos next, BlockState there) {
        FluidState flow = there.getFluidState();
        boolean ownSource = flow.isSource() && flow.getType()
            .isSame(fluid);
        return !ownSource && canPass(level, side, pos, block, next, there) && canHold(level, next, there, carried);
    }

    private static int sourcesAround(World level, BlockPos pos, Fluid fluid) {
        int count = 0;
        for (Direction side : HORIZONTAL) {
            FluidState flow = level.getFluidState(pos.relative(side));
            if (flow.isSource() && flow.getType()
                .isSame(fluid)) count++;
        }
        return count;
    }

    private static boolean canSpreadTo(World level, BlockPos pos, BlockState block, Direction side, BlockPos next,
        BlockState there, Fluid fluid) {
        return canBeReplacedWith(level, next, there.getFluidState(), fluid, side)
            && canPass(level, side, pos, block, next, there)
            && canHold(level, next, there, fluid);
    }

    /** Diz se o fluido que já está em {@code pos} cede o lugar a outro que chega vindo de {@code side}. */
    public static boolean canBeReplacedWith(IBlockAccess level, BlockPos pos, FluidState there, Fluid incoming,
        Direction side) {
        if (there.isEmpty()) return true;
        Fluid old = there.getType()
            .getSource();
        if (old == Fluids.LAVA)
            return there.getHeight(level, pos) >= 4 / 9F && incoming.getSource() == Fluids.WATER;
        return side == Direction.DOWN && !old.isSame(incoming);
    }

    /** Diz se as formas dos dois blocos deixam passagem na face entre eles. */
    private static boolean canPass(World level, Direction side, BlockPos pos, BlockState block, BlockPos next,
        BlockState there) {
        VoxelShape here = block.getCollisionShape(level, pos);
        if (Shapes.isBlock(here)) return false;
        VoxelShape beyond = there.getCollisionShape(level, next);
        if (Shapes.isBlock(beyond)) return false;
        if (here.isEmpty() && beyond.isEmpty()) return true;
        return !Shapes.isBlock(Shapes.or(here.getFaceShape(side), beyond.getFaceShape(side.getOpposite())));
    }

    private static boolean canHold(World level, BlockPos pos, BlockState state, Fluid fluid) {
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer container)
            return container.canPlaceLiquid(null, level, pos, state, fluid);
        if (block instanceof BlockDoor || block instanceof BlockSign
            || block instanceof BlockLadder
            || block instanceof BlockReed) return false;
        return state.getMaterial() != Material.portal && !state.blocksMotion();
    }

    private static void spreadTo(World level, BlockPos pos, BlockState state, FluidState fluid) {
        if (state.getBlock() instanceof LiquidBlockContainer container) {
            container.placeLiquid(level, pos, state, fluid);
            return;
        }
        if (!state.isAir() && state.getFluidState()
            .isEmpty())
            state.getBlock()
                .dropBlockAsItem(level, pos.getX(), pos.getY(), pos.getZ(), state.getMeta(), 0);
        level.setBlock(pos, fluid.createLegacyBlock(), 3);
    }

    /** Direção da correnteza. */
    static Vec3 flow(IBlockAccess level, BlockPos pos, FluidState state) {
        double x = 0;
        double z = 0;
        for (Direction side : HORIZONTAL) {
            BlockPos next = pos.relative(side);
            FluidState flow = level.getFluidState(next);
            if (!affects(state, flow)) continue;
            float height = flow.getOwnHeight();
            float slope = 0;
            if (height == 0) {
                if (!level.getBlockState(next)
                    .blocksMotion()) {
                    FluidState below = level.getFluidState(next.below());
                    if (affects(state, below) && below.getOwnHeight() > 0)
                        slope = state.getOwnHeight() - (below.getOwnHeight() - FULL_HEIGHT);
                }
            } else slope = state.getOwnHeight() - height;
            x += side.getStepX() * slope;
            z += side.getStepZ() * slope;
        }
        Vec3 flow = new Vec3(x, 0, z);
        if (state.falling()) for (Direction side : HORIZONTAL) {
            BlockPos next = pos.relative(side);
            if (isWall(level, next, side, state) || isWall(level, next.above(), side, state)) {
                flow = flow.normalize()
                    .add(0, -6, 0);
                break;
            }
        }
        return flow.normalize();
    }

    private static boolean affects(FluidState state, FluidState neighbor) {
        return neighbor.isEmpty() || neighbor.getType()
            .isSame(state.getType());
    }

    private static boolean isWall(IBlockAccess level, BlockPos pos, Direction side, FluidState state) {
        BlockState there = level.getBlockState(pos);
        if (there.getFluidState()
            .getType()
            .isSame(state.getType()) || there.getBlock() instanceof BlockIce) return false;
        return there.isFaceSturdy(level, pos, side);
    }
}
