package com.simibubi.create.content.trains.track;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.createmod.catnip.math.BlockFace;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.Portal;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.portal.DimensionTransition;
import com.akashic.modern.world.phys.AABB;

/**
 * Manages portal track integrations for various dimensions and mods within the Create mod.
 * <p>
 * Portals must be entered from the side and must lead to a different dimension than the one entered from.
 * This class handles the registration and functionality of portal tracks for standard and modded portals.
 * </p>
 */
public class AllPortalTracks {
	/**
	 * Registers a portal track integration for a given block identified by its {@link ResourceLocation}, if it exists.
	 * If it does not, a warning will be logged.
	 *
	 * @param id       The resource location of the portal block.
	 * @param provider The portal track provider for the block.
	 */
	public static void tryRegisterIntegration(ResourceLocation id, PortalTrackProvider provider) {
		if (BuiltInRegistries.BLOCK.containsKey(id)) {
			Block block = BuiltInRegistries.BLOCK.get(id);
			PortalTrackProvider.REGISTRY.register(block, provider);
		} else {
			Create.LOGGER.warn("Portal for integration wasn't found: {}. Compat outdated?", id);
		}
	}

	/**
	 * Registers a simple portal track integration for a given block identified by its {@link ResourceLocation}, if it exists.
	 * If it does not, a warning will be logged.
	 * <p>
	 * Note: This only allows registering integrations that go from the Overworld to another dimension and vice versa.
	 *
	 * @param portalBlockId The resource location of the portal block.
	 * @param dimensionId   The resource location of the dimension to travel to
	 */
	private static void tryRegisterSimpleInteraction(ResourceLocation portalBlockId, ResourceLocation dimensionId) {
		ResourceKey<World> levelKey = ResourceKey.create(Registries.DIMENSION, dimensionId);
		tryRegisterSimpleInteraction(portalBlockId, levelKey);
	}

	/**
	 * Registers a simple portal track integration for a given block identified by its {@link ResourceLocation}, if it exists.
	 * If it does not, a warning will be logged.
	 * <p>
	 * Note: This only allows registering integrations that go from the Overworld to another dimension and vice versa.
	 *
	 * @param portalBlockId The resource location of the portal block.
	 * @param levelKey   The resource key of the dimension to travel to
	 */
	private static void tryRegisterSimpleInteraction(ResourceLocation portalBlockId, ResourceKey<World> levelKey) {
		tryRegisterSimpleInteraction(BuiltInRegistries.BLOCK.get(portalBlockId), levelKey);
	}

	/**
	 * Registers a simple portal track integration for a given block identified by its {@link Block}.
	 * <p>
	 * Note: This only allows registering integrations that go from the Overworld to another dimension and vice versa.
	 *
	 * @param portalBlock The portal block.
	 * @param levelKey    The resource key of the dimension to travel to
	 */
	private static void tryRegisterSimpleInteraction(Block portalBlock, ResourceKey<World> levelKey) {
		PortalTrackProvider p = (level, face) ->
			PortalTrackProvider.fromPortal(level, face, World.OVERWORLD, levelKey, (Portal) portalBlock);
		PortalTrackProvider.REGISTRY.register(portalBlock, p);
	}

	// Built-in handlers

	/**
	 * Registers default portal track integrations for built-in dimensions and mods.
	 * This includes the Nether, the Aether (if loaded) and the end (if betterend is loaded).
	 */
	public static void registerDefaults() {
		tryRegisterSimpleInteraction(Blocks.NETHER_PORTAL, World.NETHER);

		if (Mods.AETHER.isLoaded()) {
			tryRegisterSimpleInteraction(Mods.AETHER.rl("aether_portal"), Mods.AETHER.rl("the_aether"));
		}

		if (Mods.AETHER_II.isLoaded()) {
			tryRegisterSimpleInteraction(Mods.AETHER_II.rl("aether_portal"), Mods.AETHER_II.rl("aether_highlands"));
		}

		if (Mods.BETTEREND.isLoaded()) {
			tryRegisterSimpleInteraction(Mods.BETTEREND.rl("end_portal_block"), World.END);
		}
	}

	public static PortalTrackProvider.Exit fromPortal(
		WorldServer level, BlockFace inboundTrack,
		ResourceKey<World> firstDimension,
		ResourceKey<World> secondDimension,
		Portal portal
	) {
		ResourceKey<World> resourceKey = level.dimension() == secondDimension ? firstDimension : secondDimension;

		MinecraftServer minecraftServer = level.getServer();
		WorldServer otherLevel = minecraftServer.loadLevel(resourceKey);

		if (otherLevel == null)
			return null;

		BlockPos portalPos = inboundTrack.getConnectedPos();
		BlockState portalState = level.getBlockState(portalPos);

		SuperGlueEntity probe = new SuperGlueEntity(level, new AABB(portalPos));
		probe.setYRot(inboundTrack.getFace().toYRot());

		DimensionTransition dimensiontransition = portal.getPortalDestination(level, probe, probe.blockPosition());
		if (dimensiontransition == null)
			return null;

		if (!minecraftServer.isLevelEnabled(dimensiontransition.newLevel()))
			return null;

		BlockPos otherPortalPos = BlockPos.containing(dimensiontransition.pos());
		BlockState otherPortalState = otherLevel.getBlockState(otherPortalPos);
		if (!otherPortalState.is(portalState.getBlock()))
			return null;

		Direction targetDirection = inboundTrack.getFace();
		if (targetDirection.getAxis() == otherPortalState.getValue(BlockStateProperties.HORIZONTAL_AXIS))
			targetDirection = targetDirection.getClockWise();
		BlockPos otherPos = otherPortalPos.relative(targetDirection);
		return new PortalTrackProvider.Exit(otherLevel, new BlockFace(otherPos, targetDirection.getOpposite()));
	}
}
