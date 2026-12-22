package com.akashic.modern.world.level.block;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bloco de um fluido do port. Para os outros mods ele é um {@link IFluidBlock}, como qualquer fluido do Forge. */
public class ModernLiquidBlock extends ModernBlock implements LiquidBlock, IFluidBlock {

    /**
     * Material líquido próprio. Com o da água, o 1.7.10 trataria o mel como água de verdade: apagaria fogo, moveria
     * barcos e molharia a terra arada.
     */
    public static final Material MATERIAL = new MaterialLiquid(MapColor.airColor);

    /** Id do renderizador de fluidos, definido pelo cliente. */
    public static int liquidRenderId;

    private final Supplier<? extends Fluid> fluid;

    /** @param fluid a fonte ou o fluido correndo; só é pedido depois do registro */
    public ModernLiquidBlock(Supplier<? extends Fluid> fluid, Properties properties) {
        super(liquid(properties));
        this.fluid = fluid;
        registerDefaultState(defaultBlockState().setValue(LEVEL, 0));
    }

    public ModernLiquidBlock(Fluid fluid, Properties properties) {
        this(() -> fluid, properties);
    }

    /** O que todo bloco líquido tem em comum. Cor de mapa, luz e resistência ficam com quem registra. */
    private static Properties liquid(Properties properties) {
        return properties.material(MATERIAL)
            .replaceable()
            .noCollission()
            .pushReaction(PushReaction.DESTROY)
            .noLootTable();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder builder) {
        builder.add(LEVEL);
    }

    @Override
    public Fluid fluid() {
        return fluid.get()
            .getSource();
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return FluidState.ofBlockLevel(fluid(), state.getValue(LEVEL));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public int getRenderType() {
        return liquidRenderId;
    }

    /** O bloco não tem modelo; quem pede o ícone dele, como as partículas, recebe a textura do fluido. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        Fluid fluid = fluid();
        return side > 1 && fluid.getFlowingIcon() != null ? fluid.getFlowingIcon() : fluid.getStillIcon();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.getFluidState()
            .getType()
            .isSame(fluid());
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return !fluid().is(FluidTags.LAVA);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockAccess level, BlockPos pos) {
        return false;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    // Escoamento

    @Override
    public int tickRate(World level) {
        return fluid().getTickDelay(level);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        flowUnlessItReacts(level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {
        flowUnlessItReacts(level, pos);
    }

    private void flowUnlessItReacts(World level, BlockPos pos) {
        if (level.isRemote || FluidInteractionRegistry.canInteract(level, pos)) return;
        level.scheduleTick(pos, this, tickRate(level));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        if (state.getFluidState()
            .isSource() || neighborState.getFluidState()
                .isSource())
            level.scheduleTick(pos, this, tickRate(level));
        return state;
    }

    @Override
    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        if (state.is(this)) state.getFluidState()
            .tick(level, pos);
    }

    // Mira: só os baldes acertam um líquido, e só a fonte.

    @Override
    public boolean canCollideCheck(int meta, boolean hitLiquids) {
        return hitLiquids && meta == 0;
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World level, int x, int y, int z, net.minecraft.util.Vec3 from,
        net.minecraft.util.Vec3 to) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockHitResult hit = level.getFluidState(pos)
            .getShape(level, pos)
            .clip(Vec3.of(from), Vec3.of(to), pos);
        return hit == null ? null : hit.toLegacy();
    }

    // Para os outros mods

    @Override
    public Fluid getFluid() {
        return fluid();
    }

    @Override
    public FluidStack drain(World level, int x, int y, int z, boolean doDrain) {
        if (!canDrain(level, x, y, z)) return null;
        if (doDrain) level.setBlock(x, y, z, Blocks.air, 0, 3);
        return new FluidStack(fluid(), FluidType.BUCKET_VOLUME);
    }

    @Override
    public boolean canDrain(World level, int x, int y, int z) {
        return level.getBlock(x, y, z) == this && level.getBlockMetadata(x, y, z) == 0;
    }

    @Override
    public float getFilledPercentage(World level, int x, int y, int z) {
        return level.getFluidState(new BlockPos(x, y, z))
            .getOwnHeight();
    }
}
