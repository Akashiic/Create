package com.akashic.modern.commands.arguments.coordinates;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

/**
 * Posição digitada: números, relativa a quem manda ({@code ~}) ou à direção em que ele olha ({@code ^}).
 *
 * @param local verdadeiro para {@code ^}: esquerda, cima e frente
 */
public record Coordinates(double x, double y, double z, boolean relativeX, boolean relativeY, boolean relativeZ,
    boolean local) {

    static Coordinates parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        boolean local = reader.canRead() && reader.peek() == '^';
        double[] values = new double[3];
        boolean[] relative = new boolean[3];
        for (int i = 0; i < 3; i++) {
            if (i > 0) {
                if (!reader.canRead() || reader.peek() != ' ') {
                    reader.setCursor(start);
                    throw BlockPosArgument.ERROR_NOT_COMPLETE.createWithContext(reader);
                }
                reader.skip();
            }
            if (!reader.canRead()) throw BlockPosArgument.ERROR_EXPECTED.createWithContext(reader);
            char c = reader.peek();
            if (c == '^' != local) {
                reader.setCursor(start);
                throw BlockPosArgument.ERROR_MIXED_TYPE.createWithContext(reader);
            }
            relative[i] = c == '~';
            if (local || relative[i]) {
                reader.skip();
                if (reader.canRead() && reader.peek() != ' ') values[i] = reader.readDouble();
            } else values[i] = reader.readInt();
        }
        return new Coordinates(values[0], values[1], values[2], relative[0], relative[1], relative[2], local);
    }

    public Vec3 getPosition(CommandSourceStack source) {
        Vec3 at = source.getPosition();
        if (!local) return new Vec3(relativeX ? at.x + x : x, relativeY ? at.y + y : y, relativeZ ? at.z + z : z);
        float pitch = source.getRotation().x, yaw = source.getRotation().y;
        float turn = (yaw + 90) * Mth.DEG_TO_RAD, tilt = -pitch * Mth.DEG_TO_RAD, over = (90 - pitch) * Mth.DEG_TO_RAD;
        Vec3 front = new Vec3(Mth.cos(turn) * Mth.cos(tilt), Mth.sin(tilt), Mth.sin(turn) * Mth.cos(tilt));
        Vec3 up = new Vec3(Mth.cos(turn) * Mth.cos(over), Mth.sin(over), Mth.sin(turn) * Mth.cos(over));
        // Esquerda é o produto vetorial dos dois, com o sinal trocado.
        double lx = -(front.y * up.z - front.z * up.y), ly = -(front.z * up.x - front.x * up.z),
            lz = -(front.x * up.y - front.y * up.x);
        return new Vec3(
            at.x + front.x * z + up.x * y + lx * x,
            at.y + front.y * z + up.y * y + ly * x,
            at.z + front.z * z + up.z * y + lz * x);
    }

    public BlockPos getBlockPos(CommandSourceStack source) {
        return BlockPos.containing(getPosition(source));
    }
}
