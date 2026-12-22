package createdev;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.CoralPlantBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** Gera um pedaço de mar ainda não visitado e confere os corais que nasceram nele. */
final class ProvaCorais {

    private static final int RADIUS = 10;

    private ProvaCorais() {}

    static void rodar() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        ChunkPosition sea = mar(world);
        if (sea == null) {
            System.out.println("CREATEDEV corais: não achei mar novo por perto");
            return;
        }
        int cx = sea.chunkPosX >> 4, cz = sea.chunkPosZ >> 4;
        for (int x = -RADIUS; x <= RADIUS; x++)
            for (int z = -RADIUS; z <= RADIUS; z++) world.theChunkProviderServer.loadChunk(cx + x, cz + z);
        int corals = 0, dry = 0, floating = 0, dead = 0, chunks = 0;
        String where = "";
        for (int x = -RADIUS + 1; x < RADIUS; x++) for (int z = -RADIUS + 1; z < RADIUS; z++) {
            Chunk chunk = world.getChunkFromChunkCoords(cx + x, cz + z);
            boolean any = false;
            for (int bx = 0; bx < 16; bx++) for (int bz = 0; bz < 16; bz++) for (int y = 1; y < 70; y++) {
                if (!(chunk.getBlock(bx, y, bz) instanceof CoralPlantBlock)) continue;
                BlockPos pos = new BlockPos((cx + x << 4) + bx, y, (cz + z << 4) + bz);
                BlockState state = world.getBlockState(pos);
                corals++;
                any = true;
                where = pos.toShortString();
                if (!state.getValue(CoralPlantBlock.WATERLOGGED)) dry++;
                if (!state.canSurvive(world, pos)) floating++;
                if (Block.blockRegistry.getNameForObject(state.getBlock())
                    .contains("dead_")) dead++;
            }
            if (any) chunks++;
        }
        System.out
            .println("CREATEDEV corais: " + corals + " em " + chunks + " chunks de " + (RADIUS * 2 - 1) * (RADIUS * 2 - 1) + ", um em " + where);
        Prova.igual("nasceram corais", corals > 0, true);
        Prova.igual("corais fora da água", dry, 0);
        Prova.igual("corais sem chão", floating, 0);
        Prova.igual("corais mortos", dead, 0);
        Prova.resumo("corais do mar");
    }

    /** Um ponto de mar em um lugar que ninguém gerou ainda. */
    private static ChunkPosition mar(WorldServer world) {
        for (int ring = 1; ring < 30; ring++) for (Direction side : Direction.Plane.HORIZONTAL) {
            int x = side.getStepX() * ring * 1500, z = side.getStepZ() * ring * 1500;
            ChunkPosition found = world.getWorldChunkManager()
                .findBiomePosition(x, z, 200, List.of(BiomeGenBase.ocean), new Random(ring));
            if (found != null && !world.theChunkProviderServer.chunkExists(found.chunkPosX >> 4, found.chunkPosZ >> 4)
                && !salvo(world, found)) return found;
        }
        return null;
    }

    private static boolean salvo(WorldServer world, ChunkPosition at) {
        return new java.io.File(
            world.getChunkSaveLocation(),
            "region/r." + (at.chunkPosX >> 9) + "." + (at.chunkPosZ >> 9) + ".mca").exists();
    }
}
