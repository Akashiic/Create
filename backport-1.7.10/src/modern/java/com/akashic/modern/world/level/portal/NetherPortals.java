package com.akashic.modern.world.level.portal;

import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.Dimensions;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.phys.Vec3;

/**
 * O outro lado de um portal do Nether. Quem procura e constrói é o {@link Teleporter} do mundo de destino, para que dê no
 * mesmo portal em que um jogador sairia. Como ele só sabe pôr alguém ao lado do portal, a entidade é usada como sonda e
 * volta ao lugar; o ponto dentro do portal é calculado aqui, na mesma posição relativa da entrada, como no jogo moderno.
 */
public final class NetherPortals {

    /** Até onde o mundo do 1.7.10 vai. */
    private static final int WORLD_LIMIT = 29999872;
    /** O Teleporter põe quem chega a no máximo esta distância do portal, na horizontal. */
    private static final int ARRIVAL_REACH = 2;
    /** Múltiplo do intervalo em que o Teleporter faz a limpeza da memória dele, e maior que a validade do que guarda. */
    private static final int FORGET_AFTER = 1000;

    /** Um portal inteiro, a partir do canto de menor coordenada. */
    private record Frame(BlockPos corner, Direction.Axis axis, int width, int height) {

        int along(BlockPos pos) {
            return axis == Direction.Axis.X ? pos.getX() - corner.getX() : pos.getZ() - corner.getZ();
        }
    }

    private NetherPortals() {}

    public static DimensionTransition destination(WorldServer level, Entity entity, BlockPos pos, BlockPortal portal) {
        boolean leaving = level.dimension() == Dimensions.NETHER;
        WorldServer target = level.getServer()
            .loadLevel(leaving ? Dimensions.OVERWORLD : Dimensions.NETHER);
        if (target == null) return null;

        double scale = level.provider.getMovementFactor() / target.provider.getMovementFactor();
        double x = limit(entity.posX * scale);
        double z = limit(entity.posZ * scale);
        Frame from = frame(level, pos, portal);
        Frame to;
        // Sem esta marca, chunks que não estão carregados aparecem vazios, e o portal seria construído neles.
        boolean loading = target.findingSpawnPoint;
        target.findingSpawnPoint = true;
        try {
            BlockPos exit = search(target, entity, x, entity.posY, z, portal);
            if (exit == null) return null;
            to = frame(target, exit, portal);
        } finally {
            target.findingSpawnPoint = loading;
        }

        double across = relative(from.along(pos) + 0.5, from.width, to.width, entity.width);
        double up = relative(pos.getY() - from.corner.getY(), from.height, to.height, entity.height, 0);
        boolean alongX = to.axis == Direction.Axis.X;
        Vec3 arrival = new Vec3(
            to.corner.getX() + (alongX ? across : 0.5),
            to.corner.getY() + up,
            to.corner.getZ() + (alongX ? 0.5 : across));

        boolean turns = from.axis != to.axis;
        Vec3 motion = entity.getDeltaMovement();
        return new DimensionTransition(
            target,
            arrival,
            turns ? new Vec3(motion.z, motion.y, -motion.x) : motion,
            entity.rotationYaw + (turns ? 90 : 0),
            entity.rotationPitch);
    }

    private static double limit(double coordinate) {
        return MathHelper.clamp_double(coordinate, -WORLD_LIMIT, WORLD_LIMIT);
    }

    /** O bloco de portal, na fileira de baixo, em que {@code entity} sairia. */
    private static BlockPos search(WorldServer target, Entity entity, double x, double y, double z,
        BlockPortal portal) {
        double oldX = entity.posX, oldY = entity.posY - entity.yOffset, oldZ = entity.posZ;
        double motionX = entity.motionX, motionY = entity.motionY, motionZ = entity.motionZ;
        float yaw = entity.rotationYaw, pitch = entity.rotationPitch;
        Teleporter teleporter = target.getDefaultTeleporter();
        try {
            for (int attempt = 0; attempt < 2; attempt++) {
                entity.setLocationAndAngles(x, y, z, yaw, pitch);
                teleporter.placeInPortal(entity, x, y, z, yaw);
                BlockPos found = nearest(target, entity, portal);
                if (found != null) return found;
                // O Teleporter lembra por alguns segundos de portais que já foram desfeitos.
                long now = target.getTotalWorldTime();
                teleporter.removeStalePortalLocations(now - now % FORGET_AFTER + 2 * FORGET_AFTER);
            }
            return null;
        } finally {
            entity.setLocationAndAngles(oldX, oldY, oldZ, yaw, pitch);
            entity.motionX = motionX;
            entity.motionY = motionY;
            entity.motionZ = motionZ;
        }
    }

    private static BlockPos nearest(World level, Entity arrived, BlockPortal portal) {
        BlockPos center = BlockPos.containing(arrived.posX, arrived.posY - arrived.yOffset, arrived.posZ);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dx = -ARRIVAL_REACH; dx <= ARRIVAL_REACH; dx++) for (int dz = -ARRIVAL_REACH; dz <= ARRIVAL_REACH; dz++) {
            BlockPos pos = center.offset(dx, 0, dz);
            if (!isPortal(level, pos, portal)) continue;
            double distance = arrived.getDistanceSq(pos.getX() + 0.5, arrived.posY, pos.getZ() + 0.5);
            if (distance < bestDistance) {
                best = pos;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static boolean isPortal(World level, BlockPos pos, BlockPortal portal) {
        return level.getBlock(pos.getX(), pos.getY(), pos.getZ()) == portal;
    }

    private static Frame frame(World level, BlockPos inside, BlockPortal portal) {
        // Um portal recém-construído pelo jogo só guarda para que lado está virado depois desta chamada.
        portal.setBlockBoundsBasedOnState(level, inside.getX(), inside.getY(), inside.getZ());
        Direction.Axis axis = level.getBlockState(inside)
            .getValue(BlockStateProperties.HORIZONTAL_AXIS);
        BlockPos corner = inside;
        while (isPortal(level, corner.below(), portal)) corner = corner.below();
        while (isPortal(level, corner.relative(axis, -1), portal)) corner = corner.relative(axis, -1);
        int width = 1, height = 1;
        while (isPortal(level, corner.relative(axis, width), portal)) width++;
        while (isPortal(level, corner.above(height), portal)) height++;
        for (int along = 0; along < width; along++) for (int up = 0; up < height; up++) {
            BlockPos pos = corner.relative(axis, along)
                .above(up);
            portal.setBlockBoundsBasedOnState(level, pos.getX(), pos.getY(), pos.getZ());
        }
        return new Frame(corner, axis, width, height);
    }

    private static double relative(double offset, int from, int to, double size) {
        return size / 2 + relative(offset - size / 2, from, to, size, 0.5 - size / 2);
    }

    /** Leva {@code offset} de um vão de {@code from} blocos para um de {@code to}, descontado o tamanho de quem passa. */
    private static double relative(double offset, int from, int to, double size, double ifTight) {
        if (from <= size || to <= size) return ifTight;
        return MathHelper.clamp_double(offset / (from - size), 0, 1) * (to - size);
    }
}
