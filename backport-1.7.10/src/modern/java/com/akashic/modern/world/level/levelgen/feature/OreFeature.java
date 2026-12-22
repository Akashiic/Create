package com.akashic.modern.world.level.levelgen.feature;

import java.util.BitSet;
import java.util.Random;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.SectionPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.chunk.BulkSectionAccess;
import com.akashic.modern.world.level.chunk.LevelChunkSection;
import com.akashic.modern.world.level.levelgen.Heightmap;
import com.akashic.modern.world.level.levelgen.feature.configurations.OreConfiguration;
import com.akashic.modern.world.level.levelgen.feature.configurations.OreConfiguration.TargetBlockState;
import com.mojang.serialization.Codec;

/**
 * Veio de minério: uma fila de esferas ao longo de um segmento inclinado, mais grossas no meio.
 *
 * <p>
 * O segmento tem comprimento {@code size / 4} e direção horizontal sorteada; cada ponta sobe ou desce até dois blocos.
 */
public class OreFeature extends Feature<OreConfiguration> {

    /** Esfera do veio. */
    private record Ball(double x, double y, double z, double radius) {

        boolean isInside(Ball o) {
            double dx = x - o.x, dy = y - o.y, dz = z - o.z, dr = o.radius - radius;
            return dr > 0 && dr * dr > dx * dx + dy * dy + dz * dz;
        }
    }

    public OreFeature(Codec<OreConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<OreConfiguration> context) {
        Random random = context.random();
        BlockPos origin = context.origin();
        WorldGenLevel level = context.level();
        OreConfiguration config = context.config();
        int size = config.size;

        float angle = random.nextFloat() * Mth.PI;
        double half = size / 8.0;
        double x1 = origin.getX() + Math.sin(angle) * half, x2 = origin.getX() - Math.sin(angle) * half;
        double z1 = origin.getZ() + Math.cos(angle) * half, z2 = origin.getZ() - Math.cos(angle) * half;
        double y1 = origin.getY() + random.nextInt(3) - 2, y2 = origin.getY() + random.nextInt(3) - 2;

        // Um veio inteiro acima do chão não é gerado.
        int reach = Mth.ceil(half) + Mth.ceil((size / 16.0 * 2 + 1) / 2);
        boolean buried = false;
        for (int x = origin.getX() - reach; x <= origin.getX() + reach && !buried; x++)
            for (int z = origin.getZ() - reach; z <= origin.getZ() + reach && !buried; z++)
                buried = origin.getY() - 2 - Mth.ceil((size / 16.0 * 2 + 1) / 2)
                    <= level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        if (!buried) return false;

        Ball[] balls = new Ball[size];
        for (int i = 0; i < size; i++) {
            float t = (float) i / size;
            double swell = random.nextDouble() * size / 16;
            double radius = ((Mth.sin(Mth.PI * t) + 1) * swell + 1) / 2;
            balls[i] = new Ball(Mth.lerp(t, x1, x2), Mth.lerp(t, y1, y2), Mth.lerp(t, z1, z2), radius);
        }
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size && balls[i] != null; j++)
                if (i != j && balls[j] != null && balls[i].isInside(balls[j])) balls[i] = null;

        int placed = 0;
        BitSet seen = new BitSet();
        int span = 2 * reach + 8, minX = origin.getX() - reach - 4, minY = origin.getY() - reach - 4,
            minZ = origin.getZ() - reach - 4;
        try (BulkSectionAccess access = new BulkSectionAccess(level)) {
            for (Ball b : balls) {
                if (b == null) continue;
                for (int x = Mth.floor(b.x - b.radius); x <= Mth.floor(b.x + b.radius); x++) {
                    double dx = (x + 0.5 - b.x) / b.radius;
                    if (dx * dx >= 1) continue;
                    for (int y = Mth.floor(b.y - b.radius); y <= Mth.floor(b.y + b.radius); y++) {
                        double dy = (y + 0.5 - b.y) / b.radius;
                        if (dx * dx + dy * dy >= 1 || level.isOutsideBuildHeight(y)) continue;
                        for (int z = Mth.floor(b.z - b.radius); z <= Mth.floor(b.z + b.radius); z++) {
                            double dz = (z + 0.5 - b.z) / b.radius;
                            if (dx * dx + dy * dy + dz * dz >= 1) continue;
                            int index = (x - minX) + ((y - minY) + (z - minZ) * span) * span;
                            if (seen.get(index)) continue;
                            seen.set(index);
                            if (replace(access, new BlockPos(x, y, z), random, config)) placed++;
                        }
                    }
                }
            }
        }
        return placed > 0;
    }

    private static boolean replace(BulkSectionAccess access, BlockPos pos, Random random, OreConfiguration config) {
        LevelChunkSection section = access.getSection(pos);
        if (section == null) return false;
        int x = SectionPos.sectionRelative(pos.getX());
        int y = SectionPos.sectionRelative(pos.getY());
        int z = SectionPos.sectionRelative(pos.getZ());
        BlockState old = section.getBlockState(x, y, z);
        for (TargetBlockState target : config.targetStates) {
            if (!target.target.test(old, random)) continue;
            float discard = config.discardChanceOnAirExposure;
            boolean exposedAllowed = discard <= 0 || discard < 1 && random.nextFloat() >= discard;
            if (!exposedAllowed && isAdjacentToAir(access::getBlockState, pos)) continue;
            section.setBlockState(x, y, z, target.state, false);
            return true;
        }
        return false;
    }
}
