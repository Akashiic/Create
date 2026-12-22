package com.akashic.modern.world.level.block.state;

import static com.akashic.modern.core.Direction.DOWN;
import static com.akashic.modern.core.Direction.EAST;
import static com.akashic.modern.core.Direction.NORTH;
import static com.akashic.modern.core.Direction.SOUTH;
import static com.akashic.modern.core.Direction.UP;
import static com.akashic.modern.core.Direction.WEST;

import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraft.block.*;
import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.BlockFluidFinite;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.AmethystClusterBlock;
import com.akashic.modern.world.level.block.BambooStalkBlock;
import com.akashic.modern.world.level.block.BarrelBlock;
import com.akashic.modern.world.level.block.BeehiveBlock;
import com.akashic.modern.world.level.block.ChainBlock;
import com.akashic.modern.world.level.block.ChorusFlowerBlock;
import com.akashic.modern.world.level.block.ComposterBlock;
import com.akashic.modern.world.level.block.EndRodBlock;
import com.akashic.modern.world.level.block.GlazedTerracottaBlock;
import com.akashic.modern.world.level.block.LanternBlock;
import com.akashic.modern.world.level.block.LiquidBlock;
import com.akashic.modern.world.level.block.LoomBlock;
import com.akashic.modern.world.level.block.ObserverBlock;
import com.akashic.modern.world.level.block.StonecutterBlock;
import com.akashic.modern.world.level.block.SweetBerryBushBlock;
import com.akashic.modern.world.level.block.state.properties.AttachFace;
import com.akashic.modern.world.level.block.state.properties.BedPart;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.ChestType;
import com.akashic.modern.world.level.block.state.properties.ComparatorMode;
import com.akashic.modern.world.level.block.state.properties.DoorHingeSide;
import com.akashic.modern.world.level.block.state.properties.DoubleBlockHalf;
import com.akashic.modern.world.level.block.state.properties.Half;
import com.akashic.modern.world.level.block.state.properties.PistonType;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import com.akashic.modern.world.level.block.state.properties.SlabType;
import com.akashic.modern.world.level.block.state.properties.StairsShape;

/** O metadata dos blocos do 1.7.10. Vale também para os blocos de outros mods que herdam destas classes. */
final class VanillaLayouts {

    private static final Direction[] BY_INDEX = { DOWN, UP, NORTH, SOUTH, WEST, EAST };
    private static final Direction[] WALL_BY_INDEX = { null, null, NORTH, SOUTH, WEST, EAST };
    /** Começa no sul e segue o relógio. */
    private static final Direction[] BY_YAW = { SOUTH, WEST, NORTH, EAST };
    private static final Direction[] ATTACHED = { null, EAST, WEST, SOUTH, NORTH };

    private VanillaLayouts() {}

    /** @return {@code null} se o metadata do bloco não diz nada que o jogo moderno trate como propriedade */
    static MetaLayout of(Block b) {
        if (b instanceof BlockStairs) return new MetaLayout(3)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, EAST, WEST, SOUTH, NORTH)
            .with(BlockStateProperties.HALF, 4, Half.BOTTOM, Half.TOP)
            .fixed(BlockStateProperties.STAIRS_SHAPE, StairsShape.STRAIGHT);
        // Nas lajes, ser opaca é o que separa a dupla da simples.
        if (b instanceof BlockSlab) return b.isOpaqueCube()
            ? new MetaLayout(0).other(BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE, 7, named(b, "double_", ""))
            : new MetaLayout(0).withOther(
                BlockStateProperties.SLAB_TYPE,
                8,
                7,
                named(b, "", "double_"),
                SlabType.BOTTOM,
                SlabType.TOP);
        if (b instanceof BlockDoor) return new MetaLayout(3)
            .leading(BlockStateProperties.DOUBLE_BLOCK_HALF, 8, DoubleBlockHalf.LOWER, DoubleBlockHalf.UPPER)
            // Cada metade só guarda uma parte. A outra lê um valor fixo, para que perguntar por ela não seja um erro.
            .half(8, 0, BlockStateProperties.HORIZONTAL_FACING, NORTH, 3, EAST, SOUTH, WEST, NORTH)
            .half(8, 0, BlockStateProperties.OPEN, false, 4, false, true)
            .half(8, 8, BlockStateProperties.DOOR_HINGE, DoorHingeSide.LEFT, 1, DoorHingeSide.LEFT, DoorHingeSide.RIGHT)
            .half(8, 8, BlockStateProperties.POWERED, false, 2, false, true);
        if (b instanceof BlockTrapDoor) return new MetaLayout(0)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, NORTH, SOUTH, WEST, EAST)
            .flag(BlockStateProperties.OPEN, 4)
            .with(BlockStateProperties.HALF, 8, Half.BOTTOM, Half.TOP)
            .fixed(BlockStateProperties.POWERED, false);
        if (b instanceof BlockFenceGate) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .flag(BlockStateProperties.OPEN, 4)
            .fixed(BlockStateProperties.POWERED, false);
        if (b instanceof BlockBed) return new MetaLayout(2).with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .flag(BlockStateProperties.OCCUPIED, 4)
            .with(BlockStateProperties.BED_PART, 8, BedPart.FOOT, BedPart.HEAD);
        if (b instanceof BlockRedstoneTorch) return new MetaLayout(5)
            .with(BlockStateProperties.HORIZONTAL_FACING, 7, ATTACHED)
            .other(
                BlockStateProperties.LIT,
                b != Blocks.unlit_redstone_torch,
                15,
                () -> b == Blocks.unlit_redstone_torch ? Blocks.redstone_torch : Blocks.unlit_redstone_torch);
        if (b instanceof BlockTorch) return new MetaLayout(5)
            .with(BlockStateProperties.HORIZONTAL_FACING, 7, ATTACHED);
        if (b instanceof BlockLever) return lever();
        if (b instanceof BlockButton) return new MetaLayout(4)
            .with(BlockStateProperties.HORIZONTAL_FACING, 7, ATTACHED)
            .fixed(BlockStateProperties.ATTACH_FACE, AttachFace.WALL)
            .flag(BlockStateProperties.POWERED, 8);
        if (b instanceof BlockRedstoneRepeater) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .number(BlockStateProperties.DELAY, 12, 1)
            .fixed(BlockStateProperties.LOCKED, false)
            .other(
                BlockStateProperties.POWERED,
                b == Blocks.powered_repeater,
                15,
                () -> b == Blocks.powered_repeater ? Blocks.unpowered_repeater : Blocks.powered_repeater);
        if (b instanceof BlockRedstoneComparator) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .with(BlockStateProperties.MODE_COMPARATOR, 4, ComparatorMode.COMPARE, ComparatorMode.SUBTRACT)
            .flag(BlockStateProperties.POWERED, 8);
        if (b instanceof BlockRailBase rail) return rail.isPowered() ? new MetaLayout(0)
            .with(BlockStateProperties.RAIL_SHAPE_STRAIGHT, 7, Arrays.copyOf(RailShape.values(), 6))
            .flag(BlockStateProperties.POWERED, 8)
            : new MetaLayout(0).with(BlockStateProperties.RAIL_SHAPE, 15, RailShape.values());
        if (b instanceof BlockPistonBase) return new MetaLayout(2).with(BlockStateProperties.FACING, 7, BY_INDEX)
            .flag(BlockStateProperties.EXTENDED, 8);
        if (b instanceof BlockPistonExtension || b instanceof BlockPistonMoving) return new MetaLayout(2)
            .with(BlockStateProperties.FACING, 7, BY_INDEX)
            .with(BlockStateProperties.PISTON_TYPE, 8, PistonType.DEFAULT, PistonType.STICKY)
            .fixed(BlockStateProperties.SHORT, false);
        // O soltador herda do ejetor.
        if (b instanceof BlockDispenser) return new MetaLayout(2).with(BlockStateProperties.FACING, 7, BY_INDEX)
            .flag(BlockStateProperties.TRIGGERED, 8);
        if (b instanceof BlockHopper) return new MetaLayout(0)
            .with(BlockStateProperties.FACING_HOPPER, 7, DOWN, null, NORTH, SOUTH, WEST, EAST)
            .with(BlockStateProperties.ENABLED, 8, true, false);
        if (b instanceof BlockFurnace) return facingWall().other(
            BlockStateProperties.LIT,
            name(b).contains(":lit_"),
            15,
            name(b).contains(":lit_") ? named(b, "lit_", "") : named(b, "", "lit_"));
        if (b instanceof BlockChest) return facingWall().fixed(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE);
        if (b instanceof BlockEnderChest || b instanceof BlockLadder) return facingWall();
        if (b instanceof BlockSign) return name(b).contains("wall") ? facingWall()
            : new MetaLayout(0).number(BlockStateProperties.ROTATION_16, 15, 0);
        // Deitada no chão, a direção da cabeça fica no bloco de entidade.
        if (b instanceof BlockSkull) return new MetaLayout(1)
            .with(BlockStateProperties.HORIZONTAL_FACING, 7, WALL_BY_INDEX);
        if (b instanceof BlockPumpkin || b instanceof BlockAnvil) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW);
        if (b instanceof BlockEndPortalFrame) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .flag(BlockStateProperties.EYE, 4);
        if (b instanceof BlockTripWireHook) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .flag(BlockStateProperties.ATTACHED, 4)
            .flag(BlockStateProperties.POWERED, 8);
        if (b instanceof BlockTripWire) return new MetaLayout(0).flag(BlockStateProperties.POWERED, 1)
            .flag(BlockStateProperties.ATTACHED, 4)
            .flag(BlockStateProperties.DISARMED, 8);
        if (b instanceof BlockCocoa) return new MetaLayout(2).with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW)
            .number(BlockStateProperties.AGE_2, 12, 0);
        if (b instanceof BlockVine) return new MetaLayout(0).flag(BlockStateProperties.SOUTH, 1)
            .flag(BlockStateProperties.WEST, 2)
            .flag(BlockStateProperties.NORTH, 4)
            .flag(BlockStateProperties.EAST, 8)
            .fixed(BlockStateProperties.UP, false);
        if (b instanceof BlockHugeMushroom) return new MetaLayout(14)
            // Os lados com a casca. 10 é o caule, 14 e 15 são iguais em todos os lados.
            .trueAt(BlockStateProperties.NORTH, 1, 2, 3, 10, 14, 15)
            .trueAt(BlockStateProperties.EAST, 3, 6, 9, 10, 14, 15)
            .trueAt(BlockStateProperties.SOUTH, 7, 8, 9, 10, 14, 15)
            .trueAt(BlockStateProperties.WEST, 1, 4, 7, 10, 14, 15)
            .trueAt(BlockStateProperties.UP, 1, 2, 3, 4, 5, 6, 7, 8, 9, 14, 15)
            .trueAt(BlockStateProperties.DOWN, 14, 15);
        if (b instanceof BlockRotatedPillar) return new MetaLayout(0)
            .with(BlockStateProperties.AXIS, 12, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z);
        if (b instanceof BlockQuartz) return new MetaLayout(0)
            .with(BlockStateProperties.AXIS, 15, null, null, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z);
        if (b instanceof BlockLeaves) return new MetaLayout(0).flag(BlockStateProperties.PERSISTENT, 4);
        if (b instanceof BlockSapling) return new MetaLayout(0).number(BlockStateProperties.STAGE, 8, 0);
        if (b instanceof BlockDoublePlant) return new MetaLayout(0)
            .with(BlockStateProperties.DOUBLE_BLOCK_HALF, 8, DoubleBlockHalf.LOWER, DoubleBlockHalf.UPPER);
        if (b instanceof BlockCrops || b instanceof BlockStem) return new MetaLayout(0)
            .number(BlockStateProperties.AGE_7, 7, 0);
        if (b instanceof BlockNetherWart) return new MetaLayout(0).number(BlockStateProperties.AGE_3, 3, 0);
        if (b instanceof BlockReed || b instanceof BlockCactus || b instanceof BlockFire) return new MetaLayout(0)
            .number(BlockStateProperties.AGE_15, 15, 0);
        // Os líquidos finitos do Forge contam ao contrário: 7 é cheio.
        if (b instanceof BlockFluidFinite) return new MetaLayout(7)
            .with(BlockStateProperties.LEVEL, 7, 7, 6, 5, 4, 3, 2, 1, 0);
        if (b instanceof LiquidBlock) return new MetaLayout(0).number(BlockStateProperties.LEVEL, 15, 0);
        if (b instanceof BlockFarmland) return new MetaLayout(0).number(BlockStateProperties.MOISTURE, 7, 0);
        if (b instanceof BlockSnow) return new MetaLayout(0).number(BlockStateProperties.LAYERS, 7, 1);
        // O 0 é um portal que ainda não olhou para que lado está virado; vale o padrão, e gravar nunca o escolhe.
        if (b instanceof BlockPortal) return new MetaLayout(1).half(
            0,
            0,
            BlockStateProperties.HORIZONTAL_AXIS,
            Direction.Axis.X,
            3,
            null,
            Direction.Axis.X,
            Direction.Axis.Z);
        if (b instanceof BlockCake) return new MetaLayout(0).number(BlockStateProperties.BITES, 7, 0);
        if (b instanceof BlockCauldron) return new MetaLayout(0).number(BlockStateProperties.LEVEL_CAULDRON, 3, 0);
        if (b instanceof BlockBrewingStand) return new MetaLayout(0).flag(BlockStateProperties.HAS_BOTTLE_0, 1)
            .flag(BlockStateProperties.HAS_BOTTLE_1, 2)
            .flag(BlockStateProperties.HAS_BOTTLE_2, 4);
        if (b instanceof BlockJukebox) return new MetaLayout(0).flag(BlockStateProperties.HAS_RECORD, 1);
        if (b instanceof BlockTNT) return new MetaLayout(0).flag(BlockStateProperties.UNSTABLE, 1);
        if (b instanceof BlockPressurePlate) return new MetaLayout(0).flag(BlockStateProperties.POWERED, 1);
        if (b instanceof BlockPressurePlateWeighted || b instanceof BlockRedstoneWire
            || b instanceof BlockDaylightDetector)
            return new MetaLayout(0).number(BlockStateProperties.POWER, 15, 0);
        if (b instanceof BlockRedstoneLight) return new MetaLayout(0).other(
            BlockStateProperties.LIT,
            b == Blocks.lit_redstone_lamp,
            15,
            () -> b == Blocks.lit_redstone_lamp ? Blocks.redstone_lamp : Blocks.lit_redstone_lamp);
        MetaLayout added = etFuturum(b);
        if (added != null) return added;
        if (b instanceof BlockRedstoneOre) return new MetaLayout(0).other(
            BlockStateProperties.LIT,
            b == Blocks.lit_redstone_ore,
            15,
            () -> b == Blocks.lit_redstone_ore ? Blocks.redstone_ore : Blocks.lit_redstone_ore);
        return name(b).startsWith("etfuturum:") ? etFuturum(name(b).substring(10)) : null;
    }

    /** Os blocos do Et Futurum que têm direção e não herdam de um bloco do 1.7.10 que tenha. */
    private static MetaLayout etFuturum(String name) {
        if (name.endsWith("_glazed_terracotta")) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW);
        return switch (name) {
            case "barrel" -> new MetaLayout(2).with(BlockStateProperties.FACING, 7, BY_INDEX)
                .flag(BlockStateProperties.OPEN, 8);
            case "observer" -> new MetaLayout(3).with(BlockStateProperties.FACING, 7, BY_INDEX)
                .flag(BlockStateProperties.POWERED, 8);
            case "end_rod" -> new MetaLayout(1).with(BlockStateProperties.FACING, 7, BY_INDEX);
            case "loom", "stonecutter" -> new MetaLayout(0)
                .with(BlockStateProperties.HORIZONTAL_FACING, 3, NORTH, SOUTH, WEST, EAST);
            case "chain" -> new MetaLayout(0)
                .with(BlockStateProperties.AXIS, 3, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z);
            case "lantern", "soul_lantern" -> new MetaLayout(0).flag(BlockStateProperties.HANGING, 1);
            case "composter" -> new MetaLayout(0).number(BlockStateProperties.LEVEL_COMPOSTER, 8, 0);
            // De 6 em diante a colmeia está cheia. A conta do meio fica na entidade de bloco.
            case "beehive", "bee_nest" -> new MetaLayout(2)
                .with(
                    BlockStateProperties.HORIZONTAL_FACING,
                    15,
                    null,
                    null,
                    NORTH,
                    SOUTH,
                    WEST,
                    EAST,
                    null,
                    null,
                    NORTH,
                    SOUTH,
                    WEST,
                    EAST)
                .with(BlockStateProperties.LEVEL_HONEY, 15, 0, 0, 0, 0, 0, 0, 5, 5, 5, 5, 5, 5);
            default -> null;
        };
    }

    /** Os blocos que o Et Futurum acrescenta e que não herdam de um parecido do jogo. */
    private static MetaLayout etFuturum(Block b) {
        if (b instanceof BeehiveBlock) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 15, twice(WALL_BY_INDEX))
            .with(BlockStateProperties.LEVEL_HONEY, 15, 0, 0, 0, 0, 0, 0, 5, 5, 5, 5, 5, 5);
        if (b instanceof ComposterBlock) return new MetaLayout(0).number(BlockStateProperties.LEVEL_COMPOSTER, 15, 0);
        if (b instanceof LanternBlock) return new MetaLayout(0).flag(BlockStateProperties.HANGING, 1);
        if (b instanceof ChainBlock) return new MetaLayout(0)
            .with(BlockStateProperties.AXIS, 3, Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z);
        if (b instanceof ObserverBlock) return new MetaLayout(3).with(BlockStateProperties.FACING, 7, BY_INDEX)
            .flag(BlockStateProperties.POWERED, 8);
        if (b instanceof BarrelBlock) return new MetaLayout(2).with(BlockStateProperties.FACING, 7, BY_INDEX)
            .flag(BlockStateProperties.OPEN, 8);
        if (b instanceof EndRodBlock) return new MetaLayout(1).with(BlockStateProperties.FACING, 7, BY_INDEX);
        // Cada bloco tem dois tamanhos, um em cada seis metadatas.
        if (b instanceof AmethystClusterBlock) return new MetaLayout(1).inGroupsOf(6)
            .with(BlockStateProperties.FACING, 15, twice(BY_INDEX));
        if (b instanceof GlazedTerracottaBlock) return new MetaLayout(2)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, BY_YAW);
        if (b instanceof LoomBlock || b instanceof StonecutterBlock) return new MetaLayout(0)
            .with(BlockStateProperties.HORIZONTAL_FACING, 3, NORTH, SOUTH, WEST, EAST);
        if (b instanceof SweetBerryBushBlock) return new MetaLayout(0).number(BlockStateProperties.AGE_3, 3, 0);
        if (b instanceof ChorusFlowerBlock) return new MetaLayout(0).number(BlockStateProperties.AGE_5, 7, 0);
        if (b instanceof BambooStalkBlock) return new MetaLayout(0).number(BlockStateProperties.AGE_1, 1, 0)
            .number(BlockStateProperties.STAGE, 8, 0);
        return null;
    }

    private static Direction[] twice(Direction[] table) {
        return Stream.concat(Arrays.stream(table), Arrays.stream(table))
            .toArray(Direction[]::new);
    }

    private static MetaLayout facingWall() {
        return new MetaLayout(2).with(BlockStateProperties.HORIZONTAL_FACING, 7, WALL_BY_INDEX);
    }

    private static MetaLayout lever() {
        AttachFace floor = AttachFace.FLOOR, wall = AttachFace.WALL, ceiling = AttachFace.CEILING;
        return new MetaLayout(4)
            .with(BlockStateProperties.ATTACH_FACE, 7, ceiling, wall, wall, wall, wall, floor, floor, ceiling)
            .with(BlockStateProperties.HORIZONTAL_FACING, 7, WEST, EAST, WEST, SOUTH, NORTH, NORTH, WEST, NORTH)
            // No chão e no teto o 1.7.10 só guarda o eixo.
            .alsoWhen((meta, value) -> {
                int at = meta & 7;
                boolean northSouth = at == 5 || at == 7, eastWest = at == 0 || at == 6;
                return value == SOUTH && northSouth || value == EAST && eastWest;
            })
            .flag(BlockStateProperties.POWERED, 8);
    }

    private static String name(Block block) {
        return String.valueOf(Block.blockRegistry.getNameForObject(block));
    }

    /** O bloco do mesmo mod com um começo de nome trocado por outro, ou {@code null} se não existir. */
    private static Supplier<Block> named(Block block, String from, String to) {
        return () -> {
            String name = name(block);
            int start = name.indexOf(':') + 1;
            if (!name.startsWith(from, start)) return null;
            String other = name.substring(0, start) + to + name.substring(start + from.length());
            return Block.blockRegistry.containsKey(other) ? (Block) Block.blockRegistry.getObject(other) : null;
        };
    }
}
