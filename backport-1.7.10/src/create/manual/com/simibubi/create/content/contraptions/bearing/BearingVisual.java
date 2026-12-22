package com.simibubi.create.content.contraptions.bearing;

import org.joml.Quaternionf;

import com.akashic.modern.core.Direction;
import com.akashic.modern.math.Axis;

import net.createmod.catnip.math.AngleHelper;

/** Do desenho instanciado do original, só a conta que outros usam. */
final class BearingVisual {

    private BearingVisual() {}

    static Quaternionf getBlockStateOrientation(Direction facing) {
        Quaternionf orientation = facing.getAxis()
            .isHorizontal() ? Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing.getOpposite()))
                : new Quaternionf();
        return orientation.mul(Axis.XP.rotationDegrees(-90 - AngleHelper.verticalAngle(facing)));
    }
}
