package com.simibubi.create.content.trains.signal;

import java.util.Optional;

import javax.annotation.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.lang.Lang;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import java.util.Random;
import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition.Builder;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.level.block.ModernBlock;

public class SignalBlock extends ModernBlock implements IBE<SignalBlockEntity>, IWrenchable {

	public static final EnumProperty<SignalType> TYPE = EnumProperty.create("type", SignalType.class);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public enum SignalType implements StringRepresentable {
		ENTRY_SIGNAL, CROSS_SIGNAL;

		@Override
		public String getSerializedName() {
			return Lang.asId(name());
		}
	}

	public SignalBlock(Properties p_53182_) {
		super(p_53182_);
		registerDefaultState(defaultBlockState().setValue(TYPE, SignalType.ENTRY_SIGNAL)
			.setValue(POWERED, false));
	}

	@Override
	public Class<SignalBlockEntity> getBlockEntityClass() {
		return SignalBlockEntity.class;
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(TYPE, POWERED));
	}

	@Override
	public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
		return false;
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		return this.defaultBlockState()
			.setValue(POWERED, Boolean.valueOf(pContext.getLevel()
				.hasNeighborSignal(pContext.getClickedPos())));
	}

	@Override
	public void neighborChanged(BlockState pState, World pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos,
		boolean pIsMoving) {
		if (pLevel.isRemote)
			return;
		boolean powered = pState.getValue(POWERED);
		Optional<SignalBlockEntity> ste = getBlockEntityOptional(pLevel, pPos);
		boolean neighborPowered = false;
		if (ste.isEmpty() || !ste.get().computerBehaviour.hasAttachedComputer()) {
			neighborPowered = pLevel.hasNeighborSignal(pPos);
		}
		if (powered == neighborPowered)
			return;
		if (powered) {
			pLevel.scheduleTick(pPos, this, 4);
		} else {
			pLevel.setBlock(pPos, pState.cycle(POWERED), LevelExt.UPDATE_CLIENTS);
		}
	}

	@Override
	public void tick(BlockState pState, WorldServer pLevel, BlockPos pPos, Random pRand) {
		Optional<SignalBlockEntity> ste = getBlockEntityOptional(pLevel, pPos);
		if ((ste.isEmpty() || !ste.get().computerBehaviour.hasAttachedComputer()) && pState.getValue(POWERED) && !pLevel.hasNeighborSignal(pPos))
			pLevel.setBlock(pPos, pState.cycle(POWERED), LevelExt.UPDATE_CLIENTS);
	}

	@Override
	public void onRemove(BlockState state, World worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
		IBE.onRemove(state, worldIn, pos, newState);
	}

	@Override
	public BlockEntityType<? extends SignalBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.TRACK_SIGNAL.get();
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		World level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (level.isRemote)
			return InteractionResult.SUCCESS;
		withBlockEntityDo(level, pos, ste -> {
			EntityPlayer player = context.getPlayer();
			if (ste.computerBehaviour.hasAttachedComputer()) {
				if (player != null)
					player.displayClientMessage(CreateLang.translateDirect("track_signal.mode_controlled_by_computer"), true);
				return;
			}
			SignalBoundary signal = ste.getSignal();
			if (signal != null) {
				signal.cycleSignalType(pos);
				if (player != null)
					player.displayClientMessage(CreateLang.translateDirect("track_signal.mode_change." + signal.getTypeFor(pos)
						.getSerializedName()), true);
			} else if (player != null)
				player.displayClientMessage(CreateLang.translateDirect("track_signal.cannot_change_mode"), true);
		});
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState pState) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState pState, World blockAccess, BlockPos pPos) {
		return getBlockEntityOptional(blockAccess, pPos).filter(SignalBlockEntity::isPowered)
			.map($ -> 15)
			.orElse(0);
	}

}
