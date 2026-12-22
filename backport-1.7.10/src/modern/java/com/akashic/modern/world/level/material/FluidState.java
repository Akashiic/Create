package com.akashic.modern.world.level.material;

import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateHolder;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Fluido presente numa posição.
 *
 * @param type    a fonte ou o fluido correndo; é isso que diz se o estado é uma fonte
 * @param level   de 1 a 8, onde 8 é o bloco cheio
 * @param falling se está caindo do bloco de cima
 */
public record FluidState(Fluid type, int level, boolean falling) implements StateHolder<Fluid, FluidState> {

    public static final FluidState EMPTY = new FluidState(Fluids.EMPTY, 0, false);

    public static FluidState source(Fluid fluid) {
        return new FluidState(fluid.getSource(), 8, false);
    }

    /**
     * Estado de um bloco líquido pelo número que ele guarda: 0 é a fonte, de 1 a 7 o nível vai caindo e a partir de 8 está
     * caindo.
     */
    public static FluidState ofBlockLevel(Fluid fluid, int blockLevel) {
        if (blockLevel == 0) return source(fluid);
        if (blockLevel >= 8) return new FluidState(fluid.getFlowing(), 8, true);
        return new FluidState(fluid.getFlowing(), 8 - blockLevel, false);
    }

    /** Inverso de {@link #ofBlockLevel}. */
    public int toBlockLevel() {
        return isSource() ? 0 : 8 - Math.min(level, 8) + (falling ? 8 : 0);
    }

    @Override
    public Fluid getOwner() {
        return type;
    }

    public Fluid getType() {
        return type;
    }

    public FluidType getFluidType() {
        return type.getFluidType();
    }

    public Holder<Fluid> holder() {
        return type.builtInRegistryHolder();
    }

    public int getAmount() {
        return type.getAmount(this);
    }

    public boolean isSource() {
        return type.isSource(this);
    }

    public boolean isSourceOfType(Fluid other) {
        return type == other && isSource();
    }

    public boolean isEmpty() {
        return type == Fluids.EMPTY;
    }

    public boolean is(Fluid other) {
        return type == other;
    }

    public boolean is(TagKey<Fluid> tag) {
        return type.is(tag);
    }

    public float getOwnHeight() {
        return getAmount() / 9F;
    }

    /** Altura da superfície: o bloco inteiro se houver o mesmo fluido em cima. */
    public float getHeight(IBlockAccess level, BlockPos pos) {
        if (isEmpty()) return 0;
        return level.getFluidState(pos.above())
            .getType()
            .isSame(type) ? 1 : getOwnHeight();
    }

    /** Direção da correnteza, com comprimento 1, ou zero se está parado. */
    public Vec3 getFlow(IBlockAccess level, BlockPos pos) {
        return isEmpty() ? Vec3.ZERO : FluidFlow.flow(level, pos, this);
    }

    public BlockState createLegacyBlock() {
        return type.legacyBlockOf(this);
    }

    public void tick(World level, BlockPos pos) {
        if (!isEmpty()) FluidFlow.tick(level, pos, this);
    }

    public float getExplosionResistance() {
        return type.getExplosionResistance();
    }

    public VoxelShape getShape(IBlockAccess level, BlockPos pos) {
        return isEmpty() ? Shapes.empty() : Shapes.box(0, 0, 0, 1, getHeight(level, pos), 1);
    }
}
