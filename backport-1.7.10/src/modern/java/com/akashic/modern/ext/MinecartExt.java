package com.akashic.modern.ext;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.LegacyRail;
import com.akashic.modern.world.level.block.kind.BaseRailBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.RailShape;
import com.akashic.modern.world.phys.Vec3;

/**
 * Métodos modernos dos carrinhos. As alturas são as dos pés, como em todo o port: sobre um trilho, os de um carrinho do
 * 1.7.10 ficam em 0,15, e os do moderno em 0,0625.
 */
public interface MinecartExt extends EntityExt {

    /** Os carrinhos do jogo, na ordem dos números que o 1.7.10 usa. */
    enum Type {

        RIDEABLE,
        CHEST,
        FURNACE,
        TNT,
        SPAWNER,
        HOPPER,
        COMMAND_BLOCK;

        public static Type of(EntityMinecart cart) {
            int type = cart.getMinecartType();
            // Os de outros mods usam números próprios, e para o Create são carrinhos quaisquer.
            return type >= 0 && type < values().length ? values()[type] : null;
        }
    }

    private EntityMinecart cart() {
        return (EntityMinecart) this;
    }

    /** @param y altura dos pés */
    static EntityMinecart createMinecart(World level, double x, double y, double z, Type type, ItemStack stack,
        EntityPlayer player) {
        EntityMinecart cart = EntityMinecart.createMinecart(level, x, y, z, type.ordinal());
        cart.moveTo(x, y, z);
        if (stack != null && stack.hasDisplayName()) cart.setMinecartName(stack.getDisplayName());
        return cart;
    }

    default int getHurtTime() {
        return cart().getRollingAmplitude();
    }

    default void setHurtTime(int ticks) {
        cart().setRollingAmplitude(ticks);
    }

    default int getHurtDir() {
        return cart().getRollingDirection();
    }

    default void setHurtDir(int direction) {
        cart().setRollingDirection(direction);
    }

    /** O bloco de baixo do trilho em que o carrinho está, ou de baixo do carrinho se ele não estiver em um. */
    default BlockPos getCurrentRailPosition() {
        BlockPos below = new BlockPos(Mth.floor(getX()), Mth.floor(getY()) - 1, Mth.floor(getZ()));
        return isRail(below) ? below.below() : below;
    }

    /** Velocidade que o carrinho pode ter fora de trilhos. */
    default double getMaxSpeed() {
        return (cart().isInWater() ? 4 : 8) / 20D;
    }

    default double getMaxSpeedWithRail() {
        if (!cart().canUseRail()) return getMaxSpeed();
        BlockPos pos = getCurrentRailPosition();
        if (!isRail(pos)) return getMaxSpeed();
        return Math.min(
            LegacyRail.maxSpeed(level().getBlockState(pos), level(), pos, cart()),
            cart().getCurrentCartSpeedCapOnRail());
    }

    default void moveMinecartOnRail(BlockPos pos) {
        cart().moveMinecartOnRail(pos.getX(), pos.getY(), pos.getZ(), getMaxSpeedWithRail());
    }

    /** @return o ponto do trilho mais perto do ponto dado, ou {@code null} se não houver trilho ali */
    default Vec3 getPos(double x, double y, double z) {
        BlockPos pos = railAt(x, y, z);
        if (pos == null) return null;
        RailShape shape = shapeAt(pos);
        Vec3 from = end(pos, shape, 0);
        Vec3 along = end(pos, shape, 1).subtract(from);
        // Todo trilho reto tem comprimento 1 no plano, e a curva é a diagonal de meio bloco.
        double done = shape.ordinal() >= RailShape.SOUTH_EAST.ordinal()
            ? ((x - from.x) * along.x + (z - from.z) * along.z) * 2
            : along.x != 0 ? (x - from.x) * along.x : (z - from.z) * along.z;
        return from.add(along.scale(done));
    }

    /** O mesmo para um ponto {@code offset} blocos mais adiante no trilho, contados na direção em que ele aponta. */
    default Vec3 getPosOffs(double x, double y, double z, double offset) {
        BlockPos pos = railAt(x, y, z);
        if (pos == null) return null;
        RailShape shape = shapeAt(pos);
        Vec3 from = end(pos, shape, 0);
        Vec3 to = end(pos, shape, 1);
        Vec3 along = to.subtract(from)
            .multiply(1, 0, 1)
            .normalize();
        double newX = x + along.x * offset, newZ = z + along.z * offset;
        double newY = pos.getY();
        if (shape.isAscending()) {
            newY++;
            // Passou da ponta de baixo, e o trilho seguinte fica um bloco abaixo.
            Direction low = highSide(shape).getOpposite();
            if (Mth.floor(newX) - pos.getX() == low.getStepX() && Mth.floor(newZ) - pos.getZ() == low.getStepZ())
                newY--;
        }
        return getPos(newX, newY, newZ);
    }

    private BlockPos railAt(double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (isRail(pos.below())) return pos.below();
        return isRail(pos) ? pos : null;
    }

    private boolean isRail(BlockPos pos) {
        return level().getBlockState(pos)
            .getBlock() instanceof BaseRailBlock;
    }

    private RailShape shapeAt(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return ((BaseRailBlock) state.getBlock()).getRailDirection(state, level(), pos, cart());
    }

    private static Direction highSide(RailShape shape) {
        return switch (shape) {
            case ASCENDING_EAST -> Direction.EAST;
            case ASCENDING_WEST -> Direction.WEST;
            case ASCENDING_NORTH -> Direction.NORTH;
            default -> Direction.SOUTH;
        };
    }

    /** Uma das pontas de um trilho, na altura em que o carrinho passa. */
    private Vec3 end(BlockPos pos, RailShape shape, int which) {
        Direction side = switch (shape) {
            case NORTH_SOUTH, ASCENDING_NORTH, ASCENDING_SOUTH -> which == 0 ? Direction.NORTH : Direction.SOUTH;
            case EAST_WEST, ASCENDING_EAST, ASCENDING_WEST -> which == 0 ? Direction.WEST : Direction.EAST;
            case SOUTH_EAST -> which == 0 ? Direction.SOUTH : Direction.EAST;
            case SOUTH_WEST -> which == 0 ? Direction.SOUTH : Direction.WEST;
            case NORTH_WEST -> which == 0 ? Direction.NORTH : Direction.WEST;
            case NORTH_EAST -> which == 0 ? Direction.NORTH : Direction.EAST;
        };
        double height = 0.5 - cart().yOffset + (shape.isAscending() && side == highSide(shape) ? 1 : 0);
        return new Vec3(
            pos.getX() + 0.5 + side.getStepX() * 0.5,
            pos.getY() + height,
            pos.getZ() + 0.5 + side.getStepZ() * 0.5);
    }
}
