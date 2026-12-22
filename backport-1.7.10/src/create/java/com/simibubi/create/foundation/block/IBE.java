package com.simibubi.create.foundation.block;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntityTicker;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.EntityBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityTicker;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.ModernBlock;

public interface IBE<T extends TileEntity> extends EntityBlock {

	Class<T> getBlockEntityClass();

	BlockEntityType<? extends T> getBlockEntityType();

	default void withBlockEntityDo(IBlockAccess world, BlockPos pos, Consumer<T> action) {
		getBlockEntityOptional(world, pos).ifPresent(action);
	}

	default InteractionResult onBlockEntityUse(IBlockAccess world, BlockPos pos, Function<T, InteractionResult> action) {
		return getBlockEntityOptional(world, pos).map(action)
			.orElse(InteractionResult.PASS);
	}

	default ItemInteractionResult onBlockEntityUseItemOn(IBlockAccess world, BlockPos pos, Function<T, ItemInteractionResult> action) {
		return getBlockEntityOptional(world, pos).map(action)
				.orElse(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
	}

	/**
	 * if the IBE is bound to a SmartBlockEntity, which implements destroy(),<br>
	 * call this method in ModernBlock::onRemove (replace super call)
	 */
	static void onRemove(BlockState blockState, World level, BlockPos pos, BlockState newBlockState) {
		if (!blockState.hasBlockEntity())
			return;
		if (blockState.is(newBlockState.getBlock()) && newBlockState.hasBlockEntity())
			return;
		TileEntity blockEntity = level.getBlockEntity(pos);
		if (blockEntity instanceof SmartBlockEntity sbe)
			sbe.destroy();
		level.removeBlockEntity(pos);
	}

	default Optional<T> getBlockEntityOptional(IBlockAccess world, BlockPos pos) {
		return Optional.ofNullable(getBlockEntity(world, pos));
	}

	@Override
	default TileEntity newBlockEntity(BlockPos p_153215_, BlockState p_153216_) {
		return getBlockEntityType().create(p_153215_, p_153216_);
	}

	@Override
	default <S extends TileEntity> BlockEntityTicker<S> getTicker(World p_153212_, BlockState p_153213_,
		BlockEntityType<S> p_153214_) {
		if (SmartBlockEntity.class.isAssignableFrom(getBlockEntityClass()))
			return new SmartBlockEntityTicker<>();
		return null;
	}

	@Nullable
	@SuppressWarnings("unchecked")
	default T getBlockEntity(IBlockAccess worldIn, BlockPos pos) {
		TileEntity blockEntity = worldIn.getBlockEntity(pos);
		Class<T> expectedClass = getBlockEntityClass();

		if (blockEntity == null)
			return null;
		if (!expectedClass.isInstance(blockEntity))
			return null;

		return (T) blockEntity;
	}

}
