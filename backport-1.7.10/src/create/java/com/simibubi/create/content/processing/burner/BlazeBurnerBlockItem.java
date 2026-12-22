package com.simibubi.create.content.processing.burner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllEntityTags;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.random.WeightedEntry.Wrapper;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.BaseSpawner;
import net.minecraft.world.World;
import com.akashic.modern.world.level.SpawnData;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.SpawnerBlockEntity;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemProperties;
public class BlazeBurnerBlockItem extends BlockItem {

	private final boolean capturedBlaze;

	public static BlazeBurnerBlockItem empty(ItemProperties properties) {
		return new BlazeBurnerBlockItem(AllBlocks.BLAZE_BURNER.get(), properties, false);
	}

	public static BlazeBurnerBlockItem withBlaze(Block block, ItemProperties properties) {
		return new BlazeBurnerBlockItem(block, properties, true);
	}

	@Override
	public void registerBlocks(Map<Block, Item> p_195946_1_, Item p_195946_2_) {
		if (!hasCapturedBlaze())
			return;
		super.registerBlocks(p_195946_1_, p_195946_2_);
	}

	private BlazeBurnerBlockItem(Block block, ItemProperties properties, boolean capturedBlaze) {
		super(block, properties);
		this.capturedBlaze = capturedBlaze;
	}

	@Override
	public String getDescriptionId() {
		return hasCapturedBlaze() ? super.getDescriptionId() : "item.create." + RegisteredObjectsHelper.getKeyOrThrow(this).getPath();
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (hasCapturedBlaze())
			return super.useOn(context);

		World world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		TileEntity be = world.getBlockEntity(pos);
		EntityPlayer player = context.getPlayer();

		if (!(be instanceof SpawnerBlockEntity))
			return super.useOn(context);

		BaseSpawner spawner = ((SpawnerBlockEntity) be).getSpawner();

		List<SpawnData> possibleSpawns = spawner.spawnPotentials.unwrap()
			.stream()
			.map(Wrapper::data)
			.toList();

		if (possibleSpawns.isEmpty()) {
			possibleSpawns = new ArrayList<>();
			possibleSpawns.add(spawner.nextSpawnData);
		}

		for (SpawnData e : possibleSpawns) {
			Optional<EntityType<?>> optionalEntity = EntityType.by(e.entityToSpawn());
			if (optionalEntity.isEmpty() || !AllEntityTags.BLAZE_BURNER_CAPTURABLE.matches(optionalEntity.get()))
				continue;

			spawnCaptureEffects(world, VecHelper.getCenterOf(pos));
			if (world.isRemote || player == null)
				return InteractionResult.SUCCESS;

			giveBurnerItemTo(player, context.getItemInHand(), context.getHand());
			return InteractionResult.SUCCESS;
		}

		return super.useOn(context);
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack heldItem, EntityPlayer player, EntityLivingBase entity,
		InteractionHand hand) {
		if (hasCapturedBlaze())
			return InteractionResult.PASS;
		if (!AllEntityTags.BLAZE_BURNER_CAPTURABLE.matches(entity))
			return InteractionResult.PASS;

		World world = player.level();
		spawnCaptureEffects(world, entity.position());
		if (world.isRemote)
			return InteractionResult.FAIL;

		giveBurnerItemTo(player, heldItem, hand);
		entity.discard();
		return InteractionResult.FAIL;
	}

	protected void giveBurnerItemTo(EntityPlayer player, ItemStack heldItem, InteractionHand hand) {
		ItemStack filled = AllBlocks.BLAZE_BURNER.asStack();
		if (!player.isCreative())
			heldItem.shrink(1);
		if (heldItem.isEmpty()) {
			player.setItemInHand(hand, filled);
			return;
		}
		player.getInventory()
			.placeItemBackInInventory(filled);
	}

	private void spawnCaptureEffects(World world, Vec3 vec) {
		if (world.isRemote) {
			for (int i = 0; i < 40; i++) {
				Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, world.rand, .125f);
				world.addParticle(ParticleTypes.FLAME, vec.x, vec.y, vec.z, motion.x, motion.y, motion.z);
				Vec3 circle = motion.multiply(1, 0, 1)
					.normalize()
					.scale(.5f);
				world.addParticle(ParticleTypes.SMOKE, circle.x, vec.y, circle.z, 0, -0.125, 0);
			}
			return;
		}

		BlockPos soundPos = BlockPos.containing(vec);
		world.playSound(null, soundPos, SoundEvents.BLAZE_HURT, SoundSource.HOSTILE, .25f, .75f);
		world.playSound(null, soundPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, .5f, .75f);
	}

	public boolean hasCapturedBlaze() {
		return capturedBlaze;
	}

}
