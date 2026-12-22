package com.simibubi.create.content.contraptions.minecart;

import org.joml.Vector3f;

import com.simibubi.create.AllItems;
import net.createmod.catnip.platform.CatnipServices;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.particles.DustParticleOptions;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.entity.vehicle.AbstractMinecart;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

public class CouplingHandlerClient {

	static AbstractMinecart selectedCart;
	static Random r = new Random();

	public static void tick() {
		if (selectedCart == null)
			return;
		spawnSelectionParticles(selectedCart.getBoundingBoxAABB(), false);
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		ItemStack heldItemMainhand = player.getMainHandItem();
		ItemStack heldItemOffhand = player.getOffhandItem();
		if (AllItems.MINECART_COUPLING.isIn(heldItemMainhand) || AllItems.MINECART_COUPLING.isIn(heldItemOffhand))
			return;
		selectedCart = null;
	}

	static void onCartClicked(EntityPlayer player, AbstractMinecart entity) {
		if (Minecraft.getMinecraft().thePlayer != player)
			return;
		if (selectedCart == null || selectedCart == entity) {
			selectedCart = entity;
			spawnSelectionParticles(selectedCart.getBoundingBoxAABB(), true);
			return;
		}
		spawnSelectionParticles(entity.getBoundingBoxAABB(), true);
		CatnipServices.NETWORK.sendToServer(new CouplingCreationPacket(selectedCart, entity));
		selectedCart = null;
	}

	static void sneakClick() {
		selectedCart = null;
	}

	private static void spawnSelectionParticles(AABB AABB, boolean highlight) {
		WorldClient world = Minecraft.getMinecraft().theWorld;
		Vec3 center = AABB.getCenter();
		int amount = highlight ? 100 : 2;
		ParticleOptions particleData =
			highlight ? ParticleTypes.END_ROD : new DustParticleOptions(new Vector3f(1, 1, 1), 1);
		for (int i = 0; i < amount; i++) {
			Vec3 v = VecHelper.offsetRandomly(Vec3.ZERO, r, 1);
			double yOffset = v.y;
			v = v.multiply(1, 0, 1)
				.normalize()
				.add(0, yOffset / 8f, 0)
				.add(center);
			world.addParticle(particleData, v.x, v.y, v.z, 0, 0, 0);
		}
	}

}
