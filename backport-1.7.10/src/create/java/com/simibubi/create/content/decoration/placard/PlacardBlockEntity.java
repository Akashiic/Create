package com.simibubi.create.content.decoration.placard;

import java.util.List;

import org.joml.Vector3f;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.particles.DustParticleOptions;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.item.ItemStacks;

public class PlacardBlockEntity extends SmartBlockEntity {

	ItemStack heldItem;
	int poweredTicks;

	public PlacardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		heldItem = ItemStacks.EMPTY;
		poweredTicks = 0;
	}

	@Override
	public void tick() {
		super.tick();
		if (level.isRemote)
			return;
		if (poweredTicks == 0)
			return;

		poweredTicks--;
		if (poweredTicks > 0)
			return;

		BlockState blockState = getBlockState();
		level.setBlock(worldPosition, blockState.setValue(PlacardBlock.POWERED, false), LevelExt.UPDATE_ALL);
		PlacardBlock.updateNeighbours(blockState, level, worldPosition);
	}

	public ItemStack getHeldItem() {
		return heldItem;
	}

	public void setHeldItem(ItemStack heldItem) {
		this.heldItem = heldItem;
		notifyUpdate();
	}

	@Override
	protected void write(NBTTagCompound tag, boolean clientPacket) {
		tag.putInt("PoweredTicks", poweredTicks);
		tag.put("Item", heldItem.saveOptional());
		super.write(tag, clientPacket);
	}

	@Override
	protected void read(NBTTagCompound tag, boolean clientPacket) {
		int prevTicks = poweredTicks;
		poweredTicks = tag.getInt("PoweredTicks");
		heldItem = ItemStacks.parseOptional(tag.getCompound("Item"));
		super.read(tag, clientPacket);

		if (clientPacket && prevTicks < poweredTicks)
			spawnParticles();
	}

	private void spawnParticles() {
		BlockState blockState = getBlockState();
		if (!AllBlocks.PLACARD.has(blockState))
			return;

		DustParticleOptions pParticleData = new DustParticleOptions(new Vector3f(1, .2f, 0), 1);
		Vec3 centerOf = VecHelper.getCenterOf(worldPosition);
		Vec3 normal = Vec3.atLowerCornerOf(PlacardBlock.connectedDirection(blockState)
			.getNormal());
		Vec3 offset = VecHelper.axisAlingedPlaneOf(normal);

		for (int i = 0; i < 10; i++) {
			Vec3 v = VecHelper.offsetRandomly(Vec3.ZERO, level.rand, .5f)
				.multiply(offset)
				.normalize()
				.scale(.45f)
				.add(normal.scale(-.45f))
				.add(centerOf);
			level.addParticle(pParticleData, v.x, v.y, v.z, 0, 0, 0);
		}
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
	}

}
