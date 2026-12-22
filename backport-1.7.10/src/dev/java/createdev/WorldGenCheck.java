package createdev;

import static createdev.ServerChecks.say;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.DimensionManager;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import com.akashic.modern.tags.BiomeTags;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.levelgen.FeatureGenerator;
import com.akashic.modern.world.level.levelgen.Heightmap;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;

/**
 * Gera uma região longe do ponto inicial, conta os blocos do Create e procura pedaços cortados na borda dos chunks:
 * gerar tudo de novo, agora sem limite de chunk, não pode pôr nenhum bloco a mais. Com
 * {@code -Dcreatedev.order=semente} os chunks são criados em ordem embaralhada.
 */
final class WorldGenCheck {

    private static final int SIZE = Integer.getInteger("createdev.size", 18);

    private WorldGenCheck() {}

    static void run() {
        region(DimensionManager.getWorld(0), Integer.getInteger("createdev.cx", 200), 200);
        DimensionManager.initDimension(-1);
        region(DimensionManager.getWorld(-1), 40, 40);
    }

    private static void region(WorldServer world, int cx, int cz) {
        int dimension = world.provider.dimensionId;
        List<int[]> order = new ArrayList<>();
        for (int x = 0; x < SIZE; x++) for (int z = 0; z < SIZE; z++) order.add(new int[] { cx + x, cz + z });
        Integer seed = Integer.getInteger("createdev.order");
        if (seed != null) Collections.shuffle(order, new Random(seed));
        long start = System.nanoTime();
        for (int[] at : order) world.theChunkProviderServer.loadChunk(at[0], at[1]);
        long time = (System.nanoTime() - start) / 1_000_000;

        Map<String, int[]> heights = new TreeMap<>();
        Map<Long, BitSet> before = new TreeMap<>();
        Map<Integer, Integer> columns = new TreeMap<>();
        long hash = 0;
        int inner = 0;
        for (int[] at : order) {
            // Fora a borda, onde falta vizinho e por isso ainda falta pedaço.
            if (at[0] < cx + 2 || at[1] < cz + 2 || at[0] > cx + SIZE - 4 || at[1] > cz + SIZE - 4) continue;
            inner++;
            BitSet ours = ours(world.getChunkFromChunkCoords(at[0], at[1]), heights);
            before.put((long) at[0] << 32 | at[1], ours);
            columns.merge(at[0], ours.cardinality(), Integer::sum);
            hash += ours.hashCode() * (at[0] * 31L + at[1]);
        }
        say("dimensão %d: %d chunks em %d ms, %d conferidos, soma %x", dimension, order.size(), time, inner, hash);
        for (Map.Entry<String, int[]> e : heights.entrySet()) {
            StringBuilder text = new StringBuilder();
            int total = 0;
            for (int y = 0; y < 256; y += 8) {
                int sum = 0;
                for (int i = 0; i < 8; i++) sum += e.getValue()[y + i];
                total += sum;
                if (sum > 0) text.append(' ')
                    .append(y)
                    .append(':')
                    .append(sum);
            }
            say("  %s %.2f por chunk, por altura%s", e.getKey(), total / (double) inner, text);
        }

        say("  blocos por fileira de chunks %s", columns);

        // O que havia em cada lugar, para dizer onde faltou.
        Map<Long, short[]> old = new TreeMap<>();
        for (long key : before.keySet()) old.put(key, ids(world.getChunkFromChunkCoords((int) (key >> 32), (int) key)));
        repeat(world, cx, cz);
        Map<String, Integer> places = new TreeMap<>();
        int missing = 0;
        List<String> examples = new ArrayList<>();
        for (Map.Entry<Long, BitSet> e : before.entrySet()) {
            int x = (int) (e.getKey() >> 32), z = e.getKey()
                .intValue();
            BitSet now = ours(world.getChunkFromChunkCoords(x, z), new TreeMap<>());
            now.andNot(e.getValue());
            missing += now.cardinality();
            for (int i = now.nextSetBit(0); i >= 0; i = now.nextSetBit(i + 1)) {
                String was = Block.blockRegistry.getNameForObject(Block.getBlockById(old.get(e.getKey())[i]));
                places.merge(was, 1, Integer::sum);
                if (examples.size() < 12)
                    examples.add((x * 16 + (i & 15)) + "," + (i >> 8) + "," + (z * 16 + (i >> 4 & 15)) + " " + was);
            }
        }
        say("dimensão %d: %d blocos faltavam %s %s", dimension, missing, places, examples);
    }

    private static short[] ids(Chunk chunk) {
        short[] ids = new short[65536];
        for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) if (section != null)
            for (int i = 0; i < 4096; i++) ids[section.getYLocation() + (i >> 8) << 8 | i & 255] = (short) Block
                .getIdFromBlock(section.getBlockByExtId(i & 15, i >> 8, i >> 4 & 15));
        return ids;
    }

    private static BitSet ours(Chunk chunk, Map<String, int[]> heights) {
        BitSet found = new BitSet();
        for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
            if (section == null) continue;
            for (int i = 0; i < 4096; i++) {
                Block block = section.getBlockByExtId(i & 15, i >> 8, i >> 4 & 15);
                String name = Block.blockRegistry.getNameForObject(block);
                if (!name.startsWith("create:")) continue;
                int y = section.getYLocation() + (i >> 8);
                heights.computeIfAbsent(name, n -> new int[256])[y]++;
                found.set(y << 8 | i & 255);
            }
        }
        return found;
    }

    private static void repeat(WorldServer world, int cx, int cz) {
        WorldGenLevel level = new Whole(world);
        try {
            Method random = FeatureGenerator.class
                .getDeclaredMethod("random", long.class, int.class, int.class, Holder.class);
            random.setAccessible(true);
            for (int x = cx; x < cx + SIZE - 1; x++) for (int z = cz; z < cz + SIZE - 1; z++)
                for (Object modifier : BuiltInRegistries.get(Registries.BIOME_MODIFIER)) {
                    if (!(modifier instanceof AddFeaturesBiomeModifier add)) continue;
                    boolean nether = add.biomes()
                        .unwrapKey()
                        .filter(BiomeTags.IS_NETHER::equals)
                        .isPresent();
                    if (nether != (world.provider.dimensionId == -1)) continue;
                    for (Holder<PlacedFeature> feature : add.features()) feature.value()
                        .place(
                            level,
                            (Random) random.invoke(null, world.getSeed(), x, z, feature),
                            new BlockPos(x << 4, 0, z << 4));
                }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private record Whole(World world) implements WorldGenLevel {

        @Override
        public World getLevel() {
            return world;
        }

        @Override
        public Chunk writableChunk(int x, int z) {
            return world.getChunkProvider()
                .chunkExists(x, z) ? world.getChunkFromChunkCoords(x, z) : null;
        }

        @Override
        public boolean compressesHeights() {
            return world.provider.dimensionId == 0;
        }

        @Override
        public int getHeight(Heightmap.Types type, int x, int z) {
            if (writableChunk(x >> 4, z >> 4) == null) return 0;
            for (int y = 255; y >= 0; y--) if (type.isOpaque(world.getBlock(x, y, z))) return y + 1;
            return 0;
        }
    }
}
