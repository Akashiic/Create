package com.simibubi.create.content.kinetics.base;

import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.world.level.block.state.BlockState;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;

/** Do desenho instanciado do original, só as contas que os renderizadores comuns usam. */
public final class KineticBlockEntityVisual {

    private KineticBlockEntityVisual() {}

    public static float rotationOffset(BlockState state, Axis axis, Vec3i pos) {
        if (shouldOffset(axis, pos)) return 22.5f;
        return ICogWheel.isLargeCog(state) ? 11.25f : 0;
    }

    /** Alterna entre vizinhos no plano da rotação, para os dentes se encaixarem. */
    public static boolean shouldOffset(Axis axis, Vec3i pos) {
        int x = axis == Axis.X ? 0 : pos.getX();
        int y = axis == Axis.Y ? 0 : pos.getY();
        int z = axis == Axis.Z ? 0 : pos.getZ();
        return (x + y + z) % 2 == 0;
    }

    public static Axis rotationAxis(BlockState state) {
        return state.getBlock() instanceof IRotate irotate ? irotate.getRotationAxis(state) : Axis.Y;
    }
}
