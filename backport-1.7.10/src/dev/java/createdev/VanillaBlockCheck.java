package createdev;

import static createdev.ServerChecks.say;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.ForgeDirection;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;

/** Compara o que a camada diz dos blocos do 1.7.10 com o que o próprio jogo faz com eles. */
final class VanillaBlockCheck {

    private static final int X = 8, Y = 100, Z = 8;

    private VanillaBlockCheck() {}

    static void run(WorldServer world) {
        world.setBlock(X, Y + 1, Z, Blocks.stone);
        rotations(world);
        bounds(world);
        functions();
        put(world, Blocks.air, 0);
        world.setBlockToAir(X, Y + 1, Z);
    }

    /** Põe sem avisar ninguém, para o bloco não cair nem se virar. */
    private static void put(WorldServer world, Block block, int meta) {
        ExtendedBlockStorage section = world.getChunkFromBlockCoords(X, Z)
            .getBlockStorageArray()[Y >> 4];
        section.func_150818_a(X & 15, Y & 15, Z & 15, block);
        section.setExtBlockMetadata(X & 15, Y & 15, Z & 15, meta);
    }

    /** O giro da camada contra o da chave inglesa do Forge. */
    private static void rotations(WorldServer world) {
        int compared = 0;
        Map<String, String> wrong = new TreeMap<>();
        List<String> silent = new ArrayList<>();
        for (Object o : Block.blockRegistry) {
            Block block = (Block) o;
            if (block instanceof ModernBlock) continue;
            String name = Block.blockRegistry.getNameForObject(block);
            boolean any = false, turns = false;
            for (int meta = 0; meta < 16; meta++) {
                if (neverHappens(block, meta)) continue;
                BlockState state = BlockState.of(block, meta);
                int ours = state.rotate(Rotation.CLOCKWISE_90)
                    .getMeta();
                turns |= ours != meta;
                put(world, block, meta);
                boolean turned;
                try {
                    turned = block.rotateBlock(world, X, Y, Z, ForgeDirection.UP);
                } catch (RuntimeException e) {
                    wrong.merge(name, meta + ": " + e, (a, b) -> a);
                    continue;
                }
                if (!turned) continue;
                any = true;
                compared++;
                int theirs = world.getBlockMetadata(X, Y, Z);
                // Da bigorna o Forge só gira o eixo.
                if (block instanceof BlockAnvil && (ours & 13) == (theirs & 13)) continue;
                if (ours != theirs) wrong.merge(name, meta + ": " + ours + " e no jogo " + theirs, (a, b) -> a + "; " + b);
            }
            if (turns && !any) silent.add(name);
        }
        say("giro: %d comparados, %d blocos diferentes", compared, wrong.size());
        wrong.forEach((name, text) -> say("giro diferente %s %s", name, text));
        say("giram aqui e o Forge não sabe girar: %s", silent);
    }

    /** Metadatas que nenhum caminho do jogo grava, e que a camada e o Forge leem cada um de um jeito. */
    private static boolean neverHappens(Block block, int meta) {
        if (block instanceof BlockTorch) return meta > 5;
        if (block instanceof BlockLadder) return meta > 5;
        // Quem guarda a direção em três bits só usa de 0 a 5. A alavanca usa os oito, e os outros, dois bits.
        BlockState state = BlockState.of(block, 2);
        boolean threeBits = block instanceof BlockButton || state.hasProperty(BlockStateProperties.FACING)
            || block instanceof BlockContainer && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING);
        return threeBits && (meta & 7) == 7;
    }

    /**
     * O lado em que o jogo desenha a caixa de cada bloco encostado, contra o FACING da camada: a escada e o cacau pendem
     * para onde olham, e o resto se encosta no lado contrário.
     */
    private static void bounds(WorldServer world) {
        int compared = 0;
        for (Object o : Block.blockRegistry) {
            Block block = (Block) o;
            if (block instanceof ModernBlock) continue;
            String name = Block.blockRegistry.getNameForObject(block);
            boolean leansForward = block instanceof BlockStairs || block instanceof BlockCocoa;
            for (int meta = 0; meta < 16; meta++) {
                BlockState state = BlockState.of(block, meta);
                if (neverHappens(block, meta) || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) continue;
                // Aberta, a caixa vai para a dobradiça; a metade de cima da porta não sabe para onde olha.
                if (block instanceof BlockDoor && meta >= 4 || block instanceof BlockTrapDoor && (meta & 4) == 0) continue;
                put(world, block, meta);
                Direction side = sideOf(world, block), facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (side == null) continue;
                compared++;
                if (side != (leansForward ? facing : facing.getOpposite()))
                    say("caixa diferente %s:%d olha para %s e pende para %s", name, meta, facing, side);
            }
        }
        say("caixas: %d comparadas", compared);
    }

    /** Para que lado o bloco pende, ou {@code null} se está no meio. */
    private static Direction sideOf(WorldServer world, Block block) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        block.setBlockBoundsBasedOnState(world, X, Y, Z);
        block.addCollisionBoxesToList(
            world,
            X,
            Y,
            Z,
            AxisAlignedBB.getBoundingBox(X - 1, Y - 1, Z - 1, X + 2, Y + 2, Z + 2),
            boxes,
            null);
        block.setBlockBoundsBasedOnState(world, X, Y, Z);
        if (boxes.isEmpty()) boxes.add(
            AxisAlignedBB.getBoundingBox(
                X + block.getBlockBoundsMinX(),
                Y + block.getBlockBoundsMinY(),
                Z + block.getBlockBoundsMinZ(),
                X + block.getBlockBoundsMaxX(),
                Y + block.getBlockBoundsMaxY(),
                Z + block.getBlockBoundsMaxZ()));
        double x = 0, z = 0, volume = 0;
        for (AxisAlignedBB box : boxes) {
            double v = (box.maxX - box.minX) * (box.maxY - box.minY) * (box.maxZ - box.minZ);
            x += v * ((box.minX + box.maxX) / 2 - X - 0.5);
            z += v * ((box.minZ + box.maxZ) / 2 - Z - 0.5);
            volume += v;
        }
        if (Math.max(Math.abs(x), Math.abs(z)) < 0.01 * volume) return null;
        if (Math.abs(x) > Math.abs(z)) return x > 0 ? Direction.EAST : Direction.WEST;
        return z > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    private static void functions() {
        for (int meta = 0; meta < 4; meta++) {
            Direction head = BlockState.of(Blocks.bed, meta)
                .getValue(BlockStateProperties.HORIZONTAL_FACING);
            int[] offset = BlockBed.field_149981_a[meta];
            if (head.getStepX() != offset[0] || head.getStepZ() != offset[1]) say("cama errada %d %s", meta, head);
            Direction input = BlockState.of(Blocks.unpowered_repeater, meta)
                .getValue(BlockStateProperties.HORIZONTAL_FACING);
            if (input.getStepX() != net.minecraft.util.Direction.offsetX[meta]
                || input.getStepZ() != net.minecraft.util.Direction.offsetZ[meta]) say("repetidor errado %d %s", meta, input);
        }
        for (int meta = 0; meta < 6; meta++) {
            Direction ours = BlockState.of(Blocks.dispenser, meta)
                .getValue(BlockStateProperties.FACING);
            // O EnumFacing do 1.7.10 troca os nomes de leste e oeste; vale o deslocamento.
            EnumFacing theirs = BlockDispenser.func_149937_b(meta);
            if (ours.getStepX() != theirs.getFrontOffsetX() || ours.getStepY() != theirs.getFrontOffsetY()
                || ours.getStepZ() != theirs.getFrontOffsetZ()) say("ejetor errado %d %s %s", meta, ours, theirs);
        }
        say("cama, repetidor e ejetor conferidos");
    }
}
