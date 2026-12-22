package com.akashic.modern.world.level.levelgen;

import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkDataEvent;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderSet;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.world.BiomeModifier;
import com.akashic.modern.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.BiomeTags;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Gera no 1.7.10 o que foi declarado com {@link BiomeModifier}.
 *
 * <p>
 * No jogo moderno um chunk decorado pode escrever nos oito vizinhos, que já têm terreno. No 1.7.10 eles podem nem
 * existir, e encostar neles os criaria em cadeia. Aqui os sorteios dependem só da semente e do chunk de origem, então
 * dá para repeti-los: o pedaço que um chunk põe no vizinho é escrito quando o segundo dos dois fica pronto. O lugar e a
 * forma de tudo não dependem da ordem em que o jogador explora.
 */
public final class FeatureGenerator implements IWorldGenerator {

    /** Marca, no chunk salvo, que ele já passou por aqui. Chunks de antes do mod não têm a marca e não são mexidos. */
    private static final String DONE = "create:features";

    /**
     * O último. O Et Futurum troca a pedra do fundo por deepslate com este mesmo peso, e o minério tem de ver a pedra já
     * trocada. O desempate está em {@link #hashCode}.
     */
    private static final int WEIGHT = Integer.MAX_VALUE;

    private final Map<Chunk, Boolean> done = Collections.synchronizedMap(new WeakHashMap<>());

    private FeatureGenerator() {}

    /**
     * O Forge guarda os geradores num HashSet e os ordena só pelo peso, então entre pesos iguais vale a ordem do
     * HashSet. Com estes bits ligados este objeto fica sempre no fim dela.
     */
    @Override
    public int hashCode() {
        return 0xFFFF;
    }

    /** Chame uma vez, depois que todos os mods registraram blocos. */
    public static void install() {
        replaceable(BlockTags.STONE_ORE_REPLACEABLES, "stone", "granite", "diorite", "andesite");
        replaceable(BlockTags.DEEPSLATE_ORE_REPLACEABLES, "deepslate", "tuff");
        replaceable(BlockTags.BASE_STONE_NETHER, "netherrack", "basalt", "blackstone");
        FeatureGenerator generator = new FeatureGenerator();
        GameRegistry.registerWorldGenerator(generator, WEIGHT);
        MinecraftForge.EVENT_BUS.register(generator);
    }

    private static void replaceable(TagKey<Block> tag, String... names) {
        for (String name : names) {
            Block block = Flattening.block(name);
            if (!(block instanceof FlatBlock flat)) {
                TagManager.add(tag, block);
                continue;
            }
            BlockState real = flat.real();
            if (!real.isAir()) TagManager.add(tag, real.getBlock(), real.getMeta());
        }
    }

    @SubscribeEvent
    public void onLoad(ChunkDataEvent.Load event) {
        if (event.getData()
            .getBoolean(DONE)) done.put(event.getChunk(), true);
    }

    @SubscribeEvent
    public void onSave(ChunkDataEvent.Save event) {
        if (done.containsKey(event.getChunk())) event.getData()
            .setBoolean(DONE, true);
    }

    @Override
    public void generate(Random unused, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        // O mundo plano padrão do jogo moderno também não tem minérios.
        if (world.isRemote || world.getWorldInfo()
            .getTerrainType() == WorldType.FLAT) return;
        TagKey<BiomeGenBase> biomes = biomesOf(world);
        if (biomes == null) return;
        done.put(world.getChunkFromChunkCoords(chunkX, chunkZ), true);
        run(world, biomes, chunkX, chunkZ, chunkX, chunkZ);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (dx == 0 && dz == 0 || !isDone(world, chunkX + dx, chunkZ + dz)) continue;
            run(world, biomes, chunkX + dx, chunkZ + dz, chunkX, chunkZ);
            run(world, biomes, chunkX, chunkZ, chunkX + dx, chunkZ + dz);
        }
    }

    private boolean isDone(World world, int chunkX, int chunkZ) {
        return world.getChunkProvider()
            .chunkExists(chunkX, chunkZ) && done.containsKey(world.getChunkFromChunkCoords(chunkX, chunkZ));
    }

    private static TagKey<BiomeGenBase> biomesOf(World world) {
        return switch (world.provider.dimensionId) {
            case 0 -> BiomeTags.IS_OVERWORLD;
            case -1 -> BiomeTags.IS_NETHER;
            case 1 -> BiomeTags.IS_END;
            default -> null;
        };
    }

    /** Gera o que nasce no chunk {@code from} e escreve só a parte que cai no chunk {@code to}. */
    private static void run(World world, TagKey<BiomeGenBase> biomes, int fromX, int fromZ, int toX, int toZ) {
        WorldGenLevel level = new Window(world, toX, toZ);
        BlockPos origin = new BlockPos(fromX << 4, 0, fromZ << 4);
        for (BiomeModifier modifier : BuiltInRegistries.get(Registries.BIOME_MODIFIER)) {
            if (!(modifier instanceof AddFeaturesBiomeModifier add) || !covers(add.biomes(), biomes)) continue;
            for (Holder<PlacedFeature> feature : add.features()) feature.value()
                .place(level, random(world.getSeed(), fromX, fromZ, feature), origin);
        }
    }

    private static boolean covers(HolderSet<BiomeGenBase> set, TagKey<BiomeGenBase> biomes) {
        return set.unwrapKey()
            .filter(biomes::equals)
            .isPresent();
    }

    /** Sorteios próprios de cada coisa em cada chunk, para que uma não mude a outra. */
    private static Random random(long seed, int chunkX, int chunkZ, Holder<PlacedFeature> feature) {
        Random mix = new Random(seed);
        long a = mix.nextLong() | 1, b = mix.nextLong() | 1;
        int name = feature.unwrapKey()
            .map(ResourceKey::location)
            .map(Object::toString)
            .orElse("")
            .hashCode();
        return new Random((chunkX * a + chunkZ * b ^ seed) + name * 0x9E3779B97F4A7C15L);
    }

    /** Mundo em que só um chunk pode ser escrito. */
    private record Window(World world, int chunkX, int chunkZ) implements WorldGenLevel {

        @Override
        public World getLevel() {
            return world;
        }

        @Override
        public Chunk writableChunk(int x, int z) {
            return x == chunkX && z == chunkZ ? world.getChunkFromChunkCoords(x, z) : null;
        }

        @Override
        public boolean compressesHeights() {
            return world.provider.dimensionId == 0;
        }

        @Override
        public int getHeight(Heightmap.Types type, int x, int z) {
            if (!world.getChunkProvider()
                .chunkExists(x >> 4, z >> 4)) return 0;
            Chunk chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
            ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
            for (int y = chunk.getTopFilledSegment() + 15; y >= 0; y--) {
                ExtendedBlockStorage section = sections[y >> 4];
                if (section != null && type.isOpaque(section.getBlockByExtId(x & 15, y & 15, z & 15))) return y + 1;
            }
            return 0;
        }
    }
}
