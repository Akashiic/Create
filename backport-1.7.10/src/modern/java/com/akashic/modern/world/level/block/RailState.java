package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BlockRailBase;
import net.minecraft.world.World;

/** Liga um trilho reto aos vizinhos e escolhe a forma dele, contando também os trilhos do 1.7.10. */
public class RailState {

    private static final Direction[] ORDER = { Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST };

    private final World level;
    private final BlockPos pos;
    private BlockState state;
    private final List<BlockPos> connections = new ArrayList<>();

    public RailState(World level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos;
        this.state = state;
        connect(shape(state));
    }

    private static RailShape shape(BlockState state) {
        if (state.getBlock() instanceof BaseRailBlock rail) return state.getValue(rail.getShapeProperty());
        BlockRailBase rail = (BlockRailBase) state.getBlock();
        int meta = state.getMeta();
        if (rail.isPowered()) meta &= 7;
        return RailShape.values()[meta];
    }

    private boolean isStraight() {
        return state.getBlock() instanceof BaseRailBlock rail ? rail.isStraight()
            : ((BlockRailBase) state.getBlock()).isPowered();
    }

    private void set(RailShape shape) {
        if (state.getBlock() instanceof BaseRailBlock rail) state = state.setValue(rail.getShapeProperty(), shape);
        else {
            int keep = isStraight() ? state.getMeta() & 8 : 0;
            state = BlockState.of(state.getBlock(), shape.ordinal() | keep);
        }
    }

    private void connect(RailShape shape) {
        connections.clear();
        Direction a;
        Direction b;
        Direction up = null;
        switch (shape) {
            case NORTH_SOUTH -> {
                a = Direction.NORTH;
                b = Direction.SOUTH;
            }
            case EAST_WEST -> {
                a = Direction.WEST;
                b = Direction.EAST;
            }
            case ASCENDING_EAST -> {
                a = Direction.WEST;
                b = up = Direction.EAST;
            }
            case ASCENDING_WEST -> {
                a = up = Direction.WEST;
                b = Direction.EAST;
            }
            case ASCENDING_NORTH -> {
                a = up = Direction.NORTH;
                b = Direction.SOUTH;
            }
            case ASCENDING_SOUTH -> {
                a = Direction.NORTH;
                b = up = Direction.SOUTH;
            }
            case SOUTH_EAST -> {
                a = Direction.EAST;
                b = Direction.SOUTH;
            }
            case SOUTH_WEST -> {
                a = Direction.WEST;
                b = Direction.SOUTH;
            }
            case NORTH_WEST -> {
                a = Direction.WEST;
                b = Direction.NORTH;
            }
            default -> {
                a = Direction.EAST;
                b = Direction.NORTH;
            }
        }
        for (Direction side : new Direction[] { a, b })
            connections.add(side == up ? pos.relative(side).above() : pos.relative(side));
    }

    private RailState neighbor(BlockPos at) {
        for (BlockPos p : new BlockPos[] { at, at.above(), at.below() }) {
            BlockState found = level.getBlockState(p);
            if (BaseRailBlock.isRail(found)) return new RailState(level, p, found);
        }
        return null;
    }

    private void removeSoftConnections() {
        for (int i = 0; i < connections.size(); i++) {
            RailState other = neighbor(connections.get(i));
            if (other != null && other.connectsTo(this)) connections.set(i, other.pos);
            else connections.remove(i--);
        }
    }

    private boolean connectsTo(RailState other) {
        return hasConnection(other.pos);
    }

    private boolean hasConnection(BlockPos at) {
        for (BlockPos c : connections) if (c.getX() == at.getX() && c.getZ() == at.getZ()) return true;
        return false;
    }

    private boolean canConnectTo(RailState other) {
        return connectsTo(other) || connections.size() != 2;
    }

    private boolean hasNeighborRail(BlockPos at) {
        RailState other = neighbor(at);
        if (other == null) return false;
        other.removeSoftConnections();
        return other.canConnectTo(this);
    }

    private RailShape choose(boolean[] side, boolean curves) {
        boolean n = side[0];
        boolean s = side[1];
        boolean w = side[2];
        boolean e = side[3];
        RailShape shape = null;
        if ((n || s) && !w && !e) shape = RailShape.NORTH_SOUTH;
        if ((w || e) && !n && !s) shape = RailShape.EAST_WEST;
        if (curves && !isStraight()) {
            if (s && e && !n && !w) shape = RailShape.SOUTH_EAST;
            if (s && w && !n && !e) shape = RailShape.SOUTH_WEST;
            if (n && w && !s && !e) shape = RailShape.NORTH_WEST;
            if (n && e && !s && !w) shape = RailShape.NORTH_EAST;
        }
        return shape;
    }

    private RailShape slope(RailShape shape) {
        if (state.getBlock() instanceof BaseRailBlock rail && !rail.canMakeSlopes(state, level, pos)) return shape;
        if (shape == RailShape.NORTH_SOUTH) {
            if (BaseRailBlock.isRail(level, pos.north().above())) shape = RailShape.ASCENDING_NORTH;
            if (BaseRailBlock.isRail(level, pos.south().above())) shape = RailShape.ASCENDING_SOUTH;
        } else if (shape == RailShape.EAST_WEST) {
            if (BaseRailBlock.isRail(level, pos.east().above())) shape = RailShape.ASCENDING_EAST;
            if (BaseRailBlock.isRail(level, pos.west().above())) shape = RailShape.ASCENDING_WEST;
        }
        return shape;
    }

    private void connectTo(RailState other) {
        connections.add(other.pos);
        boolean[] side = new boolean[4];
        for (int i = 0; i < 4; i++) side[i] = hasConnection(pos.relative(ORDER[i]));
        RailShape shape = choose(side, true);
        set(shape == null ? RailShape.NORTH_SOUTH : slope(shape));
        level.setBlock(pos, state, 3);
    }

    /** Encaixa o trilho entre os vizinhos. {@code preferred} vale quando não há com o que ligar. */
    public RailState place(boolean powered, boolean alwaysPlace, RailShape preferred) {
        boolean[] side = new boolean[4];
        for (int i = 0; i < 4; i++) side[i] = hasNeighborRail(pos.relative(ORDER[i]));
        RailShape shape = choose(side, true);
        if (shape == null) {
            boolean ns = side[0] || side[1];
            boolean we = side[2] || side[3];
            if (ns && we) shape = preferred;
            else if (ns) shape = RailShape.NORTH_SOUTH;
            else if (we) shape = RailShape.EAST_WEST;
            if (!isStraight()) {
                RailShape[] order = powered
                    ? new RailShape[] { RailShape.SOUTH_EAST, RailShape.SOUTH_WEST, RailShape.NORTH_EAST,
                        RailShape.NORTH_WEST }
                    : new RailShape[] { RailShape.NORTH_WEST, RailShape.NORTH_EAST, RailShape.SOUTH_WEST,
                        RailShape.SOUTH_EAST };
                for (RailShape curve : order) if (joins(curve, side)) shape = curve;
            }
        }
        shape = shape == null ? preferred : slope(shape);
        connect(shape);
        set(shape);
        if (!alwaysPlace && level.getBlockState(pos)
            .equals(state)) return this;
        level.setBlock(pos, state, 3);
        for (BlockPos connection : List.copyOf(connections)) {
            RailState other = neighbor(connection);
            if (other == null) continue;
            other.removeSoftConnections();
            // Também quando já estavam ligados: o vizinho pode ter de subir até este.
            if (other.canConnectTo(this)) other.connectTo(this);
        }
        return this;
    }

    private static boolean joins(RailShape curve, boolean[] side) {
        return switch (curve) {
            case SOUTH_EAST -> side[1] && side[3];
            case SOUTH_WEST -> side[1] && side[2];
            case NORTH_WEST -> side[0] && side[2];
            case NORTH_EAST -> side[0] && side[3];
            default -> false;
        };
    }

    public BlockState getState() {
        return state;
    }
}
