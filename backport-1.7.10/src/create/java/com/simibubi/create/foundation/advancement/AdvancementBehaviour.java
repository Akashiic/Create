package com.simibubi.create.foundation.advancement;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.neoforge.common.util.FakePlayer;

public class AdvancementBehaviour extends BlockEntityBehaviour {

	public static final BehaviourType<AdvancementBehaviour> TYPE = new BehaviourType<>();

	private UUID playerId;
	private final Set<CreateAdvancement> advancements;

	public AdvancementBehaviour(SmartBlockEntity be, CreateAdvancement... advancements) {
		super(be);
		this.advancements = new HashSet<>();
		add(advancements);
	}

	public void add(CreateAdvancement... advancements) {
		Collections.addAll(this.advancements, advancements);
	}

	public boolean isOwnerPresent() {
		return playerId != null;
	}

	public void setPlayer(UUID id) {
		EntityPlayer player = getWorld().getPlayerByUUID(id);
		if (player == null)
			return;
		playerId = id;
		removeAwarded();
		blockEntity.setChanged();
	}

	@Override
	public void initialize() {
		super.initialize();
		removeAwarded();
	}

	private void removeAwarded() {
		EntityPlayer player = getPlayer();
		if (player == null)
			return;
		advancements.removeIf(c -> c.isAlreadyAwardedTo(player));
		if (advancements.isEmpty()) {
			playerId = null;
			blockEntity.setChanged();
		}
	}

	public void awardPlayerIfNear(CreateAdvancement advancement, int maxDistance) {
		EntityPlayer player = getPlayer();
		if (player == null)
			return;
		if (player.distanceToSqr(Vec3.atCenterOf(getPos())) > maxDistance * maxDistance)
			return;
		award(advancement, player);
	}

	public void awardPlayer(CreateAdvancement advancement) {
		EntityPlayer player = getPlayer();
		if (player == null)
			return;
		award(advancement, player);
	}

	private void award(CreateAdvancement advancement, EntityPlayer player) {
		if (advancements.contains(advancement))
			advancement.awardTo(player);
		removeAwarded();
	}

	private EntityPlayer getPlayer() {
		if (playerId == null)
			return null;
		return getWorld().getPlayerByUUID(playerId);
	}

	@Override
	public void write(NBTTagCompound nbt, boolean clientPacket) {
		super.write(nbt, clientPacket);
		if (playerId != null)
			nbt.putUUID("Owner", playerId);
	}

	@Override
	public void read(NBTTagCompound nbt, boolean clientPacket) {
		super.read(nbt, clientPacket);
		if (nbt.contains("Owner"))
			playerId = nbt.getUUID("Owner");
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

	public static void tryAward(IBlockAccess reader, BlockPos pos, CreateAdvancement advancement) {
		AdvancementBehaviour behaviour = BlockEntityBehaviour.get(reader, pos, AdvancementBehaviour.TYPE);
		if (behaviour != null)
			behaviour.awardPlayer(advancement);
	}

	public static void setPlacedBy(World worldIn, BlockPos pos, EntityLivingBase placer) {
		AdvancementBehaviour behaviour = BlockEntityBehaviour.get(worldIn, pos, TYPE);
		if (behaviour == null)
			return;
		if (placer instanceof FakePlayer)
			return;
		if (placer instanceof EntityPlayerMP)
			behaviour.setPlayer(placer.getUUID());
	}

}
